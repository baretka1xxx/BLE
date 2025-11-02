package com.example.ble.feature_thermometer.presentaion.device_detail

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.ble.core.domain.BleResult
import com.example.ble.core.utils.Constants
import com.example.ble.feature_thermometer.domain.model.ConnectedDevice
import com.example.ble.feature_thermometer.domain.repository.BluetoothRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class DeviceDetailViewModel @Inject constructor(
    private val bluetoothRepository: BluetoothRepository,
    savedStateHandle: SavedStateHandle
) : ViewModel() {

    private val _state = MutableStateFlow(DeviceDetailState())
    val state: StateFlow<DeviceDetailState> = _state

    private var currentDeviceAddress: String? = null

    init {
        savedStateHandle.get<String>(Constants.Routes.Args.DEVICE_ADDRESS)?.let { address ->
            startMonitoringDevice(address)
        }
    }

    fun startMonitoringDevice(address: String) {
        currentDeviceAddress = address
        _state.value = _state.value.copy(isLoading = true, error = null)

        viewModelScope.launch {
            bluetoothRepository.connectToDeviceFlow(address).collect { result ->
                when (result) {
                    is BleResult.Success -> {
                        val deviceUpdate = result.data

                        val current = _state.value.deviceDetail ?: ConnectedDevice(
                            name = deviceUpdate.name,
                            address = deviceUpdate.address,
                            temperature = null,
                            humidity = null,
                            batteryLevel = null,
                            lastUpdated = System.currentTimeMillis()
                        )

                        val newDevice = current.copy(
                            temperature = deviceUpdate.temperature ?: current.temperature,
                            humidity = deviceUpdate.humidity ?: current.humidity,
                            batteryLevel = deviceUpdate.batteryLevel ?: current.batteryLevel,
                            lastUpdated = System.currentTimeMillis()
                        )

                        _state.value = _state.value.copy(
                            isLoading = false,
                            deviceDetail = newDevice,
                            error = null
                        )
                    }
                    is BleResult.Error -> {
                        _state.value = _state.value.copy(
                            isLoading = false,
                            error = result.message
                        )
                    }
                }
            }
        }
    }
}
