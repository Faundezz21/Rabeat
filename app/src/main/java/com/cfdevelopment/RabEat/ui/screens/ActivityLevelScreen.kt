package com.cfdevelopment.RabEat.ui.screens

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.*
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.TileMode
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.cfdevelopment.RabEat.R
import com.cfdevelopment.RabEat.ui.theme.RabCarrot
import com.cfdevelopment.RabEat.ui.theme.RabGreen
import com.cfdevelopment.RabEat.ui.viewmodel.OnboardingViewModel

@Composable
fun ActivityLevelScreen(
    viewModel: OnboardingViewModel,
    onBack: () -> Unit,
    onNext: () -> Unit
) {
    val scrollState = rememberScrollState()

    Box(modifier = Modifier.fillMaxSize().background(Brush.verticalGradient(listOf(RabGreen, RabCarrot)))) {

        // --- CABECERA (Solo Barras de Progreso) ---
        Column(
            modifier = Modifier.fillMaxWidth().padding(top = 60.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // BARRAS DE PROGRESO (3 de 4 llenas)
            // Centradas horizontalmente ya que no hay botón atrás
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 40.dp),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Box(modifier = Modifier.weight(1f).height(4.dp).background(Color.White, RoundedCornerShape(2.dp)))
                Box(modifier = Modifier.weight(1f).height(4.dp).background(Color.White, RoundedCornerShape(2.dp)))
                Box(modifier = Modifier.weight(1f).height(4.dp).background(Color.White, RoundedCornerShape(2.dp)))
                // La última vacía (Paso 3 de 4)
                Box(modifier = Modifier.weight(1f).height(4.dp).background(Color.White.copy(alpha = 0.4f), RoundedCornerShape(2.dp)))
            }
        }

        // --- TARJETA FLOTANTE ---
        Card(
            modifier = Modifier
                .align(Alignment.Center)
                .fillMaxWidth()
                .padding(start = 20.dp, end = 20.dp, top = 100.dp, bottom = 40.dp) // Top ajustado
                .wrapContentHeight(),
            shape = RoundedCornerShape(32.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            elevation = CardDefaults.cardElevation(defaultElevation = 10.dp)
        ) {
            Column(
                modifier = Modifier
                    .padding(horizontal = 24.dp, vertical = 24.dp)
                    .fillMaxWidth()
                    .verticalScroll(scrollState),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // --- IMAGEN DEL CONEJO (Rabit Ritmo) ---
                Image(
                    painter = painterResource(id = R.drawable.rabitritmo),
                    contentDescription = "Rabit Ritmo",
                    modifier = Modifier
                        .size(110.dp)
                        .padding(bottom = 8.dp)
                )

                Spacer(modifier = Modifier.height(8.dp))

                Text("Tu Ritmo", fontSize = 26.sp, fontWeight = FontWeight.Black, color = Color(0xFF2D3436))
                Text("Sé honesto, esto define tu gasto calórico.", color = Color(0xFF636E72), textAlign = TextAlign.Center, fontSize = 14.sp)

                Spacer(modifier = Modifier.height(24.dp))

                // Opciones de Actividad
                ActivityOption("Sedentario (Poco o nada)", Icons.Default.Home, viewModel.activityLevel == "Sedentario") { viewModel.activityLevel = "Sedentario" }
                ActivityOption("Ligero (1-3 días/sem)", Icons.Default.DirectionsWalk, viewModel.activityLevel == "Ligero") { viewModel.activityLevel = "Ligero" }
                ActivityOption("Moderado (3-5 días/sem)", Icons.Default.FitnessCenter, viewModel.activityLevel == "Moderado") { viewModel.activityLevel = "Moderado" }
                ActivityOption("Intenso (6-7 días/sem)", Icons.Default.Bolt, viewModel.activityLevel == "Intenso") { viewModel.activityLevel = "Intenso" }

                Spacer(modifier = Modifier.height(24.dp))

                // Sección Objetivo
                Text("Tu Objetivo Principal", modifier = Modifier.fillMaxWidth(), fontWeight = FontWeight.Bold, fontSize = 14.sp, color = Color(0xFF636E72))
                Spacer(modifier = Modifier.height(10.dp))

                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    GoalButton("Perder", viewModel.goalType == "Perder", Modifier.weight(1f)) { viewModel.goalType = "Perder" }
                    GoalButton("Mantener", viewModel.goalType == "Mantener", Modifier.weight(1f)) { viewModel.goalType = "Mantener" }
                    GoalButton("Ganar", viewModel.goalType == "Ganar", Modifier.weight(1f)) { viewModel.goalType = "Ganar" }
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Descripción del objetivo seleccionado
                val goalDescription = when(viewModel.goalType) {
                    "Perder" -> "Déficit calórico para quemar grasa de forma saludable."
                    "Mantener" -> "Consumo equilibrado para mantener tu peso actual."
                    "Ganar" -> "Superávit calórico para aumentar masa muscular."
                    else -> "Selecciona un objetivo."
                }

                AnimatedContent(
                    targetState = goalDescription,
                    label = "goalDescriptionAnimation",
                    transitionSpec = { fadeIn() togetherWith fadeOut() }
                ) { description ->
                    Text(
                        text = description,
                        fontSize = 13.sp,
                        color = RabGreen,
                        textAlign = TextAlign.Center,
                        fontWeight = FontWeight.Medium,
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(RabGreen.copy(alpha = 0.1f), RoundedCornerShape(12.dp))
                            .padding(12.dp)
                    )
                }

                Spacer(modifier = Modifier.height(30.dp))

                // Botón Calcular (Estilo Estandarizado)
                NextStepButton(onClick = {
                    viewModel.calculateGoals()
                    onNext()
                })

                Spacer(modifier = Modifier.height(16.dp))

                // --- BOTÓN VOLVER (Inferior) ---
                TextButton(
                    onClick = onBack,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        "Volver",
                        color = Color(0xFF636E72),
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Medium
                    )
                }
            }
        }
    }
}

// --- COMPONENTES AUXILIARES ---

@Composable
fun NextStepButton(onClick: () -> Unit) {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(if (isPressed) 0.95f else 1f, label = "scale")

    val infiniteTransition = rememberInfiniteTransition(label = "shimmer")
    val shimmerTranslate by infiniteTransition.animateFloat(
        initialValue = 0f, targetValue = 1000f,
        animationSpec = infiniteRepeatable(tween(2000, easing = LinearEasing), RepeatMode.Restart),
        label = "shimmer"
    )
    val shimmerBrush = Brush.linearGradient(
        colors = listOf(RabGreen, RabCarrot, RabGreen),
        start = Offset(shimmerTranslate, 0f), end = Offset(shimmerTranslate + 300f, 300f),
        tileMode = TileMode.Mirror
    )

    Button(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth().height(54.dp).scale(scale),
        colors = ButtonDefaults.buttonColors(containerColor = Color.Transparent),
        contentPadding = PaddingValues(),
        shape = RoundedCornerShape(16.dp)
    ) {
        Box(
            modifier = Modifier.fillMaxSize().background(shimmerBrush, RoundedCornerShape(16.dp)),
            contentAlignment = Alignment.Center
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("Calcular Meta 🧮", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 17.sp)
            }
        }
    }
}

@Composable
fun ActivityOption(title: String, icon: ImageVector, isSelected: Boolean, onClick: () -> Unit) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 5.dp)
            .clickable { onClick() },
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = if (isSelected) RabGreen.copy(alpha = 0.1f) else Color(0xFFFAFAFA)),
        border = if (isSelected) BorderStroke(1.dp, RabGreen) else BorderStroke(0.dp, Color.Transparent),
        elevation = CardDefaults.cardElevation(0.dp)
    ) {
        Row(modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp), verticalAlignment = Alignment.CenterVertically) {
            Icon(icon, contentDescription = null, tint = if (isSelected) RabGreen else Color(0xFFB2BEC3), modifier = Modifier.size(22.dp))
            Spacer(modifier = Modifier.width(12.dp))
            Text(title, fontWeight = FontWeight.SemiBold, fontSize = 14.sp, color = if (isSelected) RabGreen else Color(0xFF636E72))
            Spacer(modifier = Modifier.weight(1f))
            if (isSelected) Icon(Icons.Default.CheckCircle, contentDescription = null, tint = RabGreen, modifier = Modifier.size(20.dp))
        }
    }
}

@Composable
fun GoalButton(label: String, isSelected: Boolean, modifier: Modifier, onClick: () -> Unit) {
    val bgColor = if (isSelected) RabGreen else Color(0xFFFAFAFA)
    val contentColor = if (isSelected) Color.White else Color(0xFF636E72)

    Button(
        onClick = onClick,
        modifier = modifier.height(50.dp),
        colors = ButtonDefaults.buttonColors(containerColor = bgColor),
        shape = RoundedCornerShape(14.dp),
        contentPadding = PaddingValues(0.dp),
        elevation = ButtonDefaults.buttonElevation(0.dp)
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center) {
            val icon = when(label) {
                "Perder" -> Icons.Default.TrendingDown
                "Ganar" -> Icons.Default.TrendingUp
                else -> Icons.Default.Balance
            }
            Icon(icon, contentDescription = null, tint = contentColor, modifier = Modifier.size(16.dp))
            Spacer(modifier = Modifier.height(2.dp))
            Text(label, fontSize = 11.sp, fontWeight = FontWeight.Bold, color = contentColor)
        }
    }
}