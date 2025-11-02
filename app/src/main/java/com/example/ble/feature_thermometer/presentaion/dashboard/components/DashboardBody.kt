package com.example.ble.feature_thermometer.presentaion.dashboard.components

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.ble.feature_thermometer.domain.model.BleDevice
import com.example.ble.feature_thermometer.presentaion.dashboard.DashboardEvent
import com.example.ble.feature_thermometer.presentaion.dashboard.DashboardState

@Composable
fun DashboardScreenBody(
    state: DashboardState,
    onEvent: (DashboardEvent) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp, vertical = 16.dp)
    ) {
        LazyColumn(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
        ) {
            items(state.connectedDevices) { connectedDevice: BleDevice ->
                ConnectedDeviceItem(
                    device = connectedDevice,
                    onReadData = { device ->
                        onEvent(DashboardEvent.ReadData(device))
                    },
                    onDisconnect = { device ->
                        onEvent(DashboardEvent.DisconnectDevice(device))
                    },
                )

                Spacer(modifier = Modifier.height(8.dp))
            }
        }
    }
}
