package com.example.ble.feature_thermometer.presentaion.dashboard.components

import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import com.example.ble.R
import com.example.ble.core.presentation.components.AppActionBar

@Composable
fun DashboardTopBar() {
    AppActionBar(
        title = stringResource(R.string.connected_devices),
    )
}
