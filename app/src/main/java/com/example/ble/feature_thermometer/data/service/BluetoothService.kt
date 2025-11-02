package com.example.ble.feature_thermometer.data.service

import android.Manifest
import android.bluetooth.BluetoothAdapter
import android.bluetooth.BluetoothGatt
import android.bluetooth.BluetoothGattCallback
import android.bluetooth.BluetoothGattCharacteristic
import android.bluetooth.BluetoothGattDescriptor
import android.bluetooth.BluetoothProfile
import android.bluetooth.le.ScanCallback
import android.bluetooth.le.ScanResult
import android.bluetooth.le.ScanSettings
import android.content.Context
import android.content.pm.PackageManager
import androidx.core.content.ContextCompat
import com.example.ble.R
import com.example.ble.core.domain.BleResult
import com.example.ble.core.presentation.UiText
import com.example.ble.core.utils.Constants
import com.example.ble.feature_thermometer.data.mapper.ThermometerDataParser
import com.example.ble.feature_thermometer.domain.model.BleDevice
import com.example.ble.feature_thermometer.domain.model.ConnectedDevice
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import javax.inject.Inject

@Suppress("MissingPermission")
class BluetoothService @Inject constructor(
    @ApplicationContext private val context: Context,
    private val bluetoothAdapter: BluetoothAdapter
) {

    private val activeGattConnections = mutableMapOf<String, BluetoothGatt>()
    private var bleScanCallback: ScanCallback? = null

    private fun hasPermissions(): Boolean {
        return ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.BLUETOOTH_SCAN
        ) == PackageManager.PERMISSION_GRANTED &&
                ContextCompat.checkSelfPermission(
                    context,
                    Manifest.permission.BLUETOOTH_CONNECT
                ) == PackageManager.PERMISSION_GRANTED
    }

    fun scanDevices(): Flow<BleResult<BleDevice>> = callbackFlow {
        if (!hasPermissions()) {
            trySend(BleResult.Error(UiText.StringResource(R.string.error_missing_permissions)))
            return@callbackFlow
        }

        if (!bluetoothAdapter.isEnabled) {
            trySend(BleResult.Error(UiText.StringResource(R.string.error_bluetooth_disabled)))
            return@callbackFlow
        }

        val scanner = bluetoothAdapter.bluetoothLeScanner
        if (scanner == null) {
            trySend(BleResult.Error(UiText.StringResource(R.string.error_ble_scanner_not_available)))
            return@callbackFlow
        }

        val scanCallback = object : ScanCallback() {
            override fun onScanResult(callbackType: Int, result: ScanResult) {
                val device = result.device
                val rssi = result.rssi
                val isConnected = activeGattConnections.containsKey(device.address)
                trySend(
                    BleResult.Success(
                        BleDevice(
                            name = device.name ?: "",
                            address = device.address,
                            rssi = rssi,
                            isConnected = isConnected
                        )
                    )
                )
            }

            override fun onBatchScanResults(results: List<ScanResult>) {
                results.forEach { result ->
                    val device = result.device
                    val rssi = result.rssi
                    val isConnected = activeGattConnections.containsKey(device.address)
                    trySend(
                        BleResult.Success(
                            BleDevice(
                                name = device.name ?: "",
                                address = device.address,
                                rssi = rssi,
                                isConnected = isConnected
                            )
                        )
                    )
                }
            }

            override fun onScanFailed(errorCode: Int) {
                trySend(
                    BleResult.Error(
                        UiText.StringResource(
                            R.string.error_ble_scan_failed_code,
                            listOf(errorCode)
                        )
                    )
                )
            }
        }

        bleScanCallback = scanCallback
        val scanSettings = ScanSettings.Builder()
            .setScanMode(ScanSettings.SCAN_MODE_LOW_LATENCY)
            .build()
        scanner.startScan(null, scanSettings, scanCallback)

        awaitClose { stopScan() }
    }

    fun stopScan() {
        bleScanCallback?.let { callback ->
            bluetoothAdapter.bluetoothLeScanner?.stopScan(callback)
            bleScanCallback = null
        }
    }

    fun getConnectedDevices(): BleResult<List<BleDevice>> {
        return try {
            val devices = activeGattConnections.values.map { gatt ->
                BleDevice(
                    name = gatt.device.name ?: "",
                    address = gatt.device.address,
                    rssi = 0,
                    isConnected = true
                )
            }
            BleResult.Success(devices)
        } catch (e: Exception) {
            BleResult.Error(UiText.StringOrResource(e.message, R.string.error_ble_scan_failed_code))
        }
    }

    fun connectToDevice(address: String): BleResult<Unit> {
        return try {
            val device = bluetoothAdapter.getRemoteDevice(address)
            device.connectGatt(context.applicationContext, false, object : BluetoothGattCallback() {
                override fun onConnectionStateChange(
                    gatt: BluetoothGatt,
                    status: Int,
                    newState: Int
                ) {
                    if (status == BluetoothGatt.GATT_SUCCESS && newState == BluetoothProfile.STATE_CONNECTED) {
                        activeGattConnections[address] = gatt
                        gatt.discoverServices()
                    } else if (newState == BluetoothProfile.STATE_DISCONNECTED) {
                        activeGattConnections.remove(address)
                    }
                }
            })
            BleResult.Success(Unit)
        } catch (e: Exception) {
            BleResult.Error(
                UiText.StringOrResource(
                    value = e.message,
                    resId = R.string.error_ble_connection_failed
                )
            )
        }
    }

    fun disconnectDevice(address: String): BleResult<Unit> {
        return try {
            val gatt = activeGattConnections[address] ?: return BleResult.Success(Unit)
            gatt.disconnect()
            gatt.close()
            activeGattConnections.remove(address)
            BleResult.Success(Unit)
        } catch (e: Exception) {
            BleResult.Error(
                UiText.StringOrResource(
                    value = e.message,
                    resId = R.string.error_ble_disconnection_failed
                )
            )
        }
    }

    fun connectToDeviceFlow(address: String): Flow<BleResult<ConnectedDevice>> = callbackFlow {
        if (!hasPermissions()) {
            trySend(BleResult.Error(UiText.StringResource(R.string.error_missing_permissions)))
            return@callbackFlow
        }

        if (!bluetoothAdapter.isEnabled) {
            trySend(BleResult.Error(UiText.StringResource(R.string.error_bluetooth_disabled)))
            return@callbackFlow
        }

        val device = bluetoothAdapter.getRemoteDevice(address)

        device.connectGatt(context.applicationContext, false, object : BluetoothGattCallback() {

            override fun onConnectionStateChange(gatt: BluetoothGatt, status: Int, newState: Int) {
                when {
                    status == BluetoothGatt.GATT_SUCCESS && newState == BluetoothProfile.STATE_CONNECTED -> {
                        activeGattConnections[address] = gatt
                        gatt.discoverServices()
                    }

                    newState == BluetoothProfile.STATE_DISCONNECTED -> {
                        activeGattConnections.remove(address)
                        trySend(
                            BleResult.Success(
                                ConnectedDevice(
                                    name = gatt.device.name ?: "",
                                    address = gatt.device.address,
                                    temperature = null,
                                    humidity = null,
                                    batteryLevel = null,
                                    lastUpdated = System.currentTimeMillis()
                                )
                            )
                        )
                    }
                }
            }

            override fun onServicesDiscovered(gatt: BluetoothGatt, status: Int) {
                if (status == BluetoothGatt.GATT_SUCCESS) {
                    gatt.services.forEach { service ->
                        service.characteristics.forEach { char ->
                            gatt.setCharacteristicNotification(char, true)
                            char.getDescriptor(Constants.Ble.CHARACTERISTIC_CONFIG_UUID)
                                ?.let { descriptor ->
                                    gatt.writeDescriptor(
                                        descriptor,
                                        BluetoothGattDescriptor.ENABLE_NOTIFICATION_VALUE
                                    )
                                }
                        }
                    }
                }
            }

            override fun onCharacteristicChanged(
                gatt: BluetoothGatt,
                characteristic: BluetoothGattCharacteristic
            ) {
                val data = characteristic.value ?: byteArrayOf()
                val device = ThermometerDataParser.parseToConnectedDevice(
                    deviceName = gatt.device.name ?: "",
                    deviceAddress = gatt.device.address,
                    data = data
                )
                trySend(BleResult.Success(device))
            }

            override fun onCharacteristicRead(
                gatt: BluetoothGatt,
                characteristic: BluetoothGattCharacteristic,
                status: Int
            ) {
                if (status == BluetoothGatt.GATT_SUCCESS) {
                    val data = characteristic.value ?: byteArrayOf()
                    val device = ThermometerDataParser.parseToConnectedDevice(
                        deviceName = gatt.device.name ?: "",
                        deviceAddress = gatt.device.address,
                        data = data
                    )
                    trySend(BleResult.Success(device))
                }
            }
        })

        awaitClose { }
    }
}
