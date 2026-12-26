package com.ustaka.toolbox.bluetooth

import android.annotation.SuppressLint
import android.bluetooth.BluetoothAdapter
import android.bluetooth.BluetoothDevice
import android.bluetooth.BluetoothManager
import android.content.Context

data class PairedDevice(
    val name: String,
    val address: String,
    val device: BluetoothDevice,
    val isLikelyObd: Boolean
)

enum class BluetoothState {
    UNAVAILABLE,
    DISABLED,
    READY
}

data class BluetoothScanResult(
    val state: BluetoothState,
    val devices: List<PairedDevice>
)

object BluetoothTools {
    private val obdHints = listOf("obd", "elm", "vlink", "vgate", "konnwei", "carista", "viecar")

    @SuppressLint("MissingPermission")
    fun pairedDevices(context: Context): BluetoothScanResult {
        val manager = context.getSystemService(Context.BLUETOOTH_SERVICE) as? BluetoothManager
        val adapter: BluetoothAdapter = manager?.adapter ?: return BluetoothScanResult(BluetoothState.UNAVAILABLE, emptyList())
        if (!adapter.isEnabled) return BluetoothScanResult(BluetoothState.DISABLED, emptyList())

        val list = adapter.bondedDevices.orEmpty().map { device ->
            val safeName = try { device.name } catch (_: SecurityException) { null } ?: "Без имени"
            val lower = safeName.lowercase()
            PairedDevice(
                name = safeName,
                address = device.address,
                device = device,
                isLikelyObd = obdHints.any { lower.contains(it) }
            )
        }.sortedWith(compareByDescending<PairedDevice> { it.isLikelyObd }.thenBy { it.name })

        return BluetoothScanResult(BluetoothState.READY, list)
    }
}
