package com.cfdevelopment.RabEat.ui.screens

import com.cfdevelopment.RabEat.data.WorkoutLogEntry
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.ui.window.DialogProperties
import com.cfdevelopment.RabEat.R
import androidx.compose.ui.res.painterResource
import androidx.compose.foundation.lazy.items
import androidx.compose.ui.graphics.drawscope.Stroke
import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.net.Uri
import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.*
import androidx.compose.animation.core.tween
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.text.selection.TextSelectionColors
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.*
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.*
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.core.content.FileProvider
import androidx.lifecycle.viewmodel.compose.viewModel
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.cfdevelopment.RabEat.ui.components.AnimatedRabLogo
import com.revenuecat.purchases.Package
import com.cfdevelopment.RabEat.ui.components.PaywallDialog
import com.revenuecat.purchases.Purchases
import com.revenuecat.purchases.PurchaseParams
import com.revenuecat.purchases.awaitPurchase
import com.revenuecat.purchases.awaitOfferings
import com.cfdevelopment.RabEat.ui.components.rabDataCard
import com.cfdevelopment.RabEat.ui.components.RabNumberPickerSheet
import com.cfdevelopment.RabEat.ui.theme.TextGray
import com.cfdevelopment.RabEat.ui.theme.RabCarrot
import com.cfdevelopment.RabEat.ui.theme.RabGreen
import com.cfdevelopment.RabEat.ui.viewmodel.AuthViewModel
import com.cfdevelopment.RabEat.ui.viewmodel.DailyStats
import com.cfdevelopment.RabEat.ui.viewmodel.OnboardingViewModel
import dev.shreyaspatil.capturable.Capturable
import dev.shreyaspatil.capturable.controller.rememberCaptureController
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.io.File
import java.io.FileOutputStream
import java.time.LocalDate
import java.time.YearMonth
import java.time.format.DateTimeFormatter
import java.util.Locale
import kotlin.math.roundToInt

// --- HELPER FUNCTIONS ---
fun shareDailySummaryImage(context: Context, bitmap: Bitmap) {
    try {
        val cachePath = File(context.cacheDir, "images")
        cachePath.mkdirs()
        val file = File(cachePath, "rab_summary_${System.currentTimeMillis()}.png")
        val stream = FileOutputStream(file)
        bitmap.compress(Bitmap.CompressFormat.PNG, 100, stream)
        stream.close()

        val contentUri: Uri = FileProvider.getUriForFile(context, "${context.packageName}.provider", file)

        val shareIntent = Intent().apply {
            action = Intent.ACTION_SEND
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            putExtra(Intent.EXTRA_STREAM, contentUri)
            type = "image/png"
            putExtra(Intent.EXTRA_TEXT, "¡Mira mi progreso diario en RabEat!")
        }
        context.startActivity(Intent.createChooser(shareIntent, "Compartir resumen diario"))

    } catch (e: Exception) {
        e.printStackTrace()
        try {
            val path = android.provider.MediaStore.Images.Media.insertImage(
                context.contentResolver,
                bitmap,
                "Resumen RabEat ${System.currentTimeMillis()}",
                "Resumen diario Generado por RabEat"
            )

            if (path == null) throw Exception("No se pudo crear la ruta en MediaStore")

            val uri = Uri.parse(path)
            val shareIntent = Intent().apply {
                action = Intent.ACTION_SEND
                putExtra(Intent.EXTRA_STREAM, uri)
                type = "image/png"
            }
            context.startActivity(Intent.createChooser(shareIntent, "Compartir resumen"))
        } catch (e2: Exception) {
            e2.printStackTrace()
            Toast.makeText(context, "Error al generar la imagen para compartir", Toast.LENGTH_SHORT).show()
        }
    }
}

// --- MODELO DE DATOS PARA HISTORIAL (UI ONLY) ---
data class DailyHistoryItem(
    val date: LocalDate,
    val caloriesIn: Int,
    val caloriesGoal: Int,
    val caloriesBurned: Int,
    val waterGlasses: Int,
    val weight: Double,
    val fastingHours: Int,
    val protein: Int,
    val carbs: Int,
    val fat: Int,
)

fun calculaterabScore(data: DailyHistoryItem): Int {
    var score = 0.0
    if (data.caloriesGoal > 0) {
        val ratio = data.caloriesIn.toDouble() / data.caloriesGoal
        val caloriePoints = if (ratio in 0.85..1.15) 40.0 else {
            val diff = kotlin.math.abs(1.0 - ratio)
            (40.0 - (diff * 40.0)).coerceAtLeast(0.0)
        }
        score += caloriePoints
    }
    val waterScore = (data.waterGlasses / 8.0).coerceAtMost(1.0) * 20
    score += waterScore
    val exerciseScore = (data.caloriesBurned / 300.0).coerceAtMost(1.0) * 20
    score += exerciseScore
    if (data.weight > 0) {
        score += 20.0
    }
    return score.roundToInt().coerceIn(0, 100)
}

// --- CONSTANTES DE DISEÑO ---
private val TextDark = Color(0xFF2D3436)
private val TextLight = Color(0xFF636E72)
private val ScoreRed = Color(0xFFEF5350)
private val ProgressGreen = Color(0xFF00E676)
private val rabGradient = Brush.verticalGradient(
    colors = listOf(RabGreen, RabCarrot)
)
private val rabHorizontalGradient = Brush.horizontalGradient(
    colors = listOf(RabGreen, RabCarrot)
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProfileScreen(
    viewModel: OnboardingViewModel,
    authViewModel: AuthViewModel = viewModel(),
    onBack: () -> Unit,
    onLogout: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var showFoodListScreen by remember { mutableStateOf(false) }
    var showWorkoutListScreen by remember { mutableStateOf(false) }
    var showHistoryScreen by remember { mutableStateOf(false) }
    val authState by authViewModel.authState.collectAsState()

    LaunchedEffect(authState) {
        if (authState is com.cfdevelopment.RabEat.ui.viewmodel.AuthState.Unauthenticated) {
            onLogout()
        }
    }

    if (showHistoryScreen) {
        HistoryScreen(viewModel = viewModel, onBack = { showHistoryScreen = false })
        return
    }
    if (showFoodListScreen) {
        FoodHistoryScreen(
            viewModel = viewModel,
            onBack = { showFoodListScreen = false }
        )
        return
    }

    if (showWorkoutListScreen) {
        WorkoutHistoryScreen(
            viewModel = viewModel,
            onBack = { showWorkoutListScreen = false }
        )
        return
    }
    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            viewModel.photoUri = uri
            Toast.makeText(context, "Foto actualizada", Toast.LENGTH_SHORT).show()
        }
    }

    var showNameDialog by remember { mutableStateOf(false) }
    var showPhysicalDataSheet by remember { mutableStateOf(false) }
    var showLogoutDialog by remember { mutableStateOf(false) }
    var showPaywall by remember { mutableStateOf(false) }
    var showBmiDialog by remember { mutableStateOf(false) }

    // CARGA EL HISTORIAL COMPLETO AL ENTRAR AL PERFIL
    LaunchedEffect(Unit) {
        viewModel.loadCompleteHistory()
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFF8F9FA))
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // HEADER
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(320.dp)
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .clip(RoundedCornerShape(bottomStart = 48.dp, bottomEnd = 48.dp))
                        .background(rabGradient)
                )

                Canvas(modifier = Modifier.fillMaxSize()) {
                    drawCircle(
                        color = Color.White.copy(alpha = 0.05f),
                        center = Offset(size.width * 0.2f, size.height * 0.3f),
                        radius = 100.dp.toPx()
                    )
                    drawCircle(
                        color = Color.White.copy(alpha = 0.05f),
                        center = Offset(size.width * 0.8f, size.height * 0.7f),
                        radius = 150.dp.toPx()
                    )
                }

                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(top = 40.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {

                    Spacer(modifier = Modifier.height(12.dp))

                    ProfileHeaderSection(
                        viewModel = viewModel,
                        onEditPhoto = {
                            if (viewModel.isPremium) {
                                photoPickerLauncher.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                            } else {
                                Toast.makeText(context, "Editar foto es Premium ⭐", Toast.LENGTH_SHORT).show()
                            }
                        },
                        onEditName = {
                            if (viewModel.isPremium) {
                                showNameDialog = true
                            } else {
                                Toast.makeText(context, "Editar nombre es Premium ⭐", Toast.LENGTH_SHORT).show()
                            }
                        }
                    )
                }
            }

            // STATS FLOTANTES
            Box(
                modifier = Modifier
                    .padding(horizontal = 24.dp)
                    .offset(y = (-50).dp)
            ) {
                ProfileQuickStatsRow(
                    viewModel = viewModel,
                    isTransparent = false,
                    onMainClick = {
                        if (viewModel.isPremium) showPhysicalDataSheet = true else showPaywall = true
                    },
                    onBmiClick = { showBmiDialog = true }
                )
            }

            // MENU
            Column(
                modifier = Modifier
                    .padding(horizontal = 24.dp)
                    .offset(y = (-20).dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                if (!viewModel.isPremium) {
                    PremiumBanner(onClick = { showPaywall = true })
                }

                val bmi = if(viewModel.height > 0) viewModel.weight / ((viewModel.height / 100.0) * (viewModel.height / 100.0)) else 0.0

                ProfileMenuCard(
                    title = "Datos Físicos",
                    subtitle = if (viewModel.isPremium) "${viewModel.goalType} • IMC: ${String.format("%.1f", bmi)}" else "Ver detalles",
                    icon = Icons.Rounded.AccessibilityNew,
                    color = Color(0xFF4CAF50),
                    isLocked = !viewModel.isPremium,
                    onClick = {
                        if (viewModel.isPremium) {
                            showPhysicalDataSheet = true
                        } else {
                            showPaywall = true
                        }
                    }
                )
                ProfileMenuCard(
                    title = "Historial",
                    subtitle = "Calendario de progreso",
                    icon = Icons.Rounded.CalendarMonth,
                    color = Color(0xFF9C27B0),
                    isLocked = !viewModel.isPremium,
                    onClick = {
                        if (viewModel.isPremium) {
                            showHistoryScreen = true
                        } else {
                            showPaywall = true
                        }
                    }
                )
                // --- NUEVO BOTÓN 1: COMIDAS ---
                ProfileMenuCard(
                    title = "Mis Comidas",
                    subtitle = "Registro cronológico",
                    icon = Icons.Rounded.Restaurant, // O LocalPizza
                    color = RabCarrot, // Naranja
                    isLocked = !viewModel.isPremium,
                    onClick = { if (viewModel.isPremium) showFoodListScreen = true else showPaywall = true }
                )

                // --- NUEVO BOTÓN 2: ENTRENAMIENTOS ---
                ProfileMenuCard(
                    title = "Mis Entrenamientos",
                    subtitle = "Registro de actividad",
                    icon = Icons.Rounded.FitnessCenter,
                    color = RabGreen, // Verde
                    isLocked = !viewModel.isPremium,
                    onClick = { if (viewModel.isPremium) showWorkoutListScreen = true else showPaywall = true }
                )
                Spacer(modifier = Modifier.height(16.dp))
                LogoutButton(onClick = { showLogoutDialog = true })
                Spacer(modifier = Modifier.height(60.dp))
            }
        }
    }

    // SHEETS & DIALOGS
    if (showPhysicalDataSheet) {
        ModalBottomSheet(
            onDismissRequest = { showPhysicalDataSheet = false },
            containerColor = Color.White,
            shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp)
        ) {
            PhysicalDataEditSheet(
                currentWeight = viewModel.weight,
                currentHeight = viewModel.height,
                currentAge = viewModel.age,
                currentGender = viewModel.gender,
                currentGoalType = viewModel.goalType,
                isPremium = viewModel.isPremium,
                onSave = { w, h, a, g, goal ->
                    viewModel.updatePhysicalData(w, h, a, g, goal)
                    val tdee = viewModel.dailyCalories
                    showPhysicalDataSheet = false
                    Toast.makeText(context, "Meta recalculada: ${tdee.toInt()} kcal", Toast.LENGTH_SHORT).show()
                }
            )
        }
    }

    if (showBmiDialog) {
        val bmi = if (viewModel.height > 0) viewModel.weight / ((viewModel.height / 100.0) * (viewModel.height / 100.0)) else 0.0
        BmiInfoDialog(
            bmi = bmi,
            onDismiss = { showBmiDialog = false }
        )
    }

    if (showNameDialog) {
        rabEditDialog("Tu Nombre", viewModel.userName, { showNameDialog = false }) {
            viewModel.userName = it
            showNameDialog = false
        }
    }

    if (showLogoutDialog) {
        Dialog(onDismissRequest = { showLogoutDialog = false }) {
            Card(
                shape = RoundedCornerShape(32.dp), // Bordes más redondeados
                colors = CardDefaults.cardColors(containerColor = Color.White),
                elevation = CardDefaults.cardElevation(10.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp)
            ) {
                Column(
                    modifier = Modifier.padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    // --- 1. IMAGEN HERO (rabeatadios.png) ---
                    // Asegúrate de tener R.drawable.rabeatadios o usa un placeholder si aún no está
                    Image(
                        painter = androidx.compose.ui.res.painterResource(id = com.cfdevelopment.RabEat.R.drawable.rabeatadios),
                        contentDescription = "Rab despedida",
                        contentScale = ContentScale.Fit,
                        modifier = Modifier
                            .height(130.dp) // Tamaño prominente
                            .fillMaxWidth()
                            .padding(bottom = 8.dp)
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    Text(
                        text = "¡Hasta pronto!",
                        fontSize = 22.sp,
                        fontWeight = FontWeight.Black,
                        color = TextDark,
                        textAlign = TextAlign.Center
                    )

                    Text(
                        text = "¿Seguro que quieres cerrar sesión?",
                        fontSize = 14.sp,
                        color = TextGray,
                        fontWeight = FontWeight.Medium,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.padding(top = 4.dp)
                    )

                    Spacer(modifier = Modifier.height(20.dp))

                    // --- 2. LÓGICA DE AVISO ---
                    if (viewModel.isPremium) {
                        // Mensaje tranquilo para Premium
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Center,
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(Color(0xFFE8F5E9), RoundedCornerShape(12.dp)) // Verde muy suave
                                .padding(12.dp)
                        ) {
                            Icon(Icons.Rounded.CloudDone, null, tint = RabGreen, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "Tus datos están seguros en la nube.",
                                fontSize = 12.sp,
                                color = RabGreen,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    } else {
                        // Alerta visual para Free
                        Card(
                            colors = CardDefaults.cardColors(containerColor = Color(0xFFFFF3E0)), // Naranja suave
                            border = BorderStroke(1.dp, RabCarrot.copy(alpha = 0.5f)),
                            shape = RoundedCornerShape(16.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(16.dp),
                                verticalAlignment = Alignment.Top
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(28.dp)
                                        .background(Color.White, CircleShape),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(Icons.Rounded.Warning, null, tint = RabCarrot, modifier = Modifier.size(18.dp))
                                }
                                Spacer(modifier = Modifier.width(12.dp))
                                Column {
                                    Text(
                                        text = "¡Cuidado!",
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 14.sp,
                                        color = Color(0xFFE65100)
                                    )
                                    Text(
                                        text = "Al no ser Premium, podrías perder el progreso no guardado.",
                                        fontSize = 12.sp,
                                        color = Color(0xFFE65100).copy(alpha = 0.8f),
                                        lineHeight = 16.sp
                                    )
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(28.dp))

                    // --- 3. BOTONES ---
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        // Botón Cancelar
                        OutlinedButton(
                            onClick = { showLogoutDialog = false },
                            modifier = Modifier
                                .weight(1f)
                                .height(50.dp),
                            shape = RoundedCornerShape(16.dp),
                            border = BorderStroke(1.5.dp, Color(0xFFEEEEEE)),
                            colors = ButtonDefaults.outlinedButtonColors(
                                containerColor = Color.Transparent,
                                contentColor = TextGray
                            )
                        ) {
                            Text("Quedarme", fontWeight = FontWeight.Bold)
                        }

                        // Botón Salir
                        Button(
                            onClick = {
                                showLogoutDialog = false
                                viewModel.syncAllData()
                                viewModel.clearAllData()
                                authViewModel.fullSignOut()
                            },
                            modifier = Modifier
                                .weight(1f)
                                .height(50.dp),
                            shape = RoundedCornerShape(16.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = Color(0xFFFFEBEE), // Rojo muy suave de fondo
                                contentColor = Color(0xFFFF5252)    // Texto rojo
                            ),
                            elevation = ButtonDefaults.buttonElevation(0.dp)
                        ) {
                            Text("Salir", fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }
    }

    if (showPaywall) {
        PaywallDialog(
            onDismiss = { showPaywall = false },
            onBuy = { selectedPackage ->
                (context as? androidx.activity.ComponentActivity)?.let { activity ->
                    scope.launch {
                        try {
                            val purchaseParams = PurchaseParams.Builder(activity, selectedPackage).build()
                            val result = Purchases.sharedInstance.awaitPurchase(purchaseParams)
                            if (result.customerInfo.entitlements["pro_acces"]?.isActive == true) {
                                viewModel.setPremiumStatus(true)
                                showPaywall = false
                                Toast.makeText(context, "¡Bienvenido a Premium! 🌟", Toast.LENGTH_LONG).show()
                            }
                        } catch (e: Exception) {
                            e.printStackTrace()
                            Toast.makeText(context, "Error en la compra: ${e.localizedMessage}", Toast.LENGTH_LONG).show()
                        }
                    }
                }
            },
            onRestore = {
                viewModel.checkSubscriptionStatus()
                Toast.makeText(context, "Restaurando compras...", Toast.LENGTH_SHORT).show()
            }
        )
    }
}

@Composable
fun LogoutButton(onClick: () -> Unit) {
    OutlinedButton(
        onClick = onClick,
        modifier = Modifier
            .fillMaxWidth()
            .height(56.dp),
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(1.dp, Color(0xFFFFEBEE)),
        colors = ButtonDefaults.outlinedButtonColors(
            containerColor = Color.White,
            contentColor = Color(0xFFFF5252)
        ),
        elevation = ButtonDefaults.buttonElevation(defaultElevation = 0.dp, pressedElevation = 2.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            Icon(imageVector = Icons.AutoMirrored.Filled.Logout, contentDescription = null, modifier = Modifier.size(20.dp))
            Spacer(modifier = Modifier.width(12.dp))
            Text("Cerrar Sesión", fontSize = 16.sp, fontWeight = FontWeight.Bold)
        }
    }
}

// ==========================================
// PANTALLA: HISTORIAL Y RESUMEN
// ==========================================
@OptIn(ExperimentalAnimationApi::class)
@Composable
fun HistoryScreen(viewModel: OnboardingViewModel, onBack: () -> Unit) {
    val context = LocalContext.current
    val captureController = rememberCaptureController()
    val scrollState = rememberScrollState()

    var showingDetail by remember { mutableStateOf(false) }
    var selectedDate by remember { mutableStateOf(LocalDate.now()) }
    var showWeightDialog by remember { mutableStateOf(false) }

    // CARGA DE DATOS
    LaunchedEffect(Unit) {
        viewModel.loadCompleteHistory()
    }
    val savedHistory = viewModel.statsHistory
    val today = LocalDate.now()

    // Lógica de Ayuno
    var currentFastDurationHours by remember { mutableIntStateOf(0) }
    if (viewModel.isFastingActive && viewModel.fastingStartTimestamp > 0) {
        LaunchedEffect(viewModel.isFastingActive) {
            while(viewModel.isFastingActive) {
                val startTime = java.time.LocalDateTime.ofInstant(
                    java.time.Instant.ofEpochMilli(viewModel.fastingStartTimestamp),
                    java.time.ZoneId.systemDefault()
                )
                val duration = java.time.Duration.between(startTime, java.time.LocalDateTime.now())
                currentFastDurationHours = if (duration.isNegative) 0 else duration.toHours().toInt()
                delay(60000)
            }
            currentFastDurationHours = 0
        }
    }

    // Datos del día seleccionado
    val todayData = DailyHistoryItem(
        date = today,
        caloriesIn = viewModel.totalCalories,
        caloriesGoal = viewModel.dailyCalories,
        caloriesBurned = viewModel.totalCaloriesBurned,
        waterGlasses = viewModel.waterIntake,
        weight = viewModel.weight.toDouble(),
        fastingHours = viewModel.fastingTimeInHours + currentFastDurationHours,
        protein = viewModel.totalProtein,
        carbs = viewModel.totalCarbs,
        fat = viewModel.totalFat,
    )

    val weeklyStats = remember(selectedDate, savedHistory) {
        (6 downTo 0).map { offset ->
            val date = selectedDate.minusDays(offset.toLong())
            val dayLabel = date.format(DateTimeFormatter.ofPattern("EEEE", Locale("es", "ES")))
                .take(1).uppercase()
            val stats = savedHistory[date.toString()]
            val score = if (stats != null) {
                calculaterabScore(DailyHistoryItem(date, stats.caloriesIn, stats.caloriesGoal, stats.caloriesBurned, stats.waterIntake, stats.weight.toDouble(), stats.fastingHours, 0, 0, 0))
            } else 0
            dayLabel to (score / 100f)
        }
    }

    val selectedData = if (selectedDate == today) todayData else {
        val stats = savedHistory[selectedDate.toString()]
        val historyFoods = viewModel.foodHistory[selectedDate.toString()] ?: emptyList()
        stats?.let {
            DailyHistoryItem(
                date = selectedDate,
                caloriesIn = it.caloriesIn,
                caloriesGoal = it.caloriesGoal,
                caloriesBurned = it.caloriesBurned,
                waterGlasses = it.waterIntake,
                weight = it.weight.toDouble(),
                fastingHours = it.fastingHours,
                protein = historyFoods.sumOf { f -> f.protein },
                carbs = historyFoods.sumOf { f -> f.carbs },
                fat = historyFoods.sumOf { f -> f.fat }
            )
        }
    }

    BackHandler(enabled = showingDetail) { showingDetail = false }

    Box(modifier = Modifier.fillMaxSize().background(Color(0xFFF8F9FA))) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(scrollState)
        ) {
            HistoryHeaderVisual(onBack = { if (showingDetail) showingDetail = false else onBack() })

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 24.dp, bottom = 50.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                AnimatedContent(
                    targetState = showingDetail,
                    transitionSpec = {
                        fadeIn(animationSpec = tween(400)) + expandVertically() with
                                fadeOut(animationSpec = tween(400)) + shrinkVertically()
                    },
                    label = "HistoryTransition"
                ) { isDetailVisible ->
                    if (!isDetailVisible) {
                        // VISTA CALENDARIO
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Card(
                                modifier = Modifier.fillMaxWidth(0.92f),
                                shape = RoundedCornerShape(28.dp),
                                colors = CardDefaults.cardColors(containerColor = Color.White),
                                elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
                            ) {
                                Column(modifier = Modifier.padding(16.dp)) {
                                    rabCalendarView(
                                        selectedDate = selectedDate,
                                        history = savedHistory,
                                        onDateSelected = { date ->
                                            selectedDate = date
                                            showingDetail = true
                                        }
                                    )
                                }
                            }
                            Spacer(modifier = Modifier.height(18.dp))
                            Text(
                                "Selecciona un día para ver su reporte de rendimiento",
                                fontSize = 13.sp, color = Color.Gray.copy(alpha = 0.7f), textAlign = TextAlign.Center
                            )
                        }
                    } else {
                        // VISTA DETALLE
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            selectedData?.let { data ->
                                Capturable(
                                    controller = captureController,
                                    onCaptured = { bitmap, _ ->
                                        bitmap?.let { shareDailySummaryImage(context, it.asAndroidBitmap()) }
                                    }
                                ) {
                                    Card(
                                        modifier = Modifier.fillMaxWidth(0.92f),
                                        shape = RoundedCornerShape(28.dp),
                                        colors = CardDefaults.cardColors(containerColor = Color.White),
                                        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
                                    ) {
                                        Column(modifier = Modifier.padding(20.dp)) {
                                            // ESTE ES EL COMPONENTE QUE DIBUJA LOS MACROS Y EL AGUA
                                            DailySummaryCard(
                                                data = data,
                                                weeklyStats = weeklyStats,
                                                userName = viewModel.userName,
                                                photoUri = viewModel.photoUri,
                                                onWeightClick = { showWeightDialog = true },
                                                onShareClick = { captureController.capture() }
                                            )
                                        }
                                    }
                                }

                                Spacer(modifier = Modifier.height(24.dp))

                                Button(
                                    onClick = { showingDetail = false },
                                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF26A69A)),
                                    shape = RoundedCornerShape(50),
                                    modifier = Modifier.height(48.dp).fillMaxWidth(0.6f)
                                ) {
                                    Text("Volver al Calendario", color = Color.White, fontWeight = FontWeight.Bold)
                                }
                            } ?: run {
                                EmptyStateCard { showingDetail = false }
                            }
                        }
                    }
                }
            }
        }
    }

    if (showWeightDialog) {
        RabNumberPickerSheet(
            title = "Registrar Peso",
            options = (30..200).toList(),
            initialValue = viewModel.weight,
            unit = "kg",
            onDismiss = { showWeightDialog = false },
            onValueSelected = { viewModel.updateWeight(it); showWeightDialog = false }
        )
    }
}

// COMPONENTE PARA LAS CELDAS DE MACROS Y AGUA
@Composable
fun StatItem(
    label: String,
    value: String,
    unit: String = "",
    icon: ImageVector,
    color: Color,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier.height(85.dp),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = color.copy(alpha = 0.1f)),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
    ) {
        Column(
            modifier = Modifier.fillMaxSize().padding(8.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Icon(icon, null, tint = color, modifier = Modifier.size(20.dp))
            Row(verticalAlignment = Alignment.Bottom) {
                Text(value, fontWeight = FontWeight.Bold, fontSize = 18.sp, color = Color(0xFF333333))
                if (unit.isNotEmpty()) {
                    Text(unit, fontSize = 11.sp, color = Color.Gray, modifier = Modifier.padding(bottom = 2.dp, start = 1.dp))
                }
            }
            Text(label, fontSize = 11.sp, color = color, fontWeight = FontWeight.Medium)
        }
    }
}

// HEADER Y OTROS COMPONENTE (SIN CAMBIOS)
@Composable
fun HistoryHeaderVisual(onBack: () -> Unit) {
    Box(
        modifier = Modifier.fillMaxWidth().height(260.dp)
            .background(Brush.verticalGradient(listOf(Color(0xFF26A69A), Color(0xFF1E867B))))
    ) {
        Row(modifier = Modifier.fillMaxWidth().padding(top = 40.dp, start = 20.dp)) {
            Box(
                modifier = Modifier.size(44.dp).clip(CircleShape).background(Color.White.copy(alpha = 0.2f)).clickable { onBack() },
                contentAlignment = Alignment.Center
            ) { Icon(Icons.Rounded.ArrowBack, null, tint = Color.White) }
        }
        Row(
            modifier = Modifier.fillMaxSize().padding(horizontal = 24.dp).padding(bottom = 20.dp),
            verticalAlignment = Alignment.Bottom,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1f).padding(bottom = 20.dp)) {
                Text("Progreso", fontSize = 32.sp, fontWeight = FontWeight.Black, color = Color.White)
                Text("General", fontSize = 24.sp, fontWeight = FontWeight.Medium, color = Color.White.copy(alpha = 0.9f))
            }
            Image(painter = painterResource(id = R.drawable.rabitgoal), contentDescription = null, modifier = Modifier.size(150.dp).offset(y = 10.dp), contentScale = ContentScale.Fit)
        }
    }
}

@Composable
fun EmptyStateCard(onBack: () -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth(0.92f),
        shape = RoundedCornerShape(28.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(modifier = Modifier.padding(40.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            Icon(Icons.Default.EventBusy, null, tint = Color.LightGray, modifier = Modifier.size(60.dp))
            Spacer(modifier = Modifier.height(16.dp))
            Text("No hay registros", fontWeight = FontWeight.Bold, color = Color(0xFF333333))
            Spacer(modifier = Modifier.height(20.dp))
            Button(onClick = onBack, colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF26A69A))) { Text("Cerrar") }
        }
    }
}
// ==========================================
// COMPONENTE: TARJETA DE RESUMEN
// ==========================================

@Composable
fun DailySummaryCard(
    data: DailyHistoryItem,
    weeklyStats: List<Pair<String, Float>>,
    userName: String,
    photoUri: Uri?,
    onWeightClick: (() -> Unit)? = null,
    onShareClick: (() -> Unit)? = null
) {
    val bgSky = Color(0xFFE3F2FD)
    val bgYellow = Color(0xFFFFFDE7)
    val bgRedLight = Color(0xFFFFEBEE)
    val bgGreen = Color(0xFFE8F5E9)
    val bgPurple = Color(0xFFF3E5F5)

    val SkyText = Color(0xFF1976D2)
    val yellowText = Color(0xFFF9A825)
    val redText = Color(0xFFD32F2F)
    val greenText = Color(0xFF2E7D32)
    val purpleText = Color(0xFF7B1FA2)

    val score = remember(data) { calculaterabScore(data) }

    val scoreMessage = when {
        score >= 90 -> "¡Imparable!"
        score >= 75 -> "¡Excelente!"
        score >= 50 -> "Vas bien"
        score >= 30 -> "Puedes mejorar"
        else -> "¡Ánimo!"
    }

    Column(
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(
                    text = "REPORTE DIARIO",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.Gray,
                    letterSpacing = 2.sp
                )
                Text(
                    text = data.date.format(DateTimeFormatter.ofPattern("EEEE d MMMM", Locale("es", "ES"))).replaceFirstChar { it.uppercase() },
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Black,
                    color = TextDark
                )
            }

            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(CircleShape)
                    .background(Color.White)
                    .border(1.dp, Color.LightGray.copy(alpha=0.5f), CircleShape),
                contentAlignment = Alignment.Center
            ) {
                if (photoUri != null) {
                    AsyncImage(
                        model = ImageRequest.Builder(LocalContext.current)
                            .data(photoUri)
                            .allowHardware(false)
                            .build(),
                        contentDescription = null,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                } else {
                    Text(
                        text = userName.take(1).uppercase(),
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = RabGreen
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        Card(
            modifier = Modifier
                .fillMaxWidth()
                .height(110.dp),
            shape = RoundedCornerShape(24.dp),
            elevation = CardDefaults.cardElevation(0.dp),
            colors = CardDefaults.cardColors(containerColor = Color.Transparent)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Brush.linearGradient(listOf(Color(0xFFFF7043), Color(0xFFFF5252))))
                    .padding(horizontal = 24.dp),
                contentAlignment = Alignment.Center
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = "PUNTUACIÓN rab",
                            color = Color.White.copy(alpha = 0.8f),
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 1.sp
                        )
                        Row(verticalAlignment = Alignment.Bottom) {
                            Text(
                                text = "$score",
                                color = Color.White,
                                fontSize = 48.sp,
                                fontWeight = FontWeight.Black,
                                lineHeight = 48.sp
                            )
                            Text(
                                text = "/100",
                                color = Color.White.copy(alpha = 0.7f),
                                fontSize = 18.sp,
                                fontWeight = FontWeight.SemiBold,
                                modifier = Modifier.padding(bottom = 8.dp, start = 4.dp)
                            )
                        }
                    }

                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .height(50.dp)
                                .width(1.dp)
                                .background(Color.White.copy(alpha = 0.3f))
                        )

                        Spacer(modifier = Modifier.width(16.dp))

                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(
                                text = scoreMessage,
                                color = Color.White,
                                fontWeight = FontWeight.Bold,
                                fontSize = 14.sp
                            )
                            if (onShareClick != null) {
                                Spacer(modifier = Modifier.height(8.dp))
                                Box(
                                    modifier = Modifier
                                        .size(36.dp)
                                        .clip(CircleShape)
                                        .background(Color.White.copy(alpha = 0.2f))
                                        .clickable { onShareClick() },
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(Icons.Rounded.Share, null, tint = Color.White, modifier = Modifier.size(18.dp))
                                }
                            }
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(contentAlignment = Alignment.Center, modifier = Modifier.size(100.dp)) {
                CircularProgressIndicator(
                    progress = { 1f },
                    modifier = Modifier.size(100.dp),
                    color = Color(0xFFF5F5F5),
                    strokeWidth = 8.dp
                )
                CircularProgressIndicator(
                    progress = { (data.caloriesIn.toFloat() / data.caloriesGoal).coerceIn(0f, 1f) },
                    modifier = Modifier.size(100.dp),
                    color = ProgressGreen,
                    strokeWidth = 8.dp,
                    strokeCap = StrokeCap.Round
                )
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = "${data.caloriesIn}",
                        fontWeight = FontWeight.Black,
                        fontSize = 22.sp,
                        color = TextDark
                    )
                    Text("kcal", fontSize = 12.sp, color = Color.Gray, fontWeight = FontWeight.Medium)
                }
            }

            Spacer(modifier = Modifier.width(24.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text("Meta Diaria", fontSize = 12.sp, color = Color.Gray, fontWeight = FontWeight.Bold)
                Text("${data.caloriesGoal} kcal", fontSize = 18.sp, color = TextDark, fontWeight = FontWeight.SemiBold)

                Spacer(modifier = Modifier.height(12.dp))

                Row(verticalAlignment = Alignment.CenterVertically) {
                    if (data.caloriesIn <= data.caloriesGoal + 100) {
                        Icon(Icons.Rounded.CheckCircle, null, tint = ProgressGreen, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("En objetivo", color = ProgressGreen, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                    } else {
                        Icon(Icons.Rounded.Warning, null, tint = RabCarrot, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Superavit", color = RabCarrot, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            SummaryMacroCard(
                value = "${data.protein}g",
                label = "Proteína",
                icon = Icons.Rounded.MonitorHeart,
                color = SkyText,
                bg = bgSky,
                modifier = Modifier.weight(1f)
            )
            SummaryMacroCard(
                value = "${data.carbs}g",
                label = "Carbos",
                icon = Icons.Rounded.LocalPizza,
                color = yellowText,
                bg = bgYellow,
                modifier = Modifier.weight(1f)
            )
            SummaryMacroCard(
                value = "${data.fat}g",
                label = "Grasas",
                icon = Icons.Rounded.WaterDrop,
                color = redText,
                bg = bgRedLight,
                modifier = Modifier.weight(1f)
            )
        }

        Spacer(modifier = Modifier.height(12.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            SummaryStatCard(
                value = "${data.waterGlasses * 250}ml",
                label = "Agua",
                icon = Icons.Rounded.WaterDrop,
                color = SkyText,
                bg = bgSky,
                modifier = Modifier.weight(1f)
            )
            SummaryStatCard(
                value = "${data.caloriesBurned}",
                label = "Quemadas",
                icon = Icons.Rounded.LocalFireDepartment,
                color = redText,
                bg = bgRedLight,
                modifier = Modifier.weight(1f)
            )
        }

        Spacer(modifier = Modifier.height(12.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            SummaryStatCard(
                value = "${data.fastingHours}h",
                label = "Ayuno",
                icon = Icons.Rounded.Timer,
                color = purpleText,
                bg = bgPurple,
                modifier = Modifier.weight(1f)
            )
            SummaryStatCard(
                value = "${data.weight}kg",
                label = "Peso",
                icon = Icons.Rounded.MonitorWeight,
                color = greenText,
                bg = bgGreen,
                modifier = Modifier.weight(1f),
                onClick = onWeightClick
            )
        }

        Spacer(modifier = Modifier.height(30.dp))

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(Color(0xFFF9FAFB), RoundedCornerShape(16.dp))
                .border(1.dp, Color(0xFFEEEEEE), RoundedCornerShape(16.dp))
                .padding(20.dp)
        ) {
            Text(
                "Tendencia Semanal",
                fontWeight = FontWeight.Bold,
                color = TextDark,
                fontSize = 14.sp
            )
            Spacer(modifier = Modifier.height(16.dp))

            Row(
                modifier = Modifier.fillMaxWidth().height(80.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Bottom
            ) {
                weeklyStats.forEach { (day, scoreVal) ->
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Bottom,
                        modifier = Modifier.fillMaxHeight()
                    ) {
                        Box(
                            modifier = Modifier
                                .width(12.dp)
                                .weight(1f)
                                .clip(RoundedCornerShape(6.dp))
                                .background(Color(0xFFEEEEEE)),
                            contentAlignment = Alignment.BottomCenter
                        ) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .fillMaxHeight(scoreVal.coerceIn(0.05f, 1f))
                                    .clip(RoundedCornerShape(6.dp))
                                    .background(
                                        if(scoreVal > 0.8f) ProgressGreen
                                        else if(scoreVal > 0.5f) RabCarrot
                                        else ScoreRed
                                    )
                            )
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(day, fontSize = 10.sp, color = TextLight, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(30.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.End,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("Generado por RabEat", color = Color.Gray, fontSize = 12.sp, fontWeight = FontWeight.Medium)
            Spacer(modifier = Modifier.width(8.dp))
            Box(
                modifier = Modifier
                    .size(24.dp)
                    .clip(RoundedCornerShape(6.dp))
                    .background(RabGreen),
                contentAlignment = Alignment.Center
            ) {
                Text("R", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 14.sp)
            }
        }
    }
}

// --- HELPER CARDS PARA EL DISEÑO ---

@Composable
fun SummaryMacroCard(
    value: String,
    label: String,
    icon: ImageVector,
    color: Color,
    bg: Color,
    modifier: Modifier
) {
    Card(
        modifier = modifier
            .aspectRatio(1f)
            .padding(2.dp),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = bg),
        elevation = CardDefaults.cardElevation(2.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(12.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Box(
                modifier = Modifier
                    .size(36.dp)
                    .background(Color.White.copy(alpha = 0.7f), CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(icon, null, tint = color, modifier = Modifier.size(20.dp))
            }
            Spacer(modifier = Modifier.height(8.dp))
            Text(value, fontWeight = FontWeight.Black, fontSize = 18.sp, color = TextDark)
            Text(label, fontSize = 12.sp, color = color.copy(alpha=0.9f), fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
fun SummaryStatCard(
    value: String,
    label: String,
    icon: ImageVector,
    color: Color,
    bg: Color,
    modifier: Modifier,
    onClick: (() -> Unit)? = null
) {
    Card(
        modifier = modifier
            .height(75.dp)
            .padding(2.dp)
            .then(if (onClick != null) Modifier.clickable { onClick() } else Modifier),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = bg),
        elevation = CardDefaults.cardElevation(2.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Start
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .background(Color.White.copy(alpha = 0.7f), CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(icon, null, tint = color, modifier = Modifier.size(22.dp))
            }
            Spacer(modifier = Modifier.width(16.dp))
            Column {
                Text(value, fontWeight = FontWeight.Black, fontSize = 18.sp, color = TextDark)
                Text(label, fontSize = 12.sp, color = color.copy(alpha=0.9f), fontWeight = FontWeight.Bold)
            }
        }
    }
}

// --- CALENDARIO ---
@Composable
fun rabCalendarView(
    selectedDate: LocalDate,
    history: Map<String, DailyStats>,
    onDateSelected: (LocalDate) -> Unit
) {
    var currentMonth by remember { mutableStateOf(YearMonth.from(selectedDate)) }
    val daysInMonth = currentMonth.lengthOfMonth()
    val firstDayOfWeek = currentMonth.atDay(1).dayOfWeek.value % 7

    Column(modifier = Modifier.padding(horizontal = 16.dp)) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = { currentMonth = currentMonth.minusMonths(1) }) {
                Icon(Icons.AutoMirrored.Filled.ArrowBackIos, null, tint = RabGreen, modifier = Modifier.size(18.dp))
            }
            Text(
                currentMonth.format(DateTimeFormatter.ofPattern("MMMM yyyy", Locale("es", "ES"))).replaceFirstChar { it.uppercase() },
                fontWeight = FontWeight.Bold,
                fontSize = 18.sp,
                color = TextDark
            )
            IconButton(onClick = { currentMonth = currentMonth.plusMonths(1) }) {
                Icon(Icons.AutoMirrored.Filled.ArrowForwardIos, null, tint = RabCarrot, modifier = Modifier.size(18.dp))
            }
        }

        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            listOf("D", "L", "M", "M", "J", "V", "S").forEach { day ->
                Text(day, fontSize = 12.sp, fontWeight = FontWeight.Bold, color = TextLight, modifier = Modifier.weight(1f), textAlign = TextAlign.Center)
            }
        }
        Spacer(modifier = Modifier.height(12.dp))

        LazyVerticalGrid(
            columns = GridCells.Fixed(7),
            modifier = Modifier.height(280.dp),
            userScrollEnabled = false,
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(firstDayOfWeek) { Box(Modifier.size(40.dp)) }
            items(daysInMonth) { day ->
                val date = currentMonth.atDay(day + 1)
                val isSelected = date == selectedDate
                val isToday = date == LocalDate.now()
                val historyData = history[date.toString()]
                val score = if (historyData != null) {
                    calculaterabScore(
                        DailyHistoryItem(
                            date = date,
                            caloriesIn = historyData.caloriesIn,
                            caloriesGoal = historyData.caloriesGoal,
                            caloriesBurned = historyData.caloriesBurned,
                            waterGlasses = historyData.waterIntake,
                            weight = historyData.weight.toDouble(),
                            fastingHours = historyData.fastingHours,
                            protein = 0, carbs = 0, fat = 0
                        )
                    )
                } else {
                    null
                }

                val bgModifier = when {
                    isSelected -> Modifier.background(rabHorizontalGradient)
                    isToday -> Modifier.background(RabGreen.copy(alpha = 0.1f))
                    else -> Modifier.background(Color.Transparent)
                }

                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(CircleShape)
                        .then(bgModifier)
                        .clickable { onDateSelected(date) },
                    contentAlignment = Alignment.Center
                ) {
                    if (score != null && !isSelected) {
                        val scoreColor = when {
                            score >= 80 -> ProgressGreen
                            score >= 50 -> RabCarrot
                            else -> ScoreRed
                        }
                        Canvas(modifier = Modifier.matchParentSize()) {
                            drawCircle(color = scoreColor, style = Stroke(width = 1.5.dp.toPx()), radius = size.minDimension / 2.2f)
                        }
                    }

                    Text(
                        "${day + 1}",
                        color = if (isSelected) Color.White else if (isToday) RabGreen else TextDark,
                        fontWeight = if (isSelected || isToday) FontWeight.Bold else FontWeight.Normal,
                        fontSize = 14.sp
                    )
                }
            }
        }
    }
}

// ==========================================
// COMPONENTES DE UI Y EDICIÓN
// ==========================================
@Composable
fun ProfileHeaderSection(viewModel: OnboardingViewModel, onEditPhoto: () -> Unit, onEditName: () -> Unit) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        // --- CÍRCULO DE IMAGEN MEJORADO ---
        Box(contentAlignment = Alignment.BottomEnd) {
            Surface(
                modifier = Modifier
                    .size(120.dp) // Un poco más grande para que destaque
                    .shadow(20.dp, CircleShape, spotColor = Color.Black.copy(alpha = 0.2f)),
                shape = CircleShape,
                color = Color.White,
                border = BorderStroke(4.dp, Color.White.copy(alpha = 0.4f)) // Borde semitransparente
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .clip(CircleShape)
                        .clickable { onEditPhoto() },
                    contentAlignment = Alignment.Center
                ) {
                    if (viewModel.photoUri != null) {
                        AsyncImage(
                            model = viewModel.photoUri,
                            contentDescription = null,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize()
                        )
                    } else {
                        // Avatar por defecto con gradiente sutil
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(Brush.linearGradient(listOf(Color(0xFFF5F7F8), Color(0xFFE0E0E0)))),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = viewModel.userName.take(1).uppercase().ifEmpty { "R" },
                                fontSize = 48.sp,
                                fontWeight = FontWeight.Black,
                                color = RabGreen
                            )
                        }
                    }
                }
            }

            // Botón de cámara más estilizado
            Box(
                modifier = Modifier
                    .offset(x = (-4).dp, y = (-4).dp)
                    .size(38.dp)
                    .background(RabCarrot, CircleShape)
                    .border(3.dp, Color.White, CircleShape)
                    .clickable { onEditPhoto() }
                    .shadow(4.dp, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(Icons.Rounded.CameraAlt, null, tint = Color.White, modifier = Modifier.size(18.dp))
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // --- CONTENEDOR DE NOMBRE MEJORADO ---
        Surface(
            onClick = onEditName,
            color = Color.White.copy(alpha = 0.15f),
            shape = RoundedCornerShape(24.dp),
            border = BorderStroke(1.dp, Color.White.copy(alpha = 0.3f))
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.padding(horizontal = 20.dp, vertical = 8.dp)
            ) {
                Text(
                    text = viewModel.userName.ifEmpty { "Usuario RabEat" },
                    color = Color.White,
                    fontSize = 24.sp,
                    fontWeight = FontWeight.ExtraBold,
                    letterSpacing = (-0.5).sp
                )
                Spacer(modifier = Modifier.width(8.dp))
                Icon(
                    Icons.Rounded.Edit,
                    null,
                    tint = Color.White.copy(alpha = 0.8f),
                    modifier = Modifier.size(18.dp)
                )
            }
        }
    }
}
@Composable
fun ProfileQuickStatsRow(
    viewModel: OnboardingViewModel,
    isTransparent: Boolean = false,
    onMainClick: () -> Unit,
    onBmiClick: () -> Unit
) {
    val bmi = if (viewModel.height > 0) viewModel.weight / ((viewModel.height / 100.0) * (viewModel.height / 100.0)) else 0.0

    val bmiColor = when {
        bmi < 18.5 -> Color(0xFF42A5F5)
        bmi < 24.9 -> Color(0xFF66BB6A)
        bmi < 29.9 -> Color(0xFFFFA726)
        else -> Color(0xFFEF5350)
    }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp)
            .shadow(25.dp, RoundedCornerShape(28.dp), spotColor = Color.Black.copy(alpha = 0.1f))
            .clickable { onMainClick() },
        shape = RoundedCornerShape(28.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(0.dp)
    ) {
        Row(
            modifier = Modifier
                .padding(vertical = 24.dp, horizontal = 16.dp)
                .fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.CenterVertically
        ) {
            ProfileStatItem(
                label = "RACHA",
                value = "${viewModel.streakDays}",
                unit = "días",
                isTransparent = false,
                valueColor = RabCarrot,
                icon = Icons.Rounded.LocalFireDepartment
            )

            VerticalDivider(isTransparent = false)

            ProfileStatItem(
                label = "PESO",
                value = "${viewModel.weight}",
                unit = "kg",
                isTransparent = false,
                icon = Icons.Rounded.MonitorWeight
            )

            VerticalDivider(isTransparent = false)

            ProfileStatItem(
                label = "IMC",
                value = String.format(Locale.US, "%.1f", bmi),
                unit = "",
                isTransparent = false,
                valueColor = bmiColor,
                onClick = onBmiClick,
                icon = Icons.Rounded.Info
            )
        }
    }
}

@Composable
fun VerticalDivider(isTransparent: Boolean = false) {
    Box(
        modifier = Modifier
            .height(32.dp)
            .width(1.dp)
            .background(
                if (isTransparent) Color.White.copy(alpha = 0.3f)
                else Color(0xFFF0F0F0)
            )
    )
}
@Composable
fun ProfileStatItem(
    label: String,
    value: String,
    unit: String,
    isTransparent: Boolean,
    valueColor: Color? = null,
    onClick: (() -> Unit)? = null,
    icon: ImageVector? = null
) {
    val baseTextColor = if (isTransparent) Color.White else Color(0xFF2D3436)
    val finalValueColor = valueColor ?: baseTextColor
    val labelColor = if (isTransparent) Color.White.copy(alpha = 0.7f) else Color(0xFF9E9E9E)

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .clip(RoundedCornerShape(12.dp))
            .then(if (onClick != null) Modifier.clickable { onClick() } else Modifier)
            .padding(4.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            if (icon != null) {
                Icon(icon, null, tint = finalValueColor.copy(alpha = 0.6f), modifier = Modifier.size(14.dp))
                Spacer(modifier = Modifier.width(4.dp))
            }
            Text(
                text = value,
                fontSize = 28.sp,
                fontWeight = FontWeight.Black,
                color = finalValueColor,
                letterSpacing = (-1).sp
            )
        }
        Text(
            text = label,
            fontSize = 11.sp,
            color = labelColor,
            fontWeight = FontWeight.ExtraBold,
            letterSpacing = 1.sp
        )
    }
}
@Composable
fun BmiInfoDialog(bmi: Double, onDismiss: () -> Unit) {
    val (color, label, description) = when {
        bmi < 18.5 -> Triple(Color(0xFF42A5F5), "Bajo Peso", "Tu peso está por debajo de lo recomendado. Es importante nutrirte bien.")
        bmi < 24.9 -> Triple(Color(0xFF66BB6A), "Peso Normal", "¡Excelente! Tu peso es saludable para tu altura.")
        bmi < 29.9 -> Triple(Color(0xFFFFA726), "Sobrepeso", "Estás un poco por encima de tu peso ideal. Pequeños cambios ayudan.")
        else -> Triple(Color(0xFFEF5350), "Obesidad", "Tu peso puede implicar riesgos de salud. Consulta a un profesional.")
    }

    Dialog(onDismissRequest = onDismiss) {
        Card(
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            elevation = CardDefaults.cardElevation(8.dp)
        ) {
            Column(
                modifier = Modifier.padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text("Tu IMC", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = TextDark)
                Spacer(modifier = Modifier.height(16.dp))

                BmiGauge(bmi = bmi, color = color, modifier = Modifier.size(220.dp, 120.dp))

                Spacer(modifier = Modifier.height(8.dp))

                Text(label, fontSize = 20.sp, fontWeight = FontWeight.Bold, color = color)
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    description,
                    textAlign = TextAlign.Center,
                    color = TextGray,
                    fontSize = 14.sp,
                    lineHeight = 20.sp
                )

                Spacer(modifier = Modifier.height(24.dp))

                Button(onClick = onDismiss, modifier = Modifier.fillMaxWidth(), colors = ButtonDefaults.buttonColors(containerColor = RabGreen)) {
                    Text("Entendido", fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

@Composable
fun BmiGauge(bmi: Double, color: Color, modifier: Modifier = Modifier) {
    val textMeasurer = rememberTextMeasurer()

    Canvas(modifier = modifier) {
        val width = size.width
        val strokeWidth = 25.dp.toPx()

        drawArc(
            color = Color(0xFF42A5F5),
            startAngle = 180f,
            sweepAngle = 51f,
            useCenter = false,
            style = Stroke(width = strokeWidth, cap = StrokeCap.Butt)
        )
        drawArc(
            color = Color(0xFF66BB6A),
            startAngle = 180f + 51f,
            sweepAngle = 39f,
            useCenter = false,
            style = Stroke(width = strokeWidth, cap = StrokeCap.Butt)
        )
        drawArc(
            color = Color(0xFFFFA726),
            startAngle = 180f + 90f,
            sweepAngle = 30f,
            useCenter = false,
            style = Stroke(width = strokeWidth, cap = StrokeCap.Butt)
        )
        drawArc(
            color = Color(0xFFEF5350),
            startAngle = 180f + 120f,
            sweepAngle = 60f,
            useCenter = false,
            style = Stroke(width = strokeWidth, cap = StrokeCap.Butt)
        )

        val bmiClamped = bmi.coerceIn(10.0, 40.0)
        val angle = 180f + ((bmiClamped - 10) / 30 * 180).toFloat()
        val rad = Math.toRadians(angle.toDouble())

        val center = Offset(width / 2, size.height)
        val needleLength = size.height - 15.dp.toPx()
        val endX = center.x + (needleLength * Math.cos(rad)).toFloat()
        val endY = center.y + (needleLength * Math.sin(rad)).toFloat()

        drawLine(
            color = TextDark,
            start = center,
            end = Offset(endX, endY),
            strokeWidth = 4.dp.toPx(),
            cap = StrokeCap.Round
        )

        drawCircle(TextDark, radius = 6.dp.toPx(), center = center)

        val textLayout = textMeasurer.measure(
            text = androidx.compose.ui.text.AnnotatedString(String.format(Locale.US, "%.1f", bmi)),
            style = androidx.compose.ui.text.TextStyle(
                fontSize = 36.sp,
                fontWeight = FontWeight.Black,
                color = color,
                textAlign = TextAlign.Center
            )
        )
        drawText(
            textLayout,
            topLeft = Offset(center.x - textLayout.size.width / 2, center.y - textLayout.size.height - 40.dp.toPx())
        )
    }
}

@Composable
fun ProfileMenuCard(
    title: String,
    subtitle: String,
    icon: ImageVector,
    color: Color,
    isLocked: Boolean = false,
    isLoading: Boolean = false,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(enabled = !isLoading && !isLocked) { onClick() },
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = if (isLocked) Color(0xFFF5F5F5) else Color.White),
        elevation = CardDefaults.cardElevation(0.dp),
        border = BorderStroke(1.dp, Color(0xFFF0F0F0))
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .background(if (isLocked) Color.Gray.copy(alpha = 0.2f) else color.copy(alpha = 0.1f), RoundedCornerShape(12.dp)),
                contentAlignment = Alignment.Center
            ) {
                if (isLoading) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(20.dp),
                        color = color,
                        strokeWidth = 2.dp
                    )
                } else {
                    Icon(icon, null, tint = color, modifier = Modifier.size(24.dp))
                }
            }
            Spacer(modifier = Modifier.width(16.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(title, fontWeight = FontWeight.SemiBold, fontSize = 15.sp, color = TextDark)
                Text(subtitle, fontSize = 12.sp, color = TextLight)
            }

            if (isLocked) {
                Icon(Icons.Rounded.Lock, null, tint = Color.Gray, modifier = Modifier.size(20.dp))
            } else {
                Icon(Icons.Rounded.ChevronRight, null, tint = Color.LightGray)
            }
        }
    }
}

@Composable
fun PremiumBanner(onClick: () -> Unit) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() },
        shape = RoundedCornerShape(16.dp),
        elevation = CardDefaults.cardElevation(8.dp)
    ) {
        Row(
            modifier = Modifier
                .background(Brush.horizontalGradient(listOf(RabGreen, RabCarrot)))
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .background(Color.White.copy(alpha = 0.2f), CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(Icons.Rounded.Star, contentDescription = null, tint = Color.White)
            }
            Spacer(modifier = Modifier.width(12.dp))
            Column {
                Text("Pásate a RabEat Premium", fontWeight = FontWeight.Bold, color = Color.White, fontSize = 16.sp)
                Text("Desbloquea historial, análisis y más", fontSize = 12.sp, color = Color.White.copy(alpha = 0.9f))
            }
            Spacer(modifier = Modifier.weight(1f))
            Icon(Icons.AutoMirrored.Filled.ArrowForwardIos, null, tint = Color.White, modifier = Modifier.size(16.dp))
        }
    }
}

@Composable
fun PhysicalDataEditSheet(
    currentWeight: Int,
    currentHeight: Int,
    currentAge: Int,
    currentGender: String,
    currentGoalType: String,
    isPremium: Boolean,
    onSave: (Int, Int, Int, String, String) -> Unit
) {
    var weight by remember { mutableIntStateOf(currentWeight) }
    var height by remember { mutableIntStateOf(currentHeight) }
    var age by remember { mutableIntStateOf(currentAge) }
    var gender by remember { mutableStateOf(currentGender) }
    var goalType by remember { mutableStateOf(currentGoalType) }

    var showWeightPicker by remember { mutableStateOf(false) }
    var showHeightPicker by remember { mutableStateOf(false) }
    var showAgePicker by remember { mutableStateOf(false) }

    val context = LocalContext.current

    val bmi = if (height > 0) weight / ((height / 100.0) * (height / 100.0)) else 0.0
    val (bmiColor, bmiLabel) = when {
        bmi < 18.5 -> Color(0xFF42A5F5) to "Bajo Peso"
        bmi < 24.9 -> Color(0xFF66BB6A) to "Peso Normal"
        bmi < 29.9 -> Color(0xFFFFA726) to "Sobrepeso"
        else -> Color(0xFFEF5350) to "Obesidad"
    }

    if (showWeightPicker) RabNumberPickerSheet("Peso", (30..150).toList(), weight, "kg", { showWeightPicker = false }) { weight = it; showWeightPicker = false }
    if (showHeightPicker) RabNumberPickerSheet("Altura", (100..230).toList(), height, "cm", { showHeightPicker = false }) { height = it; showHeightPicker = false }
    if (showAgePicker) RabNumberPickerSheet("Edad", (10..100).toList(), age, "años", { showAgePicker = false }) { age = it; showAgePicker = false }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState())
            .padding(bottom = 30.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            Modifier
                .padding(vertical = 12.dp)
                .width(40.dp)
                .height(4.dp)
                .background(Color.LightGray.copy(alpha = 0.5f), CircleShape)
        )

        Text("Tus Métricas", fontSize = 20.sp, fontWeight = FontWeight.Bold, color = TextDark)
        Text("Datos para personalizar tu plan", fontSize = 13.sp, color = TextGray)

        Spacer(modifier = Modifier.height(24.dp))

        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp),
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            elevation = CardDefaults.cardElevation(4.dp),
            border = BorderStroke(1.dp, Color(0xFFF0F0F0))
        ) {
            Column(modifier = Modifier.padding(20.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text("IMC Estimado", fontSize = 12.sp, color = TextLight, fontWeight = FontWeight.Bold)
                        Text(
                            text = String.format(Locale.US, "%.1f", bmi),
                            fontSize = 36.sp,
                            fontWeight = FontWeight.Black,
                            color = bmiColor,
                            letterSpacing = (-1).sp
                        )
                    }
                    Box(
                        modifier = Modifier
                            .background(bmiColor.copy(alpha = 0.1f), RoundedCornerShape(12.dp))
                            .padding(horizontal = 12.dp, vertical = 6.dp)
                    ) {
                        Text(bmiLabel, color = bmiColor, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                    }
                }
                Spacer(modifier = Modifier.height(16.dp))

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(8.dp)
                        .clip(RoundedCornerShape(4.dp))
                        .background(Color(0xFFF0F0F0))
                ) {
                    val progress = ((bmi - 15) / 25).coerceIn(0.0, 1.0).toFloat()
                    Box(
                        modifier = Modifier
                            .fillMaxWidth(progress)
                            .fillMaxHeight()
                            .background(Brush.horizontalGradient(listOf(bmiColor.copy(alpha = 0.6f), bmiColor)))
                    )
                }

                Spacer(modifier = Modifier.height(6.dp))
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text("15", fontSize = 10.sp, color = Color.Gray)
                    Text("25", fontSize = 10.sp, color = Color.Gray)
                    Text("40", fontSize = 10.sp, color = Color.Gray)
                }
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            MetricInputTile(
                title = "Peso",
                value = "$weight",
                unit = "kg",
                icon = Icons.Rounded.MonitorWeight,
                modifier = Modifier.weight(1f),
                onClick = { showWeightPicker = true }
            )
            MetricInputTile(
                title = "Altura",
                value = "$height",
                unit = "cm",
                icon = Icons.Rounded.Height,
                modifier = Modifier.weight(1f),
                onClick = { showHeightPicker = true }
            )
            MetricInputTile(
                title = "Edad",
                value = "$age",
                unit = "años",
                icon = Icons.Rounded.Cake,
                modifier = Modifier.weight(1f),
                onClick = { showAgePicker = true }
            )
        }

        Spacer(modifier = Modifier.height(32.dp))

        Column(modifier = Modifier.padding(horizontal = 24.dp)) {
            Text("Objetivo Principal", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = TextDark)
            Spacer(modifier = Modifier.height(12.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                GoalSelectionPill("Perder", goalType == "Perder", Modifier.weight(1f)) { goalType = "Perder" }
                GoalSelectionPill("Mantener", goalType == "Mantener", Modifier.weight(1f)) { goalType = "Mantener" }
                GoalSelectionPill("Ganar", goalType == "Ganar", Modifier.weight(1f), isLocked = !isPremium) {
                    if (isPremium) goalType = "Ganar"
                    else Toast.makeText(context, "Objetivo Premium ⭐", Toast.LENGTH_SHORT).show()
                }
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        Column(modifier = Modifier.padding(horizontal = 24.dp)) {
            Text("Sexo Biológico", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = TextDark)
            Spacer(modifier = Modifier.height(12.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                GenderSelectionCard("Hombre", Icons.Rounded.Male, gender == "Hombre", Modifier.weight(1f)) { gender = "Hombre" }
                GenderSelectionCard("Mujer", Icons.Rounded.Female, gender == "Mujer", Modifier.weight(1f)) { gender = "Mujer" }
            }
        }

        Spacer(modifier = Modifier.height(40.dp))

        Button(
            onClick = { onSave(weight, height, age, gender, goalType) },
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp)
                .height(55.dp),
            colors = ButtonDefaults.buttonColors(containerColor = TextDark),
            shape = RoundedCornerShape(16.dp),
            elevation = ButtonDefaults.buttonElevation(8.dp)
        ) {
            Text("Guardar Cambios", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = Color.White)
        }
    }
}

@Composable
fun SmallGlassButton(icon: ImageVector, onClick: () -> Unit) {
    Box(
        modifier = Modifier
            .size(40.dp)
            .clip(CircleShape)
            .background(Color.White.copy(alpha = 0.3f))
            .clickable { onClick() },
        contentAlignment = Alignment.Center
    ) {
        Icon(icon, null, tint = Color.White, modifier = Modifier.size(20.dp))
    }
}
@Composable
fun rabEditDialog(title: String, initialValue: String, onDismiss: () -> Unit, onSave: (String) -> Unit) {
    var text by remember { mutableStateOf(initialValue) }

    Dialog(onDismissRequest = onDismiss) {
        Card(
            shape = RoundedCornerShape(28.dp),
            // FORZAMOS FONDO BLANCO SIEMPRE
            colors = CardDefaults.cardColors(
                containerColor = Color.White
            ),
            elevation = CardDefaults.cardElevation(12.dp)
        ) {
            Column(
                modifier = Modifier.padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = title,
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Black,
                    color = TextDark // Texto oscuro para que se vea sobre el blanco
                )

                Spacer(modifier = Modifier.height(20.dp))

                OutlinedTextField(
                    value = text,
                    onValueChange = { text = it },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = TextDark,
                        unfocusedTextColor = TextDark,
                        focusedBorderColor = RabGreen,
                        unfocusedBorderColor = Color(0xFFEEEEEE),
                        // Fondo del input ligeramente gris para que resalte sobre el blanco del Card
                        focusedContainerColor = Color(0xFFFBFBFB),
                        unfocusedContainerColor = Color(0xFFFBFBFB),
                        cursorColor = RabGreen
                    )
                )

                Spacer(modifier = Modifier.height(28.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    // Botón Cancelar
                    TextButton(
                        onClick = onDismiss,
                        modifier = Modifier.weight(1f)
                    ) {
                        Text("Cancelar", fontWeight = FontWeight.Bold, color = TextGray)
                    }

                    // Botón Guardar
                    Button(
                        onClick = { onSave(text) },
                        modifier = Modifier.weight(1f).height(48.dp),
                        shape = RoundedCornerShape(16.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = RabGreen,
                            contentColor = Color.White
                        )
                    ) {
                        Text("Guardar", fontWeight = FontWeight.Black)
                    }
                }
            }
        }
    }
}
@Composable
fun MetricInputTile(
    title: String,
    value: String,
    unit: String,
    icon: ImageVector,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Card(
        modifier = modifier
            .aspectRatio(0.85f)
            .clickable { onClick() },
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0xFFF5F7F8)),
        elevation = CardDefaults.cardElevation(0.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(12.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Box(
                modifier = Modifier
                    .size(32.dp)
                    .background(Color.White, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(icon, null, tint = RabCarrot, modifier = Modifier.size(18.dp))
            }

            Column {
                Row(verticalAlignment = Alignment.Bottom) {
                    Text(value, fontSize = 20.sp, fontWeight = FontWeight.Black, color = TextDark)
                    Spacer(modifier = Modifier.width(2.dp))
                    Text(unit, fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = TextGray, modifier = Modifier.padding(bottom = 3.dp))
                }
                Text(title, fontSize = 12.sp, color = TextGray)
            }
        }
    }
}

@Composable
fun GoalSelectionPill(text: String, isSelected: Boolean, modifier: Modifier = Modifier, isLocked: Boolean = false, onClick: () -> Unit) {
    val backgroundColor = if (isSelected) RabGreen else Color.White
    val textColor = if (isSelected) Color.White else TextGray
    val borderColor = if (isSelected) Color.Transparent else Color(0xFFE0E0E0)

    Box(
        modifier = modifier
            .height(45.dp)
            .clip(RoundedCornerShape(12.dp))
            .background(backgroundColor)
            .border(if (isSelected) 0.dp else 1.dp, borderColor, RoundedCornerShape(12.dp))
            .clickable { onClick() },
        contentAlignment = Alignment.Center
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(text, fontSize = 13.sp, fontWeight = FontWeight.Bold, color = textColor)
            if (isLocked) {
                Spacer(modifier = Modifier.width(4.dp))
                Icon(Icons.Rounded.Lock, null, tint = if(isSelected) Color.White else Color.Gray, modifier = Modifier.size(12.dp))
            }
        }
    }
}

@Composable
fun GenderSelectionCard(text: String, icon: ImageVector, isSelected: Boolean, modifier: Modifier = Modifier, onClick: () -> Unit) {
    val backgroundColor = if (isSelected) RabCarrot else Color(0xFFFAFAFA)
    val contentColor = if (isSelected) Color.White else TextLight

    Card(
        modifier = modifier
            .height(60.dp)
            .clickable { onClick() },
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = backgroundColor),
        elevation = CardDefaults.cardElevation(0.dp),
        border = if(!isSelected) BorderStroke(1.dp, Color(0xFFEEEEEE)) else null
    ) {
        Row(
            modifier = Modifier.fillMaxSize(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            Icon(icon, null, tint = contentColor, modifier = Modifier.size(24.dp))
            Spacer(modifier = Modifier.width(8.dp))
            Text(text, fontSize = 14.sp, fontWeight = FontWeight.Bold, color = contentColor)
        }
    }
}
// --- AL FINAL DE ProfileScreen.kt ---

@Composable
fun FullHistoryListScreen(
    title: String,
    isFood: Boolean, // true = Comida, false = Ejercicio
    viewModel: OnboardingViewModel,
    onBack: () -> Unit
) {
    // Obtenemos y ordenamos los datos (de más reciente a más antiguo)
    val historyMap = if (isFood) viewModel.foodHistory else viewModel.workoutHistory
    val sortedDates = historyMap.keys.sortedDescending() // Fechas como String YYYY-MM-DD

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFF8F9FA))
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            // HEADER
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Color.White)
                    .padding(top = 40.dp, bottom = 16.dp, start = 16.dp, end = 16.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    SmallGlassButton(Icons.AutoMirrored.Filled.ArrowBack) { onBack() }
                    Spacer(modifier = Modifier.width(16.dp))
                    Text(
                        text = title,
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold,
                        color = TextDark
                    )
                }
            }

            // LISTA
            if (sortedDates.isEmpty()) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(
                            if(isFood) Icons.Rounded.RestaurantMenu else Icons.Rounded.FitnessCenter,
                            null,
                            tint = Color.Gray,
                            modifier = Modifier.size(64.dp)
                        )
                        Spacer(modifier = Modifier.height(16.dp))
                        Text("No hay historial aún", color = TextGray)
                    }
                }
            } else {
                androidx.compose.foundation.lazy.LazyColumn(
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(24.dp)
                ) {
                    items(sortedDates) { dateString ->
                        // Convertir fecha string a formato legible
                        val dateText = try {
                            LocalDate.parse(dateString).format(
                                DateTimeFormatter.ofPattern("EEEE d 'de' MMMM", Locale("es", "ES"))
                            ).replaceFirstChar { it.uppercase() }
                        } catch (e: Exception) { dateString }

                        Column {
                            // Cabecera de Fecha
                            Text(
                                text = dateText,
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold,
                                color = if(isFood) RabCarrot else RabGreen,
                                modifier = Modifier.padding(bottom = 8.dp, start = 4.dp)
                            )

                            // Items del día
                            if (isFood) {
                                val foods = viewModel.getFoodHistoryForDate(dateString)
                                foods.forEach { food ->
                                    HistoryFoodItemRow(food) // Usamos el componente que creamos antes
                                }
                            } else {
                                val workouts = viewModel.getWorkoutHistoryForDate(dateString)
                                workouts.forEach { workout ->
                                    HistoryWorkoutItemRow(workout) // Usamos el componente que creamos antes
                                }
                            }
                        }
                    }
                    item { Spacer(modifier = Modifier.height(50.dp)) }
                }
            }
        }
    }
}
// --- AGREGAR AL FINAL DE ProfileScreen.kt ---

@Composable
fun HistorySectionTitle(title: String, icon: ImageVector, color: Color) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 12.dp)
    ) {
        Box(
            modifier = Modifier
                .size(32.dp)
                .background(color.copy(alpha = 0.1f), CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Icon(icon, null, tint = color, modifier = Modifier.size(18.dp))
        }
        Spacer(modifier = Modifier.width(12.dp))
        Text(title, fontSize = 16.sp, fontWeight = FontWeight.Bold, color = Color(0xFF2D3436))
    }
}

@Composable
fun HistoryFoodItemRow(item: com.cfdevelopment.RabEat.data.FoodItem) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(0.dp),
        border = BorderStroke(1.dp, Color(0xFFF0F0F0))
    ) {
        Row(
            modifier = Modifier
                .padding(12.dp)
                .fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(item.name, fontWeight = FontWeight.SemiBold, color = Color(0xFF2D3436), fontSize = 14.sp)
                Text(item.serving_desc ?: "Porción", color = Color.Gray, fontSize = 12.sp)
            }
            Text(
                "${item.calories} kcal",
                fontWeight = FontWeight.Bold,
                color = RabCarrot,
                fontSize = 14.sp
            )
        }
    }
}

@Composable
fun HistoryWorkoutItemRow(item: com.cfdevelopment.RabEat.data.WorkoutLogEntry) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(0.dp),
        border = BorderStroke(1.dp, Color(0xFFF0F0F0))
    ) {
        Row(
            modifier = Modifier
                .padding(12.dp)
                .fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                Icon(Icons.Rounded.FitnessCenter, null, tint = RabGreen, modifier = Modifier.size(20.dp))
                Spacer(modifier = Modifier.width(12.dp))
                Column {
                    Text(item.name, fontWeight = FontWeight.SemiBold, color = Color(0xFF2D3436), fontSize = 14.sp)
                    Text(item.time, color = Color.Gray, fontSize = 12.sp)
                }
            }
            Text(
                "-${item.calories} kcal",
                fontWeight = FontWeight.Bold,
                color = RabGreen,
                fontSize = 14.sp
            )
        }
    }
}
// ==========================================
// NUEVA PANTALLA: HISTORIAL DE COMIDAS
// ==========================================
@Composable
fun FoodHistoryScreen(
    viewModel: OnboardingViewModel,
    onBack: () -> Unit
) {
    var selectedDate by remember { mutableStateOf(LocalDate.now()) }
    var showDetailDialog by remember { mutableStateOf(false) }

    // Cargamos el historial completo al iniciar
    LaunchedEffect(Unit) {
        viewModel.loadCompleteHistory()
    }

    val savedHistory = viewModel.statsHistory

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFF8F9FA))
    ) {
        Column(modifier = Modifier.fillMaxSize()) {

            // Header estilo Balance Corporal
            FoodHistoryHeader(onBack = onBack)

            // Contenedor con Scroll para que no se corte en pantallas pequeñas
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(vertical = 24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // LA "HOJA" BLANCA PARA EL CALENDARIO
                Card(
                    modifier = Modifier
                        .fillMaxWidth(0.92f) // No toca los bordes, queda centrado
                        .wrapContentHeight(),
                    shape = RoundedCornerShape(28.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    elevation = CardDefaults.cardElevation(4.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        // CALENDARIO CON ALTURA CONTROLADA
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(340.dp) // Limitamos el largo para que sea consistente
                        ) {
                            rabCalendarView(
                                selectedDate = selectedDate,
                                history = savedHistory,
                                onDateSelected = { date ->
                                    selectedDate = date
                                    showDetailDialog = true
                                }
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(18.dp))

                Text(
                    text = "Toca un día para ver el detalle de macros.",
                    fontSize = 13.sp,
                    color = Color.Gray.copy(alpha = 0.7f),
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(horizontal = 40.dp)
                )
            }
        }
    }

    // Diálogo Bento con los datos del pasado
    if (showDetailDialog) {
        HistoricalBentoDialog(
            date = selectedDate,
            viewModel = viewModel,
            onDismiss = { showDetailDialog = false }
        )
    }
}
@Composable
fun FoodHistoryHeader(onBack: () -> Unit) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(280.dp) // Altura premium similar a WeightTracker
            .background(Color(0xFF26A69A)) // Color base Teal
    ) {
        // 1. FONDO DEGRADADO (Igual que en WeightTracker, pero con tonos Teal)
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            Color(0xFF26A69A),
                            Color(0xFF1E867B) // Un tono más oscuro para el degradado
                        )
                    )
                )
        )

        // 2. ELEMENTOS DE NAVEGACIÓN (Top Bar)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 40.dp, start = 20.dp, end = 20.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(CircleShape)
                    .background(Color.White.copy(alpha = 0.2f)) // Transparencia estilo vidrio
                    .clickable { onBack() },
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Rounded.ArrowBack,
                    contentDescription = "Volver",
                    tint = Color.White
                )
            }
        }

        // 3. CONTENIDO PRINCIPAL (Texto y Mascota)
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 24.dp)
                .padding(bottom = 20.dp),
            verticalAlignment = Alignment.Bottom,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            // Textos alineados a la izquierda
            Column(
                modifier = Modifier
                    .weight(1f)
                    .padding(bottom = 20.dp)
            ) {
                Text(
                    text = "Tu Historial",
                    fontSize = 32.sp,
                    fontWeight = FontWeight.Black,
                    color = Color.White,
                    lineHeight = 36.sp
                )
                Text(
                    text = "de Comidas",
                    fontSize = 24.sp,
                    fontWeight = FontWeight.Medium,
                    color = Color.White.copy(alpha = 0.9f)
                )
            }

            // Mascota RabFood alineada a la derecha
            Image(
                painter = painterResource(id = R.drawable.rabitgoal),
                contentDescription = "Rab Food",
                modifier = Modifier
                    .size(160.dp)
                    .offset(x = 10.dp, y = 10.dp), // Ajuste de posición para que sobresalga un poco
                contentScale = ContentScale.Fit
            )
        }
    }
}
@Composable
fun HistoricalBentoDialog(
    date: LocalDate,
    viewModel: OnboardingViewModel, // Pasamos el viewModel completo
    onDismiss: () -> Unit
) {
    // 1. Cargamos temporalmente los datos históricos en el estado que tus funciones ya leen
    LaunchedEffect(date) {
        // Debes asegurarte de tener una función en tu ViewModel que cargue
        // los alimentos de una fecha específica en la lista 'loggedFoods'
        viewModel.loadFoodsForDate(date)
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Card(
            modifier = Modifier
                .fillMaxWidth(0.92f)
                .fillMaxHeight(0.85f),
            shape = RoundedCornerShape(32.dp),
            colors = CardDefaults.cardColors(containerColor = Color(0xFFFAFAFA)),
            elevation = CardDefaults.cardElevation(16.dp)
        ) {
            Column(modifier = Modifier.fillMaxSize()) {
                // USAMOS TU FUNCIÓN ORIGINAL DE HEADER
                NewReportHeader(onDismiss = onDismiss)

                Column(
                    modifier = Modifier
                        .weight(1f)
                        .padding(horizontal = 20.dp)
                ) {
                    Spacer(modifier = Modifier.height(20.dp))

                    var selectedTab by remember { mutableIntStateOf(0) }

                    // USAMOS TU CONTROL DE SEGMENTOS ORIGINAL
                    ModernSegmentedControl(
                        items = listOf("Resumen Diario", "Detalle Comidas"),
                        selectedIndex = selectedTab,
                        onIndexChanged = { selectedTab = it }
                    )

                    Spacer(modifier = Modifier.height(24.dp))

                    // USAMOS TUS VISTAS DE CONTENIDO ORIGINALES
                    AnimatedContent(targetState = selectedTab, label = "tab-switch") { tabIndex ->
                        when (tabIndex) {
                            0 -> DashboardBentoView(viewModel)
                            1 -> MealDetailTimeline(viewModel)
                        }
                    }
                }
                Spacer(modifier = Modifier.height(20.dp))
            }
        }
    }
}
@Composable
fun HistoricalReportHeader(date: LocalDate, onDismiss: () -> Unit) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(100.dp)
            .background(Brush.horizontalGradient(listOf(RabGreen, RabCarrot)))
    ) {
        Column(
            modifier = Modifier.align(Alignment.Center),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                "Resumen de Comidas",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = Color.White
            )
            Text(
                text = date.format(DateTimeFormatter.ofPattern("EEEE d 'de' MMMM", Locale("es", "ES"))).replaceFirstChar { it.uppercase() },
                style = MaterialTheme.typography.bodyMedium,
                color = Color.White.copy(alpha = 0.9f)
            )
        }

        IconButton(
            onClick = onDismiss,
            modifier = Modifier
                .align(Alignment.TopEnd)
                .padding(16.dp)
                .background(Color.White.copy(alpha = 0.2f), CircleShape)
                .size(32.dp)
        ) {
            Icon(Icons.Default.Close, "Cerrar", tint = Color.White, modifier = Modifier.size(18.dp))
        }
    }
}

@Composable
fun HistoricalDashboardView(
    foods: List<com.cfdevelopment.RabEat.data.FoodItem>,
    goal: Int,
    pGoal: Int, cGoal: Int, fGoal: Int
) {
    val totalCals = foods.sumOf { it.calories }
    val totalP = foods.sumOf { it.protein }
    val totalC = foods.sumOf { it.carbs }
    val totalF = foods.sumOf { it.fat }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState()),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(24.dp)
    ) {
        // Anillo Principal de Calorías (Estilo FoodScreen)
        Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(top = 16.dp)) {
            CircularProgressIndicator(
                progress = { 1f },
                modifier = Modifier.size(180.dp),
                color = Color(0xFFEEEEEE),
                strokeWidth = 14.dp,
                strokeCap = StrokeCap.Round
            )
            CircularProgressIndicator(
                progress = { if (goal > 0) (totalCals.toFloat() / goal).coerceAtMost(1f) else 0f },
                modifier = Modifier.size(180.dp),
                color = RabGreen,
                strokeWidth = 14.dp,
                strokeCap = StrokeCap.Round
            )
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text("$totalCals", fontSize = 42.sp, fontWeight = FontWeight.Black, color = TextDark)
                Text("de $goal kcal", fontSize = 14.sp, color = TextGray)
            }
        }

        // Fila de Anillos de Macros (Exactamente como en FoodScreen)
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceEvenly
        ) {
            // Reutilizando la lógica de mini-anillos de FoodScreen
            HistoricalMiniRing(totalP, pGoal, "Prot", Color(0xFF42A5F5))
            HistoricalMiniRing(totalC, cGoal, "Carb", RabCarrot)
            HistoricalMiniRing(totalF, fGoal, "Gras", Color(0xFFFFCA28))
        }
    }
}
@Composable
fun EmptyWorkoutState() {
    Column(
        modifier = Modifier.fillMaxWidth().padding(32.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Icon(Icons.Rounded.Info, null, modifier = Modifier.size(48.dp), tint = Color.LightGray)
        Spacer(modifier = Modifier.height(8.dp))
        Text("No registraste actividad física este día.", color = TextGray, textAlign = TextAlign.Center)
    }
}
@Composable
fun HistoricalMiniRing(value: Int, goal: Int, label: String, color: Color) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Box(contentAlignment = Alignment.Center) {
            CircularProgressIndicator(
                progress = { 1f },
                modifier = Modifier.size(70.dp),
                color = color.copy(alpha = 0.1f),
                strokeWidth = 6.dp
            )
            CircularProgressIndicator(
                progress = { if (goal > 0) (value.toFloat() / goal).coerceAtMost(1f) else 0f },
                modifier = Modifier.size(70.dp),
                color = color,
                strokeWidth = 6.dp,
                strokeCap = StrokeCap.Round
            )
            Text("$value", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = TextDark)
        }
        Text(label, fontSize = 12.sp, color = color, fontWeight = FontWeight.Bold, modifier = Modifier.padding(top = 4.dp))
    }
}
@Composable
fun HistoricalMacroCard(modifier: Modifier, title: String, value: Int, goal: Int, color: Color, icon: ImageVector) {
    Card(
        modifier = modifier.height(110.dp),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(2.dp)
    ) {
        Column(modifier = Modifier.fillMaxSize().padding(12.dp), verticalArrangement = Arrangement.SpaceBetween) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(icon, null, tint = color, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text(title, fontWeight = FontWeight.Bold, fontSize = 13.sp, color = Color.Gray)
            }
            Text("$value g / $goal g", fontSize = 16.sp, fontWeight = FontWeight.Black, color = Color(0xFF2D3436))
            LinearProgressIndicator(
                progress = { if (goal > 0) (value.toFloat() / goal).coerceIn(0f, 1f) else 0f },
                modifier = Modifier.fillMaxWidth().height(6.dp).clip(CircleShape),
                color = color,
                trackColor = color.copy(alpha = 0.1f)
            )
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun HistoricalTimelineView(foods: List<com.cfdevelopment.RabEat.data.FoodItem>) {
    val mealTypes = listOf("Desayuno", "Almuerzo", "Cena", "Snacks", "Bebida")

    if (foods.isEmpty()) {
        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Text("No hay alimentos registrados.", color = Color.Gray)
        }
    } else {
        androidx.compose.foundation.lazy.LazyColumn(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            mealTypes.forEach { type ->
                val items = foods.filter { it.type == type }
                if (items.isNotEmpty()) {
                    stickyHeader {
                        Text(
                            type,
                            Modifier.fillMaxWidth().background(Color(0xFFFAFAFA)).padding(8.dp),
                            fontWeight = FontWeight.Bold, color = RabGreen
                        )
                    }
                    items(items) { food ->
                        HistoryFoodItemRow(food) // Reutiliza tu fila de historial existente
                    }
                }
            }
        }
    }
}
@Composable
fun WorkoutHistoryScreen(
    viewModel: OnboardingViewModel,
    onBack: () -> Unit
) {
    var selectedDate by remember { mutableStateOf(LocalDate.now()) }
    var showDetailDialog by remember { mutableStateOf(false) }

    // Carga inicial del historial
    LaunchedEffect(Unit) {
        viewModel.loadCompleteHistory()
    }

    val savedHistory = viewModel.statsHistory

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFF8F9FA))
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            // Header con rabeatcoach
            WorkoutHistoryHeader(onBack = onBack)

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(vertical = 24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Card(
                    modifier = Modifier.fillMaxWidth(0.92f),
                    shape = RoundedCornerShape(28.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    elevation = CardDefaults.cardElevation(4.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Box(modifier = Modifier.fillMaxWidth().height(340.dp)) {
                            rabCalendarView(
                                selectedDate = selectedDate,
                                history = savedHistory,
                                onDateSelected = { date ->
                                    selectedDate = date
                                    showDetailDialog = true
                                }
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(18.dp))

                Text(
                    text = "Toca un día para ver tu rendimiento deportivo.",
                    fontSize = 13.sp,
                    color = Color.Gray.copy(alpha = 0.7f),
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(horizontal = 40.dp)
                )
            }
        }
    }

    if (showDetailDialog) {
        HistoricalWorkoutBentoDialog(
            date = selectedDate,
            viewModel = viewModel,
            onDismiss = { showDetailDialog = false }
        )
    }
}

@Composable
fun WorkoutHistoryHeader(onBack: () -> Unit) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(280.dp)
            .background(Brush.verticalGradient(listOf(RabGreen, Color(0xFF1B5E20))))
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 40.dp, start = 20.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(CircleShape)
                    .background(Color.White.copy(alpha = 0.2f))
                    .clickable { onBack() },
                contentAlignment = Alignment.Center
            ) {
                Icon(Icons.Rounded.ArrowBack, null, tint = Color.White)
            }
        }

        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 24.dp, vertical = 20.dp),
            verticalAlignment = Alignment.Bottom,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1f).padding(bottom = 20.dp)) {
                Text("Tu Historial", fontSize = 32.sp, fontWeight = FontWeight.Black, color = Color.White)
                Text("de Ejercicios", fontSize = 24.sp, fontWeight = FontWeight.Medium, color = Color.White.copy(alpha = 0.9f))
            }

            Image(
                painter = painterResource(id = R.drawable.rabeatcoach), // Imagen solicitada
                contentDescription = "Rab Coach",
                modifier = Modifier.size(170.dp).offset(x = 10.dp, y = 15.dp),
                contentScale = ContentScale.Fit
            )
        }
    }
}
@Composable
fun WorkoutDashboardBento(calories: Int, count: Int) {
    Column(
        modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(20.dp)
    ) {
        // Anillo de Calorías Quemadas
        Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(top = 16.dp)) {
            CircularProgressIndicator(
                progress = { 1f },
                modifier = Modifier.size(180.dp),
                color = Color(0xFFE8F5E9),
                strokeWidth = 14.dp
            )
            CircularProgressIndicator(
                progress = { (calories.toFloat() / 500f).coerceAtMost(1f) },
                modifier = Modifier.size(180.dp),
                color = RabGreen,
                strokeWidth = 14.dp,
                strokeCap = StrokeCap.Round
            )
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Icon(
                    Icons.Rounded.LocalFireDepartment,
                    null,
                    tint = RabCarrot,
                    modifier = Modifier.size(32.dp)
                )
                Text("$calories", fontSize = 42.sp, fontWeight = FontWeight.Black, color = TextDark)
                Text("kcal quemadas", fontSize = 14.sp, color = TextGray)
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            WorkoutStatCard(
                modifier = Modifier.weight(1f),
                title = "Sesiones",
                value = "$count",
                unit = "ejer.",
                icon = Icons.Rounded.FitnessCenter,
                color = RabGreen
            )
        }
    }
}

@Composable
fun WorkoutTimelineList(workouts: List<com.cfdevelopment.RabEat.data.WorkoutLogEntry>) {
    if (workouts.isEmpty()) {
        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Text("No hay ejercicios este día.", color = Color.Gray)
        }
    } else {
        LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            items(workouts) { workout ->
                HistoryWorkoutItemRow(workout)
            }
        }
    }
}
@Composable
fun HistoricalWorkoutBentoDialog(
    date: LocalDate,
    viewModel: OnboardingViewModel,
    onDismiss: () -> Unit
) {
    val workouts = remember(date) { viewModel.getWorkoutHistoryForDate(date.toString()) }
    val totalBurned = workouts.sumOf { it.calories }
    val totalSessions = workouts.size
    val totalMinutes = totalSessions * 30

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Card(
            modifier = Modifier
                .fillMaxWidth(0.94f)
                .fillMaxHeight(0.90f),
            shape = RoundedCornerShape(32.dp),
            colors = CardDefaults.cardColors(containerColor = Color(0xFFFBFBFB)),
            elevation = CardDefaults.cardElevation(12.dp)
        ) {
            Column(modifier = Modifier.fillMaxSize()) {
                // --- HEADER PREMIUM CON GRADIENTE Y GLASS ---
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(180.dp)
                        .background(
                            Brush.verticalGradient(
                                listOf(RabGreen, Color(0xFF1B5E20))
                            )
                        )
                ) {
                    // Círculos decorativos abstractos
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        drawCircle(Color.White.copy(alpha = 0.08f), radius = 100.dp.toPx(), center = Offset(0f, 0f))
                    }

                    Row(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(start = 24.dp, end = 12.dp, top = 20.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1.2f)) {
                            Text(
                                "RENDIMIENTO",
                                color = Color.White.copy(alpha = 0.7f),
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Black,
                                letterSpacing = 2.sp
                            )
                            Text(
                                date.format(DateTimeFormatter.ofPattern("EEEE, d MMMM", Locale("es")))
                                    .replaceFirstChar { it.uppercase() },
                                color = Color.White,
                                fontSize = 24.sp,
                                fontWeight = FontWeight.ExtraBold,
                                lineHeight = 28.sp
                            )
                            Spacer(modifier = Modifier.height(12.dp))
                            Surface(
                                color = Color.White.copy(alpha = 0.15f),
                                shape = RoundedCornerShape(50),
                                border = BorderStroke(1.dp, Color.White.copy(alpha = 0.2f))
                            ) {
                                Text(
                                    "Resumen Deportivo",
                                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp),
                                    color = Color.White,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }

                        // Mascota con escala mejorada
                        Image(
                            painter = painterResource(id = R.drawable.rabeatcoach),
                            contentDescription = "Rab Coach",
                            modifier = Modifier
                                .weight(1f)
                                .size(150.dp)
                                .offset(y = 15.dp),
                            contentScale = ContentScale.Fit
                        )
                    }

                    IconButton(
                        onClick = onDismiss,
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .padding(16.dp)
                            .background(Color.White.copy(alpha = 0.2f), CircleShape)
                            .size(32.dp)
                    ) {
                        Icon(Icons.Rounded.Close, null, tint = Color.White, modifier = Modifier.size(18.dp))
                    }
                }

                Column(
                    modifier = Modifier
                        .weight(1f)
                        .padding(horizontal = 20.dp)
                        .verticalScroll(rememberScrollState())
                ) {
                    Spacer(modifier = Modifier.height(28.dp))

                    Text(
                        "Métricas de Actividad",
                        fontWeight = FontWeight.Black,
                        color = TextDark,
                        fontSize = 18.sp
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    // BENTO GRID OPTIMIZADO
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(IntrinsicSize.Min), // Ajusta la altura al contenido de forma equilibrada
                        horizontalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        WorkoutStatCard(
                            modifier = Modifier.weight(1.1f).fillMaxHeight(),
                            title = "Energía Activa",
                            value = "+$totalBurned",
                            unit = "kcal",
                            icon = Icons.Rounded.LocalFireDepartment,
                            color = RabCarrot,
                            isLarge = true
                        )

                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(14.dp)
                        ) {
                            WorkoutStatCard(
                                modifier = Modifier.fillMaxWidth().weight(1f),
                                title = "Duración",
                                value = "$totalMinutes",
                                unit = "min",
                                icon = Icons.Rounded.Timer,
                                color = Color(0xFF42A5F5)
                            )
                            WorkoutStatCard(
                                modifier = Modifier.fillMaxWidth().weight(1f),
                                title = "Sesiones",
                                value = "$totalSessions",
                                unit = "n°",
                                icon = Icons.Rounded.Bolt, // Cambiado por un rayo para variar el icono
                                color = RabGreen
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(32.dp))

                    Text(
                        "Actividades Realizadas",
                        fontWeight = FontWeight.Black,
                        color = TextDark,
                        fontSize = 18.sp
                    )

                    Spacer(modifier = Modifier.height(14.dp))

                    if (workouts.isEmpty()) {
                        EmptyWorkoutState()
                    } else {
                        workouts.forEach { workout ->
                            ProfessionalWorkoutRow(workout)
                        }
                    }
                    Spacer(modifier = Modifier.height(40.dp))
                }
            }
        }
    }
}

@Composable
fun WorkoutStatCard(
    modifier: Modifier,
    title: String,
    value: String,
    unit: String,
    icon: ImageVector,
    color: Color,
    isLarge: Boolean = false
) {
    Card(
        modifier = modifier.shadow(
            elevation = 8.dp,
            shape = RoundedCornerShape(24.dp),
            spotColor = color.copy(alpha = 0.2f)
        ),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        border = BorderStroke(1.dp, Color(0xFFF8F9FA))
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(if (isLarge) 20.dp else 14.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Box(
                modifier = Modifier
                    .size(if (isLarge) 44.dp else 36.dp)
                    .background(color.copy(alpha = 0.12f), CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = color,
                    modifier = Modifier.size(if (isLarge) 24.dp else 20.dp)
                )
            }

            Column {
                Row(
                    verticalAlignment = Alignment.Bottom,
                    horizontalArrangement = Arrangement.Start
                ) {
                    Text(
                        text = value,
                        fontSize = if (isLarge) 34.sp else 24.sp,
                        fontWeight = FontWeight.Black,
                        color = TextDark,
                        letterSpacing = (-1).sp
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = unit,
                        fontSize = 13.sp,
                        color = color,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(bottom = 4.dp)
                    )
                }
                Text(
                    text = title.uppercase(),
                    fontSize = 10.sp,
                    color = Color.Gray,
                    fontWeight = FontWeight.ExtraBold,
                    letterSpacing = 0.5.sp
                )
            }
        }
    }
}
@Composable
fun ProfessionalWorkoutRow(item: com.cfdevelopment.RabEat.data.WorkoutLogEntry) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 6.dp),
        shape = RoundedCornerShape(20.dp),
        color = Color.White,
        border = BorderStroke(1.dp, Color(0xFFF0F0F0))
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Icono con contenedor más estilizado
            Box(
                modifier = Modifier
                    .size(52.dp)
                    .background(RabGreen.copy(alpha = 0.1f), RoundedCornerShape(16.dp)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Rounded.FitnessCenter,
                    contentDescription = null,
                    tint = RabGreen,
                    modifier = Modifier.size(24.dp)
                )
            }

            Spacer(modifier = Modifier.width(16.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = item.name.ifBlank { "Ejercicio General" },
                    fontWeight = FontWeight.Bold,
                    color = TextDark,
                    fontSize = 16.sp
                )
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        Icons.Rounded.AccessTime,
                        null,
                        tint = Color.LightGray,
                        modifier = Modifier.size(14.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = "Finalizado a las ${item.time}",
                        color = Color.Gray,
                        fontSize = 12.sp
                    )
                }
            }

            // Badge de Calorías
            Column(horizontalAlignment = Alignment.End) {
                Text(
                    text = "+${item.calories}",
                    fontWeight = FontWeight.Black,
                    color = RabGreen,
                    fontSize = 18.sp
                )
                Text(
                    text = "KCAL",
                    color = Color.LightGray,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}