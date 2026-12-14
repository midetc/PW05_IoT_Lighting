package ua.kpi.pw05.sensors

import android.content.Context
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import kotlin.math.sqrt
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.delay

class PhoneSensorRepository(context: Context) {
    private val sensorManager =
        context.getSystemService(Context.SENSOR_SERVICE) as SensorManager

    private val lightSensor = sensorManager.getDefaultSensor(Sensor.TYPE_LIGHT)
    private val accelSensor = sensorManager.getDefaultSensor(Sensor.TYPE_ACCELEROMETER)

    val hasLight = lightSensor != null
    val hasAccel = accelSensor != null

    fun lightFlow(): Flow<Float> = sensorFlow(lightSensor) { event ->
        event.values.firstOrNull() ?: 0f
    }

    fun accelMagnitudeFlow(): Flow<Float> = sensorFlow(accelSensor) { event ->
        val x = event.values.getOrElse(0) { 0f }
        val y = event.values.getOrElse(1) { 0f }
        val z = event.values.getOrElse(2) { 0f }
        sqrt(x * x + y * y + z * z)
    }

    fun snapshotFlow(): Flow<SensorSnapshot> {
        val light = if (hasLight) lightFlow() else simulatedLight()
        val accel = if (hasAccel) accelMagnitudeFlow() else simulatedAccel()
        return combine(light, accel) { lux, magnitude ->
            mapToLightingMetrics(lux, magnitude)
        }
    }

    private fun mapToLightingMetrics(lux: Float, magnitude: Float): SensorSnapshot {
        val temperature = (18f + (lux / 100f).coerceIn(0f, 20f) + (magnitude - 9.8f).coerceIn(-2f, 4f))
        val current = (0.4f + lux / 1200f + (magnitude - 9.8f).coerceAtLeast(0f) / 8f).coerceIn(0.2f, 6f)
        val voltage = (210f + lux / 50f).coerceIn(200f, 250f)
        return SensorSnapshot(
            lightLux = lux,
            accelMagnitude = magnitude,
            temperatureC = temperature,
            currentA = current,
            voltageV = voltage
        )
    }

    private fun simulatedLight(): Flow<Float> = flow {
        var t = 0
        while (true) {
            val base = 320f + 180f * kotlin.math.sin(t / 18.0).toFloat()
            emit(base.coerceAtLeast(20f))
            t++
            delay(700)
        }
    }

    private fun simulatedAccel(): Flow<Float> = flow {
        var t = 0
        while (true) {
            val base = 9.8f + 0.4f * kotlin.math.sin(t / 10.0).toFloat()
            emit(base)
            t++
            delay(500)
        }
    }

    private fun sensorFlow(
        sensor: Sensor?,
        mapper: (SensorEvent) -> Float
    ): Flow<Float> = callbackFlow {
        if (sensor == null) {
            trySend(0f)
            awaitClose { }
            return@callbackFlow
        }
        val listener = object : SensorEventListener {
            override fun onSensorChanged(event: SensorEvent?) {
                if (event != null) trySend(mapper(event))
            }

            override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) = Unit
        }
        sensorManager.registerListener(listener, sensor, SensorManager.SENSOR_DELAY_UI)
        awaitClose { sensorManager.unregisterListener(listener) }
    }
}
