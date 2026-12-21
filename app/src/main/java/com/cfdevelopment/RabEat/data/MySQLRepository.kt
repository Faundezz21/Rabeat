package com.cfdevelopment.RabEat.data

import com.cfdevelopment.RabEat.data.WorkoutLogEntry
import android.util.Log
import com.cfdevelopment.RabEat.BuildConfig
import com.google.firebase.auth.FirebaseAuth
import com.cfdevelopment.RabEat.ui.viewmodel.DailyStats
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import com.google.gson.Gson
object MySQLRepository {

    private val api = RetrofitClient.api
    private const val TAG = "RabEatDB"

    private fun getUserId(): String? {
        return FirebaseAuth.getInstance().currentUser?.uid
    }

    // --- PERFIL ---
    suspend fun saveOnboardingData(
        email: String, // <--- Nuevo parámetro agregado
        userName: String,
        weight: Int,
        height: Int,
        age: Int,
        gender: String,
        goalType: String,
        activityLevel: String,
        dailyCalories: Int,
        proteinGoal: Int,
        carbsGoal: Int,
        fatGoal: Int,
        waterGoal: Int,
        workoutGoal: Int
    ) {
        val uid = getUserId() ?: return

        // Validación de seguridad básica
        if (weight == 0 || height == 0) {
            Log.e(TAG, "Intento de guardar perfil vacío. Cancelando para proteger datos.")
            return
        }

        // Creamos el objeto con la estructura que incluye el email
        val request = UserProfileRequest(
            uid = uid,
            email = email, // <--- Aquí pasamos el email al Request
            userName = userName,
            weight = weight,
            height = height,
            age = age,
            gender = gender,
            goalType = goalType,
            activityLevel = activityLevel,
            dailyCalories = dailyCalories,
            waterGoal = waterGoal,
            workoutGoal = workoutGoal,
            proteinGoal = proteinGoal,
            carbsGoal = carbsGoal,
            fatGoal = fatGoal
        )

        try {
            withContext(Dispatchers.IO) {
                api.saveUserProfile(request)
            }
        } catch (e: Exception) {
            e.printStackTrace()
            Log.e(TAG, "Error guardando onboarding: ${e.message}")
        }
    }

    suspend fun getUserData(): Map<String, Any>? {
        val uid = getUserId() ?: return null
        return try {
            withContext(Dispatchers.IO) {
                val response = api.getUserProfile(uid)
                if (response != null) {
                    mapOf(
                        "userName" to (response.userName ?: ""),
                        "weight" to response.weight,
                        "dailyCalories" to response.dailyCalories,
                        "onboardingCompleted" to true,
                        "profile" to mapOf(
                            "userName" to (response.userName ?: ""),
                            "weight" to response.weight,
                            "height" to (response.height ?: 0),
                            "age" to (response.age ?: 0),
                            "gender" to "No especificado"
                        ),
                        "goals" to mapOf("dailyCalories" to response.dailyCalories)
                    )
                } else null
            }
        } catch (e: Exception) { e.printStackTrace(); null }
    }

    // --- ESTADÍSTICAS ---
    suspend fun saveDailyStats(stats: DailyStats) {
        val uid = getUserId() ?: return

        val request = DailyStatsRequest(
            uid = uid,
            date = stats.date,
            caloriesIn = stats.caloriesIn,
            caloriesGoal = stats.caloriesGoal,
            waterIntake = stats.waterIntake,
            weight = stats.weight.toDouble(),
            workoutCalories = stats.caloriesBurned,
            fastingHours = stats.fastingHours,

            // --- AQUÍ ENVIAMOS LOS MACROS ---
            protein = stats.protein,
            carbs = stats.carbs,
            fat = stats.fat
        )

        try {
            withContext(Dispatchers.IO) { api.saveDailyStats(request) }
        } catch (e: Exception) { Log.e(TAG, "Error save stats: ${e.message}") }
    }

    // --- COMIDAS ---
    suspend fun saveDailyFoodLog(date: String, foods: List<FoodItem>) {
        val uid = getUserId() ?: return
        val apiFoods = foods.map { food ->
            FoodItemApi(
                id = food.id,
                name = food.name,
                calories = food.calories,
                protein = food.protein,
                carbs = food.carbs,
                fat = food.fat,
                type = food.type,
                servingDesc = food.serving_desc,
                isFavorite = if (food.isFavorite) 1 else 0
            )
        }
        val request = FoodLogRequest(uid, date, apiFoods)
        try {
            withContext(Dispatchers.IO) { api.saveFoodLog(request) }
        } catch (e: Exception) { Log.e(TAG, "Error save food: ${e.message}") }
    }
    // --- NUEVO: GUARDAR RECETA EN LA NUBE ---
    suspend fun saveCustomRecipeToCloud(
        name: String, calories: Int, protein: Int, carbs: Int,
        fat: Int, type: String, servingDesc: String
    ) {
        // Creamos el objeto con los nombres correctos para PHP
        val recipeApi = FoodItemApi(
            name = name,
            calories = calories,
            protein = protein,
            carbs = carbs,
            fat = fat,
            type = type,
            servingDesc = servingDesc,
            isFavorite = 0 // Las recetas nuevas por defecto no son favoritas
        )

        try {
            withContext(Dispatchers.IO) {
                api.saveRecipe(recipeApi)
            }
        } catch (e: Exception) {
            Log.e(TAG, "Error guardando receta en nube: ${e.message}")
        }
    }
    // --- FIX: getDailyFoodLog ---
    suspend fun getDailyFoodLog(): List<FoodItem> {
        val uid = getUserId() ?: return emptyList()
        val today = java.time.LocalDate.now().toString()
        return try {
            withContext(Dispatchers.IO) {
                val apiList = api.getDailyFoodLog(uid, today)
                apiList.map { apiItem ->
                    FoodItem(
                        id = apiItem.id,
                        // ELVIS OPERATOR (?:) para evitar crash por NULL
                        name = apiItem.name ?: "Comida sin nombre",
                        calories = apiItem.calories,
                        protein = apiItem.protein,
                        carbs = apiItem.carbs,
                        fat = apiItem.fat,
                        type = apiItem.type ?: "Desayuno",
                        serving_desc = apiItem.servingDesc,
                        isFavorite = apiItem.isFavorite == 1
                    )
                }
            }
        } catch (e: Exception) {
            // Capturamos el error "End of input" y devolvemos lista vacía
            Log.w(TAG, "Log diario vacío o error de red: ${e.message}")
            emptyList()
        }
    }

    suspend fun getRecipesByType(mealType: String): List<FoodItem> {
        return try {
            withContext(Dispatchers.IO) {
                val apiList = api.searchRecipes(mealType)
                apiList.map { apiItem ->
                    FoodItem(
                        id = apiItem.id,
                        name = apiItem.name ?: "Receta",
                        calories = apiItem.calories,
                        protein = apiItem.protein,
                        carbs = apiItem.carbs,
                        fat = apiItem.fat,
                        type = apiItem.type ?: "Comida",
                        serving_desc = apiItem.servingDesc,
                        isFavorite = apiItem.isFavorite == 1
                    )
                }
            }
        } catch (e: Exception) { emptyList() }
    }
    // Reemplaza la función antigua con esta versión simplificada para Retrofit
    suspend fun saveDailyWorkoutLog(date: String, logs: List<WorkoutLogEntry>) {
        val uid = getUserId() ?: return

        // 1. Creamos el objeto Request que definimos en RabEatApi.kt
        val request = WorkoutLogRequest(
            userId = uid,
            date = date,
            workoutLogs = logs
        )

        try {
            // 2. Usamos la API de Retrofit (mucho más limpio)
            withContext(Dispatchers.IO) {
                api.saveWorkoutLog(request)
            }
        } catch (e: Exception) {
            Log.e(TAG, "Error guardando ejercicios: ${e.message}")
        }
    }
    // --- RECUPERAR HISTORIAL ---
    suspend fun getStatsHistory(): Map<String, DailyStats> {
        val uid = getUserId() ?: return emptyMap()
        return try {
            withContext(Dispatchers.IO) {
                val apiList = api.getFullStatsHistory(uid)
                apiList.associate { item ->
                    item.date to DailyStats(
                        date = item.date,
                        caloriesIn = item.caloriesIn,
                        caloriesGoal = item.caloriesGoal,
                        caloriesBurned = item.caloriesBurned,
                        waterIntake = item.waterIntake,
                        weight = item.currentWeight?.toInt() ?: 0,
                        fastingHours = item.fastingHours,
                        steps = 0
                    )
                }
            }
        } catch (e: Exception) {
            Log.e(TAG, "Error stats history: ${e.message}")
            emptyMap()
        }
    }

    // --- FIX: getFoodHistory ---
    suspend fun getFoodHistory(): Map<String, List<FoodItem>> {
        val uid = getUserId() ?: return emptyMap()
        return try {
            withContext(Dispatchers.IO) {
                val apiList = api.getFullFoodHistory(uid)

                // Filtramos nulos en fecha y nombre por seguridad
                apiList.filter { it.date != null }.groupBy { it.date!! }
                    .mapValues { (_, logs) ->
                        logs.map { log ->
                            FoodItem(
                                id = log.id,
                                // ELVIS OPERATOR (?:) CLAVE PARA EL CRASH "Parameter name is null"
                                name = log.name ?: "Comida desconocida",
                                calories = log.calories,
                                protein = log.protein,
                                carbs = log.carbs,
                                fat = log.fat,
                                type = log.type ?: "Snack",
                                serving_desc = log.servingDesc,
                                isFavorite = log.isFavorite == 1
                            )
                        }
                    }
            }
        } catch (e: Exception) {
            Log.e(TAG, "Error food history: ${e.message}")
            emptyMap()
        }
    }
    // --- AGREGAR EN MySQLRepository.kt ---

    suspend fun getWorkoutHistory(): Map<String, List<WorkoutLogEntry>> {
        val uid = getUserId() ?: return emptyMap()
        return try {
            withContext(Dispatchers.IO) {
                // 1. Llamamos a la API
                val apiList = api.getFullWorkoutHistory(uid)

                // 2. Agrupamos por fecha y convertimos
                apiList.groupBy { it.date }
                    .mapValues { (_, logs) ->
                        logs.map { log ->
                            WorkoutLogEntry(
                                id = log.id,
                                name = log.name,
                                calories = log.calories,
                                time = log.time
                            )
                        }
                    }
            }
        } catch (e: Exception) {
            Log.e(TAG, "Error workout history: ${e.message}")
            emptyMap()
        }
    }
}