package com.example.ble.core.utils

import android.Manifest
import java.util.UUID

class Constants {
    object Routes {
        const val DASHBOARD_SCREEN = "dashboard_screen"
        const val WELCOME_SCREEN = "welcome_screen"
        const val SCAN_SCREEN = "scan_screen"
        const val DEVICE_DETAIL_SCREEN = "device_detail_screen"

        object Args {
            const val DEVICE_ADDRESS = "deviceAddress"
        }

        fun deviceDetailRoute(deviceAddress: String) = "$DEVICE_DETAIL_SCREEN/$deviceAddress"
    }

    object Permissions {
        val bluetoothPermissions = arrayOf(
            Manifest.permission.BLUETOOTH_SCAN,
            Manifest.permission.BLUETOOTH_CONNECT
        )
    }

    object Ble {
        val CHARACTERISTIC_CONFIG_UUID: UUID =
            UUID.fromString("00002902-0000-1000-8000-00805f9b34fb")

        const val BATTERY_MIN_MV = 2200
        const val BATTERY_MAX_MV = 3000
    }
}
