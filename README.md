<p align="center">
  <img src="docs/logo.png" alt="RabEat Logo" width="120" />
</p>

# RabEat

Aplicacion Android nativa de nutricion, ayuno intermitente y entrenamiento con analisis multimodal de comidas mediante IA.

## Funcionalidades principales

- **Analisis de comidas con IA:** Deteccion de platos, calorias y macronutrientes a partir de fotos o texto usando Google Gemini (`gemini-2.5-flash`).
- **Escaner y catalogo:** Lectura de codigos de barras con CameraX + ML Kit y base local de recetas en JSON.
- **Calculo nutricional y metas:** Estimacion de TMB/TDEE (Mifflin-St Jeor), hidratacion y gasto calorico por actividad y ayuno en [NutritionCalculator](app/src/main/java/com/cfdevelopment/RabEat/domain/NutritionCalculator.kt).
- **Ayuno y recordatorios:** Seguimiento en segundo plano y notificaciones programadas con WorkManager.
- **Sincronizacion y auth:** Inicio de sesion con Google (Credential Manager + Firebase Auth) y cliente REST con Retrofit + interceptor de API Key.

## Arquitectura

```mermaid
flowchart LR
    UI["Jetpack Compose UI (Screens & Components)"] --> VM["ViewModels (StateFlow / Compose State)"]
    VM --> Domain["Domain (NutritionCalculator)"]
    VM --> Repo["Repositories (FoodRepository, MySQLRepository)"]
    VM --> AI["Gemini SDK (generativeai)"]
    Repo --> API["Retrofit + OkHttp (Auth Interceptor)"]
    Repo --> Assets["Assets JSON"]
```

## Stack tecnico

- **Lenguaje y UI:** Kotlin, Jetpack Compose, Material 3, Navigation Compose
- **IA y Vision:** Google Gemini (`generativeai`), CameraX, ML Kit Barcode Scanning
- **Red y Datos:** Retrofit 2, OkHttp, Gson, SharedPreferences
- **Auth y Background:** Firebase Auth, Credential Manager, WorkManager
- **Monetizacion:** RevenueCat, Google Mobile Ads (IDs de prueba)
- **Testing:** JUnit 4, AndroidX Test

## Configuracion (Opcional)

El proyecto compila sin necesidad de agregar claves ni `google-services.json`. Si deseas habilitar los servicios externos (IA, autenticacion y pagos):

1. Copia `local.properties.example` como `local.properties` y completa tus credenciales.
2. Copia `app/google-services.json.example` como `app/google-services.json` con la configuracion de tu proyecto en Firebase Console.
3. Abre el proyecto en Android Studio y sincroniza Gradle.

## Compilacion y tests

```bash
./gradlew assembleDebug
./gradlew testDebugUnitTest
```
