package com.cfdevelopment.RabEat.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.*
import androidx.compose.animation.fadeIn
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.rounded.*
import androidx.compose.material.icons.outlined.Star
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import coil.compose.AsyncImage
import com.cfdevelopment.RabEat.R
import com.cfdevelopment.RabEat.data.FoodItem
import com.cfdevelopment.RabEat.data.FoodRepository
import com.cfdevelopment.RabEat.ui.components.AnimatedRabLogo
import com.cfdevelopment.RabEat.ui.components.RabNumberPickerSheet
import com.cfdevelopment.RabEat.ui.theme.TextDark
import com.cfdevelopment.RabEat.ui.theme.TextGray
import com.cfdevelopment.RabEat.ui.theme.RabCarrot
import com.cfdevelopment.RabEat.ui.theme.RabError
import com.cfdevelopment.RabEat.ui.theme.RabGreen
import com.cfdevelopment.RabEat.ui.viewmodel.OnboardingViewModel
import kotlinx.coroutines.delay
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Locale

// --- LISTA DE FRASES MOTIVACIONALES ---
val MOTIVATIONAL_PHRASES = listOf(
    "¡Vamos con todo!", "¡Tú puedes hacerlo!", "¡Eres imparable!", "¡Sigue así!", "¡Hoy es tu día!",
    "¡No te rindas!", "¡Haz que cuente!", "¡Crea tu mejor versión!", "¡Energía a tope!", "¡Rompe tus límites!",
    "¡Eres fuerte!", "¡Pequeños pasos, grandes logros!", "¡Cree en ti!", "¡Mantén el foco!", "¡Suda y sonríe!",
    "¡Supera el ayer!", "¡Construye disciplina!", "¡Persiste y resiste!", "¡Nunca es tarde!", "¡Empieza ahora!",
    "¡Fuerza de voluntad!", "¡Resultados reales!", "¡Aprende y crece!", "¡Mejora continua!", "¡Versión 2.0!",
    "¡Carga baterías!", "¡Enfócate en lo bueno!", "¡Sé luz!", "¡Progreso, no perfección!", "¡Celebra cada logro!",
    "¡Determinación!", "¡Voluntad de acero!", "¡Corazón de león!", "¡Mentalidad ganadora!", "¡Espíritu libre!",
    "¡Sueña en grande!", "¡Conquista tu meta!", "¡Rompe la inercia!", "¡Acción masiva!", "¡Sin excusas!",
    "¡Cada caloría cuenta!", "¡Tu salud es riqueza!", "¡Aliméntate bien!", "¡Hidrátate!", "¡Comer sano es amor!",
    "¡Eres lo que comes!", "¡Cuerpo sano, mente clara!", "¡Nutre tu alma!", "¡Come colores!", "¡Bebe agua!",
    "¡El combustible importa!", "¡Elige lo natural!", "¡Tu cuerpo te lo agradece!", "¡Decisiones inteligentes!",
    "¡No comas menos, come mejor!", "¡Equilibrio en el plato!", "¡La comida es tu medicina!", "¡Saborea lo saludable!",
    "¡Verde es vida!", "¡Azúcar bajo, energía alta!", "¡Cocina con amor!", "¡Planifica y gana!",
    "¡Tu nevera refleja tus metas!", "¡Nutrición es potencia!", "¡Sacia tu cuerpo, no tu ansiedad!",
    "¡Dale gasolina premium a tu cuerpo!", "¡Proteína para crecer!", "¡Fibra es tu amiga!", "¡Menos procesados, más resultados!",
    "¡Vive rab!", "¡rab es vida!", "¡rab te apoya!", "¡Estilo rab activado!", "¡Comunidad rab!",
    "¡Siente el efecto rab!", "¡Tu compañero rab!", "¡Modo rab: ON!", "¡rab cree en ti!",
    "¡Transformación rab!", "¡Sé un rab Lover!", "¡Impulso rab!", "¡rab: Tu mejor aliado!",
    "¡Juntos con rab!", "¡Evolución rab!", "¡El camino rab!", "¡rab te motiva!",
    "¡Muévete más!", "¡Descansa y recupera!", "¡Activa tu cuerpo!", "¡Entrena duro!", "¡Suda hoy, brilla mañana!",
    "¡El dolor es temporal!", "¡Gánale al sofá!", "¡Un paso más!", "¡Tu única competencia eres tú!",
    "¡Crea endorfinas!", "¡Actívate ahora!", "¡Camina hacia tu meta!", "¡El movimiento es medicina!",
    "¡Desafía la gravedad!", "¡Siente el bombeo!", "¡Estira y respira!", "¡Levanta, entrena, repite!",
    "¡Hazlo por ti!", "¡Mereces lo mejor!", "¡Cuida tu templo!", "¡Vitalidad al máximo!", "¡Sé extraordinario!",
    "¡Gana la mañana!", "¡Disciplina es libertad!", "¡Hazlo aunque tengas miedo!", "¡El éxito ama la preparación!",
    "¡Sé más fuerte que tu excusa!", "¡Hoy sumamos!", "¡No pares, sigue!", "¡Tu futuro te necesita!",
    "¡Invierte en ti!", "¡Sé constante!", "¡Disfruta el proceso!", "¡Metas claras!", "¡Mente fuerte!",
    "¡Despierta tu poder!", "¡Haz historia!", "¡Sé tu propio héroe!", "¡Inspira a otros!", "¡Desafíate!",
    "¡Logra lo imposible!", "¡Salud es felicidad!", "¡Pasión por vivir!", "¡Equilibrio total!",
    "¡Sonríe siempre!", "¡Sé agradecido!", "¡Disfruta el camino!", "¡Irradia salud!", "¡Potencia tu vida!",
    "¡Ama tu cuerpo!", "¡Respeta tu ritmo!", "¡Eres capaz!", "¡Energía positiva!", "¡Vibra alto!",
    "¡Come consciente!", "¡Saborea la vida!", "¡Eres único!", "¡Vales mucho!", "¡Tu esfuerzo paga!",
    "¡Sé legendario!", "¡Constancia > Intensidad!"
)

// --- NUEVO DIÁLOGO PREMIUM DE LA MASCOTA ---
@Composable
fun rabMascotDialog(
    phrase: String,
    onDismiss: () -> Unit
) {
    // Pincel de degradado rab
    val rabGradient = Brush.horizontalGradient(listOf(RabGreen, RabCarrot))
    val softBackgroundGradient = Brush.verticalGradient(
        listOf(RabGreen.copy(alpha = 0.15f), Color.White)
    )

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false) // Para que ocupe más ancho si es necesario
    ) {
        // Animación de entrada simple
        AnimatedVisibility(
            visible = true,
            enter = scaleIn(tween(300)) + fadeIn(tween(300))
        ) {
            Card(
                modifier = Modifier
                    .fillMaxWidth(0.92f) // Ocupa el 92% del ancho
                    .padding(16.dp),
                shape = RoundedCornerShape(32.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                elevation = CardDefaults.cardElevation(16.dp) // Sombra premium
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    // --- Header con Degradado y Mascota ---
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(160.dp)
                            .background(softBackgroundGradient)
                            .clip(RoundedCornerShape(topStart = 32.dp, topEnd = 32.dp)),
                        contentAlignment = Alignment.Center
                    ) {
                        // Círculos decorativos de fondo
                        Canvas(modifier = Modifier.fillMaxSize()) {
                            drawCircle(
                                color = RabGreen.copy(alpha = 0.05f),
                                radius = size.width / 1.5f,
                                center = Offset(size.width * 0.2f, size.height * 0.3f)
                            )
                            drawCircle(
                                color = RabCarrot.copy(alpha = 0.05f),
                                radius = size.width / 2f,
                                center = Offset(size.width * 0.8f, size.height * 0.6f)
                            )
                        }

                        // Imagen de RAB
                        Image(
                            painter = painterResource(id = R.drawable.rob),
                            contentDescription = "rab",
                            contentScale = ContentScale.Fit,
                            modifier = Modifier
                                .size(130.dp)
                                .offset(y = 10.dp)
                        )
                    }

                    // --- Contenido de Texto ---
                    Column(
                        modifier = Modifier
                            .padding(start = 24.dp, end = 24.dp, top = 20.dp, bottom = 24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = "¡Hola! Soy RabEat",
                            fontSize = 24.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = RabGreen
                        )

                        Spacer(modifier = Modifier.height(16.dp))

                        // Frase entre comillas decorativas
                        Text(
                            text = "“$phrase”",
                            textAlign = TextAlign.Center,
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Medium,
                            color = TextDark,
                            lineHeight = 26.sp,
                            modifier = Modifier.padding(horizontal = 8.dp)
                        )

                        Spacer(modifier = Modifier.height(32.dp))

                        // --- Botón con Degradado ---
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(54.dp)
                                .clip(RoundedCornerShape(50))
                                .background(rabGradient)
                                .clickable(onClick = onDismiss),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                "¡Gracias por el consejo!",
                                color = Color.White,
                                fontWeight = FontWeight.Bold,
                                fontSize = 16.sp
                            )
                        }
                    }
                }
            }
        }
    }
}


@Composable
fun MacroInfoDialog(
    macroName: String,
    consumed: Int,
    goal: Int,
    onDismiss: () -> Unit
) {
    val remaining = goal - consumed
    val info = when (macroName) {
        "Proteína" -> "Las proteínas son esenciales para construir y reparar tejidos, así como para producir enzimas y hormonas."
        "Carbos" -> "Los carbohidratos son la principal fuente de energía del cuerpo. Son importantes para el cerebro y los músculos."
        "Grasa" -> "Las grasas son importantes para la absorción de vitaminas y la producción de hormonas. También son una fuente de energía."
        else -> ""
    }

    // Determine icon and color based on macroName
    val (icon, iconColor, bgColor) = when (macroName) {
        "Proteína" -> Triple(Icons.Rounded.FitnessCenter, Color(0xFF42A5F5), Color(0xFFE3F2FD))
        "Carbos" -> Triple(Icons.Rounded.Grain, Color(0xFF66BB6A), Color(0xFFE8F5E9))
        "Grasa" -> Triple(Icons.Default.FlashOn, Color(0xFFFFA726), Color(0xFFFFF3E0))
        else -> Triple(Icons.Default.Info, Color.Gray, Color.LightGray)
    }

    Dialog(onDismissRequest = onDismiss) {
        Card(
            shape = RoundedCornerShape(28.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            elevation = CardDefaults.cardElevation(8.dp)
        ) {
            Column(
                modifier = Modifier.padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // Icono Visual
                Box(
                    modifier = Modifier
                        .size(64.dp)
                        .background(bgColor, CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(icon, contentDescription = macroName, tint = iconColor, modifier = Modifier.size(36.dp))
                }

                Spacer(modifier = Modifier.height(16.dp))

                Text(
                    macroName,
                    fontSize = 28.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = TextDark
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    info,
                    textAlign = TextAlign.Center,
                    fontSize = 14.sp,
                    color = TextGray
                )
                Spacer(modifier = Modifier.height(24.dp))

                HorizontalDivider(modifier = Modifier.padding(horizontal = 8.dp), color = Color(0xFFF0F0F0))
                Spacer(modifier = Modifier.height(24.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceEvenly
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("Consumido", fontSize = 14.sp, fontWeight = FontWeight.SemiBold, color = TextGray)
                        Text("$consumed g", fontSize = 24.sp, fontWeight = FontWeight.Bold, color = TextDark)
                    }
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("Restante", fontSize = 14.sp, fontWeight = FontWeight.SemiBold, color = TextGray)
                        Text("$remaining g", fontSize = 24.sp, fontWeight = FontWeight.Bold, color = if (remaining < 0) RabError else TextDark)
                    }
                }
                Spacer(modifier = Modifier.height(24.dp))

                HorizontalDivider(modifier = Modifier.padding(horizontal = 8.dp), color = Color(0xFFF0F0F0))
                Spacer(modifier = Modifier.height(24.dp))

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
fun DashboardScreen(
    viewModel: OnboardingViewModel,
    onProfileClick: () -> Unit,
    onWaterClick: () -> Unit,
    onExerciseClick: () -> Unit,
    onWorkoutClick: (String) -> Unit,
    onFastingClick: () -> Unit,
    onHistoryClick: () -> Unit,
    onWeightClick: () -> Unit, // <--- AGREGA ESTA LÍNE
    onAddMealClick: (String) -> Unit,
    onHealthConnectClick: () -> Unit = {}
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val scrollState = rememberScrollState()

    // --- ESTADOS ---
    var showIAChefDialog by remember { mutableStateOf(false) }
    var chefRecommendation by remember { mutableStateOf<FoodItem?>(null) }
    var showWeightPicker by remember { mutableStateOf(false) }
    var showDailySummaryDialog by remember { mutableStateOf(false) }
    var showPaywall by remember { mutableStateOf(false) }
    var showMacroDialog by remember { mutableStateOf(false) }
    var selectedMacro by remember { mutableStateOf("") }

    // --- ESTADOS DEL AJOLOTE ---
    var showAxolotlMessage by remember { mutableStateOf(false) }
    var axolotlPhrase by remember { mutableStateOf("") }
    val axolotlInteractionSource = remember { MutableInteractionSource() }
    val isAxolotlPressed by axolotlInteractionSource.collectIsPressedAsState()

    // Estado para el "tooltip" o globo de diálogo automático
    var showAxolotlTooltip by remember { mutableStateOf(false) }

    // Efecto para mostrar el globo de diálogo ocasionalmente
    LaunchedEffect(Unit) {
        delay(2000) // Espera inicial
        showAxolotlTooltip = true
        delay(4000) // Se muestra por 4 segundos
        showAxolotlTooltip = false
    }


    // Frase aleatoria al cargar la pantalla
    val currentMotivation = remember { MOTIVATIONAL_PHRASES.random() }

    // --- DATOS DEL VIEWMODEL ---
    val userName = viewModel.userName
    val goalCalories = viewModel.dailyCalories
    val consumedCalories = viewModel.totalCalories
    val currentProtein = viewModel.totalProtein
    val currentCarbs = viewModel.totalCarbs
    val currentFat = viewModel.totalFat
    val proteinGoal = viewModel.proteinGoal
    val carbsGoal = viewModel.carbsGoal
    val fatGoal = viewModel.fatGoal
    val remainingCalories = viewModel.getRemainingCalories()

    // Estado de cumplimiento de Macros
    val isProteinCompleted = proteinGoal > 0 && currentProtein >= proteinGoal
    val isCarbsCompleted = carbsGoal > 0 && currentCarbs >= carbsGoal
    val isFatCompleted = fatGoal > 0 && currentFat >= fatGoal

    // Cálculos de porcentaje para Agua y Ejercicio
    val waterCurrent = viewModel.waterIntake * 250
    val waterGoal = viewModel.waterGoal
    val waterPercentage = if (waterGoal > 0) (waterCurrent.toFloat() / waterGoal * 100).toInt() else 0
    val isWaterCompleted = waterPercentage >= 100

    val exerciseCurrent = viewModel.totalCaloriesBurned
    val exerciseGoal = viewModel.workoutCalorieGoal
    val exercisePercentage = if (exerciseGoal > 0) (exerciseCurrent.toFloat() / exerciseGoal * 100).toInt() else 0
    val isExerciseCompleted = exercisePercentage >= 100

    // Animación de progreso circular
    val progressTarget = if (goalCalories > 0) consumedCalories.toFloat() / goalCalories else 0f
    val animatedProgress by animateFloatAsState(
        targetValue = progressTarget.coerceIn(0f, 1f),
        animationSpec = tween(durationMillis = 1500),
        label = "progress"
    )

    // Animación de escala para el click del ajolote (Bounce effect)
    val axolotlScale by animateFloatAsState(
        targetValue = if (isAxolotlPressed) 0.9f else 1f,
        label = "axolotlScale"
    )

    // Animación de "respiración" (flotar suavemente)
    val infiniteTransition = rememberInfiniteTransition(label = "breathing")
    val axolotlOffsetY by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = -8f, // Se mueve 8 pixeles arriba
        animationSpec = infiniteRepeatable(
            animation = tween(2000, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "offsetY"
    )

    // Fecha en Español
    val currentDate = remember {
        try {
            val formatter = DateTimeFormatter.ofPattern("EEEE, d 'De' MMMM", Locale("es", "ES"))
            LocalDate.now().format(formatter).split(" ").joinToString(" ") { it.replaceFirstChar { char -> char.uppercase() } }
        } catch (e: Exception) { "Hoy" }
    }

    // --- DIÁLOGO PARA CAMBIAR PESO ---
    if (showWeightPicker) {
        RabNumberPickerSheet(
            title = "Registrar Peso de Hoy",
            options = (30..200).toList(),
            initialValue = viewModel.weight,
            unit = "kg",
            onDismiss = { showWeightPicker = false },
            onValueSelected = { viewModel.updateWeight(it); showWeightPicker = false }
        )
    }

    // --- NUEVO DIÁLOGO DEL AJOLOTE ---
    if (showAxolotlMessage) {
        rabMascotDialog(
            phrase = axolotlPhrase,
            onDismiss = { showAxolotlMessage = false }
        )
    }

    // --- DIÁLOGO IA CHEF ---
    if (showIAChefDialog) {
        // Pincel degradado para usar en bordes y texto destacado
        val chefGradient = Brush.horizontalGradient(listOf(RabGreen, RabCarrot))

        Dialog(
            onDismissRequest = { showIAChefDialog = false },
            properties = DialogProperties(dismissOnBackPress = true, dismissOnClickOutside = true)
        ) {
            Card(
                shape = RoundedCornerShape(28.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                elevation = CardDefaults.cardElevation(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp) // Margen externo para que no pegue a los bordes de la pantalla
            ) {
                Column(
                    modifier = Modifier
                        .padding(top = 32.dp, bottom = 24.dp, start = 24.dp, end = 24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {

                    // 1. HEADER CON LOGO RABEAT CHEF
                    // Reemplaza el icono anterior con tu imagen PNG
                    Image(
                        painter = painterResource(id = R.drawable.rabeatchef), // Asegúrate de que este nombre sea correcto
                        contentDescription = "RabEat AI Chef Logo",
                        modifier = Modifier
                            .height(100.dp) // Ajusta el tamaño según necesites
                            .fillMaxWidth(),
                        contentScale = ContentScale.Fit
                    )

                    Spacer(modifier = Modifier.height(20.dp))

                    Text(
                        "Recomendación del Chef",
                        fontSize = 22.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = TextDark,
                        textAlign = TextAlign.Center
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    Text(
                        "He analizado tus metas y calorías restantes para sugerirte esto:",
                        fontSize = 14.sp,
                        color = TextGray,
                        textAlign = TextAlign.Center,
                        lineHeight = 20.sp
                    )

                    Spacer(modifier = Modifier.height(28.dp))

                    // 2. TARJETA DE RECOMENDACIÓN
                    if (chefRecommendation != null) {
                        Card(
                            // Color de fondo blanco limpio
                            colors = CardDefaults.cardColors(containerColor = Color.White),
                            shape = RoundedCornerShape(24.dp),
                            // Borde degradado para dar sensación de "IA" o premium
                            border = BorderStroke(2.dp, chefGradient),
                            modifier = Modifier.fillMaxWidth(),
                            elevation = CardDefaults.cardElevation(4.dp)
                        ) {
                            Column(
                                modifier = Modifier.padding(24.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                // Nombre del alimento
                                Text(
                                    chefRecommendation!!.name,
                                    fontWeight = FontWeight.Black,
                                    fontSize = 24.sp,
                                    color = TextDark,
                                    textAlign = TextAlign.Center,
                                    lineHeight = 28.sp
                                )

                                Spacer(modifier = Modifier.height(12.dp))

                                // Calorías destacadas con degradado
                                Text(
                                    text = "${chefRecommendation!!.calories}",
                                    style = LocalTextStyle.current.copy(
                                        brush = chefGradient,
                                        fontSize = 36.sp,
                                        fontWeight = FontWeight.ExtraBold
                                    )
                                )
                                Text(
                                    "kcal",
                                    fontSize = 14.sp,
                                    color = TextGray,
                                    fontWeight = FontWeight.Medium
                                )

                                Spacer(modifier = Modifier.height(20.dp))
                                HorizontalDivider(color = Color(0xFFF0F0F0))
                                Spacer(modifier = Modifier.height(20.dp))

                                // Macros
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceEvenly
                                ) {
                                    // Asumo que ChefMacroItem existe en tu código
                                    ChefMacroItem("Proteína", "${chefRecommendation!!.protein}g", Color(0xFF42A5F5))
                                    ChefMacroItem("Carbos", "${chefRecommendation!!.carbs}g", Color(0xFF66BB6A))
                                    ChefMacroItem("Grasas", "${chefRecommendation!!.fat}g", Color(0xFFEF5350))
                                }
                            }
                        }
                    } else {
                        // Estado alternativo si no hay recomendación
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 30.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Icon(Icons.Rounded.CheckCircle, null, tint = RabGreen, modifier = Modifier.size(40.dp))
                                Spacer(modifier = Modifier.height(12.dp))
                                Text(
                                    "¡Vas excelente hoy!",
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 18.sp,
                                    color = TextDark
                                )
                                Text(
                                    "No necesitas más comidas por ahora.",
                                    textAlign = TextAlign.Center,
                                    color = TextGray,
                                    fontSize = 14.sp
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(32.dp))

                    // 3. BOTONES DE ACCIÓN
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        // Botón Cerrar (Estilo Outlined o TextButton)
                        OutlinedButton(
                            onClick = { showIAChefDialog = false },
                            shape = RoundedCornerShape(50),
                            border = BorderStroke(1.dp, TextGray.copy(alpha = 0.3f)),
                            modifier = Modifier
                                .weight(1f)
                                .height(52.dp)
                        ) {
                            Text("Cerrar", color = TextGray, fontWeight = FontWeight.SemiBold)
                        }

                        // Botón Añadir (Estilo Principal con Degradado)
                        Button(
                            onClick = {
                                chefRecommendation?.let { viewModel.addFood(it) }
                                showIAChefDialog = false
                            },
                            // Usamos un Box dentro del botón para aplicar el fondo degradado
                            colors = ButtonDefaults.buttonColors(containerColor = Color.Transparent),
                            contentPadding = PaddingValues(0.dp), // Quitamos padding para que el degradado llene todo
                            shape = RoundedCornerShape(50),
                            modifier = Modifier
                                .weight(1f)
                                .height(52.dp),
                            enabled = chefRecommendation != null
                        ) {
                            // Box con el fondo degradado
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .background(chefGradient),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    "Añadir",
                                    fontWeight = FontWeight.Bold,
                                    color = Color.White,
                                    fontSize = 16.sp
                                )
                            }
                        }
                    }
                }
            }
        }
    }
    // --- DIÁLOGO RESUMEN DIARIO ---
    if (showDailySummaryDialog) {
        DailySummaryDialog(
            viewModel = viewModel,
            onDismiss = { showDailySummaryDialog = false }
        )
    }

    if (showMacroDialog) {
        val macroData = when (selectedMacro) {
            "Proteína" -> Triple(viewModel.totalProtein, viewModel.proteinGoal, "Proteína")
            "Carbos" -> Triple(viewModel.totalCarbs, viewModel.carbsGoal, "Carbos")
            "Grasa" -> Triple(viewModel.totalFat, viewModel.fatGoal, "Grasa")
            else -> Triple(0, 0, "")
        }
        MacroInfoDialog(
            macroName = macroData.third,
            consumed = macroData.first,
            goal = macroData.second,
            onDismiss = { showMacroDialog = false }
        )
    }

    // --- ESTRUCTURA PRINCIPAL ---
    Box(modifier = Modifier.fillMaxSize().background(RabGreen)) {

        // 1. FONDO
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(500.dp)
                .background(Brush.verticalGradient(listOf(RabGreen, RabCarrot)))
        )

        // 2. SCROLL
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(scrollState),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {

            // --- HEADER ---
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 50.dp, start = 24.dp, end = 24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // Top Bar
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // Logo de la App
                    Image(
                        painter = painterResource(id = R.drawable.rablog),
                        contentDescription = "RabEat Logo",
                        modifier = Modifier.height(88.dp),
                        contentScale = ContentScale.Fit
                    )

                    Row(verticalAlignment = Alignment.CenterVertically) {
                        // Botón de Historial (Acceso Directo)
                        Box(
                            modifier = Modifier
                                .size(42.dp)
                                .clip(CircleShape)
                                .background(Color.White.copy(alpha = 0.2f))
                                .border(1.dp, Color.White.copy(alpha = 0.3f), CircleShape)
                                .clickable {
                                    if (viewModel.isPremium) onHistoryClick() else showPaywall =
                                        true
                                },
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                Icons.Rounded.CalendarMonth,
                                contentDescription = "Historial",
                                tint = Color.White,
                                modifier = Modifier.size(22.dp)
                            )

                            if (!viewModel.isPremium) {
                                Icon(
                                    imageVector = Icons.Rounded.Lock,
                                    contentDescription = "Premium",
                                    tint = Color(0xFFFFD700),
                                    modifier = Modifier
                                        .size(12.dp)
                                        .align(Alignment.BottomEnd)
                                        .offset(x = (-8).dp, y = (-8).dp)
                                )
                            }
                        }

                        Spacer(modifier = Modifier.width(12.dp))

                        Box(
                            modifier = Modifier
                                .size(44.dp)
                                .clip(CircleShape)
                                .background(Color.White)
                                .clickable { onProfileClick() },
                            contentAlignment = Alignment.Center
                        ) {
                            if (viewModel.photoUri != null) {
                                AsyncImage(
                                    model = viewModel.photoUri,
                                    contentDescription = null,
                                    modifier = Modifier.fillMaxSize(),
                                    contentScale = ContentScale.Crop
                                )
                            } else if (userName.isNotBlank()) {
                                Text(
                                    text = userName.take(1).uppercase(),
                                    fontSize = 20.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = RabGreen
                                )
                            } else {
                                Icon(Icons.Default.Person, null, tint = RabGreen)
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(30.dp))

                // Bienvenida + Frase
                Text(
                    currentMotivation,
                    color = Color.White.copy(alpha = 0.9f),
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Medium
                )
                Text(
                    userName.ifEmpty { "rabLover" },
                    color = Color.White,
                    fontSize = 32.sp,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    currentDate,
                    color = Color.White.copy(alpha = 0.8f),
                    fontSize = 14.sp
                )

                Spacer(modifier = Modifier.height(24.dp))

                // --- TARJETA DE SEGUIMIENTO DE PESO ---
                val weightHistory = remember(viewModel.statsHistory, viewModel.isPremium) {
                    if (viewModel.isPremium) {
                        (6 downTo 0).map { offset ->
                            val date = LocalDate.now().minusDays(offset.toLong()).toString()
                            viewModel.statsHistory[date]?.weight?.toDouble() ?: 0.0
                        }.filter { it > 0.0 }
                    } else {
                        emptyList()
                    }
                }

                val lastWeightEntryDate = remember(viewModel.statsHistory) {
                    viewModel.statsHistory.filterValues { it.weight != null && it.weight != 0 }.keys.maxOrNull()
                        ?.let {
                            LocalDate.parse(it)
                                .format(DateTimeFormatter.ofPattern("dd MMM", Locale("es", "ES")))
                        }
                }

                WeightTrackerCard(
                    currentWeight = viewModel.weight.toDouble(), // <--- AQUÍ ESTÁ EL CAMBIO
                    weightHistory = weightHistory,
                    isPremium = viewModel.isPremium,
                    lastEntryDate = lastWeightEntryDate,
                    onLogWeight = { showWeightPicker = true },
                    onViewHistory = {
                        if (viewModel.isPremium) {
                            onWeightClick() //
                        } else {
                            showPaywall = true
                        }
                    }
                )

                Spacer(modifier = Modifier.height(24.dp))
            }

            // --- HOJA BLANCA ---
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(topStart = 35.dp, topEnd = 35.dp),
                color = Color.White,
                shadowElevation = 0.dp
            ) {
                Column(
                    // AJUSTE 1: AUMENTADO PADDING TOP DE 30 A 50 PARA DAR AIRE ARRIBA
                    modifier = Modifier.padding(top = 110.dp, start = 24.dp, end = 24.dp, bottom = 100.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {

                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(300.dp) // Aumentado a 300dp para que el "Psst" no se corte arriba
                    ) {
                        // ---------------------------------------------------------
                        // CONTENEDOR PRINCIPAL
                        // AJUSTE 2: AUMENTADO HEIGHT DE 350 A 380 PARA QUE QUEPA EL DESPLAZAMIENTO
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(380.dp)
                        ) {

                            // =====================================================================
                            // CAPA 1 (FONDO): EL CÍRCULO DE CALORÍAS
                            // =====================================================================
                            // Este Box define el área exacta del gráfico circular.
                            // Al estar en un padre con contentAlignment = Center, este se centrará perfectamente.
                            Box(
                                contentAlignment = Alignment.Center,
                                modifier = Modifier.size(220.dp)
                            ) {
                                // A. El Anillo Gráfico
                                Canvas(modifier = Modifier.fillMaxSize()) {
                                    // Fondo del anillo (gris claro)
                                    drawArc(
                                        color = Color(0xFFF5F5F5),
                                        startAngle = 0f,
                                        sweepAngle = 360f,
                                        useCenter = false,
                                        style = Stroke(width = 18.dp.toPx(), cap = StrokeCap.Round)
                                    )
                                    // Progreso de calorías (El gradiente)
                                    drawArc(
                                        brush = if (consumedCalories > goalCalories) {
                                            // Ejemplo de gradiente de error
                                            Brush.verticalGradient(listOf(Color(0xFFEF5350), Color(0xFFC62828)))
                                        } else {
                                            // Ejemplo de gradiente normal (RabGreen a RabCarrot)
                                            Brush.verticalGradient(listOf(Color(0xFFFF4081), Color(0xFFFF9100)))
                                        },
                                        startAngle = 270f,
                                        sweepAngle = 360 * animatedProgress,
                                        useCenter = false,
                                        style = Stroke(width = 18.dp.toPx(), cap = StrokeCap.Round)
                                    )
                                }

                                // B. Textos y Botón Centrales
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    if (consumedCalories > goalCalories) {
                                        Text(
                                            text = "${consumedCalories - goalCalories}",
                                            fontSize = 52.sp,
                                            fontWeight = FontWeight.Black,
                                            color = Color(0xFFC62828), // rabError
                                            letterSpacing = (-2).sp
                                        )
                                        Text("kcal excedidas", fontSize = 14.sp, color = Color(0xFFC62828))
                                    } else {
                                        Text(
                                            text = "$remainingCalories",
                                            fontSize = 52.sp,
                                            fontWeight = FontWeight.Black,
                                            color = Color(0xFF212121), // TextDark
                                            letterSpacing = (-2).sp
                                        )
                                        Text("kcal restantes", fontSize = 14.sp, color = Color.Gray)
                                    }

                                    Spacer(modifier = Modifier.height(8.dp))

                                    // Botón IA Chef
                                    Surface(
                                        onClick = {
                                            if (viewModel.isPremium) {
                                                chefRecommendation = FoodRepository.recommendFood(remainingCalories)
                                                showIAChefDialog = true
                                            } else {
                                                showPaywall = true
                                            }
                                        },
                                        shape = RoundedCornerShape(50),
                                        color = Color(0xFFFF4081), // RabGreen
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp),
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Icon(
                                                imageVector = Icons.Default.AutoAwesome,
                                                contentDescription = null,
                                                tint = Color.White,
                                                modifier = Modifier.size(14.dp)
                                            )
                                            Spacer(modifier = Modifier.width(6.dp))
                                            Text(
                                                text = "IA Chef",
                                                color = Color.White,
                                                fontWeight = FontWeight.Bold,
                                                fontSize = 12.sp
                                            )
                                            if (!viewModel.isPremium) {
                                                Spacer(modifier = Modifier.width(4.dp))
                                                Icon(
                                                    imageVector = Icons.Outlined.Star,
                                                    contentDescription = null,
                                                    tint = Color(0xFFFFD700),
                                                    modifier = Modifier.size(12.dp)
                                                )
                                            }
                                        }
                                    }
                                }
                            }

                            // =====================================================================
                            // CAPA 2 (FRENTE): EL AJOLOTE Y EL TOOLTIP
                            // =====================================================================
                            // Se dibuja DESPUÉS del círculo para quedar encima.
                            Box(
                                modifier = Modifier
                                    // 1. Lo alineamos al CENTRO, igual que el círculo.
                                    .align(Alignment.Center)
                                    // 2. Definimos un tamaño para el área del ajolote (ajusta si es necesario)
                                    .size(160.dp)
                                    // 3. CLAVE: MODIFICADO PARA PONERLO ARRIBA
                                    // AJUSTE 3: SUBIDO A -160DP PARA DESPEGARLO DE LOS NÚMEROS
                                    .offset(y = (-160).dp)
                                // .background(Color.Sky.copy(alpha = 0.2f)) // Descomenta para ver el área del ajolote
                            ) {
                                // Globo de texto "¡Psst!" (MEJORADO VISUALMENTE)
                                androidx.compose.animation.AnimatedVisibility(
                                    visible = showAxolotlTooltip,
                                    enter = scaleIn(animationSpec = tween(200, delayMillis = 100)) + fadeIn(),
                                    exit = scaleOut() + fadeOut(),
                                    modifier = Modifier
                                        .align(Alignment.TopEnd)
                                        // Ajusta la posición del globito respecto a la cabeza
                                        .offset(x = 30.dp, y = (-15).dp)
                                ) {
                                    // Usamos Surface para dar elevación (sombra) y un borde más bonito
                                    Surface(
                                        shape = RoundedCornerShape(topStart = 18.dp, topEnd = 18.dp, bottomEnd = 18.dp, bottomStart = 4.dp),
                                        color = Color(0xFFFF9100), // RabCarrot
                                        shadowElevation  = 6.dp, // Sombra para que resalte
                                        border = BorderStroke(1.dp, Color.White.copy(alpha = 0.3f)) // Borde sutil
                                    ) {
                                        Text(
                                            text = "¡Psst!",
                                            color = Color.White,
                                            fontWeight = FontWeight.ExtraBold,
                                            fontSize = 13.sp,
                                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp)
                                        )
                                    }
                                }

                                // Imagen del Ajolote
                                // IMPORTANTE: Usa la imagen que NO tiene cuerpo inferior (tipo busto)
                                Image(
                                    painter = painterResource(id = R.drawable.rob),
                                    contentDescription = "Mascota rab",
                                    contentScale = ContentScale.Fit,
                                    modifier = Modifier
                                        .fillMaxSize() // Llena el Box de 160.dp
                                        .offset(y = axolotlOffsetY.dp) // Animación de flotar
                                        .scale(axolotlScale) // Animación al tocar
                                        .clickable(
                                            interactionSource = axolotlInteractionSource,
                                            indication = null
                                        ) {
                                            axolotlPhrase = MOTIVATIONAL_PHRASES.random()
                                            showAxolotlMessage = true
                                            showAxolotlTooltip = false
                                        }
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(20.dp))

                    // 2. MACROS
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        CleanShortcutCard(
                            title = "Proteína",
                            subtitle = "${currentProtein}/${proteinGoal}g",
                            icon = if (isProteinCompleted) Icons.Default.CheckCircle else Icons.Rounded.FitnessCenter,
                            iconColor = if (isProteinCompleted) Color(0xFF4CAF50) else Color(0xFF42A5F5),
                            bgColor = if (isProteinCompleted) Color(0xFFE8F5E9) else Color(0xFFE3F2FD),
                            modifier = Modifier.weight(1f),
                            onClick = {
                                selectedMacro = "Proteína"
                                showMacroDialog = true
                            }
                        )
                        CleanShortcutCard(
                            title = "Carbos",
                            subtitle = "${currentCarbs}/${carbsGoal}g",
                            icon = if (isCarbsCompleted) Icons.Default.CheckCircle else Icons.Rounded.Grain,
                            iconColor = if (isCarbsCompleted) Color(0xFF4CAF50) else Color(0xFF66BB6A),
                            bgColor = Color(0xFFE8F5E9),
                            modifier = Modifier.weight(1f),
                            onClick = {
                                selectedMacro = "Carbos"
                                showMacroDialog = true
                            }
                        )
                        CleanShortcutCard(
                            title = "Grasa",
                            subtitle = "${currentFat}/${fatGoal}g",
                            icon = if (isFatCompleted) Icons.Default.CheckCircle else Icons.Default.FlashOn,
                            iconColor = if (isFatCompleted) Color(0xFF4CAF50) else Color(0xFFFFA726),
                            bgColor = if (isFatCompleted) Color(0xFFE8F5E9) else Color(0xFFFFF3E0),
                            modifier = Modifier.weight(1f),
                            onClick = {
                                selectedMacro = "Grasa"
                                showMacroDialog = true
                            }
                        )
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    // 3. ACCESOS DIRECTOS
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            CleanShortcutCard(
                                title = "Agua",
                                subtitle = "${waterCurrent}ml • $waterPercentage%",
                                icon = if (isWaterCompleted) Icons.Default.CheckCircle else Icons.Rounded.WaterDrop,
                                iconColor = if (isWaterCompleted) Color(0xFF4CAF50) else Color(0xFF039BE5),
                                bgColor = if (isWaterCompleted) Color(0xFFE8F5E9) else Color(0xFFE1F5FE),
                                modifier = Modifier.weight(1f),
                                onClick = {
                                    if (viewModel.isPremium) {
                                        onWaterClick()
                                    } else {
                                        showPaywall = true
                                    }
                                }
                            )
                            CleanShortcutCard(
                                title = "Ejercicio",
                                subtitle = "$exerciseCurrent kcal • $exercisePercentage%",
                                icon = if (isExerciseCompleted) Icons.Default.CheckCircle else Icons.Default.LocalFireDepartment,
                                iconColor = if (isExerciseCompleted) Color(0xFF4CAF50) else Color(0xFFFF9800),
                                bgColor = if (isExerciseCompleted) Color(0xFFE8F5E9) else Color(0xFFFFF3E0),
                                modifier = Modifier.weight(1f),
                                onClick = onExerciseClick
                            )
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            CleanShortcutCard(
                                title = "Cal. Ayuno",
                                subtitle = "${viewModel.fastingCaloriesBurned} kcal",
                                icon = Icons.Rounded.Timer,
                                iconColor = Color(0xFF9C27B0),
                                bgColor = Color(0xFFF3E5F5),
                                modifier = Modifier.weight(1f),
                                onClick = {
                                    if (viewModel.isPremium) {
                                        onFastingClick()
                                    } else {
                                        showPaywall = true
                                    }
                                }
                            )
                            CleanShortcutCard(
                                title = "Resumen",
                                subtitle = "Diario",
                                icon = Icons.Rounded.Assessment,
                                iconColor = Color(0xFF5C6BC0),
                                bgColor = Color(0xFFE8EAF6),
                                modifier = Modifier.weight(1f),
                                onClick = {
                                    if (viewModel.isPremium) {
                                        showDailySummaryDialog = true
                                    } else {
                                        showPaywall = true
                                    }
                                }
                            )
                        }
                    }
                }
            }
        }
    }
}
@Composable
fun WeightTrackerCard(
    currentWeight: Double,
    weightHistory: List<Double>,
    isPremium: Boolean,
    lastEntryDate: String?,
    onLogWeight: () -> Unit,
    onViewHistory: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onViewHistory() }, // Clic en toda la tarjeta abre la nueva pantalla
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(
            modifier = Modifier.padding(20.dp)
        ) {
            // --- Cabecera: Título y Fecha ---
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(32.dp)
                            .background(RabGreen.copy(alpha = 0.1f), CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Rounded.MonitorWeight, null, tint = RabGreen, modifier = Modifier.size(18.dp))
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Peso Corporal", fontWeight = FontWeight.Bold, fontSize = 16.sp, color = TextDark)
                }

                if (lastEntryDate != null) {
                    Text(lastEntryDate, fontSize = 12.sp, color = TextGray)
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // --- Cuerpo: Peso grande y Gráfico ---
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Lado Izquierdo: Peso y Botón Rápido
                Column(modifier = Modifier.weight(1f)) {
                    Row(verticalAlignment = Alignment.Bottom) {
                        Text(
                            text = if (currentWeight > 0) "%.1f".format(currentWeight) else "--",
                            fontSize = 32.sp,
                            fontWeight = FontWeight.Black,
                            color = TextDark
                        )
                        Text("kg", fontSize = 14.sp, color = TextGray, modifier = Modifier.padding(bottom = 6.dp, start = 4.dp))
                    }

                    // Botón de texto sutil para registro rápido
                    TextButton(
                        onClick = onLogWeight,
                        contentPadding = PaddingValues(0.dp),
                        modifier = Modifier.height(30.dp).align(Alignment.Start)
                    ) {
                        Text("+ Registrar hoy", fontSize = 13.sp, color = RabGreen, fontWeight = FontWeight.Bold)
                    }
                }

                // Lado Derecho: Mini Gráfico o Candado
                Box(
                    modifier = Modifier
                        .width(100.dp)
                        .height(50.dp),
                    contentAlignment = Alignment.Center
                ) {
                    if (isPremium && weightHistory.size > 1) {
                        // DIBUJAR MINI GRÁFICO (Sparkline)
                        Canvas(modifier = Modifier.fillMaxSize()) {
                            val max = weightHistory.maxOrNull() ?: 100.0
                            val min = weightHistory.minOrNull() ?: 0.0
                            val range = (max - min).coerceAtLeast(1.0)

                            val path = androidx.compose.ui.graphics.Path()
                            val stepX = size.width / (weightHistory.size - 1)

                            weightHistory.forEachIndexed { index, weight ->
                                val x = index * stepX
                                val y = size.height - ((weight - min) / range * size.height).toFloat()
                                if (index == 0) path.moveTo(x, y) else path.lineTo(x, y)
                            }

                            drawPath(
                                path = path,
                                color = RabGreen, // Usamos tu color verde
                                style = androidx.compose.ui.graphics.drawscope.Stroke(width = 2.dp.toPx())
                            )

                            // Puntos en los extremos
                            weightHistory.forEachIndexed { index, weight ->
                                val x = index * stepX
                                val y = size.height - ((weight - min) / range * size.height).toFloat()
                                drawCircle(RabGreen, radius = 2.dp.toPx(), center = Offset(x, y))
                            }
                        }
                    } else if (!isPremium) {
                        // MOSTRAR CANDADO SI NO ES PREMIUM
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Icon(Icons.Default.Lock, null, tint = TextGray.copy(alpha=0.5f), modifier = Modifier.size(20.dp))
                            Text("Premium", fontSize = 10.sp, color = TextGray.copy(alpha=0.5f))
                        }
                    } else {
                        // PREMIUM PERO SIN DATOS SUFICIENTES
                        Text("Sin datos", fontSize = 10.sp, color = TextGray)
                    }
                }
            }
        }
    }
}