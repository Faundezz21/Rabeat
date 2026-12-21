package com.cfdevelopment.RabEat.ui.screens

import androidx.compose.ui.draw.rotate
import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.cfdevelopment.RabEat.R
import com.cfdevelopment.RabEat.data.WorkoutRepository
import com.cfdevelopment.RabEat.ui.theme.RabCarrot
import com.cfdevelopment.RabEat.ui.theme.RabGreen
import com.cfdevelopment.RabEat.ui.theme.TextDark
import com.cfdevelopment.RabEat.ui.theme.TextGray
import com.cfdevelopment.RabEat.ui.viewmodel.OnboardingViewModel
import kotlinx.coroutines.delay

@Composable
fun WorkoutDetailScreen(workoutName: String, viewModel: OnboardingViewModel, onBack: () -> Unit) {
    val plan = WorkoutRepository.getPlan(workoutName)

    // Si no encuentra el plan, mostramos error
    if (plan == null) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Text("Rutina no encontrada", color = TextGray)
        }
        return
    }

    // --- ESTADOS PRINCIPALES ---
    var isLiveSessionActive by remember { mutableStateOf(false) } // Controla si estamos viendo la lista o entrenando
    var showSummaryDialog by remember { mutableStateOf(false) }

    // Estados para el modo LIVE
    var sessionTimerSeconds by remember { mutableIntStateOf(0) }
    var sessionCalories by remember { mutableFloatStateOf(0f) }

    // Logica del Timer Global
    LaunchedEffect(isLiveSessionActive) {
        if (isLiveSessionActive) {
            val startTime = System.currentTimeMillis()
            while (isLiveSessionActive) {
                val elapsed = (System.currentTimeMillis() - startTime) / 1000
                sessionTimerSeconds = elapsed.toInt()
                // Estimación: 0.15 kcal por segundo aprox en ejercicio moderado/alto
                sessionCalories += 0.15f
                delay(1000)
            }
        }
    }

    // --- TRANSICIÓN ENTRE VISTAS ---
    AnimatedContent(
        targetState = isLiveSessionActive,
        label = "modeSwitch",
        transitionSpec = {
            fadeIn(animationSpec = tween(500)) togetherWith fadeOut(animationSpec = tween(500))
        }
    ) { isActive ->
        if (isActive) {
            // VISTA 2: MODO ENTRENAMIENTO EN VIVO (LIVE SESSION)
            LiveWorkoutSessionView(
                plan = plan,
                timerSeconds = sessionTimerSeconds,
                currentCalories = sessionCalories,
                onFinish = {
                    isLiveSessionActive = false
                    showSummaryDialog = true
                },
                onCancel = { isLiveSessionActive = false }
            )
        } else {
            // VISTA 1: DETALLE DE LA RUTINA (LISTA PREVIA)
            WorkoutPreviewView(
                plan = plan,
                onBack = onBack,
                onStartClick = { isLiveSessionActive = true }
            )
        }
    }

    // --- DIÁLOGO FINAL ---
    if (showSummaryDialog) {
        WorkoutSummaryDialog(
            calories = sessionCalories.toInt(),
            duration = formatTime(sessionTimerSeconds),
            onDismiss = {
                viewModel.addWorkoutSession(sessionCalories.toInt())
                viewModel.addWorkoutLog(plan.name, sessionCalories.toInt())
                showSummaryDialog = false
                onBack() // Volvemos al menú principal
            }
        )
    }
}

// ==========================================
// VISTA 1: PREVIEW (LISTA DETALLADA)
// ==========================================
@Composable
fun WorkoutPreviewView(
    plan: com.cfdevelopment.RabEat.data.WorkoutPlan,
    onBack: () -> Unit,
    onStartClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.White) // Fondo forzado a blanco para consistencia
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            // --- HEADER PREMIUM ---
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(280.dp)
            ) {
                // Fondo Degradado Curvo
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val path = Path().apply {
                        moveTo(0f, 0f)
                        lineTo(size.width, 0f)
                        lineTo(size.width, size.height - 50f)
                        quadraticBezierTo(
                            size.width / 2, size.height + 30f,
                            0f, size.height - 50f
                        )
                        close()
                    }
                    drawPath(path = path, brush = Brush.verticalGradient(listOf(RabGreen, RabCarrot)))
                }

                // Imagen decorativa de fondo (Conejo/Ejercicio)
                Image(
                    painter = painterResource(id = R.drawable.img_exercise),
                    contentDescription = null,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .fillMaxSize()
                        .alpha(0.15f)
                        .padding(bottom = 50.dp)
                )

                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(top = 40.dp, start = 20.dp, end = 20.dp)
                ) {
                    // Botón Atrás
                    IconButton(
                        onClick = onBack,
                        modifier = Modifier
                            .background(Color.White.copy(0.2f), CircleShape)
                            .size(40.dp)
                    ) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, null, tint = Color.White)
                    }

                    Spacer(modifier = Modifier.height(20.dp))

                    // Título e Info
                    Text(
                        plan.category.uppercase(),
                        color = Color(0xFFFFD54F), // Amarillo suave
                        fontWeight = FontWeight.Bold,
                        fontSize = 12.sp,
                        letterSpacing = 1.sp
                    )
                    Text(
                        plan.name,
                        color = Color.White,
                        fontSize = 32.sp,
                        fontWeight = FontWeight.Black,
                        lineHeight = 36.sp
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    // Chips de Info
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        InfoChipSmall(icon = Icons.Rounded.Timer, text = plan.duration)
                        Spacer(modifier = Modifier.width(12.dp))
                        InfoChipSmall(icon = Icons.Rounded.FitnessCenter, text = "${plan.exercises.size} Ejercicios")
                        Spacer(modifier = Modifier.width(12.dp))
                        InfoChipSmall(icon = Icons.Rounded.LocalFireDepartment, text = "Intenso")
                    }
                }
            }

            // --- LISTA DE EJERCICIOS ---
            LazyColumn(
                modifier = Modifier.weight(1f),
                contentPadding = PaddingValues(top = 10.dp, bottom = 100.dp, start = 20.dp, end = 20.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                item {
                    Text(
                        "Resumen del Circuito",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = Color.Black, // Texto negro para el fondo blanco
                        modifier = Modifier.padding(bottom = 8.dp)
                    )
                }

                itemsIndexed(plan.exercises) { index, exercise ->
                    ExpandableExerciseCard(index + 1, exercise)
                }
            }
        }

        // --- BOTÓN FLOTANTE "INICIAR" CORREGIDO ---
        Box(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .padding(24.dp)
        ) {
            Button(
                onClick = onStartClick,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(60.dp)
                    .shadow(12.dp, RoundedCornerShape(16.dp), spotColor = RabGreen.copy(0.5f)),
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = RabGreen,
                    contentColor = Color.White // Asegura que iconos internos sean blancos
                )
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        "INICIAR RUTINA AHORA",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Black,
                        color = Color.White // Forzamos texto blanco
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Icon(
                        Icons.Default.PlayArrow,
                        null,
                        tint = Color.White // Forzamos icono blanco
                    )
                }
            }
        }
    }
}

// ==========================================
// VISTA 2: LIVE SESSION (ENTRENAMIENTO REAL)
// ==========================================
@Composable
fun LiveWorkoutSessionView(
    plan: com.cfdevelopment.RabEat.data.WorkoutPlan,
    timerSeconds: Int,
    currentCalories: Float,
    onFinish: () -> Unit,
    onCancel: () -> Unit
) {
    var currentExerciseIndex by remember { mutableIntStateOf(0) }
    val currentExercise = plan.exercises.getOrNull(currentExerciseIndex)

    // Animación de progreso de la barra superior
    val progress by animateFloatAsState(
        targetValue = (currentExerciseIndex + 1) / plan.exercises.size.toFloat(),
        label = "progress"
    )

    Scaffold(
        containerColor = Color.White,
        topBar = {
            Column {
                // Header Funcional
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 40.dp, start = 20.dp, end = 20.dp, bottom = 10.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(
                        onClick = onCancel,
                        modifier = Modifier.background(Color(0xFFF5F5F5), CircleShape)
                    ) {
                        Icon(Icons.Default.Close, null, tint = TextGray)
                    }

                    // Timer Central Grande
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            "TIEMPO TOTAL",
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            color = TextGray,
                            letterSpacing = 1.sp
                        )
                        Text(
                            formatTime(timerSeconds),
                            fontSize = 24.sp,
                            fontWeight = FontWeight.Black,
                            color = TextDark
                        )
                    }

                    // Contador Calorías
                    Surface(
                        color = RabCarrot.copy(0.1f),
                        shape = RoundedCornerShape(50)
                    ) {
                        Row(Modifier.padding(horizontal = 12.dp, vertical = 6.dp), verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.LocalFireDepartment, null, tint = RabCarrot, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("${currentCalories.toInt()}", fontWeight = FontWeight.Bold, color = RabCarrot)
                        }
                    }
                }

                // Barra de Progreso Lineal
                LinearProgressIndicator(
                    progress = { progress },
                    modifier = Modifier.fillMaxWidth().height(4.dp),
                    color = RabGreen,
                    trackColor = Color(0xFFEEEEEE),
                )
            }
        },
        bottomBar = {
            // Controles Inferiores
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(24.dp)
            ) {
                Button(
                    onClick = {
                        if (currentExerciseIndex < plan.exercises.size - 1) {
                            currentExerciseIndex++
                        } else {
                            onFinish()
                        }
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(64.dp)
                        .shadow(10.dp, RoundedCornerShape(20.dp), spotColor = RabGreen),
                    shape = RoundedCornerShape(20.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = RabGreen)
                ) {
                    Text(
                        if (currentExerciseIndex < plan.exercises.size - 1) "SIGUIENTE EJERCICIO" else "FINALIZAR ENTRENAMIENTO",
                        fontWeight = FontWeight.Bold,
                        fontSize = 18.sp,
                                color = Color.White // Forzamos texto blanco
                    )
                }
            }
        }
    ) { padding ->
        // --- CONTENIDO CENTRAL DEL EJERCICIO ---
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(modifier = Modifier.height(20.dp))

            // Animación al cambiar de ejercicio
            AnimatedContent(
                targetState = currentExercise,
                label = "exerciseSwitch",
                transitionSpec = {
                    fadeIn(tween(300)) + slideInHorizontally { it } togetherWith fadeOut(tween(300)) + slideOutHorizontally { -it }
                }
            ) { exercise ->
                if (exercise != null) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier.fillMaxWidth().padding(horizontal = 24.dp)
                    ) {
                        // Imagen Grande (Placeholder o Real) + Coach
                        Box(contentAlignment = Alignment.BottomEnd) {
                            // Círculo Principal
                            Box(
                                modifier = Modifier
                                    .size(240.dp)
                                    .border(2.dp, Color(0xFFF0F0F0), CircleShape)
                                    .padding(10.dp)
                                    .clip(CircleShape)
                                    .background(Color(0xFFFAFAFA)),
                                contentAlignment = Alignment.Center
                            ) {
                                // Aquí iría la animación del ejercicio. Usamos icono por ahora.
                                Icon(
                                    exercise.exercise.icon,
                                    contentDescription = null,
                                    tint = RabGreen.copy(0.5f),
                                    modifier = Modifier.size(100.dp)
                                )
                            }

                            // COACH SOBREPUESTO
                            Image(
                                painter = painterResource(id = R.drawable.rabeatcoach),
                                contentDescription = "Coach",
                                modifier = Modifier
                                    .size(100.dp)
                                    .offset(x = (-10).dp, y = 10.dp) // Posición "asomada"
                                    .shadow(8.dp, CircleShape)
                                    .clip(CircleShape)
                                    .background(Color.White)
                                    .border(2.dp, Color.White, CircleShape)
                            )
                        }

                        Spacer(modifier = Modifier.height(30.dp))

                        Text(
                            exercise.exercise.name,
                            style = MaterialTheme.typography.headlineMedium,
                            fontWeight = FontWeight.Black,
                            textAlign = TextAlign.Center,
                            color = TextDark
                        )

                        Spacer(modifier = Modifier.height(16.dp))

                        // Datos Grandes (Sets / Reps)
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceEvenly
                        ) {
                            BigStatBox("SERIES", "${exercise.sets}")
                            BigStatBox("REPS", "${exercise.reps}")
                        }

                        Spacer(modifier = Modifier.height(30.dp))

                        // Tarjeta "Cómo realizarlo"
                        Card(
                            colors = CardDefaults.cardColors(containerColor = Color(0xFFF5F7FA)),
                            shape = RoundedCornerShape(16.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(Modifier.padding(20.dp)) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(Icons.Default.Info, null, tint = RabGreen, modifier = Modifier.size(20.dp))
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text("Técnica Correcta", fontWeight = FontWeight.Bold, color = TextDark)
                                }
                                Spacer(modifier = Modifier.height(8.dp))
                                Text(
                                    getExerciseDescription(exercise.exercise.name),
                                    color = TextGray,
                                    fontSize = 14.sp,
                                    lineHeight = 20.sp
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

// --- ITEM EXPANDIBLE DE LA LISTA PREVIA ---
@Composable
fun ExpandableExerciseCard(number: Int, workoutExercise: com.cfdevelopment.RabEat.data.WorkoutExercise) {
    var expanded by remember { mutableStateOf(false) }
    val rotation by animateFloatAsState(targetValue = if (expanded) 180f else 0f, label = "rotation")

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { expanded = !expanded },
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(if (expanded) 6.dp else 2.dp),
        border = BorderStroke(1.dp, if(expanded) RabGreen.copy(0.3f) else Color(0xFFEEEEEE))
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(32.dp)
                        .background(if (expanded) RabGreen else Color(0xFFF5F5F5), CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Text("$number", fontWeight = FontWeight.Bold, color = if(expanded) Color.White else Color.Gray)
                }

                Spacer(modifier = Modifier.width(16.dp))

                Column(modifier = Modifier.weight(1f)) {
                    Text(workoutExercise.exercise.name, fontWeight = FontWeight.Bold, fontSize = 16.sp, color = Color.Black)
                    Text("${workoutExercise.sets} series x ${workoutExercise.reps} repeticiones", color = Color.Gray, fontSize = 12.sp)
                }

                Icon(
                    Icons.Rounded.KeyboardArrowDown,
                    null,
                    tint = Color.Gray,
                    modifier = Modifier.rotate(rotation)
                )
            }

            AnimatedVisibility(visible = expanded) {
                Column {
                    Spacer(modifier = Modifier.height(16.dp))
                    HorizontalDivider(color = Color(0xFFF0F0F0))
                    Spacer(modifier = Modifier.height(12.dp))

                    Text("INSTRUCCIONES:", fontSize = 11.sp, fontWeight = FontWeight.Black, color = RabGreen)
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        getExerciseDescription(workoutExercise.exercise.name),
                        fontSize = 13.sp,
                        color = Color.DarkGray,
                        lineHeight = 18.sp
                    )
                }
            }
        }
    }
}

// --- COMPONENTES AUXILIARES ---
@Composable
fun InfoChipSmall(icon: androidx.compose.ui.graphics.vector.ImageVector, text: String) {
    Surface(
        color = Color.White.copy(0.2f),
        shape = RoundedCornerShape(50)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(icon, null, tint = Color.White, modifier = Modifier.size(14.dp))
            Spacer(modifier = Modifier.width(4.dp))
            Text(text, color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
        }
    }
}

@Composable
fun BigStatBox(label: String, value: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(label, color = TextGray, fontSize = 12.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.sp)
        Text(value, color = RabGreen, fontSize = 40.sp, fontWeight = FontWeight.Black)
    }
}

// --- BASE DE DATOS DE DESCRIPCIONES (Helper Local) ---
fun getExerciseDescription(exerciseName: String): String {
    return when {
        exerciseName.contains("Sentadillas", ignoreCase = true) ->
            "Separa los pies al ancho de los hombros. Baja las caderas como si te sentaras en una silla invisible, manteniendo la espalda recta. Vuelve a subir empujando con los talones."
        exerciseName.contains("Flexiones", ignoreCase = true) ->
            "Colócate en plancha con las manos alineadas a los hombros. Baja el cuerpo hasta que el pecho casi toque el suelo, manteniendo el cuerpo recto. Empuja para volver arriba."
        exerciseName.contains("Plancha", ignoreCase = true) ->
            "Apóyate en los antebrazos y las puntas de los pies. Mantén el cuerpo en línea recta desde la cabeza hasta los talones. Contrae el abdomen y no dejes caer la cadera."
        exerciseName.contains("Zancadas", ignoreCase = true) ->
            "Da un paso largo hacia adelante. Baja la cadera hasta que ambas rodillas formen un ángulo de 90 grados. La rodilla trasera no debe tocar el suelo. Alterna piernas."
        exerciseName.contains("Burpees", ignoreCase = true) ->
            "Desde de pie, agáchate, lanza las piernas atrás a posición de flexión, haz una flexión (opcional), recoge las piernas y salta verticalmente con los brazos arriba."
        exerciseName.contains("Jumping Jacks", ignoreCase = true) || exerciseName.contains("Saltos de Tijera", ignoreCase = true) ->
            "Salta abriendo piernas y brazos simultáneamente. Vuelve a la posición inicial uniendo pies y bajando brazos. Mantén un ritmo constante."
        exerciseName.contains("Abdominales", ignoreCase = true) ->
            "Acuéstate boca arriba con rodillas flexionadas. Eleva el tronco usando los músculos abdominales, sin tirar del cuello. Baja controladamente."
        else ->
            "Realiza el movimiento controlando la respiración. Mantén una postura firme y concéntrate en el músculo objetivo. Si sientes dolor agudo, detente."
    }
}
@Composable
fun WorkoutSummaryDialog(
    calories: Int,
    duration: String,
    onDismiss: () -> Unit
) {
    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        // FORZAMOS TEMA CLARO PARA QUE IGNORE EL MODO OSCURO
        MaterialTheme(
            colorScheme = lightColorScheme(
                surface = Color.White,
                onSurface = Color(0xFF1A1C1E),
                background = Color.White
            )
        ) {
            Surface(
                modifier = Modifier
                    .fillMaxWidth(0.9f)
                    .wrapContentHeight(),
                shape = RoundedCornerShape(28.dp),
                color = Color.White, // FONDO BLANCO MANUAL
                shadowElevation = 8.dp
            ) {
                Column(
                    modifier = Modifier.padding(32.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    // Confeti
                    Text("🎉", fontSize = 50.sp)

                    Spacer(modifier = Modifier.height(16.dp))

                    Text(
                        text = "¡RUTINA COMPLETADA!",
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Black,
                        textAlign = TextAlign.Center,
                        color = Color(0xFF1A1C1E) // TEXTO NEGRO
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    Text(
                        text = "Has dado un paso más hacia tu mejor versión.",
                        textAlign = TextAlign.Center,
                        color = Color(0xFF757575), // GRIS OSCURO
                        fontSize = 14.sp,
                        lineHeight = 20.sp
                    )

                    Spacer(modifier = Modifier.height(24.dp))

                    // COACH CELEBRANDO
                    Image(
                        painter = painterResource(id = R.drawable.rabeatcoach),
                        contentDescription = "Coach Bunny",
                        modifier = Modifier.size(140.dp),
                        contentScale = ContentScale.Fit
                    )

                    Spacer(modifier = Modifier.height(24.dp))

                    // RESUMEN DE ESTADÍSTICAS (FONDO GRIS CLARO)
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(
                                color = Color(0xFFF8F9FA),
                                shape = RoundedCornerShape(16.dp)
                            )
                            .padding(16.dp),
                        horizontalArrangement = Arrangement.SpaceAround,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        // Calorías
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Icon(
                                imageVector = Icons.Default.LocalFireDepartment,
                                contentDescription = null,
                                tint = RabCarrot
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "$calories kcal",
                                fontWeight = FontWeight.Black,
                                fontSize = 16.sp,
                                color = Color(0xFF1A1C1E)
                            )
                        }

                        // Separador vertical
                        Box(
                            modifier = Modifier
                                .width(1.dp)
                                .height(40.dp)
                                .background(Color(0xFFE0E0E0))
                        )

                        // Duración
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Icon(
                                imageVector = Icons.Rounded.Timer,
                                contentDescription = null,
                                tint = RabGreen
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = duration,
                                fontWeight = FontWeight.Black,
                                fontSize = 16.sp,
                                color = Color(0xFF1A1C1E)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(32.dp))

                    // BOTÓN GENIAL
                    Button(
                        onClick = onDismiss,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = RabGreen,
                            contentColor = Color.White
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(54.dp),
                        shape = RoundedCornerShape(16.dp)
                    ) {
                        Text(
                            text = "¡GENIAL!",
                            fontWeight = FontWeight.Bold,
                            fontSize = 16.sp,
                            color = Color.White
                        )
                    }
                }
            }
        }
    }
}