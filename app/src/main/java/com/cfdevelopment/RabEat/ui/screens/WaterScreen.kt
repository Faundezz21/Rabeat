package com.cfdevelopment.RabEat.ui.screens

import androidx.compose.animation.core.*
import androidx.compose.animation.fadeIn
import androidx.compose.animation.scaleIn
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.FitnessCenter
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.LocalDrink
import androidx.compose.material.icons.outlined.MonitorWeight
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import coil.compose.AsyncImage
import com.cfdevelopment.RabEat.R
import com.cfdevelopment.RabEat.ui.components.PaywallDialog
import com.cfdevelopment.RabEat.ui.components.RabNumberPickerSheet
import com.cfdevelopment.RabEat.ui.components.AnimatedRabLogo
import com.cfdevelopment.RabEat.ui.theme.RabCarrot
import com.cfdevelopment.RabEat.ui.theme.RabGreen
import com.cfdevelopment.RabEat.ui.viewmodel.OnboardingViewModel
import kotlinx.coroutines.delay
import kotlin.math.cos
import kotlin.math.sin
import kotlin.random.Random
import com.revenuecat.purchases.PurchaseParams
import com.revenuecat.purchases.Purchases
import com.revenuecat.purchases.awaitPurchase
import kotlinx.coroutines.launch

// Colores del tema
private val ScreenBackgroundColor = Color(0xFFF5F7FA)
private val WaterSky = Color(0xFF2196F3)
private val LightWaterSky = Color(0xFFE3F2FD)
private val DeleteRed = Color(0xFFE57373)
private val LightDeleteRed = Color(0xFFFFEBEE)

// Colores específicos para las tarjetas estilo imagen
private val CardIconBgSky = Color(0xFFE1F5FE) // Azul muy claro para el círculo del icono
private val CardTextSky = Color(0xFF0277BD)   // Azul fuerte para el número
private val CardIconColor = Color(0xFF0288D1)  // Azul para el icono
private val CardSubtextColor = Color(0xFF9E9E9E) // Gris para el texto de abajo

@Composable
fun WaterScreen(
    viewModel: OnboardingViewModel,
    onProfileClick: () -> Unit
) {
    val scope = rememberCoroutineScope()
    val context = LocalContext.current
    var isCorrectionMode by remember { mutableStateOf(false) }
    var showGoalDialog by remember { mutableStateOf(false) }
    var showPaywall by remember { mutableStateOf(false) }
    
    // Nuevo estado para el diálogo de información
    var showInfoDialog by remember { mutableStateOf(false) }

    // Leemos la meta guardada
    val dailyGoal = viewModel.waterGoal

    var showConfetti by remember { mutableStateOf(false) }

    val currentMl = (viewModel.waterIntake * 250)
    val progress = if (dailyGoal > 0) (currentMl.toFloat() / dailyGoal.toFloat()).coerceIn(0f, 1f) else 0f

    val animatedLevel by animateFloatAsState(
        targetValue = progress,
        animationSpec = tween(1500, easing = FastOutSlowInEasing),
        label = "waterLevel"
    )

    LaunchedEffect(currentMl) {
        if (currentMl >= dailyGoal && dailyGoal > 0 && !showConfetti) {
            showConfetti = true
            delay(3000)
            showConfetti = false
        }
    }

    // Modal de Meta (Number Picker)
    if (showGoalDialog) {
        RabNumberPickerSheet(
            title = "Meta Diaria de Agua",
            options = (1000..5000 step 250).toList(), // Pasos de 250ml
            initialValue = dailyGoal,
            unit = "ml",
            onDismiss = { showGoalDialog = false },
            onValueSelected = { viewModel.updateWaterGoal(it); showGoalDialog = false }
        )
    }

    // --- DIÁLOGO DE INFORMACIÓN MEJORADO VISUALMENTE ---
    if (showInfoDialog) {
        Dialog(onDismissRequest = { showInfoDialog = false }) {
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
                    // 1. Cabecera con icono grande y fondo suave
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(LightWaterSky.copy(alpha = 0.5f))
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
                                imageVector = Icons.Outlined.Info,
                                contentDescription = null,
                                tint = WaterSky,
                                modifier = Modifier.fillMaxSize()
                            )
                        }
                    }

                    // 2. Contenido del Dialogo
                    Column(
                        modifier = Modifier.padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = "¿Por qué esta meta?",
                            fontSize = 22.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF333333),
                            textAlign = TextAlign.Center
                        )

                        Spacer(modifier = Modifier.height(8.dp))

                        Text(
                            text = "Tu meta diaria es personalizada y calculada científicamente:",
                            fontSize = 14.sp,
                            color = Color(0xFF666666),
                            textAlign = TextAlign.Center,
                            lineHeight = 20.sp
                        )

                        Spacer(modifier = Modifier.height(24.dp))

                        // Fila de información: Peso
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.fillMaxWidth()
                        ) {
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
                                Text("Peso Corporal", fontWeight = FontWeight.Bold, fontSize = 15.sp, color = Color(0xFF333333))
                                Text("Aprox. 35ml por cada kg", fontSize = 13.sp, color = Color(0xFF777777))
                            }
                        }

                        Spacer(modifier = Modifier.height(16.dp))

                        // Fila de información: Ejercicio
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(40.dp)
                                    .background(RabCarrot.copy(alpha = 0.1f), RoundedCornerShape(12.dp)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(Icons.Outlined.FitnessCenter, contentDescription = null, tint = RabCarrot)
                            }
                            Spacer(modifier = Modifier.width(16.dp))
                            Column {
                                Text("Actividad Física", fontWeight = FontWeight.Bold, fontSize = 15.sp, color = Color(0xFF333333))
                                Text("Se añade agua extra al entrenar", fontSize = 13.sp, color = Color(0xFF777777))
                            }
                        }

                        Spacer(modifier = Modifier.height(24.dp))

                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(Color(0xFFF5F7FA), RoundedCornerShape(12.dp))
                                .padding(12.dp)
                        ) {
                            Text(
                                "💡 Mantenerse hidratado mejora tu metabolismo, piel y energía.",
                                fontSize = 12.sp,
                                color = Color(0xFF555555),
                                textAlign = TextAlign.Center,
                                modifier = Modifier.fillMaxWidth()
                            )
                        }

                        Spacer(modifier = Modifier.height(24.dp))

                        // 3. Botón de acción destacado
                        Button(
                            onClick = { showInfoDialog = false },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(50.dp)
                                .shadow(8.dp, RoundedCornerShape(25.dp), spotColor = RabGreen.copy(alpha = 0.4f)),
                            colors = ButtonDefaults.buttonColors(containerColor = Color.Transparent),
                            contentPadding = PaddingValues(),
                            shape = RoundedCornerShape(25.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .background(Brush.horizontalGradient(listOf(RabGreen, RabCarrot))),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = "¡Entendido!",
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

    Box(modifier = Modifier
        .fillMaxSize()
        .background(ScreenBackgroundColor)) {

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {

            // --- HEADER ---
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                        .fillMaxWidth()
                        .height(460.dp)
                        .clip(RoundedCornerShape(bottomStart = 50.dp, bottomEnd = 50.dp))
                        .background(Brush.verticalGradient(listOf(RabGreen, RabCarrot)))
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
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
                                Spacer(modifier = Modifier.width(12.dp))

                                Box(
                                    modifier = Modifier
                                        .size(44.dp)
                                        .clip(CircleShape)
                                        .background(Color.White)
                                        .clickable { onProfileClick() },
                                    contentAlignment = Alignment.Center
                                ) {
                                    if (viewModel.photoUri != null) {
                                        AsyncImage(
                                            model = viewModel.photoUri,
                                            contentDescription = "Foto de perfil",
                                            modifier = Modifier.fillMaxSize(),
                                            contentScale = ContentScale.Crop
                                        )
                                    } else if (viewModel.userName.isNotBlank()) {
                                        Text(
                                            text = viewModel.userName.take(1).uppercase(),
                                            fontSize = 20.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = RabGreen
                                        )
                                    } else {
                                        Icon(
                                            imageVector = Icons.Default.Person,
                                            contentDescription = "Perfil",
                                            tint = RabGreen,
                                            modifier = Modifier.size(28.dp)
                                        )
                                    }
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(24.dp))
                        Text("Hidratación", color = Color.White, fontSize = 28.sp, fontWeight = FontWeight.ExtraBold)

                        Spacer(modifier = Modifier.height(16.dp))

                        // --- FILA DE META E INFORMACIÓN ---
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Center
                        ) {
                            // Botón Meta
                            Surface(
                                onClick = { showGoalDialog = true },
                                color = Color.White.copy(alpha = 0.2f),
                                shape = RoundedCornerShape(50),
                                border = BorderStroke(1.dp, Color.White.copy(alpha = 0.3f))
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 20.dp, vertical = 10.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(Icons.Default.Flag, contentDescription = null, tint = Color.White, modifier = Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text("Meta: ${dailyGoal} ml", color = Color.White, fontSize = 16.sp, fontWeight = FontWeight.SemiBold)
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Icon(Icons.Default.Edit, contentDescription = null, tint = Color.White.copy(alpha = 0.8f), modifier = Modifier.size(14.dp))
                                }
                            }

                            Spacer(modifier = Modifier.width(12.dp))

                            // --- BOTÓN DE INFORMACIÓN (ICONO "i") ---
                            // Usamos Box con Alignment.Center para garantizar centrado perfecto
                            Box(
                                modifier = Modifier
                                    .size(36.dp)
                                    .clip(CircleShape)
                                    .background(Color.White.copy(alpha = 0.2f))
                                    .border(1.dp, Color.White.copy(alpha = 0.3f), CircleShape)
                                    .clickable { showInfoDialog = true },
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.Info,
                                    contentDescription = "Información de meta",
                                    tint = Color.White,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(30.dp))

                        // Toggle Beber / Corregir
                        Box(
                            modifier = Modifier
                                .width(260.dp)
                                .height(48.dp)
                                .background(Color.Black.copy(alpha = 0.2f), RoundedCornerShape(100.dp))
                                .padding(4.dp)
                        ) {
                            Row(modifier = Modifier.fillMaxSize()) {
                                // Opción Beber
                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .fillMaxHeight()
                                        .clip(RoundedCornerShape(100.dp))
                                        .background(if (!isCorrectionMode) Color.White else Color.Transparent)
                                        .clickable { isCorrectionMode = false },
                                    contentAlignment = Alignment.Center
                                ) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Text("Beber", color = if(!isCorrectionMode) WaterSky else Color.White.copy(alpha = 0.9f), fontWeight = FontWeight.Bold, fontSize = 14.sp)
                                    }
                                }
                                // Opción Corregir
                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .fillMaxHeight()
                                        .clip(RoundedCornerShape(100.dp))
                                        .background(if (isCorrectionMode) Color.White else Color.Transparent)
                                        .clickable { isCorrectionMode = true },
                                    contentAlignment = Alignment.Center
                                ) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Text("Corregir", color = if(isCorrectionMode) DeleteRed else Color.White.copy(alpha = 0.9f), fontWeight = FontWeight.Bold, fontSize = 14.sp)
                                    }
                                }
                            }
                        }
                    }
                }

            // --- CONTENIDO DEBAJO DEL HEADER (con offset para solapar) ---
            Column(
                modifier = Modifier.offset(y = (-115).dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // Círculo de Agua Flotante
                Box(
                    modifier = Modifier
                        .size(230.dp)
                        .shadow(elevation = 20.dp, shape = CircleShape, spotColor = WaterSky.copy(alpha = 0.4f))
                        .background(ScreenBackgroundColor, CircleShape)
                        .padding(8.dp)
                        .border(4.dp, WaterSky.copy(alpha = 0.1f), CircleShape)
                        .clip(CircleShape)
                        .background(LightWaterSky),
                    contentAlignment = Alignment.Center
                ) {
                    WaterWaveAnimation(progress = animatedLevel, backgroundColor = LightWaterSky)

                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        val isFilled = animatedLevel > 0.55f
                        val textColor = if (isFilled) Color.White else Color(0xFF333333)
                        val subColor = if (isFilled) Color.White.copy(alpha=0.9f) else WaterSky
                        val iconTint = if(isFilled) Color.White else WaterSky

                        Icon(Icons.Default.WaterDrop, contentDescription = null, tint = iconTint, modifier = Modifier.size(42.dp))
                        Text(text = "${currentMl}", fontSize = 48.sp, fontWeight = FontWeight.Black, color = textColor)
                        Text("ml", fontSize = 18.sp, color = subColor, fontWeight = FontWeight.Bold)

                        Spacer(modifier = Modifier.height(4.dp))

                        Box(
                            modifier = Modifier
                                .background(if(isFilled) Color.White.copy(alpha=0.25f) else WaterSky.copy(alpha=0.1f), RoundedCornerShape(12.dp))
                                .padding(horizontal = 10.dp, vertical = 4.dp)
                        ) {
                            Text(
                                "${(progress * 100).toInt()}%",
                                fontSize = 14.sp,
                                color = subColor,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(20.dp))

                // Mensaje
                Box(modifier = Modifier.height(30.dp), contentAlignment = Alignment.Center) {
                    androidx.compose.animation.AnimatedVisibility(visible = currentMl >= dailyGoal, enter = scaleIn() + fadeIn()) {
                        Text("🎉 ¡OBJETIVO CUMPLIDO! 🎉", color = RabGreen, fontWeight = FontWeight.Black, fontSize = 18.sp)
                    }
                    if (currentMl < dailyGoal) {
                        Text("Tu cuerpo necesita agua 💧", color = Color.Gray, fontSize = 14.sp, fontWeight = FontWeight.Medium)
                    }
                }

                Spacer(modifier = Modifier.height(20.dp))

                // --- PANEL DE CONTROL DE CANTIDADES ---
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 24.dp)
                ) {
                    // Título de acción pequeño
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.fillMaxWidth().padding(bottom = 16.dp, start = 8.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(6.dp)
                                .background(if(isCorrectionMode) DeleteRed else WaterSky, CircleShape)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            if (isCorrectionMode) "Restar cantidad" else "Registrar bebida",
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF444444)
                        )
                    }

                    // GRID DE 6 BOTONES (3x2)
                    Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                        // Fila 1
                        Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                            WaterButtonPro("50", "Sorbo", Icons.Default.WaterDrop, isCorrectionMode, Modifier.weight(1f)) { if (viewModel.isPremium) viewModel.modifyWaterIntake(context, 50, isCorrectionMode) else showPaywall = true }
                            WaterButtonPro("250", "Vaso", Icons.Default.LocalCafe, isCorrectionMode, Modifier.weight(1f)) { if (viewModel.isPremium) viewModel.modifyWaterIntake(context, 250, isCorrectionMode) else showPaywall = true }
                            WaterButtonPro("500", "Botella", Icons.Default.Science, isCorrectionMode, Modifier.weight(1f)) { if (viewModel.isPremium) viewModel.modifyWaterIntake(context, 500, isCorrectionMode) else showPaywall = true }
                        }

                        // Fila 2
                        Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                            WaterButtonPro("750", "Grande", Icons.Default.SportsBar, isCorrectionMode, Modifier.weight(1f)) { if (viewModel.isPremium) viewModel.modifyWaterIntake(context, 750, isCorrectionMode) else showPaywall = true }
                            WaterButtonPro("1000", "Jarra", Icons.Outlined.LocalDrink, isCorrectionMode, Modifier.weight(1f)) { if (viewModel.isPremium) viewModel.modifyWaterIntake(context, 1000, isCorrectionMode) else showPaywall = true }
                            // Botón FUNCIONAL (Reemplazo de "Otro" por "1500 ml")
                            WaterButtonPro("1500", "Botellón", Icons.Default.Opacity, isCorrectionMode, Modifier.weight(1f)) { if (viewModel.isPremium) viewModel.modifyWaterIntake(context, 1500, isCorrectionMode) else showPaywall = true }
                        }
                    }
                }
            }
            Spacer(modifier = Modifier.height(100.dp))
        }

        if (showConfetti) {
            WaterConfettiExplosion(modifier = Modifier.fillMaxSize())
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
                                    android.widget.Toast.makeText(context, "¡Bienvenido a RabEat Premium! 🌟", android.widget.Toast.LENGTH_LONG).show()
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
}

// --- BOTÓN DE AGUA "PRO" ---
@Composable
fun WaterButtonPro(
    textAmount: String,
    label: String,
    icon: ImageVector,
    isDelete: Boolean,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    // Configuración de colores según estado (Normal vs Corregir)
    val iconBgColor = if (isDelete) LightDeleteRed else CardIconBgSky
    val mainIconColor = if (isDelete) DeleteRed else CardIconColor
    val textColor = if (isDelete) DeleteRed else CardTextSky

    Card(
        modifier = modifier
            .aspectRatio(0.85f)
            .clickable { onClick() }
            .shadow(
                elevation = 6.dp,
                shape = RoundedCornerShape(24.dp),
                spotColor = Color.Black.copy(alpha = 0.05f)
            ),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        shape = RoundedCornerShape(24.dp),
        border = if (isDelete) BorderStroke(1.dp, DeleteRed.copy(alpha = 0.3f)) else null
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(12.dp),
            verticalArrangement = Arrangement.SpaceEvenly,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Círculo con Icono
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .background(iconBgColor, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = mainIconColor,
                    modifier = Modifier.size(24.dp)
                )
            }

            // Textos
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = textAmount,
                    fontWeight = FontWeight.Bold,
                    fontSize = 20.sp,
                    color = textColor
                )

                Spacer(modifier = Modifier.height(2.dp))

                Text(
                    text = label,
                    fontSize = 12.sp,
                    color = CardSubtextColor,
                    fontWeight = FontWeight.Normal
                )
            }
        }
    }
}

// --- ANIMACIÓN OLA ---
@Composable
fun WaterWaveAnimation(progress: Float, backgroundColor: Color) {
    val infiniteTransition = rememberInfiniteTransition(label = "wave")
    val waveShift by infiniteTransition.animateFloat(initialValue = 0f, targetValue = 2f * Math.PI.toFloat(), animationSpec = infiniteRepeatable(tween(2000, easing = LinearEasing), RepeatMode.Restart), label = "shift")
    val bubbles = remember { List(10) { BubbleData() } }
    var time by remember { mutableStateOf(0L) }
    LaunchedEffect(Unit) { while(true) { time = System.currentTimeMillis(); delay(32) } }

    Canvas(modifier = Modifier.fillMaxSize()) {
        val width = size.width; val height = size.height; val waterLevel = height * (1 - progress)
        val wavePathBack = Path().apply { moveTo(0f, waterLevel); for (x in 0..width.toInt()) { val dy = if(progress > 0 && progress < 1) 12.dp.toPx() * sin(0.015f * x + waveShift + 1.5f) else 0f; lineTo(x.toFloat(), waterLevel + dy) }; lineTo(width, height); lineTo(0f, height); close() }
        val wavePathFront = Path().apply { moveTo(0f, waterLevel); for (x in 0..width.toInt()) { val dy = if(progress > 0 && progress < 1) 15.dp.toPx() * sin(0.02f * x + waveShift) else 0f; lineTo(x.toFloat(), waterLevel + dy) }; lineTo(width, height); lineTo(0f, height); close() }

        clipPath(Path().apply { addOval(androidx.compose.ui.geometry.Rect(0f,0f,width,height)) }) {
            drawRect(color = backgroundColor, size = size)
            drawPath(path = wavePathBack, color = Color(0xFF81D4FA).copy(alpha = 0.5f))
            drawPath(path = wavePathFront, brush = Brush.verticalGradient(listOf(Color(0xFF4FC3F7), Color(0xFF0288D1)), startY = waterLevel, endY = height))
            if (progress > 0.05f) { bubbles.forEach { bubble -> val offset = (time % 2000) / 2000f; var yPos = height - (height * progress * bubble.randomOffset) - (height * offset * bubble.speed); if (yPos < waterLevel) yPos = height - 10f; val xPos = width * bubble.xPos + (10 * sin(offset * 10)); if (yPos > waterLevel) drawCircle(color = Color.White.copy(alpha = 0.4f), radius = bubble.size.dp.toPx(), center = Offset(xPos.toFloat(), yPos)) } }
        }
    }
}
data class BubbleData(val xPos: Float = Random.nextFloat(), val speed: Float = Random.nextFloat() * 0.5f + 0.5f, val size: Float = Random.nextFloat() * 4 + 2, val randomOffset: Float = Random.nextFloat())
@Composable
fun WaterConfettiExplosion(modifier: Modifier = Modifier) {
    val particles = remember { List(80) { WaterConfettiParticle(listOf(Color.Cyan, Color(0xFF29B6F6), RabGreen, RabCarrot, Color.Yellow).random(), Random.nextFloat() * 18f + 10f, Random.nextDouble(0.0, 360.0)) } }
    val transition = rememberInfiniteTransition(label = "confetti"); val time by transition.animateFloat(initialValue = 0f, targetValue = 1f, animationSpec = infiniteRepeatable(tween(2500, easing = LinearEasing), RepeatMode.Restart), label = "time")
    Canvas(modifier = modifier) { val centerX = size.width / 2; val centerY = size.height / 2; particles.forEach { p -> val progress = time; val rad = Math.toRadians(p.angle); val dx = cos(rad).toFloat() * p.speed * progress * 80; val dy = (sin(rad).toFloat() * p.speed * progress * 80) + (progress * progress * 1500); val x = centerX + dx; val y = centerY + dy; if (y < size.height && x > 0 && x < size.width) drawCircle(color = p.color, radius = 6f * (1f - progress), center = Offset(x, y)) } }
}
data class WaterConfettiParticle(val color: Color, val speed: Float, val angle: Double)