package com.cfdevelopment.RabEat.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.*
import androidx.compose.animation.fadeIn
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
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
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.cfdevelopment.RabEat.ui.components.AnimatedRabLogo
import com.cfdevelopment.RabEat.ui.theme.RabCarrot
import com.cfdevelopment.RabEat.ui.theme.RabGreen
import com.cfdevelopment.RabEat.ui.viewmodel.OnboardingViewModel

@Composable
fun WelcomeScreen(
    viewModel: OnboardingViewModel,
    onContinue: () -> Unit
) {
    var startAnimation by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        startAnimation = true
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(brush = Brush.verticalGradient(listOf(RabGreen, RabCarrot)))
    ) {
        // Fondo con patrón sutil (burbujas decorativas)
        Canvas(modifier = Modifier.fillMaxSize()) {
            drawCircle(
                color = Color.White.copy(alpha = 0.1f),
                center = Offset(size.width * 0.8f, size.height * 0.15f),
                radius = size.width * 0.4f
            )
            drawCircle(
                color = Color.White.copy(alpha = 0.05f),
                center = Offset(size.width * 0.1f, size.height * 0.5f),
                radius = size.width * 0.2f
            )
        }

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 50.dp), // Margen para barra de estado
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Animación de entrada para Barras de Progreso
            AnimatedVisibility(
                visible = startAnimation,
                enter = fadeIn(animationSpec = tween(1000)) + slideInVertically(initialOffsetY = { -40 })
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Spacer(modifier = Modifier.height(10.dp))

                    // BARRAS DE PROGRESO
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 40.dp),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Box(modifier = Modifier.weight(1f).height(4.dp).background(Color.White, RoundedCornerShape(2.dp)))
                        Box(modifier = Modifier.weight(1f).height(4.dp).background(Color.White.copy(alpha = 0.4f), RoundedCornerShape(2.dp)))
                        Box(modifier = Modifier.weight(1f).height(4.dp).background(Color.White.copy(alpha = 0.4f), RoundedCornerShape(2.dp)))
                        Box(modifier = Modifier.weight(1f).height(4.dp).background(Color.White.copy(alpha = 0.4f), RoundedCornerShape(2.dp)))
                    }
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            // TARJETA PRINCIPAL
            AnimatedVisibility(
                visible = startAnimation,
                modifier = Modifier.weight(1f),
                enter = slideInVertically(
                    initialOffsetY = { it / 3 },
                    animationSpec = tween(durationMillis = 800, delayMillis = 300)
                ) + fadeIn(animationSpec = tween(durationMillis = 800, delayMillis = 300))
            ) {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = 20.dp, end = 20.dp, bottom = 24.dp), // Margen inferior aumentado
                    shape = RoundedCornerShape(32.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    elevation = CardDefaults.cardElevation(defaultElevation = 10.dp)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(horizontal = 24.dp, vertical = 24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {

                        // --- 1. CABECERA ---
                        Box(
                            modifier = Modifier
                                .size(130.dp) // Tamaño ligeramente más compacto para balancear
                                .background(RabGreen.copy(alpha = 0.1f), CircleShape)
                                .padding(12.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            AnimatedRabLogo(baseSize = 106.dp)
                        }

                        Spacer(modifier = Modifier.height(16.dp))

                        Text(
                            "Bienvenido a RabEat",
                            fontSize = 28.sp,
                            fontWeight = FontWeight.Black,
                            color = Color(0xFF2D3436)
                        )

                        Spacer(modifier = Modifier.height(12.dp))

                        // TEXTO MEJORADO: Más centrado y descriptivo
                        Text(
                            text = buildAnnotatedString {
                                append("Tu coach todo en uno. Domina tu ")
                                withStyle(style = SpanStyle(fontWeight = FontWeight.Bold, color = RabGreen)) {
                                    append("nutrición y entrenamiento")
                                }
                                append(" mientras evolucionas junto a tu mascota virtual con ayuda de Rabeat IA.")
                            },
                            textAlign = TextAlign.Center, // Centrado perfecto
                            color = Color(0xFF636E72),
                            fontSize = 15.sp,
                            lineHeight = 22.sp,
                            // Padding lateral extra para que el texto no toque los bordes visuales
                            modifier = Modifier.padding(horizontal = 12.dp)
                        )

                        Spacer(modifier = Modifier.height(20.dp))

                        // Separador sutil
                        HorizontalDivider(
                            modifier = Modifier.width(50.dp),
                            thickness = 2.dp,
                            color = Color(0xFFF0F0F0)
                        )

                        Spacer(modifier = Modifier.height(20.dp))

                        // --- 2. LISTA DE FUNCIONALIDADES (Ahora son 7) ---
                        // Aumentamos el espaciado vertical a 14dp para llenar mejor el espacio
                        Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                            WelcomeFeatureRow(Icons.Default.Restaurant, "Plan de alimentación personalizado")
                            WelcomeFeatureRow(Icons.Default.WaterDrop, "Control de hidratación inteligente")
                            WelcomeFeatureRow(Icons.Default.FitnessCenter, "Rutinas de ejercicio adaptables")
                            WelcomeFeatureRow(Icons.Default.Timer, "Control de ayuno intermitente")
                            WelcomeFeatureRow(Icons.Default.TrendingUp, "Seguimiento y análisis de progreso")
                            WelcomeFeatureRow(Icons.Default.AutoAwesome, "Asistente nutricional con IA")
                        }

                        // --- 3. ESPACIO FLEXIBLE ---
                        // Empuja todo lo de abajo al final de la tarjeta
                        Spacer(modifier = Modifier.weight(1f))

                        // --- 4. BOTÓN Y PIE ---
                        StartButton(onClick = onContinue)

                        Spacer(modifier = Modifier.height(16.dp))

                    }
                }
            }
        }
    }
}

@Composable
fun StartButton(onClick: () -> Unit) {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()

    val scale by animateFloatAsState(
        targetValue = if (isPressed) 0.95f else 1f,
        label = "buttonScale"
    )

    val infiniteTransition = rememberInfiniteTransition(label = "shimmer")
    val shimmerTranslate by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1000f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 2000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "shimmerTranslate"
    )

    val shimmerBrush = Brush.linearGradient(
        colors = listOf(RabGreen, RabCarrot, RabGreen),
        start = Offset(shimmerTranslate, 0f),
        end = Offset(shimmerTranslate + 300f, 300f),
        tileMode = TileMode.Mirror
    )

    Button(
        onClick = onClick,
        modifier = Modifier
            .fillMaxWidth()
            .height(56.dp)
            .scale(scale),
        colors = ButtonDefaults.buttonColors(containerColor = Color.Transparent),
        contentPadding = PaddingValues(),
        shape = RoundedCornerShape(16.dp),
        elevation = ButtonDefaults.buttonElevation(defaultElevation = 0.dp),
        interactionSource = interactionSource
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(brush = shimmerBrush, shape = RoundedCornerShape(16.dp)),
            contentAlignment = Alignment.Center
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    "Comenzar ahora",
                    color = Color.White,
                    fontWeight = FontWeight.Bold,
                    fontSize = 18.sp
                )
                Spacer(modifier = Modifier.width(8.dp))
                Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = null, tint = Color.White)
            }
        }
    }
}

@Composable
fun WelcomeFeatureRow(icon: ImageVector, text: String) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier.fillMaxWidth()
    ) {
        Box(
            modifier = Modifier
                .size(36.dp)
                .background(RabGreen.copy(alpha = 0.1f), CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = RabGreen,
                modifier = Modifier.size(18.dp)
            )
        }

        Spacer(modifier = Modifier.width(14.dp))

        Text(
            text = text,
            fontSize = 14.sp,
            color = Color(0xFF636E72),
            fontWeight = FontWeight.Medium,
            maxLines = 1,
            // Importante: Si el texto es muy largo, lo corta con "..."
            overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis
        )
    }
}