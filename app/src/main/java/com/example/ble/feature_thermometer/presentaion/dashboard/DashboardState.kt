package com.example.ble.feature_thermometer.presentaion.dashboard

import com.example.ble.feature_thermometer.domain.model.BleDevice


data class DashboardState(
    val connectedDevices: List<BleDevice> = emptyList(),
    val isLoading: Boolean = true
)
