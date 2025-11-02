package com.example.ble.feature_thermometer.presentaion.scan.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.ble.feature_thermometer.presentaion.scan.ScanEvent
import com.example.ble.feature_thermometer.presentaion.scan.ScanState

@Composable
fun ScanBody(
    state: ScanState,
    onEvent: (ScanEvent) -> Unit
) {
    Column(modifier = Modifier.fillMaxSize()) {
        if (state.isScanning) {
            ScanningIndicator()
        }

        LazyColumn(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
            contentPadding = PaddingValues(vertical = 8.dp)
        ) {
            items(state.devices) { device ->
                DeviceItem(
                    device = device,
                    onConnectClick = { selectedDevice ->
                        onEvent(ScanEvent.ConnectDevice(selectedDevice))
                    },
                    onDisconnectClick = { selectedDevice ->
                        onEvent(ScanEvent.DisconnectDevice(selectedDevice))
                    }
                )
            }
        }
    }
}
