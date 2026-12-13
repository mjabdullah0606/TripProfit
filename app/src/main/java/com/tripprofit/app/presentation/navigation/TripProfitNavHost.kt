package com.tripprofit.app.presentation.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Modifier
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import com.tripprofit.app.presentation.common.PermissionActions
import com.tripprofit.app.core.permission.PermissionState
import com.tripprofit.app.presentation.history.HistoryScreen
import com.tripprofit.app.presentation.home.HomeScreen
import com.tripprofit.app.presentation.settings.SettingsScreen

/** Navigation graph for the three top-level screens. */
@Composable
fun TripProfitNavHost(
    navController: NavHostController,
    permissionState: PermissionState,
    permissionActions: PermissionActions,
    modifier: Modifier = Modifier,
) {
    // NavHost rebuilds its graph whenever the builder lambda changes. Reading the permission
    // snapshot through State keeps the lambda stable while the screens still see fresh values.
    val currentPermissionState by rememberUpdatedState(permissionState)

    NavHost(
        navController = navController,
        startDestination = TopLevelDestination.Home.route,
        modifier = modifier,
    ) {
        composable(TopLevelDestination.Home.route) {
            HomeScreen(
                permissionState = currentPermissionState,
                permissionActions = permissionActions,
                onOpenSettings = {
                    navController.navigateToTopLevel(TopLevelDestination.Settings)
                },
            )
        }
        composable(TopLevelDestination.History.route) {
            HistoryScreen()
        }
        composable(TopLevelDestination.Settings.route) {
            SettingsScreen(
                permissionState = currentPermissionState,
                permissionActions = permissionActions,
            )
        }
    }
}
