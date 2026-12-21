package com.cfdevelopment.RabEat.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.RestaurantMenu
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.cfdevelopment.RabEat.R
import com.cfdevelopment.RabEat.data.FoodItem
import com.cfdevelopment.RabEat.data.FoodRepository
import com.cfdevelopment.RabEat.data.MySQLRepository
import com.cfdevelopment.RabEat.ui.theme.RabCarrot
import com.cfdevelopment.RabEat.ui.theme.RabGreen
import com.cfdevelopment.RabEat.ui.viewmodel.OnboardingViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddFoodScreen(
    viewModel: OnboardingViewModel,
    mealType: String,
    onBack: () -> Unit,
    onFoodAdded: () -> Unit
) {
    var searchQuery by remember { mutableStateOf("") }
    val foodList = remember { mutableStateListOf<FoodItem>() }
    var isLoading by remember { mutableStateOf(true) }

    LaunchedEffect(mealType) {
        isLoading = true
        val localRecipes = FoodRepository.foodDatabase.filter { item ->
            item.type == mealType || (mealType == "Snacks" && item.type == "Snack") || item.type == "Personalizado"
        }
        val typeToQuery = if (mealType == "Snacks") "Snack" else mealType

        try {
            val cloudRecipes = MySQLRepository.getRecipesByType(typeToQuery)
            val localNames = localRecipes.map { it.name }.toSet()
            val uniqueCloudRecipes = cloudRecipes.filter { it.name !in localNames }
            foodList.clear()
            foodList.addAll((localRecipes + uniqueCloudRecipes).sortedBy { it.name })
        } catch (e: Exception) {
            foodList.clear()
            foodList.addAll(localRecipes.sortedBy { it.name })
        } finally {
            isLoading = false
        }
    }

    val filteredFood = if (searchQuery.isBlank()) foodList else foodList.filter { it.name.contains(searchQuery, ignoreCase = true) }

    Column(modifier = Modifier.fillMaxSize().background(Color.White)) {
        AddFoodHeader(mealType, onBack)

        OutlinedTextField(
            value = searchQuery,
            onValueChange = { searchQuery = it },
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp)
                .padding(top = 20.dp, bottom = 10.dp)
                .shadow(2.dp, RoundedCornerShape(16.dp)),
            placeholder = { Text("Buscar alimento...", color = Color.Gray) },
            leadingIcon = { Icon(Icons.Default.Search, null, tint = RabGreen) },
            shape = RoundedCornerShape(16.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = RabGreen,
                unfocusedBorderColor = Color.Transparent,
                focusedContainerColor = Color(0xFFF5F5F5),
                unfocusedContainerColor = Color(0xFFF5F5F5),
                focusedTextColor = Color.Black,
                unfocusedTextColor = Color.Black
            )
        )

        if (isLoading) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator(color = RabGreen)
            }
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(horizontal = 24.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(filteredFood, key = { it.name + it.id }) { food ->
                    FoodItemCard(
                        food = food,
                        onAddClick = {
                            val foodEntry = food.copy(type = mealType, id = kotlin.random.Random.nextInt())
                            viewModel.addFood(foodEntry)
                            onFoodAdded()
                        },
                        onToggleFavorite = {
                            val index = foodList.indexOf(food)
                            if (index != -1) {
                                val updatedFood = food.copy(isFavorite = !food.isFavorite)
                                foodList[index] = updatedFood
                                if (FoodRepository.foodDatabase.any { it.name == food.name }) {
                                    updateRepo(updatedFood)
                                }
                            }
                        }
                    )
                }
            }
        }
    }
}

@Composable
fun AddFoodHeader(mealType: String, onBack: () -> Unit) {
    // Selección dinámica de imagen según el mealType
    val headerImage = when (mealType) {
        "Desayuno" -> R.drawable.img_breakfast
        "Almuerzo" -> R.drawable.img_dinner
        "Bebida" -> R.drawable.rabeatcoach2
        "Cena" -> R.drawable.img_tea_coffee
        "Snacks" -> R.drawable.img_snack_apple
        else -> R.drawable.img_breakfast // Default
    }

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(140.dp) // Header más compacto para eliminar espacio muerto
            .clip(RoundedCornerShape(bottomStart = 35.dp, bottomEnd = 35.dp))
            .background(Brush.verticalGradient(listOf(RabGreen, RabCarrot)))
    ) {
        Image(
            painter = painterResource(id = headerImage),
            contentDescription = null,
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .size(110.dp) // Ajuste de tamaño para integración limpia
                .offset(y = 8.dp, x = 5.dp),
            contentScale = ContentScale.Fit
        )

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 50.dp, start = 12.dp, end = 20.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onBack) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Volver", tint = Color.White)
            }
            Column {
                Text(
                    text = "Agregar a $mealType",
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )
                Text(
                    text = "Busca o selecciona de tu lista",
                    fontSize = 13.sp,
                    color = Color.White.copy(alpha = 0.9f)
                )
            }
        }
    }
}

@Composable
fun FoodItemCard(food: FoodItem, onAddClick: () -> Unit, onToggleFavorite: () -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(2.dp),
        border = BorderStroke(1.dp, Color(0xFFEEEEEE))
    ) {
        Row(
            modifier = Modifier.padding(12.dp).fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier.size(50.dp).background(RabGreen.copy(alpha = 0.1f), RoundedCornerShape(12.dp)),
                contentAlignment = Alignment.Center
            ) {
                Icon(Icons.Default.RestaurantMenu, null, tint = RabGreen, modifier = Modifier.size(24.dp))
            }

            Spacer(modifier = Modifier.width(12.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(text = food.name, fontWeight = FontWeight.Bold, fontSize = 16.sp, color = Color.Black)
                Text(
                    text = "${food.calories} kcal • P:${food.protein} C:${food.carbs} G:${food.fat}",
                    fontSize = 12.sp,
                    color = Color.Gray
                )
            }

            IconButton(onClick = onToggleFavorite) {
                Icon(
                    imageVector = if (food.isFavorite) Icons.Filled.Favorite else Icons.Filled.FavoriteBorder,
                    contentDescription = null,
                    tint = if (food.isFavorite) RabGreen else Color.LightGray
                )
            }

            IconButton(onClick = onAddClick, modifier = Modifier.size(36.dp).background(RabGreen, CircleShape)) {
                Icon(Icons.Default.Add, null, tint = Color.White, modifier = Modifier.size(20.dp))
            }
        }
    }
}

fun updateRepo(updatedFood: FoodItem) {
    val currentDb = FoodRepository.foodDatabase.toMutableList()
    val index = currentDb.indexOfFirst { it.name == updatedFood.name }
    if (index != -1) {
        currentDb[index] = updatedFood
        FoodRepository.foodDatabase = currentDb
    }
}