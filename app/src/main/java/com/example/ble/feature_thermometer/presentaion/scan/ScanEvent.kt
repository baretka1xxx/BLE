package com.example.ble.feature_thermometer.presentaion.scan

import com.example.ble.feature_thermometer.domain.model.BleDevice

sealed class ScanEvent {
    object StartScan : ScanEvent()
    data class ConnectDevice(val device: BleDevice) : ScanEvent()
    data class DisconnectDevice(val device: BleDevice) : ScanEvent()
}
