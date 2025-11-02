package com.example.ble.feature_thermometer.presentaion.dashboard

import com.example.ble.feature_thermometer.domain.model.BleDevice

sealed class DashboardUiEvent {
    data class NavigateToDeviceDetail(val device: BleDevice) : DashboardUiEvent()
    data object NavigateToScanScreen : DashboardUiEvent()
    data object RequestBluetoothPermissions : DashboardUiEvent()
}
