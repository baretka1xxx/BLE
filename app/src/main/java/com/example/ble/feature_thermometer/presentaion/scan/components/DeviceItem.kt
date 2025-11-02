package com.example.ble.feature_thermometer.presentaion.scan.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.DialogProperties
import com.example.ble.R
import com.example.ble.core.utils.signalStrengthLabel
import com.example.ble.feature_thermometer.domain.model.BleDevice

@Composable
fun DeviceItem(
    device: BleDevice,
    onConnectClick: (BleDevice) -> Unit,
    onDisconnectClick: (BleDevice) -> Unit
) {
    var showDialog by remember { mutableStateOf(false) }

    val displayName = device.name.ifBlank { stringResource(R.string.unknown) }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { showDialog = true },
        shape = MaterialTheme.shapes.medium,
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(displayName, style = MaterialTheme.typography.titleMedium)
            Text(device.address, style = MaterialTheme.typography.bodySmall)
            Text(
                text = stringResource(
                    R.string.signal,
                    stringResource(device.signalStrengthLabel())
                ),
                style = MaterialTheme.typography.bodySmall
            )

            Text(
                text = if (device.isConnected)
                    stringResource(R.string.connected)
                else
                    stringResource(R.string.not_connected),
                style = MaterialTheme.typography.bodySmall
            )
        }
    }

    if (showDialog) {
        AlertDialog(
            onDismissRequest = { showDialog = false },
            title = { Text(stringResource(R.string.device_options_title)) },
            text = {
                Text(
                    text = if (device.isConnected)
                        stringResource(R.string.disconnect_question, displayName)
                    else
                        stringResource(R.string.connect_question, displayName)
                )
            },
            confirmButton = {
                Button(onClick = {
                    if (device.isConnected) {
                        onDisconnectClick(device)
                    } else {
                        onConnectClick(device)
                    }
                    showDialog = false
                }) {
                    Text(
                        text = if (device.isConnected)
                            stringResource(R.string.disconnect)
                        else
                            stringResource(R.string.connect)
                    )
                }
            },
            dismissButton = {
                Button(onClick = { showDialog = false }) {
                    Text(stringResource(R.string.cancel))
                }
            },
            properties = DialogProperties(dismissOnClickOutside = true)
        )
    }
}
