package com.guardian.sense.sensors

import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import kotlin.math.sqrt

class ImpactDetector(
    private val onImpactDetected: () -> Unit
) : SensorEventListener {

    override fun onSensorChanged(event: SensorEvent?) {
        if (event?.sensor?.type == Sensor.TYPE_ACCELEROMETER) {

            val ax = event.values[0]
            val ay = event.values[1]
            val az = event.values[2]

            val acceleration = sqrt((ax * ax + ay * ay + az * az).toDouble())

            if (acceleration > 35) { // Threshold for fall impact
                onImpactDetected()
            }
        }
    }

    override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) {}
}