package com.cfdevelopment.RabEat.ui.viewmodel

import com.cfdevelopment.RabEat.data.WorkoutLogEntry
import androidx.compose.runtime.mutableFloatStateOf
import android.app.Application
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.core.net.toUri
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.ExistingWorkPolicy
import androidx.work.WorkManager
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.PeriodicWorkRequestBuilder
import com.cfdevelopment.RabEat.workers.FastingNotificationWorker
import com.cfdevelopment.RabEat.R
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import com.cfdevelopment.RabEat.data.FoodItem
import com.cfdevelopment.RabEat.data.MySQLRepository
import com.cfdevelopment.RabEat.domain.NutritionCalculator
import com.cfdevelopment.RabEat.data.FoodRepository
import com.cfdevelopment.RabEat.data.WorkoutExercise
import com.cfdevelopment.RabEat.receivers.FastingActionReceiver
import com.cfdevelopment.RabEat.workers.ActivityReminderWorker
import com.cfdevelopment.RabEat.sendrabNotification
import com.cfdevelopment.RabEat.getOpenAppPendingIntent // IMPORTANTE: Asegúrate de tener esta función pública en NotificationUtils
import com.cfdevelopment.RabEat.workers.DailySummaryWorker
import com.cfdevelopment.RabEat.workers.WaterReminderWorker
import com.google.ai.client.generativeai.GenerativeModel
import com.google.ai.client.generativeai.type.generationConfig
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import com.revenuecat.purchases.Purchases
import com.revenuecat.purchases.awaitCustomerInfo
import kotlinx.coroutines.Dispatchers
import org.json.JSONObject
import java.io.File
import java.io.FileOutputStream
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Calendar
import java.util.Locale
import java.util.concurrent.TimeUnit
import com.google.android.gms.ads.AdError
import com.google.android.gms.ads.AdRequest
import com.google.android.gms.ads.FullScreenContentCallback
import com.google.android.gms.ads.LoadAdError
import com.google.android.gms.ads.interstitial.InterstitialAd
import com.google.android.gms.ads.interstitial.InterstitialAdLoadCallback
import kotlin.apply
import kotlin.text.get


// --- MODELOS DE DATOS ---
data class ExerciseItem(
    val name: String,
    val calories: Int,
    val duration: Int
)
data class AiWorkoutSuggestion(
    val name: String,
    val type: String,
    val duration: String,
    val description: String
)

data class WorkoutExerciseDetail(val name: String, val sets: String, val reps: String, val rest: String)
data class DetailedWorkoutPlan(val planName: String, val exercises: List<WorkoutExerciseDetail>, val estimatedCalories: Int, val coachTip: String)


class OnboardingViewModel(application: Application) : AndroidViewModel(application) {

    private val sharedPreferences = application.getSharedPreferences("rabPrefs", Context.MODE_PRIVATE)
    private val gson = Gson()
    private val generativeModel: GenerativeModel

    // ==========================================
    // 0.2
    // ==========================================
    // Estado de la Sesión de Entrenamiento Activa
    var activeWorkoutPlan by mutableStateOf<DetailedWorkoutPlan?>(null)
    var isWorkoutSessionActive by mutableStateOf(false)
    var currentExerciseIndex by mutableIntStateOf(0)
    var isResting by mutableStateOf(false)
    var sessionTimer by mutableIntStateOf(0) // Segundos totales
    var currentSet by mutableIntStateOf(1)

    // Iniciar una sesión
    fun startWorkoutSession(plan: DetailedWorkoutPlan) {
        activeWorkoutPlan = plan
        currentExerciseIndex = 0
        currentSet = 1
        isResting = false
        sessionTimer = 0
        isWorkoutSessionActive = true
    }

    // Avanzar al siguiente ejercicio o set
    // En OnboardingViewModel.kt
    var caloriesBurnedCurrentSession by mutableFloatStateOf(0f) // Calorías quemadas AHORA
    var showFinishedDialog by mutableStateOf(false) // Para mostrar el resumen final

    fun nextExerciseOrSet() {
        val plan = activeWorkoutPlan ?: return
        val currentExercise = plan.exercises[currentExerciseIndex]

        // Convertir sets a entero seguro
        val totalSets = currentExercise.sets.toIntOrNull() ?: 1

        if (currentSet < totalSets) {
            // Mismo ejercicio, siguiente serie
            isResting = true
            currentSet++ // Aumentamos el set AHORA para que en el descanso salga "Próximo: Set X"
        } else {
            // Se acabaron los sets de este ejercicio
            if (currentExerciseIndex < plan.exercises.size - 1) {
                // Pasamos al siguiente ejercicio
                currentExerciseIndex++
                currentSet = 1
                isResting = true
            } else {
                // ¡SE ACABÓ LA RUTINA!
                finishWorkoutSession()
            }
        }
    }

    fun finishRest() {
        if (isResting) {
            val plan = activeWorkoutPlan
            if (plan != null) {
                val currentExercise = plan.exercises[currentExerciseIndex]
                // CORRECCIÓN: Convertimos el texto a número aquí también
                val totalSets = currentExercise.sets.toIntOrNull() ?: 1

                if (currentSet < totalSets) {
                    currentSet++
                }
            }
            isResting = false
        }
    }

    fun finishWorkoutSession() {
        val plan = activeWorkoutPlan
        if (plan != null) {
            // Guardar en el historial
            addWorkoutSession(plan.estimatedCalories) // O usar caloriesBurnedCurrentSession.toInt() si prefieres lo real
            addWorkoutLog(plan.planName, caloriesBurnedCurrentSession.toInt())

            // Resetear y mostrar diálogo de éxito
            isWorkoutSessionActive = false
            activeWorkoutPlan = null
            showFinishedDialog = true // <--- ESTO ACTIVA EL MODAL FINAL
        }
    }
    fun tickTimer() {
        sessionTimer++
        // Estimación: 0.15 kcal por segundo (aprox. 540 kcal/hora para ejercicio medio)
        caloriesBurnedCurrentSession += 0.15f
    }
    fun cancelSession() {
        isWorkoutSessionActive = false
        activeWorkoutPlan = null
    }
    // ==========================================
    // 0.1 Ejercicios
    // ==========================================
    // 1. Variable para guardar el horario (0 = Lunes, 6 = Domingo)
    private val _weeklySchedule = MutableStateFlow<Map<Int, DetailedWorkoutPlan>>(emptyMap())
    val weeklySchedule = _weeklySchedule.asStateFlow()

    // 2. Función para guardar
    fun saveRoutineToDay(plan: DetailedWorkoutPlan, dayIndex: Int) {
        // Creamos un nuevo mapa basado en el anterior para notificar a la UI
        val currentSchedule = _weeklySchedule.value.toMutableMap()
        currentSchedule[dayIndex] = plan
        _weeklySchedule.value = currentSchedule
    }

    // 3. Función para borrar (opcional, pero útil)
    fun removeRoutineFromDay(dayIndex: Int) {
        val currentSchedule = _weeklySchedule.value.toMutableMap()
        currentSchedule.remove(dayIndex)
        _weeklySchedule.value = currentSchedule
    }
    // ==========================================
    // 0. Anuncios!
    // ==========================================
    private var mInterstitialAd: InterstitialAd? = null

    // 1. Función para CARGAR el anuncio (Llamar al iniciar la app)
    fun loadInterstitial(context: Context) {
        // Si el usuario es Premium, no gastamos datos cargando el anuncio
        if (isPremium) return

        val adRequest = AdRequest.Builder().build()

        // ID DE PRUEBA OFICIAL PARA INTERSTICIALES: ca-app-pub-3940256099942544/1033173712
        // CAMBIAR POR TU ID REAL AL SUBIR A LA TIENDA
        InterstitialAd.load(context, "ca-app-pub-3940256099942544/1033173712", adRequest,
            object : InterstitialAdLoadCallback() {
                override fun onAdFailedToLoad(adError: LoadAdError) {
                    mInterstitialAd = null
                }

                override fun onAdLoaded(interstitialAd: InterstitialAd) {
                    mInterstitialAd = interstitialAd
                }
            })
    }
    // 2. Función para MOSTRAR el anuncio (Llamar al guardar comida/ejercicio)
    // Recibe una "acción" (onAdDismissed) para ejecutar el código DESPUÉS de ver el anuncio
    fun showInterstitial(activity: android.app.Activity, onAdDismissed: () -> Unit) {
        // Si es Premium o el anuncio no cargó, seguimos directo
        if (isPremium || mInterstitialAd == null) {
            onAdDismissed()
            return
        }

        mInterstitialAd?.fullScreenContentCallback = object : FullScreenContentCallback() {
            override fun onAdDismissedFullScreenContent() {
                // El usuario cerró el anuncio
                mInterstitialAd = null
                loadInterstitial(activity) // Cargamos el siguiente para después
                onAdDismissed() // Ejecutamos la acción pendiente (ej. navegar o guardar)
            }

            override fun onAdFailedToShowFullScreenContent(adError: AdError) {
                mInterstitialAd = null
                onAdDismissed()
            }
        }

        mInterstitialAd?.show(activity)
    }
    // ==========================================
    // 1. ESTADO DE ONBOARDING
    // ==========================================
    var onboardingCompleted by mutableStateOf(false)
        private set
    var dataReadyToSync by mutableStateOf(false)

    // ==========================================
    // 2. DATOS DEL USUARIO (PERFIL)
    // ==========================================
    var userName by mutableStateOf("")
    var userEmail by mutableStateOf("") // <--- AGREGAR ESTA LÍNEA
    var photoUri by mutableStateOf<Uri?>(null)
    var weight by mutableStateOf(70)
    var height by mutableStateOf(175)
    var age by mutableStateOf(25)
    var gender by mutableStateOf("Hombre")
    var activityLevel by mutableStateOf("Sedentario")
    var goalType by mutableStateOf("Perder")
    var language by mutableStateOf("es")

    // ==========================================
    // 3. METAS DIARIAS
    // ==========================================
    var dailyCalories by mutableStateOf(2000)
    var waterGoal by mutableStateOf(2000)
    var workoutCalorieGoal by mutableStateOf(400)

    // ==========================================
    // 4. PROGRESO DIARIO (SE RESETEA CADA DÍA)
    // ==========================================
    var waterIntake by mutableStateOf(0)
    var totalCaloriesBurned by mutableStateOf(0)
    var lastWaterLogTime by mutableStateOf<Long>(0)
    var fastingTimeInHours by mutableStateOf(0)
    var fastingCaloriesBurned by mutableStateOf(0)
    var isFastingActive by mutableStateOf(false)
    var fastingStartTimestamp by mutableStateOf<Long>(0)

    // --- HISTORIAL COMPLETO ---
    var statsHistory by mutableStateOf<Map<String, DailyStats>>(emptyMap())
        private set
    var foodHistory by mutableStateOf<Map<String, List<FoodItem>>>(emptyMap())
        private set
    var workoutHistory by mutableStateOf<Map<String, List<WorkoutLogEntry>>>(emptyMap())
        private set
    var isLoadingHistory by mutableStateOf(false)
        private set

    // --- FLAG DE SINCRONIZACIÓN (NUEVO) ---
    // Evita que se dispare el guardado mientras se están descargando datos
    var isSyncing by mutableStateOf(false)

    // --- SUGERENCIAS DE WORKOUT CON IA ---
    private val _aiWorkoutSuggestions = MutableStateFlow<List<AiWorkoutSuggestion>>(emptyList())
    val aiWorkoutSuggestions: StateFlow<List<AiWorkoutSuggestion>> = _aiWorkoutSuggestions.asStateFlow()

    // --- PLAN DE WORKOUT DETALLADO CON IA ---
    private val _detailedWorkoutPlan = MutableStateFlow<DetailedWorkoutPlan?>(null)
    val detailedWorkoutPlan: StateFlow<DetailedWorkoutPlan?> = _detailedWorkoutPlan.asStateFlow()
    var isGeneratingPlan by mutableStateOf(false)
    var showDetailedPlanSheet by mutableStateOf(false)

    // --- ESTADO PARA EL CHAT CON EL COACH ---
    var showAiCoachChat by mutableStateOf(false)
    var aiCoachChatInput by mutableStateOf("")


    // --- MONETIZACIÓN ---
    var isPremium by mutableStateOf(false)
        private set
    private var isDebugPremiumForced by mutableStateOf(true)

    // Listas observables que se guardan en JSON
    var loggedFoods = mutableStateListOf<FoodItem>()
        private set

    val loggedExercises = mutableStateListOf<WorkoutExercise>()
    var workoutLogs = mutableStateListOf<WorkoutLogEntry>()

    // ==========================================
    // 5. ESTADÍSTICAS GLOBALES
    // ==========================================
    var streakDays by mutableStateOf(1)
    var activeDays by mutableStateOf(1)
    var lastExitTimestamp: Long = 0

    // ==========================================
    // 8. CÁLCULOS DINÁMICOS (GETTERS)
    // ==========================================
    val totalCalories: Int get() = loggedFoods.sumOf { it.calories }

    val totalProtein: Int get() = if (isPremium) loggedFoods.sumOf { it.protein } else 0
    val totalCarbs: Int get() = if (isPremium) loggedFoods.sumOf { it.carbs } else 0
    val totalFat: Int get() = if (isPremium) loggedFoods.sumOf { it.fat } else 0

    val proteinGoal: Int get() = if (isPremium) (dailyCalories * 0.3 / 4).toInt() else 0
    val carbsGoal: Int get() = if (isPremium) (dailyCalories * 0.4 / 4).toInt() else 0
    val fatGoal: Int get() = if (isPremium) (dailyCalories * 0.3 / 9).toInt() else 0

    // --- FUNCIONES NUEVAS PARA FOODSCREEN ---

    fun setPremiumStatus(active: Boolean) {
        if (isPremium == active) return

        isPremium = active
        saveUserData()
        if (active) {
            uploadLocalHistoryToFirebase()
        }
    }

    fun checkSubscriptionStatus() {
        viewModelScope.launch(Dispatchers.IO) {

            try {
                val customerInfo = Purchases.sharedInstance.awaitCustomerInfo()
                // VERIFICAR: que "pro_acces" coincida con tu RevenueCat
                val isSubscribed = customerInfo.entitlements["pro_acces"]?.isActive == true
                setPremiumStatus(isSubscribed)
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

    fun toggleDebugPremium() {
        if (com.cfdevelopment.RabEat.BuildConfig.DEBUG) {
            isDebugPremiumForced = !isDebugPremiumForced
            setPremiumStatus(isDebugPremiumForced)
        }
    }

    fun toggleFavorite(food: FoodItem) {
        val index = loggedFoods.indexOf(food)
        if (index != -1) {
            val updatedFood = food.copy(isFavorite = !food.isFavorite)
            loggedFoods[index] = updatedFood

            if (isPremium) {
                viewModelScope.launch {
                    MySQLRepository.saveDailyFoodLog(LocalDate.now().toString(), loggedFoods.toList())
                }
            }
            saveUserData()
        }
    }

    fun addFavoriteToLog(food: FoodItem) {
        val newEntry = food.copy(id = kotlin.random.Random.nextInt())
        addFood(newEntry)
    }

    // ==========================================
    // BLOQUE DE INICIALIZACIÓN
    // ==========================================
    init {
        val config = generationConfig {
            responseMimeType = "application/json"
        }
        generativeModel = GenerativeModel(
            modelName = "gemini-2.5-flash",
            apiKey = com.cfdevelopment.RabEat.BuildConfig.apiKey,
            generationConfig = config
        )

        loadUserData()
        syncDataFromFirebaseOnLogin()
        generateAiWorkoutSuggestions()
    }

    fun generateAiWorkoutSuggestions() {
        viewModelScope.launch {
            try {
                val prompt = """
                    Eres RabEat, un coach de fitness de élite, positivo y motivador. Tu misión es crear rutinas que inspiren al usuario a moverse.
                    Basado en los datos del usuario: ${age} años, género ${gender}, objetivo de '${goalType}' peso y nivel de actividad '${activityLevel}'.
                    
                    Genera 4 sugerencias de rutinas de ejercicio variadas y atractivas.
                    La respuesta DEBE ser un objeto JSON válido con una única clave "suggestions" que contenga un array de 4 objetos.
                    Cada objeto debe tener la siguiente estructura y NADA MÁS:
                    {
                      "name": "Nombre de la rutina (ej. 'Cardio Quema Grasa')",
                      "type": "Tipo de rutina (Solo puede ser: 'Cardio', 'Fuerza', 'Flexibilidad')",
                      "duration": "Duración estimada (ej. '30-45 min')",
                      "description": "Una descripción corta y un consejo motivador del coach (máximo 20 palabras). Por ejemplo: 'Activa tu metabolismo y siéntete genial. ¡Vamos!'"
                    }
                """.trimIndent()

                val response = generativeModel.generateContent(prompt)
                val responseJson = JSONObject(response.text ?: "{}")

                val suggestionsArray = responseJson.getJSONArray("suggestions")
                val suggestionsList = mutableListOf<AiWorkoutSuggestion>()

                for (i in 0 until suggestionsArray.length()) {
                    val suggestionJson = suggestionsArray.getJSONObject(i)
                    suggestionsList.add(
                        AiWorkoutSuggestion(
                            name = suggestionJson.getString("name"),
                            type = suggestionJson.getString("type"),
                            duration = suggestionJson.getString("duration"),
                            description = suggestionJson.getString("description")
                        )
                    )
                }
                _aiWorkoutSuggestions.value = suggestionsList
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

    fun generateWorkoutDetails(suggestion: AiWorkoutSuggestion) {
        isGeneratingPlan = true
        showDetailedPlanSheet = true
        _detailedWorkoutPlan.value = null

        viewModelScope.launch {
            try {
                val prompt = """
                    Como RabEat, el coach de fitness de élite, diseña un plan de entrenamiento inspirador y efectivo para '${suggestion.name}'.
                    - Tipo de rutina: ${suggestion.type}
                    - Duración objetivo: ${suggestion.duration}
                    - Considera los datos del usuario: ${age} años, género ${gender}, objetivo '${goalType}' peso, nivel de actividad '${activityLevel}'.

                    El plan debe ser claro y fácil de seguir.
                    La respuesta DEBE ser un objeto JSON válido con la siguiente estructura y NADA MÁS:
                    {
                      "plan_name": "${suggestion.name}",
                      "estimated_calories": "Un número entero que representa el total de calorías quemadas estimadas para toda la sesión.",
                      "coach_tip": "Un consejo corto, motivador y técnico para la rutina completa. Por ejemplo: 'Concéntrate en la técnica, no en la velocidad. ¡Cada repetición cuenta!'",
                      "exercises": [
                        { "name": "Calentamiento: Saltos de tijera", "sets": "1", "reps": "3 min", "rest": "0s" },
                        { "name": "Sentadillas", "sets": "3", "reps": "12-15", "rest": "60s" },
                        { "name": "Flexiones", "sets": "3", "reps": "Al fallo", "rest": "60s" },
                        { "name": "Enfriamiento: Estiramiento cuáadriceps", "sets": "1", "reps": "30s por pierna", "rest": "0s" }
                      ]
                    }
                """.trimIndent()

                val response = generativeModel.generateContent(prompt)
                val responseJson = JSONObject(response.text ?: "{}")
                val exercisesArray = responseJson.getJSONArray("exercises")
                val exercisesList = mutableListOf<WorkoutExerciseDetail>()

                for (i in 0 until exercisesArray.length()) {
                    val exerciseJson = exercisesArray.getJSONObject(i)
                    exercisesList.add(
                        WorkoutExerciseDetail(
                            name = exerciseJson.getString("name"),
                            sets = exerciseJson.getString("sets"),
                            reps = exerciseJson.getString("reps"),
                            rest = exerciseJson.getString("rest")
                        )
                    )
                }
                _detailedWorkoutPlan.value = DetailedWorkoutPlan(
                    planName = responseJson.getString("plan_name"),
                    exercises = exercisesList,
                    estimatedCalories = responseJson.getInt("estimated_calories"),
                    coachTip = responseJson.getString("coach_tip")
                )
            } catch (e: Exception) {
                e.printStackTrace()
                _detailedWorkoutPlan.value = DetailedWorkoutPlan(
                    planName = "Error",
                    exercises = listOf(WorkoutExerciseDetail("No se pudo generar el plan.", "", "", "")),
                    estimatedCalories = 0,
                    coachTip = "Hubo un problema al contactar a la IA. Inténtalo de nuevo."
                )
            } finally {
                isGeneratingPlan = false
            }
        }
    }

    fun generateWorkoutFromText(userPrompt: String) {
        if (userPrompt.isBlank()) return

        isGeneratingPlan = true
        _detailedWorkoutPlan.value = null
        aiCoachChatInput = "" // Limpiamos el input
        showAiCoachChat = false // Cerramos el diálogo de chat

        viewModelScope.launch {
            try {
                val prompt = """
                    Como RabEat, el coach de fitness de élite, diseña un plan de entrenamiento inspirador y efectivo basado en la siguiente petición del usuario: "$userPrompt".
                    - Considera los datos del usuario para ajustar la dificultad: ${age} años, género ${gender}, objetivo '${goalType}' peso, nivel de actividad '${activityLevel}'.

                    El plan debe ser claro y fácil de seguir.
                    La respuesta DEBE ser un objeto JSON válido con la siguiente estructura y NADA MÁS:
                    {
                      "plan_name": "Un nombre creativo para la rutina solicitada",
                      "estimated_calories": "Un número entero que representa el total de calorías quemadas estimadas para toda la sesión.",
                      "coach_tip": "Un consejo corto, motivador y técnico para la rutina completa. Por ejemplo: 'Concéntrate en la técnica, no en la velocidad. ¡Cada repetición cuenta!'",
                      "exercises": [
                        { "name": "Calentamiento: Saltos de tijera", "sets": "1", "reps": "3 min", "rest": "0s" },
                        { "name": "Ejercicio Principal 1", "sets": "3", "reps": "12-15", "rest": "60s" },
                        { "name": "Ejercicio Principal 2", "sets": "3", "reps": "Al fallo", "rest": "60s" },
                        { "name": "Enfriamiento: Estiramiento cuádriceps", "sets": "1", "reps": "30s por pierna", "rest": "0s" }
                      ]
                    }
                """.trimIndent()

                val response = generativeModel.generateContent(prompt)
                val responseJson = JSONObject(response.text ?: "{}")
                val exercisesArray = responseJson.getJSONArray("exercises")
                val exercisesList = mutableListOf<WorkoutExerciseDetail>()

                for (i in 0 until exercisesArray.length()) {
                    val exerciseJson = exercisesArray.getJSONObject(i)
                    exercisesList.add(
                        WorkoutExerciseDetail(
                            name = exerciseJson.getString("name"),
                            sets = exerciseJson.getString("sets"),
                            reps = exerciseJson.getString("reps"),
                            rest = exerciseJson.getString("rest")
                        )
                    )
                }
                _detailedWorkoutPlan.value = DetailedWorkoutPlan(
                    planName = responseJson.getString("plan_name"),
                    exercises = exercisesList,
                    estimatedCalories = responseJson.getInt("estimated_calories"),
                    coachTip = responseJson.getString("coach_tip")
                )
            } catch (e: Exception) {
                e.printStackTrace()
                _detailedWorkoutPlan.value = DetailedWorkoutPlan(
                    planName = "Error",
                    exercises = listOf(WorkoutExerciseDetail("No se pudo generar el plan.", "", "", "")),
                    estimatedCalories = 0,
                    coachTip = "Hubo un problema al contactar a la IA. Inténtalo de nuevo."
                )
            } finally {
                isGeneratingPlan = false
                showDetailedPlanSheet = true // Mostramos la hoja de resultados DESPUÉS de que la carga termine
            }
        }
    }

    fun dismissDetailedPlanSheet() {
        showDetailedPlanSheet = false
    }

    // ==========================================
    // FUNCIONES: GESTIÓN DE TIEMPO Y RESETEO
    // ==========================================

    private fun checkNewDay() {
        val lastLoginDate = sharedPreferences.getString("lastLoginDate", "") ?: ""
        val today = LocalDate.now().toString()

        if (lastLoginDate != today) {

            // 1. Guardar Historial del día anterior (si existe)
            if (lastLoginDate.isNotEmpty()) {
                saveDailyHistory(lastLoginDate)

                val yesterday = LocalDate.now().minusDays(1).toString()
                if (lastLoginDate == yesterday) {
                    streakDays++
                } else {
                    streakDays = 1
                }
            }

            // 2. RESETEO DE VARIABLES
            waterIntake = 0
            totalCaloriesBurned = 0
            fastingCaloriesBurned = 0
            // totalCalories = 0  <--- ESTA LÍNEA SE ELIMINÓ PORQUE DABA ERROR
            lastWaterLogTime = 0
            fastingTimeInHours = 0

            // Al limpiar estas listas, totalCalories baja a 0 automáticamente
            loggedFoods.clear()
            loggedExercises.clear()
            workoutLogs.clear()

            // 3. GUARDAR CAMBIOS
            sharedPreferences.edit().putString("lastLoginDate", today).commit()
            saveUserData()

            // 4. NOTIFICACIÓN
            try {
                sendrabNotification(
                    getApplication(),
                    "¡Buenos días! ☀️",
                    "Tus calorías han vuelto a 0. ¡Vamos por un nuevo objetivo!",
                    destinationRoute = "summary_screen",
                    largeIconRes = R.drawable.img_dashboard
                )
            } catch (e: Exception) {
                e.printStackTrace()
            }

            android.util.Log.d("RabEat", "Nuevo día detectado: Contadores reiniciados.")
        }
    }
    private fun saveDailyHistory(date: String) {
        // 1. Preparamos las listas actuales para guardar
        val foodHistoryToSave = loggedFoods.toList()
        val workoutHistoryToSave = workoutLogs.toList() // <--- NUEVO: Captura los ejercicios

        // 2. Actualizamos el mapa de historial de COMIDAS en memoria
        val currentFoodHistory = foodHistory.toMutableMap()
        currentFoodHistory[date] = foodHistoryToSave
        foodHistory = currentFoodHistory

        // 3. Actualizamos el mapa de historial de EJERCICIOS en memoria (NUEVO)
        val currentWorkoutHistory = workoutHistory.toMutableMap()
        currentWorkoutHistory[date] = workoutHistoryToSave
        workoutHistory = currentWorkoutHistory

        // 4. Actualizamos el mapa de ESTADÍSTICAS en memoria
        val currentStatsHistory = statsHistory.toMutableMap()
        currentStatsHistory[date] = DailyStats(
            date = date,
            caloriesIn = totalCalories,
            caloriesGoal = dailyCalories,
            caloriesBurned = totalCaloriesBurned + fastingCaloriesBurned,
            waterIntake = waterIntake,
            weight = weight,
            fastingHours = fastingTimeInHours,
            steps = 0,
            // Aseguramos guardar los macros también
            protein = totalProtein,
            carbs = totalCarbs,
            fat = totalFat
        )
        statsHistory = currentStatsHistory

        // 5. GUARDADO PERSISTENTE (Escribir todo en la memoria del teléfono)
        sharedPreferences.edit()
            .putString("foodHistory", gson.toJson(foodHistory))
            .putString("workoutHistory", gson.toJson(workoutHistory)) // <--- NUEVO: Guarda el JSON de ejercicios
            .putString("statsHistory", gson.toJson(statsHistory))
            .apply()
    }
    fun restoreLoggedFoods(foods: List<FoodItem>) {
        loggedFoods.clear()
        loggedFoods.addAll(foods)
    }

    // ==========================================
    // FUNCIONES: ALIMENTACIÓN
    // ==========================================

    fun addFood(food: FoodItem) {
        loggedFoods.add(food)
        if (isPremium) {
            viewModelScope.launch {
                MySQLRepository.saveDailyFoodLog(LocalDate.now().toString(), loggedFoods.toList())
            }
        }
        saveUserData()
    }

    fun removeFood(food: FoodItem) {
        loggedFoods.remove(food)
        if (isPremium) {
            viewModelScope.launch {
                MySQLRepository.saveDailyFoodLog(LocalDate.now().toString(), loggedFoods.toList())
            }
        }
        saveUserData()
    }

    fun updateCalorieGoal(newGoal: Int) {
        dailyCalories = newGoal
        saveUserData()
        val prefs = getApplication<Application>().getSharedPreferences("rabPrefs", Context.MODE_PRIVATE)
        prefs.edit().putInt("dailyCalories", newGoal).apply()
        // CORRECCIÓN: Actualizar perfil y stats del día
        viewModelScope.launch {
            // Actualizamos el perfil completo (users table)
            MySQLRepository.saveOnboardingData(
                userEmail,userName, weight, height, age, gender, goalType, activityLevel,
                dailyCalories, proteinGoal, carbsGoal, fatGoal, waterGoal, workoutCalorieGoal
            )
            // Actualizamos el registro del día actual (daily_stats table)
            uploadDailyStats()
        }
    }

    fun saveCustomRecipe(
        context: Context,
        name: String,
        protein: Int,
        carbs: Int,
        fat: Int,
        calories: Int,
        isFavorite: Boolean,
        type: String,
        servingDesc: String
    ) {
        if (!isPremium) {
            android.widget.Toast.makeText(context, "Crear recetas es Premium ⭐", android.widget.Toast.LENGTH_SHORT).show()
            return
        }

        viewModelScope.launch {
            // 1. Guardar en local (Como ya lo tenías)
            val newFood = FoodItem(
                name = name,
                calories = calories,
                protein = protein,
                carbs = carbs,
                fat = fat,
                type = type,
                isFavorite = isFavorite,
                serving_desc = servingDesc
            )
            FoodRepository.insertFood(newFood)

            // 2. NUEVO: Guardar en MySQL (Tabla 'recipes')
            MySQLRepository.saveCustomRecipeToCloud(
                name, calories, protein, carbs, fat, type, servingDesc
            )

            android.widget.Toast.makeText(context, "Receta guardada en la nube ☁️", android.widget.Toast.LENGTH_SHORT).show()
        }
    }

    fun getRemainingCalories(): Int =
        (dailyCalories - totalCalories).coerceAtLeast(0)

    // ==========================================
    // FUNCIONES: HIDRATACIÓN
    // ==========================================

    fun updateWaterGoal(newGoal: Int) {
        waterGoal = newGoal
        saveUserData()

        // CORRECCIÓN
        viewModelScope.launch {
            MySQLRepository.saveOnboardingData(
                userEmail,userName, weight, height, age, gender, goalType, activityLevel,
                dailyCalories, proteinGoal, carbsGoal, fatGoal, waterGoal, workoutCalorieGoal
            )
            uploadDailyStats() // Para que se refleje en daily_stats si fuera necesario
        }
    }

    fun modifyWaterIntake(context: Context, ml: Int, isCorrection: Boolean) {
        if (!isPremium) {
            android.widget.Toast.makeText(context, "El registro de agua es Premium ⭐", android.widget.Toast.LENGTH_SHORT).show()
            return
        }

        val units = (ml / 250.0).toInt().coerceAtLeast(1)
        if (isCorrection) {
            if ((waterIntake * 250) >= ml) waterIntake -= units
        } else {
            waterIntake += units
            lastWaterLogTime = System.currentTimeMillis()
        }
        saveUserData()
        uploadDailyStats()
    }

    fun toggleFastingState(context: Context) {
        if (!isPremium) {
            android.widget.Toast.makeText(context, "El Ayuno Intermitente es una función Premium ⭐", android.widget.Toast.LENGTH_SHORT).show()
            return
        }
        isFastingActive = !isFastingActive
        if (isFastingActive) {
            fastingStartTimestamp = System.currentTimeMillis()
        }
        saveUserData()
    }

    // ==========================================
    // FUNCIONES: EJERCICIO Y CALORÍAS
    // ==========================================

    fun updateWorkoutGoal(newGoal: Int) {
        workoutCalorieGoal = newGoal
        saveUserData()

        // CORRECCIÓN
        viewModelScope.launch {
            MySQLRepository.saveOnboardingData(
                userEmail,userName, weight, height, age, gender, goalType, activityLevel,
                dailyCalories, proteinGoal, carbsGoal, fatGoal, waterGoal, workoutCalorieGoal
            )
            uploadDailyStats()
        }
    }

    fun addWorkoutSession(calories: Int) {
        totalCaloriesBurned += calories
        saveUserData()
        uploadDailyStats()
    }

    fun addFastingSession(calories: Int) {
        fastingCaloriesBurned += calories
        saveUserData()
        uploadDailyStats()
    }

    fun addLoggedExercise(exercise: WorkoutExercise) {
        loggedExercises.add(exercise)
        saveUserData()
    }

    fun addWorkoutLog(name: String, calories: Int) {
        val time = java.time.LocalTime.now().format(DateTimeFormatter.ofPattern("HH:mm"))
        workoutLogs.add(0, WorkoutLogEntry(name = name, calories = calories, time = time))
        saveUserData()
        uploadDailyStats()
    }

    fun removeWorkoutLog(entry: WorkoutLogEntry) {
        if (workoutLogs.remove(entry)) {
            totalCaloriesBurned = (totalCaloriesBurned - entry.calories).coerceAtLeast(0)
            saveUserData()
            uploadDailyStats()
        }
    }

    fun calculateExerciseCalories(durationMinutes: Int, intensity: String): Int {
        return NutritionCalculator.calculateExerciseCalories(weight, durationMinutes, intensity)
    }

    fun calculateCaloriesBurned(exercise: WorkoutExercise, sets: Int): Int {
        val durationMinutes = (exercise.reps * sets) / 60f
        val met = exercise.exercise.metValue
        return (met * weight * durationMinutes).toInt()
    }

    fun calculateCaloriesBurned(fastingSeconds: Long): Int {
        val bmr = NutritionCalculator.calculateBmr(weight, height, age, gender)
        return NutritionCalculator.calculateFastingCalories(bmr, fastingSeconds)
    }

    fun getHistoryStats(): Map<String, DailyStats> {
        val statsHistoryJson = sharedPreferences.getString("statsHistory", "{}")
        val statsType = object : TypeToken<Map<String, DailyStats>>() {}.type
        return gson.fromJson(statsHistoryJson, statsType) ?: emptyMap()
    }

    fun getAllFoodHistory(): Map<String, List<FoodItem>> {
        val foodHistoryJson = sharedPreferences.getString("foodHistory", "{}")
        val type = object : TypeToken<Map<String, List<FoodItem>>>() {}.type
        return gson.fromJson(foodHistoryJson, type) ?: emptyMap()
    }

    fun getWorkoutHistoryForDate(date: String): List<WorkoutLogEntry> {
        // Intentamos obtener del mapa en memoria primero
        return workoutHistory[date] ?: run {
            // Si falla, intentamos leer directo de preferencias (backup)
            val json = sharedPreferences.getString("workoutHistory", "{}")
            val type = object : TypeToken<Map<String, List<WorkoutLogEntry>>>() {}.type
            val history: Map<String, List<WorkoutLogEntry>> = gson.fromJson(json, type) ?: emptyMap()
            history[date] ?: emptyList()
        }
    }

    // NUEVO: Carga el historial completo desde MySQL
    // En OnboardingViewModel.kt

    fun loadCompleteHistory() {
        viewModelScope.launch(Dispatchers.IO) {
            isLoadingHistory = true
            try {
                // 1. Descargamos Stats y Comidas (Esto ya lo tenías)
                val stats = MySQLRepository.getStatsHistory()
                val foods = MySQLRepository.getFoodHistory()

                // 2. NUEVO: Descargamos Ejercicios (ESTO ES LO QUE FALTABA)
                val workouts = MySQLRepository.getWorkoutHistory()

                val mergedStats = stats.toMutableMap()

                // Lógica para combinar calorías de comida en las stats (Esto ya lo tenías)
                foods.forEach { (date, foodList) ->
                    val existingStat = mergedStats[date]
                    if (existingStat != null && existingStat.caloriesIn == 0 && foodList.isNotEmpty()) {
                        val totalCals = foodList.sumOf { it.calories }
                        mergedStats[date] = existingStat.copy(caloriesIn = totalCals)
                    } else if (existingStat == null) {
                        val totalCals = foodList.sumOf { it.calories }
                        mergedStats[date] = DailyStats(
                            date = date,
                            caloriesIn = totalCals,
                            caloriesGoal = 2000,
                            caloriesBurned = 0,
                            waterIntake = 0,
                            weight = weight,
                            fastingHours = 0,
                            steps = 0
                        )
                    }
                }

                // 3. ASIGNAMOS A LAS VARIABLES DE ESTADO
                statsHistory = mergedStats
                foodHistory = foods

                // 4. NUEVO: Asignamos los ejercicios a la variable que lee la pantalla (ESTO FALTABA)
                workoutHistory = workouts

            } catch (e: Exception) {
                e.printStackTrace()
            } finally {
                isLoadingHistory = false
            }
        }
    }
    // Agrega esto en OnboardingViewModel.kt
    fun loadFoodsForDate(date: LocalDate) {
        val dateString = date.toString()

        // 1. Intentamos obtener los alimentos del mapa de historial que ya tenemos cargado
        val foodsForDate = foodHistory[dateString] ?: emptyList()

        // 2. Limpiamos la lista actual y cargamos los del día seleccionado
        // Esto hará que DashboardBentoView y MealDetailTimeline se actualicen automáticamente
        loggedFoods.clear()
        loggedFoods.addAll(foodsForDate)

        // 3. Opcional: Si necesitas que las metas (calorías, macros) también sean las de ese día
        val stats = statsHistory[dateString]
        if (stats != null) {
            dailyCalories = stats.caloriesGoal
            // Las metas de macros se calculan solas en los getters si dailyCalories cambia
        }
    }
    // ==========================================
    // FUNCIONES: PERFIL Y UTILIDADES
    // ==========================================

    fun updateWeight(newWeight: Int) {
        weight = newWeight
        saveUserData()
        saveDailyHistory(LocalDate.now().toString())
    }

    fun updateLanguage(langCode: String) {
        language = langCode
        saveUserData()
    }

    fun updatePhysicalData(w: Int, h: Int, a: Int, g: String, goal: String) {
        weight = w
        height = h
        age = a
        gender = g
        goalType = goal
        calculateGoals()
        saveUserData()
        saveDailyHistory(LocalDate.now().toString())
    }

    fun markDataAsReady() {
        dataReadyToSync = true
        saveUserData()
    }

    fun syncAllData() {
        if (!isPremium) return

        viewModelScope.launch {
            MySQLRepository.saveDailyFoodLog(LocalDate.now().toString(), loggedFoods.toList())
            val stats = DailyStats(
                date = LocalDate.now().toString(),
                caloriesIn = totalCalories,
                caloriesGoal = dailyCalories,
                caloriesBurned = totalCaloriesBurned + fastingCaloriesBurned,
                waterIntake = waterIntake,
                weight = weight,
                fastingHours = fastingTimeInHours,
                steps = 0
            )
            MySQLRepository.saveDailyStats(stats)
        }
    }

    fun uploadLocalHistoryToFirebase() {
        if (!isPremium) return

        viewModelScope.launch(Dispatchers.IO) {
            MySQLRepository.saveOnboardingData(
                email = userEmail, // <--- AGREGAR AQUÍ
                userName = userName,
                weight = weight,
                height = height,
                age = age,
                gender = gender,
                goalType = goalType,
                activityLevel = activityLevel,
                dailyCalories = dailyCalories,
                proteinGoal = proteinGoal,
                carbsGoal = carbsGoal,
                fatGoal = fatGoal,
                waterGoal = waterGoal,
                workoutGoal = workoutCalorieGoal
            )

            val localStats = getHistoryStats()
            val localFoods = getAllFoodHistory()

            localStats.forEach { (date, stats) ->
                val statsToUpload = stats.copy(date = date)
                MySQLRepository.saveDailyStats(statsToUpload)
            }

            localFoods.forEach { (date, foods) ->
                MySQLRepository.saveDailyFoodLog(date, foods)
            }

            syncAllData()
        }
    }

    // NUEVO: Sincroniza los datos usando MySQL (PROTEGIDO)

    fun syncDataFromFirebaseOnLogin() {
        viewModelScope.launch(Dispatchers.IO) {
            isSyncing = true
            val today = LocalDate.now().toString()

            try {
                checkSubscriptionStatus()

                // --- FASE 1: PERFIL ---
                val cloudProfile = MySQLRepository.getUserData()
                if (cloudProfile != null && cloudProfile["onboardingCompleted"] as? Boolean == true) {
                    try {
                        @Suppress("UNCHECKED_CAST")
                        val profile = cloudProfile["profile"] as? Map<String, Any>
                        @Suppress("UNCHECKED_CAST")
                        val goals = cloudProfile["goals"] as? Map<String, Any>

                        if (profile != null && goals != null) {
                            userName = profile["userName"] as? String ?: userName
                            weight = (profile["weight"] as? Double)?.toInt() ?: weight
                            height = (profile["height"] as? Double)?.toInt() ?: height
                            age = (profile["age"] as? Double)?.toInt() ?: age
                            gender = profile["gender"] as? String ?: gender
                            goalType = goals["goalType"] as? String ?: goalType
                            activityLevel = goals["activityLevel"] as? String ?: activityLevel
                            dailyCalories = (goals["dailyCalories"] as? Double)?.toInt() ?: dailyCalories

                            onboardingCompleted = true
                            saveUserData()
                        }
                    } catch (e: Exception) { e.printStackTrace() }
                }

                // --- FASE 2: DATOS DE HOY ---
                // Descargamos Comidas
                val todayFoods = MySQLRepository.getDailyFoodLog()
                if (todayFoods.isNotEmpty()) {
                    restoreLoggedFoods(todayFoods)
                }

                // Descargamos Stats
                val allStats = MySQLRepository.getStatsHistory()
                val todayStats = allStats[today]

                if (todayStats != null) {
                    waterIntake = todayStats.waterIntake
                    totalCaloriesBurned = todayStats.caloriesBurned
                    fastingTimeInHours = todayStats.fastingHours
                    if (todayStats.weight > 0) weight = todayStats.weight
                    saveUserData()
                }

            } catch (e: Exception) {
                android.util.Log.e("RabEatSync", "Error en sincronización: ${e.message}")
                e.printStackTrace()
            } finally {
                // 🔥 EL CAMBIO CLAVE: Guardamos la fecha SIEMPRE, haya error o no.
                // Esto impide que checkNewDay piense que es un día nuevo y resetee todo.
                sharedPreferences.edit().putString("lastLoginDate", today).commit()

                // Ahora es seguro verificar
                checkNewDay()

                isSyncing = false
            }
        }
    }
    fun clearAllData() {
        sharedPreferences.edit().clear().apply()
    }

    fun completeOnboarding() {
        onboardingCompleted = true
        calculateGoals()
        sharedPreferences.edit().putString("lastLoginDate", LocalDate.now().toString()).apply()
        saveUserData()
    }

    fun calculateGoals() {
        val goals = NutritionCalculator.calculateDailyGoals(
            weightKg = weight,
            heightCm = height,
            ageYears = age,
            gender = gender,
            activityLevel = activityLevel,
            goalType = goalType
        )
        dailyCalories = goals.dailyCalories
        waterGoal = goals.waterGoal
        workoutCalorieGoal = goals.workoutCalorieGoal
    }

    fun handleGoogleSignIn(displayName: String?, email: String?, profilePictureUri: Uri?) {
        userName = displayName ?: ""
        userEmail = email ?: "" // <--- GUARDAMOS EL EMAIL
        profilePictureUri?.let { saveImageToInternalStorage(it) }
    }

    fun updatePhotoUri(uri: Uri?) {
        uri?.let {
            viewModelScope.launch(Dispatchers.IO) {
                saveImageToInternalStorage(it)
                saveUserData()
            }
        }
    }

    private fun saveImageToInternalStorage(uri: Uri) {
        try {
            val context = getApplication<Application>().applicationContext
            val inputStream = if (uri.scheme?.startsWith("http") == true) {
                java.net.URL(uri.toString()).openStream()
            } else {
                context.contentResolver.openInputStream(uri)
            }

            val profileDir = File(context.filesDir, "profile")
            if (!profileDir.exists()) profileDir.mkdirs()
            val file = File(profileDir, "profile_picture.jpg")
            val outputStream = FileOutputStream(file)
            inputStream?.copyTo(outputStream)
            photoUri = file.toUri()
            inputStream?.close()
            outputStream.close()
        } catch (e: Exception) { e.printStackTrace() }
    }

    fun getCurrentDateFormatted(): String {
        return try {
            val formatter = DateTimeFormatter.ofPattern("EEEE, d 'de' MMMM", Locale("es", "ES"))
            LocalDate.now().format(formatter).replaceFirstChar { it.uppercase() }
        } catch (e: Exception) { "Hoy" }
    }

    // ==========================================
    // FUNCIONES: NOTIFICACIONES DE AYUNO
    // ==========================================

    private val FASTING_NOTIFICATION_ID = 4001

    fun showOngoingFastingNotification(durationHours: Long) {
        val context = getApplication<Application>().applicationContext
        val endTime = System.currentTimeMillis() + TimeUnit.HOURS.toMillis(durationHours)

        // 1. Intent para detener el ayuno (Botón Acción)
        val stopIntent = Intent(context, FastingActionReceiver::class.java).apply {
            action = "STOP_FASTING"
        }
        val stopPendingIntent: PendingIntent = PendingIntent.getBroadcast(
            context, 0, stopIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        // 2. Intent para abrir la pantalla de Ayuno (Al tocar la notificación)
        val contentIntent = getOpenAppPendingIntent(context, "fasting_screen")

        // 3. Cargamos la imagen personalizada (img_fasting)
        val largeIcon = android.graphics.BitmapFactory.decodeResource(context.resources, R.drawable.img_fasting)

        val builder = NotificationCompat.Builder(context, com.cfdevelopment.RabEat.rab_CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_stat_rab)
            .setLargeIcon(largeIcon) // <--- IMAGEN AGREGADA
            .setContentTitle("Ayuno en progreso...")
            .setContentText("Meta: $durationHours horas")
            .setPriority(NotificationCompat.PRIORITY_LOW)
            .setOngoing(true)
            .setOnlyAlertOnce(true)
            .setWhen(endTime)
            .setShowWhen(true)
            .setUsesChronometer(true)
            .setChronometerCountDown(true)
            .setContentIntent(contentIntent) // <--- NAVEGACIÓN AGREGADA
            .addAction(0, "Detener", stopPendingIntent)

        with(NotificationManagerCompat.from(context)) {
            notify(FASTING_NOTIFICATION_ID, builder.build())
        }
    }

    // ==========================================
    // NUEVO: SISTEMA DE RECORDATORIOS
    // ==========================================

    fun scheduleDailyReminders() {
        val workManager = WorkManager.getInstance(getApplication())

        val waterReminderRequest = PeriodicWorkRequestBuilder<WaterReminderWorker>(1, TimeUnit.HOURS)
            .build()

        workManager.enqueueUniquePeriodicWork(
            "WaterReminder",
            ExistingPeriodicWorkPolicy.KEEP,
            waterReminderRequest
        )

        val now = Calendar.getInstance()
        val targetActivityTime = Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, 16)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
        }
        if (now.after(targetActivityTime)) {
            targetActivityTime.add(Calendar.DAY_OF_YEAR, 1)
        }
        val activityDelay = targetActivityTime.timeInMillis - now.timeInMillis

        val activityReminderRequest = OneTimeWorkRequestBuilder<ActivityReminderWorker>()
            .setInitialDelay(activityDelay, TimeUnit.MILLISECONDS)
            .build()

        workManager.enqueueUniqueWork("ActivityReminder", ExistingWorkPolicy.REPLACE, activityReminderRequest)

        val targetSummaryTime = Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, 22)
            set(Calendar.MINUTE, 0)
        }
        if (now.after(targetSummaryTime)) {
            targetSummaryTime.add(Calendar.DAY_OF_YEAR, 1)
        }
        val summaryDelay = targetSummaryTime.timeInMillis - now.timeInMillis

        val dailySummaryRequest = OneTimeWorkRequestBuilder<DailySummaryWorker>()
            .setInitialDelay(summaryDelay, TimeUnit.MILLISECONDS)
            .build()

        workManager.enqueueUniqueWork("DailySummary", ExistingWorkPolicy.REPLACE, dailySummaryRequest)
    }

    fun scheduleFastingNotification(durationHours: Long) {
        val delayInMillis = durationHours * 60 * 60 * 1000
        val request = OneTimeWorkRequestBuilder<FastingNotificationWorker>()
            .setInitialDelay(delayInMillis, TimeUnit.MILLISECONDS)
            .build()

        WorkManager.getInstance(getApplication()).enqueueUniqueWork("FastingTimer", ExistingWorkPolicy.REPLACE, request)
    }

    fun cancelFastingNotification() {
        WorkManager.getInstance(getApplication()).cancelUniqueWork("FastingTimer")
        NotificationManagerCompat.from(getApplication()).cancel(FASTING_NOTIFICATION_ID)
    }

    // ==========================================
    // PERSISTENCIA DE DATOS (SAVE/LOAD)
    // ==========================================

    fun saveUserData() {
        with(sharedPreferences.edit()) {
            putBoolean("dataReadyToSync", dataReadyToSync)
            putBoolean("onboardingCompleted", onboardingCompleted)
            putString("userEmail", userEmail) // <--- AGREGAR ESTO
            putString("userName", userName)
            putString("photoUri", photoUri?.toString())
            putInt("weight", weight); putInt("height", height); putInt("age", age)
            putString("language", language)
            putBoolean("isPremium", isPremium)
            putString("gender", gender); putString("activityLevel", activityLevel); putString("goalType", goalType)

            putInt("dailyCalories", dailyCalories)
            putInt("waterGoal", waterGoal)
            putInt("workoutCalorieGoal", workoutCalorieGoal)

            putInt("waterIntake", waterIntake)
            putLong("lastWaterLogTime", lastWaterLogTime)
            putInt("totalCaloriesBurned", totalCaloriesBurned)
            putInt("fastingTimeInHours", fastingTimeInHours)
            putInt("fastingCaloriesBurned", fastingCaloriesBurned)
            putBoolean("isFastingActive", isFastingActive)
            putLong("fastingStartTimestamp", fastingStartTimestamp)

            putString("loggedFoods", gson.toJson(loggedFoods))
            putString("loggedExercises", gson.toJson(loggedExercises))
            putString("workoutLogs", gson.toJson(workoutLogs))

            putInt("streakDays", streakDays)

            apply()
        }
    }

    fun loadUserData() {
        try {
            dataReadyToSync = sharedPreferences.getBoolean("dataReadyToSync", false)
            onboardingCompleted = sharedPreferences.getBoolean("onboardingCompleted", false)
            userName = sharedPreferences.getString("userName", "") ?: ""
            userEmail = sharedPreferences.getString("userEmail", "") ?: "" // <--- AGREGAR ESTO
            photoUri = sharedPreferences.getString("photoUri", null)?.toUri()

            isPremium = sharedPreferences.getBoolean("isPremium", false)
            weight = sharedPreferences.getInt("weight", 70)
            height = sharedPreferences.getInt("height", 175)
            age = sharedPreferences.getInt("age", 25)
            gender = sharedPreferences.getString("gender", "Hombre") ?: "Hombre"

            val savedLanguage = sharedPreferences.getString("language", null)
            if (savedLanguage != null) {
                language = savedLanguage
            } else {
                val systemLang = Locale.getDefault().language
                language = if (systemLang in listOf("en", "pt", "fr")) systemLang else "es"
            }

            activityLevel = sharedPreferences.getString("activityLevel", "Sedentario") ?: "Sedentario"
            goalType = sharedPreferences.getString("goalType", "Perder") ?: "Perder"

            dailyCalories = sharedPreferences.getInt("dailyCalories", 2000)
            waterGoal = sharedPreferences.getInt("waterGoal", 2000)
            workoutCalorieGoal = sharedPreferences.getInt("workoutCalorieGoal", 400)

            waterIntake = sharedPreferences.getInt("waterIntake", 0)
            lastWaterLogTime = sharedPreferences.getLong("lastWaterLogTime", 0)
            totalCaloriesBurned = sharedPreferences.getInt("totalCaloriesBurned", 0)
            streakDays = sharedPreferences.getInt("streakDays", 1)
            fastingTimeInHours = sharedPreferences.getInt("fastingTimeInHours", 0)
            fastingCaloriesBurned = sharedPreferences.getInt("fastingCaloriesBurned", 0)
            isFastingActive = sharedPreferences.getBoolean("isFastingActive", false)
            fastingStartTimestamp = sharedPreferences.getLong("fastingStartTimestamp", 0)

            val foodsJson = sharedPreferences.getString("loggedFoods", "[]")
            val foodType = object : TypeToken<List<FoodItem>>() {}.type
            val loadedFoods: List<FoodItem> = gson.fromJson(foodsJson, foodType) ?: emptyList()
            loggedFoods.clear(); loggedFoods.addAll(loadedFoods)

            val exercisesJson = sharedPreferences.getString("loggedExercises", "[]")
            val exerciseType = object : TypeToken<List<WorkoutExercise>>() {}.type
            val loadedExercises: List<WorkoutExercise> = gson.fromJson(exercisesJson, exerciseType) ?: emptyList()
            loggedExercises.clear(); loggedExercises.addAll(loadedExercises)

            // --- AGREGAR ESTE BLOQUE ---
            val workoutHistoryJson = sharedPreferences.getString("workoutHistory", "{}")
            val workoutHistoryType = object : TypeToken<Map<String, List<WorkoutLogEntry>>>() {}.type
            workoutHistory = gson.fromJson(workoutHistoryJson, workoutHistoryType) ?: emptyMap()
            val workoutLogsJson = sharedPreferences.getString("workoutLogs", "[]")
            val workoutLogsType = object : TypeToken<List<WorkoutLogEntry>>() {}.type
            val loadedWorkoutLogs: List<WorkoutLogEntry> = gson.fromJson(workoutLogsJson, workoutLogsType) ?: emptyList()
            workoutLogs.clear(); workoutLogs.addAll(loadedWorkoutLogs)
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    // --- FUNCIÓN DE AUTO-GUARDADO BLINDADA ---
    fun uploadDailyStats() {
        viewModelScope.launch(Dispatchers.IO) {
            if (isPremium && !isSyncing) {
                try {
                    val today = LocalDate.now().toString()

                    val stats = DailyStats(
                        date = today,
                        caloriesIn = totalCalories,
                        caloriesGoal = dailyCalories,
                        waterIntake = waterIntake,
                        weight = weight, // OJO: Si weight es Double en VM, conviértelo a Int si DailyStats lo pide Int
                        caloriesBurned = totalCaloriesBurned + fastingCaloriesBurned,
                        fastingHours = fastingTimeInHours,
                        steps = 0,

                        // --- AQUÍ ESTÁ LA CLAVE ---
                        protein = totalProtein, // Usamos los getters que ya tienes
                        carbs = totalCarbs,
                        fat = totalFat
                    )
                    // 1. Guardar Estadísticas (Agua, Peso, etc.) - Esto siempre es seguro
                    MySQLRepository.saveDailyStats(stats)
                    // --- 3. NUEVO: RESPALDAR ENTRENAMIENTOS ---
                    // Verifica que la lista no esté vacía para no hacer llamadas innecesarias
                    if (workoutLogs.isNotEmpty()) {
                        // NOTA: Debes tener esta función 'saveDailyWorkoutLog' creada en tu MySQLRepository
                        // Si no la tienes, avísame para darte el código del repositorio.
                        MySQLRepository.saveDailyWorkoutLog(today, workoutLogs.toList())
                    }
                    // 2. Guardar Comidas (PROTECCIÓN CRÍTICA)
                    // Solo sobrescribimos la nube si tenemos datos locales.
                    // Si loggedFoods está vacío, asumimos que pudo ser un error de carga y NO borramos la nube.
                    if (loggedFoods.isNotEmpty()) {
                        MySQLRepository.saveDailyFoodLog(today, loggedFoods.toList())
                    } else {
                        android.util.Log.d("RabEatDB", "Auto-guardado: Lista vacía, ignorando subida de comida para proteger datos.")
                    }

                } catch (e: Exception) {
                    e.printStackTrace()
                }
            }
        }
    }
    fun getFoodHistoryForDate(date: String): List<FoodItem> {
        // 1. Buscamos en el mapa en memoria
        val fromMemory = foodHistory[date]
        if (!fromMemory.isNullOrEmpty()) return fromMemory

        // 2. Si falla, intentamos recargar desde SharedPreferences (Respaldo)
        return try {
            val json = sharedPreferences.getString("foodHistory", "{}")
            val type = object : TypeToken<Map<String, List<FoodItem>>>() {}.type
            val history: Map<String, List<FoodItem>> = gson.fromJson(json, type) ?: emptyMap()
            history[date] ?: emptyList()
        } catch (e: Exception) {
            emptyList()
        }
    }
}

