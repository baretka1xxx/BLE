package com.example.ble.feature_thermometer.presentaion.device_detail

import com.example.ble.core.presentation.UiText
import com.example.ble.feature_thermometer.domain.model.ConnectedDevice

data class DeviceDetailState(
    val isLoading: Boolean = true,
    val deviceDetail: ConnectedDevice? = null,
    val error: UiText? = null
)
