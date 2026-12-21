package com.cfdevelopment.RabEat.ui.screens

import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.cfdevelopment.RabEat.ui.components.AnimatedRabLogo
import com.cfdevelopment.RabEat.ui.theme.RabCarrot
import com.cfdevelopment.RabEat.ui.theme.RabGreen
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.cos
import kotlin.math.sin
import kotlin.random.Random

@Composable
fun SplashScreen(onFinished: () -> Unit) {
    // Estados de animación principales
    val logoScale = remember { Animatable(0f) }
    val logoAlpha = remember { Animatable(0f) }
    val contentOffset = remember { Animatable(0f) } // Para la salida (deslizar hacia arriba)
    val contentAlpha = remember { Animatable(1f) }  // Para la salida (desvanecer)

    // Texto de marca
    val fullText = "Nutrición a tu ritmo"
    var displayedText by remember { mutableStateOf("") }
    val textAlpha = remember { Animatable(0f) }

    LaunchedEffect(Unit) {
        // 1. Entrada del Logo (Rebote elástico y Fade In)
        launch {
            logoAlpha.animateTo(1f, animationSpec = tween(500))
        }
        logoScale.animateTo(
            targetValue = 1f,
            animationSpec = spring(
                dampingRatio = 0.6f, // Rebote medio
                stiffness = Spring.StiffnessLow
            )
        )

        // 2. Efecto de Escritura (Typewriter)
        delay(300)
        textAlpha.animateTo(1f, animationSpec = tween(300))
        fullText.forEach { char ->
            displayedText += char
            delay(40) // Velocidad de escritura
        }

        // 3. Tiempo de espera para lectura y carga
        delay(2500)

        // 4. Animación de Salida (Exit Transition)
        launch {
            contentAlpha.animateTo(0f, animationSpec = tween(500))
        }
        launch {
            contentOffset.animateTo(-100f, animationSpec = tween(500, easing = FastOutSlowInEasing))
        }

        // 5. Navegación final
        delay(500)
        onFinished()
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(RabGreen) // Fondo base de seguridad
    ) {
        // --- 1. FONDO AMBIENTAL ANIMADO (Mesh Gradient) ---
        AnimatedMeshBackground()

        // --- 2. PARTÍCULAS FLOTANTES ---
        ParticleField(modifier = Modifier.fillMaxSize())

        // --- 3. CONTENIDO CENTRAL ---
        Column(
            modifier = Modifier
                .fillMaxSize()
                .offset(y = contentOffset.value.dp) // Animación de salida Y
                .alpha(contentAlpha.value),         // Animación de salida Alpha
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            // Contenedor del Logo con Sombra y Efectos
            Box(
                modifier = Modifier
                    .size(300.dp) // --- CAMBIO 1: AUMENTADO DE 180.dp A 300.dp ---
                    .graphicsLayer {
                        scaleX = logoScale.value
                        scaleY = logoScale.value
                        alpha = logoAlpha.value
                        shadowElevation = 40.dp.toPx() // Sombra más grande
                        shape = CircleShape
                        clip = false
                    }
                    .background(
                        color = Color.White.copy(alpha = 0.1f), // Cristal sutil detrás del logo
                        shape = CircleShape
                    ),
                contentAlignment = Alignment.Center
            ) {
                // Tu componente de Logo
                // --- CAMBIO 2: ESCALA AUMENTADA A 2.8f PARA QUE SEA GIGANTE ---
                AnimatedRabLogo(modifier = Modifier.scale(2.8f))
            }

            Spacer(modifier = Modifier.height(40.dp)) // Más espacio debajo del logo gigante

            // Texto animado
            Text(
                text = displayedText,
                color = Color.White,
                fontSize = 24.sp, // Fuente un poco más grande también
                fontWeight = FontWeight.Bold,
                letterSpacing = 1.2.sp,
                modifier = Modifier.alpha(textAlpha.value)
            )
        }

        // --- 4. LOADER INFERIOR ---
        Box(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = 60.dp)
                .alpha(contentAlpha.value), // Se desvanece al salir
            contentAlignment = Alignment.Center
        ) {
            PremiumPulseLoader()
        }
    }
}

// -----------------------------------------------------------------------------
// COMPONENTES VISUALES
// -----------------------------------------------------------------------------

@Composable
fun AnimatedMeshBackground() {
    val infiniteTransition = rememberInfiniteTransition(label = "mesh")

    // Orbe 1: RabGreen (Movimiento lento circular)
    val offset1 by infiniteTransition.animateFloat(
        initialValue = 0f, targetValue = 2f * Math.PI.toFloat(),
        animationSpec = infiniteRepeatable(tween(12000, easing = LinearEasing), RepeatMode.Restart), label = "orb1"
    )

    // Orbe 2: RabCarrot (Movimiento diagonal)
    val offset2 by infiniteTransition.animateFloat(
        initialValue = 0f, targetValue = 2f * Math.PI.toFloat(),
        animationSpec = infiniteRepeatable(tween(18000, easing = LinearEasing), RepeatMode.Reverse), label = "orb2"
    )

    Canvas(modifier = Modifier.fillMaxSize()) {
        val w = size.width
        val h = size.height

        // Fondo Base (Gradiente vertical suave)
        drawRect(
            brush = Brush.verticalGradient(
                colors = listOf(RabGreen, Color(0xFF1E5E45)) // Verde a Verde Oscuro
            )
        )

        // Orbe Verde Claro (Luz superior)
        drawCircle(
            color = RabGreen.copy(alpha = 0.6f),
            radius = w * 0.8f,
            center = Offset(
                x = w * 0.2f + (cos(offset1) * 100f).toFloat(),
                y = h * 0.2f + (sin(offset1) * 100f).toFloat()
            )
        )

        // Orbe Naranja (Acento de marca)
        drawCircle(
            color = RabCarrot.copy(alpha = 0.5f),
            radius = w * 0.6f,
            center = Offset(
                x = w * 0.8f - (sin(offset2) * 150f).toFloat(),
                y = h * 0.7f + (cos(offset2) * 100f).toFloat()
            )
        )

        // Capa de unificación (Blur simulado con gradiente grande)
        drawRect(
            brush = Brush.radialGradient(
                colors = listOf(Color.Transparent, Color.Black.copy(alpha = 0.15f)),
                center = center,
                radius = h
            )
        )
    }
}

@Composable
fun ParticleField(modifier: Modifier = Modifier) {
    val particles = remember {
        List(40) {
            Particle(
                x = Random.nextFloat(),
                y = Random.nextFloat(),
                size = Random.nextFloat() * 4f + 2f,
                speed = Random.nextFloat() * 0.2f + 0.05f,
                opacity = Random.nextFloat() * 0.5f + 0.1f
            )
        }
    }

    val infiniteTransition = rememberInfiniteTransition(label = "particles")
    val time by infiniteTransition.animateFloat(
        initialValue = 0f, targetValue = 1000f,
        animationSpec = infiniteRepeatable(tween(20000, easing = LinearEasing), RepeatMode.Restart), label = "time"
    )

    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height

        particles.forEach { p ->
            val offsetY = (time * p.speed * 100f) % h
            var currentY = p.y * h - offsetY
            if (currentY < 0) currentY += h

            val offsetX = sin(time / 50f + p.y * 10f) * 20f
            val currentX = p.x * w + offsetX

            drawCircle(
                color = Color.White.copy(alpha = p.opacity),
                radius = p.size,
                center = Offset(currentX, currentY)
            )
        }
    }
}

data class Particle(
    val x: Float, val y: Float, val size: Float, val speed: Float, val opacity: Float
)

@Composable
fun PremiumPulseLoader(
    color: Color = Color.White,
    size: Dp = 60.dp
) {
    val infiniteTransition = rememberInfiniteTransition(label = "pulse")

    val scale by infiniteTransition.animateFloat(
        initialValue = 0.8f, targetValue = 1.4f,
        animationSpec = infiniteRepeatable(tween(1500), RepeatMode.Restart), label = "scale"
    )

    val alpha by infiniteTransition.animateFloat(
        initialValue = 0.6f, targetValue = 0f,
        animationSpec = infiniteRepeatable(tween(1500), RepeatMode.Restart), label = "alpha"
    )

    Box(contentAlignment = Alignment.Center) {
        Box(
            modifier = Modifier
                .size(size)
                .scale(scale)
                .alpha(alpha)
                .background(color, CircleShape)
        )
        Box(
            modifier = Modifier
                .size(12.dp)
                .background(color, CircleShape)
        )
    }
}