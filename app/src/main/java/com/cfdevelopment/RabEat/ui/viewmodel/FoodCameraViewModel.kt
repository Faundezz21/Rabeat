package com.cfdevelopment.RabEat.ui.viewmodel

import android.app.Application
import android.graphics.Bitmap
import android.net.Uri
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.core.net.toUri
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.cfdevelopment.RabEat.BuildConfig
import com.cfdevelopment.RabEat.ui.screens.ShoppingItem
import com.google.ai.client.generativeai.GenerativeModel
import com.google.ai.client.generativeai.type.content
import com.google.ai.client.generativeai.type.generationConfig
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import org.json.JSONObject
import java.net.URLEncoder

// Asegúrate de que este import coincida con donde tienes tu data class original o si la tienes en el mismo archivo.
// Si ShoppingItem está en FoodCameraScreen.kt, importa eso. Si no, usa la definición local.

data class FoodCameraUiState(
    val detectedCals: Int = 0,
    val detectedProtein: Int = 0,
    val detectedCarbs: Int = 0,
    val detectedFat: Int = 0,
    val imageBitmap: Bitmap? = null,
    val isLoading: Boolean = false,
    val shoppingList: List<ShoppingItem> = emptyList(),
    val showResultSheet: Boolean = false,
    val textInput: String = "",
    val isListening: Boolean = false,
    val detectedName: String = "",
    val detectedSummary: String = "",
    val detectedIngredients: List<String> = emptyList(),
    val recipeSteps: List<String> = emptyList(),
    val selectedMealType: String = "Desayuno",
    val showShoppingDialog: Boolean = false,
    val recipeImage: String? = null
)

class FoodCameraViewModel(application: Application) : AndroidViewModel(application) {

    private val _uiState = MutableStateFlow(FoodCameraUiState())
    val uiState: StateFlow<FoodCameraUiState> = _uiState.asStateFlow()

    private val generativeModel: GenerativeModel

    // --- DATOS DEL USUARIO (Requeridos por el nuevo Header) ---
    var photoUri by mutableStateOf<Uri?>(null)
    var userName by mutableStateOf("")

    init {
        // --- Cargar datos del usuario ---
        val sharedPreferences = application.getSharedPreferences("rabPrefs", android.content.Context.MODE_PRIVATE)
        userName = sharedPreferences.getString("userName", "") ?: ""
        photoUri = sharedPreferences.getString("photoUri", null)?.toUri()


        val config = generationConfig {
            responseMimeType = "application/json"
        }
        generativeModel = GenerativeModel(
            modelName = "gemini-2.5-flash",
            apiKey = BuildConfig.apiKey,
            generationConfig = config
        )
    }

    fun analyzeImageRequest(bitmap: Bitmap) {
        // Reseteamos estado y limpiamos imagen de receta anterior
        _uiState.update { it.copy(isLoading = true, imageBitmap = bitmap, textInput = "", recipeSteps = emptyList(), recipeImage = null) }

        viewModelScope.launch {
            try {
                val prompt = content("user") {
                    image(bitmap)
                    text("""
                        Analiza la comida en esta imagen.
                        La respuesta DEBE ser un objeto JSON válido con la siguiente estructura y NADA MÁS:
                        {
                          "name": "Nombre del plato",
                          "summary": "Un resumen corto y apetitoso de lo que ves.",
                          "calories_per_serving": 350,
                          "protein_per_serving": 25,
                          "carbs_per_serving": 40,
                          "fat_per_serving": 15,
                          "ingredients": ["Ingrediente principal 1", "Ingrediente principal 2"]
                        }
                    """.trimIndent())
                }

                val response = generativeModel.generateContent(prompt)
                val responseJson = JSONObject(response.text ?: "{}")

                val ingredientsList = mutableListOf<String>()
                if (responseJson.has("ingredients")) {
                    val ingredientsJsonArray = responseJson.getJSONArray("ingredients")
                    for (i in 0 until ingredientsJsonArray.length()) {
                        ingredientsList.add(ingredientsJsonArray.getString(i))
                    }
                }

                _uiState.update {
                    it.copy(
                        isLoading = false,
                        showResultSheet = true,
                        detectedName = responseJson.optString("name", "Sin nombre"),
                        detectedSummary = responseJson.optString("summary", "rab no pudo generar un resumen.").replace("**", ""),
                        detectedCals = responseJson.optInt("calories_per_serving", 0),
                        detectedProtein = responseJson.optInt("protein_per_serving", 0),
                        detectedCarbs = responseJson.optInt("carbs_per_serving", 0),
                        detectedFat = responseJson.optInt("fat_per_serving", 0),
                        detectedIngredients = ingredientsList
                    )
                }
            } catch (e: Exception) {
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        showResultSheet = true,
                        detectedName = "Error de Análisis",
                        detectedSummary = "Lo siento, RabEat no pudo analizar la imagen: ${e.message}"
                    )
                }
            }
        }
    }

    fun analyzeTextRequest(text: String) {
        if (text.isBlank()) return
        // Limpiamos bitmap para que se muestre el modo texto/receta en la UI
        _uiState.update { it.copy(isLoading = true, textInput = "", imageBitmap = null, recipeImage = null) }

        viewModelScope.launch {
            try {
                // PROMPT MEJORADO: Pide 'image_keywords' en inglés para mejor generación de imagen
                val prompt = """
                    Eres Rabeat IA, un asistente de cocina experto. Proporciona una receta detallada para "$text".
                    La respuesta DEBE ser un objeto JSON válido con la siguiente estructura y NADA MÁS:
                    {
                      "name": "Nombre de la receta",
                      "image_keywords": "Describe el plato visualmente en INGLÉS (ej: 'delicious pepperoni pizza food photography')",
                      "summary_description": "Un resumen de la receta, incluyendo tiempo total de preparación.",
                      "calories_per_serving": 550,
                      "protein_per_serving": 45,
                      "carbs_per_serving": 50,
                      "fat_per_serving": 18,
                      "ingredients_list": ["Ingrediente 1", "Ingrediente 2"],
                      "recipe_steps": ["Paso 1...", "Paso 2..."]
                    }
                """.trimIndent()

                val response = generativeModel.generateContent(prompt)
                val responseJson = JSONObject(response.text ?: "{}")

                val ingredientsList = mutableListOf<String>()
                if(responseJson.has("ingredients_list")) {
                    val ingredientsJsonArray = responseJson.getJSONArray("ingredients_list")
                    for (i in 0 until ingredientsJsonArray.length()) {
                        ingredientsList.add(ingredientsJsonArray.getString(i))
                    }
                }

                val recipeStepsList = mutableListOf<String>()
                if(responseJson.has("recipe_steps")) {
                    val recipeStepsJsonArray = responseJson.getJSONArray("recipe_steps")
                    for (i in 0 until recipeStepsJsonArray.length()) {
                        recipeStepsList.add(recipeStepsJsonArray.getString(i))
                    }
                }

                // LÓGICA DE IMAGEN MEJORADA
                val dishName = responseJson.optString("name")

                // Obtenemos las palabras clave en inglés (o usamos el nombre si falla)
                val imageKeywords = responseJson.optString("image_keywords", dishName)

                val imageUrl = if (imageKeywords.isNotBlank()) {
                    val encodedName = URLEncoder.encode(imageKeywords, "UTF-8")
                    // Usamos Pollinations.ai que genera imágenes al vuelo basadas en texto (Más confiable que Unsplash hoy en día)
                    "https://image.pollinations.ai/prompt/$encodedName?nologo=true&width=800&height=600&model=flux"
                } else {
                    null
                }

                _uiState.update {
                    it.copy(
                        isLoading = false,
                        showResultSheet = true,
                        detectedName = dishName,
                        detectedSummary = responseJson.optString("summary_description").trim().replace("**", ""),
                        detectedCals = responseJson.optInt("calories_per_serving", 0),
                        detectedProtein = responseJson.optInt("protein_per_serving", 0),
                        detectedCarbs = responseJson.optInt("carbs_per_serving", 0),
                        detectedFat = responseJson.optInt("fat_per_serving", 0),
                        detectedIngredients = ingredientsList,
                        recipeSteps = recipeStepsList,
                        recipeImage = imageUrl // Aquí guardamos la nueva URL generada
                    )
                }

            } catch (e: Exception) {
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        showResultSheet = true,
                        detectedName = "Error de Receta",
                        detectedSummary = "Lo siento, Rab Eat no pudo generar la receta: ${e.message}"
                    )
                }
            }
        }
    }


    fun onTextInputChanged(text: String) {
        _uiState.update { it.copy(textInput = text) }
    }

    fun onIsListeningChanged(isListening: Boolean) {
        _uiState.update { it.copy(isListening = isListening) }
    }

    fun onBitmapChanged(bitmap: Bitmap?) {
        _uiState.update { it.copy(imageBitmap = bitmap) }
    }

    fun onRecipeImageChanged(imageUrl: String?) {
        _uiState.update { it.copy(recipeImage = imageUrl) }
    }

    fun onShowResultSheetChanged(show: Boolean) {
        _uiState.update { it.copy(showResultSheet = show) }
    }

    fun onShowShoppingDialogChanged(show: Boolean) {
        _uiState.update { it.copy(showShoppingDialog = show) }
    }


    fun addItemsToShoppingList(ingredients: List<String>) {
        val currentList = _uiState.value.shoppingList.toMutableList()
        ingredients.forEach { ingredient ->
            if (currentList.none { it.name.equals(ingredient, ignoreCase = true) }) {
                currentList.add(ShoppingItem(name = ingredient))
            }
        }
        _uiState.update { it.copy(shoppingList = currentList) }
    }

    fun onSelectedMealTypeChanged(mealType: String) {
        _uiState.update { it.copy(selectedMealType = mealType) }
    }

    fun addShoppingItem(item: ShoppingItem) {
        val currentList = _uiState.value.shoppingList.toMutableList()
        if (currentList.none { it.name.equals(item.name, ignoreCase = true) }) {
            currentList.add(item)
            _uiState.update { it.copy(shoppingList = currentList) }
        }
    }

    fun updateShoppingListItem(item: ShoppingItem) {
        val currentList = _uiState.value.shoppingList.toMutableList()
        val index = currentList.indexOfFirst { it.id == item.id }
        if (index != -1) {
            currentList[index] = item
            _uiState.update { it.copy(shoppingList = currentList) }
        }
    }

    fun deleteShoppingItem(item: ShoppingItem) {
        val currentList = _uiState.value.shoppingList.toMutableList()
        currentList.remove(item)
        _uiState.update { it.copy(shoppingList = currentList) }
    }

    fun removeCheckedItemsFromShoppingList() {
        val currentList = _uiState.value.shoppingList.toMutableList()
        currentList.removeAll { it.isChecked }
        _uiState.update { it.copy(shoppingList = currentList) }
    }
}