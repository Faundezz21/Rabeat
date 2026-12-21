package com.cfdevelopment.RabEat.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.cfdevelopment.RabEat.ui.theme.TextDark
import com.cfdevelopment.RabEat.ui.theme.TextGray
import com.cfdevelopment.RabEat.ui.theme.RabCarrot
import com.cfdevelopment.RabEat.ui.theme.RabGreen
import com.cfdevelopment.RabEat.ui.viewmodel.OnboardingViewModel

@Composable
fun DailySummaryDialog(
    viewModel: OnboardingViewModel,
    onDismiss: () -> Unit
) {
    Dialog(onDismissRequest = onDismiss) {
        Card(
            shape = RoundedCornerShape(28.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            elevation = CardDefaults.cardElevation(8.dp)
        ) {
            Column(
                modifier = Modifier
                    .padding(24.dp)
                    .verticalScroll(rememberScrollState()), // Permite scroll si el contenido es largo
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // Título del Diálogo
                Text(
                    "Resumen Diario",
                    fontSize = 26.sp,
                    fontWeight = FontWeight.Bold,
                    color = TextDark
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    "¡Aquí está tu progreso de hoy!",
                    fontSize = 14.sp,
                    color = TextGray
                )
                Spacer(modifier = Modifier.height(24.dp))

                // --- Resumen de Calorías ---
                SummarySection(
                    title = "Calorías",
                    icon = Icons.Rounded.Fastfood,
                    iconColor = RabCarrot
                ) {
                    SummaryMetricRow("Consumidas", "${viewModel.totalCalories} kcal")
                    SummaryMetricRow("Meta", "${viewModel.dailyCalories} kcal")
                    SummaryMetricRow("Restantes", "${viewModel.getRemainingCalories()} kcal",
                        valueColor = if (viewModel.getRemainingCalories() < 0) MaterialTheme.colorScheme.error else TextDark)
                }
                Spacer(modifier = Modifier.height(16.dp))

                // --- Resumen de Macros ---
                SummarySection(
                    title = "Macronutrientes",
                    icon = Icons.Rounded.RestaurantMenu,
                    iconColor = RabGreen
                ) {
                    if (viewModel.isPremium) {
                        SummaryMetricRow("Proteína", "${viewModel.totalProtein}/${viewModel.proteinGoal} g")
                        SummaryMetricRow("Carbohidratos", "${viewModel.totalCarbs}/${viewModel.carbsGoal} g")
                        SummaryMetricRow("Grasas", "${viewModel.totalFat}/${viewModel.fatGoal} g")
                    } else {
                        Text(
                            "Macros disponibles en rab Premium ⭐",
                            textAlign = TextAlign.Center,
                            fontSize = 14.sp,
                            color = TextGray,
                            modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp)
                        )
                    }
                }
                Spacer(modifier = Modifier.height(16.dp))

                // --- Resumen de Hidratación ---
                SummarySection(
                    title = "Hidratación",
                    icon = Icons.Rounded.WaterDrop,
                    iconColor = Color(0xFF039BE5)
                ) {
                    SummaryMetricRow("Consumida", "${viewModel.waterIntake * 250} ml")
                    SummaryMetricRow("Meta", "${viewModel.waterGoal} ml")
                }
                Spacer(modifier = Modifier.height(16.dp))

                // --- Resumen de Actividad/Quema ---
                SummarySection(
                    title = "Actividad",
                    icon = Icons.Rounded.LocalFireDepartment,
                    iconColor = RabCarrot
                ) {
                    SummaryMetricRow("Quemadas (Ejercicio)", "${viewModel.totalCaloriesBurned} kcal")
                    SummaryMetricRow("Meta de quema", "${viewModel.workoutCalorieGoal} kcal")
                    if (viewModel.fastingTimeInHours > 0) {
                        SummaryMetricRow("Ayuno", "${viewModel.fastingTimeInHours} h (${viewModel.fastingCaloriesBurned} kcal)")
                    }
                }
                Spacer(modifier = Modifier.height(24.dp))

                // Botón de Cerrar
                Button(
                    onClick = onDismiss,
                    colors = ButtonDefaults.buttonColors(containerColor = RabGreen),
                    shape = RoundedCornerShape(50),
                    modifier = Modifier.fillMaxWidth().height(52.dp)
                ) {
                    Text("Cerrar", fontWeight = FontWeight.Bold, fontSize = 16.sp, color = Color.White)
                }
            }
        }
    }
}

@Composable
fun SummarySection(
    title: String,
    icon: ImageVector,
    iconColor: Color,
    content: @Composable () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(bottom = 8.dp)
        ) {
            Icon(
                icon,
                contentDescription = null,
                tint = iconColor,
                modifier = Modifier.size(24.dp)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                title,
                fontSize = 20.sp,
                fontWeight = FontWeight.SemiBold,
                color = TextDark
            )
        }
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(Color(0xFFF5F5F5), RoundedCornerShape(16.dp))
                .padding(16.dp)
        ) {
            content()
        }
    }
}

@Composable
fun SummaryMetricRow(
    label: String,
    value: String,
    labelColor: Color = TextGray,
    valueColor: Color = TextDark
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(label, fontSize = 15.sp, color = labelColor)
        Text(value, fontSize = 16.sp, fontWeight = FontWeight.Medium, color = valueColor)
    }
}