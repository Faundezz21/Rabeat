package com.cfdevelopment.RabEat.ui.viewmodel

data class DailyStats(
    val date: String = "", // Formato: YYYY-MM-DD. Valor por defecto necesario para Firebase
    val caloriesIn: Int = 0,
    val caloriesGoal: Int = 0,
    val caloriesBurned: Int = 0,
    val waterIntake: Int = 0,
    val weight: Int = 0,
    val fastingHours: Int = 0,
    val steps: Int = 0,
    // --- NUEVOS CAMPOS ---
    val protein: Int = 0,
    val carbs: Int = 0,
    val fat: Int = 0
)