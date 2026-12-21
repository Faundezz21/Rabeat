package com.cfdevelopment.RabEat.ui.screens

import androidx.compose.animation.*
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.cfdevelopment.RabEat.R
import com.cfdevelopment.RabEat.ui.components.RabNumberPickerSheet
import com.cfdevelopment.RabEat.ui.theme.*
import com.cfdevelopment.RabEat.ui.viewmodel.OnboardingViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddExerciseScreen(
    viewModel: OnboardingViewModel,
    onBack: () -> Unit,
    onSave: () -> Unit
) {
    // --- ESTADOS ---
    var exerciseName by remember { mutableStateOf("") }
    var duration by remember { mutableIntStateOf(30) }
    var intensity by remember { mutableStateOf("Media") }
    var showDurationPicker by remember { mutableStateOf(false) }

    // --- LÓGICA ---
    val calculatedCalories = remember(duration, intensity) {
        viewModel.calculateExerciseCalories(duration, intensity)
    }
    val isFormValid = exerciseName.isNotBlank() && duration > 0

    // --- SELECTOR DE TIEMPO ---
    if (showDurationPicker) {
        RabNumberPickerSheet(
            title = "Duración",
            options = (5..180).toList(),
            initialValue = duration,
            unit = "min",
            onDismiss = { showDurationPicker = false },
            onValueSelected = { duration = it; showDurationPicker = false }
        )
    }

    // --- DIÁLOGO DE IA ---
    if (viewModel.showAiCoachChat) {
        AiCoachChatDialog(
            text = viewModel.aiCoachChatInput,
            isListening = false,
            onTextChange = { viewModel.aiCoachChatInput = it },
            onSend = {
                exerciseName = viewModel.aiCoachChatInput
                viewModel.showAiCoachChat = false
            },
            onMicClick = { /* Implementar si es necesario */ },
            onDismiss = { viewModel.showAiCoachChat = false }
        )
    }

    // Forzamos el fondo blanco total para evitar que el modo oscuro lo ponga gris
    Box(modifier = Modifier.fillMaxSize().background(Color.White)) {
        // 1. FONDO DEGRADADO SUPERIOR
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(300.dp)
                .background(
                    Brush.verticalGradient(
                        colors = listOf(RabGreen.copy(alpha = 0.7f), Color.White)
                    )
                )
        )

        Scaffold(
            containerColor = Color.Transparent, // El fondo lo maneja el Box exterior
            topBar = {
                CenterAlignedTopAppBar(
                    title = {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier.padding(top = 8.dp)
                        ) {
                            Text(
                                "REGISTRAR SESIÓN",
                                style = MaterialTheme.typography.titleMedium.copy(
                                    fontWeight = FontWeight.Black,
                                    letterSpacing = 2.sp,
                                    color = Color.White
                                )
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Box(
                                modifier = Modifier
                                    .width(32.dp)
                                    .height(3.dp)
                                    .clip(CircleShape)
                                    .background(Color.White.copy(alpha = 0.6f))
                            )
                        }
                    },
                    navigationIcon = {
                        IconButton(
                            onClick = onBack,
                            modifier = Modifier.padding(start = 8.dp)
                        ) {
                            Icon(Icons.AutoMirrored.Filled.ArrowBack, "Atrás", tint = Color.White)
                        }
                    },
                    colors = TopAppBarDefaults.centerAlignedTopAppBarColors(containerColor = Color.Transparent)
                )
            }
        ) { padding ->
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
                    .padding(horizontal = 24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Spacer(modifier = Modifier.height(12.dp))

                // 2. COACH HEADER
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(20.dp),
                    color = Color.White, // Forzado blanco
                    shadowElevation = 2.dp
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Image(
                            painter = painterResource(id = R.drawable.rabeatcoach),
                            contentDescription = "Coach",
                            modifier = Modifier
                                .size(44.dp)
                                .clip(CircleShape)
                                .background(Color(0xFFF5F5F5))
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        Column {
                            Text("¡DALE CON TODO!", fontSize = 10.sp, fontWeight = FontWeight.Black, color = RabGreen)
                            Text("¿Qué actividad realizaste?", fontWeight = FontWeight.Bold, fontSize = 14.sp, color = TextDark)
                        }
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                // 3. TARJETA DE CALORÍAS
                CalorieImpactCard(calculatedCalories, viewModel.weight)

                Spacer(modifier = Modifier.height(20.dp))

                // 4. INPUT DE ACTIVIDAD
                SectionHeader("ACTIVIDAD", Icons.Default.DirectionsRun)
                OutlinedTextField(
                    value = exerciseName,
                    onValueChange = { exerciseName = it },
                    placeholder = { Text("Ej. Natación, Yoga...", color = TextGray.copy(0.4f)) },
                    modifier = Modifier.fillMaxWidth(),
                    trailingIcon = {
                        IconButton(
                            onClick = { viewModel.showAiCoachChat = true },
                            modifier = Modifier
                                .padding(end = 4.dp)
                                .background(RabGreen.copy(0.1f), CircleShape)
                                .size(32.dp)
                        ) {
                            Icon(Icons.Rounded.AutoAwesome, "IA", tint = RabGreen, modifier = Modifier.size(16.dp))
                        }
                    },
                    shape = RoundedCornerShape(16.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = TextDark,
                        unfocusedTextColor = TextDark,
                        focusedBorderColor = RabGreen,
                        unfocusedBorderColor = Color(0xFFEEEEEE),
                        focusedContainerColor = Color(0xFFFBFBFB),
                        unfocusedContainerColor = Color(0xFFFBFBFB),
                        cursorColor = RabGreen
                    )
                )

                Spacer(modifier = Modifier.height(16.dp))

                // 5. DURACIÓN E INTENSIDAD
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    Column(modifier = Modifier.weight(1f)) {
                        SectionHeader("DURACIÓN", Icons.Default.Timer)
                        Surface(
                            onClick = { showDurationPicker = true },
                            shape = RoundedCornerShape(16.dp),
                            color = Color(0xFFFBFBFB),
                            border = BorderStroke(1.dp, Color(0xFFEEEEEE))
                        ) {
                            Row(modifier = Modifier.fillMaxWidth().height(52.dp).padding(horizontal = 16.dp), verticalAlignment = Alignment.CenterVertically) {
                                Text("$duration", fontWeight = FontWeight.Bold, color = TextDark, fontSize = 18.sp)
                                Text(" min", color = TextGray, fontSize = 13.sp)
                            }
                        }
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        SectionHeader("ESFUERZO", Icons.Default.Whatshot)
                        IntensityBadge(intensity)
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                // 6. SELECTORES DE INTENSIDAD
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf("Baja", "Media", "Alta").forEach { level ->
                        val activeColor = when(level) {
                            "Alta" -> RabError; "Media" -> RabCarrot; else -> RabGreen
                        }
                        IntensityChip(
                            label = level,
                            isSelected = intensity == level,
                            activeColor = activeColor,
                            modifier = Modifier.weight(1f)
                        ) { intensity = level }
                    }
                }

                Spacer(modifier = Modifier.weight(1f))

                // 7. BOTÓN FINALIZAR
                Button(
                    onClick = {
                        if (isFormValid) {
                            viewModel.addWorkoutSession(calculatedCalories)
                            viewModel.addWorkoutLog(exerciseName, calculatedCalories)
                            onSave()
                        }
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(60.dp),
                    enabled = isFormValid,
                    shape = RoundedCornerShape(20.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = TextDark, // Color oscuro constante
                        contentColor = Color.White,
                        disabledContainerColor = Color(0xFFEEEEEE),
                        disabledContentColor = TextGray
                    ),
                    elevation = ButtonDefaults.buttonElevation(defaultElevation = 4.dp)
                ) {
                    Text("FINALIZAR REGISTRO", fontWeight = FontWeight.Black, letterSpacing = 1.2.sp)
                }

                Spacer(modifier = Modifier.height(50.dp))
            }
        }
    }

    AnimatedVisibility(visible = viewModel.isGeneratingPlan, enter = fadeIn(), exit = fadeOut()) {
        AiWorkoutLoadingView()
    }
}

// --- COMPONENTES AUXILIARES CORREGIDOS ---

@Composable
fun CalorieImpactCard(calories: Int, weight: Int) {
    Surface(
        modifier = Modifier.fillMaxWidth().height(125.dp),
        shape = RoundedCornerShape(24.dp),
        shadowElevation = 4.dp,
        color = Color.White // Asegura base blanca
    ) {
        Box(
            modifier = Modifier
                .background(Brush.horizontalGradient(listOf(RabGreen, RabCarrot)))
                .padding(20.dp)
        ) {
            Column {
                Text("QUEMA ESTIMADA", color = Color.White.copy(0.8f), fontSize = 10.sp, fontWeight = FontWeight.Black, letterSpacing = 1.sp)
                Row(verticalAlignment = Alignment.Bottom) {
                    Text("$calories", fontSize = 46.sp, fontWeight = FontWeight.Black, color = Color.White)
                    Text("kcal", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = Color.White.copy(0.7f), modifier = Modifier.padding(bottom = 8.dp, start = 6.dp))
                }
                Text("Basado en tu peso de $weight kg", color = Color.White.copy(0.7f), fontSize = 10.sp)
            }
            Icon(
                Icons.Default.Whatshot, null,
                modifier = Modifier.size(85.dp).align(Alignment.CenterEnd).offset(x = 12.dp).graphicsLayer(alpha = 0.2f),
                tint = Color.White
            )
        }
    }
}

@Composable
fun SectionHeader(title: String, icon: ImageVector) {
    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(bottom = 6.dp, start = 4.dp)) {
        Icon(icon, null, modifier = Modifier.size(12.dp), tint = RabGreen)
        Spacer(modifier = Modifier.width(6.dp))
        Text(title, fontWeight = FontWeight.Black, color = TextGray, fontSize = 10.sp, letterSpacing = 0.5.sp)
    }
}

@Composable
fun IntensityChip(label: String, isSelected: Boolean, activeColor: Color, modifier: Modifier, onClick: () -> Unit) {
    Surface(
        modifier = modifier.height(48.dp).clickable { onClick() },
        shape = RoundedCornerShape(12.dp),
        color = if (isSelected) activeColor else Color(0xFFFBFBFB),
        border = BorderStroke(1.dp, if (isSelected) activeColor else Color(0xFFEEEEEE))
    ) {
        Box(contentAlignment = Alignment.Center) {
            Text(
                text = label,
                color = if (isSelected) Color.White else TextGray,
                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                fontSize = 13.sp
            )
        }
    }
}

@Composable
fun IntensityBadge(label: String) {
    Box(
        modifier = Modifier.fillMaxWidth().height(52.dp).background(Color(0xFFF5F5F5), RoundedCornerShape(16.dp)),
        contentAlignment = Alignment.Center
    ) {
        Text(label, fontWeight = FontWeight.Bold, color = TextDark, fontSize = 15.sp)
    }
}