package com.cfdevelopment.RabEat.ui
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CameraAlt // <--- Importante
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.ui.graphics.vector.ImageVector
// --- DEFINICIÓN DE GRAFICOS DE NAVEGACIÓN ---
sealed class NavGraph(val route: String) {
    object Auth : NavGraph("auth_graph")
    object Main : NavGraph("main_graph")
}

// --- DEFINICIÓN DE PANTALLAS (FLUJO PRINCIPAL) ---
sealed class AppScreen(
    val route: String,
    val title: String? = null,
    val icon: ImageVector? = null
) {
    object Login : AppScreen("login_screen")
    object SignUp : AppScreen("signup_screen")
    object Splash : AppScreen("splash_screen")
    object Welcome : AppScreen("welcome_screen")
    object PhysicalData : AppScreen("physical_data_screen")
    object ActivityLevel : AppScreen("activity_level_screen")
    object GoalResult : AppScreen("goal_result_screen")
    object MainApp : AppScreen("main_app_flow")

    // --- Línea con el error ---
    object Camera : AppScreen("camera", "Escanear", Icons.Default.CameraAlt)

}