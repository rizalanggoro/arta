package database

import (
	"embed"
	"errors"
	"fmt"
	"log"
	"net"
	"net/url"

	"github.com/artafinance/backend/internal/model"
	"github.com/artafinance/backend/pkg/config"
	"github.com/golang-migrate/migrate/v4"
	_ "github.com/golang-migrate/migrate/v4/database/postgres"
	"github.com/golang-migrate/migrate/v4/source/iofs"
	"gorm.io/driver/postgres"
	"gorm.io/gorm"
	"gorm.io/gorm/logger"
	// "gorm.io/gorm/logger"
)

// baselineVersion is the squashed schema snapshot that replaced GORM AutoMigrate.
const baselineVersion = 1

//go:embed migrations/*.sql
var migrationFS embed.FS

var db *gorm.DB

// Initialize initializes database connection and runs migrations
func Initialize(cfg *config.Config) (*gorm.DB, error) {
	var dialector gorm.Dialector
	dialector = postgres.Open(cfg.GetDatabaseURL())

	logLevel := logger.Silent
	if cfg.IsDevelopment() {
		// logLevel = logger.Info
		logLevel = logger.Error
	}

	var err error
	db, err = gorm.Open(dialector, &gorm.Config{
		Logger: logger.Default.LogMode(logLevel),
	})
	if err != nil {
		return nil, fmt.Errorf("failed to connect to database: %w", err)
	}

	log.Println("Database connection established")

	// Run SQL migrations (golang-migrate), then data fixes and seeding
	if err := runMigrations(cfg, db); err != nil {
		return nil, fmt.Errorf("failed to run migrations: %w", err)
	}

	return db, nil
}

// GetDB returns the database instance
func GetDB() *gorm.DB {
	return db
}

// migrateDSN builds the postgres URL expected by the golang-migrate driver.
func migrateDSN(cfg *config.Config) string {
	u := url.URL{
		Scheme: "postgres",
		Host:   net.JoinHostPort(cfg.DBHost, cfg.DBPort),
		Path:   "/" + cfg.DBName,
	}
	if cfg.DBPassword != "" {
		u.User = url.UserPassword(cfg.DBUser, cfg.DBPassword)
	} else if cfg.DBUser != "" {
		u.User = url.User(cfg.DBUser)
	}
	q := u.Query()
	q.Set("sslmode", "disable")
	u.RawQuery = q.Encode()
	return u.String()
}

// runMigrations applies pending SQL migrations, then runs data fixes and seeding
func runMigrations(cfg *config.Config, database *gorm.DB) error {
	src, err := iofs.New(migrationFS, "migrations")
	if err != nil {
		return fmt.Errorf("load migration source: %w", err)
	}
	m, err := migrate.NewWithSourceInstance("iofs", src, migrateDSN(cfg))
	if err != nil {
		return fmt.Errorf("open migrations: %w", err)
	}
	defer m.Close()

	version, dirty, err := m.Version()
	switch {
	case dirty:
		return fmt.Errorf("database migration dirty at version %d", version)
	case errors.Is(err, migrate.ErrNilVersion):
		// Databases created before golang-migrate already match the
		// baseline schema (created by GORM AutoMigrate). Mark the
		// baseline as applied instead of re-running its DDL.
		if database.Migrator().HasTable(&model.User{}) {
			log.Printf("existing database without migration history; baselining at version %d", baselineVersion)
			if err := m.Force(baselineVersion); err != nil {
				return fmt.Errorf("baseline existing database: %w", err)
			}
		}
	case err != nil:
		return fmt.Errorf("check migration version: %w", err)
	}

	if err := m.Up(); err != nil && !errors.Is(err, migrate.ErrNoChange) {
		return fmt.Errorf("apply migrations: %w", err)
	}

	if err := backfillGoldCarat(database); err != nil {
		return err
	}
	if err := purgeSoftDeletedGoldTaxPreferences(database); err != nil {
		return err
	}

	return seedDefaultCategoriesIfMissing(database)
}

func backfillGoldCarat(database *gorm.DB) error {
	var hasPurityPercent int64
	if err := database.Raw(`
		SELECT COUNT(*)
		FROM information_schema.columns
		WHERE table_schema = current_schema()
			AND table_name = 'golds'
			AND column_name = 'purity_percent'
	`).Scan(&hasPurityPercent).Error; err != nil {
		return err
	}

	var hasCarat int64
	if err := database.Raw(`
		SELECT COUNT(*)
		FROM information_schema.columns
		WHERE table_schema = current_schema()
			AND table_name = 'golds'
			AND column_name = 'carat'
	`).Scan(&hasCarat).Error; err != nil {
		return err
	}

	if hasPurityPercent == 0 || hasCarat == 0 {
		return nil
	}

	return database.Exec(`
		UPDATE golds
		SET carat = COALESCE(carat, purity_percent)
		WHERE carat IS NULL OR carat = 0
	`).Error
}

func purgeSoftDeletedGoldTaxPreferences(database *gorm.DB) error {
	return database.Unscoped().Where("deleted_at IS NOT NULL").Delete(&model.GoldTaxPreference{}).Error
}

func seedDefaultCategoriesIfMissing(database *gorm.DB) error {
	defaultCategories := []model.Category{
		{Name: "Gaji", Type: "income"},
		{Name: "Bonus", Type: "income"},
		{Name: "Investasi", Type: "income"},
		{Name: "Hadiah", Type: "income"},
		{Name: "Lainnya", Type: "income"},
		{Name: "Makanan dan minuman", Type: "expense"},
		{Name: "Transportasi", Type: "expense"},
		{Name: "Belanja", Type: "expense"},
		{Name: "Tagihan", Type: "expense"},
		{Name: "Hiburan", Type: "expense"},
		{Name: "Kesehatan", Type: "expense"},
		{Name: "Pendidikan", Type: "expense"},
		{Name: "Investasi", Type: "expense"},
		{Name: "Lainnya", Type: "expense"},
	}

	for _, category := range defaultCategories {
		var count int64
		if err := database.Model(&model.Category{}).
			Where("user_id IS NULL AND name = ? AND type = ?", category.Name, category.Type).
			Count(&count).Error; err != nil {
			return err
		}

		if count == 0 {
			if err := database.Create(&category).Error; err != nil {
				return err
			}
		}
	}

	return nil
}

// Close closes the database connection
func Close() error {
	if db == nil {
		return nil
	}
	sqlDB, err := db.DB()
	if err != nil {
		return err
	}
	return sqlDB.Close()
}
