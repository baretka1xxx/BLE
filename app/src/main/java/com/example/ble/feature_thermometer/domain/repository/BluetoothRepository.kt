package com.example.ble.feature_thermometer.domain.repository

import com.example.ble.core.domain.BleResult
import com.example.ble.feature_thermometer.domain.model.BleDevice
import com.example.ble.feature_thermometer.domain.model.ConnectedDevice
import kotlinx.coroutines.flow.Flow

interface BluetoothRepository {

    fun scanDevices(): Flow<BleResult<BleDevice>>

    fun stopScan()

    suspend fun getConnectedDevices(): BleResult<List<BleDevice>>

    suspend fun connectToDevice(address: String): BleResult<Unit>

    suspend fun disconnectDevice(address: String): BleResult<Unit>

    fun connectToDeviceFlow(address: String): Flow<BleResult<ConnectedDevice>>
}
