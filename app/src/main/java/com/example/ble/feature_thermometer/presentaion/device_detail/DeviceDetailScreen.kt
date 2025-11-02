package com.example.ble.feature_thermometer.presentaion.device_detail

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavController
import com.example.ble.core.presentation.components.AppLoadingIndicator
import com.example.ble.feature_thermometer.presentaion.device_detail.components.DeviceDetailBody
import com.example.ble.feature_thermometer.presentaion.device_detail.components.DeviceDetailEmptyState
import com.example.ble.feature_thermometer.presentaion.device_detail.components.DeviceDetailErrorState
import com.example.ble.feature_thermometer.presentaion.device_detail.components.DeviceDetailTopBar

@Composable
fun DeviceDetailScreen(
    navController: NavController,
    viewModel: DeviceDetailViewModel = hiltViewModel()
) {
    val state by viewModel.state.collectAsStateWithLifecycle()

    Scaffold(
        topBar = { DeviceDetailTopBar(onBackClick = { navController.popBackStack() }) },
    ) { padding ->
        Box(modifier = Modifier.padding(padding).fillMaxSize()) {
            when {
                state.isLoading -> AppLoadingIndicator()

                state.error != null -> state.error?.let { error ->
                    DeviceDetailErrorState(error = error)
                }

                state.deviceDetail != null -> state.deviceDetail?.let { device ->
                    DeviceDetailBody(device = device)
                }

                else -> DeviceDetailEmptyState()
            }
        }
    }
}