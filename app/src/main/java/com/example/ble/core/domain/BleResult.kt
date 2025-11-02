package com.example.ble.core.domain

import com.example.ble.core.presentation.UiText

sealed class BleResult<out T> {
    data class Success<T>(val data: T) : BleResult<T>()
    data class Error(val message: UiText) : BleResult<Nothing>()
}
