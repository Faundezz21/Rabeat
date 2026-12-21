package com.cfdevelopment.RabEat.ui.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.cfdevelopment.RabEat.R
import com.cfdevelopment.RabEat.ui.theme.RabGreen

/**
 * LOGO DE MASCOTA: Usa tu imagen 3D real.
 * Se ve moderno porque aplicamos recorte circular y sombra.
 */
@Composable
fun RabIconProfessional(
    modifier: Modifier = Modifier,
    borderColor: Color = RabGreen
) {
    Image(
        painter = painterResource(id = R.drawable.rab_mascot), // TU IMAGEN AQUÍ
        contentDescription = "Logo Rab",
        contentScale = ContentScale.Crop, // Esto hace zoom al centro (la cara)
        modifier = modifier
            .aspectRatio(1f) // Mantiene la forma cuadrada/circular
            .shadow(elevation = 8.dp, shape = CircleShape) // Sombra suave
            .clip(CircleShape) // Recorta en círculo perfecto
            .border(2.dp, borderColor, CircleShape) // Borde fino del color de la marca
    )
}

/**
 * LOGO COMPLETO (Imagen + Texto)
 */
@Composable
fun RabLogoFull(
    modifier: Modifier = Modifier,
    iconSize: Dp = 300.dp, // Un poco más grande para que se luzca el conejo
    textColor: Color = MaterialTheme.colorScheme.onSurface
) {
    Row(
        modifier = modifier,
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Tu conejo
        RabIconProfessional(
            modifier = Modifier.size(iconSize)
        )

        // El texto profesional al lado
        Column {
            Text(
                text = "RabEat",
                style = MaterialTheme.typography.headlineMedium.copy(
                    fontWeight = FontWeight.Black, // Letra muy gruesa y fuerte
                    color = textColor,
                    letterSpacing = (-1).sp
                )
            )
            Text(
                text = "Tu Coach Nutricional", // Mensaje claro
                style = MaterialTheme.typography.bodySmall.copy(
                    color = textColor.copy(alpha = 0.7f),
                    fontWeight = FontWeight.Medium
                )
            )
        }
    }
}
// --- COMPATIBILIDAD CON PAYWALL ---
@Composable
fun AnimatedRabLogo(
    modifier: Modifier = Modifier,
    baseSize: Dp = 48.dp, // Valor por defecto para otros lados
    primaryColor: Color = RabGreen,
    eyeColor: Color = Color.White
) {
    // Aquí está el truco: Aplicamos el tamaño DIRECTAMENTE.
    // Si pasamos un modifier extra, se suma al final.
    RabIconProfessional(
        modifier = Modifier
            .size(baseSize) // 1. Primero aplicamos el tamaño base
            .then(modifier) // 2. Luego cualquier otro efecto
    )
}