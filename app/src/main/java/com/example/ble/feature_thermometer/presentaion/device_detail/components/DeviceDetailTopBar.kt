package com.example.ble.feature_thermometer.presentaion.device_detail.components

import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import com.example.ble.R
import com.example.ble.core.presentation.components.AppActionBar

@Composable
fun DeviceDetailTopBar(onBackClick: () -> Unit) {
    AppActionBar(
        title = stringResource(R.string.device_detail),
        onBackClick = onBackClick
    )
}