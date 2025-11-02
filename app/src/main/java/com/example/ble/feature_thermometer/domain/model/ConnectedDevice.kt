package com.example.ble.feature_thermometer.domain.model

data class ConnectedDevice(
    val name: String,
    val address: String,
    val temperature: Float?,
    val humidity: Int?,
    val batteryLevel: Int?,
    val lastUpdated: Long? = null
)
