package com.cfdevelopment.RabEat.workers

import android.content.Context
import androidx.work.CoroutineWorker
import androidx.work.ExistingWorkPolicy
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.WorkerParameters
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import com.cfdevelopment.RabEat.R
import com.cfdevelopment.RabEat.data.FoodItem
import com.cfdevelopment.RabEat.sendrabNotification
import com.cfdevelopment.RabEat.ROUTE_WATER
import com.cfdevelopment.RabEat.ROUTE_MEAL
import com.cfdevelopment.RabEat.ROUTE_SUMMARY
import java.util.Calendar
import java.util.concurrent.TimeUnit

/**
 * Worker para beber agua -> Usa img_water
 */
class WaterReminderWorker(private val context: Context, params: WorkerParameters) : CoroutineWorker(context, params) {
    override suspend fun doWork(): Result {
        val prefs = context.getSharedPreferences("rabPrefs", Context.MODE_PRIVATE)
        val userName = prefs.getString("userName", "") ?: ""
        val nameText = if (userName.isNotEmpty()) ", $userName" else ""

        val lastWaterLog = prefs.getLong("lastWaterLogTime", 0)
        val currentTime = System.currentTimeMillis()
        val hoursSinceLastLog = TimeUnit.MILLISECONDS.toHours(currentTime - lastWaterLog)
        val currentHour = Calendar.getInstance().get(Calendar.HOUR_OF_DAY)

        if (currentHour in 8..22 && (lastWaterLog == 0L || hoursSinceLastLog >= 2)) {
            sendrabNotification(
                context,
                "¡Hora de hidratarse$nameText! 💧",
                "Un vaso de agua mejorará tu rendimiento ahora mismo.",
                destinationRoute = ROUTE_WATER,
                largeIconRes = R.drawable.img_water
            )
        }
        return Result.success()
    }
}

/**
 * Worker para actividad física -> Usa img_exercise
 */
class ActivityReminderWorker(private val context: Context, params: WorkerParameters) : CoroutineWorker(context, params) {
    override suspend fun doWork(): Result {
        val prefs = context.getSharedPreferences("rabPrefs", Context.MODE_PRIVATE)
        val userName = prefs.getString("userName", "Campeón") ?: "Usuario"
        val totalCaloriesBurned = prefs.getInt("totalCaloriesBurned", 0)

        if (totalCaloriesBurned == 0) {
            sendrabNotification(
                context,
                "¡Vamos a movernos, $userName! 💪",
                "Aún no registras actividad hoy. Una caminata corta cuenta.",
                destinationRoute = ROUTE_SUMMARY,
                largeIconRes = R.drawable.img_exercise
            )
        } else if (totalCaloriesBurned < 200) {
            sendrabNotification(
                context,
                "Sigue así, $userName 🔥",
                "Llevas un buen ritmo, pero tu cuerpo puede dar un poco más.",
                destinationRoute = ROUTE_SUMMARY,
                largeIconRes = R.drawable.img_exercise
            )
        }

        val tomorrowRequest = OneTimeWorkRequestBuilder<ActivityReminderWorker>()
            .setInitialDelay(24, TimeUnit.HOURS)
            .build()

        WorkManager.getInstance(applicationContext).enqueueUniqueWork(
            "ActivityReminder",
            ExistingWorkPolicy.REPLACE,
            tomorrowRequest
        )

        return Result.success()
    }
}

/**
 * Worker para recordar comidas, snacks y bebidas -> Usa img_dashboard
 */
class MealReminderWorker(private val context: Context, params: WorkerParameters) : CoroutineWorker(context, params) {
    override suspend fun doWork(): Result {
        val prefs = context.getSharedPreferences("rabPrefs", Context.MODE_PRIVATE)
        val userName = prefs.getString("userName", "") ?: ""
        val nameVal = if (userName.isNotEmpty()) " $userName" else ""

        val currentHour = Calendar.getInstance().get(Calendar.HOUR_OF_DAY)
        var title = ""
        var content = ""

        // Variables por defecto
        var destinationRoute = ROUTE_MEAL
        var largeIconRes = R.drawable.img_dashboard

        when {
            // Buenos Dias (7 AM - 8 AM)
            currentHour in 7..8 -> {
                title = "¡Buenos días$nameVal! ☀️"
                content = "Espero que hayas descansado. ¿Preparamos un gran día?"
                destinationRoute = ROUTE_MEAL
                largeIconRes = R.drawable.img_goodmorning
            }

            // Desayuno (8 AM - 10 AM)
            currentHour in 8..10 -> {
                title = "¡Buenos días$nameVal! ☀️"
                content = "¿Ya registraste tu desayuno? Es la energía para tu día."
                destinationRoute = ROUTE_MEAL
                largeIconRes = R.drawable.img_breakfast
            }

            // Snack Matutino (11 AM - 12 PM)
            currentHour in 11..12 -> {
                largeIconRes = R.drawable.img_snack_apple
                title = "Hora del Snack 🍎"
                content = "Mantén tu metabolismo activo con una fruta o una bebida saludable."
            }

            // Almuerzo (1 PM - 3 PM)
            currentHour in 13..15 -> {
                largeIconRes = R.drawable.img_lunch
                title = "Hora del almuerzo 🥗"
                content = "No olvides registrar tus alimentos$nameVal. ¡Buen provecho!"
            }

            // Snack de Tarde / Once (4 PM - 6 PM)
            currentHour in 16..18 -> {
                largeIconRes = R.drawable.img_tea_coffee
                title = "Merienda o Bebida 🍵"
                content = "¿Un té, café o snack ligero? Regístralo para completar tu día, $nameVal."
            }

            // Cena (7 PM - 9 PM)
            currentHour in 19..21 -> {
                largeIconRes = R.drawable.img_dinner
                title = "Cena ligera 🌙"
                content = "Recuerda registrar tu última comida del día$nameVal."
            }

            // Descanso (10 PM - 7 AM) - Usamos OR (||) para rangos que cruzan la medianoche
            currentHour >= 22 || currentHour <= 7 -> {
                largeIconRes = R.drawable.img_descanso
                title = "Hora de Descansar 🌙"
                content = "El descanso es clave para tu progreso. ¡A recargar energías!, $nameVal."
            }
        }

        if (title.isNotEmpty()) {
            sendrabNotification(
                context,
                title,
                content,
                destinationRoute = destinationRoute,
                largeIconRes = largeIconRes
            )
        }

        return Result.success()
    }
}

/**
 * Worker de resumen diario -> Usa img_dashboard
 */
class DailySummaryWorker(private val context: Context, params: WorkerParameters) : CoroutineWorker(context, params) {
    override suspend fun doWork(): Result {
        val prefs = context.getSharedPreferences("rabPrefs", Context.MODE_PRIVATE)
        val userName = prefs.getString("userName", "Usuario") ?: "Usuario"

        val gson = Gson()
        val foodsJson = prefs.getString("loggedFoods", "[]")
        val foodType = object : TypeToken<List<FoodItem>>() {}.type
        val loadedFoods: List<FoodItem> = gson.fromJson(foodsJson, foodType) ?: emptyList()

        val totalCalories = loadedFoods.sumOf { it.calories }

        // Aquí obtenemos la meta tal cual se configuró en el Dashboard/Onboarding
        val goalCalories = prefs.getInt("dailyCalories", 2000)

        // Variables para la notificación
        var message = ""
        var iconRes = R.drawable.img_dashboard
        var destRoute = ROUTE_MEAL

        when {
            // Caso: No registró nada (Falta de hábito)
            totalCalories == 0 -> {
                message = "¡Ups! Hoy olvidaste registrar, $userName. La constancia es el secreto del éxito. ¡Mañana retomamos!"
                iconRes = R.drawable.img_malhabito
                destRoute = ROUTE_MEAL
            }
            // Caso: Comió muy poco (Menos del 80% de la meta)
            // Convertimos a Double para asegurar la comparación correcta
            totalCalories < (goalCalories * 0.8) -> {
                message = "Tu tanque de energía quedó bajo hoy, $userName. ¡No olvides nutrirte bien para rendir al máximo!"
                iconRes = R.drawable.img_sinenergia
                destRoute = ROUTE_MEAL
            }
            // Caso: En el rango ideal (Entre 80% y 100% de la meta)
            totalCalories <= goalCalories -> {
                message = "¡Impecable, $userName! Has clavado tus objetivos de hoy. Tu cuerpo te lo agradece. 🎯"
                iconRes = R.drawable.img_celebration
                destRoute = ROUTE_MEAL
            }
            // Caso: Se pasó (Más del 100% de la meta)
            else -> {
                message = "Un pequeño exceso hoy, $userName, pero es parte del proceso. ¡Mañana volvemos al foco con todo! 💪"
                iconRes = R.drawable.img_pasado
                destRoute = ROUTE_MEAL
            }
        }

        sendrabNotification(
            context,
            "Resumen del Día",
            message,
            destinationRoute = destRoute,
            largeIconRes = iconRes
        )

        val tomorrowRequest = OneTimeWorkRequestBuilder<DailySummaryWorker>()
            .setInitialDelay(24, TimeUnit.HOURS)
            .build()

        WorkManager.getInstance(applicationContext).enqueueUniqueWork(
            "DailySummary",
            ExistingWorkPolicy.REPLACE,
            tomorrowRequest
        )

        return Result.success()
    }
}