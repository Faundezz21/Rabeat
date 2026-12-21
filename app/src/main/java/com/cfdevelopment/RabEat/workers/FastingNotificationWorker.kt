package com.cfdevelopment.RabEat.workers

import com.cfdevelopment.RabEat.R
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.graphics.BitmapFactory
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.cfdevelopment.RabEat.rab_CHANNEL_ID
import com.cfdevelopment.RabEat.receivers.FastingActionReceiver
import com.cfdevelopment.RabEat.getOpenAppPendingIntent
import com.cfdevelopment.RabEat.ROUTE_FASTING

class FastingNotificationWorker(private val context: Context, params: WorkerParameters) : CoroutineWorker(context, params) {
    override suspend fun doWork(): Result {
        val prefs = context.getSharedPreferences("rabPrefs", Context.MODE_PRIVATE)
        val userName = prefs.getString("userName", "Campeón") ?: "Usuario"

        val stopIntent = Intent(context, FastingActionReceiver::class.java).apply {
            action = "STOP_FASTING"
        }
        val stopPendingIntent: PendingIntent =
            PendingIntent.getBroadcast(context, 0, stopIntent, PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE)

        val openAppPendingIntent = getOpenAppPendingIntent(context, ROUTE_FASTING)

        // CARGAMOS LA IMAGEN DE AYUNO PERSONALIZADA
        val largeIcon = BitmapFactory.decodeResource(context.resources, R.drawable.img_fasting)

        val builder = NotificationCompat.Builder(context, rab_CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_stat_rab)
            .setLargeIcon(largeIcon) // <--- Aquí va el conejo con el reloj/pizarra
            .setContentTitle("¡Lo lograste, $userName! 🎉")
            .setContentText("Has completado tu objetivo de ayuno. Toca para ver detalles.")
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setAutoCancel(true)
            .setContentIntent(openAppPendingIntent)
            .addAction(R.drawable.ic_stat_rab, "Detener y Guardar", stopPendingIntent)

        try {
            with(NotificationManagerCompat.from(context)) {
                notify(4001, builder.build())
            }
        } catch (e: SecurityException) {
            // Manejo de permisos
        }

        return Result.success()
    }
}