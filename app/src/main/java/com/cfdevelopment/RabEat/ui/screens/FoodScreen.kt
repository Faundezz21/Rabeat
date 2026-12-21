package com.cfdevelopment.RabEat.ui.screens

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.SizeTransform
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Fastfood
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.LocalDrink
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.NightsStay
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Restaurant
import androidx.compose.material.icons.filled.RestaurantMenu
import androidx.compose.material.icons.outlined.Calculate
import androidx.compose.material.icons.outlined.DirectionsRun
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.MonitorWeight
import androidx.compose.material.icons.outlined.Star
import androidx.compose.material.icons.outlined.WbSunny
import androidx.compose.material.icons.rounded.BarChart
import androidx.compose.material.icons.rounded.ShowChart
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import coil.compose.AsyncImage
import com.cfdevelopment.RabEat.R
import com.cfdevelopment.RabEat.data.FoodItem
import com.cfdevelopment.RabEat.data.FoodRepository
import com.cfdevelopment.RabEat.ui.components.PaywallDialog
import com.cfdevelopment.RabEat.ui.theme.RabCarrot
import com.cfdevelopment.RabEat.ui.theme.RabGreen
import com.cfdevelopment.RabEat.ui.theme.TextDark
import com.cfdevelopment.RabEat.ui.theme.TextGray
import com.cfdevelopment.RabEat.ui.viewmodel.OnboardingViewModel
import com.revenuecat.purchases.PurchaseParams
import com.revenuecat.purchases.Purchases
import com.revenuecat.purchases.awaitPurchase
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Locale
import kotlin.math.atan2
import kotlin.math.roundToInt
import kotlin.math.sqrt

// Colores específicos para Resumen y Gráficos
private val ScoreRed = Color(0xFFEF5350)
private val ProgressGreen = Color(0xFF00E676)
private val TextLight = Color(0xFF636E72)
private val InfoSky = Color(0xFF2196F3)
private val LightInfoSky = Color(0xFFE3F2FD)
private val BackgroundLight = Color(0xFFF5F5F5)
// Colores Premium
private val BackgroundColor = Color(0xFFF8F9FA)
private val CardSurface = Color.White
private val PrimaryGradient = Brush.verticalGradient(listOf(Color(0xFF81C784), Color(0xFF4CAF50))) // Verde más sofisticado
private val ShadowColor = Color(0x14000000) // Sombra negra muy sutil (8% opacidad)

@Composable
fun FoodScreen(
    viewModel: OnboardingViewModel,
    onAddMealClick: (String) -> Unit,
    onProfileClick: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val scrollState = rememberScrollState()
    var showCreateRecipeDialog by remember { mutableStateOf(false) }
    var showDailySummaryDialog by remember { mutableStateOf(false) }
    var showPaywall by remember { mutableStateOf(false) }

    // Nuevo estado para el diálogo de explicación de meta
    var showGoalInfoDialog by remember { mutableStateOf(false) }

    // --- CÁLCULOS ---
    val totalCalories = viewModel.loggedFoods.sumOf { it.calories }
    val currentProtein = viewModel.loggedFoods.sumOf { it.protein }
    val currentCarbs = viewModel.loggedFoods.sumOf { it.carbs }
    val currentFat = viewModel.loggedFoods.sumOf { it.fat }
    val proteinGoal = viewModel.proteinGoal
    val carbsGoal = viewModel.carbsGoal
    val fatGoal = viewModel.fatGoal

    val dailyGoal = viewModel.dailyCalories
    val remainingCalories = (dailyGoal - totalCalories).coerceAtLeast(0)
    val progress = if (dailyGoal > 0) (totalCalories.toFloat() / dailyGoal.toFloat()).coerceIn(0f, 1f) else 0f

    // Key para forzar la recarga de la lista de favoritos
    var favoritesKey by remember { mutableStateOf(0) }
    val globalFavorites = remember(favoritesKey) {
        FoodRepository.foodDatabase.filter { it.isFavorite }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(RabGreen) // CAMBIO: Fondo principal VERDE
    ) {
        // HEADER DEGRADADO
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(500.dp) // Altura suficiente para el contenido superior
                // CAMBIO: Degradado fuerte Verde -> Naranja (Estilo Dashboard)
                .background(Brush.verticalGradient(listOf(RabGreen, RabCarrot)))
        )

        // CONTENIDO SCROLLABLE
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(scrollState),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // HEADER CONTENT (Sobre el fondo verde)
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 50.dp, start = 24.dp, end = 24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // Top Bar
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // Logo de la App
                    Image(
                        painter = painterResource(id = R.drawable.rablog),
                        contentDescription = "RabEat Logo",
                        modifier = Modifier.height(88.dp),
                        contentScale = ContentScale.Fit
                    )

                    Row(verticalAlignment = Alignment.CenterVertically) {
                        // INDICADOR DE SINCRONIZACIÓN (Oculto por ahora)
                        AnimatedVisibility(
                            visible = false,
                            enter = fadeIn(animationSpec = tween(400)),
                            exit = fadeOut(animationSpec = tween(400))
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier
                                    .background(Color.White.copy(alpha = 0.2f), CircleShape)
                                    .padding(horizontal = 10.dp, vertical = 4.dp)
                            ) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(14.dp),
                                    color = Color.White,
                                    strokeWidth = 1.5.dp
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Sincronizando...", color = Color.White, fontSize = 11.sp)
                            }
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        ProfileButton(viewModel.photoUri, viewModel.userName, onProfileClick)
                    }
                }

                // CÍRCULO DE PROGRESO (CLICKABLE PARA RESUMEN)
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .clip(CircleShape)
                        .clickable {
                            if (viewModel.isPremium) {
                                showDailySummaryDialog = true
                            } else {
                                showPaywall = true
                            }
                        }
                ) {
                    CircularCalorieIndicator(
                        progress = progress,
                        modifier = Modifier.size(190.dp)
                    )

                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        // Header "Restantes" con icono de info
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = "Restantes",
                                color = Color.White.copy(alpha = 0.8f),
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Medium
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            // Botón de Información
                            Icon(
                                imageVector = Icons.Outlined.Info,
                                contentDescription = "Información de meta",
                                tint = Color.White.copy(alpha = 0.7f),
                                modifier = Modifier
                                    .size(16.dp)
                                    .clickable { showGoalInfoDialog = true }
                            )
                        }

                        Text(
                            text = "$remainingCalories",
                            color = Color.White,
                            fontSize = 52.sp,
                            fontWeight = FontWeight.Black,
                            letterSpacing = (-1).sp
                        )
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = "Ver Resumen",
                                color = Color.White.copy(alpha = 0.6f),
                                fontSize = 11.sp
                            )
                            if (!viewModel.isPremium) {
                                Spacer(modifier = Modifier.width(4.dp))
                                Icon(Icons.Outlined.Star, null, tint = Color(0xFFFFD700), modifier = Modifier.size(12.dp))
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(6.dp))

                // MACROS
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(Color.White.copy(alpha = 0.15f), RoundedCornerShape(20.dp))
                        .padding(vertical = 12.dp),
                    horizontalArrangement = Arrangement.SpaceEvenly
                ) {
                    MacroItem(label = "Proteína", value = "${currentProtein}/${proteinGoal}g", color = Color(0xFFBBDEFB))
                    MacroItem(label = "Carbos", value = "${currentCarbs}/${carbsGoal}g", color = Color(0xFFC8E6C9))
                    MacroItem(label = "Grasas", value = "${currentFat}/${fatGoal}g", color = Color(0xFFFFE0B2))
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            // --- HOJA BLANCA (CONTENEDOR DE LA LISTA) ---
            // Este Surface crea el efecto de "hoja" blanca que sube sobre el fondo verde
            Surface(
                modifier = Modifier.fillMaxSize(),
                shape = RoundedCornerShape(topStart = 35.dp, topEnd = 35.dp),
                color = BackgroundLight // O Color.White
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 30.dp, start = 20.dp, end = 20.dp, bottom = 100.dp) // Padding inferior para el FAB
                ) {
                    // --- LISTA DE COMIDAS (Desayuno, Almuerzo, Cena, Snacks, Bebida) ---
                    val mealDefinitions = listOf(
                        Triple("Desayuno", Icons.Outlined.WbSunny, RabCarrot),
                        Triple("Almuerzo", Icons.Default.Restaurant, RabGreen),
                        Triple("Cena", Icons.Default.NightsStay, RabGreen.copy(alpha = 0.8f)),
                        Triple("Snacks", Icons.Default.Fastfood, RabCarrot.copy(alpha = 0.8f)),
                        Triple("Bebida", Icons.Default.LocalDrink, Color(0xFF03A9F4))
                    )

                    mealDefinitions.forEachIndexed { index, (name, icon, color) ->
                        val foodsInMeal = viewModel.loggedFoods.filter { it.type == name }

                        EnhancedMealCardWithItems(
                            title = name,
                            foods = foodsInMeal,
                            icon = icon,
                            mainColor = color,
                            onAddClick = { onAddMealClick(name) },
                            onToggleFavorite = { food ->
                                viewModel.toggleFavorite(food)
                                FoodRepository.toggleFavorite(food)
                                favoritesKey++ // Fuerza recarga
                            },
                            onDeleteFood = { food -> viewModel.removeFood(food) }
                        )

                        if (index < mealDefinitions.size - 1) {
                            Spacer(modifier = Modifier.height(16.dp))
                        }
                    }

                    Spacer(modifier = Modifier.height(30.dp))

                    // --- SECCIÓN FAVORITOS Y CREACIÓN ---
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Mis Recetas & Favoritos",
                            fontSize = 20.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = Color(0xFF2D3142)
                        )

                        // Contador discreto
                        if (globalFavorites.isNotEmpty()) {
                            Text(
                                text = "${globalFavorites.size} guardadas",
                                fontSize = 12.sp,
                                color = Color.Gray
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(16.dp),
                        contentPadding = PaddingValues(end = 20.dp)
                    ) {
                        // 1. TARJETA "CREAR NUEVA"
                        item {
                            CreateRecipeShortcutCard(onClick = {
                                if (viewModel.isPremium) {
                                    showCreateRecipeDialog = true
                                } else {
                                    showPaywall = true
                                }
                            })
                        }

                        // 2. LISTA DE FAVORITOS (GLOBAL)
                        if (globalFavorites.isEmpty()) {
                            item {
                                Box(
                                    modifier = Modifier
                                        .height(140.dp)
                                        .padding(start = 10.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = "Tus favoritos aparecerán aquí",
                                        fontSize = 14.sp,
                                        color = Color.Gray.copy(alpha = 0.6f)
                                    )
                                }
                            }
                        } else {
                            items(globalFavorites) { favFood ->
                                FavoriteRecipeCard(
                                    food = favFood,
                                    onAddClick = { viewModel.addFavoriteToLog(favFood) },
                                    onToggleFavorite = {
                                        FoodRepository.toggleFavorite(favFood)
                                        favoritesKey++
                                    }
                                )
                            }
                        }
                    }
                }
            }
        }

        // --- FAB (BOTÓN FLOTANTE) ---
        FloatingActionButton(
            onClick = {
                if (viewModel.isPremium) {
                    showCreateRecipeDialog = true
                } else {
                    showPaywall = true
                }
            },
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(24.dp),
            containerColor = RabGreen,
            contentColor = Color.White,
            elevation = FloatingActionButtonDefaults.elevation(8.dp)
        ) {
            Icon(Icons.Default.Add, "Crear Receta")
        }
    }

    // --- DIÁLOGOS ---

    if (showGoalInfoDialog) {
        CalorieGoalInfoDialog(onDismiss = { showGoalInfoDialog = false })
    }

    if (showCreateRecipeDialog) {
        CreateRecipeDialog(
            onDismiss = { showCreateRecipeDialog = false },
            onSave = { name, protein, carbs, fat, cals, isFavorite, type, servingDesc ->
                viewModel.saveCustomRecipe(context, name, protein, carbs, fat, cals, isFavorite, type, servingDesc)
                showCreateRecipeDialog = false
            }
        )
    }

    if (showDailySummaryDialog) {
        DailyMealsBentoDialog(
            viewModel = viewModel,
            onDismiss = { showDailySummaryDialog = false }
        )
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
                                android.widget.Toast.makeText(context, "¡Bienvenido a Premium! 🌟", android.widget.Toast.LENGTH_LONG).show()
                            }
                        } catch (e: Exception) {
                            e.printStackTrace()
                            android.widget.Toast.makeText(context, "Error: ${e.localizedMessage}", android.widget.Toast.LENGTH_LONG).show()
                        }
                    }
                }
            },
            onRestore = {
                viewModel.checkSubscriptionStatus()
                android.widget.Toast.makeText(context, "Restaurando compras...", android.widget.Toast.LENGTH_SHORT).show()
            }
        )
    }
}

// --- NUEVO COMPONENT: Diálogo explicativo de Meta de Calorías ---
@Composable
fun CalorieGoalInfoDialog(onDismiss: () -> Unit) {
    Dialog(onDismissRequest = onDismiss) {
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            shape = RoundedCornerShape(28.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            elevation = CardDefaults.cardElevation(defaultElevation = 8.dp)
        ) {
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // Cabecera visual
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(Brush.linearGradient(listOf(Color(0xFFFFCCBC), Color(0xFFFFAB91).copy(alpha = 0.3f))))
                        .padding(vertical = 24.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Box(
                        modifier = Modifier
                            .size(70.dp)
                            .background(Color.White, CircleShape)
                            .padding(12.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Calculate,
                            contentDescription = null,
                            tint = RabCarrot,
                            modifier = Modifier.fillMaxSize()
                        )
                    }
                }

                Column(
                    modifier = Modifier.padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = "¿Cómo se calcula tu meta?",
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF333333),
                        textAlign = TextAlign.Center
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    Text(
                        text = "rab utiliza una fórmula científica para determinar tus necesidades energéticas:",
                        fontSize = 14.sp,
                        color = Color(0xFF666666),
                        textAlign = TextAlign.Center,
                        lineHeight = 20.sp
                    )

                    Spacer(modifier = Modifier.height(24.dp))

                    // Puntos explicativos
                    Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .size(40.dp)
                                    .background(RabGreen.copy(alpha = 0.1f), RoundedCornerShape(12.dp)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(Icons.Outlined.MonitorWeight, contentDescription = null, tint = RabGreen)
                            }
                            Spacer(modifier = Modifier.width(16.dp))
                            Column {
                                Text("Metabolismo Basal (TMB)", fontWeight = FontWeight.Bold, fontSize = 14.sp, color = TextDark)
                                Text("Calorías que quemas en reposo según tu edad, peso y altura.", fontSize = 12.sp, color = TextGray)
                            }
                        }

                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .size(40.dp)
                                    .background(RabCarrot.copy(alpha = 0.1f), RoundedCornerShape(12.dp)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(Icons.Outlined.DirectionsRun, contentDescription = null, tint = RabCarrot)
                            }
                            Spacer(modifier = Modifier.width(16.dp))
                            Column {
                                Text("Nivel de Actividad", fontWeight = FontWeight.Bold, fontSize = 14.sp, color = TextDark)
                                Text("Factor multiplicador basado en cuánto te mueves diariamente.", fontSize = 12.sp, color = TextGray)
                            }
                        }

                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .size(40.dp)
                                    .background(Color(0xFF4CAF50).copy(alpha = 0.1f), RoundedCornerShape(12.dp)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(Icons.Filled.LocalFireDepartment, contentDescription = null, tint = Color(0xFF4CAF50))
                            }
                            Spacer(modifier = Modifier.width(16.dp))
                            Column {
                                Text("Ajuste por Objetivo", fontWeight = FontWeight.Bold, fontSize = 14.sp, color = TextDark)
                                Text("Déficit para perder peso o superávit para ganar masa muscular.", fontSize = 12.sp, color = TextGray)
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(24.dp))

                    Button(
                        onClick = onDismiss,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp)
                            .shadow(8.dp, RoundedCornerShape(25.dp), spotColor = RabCarrot.copy(alpha = 0.4f)),
                        colors = ButtonDefaults.buttonColors(containerColor = Color.Transparent),
                        contentPadding = PaddingValues(),
                        shape = RoundedCornerShape(25.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(Brush.horizontalGradient(listOf(RabCarrot, RabGreen))),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "Entendido",
                                color = Color.White,
                                fontWeight = FontWeight.Bold,
                                fontSize = 16.sp
                            )
                        }
                    }
                }
            }
        }
    }
}

// =================================================================================
// ==================== NUEVO CÓDIGO MEJORADO PARA EL RESUMEN ======================
// =================================================================================
@Composable
fun DailyMealsBentoDialog(viewModel: OnboardingViewModel, onDismiss: () -> Unit) {
    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(
            usePlatformDefaultWidth = false,
            decorFitsSystemWindows = true
        )
    ) {
        Card(
            modifier = Modifier
                .fillMaxWidth(0.94f) // Un poco más ancho para aprovechar el espacio
                .fillMaxHeight(0.88f)
                .border(
                    width = 1.dp,
                    color = Color.White.copy(alpha = 0.5f), // Borde sutil premium
                    shape = RoundedCornerShape(32.dp)
                ),
            shape = RoundedCornerShape(32.dp),
            colors = CardDefaults.cardColors(
                containerColor = Color(0xFFFDFDFD) // Blanco roto más elegante
            ),
            elevation = CardDefaults.cardElevation(defaultElevation = 24.dp)
        ) {
            Column(
                modifier = Modifier.fillMaxSize()
            ) {
                // 1. Header con fondo sutilmente diferenciado
                Surface(
                    color = Color.White,
                    modifier = Modifier.fillMaxWidth(),
                    shadowElevation = 2.dp // Separa visualmente el header del contenido
                ) {
                    NewReportHeader(onDismiss = onDismiss)
                }

                Column(
                    modifier = Modifier
                        .weight(1f)
                        .padding(horizontal = 24.dp)
                ) {
                    Spacer(modifier = Modifier.height(24.dp))

                    // 2. Tabs: ModernSegmentedControl
                    var selectedTab by remember { mutableIntStateOf(0) }

                    ModernSegmentedControl(
                        items = listOf("Resumen Diario", "Detalle Comidas"),
                        selectedIndex = selectedTab,
                        onIndexChanged = { selectedTab = it }
                    )

                    Spacer(modifier = Modifier.height(28.dp))

                    // 3. Contenido con Animación de Desplazamiento Lateral
                    AnimatedContent(
                        targetState = selectedTab,
                        label = "tab-transition",
                        transitionSpec = {
                            if (targetState > initialState) {
                                (slideInHorizontally { it } + fadeIn()).togetherWith(slideOutHorizontally { -it } + fadeOut())
                            } else {
                                (slideInHorizontally { -it } + fadeIn()).togetherWith(slideOutHorizontally { it } + fadeOut())
                            }.using(SizeTransform(clip = false))
                        }
                    ) { tabIndex ->
                        Box(modifier = Modifier.fillMaxSize()) {
                            when (tabIndex) {
                                0 -> DashboardBentoView(viewModel)
                                1 -> MealDetailTimeline(viewModel)
                            }
                        }
                    }
                }

                // 4. Espaciado final o Botón de Acción si fuera necesario
                Spacer(modifier = Modifier.height(24.dp))
            }
        }
    }
}
@Composable
fun NewReportHeader(onDismiss: () -> Unit) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(130.dp)
    ) {
        // Fondo con curva suave
        Canvas(modifier = Modifier.fillMaxSize()) {
            val path = androidx.compose.ui.graphics.Path().apply {
                moveTo(0f, 0f)
                lineTo(size.width, 0f)
                lineTo(size.width, size.height * 0.8f)
                quadraticBezierTo(
                    size.width / 2, size.height * 1.1f,
                    0f, size.height * 0.8f
                )
                close()
            }
            drawPath(
                path = path,
                brush = Brush.verticalGradient(
                    colors = listOf(RabGreen, RabCarrot.copy(alpha = 0.9f))
                )
            )
        }

        // Mascotita asomándose
        Image(
            painter = painterResource(id = R.drawable.asistente),
            contentDescription = "RabEat Mascot",
            modifier = Modifier
                .align(Alignment.BottomStart)
                .padding(start = 30.dp, bottom = 0.dp) // Ajustado para que se asome
                .size(100.dp)
        )

        // Título y Fecha
        Column(
            modifier = Modifier
                .align(Alignment.Center)
                .padding(bottom = 20.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                "Tu Progreso",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.ExtraBold,
                color = Color.White
            )
            Text(
                text = "Hoy, ${LocalDate.now().format(DateTimeFormatter.ofPattern("dd MMM", Locale("es", "ES")))}",
                style = MaterialTheme.typography.bodyMedium,
                color = Color.White.copy(alpha = 0.8f)
            )
        }

        // Botón cerrar flotante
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
fun ModernSegmentedControl(
    items: List<String>,
    selectedIndex: Int,
    onIndexChanged: (Int) -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(48.dp)
            .background(Color.White, CircleShape)
            .border(1.dp, Color(0xFFEEEEEE), CircleShape)
            .padding(4.dp)
    ) {
        Row(modifier = Modifier.fillMaxSize()) {
            items.forEachIndexed { index, text ->
                val isSelected = selectedIndex == index
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                        .clip(CircleShape)
                        .background(if (isSelected) RabGreen.copy(alpha = 0.15f) else Color.Transparent)
                        .clickable { onIndexChanged(index) },
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = text,
                        color = if (isSelected) RabGreen else Color.Gray,
                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                        fontSize = 14.sp
                    )
                }
            }
        }
    }
}

@Composable
fun DashboardBentoView(viewModel: OnboardingViewModel) {
    val total = viewModel.loggedFoods.sumOf { it.calories }
    val goal = viewModel.dailyCalories
    val scrollState = rememberScrollState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(scrollState),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // TARJETA PRINCIPAL: CALORÍAS (Estilo Dashboard)
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .height(220.dp),
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            elevation = CardDefaults.cardElevation(2.dp)
        ) {
            Box(contentAlignment = Alignment.Center, modifier = Modifier.fillMaxSize()) {
                // Gráfico circular avanzado
                AdvancedCircularGauge(current = total, max = goal)

                // Texto Central
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("Consumidas", fontSize = 12.sp, color = TextGray)
                    Text(
                        "$total",
                        fontSize = 42.sp,
                        fontWeight = FontWeight.Black,
                        color = TextDark,
                        letterSpacing = (-1).sp
                    )
                    Text(
                        "/ $goal kcal",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Medium,
                        color = RabGreen
                    )
                }
            }
        }

        // GRID DE MACROS (Estilo Tarjetas Bento)
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Proteína
            BentoMacroCard(
                modifier = Modifier.weight(1f),
                title = "Proteína",
                value = viewModel.loggedFoods.sumOf { it.protein },
                goal = viewModel.proteinGoal,
                color = Color(0xFF42A5F5), // Azul
                icon = Icons.Filled.RestaurantMenu
            )

            // Carbos
            BentoMacroCard(
                modifier = Modifier.weight(1f),
                title = "Carbos",
                value = viewModel.loggedFoods.sumOf { it.carbs },
                goal = viewModel.carbsGoal,
                color = RabCarrot, // Naranja
                icon = Icons.Filled.Fastfood
            )
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Grasas
            BentoMacroCard(
                modifier = Modifier.weight(1f),
                title = "Grasas",
                value = viewModel.loggedFoods.sumOf { it.fat },
                goal = viewModel.fatGoal,
                color = Color(0xFFFFCA28), // Amarillo
                icon = Icons.Filled.LocalFireDepartment
            )

            // Mensaje de estado (Mini tarjeta)
            Card(
                modifier = Modifier
                    .weight(1f)
                    .height(140.dp),
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(containerColor = RabGreen.copy(alpha = 0.1f)),
                elevation = CardDefaults.cardElevation(0.dp)
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(16.dp),
                    contentAlignment = Alignment.Center
                ) {
                    val margin = 50 // Margen de tolerancia para el objetivo

                    // Lógica de mensaje dinámico según el progreso
                    val msg = when {
                        total < (goal - margin) -> {
                            "¡Vas por buen camino, sigue así! 💪"
                        }
                        total in (goal - margin)..(goal + margin) -> {
                            "¡Objetivo cumplido! 🎉"
                        }
                        else -> {
                            "Hoy disfrutaste un poco de más, ¡mañana volvemos con todo! ✨"
                        }
                    }

                    // Color dinámico: Verde si está en meta o bajo ella, Naranja si se pasa
                    val textColor = if (total > (goal + margin)) RabCarrot else RabGreen

                    Text(
                        text = msg,
                        textAlign = TextAlign.Center,
                        fontWeight = FontWeight.Bold,
                        color = textColor,
                        fontSize = 16.sp,
                        lineHeight = 22.sp
                    )
                }
            }
        }
    }
}

@Composable
fun AdvancedCircularGauge(current: Int, max: Int) {
    val progress = if (max > 0) (current.toFloat() / max.toFloat()).coerceIn(0f, 1f) else 0f
    val animatedProgress by animateFloatAsState(
        targetValue = progress,
        animationSpec = tween(1000, 100), label = ""
    )

    Canvas(modifier = Modifier.size(180.dp)) {
        val strokeWidth = 18.dp.toPx()
        val diameter = size.minDimension
        val radius = diameter / 2

        // Fondo (Círculo incompleto gris)
        drawArc(
            color = Color(0xFFF0F0F0),
            startAngle = 140f,
            sweepAngle = 260f,
            useCenter = false,
            style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
        )

        // Progreso (Gradiente)
        drawArc(
            brush = Brush.sweepGradient(
                colors = listOf(RabGreen, RabCarrot, RabGreen),
                center = center
            ),
            startAngle = 140f,
            sweepAngle = 260f * animatedProgress,
            useCenter = false,
            style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
        )
    }
}

@Composable
fun BentoMacroCard(
    modifier: Modifier = Modifier,
    title: String,
    value: Int,
    goal: Int,
    color: Color,
    icon: ImageVector
) {
    val progress = if (goal > 0) (value.toFloat() / goal).coerceIn(0f, 1f) else 0f
    val animatedProgress by animateFloatAsState(targetValue = progress, animationSpec = tween(800), label = "")

    Card(
        modifier = modifier.height(140.dp),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(2.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            // Icono y Título
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(32.dp)
                        .background(color.copy(alpha = 0.1f), CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(icon, null, tint = color, modifier = Modifier.size(16.dp))
                }
                Spacer(modifier = Modifier.width(8.dp))
                Text(title, fontWeight = FontWeight.Bold, fontSize = 14.sp, color = TextLight)
            }

            // Valor
            Column {
                Text(
                    text = "$value g",
                    fontSize = 24.sp,
                    fontWeight = FontWeight.Black,
                    color = TextDark
                )
                Text(
                    text = "meta: $goal g",
                    fontSize = 11.sp,
                    color = TextGray
                )
            }

            // Barra de progreso mini
            LinearProgressIndicator(
                progress = { animatedProgress },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(6.dp)
                    .clip(RoundedCornerShape(3.dp)),
                color = color,
                trackColor = color.copy(alpha = 0.2f),
            )
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun MealDetailTimeline(viewModel: OnboardingViewModel) {
    val mealTypes = listOf("Desayuno", "Almuerzo", "Cena", "Snacks", "Bebida")
    val allFoods = viewModel.loggedFoods

    if (allFoods.isEmpty()) {
        Box(contentAlignment = Alignment.Center, modifier = Modifier.fillMaxSize()) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Icon(Icons.Default.RestaurantMenu, null, tint = Color.LightGray, modifier = Modifier.size(48.dp))
                Spacer(modifier = Modifier.height(16.dp))
                Text("Aún no has comido nada hoy", color = Color.Gray)
            }
        }
    } else {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(bottom = 20.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            mealTypes.forEach { mealType ->
                val foodsInMeal = allFoods.filter { it.type == mealType }
                if (foodsInMeal.isNotEmpty()) {
                    stickyHeader {
                        // Header limpio sin fondo
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(Color(0xFFFAFAFA)) // Mismo color del fondo del card
                                .padding(vertical = 8.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(8.dp)
                                    .background(RabGreen, CircleShape)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(mealType, fontWeight = FontWeight.Bold, color = TextDark, fontSize = 16.sp)
                        }
                    }

                    items(foodsInMeal) { food ->
                        TimelineFoodItem(food)
                    }
                }
            }
        }
    }
}

@Composable
fun TimelineFoodItem(food: FoodItem) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(start = 16.dp), // Indentación para efecto timeline
        verticalAlignment = Alignment.CenterVertically
    ) {
        // Línea vertical visual
        Box(
            modifier = Modifier
                .width(2.dp)
                .height(40.dp)
                .background(Color.LightGray.copy(alpha = 0.5f))
        )
        Spacer(modifier = Modifier.width(16.dp))

        // Tarjeta de comida
        Card(
            modifier = Modifier.weight(1f),
            shape = RoundedCornerShape(12.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            elevation = CardDefaults.cardElevation(1.dp)
        ) {
            Row(
                modifier = Modifier.padding(12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = food.name,
                    fontWeight = FontWeight.Medium,
                    color = TextDark,
                    fontSize = 14.sp,
                    modifier = Modifier.weight(1f)
                )
                Text(
                    text = "${food.calories} kcal",
                    fontWeight = FontWeight.Bold,
                    color = RabCarrot,
                    fontSize = 13.sp
                )
            }
        }
    }
}

// =================================================================================
// ========================= FIN DEL CÓDIGO MEJORADO ===============================
// =================================================================================


@Composable
fun ProfileButton(photoUri: Any?, userName: String, onClick: () -> Unit) {
    val initials = if (userName.isNotBlank()) userName.split(" ").mapNotNull { it.firstOrNull()?.uppercase() }.take(2).joinToString("") else ""

    Box(
        modifier = Modifier
            .size(42.dp)
            .clip(CircleShape)
            .background(Color.White.copy(alpha = 0.3f))
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        if (photoUri != null) {
            AsyncImage(
                model = photoUri,
                contentDescription = "Foto de Perfil",
                modifier = Modifier.fillMaxSize(),
                contentScale = ContentScale.Crop
            )
        } else {
            Text(text = initials, color = RabGreen, fontWeight = FontWeight.Bold, fontSize = 16.sp)
        }
    }
}

@Composable
fun CircularCalorieIndicator(
    progress: Float,
    modifier: Modifier = Modifier
) {
    val animatedProgress = animateFloatAsState(
        targetValue = progress,
        animationSpec = tween(durationMillis = 1200, delayMillis = 200),
        label = ""
    ).value

    Box(modifier = modifier, contentAlignment = Alignment.Center) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val strokeWidth = 40f

            // Fondo del círculo (gris claro)
            drawArc(
                color = Color.White.copy(alpha = 0.2f),
                startAngle = -90f,
                sweepAngle = 360f,
                useCenter = false,
                style = Stroke(width = strokeWidth)
            )

            // Progreso del círculo (degradado)
            drawArc(
                brush = Brush.sweepGradient(
                    listOf(
                        Color.White,
                        Color.White.copy(alpha = 0.7f),
                        Color.White
                    )
                ),
                startAngle = -90f,
                sweepAngle = 360 * animatedProgress,
                useCenter = false,
                style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
            )
        }
    }
}


@Composable
fun MacroItem(
    label: String,
    value: String,
    color: Color
) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(label, color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
        Spacer(modifier = Modifier.height(4.dp))
        Text(value, color = Color.White.copy(alpha = 0.8f), fontSize = 13.sp)
    }
}


@Composable
fun EnhancedMealCardWithItems(
    title: String,
    foods: List<FoodItem>,
    icon: ImageVector,
    mainColor: Color,
    onAddClick: () -> Unit,
    onToggleFavorite: (FoodItem) -> Unit,
    onDeleteFood: (FoodItem) -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(icon, contentDescription = title, tint = mainColor, modifier = Modifier.size(28.dp))
                Spacer(modifier = Modifier.width(12.dp))
                Text(title, fontSize = 20.sp, fontWeight = FontWeight.Bold, color = TextDark)
                Spacer(modifier = Modifier.weight(1f))
                IconButton(
                    onClick = onAddClick,
                    modifier = Modifier
                        .size(32.dp)
                        .background(mainColor.copy(alpha = 0.1f), CircleShape)
                ) {
                    Icon(Icons.Default.Add, "Añadir", tint = mainColor)
                }
            }

            if (foods.isNotEmpty()) {
                Spacer(modifier = Modifier.height(12.dp))
                foods.forEach { food ->
                    FoodLogItem(food, onToggleFavorite, onDeleteFood)
                }
            } else {
                EmptyMealPlaceholder(onClick = onAddClick)
            }
        }
    }
}

@Composable
fun FoodLogItem(
    food: FoodItem,
    onToggleFavorite: (FoodItem) -> Unit,
    onDelete: (FoodItem) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(food.name, fontWeight = FontWeight.Medium, fontSize = 15.sp, color = TextDark)
            Text("${food.calories} kcal - ${food.serving_desc}", fontSize = 12.sp, color = Color.Gray)
        }
        IconButton(onClick = { onToggleFavorite(food) }) {
            Icon(
                imageVector = if (food.isFavorite) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
                contentDescription = "Favorito",
                tint = if (food.isFavorite) RabGreen else Color.Gray.copy(alpha = 0.5f)
            )
        }
        IconButton(onClick = { onDelete(food) }) {
            Icon(Icons.Default.Delete, "Eliminar", tint = Color.LightGray)
        }
    }
}

@Composable
fun CreateRecipeShortcutCard(onClick: () -> Unit) {
    Card(
        modifier = Modifier
            .size(width = 150.dp, height = 140.dp)
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(2.dp, RabGreen.copy(alpha = 0.5f)),
        colors = CardDefaults.cardColors(containerColor = Color.Transparent)
    ) {
        Column(
            modifier = Modifier.fillMaxSize(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Icon(Icons.Default.Add, "Crear", tint = RabGreen, modifier = Modifier.size(32.dp))
            Spacer(modifier = Modifier.height(8.dp))
            Text("Crear Receta", color = RabGreen, fontWeight = FontWeight.Bold, fontSize = 14.sp)
        }
    }
}


@Composable
fun FavoriteRecipeCard(
    food: FoodItem,
    onAddClick: () -> Unit,
    onToggleFavorite: () -> Unit
) {
    Card(
        modifier = Modifier.size(width = 150.dp, height = 140.dp),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(2.dp)
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(12.dp),
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                Column {
                    Text(food.name, fontWeight = FontWeight.Bold, fontSize = 14.sp, maxLines = 2)
                    Text("${food.calories} kcal", color = Color.Gray, fontSize = 11.sp)
                }

                // Botón de añadir
                Box(
                    modifier = Modifier
                        .size(32.dp)
                        .clip(CircleShape)
                        .background(RabCarrot.copy(alpha = 0.2f))
                        .clickable(onClick = onAddClick),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Default.Add, "Añadir", tint = RabCarrot)
                }
            }

            // Botón de favorito (esquina superior derecha)
            IconButton(
                onClick = onToggleFavorite,
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(4.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.Favorite,
                    contentDescription = "Quitar de favoritos",
                    tint = RabGreen
                )
            }
        }
    }
}


// --- DIÁLOGOS ---

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CreateRecipeDialog(
    onDismiss: () -> Unit,
    onSave: (String, Int, Int, Int, Int, Boolean, String, String) -> Unit
) {
    var name by remember { mutableStateOf("") }
    var calories by remember { mutableStateOf("") }
    var protein by remember { mutableStateOf("") }
    var carbs by remember { mutableStateOf("") }
    var fat by remember { mutableStateOf("") }
    var servingDesc by remember { mutableStateOf("1 porción") }
    var isFavorite by remember { mutableStateOf(true) }
    var mealType by remember { mutableStateOf("Snack") }
    val mealTypes = listOf("Desayuno", "Almuerzo", "Cena", "Snack", "Bebida", "Personalizado")

    Dialog(onDismissRequest = onDismiss) {
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
        ) {
            Column(
                modifier = Modifier
                    .verticalScroll(rememberScrollState())
                    .padding(24.dp)
            ) {
                Text("Crear Nueva Receta", fontSize = 22.sp, fontWeight = FontWeight.Bold)
                Spacer(modifier = Modifier.height(20.dp))

                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Nombre de la receta") },
                    singleLine = true
                )
                Spacer(modifier = Modifier.height(12.dp))
                OutlinedTextField(
                    value = calories,
                    onValueChange = { calories = it.filter { c -> c.isDigit() } },
                    label = { Text("Calorías (kcal)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
                )
                Spacer(modifier = Modifier.height(12.dp))

                // Macros
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = protein,
                        onValueChange = { protein = it.filter { c -> c.isDigit() } },
                        label = { Text("Proteína (g)") },
                        modifier = Modifier.weight(1f),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
                    )
                    OutlinedTextField(
                        value = carbs,
                        onValueChange = { carbs = it.filter { c -> c.isDigit() } },
                        label = { Text("Carbos (g)") },
                        modifier = Modifier.weight(1f),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
                    )
                    OutlinedTextField(
                        value = fat,
                        onValueChange = { fat = it.filter { c -> c.isDigit() } },
                        label = { Text("Grasas (g)") },
                        modifier = Modifier.weight(1f),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
                    )
                }
                Spacer(modifier = Modifier.height(12.dp))
                OutlinedTextField(
                    value = servingDesc,
                    onValueChange = { servingDesc = it },
                    label = { Text("Descripción (ej: 1 taza)") },
                )
                Spacer(modifier = Modifier.height(16.dp))

                // Tipo de comida (Dropdown)
                var expanded by remember { mutableStateOf(false) }
                ExposedDropdownMenuBox(expanded = expanded, onExpandedChange = { expanded = !expanded }) {
                    OutlinedTextField(
                        value = mealType,
                        onValueChange = {},
                        readOnly = true,
                        label = { Text("Tipo de Comida") },
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded) },
                        modifier = Modifier.menuAnchor()
                    )
                    ExposedDropdownMenu(
                        expanded = expanded,
                        onDismissRequest = { expanded = false }
                    ) {
                        mealTypes.forEach { type ->
                            DropdownMenuItem(
                                text = { Text(type) },
                                onClick = {
                                    mealType = type
                                    expanded = false
                                }
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Checkbox de Favorito
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Checkbox(checked = isFavorite, onCheckedChange = { isFavorite = it })
                    Text("Guardar como favorito", modifier = Modifier.clickable { isFavorite = !isFavorite })
                }

                Spacer(modifier = Modifier.height(24.dp))

                // Botones
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                    TextButton(onClick = onDismiss) { Text("Cancelar") }
                    Spacer(Modifier.width(8.dp))
                    Button(
                        onClick = {
                            onSave(
                                name,
                                protein.toIntOrNull() ?: 0,
                                carbs.toIntOrNull() ?: 0,
                                fat.toIntOrNull() ?: 0,
                                calories.toIntOrNull() ?: 0,
                                isFavorite,
                                mealType,
                                servingDesc
                            )
                        },
                        enabled = name.isNotBlank() && calories.isNotBlank()
                    ) { Text("Guardar") }
                }
            }
        }
    }
}


// --- COMPONENTES GRÁFICOS MOVIDOS DESDE PROFILESCREEN ---

@Composable
fun CalorieBarChartCard(viewModel: OnboardingViewModel) {
    val history = viewModel.getHistoryStats()
    val weeklyData = (0..6).map { i ->
        val date = LocalDate.now().minusDays(i.toLong())
        val dayLabel = date.format(DateTimeFormatter.ofPattern("E", Locale("es", "ES"))).uppercase()
        val stats = history[date.toString()]
        val calories = stats?.caloriesIn ?: 0
        val goal = stats?.caloriesGoal ?: viewModel.dailyCalories
        Triple(dayLabel, calories, goal)
    }.reversed()

    Card(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(2.dp)
    ) {
        Column(modifier = Modifier.padding(24.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Rounded.BarChart, null, tint = RabGreen)
                Spacer(modifier = Modifier.width(8.dp))
                Text("Resumen Calórico Semanal", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = TextDark)
            }
            Spacer(modifier = Modifier.height(24.dp))

            Row(
                modifier = Modifier.fillMaxWidth().height(150.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Bottom
            ) {
                weeklyData.forEach { (day, calories, goal) ->
                    Column(
                        modifier = Modifier.weight(1f),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Bottom
                    ) {
                        val barHeight = if (goal > 0) (calories.toFloat() / goal).coerceIn(0f, 1.2f) else 0f
                        val isOverGoal = calories > goal
                        Box(
                            modifier = Modifier.width(20.dp).fillMaxHeight(barHeight)
                                .background(if (isOverGoal) ScoreRed else ProgressGreen, RoundedCornerShape(topStart = 6.dp, topEnd = 6.dp))
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(text = day, fontSize = 11.sp, fontWeight = FontWeight.Bold, color = TextGray)
                    }
                }
            }
            Spacer(modifier = Modifier.height(20.dp))
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.Center) {
                LegendItem(color = ProgressGreen, label = "En Meta")
                Spacer(modifier = Modifier.width(24.dp))
                LegendItem(color = ScoreRed, label = "Excedido")
            }
        }
    }
}

@Composable
private fun LegendItem(color: Color, label: String) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(modifier = Modifier.size(10.dp).background(color, CircleShape))
        Spacer(modifier = Modifier.width(6.dp))
        Text(text = label, fontSize = 12.sp, color = TextGray)
    }
}

@Composable
fun EnergyBalanceCard(caloriesIn: Int, caloriesOut: Int) {
    val net = caloriesIn - caloriesOut

    Card(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(4.dp)
    ) {
        Column(modifier = Modifier.padding(24.dp)) {
            Text("Balance Energético", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = TextDark)
            Spacer(modifier = Modifier.height(20.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Ingesta
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("Ingesta", fontSize = 12.sp, color = TextLight)
                    Text("$caloriesIn", fontSize = 20.sp, fontWeight = FontWeight.Bold, color = TextDark)
                    Text("kcal", fontSize = 10.sp, color = TextLight)
                }

                Text("-", fontSize = 24.sp, fontWeight = FontWeight.Bold, color = TextLight)

                // Quema
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("Quema", fontSize = 12.sp, color = TextLight)
                    Text("$caloriesOut", fontSize = 20.sp, fontWeight = FontWeight.Bold, color = RabCarrot)
                    Text("kcal", fontSize = 10.sp, color = TextLight)
                }

                Text("=", fontSize = 24.sp, fontWeight = FontWeight.Bold, color = TextLight)

                // Neto
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("Neto", fontSize = 12.sp, color = TextLight)
                    Text("$net", fontSize = 24.sp, fontWeight = FontWeight.Black, color = if(net > 0) RabGreen else ProgressGreen)
                    Text("kcal", fontSize = 10.sp, color = TextLight)
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            // Barra visual simple
            val total = (caloriesIn + caloriesOut).coerceAtLeast(1).toFloat()
            Row(modifier = Modifier.fillMaxWidth().height(8.dp).clip(RoundedCornerShape(4.dp)).background(Color(0xFFF5F5F5))) {
                Box(modifier = Modifier.weight((caloriesIn / total).coerceAtLeast(0.01f)).fillMaxHeight().background(RabGreen))
                Box(modifier = Modifier.width(2.dp).fillMaxHeight().background(Color.White))
                Box(modifier = Modifier.weight((caloriesOut / total).coerceAtLeast(0.01f)).fillMaxHeight().background(RabCarrot))
            }
            Row(modifier = Modifier.fillMaxWidth().padding(top = 4.dp), horizontalArrangement = Arrangement.SpaceBetween) {
                Text("Comida", fontSize = 10.sp, color = RabGreen, fontWeight = FontWeight.Bold)
                Text("Actividad", fontSize = 10.sp, color = RabCarrot, fontWeight = FontWeight.Bold)
            }
        }
    }
}

@Composable
fun WeightChartCard(history: List<Pair<String, Double>>) {
    val textMeasurer = rememberTextMeasurer()
    var selectedPointIndex by remember { mutableStateOf<Int?>(null) }

    Card(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(2.dp)
    ) {
        Column(modifier = Modifier.padding(24.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Rounded.ShowChart, null, tint = RabGreen)
                Spacer(modifier = Modifier.width(8.dp))
                Text("Evolución del Peso", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = TextDark)
            }
            Spacer(modifier = Modifier.height(20.dp))

            if (history.size < 2) {
                Box(modifier = Modifier.fillMaxWidth().height(150.dp), contentAlignment = Alignment.Center) {
                    Text("Registra tu peso por al menos 2 días.", color = TextGray, textAlign = TextAlign.Center)
                }
            } else {
                val maxWeight = history.maxOf { it.second }
                val minWeight = history.minOf { it.second }
                val weightRange = (maxWeight - minWeight).coerceAtLeast(1.0)

                Canvas(
                    modifier = Modifier.fillMaxWidth().height(150.dp).pointerInput(Unit) {
                        detectTapGestures { offset ->
                            val chartWidth = size.width
                            val pointSpacing = chartWidth / (history.size - 1)
                            val index = (offset.x / pointSpacing).roundToInt().coerceIn(0, history.size - 1)
                            selectedPointIndex = if (selectedPointIndex == index) null else index
                        }
                    }
                ) {
                    val padding = 16.dp.toPx()
                    val chartHeight = size.height - (padding * 2)
                    val pointSpacing = size.width / (history.size - 1)

                    // Línea y Relleno
                    val path = androidx.compose.ui.graphics.Path()
                    val fillPath = androidx.compose.ui.graphics.Path()

                    history.forEachIndexed { index, (_, weight) ->
                        val x = pointSpacing * index
                        val y = padding + chartHeight - (((weight - minWeight) / weightRange) * chartHeight).toFloat()
                        if (index == 0) {
                            path.moveTo(x, y)
                            fillPath.moveTo(x, y)
                        } else {
                            path.lineTo(x, y)
                            fillPath.lineTo(x, y)
                        }
                    }

                    // Cerrar fillPath
                    fillPath.lineTo(size.width, size.height)
                    fillPath.lineTo(0f, size.height)
                    fillPath.close()

                    // Dibujar Relleno
                    drawPath(path = fillPath, brush = Brush.verticalGradient(colors = listOf(RabGreen.copy(alpha = 0.25f), Color.Transparent), startY = padding, endY = size.height))

                    // Dibujar Línea
                    drawPath(path, Brush.horizontalGradient(listOf(RabGreen, RabCarrot)), style = Stroke(width = 3.dp.toPx(), cap = StrokeCap.Round))

                    // Puntos
                    history.forEachIndexed { index, (day, weight) ->
                        val x = pointSpacing * index
                        val y = padding + chartHeight - (((weight - minWeight) / weightRange) * chartHeight).toFloat()
                        if (index == selectedPointIndex) {
                            drawCircle(RabGreen, 7.dp.toPx(), Offset(x, y))
                            drawCircle(Color.White, 4.dp.toPx(), Offset(x, y))
                            val label = "${weight}kg"
                            val textLayout = textMeasurer.measure(label, androidx.compose.ui.text.TextStyle(Color.White, 12.sp, FontWeight.Bold))
                            drawRoundRect(TextDark, topLeft = Offset(x - textLayout.size.width / 2 - 8.dp.toPx(), y - 45.dp.toPx()), size = Size(textLayout.size.width + 16.dp.toPx(), textLayout.size.height + 8.dp.toPx()), cornerRadius = CornerRadius(8.dp.toPx()))
                            drawText(textLayout, topLeft = Offset(x - textLayout.size.width / 2, y - 45.dp.toPx() + 4.dp.toPx()))
                        } else {
                            drawCircle(RabCarrot, 5.dp.toPx(), Offset(x, y))
                            drawCircle(Color.White, 3.dp.toPx(), Offset(x, y))
                        }
                        drawText(textMeasurer, day, topLeft = Offset(x - 15.dp.toPx(), size.height - padding + 5.dp.toPx()), style = androidx.compose.ui.text.TextStyle(TextGray, 10.sp))
                    }
                }
            }
        }
    }
}

@Composable
fun MacroDistributionCard(proteinGoal: Int, carbsGoal: Int, fatGoal: Int) {
    val pCals = proteinGoal * 4f; val cCals = carbsGoal * 4f; val fCals = fatGoal * 9f
    val totalCals = pCals + cCals + fCals
    val pAngle = if (totalCals > 0) (pCals / totalCals) * 360f else 0f
    val cAngle = if (totalCals > 0) (cCals / totalCals) * 360f else 0f
    val fAngle = if (totalCals > 0) (fCals / totalCals) * 360f else 0f

    val proteinColor = Color(0xFF4A90E2); val carbsColor = Color(0xFFF5A623); val fatsColor = Color(0xFFEF5350)

    var selectedSection by remember { mutableStateOf<String?>(null) }
    var selectedValue by remember { mutableStateOf("") }
    var selectedColor by remember { mutableStateOf(TextDark) }

    Card(modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp), shape = RoundedCornerShape(24.dp), colors = CardDefaults.cardColors(containerColor = Color.White), elevation = CardDefaults.cardElevation(4.dp)) {
        Column(modifier = Modifier.padding(24.dp)) {
            Text("Distribución de Macros (Meta)", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = TextDark)
            Spacer(modifier = Modifier.height(24.dp))
            Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
                Box(
                    modifier = Modifier
                        .size(140.dp)
                        .pointerInput(Unit) {
                            detectTapGestures { offset ->
                                val center = Offset(size.width / 2f, size.height / 2f)
                                val dx = offset.x - center.x
                                val dy = offset.y - center.y
                                val dist = sqrt(dx * dx + dy * dy)
                                val innerRadius = (size.width / 2f) - 20.dp.toPx()

                                if (dist < innerRadius) {
                                    selectedSection = null
                                } else {
                                    var angle = Math.toDegrees(atan2(dy.toDouble(), dx.toDouble())).toFloat()
                                    angle += 90f
                                    if (angle < 0) angle += 360f

                                    if (angle <= cAngle) {
                                        selectedSection = "Carbos"
                                        selectedValue = "${carbsGoal}g"
                                        selectedColor = carbsColor
                                    } else if (angle <= cAngle + pAngle) {
                                        selectedSection = "Proteína"
                                        selectedValue = "${proteinGoal}g"
                                        selectedColor = proteinColor
                                    } else {
                                        selectedSection = "Grasas"
                                        selectedValue = "${fatGoal}g"
                                        selectedColor = fatsColor
                                    }
                                }
                            }
                        },
                    contentAlignment = Alignment.Center
                ) {
                    Canvas(modifier = Modifier.size(140.dp)) {
                        val strokeWidth = 20.dp.toPx(); var startAngle = -90f
                        drawArc(carbsColor, startAngle, cAngle, false, style = Stroke(strokeWidth, cap = StrokeCap.Butt)); startAngle += cAngle
                        drawArc(proteinColor, startAngle, pAngle, false, style = Stroke(strokeWidth, cap = StrokeCap.Butt)); startAngle += pAngle
                        drawArc(fatsColor, startAngle, fAngle, false, style = Stroke(strokeWidth, cap = StrokeCap.Butt))
                    }
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        if (selectedSection != null) {
                            Text(selectedSection!!, fontSize = 12.sp, color = TextGray)
                            Text(selectedValue, fontSize = 16.sp, fontWeight = FontWeight.Bold, color = selectedColor)
                        } else {
                            Text("Meta", fontSize = 12.sp, color = TextGray)
                            Text("Diaria", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = TextDark)
                        }
                    }
                }
                Spacer(modifier = Modifier.width(24.dp))
                Column(verticalArrangement = Arrangement.spacedBy(16.dp), modifier = Modifier.weight(1f)) {
                    MacroLegendItem("Proteína", "${proteinGoal}g", proteinColor, "${(if(totalCals>0) pCals/totalCals*100 else 0f).toInt()}%")
                    MacroLegendItem("Carbos", "${carbsGoal}g", carbsColor, "${(if(totalCals>0) cCals/totalCals*100 else 0f).toInt()}%")
                    MacroLegendItem("Grasas", "${fatGoal}g", fatsColor, "${(if(totalCals>0) fCals/totalCals*100 else 0f).toInt()}%")
                }
            }
        }
    }
}

@Composable
fun EmptyMealPlaceholder(onClick: () -> Unit) {
    val stroke = Stroke(width = 2f, pathEffect = PathEffect.dashPathEffect(floatArrayOf(10f, 10f), 0f))
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(60.dp)
            .padding(top = 12.dp)
            .clip(RoundedCornerShape(16.dp))
            .clickable { onClick() }
            .drawBehind {
                drawRoundRect(
                    color = Color.LightGray.copy(alpha = 0.5f),
                    style = stroke,
                    cornerRadius = CornerRadius(16.dp.toPx())
                )
            },
        contentAlignment = Alignment.Center
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center,
        ) {
            Icon(Icons.Default.Add, contentDescription = "Añadir", tint = Color.Gray.copy(alpha = 0.8f))
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = "Añadir comida",
                color = Color.Gray.copy(alpha = 0.8f),
                fontWeight = FontWeight.Medium
            )
        }
    }
}

@Composable
fun SummaryCircle(value: Int, goal: Int, label: String, color: Color) {
    val progress = if (goal > 0) (value.toFloat() / goal).coerceAtMost(1f) else 0f

    Box(contentAlignment = Alignment.Center) {
        CircularProgressIndicator(
            progress = { 1f },
            modifier = Modifier.size(120.dp),
            color = color.copy(alpha = 0.1f),
            strokeWidth = 10.dp
        )
        CircularProgressIndicator(
            progress = { progress },
            modifier = Modifier.size(120.dp),
            color = color,
            strokeWidth = 10.dp,
            strokeCap = StrokeCap.Round
        )
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text("$value", fontSize = 32.sp, fontWeight = FontWeight.Black, color = TextDark)
            Text("de $goal", fontSize = 12.sp, color = TextGray)
            Spacer(Modifier.height(4.dp))
            Text(label, fontSize = 12.sp, fontWeight = FontWeight.Bold, color = color)
        }
    }
}

@Composable
fun MacroLegendItem(label: String, value: String, color: Color, percent: String) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(modifier = Modifier.size(12.dp).background(color, RoundedCornerShape(4.dp)))
        Spacer(modifier = Modifier.width(12.dp))
        Column {
            Text(label, fontSize = 13.sp, fontWeight = FontWeight.SemiBold, color = TextDark)
            Text("$value • $percent", fontSize = 12.sp, color = TextLight)
        }
    }
}