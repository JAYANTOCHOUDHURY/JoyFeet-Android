package com.example.domain

import kotlin.math.max
import kotlin.math.min

object CalorieCalculatorEngine {

    /**
     * Calculates active workout calories burned using the scientifically validated MET formula:
     * kcal = MET * 3.5 * weightKg / 200 * durationMinutes
     */
    fun calculateActiveCalories(
        activityType: String, // "WALK" or "RUN"
        durationSeconds: Long,
        weightKg: Float,
        distanceMeters: Float = 0f,
        stepCount: Int = 0
    ): Int {
        if (durationSeconds <= 0 || weightKg <= 0f) return 0

        val durationMinutes = durationSeconds / 60.0
        val speedKmh = if (durationMinutes > 0 && distanceMeters > 0) {
            (distanceMeters / 1000.0) / (durationMinutes / 60.0)
        } else {
            0.0
        }

        val cadenceSpm = if (durationMinutes > 0 && stepCount > 0) {
            stepCount / durationMinutes
        } else {
            0.0
        }

        val met: Double = if (activityType.equals("RUN", ignoreCase = true)) {
            when {
                speedKmh >= 12.0 -> 11.5 // Fast tempo run (< 5 min/km)
                speedKmh >= 10.0 -> 10.0 // Standard run (6 min/km)
                speedKmh >= 8.0 -> 8.5   // Steady jog (7.5 min/km)
                cadenceSpm >= 160 -> 9.5
                cadenceSpm >= 140 -> 8.0
                else -> 7.0              // Light jogging baseline
            }
        } else {
            // Walking
            when {
                speedKmh >= 6.5 -> 4.5  // Very brisk power walk
                speedKmh >= 5.0 -> 3.8  // Moderate-fast walk
                speedKmh >= 3.5 -> 3.2  // Standard stroll
                cadenceSpm >= 120 -> 4.3
                cadenceSpm >= 100 -> 3.6
                cadenceSpm >= 80 -> 3.0
                else -> 2.8             // Casual walking baseline
            }
        }

        val rawKcal = met * 3.5 * (weightKg.toDouble()) / 200.0 * durationMinutes
        // Anomaly protection: cap maximum humanly possible active calorie burn at 1600 kcal/hr
        val maxPlausibleKcal = (1600.0 / 60.0) * durationMinutes
        val boundedKcal = max(0.0, min(rawKcal, maxPlausibleKcal))

        return boundedKcal.toInt()
    }

    /**
     * Computes pace in seconds per kilometer from speed in m/s.
     */
    fun calculatePaceSecondsPerKm(speedMps: Float): Int {
        if (speedMps <= 0.3f) return 0 // Idle or stationary
        val paceSec = (1000.0 / speedMps).toInt()
        // Clamp to plausible bounds (under 20 min/km = 1200s, over 2.5 min/km = 150s)
        return min(1200, max(150, paceSec))
    }

    /**
     * Formats seconds per km into traditional MM:SS /km format.
     */
    fun formatPace(paceSeconds: Int): String {
        if (paceSeconds <= 0 || paceSeconds >= 1200) return "--:--"
        val minutes = paceSeconds / 60
        val seconds = paceSeconds % 60
        return "%d:%02d".format(minutes, seconds)
    }

    /**
     * Estimates daily Basal Metabolic Rate (BMR) using the Mifflin-St Jeor equation.
     */
    fun calculateBmr(
        weightKg: Float,
        heightCm: Float,
        age: Int,
        isMale: Boolean
    ): Int {
        if (weightKg <= 0 || heightCm <= 0 || age <= 0) return 1800
        val base = (10.0 * weightKg) + (6.25 * heightCm) - (5.0 * age)
        val bmr = if (isMale) base + 5 else base - 161
        return max(1000, bmr.toInt())
    }
}
