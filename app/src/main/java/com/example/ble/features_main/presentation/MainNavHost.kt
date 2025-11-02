package com.example.ble.features_main.presentation


import WelcomeScreen
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.ble.core.utils.Constants.Routes
import com.example.ble.feature_thermometer.presentaion.dashboard.DashboardNavHost
import com.example.ble.feature_thermometer.presentaion.dashboard.DashboardScreen

@Composable
fun MainNavHost(
    navController: NavHostController,
    isUserLoggedIn: Boolean,
    modifier: Modifier = Modifier
) {
    NavHost(
        navController = navController,
        startDestination = if (isUserLoggedIn) Routes.DASHBOARD_SCREEN else Routes.WELCOME_SCREEN,
        modifier = modifier
    ) {
        composable(Routes.DASHBOARD_SCREEN) {
            DashboardScreen(navController)
        }
        composable(Routes.WELCOME_SCREEN) {
            WelcomeScreen()
        }

        composable(Routes.DASHBOARD_SCREEN) {
            val dashboardNavController = rememberNavController()
            DashboardNavHost(navController = dashboardNavController)
        }
    }
}
