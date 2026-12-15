package com.devmandir.app.android

import android.content.Context
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager

/**
 * The phone's compass heading (degrees from magnetic north, 0..360) for दिशा यंत्र.
 * Uses the rotation-vector sensor where there is one, else accelerometer + magnetometer.
 * [start] calls back with null when the phone has no such sensor. Returns a stop function.
 */
object HeadingSensor {
    fun start(context: Context, onHeading: (Float?) -> Unit): () -> Unit {
        val sm = context.getSystemService(Context.SENSOR_SERVICE) as? SensorManager
        if (sm == null) { onHeading(null); return {} }
        val rot = sm.getDefaultSensor(Sensor.TYPE_ROTATION_VECTOR)
        val acc = sm.getDefaultSensor(Sensor.TYPE_ACCELEROMETER)
        val mag = sm.getDefaultSensor(Sensor.TYPE_MAGNETIC_FIELD)
        if (rot == null && (acc == null || mag == null)) { onHeading(null); return {} }
        val r = FloatArray(9)
        val o = FloatArray(3)
        val g = FloatArray(3)
        val m = FloatArray(3)
        var haveG = false
        var haveM = false
        var smooth = Float.NaN
        fun emit(az: Float) {
            val deg = ((Math.toDegrees(az.toDouble()).toFloat() % 360f) + 360f) % 360f
            // Low-pass across the 359/0 wrap so the dial does not shake.
            smooth = if (smooth.isNaN()) deg else {
                var d = deg - smooth
                if (d > 180f) d -= 360f else if (d < -180f) d += 360f
                ((smooth + d * 0.2f) % 360f + 360f) % 360f
            }
            onHeading(smooth)
        }
        val listener = object : SensorEventListener {
            override fun onSensorChanged(e: SensorEvent) {
                when (e.sensor.type) {
                    Sensor.TYPE_ROTATION_VECTOR -> {
                        SensorManager.getRotationMatrixFromVector(r, e.values)
                        SensorManager.getOrientation(r, o); emit(o[0])
                    }
                    Sensor.TYPE_ACCELEROMETER -> { System.arraycopy(e.values, 0, g, 0, 3); haveG = true }
                    Sensor.TYPE_MAGNETIC_FIELD -> { System.arraycopy(e.values, 0, m, 0, 3); haveM = true }
                }
                if (rot == null && haveG && haveM && e.sensor.type == Sensor.TYPE_MAGNETIC_FIELD &&
                    SensorManager.getRotationMatrix(r, null, g, m)) {
                    SensorManager.getOrientation(r, o); emit(o[0])
                }
            }
            override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) {}
        }
        if (rot != null) sm.registerListener(listener, rot, SensorManager.SENSOR_DELAY_UI)
        else {
            sm.registerListener(listener, acc, SensorManager.SENSOR_DELAY_UI)
            sm.registerListener(listener, mag, SensorManager.SENSOR_DELAY_UI)
        }
        return { sm.unregisterListener(listener) }
    }
}
