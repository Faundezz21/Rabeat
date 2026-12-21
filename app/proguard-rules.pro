# ----------------------------------------------------------------------------
# CONFIGURACIÓN BÁSICA DE ANDROID
# ----------------------------------------------------------------------------
# Mantener información de líneas y archivos para que los reportes de errores (Crashlytics)
# sean legibles y te digan exactamente dónde falló la app.
-keepattributes SourceFile,LineNumberTable
-renamesourcefileattribute SourceFile

# Mantener anotaciones (necesario para Retrofit, GSON, Hilt, Room, etc.)
-keepattributes *Annotation*
-keepattributes Signature
-keepattributes InnerClasses
-keepattributes EnclosingMethod

# ----------------------------------------------------------------------------
# 1. TU APLICACIÓN (CRÍTICO)
# ----------------------------------------------------------------------------
# ESTA ES LA REGLA MÁS IMPORTANTE:
# Protege todas tus clases de datos (Data Classes) dentro del paquete .data
# Si no pones esto, GSON no podrá leer el JSON de tu API PHP porque los nombres
# de las variables (userName, calories) se cambiarán a 'a', 'b', 'c'.
-keep class com.cfdevelopment.RabEat.data.** { *; }

# Mantener clases referenciadas en XML (si usas layouts antiguos o Manifest)
-keep class **.R$* { *; }

# ----------------------------------------------------------------------------
# 2. RETROFIT & OKHTTP & GSON (Tu conexión con la API y Base de Datos)
# ----------------------------------------------------------------------------
# Evita advertencias de OkHttp
-dontwarn okhttp3.**
-dontwarn okio.**
-dontwarn javax.annotation.**

# Reglas de Retrofit 2
-keep class retrofit2.** { *; }
-keepattributes Signature
-keepattributes Exceptions

# Reglas de GSON (Para que convierta el JSON a objetos Kotlin correctamente)
-keep class com.google.gson.** { *; }
-keep class sun.misc.Unsafe { *; }
-keep class com.google.gson.stream.** { *; }

# Proteger los nombres serializados (@SerializedName) para que coincidan con la BD
-keepclassmembers,allowobfuscation class * {
    @com.google.gson.annotations.SerializedName <fields>;
}

# ----------------------------------------------------------------------------
# 3. FIREBASE & GOOGLE SERVICES
# ----------------------------------------------------------------------------
-keep class com.google.firebase.** { *; }
-keep class com.google.android.gms.** { *; }
-dontwarn com.google.android.gms.**
-dontwarn com.google.firebase.**

# Crashlytics (si lo usas en el futuro)
-keep class com.google.firebase.crashlytics.** { *; }

# Google Auth & Credentials
-keep class androidx.credentials.** { *; }

# ----------------------------------------------------------------------------
# 4. REVENUECAT (Pagos y Suscripciones)
# ----------------------------------------------------------------------------
-keep class com.revenuecat.** { *; }
-dontwarn com.revenuecat.**

# ----------------------------------------------------------------------------
# 5. JETPACK COMPOSE & COROUTINES
# ----------------------------------------------------------------------------
# Compose generalmente maneja sus reglas, pero estas ayudan a evitar advertencias
-dontwarn androidx.compose.**
-keep class androidx.compose.** { *; }

# Kotlin Coroutines
-keep class kotlinx.coroutines.** { *; }
-keepclassmembers class kotlinx.coroutines.** {
    volatile <fields>;
}

# ----------------------------------------------------------------------------
# 6. COIL (Carga de imágenes)
# ----------------------------------------------------------------------------
-keep class coil.** { *; }
-dontwarn coil.**

# ----------------------------------------------------------------------------
# 7. ML KIT & CAMERA (Escaneo de códigos de barra)
# ----------------------------------------------------------------------------
-keep class com.google.mlkit.** { *; }
-keep class androidx.camera.** { *; }
-dontwarn com.google.mlkit.**

# ----------------------------------------------------------------------------
# 8. IA GENERATIVA (Google Gemini)
# ----------------------------------------------------------------------------
-keep class com.google.ai.client.generativeai.** { *; }