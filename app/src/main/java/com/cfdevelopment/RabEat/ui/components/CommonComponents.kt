package com.cfdevelopment.RabEat.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.gestures.snapping.rememberSnapFlingBehavior
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.cfdevelopment.RabEat.ui.theme.RabGreen
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RabNumberPickerSheet(
    title: String,
    options: List<Int>,
    initialValue: Int,
    unit: String,
    onDismiss: () -> Unit,
    onValueSelected: (Int) -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    var selectedValue by remember { mutableIntStateOf(initialValue) }
    // Aseguramos que el índice inicial sea válido
    val initialIndex = options.indexOf(initialValue).coerceAtLeast(0)
    val listState = rememberLazyListState(initialFirstVisibleItemIndex = initialIndex)

    val flingBehavior = rememberSnapFlingBehavior(lazyListState = listState)
    val coroutineScope = rememberCoroutineScope()
    val haptic = LocalHapticFeedback.current

    val itemHeight = 60.dp
    val listHeight = 250.dp
    val verticalPadding = (listHeight - itemHeight) / 2

    val centerItemIndex by remember {
        derivedStateOf {
            val layoutInfo = listState.layoutInfo
            val visibleItems = layoutInfo.visibleItemsInfo
            val viewportCenter = (layoutInfo.viewportEndOffset + layoutInfo.viewportStartOffset) / 2
            visibleItems.minByOrNull { kotlin.math.abs((it.offset + it.size / 2) - viewportCenter) }?.index
        }
    }

    LaunchedEffect(centerItemIndex) {
        centerItemIndex?.let { index ->
            if (index in options.indices) {
                val newValue = options[index]
                if (selectedValue != newValue) {
                    selectedValue = newValue
                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                }
            }
        }
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = Color.White
    ) {
        Column(modifier = Modifier.fillMaxWidth().padding(24.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = title,
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
                color = Color.Gray
            )
            Spacer(modifier = Modifier.height(16.dp))

            // Lista con Scroll Vertical
            LazyColumn(
                state = listState,
                flingBehavior = flingBehavior,
                modifier = Modifier.fillMaxWidth().height(listHeight),
                horizontalAlignment = Alignment.CenterHorizontally,
                contentPadding = PaddingValues(vertical = verticalPadding)
            ) {
                items(options) { itemValue ->
                    val isSelected = itemValue == selectedValue

                    val scale by animateFloatAsState(
                        targetValue = if (isSelected) 1.3f else 0.85f,
                        animationSpec = tween(durationMillis = 200),
                        label = "scale"
                    )
                    val color by animateColorAsState(
                        targetValue = if (isSelected) RabGreen else Color.LightGray,
                        animationSpec = tween(durationMillis = 200),
                        label = "color"
                    )

                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(itemHeight)
                            .clickable {
                                selectedValue = itemValue
                                coroutineScope.launch {
                                    val index = options.indexOf(itemValue)
                                    if(index != -1) listState.animateScrollToItem(index)
                                }
                            }
                    ) {
                        Text(
                            text = "$itemValue $unit",
                            fontSize = 24.sp,
                            fontWeight = FontWeight.Bold,
                            color = color,
                            modifier = Modifier.align(Alignment.Center).scale(scale)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))
            Button(
                onClick = { onValueSelected(selectedValue) },
                modifier = Modifier.fillMaxWidth().height(50.dp),
                colors = ButtonDefaults.buttonColors(containerColor = RabGreen)
            ) {
                Text("Listo", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 18.sp)
            }
            Spacer(modifier = Modifier.height(24.dp))
        }
    }
}

@Composable
fun rabDataCard(label: String, value: String, modifier: Modifier = Modifier, onClick: () -> Unit) {
    Column(modifier = modifier) {
        Text(label, fontSize = 12.sp, color = Color.Gray, fontWeight = FontWeight.Bold)
        Spacer(modifier = Modifier.height(8.dp))
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(55.dp)
                .border(1.dp, Color.LightGray.copy(alpha = 0.5f), RoundedCornerShape(12.dp))
                .clip(RoundedCornerShape(12.dp))
                .background(Color(0xFFFAFAFA))
                .clickable { onClick() },
            contentAlignment = Alignment.Center
        ) {
            Text(value, fontSize = 20.sp, fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
fun MacroColumn(label: String, value: String, color: Color, icon: ImageVector? = null) {
    Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.width(70.dp)) {
        icon?.let {
            Icon(
                imageVector = it,
                contentDescription = label,
                tint = color,
                modifier = Modifier.size(24.dp)
            )
            Spacer(modifier = Modifier.height(8.dp))
        }
        Text(text = label, fontSize = 12.sp, color = Color.Gray, maxLines = 1)
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = value,
            fontSize = 18.sp,
            fontWeight = FontWeight.Bold,
            color = color
        )
    }
}

@Composable
fun VerticalDivider(modifier: Modifier = Modifier) {
    Box(
        modifier = Modifier
            .width(1.dp)
            .then(modifier)
            .background(Color.LightGray.copy(alpha = 0.5f))
    )
}

@Composable
fun ProfileButton(photoUri: Any?, userName: String, onProfileClick: () -> Unit) {
    Row(
        modifier = Modifier.clickable { onProfileClick() },
        verticalAlignment = Alignment.CenterVertically
    ) {
        // Placeholder visual para la foto de perfil
        Box(
            modifier = Modifier
                .size(40.dp)
                .clip(CircleShape)
                .background(Color.Gray),
            contentAlignment = Alignment.Center
        ) {
            // CORRECCIÓN: Evita el crash si el nombre está vacío (común al cargar datos)
            val initial = if (userName.isNotEmpty()) userName.first().toString() else "U"
            Text(text = initial, color = Color.White, fontWeight = FontWeight.Bold)
        }
        Spacer(modifier = Modifier.width(8.dp))

        // CORRECCIÓN: Texto por defecto si el nombre está cargando
        Text(
            text = if (userName.isNotEmpty()) userName else "Usuario",
            color = Color.White,
            fontWeight = FontWeight.Bold
        )
    }
}