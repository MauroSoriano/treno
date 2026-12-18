package com.treno.app.ui.components

import android.graphics.BitmapFactory
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.treno.app.ui.theme.BrandGreen
import com.treno.app.ui.theme.CardioEnd

/**
 * Avatar circular del usuario: muestra la foto de perfil si existe y se puede decodificar;
 * si no, la inicial del nombre sobre el degradado verde/turquesa de la app.
 */
@Composable
fun ProfileAvatar(
    photoPath: String?,
    nombre: String,
    modifier: Modifier = Modifier,
    size: Dp = 46.dp,
    textSize: TextUnit = 16.sp,
) {
    val bitmap = remember(photoPath) {
        photoPath?.takeIf { it.isNotBlank() }?.let { ruta ->
            runCatching { BitmapFactory.decodeFile(ruta) }.getOrNull()
        }
    }
    Box(
        modifier = modifier
            .size(size)
            .clip(CircleShape)
            .background(Brush.linearGradient(listOf(BrandGreen, CardioEnd))),
        contentAlignment = Alignment.Center,
    ) {
        if (bitmap != null) {
            Image(
                bitmap = bitmap.asImageBitmap(),
                contentDescription = "Foto de perfil",
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .fillMaxSize()
                    .clip(CircleShape),
            )
        } else {
            val inicial = nombre.trim().ifBlank { "Atleta" }.first().uppercaseChar().toString()
            Text(inicial, color = Color.White, fontWeight = FontWeight.Bold, fontSize = textSize)
        }
    }
}
