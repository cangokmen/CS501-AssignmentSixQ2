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

/**
 * ViewModel to manage sensor data for the compass and digital level.
 * @param application The application context.
 */
class SensorViewModel(application: Application) : AndroidViewModel(application), SensorEventListener {

    // SensorManager to interact with device sensors.
    private val sensorManager = application.getSystemService(Context.SENSOR_SERVICE) as SensorManager

    // Define the sensors to be used.
    private val accelerometer = sensorManager.getDefaultSensor(Sensor.TYPE_ACCELEROMETER)
    private val magnetometer = sensorManager.getDefaultSensor(Sensor.TYPE_MAGNETIC_FIELD)
    private val gyroscope = sensorManager.getDefaultSensor(Sensor.TYPE_GYROSCOPE)

    // StateFlow to expose azimuth data to the UI.
    private val _azimuth = MutableStateFlow(0f)
    val azimuth = _azimuth.asStateFlow()

    // StateFlow to expose pitch data to the UI.
    private val _pitch = MutableStateFlow(0f)
    val pitch = _pitch.asStateFlow()

    // StateFlow to expose roll data to the UI.
    private val _roll = MutableStateFlow(0f)
    val roll = _roll.asStateFlow()

    // Arrays to hold raw sensor data.
    private var gravity: FloatArray? = null
    private var geomagnetic: FloatArray? = null

    // Low-pass filter constant to smooth sensor readings.
    private val alpha = 0.97f

    init {
        // Start listening to sensor events upon initialization.
        startListening()
    }

    /**
     * Registers listeners for accelerometer, magnetometer, and gyroscope.
     */
    private fun startListening() {
        sensorManager.registerListener(this, accelerometer, SensorManager.SENSOR_DELAY_GAME)
        sensorManager.registerListener(this, magnetometer, SensorManager.SENSOR_DELAY_GAME)
        sensorManager.registerListener(this, gyroscope, SensorManager.SENSOR_DELAY_GAME)
    }

    /**
     * Unregisters sensor listeners to save battery.
     */
    private fun stopListening() {
        sensorManager.unregisterListener(this)
    }

    /**
     * Called when the ViewModel is cleared. Stops listening to sensors.
     */
    override fun onCleared() {
        super.onCleared()
        stopListening()
    }

    /**
     * Callback for when sensor data changes.
     * @param event The SensorEvent containing new data.
     */
    override fun onSensorChanged(event: SensorEvent?) {
        viewModelScope.launch {
            // Process data based on sensor type.
            when (event?.sensor?.type) {
                Sensor.TYPE_ACCELEROMETER -> {
                    // Apply a low-pass filter to isolate gravity.
                    gravity = lowPassFilter(event.values.clone(), gravity)
                }
                Sensor.TYPE_MAGNETIC_FIELD -> {
                    // Apply a low-pass filter to get the geomagnetic field.
                    geomagnetic = lowPassFilter(event.values.clone(), geomagnetic)
                }
                Sensor.TYPE_GYROSCOPE -> {
                    // Gyroscope data is available but not directly used for orientation here
                    // to favor the stability of accelerometer/magnetometer fusion.
                }
            }

            // Calculate orientation if both gravity and geomagnetic data are available.
            if (gravity != null && geomagnetic != null) {
                val r = FloatArray(9) // Rotation matrix
                val i = FloatArray(9) // Inclination matrix
                val success = SensorManager.getRotationMatrix(r, i, gravity, geomagnetic)
                if (success) {
                    val orientation = FloatArray(3)
                    SensorManager.getOrientation(r, orientation)

                    // Update StateFlows with new orientation values in degrees.
                    _azimuth.value = Math.toDegrees(orientation[0].toDouble()).toFloat()
                    _pitch.value = Math.toDegrees(orientation[1].toDouble()).toFloat()
                    _roll.value = Math.toDegrees(orientation[2].toDouble()).toFloat()
                }
            }
        }
    }

    /**
     * Callback for when sensor accuracy changes. Not used in this implementation.
     */
    override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) {
        // This method is required by the interface but not used here.
    }

    /**
     * Applies a low-pass filter to sensor data to smooth out noise and fluctuations.
     * @param input The new sensor data array.
     * @param output The previous filtered data array.
     * @return The new filtered data array.
     */
    private fun lowPassFilter(input: FloatArray, output: FloatArray?): FloatArray {
        if (output == null) return input
        for (i in input.indices) {
            output[i] = output[i] + alpha * (input[i] - output[i])
        }
        return output
    }
}
