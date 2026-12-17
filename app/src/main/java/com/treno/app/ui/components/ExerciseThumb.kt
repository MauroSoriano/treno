package com.treno.app.ui.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.FitnessCenter
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.treno.app.data.entity.ExerciseEntity
import com.treno.app.data.model.WorkoutType
import com.treno.app.data.seed.ExerciseImages
import com.treno.app.ui.theme.TrenoBorder
import com.treno.app.ui.theme.TrenoSurface2
import com.treno.app.ui.theme.workoutColor

/** Miniatura guía de un ejercicio (o ícono de mancuerna si no tiene imagen). */
@Composable
fun ExerciseThumb(
    exercise: ExerciseEntity,
    size: Dp,
    corner: Dp,
    modifier: Modifier = Modifier,
) {
    val shape = RoundedCornerShape(corner)
    val resId = ExerciseImages.imageFor(exercise.nombre)
    Box(
        modifier = modifier
            .size(size)
            .clip(shape)
            .background(TrenoSurface2)
            .border(1.dp, TrenoBorder, shape),
        contentAlignment = Alignment.Center,
    ) {
        if (resId != null) {
            Image(
                painter = painterResource(id = resId),
                contentDescription = "Imagen guía de ${exercise.nombre}",
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize(),
            )
        } else {
            Icon(
                imageVector = Icons.Rounded.FitnessCenter,
                contentDescription = "Sin imagen guía",
                tint = workoutColor(exercise.tipo).copy(alpha = 0.75f),
                modifier = Modifier.size(size * 0.45f),
            )
        }
    }
}

/** Variante para snapshots de sesión que ya no dependen de la biblioteca. */
@Composable
fun ExerciseThumbByName(
    nombre: String,
    tipo: WorkoutType,
    size: Dp,
    corner: Dp,
    modifier: Modifier = Modifier,
) {
    val shape = RoundedCornerShape(corner)
    val resId = ExerciseImages.imageFor(nombre)
    Box(
        modifier = modifier
            .size(size)
            .clip(shape)
            .background(TrenoSurface2)
            .border(1.dp, TrenoBorder, shape),
        contentAlignment = Alignment.Center,
    ) {
        if (resId != null) {
            Image(
                painter = painterResource(id = resId),
                contentDescription = "Imagen guía de $nombre",
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize(),
            )
        } else {
            Icon(
                imageVector = Icons.Rounded.FitnessCenter,
                contentDescription = "Sin imagen guía",
                tint = workoutColor(tipo).copy(alpha = 0.75f),
                modifier = Modifier.size(size * 0.45f),
            )
        }
    }
}
