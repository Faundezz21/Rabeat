package com.cfdevelopment.RabEat

// --- IMPORTS GENERALES ---
import android.Manifest
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.platform.LocalContext
import androidx.core.content.ContextCompat
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.navigation
import androidx.navigation.compose.rememberNavController
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import com.cfdevelopment.RabEat.data.FoodRepository
import com.cfdevelopment.RabEat.ui.NavGraph
import com.cfdevelopment.RabEat.ui.AppScreen
import com.cfdevelopment.RabEat.ui.screens.*
import com.cfdevelopment.RabEat.ui.theme.RabTheme
import com.cfdevelopment.RabEat.ui.viewmodel.AuthViewModel
import com.cfdevelopment.RabEat.ui.viewmodel.AuthState
import com.cfdevelopment.RabEat.ui.viewmodel.OnboardingViewModel
import com.cfdevelopment.RabEat.workers.DailySummaryWorker
import com.cfdevelopment.RabEat.workers.MealReminderWorker
import com.cfdevelopment.RabEat.workers.WaterReminderWorker
import java.util.concurrent.TimeUnit
import com.revenuecat.purchases.Purchases
import com.revenuecat.purchases.interfaces.UpdatedCustomerInfoListener
import com.google.android.gms.ads.MobileAds
class MainActivity : ComponentActivity() {

    private val requestPermissionLauncher =
        registerForActivityResult(
            ActivityResultContracts.RequestMultiplePermissions()
        ) { permissions ->
            // Manejo de permisos
        }

    // --- IMPORTANTE: Captura intents cuando la app ya está abierta en segundo plano ---
    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent) // Actualiza el intent actual para que Compose lo vea
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        installSplashScreen()
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        MobileAds.initialize(this) {}
        // 1. Pedir permisos
        val permissionsToRequest = mutableListOf<String>()
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            permissionsToRequest.add(Manifest.permission.POST_NOTIFICATIONS)
        }
        permissionsToRequest.add(Manifest.permission.CAMERA)

        val permissionsNotGranted = permissionsToRequest.filter {
            ContextCompat.checkSelfPermission(this, it) != PackageManager.PERMISSION_GRANTED
        }

        if (permissionsNotGranted.isNotEmpty()) {
            requestPermissionLauncher.launch(permissionsNotGranted.toTypedArray())
        }

        // 2. Inicializar
        FoodRepository.initRecipes(applicationContext)
        createNotificationChannel(this)
        setupRecurringWork(applicationContext)

        setContent {
            RabTheme {
                val onboardingViewModel: OnboardingViewModel = viewModel()
                val authViewModel: AuthViewModel = viewModel()

                // --- CÓDIGO NUEVO: EL MONITOR MÁGICO ---
                // Esto se queda escuchando siempre. Si detecta una compra, actualiza la app sola.
                LaunchedEffect(Unit) {
                    Purchases.sharedInstance.updatedCustomerInfoListener = UpdatedCustomerInfoListener { customerInfo ->
                        // Verificamos si tiene el permiso "pro_acces" (ojo, con una sola 's' como en tu foto)
                        val isPremium = customerInfo.entitlements["pro_acces"]?.isActive == true

                        // Actualizamos el ViewModel principal
                        onboardingViewModel.setPremiumStatus(isPremium)

                        // Log para que veas que funciona
                        android.util.Log.d("RevenueCat", "Cambio detectado en vivo: Premium = $isPremium")
                    }
                }
                // ----------------------------------------

                rabApp(
                    onboardingViewModel = onboardingViewModel,
                    authViewModel = authViewModel
                )
            }
        }
    }

    private fun setupRecurringWork(context: Context) {
        val workManager = WorkManager.getInstance(context)

        val waterRequest = PeriodicWorkRequestBuilder<WaterReminderWorker>(2, TimeUnit.HOURS).build()
        workManager.enqueueUniquePeriodicWork("WaterReminder", ExistingPeriodicWorkPolicy.KEEP, waterRequest)

        val mealRequest = PeriodicWorkRequestBuilder<MealReminderWorker>(1, TimeUnit.HOURS).build()
        workManager.enqueueUniquePeriodicWork("MealReminder", ExistingPeriodicWorkPolicy.KEEP, mealRequest)

        val summaryRequest = PeriodicWorkRequestBuilder<DailySummaryWorker>(24, TimeUnit.HOURS)
            .setInitialDelay(12, TimeUnit.HOURS)
            .build()
        workManager.enqueueUniquePeriodicWork("DailySummaryPeriodic", ExistingPeriodicWorkPolicy.KEEP, summaryRequest)
    }
}

@Composable
fun rabApp(onboardingViewModel: OnboardingViewModel, authViewModel: AuthViewModel) {
    val navController = rememberNavController()
    val authState by authViewModel.authState.collectAsState()

    // Acceso al Intent para Deep Linking (Notificaciones)
    val context = LocalContext.current
    val activity = context as? ComponentActivity
    LaunchedEffect(Unit) {
        onboardingViewModel.loadInterstitial(context) // <--- AGREGA ESTA LÍNEA
        onboardingViewModel.syncDataFromFirebaseOnLogin()
    }
    // Sincronización automática
    LaunchedEffect(
        onboardingViewModel.waterIntake,
        onboardingViewModel.weight,
        onboardingViewModel.totalCaloriesBurned,
        onboardingViewModel.fastingTimeInHours,
        onboardingViewModel.fastingCaloriesBurned,
        onboardingViewModel.totalCalories,
        onboardingViewModel.isSyncing
    ) {
        onboardingViewModel.uploadDailyStats()
    }

    // --- MANEJO DE NAVEGACIÓN DESDE NOTIFICACIONES ---
    LaunchedEffect(activity?.intent, authState) {
        val intent = activity?.intent
        val deepLinkRoute = intent?.getStringExtra("NAVIGATION_ROUTE")

        // Solo navegamos si el usuario está autenticado y hay una ruta pendiente
        if (authState is AuthState.Authenticated && deepLinkRoute != null) {
            // Limpiamos el extra para no volver a navegar si se recompone
            intent.removeExtra("NAVIGATION_ROUTE")

            // INTENTO DE NAVEGACIÓN DIRECTA
            // Nota: Esto asume que estas rutas son accesibles desde el NavHost actual.
            // Si tus pantallas están dentro de un 'Scaffold' con su propio NavHost (MainAppScreen),
            // puede que necesites pasar este 'deepLinkRoute' como argumento a MainAppScreen.
            try {
                // Mapeo simple de constantes a tus rutas reales si es necesario
                // Ejemplo: si ROUTE_WATER es "water_screen" y tu ruta real es "water"
                navController.navigate(deepLinkRoute) {
                    // Evita acumular pantallas en el stack
                    launchSingleTop = true
                }
            } catch (e: Exception) {
                e.printStackTrace()
                // Si falla (ej. ruta no existe en este nivel), navegamos a MainApp por defecto
                navController.navigate(NavGraph.Main.route)
            }
        }
    }

    NavHost(navController = navController, startDestination = "auth_or_main_decider") {

        composable("auth_or_main_decider") {
            when (authState) {
                is AuthState.Authenticated -> {
                    LaunchedEffect(Unit) {
                        onboardingViewModel.syncDataFromFirebaseOnLogin()
                        navController.navigate(NavGraph.Main.route) {
                            popUpTo("auth_or_main_decider") { inclusive = true }
                        }
                    }
                }
                is AuthState.Unauthenticated, is AuthState.Error, is AuthState.ResetEmailSent -> {
                    LaunchedEffect(Unit) {
                        navController.navigate(NavGraph.Auth.route) {
                            popUpTo("auth_or_main_decider") { inclusive = true }
                        }
                    }
                }
                is AuthState.Loading -> {
                    SplashScreen(onFinished = {})
                }
            }
        }

        navigation(startDestination = AppScreen.Welcome.route, route = NavGraph.Auth.route) {
            composable(AppScreen.Welcome.route) {
                WelcomeScreen(
                    viewModel = onboardingViewModel,
                    onContinue = { navController.navigate(AppScreen.PhysicalData.route) }
                )
            }
            composable(AppScreen.PhysicalData.route) {
                PhysicalDataScreen(
                    viewModel = onboardingViewModel,
                    onBack = { navController.popBackStack() },
                    onNext = { navController.navigate(AppScreen.ActivityLevel.route) }
                )
            }
            composable(AppScreen.ActivityLevel.route) {
                ActivityLevelScreen(
                    viewModel = onboardingViewModel,
                    onBack = { navController.popBackStack() },
                    onNext = { navController.navigate(AppScreen.GoalResult.route) }
                )
            }
            composable(AppScreen.GoalResult.route) {
                GoalResultScreen(
                    viewModel = onboardingViewModel,
                    authViewModel = authViewModel,
                    onBack = { navController.popBackStack() },
                    onLoginSuccess = {
                        navController.navigate(NavGraph.Main.route) {
                            popUpTo(NavGraph.Auth.route) { inclusive = true }
                        }
                    }
                )
            }
        }

        navigation(startDestination = AppScreen.Splash.route, route = NavGraph.Main.route) {
            composable(AppScreen.Splash.route) {
                SplashScreen(onFinished = {
                    navController.navigate(AppScreen.MainApp.route) {
                        popUpTo(AppScreen.Splash.route) { inclusive = true }
                    }
                })
            }

            composable(AppScreen.MainApp.route) {
                MainAppScreen(onboardingViewModel = onboardingViewModel)
            }

        }
    }
}