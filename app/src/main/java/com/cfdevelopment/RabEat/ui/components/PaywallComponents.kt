package com.cfdevelopment.RabEat.ui.components

import androidx.compose.animation.core.*
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.WorkspacePremium
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.cfdevelopment.RabEat.ui.theme.RabCarrot
import com.cfdevelopment.RabEat.ui.theme.RabGreen
import com.cfdevelopment.RabEat.ui.theme.TextDark
import com.cfdevelopment.RabEat.ui.theme.TextGray
import com.revenuecat.purchases.Package
import com.revenuecat.purchases.Purchases
import com.revenuecat.purchases.awaitOfferings
import kotlin.random.Random

// Data class para guardar la info de cada ventaja
data class FeatureInfo(
    val name: String,
    val isFree: Boolean,
    val isPremium: Boolean
)

@Composable
fun PremiumFeatureComparison() {
    val features = listOf(
        FeatureInfo("Registro de Calorías", isFree = true, isPremium = true),
        FeatureInfo("Control de Peso", isFree = true, isPremium = true),
        FeatureInfo("Análisis de Macros", isFree = false, isPremium = true),
        FeatureInfo("Temporizador de Ayuno", isFree = false, isPremium = true),
        FeatureInfo("Historial Ilimitado", isFree = false, isPremium = true),
        FeatureInfo("Hidratación Inteligente", isFree = false, isPremium = true),
        FeatureInfo("Recetas Personalizadas", isFree = false, isPremium = true),
        FeatureInfo("Sincronización con Reloj", isFree = false, isPremium = true),
        FeatureInfo("Copia de Seguridad de Datos", isFree = false, isPremium = true)
    )

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp),
        shape = RoundedCornerShape(20.dp), // Más redondeado acorde a la app
        elevation = CardDefaults.cardElevation(defaultElevation = 8.dp), // Sombra más suave
        colors = CardDefaults.cardColors(containerColor = Color.White)
    ) {
        Column(
            modifier = Modifier.padding(20.dp)
        ) {
            // --- Encabezado de la tabla ---
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center
            ) {
                Text(
                    text = "Beneficios",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    color = TextDark,
                    modifier = Modifier.weight(2f)
                )
                Text(
                    text = "Gratis",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    color = TextGray,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.weight(1f)
                )
                // --- Columna Premium Estilizada ---
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(12.dp))
                        .background(Brush.verticalGradient(colors = listOf(RabGreen, RabCarrot)))
                        .padding(vertical = 8.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Icon(
                        imageVector = Icons.Default.WorkspacePremium,
                        contentDescription = "Icono Premium",
                        tint = Color.White,
                        modifier = Modifier.size(20.dp)
                    )
                    Text(
                        text = "PRO",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Black,
                        color = Color.White,
                        textAlign = TextAlign.Center
                    )
                }
            }

            HorizontalDivider(modifier = Modifier.padding(vertical = 12.dp), color = Color.LightGray.copy(alpha = 0.3f))

            // --- Lista de Ventajas ---
            features.forEach { feature ->
                FeatureRow(feature = feature)
                HorizontalDivider(color = Color.LightGray.copy(alpha = 0.1f))
            }
        }
    }
}

@Composable
private fun FeatureRow(feature: FeatureInfo) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = feature.name,
            modifier = Modifier.weight(2f),
            fontSize = 14.sp,
            color = TextDark.copy(alpha = 0.8f),
            fontWeight = FontWeight.Medium
        )
        // Icono para la columna "Gratis"
        Box(modifier = Modifier.weight(1f), contentAlignment = Alignment.Center) {
            Icon(
                imageVector = if (feature.isFree) Icons.Default.Check else Icons.Default.Close,
                contentDescription = null,
                tint = if (feature.isFree) TextGray else Color.LightGray.copy(alpha = 0.4f),
                modifier = Modifier.size(18.dp)
            )
        }
        // Icono para la columna "Premium"
        Box(modifier = Modifier.weight(1f), contentAlignment = Alignment.Center) {
            Icon(
                imageVector = if (feature.isPremium) Icons.Default.Check else Icons.Default.Close,
                contentDescription = null,
                tint = if (feature.isPremium) RabGreen else Color.Gray.copy(alpha = 0.3f),
                modifier = Modifier.size(22.dp)
            )
        }
    }
}

// Mantenemos este componente por compatibilidad, aunque se recomienda usar PricingOptionCard en el diálogo
@Composable
fun SubscriptionPlanCard(
    planName: String,
    price: String,
    billingPeriod: String,
    isSelected: Boolean,
    isBestValue: Boolean,
    onClick: () -> Unit
) {
    Box(modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp)) {
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .clickable(onClick = onClick),
            shape = RoundedCornerShape(20.dp),
            border = if (isSelected) BorderStroke(2.dp, RabGreen) else BorderStroke(1.dp, Color(0xFFEEEEEE)),
            colors = CardDefaults.cardColors(
                containerColor = if (isSelected) RabGreen.copy(alpha = 0.05f) else Color.White
            ),
            elevation = CardDefaults.cardElevation(if (isSelected) 4.dp else 0.dp)
        ) {
            Row(
                modifier = Modifier
                    .padding(20.dp)
                    .fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                RadioButton(
                    selected = isSelected,
                    onClick = onClick,
                    colors = RadioButtonDefaults.colors(selectedColor = RabGreen, unselectedColor = Color.LightGray)
                )
                Column(modifier = Modifier.weight(1f).padding(start = 8.dp)) {
                    Text(text = planName, fontWeight = FontWeight.Bold, fontSize = 18.sp, color = TextDark)
                    Text(text = billingPeriod, fontSize = 14.sp, color = TextGray)
                }
                Column(horizontalAlignment = Alignment.End) {
                    Text(text = price, fontWeight = FontWeight.Bold, fontSize = 20.sp, color = RabGreen)
                }
            }
        }

        if (isBestValue) {
            Surface(
                color = RabCarrot,
                shape = RoundedCornerShape(bottomStart = 12.dp, bottomEnd = 12.dp),
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(end = 32.dp),
                shadowElevation = 4.dp
            ) {
                Text(
                    text = "MEJOR PRECIO",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White,
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                )
            }
        }
    }
}

@Composable
fun PaywallFooter(onRestoreClick: () -> Unit) {
    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        TextButton(onClick = onRestoreClick) {
            Text(
                text = "Restaurar compras",
                textDecoration = TextDecoration.Underline,
                color = TextGray
            )
        }
        Text(
            text = "Al continuar, aceptas nuestros Términos y Condiciones y Política de Privacidad.",
            style = MaterialTheme.typography.labelSmall,
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(horizontal = 24.dp, vertical = 8.dp),
            color = Color.LightGray
        )
    }
}

@Composable
fun PaywallDialog(
    onDismiss: () -> Unit,
    onBuy: (Package) -> Unit,
    onRestore: () -> Unit
) {
    var selectedPlan by remember { mutableStateOf("annual") }
    var offerings by remember { mutableStateOf<com.revenuecat.purchases.Offerings?>(null) }

    // Obtenemos los paquetes y precios dinámicos
    val monthlyPackage = offerings?.current?.monthly
    val annualPackage = offerings?.current?.annual

    // Si no carga el precio, mostramos un placeholder seguro, pero intentamos usar el precio real
    val monthlyPrice = monthlyPackage?.product?.price?.formatted ?: "..."
    val annualPrice = annualPackage?.product?.price?.formatted ?: "..."

    Dialog(onDismissRequest = onDismiss) {
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(max = 800.dp),
            shape = RoundedCornerShape(28.dp), // Bordes más suaves
            colors = CardDefaults.cardColors(containerColor = Color.White),
            elevation = CardDefaults.cardElevation(defaultElevation = 0.dp) // Quitamos elevación porque el dialogo ya tiene scrim
        ) {
            Box(modifier = Modifier.fillMaxSize()) {
                // Lluvia de confeti sutil si se selecciona el plan anual
                if (selectedPlan == "annual") {
                    SubtleConfettiRain(modifier = Modifier.matchParentSize())
                }

                Column(
                    modifier = Modifier.fillMaxWidth()
                ) {
                    // Header con Degradado rab (Estilo App)
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(150.dp) // Un poco más alto para elegancia
                            .clip(RoundedCornerShape(bottomStart = 45.dp, bottomEnd = 45.dp)) // ESTILO DE LA APP
                            .background(Brush.verticalGradient(listOf(RabGreen, RabCarrot))),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            AnimatedRabLogo(modifier = Modifier.scale(1.3f)) // Logo un poco más grande
                            Spacer(modifier = Modifier.height(12.dp))
                            Text(
                                "PREMIUM",
                                color = Color.White,
                                fontWeight = FontWeight.Black,
                                letterSpacing = 6.sp,
                                fontSize = 16.sp
                            )
                        }

                        // Botón cerrar sutil en la esquina
                        IconButton(
                            onClick = onDismiss,
                            modifier = Modifier
                                .align(Alignment.TopEnd)
                                .padding(12.dp)
                                .background(Color.White.copy(alpha = 0.2f), CircleShape)
                        ) {
                            Icon(Icons.Rounded.Close, "Cerrar", tint = Color.White)
                        }
                    }

                    Column(
                        modifier = Modifier
                            .verticalScroll(rememberScrollState())
                            .padding(horizontal = 24.dp, vertical = 20.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            "Desbloquea tu potencial",
                            fontSize = 22.sp,
                            fontWeight = FontWeight.Black,
                            color = TextDark,
                            textAlign = TextAlign.Center
                        )
                        Text(
                            "Obtén acceso ilimitado a todas las funciones",
                            fontSize = 15.sp,
                            color = TextGray,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.padding(top = 8.dp)
                        )

                        Spacer(modifier = Modifier.height(24.dp))

                        // Comparison Header simplificado
                        Row(Modifier.fillMaxWidth().padding(bottom = 12.dp)) {
                            Spacer(Modifier.weight(1f))
                            Text("Gratis", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = TextGray, modifier = Modifier.weight(0.3f), textAlign = TextAlign.Center)
                            Text("PRO", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = RabGreen, modifier = Modifier.weight(0.3f), textAlign = TextAlign.Center)
                        }

                        HorizontalDivider(color = Color.LightGray.copy(alpha=0.3f))

                        PaywallFeatureRow("Registro de Calorías", true, true)
                        PaywallFeatureRow("Análisis de Macros", false, true)
                        PaywallFeatureRow("Recetas con IA", false, true)
                        PaywallFeatureRow("Historial Ilimitado", false, true)
                        PaywallFeatureRow("Sin Anuncios", false, true)

                        Spacer(modifier = Modifier.height(32.dp))

                        // Pricing Cards DINÁMICAS (Usan los precios de RevenueCat)
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                            PricingOptionCard(
                                title = "Mensual",
                                price = monthlyPrice, // PRECIO REAL
                                period = "/mes",
                                isSelected = selectedPlan == "monthly",
                                onClick = { selectedPlan = "monthly" },
                                modifier = Modifier.weight(1f)
                            )
                            PricingOptionCard(
                                title = "Anual",
                                price = annualPrice, // PRECIO REAL
                                period = "/año",
                                badge = "AHORRA 33%",
                                isSelected = selectedPlan == "annual",
                                onClick = { selectedPlan = "annual" },
                                modifier = Modifier.weight(1f)
                            )
                        }

                        Spacer(modifier = Modifier.height(24.dp))

                        // Botón de Acción Principal (Estilo RabCarrot como "Guardar")
                        Button(
                            onClick = {
                                val packageToBuy = if (selectedPlan == "annual") {
                                    offerings?.current?.annual
                                } else {
                                    offerings?.current?.monthly
                                }
                                packageToBuy?.let { onBuy(it) }
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(56.dp)
                                .shadow(10.dp, RoundedCornerShape(28.dp), spotColor = RabCarrot.copy(alpha = 0.4f)),
                            colors = ButtonDefaults.buttonColors(containerColor = RabCarrot),
                            shape = RoundedCornerShape(28.dp),
                            enabled = offerings != null
                        ) {
                            if (offerings == null) {
                                CircularProgressIndicator(modifier = Modifier.size(24.dp), color = Color.White, strokeWidth = 2.dp)
                            } else {
                                Text("OBTENER PREMIUM", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                                Spacer(modifier = Modifier.width(8.dp))
                                Icon(Icons.Default.WorkspacePremium, null, tint = Color.White)
                            }
                        }

                        Spacer(modifier = Modifier.height(16.dp))

                        Text(
                            text = "Restaurar compras anteriores",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Medium,
                            color = TextGray.copy(alpha = 0.8f),
                            textDecoration = TextDecoration.Underline,
                            modifier = Modifier
                                .clip(RoundedCornerShape(50))
                                .clickable { onRestore() }
                                .padding(8.dp)
                        )

                        Spacer(modifier = Modifier.height(8.dp))
                    }
                }
            }
        }
        LaunchedEffect(Unit) {
            try {
                offerings = Purchases.sharedInstance.awaitOfferings()
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }
}

@Composable
fun SubtleConfettiRain(modifier: Modifier = Modifier) {
    val particles = remember {
        List(40) {
            ConfettiParticle(
                color = listOf(RabGreen, RabCarrot, Color(0xFFFFD700), Color(0xFF81D4FA)).random(),
                startX = Random.nextFloat(),
                speed = Random.nextFloat() * 0.5f + 0.2f,
                size = Random.nextFloat() * 5f + 2f,
                initialDelay = Random.nextFloat()
            )
        }
    }

    val infiniteTransition = rememberInfiniteTransition(label = "rain")
    val time by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(3500, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "time"
    )

    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height

        particles.forEach { p ->
            val currentProgress = (time + p.initialDelay) % 1f
            val y = currentProgress * h
            // Movimiento sinusoidal para simular caída de papel
            val x = p.startX * w + kotlin.math.sin(currentProgress * 4 * Math.PI).toFloat() * 15.dp.toPx()

            drawCircle(
                color = p.color.copy(alpha = 0.6f - (currentProgress * 0.4f)), // Desvanecer al caer
                radius = p.size.dp.toPx(),
                center = Offset(x, y)
            )
        }
    }
}

data class ConfettiParticle(
    val color: Color,
    val startX: Float,
    val speed: Float,
    val size: Float,
    val initialDelay: Float
)

@Composable
fun PaywallFeatureRow(label: String, free: Boolean, premium: Boolean) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            label,
            fontSize = 14.sp,
            color = TextDark,
            fontWeight = FontWeight.Medium,
            modifier = Modifier.weight(1f).padding(end = 4.dp)
        )

        Box(Modifier.weight(0.3f), contentAlignment = Alignment.Center) {
            if (free) Icon(Icons.Rounded.Check, null, tint = TextGray, modifier = Modifier.size(20.dp))
            else Icon(Icons.Rounded.Close, null, tint = Color.LightGray.copy(alpha=0.3f), modifier = Modifier.size(18.dp))
        }

        Box(Modifier.weight(0.3f), contentAlignment = Alignment.Center) {
            if (premium) {
                Box(
                    modifier = Modifier.size(24.dp).background(RabGreen.copy(alpha=0.1f), CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Rounded.Check, null, tint = RabGreen, modifier = Modifier.size(16.dp))
                }
            }
            else Icon(Icons.Rounded.Close, null, tint = Color.LightGray, modifier = Modifier.size(18.dp))
        }
    }
    HorizontalDivider(color = Color.LightGray.copy(alpha=0.1f))
}

@Composable
fun PricingOptionCard(
    title: String,
    price: String,
    period: String,
    badge: String? = null,
    isSelected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    // Colores dinámicos según selección
    val borderColor = if (isSelected) RabGreen else Color(0xFFEEEEEE)
    val borderWidth = if (isSelected) 2.dp else 1.dp
    val bgColor = if (isSelected) RabGreen.copy(alpha = 0.04f) else Color.White
    val titleColor = if (isSelected) RabGreen else TextGray

    Box(modifier = modifier
        .height(150.dp)
        .clip(RoundedCornerShape(24.dp))
        .background(bgColor)
        .border(borderWidth, borderColor, RoundedCornerShape(24.dp))
        .clickable { onClick() }
    ) {
        if (badge != null) {
            Surface(
                color = RabCarrot,
                shape = RoundedCornerShape(bottomEnd = 16.dp),
                modifier = Modifier.align(Alignment.TopStart),
                shadowElevation = 2.dp
            ) {
                Text(
                    text = badge,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White,
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                )
            }
        }

        Column(
            modifier = Modifier.fillMaxSize().padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Text(title, fontSize = 16.sp, color = titleColor, fontWeight = FontWeight.Bold)
            Spacer(modifier = Modifier.height(10.dp))
            // Usamos maxLines para que el precio no rompa la UI si es muy largo
            Text(price, fontSize = 26.sp, fontWeight = FontWeight.Black, color = TextDark, maxLines = 1, textAlign = TextAlign.Center)
            Text(period, fontSize = 13.sp, color = TextGray)
        }

        if (isSelected) {
            Box(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(12.dp)
                    .size(24.dp)
                    .background(RabGreen, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(Icons.Rounded.Check, null, tint = Color.White, modifier = Modifier.size(14.dp))
            }
        }
    }
}