package com.cfdevelopment.RabEat.ui.screens

import android.app.Activity
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.cfdevelopment.RabEat.R
import com.revenuecat.purchases.Package
import com.cfdevelopment.RabEat.ui.components.*
import com.cfdevelopment.RabEat.ui.theme.RabTheme
import com.cfdevelopment.RabEat.ui.viewmodel.PaywallViewModel
import com.cfdevelopment.RabEat.ui.theme.RabGreen
import com.cfdevelopment.RabEat.ui.theme.RabCarrot

@Composable
fun PaywallScreen(
    paywallViewModel: PaywallViewModel = viewModel(),
    onClose: () -> Unit,
    onPurchaseSuccess: () -> Unit
) {
    val activity = LocalContext.current as Activity
    val offerings by paywallViewModel.offerings.collectAsState()
    val isLoading by paywallViewModel.isLoading.collectAsState()
    val errorMessage by paywallViewModel.errorMessage.collectAsState()

    // Estado para saber qué plan está seleccionado
    var selectedPackage by remember { mutableStateOf<Package?>(null) }

    // Seleccionar el plan anual por defecto si está disponible
    LaunchedEffect(offerings) {
        if (selectedPackage == null) {
            selectedPackage = offerings.firstOrNull { it.identifier.contains("yearly") || it.identifier.contains("anual") }
                ?: offerings.firstOrNull()
        }
    }

    // Mostrar errores en un Snackbar
    val snackbarHostState = remember { SnackbarHostState() }
    LaunchedEffect(errorMessage) {
        errorMessage?.let {
            snackbarHostState.showSnackbar(it)
            paywallViewModel.clearError() // Limpiar el error después de mostrarlo
        }
    }

    Scaffold(
        snackbarHost = { SnackbarHost(snackbarHostState) },
        containerColor = Color.Transparent // Importante para ver el degradado del Box
    ) { paddingValues ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.White)
        ) {
            // Fondo Degradado Superior
            androidx.compose.foundation.Canvas(
                modifier = Modifier.fillMaxWidth().height(350.dp)
            ) {
                val path = Path().apply {
                    moveTo(0f, 0f)
                    lineTo(size.width, 0f)
                    lineTo(size.width, size.height - 100f)
                    quadraticBezierTo(
                        size.width / 2, size.height,
                        0f, size.height - 100f
                    )
                    close()
                }
                clipPath(path) {
                    drawRect(brush = Brush.verticalGradient(listOf(RabGreen, RabCarrot)))
                }
            }

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues)
                    .verticalScroll(rememberScrollState()),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Spacer(modifier = Modifier.height(60.dp))
                AnimatedRabLogo(modifier = Modifier.scale(1.5f))
                Spacer(modifier = Modifier.height(16.dp))

                Text(
                    text = "Pásate a RabEat Premium",
                    fontSize = 28.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White,
                    textAlign = TextAlign.Center
                )

                Text(
                    text = "Desbloquea todas las funciones y alcanza tus metas más rápido.",
                    textAlign = TextAlign.Center,
                    color = Color.White.copy(alpha = 0.8f),
                    modifier = Modifier.padding(horizontal = 24.dp)
                )
                
                Spacer(modifier = Modifier.height(24.dp))

                // --- Opciones de Suscripción ---
                Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                    offerings.forEach { pkg ->
                        val isSelected = selectedPackage == pkg
                        val isBestValue = pkg.identifier.contains("yearly") || pkg.identifier.contains("anual")

                        SubscriptionPlanCard(
                            planName = if (isBestValue) "Anual" else "Mensual",
                            price = pkg.product.price.formatted,
                            billingPeriod = if (isBestValue) "12 meses • Ahorra 40%" else "Facturado cada mes",
                            isSelected = isSelected,
                            isBestValue = isBestValue,
                            onClick = { selectedPackage = pkg }
                        )
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                // --- Tabla de Comparación ---
                PremiumFeatureComparison()

                // --- Botón de CTA y Footer ---
                Spacer(modifier = Modifier.weight(1f, fill = false))
                Button(
                    onClick = {
                        selectedPackage?.let {
                            paywallViewModel.purchasePackage(activity, it, onSuccess = onPurchaseSuccess)
                        }
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp)
                        .height(56.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = RabGreen),
                    shape = RoundedCornerShape(16.dp),
                    enabled = !isLoading && selectedPackage != null
                ) {
                    if (isLoading) {
                        CircularProgressIndicator(modifier = Modifier.size(24.dp), color = Color.White, strokeWidth = 2.dp)
                    } else {
                        Text("Continuar", fontSize = 18.sp, fontWeight = FontWeight.Bold)
                    }
                }

                PaywallFooter(onRestoreClick = { /* TODO: Lógica para restaurar compras */ })
                Spacer(modifier = Modifier.height(16.dp))
            }

            // Botón de cerrar/atrás
            IconButton(onClick = onClose, modifier = Modifier.align(Alignment.TopStart).padding(8.dp)) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Cerrar", tint = Color.White)
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun PaywallScreenPreview() {
    RabTheme {
        // Para la preview, creamos un ViewModel falso que no hace llamadas de red
        val fakeViewModel = PaywallViewModel()
        PaywallScreen(paywallViewModel = fakeViewModel, onClose = {}, onPurchaseSuccess = {})
    }
}