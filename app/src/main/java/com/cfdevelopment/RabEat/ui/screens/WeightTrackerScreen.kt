package com.cfdevelopment.RabEat.ui.screens

import android.graphics.Paint
import android.graphics.Typeface
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.rounded.ArrowBack
import androidx.compose.material.icons.rounded.MonitorWeight
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.*
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.drawIntoCanvas
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.cfdevelopment.RabEat.R
import com.cfdevelopment.RabEat.ui.components.RabNumberPickerSheet
import com.cfdevelopment.RabEat.ui.theme.*
import com.cfdevelopment.RabEat.ui.viewmodel.OnboardingViewModel
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Locale

// Modelo interno
data class ChartPoint(
    val date: LocalDate,
    val weight: Float
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun WeightTrackerScreen(
    navController: NavController,
    viewModel: OnboardingViewModel
) {
    // --- LÓGICA DE DATOS ---
    val weightHistory = remember(viewModel.statsHistory, viewModel.weight) {
        val history = viewModel.statsHistory.entries
            .filter { it.value.weight != null && it.value.weight > 0 }
            .map {
                try {
                    ChartPoint(LocalDate.parse(it.key), it.value.weight.toFloat())
                } catch (e: Exception) {
                    null
                }
            }
            .filterNotNull()
            .toMutableList()

        val today = LocalDate.now()
        if (history.none { it.date == today } && viewModel.weight > 0) {
            history.add(ChartPoint(today, viewModel.weight.toFloat()))
        }
        history.sortedBy { it.date }
    }

    val currentWeight = viewModel.weight.toFloat()
    // Altura fallback si no está en el VM
    val userHeightCm = viewModel.height.takeIf { it > 0 } ?: 175

    var showAddDialog by remember { mutableStateOf(false) }

    // --- UI PRINCIPAL ---
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(RabGreen, RabCarrot)))
    ) {
        // 1. CABECERA
        Column(modifier = Modifier.fillMaxSize()) {

            // Top Bar
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 40.dp, start = 20.dp, end = 20.dp, bottom = 10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .clip(CircleShape)
                        .background(Color.White.copy(alpha = 0.2f))
                        .clickable { navController.popBackStack() },
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Rounded.ArrowBack, contentDescription = "Volver", tint = Color.White)
                }
            }

            // Header con Texto e Imagen Grande
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Tu Balance\nCorporal",
                        fontSize = 32.sp,
                        fontWeight = FontWeight.Black,
                        color = Color.White,
                        lineHeight = 36.sp
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "Visualiza tu evolución y mantén el control.",
                        fontSize = 14.sp,
                        color = Color.White.copy(alpha = 0.9f),
                        lineHeight = 20.sp
                    )
                }

                // Imagen Grande Solicitada
                Image(
                    painter = painterResource(id = R.drawable.img_weight),
                    contentDescription = null,
                    modifier = Modifier
                        .size(130.dp)
                        .offset(x = 10.dp),
                    contentScale = ContentScale.Fit
                )
            }

            Spacer(modifier = Modifier.height(20.dp))

            // 2. CONTENIDO (Hoja Blanca)
            Surface(
                modifier = Modifier.fillMaxSize(),
                shape = RoundedCornerShape(topStart = 35.dp, topEnd = 35.dp),
                color = Color(0xFFF8F9FA)
            ) {
                Box(modifier = Modifier.fillMaxSize()) {
                    LazyColumn(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(horizontal = 20.dp),
                        contentPadding = PaddingValues(top = 30.dp, bottom = 100.dp),
                        verticalArrangement = Arrangement.spacedBy(20.dp)
                    ) {

                        // Tarjeta Peso + Gráfico
                        item {
                            ProfessionalProgressCard(
                                currentWeight = currentWeight,
                                history = weightHistory
                            )
                        }

                        // Tarjeta de IMC
                        item {
                            BMICard(weight = currentWeight, heightCm = userHeightCm)
                        }

                        // Título Historial
                        item {
                            Text(
                                "Historial Reciente",
                                fontWeight = FontWeight.Bold,
                                fontSize = 18.sp,
                                color = TextDark,
                                modifier = Modifier.padding(top = 10.dp, start = 4.dp)
                            )
                        }

                        // Lista Historial
                        items(weightHistory.sortedByDescending { it.date }) { entry ->
                            WeightHistoryItemRow(entry)
                        }
                    }

                    // FAB
                    Box(
                        modifier = Modifier
                            .align(Alignment.BottomEnd)
                            .padding(24.dp)
                    ) {
                        FloatingActionButton(
                            onClick = { showAddDialog = true },
                            containerColor = RabGreen,
                            contentColor = Color.White,
                            shape = CircleShape,
                            elevation = FloatingActionButtonDefaults.elevation(8.dp)
                        ) {
                            Icon(Icons.Default.Add, contentDescription = "Registrar", modifier = Modifier.size(28.dp))
                        }
                    }
                }
            }
        }
    }

    if (showAddDialog) {
        RabNumberPickerSheet(
            title = "Registrar Peso de Hoy",
            options = (30..250).toList(),
            initialValue = currentWeight.toInt(),
            unit = "kg",
            onDismiss = { showAddDialog = false },
            onValueSelected = { viewModel.updateWeight(it) }
        )
    }
}

// --- COMPONENTES UI ---

@Composable
fun BMICard(weight: Float, heightCm: Int) {
    // Calculo IMC
    val heightM = heightCm / 100f
    val bmi = if (heightM > 0) weight / (heightM * heightM) else 0f

    // Determinar Categoría y Color
    val (category, color, description) = when {
        bmi < 18.5 -> Triple("Bajo Peso", Color(0xFF42A5F5), "Es importante nutrirse bien.")
        bmi < 25.0 -> Triple("Peso Normal", RabGreen, "¡Excelente trabajo!")
        bmi < 30.0 -> Triple("Sobrepeso", RabCarrot, "Cuidemos las porciones.")
        else -> Triple("Obesidad", Color(0xFFEF5350), "Consulta a un especialista.")
    }

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(28.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(4.dp)
    ) {
        Column(modifier = Modifier.padding(24.dp)) {
            // Header IMC
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "IMC (Índice de Masa Corporal)",
                        fontSize = 12.sp,
                        color = TextGray,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = category,
                        fontSize = 22.sp,
                        fontWeight = FontWeight.Black,
                        color = color
                    )
                }

                // Badge con el valor
                Surface(
                    color = color.copy(alpha = 0.1f),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text(
                        text = "%.1f".format(bmi),
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = color,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            // Barra Visual de IMC
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(12.dp)
                    .clip(RoundedCornerShape(50))
                    .background(Color(0xFFEEEEEE))
            ) {
                Row(modifier = Modifier.fillMaxSize()) {
                    Box(modifier = Modifier.weight(18.5f).fillMaxHeight().background(Color(0xFF42A5F5))) // Bajo
                    Box(modifier = Modifier.weight(6.5f).fillMaxHeight().background(RabGreen)) // Normal (18.5-25)
                    Box(modifier = Modifier.weight(5f).fillMaxHeight().background(RabCarrot)) // Sobrepeso (25-30)
                    Box(modifier = Modifier.weight(10f).fillMaxHeight().background(Color(0xFFEF5350))) // Obesidad
                }
            }

            // Indicador
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(14.dp)
            ) {
                val visualBMI = bmi.coerceIn(10f, 40f)
                // Aquí usamos un cálculo simple para posicionar la flecha si usáramos BoxWithConstraints.
                // Como simplificación visual, dejamos la barra de colores.
            }

            // Leyenda de Colores con NOMBRE ÚNICO
            Spacer(modifier = Modifier.height(12.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                BMILegendItem(color = Color(0xFF42A5F5), text = "Bajo")
                BMILegendItem(color = RabGreen, text = "Normal")
                BMILegendItem(color = RabCarrot, text = "Alto")
                BMILegendItem(color = Color(0xFFEF5350), text = "Obesidad")
            }
        }
    }
}

// RENOMBRADO A BMILegendItem PARA EVITAR CONFLICTO
@Composable
fun BMILegendItem(color: Color, text: String) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(modifier = Modifier.size(8.dp).background(color, CircleShape))
        Spacer(modifier = Modifier.width(4.dp))
        Text(text, fontSize = 10.sp, color = TextGray)
    }
}

@Composable
fun ProfessionalProgressCard(
    currentWeight: Float,
    history: List<ChartPoint>
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(32.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(6.dp)
    ) {
        Column(modifier = Modifier.padding(24.dp)) {
            // Header del Peso
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = "PESO ACTUAL",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    color = TextGray.copy(alpha = 0.6f),
                    letterSpacing = 1.5.sp
                )
                Row(verticalAlignment = Alignment.Bottom) {
                    Text(
                        text = "%.1f".format(currentWeight),
                        fontSize = 64.sp,
                        fontWeight = FontWeight.Black,
                        color = TextDark,
                        letterSpacing = (-2).sp
                    )
                    Text(
                        "kg",
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold,
                        color = RabGreen,
                        modifier = Modifier.padding(bottom = 12.dp, start = 4.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(30.dp))

            // Gráfico Profesional
            Box(modifier = Modifier.fillMaxWidth().height(250.dp)) {
                if (history.size < 2) {
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        Text(
                            "Registra al menos 2 días para\nver tu gráfica de evolución.",
                            textAlign = TextAlign.Center,
                            color = TextGray
                        )
                    }
                } else {
                    ProfessionalLineChart(history = history)
                }
            }
        }
    }
}

@Composable
fun ProfessionalLineChart(history: List<ChartPoint>) {
    val weights = history.map { it.weight }
    val maxWeight = weights.maxOrNull() ?: 100f
    val minWeight = weights.minOrNull() ?: 0f

    val rangeBuffer = (maxWeight - minWeight).coerceAtLeast(1f) * 0.2f
    val yMax = maxWeight + rangeBuffer
    val yMin = (minWeight - rangeBuffer).coerceAtLeast(0f)
    val yRange = yMax - yMin

    val dateFormatter = DateTimeFormatter.ofPattern("dd/MM")
    val lineColor = RabGreen
    val gridColor = Color.Gray.copy(alpha = 0.1f)

    val textPaint = remember {
        Paint().apply {
            color = android.graphics.Color.parseColor("#9E9E9E")
            textSize = 30f
            textAlign = Paint.Align.RIGHT
            typeface = Typeface.DEFAULT_BOLD
        }
    }
    val dateTextPaint = remember {
        Paint().apply {
            color = android.graphics.Color.parseColor("#9E9E9E")
            textSize = 28f
            textAlign = Paint.Align.CENTER
        }
    }

    Canvas(modifier = Modifier.fillMaxSize().padding(start = 10.dp, bottom = 20.dp, end = 10.dp)) {
        val width = size.width
        val height = size.height
        val labelWidth = 50f
        val chartWidth = width - labelWidth
        val xStep = chartWidth / (history.size - 1).coerceAtLeast(1)

        // Grid
        val gridSteps = 4
        for (i in 0..gridSteps) {
            val yRatio = i.toFloat() / gridSteps
            val yPos = height * yRatio
            val weightVal = yMax - (yRange * yRatio)

            drawLine(
                color = gridColor,
                start = Offset(labelWidth, yPos),
                end = Offset(width, yPos),
                strokeWidth = 1.dp.toPx()
            )
            drawIntoCanvas {
                it.nativeCanvas.drawText("%.0f".format(weightVal), labelWidth - 10f, yPos + 10f, textPaint)
            }
        }

        // Puntos
        val points = history.mapIndexed { index, entry ->
            val x = labelWidth + (index * xStep)
            val normalizedY = (entry.weight - yMin) / yRange
            val y = height - (normalizedY * height)
            Offset(x, y)
        }

        // Curva Bezier
        val path = Path()
        val fillPath = Path()

        if (points.isNotEmpty()) {
            path.moveTo(points.first().x, points.first().y)
            fillPath.moveTo(points.first().x, height)
            fillPath.lineTo(points.first().x, points.first().y)

            for (i in 0 until points.size - 1) {
                val p0 = points[i]
                val p1 = points[i + 1]
                val controlPoint1 = Offset(p0.x + (p1.x - p0.x) / 2, p0.y)
                val controlPoint2 = Offset(p0.x + (p1.x - p0.x) / 2, p1.y)
                path.cubicTo(controlPoint1.x, controlPoint1.y, controlPoint2.x, controlPoint2.y, p1.x, p1.y)
                fillPath.cubicTo(controlPoint1.x, controlPoint1.y, controlPoint2.x, controlPoint2.y, p1.x, p1.y)
            }
            fillPath.lineTo(points.last().x, height)
            fillPath.close()
        }

        // Relleno
        drawPath(
            path = fillPath,
            brush = Brush.verticalGradient(
                colors = listOf(RabGreen.copy(alpha = 0.3f), RabGreen.copy(alpha = 0.0f)),
                startY = 0f, endY = height
            )
        )

        // Línea
        drawPath(
            path = path,
            color = lineColor,
            style = Stroke(width = 4.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round)
        )

        // Puntos y Fechas
        val stepForDates = (history.size / 4).coerceAtLeast(1)
        points.forEachIndexed { index, point ->
            drawCircle(Color.White, radius = 5.dp.toPx(), center = point)
            drawCircle(lineColor, radius = 5.dp.toPx(), center = point, style = Stroke(width = 2.dp.toPx()))

            if (index == 0 || index == points.lastIndex || index % stepForDates == 0) {
                val dateStr = history[index].date.format(dateFormatter)
                drawIntoCanvas {
                    it.nativeCanvas.drawText(dateStr, point.x, height + 40f, dateTextPaint)
                }
            }
        }
    }
}

@Composable
fun WeightHistoryItemRow(entry: ChartPoint) {
    val dateFormatter = DateTimeFormatter.ofPattern("EEEE d 'de' MMMM", Locale("es", "ES"))

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(20.dp))
            .background(Color.White)
            .padding(16.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier.size(48.dp).background(Color(0xFFF5F5F5), CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(Icons.Rounded.MonitorWeight, null, tint = RabGreen, modifier = Modifier.size(24.dp))
            }
            Spacer(modifier = Modifier.width(16.dp))
            Column {
                Text(
                    text = entry.date.format(dateFormatter).replaceFirstChar { it.uppercase() },
                    fontWeight = FontWeight.SemiBold,
                    color = TextDark,
                    fontSize = 15.sp
                )
                Text("Registro completado", fontSize = 12.sp, color = TextGray)
            }
        }
        Text(
            text = "%.1f kg".format(entry.weight),
            fontWeight = FontWeight.Bold,
            fontSize = 16.sp,
            color = TextDark
        )
    }
}