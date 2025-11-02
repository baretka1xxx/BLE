package com.example.ble.core.utils

import androidx.annotation.StringRes
import com.example.ble.R
import com.example.ble.feature_thermometer.domain.model.BleDevice

@StringRes
fun BleDevice.signalStrengthLabel(): Int {
    return when {
        rssi >= -50 -> R.string.signal_excellent
        rssi in -60..-51 -> R.string.signal_good
        rssi in -70..-61 -> R.string.signal_fair
        rssi in -80..-71 -> R.string.signal_weak
        else -> R.string.signal_very_weak
    }
}
