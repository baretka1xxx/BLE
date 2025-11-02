package com.example.ble.feature_thermometer.presentaion.device_detail.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ble.R
import com.example.ble.feature_thermometer.domain.model.ConnectedDevice
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale


@Composable
fun DeviceDetailBody(device: ConnectedDevice) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Text(
            text = stringResource(R.string.device_name, device.name),
            fontSize = 20.sp
        )
        Text(
            text = stringResource(R.string.device_address, device.address),
            fontSize = 16.sp
        )
        Text(
            text = stringResource(
                R.string.temperature,
                device.temperature?.let { "$it °C" } ?: stringResource(R.string.unknown)
            ),
            fontSize = 16.sp
        )
        Text(
            text = stringResource(
                R.string.humidity,
                device.humidity?.let { "$it %" } ?: stringResource(R.string.unknown)
            ),
            fontSize = 16.sp
        )
        Text(
            text = stringResource(
                R.string.battery,
                device.batteryLevel?.let { "$it %" } ?: stringResource(R.string.unknown)
            ),
            fontSize = 16.sp
        )
        Text(
            text = stringResource(
                R.string.last_updated,
                device.lastUpdated?.let {
                    SimpleDateFormat("HH:mm:ss", Locale.getDefault()).format(Date(it))
                } ?: stringResource(R.string.unknown)
            ),
            fontSize = 14.sp
        )
    }
}