package com.cfdevelopment.RabEat.receivers

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.graphics.BitmapFactory // <--- IMPORTANTE: Necesario para la imagen
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import com.cfdevelopment.RabEat.R
import com.cfdevelopment.RabEat.rab_CHANNEL_ID
import java.time.Duration
import java.time.Instant
import java.time.LocalDateTime
import java.time.ZoneId

class FastingActionReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action == "STOP_FASTING") {
            val prefs = context.getSharedPreferences("rabPrefs", Context.MODE_PRIVATE)
            val isActive = prefs.getBoolean("isFastingActive", false)
            val startTimestamp = prefs.getLong("fastingStartTimestamp", 0)
            val userName = prefs.getString("userName", "Campeón") ?: "Campeón"

            if (isActive && startTimestamp > 0L) {
                // 1. Calcular duración
                val startTime = LocalDateTime.ofInstant(Instant.ofEpochMilli(startTimestamp), ZoneId.systemDefault())
                val endTime = LocalDateTime.now()
                var duration = Duration.between(startTime, endTime)
                if (duration.isNegative) duration = duration.plusDays(1)

                val hours = duration.toHours().toInt()
                val seconds = duration.seconds

                // 2. Calcular calorías
                val weight = prefs.getInt("weight", 70)
                val height = prefs.getInt("height", 175)
                val age = prefs.getInt("age", 25)
                val gender = prefs.getString("gender", "Hombre") ?: "Hombre"

                val bmr = if (gender == "Hombre") {
                    (10 * weight) + (6.25 * height) - (5 * age) + 5
                } else {
                    (10 * weight) + (6.25 * height) - (5 * age) - 161
                }
                val hourlyRate = bmr / 24.0
                val burned = (hourlyRate * (seconds / 3600.0)).toInt()

                // 3. Actualizar Datos (Persistencia)
                val currentFastingHours = prefs.getInt("fastingTimeInHours", 0)
                val currentFastingCalories = prefs.getInt("fastingCaloriesBurned", 0)

                prefs.edit()
                    .putBoolean("isFastingActive", false)
                    .putLong("fastingStartTimestamp", 0)
                    .putInt("fastingTimeInHours", currentFastingHours + hours)
                    .putInt("fastingCaloriesBurned", currentFastingCalories + burned)
                    .apply()

                // 4. Actualizar la notificación con la imagen
                try {
                    // CARGAMOS LA IMAGEN DEL CONEJO (AYUNO)
                    val largeIcon = BitmapFactory.decodeResource(context.resources, R.drawable.img_fasting)

                    val updatedBuilder = NotificationCompat.Builder(context, rab_CHANNEL_ID)
                        .setSmallIcon(R.drawable.ic_stat_rab)
                        .setLargeIcon(largeIcon) // <--- AQUI AGREGAMOS LA FOTO
                        .setContentTitle("Ayuno guardado ✅")
                        .setContentText("¡Bien hecho, $userName! $hours horas registradas.")
                        .setPriority(NotificationCompat.PRIORITY_LOW)
                        .setAutoCancel(true)
                        .setTimeoutAfter(5000) // Desaparece sola en 5 segundos

                    with(NotificationManagerCompat.from(context)) {
                        notify(4001, updatedBuilder.build())
                    }
                } catch (e: SecurityException) {
                    e.printStackTrace()
                }
            }
        }
    }
}