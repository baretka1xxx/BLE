package com.example.ble.feature_thermometer.presentaion.scan.components

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.example.ble.R
import com.example.ble.core.presentation.components.AppButton

@Composable
fun ScanBottomBar(
    onRescanClick: () -> Unit
) {
    AppButton(
        text = stringResource(R.string.rescan),
        onClick = onRescanClick,
        modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp)
    )
}
