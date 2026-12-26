package com.ustaka.toolbox.bluetooth

import android.annotation.SuppressLint
import android.bluetooth.BluetoothDevice
import android.bluetooth.BluetoothManager
import android.bluetooth.BluetoothSocket
import android.content.Context
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.InputStream
import java.io.OutputStream
import java.util.UUID

/**
 * Improved Bluetooth Classic SPP ELM327 transport.
 * Reuses raw InputStream reading (avoiding BufferedReader byte loss between commands)
 * and cancels Bluetooth discovery before RFCOMM connect.
 */
class Elm327Client {
    private var socket: BluetoothSocket? = null
    private var input: InputStream? = null
    private var output: OutputStream? = null
    private val sppUuid = UUID.fromString("00001101-0000-1000-8000-00805F9B34FB")

    val isConnected: Boolean get() = socket?.isConnected == true

    @SuppressLint("MissingPermission")
    suspend fun connect(context: Context, device: BluetoothDevice): String = withContext(Dispatchers.IO) {
        close()
        val adapter = (context.getSystemService(Context.BLUETOOTH_SERVICE) as? BluetoothManager)?.adapter
        try { adapter?.cancelDiscovery() } catch (_: SecurityException) {}

        val candidate = device.createRfcommSocketToServiceRecord(sppUuid)
        candidate.connect()
        socket = candidate
        input = candidate.inputStream
        output = candidate.outputStream

        val reset = send("ATZ", timeoutMs = 4000)
        send("ATE0")
        send("ATL0")
        send("ATS0")
        send("ATH0")
        send("ATSP0")
        reset.ifBlank { "ELM327 подключён" }
    }

    suspend fun send(command: String, timeoutMs: Long = 3500L): String = withContext(Dispatchers.IO) {
        val out = output ?: error("Сначала подключи ELM327")
        val inp = input ?: error("Сначала подключи ELM327")

        while (inp.available() > 0) {
            inp.read()
        }

        out.write((command.trim() + "\r").toByteArray(Charsets.US_ASCII))
        out.flush()

        val result = StringBuilder()
        val deadline = System.currentTimeMillis() + timeoutMs
        while (System.currentTimeMillis() < deadline) {
            if (inp.available() > 0) {
                val b = inp.read()
                if (b == -1) break
                val ch = b.toChar()
                if (ch == '>') break
                result.append(ch)
            } else {
                Thread.sleep(25)
            }
        }
        result.toString().replace("\r", " ").replace("\n", " ").trim()
    }

    fun close() {
        try { input?.close() } catch (_: Exception) {}
        try { output?.close() } catch (_: Exception) {}
        try { socket?.close() } catch (_: Exception) {}
        input = null
        output = null
        socket = null
    }
}
