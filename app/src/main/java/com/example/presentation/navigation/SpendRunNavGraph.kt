package com.example.presentation.navigation

import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ReceiptLong
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.PieChart
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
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

object Routes {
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
    val backStack by navController.currentBackStackEntryAsState()
    val currentRoute = backStack?.destination?.route

    val topLevelItems = listOf(
        Triple(Routes.DASHBOARD, "Dashboard", Icons.Rounded.Home),
        Triple(Routes.TRANSACTIONS, "Transactions", Icons.AutoMirrored.Rounded.ReceiptLong),
        Triple(Routes.ANALYTICS, "Analytics", Icons.Rounded.PieChart),
        Triple(Routes.SETTINGS, "Settings", Icons.Rounded.Settings)
    )
    val showTopLevelNav = currentRoute in topLevelItems.map { it.first }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val useRail = maxWidth >= 600.dp

        val navigateTopLevel: (String) -> Unit = { route ->
            navController.navigate(route) {
                popUpTo(Routes.DASHBOARD) { saveState = true }
                launchSingleTop = true
                restoreState = true
            }
        }

        Row(modifier = Modifier.fillMaxSize()) {
            if (showTopLevelNav && useRail) {
                NavigationRail {
                    topLevelItems.forEach { (route, label, icon) ->
                        NavigationRailItem(
                            selected = currentRoute == route,
                            onClick = { navigateTopLevel(route) },
                            icon = { Icon(icon, contentDescription = label) },
                            label = { Text(label) },
                            modifier = Modifier.testTag("nav_rail_$route")
                        )
                    }
                }
            }

            Scaffold(
                contentWindowInsets = WindowInsets.safeDrawing,
                bottomBar = {
                    if (showTopLevelNav && !useRail) {
                        NavigationBar {
                            topLevelItems.forEach { (route, label, icon) ->
                                NavigationBarItem(
                                    selected = currentRoute == route,
                                    onClick = { navigateTopLevel(route) },
                                    icon = { Icon(icon, contentDescription = label) },
                                    label = { Text(label) },
                                    modifier = Modifier.testTag("nav_bar_$route")
                                )
                            }
                        }
                    }
                }
            ) { innerPadding ->
                NavHost(
                    navController = navController,
                    startDestination = Routes.DASHBOARD,
                    modifier = Modifier.padding(innerPadding)
                ) {
                    composable(Routes.DASHBOARD) {
                        DashboardScreen(
                            container = container,
                            onAddTransaction = { navController.navigate(Routes.form()) },
                            onViewAllTransactions = { navigateTopLevel(Routes.TRANSACTIONS) },
                            onOpenTransaction = { id -> navController.navigate(Routes.form(editId = id)) }
                        )
                    }
                    composable(Routes.TRANSACTIONS) {
                        TransactionsScreen(
                            container = container,
                            onAddTransaction = { navController.navigate(Routes.form()) },
                            onEditTransaction = { id -> navController.navigate(Routes.form(editId = id)) },
                            onDuplicateTransaction = { id -> navController.navigate(Routes.form(dupId = id)) }
                        )
                    }
                    composable(Routes.ANALYTICS) {
                        AnalyticsScreen(container = container)
                    }
                    composable(Routes.SETTINGS) {
                        SettingsScreen(
                            container = container,
                            onOpenCategories = { navController.navigate(Routes.CATEGORIES) },
                            onOpenBudgets = { navController.navigate(Routes.BUDGETS) },
                            onOpenExport = { navController.navigate(Routes.EXPORT) },
                            onOpenBackupRestore = { navController.navigate(Routes.BACKUP) }
                        )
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
