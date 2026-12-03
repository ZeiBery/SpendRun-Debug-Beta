package com.example.presentation.navigation

import android.provider.Settings
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ReceiptLong
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.PieChart
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.navigation.NavType
import androidx.navigation.compose.*
import androidx.navigation.navArgument
import com.example.di.AppContainer
import com.example.presentation.analytics.AnalyticsScreen
import com.example.presentation.dashboard.DashboardScreen
import com.example.presentation.settings.*
import com.example.presentation.transactions.TransactionFormScreen
import com.example.presentation.transactions.TransactionsScreen
import com.example.ui.theme.SpendRunColors
import kotlinx.coroutines.launch

object Routes {
    const val MAIN_TABS = "main_tabs"
    const val DASHBOARD = "dashboard"
    const val TRANSACTIONS = "transactions"
    const val ANALYTICS = "analytics"
    const val SETTINGS = "settings"
    const val FORM = "tx_form?editId={editId}&dupId={dupId}"
    const val CATEGORIES = "categories"
    const val BUDGETS = "budgets"
    const val EXPORT = "export"
    const val BACKUP = "backup"

    fun form(editId: String? = null, dupId: String? = null): String = buildString {
        append("tx_form")
        val params = listOfNotNull(
            editId?.let { "editId=$it" },
            dupId?.let { "dupId=$it" }
        )
        if (params.isNotEmpty()) append("?").append(params.joinToString("&"))
    }
}

@Composable
fun SpendRunMainShell(container: AppContainer) {
    val navController = rememberNavController()
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    val reduceMotion = remember(context) {
        runCatching {
            Settings.Global.getFloat(
                context.contentResolver,
                Settings.Global.ANIMATOR_DURATION_SCALE,
                1f
            ) == 0f
        }.getOrDefault(false)
    }

    val topLevelItems = remember {
        listOf(
            Triple(Routes.DASHBOARD, "Dashboard", Icons.Rounded.Home),
            Triple(Routes.TRANSACTIONS, "Transactions", Icons.AutoMirrored.Rounded.ReceiptLong),
            Triple(Routes.ANALYTICS, "Analytics", Icons.Rounded.PieChart),
            Triple(Routes.SETTINGS, "Settings", Icons.Rounded.Settings)
        )
    }

    val pagerState = rememberPagerState(initialPage = 0, pageCount = { topLevelItems.size })
    val backStack by navController.currentBackStackEntryAsState()
    val currentRoute = backStack?.destination?.route
    val showTopLevelNav = currentRoute == Routes.MAIN_TABS

    val navigateToPage: (Int) -> Unit = { targetIndex ->
        scope.launch {
            if (reduceMotion) {
                pagerState.scrollToPage(targetIndex)
            } else {
                pagerState.animateScrollToPage(
                    page = targetIndex,
                    animationSpec = tween(durationMillis = 220)
                )
            }
        }
    }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val useRail = maxWidth >= 600.dp

        Row(modifier = Modifier.fillMaxSize()) {
            if (showTopLevelNav && useRail) {
                NavigationRail(
                    containerColor = MaterialTheme.colorScheme.surface,
                    contentColor = MaterialTheme.colorScheme.onSurface
                ) {
                    topLevelItems.forEachIndexed { index, (route, label, icon) ->
                        val selected = pagerState.currentPage == index
                        NavigationRailItem(
                            selected = selected,
                            onClick = { navigateToPage(index) },
                            icon = { Icon(icon, contentDescription = label) },
                            label = { Text(label) },
                            colors = NavigationRailItemDefaults.colors(
                                selectedIconColor = SpendRunColors.Charcoal,
                                selectedTextColor = MaterialTheme.colorScheme.onBackground,
                                indicatorColor = SpendRunColors.SportYellow,
                                unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant
                            ),
                            modifier = Modifier.testTag("nav_rail_$route")
                        )
                    }
                }
            }

            Scaffold(
                containerColor = MaterialTheme.colorScheme.background,
                contentWindowInsets = WindowInsets.safeDrawing,
                bottomBar = {
                    if (showTopLevelNav && !useRail) {
                        Surface(
                            color = MaterialTheme.colorScheme.surface,
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                        ) {
                            NavigationBar(
                                containerColor = MaterialTheme.colorScheme.surface,
                                tonalElevation = 0.dp
                            ) {
                                topLevelItems.forEachIndexed { index, (route, label, icon) ->
                                    val selected = pagerState.currentPage == index
                                    NavigationBarItem(
                                        selected = selected,
                                        onClick = { navigateToPage(index) },
                                        icon = { Icon(icon, contentDescription = label) },
                                        label = { Text(label) },
                                        colors = NavigationBarItemDefaults.colors(
                                            selectedIconColor = SpendRunColors.Charcoal,
                                            selectedTextColor = MaterialTheme.colorScheme.onBackground,
                                            indicatorColor = SpendRunColors.SportYellow,
                                            unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                            unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant
                                        ),
                                        modifier = Modifier.testTag("nav_bar_$route")
                                    )
                                }
                            }
                        }
                    }
                }
            ) { innerPadding ->
                NavHost(
                    navController = navController,
                    startDestination = Routes.MAIN_TABS,
                    modifier = Modifier.padding(innerPadding)
                ) {
                    composable(Routes.MAIN_TABS) {
                        // Horizontal Swipe Navigation: Dashboard <-> Transactions <-> Analytics <-> Settings
                        HorizontalPager(
                            state = pagerState,
                            beyondViewportPageCount = 1,
                            modifier = Modifier.fillMaxSize().testTag("main_horizontal_pager")
                        ) { page ->
                            when (page) {
                                0 -> DashboardScreen(
                                    container = container,
                                    onAddTransaction = { navController.navigate(Routes.form()) },
                                    onViewAllTransactions = { navigateToPage(1) },
                                    onOpenTransaction = { id -> navController.navigate(Routes.form(editId = id)) }
                                )
                                1 -> TransactionsScreen(
                                    container = container,
                                    onAddTransaction = { navController.navigate(Routes.form()) },
                                    onEditTransaction = { id -> navController.navigate(Routes.form(editId = id)) },
                                    onDuplicateTransaction = { id -> navController.navigate(Routes.form(dupId = id)) }
                                )
                                2 -> AnalyticsScreen(container = container)
                                3 -> SettingsScreen(
                                    container = container,
                                    onOpenCategories = { navController.navigate(Routes.CATEGORIES) },
                                    onOpenBudgets = { navController.navigate(Routes.BUDGETS) },
                                    onOpenExport = { navController.navigate(Routes.EXPORT) },
                                    onOpenBackupRestore = { navController.navigate(Routes.BACKUP) }
                                )
                            }
                        }
                    }

                    composable(
                        route = Routes.FORM,
                        arguments = listOf(
                            navArgument("editId") { type = NavType.StringType; nullable = true; defaultValue = null },
                            navArgument("dupId") { type = NavType.StringType; nullable = true; defaultValue = null }
                        )
                    ) { entry ->
                        val editId = entry.arguments?.getString("editId")
                        val dupId = entry.arguments?.getString("dupId")
                        TransactionFormScreen(
                            container = container,
                            editTransactionId = editId,
                            duplicateFromId = dupId,
                            onNavigateBack = { navController.popBackStack() },
                            onManageCategories = { navController.navigate(Routes.CATEGORIES) }
                        )
                    }
                    composable(Routes.CATEGORIES) {
                        CategoryManagementScreen(container = container, onBack = { navController.popBackStack() })
                    }
                    composable(Routes.BUDGETS) {
                        BudgetSettingsScreen(container = container, onBack = { navController.popBackStack() })
                    }
                    composable(Routes.EXPORT) {
                        ExportScreen(container = container, onBack = { navController.popBackStack() })
                    }
                    composable(Routes.BACKUP) {
                        BackupRestoreScreen(container = container, onBack = { navController.popBackStack() })
                    }
                }
            }
        }
    }
}
