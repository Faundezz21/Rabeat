package com.cfdevelopment.RabEat.data

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import com.cfdevelopment.RabEat.ui.theme.RabCarrot
import com.cfdevelopment.RabEat.ui.theme.RabGreen
import com.cfdevelopment.RabEat.R

data class Exercise(
    val name: String,
    val metValue: Float,
    val muscleGroup: String,
    val icon: ImageVector = Icons.Default.FitnessCenter // Icono por defecto
)

data class WorkoutExercise(val exercise: Exercise, val sets: Int, val reps: Int)

data class WorkoutPlan(
    val name: String,
    val category: String,
    val duration: String,
    val icon: ImageVector,
    val color: Color,
    val exercises: List<WorkoutExercise>
)

object WorkoutRepository {
    // --- BASE DE DATOS DE EJERCICIOS ---
    private val squats = Exercise("Sentadillas", 5.0f, "Piernas", Icons.Default.FitnessCenter)
    private val pushups = Exercise("Flexiones", 8.0f, "Pecho", Icons.Default.FitnessCenter)
    private val plank = Exercise("Plancha", 2.5f, "Core", Icons.Default.FitnessCenter)
    private val lunges = Exercise("Zancadas", 4.0f, "Piernas", Icons.Default.FitnessCenter)
    private val running = Exercise("Correr", 9.8f, "Cardio", Icons.Default.DirectionsRun)
    private val yoga = Exercise("Yoga", 2.5f, "Flexibilidad", Icons.Default.SelfImprovement)
    private val crunches = Exercise("Abdominales", 4.5f, "Core", Icons.Default.FitnessCenter)
    private val pullups = Exercise("Dominadas", 8.0f, "Espalda", Icons.Default.FitnessCenter)
    private val burpees = Exercise("Burpees", 10.0f, "Cardio", Icons.Default.DirectionsRun)
    private val jumpingJacks = Exercise("Saltos de Tijera", 8.0f, "Cardio", Icons.Default.DirectionsRun)
    private val bicepCurls = Exercise("Curl de Bíceps", 3.0f, "Brazos", Icons.Default.FitnessCenter)
    private val tricepDips = Exercise("Fondos de Tríceps", 7.0f, "Brazos", Icons.Default.FitnessCenter)
    private val shoulderPress = Exercise("Press de Hombros", 4.0f, "Hombros", Icons.Default.FitnessCenter)
    private val legRaises = Exercise("Elevación de Piernas", 3.8f, "Core", Icons.Default.FitnessCenter)
    private val cycling = Exercise("Ciclismo", 7.5f, "Cardio", Icons.Default.DirectionsBike)
    private val swimming = Exercise("Natación", 8.0f, "Cardio", Icons.Default.Pool)

    val workoutPlans = listOf(
        WorkoutPlan(
            name = "Fuerza: Cuerpo Completo",
            category = "Fuerza",
            duration = "45 min",
            icon = Icons.Default.AccessibilityNew,
            color = Color(0xFF42A5F5),
            exercises = listOf(
                WorkoutExercise(squats, 3, 12),
                WorkoutExercise(pushups, 3, 10),
                WorkoutExercise(pullups, 3, 8),
                WorkoutExercise(plank, 3, 60), // Reps as seconds
                WorkoutExercise(bicepCurls, 3, 12)
            )
        ),
        WorkoutPlan(
            name = "Cardio Quema-Grasa",
            category = "Cardio",
            duration = "30 min",
            icon = Icons.Default.DirectionsRun,
            color = RabCarrot,
            exercises = listOf(
                WorkoutExercise(jumpingJacks, 1, 180), // 3 min
                WorkoutExercise(running, 1, 20), // 20 min
                WorkoutExercise(burpees, 5, 10)
            )
        ),
        WorkoutPlan(
            name = "Fuerza: Tren Superior",
            category = "Fuerza",
            duration = "40 min",
            icon = Icons.Default.FitnessCenter,
            color = RabGreen,
            exercises = listOf(
                WorkoutExercise(pushups, 4, 15),
                WorkoutExercise(pullups, 4, 10),
                WorkoutExercise(shoulderPress, 3, 12),
                WorkoutExercise(bicepCurls, 3, 12),
                WorkoutExercise(tricepDips, 3, 15)
            )
        ),
        WorkoutPlan(
            name = "Yoga Matutino",
            category = "Flexibilidad",
            duration = "20 min",
            icon = Icons.Default.SelfImprovement,
            color = Color(0xFF66BB6A),
            exercises = listOf(
                WorkoutExercise(yoga, 1, 1200) // 20 min en segundos
            )
        ),
        WorkoutPlan(
            name = "Core: Abdominales de Acero",
            category = "Fuerza",
            duration = "15 min",
            icon = Icons.Default.Bolt,
            color = Color(0xFFFFCA28),
            exercises = listOf(
                WorkoutExercise(crunches, 4, 25),
                WorkoutExercise(legRaises, 4, 20),
                WorkoutExercise(plank, 4, 60) // 60 segundos
            )
        ),
        WorkoutPlan(
            name = "Día de Piernas",
            category = "Fuerza",
            duration = "50 min",
            icon = Icons.Default.FitnessCenter,
            color = Color(0xFFEF5350),
            exercises = listOf(
                WorkoutExercise(squats, 5, 10),
                WorkoutExercise(lunges, 4, 12),
                // Aquí podrías añadir más ejercicios de piernas
            )
        ),
        WorkoutPlan(
            name = "HIIT Rápido",
            category = "Cardio",
            duration = "15 min",
            icon = Icons.Default.Whatshot,
            color = Color(0xFFFF7043),
            exercises = listOf(
                WorkoutExercise(burpees, 5, 12),
                WorkoutExercise(jumpingJacks, 5, 30)
            )
        ),
        WorkoutPlan(
            name = "Ciclismo al Aire Libre",
            category = "Cardio",
            duration = "60 min",
            icon = Icons.Default.DirectionsBike,
            color = Color(0xFF26A69A),
            exercises = listOf(
                WorkoutExercise(cycling, 1, 3600) // 60 min en segundos
            )
        )
    )

    fun getPlan(name: String): WorkoutPlan? {
        return workoutPlans.find { it.name == name }
    }
}