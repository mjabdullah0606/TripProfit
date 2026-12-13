package com.tripprofit.app.presentation

import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.navigation.NavDestination
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.tripprofit.app.presentation.common.PermissionActions
import com.tripprofit.app.core.permission.PermissionState
import com.tripprofit.app.presentation.navigation.TopLevelDestination
import com.tripprofit.app.presentation.navigation.TripProfitNavHost
import com.tripprofit.app.presentation.navigation.navigateToTopLevel

/** Root composable: bottom navigation bar plus the navigation host. */
@Composable
fun TripProfitApp(
    permissionState: PermissionState,
    permissionActions: PermissionActions,
) {
    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentDestination = backStackEntry?.destination

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        // The navigation bar and each screen's top app bar handle their own system insets.
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        bottomBar = {
            TripProfitNavigationBar(
                currentDestination = currentDestination,
                onNavigate = { destination -> navController.navigateToTopLevel(destination) },
            )
        },
    ) { innerPadding ->
        TripProfitNavHost(
            navController = navController,
            permissionState = permissionState,
            permissionActions = permissionActions,
            // Mark the bar's height as consumed so imePadding() in screens only adds the remainder.
            modifier = Modifier
                .padding(innerPadding)
                .consumeWindowInsets(innerPadding),
        )
    }
}

@Composable
private fun TripProfitNavigationBar(
    currentDestination: NavDestination?,
    onNavigate: (TopLevelDestination) -> Unit,
) {
    NavigationBar {
        TopLevelDestination.entries.forEach { destination ->
            val selected = currentDestination
                ?.hierarchy
                ?.any { it.route == destination.route } == true
            NavigationBarItem(
                selected = selected,
                onClick = { onNavigate(destination) },
                icon = {
                    Icon(
                        imageVector = if (selected) destination.selectedIcon else destination.unselectedIcon,
                        contentDescription = null,
                    )
                },
                label = { Text(text = stringResource(destination.labelRes)) },
            )
        }
    }
}
