package com.example.ble.feature_thermometer.presentaion.dashboard

import androidx.compose.runtime.Composable
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import com.example.ble.core.utils.Constants
import com.example.ble.feature_thermometer.presentaion.device_detail.DeviceDetailScreen
import com.example.ble.feature_thermometer.presentaion.scan.ScanScreen


@Composable
fun DashboardNavHost(
    navController: NavHostController
) {
    NavHost(
        navController = navController,
        startDestination = Constants.Routes.DASHBOARD_SCREEN
    ) {
        composable(Constants.Routes.DASHBOARD_SCREEN) {
            DashboardScreen(navController = navController)
        }

        composable(Constants.Routes.SCAN_SCREEN) {
            ScanScreen(navController = navController)
        }

        composable(
            route = Constants.Routes.DEVICE_DETAIL_SCREEN + "/{${Constants.Routes.Args.DEVICE_ADDRESS}}",
            arguments = listOf(
                navArgument(Constants.Routes.Args.DEVICE_ADDRESS) {
                    type = NavType.StringType
                }
            )
        ) {
            DeviceDetailScreen(navController)
        }
    }
}
