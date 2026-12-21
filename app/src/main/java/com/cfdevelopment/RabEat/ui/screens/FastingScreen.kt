package com.cfdevelopment.RabEat.ui.screens

import androidx.compose.animation.core.*
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.foundation.border
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import coil.compose.AsyncImage
import com.cfdevelopment.RabEat.R
import com.cfdevelopment.RabEat.ui.components.PaywallDialog
import com.cfdevelopment.RabEat.ui.components.AnimatedRabLogo
import com.cfdevelopment.RabEat.ui.theme.TextDark
import com.cfdevelopment.RabEat.ui.theme.TextGray
import com.cfdevelopment.RabEat.ui.theme.RabCarrot
import com.cfdevelopment.RabEat.ui.theme.RabGreen
import com.cfdevelopment.RabEat.ui.viewmodel.OnboardingViewModel
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import kotlinx.coroutines.delay
import java.time.Duration
import java.time.LocalTime
import java.time.format.DateTimeFormatter
import com.revenuecat.purchases.PurchaseParams
import com.revenuecat.purchases.Purchases
import com.revenuecat.purchases.awaitPurchase
import kotlinx.coroutines.launch


// --- COLORES Y ESTILOS ---
private val rabGradient = Brush.verticalGradient(listOf(RabGreen, RabCarrot))
private val ScreenBackgroundColor = Color(0xFFF8F9FA)
private val InfoCardBackground = Color(0xFFFFFFFF)
private val WarningBackground = Color(0xFFFFF3E0)
private val WarningText = Color(0xFFE65100)

@Composable
fun FastingScreen(viewModel: OnboardingViewModel, onProfileClick: () -> Unit) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var showPaywall by remember { mutableStateOf(false) }

    // Control para forzar la recomposición cuando volvemos de la notificación
    var refreshTrigger by remember { mutableIntStateOf(0) }

    // --- SOLUCIÓN: DETECTOR DE CICLO DE VIDA ---
    // Esto detecta cuando la app se abre (desde la notificación o icono) y recarga los datos
    val lifecycleOwner = LocalLifecycleOwner.current
    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                // Si el usuario detuvo el ayuno desde la notificación, esto actualizará el ViewModel
                viewModel.loadUserData()
                refreshTrigger++ // Fuerza la actualización de la UI
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
        }
    }

    // Refrescar datos al entrar por primera vez
    LaunchedEffect(Unit) {
        viewModel.loadUserData()
        refreshTrigger++
    }

    // Recuperar estado inicial desde ViewModel (Persistencia)
    // AHORA DEPENDE DE 'refreshTrigger' para actualizarse si cambió externamente
    var fastingState by remember(viewModel.isFastingActive, viewModel.fastingStartTimestamp, refreshTrigger) {
        mutableStateOf<FastingState>(
            if (viewModel.isFastingActive && viewModel.fastingStartTimestamp > 0) {
                val startTime = java.time.LocalDateTime.ofInstant(
                    java.time.Instant.ofEpochMilli(viewModel.fastingStartTimestamp),
                    java.time.ZoneId.systemDefault()
                ).toLocalTime()
                FastingState.Active(startTime)
            } else {
                FastingState.NotStarted
            }
        )
    }
    var selectedFastingType by remember { mutableStateOf(FastingType.SIXTEEN_EIGHT) }

    val currentFastingState = fastingState
    val caloriesBurned = when (currentFastingState) {
        is FastingState.Active -> viewModel.calculateCaloriesBurned(Duration.between(currentFastingState.startTime, LocalTime.now()).seconds)
        is FastingState.Finished -> viewModel.calculateCaloriesBurned(Duration.between(currentFastingState.startTime, currentFastingState.endTime).seconds)
        else -> 0
    }

    Box(modifier = Modifier.fillMaxSize().background(ScreenBackgroundColor)) {
        // Fondo decorativo superior
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(300.dp)
                .clip(RoundedCornerShape(bottomStart = 50.dp, bottomEnd = 50.dp))
                .background(rabGradient)
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
        ) {
            // --- HEADER ---
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 50.dp, start = 24.dp, end = 24.dp, bottom = 12.dp)
            ) {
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
                                Icon(Icons.Default.Person, "Perfil", tint = RabGreen, modifier = Modifier.size(28.dp))
                            }
                        }
                    }
                }
                Text("Plan de Ayuno", color = Color.White, fontSize = 32.sp, fontWeight = FontWeight.Bold)
            }

            // --- TARJETA PRINCIPAL (TIMER) ---
            FastingProgressCard(fastingState, selectedFastingType, caloriesBurned) { newState ->
                if (!viewModel.isPremium) {
                    showPaywall = true
                    return@FastingProgressCard
                }
                fastingState = newState

                // Manejo de persistencia y notificaciones
                when (newState) {
                    is FastingState.Active -> {
                        viewModel.isFastingActive = true
                        viewModel.fastingStartTimestamp = System.currentTimeMillis()
                        viewModel.saveUserData()
                        // Programar la alarma de finalización
                        viewModel.scheduleFastingNotification(selectedFastingType.hours)
                        // NUEVO: Mostrar la notificación en tiempo real
                        viewModel.showOngoingFastingNotification(selectedFastingType.hours)
                    }
                    is FastingState.NotStarted -> {
                        viewModel.isFastingActive = false
                        viewModel.fastingStartTimestamp = 0
                        viewModel.saveUserData()
                        // Cancelar alarma y notificación en tiempo real
                        viewModel.cancelFastingNotification()
                    }
                    is FastingState.Finished -> {
                        viewModel.isFastingActive = false // Ya no está activo
                        viewModel.fastingStartTimestamp = 0
                        // Cancelar por si el usuario la detiene antes
                        viewModel.cancelFastingNotification()

                        var duration = java.time.Duration.between(newState.startTime, newState.endTime)
                        // Ajuste por si cruza la medianoche (ej: 23:00 a 01:00 da negativo)
                        if (duration.isNegative) duration = duration.plusDays(1)

                        // Sincronización: Acumular horas y sumar calorías al total de ejercicio (Dashboard/Perfil)
                        viewModel.fastingTimeInHours += duration.toHours().toInt()
                        val burned = viewModel.calculateCaloriesBurned(duration.seconds)
                        viewModel.addFastingSession(burned)
                    }
                }
            }

            Spacer(modifier = Modifier.height(30.dp))

            // --- HOJA BLANCA DE CONTENIDO ---
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(topStart = 35.dp, topEnd = 35.dp),
                color = Color.White,
                shadowElevation = 8.dp
            ) {
                Column(modifier = Modifier.padding(top = 30.dp, bottom = 100.dp)) {
                    // --- SELECCIÓN DE PLAN ---
                    Column(modifier = Modifier.padding(horizontal = 24.dp)) {
                        Text("Configuración del Plan", fontWeight = FontWeight.Bold, fontSize = 20.sp, color = TextDark)
                        Spacer(modifier = Modifier.height(16.dp))

                        FastingTypeSelection(
                            selected = selectedFastingType,
                            enabled = fastingState !is FastingState.Active,
                            onSelect = { selectedFastingType = it }
                        )

                        Spacer(modifier = Modifier.height(12.dp))
                        Text(
                            text = selectedFastingType.description,
                            fontSize = 14.sp,
                            color = TextGray,
                            textAlign = TextAlign.Start,
                            lineHeight = 20.sp,
                            modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp)
                        )
                    }

                    Spacer(modifier = Modifier.height(30.dp))

                    // --- SECCIÓN EDUCATIVA ---
                    FastingEducationSection()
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

// --- NUEVA SECCIÓN EDUCATIVA ---
@Composable
fun FastingEducationSection() {
    Column(modifier = Modifier.padding(horizontal = 24.dp)) { // Este padding ya está dentro de la Surface
        Text("Guía de Ayuno", fontWeight = FontWeight.Bold, fontSize = 20.sp, color = TextDark)
        Spacer(modifier = Modifier.height(16.dp))

        // Card 1: What is it?
        Card(
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            elevation = CardDefaults.cardElevation(2.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(20.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .background(RabCarrot.copy(alpha = 0.1f), CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Default.Info, null, tint = RabCarrot, modifier = Modifier.size(18.dp))
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Text("¿Qué es?", fontWeight = FontWeight.Bold, fontSize = 16.sp, color = TextDark)
                }
                Spacer(modifier = Modifier.height(12.dp))
                Text(
                    text = "No es una dieta, es un patrón alimentario que alterna entre períodos de ingesta y ayuno para potenciar tu metabolismo.",
                    color = TextGray,
                    fontSize = 14.sp,
                    lineHeight = 20.sp
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Card 2: Benefits Grid
        Text("Beneficios Clave", fontWeight = FontWeight.Bold, fontSize = 16.sp, color = TextDark, modifier = Modifier.padding(vertical = 8.dp))

        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            FastingBenefitCard(Icons.Default.LocalFireDepartment, "Quema Grasa", Color(0xFFFF7043), Modifier.weight(1f))
            FastingBenefitCard(Icons.Default.Bolt, "Energía", Color(0xFFFFCA28), Modifier.weight(1f))
        }
        Spacer(modifier = Modifier.height(12.dp))
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            FastingBenefitCard(Icons.Default.Autorenew, "Regeneración", Color(0xFF42A5F5), Modifier.weight(1f))
            FastingBenefitCard(Icons.Default.Psychology, "Enfoque", Color(0xFF66BB6A), Modifier.weight(1f))
        }

        Spacer(modifier = Modifier.height(24.dp))

        // Card 3: Precautions (Styled differently)
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(Color(0xFFFFF3E0), RoundedCornerShape(20.dp))
                .border(1.dp, Color(0xFFFFE0B2), RoundedCornerShape(20.dp))
                .padding(20.dp)
        ) {
            Column {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.WarningAmber, null, tint = Color(0xFFE65100), modifier = Modifier.size(22.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Consulta a un Profesional", fontWeight = FontWeight.Bold, color = Color(0xFFE65100), fontSize = 16.sp)
                }
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = "No inicies el ayuno sin supervisión médica si tienes condiciones como diabetes, trastornos alimenticios, o si estás embarazada o en período de lactancia. Escucha siempre a tu cuerpo.",
                    color = Color(0xFFBF360C),
                    fontSize = 13.sp,
                    lineHeight = 19.sp
                )
            }
        }
    }
}

@Composable
fun FastingBenefitCard(icon: ImageVector, title: String, color: Color, modifier: Modifier) {
    Card(
        modifier = modifier,
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(2.dp)
    ) {
        Column(
            modifier = Modifier.padding(16.dp).fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(
                modifier = Modifier.size(36.dp).background(color.copy(alpha = 0.1f), CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(icon, null, tint = color, modifier = Modifier.size(20.dp))
            }
            Spacer(modifier = Modifier.height(8.dp))
            Text(title, fontSize = 13.sp, fontWeight = FontWeight.SemiBold, color = TextDark)
        }
    }
}

// --- ESTADOS Y TIPOS ---
sealed class FastingState {
    object NotStarted : FastingState()
    data class Active(val startTime: LocalTime) : FastingState()
    data class Finished(val startTime: LocalTime, val endTime: LocalTime) : FastingState()
}

enum class FastingType(val hours: Long, val title: String, val description: String) {
    SIXTEEN_EIGHT(16, "16:8", "Ayunas 16 horas y comes en una ventana de 8. Es el método más popular y sostenible para empezar."),
    EIGHTEEN_SIX(18, "18:6", "Ayuno de 18 horas. Intensifica la quema de grasa y la autofagia. Para quienes ya dominan el 16:8."),
    TWENTY_FOUR(20, "20:4", "La 'Dieta del Guerrero'. 20 horas de ayuno con una ventana de 4 horas. Nivel avanzado.")
}

// --- COMPONENTES DE UI EXISTENTES ---

@Composable
fun FastingProgressCard(state: FastingState, type: FastingType, calories: Int, onStateChange: (FastingState) -> Unit) {
    var elapsed by remember { mutableStateOf(Duration.ZERO) }
    val currentState = state

    // Lógica del temporizador
    if (currentState is FastingState.Active) {
        LaunchedEffect(currentState) {
            while (true) {
                elapsed = Duration.between(currentState.startTime, LocalTime.now())
                delay(1000)
            }
        }
    } else if (currentState is FastingState.Finished) {
        elapsed = Duration.between(currentState.startTime, currentState.endTime)
    }

    val progress = (elapsed.seconds.toFloat() / (type.hours * 3600)).coerceIn(0f, 1f)
    val animatedProgress by animateFloatAsState(targetValue = progress, animationSpec = tween(1000))

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 24.dp)
            .shadow(12.dp, RoundedCornerShape(28.dp)),
        shape = RoundedCornerShape(28.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White)
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.padding(vertical = 24.dp)) {
            // Círculo de progreso
            Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(bottom = 24.dp)) {
                Canvas(modifier = Modifier.size(220.dp)) {
                    // Fondo del arco
                    drawArc(Color(0xFFF0F0F0), -90f, 360f, false, style = Stroke(25f, cap = StrokeCap.Round))
                    // Arco de progreso
                    drawArc(rabGradient, -90f, 360 * animatedProgress, false, style = Stroke(25f, cap = StrokeCap.Round))
                }
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    if (state is FastingState.NotStarted) {
                        Icon(Icons.Default.Timer, "Listo", tint = TextGray, modifier = Modifier.size(48.dp))
                        Spacer(modifier = Modifier.height(8.dp))
                        Text("Iniciar", fontSize = 28.sp, fontWeight = FontWeight.Bold, color = TextDark)
                    } else {
                        val hours = elapsed.toHours()
                        val minutes = elapsed.toMinutes() % 60
                        val seconds = elapsed.seconds % 60

                        Text(
                            text = String.format("%02d:%02d:%02d", hours, minutes, seconds),
                            fontSize = 36.sp,
                            fontWeight = FontWeight.Black,
                            color = TextDark
                        )
                        Text("Meta: ${type.hours} horas", fontSize = 14.sp, color = TextGray)
                    }
                }
            }

            // Datos Clave
            Row(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("🔥 Calorías", fontSize = 12.sp, color = TextGray)
                    Text("$calories kcal", fontWeight = FontWeight.Bold, color = RabCarrot, fontSize = 16.sp)
                }
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("🎯 Objetivo", fontSize = 12.sp, color = TextGray)
                    Text("${(progress * 100).toInt()}%", fontWeight = FontWeight.Bold, color = RabGreen, fontSize = 16.sp)
                }
            }

            Spacer(modifier = Modifier.height(20.dp))
            FastingSummary(state = state, type = type)
            Spacer(modifier = Modifier.height(24.dp))

            // Botón de Acción
            FastingActions(state, onStateChange)
        }
    }
}

@Composable
fun FastingTypeSelection(
    selected: FastingType,
    enabled: Boolean = true,
    onSelect: (FastingType) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .alpha(if (enabled) 1f else 0.6f)
            .background(Color(0xFFEEEEEE), RoundedCornerShape(50))
            .padding(4.dp),
        horizontalArrangement = Arrangement.SpaceEvenly
    ) {
        FastingType.values().forEach { type ->
            Box(
                modifier = Modifier
                    .weight(1f)
                    .clip(RoundedCornerShape(50))
                    .background(if (selected == type) Color.White else Color.Transparent)
                    .clickable(enabled = enabled) { onSelect(type) }
                    .padding(vertical = 12.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(type.title, fontWeight = FontWeight.Bold, color = if (selected == type) RabGreen else TextGray)
            }
        }
    }
}

@Composable
fun FastingSummary(state: FastingState, type: FastingType) {
    val formatter = DateTimeFormatter.ofPattern("hh:mm a")
    val (startTime, endTime) = when (state) {
        is FastingState.Active -> state.startTime to state.startTime.plusHours(type.hours)
        is FastingState.Finished -> state.startTime to state.endTime
        is FastingState.NotStarted -> null to null
    }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp)
            .background(ScreenBackgroundColor, RoundedCornerShape(16.dp))
            .padding(vertical = 12.dp),
        horizontalArrangement = Arrangement.SpaceEvenly
    ) {
        SummaryColumn(
            icon = Icons.Default.PlayCircleOutline,
            label = "Inicio",
            time = startTime?.format(formatter) ?: "--:--",
            color = Color(0xFF4CAF50)
        )
        // Divisor vertical
        Box(modifier = Modifier.width(1.dp).height(40.dp).background(Color.LightGray))

        SummaryColumn(
            icon = Icons.Default.Flag, // Icono cambiado para meta/fin
            label = "Meta/Fin",
            time = endTime?.format(formatter) ?: "--:--",
            color = RabCarrot
        )
    }
}

@Composable
private fun SummaryColumn(icon: ImageVector, label: String, time: String, color: Color) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Icon(icon, contentDescription = label, tint = color, modifier = Modifier.size(24.dp))
        Spacer(Modifier.height(4.dp))
        Text(time, fontSize = 16.sp, fontWeight = FontWeight.Bold, color = TextDark)
        Text(label, fontWeight = FontWeight.Medium, color = TextGray, fontSize = 12.sp)
    }
}
@Composable
fun FastingActions(state: FastingState, onStateChange: (FastingState) -> Unit) {
    val currentState = state
    when (currentState) {
        is FastingState.NotStarted -> {
            Button(
                onClick = { onStateChange(FastingState.Active(LocalTime.now())) },
                modifier = Modifier
                    .height(54.dp)
                    .fillMaxWidth(0.9f),
                colors = ButtonDefaults.buttonColors(
                    containerColor = RabGreen,
                    contentColor = Color.White // Forzamos texto e iconos a blanco
                ),
                elevation = ButtonDefaults.buttonElevation(8.dp),
                shape = RoundedCornerShape(50)
            ) {
                Icon(Icons.Default.PlayArrow, "Iniciar", tint = Color.White)
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "COMENZAR AYUNO",
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp
                )
            }
        }
        is FastingState.Active -> {
            Button(
                onClick = { onStateChange(FastingState.Finished(currentState.startTime, LocalTime.now())) },
                modifier = Modifier
                    .height(54.dp)
                    .fillMaxWidth(0.9f),
                colors = ButtonDefaults.buttonColors(
                    containerColor = RabCarrot,
                    contentColor = Color.White // Forzamos texto e iconos a blanco
                ),
                elevation = ButtonDefaults.buttonElevation(8.dp),
                shape = RoundedCornerShape(50)
            ) {
                Icon(Icons.Default.Stop, "Finalizar", tint = Color.White)
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "FINALIZAR AHORA",
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp
                )
            }
        }
        is FastingState.Finished -> {
            OutlinedButton(
                onClick = { onStateChange(FastingState.NotStarted) },
                modifier = Modifier
                    .height(54.dp)
                    .fillMaxWidth(0.9f),
                shape = RoundedCornerShape(50),
                border = BorderStroke(1.5.dp, TextGray.copy(alpha = 0.5f)),
                colors = ButtonDefaults.outlinedButtonColors(
                    contentColor = TextGray // Mantenemos el gris para el estado finalizado
                )
            ) {
                Icon(Icons.Default.Refresh, "Reiniciar", tint = TextGray)
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "REGISTRAR OTRO",
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp
                )
            }
        }
    }
}