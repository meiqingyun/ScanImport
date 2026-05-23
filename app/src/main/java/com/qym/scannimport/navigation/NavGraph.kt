package com.qym.scannimport.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.qym.scannimport.ui.screens.connection.ConnectionScreen
import com.qym.scannimport.ui.screens.scan.ScanScreen
import com.qym.scannimport.ui.screens.history.HistoryScreen
import com.qym.scannimport.ui.screens.search.SearchScreen

sealed class Screen(val route: String) {
    object Connection : Screen("connection")
    object Scan : Screen("scan")
    object History : Screen("history")
    object Search : Screen("search")
}

@Composable
fun NavGraph(
    navController: NavHostController = rememberNavController()
) {
    NavHost(
        navController = navController,
        startDestination = Screen.Connection.route
    ) {
        composable(Screen.Connection.route) {
            ConnectionScreen(
                onConnected = {
                    navController.navigate(Screen.Scan.route) {
                        popUpTo(Screen.Connection.route) { inclusive = true }
                    }
                }
            )
        }

        composable(Screen.Scan.route) {
            ScanScreen(
                onNavigateToHistory = { navController.navigate(Screen.History.route) },
                onNavigateToSearch = { navController.navigate(Screen.Search.route) }
            )
        }

        composable(Screen.History.route) {
            HistoryScreen(
                onBack = { navController.popBackStack() }
            )
        }

        composable(Screen.Search.route) {
            SearchScreen(
                onBack = { navController.popBackStack() }
            )
        }
    }
}
