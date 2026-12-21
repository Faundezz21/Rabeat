package com.cfdevelopment.RabEat.domain

data class DailyGoals(
    val dailyCalories: Int,
    val waterGoal: Int,
    val workoutCalorieGoal: Int
)

object NutritionCalculator {

    // formula mifflin-st jeor para tasa metabolica basal
    fun calculateBmr(
        weightKg: Int,
        heightCm: Int,
        ageYears: Int,
        gender: String
    ): Double {
        val base = (10 * weightKg) + (6.25 * heightCm) - (5 * ageYears)
        return if (gender == "Hombre") base + 5 else base - 161
    }

    fun calculateDailyGoals(
        weightKg: Int,
        heightCm: Int,
        ageYears: Int,
        gender: String,
        activityLevel: String,
        goalType: String
    ): DailyGoals {
        val bmr = calculateBmr(weightKg, heightCm, ageYears, gender)
        val activityFactor = when (activityLevel) {
            "Sedentario" -> 1.2
            "Ligero" -> 1.375
            "Moderado" -> 1.55
            "Activo" -> 1.725
            "Muy Activo" -> 1.9
            else -> 1.2
        }
        val goalAdjustment = when (goalType) {
            "Perder" -> -500
            "Ganar" -> 500
            else -> 0
        }
        val dailyCalories = (bmr * activityFactor + goalAdjustment).toInt()

        var waterGoal = weightKg * 35
        if (ageYears < 30) waterGoal += 200
        if (ageYears > 55) waterGoal -= 150
        if (heightCm > 175) waterGoal += (heightCm - 175) * 15
        if (activityLevel == "Activo" || activityLevel == "Muy Activo") waterGoal += 500

        var workoutGoal = (bmr * 0.25).toInt()
        if (goalType == "Perder") workoutGoal += 100
        if (ageYears > 50) workoutGoal -= 50

        return DailyGoals(
            dailyCalories = dailyCalories,
            waterGoal = waterGoal,
            workoutCalorieGoal = workoutGoal.coerceAtLeast(200)
        )
    }

    fun calculateExerciseCalories(
        weightKg: Int,
        durationMinutes: Int,
        intensity: String
    ): Int {
        val metValue = when (intensity) {
            "Baja" -> 3.0f
            "Media" -> 6.0f
            "Alta" -> 10.0f
            else -> 4.0f
        }
        val durationHours = durationMinutes / 60f
        return (metValue * weightKg * durationHours).toInt()
    }

    fun calculateFastingCalories(bmr: Double, fastingSeconds: Long): Int {
        val hourlyRate = bmr / 24.0
        return (hourlyRate * (fastingSeconds / 3600.0)).toInt()
    }
}
