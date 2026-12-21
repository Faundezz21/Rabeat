package com.cfdevelopment.RabEat.ui.screens

import androidx.compose.ui.window.DialogProperties
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.rememberScrollState
import androidx.compose.ui.draw.shadow
import androidx.compose.foundation.border
import androidx.compose.animation.*
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.animation.core.*
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForwardIos
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.SelfImprovement
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.text.input.ImeAction
import coil.compose.AsyncImage
import com.cfdevelopment.RabEat.R
import com.cfdevelopment.RabEat.data.WorkoutRepository
import com.cfdevelopment.RabEat.data.WorkoutPlan
import com.cfdevelopment.RabEat.ui.components.RabNumberPickerSheet
import com.cfdevelopment.RabEat.ui.components.AnimatedRabLogo
import com.cfdevelopment.RabEat.ui.theme.TextDark
import com.cfdevelopment.RabEat.ui.theme.TextGray
import com.cfdevelopment.RabEat.ui.theme.RabCarrot
import com.cfdevelopment.RabEat.ui.theme.RabGreen
import com.cfdevelopment.RabEat.ui.viewmodel.AiWorkoutSuggestion
import com.cfdevelopment.RabEat.ui.viewmodel.DetailedWorkoutPlan // Asegúrate que este import exista
import com.cfdevelopment.RabEat.ui.viewmodel.WorkoutExerciseDetail
import com.cfdevelopment.RabEat.ui.viewmodel.OnboardingViewModel
import com.cfdevelopment.RabEat.data.WorkoutLogEntry
import kotlinx.coroutines.delay

private val ScreenBackgroundColor = Color(0xFFF5F7FA)

@Composable
fun WorkoutScreen(
    @OptIn(ExperimentalMaterial3Api::class)
    viewModel: OnboardingViewModel,
    onProfileClick: () -> Unit,
    onAddWorkout: () -> Unit,
    onWorkoutClick: (String) -> Unit
) {
    val scrollState = rememberScrollState()
    val workouts = WorkoutRepository.workoutPlans
    val aiSuggestions by viewModel.aiWorkoutSuggestions.collectAsState()
    val weeklySchedule by viewModel.weeklySchedule.collectAsState()
    // --- ESTADO LOCAL ---
    var showEditGoalDialog by remember { mutableStateOf(false) }
    var showInfoDialog by remember { mutableStateOf(false) }
    var showHistoryDialog by remember { mutableStateOf(false) }
    var isMicListening by remember { mutableStateOf(false) }
    // --- DATOS DE PROGRESO ---
    val caloriesBurnedToday = viewModel.totalCaloriesBurned
    val calorieGoal = viewModel.workoutCalorieGoal

    // Calculamos las restantes (que no baje de 0)
    val remainingCalories = (calorieGoal - caloriesBurnedToday).coerceAtLeast(0)

    val progress = if (calorieGoal > 0) caloriesBurnedToday.toFloat() / calorieGoal else 0f

    // Animación suave del progreso de la barra
    val animatedProgress by animateFloatAsState(
        targetValue = progress.coerceIn(0f, 1f),
        animationSpec = tween(durationMillis = 1000),
        label = "workoutProgress"
    )
    val startListening = rememberSpeechInput(
        onInputChanged = { resultText ->
            viewModel.aiCoachChatInput = resultText // Actualiza el texto en tiempo real
        },
        onListeningStateChanged = { listening ->
            isMicListening = listening // Para animar el botón si quisieras
        }
    )
    // --- DIÁLOGOS ---
    
    if (showEditGoalDialog) {
        RabNumberPickerSheet(
            title = "Meta de Calorías",
            options = (100..2000 step 50).toList(),
            initialValue = calorieGoal,
            unit = "kcal",
            onDismiss = { showEditGoalDialog = false },
            onValueSelected = { viewModel.updateWorkoutGoal(it); showEditGoalDialog = false }
        )
    }
    if (viewModel.showFinishedDialog) {
        WorkoutFinishedDialog(
            calories = viewModel.caloriesBurnedCurrentSession.toInt(),
            duration = formatTime(viewModel.sessionTimer),
            onDismiss = { viewModel.showFinishedDialog = false }
        )
    }
    if (showInfoDialog) {
        ActiveCaloriesInfoDialog(onDismiss = { showInfoDialog = false })
    }

    if (showHistoryDialog) {
        HistorySummaryDialog(
            logs = viewModel.workoutLogs,
            totalBurned = caloriesBurnedToday,
            onDeleteLog = { viewModel.removeWorkoutLog(it) },
            onDismiss = { showHistoryDialog = false }
        )
    }

    // Hoja de detalles para el plan de IA
    if (viewModel.showDetailedPlanSheet) {
        DetailedWorkoutPlanSheet(
            viewModel = viewModel,
            plan = viewModel.detailedWorkoutPlan.collectAsState().value,
            isLoading = viewModel.isGeneratingPlan,
            onDismiss = { viewModel.dismissDetailedPlanSheet() }
        )
    }

    // Diálogo para chatear con el Coach AI
// Diálogo para chatear con el Coach AI
    if (viewModel.showAiCoachChat) {
        AiCoachChatDialog(
            text = viewModel.aiCoachChatInput,
            isListening = isMicListening, // <--- 2. CONECTA EL ESTADO AQUÍ
            onTextChange = { viewModel.aiCoachChatInput = it },
            onSend = { viewModel.generateWorkoutFromText(viewModel.aiCoachChatInput) },
            onMicClick = {
                startListening()
            },
            onDismiss = { viewModel.showAiCoachChat = false }
        )
    }
    if (viewModel.showAiCoachChat) {
        AiCoachChatDialog(
            text = viewModel.aiCoachChatInput,
            isListening = isMicListening, // <--- 2. CONECTA EL ESTADO AQUÍ
            onTextChange = { viewModel.aiCoachChatInput = it },
            onSend = { viewModel.generateWorkoutFromText(viewModel.aiCoachChatInput) },
            onMicClick = {
                startListening()
            },
            onDismiss = { viewModel.showAiCoachChat = false }
        )
    }
// 1. Mostrar el Modal de Sesión si está activo
    if (viewModel.isWorkoutSessionActive) {
        WorkoutSessionDialog(viewModel = viewModel)
    }
// --- PANTALLA PRINCIPAL ---
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(ScreenBackgroundColor)
    ) {
        // 1. FONDO DEGRADADO (HEADER)
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(550.dp) // Altura del fondo verde
                .background(Brush.verticalGradient(listOf(RabGreen, RabCarrot)))
        )

        // 2. CONTENIDO SCROLLABLE
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(scrollState)
        ) {
            // --- HEADER (Logo, Calorías, Botón Editar) ---
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 50.dp, start = 24.dp, end = 24.dp, bottom = 30.dp), // Bottom padding ajustado
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // ... (Mantén el Top Bar, Círculo de Calorías y Botón Editar igual que antes) ...

                // Top Bar
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.rablog),
                        contentDescription = "RabEat Logo",
                        modifier = Modifier.height(88.dp),
                        contentScale = ContentScale.Fit
                    )
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Spacer(modifier = Modifier.width(12.dp))
                        ProfileAvatar(viewModel.photoUri, viewModel.userName, onProfileClick)
                    }
                }

                Spacer(modifier = Modifier.height(30.dp))

                // Círculo de Calorías
                Box(contentAlignment = Alignment.Center) {
                    CircularProgressBar(percentage = animatedProgress, radius = 120.dp, color = Color.White, strokeWidth = 8.dp)
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text("Restantes", color = Color.White, fontSize = 16.sp)
                            Spacer(modifier = Modifier.width(6.dp))
                            Icon(Icons.Outlined.Info, "Info", tint = Color.White, modifier = Modifier.size(20.dp).clickable { showInfoDialog = true })
                        }
                        Text("$remainingCalories", color = Color.White, fontSize = 68.sp, fontWeight = FontWeight.Bold, letterSpacing = (-1).sp, lineHeight = 70.sp)
                        Text("Ver Resumen", color = Color.White.copy(0.9f), fontSize = 14.sp, fontWeight = FontWeight.Medium, modifier = Modifier.clickable { showHistoryDialog = true }.padding(8.dp))
                    }
                }

                Spacer(modifier = Modifier.height(30.dp))

                // Botón Editar Meta
                Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                    Surface(
                        onClick = { showEditGoalDialog = true },
                        color = Color.White.copy(alpha = 0.2f),
                        shape = RoundedCornerShape(50),
                        border = BorderStroke(1.dp, Color.White.copy(alpha = 0.3f))
                    ) {
                        Row(modifier = Modifier.padding(horizontal = 20.dp, vertical = 10.dp), verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Rounded.Edit, null, tint = Color.White, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Editar Meta", color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
                        }
                    }
                }
            }

            // --- AQUÍ COMIENZA LA HOJA BLANCA QUE CUBRE TODO ---
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(topStart = 40.dp, topEnd = 40.dp),
                color = ScreenBackgroundColor,
                shadowElevation = 0.dp
            ) {
                Column(
                    modifier = Modifier.padding(top = 30.dp, bottom = 100.dp, start = 24.dp, end = 24.dp)
                ) {

                    // 1. CALENDARIO (Ahora integrado aquí)
                    WeeklyScheduleSection(
                        viewModel = viewModel, // <--- Pasa el viewModel aquí
                        schedule = weeklySchedule,
                        onRemove = { dayIndex -> viewModel.removeRoutineFromDay(dayIndex) },
                        onStart = { plan -> viewModel.startWorkoutSession(plan) }
                    )

                    Spacer(modifier = Modifier.height(32.dp))

                    // 2. CHAT CON EL COACH
                    AiCoachChatCard(onClick = { viewModel.showAiCoachChat = true })

                    Spacer(modifier = Modifier.height(32.dp))

                    // 3. SUGERENCIAS DE IA
                    if (aiSuggestions.isNotEmpty()) {
                        Text("Sugerencias de la IA", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold, color = TextDark)
                        Spacer(modifier = Modifier.height(16.dp))
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                            items(aiSuggestions) { suggestion ->
                                AiWorkoutSuggestionCard(suggestion) { viewModel.generateWorkoutDetails(suggestion) }
                            }
                        }
                        Spacer(modifier = Modifier.height(32.dp))
                    }

                    // 4. CATÁLOGO
                    Text("Catálogo de Rutinas", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold, color = TextDark)
                    Spacer(modifier = Modifier.height(16.dp))
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        workouts.forEach { workout ->
                            RichWorkoutCard(workout) { onWorkoutClick(workout.name) }
                        }
                    }
                }
            }
        }

        // 4. FAB (Botón Agregar) - Se mantiene igual
        FloatingActionButton(
            onClick = onAddWorkout,
            modifier = Modifier.align(Alignment.BottomEnd).padding(24.dp).size(64.dp),
            containerColor = RabGreen, contentColor = Color.White, shape = CircleShape,
            elevation = FloatingActionButtonDefaults.elevation(6.dp)
        ) {
            Icon(Icons.Default.Add, "Crear", modifier = Modifier.size(32.dp))
        }

        // Pantalla de carga
        AnimatedVisibility(visible = viewModel.isGeneratingPlan, enter = fadeIn(), exit = fadeOut()) {
            AiWorkoutLoadingView()
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DetailedWorkoutPlanSheet(
    viewModel: OnboardingViewModel,
    plan: DetailedWorkoutPlan?,
    isLoading: Boolean,
    onDismiss: () -> Unit
) {
    val context = androidx.compose.ui.platform.LocalContext.current

    // Estado para el selector de día (0 = Lunes, etc.)
    var selectedDayIndex by remember { mutableIntStateOf(0) }
    val daysOfWeek = listOf("L", "M", "M", "J", "V", "S", "D")

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
        containerColor = Color.White,
        shape = RoundedCornerShape(topStart = 32.dp, topEnd = 32.dp),
        modifier = Modifier.fillMaxHeight(0.9f) // Ocupa el 90% de la pantalla para dar espacio
    ) {
        // --- CASO 1: CARGANDO ---
        if (isLoading) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .fillMaxHeight(), // Usa todo el espacio disponible
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    // Animación de pulsación para el Coach
                    val infiniteTransition = rememberInfiniteTransition(label = "loading")
                    val scale by infiniteTransition.animateFloat(
                        initialValue = 1f,
                        targetValue = 1.1f,
                        animationSpec = infiniteRepeatable(
                            animation = tween(800, easing = FastOutSlowInEasing),
                            repeatMode = RepeatMode.Reverse
                        ),
                        label = "scale"
                    )

                    // Imagen del Coach
                    Image(
                        painter = painterResource(id = R.drawable.rabeatcoach),
                        contentDescription = "Cargando",
                        modifier = Modifier
                            .size(120.dp)
                            .scale(scale)
                    )

                    Spacer(modifier = Modifier.height(32.dp))

                    CircularProgressIndicator(
                        color = RabGreen,
                        strokeWidth = 4.dp,
                        modifier = Modifier.size(40.dp)
                    )

                    Spacer(modifier = Modifier.height(24.dp))

                    Text(
                        "Coach AI está diseñando tu plan...",
                        color = TextGray,
                        fontWeight = FontWeight.Medium,
                        fontSize = 16.sp
                    )
                }
            }
        }
        // --- CASO 2: PLAN LISTO ---
        else if (plan != null) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 24.dp)
            ) {
                // 1. Header con Coach y Título
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 16.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        // Imagen Coach en Círculo con Sombra
                        Box(
                            modifier = Modifier
                                .size(80.dp)
                                .shadow(8.dp, CircleShape)
                                .clip(CircleShape)
                                .background(Color.White)
                                .border(2.dp, RabGreen.copy(alpha = 0.2f), CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Image(
                                painter = painterResource(id = R.drawable.rabeatcoach),
                                contentDescription = "Coach AI",
                                modifier = Modifier.size(65.dp),
                                contentScale = ContentScale.Fit
                            )
                        }

                        Spacer(modifier = Modifier.height(16.dp))

                        Text(
                            text = plan.planName,
                            style = MaterialTheme.typography.headlineSmall,
                            fontWeight = FontWeight.Black,
                            textAlign = TextAlign.Center,
                            color = TextDark,
                            maxLines = 2,
                            lineHeight = 32.sp
                        )

                        Spacer(modifier = Modifier.height(8.dp))

                        // Badge de Calorías
                        Surface(
                            color = RabCarrot.copy(alpha = 0.1f),
                            shape = RoundedCornerShape(50),
                            border = BorderStroke(1.dp, RabCarrot.copy(alpha = 0.3f))
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(Icons.Default.LocalFireDepartment, null, tint = RabCarrot, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    "${plan.estimatedCalories} kcal estimadas",
                                    color = RabCarrot,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 14.sp
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(24.dp))

                // 2. Consejo del Coach
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(RabGreen.copy(alpha = 0.1f), RoundedCornerShape(16.dp))
                        .padding(16.dp)
                ) {
                    Row(verticalAlignment = Alignment.Top) {
                        Text("💡", fontSize = 20.sp)
                        Spacer(modifier = Modifier.width(12.dp))
                        Text(
                            text = plan.coachTip,
                            fontSize = 14.sp,
                            color = TextDark,
                            lineHeight = 20.sp,
                            fontStyle = androidx.compose.ui.text.font.FontStyle.Italic
                        )
                    }
                }

                Spacer(modifier = Modifier.height(24.dp))

                // 3. Lista de Ejercicios (Scrollable)
                Text(
                    "TU CIRCUITO:",
                    fontWeight = FontWeight.Bold,
                    color = TextGray,
                    fontSize = 12.sp,
                    letterSpacing = 1.sp
                )
                Spacer(modifier = Modifier.height(8.dp))

                // LazyColumn con weight(1f) es CRUCIAL para que el scroll funcione dentro del Column
                LazyColumn(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    contentPadding = PaddingValues(bottom = 16.dp)
                ) {
                    items(plan.exercises) { exercise ->
                        PremiumExerciseRow(exercise)
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                // 4. Selector de Día (Para Guardar)
                Text(
                    "📅 Programar para:",
                    fontWeight = FontWeight.Bold,
                    color = TextDark,
                    fontSize = 14.sp
                )
                Spacer(modifier = Modifier.height(12.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    daysOfWeek.forEachIndexed { index, day ->
                        val isSelected = selectedDayIndex == index
                        val bgColor = if (isSelected) RabGreen else Color(0xFFF5F5F5)
                        val txtColor = if (isSelected) Color.White else TextGray

                        Box(
                            modifier = Modifier
                                .size(42.dp)
                                .clip(CircleShape)
                                .background(bgColor)
                                .clickable { selectedDayIndex = index },
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = day,
                                fontWeight = FontWeight.Bold,
                                color = txtColor,
                                fontSize = 14.sp
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(24.dp))

                // 5. Botones de Acción
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 32.dp),
                    horizontalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    // Botón Guardar
                    OutlinedButton(
                        onClick = {
                            viewModel.saveRoutineToDay(plan, selectedDayIndex)
                            android.widget.Toast.makeText(context, "Guardado para el ${daysOfWeek[selectedDayIndex]}", android.widget.Toast.LENGTH_SHORT).show()
                            onDismiss()
                        },
                        modifier = Modifier
                            .weight(1f)
                            .height(54.dp),
                        shape = RoundedCornerShape(16.dp),
                        border = BorderStroke(1.5.dp, RabGreen),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = RabGreen)
                    ) {
                        Text("Guardar", fontWeight = FontWeight.Bold)
                    }

                    // Botón Empezar
                    Button(
                        onClick = {
                            viewModel.startWorkoutSession(plan)
                            onDismiss()
                        },
                        modifier = Modifier
                            .weight(1.5f)
                            .height(54.dp)
                            .shadow(8.dp, RoundedCornerShape(16.dp)),
                        shape = RoundedCornerShape(16.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = RabGreen)
                    ) {
                        Text("¡Empezar Ahora!", fontWeight = FontWeight.Bold, fontSize = 16.sp,color = Color.White)
                    }
                }
            }
        }
        // --- CASO 3: ERROR ---
        else {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(300.dp),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(Icons.Default.ErrorOutline, null, tint = RabCarrot, modifier = Modifier.size(48.dp))
                    Spacer(modifier = Modifier.height(16.dp))
                    Text("No se pudo generar el plan", color = TextGray)
                    Spacer(modifier = Modifier.height(16.dp))
                    Button(onClick = onDismiss, colors = ButtonDefaults.buttonColors(containerColor = TextDark)) {
                        Text("Cerrar")
                    }
                }
            }
        }
    }
}

// --- COMPONENTE AUXILIAR (Asegúrate de tener solo uno en tu archivo) ---
@Composable
fun PremiumExerciseRow(exercise: com.cfdevelopment.RabEat.ui.viewmodel.WorkoutExerciseDetail) {
    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0xFFF8F9FA)),
        border = BorderStroke(1.dp, Color(0xFFEEEEEE)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(Color.White)
                    .border(1.dp, Color(0xFFEEEEEE), RoundedCornerShape(12.dp)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.FitnessCenter,
                    contentDescription = null,
                    tint = RabGreen
                )
            }

            Spacer(modifier = Modifier.width(16.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = exercise.name,
                    fontWeight = FontWeight.Bold,
                    color = TextDark,
                    fontSize = 15.sp,
                    maxLines = 2,
                    lineHeight = 20.sp
                )
                Spacer(modifier = Modifier.height(4.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        "${exercise.sets} series",
                        fontSize = 12.sp,
                        color = TextDark,
                        fontWeight = FontWeight.SemiBold
                    )
                    Text(" • ", color = TextGray, fontSize = 12.sp)
                    Text(
                        "${exercise.reps} reps",
                        fontSize = 12.sp,
                        color = TextGray
                    )
                }
            }
        }
    }
}
@Composable
fun AiWorkoutLoadingView() {
    val infiniteTransition = rememberInfiniteTransition(label = "ai_loading")

    // Animación de rotación
    val rotation by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(2000, easing = LinearEasing)
        ), label = "rotation"
    )

    // Animación de respiración
    val scale by infiniteTransition.animateFloat(
        initialValue = 1f,
        targetValue = 1.15f,
        animationSpec = infiniteRepeatable(
            animation = tween(1000, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ), label = "breathing"
    )

    val loadingTexts = listOf(
        "Analizando tu solicitud...",
        "Calculando gasto calórico...",
        "Seleccionando mejores ejercicios...",
        "Estructurando descansos...",
        "Finalizando tu plan personalizado..."
    )
    var currentTextIndex by remember { mutableIntStateOf(0) }

    LaunchedEffect(Unit) {
        while (true) {
            delay(2000)
            currentTextIndex = (currentTextIndex + 1) % loadingTexts.size
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.White.copy(alpha = 0.95f))
            .clickable(enabled = false, onClick = {}),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier.size(200.dp)
            ) {
                // Anillos decorativos
                Canvas(modifier = Modifier.fillMaxSize()) {
                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(RabGreen.copy(alpha = 0.1f), Color.Transparent)
                        ),
                        radius = size.minDimension / 1.5f * scale
                    )
                }

                // Anillo de carga giratorio
                Canvas(modifier = Modifier.size(160.dp).rotate(rotation)) {
                    val strokeWidth = 4.dp.toPx()
                    drawArc(
                        color = RabGreen,
                        startAngle = 0f,
                        sweepAngle = 270f,
                        useCenter = false,
                        style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
                    )
                    drawArc(
                        color = RabCarrot,
                        startAngle = 280f,
                        sweepAngle = 60f,
                        useCenter = false,
                        style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
                    )
                }

                // Imagen Central (Logo) - CORREGIDO AQUÍ (shadow estándar)
                Box(
                    modifier = Modifier
                        .size(110.dp)
                        .scale(scale)
                        .shadow(15.dp, CircleShape) // Sin spotColor para evitar el error
                        .clip(CircleShape)
                        .background(Color.White)
                        .padding(15.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.img_exercise),
                        contentDescription = "Cargando",
                        modifier = Modifier.fillMaxSize(),
                        contentScale = ContentScale.Fit
                    )
                }
            }

            Spacer(modifier = Modifier.height(32.dp))

            // Texto animado
            AnimatedContent(
                targetState = loadingTexts[currentTextIndex],
                transitionSpec = {
                    fadeIn(animationSpec = tween(600)) togetherWith fadeOut(animationSpec = tween(600))
                },
                label = "text_transition"
            ) { targetText ->
                Text(
                    text = targetText,
                    color = TextDark,
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(horizontal = 32.dp)
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            LinearProgressIndicator(
                modifier = Modifier.width(120.dp).height(4.dp).clip(RoundedCornerShape(4.dp)),
                color = RabCarrot,
                trackColor = Color(0xFFEEEEEE)
            )
        }
    }
}
@Composable
fun AiCoachChatCard(onClick: () -> Unit) {
    // Definimos colores Premium (Dorado y Negro/Gris)
    val premiumGradient = Brush.horizontalGradient(
        colors = listOf(Color(0xFF232526), Color(0xFF414345))
    )
    val goldBrush = Brush.linearGradient(
        colors = listOf(Color(0xFFFFD700), Color(0xFFFFA500))
    )

    Card(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        // Borde Dorado
        border = BorderStroke(1.dp, goldBrush),
        elevation = CardDefaults.cardElevation(8.dp)
    ) {
        Box(
            modifier = Modifier
                .background(premiumGradient)
                .padding(20.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                // Icono con borde dorado
                Box(
                    modifier = Modifier
                        .size(50.dp)
                        .border(1.dp, goldBrush, CircleShape)
                        .padding(4.dp) // Espacio entre borde e imagen
                        .clip(CircleShape)
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.asistente),
                        contentDescription = "RabEat AI Coach",
                        modifier = Modifier.fillMaxSize(),
                        contentScale = ContentScale.Crop
                    )
                }

                Spacer(modifier = Modifier.width(16.dp))

                Column(modifier = Modifier.weight(1f)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            "Coach AI",
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFFFFD700), // Texto Dorado
                            fontSize = 12.sp
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Icon(Icons.Default.Star, null, tint = Color(0xFFFFD700), modifier = Modifier.size(12.dp))
                    }
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        "Pide tu Rutina Premium",
                        fontWeight = FontWeight.Bold,
                        color = Color.White,
                        fontSize = 17.sp
                    )
                    Text(
                        "Ej: 'Rutina híbrida de fuerza'",
                        color = Color.White.copy(alpha = 0.7f),
                        fontSize = 13.sp
                    )
                }

                Icon(
                    Icons.AutoMirrored.Filled.ArrowForwardIos,
                    null,
                    tint = Color(0xFFFFD700), // Flecha Dorada
                    modifier = Modifier.size(16.dp)
                )
            }
        }
    }
}
@Composable
fun AiCoachChatDialog(
    text: String,
    onTextChange: (String) -> Unit,
    isListening: Boolean, // <--- 1. AGREGA ESTO AQUÍ
    onSend: () -> Unit,
    onMicClick: () -> Unit,
    onDismiss: () -> Unit
) {
    // --- ANIMACIÓN DE IA (RESPIRACIÓN) ---
    val infiniteTransition = rememberInfiniteTransition(label = "ai_breathing")
    val scale by infiniteTransition.animateFloat(
        initialValue = 1f,
        targetValue = 1.05f,
        animationSpec = infiniteRepeatable(
            animation = tween(2000, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "scale"
    )

    val premiumDark = Color(0xFF1A1C1E)
    val premiumSurface = Color(0xFF2B2E33)

    Dialog(onDismissRequest = onDismiss) {
        Card(
            shape = RoundedCornerShape(32.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            elevation = CardDefaults.cardElevation(24.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column {
                // --- 1. HEADER TECH/PREMIUM ---
                Box(modifier = Modifier.fillMaxWidth().height(160.dp)) {
                    // Fondo Oscuro
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(Brush.verticalGradient(listOf(premiumDark, premiumSurface)))
                    ) {
                        Canvas(modifier = Modifier.fillMaxSize()) {
                            drawCircle(color = RabGreen.copy(alpha = 0.05f), center = Offset(size.width, 0f), radius = 200f)
                            drawCircle(color = RabGreen.copy(alpha = 0.05f), center = Offset(0f, size.height), radius = 150f)
                        }
                    }

                    // Botón Cerrar
                    IconButton(
                        onClick = onDismiss,
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .padding(12.dp)
                            .background(Color.White.copy(0.1f), CircleShape)
                            .size(32.dp)
                    ) {
                        Icon(Icons.Default.Close, "Cerrar", tint = Color.White, modifier = Modifier.size(16.dp))
                    }

                    // Título
                    Column(
                        modifier = Modifier.align(Alignment.TopCenter).padding(top = 20.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text("RABEAT INTELLIGENCE", color = RabGreen, fontSize = 10.sp, fontWeight = FontWeight.Bold, letterSpacing = 2.sp)
                    }

                    // --- IMAGEN DEL COACH ---
                    Box(modifier = Modifier.align(Alignment.BottomCenter).offset(y = 40.dp).scale(scale)) {
                        Box(modifier = Modifier.size(110.dp).shadow(25.dp, CircleShape, spotColor = RabGreen).background(Color.Transparent, CircleShape))
                        Box(modifier = Modifier.size(110.dp).clip(CircleShape).background(Color.White).border(3.dp, RabGreen, CircleShape).padding(4.dp)) {
                            Image(painter = painterResource(id = R.drawable.rabeatcoach), contentDescription = "Coach AI", modifier = Modifier.fillMaxSize().clip(CircleShape), contentScale = ContentScale.Crop)
                        }
                        Box(modifier = Modifier.align(Alignment.BottomEnd).padding(8.dp).size(20.dp).background(Color.White, CircleShape).padding(3.dp).background(RabGreen, CircleShape).border(2.dp, Color.White, CircleShape))
                    }
                }

                // --- 2. CONTENIDO ---
                Column(
                    modifier = Modifier.padding(top = 55.dp, start = 24.dp, end = 24.dp, bottom = 32.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text("Escuchando...", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold, color = TextDark)
                    Spacer(modifier = Modifier.height(8.dp))
                    Text("Puedes escribir o usar el micrófono para decirme qué necesitas entrenar hoy.", textAlign = TextAlign.Center, color = TextGray, fontSize = 14.sp, lineHeight = 22.sp)
                    Spacer(modifier = Modifier.height(24.dp))

                    // --- 3. INPUT BAR ---
                    Card(
                        shape = RoundedCornerShape(24.dp),
                        elevation = CardDefaults.cardElevation(6.dp),
                        colors = CardDefaults.cardColors(containerColor = Color(0xFFF8F9FA)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(start = 16.dp, end = 8.dp, top = 8.dp, bottom = 8.dp).heightIn(min = 56.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(modifier = Modifier.weight(1f)) {
                                if (text.isEmpty()) {
                                    Text("Ej: 'Quiero sudar la camiseta'", color = TextGray.copy(alpha = 0.5f), fontSize = 15.sp)
                                }
                                androidx.compose.foundation.text.BasicTextField(
                                    value = text,
                                    onValueChange = onTextChange,
                                    textStyle = androidx.compose.ui.text.TextStyle(color = TextDark, fontSize = 16.sp, fontWeight = FontWeight.Medium),
                                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Send),
                                    keyboardActions = KeyboardActions(onSend = { if(text.isNotBlank()) onSend() }),
                                    modifier = Modifier.fillMaxWidth()
                                )
                            }
                            Spacer(modifier = Modifier.width(8.dp))

                            // --- BOTÓN MICRÓFONO CORREGIDO ---
                            val micColor = if (isListening) RabCarrot else if (text.isEmpty()) TextDark else TextGray.copy(0.6f)
                            val micScale by animateFloatAsState(if (isListening) 1.2f else 1f) // Pequeño efecto de latido

                            IconButton(
                                onClick = onMicClick,
                                modifier = Modifier
                                    .scale(micScale) // Animación
                                    .size(40.dp)
                                    .background(if (isListening) RabCarrot.copy(0.1f) else Color.Transparent, CircleShape)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Mic,
                                    contentDescription = "Hablar",
                                    tint = micColor,
                                    modifier = Modifier.size(24.dp)
                                )
                            }
                            Spacer(modifier = Modifier.width(4.dp))

                            // Botón Enviar
                            val sendColor = if(text.isNotBlank()) RabGreen else Color.LightGray.copy(0.3f)
                            Surface(
                                onClick = { if(text.isNotBlank()) onSend() },
                                shape = CircleShape,
                                color = sendColor,
                                modifier = Modifier.size(44.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(Icons.AutoMirrored.Filled.Send, "Enviar", tint = Color.White, modifier = Modifier.size(20.dp).offset(x = (-1).dp))
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
@Composable
fun AiWorkoutSuggestionCard(
    suggestion: AiWorkoutSuggestion,
    onClick: () -> Unit
) {
    // Colores más sobrios/elegantes
    val accentColor = when (suggestion.type) {
        "Cardio" -> Color(0xFFFF7043) // Naranja quemado
        "Fuerza" -> Color(0xFF26A69A) // Verde azulado
        "Flexibilidad" -> Color(0xFF5C6BC0) // Índigo suave
        else -> Color(0xFF78909C)
    }

    Card(
        onClick = onClick,
        modifier = Modifier.width(280.dp),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(2.dp), // Elevación sutil
        border = BorderStroke(0.5.dp, Color.LightGray.copy(alpha = 0.5f))
    ) {
        Column(modifier = Modifier.padding(20.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Chip de Tipo (Pill)
                Surface(
                    color = accentColor.copy(alpha = 0.1f),
                    shape = RoundedCornerShape(50),
                    modifier = Modifier.height(24.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = suggestion.type.uppercase(),
                            color = accentColor,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 1.sp
                        )
                    }
                }

                // Duración con icono
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Rounded.Timer, null, tint = TextGray, modifier = Modifier.size(14.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(suggestion.duration, fontSize = 12.sp, color = TextGray, fontWeight = FontWeight.Medium)
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            Text(
                suggestion.name,
                fontWeight = FontWeight.Bold,
                fontSize = 18.sp,
                color = TextDark,
                maxLines = 1
            )

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                suggestion.description,
                fontSize = 14.sp,
                color = TextGray.copy(alpha = 0.9f),
                lineHeight = 20.sp,
                maxLines = 2
            )
        }
    }
}

@Composable
fun ExerciseDetailRow(exercise: WorkoutExerciseDetail) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(Color(0xFFF5F7FA), RoundedCornerShape(12.dp))
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(Modifier.weight(1f)) {
            Text(exercise.name, fontWeight = FontWeight.SemiBold, color = TextDark)
            Text(
                "${exercise.sets} series x ${exercise.reps} reps • ${exercise.rest} descanso",
                fontSize = 12.sp,
                color = TextGray
            )
        }
    }
}

// --- COMPONENTE CÍRCULO PROGRESIVO ---
@Composable
fun CircularProgressBar(
    percentage: Float,
    radius: Dp,
    color: Color,
    strokeWidth: Dp
) {
    Box(contentAlignment = Alignment.Center, modifier = Modifier.size(radius * 2f)) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val strokeWidthPx = strokeWidth.toPx()
            
            // Fondo del círculo (Track)
            drawCircle(
                color = color.copy(alpha = 0.3f),
                style = Stroke(width = strokeWidthPx)
            )

            // Arco de Progreso
            rotate(-90f) {
                drawArc(
                    color = color,
                    startAngle = 0f,
                    sweepAngle = 360 * percentage,
                    useCenter = false,
                    style = Stroke(width = strokeWidthPx, cap = StrokeCap.Round)
                )
            }
        }
    }
}

// --- DIÁLOGO DE HISTORIAL MEJORADO ---
@Composable
fun HistorySummaryDialog(
    logs: List<WorkoutLogEntry>,
    totalBurned: Int,
    onDeleteLog: (WorkoutLogEntry) -> Unit,
    onDismiss: () -> Unit
) {
    Dialog(
        onDismissRequest = onDismiss,
        properties = androidx.compose.ui.window.DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Card(
            modifier = Modifier
                .fillMaxWidth(0.9f)
                .heightIn(min = 500.dp, max = 750.dp)
                .padding(vertical = 24.dp),
            shape = RoundedCornerShape(32.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            elevation = CardDefaults.cardElevation(16.dp)
        ) {
            Column(modifier = Modifier.fillMaxSize()) {

                // --- 1. HEADER PREMIUM CON COACH ---
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(200.dp)
                ) {
                    // Fondo con curvas y degradado
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        val path = androidx.compose.ui.graphics.Path().apply {
                            moveTo(0f, 0f)
                            lineTo(size.width, 0f)
                            lineTo(size.width, size.height - 40f)
                            quadraticBezierTo(size.width / 2, size.height, 0f, size.height - 40f)
                            close()
                        }
                        drawPath(
                            path = path,
                            brush = Brush.verticalGradient(
                                colors = listOf(RabGreen, RabCarrot)
                            )
                        )
                    }

                    // Contenido del Header
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(20.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        // Título y Cerrar
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                "RESUMEN DEL DÍA",
                                color = Color.White.copy(0.8f),
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                letterSpacing = 1.sp
                            )
                            IconButton(
                                onClick = onDismiss,
                                modifier = Modifier
                                    .size(32.dp)
                                    .background(Color.White.copy(0.2f), CircleShape)
                            ) {
                                Icon(Icons.Default.Close, null, tint = Color.White, modifier = Modifier.size(16.dp))
                            }
                        }

                        Spacer(modifier = Modifier.height(10.dp))

                        // Coach y Estadísticas
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Center,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            // Coach Imagen
                            Image(
                                painter = painterResource(id = R.drawable.rabeatcoach),
                                contentDescription = "Coach",
                                modifier = Modifier
                                    .size(90.dp)
                                    .shadow(8.dp, CircleShape)
                                    .clip(CircleShape)
                                    .background(Color.White)
                                    .border(3.dp, Color.White, CircleShape),
                                contentScale = ContentScale.Crop
                            )

                            Spacer(modifier = Modifier.width(20.dp))

                            // Números Grandes
                            Column {
                                Text(
                                    "$totalBurned",
                                    fontSize = 48.sp,
                                    fontWeight = FontWeight.Black,
                                    color = Color.White,
                                    lineHeight = 48.sp
                                )
                                Text(
                                    "Kcal Quemadas",
                                    fontSize = 14.sp,
                                    color = Color.White,
                                    fontWeight = FontWeight.Medium
                                )
                            }
                        }
                    }
                }

                // --- 2. LISTA DE ACTIVIDAD ---
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(Color.White)
                        .padding(horizontal = 24.dp)
                ) {
                    Spacer(modifier = Modifier.height(20.dp))

                    Text(
                        "Tu Actividad",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        color = TextDark
                    )
                    Spacer(modifier = Modifier.height(16.dp))

                    if (logs.isEmpty()) {
                        // --- ESTADO VACÍO (CORREGIDO) ---
                        Column(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(bottom = 40.dp),
                            // CORRECCIÓN: Usamos verticalArrangement y horizontalAlignment para Column
                            verticalArrangement = Arrangement.Center,
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Icon(
                                Icons.Rounded.SelfImprovement,
                                null,
                                tint = Color(0xFFEEEEEE),
                                modifier = Modifier.size(100.dp)
                            )
                            Spacer(modifier = Modifier.height(16.dp))
                            Text(
                                "Todo tranquilo por aquí...",
                                fontSize = 18.sp,
                                fontWeight = FontWeight.Bold,
                                color = TextGray
                            )
                            Text(
                                "¡Completa una rutina para ver tu progreso!",
                                fontSize = 14.sp,
                                color = TextGray.copy(0.7f),
                                textAlign = TextAlign.Center
                            )
                        }
                    } else {
                        // --- LISTA CON SCROLL ---
                        LazyColumn(
                            verticalArrangement = Arrangement.spacedBy(16.dp),
                            contentPadding = PaddingValues(bottom = 30.dp)
                        ) {
                            items(logs) { log ->
                                HistoryItemCard(log, onDeleteLog)
                            }
                        }
                    }
                }
            }
        }
    }
}
// --- SUBCOMPONENTE: TARJETA DE ITEM (Diseño Premium) ---
@Composable
fun HistoryItemCard(log: WorkoutLogEntry, onDelete: (WorkoutLogEntry) -> Unit) {
    var showDelete by remember { mutableStateOf(false) }

    Card(
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0xFFFAFAFA)),
        elevation = CardDefaults.cardElevation(0.dp), // Plano pero con borde
        border = BorderStroke(1.dp, Color(0xFFF0F0F0)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .padding(16.dp)
                .fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Icono Izquierdo
            Box(
                modifier = Modifier
                    .size(50.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(Color.White)
                    .border(1.dp, Color(0xFFEEEEEE), RoundedCornerShape(14.dp)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.FitnessCenter,
                    contentDescription = null,
                    tint = RabGreen,
                    modifier = Modifier.size(24.dp)
                )
            }

            Spacer(modifier = Modifier.width(16.dp))

            // Información Central
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = log.name,
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp,
                    color = TextDark,
                    maxLines = 1
                )
                Spacer(modifier = Modifier.height(4.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.AccessTime, null, tint = TextGray, modifier = Modifier.size(12.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = log.time,
                        fontSize = 13.sp,
                        color = TextGray
                    )
                }
            }

            // Calorías y Borrar
            Column(horizontalAlignment = Alignment.End) {
                // Badge Calorías
                Surface(
                    color = RabCarrot.copy(0.1f),
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Text(
                        "+${log.calories}",
                        color = RabCarrot,
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }

                Spacer(modifier = Modifier.height(8.dp))

                // Botón Borrar Discreto
                Icon(
                    imageVector = Icons.Default.DeleteOutline,
                    contentDescription = "Borrar",
                    tint = TextGray.copy(0.4f),
                    modifier = Modifier
                        .size(20.dp)
                        .clickable { showDelete = true }
                )
            }
        }
    }

    if (showDelete) {
        ConfirmDeleteDialog(
            onConfirm = { onDelete(log); showDelete = false },
            onDismiss = { showDelete = false }
        )
    }
}
// --- SUBCOMPONENTE: FILA DE HISTORIAL MEJORADA ---
@Composable
fun PremiumLogItem(log: WorkoutLogEntry, onDelete: (WorkoutLogEntry) -> Unit) {
    var showDeleteConfirm by remember { mutableStateOf(false) }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .shadow(2.dp, RoundedCornerShape(16.dp), spotColor = Color.Black.copy(0.05f))
            .background(Color.White, RoundedCornerShape(16.dp))
            .border(1.dp, Color(0xFFF0F0F0), RoundedCornerShape(16.dp))
            .padding(12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        // Caja de Icono
        Box(
            modifier = Modifier
                .size(48.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(Color(0xFFF8F9FA)),
            contentAlignment = Alignment.Center
        ) {
            Icon(Icons.Default.CheckCircle, null, tint = RabGreen, modifier = Modifier.size(24.dp))
        }

        Spacer(modifier = Modifier.width(16.dp))

        // Textos
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = log.name,
                fontWeight = FontWeight.Bold,
                color = TextDark,
                fontSize = 15.sp,
                maxLines = 1,
                overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis
            )
            Spacer(modifier = Modifier.height(4.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.Schedule, null, tint = TextGray, modifier = Modifier.size(12.dp))
                Spacer(modifier = Modifier.width(4.dp))
                Text(
                    text = log.time,
                    fontSize = 12.sp,
                    color = TextGray,
                    fontWeight = FontWeight.Medium
                )
            }
        }

        // Badge de Calorías
        Surface(
            color = RabCarrot.copy(alpha = 0.1f),
            shape = RoundedCornerShape(8.dp)
        ) {
            Text(
                text = "+${log.calories}",
                fontWeight = FontWeight.Bold,
                color = RabCarrot,
                fontSize = 14.sp,
                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
            )
        }

        Spacer(modifier = Modifier.width(8.dp))

        // Botón Eliminar
        IconButton(
            onClick = { showDeleteConfirm = true },
            modifier = Modifier.size(32.dp)
        ) {
            Icon(Icons.Default.Close, null, tint = TextGray.copy(alpha = 0.4f), modifier = Modifier.size(18.dp))
        }
    }

    // Usamos el diálogo de confirmación que ya tenías
    if (showDeleteConfirm) {
        ConfirmDeleteDialog(
            onConfirm = {
                onDelete(log)
                showDeleteConfirm = false
            },
            onDismiss = { showDeleteConfirm = false }
        )
    }
}

// --- DIÁLOGO DE INFORMACIÓN MEJORADO Y ENRIQUECIDO ---
@Composable
fun ActiveCaloriesInfoDialog(onDismiss: () -> Unit) {
    Dialog(onDismissRequest = onDismiss) {
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            shape = RoundedCornerShape(28.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            elevation = CardDefaults.cardElevation(10.dp)
        ) {
            Column(
                modifier = Modifier.padding(24.dp),
                horizontalAlignment = Alignment.Start
            ) {
                // Cabecera con Icono y Título
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Box(
                        modifier = Modifier
                            .size(48.dp)
                            .background(RabCarrot.copy(alpha = 0.1f), CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            Icons.Default.LocalFireDepartment,
                            contentDescription = null,
                            tint = RabCarrot,
                            modifier = Modifier.size(24.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(16.dp))
                    Text(
                        text = "Calorías Restantes",
                        fontWeight = FontWeight.Bold,
                        fontSize = 20.sp,
                        color = TextDark
                    )
                }

                Spacer(modifier = Modifier.height(20.dp))

                // Definición clara
                Text(
                    text = "Es la cantidad de energía que aún necesitas gastar hoy para cumplir tu objetivo diario de movimiento.",
                    fontSize = 15.sp,
                    color = TextGray,
                    lineHeight = 22.sp
                )

                Spacer(modifier = Modifier.height(24.dp))

                Divider(color = Color(0xFFF0F0F0))

                Spacer(modifier = Modifier.height(24.dp))

                Text(
                    text = "¿Cómo completarlas?",
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp,
                    color = TextDark,
                    modifier = Modifier.padding(bottom = 12.dp)
                )

                // Puntos educativos con iconos
                InfoBulletPoint(
                    icon = Icons.Rounded.PlayArrow,
                    color = RabGreen,
                    title = "Entrenamientos",
                    desc = "Rutinas de gimnasio, correr o deportes."
                )
                
                Spacer(modifier = Modifier.height(16.dp))
                
                InfoBulletPoint(
                    icon = Icons.Default.DirectionsWalk,
                    color = RabCarrot,
                    title = "Movimiento Diario",
                    desc = "Caminar, subir escaleras y tareas activas."
                )

                Spacer(modifier = Modifier.height(30.dp))

                // Botón de acción
                Button(
                    onClick = onDismiss,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = RabGreen),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text("¡Vamos por ello!", fontWeight = FontWeight.Bold, fontSize = 16.sp)
                }
            }
        }
    }
}

@Composable
private fun InfoBulletPoint(icon: ImageVector, color: Color, title: String, desc: String) {
    Row(verticalAlignment = Alignment.Top) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = color,
            modifier = Modifier.size(24.dp).padding(top = 2.dp)
        )
        Spacer(modifier = Modifier.width(12.dp))
        Column {
            Text(text = title, fontWeight = FontWeight.SemiBold, fontSize = 15.sp, color = TextDark)
            Text(text = desc, fontSize = 13.sp, color = TextGray)
        }
    }
}

// --- COMPONENTES UI AUXILIARES (Standard) ---
@Composable
fun RichWorkoutCard(workout: com.cfdevelopment.RabEat.data.WorkoutPlan, onClick: () -> Unit) {
    Card(
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(4.dp),
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
    ) {
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Icono principal con fondo de color
            Box(
                modifier = Modifier
                    .size(56.dp)
                    .background(workout.color.copy(alpha = 0.15f), RoundedCornerShape(16.dp)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = workout.icon,
                    contentDescription = workout.name,
                    tint = workout.color,
                    modifier = Modifier.size(28.dp)
                )
            }

            Spacer(modifier = Modifier.width(16.dp))

            // Columna con textos y tag
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.Center) {
                // Tag de categoría
                Text(
                    text = workout.category.uppercase(),
                    color = workout.color,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.ExtraBold,
                    letterSpacing = 0.5.sp
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = workout.name,
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp,
                    color = TextDark
                )
                Spacer(modifier = Modifier.height(6.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Rounded.Timer, null, tint = TextGray, modifier = Modifier.size(14.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(workout.duration, fontSize = 13.sp, color = TextGray)
                }
            }

            Spacer(modifier = Modifier.width(12.dp))

            IconButton(onClick = onClick) {
                Icon(Icons.Rounded.PlayArrow, null, tint = workout.color)
            }
        }
    }
}
@Composable
fun ConfirmDeleteDialog(onConfirm: () -> Unit, onDismiss: () -> Unit) {
    AlertDialog(
        onDismissRequest = onDismiss,
        icon = {
            Icon(
                imageVector = Icons.Default.Warning,
                contentDescription = null,
                tint = RabCarrot, // Color naranja de tu tema
                modifier = Modifier.size(32.dp)
            )
        },
        title = {
            Text(
                text = "Confirmar Eliminación",
                fontWeight = FontWeight.Bold,
                fontSize = 20.sp,
                color = TextDark // Forzamos color oscuro para el título
            )
        },
        text = {
            Text(
                text = "¿Seguro que quieres eliminar este registro? Esta acción no se puede deshacer.",
                fontSize = 15.sp,
                textAlign = TextAlign.Center,
                color = TextGray // Forzamos color gris oscuro para el cuerpo
            )
        },
        confirmButton = {
            Button(
                onClick = onConfirm,
                colors = ButtonDefaults.buttonColors(
                    containerColor = RabGreen, // Botón verde de tu tema
                    contentColor = Color.White
                ),
                shape = RoundedCornerShape(12.dp)
            ) {
                Text("Eliminar", fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(
                onClick = onDismiss
            ) {
                Text(
                    text = "Cancelar",
                    fontWeight = FontWeight.SemiBold,
                    color = TextGray // Forzamos texto gris para el cancelar
                )
            }
        },
        containerColor = Color.White, // Fondo blanco fijo
        shape = RoundedCornerShape(28.dp)
    )
}
@Composable
fun ProfileAvatar(photoUri: Any?, userName: String, onClick: () -> Unit) {
    Box(
        modifier = Modifier
            .size(44.dp)
            .clip(CircleShape)
            .background(Color.White)
            .clickable { onClick() },
        contentAlignment = Alignment.Center
    ) {
        if (photoUri != null) {
            AsyncImage(
                model = photoUri,
                contentDescription = "Foto de perfil",
                modifier = Modifier.fillMaxSize(),
                contentScale = ContentScale.Crop
            )
        } else if (userName.isNotBlank()) {
            Text(
                text = userName.take(1).uppercase(),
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
@Composable
fun WeeklyScheduleSection(
    viewModel: OnboardingViewModel,
    schedule: Map<Int, DetailedWorkoutPlan>,
    onRemove: (Int) -> Unit,
    onStart: (DetailedWorkoutPlan) -> Unit
) {
    val calendar = remember { java.util.Calendar.getInstance() }
    // IMPORTANTE: Los logs se acceden directo del viewModel ya que son mutableStateListOf
    val workoutLogs = viewModel.workoutLogs

    val mondayCalendar = remember {
        val cal = java.util.Calendar.getInstance()
        val dayOfWeek = cal.get(java.util.Calendar.DAY_OF_WEEK)
        val diff = if (dayOfWeek == java.util.Calendar.SUNDAY) -6 else 2 - dayOfWeek
        cal.add(java.util.Calendar.DAY_OF_YEAR, diff)
        cal
    }

    val todayIndex = remember {
        val day = calendar.get(java.util.Calendar.DAY_OF_WEEK)
        if (day == java.util.Calendar.SUNDAY) 6 else day - 2
    }

    var selectedDay by remember { mutableIntStateOf(todayIndex.coerceIn(0, 6)) }
    val daysLabels = listOf("LUN", "MAR", "MIE", "JUE", "VIE", "SÁB", "DOM")

    val monthYearLabel = remember {
        val sdf = java.text.SimpleDateFormat("MMMM yyyy", java.util.Locale.getDefault())
        sdf.format(calendar.time).replaceFirstChar { it.uppercase() }
    }

    Column(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                "Tu Semana",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                color = TextDark
            )
            Text(monthYearLabel, fontSize = 13.sp, color = TextGray, fontWeight = FontWeight.Medium)
        }

        Spacer(modifier = Modifier.height(16.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            daysLabels.forEachIndexed { index, dayLetter ->
                val dateForDay = remember(mondayCalendar) {
                    val tempCal = mondayCalendar.clone() as java.util.Calendar
                    tempCal.add(java.util.Calendar.DAY_OF_YEAR, index)
                    tempCal.get(java.util.Calendar.DAY_OF_MONTH)
                }

                val isSelected = selectedDay == index
                val hasWorkout = schedule.containsKey(index)
                val isToday = todayIndex == index

                // LÓGICA DE COMPLETADO
                val planForDay = schedule[index]
                val isCompleted = planForDay != null && workoutLogs.any { it.name == planForDay.planName }

                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .background(if (isToday && !isSelected) RabGreen.copy(0.05f) else Color.Transparent)
                        .clickable { selectedDay = index }
                        .padding(4.dp)
                ) {
                    Text(
                        text = dayLetter,
                        color = if (isSelected) RabGreen else if (isToday) RabGreen.copy(0.7f) else TextGray,
                        fontWeight = if (isToday || isSelected) FontWeight.ExtraBold else FontWeight.Bold,
                        fontSize = 11.sp
                    )

                    Spacer(modifier = Modifier.height(6.dp))

                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .background(
                                color = if (isSelected) RabGreen
                                else if (isCompleted) RabGreen.copy(0.2f)
                                else if (hasWorkout) RabGreen.copy(0.1f)
                                else Color.Transparent,
                                shape = CircleShape
                            )
                            .border(
                                width = if (isToday && !isSelected) 2.dp else 1.dp,
                                color = if (isSelected) RabGreen
                                else if (isCompleted) RabGreen
                                else if (isToday) RabGreen.copy(0.5f)
                                else if (hasWorkout) RabGreen
                                else Color(0xFFEEEEEE),
                                shape = CircleShape
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        if (isCompleted) {
                            Icon(Icons.Default.CheckCircle, null, tint = RabGreen, modifier = Modifier.size(20.dp))
                        } else if (hasWorkout && !isSelected) {
                            Icon(Icons.Default.FitnessCenter, null, tint = RabGreen, modifier = Modifier.size(16.dp))
                        } else {
                            Text(
                                text = "$dateForDay",
                                color = if (isSelected) Color.White else TextDark,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        AnimatedContent(targetState = schedule[selectedDay], label = "planChange") { targetPlan ->
            if (targetPlan != null) {
                val isCompleted = workoutLogs.any { it.name == targetPlan.planName }

                WorkoutPlanDayCard(
                    plan = targetPlan,
                    isCompleted = isCompleted,
                    onRemove = { onRemove(selectedDay) },
                    onStart = { onStart(targetPlan) }
                )
            } else {
                RestDayView(isToday = selectedDay == todayIndex)
            }
        }
    }
}
@Composable
fun RestDayView(isToday: Boolean) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, Color(0xFFEEEEEE), RoundedCornerShape(20.dp))
            .background(Color(0xFFFAFAFA), RoundedCornerShape(20.dp))
            .padding(24.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Image(
                painter = painterResource(id = R.drawable.rabeatcoach),
                contentDescription = "Coach Descansando",
                modifier = Modifier
                    .size(70.dp)
                    .alpha(0.8f)
            )
            Spacer(modifier = Modifier.height(12.dp))
            Text(
                text = if (isToday) "¡Hoy toca descanso!" else "Día Libre",
                fontWeight = FontWeight.Bold,
                color = TextDark
            )
            Text(
                text = if (isToday) "Tus músculos crecen mientras descansas." else "No hay rutinas programadas.",
                fontSize = 12.sp,
                color = TextGray
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun WorkoutSessionDialog(viewModel: OnboardingViewModel) {
    val plan = viewModel.activeWorkoutPlan ?: return

    LaunchedEffect(viewModel.isWorkoutSessionActive) {
        if (viewModel.isWorkoutSessionActive) {
            viewModel.caloriesBurnedCurrentSession = 0f
            while (viewModel.isWorkoutSessionActive) {
                delay(1000L)
                viewModel.tickTimer()
            }
        }
    }

    Dialog(
        onDismissRequest = {},
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Scaffold(
            containerColor = MaterialTheme.colorScheme.background,
            topBar = {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 40.dp, start = 20.dp, end = 20.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(
                        onClick = { viewModel.cancelSession() },
                        modifier = Modifier.background(
                            MaterialTheme.colorScheme.surface.copy(0.8f), CircleShape
                        )
                    ) {
                        Icon(
                            Icons.Default.Close,
                            null,
                            tint = MaterialTheme.colorScheme.onSurface
                        )
                    }

                    Surface(
                        color = RabCarrot,
                        shape = RoundedCornerShape(50),
                        shadowElevation = 4.dp
                    ) {
                        Row(
                            Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                Icons.Default.LocalFireDepartment,
                                null,
                                tint = Color.White,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                "${viewModel.caloriesBurnedCurrentSession.toInt()} kcal",
                                color = Color.White,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            },
            bottomBar = {
                Box(modifier = Modifier.padding(24.dp)) {
                    Button(
                        onClick = {
                            if (viewModel.isResting) viewModel.finishRest()
                            else viewModel.nextExerciseOrSet()
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(64.dp)
                            .shadow(10.dp, RoundedCornerShape(20.dp), spotColor = RabGreen),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (viewModel.isResting) RabGreen else MaterialTheme.colorScheme.primaryContainer,
                            contentColor = if (viewModel.isResting) Color.White else MaterialTheme.colorScheme.onPrimaryContainer
                        ),
                        shape = RoundedCornerShape(20.dp)
                    ) {
                        Text(
                            text = if (viewModel.isResting) "CONTINUAR ENTRENAMIENTO" else "SERIE COMPLETADA",
                            fontWeight = FontWeight.Black,
                            fontSize = 18.sp
                        )
                    }
                }
            }
        ) { padding ->
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
            ) {
                Image(
                    painter = painterResource(id = R.drawable.img_exercise),
                    contentDescription = null,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize().alpha(0.05f)
                )

                if (viewModel.isResting) {
                    RestViewImproved(
                        nextExerciseName = plan.exercises.getOrNull(viewModel.currentExerciseIndex)?.name ?: "Fin",
                        nextSet = viewModel.currentSet
                    )
                } else {
                    ExerciseViewImproved(
                        exercise = plan.exercises[viewModel.currentExerciseIndex],
                        currentSet = viewModel.currentSet,
                        timer = viewModel.sessionTimer
                    )
                }
            }
        }
    }
}

@Composable
fun ExerciseViewImproved(exercise: WorkoutExerciseDetail, currentSet: Int, timer: Int) {
    Column(
        modifier = Modifier.fillMaxSize().padding(horizontal = 24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(
            "SET $currentSet / ${exercise.sets}",
            fontWeight = FontWeight.ExtraBold,
            color = RabGreen,
            letterSpacing = 2.sp,
            fontSize = 16.sp
        )

        Spacer(modifier = Modifier.height(30.dp))

        Box(
            modifier = Modifier
                .size(220.dp)
                .background(MaterialTheme.colorScheme.surface, CircleShape)
                .border(8.dp, MaterialTheme.colorScheme.outlineVariant.copy(0.5f), CircleShape)
                .shadow(20.dp, CircleShape, spotColor = RabGreen.copy(0.2f)),
            contentAlignment = Alignment.Center
        ) {
            Image(
                painter = painterResource(id = R.drawable.img_exercise),
                contentDescription = null,
                modifier = Modifier.size(130.dp)
            )
        }

        Spacer(modifier = Modifier.height(40.dp))

        Text(
            exercise.name,
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.Black,
            textAlign = TextAlign.Center,
            color = MaterialTheme.colorScheme.onBackground
        )

        Spacer(modifier = Modifier.height(30.dp))

        Row(
            Modifier
                .fillMaxWidth()
                .background(MaterialTheme.colorScheme.surfaceVariant.copy(0.5f), RoundedCornerShape(24.dp))
                .padding(20.dp),
            horizontalArrangement = Arrangement.SpaceEvenly
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text("REPS", color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                Text(exercise.reps, fontSize = 32.sp, fontWeight = FontWeight.Black, color = MaterialTheme.colorScheme.onSurface)
            }
            Box(Modifier.width(1.dp).height(45.dp).background(MaterialTheme.colorScheme.outlineVariant))
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text("TIEMPO TOTAL", color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                Text(formatTime(timer), fontSize = 32.sp, fontWeight = FontWeight.Black, color = RabGreen)
            }
        }
    }
}

@Composable
fun RestViewImproved(nextExerciseName: String, nextSet: Int) {
    Column(
        modifier = Modifier.fillMaxSize().padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text("¡BIEN HECHO!", style = MaterialTheme.typography.displaySmall, fontWeight = FontWeight.Black, color = RabGreen)
        Text("Toma agua y recupera el aliento", color = MaterialTheme.colorScheme.onBackground.copy(0.7f))

        Spacer(modifier = Modifier.height(40.dp))

        Image(
            painter = painterResource(id = R.drawable.rabeatcoach),
            contentDescription = "Coach",
            modifier = Modifier.size(180.dp)
        )

        Spacer(modifier = Modifier.height(40.dp))

        Card(
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer),
            shape = RoundedCornerShape(24.dp)
        ) {
            Column(Modifier.padding(24.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                Text("PRÓXIMO: SET $nextSet", color = RabCarrot, fontWeight = FontWeight.Bold, fontSize = 12.sp, letterSpacing = 1.sp)
                Spacer(modifier = Modifier.height(6.dp))
                Text(nextExerciseName, fontWeight = FontWeight.ExtraBold, fontSize = 20.sp, textAlign = TextAlign.Center, color = MaterialTheme.colorScheme.onSecondaryContainer)
            }
        }
    }
}
@Composable
fun WorkoutFinishedDialog(
    calories: Int,
    duration: String,
    onDismiss: () -> Unit
) {
    // Forzamos el esquema de colores claro para que ignore el modo oscuro del sistema
    val lightColorScheme = lightColorScheme(
        surface = Color.White,
        onSurface = Color(0xFF1A1C1E),
        primary = RabGreen
    )

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        // Esta es la clave: envolvemos todo en un MaterialTheme local
        MaterialTheme(colorScheme = lightColorScheme) {
            Surface(
                modifier = Modifier
                    .fillMaxWidth(0.88f)
                    .wrapContentHeight(),
                shape = RoundedCornerShape(32.dp),
                color = Color.White, // Fondo blanco garantizado
                tonalElevation = 0.dp // Evita tintes grisáceos de Material 3
            ) {
                Column(
                    modifier = Modifier.padding(vertical = 32.dp, horizontal = 24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text("🎉", fontSize = 52.sp)

                    Spacer(modifier = Modifier.height(16.dp))

                    Text(
                        text = "¡RUTINA COMPLETADA!",
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Black,
                        textAlign = TextAlign.Center,
                        color = Color(0xFF1A1C1E)
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    Text(
                        text = "Has dado un paso más hacia tu mejor versión.",
                        textAlign = TextAlign.Center,
                        color = Color(0xFF757575),
                        fontSize = 14.sp
                    )

                    Spacer(modifier = Modifier.height(24.dp))

                    // Imagen del conejo coach
                    Image(
                        painter = painterResource(id = R.drawable.rabeatcoach),
                        contentDescription = null,
                        modifier = Modifier.size(130.dp),
                        contentScale = ContentScale.Fit
                    )

                    Spacer(modifier = Modifier.height(24.dp))

                    // Caja de estadísticas con fondo suave
                    Surface(
                        color = Color(0xFFF8F9FA),
                        shape = RoundedCornerShape(20.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(20.dp),
                            horizontalArrangement = Arrangement.SpaceAround,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            // Calorías
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Icon(Icons.Default.LocalFireDepartment, null, tint = RabCarrot)
                                Text(
                                    "$calories kcal",
                                    fontWeight = FontWeight.Bold,
                                    color = Color(0xFF1A1C1E)
                                )
                            }

                            // Separador vertical
                            Box(modifier = Modifier.width(1.dp).height(30.dp).background(Color(0xFFE0E0E0)))

                            // Tiempo
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Icon(Icons.Default.Timer, null, tint = RabGreen)
                                Text(
                                    duration,
                                    fontWeight = FontWeight.Bold,
                                    color = Color(0xFF1A1C1E)
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(32.dp))

                    // Botón "¡Genial!"
                    Button(
                        onClick = onDismiss,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = RabGreen,
                            contentColor = Color.White
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(56.dp),
                        shape = RoundedCornerShape(16.dp),
                        elevation = ButtonDefaults.buttonElevation(defaultElevation = 4.dp)
                    ) {
                        Text(
                            "¡Genial!",
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 16.sp
                        )
                    }
                }
            }
        }
    }
}

fun formatTime(seconds: Int): String {
    val m = seconds / 60
    val s = seconds % 60
    return "%02d:%02d".format(m, s)
}
@Composable
fun WorkoutPlanDayCard(
    plan: DetailedWorkoutPlan,
    isCompleted: Boolean,
    onRemove: () -> Unit,
    onStart: () -> Unit
) {
    Card(
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        border = BorderStroke(1.dp, if (isCompleted) RabGreen.copy(0.5f) else Color(0xFFE0E0E0)),
        elevation = CardDefaults.cardElevation(2.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(20.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Row {
                    Box(
                        modifier = Modifier
                            .size(44.dp)
                            .background(if (isCompleted) RabGreen.copy(0.1f) else RabGreen.copy(0.1f), RoundedCornerShape(12.dp)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = if (isCompleted) Icons.Default.CheckCircle else Icons.Default.FitnessCenter,
                            contentDescription = null,
                            tint = RabGreen
                        )
                    }
                    Spacer(modifier = Modifier.width(14.dp))
                    Column {
                        Text(plan.planName, fontWeight = FontWeight.Bold, fontSize = 16.sp, color = TextDark)
                        Text("${plan.exercises.size} ejercicios", color = TextGray, fontSize = 13.sp)
                    }
                }
                IconButton(onClick = onRemove, modifier = Modifier.size(24.dp)) {
                    Icon(Icons.Default.Close, null, tint = TextGray.copy(0.5f), modifier = Modifier.size(18.dp))
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            if (isCompleted) {
                Surface(
                    modifier = Modifier.fillMaxWidth().height(48.dp),
                    color = RabGreen.copy(0.08f),
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, RabGreen.copy(0.2f))
                ) {
                    Row(
                        modifier = Modifier.fillMaxSize(),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Default.EmojiEvents, null, tint = RabGreen, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            "¡RUTINA COMPLETADA!",
                            fontWeight = FontWeight.ExtraBold,
                            color = RabGreen,
                            fontSize = 14.sp,
                            letterSpacing = 0.5.sp
                        )
                    }
                }
            } else {
                Button(
                    onClick = onStart,
                    modifier = Modifier.fillMaxWidth().height(48.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = RabGreen),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text("Entrenar Ahora", fontWeight = FontWeight.Bold, color = Color.White)
                }
            }
        }
    }
}
@Composable
fun rememberSpeechInput(
    onInputChanged: (String) -> Unit,
    onListeningStateChanged: (Boolean) -> Unit
): () -> Unit {
    val context = androidx.compose.ui.platform.LocalContext.current
    val speechRecognizer = remember { android.speech.SpeechRecognizer.createSpeechRecognizer(context) }

    val intent = remember {
        android.content.Intent(android.speech.RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
            putExtra(android.speech.RecognizerIntent.EXTRA_LANGUAGE_MODEL, android.speech.RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
            putExtra(android.speech.RecognizerIntent.EXTRA_LANGUAGE, java.util.Locale.getDefault())
            putExtra(android.speech.RecognizerIntent.EXTRA_PARTIAL_RESULTS, true)
        }
    }

    DisposableEffect(Unit) {
        val listener = object : android.speech.RecognitionListener {
            override fun onReadyForSpeech(params: android.os.Bundle?) {}
            override fun onBeginningOfSpeech() { onListeningStateChanged(true) }
            override fun onRmsChanged(rmsdB: Float) {}
            override fun onBufferReceived(buffer: ByteArray?) {}
            override fun onEndOfSpeech() { onListeningStateChanged(false) }
            override fun onError(error: Int) { onListeningStateChanged(false) }
            override fun onResults(results: android.os.Bundle?) {
                val matches = results?.getStringArrayList(android.speech.SpeechRecognizer.RESULTS_RECOGNITION)
                if (!matches.isNullOrEmpty()) onInputChanged(matches[0])
                onListeningStateChanged(false)
            }
            override fun onPartialResults(p: android.os.Bundle?) {
                val matches = p?.getStringArrayList(android.speech.SpeechRecognizer.RESULTS_RECOGNITION)
                if (!matches.isNullOrEmpty()) onInputChanged(matches[0])
            }
            override fun onEvent(eventType: Int, params: android.os.Bundle?) {}
        }
        speechRecognizer.setRecognitionListener(listener)
        onDispose { speechRecognizer.destroy() }
    }

    val permissionLauncher = androidx.activity.compose.rememberLauncherForActivityResult(
        androidx.activity.result.contract.ActivityResultContracts.RequestPermission()
    ) { isGranted ->
        if (isGranted) speechRecognizer.startListening(intent)
    }

    return {
        val check = androidx.core.content.ContextCompat.checkSelfPermission(context, android.Manifest.permission.RECORD_AUDIO)
        if (check == android.content.pm.PackageManager.PERMISSION_GRANTED) {
            speechRecognizer.startListening(intent)
        } else {
            permissionLauncher.launch(android.Manifest.permission.RECORD_AUDIO)
        }
    }
}