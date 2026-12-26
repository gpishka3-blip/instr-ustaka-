package com.ustaka.toolbox.bluetooth

import android.bluetooth.BluetoothAdapter
import android.bluetooth.BluetoothDevice
import android.bluetooth.BluetoothSocket
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.BufferedReader
import java.io.InputStreamReader
import java.io.OutputStream
import java.util.UUID

/** Basic Bluetooth Classic SPP ELM327 transport. Requires a paired adapter and BLUETOOTH_CONNECT permission. */
class Elm327Client {
    private var socket: BluetoothSocket? = null
    private val spp = UUID.fromString("00001101-0000-1000-8000-00805F9B34FB")

    suspend fun connect(device: BluetoothDevice) = withContext(Dispatchers.IO) {
        val candidate = device.createRfcommSocketToServiceRecord(spp)
        candidate.connect()
        socket = candidate
        send("ATZ")
        send("ATE0")
        send("ATL0")
        send("ATS0")
        send("ATH0")
    }

    suspend fun send(command: String): String = withContext(Dispatchers.IO) {
        val active = socket ?: error("Сначала подключи ELM327")
        val output: OutputStream = active.outputStream
        output.write((command.trim() + "\r").toByteArray(Charsets.US_ASCII))
        output.flush()
        val reader = BufferedReader(InputStreamReader(active.inputStream, Charsets.US_ASCII))
        val result = StringBuilder()
        val deadline = System.currentTimeMillis() + 3500
        while (System.currentTimeMillis() < deadline) {
            if (reader.ready()) {
                val ch = reader.read().toChar()
                if (ch == '>') break
                result.append(ch)
            } else Thread.sleep(30)
        }
        result.toString().trim()
    }

    fun close() { try { socket?.close() } catch (_: Exception) {}; socket = null }
}
