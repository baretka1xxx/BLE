package com.example.ble.feature_thermometer.domain.model

data class BleDevice(
    val name: String,
    val address: String,
    val rssi: Int,
    val isConnected: Boolean = false
)
