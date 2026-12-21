package com.cfdevelopment.RabEat.ui.screens

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column // Importante
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBars
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.navigation
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.cfdevelopment.RabEat.ui.NavGraph
import com.cfdevelopment.RabEat.ui.components.AdmobBanner
import com.cfdevelopment.RabEat.ui.theme.RabCarrot
import com.cfdevelopment.RabEat.ui.theme.RabGreen
import com.cfdevelopment.RabEat.ui.viewmodel.AuthViewModel
import com.cfdevelopment.RabEat.ui.viewmodel.OnboardingViewModel

@Composable
fun MainAppScreen(onboardingViewModel: OnboardingViewModel) {
    val navController = rememberNavController()
    val authViewModel: AuthViewModel = viewModel()
    val context = LocalContext.current

    val notificationPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { }

    LaunchedEffect(Unit) {
        onboardingViewModel.scheduleDailyReminders()
    }

    val items = listOf(
        ScreenRoute.Home,
        ScreenRoute.Food,
        ScreenRoute.FoodCamera,
        ScreenRoute.Water,
        ScreenRoute.Exercise,
        ScreenRoute.Fasting
    )

    Scaffold(
        // Para que la barra de navegación y el anuncio queden al fondo
        bottomBar = {
            Column {
                // ANUNCIO: Solo si NO es premium
                if (!onboardingViewModel.isPremium) {
                    // Ponemos un fondo blanco por si el anuncio tarda en cargar
                    Box(Modifier.background(Color.White)) {
                        AdmobBanner()
                    }
                }

                NavigationBar(containerColor = Color.White) {
                    val navBackStackEntry by navController.currentBackStackEntryAsState()
                    val currentDestination = navBackStackEntry?.destination

                    items.forEach { screen ->
                        val selected = currentDestination?.hierarchy?.any { it.route == screen.route } == true
                        NavigationBarItem(
                            icon = {
                                if (screen.isPremium && !onboardingViewModel.isPremium) {
                                    Icon(Icons.Default.Lock, contentDescription = screen.title)
                                } else {
                                    Icon(if (selected) screen.selectedIcon else screen.unselectedIcon, screen.title)
                                }
                            },
                            label = { Text(screen.title) },
                            selected = selected,
                            colors = NavigationBarItemDefaults.colors(
                                selectedIconColor = RabGreen, selectedTextColor = RabGreen,
                                indicatorColor = RabGreen.copy(alpha = 0.1f), unselectedIconColor = Color.Gray,
                                unselectedTextColor = Color.Gray
                            ),
                            onClick = {
                                if (screen.isPremium && !onboardingViewModel.isPremium) {
                                    Toast.makeText(context, "Esta función es Premium", Toast.LENGTH_SHORT).show()
                                } else {
                                    navController.navigate(screen.route) {
                                        popUpTo(navController.graph.findStartDestination().id) {
                                            saveState = true
                                        }
                                        launchSingleTop = true
                                        restoreState = !selected
                                    }
                                }
                            }
                        )
                    }
                }
            }
        }
    ) { innerPadding ->
        // AQUÍ ESTÁ LA SOLUCIÓN AL FONDO NEGRO SUPERIOR
        NavHost(
            navController = navController,
            startDestination = ScreenRoute.Home.route,
            modifier = Modifier
                .padding(bottom = innerPadding.calculateBottomPadding()) // Solo respetamos abajo
            // NO aplicamos padding arriba para que el header verde suba hasta el borde (Edge-to-Edge)
            ,
            enterTransition = { fadeIn(animationSpec = tween(300)) },
            exitTransition = { fadeOut(animationSpec = tween(300)) },
            popEnterTransition = { fadeIn(animationSpec = tween(300)) },
            popExitTransition = { fadeOut(animationSpec = tween(300)) }
        ) {
            // --- FLUJO HOME ---
            navigation(startDestination = "dashboard", route = ScreenRoute.Home.route) {
                composable("dashboard") {
                    DashboardScreen(
                        viewModel = onboardingViewModel,
                        onProfileClick = {
                            navController.navigate(ScreenRoute.Profile.route) { launchSingleTop = true }
                        },
                        onWaterClick = { navController.navigate(ScreenRoute.Water.route) },
                        onExerciseClick = { navController.navigate(ScreenRoute.Exercise.route) },
                        onFastingClick = { navController.navigate(ScreenRoute.Fasting.route) },
                        onHistoryClick = { navController.navigate("history") },
                        onWeightClick = { navController.navigate("weight_tracker") },
                        onAddMealClick = { mealType -> navController.navigate("add_food/$mealType") },
                        onWorkoutClick = { workoutName -> navController.navigate("workout_detail/$workoutName") },
                        onHealthConnectClick = {}
                    )
                }
                composable(ScreenRoute.Profile.route) {
                    ProfileScreen(
                        viewModel = onboardingViewModel,
                        authViewModel = authViewModel,
                        onBack = { navController.popBackStack() },
                        onLogout = {
                            navController.navigate(NavGraph.Auth.route) {
                                popUpTo(NavGraph.Main.route) { inclusive = true }
                            }
                        }
                    )
                }
                composable("history") {
                    HistoryScreen(
                        viewModel = onboardingViewModel,
                        onBack = { navController.popBackStack() }
                    )
                }
                composable("weight_tracker") {
                    WeightTrackerScreen(navController = navController, viewModel = onboardingViewModel)
                }
            }

            // --- PANTALLA DE COMIDA ---
            composable(ScreenRoute.Food.route) {
                FoodScreen(
                    viewModel = onboardingViewModel,
                    onAddMealClick = { mealType -> navController.navigate("add_food/$mealType") },
                    onProfileClick = { navController.navigate(ScreenRoute.Profile.route) }
                )
            }

            // --- PANTALLA DE CÁMARA IA ---
            composable(ScreenRoute.FoodCamera.route) {
                FoodCameraScreen(
                    onBack = { navController.popBackStack() },
                    onProfileClick = { navController.navigate(ScreenRoute.Profile.route) },
                    onFoodAdded = { name, cals, protein, carbs, fat, type, serving ->
                        val foodLogEntry = com.cfdevelopment.RabEat.data.FoodItem(
                            name = name, calories = cals, protein = protein, carbs = carbs, fat = fat,
                            type = type, serving_desc = serving, id = kotlin.random.Random.nextInt()
                        )
                        onboardingViewModel.addFood(foodLogEntry)
                        onboardingViewModel.saveCustomRecipe(context, name, protein, carbs, fat, cals, false, "Personalizado", serving)
                        Toast.makeText(context, "$name añadido a $type", Toast.LENGTH_SHORT).show()
                    }
                )
            }

            // --- AÑADIR COMIDA MANUALMENTE ---
            composable(
                route = "add_food/{mealType}",
                arguments = listOf(navArgument("mealType") { type = NavType.StringType })
            ) { backStackEntry ->
                val mealType = backStackEntry.arguments?.getString("mealType") ?: "Comida"
                // Necesitamos la actividad para mostrar el anuncio
                val activity = LocalContext.current as? android.app.Activity
                AddFoodScreen(
                    viewModel = onboardingViewModel,
                    mealType = mealType,
                    onBack = { navController.popBackStack() },
                    onFoodAdded = {
                        // Cuando el usuario le da a "Guardar" en la pantalla manual:
                        if (activity != null) {
                            // Intentamos mostrar el anuncio Intersticial
                            onboardingViewModel.showInterstitial(activity) {
                                // Esto se ejecuta DESPUÉS de cerrar el anuncio (o si no cargó)
                                navController.popBackStack() // Volver atrás
                                Toast.makeText(context, "Comida registrada exitosamente", Toast.LENGTH_SHORT).show()
                            }
                        } else {
                            // Fallback por si no hay actividad (raro)
                            navController.popBackStack()
                        }
                    }
                )
            }
            // --- AGUA ---
            composable(ScreenRoute.Water.route) {
                WaterScreen(
                    viewModel = onboardingViewModel,
                    onProfileClick = { navController.navigate(ScreenRoute.Profile.route) }
                )
            }

            // --- EJERCICIO ---
            composable(ScreenRoute.Exercise.route) {
                WorkoutScreen(
                    viewModel = onboardingViewModel,
                    onProfileClick = { navController.navigate(ScreenRoute.Profile.route) },
                    onAddWorkout = { navController.navigate("add_exercise") },
                    onWorkoutClick = { workoutName -> navController.navigate("workout_detail/$workoutName") }
                )
            }

            composable(
                route = "workout_detail/{workoutName}",
                arguments = listOf(navArgument("workoutName") { type = NavType.StringType })
            ) { backStackEntry ->
                val workoutName = backStackEntry.arguments?.getString("workoutName") ?: ""
                WorkoutDetailScreen(workoutName = workoutName, viewModel = onboardingViewModel, onBack = { navController.popBackStack() })
            }

            composable(route = "add_exercise") {
                val activity = LocalContext.current as? android.app.Activity

                AddExerciseScreen(
                    viewModel = onboardingViewModel,
                    onBack = { navController.popBackStack() },
                    onSave = {
                        // Mismo truco: Mostrar anuncio al guardar rutina
                        if (activity != null) {
                            onboardingViewModel.showInterstitial(activity) {
                                navController.popBackStack()
                            }
                        } else {
                            navController.popBackStack()
                        }
                    }
                )
            }

            // --- AYUNO ---
            composable(ScreenRoute.Fasting.route) {
                FastingScreen(
                    viewModel = onboardingViewModel,
                    onProfileClick = { navController.navigate(ScreenRoute.Profile.route) }
                )
            }
        }
    }
}

sealed class ScreenRoute(
    val route: String,
    val title: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val isPremium: Boolean = false
) {
    object Home : ScreenRoute("home_flow", "Inicio", Icons.Filled.Home, Icons.Outlined.Home)
    object Food : ScreenRoute("food", "Diario", Icons.Filled.Restaurant, Icons.Outlined.Restaurant)
    object FoodCamera : ScreenRoute("food_camera", "IA Cam", Icons.Filled.PhotoCamera, Icons.Outlined.PhotoCamera, isPremium = true)
    object Water : ScreenRoute("water", "Agua", Icons.Filled.WaterDrop, Icons.Outlined.WaterDrop)
    object Exercise : ScreenRoute("exercise", "Rutina", Icons.Filled.FitnessCenter, Icons.Outlined.FitnessCenter)
    object Profile : ScreenRoute("profile", "Perfil", Icons.Filled.Person, Icons.Outlined.Person)
    object Fasting : ScreenRoute("fasting", "Ayuno", Icons.Filled.Timer, Icons.Outlined.Timer, isPremium = true)
}