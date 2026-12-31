package com.example.data

import android.content.Context
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager

/**
 * Wraps the real hardware TYPE_STEP_COUNTER sensor and emits incremental per-day deltas
 * so hardware steps combine smoothly with manually entered steps without overwriting them.
 */
class StepCounterManager(context: Context) : SensorEventListener {

    private val appContext = context.applicationContext
    private val sensorManager = appContext.getSystemService(Context.SENSOR_SERVICE) as? SensorManager
    private val stepSensor: Sensor? = sensorManager?.getDefaultSensor(Sensor.TYPE_STEP_COUNTER)
    private val prefs = appContext.getSharedPreferences("yawmi_step_sensor_prefs", Context.MODE_PRIVATE)

    val isSensorAvailable: Boolean
        get() = stepSensor != null

    private var onStepsDelta: ((dateKey: String, deltaSteps: Int) -> Unit)? = null
    private var isListening = false

    fun startListening(callback: (dateKey: String, deltaSteps: Int) -> Unit) {
        if (!isSensorAvailable || isListening) return
        onStepsDelta = callback
        isListening = sensorManager?.registerListener(
            this,
            stepSensor,
            SensorManager.SENSOR_DELAY_NORMAL
        ) == true
    }

    fun stopListening() {
        if (!isListening) return
        sensorManager?.unregisterListener(this)
        isListening = false
        onStepsDelta = null
    }

    override fun onSensorChanged(event: SensorEvent?) {
        if (event?.sensor?.type != Sensor.TYPE_STEP_COUNTER) return
        val totalSinceBoot = event.values.firstOrNull()?.toInt() ?: return
        val todayKey = DateHelper.todayKey()

        val savedDate = prefs.getString(KEY_DATE, null)
        var lastReportedTotal = prefs.getInt(KEY_LAST_TOTAL, -1)

        // Reset anchor on a new day or if the device rebooted (counter dropped below last seen)
        if (savedDate != todayKey || lastReportedTotal < 0 || totalSinceBoot < lastReportedTotal) {
            lastReportedTotal = totalSinceBoot
            prefs.edit()
                .putString(KEY_DATE, todayKey)
                .putInt(KEY_LAST_TOTAL, lastReportedTotal)
                .apply()
            return
        }

        val delta = (totalSinceBoot - lastReportedTotal).coerceAtLeast(0)
        if (delta > 0) {
            prefs.edit()
                .putInt(KEY_LAST_TOTAL, totalSinceBoot)
                .apply()
            onStepsDelta?.invoke(todayKey, delta)
        }
    }

    override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) = Unit

    companion object {
        private const val KEY_DATE = "sensor_date_key"
        private const val KEY_LAST_TOTAL = "sensor_last_total_steps"

        /** Approximate distance in kilometers assuming ~0.76 m average stride length. */
        fun estimateDistanceKm(steps: Int): Double = estimateDistanceKm(steps, 76)

        /** Approximate distance in kilometers using a user-configured stride length in cm. */
        fun estimateDistanceKm(steps: Int, stepLengthCm: Int): Double {
            val safeStrideMeters = stepLengthCm.coerceIn(40, 120) / 100.0
            return (steps.coerceAtLeast(0) * safeStrideMeters) / 1000.0
        }

        /** Approximate active walking minutes (~100 steps per minute moderate pace). */
        fun estimateActiveMinutes(steps: Int): Int = (steps.coerceAtLeast(0) / 100)

        /** Approximate calories burned from walking steps (~0.04 kcal per step). */
        fun estimateCaloriesFromSteps(steps: Int): Int = (steps.coerceAtLeast(0) * 0.04).toInt()
    }
}
