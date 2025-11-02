package com.example.ble.feature_thermometer.presentaion.dashboard

import com.example.ble.feature_thermometer.domain.model.BleDevice

sealed class DashboardEvent {
    object ScanClicked : DashboardEvent()
    data class ReadData(val device: BleDevice) : DashboardEvent()
    data class DisconnectDevice(val device: BleDevice) : DashboardEvent()
    object PermissionsGranted : DashboardEvent()
    object LoadConnectedDevices : DashboardEvent()
}
