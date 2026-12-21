package com.cfdevelopment.RabEat.data

import com.google.gson.annotations.SerializedName
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.Query

interface RabEatApi {

    // --- USUARIO Y PERFIL ---
    @POST("user_api.php?action=save_profile")
    suspend fun saveUserProfile(@Body request: UserProfileRequest): SimpleResponse
    @POST("user_api.php?action=save_workout_log")
    suspend fun saveWorkoutLog(@Body request: WorkoutLogRequest): SimpleResponse
    // --- AGREGAR ESTO ---
    @GET("user_api.php?action=get_full_workout_history")
    suspend fun getFullWorkoutHistory(@Query("uid") uid: String): List<WorkoutLogApiResponse>
    @GET("user_api.php?action=get_profile")
    suspend fun getUserProfile(@Query("uid") uid: String): UserProfileResponse?

    // --- ESTADÍSTICAS ---
    @POST("user_api.php?action=save_daily_stats")
    suspend fun saveDailyStats(@Body request: DailyStatsRequest): SimpleResponse

    @GET("user_api.php?action=get_full_stats_history")
    suspend fun getFullStatsHistory(@Query("uid") uid: String): List<DailyStatsApi>

    @GET("user_api.php?action=get_weight_history")
    suspend fun getWeightHistory(@Query("uid") uid: String): List<WeightHistoryItem>

    // --- COMIDAS ---
    @POST("food_api.php?action=save_food_log")
    suspend fun saveFoodLog(@Body request: FoodLogRequest): SimpleResponse

    @GET("food_api.php?action=get_daily_food_log")
    suspend fun getDailyFoodLog(@Query("uid") uid: String, @Query("date") date: String): List<FoodItemApi>

    @GET("food_api.php?action=get_full_food_history")
    suspend fun getFullFoodHistory(@Query("uid") uid: String): List<FoodItemApi>

    @GET("food_api.php?action=search_recipes")
    suspend fun searchRecipes(@Query("type") type: String): List<FoodItemApi>

    // --- RECETAS ---
    // Agrega esta línea para poder guardar recetas
    @POST("food_api.php?action=save_recipe")
    suspend fun saveRecipe(@Body request: FoodItemApi): SimpleResponse
}

// --- DTOs ---

data class SimpleResponse(val success: Boolean, val message: String?, val error: String?)

// Archivo: RabEatApi.kt

// Archivo: RabEatApi.kt

data class UserProfileRequest(
    val uid: String,

    // --- ESTA ES LA LÍNEA QUE TE FALTA ---
    val email: String,
    // -------------------------------------

    @SerializedName("user_name")
    val userName: String,

    val weight: Int,
    val height: Int,
    val age: Int,
    val gender: String,

    @SerializedName("goal_type")
    val goalType: String,

    @SerializedName("activity_level")
    val activityLevel: String,

    @SerializedName("daily_calories")
    val dailyCalories: Int,

    @SerializedName("water_goal")
    val waterGoal: Int,

    @SerializedName("workout_goal")
    val workoutGoal: Int,

    @SerializedName("protein_goal")
    val proteinGoal: Int,

    @SerializedName("carbs_goal")
    val carbsGoal: Int,

    @SerializedName("fat_goal")
    val fatGoal: Int
)
data class UserProfileResponse(
    @SerializedName("user_id") val userId: String?,
    @SerializedName("user_name") val userName: String?,
    val email: String,
    val weight: Int, val height: Int?, val age: Int?,
    @SerializedName("daily_calories") val dailyCalories: Int
)

data class DailyStatsRequest(
    val uid: String,
    val date: String,

    @SerializedName("calories_in") val caloriesIn: Int,
    @SerializedName("calories_goal") val caloriesGoal: Int,
    @SerializedName("water_intake") val waterIntake: Int,
    @SerializedName("current_weight") val weight: Double,
    @SerializedName("calories_burned") val workoutCalories: Int,
    @SerializedName("fasting_hours") val fastingHours: Int,

    // --- NUEVOS CAMPOS PARA LA API ---
    @SerializedName("protein") val protein: Int,
    @SerializedName("carbs") val carbs: Int,
    @SerializedName("fat") val fat: Int
)

data class DailyStatsApi(
    val date: String,
    @SerializedName("calories_in") val caloriesIn: Int,
    @SerializedName("calories_goal") val caloriesGoal: Int,
    @SerializedName("water_intake") val waterIntake: Int,
    @SerializedName("current_weight") val currentWeight: Double?,
    @SerializedName("calories_burned") val caloriesBurned: Int,
    @SerializedName("fasting_hours") val fastingHours: Int
)

data class WeightHistoryItem(val date: String, @SerializedName("current_weight") val currentWeight: Double)

data class FoodLogRequest(val uid: String, val date: String, val foods: List<FoodItemApi>)

// --- AQUÍ LA CORRECCIÓN CLAVE ---
data class FoodItemApi(
    val id: Int = 0,
    val date: String? = null,

    // Permitimos que el nombre sea NULO para evitar el crash
    @SerializedName("food_name", alternate = ["name"])
    val name: String?,

    @SerializedName("calories", alternate = ["cals"]) val calories: Int,
    @SerializedName("protein", alternate = ["pro"]) val protein: Int,
    @SerializedName("carbs", alternate = ["carb"]) val carbs: Int,
    val fat: Int,

    @SerializedName("meal_type", alternate = ["type"])
    val type: String?, // También permitimos nulo aquí por seguridad

    @SerializedName("serving_desc") val servingDesc: String?,
    @SerializedName("is_favorite") val isFavorite: Int
)
data class WorkoutLogEntry(
    val id: Long = System.currentTimeMillis(),
    val name: String,
    val calories: Int,
    val time: String
)

// Esta sirve para empaquetar los datos antes de enviarlos al servidor
data class WorkoutLogRequest(
    @SerializedName("user_id") val userId: String,
    val date: String,
    @SerializedName("workout_logs") val workoutLogs: List<WorkoutLogEntry>
)
// --- AGREGAR AL FINAL DE RabEatApi.kt ---
data class WorkoutLogApiResponse(
    val date: String,
    @SerializedName("timestamp_id") val id: Long,
    @SerializedName("exercise_name") val name: String,
    val calories: Int,
    val time: String
)