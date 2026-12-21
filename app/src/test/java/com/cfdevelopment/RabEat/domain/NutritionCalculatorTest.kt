package com.cfdevelopment.RabEat.domain

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class NutritionCalculatorTest {

    @Test
    fun `calculateBmr uses mifflin-st jeor for male and female`() {
        val maleBmr = NutritionCalculator.calculateBmr(weightKg = 70, heightCm = 175, ageYears = 25, gender = "Hombre")
        val femaleBmr = NutritionCalculator.calculateBmr(weightKg = 60, heightCm = 165, ageYears = 25, gender = "Mujer")

        assertEquals(1673.75, maleBmr, 0.01)
        assertEquals(1345.25, femaleBmr, 0.01)
    }

    @Test
    fun `calculateDailyGoals applies deficit and surplus correctly`() {
        val loseGoals = NutritionCalculator.calculateDailyGoals(
            weightKg = 70,
            heightCm = 175,
            ageYears = 25,
            gender = "Hombre",
            activityLevel = "Moderado",
            goalType = "Perder"
        )
        val gainGoals = NutritionCalculator.calculateDailyGoals(
            weightKg = 70,
            heightCm = 175,
            ageYears = 25,
            gender = "Hombre",
            activityLevel = "Moderado",
            goalType = "Ganar"
        )

        assertEquals(1000, gainGoals.dailyCalories - loseGoals.dailyCalories)
        assertTrue(loseGoals.waterGoal > 2000)
        assertTrue(loseGoals.workoutCalorieGoal >= 200)
    }

    @Test
    fun `calculateDailyGoals enforces minimum workout calorie goal`() {
        val goals = NutritionCalculator.calculateDailyGoals(
            weightKg = 45,
            heightCm = 150,
            ageYears = 65,
            gender = "Mujer",
            activityLevel = "Sedentario",
            goalType = "Mantener"
        )

        assertEquals(200, goals.workoutCalorieGoal)
    }

    @Test
    fun `calculateExerciseCalories scales with intensity and duration`() {
        val low = NutritionCalculator.calculateExerciseCalories(weightKg = 70, durationMinutes = 60, intensity = "Baja")
        val high = NutritionCalculator.calculateExerciseCalories(weightKg = 70, durationMinutes = 60, intensity = "Alta")

        assertEquals(210, low)
        assertEquals(700, high)
    }

    @Test
    fun `calculateFastingCalories returns expected hourly burn`() {
        val burned = NutritionCalculator.calculateFastingCalories(bmr = 2400.0, fastingSeconds = 7200L)
        assertEquals(200, burned)
    }
}
