package com.example.ble.feature_thermometer.presentaion.scan.components

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.example.ble.R
import com.example.ble.core.presentation.components.AppButton

@Composable
fun ScanEmptyState(
    onRescanClicked: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = stringResource(R.string.no_devices_found),
            style = MaterialTheme.typography.bodyMedium
        )

        AppButton(
            text = stringResource(R.string.rescan),
            onClick = onRescanClicked,
            modifier = Modifier.padding(top = 16.dp)
        )
    }
}
