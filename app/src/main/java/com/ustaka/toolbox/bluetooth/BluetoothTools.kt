package com.ustaka.toolbox.bluetooth

import android.annotation.SuppressLint
import android.bluetooth.BluetoothAdapter
import android.bluetooth.BluetoothDevice
import android.bluetooth.BluetoothManager
import android.content.Context
import android.os.Build

object BluetoothTools {
    @SuppressLint("MissingPermission")
    fun pairedDevices(context: Context): List<String> {
        val manager = context.getSystemService(Context.BLUETOOTH_SERVICE) as BluetoothManager
        val adapter: BluetoothAdapter = manager.adapter ?: return emptyList()
        if (!adapter.isEnabled) return listOf("Bluetooth выключен")
        return adapter.bondedDevices.orEmpty().map { device: BluetoothDevice ->
            val name = if (Build.VERSION.SDK_INT >= 31) device.name ?: "Без имени" else device.name ?: "Без имени"
            "$name (${device.address})"
        }.sorted()
    }
}
