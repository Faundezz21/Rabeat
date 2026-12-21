package com.cfdevelopment.RabEat.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AddCircle
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.cfdevelopment.RabEat.data.FoodItem
import com.cfdevelopment.RabEat.ui.theme.LightTextPrimary
import com.cfdevelopment.RabEat.ui.theme.LightTextSecondary
import com.cfdevelopment.RabEat.ui.theme.RabCarrot
import com.cfdevelopment.RabEat.ui.theme.RabGreen

@Composable
fun FoodListItem(food: FoodItem, onClick: () -> Unit) {
    Card(
        onClick = onClick,
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 6.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(2.dp),
        shape = RoundedCornerShape(12.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1f)) {
                // Nombre del Alimento
                Text(
                    text = food.name,
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp,
                    color = LightTextPrimary
                )

                // MEJORA: Mostrar la porción si existe (ej: "1 unidad", "100g")
                if (!food.serving_desc.isNullOrEmpty()) {
                    Text(
                        text = food.serving_desc,
                        fontSize = 12.sp,
                        color = LightTextSecondary,
                        fontStyle = FontStyle.Italic
                    )
                }

                Spacer(modifier = Modifier.height(4.dp))

                // Macros visuales
                Row {
                    Text("${food.calories} kcal", fontSize = 12.sp, color = RabCarrot, fontWeight = FontWeight.Bold)
                    Text(" • P: ${food.protein}g", fontSize = 12.sp, color = LightTextSecondary)
                    Text(" • C: ${food.carbs}g", fontSize = 12.sp, color = LightTextSecondary)
                    Text(" • G: ${food.fat}g", fontSize = 12.sp, color = LightTextSecondary)
                }
            }

            // Botón Agregar
            Icon(
                imageVector = Icons.Default.AddCircle,
                contentDescription = "Agregar",
                tint = RabGreen,
                modifier = Modifier.size(28.dp)
            )
        }
    }
}
