package com.example.ble.feature_thermometer.data.repository

import com.example.ble.R
import com.example.ble.core.domain.BleResult
import com.example.ble.core.presentation.UiText
import com.example.ble.feature_thermometer.data.service.BluetoothService
import com.example.ble.feature_thermometer.domain.model.BleDevice
import com.example.ble.feature_thermometer.domain.model.ConnectedDevice
import com.example.ble.feature_thermometer.domain.repository.BluetoothRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch

class BluetoothRepositoryImpl(
    private val bluetoothService: BluetoothService
) : BluetoothRepository {

    override fun scanDevices(): Flow<BleResult<BleDevice>> =
        bluetoothService.scanDevices()
            .catch {
                emit(BleResult.Error(UiText.StringResource(R.string.unknown_error)))
            }


    override fun stopScan() {
        bluetoothService.stopScan()
    }

    override suspend fun getConnectedDevices(): BleResult<List<BleDevice>> {
        return bluetoothService.getConnectedDevices()
    }

    override suspend fun connectToDevice(address: String): BleResult<Unit> {
        return bluetoothService.connectToDevice(address = address)
    }

    override suspend fun disconnectDevice(address: String): BleResult<Unit> {
        return bluetoothService.disconnectDevice(address)
    }

    override fun connectToDeviceFlow(address: String): Flow<BleResult<ConnectedDevice>> =
        bluetoothService.connectToDeviceFlow(address)
            .catch {
                emit(BleResult.Error(UiText.StringResource(R.string.unknown_error)))
            }
}
