package com.cfdevelopment.RabEat.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.cfdevelopment.RabEat.R
import com.cfdevelopment.RabEat.ui.components.rabDataCard
import com.cfdevelopment.RabEat.ui.components.RabNumberPickerSheet
import com.cfdevelopment.RabEat.ui.theme.RabCarrot
import com.cfdevelopment.RabEat.ui.theme.RabGreen
import com.cfdevelopment.RabEat.ui.viewmodel.OnboardingViewModel

@Composable
fun PhysicalDataScreen(
    viewModel: OnboardingViewModel,
    onBack: () -> Unit,
    onNext: () -> Unit
) {
    var showWeightPicker by remember { mutableStateOf(false) }
    var showHeightPicker by remember { mutableStateOf(false) }
    var showAgePicker by remember { mutableStateOf(false) }

    val scrollState = rememberScrollState()

    // Selectores (Bottom Sheets)
    if (showWeightPicker) RabNumberPickerSheet("Selecciona tu Peso", (30..150).toList(), viewModel.weight, "kg", { showWeightPicker = false }) { viewModel.weight = it; showWeightPicker = false }
    if (showHeightPicker) RabNumberPickerSheet("Selecciona tu Altura", (100..230).toList(), viewModel.height, "cm", { showHeightPicker = false }) { viewModel.height = it; showHeightPicker = false }
    if (showAgePicker) RabNumberPickerSheet("Selecciona tu Edad", (10..100).toList(), viewModel.age, "años", { showAgePicker = false }) { viewModel.age = it; showAgePicker = false }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(RabGreen, RabCarrot)))
    ) {
        // --- CABECERA (Solo Barras de Progreso) ---
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 60.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Se eliminó AnimatedRabLogo() de aquí como pediste

            // BARRAS DE PROGRESO (Paso 2 de 4)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 40.dp),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                // Barra 1 y 2 activas
                Box(modifier = Modifier.weight(1f).height(4.dp).background(Color.White, RoundedCornerShape(2.dp)))
                Box(modifier = Modifier.weight(1f).height(4.dp).background(Color.White, RoundedCornerShape(2.dp)))
                // Barras 3 y 4 inactivas
                Box(modifier = Modifier.weight(1f).height(4.dp).background(Color.White.copy(alpha = 0.4f), RoundedCornerShape(2.dp)))
                Box(modifier = Modifier.weight(1f).height(4.dp).background(Color.White.copy(alpha = 0.4f), RoundedCornerShape(2.dp)))
            }
        }

        // --- TARJETA FLOTANTE ---
        Card(
            modifier = Modifier
                .align(Alignment.Center)
                .fillMaxWidth()
                .padding(start = 24.dp, end = 24.dp, top = 100.dp, bottom = 40.dp) // Top ajustado ligeramente
                .wrapContentHeight(),
            shape = RoundedCornerShape(32.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            elevation = CardDefaults.cardElevation(defaultElevation = 10.dp)
        ) {
            Column(
                modifier = Modifier
                    .padding(24.dp)
                    .fillMaxWidth()
                    .verticalScroll(scrollState),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {

                // --- IMAGEN DEL CONEJO (Rabit Sobre Ti) ---
                // Reemplaza al icono de género anterior
                Image(
                    painter = painterResource(id = R.drawable.rabitsobreti),
                    contentDescription = "Rab Sobre Ti",
                    modifier = Modifier
                        .size(130.dp) // Tamaño ajustado para que se vea bien
                        .padding(bottom = 8.dp)
                )

                Spacer(modifier = Modifier.height(8.dp))

                Text("Sobre ti", fontSize = 28.sp, fontWeight = FontWeight.Black, color = Color.Black)

                Spacer(modifier = Modifier.height(8.dp))

                Text("Necesitamos estos datos para calibrar tu plan.", color = Color.Gray, textAlign = TextAlign.Center, fontSize = 15.sp)

                Spacer(modifier = Modifier.height(32.dp))

                // DATOS (Filas organizadas)
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    rabDataCard("Peso (kg)", "${viewModel.weight}", Modifier.weight(1f)) { showWeightPicker = true }
                    rabDataCard("Altura (cm)", "${viewModel.height}", Modifier.weight(1f)) { showHeightPicker = true }
                }

                Spacer(modifier = Modifier.height(16.dp))

                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    rabDataCard("Edad", "${viewModel.age}", Modifier.weight(1f)) { showAgePicker = true }

                    // Selector de Género Compacto
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Género", fontSize = 12.sp, color = Color.Gray, fontWeight = FontWeight.Bold)
                        Spacer(modifier = Modifier.height(8.dp))
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                            GenderButton(Icons.Default.Male, "H", viewModel.gender == "Hombre") { viewModel.gender = "Hombre" }
                            GenderButton(Icons.Default.Female, "M", viewModel.gender == "Mujer") { viewModel.gender = "Mujer" }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(40.dp))

                // BOTÓN SIGUIENTE
                Button(
                    onClick = onNext,
                    modifier = Modifier.fillMaxWidth().height(55.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = Color.Transparent),
                    contentPadding = PaddingValues(),
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(Brush.horizontalGradient(listOf(RabGreen, RabCarrot)), RoundedCornerShape(16.dp)),
                        contentAlignment = Alignment.Center
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text("Siguiente", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 17.sp)
                            Spacer(modifier = Modifier.width(8.dp))
                            Icon(Icons.Default.ArrowForward, contentDescription = null, tint = Color.White)
                        }
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))
                TextButton(onClick = onBack) { Text("Volver", color = Color.Gray) }
            }
        }
    }
}

@Composable
fun RowScope.GenderButton(icon: ImageVector, label: String, selected: Boolean, onClick: () -> Unit) {
    Box(modifier = Modifier.weight(1f).height(55.dp).clip(RoundedCornerShape(12.dp)).background(if (selected) RabGreen else Color(0xFFFAFAFA)).clickable { onClick() }, contentAlignment = Alignment.Center) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Icon(icon, contentDescription = label, tint = if (selected) Color.White else Color.Gray, modifier = Modifier.size(20.dp))
        }
    }
}