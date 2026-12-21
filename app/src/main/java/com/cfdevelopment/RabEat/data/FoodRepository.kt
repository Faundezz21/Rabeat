package com.cfdevelopment.RabEat.data

import android.content.Context
import android.util.Log
import com.google.gson.Gson
import com.google.gson.annotations.SerializedName
import com.google.gson.reflect.TypeToken
import java.io.IOException
import kotlin.random.Random

// --- MODELO DE DATOS ---
// Esta clase es usada tanto por los JSON locales como por la API MySQL
data class FoodItem(
    val id: Int = Random.nextInt(),
    val name: String,
    // @SerializedName ayuda a leer los JSONs antiguos ("cals")
    // mientras mantenemos nombres limpios en Kotlin ("calories")
    @SerializedName("cals") val calories: Int,
    @SerializedName("pro") val protein: Int,
    @SerializedName("carb") val carbs: Int,
    val fat: Int,
    val type: String, // "Desayuno", "Almuerzo", "Cena", "Snack", "Bebida"
    var isFavorite: Boolean = false,
    @SerializedName("serving_desc") val serving_desc: String? = "1 porción"
)

// --- REPOSITORIO LOCAL (SINGLETON) ---
// Maneja la carga de alimentos desde los archivos JSON en 'assets'
object FoodRepository {

    // Lista maestra en memoria
    var foodDatabase: List<FoodItem> = emptyList()

    /**
     * Carga y combina los datos de todos los archivos JSON en 'assets'.
     * Se llama al iniciar la app en MainActivity.
     */
    fun initRecipes(context: Context) {
        val filesToLoad = listOf(
            "desayuno.json",
            "almuerzo.json",
            "cena.json",
            "bebidas.json",
            "snacks.json"
        )

        val combinedList = mutableListOf<FoodItem>()
        val gson = Gson()
        val listType = object : TypeToken<List<FoodItem>>() {}.type

        for (fileName in filesToLoad) {
            val jsonString = getJsonDataFromAsset(context, fileName)

            if (jsonString != null) {
                try {
                    val fileList: List<FoodItem> = gson.fromJson(jsonString, listType)
                    combinedList.addAll(fileList)
                    Log.d("RabEat", "Cargado $fileName: ${fileList.size} items.")
                } catch (e: Exception) {
                    Log.e("RabEat", "Error leyendo $fileName: ${e.message}")
                }
            }
        }

        foodDatabase = combinedList
        Log.d("RabEat", "TOTAL ASSETS: ${foodDatabase.size} alimentos listos.")
    }

    /**
     * Agrega una receta temporalmente a la memoria (para usarla al instante).
     */
    fun insertFood(food: FoodItem) {
        foodDatabase = foodDatabase + food
    }

    private fun getJsonDataFromAsset(context: Context, fileName: String): String? {
        return try {
            context.assets.open(fileName).bufferedReader().use { it.readText() }
        } catch (ioException: IOException) {
            ioException.printStackTrace()
            null
        }
    }

    /**
     * Sugiere una comida basada en calorías restantes (usando base de datos local)
     */
    fun recommendFood(remainingCalories: Int): FoodItem? {
        if (foodDatabase.isEmpty()) return null

        val potentialFoods = foodDatabase.filter { it.calories in 1..remainingCalories }

        return if (potentialFoods.isNotEmpty()) {
            potentialFoods[Random.nextInt(potentialFoods.size)]
        } else {
            // Si no alcanza para nada, buscar un snack ligero
            foodDatabase.filter { it.type.equals("Snack", ignoreCase = true) }
                .minByOrNull { it.calories }
        }
    }

    fun getAllFoods(): List<FoodItem> {
        return foodDatabase
    }

    fun toggleFavorite(food: FoodItem) {
        // Esto solo marca favorito en memoria local durante la sesión
        foodDatabase.find { it.id == food.id }?.isFavorite = !food.isFavorite
    }
}