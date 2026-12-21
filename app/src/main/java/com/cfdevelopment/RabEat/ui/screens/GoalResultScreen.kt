package com.cfdevelopment.RabEat.ui.screens

import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import android.net.Uri
import android.widget.Toast
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.*
import androidx.compose.animation.fadeIn
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.cfdevelopment.RabEat.R
import com.cfdevelopment.RabEat.ui.components.PaywallDialog
import com.cfdevelopment.RabEat.ui.components.RabNumberPickerSheet
import com.cfdevelopment.RabEat.ui.theme.RabCarrot
import com.cfdevelopment.RabEat.ui.theme.RabGreen
import com.cfdevelopment.RabEat.ui.viewmodel.AuthViewModel
import com.cfdevelopment.RabEat.ui.viewmodel.AuthState
import com.cfdevelopment.RabEat.ui.viewmodel.OnboardingViewModel
import com.revenuecat.purchases.PurchaseParams
import com.revenuecat.purchases.Purchases
import com.revenuecat.purchases.awaitPurchase
import com.revenuecat.purchases.interfaces.LogInCallback
import com.revenuecat.purchases.CustomerInfo
import com.revenuecat.purchases.PurchasesError
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlin.math.cos
import kotlin.math.sin
import kotlin.random.Random

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GoalResultScreen(
    viewModel: OnboardingViewModel,
    authViewModel: AuthViewModel,
    onBack: () -> Unit,
    onLoginSuccess: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val snackbarHostState = remember { SnackbarHostState() }

    // Estados
    var showConfetti by remember { mutableStateOf(false) }
    var showPaywall by remember { mutableStateOf(false) }
    var showEditCalories by remember { mutableStateOf(false) }
    var startAnimation by remember { mutableStateOf(false) }

    val authState by authViewModel.authState.collectAsState()

    // Función auxiliar para obtener la Activity
    fun Context.findActivity(): Activity? {
        var ctx = this
        while (ctx is ContextWrapper) {
            if (ctx is Activity) return ctx
            ctx = ctx.baseContext
        }
        return null
    }

    // Animación de entrada
    LaunchedEffect(Unit) {
        startAnimation = true
    }

    // Observar login exitoso
    // Observar login exitoso
    LaunchedEffect(Unit) {
        authViewModel.googleUserData.collectLatest { userData -> // <--- AQUÍ se crea la variable userData

            // 1. ACTUALIZAR UI Y GUARDAR DATOS (INCLUYENDO EMAIL)
            viewModel.handleGoogleSignIn(
                displayName = userData.userName,
                email = userData.email, // <--- ¡AQUÍ ESTÁ LA CLAVE!
                profilePictureUri = userData.profilePictureUrl?.let { Uri.parse(it) }
            )
            // 2. CÓDIGO DE REVENUECAT (Tiene que estar DENTRO de estas llaves)
            userData.userId.let { uid ->
                // Nota: logIn requiere LogInCallback. Si da error, asegúrate de tener los imports arriba.
                Purchases.sharedInstance.logIn(uid, object : LogInCallback {
                    override fun onReceived(customerInfo: CustomerInfo, created: Boolean) {
                        android.util.Log.d("RevenueCat", "Login exitoso para: $uid")
                    }

                    override fun onError(error: PurchasesError) {
                        android.util.Log.e("RevenueCat", "Error login RC: ${error.message}")
                    }
                })
            }

            // 3. Finalizar proceso visual
            viewModel.markDataAsReady()
            showConfetti = true
            delay(2500)
            onLoginSuccess()

        } // <--- Esta llave es la que cierra el alcance de userData
    }

    // Manejo de errores de Auth
    LaunchedEffect(authState) {
        if (authState is AuthState.Error) {
            snackbarHostState.showSnackbar((authState as AuthState.Error).message)
            authViewModel.resetAuthState()
        }
    }

    Scaffold(
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
        containerColor = Color.Transparent
    ) { padding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .background(Brush.verticalGradient(listOf(RabGreen, RabCarrot)))
        ) {
            // Fondo decorativo
            Canvas(modifier = Modifier.fillMaxSize()) {
                drawCircle(color = Color.White.copy(alpha = 0.1f), center = Offset(size.width * 0.2f, size.height * 0.2f), radius = size.width * 0.3f)
                drawCircle(color = Color.White.copy(alpha = 0.05f), center = Offset(size.width * 0.8f, size.height * 0.8f), radius = size.width * 0.4f)
            }

            // --- CABECERA ---
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 60.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // Solo las barras de progreso
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 40.dp),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    repeat(4) {
                        Box(modifier = Modifier.weight(1f).height(4.dp).background(Color.White, RoundedCornerShape(2.dp)))
                    }
                }
            }

            // --- ANIMACIÓN DE CONFETI (FONDO SUPERIOR) ---
            if (showConfetti) {
                ConfettiSystem(modifier = Modifier.fillMaxSize())
            }

            // --- TARJETA PRINCIPAL ---
            AnimatedVisibility(
                visible = startAnimation,
                modifier = Modifier.align(Alignment.Center),
                enter = slideInVertically(initialOffsetY = { it / 4 }) + fadeIn()
            ) {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp)
                        .padding(top = 40.dp)
                        .wrapContentHeight(),
                    shape = RoundedCornerShape(32.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    elevation = CardDefaults.cardElevation(defaultElevation = 10.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(24.dp).fillMaxWidth(),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {

                        // IMAGEN DEL CONEJO (Rabit Goal)
                        Image(
                            painter = painterResource(id = R.drawable.rabitgoal),
                            contentDescription = "Meta Lograda",
                            modifier = Modifier
                                .size(130.dp)
                                .padding(bottom = 12.dp)
                        )

                        Text(
                            "¡Meta Calculada!",
                            fontSize = 28.sp,
                            fontWeight = FontWeight.Black,
                            color = Color(0xFF2D3436)
                        )

                        Spacer(modifier = Modifier.height(8.dp))

                        Text(
                            "Según tus datos, este es tu objetivo diario recomendado.",
                            textAlign = TextAlign.Center,
                            color = Color(0xFF636E72),
                            fontSize = 15.sp,
                            lineHeight = 22.sp
                        )

                        Spacer(modifier = Modifier.height(32.dp))

// --- TARJETA DE CALORÍAS (LIMPIA SEGÚN IMAGEN) ---
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(24.dp))
                                .background(Color(0xFFFAFAFA))
                                .border(1.dp, Color(0xFFEEEEEE), RoundedCornerShape(24.dp))
                                .padding(vertical = 40.dp), // Aumentado para dar el aire de la imagen
                            contentAlignment = Alignment.Center
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.Center
                            ) {
                                Text(
                                    text = "${viewModel.dailyCalories}",
                                    fontSize = 64.sp, // Un poco más grande para destacar como en la foto
                                    fontWeight = FontWeight.Black,
                                    color = Color(0xFF2D3436)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = "kcal",
                                    fontSize = 20.sp,
                                    color = Color(0xFFB2BEC3),
                                    modifier = Modifier.padding(top = 15.dp) // Alineado a la base del número
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(24.dp))

                        Text(
                            "Hemos ajustado un déficit saludable para ti.",
                            fontSize = 14.sp,
                            color = RabGreen,
                            textAlign = TextAlign.Center,
                            fontWeight = FontWeight.Medium
                        )

                        Spacer(modifier = Modifier.height(32.dp))

                        // BOTÓN DE ACCIÓN
                        val scale by animateFloatAsState(if (showConfetti) 0.95f else 1f, label = "btnScale")

                        Button(
                            onClick = {
                                val activity = context.findActivity()
                                if (activity != null) {
                                    authViewModel.signInWithGoogle(activity)
                                } else {
                                    Toast.makeText(context, "Error: No se encontró la actividad", Toast.LENGTH_SHORT).show()
                                }
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(56.dp)
                                .scale(scale),
                            colors = ButtonDefaults.buttonColors(containerColor = Color.Transparent),
                            contentPadding = PaddingValues(),
                            shape = RoundedCornerShape(16.dp),
                            enabled = authState !is AuthState.Loading
                        ) {
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .background(
                                        Brush.horizontalGradient(listOf(RabGreen, RabCarrot)),
                                        RoundedCornerShape(16.dp)
                                    ),
                                contentAlignment = Alignment.Center
                            ) {
                                if (authState is AuthState.Loading) {
                                    CircularProgressIndicator(color = Color.White, modifier = Modifier.size(24.dp))
                                } else {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Text(
                                            if (showConfetti) "¡Guardando...!" else "Guardar mi Plan",
                                            color = Color.White,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 17.sp
                                        )
                                    }
                                }
                            }
                        }

                        if (!showConfetti) {
                            Spacer(modifier = Modifier.height(16.dp))
                            Text(
                                text = "Volver atrás",
                                color = Color(0xFF636E72),
                                fontSize = 14.sp,
                                modifier = Modifier
                                    .clickable { onBack() }
                                    .padding(8.dp)
                            )
                        }
                    }
                }
            }
        }
    }

    // --- SELECTORES Y DIÁLOGOS ---

    // Selector de Calorías
    if (showEditCalories) {
        RabNumberPickerSheet(
            "Meta de Calorías",
            (1200..4000 step 50).toList(),
            viewModel.dailyCalories,
            "kcal",
            { showEditCalories = false }
        ) { value ->
            viewModel.updateCalorieGoal(value)
            showEditCalories = false
        }
    }

    // Paywall
    if (showPaywall) {
        PaywallDialog(
            onDismiss = { showPaywall = false },
            onBuy = { selectedPackage ->
                (context as? Activity)?.let { activity ->
                    scope.launch {
                        try {
                            val purchaseParams = PurchaseParams.Builder(activity, selectedPackage).build()
                            val result = Purchases.sharedInstance.awaitPurchase(purchaseParams)
                            if (result.customerInfo.entitlements["pro_acces"]?.isActive == true) {
                                viewModel.setPremiumStatus(true)
                                showPaywall = false
                                Toast.makeText(context, "¡Bienvenido a Premium! 🌟", Toast.LENGTH_LONG).show()
                            }
                        } catch (e: Exception) {
                            e.printStackTrace()
                        }
                    }
                }
            },
            onRestore = {
                viewModel.checkSubscriptionStatus()
                Toast.makeText(context, "Restaurando compras...", Toast.LENGTH_SHORT).show()
            }
        )
    }
}

// -----------------------------------------------------------------------------
// SISTEMA DE CONFETI FÍSICO
// -----------------------------------------------------------------------------

data class ConfettiParticle(
    var x: Float,
    var y: Float,
    var velocityX: Float,
    var velocityY: Float,
    var color: Color,
    var rotation: Float,
    var rotationSpeed: Float,
    var scale: Float,
    var alpha: Float = 1f
)

@Composable
fun ConfettiSystem(modifier: Modifier = Modifier) {
    val colors = listOf(RabGreen, RabCarrot, Color.Cyan, Color.Magenta, Color.Yellow, Color.White)

    val particles = remember { mutableStateListOf<ConfettiParticle>() }

    // Loop de animación (Física)
    LaunchedEffect(Unit) {
        // 1. Generar explosión
        repeat(100) {
            val angle = Random.nextDouble(0.0, Math.PI * 2)
            val speed = Random.nextDouble(10.0, 40.0).toFloat()

            particles.add(
                ConfettiParticle(
                    x = 500f,
                    y = 500f,
                    velocityX = (cos(angle) * speed).toFloat() * 1.5f,
                    velocityY = (sin(angle) * speed).toFloat() - 20f,
                    color = colors.random(),
                    rotation = Random.nextFloat() * 360f,
                    rotationSpeed = Random.nextFloat() * 10f - 5f,
                    scale = Random.nextFloat() * 0.5f + 0.5f
                )
            )
        }

        // 2. Bucle de física
        val gravity = 0.8f
        val drag = 0.98f

        while (isActive) {
            val iterator = particles.listIterator()
            while (iterator.hasNext()) {
                val p = iterator.next()

                p.x += p.velocityX
                p.y += p.velocityY
                p.velocityY += gravity
                p.velocityX *= drag
                p.rotation += p.rotationSpeed

                // Desvanecer
                if (p.y > 2000f) {
                    p.alpha -= 0.05f
                }

                if (p.alpha <= 0f) {
                    iterator.remove()
                }
            }
            delay(16) // ~60 FPS
        }
    }

    Canvas(modifier = modifier) {
        val centerX = size.width / 2
        val centerY = size.height / 3

        particles.forEach { p ->
            if (p.alpha > 0f) {
                withTransform({
                    translate(left = centerX + p.x - 500f, top = centerY + p.y - 500f)
                    rotate(p.rotation)
                    // CORRECCIÓN AQUÍ: scale(x, y) requiere dos argumentos
                    scale(scaleX = p.scale, scaleY = p.scale)
                }) {
                    drawRect(
                        color = p.color.copy(alpha = p.alpha),
                        topLeft = Offset(-10f, -10f),
                        size = Size(20f, 20f)
                    )
                }
            }
        }
    }
}