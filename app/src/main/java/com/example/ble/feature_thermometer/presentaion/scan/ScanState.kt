package com.example.ble.feature_thermometer.presentaion.scan

import com.example.ble.core.presentation.UiText
import com.example.ble.feature_thermometer.domain.model.BleDevice

data class ScanState(
    val isScanning: Boolean = false,
    val devices: List<BleDevice> = emptyList(),
    val error: UiText? = null
)
