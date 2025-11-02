package com.example.ble.feature_thermometer.presentaion.dashboard

import android.bluetooth.BluetoothAdapter
import android.bluetooth.BluetoothManager
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import androidx.activity.compose.ManagedActivityResultLauncher
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.ActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.core.content.ContextCompat
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavController
import com.example.ble.core.presentation.components.AppLoadingIndicator
import com.example.ble.core.utils.Constants
import com.example.ble.core.utils.Constants.Permissions.bluetoothPermissions
import com.example.ble.core.utils.Constants.Routes.deviceDetailRoute
import com.example.ble.feature_thermometer.presentaion.dashboard.components.DashboardBottomBar
import com.example.ble.feature_thermometer.presentaion.dashboard.components.DashboardEmptyState
import com.example.ble.feature_thermometer.presentaion.dashboard.components.DashboardScreenBody
import com.example.ble.feature_thermometer.presentaion.dashboard.components.DashboardTopBar
import kotlinx.coroutines.flow.collectLatest

@Composable
fun DashboardScreen(
    navController: NavController,
    viewModel: DashboardViewModel = hiltViewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val context = LocalContext.current

    // Launcher permissions
    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestMultiplePermissions()
    ) { grantedMap ->
        if (grantedMap.values.all { it }) {
            viewModel.onEvent(DashboardEvent.PermissionsGranted)
        }
    }

    // Launcher Bluetooth
    val enableBluetoothLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult()
    ) {
        val bluetoothManager = context.getSystemService(BluetoothManager::class.java)
        val bluetoothAdapter = bluetoothManager?.adapter
        if (bluetoothAdapter?.isEnabled == true) {
            viewModel.onEvent(DashboardEvent.PermissionsGranted)
        }
    }

    LaunchedEffect(Unit) {
        viewModel.onEvent(DashboardEvent.LoadConnectedDevices)

        viewModel.uiEvent.collectLatest { event ->
            when (event) {
                is DashboardUiEvent.NavigateToDeviceDetail -> {
                    navController.navigate(deviceDetailRoute(event.device.address))
                }

                is DashboardUiEvent.NavigateToScanScreen -> {
                    navController.navigate(Constants.Routes.SCAN_SCREEN)
                }

                is DashboardUiEvent.RequestBluetoothPermissions -> {
                    handlePermissions(
                        navController,
                        context,
                        permissionLauncher,
                        enableBluetoothLauncher
                    )
                }
            }
        }
    }

    Scaffold(
        topBar = { DashboardTopBar() },
        bottomBar = {
            DashboardBottomBar(
                onScanClick = { viewModel.onEvent(DashboardEvent.ScanClicked) }
            )
        }
    ) { padding ->
        Box(modifier = Modifier.padding(padding)) {
            when {
                state.connectedDevices.isNotEmpty() -> DashboardScreenBody(
                    state = state,
                    onEvent = viewModel::onEvent
                )

                state.isLoading -> AppLoadingIndicator()

                else -> DashboardEmptyState()
            }
        }
    }
}

private fun handlePermissions(
    navController: NavController,
    context: Context,
    permissionLauncher: ManagedActivityResultLauncher<Array<String>, Map<String, Boolean>>,
    enableBluetoothLauncher: ManagedActivityResultLauncher<Intent, ActivityResult>
) {
    val missingPermissions = bluetoothPermissions.filter { permission ->
        ContextCompat.checkSelfPermission(context, permission) != PackageManager.PERMISSION_GRANTED
    }

    val bluetoothManager = context.getSystemService(BluetoothManager::class.java)
    val bluetoothAdapter = bluetoothManager?.adapter

    when {
        missingPermissions.isNotEmpty() -> permissionLauncher.launch(missingPermissions.toTypedArray())
        bluetoothAdapter == null || !bluetoothAdapter.isEnabled -> {
            val enableBtIntent = Intent(BluetoothAdapter.ACTION_REQUEST_ENABLE)
            enableBluetoothLauncher.launch(enableBtIntent)
        }

        else -> navController.navigate(Constants.Routes.SCAN_SCREEN)
    }
}
