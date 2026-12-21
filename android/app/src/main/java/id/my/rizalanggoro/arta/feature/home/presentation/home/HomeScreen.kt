package id.my.rizalanggoro.arta.feature.home.presentation.home

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.viewmodel.navigation3.rememberViewModelStoreNavEntryDecorator
import androidx.navigation3.runtime.NavBackStack
import androidx.navigation3.runtime.NavEntry
import androidx.navigation3.runtime.NavKey
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.runtime.rememberNavBackStack
import androidx.navigation3.runtime.rememberSaveableStateHolderNavEntryDecorator
import androidx.navigation3.ui.NavDisplay
import id.my.rizalanggoro.arta.core.application.route.GoldRoute
import id.my.rizalanggoro.arta.core.application.route.HomeRoute
import id.my.rizalanggoro.arta.core.application.route.TransactionRoute
import id.my.rizalanggoro.arta.core.application.route.WalletRoute
import id.my.rizalanggoro.arta.core.constant.TransactionGroupType
import id.my.rizalanggoro.arta.core.constant.TransactionTimeRangeType
import id.my.rizalanggoro.arta.core.event.AppEventBus
import id.my.rizalanggoro.arta.core.utils.LocalBackStack
import id.my.rizalanggoro.arta.feature.home.presentation.dashboard.cash.HomeCashDashboardScreen
import id.my.rizalanggoro.arta.feature.home.presentation.dashboard.gold.HomeGoldDashboardScreen
import id.my.rizalanggoro.arta.feature.home.presentation.gold.HomeGoldScreen
import id.my.rizalanggoro.arta.feature.home.presentation.setting.HomeSettingScreen
import id.my.rizalanggoro.arta.feature.home.presentation.transaction.HomeTransactionScreen
import id.my.rizalanggoro.arta.feature.transaction.presentation.action.TransactionFilterVM
import id.my.rizalanggoro.arta.shared.component.ArtaMiuixTheme
import top.yukonga.miuix.kmp.basic.Badge
import top.yukonga.miuix.kmp.basic.DropdownEntry
import top.yukonga.miuix.kmp.basic.DropdownItem
import top.yukonga.miuix.kmp.basic.Icon
import top.yukonga.miuix.kmp.basic.Scaffold
import top.yukonga.miuix.kmp.blur.Backdrop
import top.yukonga.miuix.kmp.blur.layerBackdrop
import top.yukonga.miuix.kmp.blur.rememberLayerBackdrop
import top.yukonga.miuix.kmp.glass.GlassIconButton
import top.yukonga.miuix.kmp.glass.GlassIconDropdownMenu
import top.yukonga.miuix.kmp.glass.GlassNavigationBar
import top.yukonga.miuix.kmp.glass.GlassTopAppBar
import top.yukonga.miuix.kmp.glass.GlassNavigationBarDefaults
import top.yukonga.miuix.kmp.glass.GlassNavigationItem
import top.yukonga.miuix.kmp.glass.GlassPopupAnchor
import top.yukonga.miuix.kmp.glass.glassPopupAnchor
import top.yukonga.miuix.kmp.glass.glassPopupAnchorContent
import top.yukonga.miuix.kmp.glass.rememberGlassPopupAnchor
import top.yukonga.miuix.kmp.icon.MiuixIcons
import top.yukonga.miuix.kmp.icon.extended.Add
import top.yukonga.miuix.kmp.icon.extended.BankCards
import top.yukonga.miuix.kmp.icon.extended.Filter
import top.yukonga.miuix.kmp.icon.extended.GridView
import top.yukonga.miuix.kmp.icon.extended.Layers
import top.yukonga.miuix.kmp.icon.extended.Settings
import top.yukonga.miuix.kmp.theme.MiuixTheme

val LocalHomeTopPadding = staticCompositionLocalOf<Dp> { 0.dp }

val LocalHomeBottomPadding = staticCompositionLocalOf<Dp> { 0.dp }

@Composable
fun HomeScreen(
    vm: HomeVM = hiltViewModel(),
    filterVm: TransactionFilterVM = hiltViewModel(),
) {
    val backStack = LocalBackStack.current
    val uiState by vm.uiState.collectAsState()
    val filterUiState by filterVm.uiState.collectAsState()
    val destinations = walletDestinations(uiState.selectedWallet?.type)

    val walletType = uiState.selectedWallet?.type

    val homeBackStack = when (walletType) {
        "cash_savings" -> rememberNavBackStack(HomeRoute.CashDashboard)
        "gold_savings" -> rememberNavBackStack(HomeRoute.GoldDashboard)
        else -> null
    }

    Content(
        destinations = destinations,
        uiState = uiState,
        onClickSelectWallet = { backStack.add(WalletRoute.Select) },
        homeBackStack = homeBackStack,
        selectedRoute = homeBackStack?.lastOrNull(),
        onClickFab = {
            when (walletType) {
                "cash_savings" -> backStack.add(TransactionRoute.Upsert())
                "gold_savings" -> backStack.add(GoldRoute.Upsert())
            }
        },
        filterGroupBy = filterUiState.groupBy,
        filterTimeRange = filterUiState.timeRange,
        onSelectGroupBy = filterVm::onGroupByChanged,
        onSelectTimeRange = filterVm::onTimeRangeChanged,
        entryProvider = entryProvider {
            entry<HomeRoute.CashDashboard> { HomeCashDashboardScreen() }
            entry<HomeRoute.GoldDashboard> { HomeGoldDashboardScreen() }
            entry<HomeRoute.ListTransaction> { HomeTransactionScreen() }
            entry<HomeRoute.ListGold> { HomeGoldScreen() }
            entry<HomeRoute.Setting> { HomeSettingScreen() }
        },
        hasUpdate = AppEventBus.updateEvent.collectAsState().value
    )
}

@Composable
private fun Content(
    destinations: List<HomeDestination>,
    uiState: HomeUiState = HomeUiState(),
    onClickSelectWallet: () -> Unit,
    homeBackStack: (NavBackStack<NavKey>)? = null,
    selectedRoute: NavKey? = null,
    entryProvider: ((NavKey) -> NavEntry<NavKey>)? = null,
    onClickFab: () -> Unit = {},
    hasUpdate: Boolean = false,
    filterGroupBy: TransactionGroupType = TransactionGroupType.CATEGORY,
    filterTimeRange: TransactionTimeRangeType = TransactionTimeRangeType.DAILY,
    onSelectGroupBy: (TransactionGroupType) -> Unit = {},
    onSelectTimeRange: (TransactionTimeRangeType) -> Unit = {},
) {
    val lastDestination = selectedRoute ?: homeBackStack?.lastOrNull()
    val backdrop = rememberLayerBackdrop()
    var filterExpanded by remember { mutableStateOf(false) }
    val filterAnchor = rememberGlassPopupAnchor()

    Box(modifier = Modifier.fillMaxSize()) {
        Scaffold(
        topBar = {
            GlassTopAppBar(
                title = uiState.selectedWallet?.name.let {
                    if (it != null && lastDestination != HomeRoute.Setting) it
                    else "Arta"
                },
                expandable = false,
                backdrop = backdrop,
                actions = {
                    if (lastDestination == HomeRoute.ListTransaction) {
                        FilterMenuButton(
                            anchor = filterAnchor,
                            onClick = { filterExpanded = true },
                        )
                        Spacer(Modifier.width(8.dp))
                    }

                    if (lastDestination != HomeRoute.Setting)
                        GlassIconButton(onClick = onClickSelectWallet) {
                            Icon(
                                MiuixIcons.BankCards,
                                null
                            )
                        }
                },
            )
        },
        bottomBar = {
            if (destinations.isNotEmpty() && (homeBackStack != null || selectedRoute != null))
                HomeNavigationBar(
                    destinations = destinations,
                    selectedRoute = lastDestination,
                    hasUpdate = hasUpdate,
                    backdrop = backdrop,
                    onClickTrailingAction = if (lastDestination != HomeRoute.Setting) onClickFab else null,
                    onSelectDestination = { route ->
                        homeBackStack?.removeFirstOrNull()
                        homeBackStack?.add(route)
                    }
                )
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .layerBackdrop(backdrop)
                .background(MiuixTheme.colorScheme.surface),
        ) {
            if (homeBackStack != null && entryProvider != null) {
                CompositionLocalProvider(
                    LocalHomeTopPadding provides paddingValues.calculateTopPadding(),
                    LocalHomeBottomPadding provides paddingValues.calculateBottomPadding()
                ) {
                    NavDisplay(
                        backStack = homeBackStack,
                        entryDecorators = listOf(
                            rememberSaveableStateHolderNavEntryDecorator(),
                            rememberViewModelStoreNavEntryDecorator(),
                        ),
                        entryProvider = entryProvider
                    )
                }
            }
        }
    }

    GlassIconDropdownMenu(
            show = filterExpanded,
            onDismissRequest = { filterExpanded = false },
            anchor = filterAnchor,
            anchorContent = {
                Icon(
                    MiuixIcons.Filter,
                    null
                )
            },
            backdrop = backdrop,
            collapseOnSelection = true,
            entries = filterEntries(
                groupBy = filterGroupBy,
                timeRange = filterTimeRange,
                onSelectGroupBy = onSelectGroupBy,
                onSelectTimeRange = onSelectTimeRange,
            ),
        )
    }
}

@Composable
private fun HomeNavigationBar(
    destinations: List<HomeDestination>,
    selectedRoute: NavKey?,
    hasUpdate: Boolean,
    backdrop: Backdrop?,
    onClickTrailingAction: (() -> Unit)? = null,
    onSelectDestination: (NavKey) -> Unit,
) {
    GlassNavigationBar(
        items = destinations.map { destination ->
            GlassNavigationItem(
                icon = destination.icon,
                label = destination.label,
                badge = if (destination.route == HomeRoute.Setting && hasUpdate) ({
                    Badge()
                }) else null,
            )
        },
        selectedIndex = destinations.indexOfFirst { it.route == selectedRoute }
            .coerceAtLeast(0),
        onSelect = { index -> onSelectDestination(destinations[index].route) },
        backdrop = backdrop,
        modifier = Modifier.padding(horizontal = 24.dp),
        trailingAction = onClickTrailingAction?.let { action ->
            {
                GlassIconButton(
                    onClick = action,
                    backdrop = backdrop,
                    size = GlassNavigationBarDefaults.Height,
                ) {
                    Icon(MiuixIcons.Add, null)
                }
            }
        },
    )
}

@Composable
private fun FilterMenuButton(
    anchor: GlassPopupAnchor,
    onClick: () -> Unit,
) {
    GlassIconButton(
        onClick = onClick,
        modifier = Modifier.glassPopupAnchor(
            anchor = anchor,
            cornerRadius = 22.dp,
            floating = true,
        ),
    ) {
        Icon(
            MiuixIcons.Filter,
            null,
            modifier = Modifier.glassPopupAnchorContent(anchor)
        )
    }
}

private fun filterEntries(
    groupBy: TransactionGroupType,
    timeRange: TransactionTimeRangeType,
    onSelectGroupBy: (TransactionGroupType) -> Unit,
    onSelectTimeRange: (TransactionTimeRangeType) -> Unit,
): List<DropdownEntry> = listOf(
            DropdownEntry(
                items = listOf(
                    DropdownItem(
                        text = "Kategori",
                        enabled = true,
                        selected = groupBy == TransactionGroupType.CATEGORY,
                        onClick = { onSelectGroupBy(TransactionGroupType.CATEGORY) },
                    ),
                    DropdownItem(
                        text = "Transaksi",
                        enabled = true,
                        selected = groupBy == TransactionGroupType.TRANSACTION,
                        onClick = { onSelectGroupBy(TransactionGroupType.TRANSACTION) },
                    ),
                )
            ),
            DropdownEntry(
                items = listOf(
                    DropdownItem(
                        text = "Rentang waktu",
                        children = listOf(
                            DropdownItem(
                                text = "Harian",
                                enabled = true,
                                selected = timeRange == TransactionTimeRangeType.DAILY,
                                onClick = { onSelectTimeRange(TransactionTimeRangeType.DAILY) },
                            ),
                            DropdownItem(
                                text = "Mingguan",
                                enabled = true,
                                selected = timeRange == TransactionTimeRangeType.WEEKLY,
                                onClick = { onSelectTimeRange(TransactionTimeRangeType.WEEKLY) },
                            ),
                            DropdownItem(
                                text = "Bulanan",
                                enabled = true,
                                selected = timeRange == TransactionTimeRangeType.MONTHLY,
                                onClick = { onSelectTimeRange(TransactionTimeRangeType.MONTHLY) },
                            ),
                        ),
                    ),
                )
            )
            )

private data class HomeDestination(
    val label: String,
    val icon: ImageVector,
    val route: NavKey,
)

private fun walletDestinations(type: String?): List<HomeDestination> {
    if (type == null) return emptyList()
    val isCash = type == "cash_savings"
    return listOf(
        HomeDestination(
            label = "Ringkasan",
            icon = MiuixIcons.GridView,
            route = when (isCash) {
                true -> HomeRoute.CashDashboard
                else -> HomeRoute.GoldDashboard
            }
        ),
        when (isCash) {
            true -> HomeDestination(
                label = "Transaksi",
                icon = MiuixIcons.BankCards,
                route = HomeRoute.ListTransaction
            )

            else -> HomeDestination(
                label = "Emas",
                icon = MiuixIcons.Layers,
                route = HomeRoute.ListGold
            )
        },
        HomeDestination(
            label = "Pengaturan",
            icon = MiuixIcons.Settings,
            route = HomeRoute.Setting
        ),
    )
}

@Preview(showBackground = true)
@Composable
private fun HomeCashPreview() {
    ArtaMiuixTheme {
        Content(
            destinations = walletDestinations("cash_savings"),
            selectedRoute = HomeRoute.CashDashboard,
            onClickSelectWallet = {},
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun HomeGoldPreview() {
    ArtaMiuixTheme {
        Content(
            destinations = walletDestinations("gold_savings"),
            selectedRoute = HomeRoute.GoldDashboard,
            onClickSelectWallet = {},
        )
    }
}

@Preview(showBackground = true, group = "Home")
@Composable
private fun HomeTransactionPreview() {
    ArtaMiuixTheme {
        Content(
            destinations = walletDestinations("cash_savings"),
            selectedRoute = HomeRoute.ListTransaction,
            hasUpdate = true,
            onClickSelectWallet = {},
        )
    }
}

@Preview(showBackground = true, group = "HomeBottomBar")
@Composable
private fun HomeCashBottomBarPreview() {
    ArtaMiuixTheme {
        Column(modifier = Modifier.fillMaxSize()) {
            Spacer(Modifier.weight(1f))
            HomeNavigationBar(
                destinations = walletDestinations("cash_savings"),
                selectedRoute = HomeRoute.CashDashboard,
                hasUpdate = true,
                backdrop = null,
                onClickTrailingAction = {},
                onSelectDestination = {},
            )
        }
    }
}

@Preview(showBackground = true, group = "HomeBottomBar")
@Composable
private fun HomeGoldBottomBarPreview() {
    ArtaMiuixTheme {
        Column(modifier = Modifier.fillMaxSize()) {
            Spacer(Modifier.weight(1f))
            HomeNavigationBar(
                destinations = walletDestinations("gold_savings"),
                selectedRoute = HomeRoute.ListGold,
                hasUpdate = false,
                backdrop = null,
                onClickTrailingAction = {},
                onSelectDestination = {},
            )
        }
    }
}
