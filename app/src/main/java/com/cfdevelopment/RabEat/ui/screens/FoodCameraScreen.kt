package com.cfdevelopment.RabEat.ui.screens

import android.app.Activity
import android.content.Intent
import android.speech.RecognizerIntent
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.*
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForwardIos
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Fastfood
import androidx.compose.material.icons.filled.FitnessCenter
import androidx.compose.material.icons.filled.Grain
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.outlined.RestaurantMenu
import androidx.compose.material.icons.outlined.ShoppingCart
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.lifecycle.viewmodel.compose.viewModel
import coil.compose.AsyncImage
import com.cfdevelopment.RabEat.R
import com.cfdevelopment.RabEat.ui.components.AnimatedRabLogo
import com.cfdevelopment.RabEat.ui.theme.BackgroundLight
import com.cfdevelopment.RabEat.ui.theme.RabCarrot
import com.cfdevelopment.RabEat.ui.theme.RabGreen
import com.cfdevelopment.RabEat.ui.viewmodel.FoodCameraViewModel
import kotlinx.coroutines.delay
import java.util.Locale
import java.util.UUID

// --- EXTENSIÓN PARA LIMPIAR MARKDOWN ---
fun String.cleanMarkdown(): String {
    return this.replace("**", "")
        .replace("__", "")
        .replace("##", "")
}

// --- MODELO DE DATOS ---
data class ShoppingItem(
    val id: Long = (UUID.randomUUID().mostSignificantBits and Long.MAX_VALUE),
    val name: String,
    var isChecked: Boolean = false,
    val category: String = "Varios"
)

@OptIn(ExperimentalMaterial3Api::class, ExperimentalFoundationApi::class)
@Composable
fun FoodCameraScreen(
    onBack: () -> Unit,
    onProfileClick: () -> Unit, // <--- NUEVO PARÁMETRO
    onFoodAdded: (String, Int, Int, Int, Int, String, String) -> Unit,
    viewModel: FoodCameraViewModel = viewModel()
) {
    val context = LocalContext.current
    val keyboardController = LocalSoftwareKeyboardController.current
    val uiState by viewModel.uiState.collectAsState()

    val mealTypes = listOf("Desayuno", "Almuerzo", "Cena", "Snacks", "Bebida")

    // --- LAUNCHERS ---
    val cameraLauncher = rememberLauncherForActivityResult(ActivityResultContracts.TakePicturePreview()) { bitmap ->
        if (bitmap != null) {
            viewModel.analyzeImageRequest(bitmap)
        }
    }

    val speechLauncher = rememberLauncherForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
        if (result.resultCode == Activity.RESULT_OK) {
            val res = result.data?.getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS)?.get(0)
            if (res != null) viewModel.onTextInputChanged(res)
        }
        viewModel.onIsListeningChanged(false)
    }

    fun analyzeTextRequest(text: String) {
        if (text.isBlank()) return
        keyboardController?.hide()
        viewModel.analyzeTextRequest(text)
    }

    // --- UI PRINCIPAL ---
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(BackgroundLight)
    ) {
        // 1. HEADER DEGRADADO FONDO
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(350.dp) // Altura fija
                .clip(RoundedCornerShape(bottomStart = 45.dp, bottomEnd = 45.dp))
                .background(Brush.verticalGradient(listOf(RabGreen, RabCarrot)))
        ) {
            // --- BARRA SUPERIOR (BOTONES ATRÁS Y PERFIL) ---
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 50.dp, start = 24.dp, end = 24.dp)
                    .align(Alignment.TopCenter),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Botón Atrás
                IconButton(
                    onClick = onBack,
                    modifier = Modifier.background(Color.White.copy(alpha = 0.2f), CircleShape)
                ) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = Color.White)
                }

                // Botón PERFIL (Añadido según tu código)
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
                            contentDescription = "Foto de perfil",
                            modifier = Modifier.fillMaxSize(),
                            contentScale = ContentScale.Crop
                        )
                    } else if (viewModel.userName.isNotBlank()) {
                        Text(
                            text = viewModel.userName.take(1).uppercase(),
                            fontSize = 20.sp,
                            fontWeight = FontWeight.Bold,
                            color = RabGreen
                        )
                    } else {
                        Icon(
                            Icons.Default.Person,
                            "Perfil",
                            tint = RabGreen,
                            modifier = Modifier.size(28.dp)
                        )
                    }
                }
            }

            // --- CONTENIDO CENTRAL DEL HEADER (ASISTENTE) ---
            // CORRECCIÓN: Ahora se muestra SIEMPRE, a menos que haya una foto capturada (bitmap)
            // que tapa la pantalla. Así no queda vacío en búsquedas de texto.
            if (uiState.imageBitmap == null) {
                Column(
                    modifier = Modifier
                        .align(Alignment.Center)
                        .padding(top = 20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    // Imagen del Asistente
                    Box(
                        modifier = Modifier
                            .size(160.dp)
                            .background(Color.White.copy(alpha = 0.15f), CircleShape)
                            .padding(20.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Image(
                            painter = painterResource(id = R.drawable.asistente),
                            contentDescription = "Asistente Rab",
                            modifier = Modifier.fillMaxSize(),
                            contentScale = ContentScale.Fit
                        )
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    Text(
                        "Asistente Nutricional",
                        fontSize = 28.sp,
                        fontWeight = FontWeight.Black,
                        color = Color.White
                    )
                    Text(
                        "Escanea tu plato o pide una receta.",
                        fontSize = 16.sp,
                        color = Color.White.copy(alpha = 0.9f),
                        textAlign = TextAlign.Center
                    )
                }
            }
        }

        // 2. CONTENIDO SCROLLABLE
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(top = 350.dp)
                .verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                // CASO A: VISTA NORMAL (BOTÓN LISTA DE COMPRAS)
                if (uiState.imageBitmap == null && !uiState.isLoading) {
                    Spacer(modifier = Modifier.height(20.dp))
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .shadow(8.dp, RoundedCornerShape(20.dp))
                            .clickable { viewModel.onShowShoppingDialogChanged(true) },
                        shape = RoundedCornerShape(20.dp),
                        colors = CardDefaults.cardColors(containerColor = Color.White)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(56.dp)
                                    .background(RabGreen.copy(alpha = 0.1f), CircleShape)
                                    .padding(8.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Image(
                                    painter = painterResource(id = R.drawable.compras),
                                    contentDescription = "Compras",
                                    contentScale = ContentScale.Fit,
                                    modifier = Modifier.fillMaxSize()
                                )
                            }
                            Spacer(modifier = Modifier.width(16.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    "Lista de Compras",
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 16.sp,
                                    color = Color.Black
                                )
                                Text(
                                    if (uiState.shoppingList.isNotEmpty()) "${uiState.shoppingList.size} items pendientes" else "Tu lista está vacía",
                                    fontSize = 13.sp,
                                    color = Color.Gray
                                )
                            }
                            Icon(
                                Icons.AutoMirrored.Filled.ArrowForwardIos,
                                null,
                                tint = Color.LightGray,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }
                }

                // CASO B: IMAGEN PREVIA CAPTURADA (Desde Cámara)
                if (uiState.imageBitmap != null) {
                    Spacer(modifier = Modifier.height((-50).dp))
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(350.dp)
                            .shadow(15.dp, RoundedCornerShape(24.dp)),
                        shape = RoundedCornerShape(24.dp)
                    ) {
                        Box {
                            Image(
                                bitmap = uiState.imageBitmap!!.asImageBitmap(),
                                contentDescription = null,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.fillMaxSize()
                            )
                            IconButton(
                                onClick = {
                                    viewModel.onBitmapChanged(null)
                                    viewModel.onShowResultSheetChanged(false)
                                },
                                modifier = Modifier
                                    .align(Alignment.TopEnd)
                                    .padding(12.dp)
                                    .background(Color.Black.copy(alpha = 0.6f), CircleShape)
                                    .size(36.dp)
                            ) {
                                Icon(Icons.Default.Close, null, tint = Color.White, modifier = Modifier.size(20.dp))
                            }
                        }
                    }
                }

                // CASO C: PANTALLA DE CARGA
                else if (uiState.isLoading) {
                    Spacer(modifier = Modifier.height((-100).dp))
                    PulsingLoadingView()
                } else {
                    Spacer(modifier = Modifier.height(60.dp))
                }
            }
            Spacer(modifier = Modifier.height(140.dp))
        }

        // 3. BARRA DE INPUT (TEXTO / VOZ)
        Box(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = if (uiState.showResultSheet) 0.dp else 24.dp)
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
        ) {
            AnimatedVisibility(
                visible = !uiState.showResultSheet,
                enter = slideInVertically { it } + fadeIn(),
                exit = slideOutVertically { it } + fadeOut()
            ) {
                Surface(
                    modifier = Modifier.shadow(12.dp, RoundedCornerShape(35.dp)),
                    color = Color.White,
                    shape = RoundedCornerShape(35.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .padding(6.dp)
                            .height(56.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        IconButton(
                            onClick = { cameraLauncher.launch(null) },
                            modifier = Modifier
                                .size(48.dp)
                                .background(BackgroundLight, CircleShape)
                        ) {
                            Icon(Icons.Default.CameraAlt, "Cámara", tint = RabCarrot)
                        }
                        Spacer(modifier = Modifier.width(8.dp))

                        TextField(
                            value = uiState.textInput,
                            onValueChange = { viewModel.onTextInputChanged(it) },
                            placeholder = { Text("Escribe o usa el micrófono...", fontSize = 14.sp, color = Color.Gray) },
                            textStyle = androidx.compose.ui.text.TextStyle(fontSize = 15.sp, color = Color.Black),
                            modifier = Modifier.weight(1f),
                            colors = TextFieldDefaults.colors(
                                focusedContainerColor = Color.Transparent,
                                unfocusedContainerColor = Color.Transparent,
                                disabledContainerColor = Color.Transparent,
                                focusedIndicatorColor = Color.Transparent,
                                unfocusedIndicatorColor = Color.Transparent,
                                cursorColor = RabCarrot,
                                focusedTextColor = Color.Black,
                                unfocusedTextColor = Color.Black
                            ),
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Send),
                            keyboardActions = KeyboardActions(onSend = { analyzeTextRequest(uiState.textInput) })
                        )
                        if (uiState.textInput.isBlank()) {
                            IconButton(onClick = {
                                viewModel.onIsListeningChanged(true)
                                val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
                                    putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
                                    putExtra(RecognizerIntent.EXTRA_LANGUAGE, Locale.getDefault())
                                    putExtra(RecognizerIntent.EXTRA_PROMPT, "Dime qué comiste")
                                }
                                try { speechLauncher.launch(intent) } catch (_: Exception) { }
                            }) {
                                Icon(Icons.Default.Mic, null, tint = if (uiState.isListening) RabGreen else Color.Gray)
                            }
                        } else {
                            IconButton(
                                onClick = { analyzeTextRequest(uiState.textInput) },
                                modifier = Modifier
                                    .size(44.dp)
                                    .background(RabCarrot, CircleShape)
                            ) { Icon(Icons.AutoMirrored.Filled.Send, null, tint = Color.White, modifier = Modifier.size(20.dp)) }
                        }
                    }
                }
            }
        }

        // 4. RESULT SHEET (PANEL DE RESPUESTA)
        AnimatedVisibility(
            visible = uiState.showResultSheet,
            enter = slideInVertically(initialOffsetY = { it }) + fadeIn(),
            modifier = Modifier.align(Alignment.BottomCenter)
        ) {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = 750.dp)
                    .shadow(30.dp, RoundedCornerShape(topStart = 32.dp, topEnd = 32.dp), spotColor = Color.Black.copy(alpha = 0.5f)),
                shape = RoundedCornerShape(topStart = 32.dp, topEnd = 32.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White)
            ) {
                Column(modifier = Modifier.fillMaxWidth()) {
                    // Header de la Sheet
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 12.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .width(40.dp)
                                .height(4.dp)
                                .clip(RoundedCornerShape(2.dp))
                                .background(Color.LightGray)
                                .align(Alignment.TopCenter)
                        )
                        IconButton(
                            onClick = {
                                viewModel.onShowResultSheetChanged(false)
                                viewModel.onBitmapChanged(null)
                                viewModel.onTextInputChanged("")
                                viewModel.onRecipeImageChanged(null)
                            },
                            modifier = Modifier
                                .align(Alignment.CenterEnd)
                                .padding(end = 16.dp)
                                .background(BackgroundLight, CircleShape)
                                .size(32.dp)
                        ) {
                            Icon(Icons.Default.Close, null, tint = Color.Gray, modifier = Modifier.size(16.dp))
                        }
                    }

                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 24.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Image(
                                painter = painterResource(id = R.drawable.asistente),
                                contentDescription = null,
                                modifier = Modifier
                                    .size(32.dp)
                                    .clip(CircleShape)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                "RabEat AI te recomienda:",
                                color = RabGreen,
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }

                        Spacer(modifier = Modifier.height(4.dp))

                        Text(
                            uiState.detectedName.cleanMarkdown(),
                            fontSize = 22.sp,
                            fontWeight = FontWeight.Black,
                            color = Color.Black,
                            maxLines = 2,
                            lineHeight = 28.sp
                        )
                    }

                    HorizontalDivider(modifier = Modifier.padding(horizontal = 24.dp, vertical = 12.dp), color = BackgroundLight)

                    LazyColumn(
                        modifier = Modifier
                            .weight(1f)
                            .padding(horizontal = 24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        // --- IMAGEN DE LA RECETA ---
                        item {
                            Card(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(200.dp)
                                    .padding(bottom = 16.dp),
                                shape = RoundedCornerShape(20.dp),
                                elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
                                colors = CardDefaults.cardColors(containerColor = BackgroundLight) // Fondo por defecto
                            ) {
                                if (uiState.recipeImage != null) {
                                    // Si hay URL de imagen, la mostramos
                                    AsyncImage(
                                        model = uiState.recipeImage,
                                        contentDescription = uiState.detectedName,
                                        contentScale = ContentScale.Crop,
                                        modifier = Modifier.fillMaxSize()
                                    )
                                } else {
                                    // LOGICA DE PLACEHOLDER: Si no hay imagen, mostramos algo bonito
                                    Box(
                                        modifier = Modifier.fillMaxSize(),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                            Icon(
                                                Icons.Outlined.RestaurantMenu,
                                                contentDescription = null,
                                                tint = RabGreen.copy(alpha=0.5f),
                                                modifier = Modifier.size(48.dp)
                                            )
                                            Spacer(modifier = Modifier.height(8.dp))
                                            Text("Imagen no disponible", color = Color.Gray, fontSize = 12.sp)
                                        }
                                    }
                                }
                            }
                        }

                        // --- MACROS ---
                        if (uiState.detectedCals > 0) {
                            item {
                                Text(
                                    "Info Nutricional (aprox.)",
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color.Gray,
                                    modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp)
                                )
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(bottom = 20.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    NutrientBubble("Calorías", "${uiState.detectedCals}", RabGreen, Icons.Default.LocalFireDepartment)
                                    NutrientBubble("Proteína", "${uiState.detectedProtein}g", Color(0xFF1976D2), Icons.Default.FitnessCenter)
                                    NutrientBubble("Carbs", "${uiState.detectedCarbs}g", Color(0xFFFBC02D), Icons.Default.Grain)
                                    NutrientBubble("Grasas", "${uiState.detectedFat}g", Color(0xFFD32F2F), Icons.Default.Fastfood)
                                }
                            }
                        }

                        // --- DESCRIPCIÓN ---
                        item {
                            Text(
                                text = uiState.detectedSummary.cleanMarkdown(),
                                fontSize = 15.sp,
                                color = Color.DarkGray,
                                lineHeight = 24.sp,
                                textAlign = TextAlign.Start,
                                modifier = Modifier.fillMaxWidth()
                            )
                        }

                        // --- INGREDIENTES ---
                        if (uiState.recipeSteps.isNotEmpty() && uiState.detectedIngredients.isNotEmpty()) {
                            item {
                                Spacer(modifier = Modifier.height(24.dp))
                                Text(
                                    text = "Ingredientes",
                                    fontSize = 18.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color.Black
                                )
                                Spacer(modifier = Modifier.height(8.dp))
                                Card(
                                    colors = CardDefaults.cardColors(containerColor = BackgroundLight.copy(alpha=0.5f)),
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Column(modifier = Modifier.padding(12.dp)) {
                                        uiState.detectedIngredients.forEach { ingredient ->
                                            Row(modifier = Modifier.padding(vertical = 2.dp)) {
                                                Text("•", color = RabCarrot, fontWeight = FontWeight.Bold)
                                                Spacer(modifier = Modifier.width(8.dp))
                                                Text(ingredient.cleanMarkdown(), fontSize = 15.sp, color = Color.DarkGray)
                                            }
                                        }
                                    }
                                }
                            }
                        }

                        // --- PREPARACIÓN ---
                        if (uiState.recipeSteps.isNotEmpty()) {
                            item {
                                Spacer(modifier = Modifier.height(24.dp))
                                Text(
                                    text = "Preparación",
                                    fontSize = 18.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color.Black
                                )
                                Spacer(modifier = Modifier.height(12.dp))
                                uiState.recipeSteps.forEachIndexed { index, step ->
                                    Row(Modifier.fillMaxWidth().padding(bottom = 12.dp), verticalAlignment = Alignment.Top) {
                                        Box(
                                            modifier = Modifier
                                                .size(24.dp)
                                                .background(RabGreen, CircleShape),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Text("${index + 1}", color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                        }
                                        Spacer(modifier = Modifier.width(12.dp))
                                        Text(
                                            text = step.cleanMarkdown(),
                                            fontSize = 15.sp,
                                            color = Color.DarkGray,
                                            lineHeight = 22.sp
                                        )
                                    }
                                }
                            }
                        }

                        // --- BOTÓN AGREGAR INGREDIENTES A LISTA ---
                        if (uiState.detectedIngredients.isNotEmpty()) {
                            item {
                                Spacer(modifier = Modifier.height(16.dp))
                                Button(
                                    onClick = {
                                        viewModel.addItemsToShoppingList(uiState.detectedIngredients)
                                        viewModel.onShowShoppingDialogChanged(true)
                                    },
                                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFFFF3E0)),
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier.fillMaxWidth(),
                                    border = BorderStroke(1.dp, RabCarrot.copy(alpha=0.5f))
                                ) {
                                    Icon(Icons.Outlined.ShoppingCart, null, tint = RabCarrot)
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        "Agregar ingredientes a Lista de Compras",
                                        color = RabCarrot,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                        }

                        // --- SELECCIÓN DE COMIDA ---
                        item {
                            Spacer(modifier = Modifier.height(24.dp))
                            Text(
                                "Guardar registro en:",
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color.Black,
                                modifier = Modifier.fillMaxWidth().padding(bottom = 12.dp)
                            )
                            LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                items(mealTypes) { meal ->
                                    val isSelected = uiState.selectedMealType == meal
                                    Surface(
                                        shape = RoundedCornerShape(50),
                                        color = if (isSelected) RabCarrot else Color.Transparent,
                                        border = if (!isSelected) BorderStroke(1.dp, Color.LightGray) else null,
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(50))
                                            .clickable { viewModel.onSelectedMealTypeChanged(meal) }
                                    ) {
                                        Text(
                                            text = meal,
                                            color = if (isSelected) Color.White else Color.Gray,
                                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                            fontSize = 14.sp,
                                            modifier = Modifier.padding(horizontal = 20.dp, vertical = 10.dp)
                                        )
                                    }
                                }
                            }
                            Spacer(modifier = Modifier.height(24.dp))
                        }
                    }

                    // Botón Final Guardar
                    Column(
                        modifier = Modifier
                            .padding(24.dp)
                            .background(Color.White)
                    ) {
                        Button(
                            onClick = {
                                onFoodAdded(
                                    uiState.detectedName.cleanMarkdown(),
                                    uiState.detectedCals,
                                    uiState.detectedProtein,
                                    uiState.detectedCarbs,
                                    uiState.detectedFat,
                                    uiState.selectedMealType,
                                    "1 ración"
                                )
                                viewModel.onShowResultSheetChanged(false)
                                viewModel.onBitmapChanged(null)
                                viewModel.onTextInputChanged("")
                                viewModel.onRecipeImageChanged(null)
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(54.dp)
                                .shadow(10.dp, RoundedCornerShape(27.dp), spotColor = RabCarrot.copy(alpha = 0.4f)),
                            colors = ButtonDefaults.buttonColors(containerColor = RabCarrot),
                            shape = RoundedCornerShape(27.dp)
                        ) {
                            Text("GUARDAR REGISTRO", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = Color.White)
                            Spacer(modifier = Modifier.width(8.dp))
                            Icon(Icons.Default.Check, null, tint = Color.White)
                        }
                    }
                }
            }
        }

        // --- DIÁLOGO LISTA DE COMPRAS ---
        if (uiState.showShoppingDialog) {
            ShoppingListDialog(
                viewModel = viewModel,
                uiState = uiState,
                context = context,
                keyboardController = keyboardController
            )
        }
    }
}

// --- COMPONENTES AUXILIARES ---

@Composable
fun NutrientBubble(title: String, value: String, color: Color, icon: ImageVector) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Box(
            modifier = Modifier
                .size(60.dp)
                .background(color.copy(alpha = 0.1f), CircleShape)
                .border(1.dp, color.copy(alpha = 0.3f), CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Icon(icon, contentDescription = null, tint = color, modifier = Modifier.size(24.dp))
        }
        Spacer(modifier = Modifier.height(4.dp))
        Text(value, fontWeight = FontWeight.Bold, fontSize = 14.sp, color = Color.Black)
        Text(title, fontSize = 12.sp, color = Color.Gray)
    }
}

@Composable
fun PulsingLoadingView() {
    val infiniteTransition = rememberInfiniteTransition(label = "pulsing")
    val scale by infiniteTransition.animateFloat(
        initialValue = 1f,
        targetValue = 1.1f,
        animationSpec = infiniteRepeatable(
            animation = tween(1000),
            repeatMode = RepeatMode.Reverse
        ), label = "scale"
    )
    val alpha by infiniteTransition.animateFloat(
        initialValue = 0.5f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(1000),
            repeatMode = RepeatMode.Reverse
        ), label = "alpha"
    )

    // Textos rotativos
    val loadingTexts = listOf("Consultando a RabEat AI...", "Analizando ingredientes...", "Calculando calorías...", "Buscando receta...")
    var currentTextIndex by remember { mutableIntStateOf(0) }

    LaunchedEffect(Unit) {
        while (true) {
            delay(2000)
            currentTextIndex = (currentTextIndex + 1) % loadingTexts.size
        }
    }

    Card(
        shape = RoundedCornerShape(24.dp),
        modifier = Modifier
            .fillMaxWidth()
            .height(300.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White.copy(alpha = 0.9f))
    ) {
        Column(
            modifier = Modifier.fillMaxSize(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier.size(120.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(100.dp)
                        .scale(scale)
                        .alpha(alpha)
                        .background(RabGreen.copy(alpha=0.3f), CircleShape)
                )
                Image(
                    painter = painterResource(id = R.drawable.asistente),
                    contentDescription = "Cargando",
                    modifier = Modifier.size(80.dp),
                    contentScale = ContentScale.Fit
                )
            }
            Spacer(modifier = Modifier.height(24.dp))

            AnimatedContent(
                targetState = loadingTexts[currentTextIndex],
                label = "loadingText"
            ) { targetText ->
                Text(
                    targetText,
                    color = Color.Black,
                    fontWeight = FontWeight.Bold,
                    fontSize = 18.sp,
                    textAlign = TextAlign.Center
                )
            }
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                "Un momento por favor...",
                color = Color.Gray,
                fontSize = 14.sp
            )
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun ShoppingListDialog(
    viewModel: FoodCameraViewModel,
    uiState: com.cfdevelopment.RabEat.ui.viewmodel.FoodCameraUiState,
    context: android.content.Context,
    keyboardController: androidx.compose.ui.platform.SoftwareKeyboardController?
) {
    Dialog(onDismissRequest = { viewModel.onShowShoppingDialogChanged(false) }) {
        Card(
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(max = 650.dp)
        ) {
            Column {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            brush = Brush.verticalGradient(listOf(RabGreen, RabCarrot)),
                            shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp)
                        )
                        .padding(horizontal = 20.dp, vertical = 16.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Image(
                                painter = painterResource(id = R.drawable.compras),
                                contentDescription = null,
                                modifier = Modifier.size(30.dp),
                                contentScale = ContentScale.Fit
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                "Lista de Compras",
                                fontSize = 20.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color.White
                            )
                        }
                        IconButton(onClick = { viewModel.onShowShoppingDialogChanged(false) }) {
                            Icon(Icons.Default.Close, null, tint = Color.White.copy(alpha = 0.8f))
                        }
                    }
                }

                Column(modifier = Modifier.padding(20.dp)) {
                    var newShoppingItemText by remember { mutableStateOf("") }
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        OutlinedTextField(
                            value = newShoppingItemText,
                            onValueChange = { newShoppingItemText = it },
                            label = { Text("Añadir item...", color = Color.Gray) },
                            modifier = Modifier.weight(1f),
                            singleLine = true,
                            shape = RoundedCornerShape(12.dp),
                            textStyle = androidx.compose.ui.text.TextStyle(color = Color.Black),
                            colors = TextFieldDefaults.colors(
                                focusedContainerColor = BackgroundLight,
                                unfocusedContainerColor = BackgroundLight,
                                focusedIndicatorColor = RabGreen,
                                unfocusedIndicatorColor = Color.Transparent,
                                cursorColor = RabGreen,
                                focusedLabelColor = RabGreen,
                                unfocusedLabelColor = Color.Gray,
                                focusedTextColor = Color.Black,
                                unfocusedTextColor = Color.Black
                            ),
                            keyboardOptions = KeyboardOptions.Default.copy(imeAction = ImeAction.Done),
                            keyboardActions = KeyboardActions(onDone = {
                                if (newShoppingItemText.isNotBlank()) {
                                    viewModel.addShoppingItem(ShoppingItem(name = newShoppingItemText.trim()))
                                    newShoppingItemText = ""
                                    keyboardController?.hide()
                                }
                            })
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Button(
                            onClick = {
                                if (newShoppingItemText.isNotBlank()) {
                                    viewModel.addShoppingItem(ShoppingItem(name = newShoppingItemText.trim()))
                                    newShoppingItemText = ""
                                    keyboardController?.hide()
                                }
                            },
                            shape = CircleShape,
                            modifier = Modifier.size(50.dp),
                            contentPadding = PaddingValues(0.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = RabGreen)
                        ) {
                            Icon(Icons.Default.Add, null, tint = Color.White)
                        }
                    }

                    val groupedItems = uiState.shoppingList.groupBy { it.category }
                    val categoryOrder = listOf(
                        "Frutas y Verduras",
                        "Carnes y Pescados",
                        "Lácteos",
                        "Despensa",
                        "Varios"
                    )

                    LazyColumn(modifier = Modifier.weight(1f)) {
                        if (uiState.shoppingList.isEmpty()) {
                            item {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(150.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                        Image(
                                            painter = painterResource(id = R.drawable.compras),
                                            contentDescription = null,
                                            modifier = Modifier.size(60.dp).alpha(0.5f)
                                        )
                                        Spacer(modifier = Modifier.height(8.dp))
                                        Text("Tu lista está vacía", color = Color.Gray)
                                    }
                                }
                            }
                        } else {
                            val sortedKeys = groupedItems.keys.sortedBy {
                                categoryOrder.indexOf(it).takeIf { idx -> idx >= 0 } ?: 99
                            }
                            sortedKeys.forEach { category ->
                                stickyHeader {
                                    Text(
                                        text = category,
                                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                                        color = RabGreen,
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .background(Color.White)
                                            .padding(vertical = 8.dp)
                                    )
                                }
                                items(
                                    groupedItems[category] ?: emptyList(),
                                    key = { it.id }) { item ->
                                    Surface(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clip(RoundedCornerShape(12.dp))
                                            .clickable {
                                                viewModel.updateShoppingListItem(
                                                    item.copy(
                                                        isChecked = !item.isChecked
                                                    )
                                                )
                                            },
                                        shape = RoundedCornerShape(12.dp),
                                        color = if (item.isChecked) Color(0xFFF5F5F5) else Color.Transparent
                                    ) {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            modifier = Modifier.padding(
                                                horizontal = 4.dp,
                                                vertical = 4.dp
                                            )
                                        ) {
                                            Checkbox(
                                                checked = item.isChecked,
                                                onCheckedChange = { isChecked ->
                                                    viewModel.updateShoppingListItem(
                                                        item.copy(
                                                            isChecked = isChecked
                                                        )
                                                    )
                                                },
                                                colors = CheckboxDefaults.colors(
                                                    checkedColor = RabCarrot,
                                                    uncheckedColor = Color.Gray
                                                )
                                            )
                                            Text(
                                                text = item.name.cleanMarkdown(),
                                                style = MaterialTheme.typography.bodyLarge.copy(
                                                    textDecoration = if (item.isChecked) TextDecoration.LineThrough else TextDecoration.None
                                                ),
                                                color = if (item.isChecked) Color.Gray.copy(alpha = 0.7f) else Color.Black,
                                                modifier = Modifier.weight(1f)
                                            )
                                            IconButton(onClick = { viewModel.deleteShoppingItem(item) }) {
                                                Icon(
                                                    Icons.Default.Delete,
                                                    null,
                                                    tint = Color.LightGray,
                                                    modifier = Modifier.size(20.dp)
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Button(
                            onClick = { viewModel.removeCheckedItemsFromShoppingList() },
                            enabled = uiState.shoppingList.any { it.isChecked },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = Color(0xFFFFF0F0),
                                contentColor = Color.Red.copy(alpha = 0.8f),
                                disabledContainerColor = BackgroundLight
                            ),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(Icons.Default.Delete, null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Borrar Marcados", fontSize = 12.sp)
                        }

                        Button(
                            onClick = {
                                val shareText = buildString {
                                    append("🛒 *Lista de Compras RabEat* 🥕\n\n")
                                    val grouped = uiState.shoppingList.groupBy { it.category }
                                    val sortedKeys = grouped.keys.sortedBy {
                                        categoryOrder.indexOf(it).takeIf { idx -> idx >= 0 } ?: 99
                                    }
                                    sortedKeys.forEach { category ->
                                        append("📂 $category:\n")
                                        grouped[category]?.forEach { item ->
                                            val status = if (item.isChecked) "✅" else "⬜"
                                            val cleanName = item.name.cleanMarkdown()
                                            append("$status $cleanName\n")
                                        }
                                        append("\n")
                                    }
                                    append("🚀 _Generado por RabEat App_")
                                }
                                val sendIntent = Intent().apply {
                                    action = Intent.ACTION_SEND
                                    putExtra(Intent.EXTRA_TEXT, shareText)
                                    type = "text/plain"
                                }
                                context.startActivity(
                                    Intent.createChooser(
                                        sendIntent,
                                        "Compartir Lista"
                                    )
                                )
                            },
                            enabled = uiState.shoppingList.isNotEmpty(),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = RabGreen,
                                disabledContainerColor = BackgroundLight
                            ),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(Icons.Default.Share, null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Compartir", fontSize = 12.sp)
                        }
                    }
                }
            }
        }
    }
}