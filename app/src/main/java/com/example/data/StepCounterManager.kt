package com.example.data

import android.content.Context
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager

/**
 * Wraps the real hardware TYPE_STEP_COUNTER sensor and tracks a per-day baseline
 * in SharedPreferences so daily steps accumulate reliably across app restarts.
 */
class StepCounterManager(context: Context) : SensorEventListener {

    private val appContext = context.applicationContext
    private val sensorManager = appContext.getSystemService(Context.SENSOR_SERVICE) as? SensorManager
    private val stepSensor: Sensor? = sensorManager?.getDefaultSensor(Sensor.TYPE_STEP_COUNTER)
    private val prefs = appContext.getSharedPreferences("yawmi_step_sensor_prefs", Context.MODE_PRIVATE)

    val isSensorAvailable: Boolean
        get() = stepSensor != null

    private var onStepsUpdated: ((dateKey: String, stepsSinceBaseline: Int) -> Unit)? = null
    private var isListening = false

    fun startListening(callback: (dateKey: String, stepsSinceBaseline: Int) -> Unit) {
        if (!isSensorAvailable || isListening) return
        onStepsUpdated = callback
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
        onStepsUpdated = null
    }

    override fun onSensorChanged(event: SensorEvent?) {
        if (event?.sensor?.type != Sensor.TYPE_STEP_COUNTER) return
        val totalSinceBoot = event.values.firstOrNull()?.toInt() ?: return
        val todayKey = DateHelper.todayKey()

        val savedDate = prefs.getString(KEY_DATE, null)
        var baseline = prefs.getInt(KEY_BASELINE, -1)

        // Reset baseline on a new day or if the device rebooted (counter dropped below baseline)
        if (savedDate != todayKey || baseline < 0 || totalSinceBoot < baseline) {
            baseline = totalSinceBoot
            prefs.edit()
                .putString(KEY_DATE, todayKey)
                .putInt(KEY_BASELINE, baseline)
                .apply()
        }

        val todaySteps = (totalSinceBoot - baseline).coerceAtLeast(0)
        onStepsUpdated?.invoke(todayKey, todaySteps)
    }

    override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) = Unit

    companion object {
        private const val KEY_DATE = "baseline_date_key"
        private const val KEY_BASELINE = "baseline_sensor_steps"

        /** Approximate distance in kilometers assuming ~0.76 m average stride length. */
        fun estimateDistanceKm(steps: Int): Double = (steps * 0.76) / 1000.0

        /** Approximate calories burned from walking steps (~0.04 kcal per step). */
        fun estimateCaloriesFromSteps(steps: Int): Int = (steps * 0.04).toInt()
    }
}
