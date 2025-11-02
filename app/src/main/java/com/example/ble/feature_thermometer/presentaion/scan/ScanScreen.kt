package com.example.ble.feature_thermometer.presentaion.scan

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavController
import com.example.ble.feature_thermometer.presentaion.scan.components.ScanBody
import com.example.ble.feature_thermometer.presentaion.scan.components.ScanBottomBar
import com.example.ble.feature_thermometer.presentaion.scan.components.ScanEmptyState
import com.example.ble.feature_thermometer.presentaion.scan.components.ScanErrorState
import com.example.ble.feature_thermometer.presentaion.scan.components.ScanTopBar

@Composable
fun ScanScreen(
    navController: NavController,
    viewModel: ScanViewModel = hiltViewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()

    Scaffold(
        topBar = { ScanTopBar(onBackClick = { navController.popBackStack() }) },
        bottomBar = {
            ScanBottomBar(
                onRescanClick = { viewModel.onEvent(ScanEvent.StartScan) }
            )
        }
    ) { padding ->
        Box(
            modifier = Modifier
                .padding(padding)
                .fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            when {
                state.error != null -> state.error?.let { error ->
                    ScanErrorState(
                        error = error,
                        onRetry = { viewModel.onEvent(ScanEvent.StartScan) }
                    )
                }

                state.devices.isNotEmpty() -> ScanBody(
                    state = state,
                    onEvent = viewModel::onEvent
                )

                else -> ScanEmptyState { viewModel.onEvent(ScanEvent.StartScan) }
            }
        }
    }
}
