package com.example.ble.feature_thermometer.presentaion.scan.components

import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import com.example.ble.R
import com.example.ble.core.presentation.components.AppActionBar

@Composable
fun ScanTopBar(onBackClick: () -> Unit) {
    AppActionBar(
        title = stringResource(R.string.scan_devices),
        onBackClick = onBackClick
    )
}
