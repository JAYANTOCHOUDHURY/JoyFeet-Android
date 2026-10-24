package com.example

import com.example.domain.CalorieCalculatorEngine
import org.junit.Assert.*
import org.junit.Test

class ExampleUnitTest {

    @Test
    fun testWalkingCalorieCalculation() {
        // 30 minutes of brisk walking for a 70kg user
        val calories = CalorieCalculatorEngine.calculateActiveCalories(
            activityType = "WALK",
            durationSeconds = 1800L,
            weightKg = 70f,
            distanceMeters = 2500f,
            stepCount = 3300
        )
        // With brisk walking (~5 km/h, MET ~3.8), expected calories ~ 3.8 * 3.5 * 70 / 200 * 30 = 139 kcal
        assertTrue("Calories should be in realistic brisk walking range (120-170 kcal)", calories in 120..170)
    }

    @Test
    fun testRunningCalorieCalculation() {
        // 30 minutes of steady running for a 75kg user at ~10 km/h
        val calories = CalorieCalculatorEngine.calculateActiveCalories(
            activityType = "RUN",
            durationSeconds = 1800L,
            weightKg = 75f,
            distanceMeters = 5000f,
            stepCount = 4800
        )
        // With running MET ~10.0, expected calories ~ 10 * 3.5 * 75 / 200 * 30 = 393 kcal
        assertTrue("Calories should be in realistic running range (350-450 kcal)", calories in 350..450)
    }

    @Test
    fun testPaceFormatting() {
        // 5 m/s = 200 seconds / km = 3:20 /km
        val paceSec = CalorieCalculatorEngine.calculatePaceSecondsPerKm(5.0f)
        assertEquals(200, paceSec)
        assertEquals("3:20", CalorieCalculatorEngine.formatPace(paceSec))

        // Idle pace returns "--:--"
        assertEquals("--:--", CalorieCalculatorEngine.formatPace(0))
    }

    @Test
    fun testBmrCalculation() {
        // Mifflin-St Jeor formula verification:
        // Male: 10 * 70 + 6.25 * 175 - 5 * 25 + 5 = 700 + 1093.75 - 125 + 5 = 1673
        val maleBmr = CalorieCalculatorEngine.calculateBmr(70f, 175f, 25, isMale = true)
        assertEquals(1673, maleBmr)

        // Female: base - 161 = 1507
        val femaleBmr = CalorieCalculatorEngine.calculateBmr(70f, 175f, 25, isMale = false)
        assertEquals(1507, femaleBmr)
    }

    @Test
    fun testAnomalyProtection() {
        // Zero or negative duration or weight should return 0 calories
        assertEquals(0, CalorieCalculatorEngine.calculateActiveCalories("WALK", 0L, 70f))
        assertEquals(0, CalorieCalculatorEngine.calculateActiveCalories("RUN", 3600L, 0f))
        assertEquals(0, CalorieCalculatorEngine.calculateActiveCalories("RUN", -100L, 70f))
    }
}
