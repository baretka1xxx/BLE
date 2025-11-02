package com.example.ble.feature_thermometer.presentaion.dashboard

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.ble.core.domain.BleResult
import com.example.ble.feature_thermometer.domain.model.BleDevice
import com.example.ble.feature_thermometer.domain.repository.BluetoothRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class DashboardViewModel @Inject constructor(
    private val bluetoothRepository: BluetoothRepository
) : ViewModel() {

    private val _state = MutableStateFlow(DashboardState())
    val state: StateFlow<DashboardState> = _state

    private val _uiEvent = MutableSharedFlow<DashboardUiEvent>()
    val uiEvent: SharedFlow<DashboardUiEvent> = _uiEvent

    init {
        loadConnectedDevices()
    }

    fun onEvent(event: DashboardEvent) {
        when (event) {
            is DashboardEvent.ScanClicked -> scan()
            is DashboardEvent.ReadData -> readDataFromDevice(event.device)
            is DashboardEvent.DisconnectDevice -> disconnectDevice(event.device)
            is DashboardEvent.PermissionsGranted -> onPermissionsGranted()
            is DashboardEvent.LoadConnectedDevices -> loadConnectedDevices()
        }
    }

    private fun loadConnectedDevices() {
        viewModelScope.launch {
            _state.value = DashboardState(isLoading = true)

            val result = bluetoothRepository.getConnectedDevices()

            _state.value = when (result) {
                is BleResult.Success ->  DashboardState(
                    isLoading = false,
                    connectedDevices = result.data
                )
                is BleResult.Error -> DashboardState(
                    isLoading = false,
                    connectedDevices = emptyList()
                )
            }
        }
    }

    private fun scan() {
        viewModelScope.launch {
            _uiEvent.emit(DashboardUiEvent.RequestBluetoothPermissions)
        }
    }

    private fun readDataFromDevice(device: BleDevice) {
        viewModelScope.launch {
            _uiEvent.emit(DashboardUiEvent.NavigateToDeviceDetail(device))
        }
    }

    private fun disconnectDevice(device: BleDevice) {
        viewModelScope.launch {
            bluetoothRepository.disconnectDevice(device.address)
            _state.value = _state.value.copy(
                connectedDevices = _state.value.connectedDevices.filter { it.address != device.address }
            )
            loadConnectedDevices()
        }
    }

    private fun onPermissionsGranted() {
        viewModelScope.launch {
            _uiEvent.emit(DashboardUiEvent.NavigateToScanScreen)
        }
    }
}
