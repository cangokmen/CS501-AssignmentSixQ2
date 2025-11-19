package com.example.assignmentsixq2

import android.app.Application
import android.content.Context
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class SensorViewModel(application: Application) : AndroidViewModel(application), SensorEventListener {

    private val sensorManager = application.getSystemService(Context.SENSOR_SERVICE) as SensorManager

    private val accelerometer = sensorManager.getDefaultSensor(Sensor.TYPE_ACCELEROMETER)
    private val magnetometer = sensorManager.getDefaultSensor(Sensor.TYPE_MAGNETIC_FIELD)
    private val gyroscope = sensorManager.getDefaultSensor(Sensor.TYPE_GYROSCOPE)

    private val _azimuth = MutableStateFlow(0f)
    val azimuth = _azimuth.asStateFlow()

    private val _pitch = MutableStateFlow(0f)
    val pitch = _pitch.asStateFlow()

    private val _roll = MutableStateFlow(0f)
    val roll = _roll.asStateFlow()

    // Sensor data arrays
    private var gravity: FloatArray? = null
    private var geomagnetic: FloatArray? = null

    // Low-pass filter constant
    private val alpha = 0.97f

    init {
        startListening()
    }

    private fun startListening() {
        sensorManager.registerListener(this, accelerometer, SensorManager.SENSOR_DELAY_GAME)
        sensorManager.registerListener(this, magnetometer, SensorManager.SENSOR_DELAY_GAME)
        sensorManager.registerListener(this, gyroscope, SensorManager.SENSOR_DELAY_GAME)
    }

    private fun stopListening() {
        sensorManager.unregisterListener(this)
    }

    override fun onCleared() {
        super.onCleared()
        stopListening()
    }

    override fun onSensorChanged(event: SensorEvent?) {
        viewModelScope.launch {
            when (event?.sensor?.type) {
                Sensor.TYPE_ACCELEROMETER -> {
                    // Isolate gravity with a low-pass filter.
                    gravity = lowPassFilter(event.values.clone(), gravity)
                }
                Sensor.TYPE_MAGNETIC_FIELD -> {
                    // Isolate ambient magnetic field with a low-pass filter.
                    geomagnetic = lowPassFilter(event.values.clone(), geomagnetic)
                }
                Sensor.TYPE_GYROSCOPE -> {
                    // Gyroscope provides pitch and roll directly (in radians/sec, needs integration, but for tilt it's simpler)
                    // For a simple level, we can use the orientation values calculated from accel/magnetometer for more stability.
                    // However, we can also use gyroscope for a more responsive but potentially drifty level.
                    // For this implementation, we will use the combined orientation for pitch and roll.
                }
            }

            // If we have both sensor values, calculate the orientation
            if (gravity != null && geomagnetic != null) {
                val r = FloatArray(9)
                val i = FloatArray(9)
                val success = SensorManager.getRotationMatrix(r, i, gravity, geomagnetic)
                if (success) {
                    val orientation = FloatArray(3)
                    SensorManager.getOrientation(r, orientation)

                    // Azimuth is the rotation around the Z-axis (compass heading).
                    // We convert it from radians to degrees.
                    _azimuth.value = Math.toDegrees(orientation[0].toDouble()).toFloat()

                    // Pitch is rotation around the X-axis.
                    _pitch.value = Math.toDegrees(orientation[1].toDouble()).toFloat()

                    // Roll is rotation around the Y-axis.
                    _roll.value = Math.toDegrees(orientation[2].toDouble()).toFloat()
                }
            }
        }
    }

    override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) {
        // Not used in this implementation
    }

    /**
     * Applies a low-pass filter to the sensor data to smooth it out. [24, 27, 28, 34, 35]
     */
    private fun lowPassFilter(input: FloatArray, output: FloatArray?): FloatArray {
        if (output == null) return input
        for (i in input.indices) {
            output[i] = output[i] + alpha * (input[i] - output[i])
        }
        return output
    }
}
