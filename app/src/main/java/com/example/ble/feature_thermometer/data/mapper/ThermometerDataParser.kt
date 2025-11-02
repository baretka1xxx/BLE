package com.example.ble.feature_thermometer.data.mapper

import com.example.ble.core.utils.Constants
import com.example.ble.feature_thermometer.domain.model.ConnectedDevice

object ThermometerDataParser {

    fun parseToConnectedDevice(
        deviceName: String?,
        deviceAddress: String,
        data: ByteArray
    ): ConnectedDevice {
        val temperature = parseTemperature(data)
        val humidity = parseHumidity(data)
        val batteryLevel = parseBatteryLevel(data)

        return ConnectedDevice(
            name = deviceName ?: "Unknown",
            address = deviceAddress,
            temperature = temperature,
            humidity = humidity,
            batteryLevel = batteryLevel,
            lastUpdated = System.currentTimeMillis()
        )
    }

    private fun parseTemperature(data: ByteArray): Float {
        val lowByte = data.getOrNull(0)?.toInt() ?: 0
        val highByte = data.getOrNull(1)?.toInt() ?: 0
        val rawTemperature = (highByte shl 8) or (lowByte and 0xFF)
        val signedTemperature = if (rawTemperature > 32767) rawTemperature - 65536 else rawTemperature
        return signedTemperature / 100f
    }

    private fun parseHumidity(data: ByteArray): Int {
        return data.getOrNull(2)?.toInt() ?: 0
    }

    private fun parseBatteryLevel(data: ByteArray): Int {
        val lowByte = data.getOrNull(3)?.toInt() ?: 0
        val highByte = data.getOrNull(4)?.toInt() ?: 0
        val batteryMv = ((highByte and 0xFF) shl 8) or (lowByte and 0xFF)
        return ((batteryMv - Constants.Ble.BATTERY_MIN_MV) * 100 /
                (Constants.Ble.BATTERY_MAX_MV - Constants.Ble.BATTERY_MIN_MV)).coerceIn(0, 100)
    }
}
