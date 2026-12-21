package config

import (
	"fmt"
	"os"
	"strconv"
	"strings"
)

// Config holds all configuration for the application
type Config struct {
	// Server
	ServerPort string
	ServerEnv  string

	// Database
	DBHost      string
	DBPort      string
	DBUser      string
	DBPassword  string
	DBName      string
	AppTimeZone string

	// JWT
	JWTSecret     string
	JWTExpiration int64 // in hours

	// Email (for password reset - future)
	EmailService  string
	EmailFrom     string
	EmailPassword string

	// gold price
	GoldRetailMultiplier float64

	// API key for CI/CD endpoints
	ApiKey string
}

// New creates a new Config instance from environment variables
func New() *Config {
	return &Config{
		ServerPort:           getEnv("SERVER_PORT", "3000"),
		ServerEnv:            getEnv("SERVER_ENV", "development"),
		DBHost:               getEnv("DB_HOST", "localhost"),
		DBPort:               getEnv("DB_PORT", "5432"),
		DBUser:               getEnv("DB_USER", "postgres"),
		DBPassword:           getEnv("DB_PASSWORD", "postgres"),
		DBName:               getEnv("DB_NAME", "arta"),
		AppTimeZone:          getEnv("APP_TIMEZONE", "Asia/Jakarta"),
		JWTSecret:            getEnv("JWT_SECRET", "your-secret-key-change-in-production"),
		JWTExpiration:        getEnvInt("JWT_EXPIRATION", 168), // 7 days in hours
		EmailService:         getEnv("EMAIL_SERVICE", ""),
		EmailFrom:            getEnv("EMAIL_FROM", ""),
		EmailPassword:        getEnv("EMAIL_PASSWORD", ""),
		GoldRetailMultiplier: getEnvFloat("GOLD_RETAIL_MULTIPLIER", 1.08), // 8% markup by default
		ApiKey:               getEnv("API_KEY", ""),
	}
}

// GetDatabaseURL returns the PostgreSQL connection string
func (c *Config) GetDatabaseURL() string {
	var sb strings.Builder
	fmt.Fprintf(&sb, "host=%s port=%s user=%s", c.DBHost, c.DBPort, c.DBUser)
	// Omit an empty password: in keyword DSN a bare "password= dbname=..."
	// makes the pgx parser swallow the next token as the password value,
	// silently dropping the database name.
	if c.DBPassword != "" {
		fmt.Fprintf(&sb, " password=%s", c.DBPassword)
	}
	fmt.Fprintf(&sb, " dbname=%s sslmode=disable TimeZone=%s", c.DBName, c.AppTimeZone)
	return sb.String()
}

// getEnv gets an environment variable with a default value
func getEnv(key, defaultValue string) string {
	if value, exists := os.LookupEnv(key); exists {
		return value
	}
	return defaultValue
}

// getEnvInt gets an environment variable as integer with a default value
func getEnvInt(key string, defaultValue int64) int64 {
	valueStr := getEnv(key, "")
	if valueStr == "" {
		return defaultValue
	}
	if value, err := strconv.ParseInt(valueStr, 10, 64); err == nil {
		return value
	}
	return defaultValue
}

func getEnvFloat(key string, defaultValue float64) float64 {
	valueStr := getEnv(key, "")
	if valueStr == "" {
		return defaultValue
	}
	if value, err := strconv.ParseFloat(valueStr, 64); err == nil {
		return value
	}
	return defaultValue
}

// IsDevelopment returns true if server environment is development
func (c *Config) IsDevelopment() bool {
	return c.ServerEnv == "development"
}

// IsProduction returns true if server environment is production
func (c *Config) IsProduction() bool {
	return c.ServerEnv == "production"
}
