package com.ustaka.toolbox.measurement

import android.content.Context
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import kotlin.math.atan2
import kotlin.math.sqrt

data class LevelReading(
    val pitchDeg: Double = 0.0,
    val rollDeg: Double = 0.0,
    val hasSensor: Boolean = true
)

class DigitalLevelSensor(context: Context) {
    private val manager = context.getSystemService(Context.SENSOR_SERVICE) as SensorManager
    private val accelerometer: Sensor? = manager.getDefaultSensor(Sensor.TYPE_ACCELEROMETER)
    private var listener: SensorEventListener? = null

    private var smoothX = 0.0
    private var smoothY = 0.0
    private var smoothZ = 9.81
    private val alpha = 0.15

    fun isAvailable(): Boolean = accelerometer != null

    fun start(onReading: (LevelReading) -> Unit) {
        val sensor = accelerometer ?: run {
            onReading(LevelReading(hasSensor = false))
            return
        }
        stop()
        val l = object : SensorEventListener {
            override fun onSensorChanged(event: SensorEvent) {
                smoothX = alpha * event.values[0] + (1.0 - alpha) * smoothX
                smoothY = alpha * event.values[1] + (1.0 - alpha) * smoothY
                smoothZ = alpha * event.values[2] + (1.0 - alpha) * smoothZ
                val pitch = Math.toDegrees(atan2(smoothY, sqrt(smoothX * smoothX + smoothZ * smoothZ)))
                val roll = Math.toDegrees(atan2(-smoothX, sqrt(smoothY * smoothY + smoothZ * smoothZ)))
                onReading(LevelReading(pitchDeg = pitch, rollDeg = roll, hasSensor = true))
            }

            override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) = Unit
        }
        listener = l
        manager.registerListener(l, sensor, SensorManager.SENSOR_DELAY_UI)
    }

    fun stop() {
        listener?.let { manager.unregisterListener(it) }
        listener = null
    }
}
