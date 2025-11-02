package com.example.ble.feature_thermometer.presentaion.scan

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.ble.core.domain.BleResult
import com.example.ble.feature_thermometer.domain.model.BleDevice
import com.example.ble.feature_thermometer.domain.model.ConnectedDevice
import com.example.ble.feature_thermometer.domain.repository.BluetoothRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class ScanViewModel @Inject constructor(
    private val bluetoothRepository: BluetoothRepository
) : ViewModel() {

    private val _state = MutableStateFlow(ScanState())
    val state: StateFlow<ScanState> = _state.asStateFlow()

    init {
        startScanBle()
    }

    fun onEvent(event: ScanEvent) {
        when (event) {
            is ScanEvent.StartScan -> startScanBle()
            is ScanEvent.ConnectDevice -> connectDevice(event.device)
            is ScanEvent.DisconnectDevice -> disconnectDevice(event.device)
        }
    }

    private fun startScanBle() {
        if (_state.value.isScanning) return

        _state.value = _state.value.copy(
            isScanning = true,
            devices = emptyList(),
            error = null
        )

        bluetoothRepository.scanDevices()
            .onEach { result ->
                when (result) {
                    is BleResult.Success -> {
                        val device = result.data
                        val currentDevices = _state.value.devices.toMutableList()

                        if (currentDevices.none { it.address == device.address }) {
                            currentDevices.add(device)
                        } else {
                            val updatedDevices = currentDevices.map {
                                if (it.address == device.address) it.copy(
                                    isConnected = device.isConnected
                                ) else it
                            }
                            currentDevices.clear()
                            currentDevices.addAll(updatedDevices)
                        }

                        _state.value = _state.value.copy(devices = currentDevices)
                    }

                    is BleResult.Error -> {
                        _state.value = _state.value.copy(
                            error = result.message
                        )
                    }
                }
            }
            .launchIn(viewModelScope)

        viewModelScope.launch {
            delay(10_000)
            bluetoothRepository.stopScan()
            _state.value = _state.value.copy(isScanning = false)
        }
    }

    private fun connectDevice(device: BleDevice) {
        viewModelScope.launch {
            bluetoothRepository.connectToDeviceFlow(device.address)
                .collect { connectedDevice: BleResult<ConnectedDevice> ->

                    when (connectedDevice) {
                        is BleResult.Success -> {
                            val currentDevices = _state.value.devices.toMutableList()
                            val updatedDevices = currentDevices.map {
                                if (it.address == connectedDevice.data.address) it.copy(
                                    isConnected = true
                                ) else it
                            }.toMutableList()

                            if (updatedDevices.none { it.address == connectedDevice.data.address }) {
                                updatedDevices.add(
                                    BleDevice(
                                        name = connectedDevice.data.name,
                                        address = connectedDevice.data.address,
                                        rssi = 0,
                                        isConnected = true
                                    )
                                )
                            }

                            _state.value = _state.value.copy(devices = updatedDevices)
                        }

                        is BleResult.Error -> {
                            _state.value = _state.value.copy(error = connectedDevice.message)
                        }
                    }
                }
        }
    }

    private fun disconnectDevice(device: BleDevice) {
        viewModelScope.launch {
            bluetoothRepository.disconnectDevice(device.address)

            val updatedDevices = _state.value.devices.map {
                if (it.address == device.address) it.copy(isConnected = false)
                else it
            }
            _state.value = _state.value.copy(devices = updatedDevices)
        }
    }
}
