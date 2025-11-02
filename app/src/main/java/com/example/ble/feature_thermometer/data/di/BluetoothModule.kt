package com.example.ble.feature_thermometer.data.di

import android.bluetooth.BluetoothAdapter
import android.bluetooth.BluetoothManager
import android.content.Context
import com.example.ble.feature_thermometer.data.repository.BluetoothRepositoryImpl
import com.example.ble.feature_thermometer.data.service.BluetoothService
import com.example.ble.feature_thermometer.domain.repository.BluetoothRepository
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object BluetoothModule {

    @Provides
    @Singleton
    fun provideBluetoothManager(
        @ApplicationContext context: Context
    ): BluetoothManager = context.getSystemService(BluetoothManager::class.java)

    @Provides
    @Singleton
    fun provideBluetoothAdapter(
        @ApplicationContext context: Context
    ): BluetoothAdapter {
        val adapter = context.getSystemService(BluetoothManager::class.java).adapter
        return adapter
    }

    @Provides
    @Singleton
    fun provideBluetoothService(
        @ApplicationContext context: Context,
        bluetoothAdapter: BluetoothAdapter
    ): BluetoothService = BluetoothService(context, bluetoothAdapter)

    @Provides
    @Singleton
    fun provideBluetoothRepository(
        bluetoothService: BluetoothService
    ): BluetoothRepository = BluetoothRepositoryImpl(bluetoothService)
}
