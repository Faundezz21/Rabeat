package com.cfdevelopment.RabEat

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.graphics.BitmapFactory
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import com.cfdevelopment.RabEat.R
import android.Manifest
import android.content.pm.PackageManager
import androidx.core.app.ActivityCompat

// ID del canal constante
const val rab_CHANNEL_ID = "rab_CHANNEL_ID"

// CONSTANTES DE RUTAS
const val ROUTE_WATER = "water_screen"
const val ROUTE_FASTING = "fasting_screen"
const val ROUTE_MEAL = "meal_screen"
const val ROUTE_SUMMARY = "summary_screen"

fun createNotificationChannel(context: Context) {
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
        val name = "RabEat Recordatorios"
        val descriptionText = "Notificaciones de progreso, comidas y ayuno"
        val importance = NotificationManager.IMPORTANCE_DEFAULT
        val channel = NotificationChannel(rab_CHANNEL_ID, name, importance).apply {
            description = descriptionText
        }
        val notificationManager: NotificationManager =
            context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        notificationManager.createNotificationChannel(channel)
    }
}

fun getOpenAppPendingIntent(context: Context, destinationRoute: String? = null): PendingIntent? {
    val intent = context.packageManager.getLaunchIntentForPackage(context.packageName)?.apply {
        flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        if (destinationRoute != null) {
            putExtra("NAVIGATION_ROUTE", destinationRoute)
        }
    }

    return if (intent != null) {
        PendingIntent.getActivity(
            context,
            destinationRoute?.hashCode() ?: 0,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
    } else null
}

/**
 * Función mejorada para aceptar un icono personalizado (largeIconRes)
 */
fun sendrabNotification(
    context: Context,
    title: String,
    content: String,
    destinationRoute: String? = null,
    largeIconRes: Int? = null // NUEVO PARÁMETRO
) {
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
        if (ActivityCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED) {
            return
        }
    }

    try {
        // Usamos la imagen personalizada si existe, si no, usamos el launcher por defecto
        val iconToUse = largeIconRes ?: R.mipmap.ic_launcher
        val largeIcon = BitmapFactory.decodeResource(context.resources, iconToUse)

        val contentIntent = getOpenAppPendingIntent(context, destinationRoute)

        val builder = NotificationCompat.Builder(context, rab_CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_stat_rab)
            .setLargeIcon(largeIcon) // Esto pone la imagen a la DERECHA
            .setContentTitle(title)
            .setContentText(content)
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .setAutoCancel(true)
            .setContentIntent(contentIntent)
        // --- CAMBIO AQUÍ ---
        // Eliminamos .setStyle(BigTextStyle) para evitar que la expansión oculte el icono.
        // Si el texto es muy largo, se cortará con "...", pero el icono se mantendrá visible.
        // .setStyle(NotificationCompat.BigTextStyle().bigText(content))

        with(NotificationManagerCompat.from(context)) {
            notify(System.currentTimeMillis().toInt(), builder.build())
        }
    } catch (e: SecurityException) {
        e.printStackTrace()
    } catch (e: Exception) {
        e.printStackTrace()
    }
}