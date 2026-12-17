package com.treno.app.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.FitnessCenter
import androidx.compose.material.icons.rounded.Recommend
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.treno.app.data.entity.DayPresetEntity
import com.treno.app.data.entity.ExerciseEntity
import com.treno.app.data.entity.TypeExerciseEntity
import com.treno.app.data.library.filterExercises
import com.treno.app.data.model.WorkoutType
import com.treno.app.data.model.displayLabel
import com.treno.app.data.session.planSessionExercises
import com.treno.app.ui.theme.BrandGreen
import com.treno.app.ui.theme.Danger
import com.treno.app.ui.theme.TrenoBorder
import com.treno.app.ui.theme.TrenoMuted
import com.treno.app.ui.theme.TrenoSurface
import com.treno.app.ui.theme.TrenoSurface2
import com.treno.app.ui.theme.TrenoText

/** Petición para abrir el diálogo de inicio de sesión (qué tipos y qué día de la semana). */
data class StartWorkoutRequest(
    val tipos: List<WorkoutType>,
    val planDayId: Long?,
    val diaSemana: Int, // 0 = lunes … 6 = domingo
)

private val DIAS_SEMANA = listOf("lunes", "martes", "miércoles", "jueves", "viernes", "sábado", "domingo")

/**
 * Pregunta con qué ejercicios empezar: plantilla recomendada (habituales del tipo) o
 * ejercicios personalizados; en estos últimos se puede guardar la selección como
 * plantilla predeterminada del día de la semana (p. ej. todos los jueves).
 */
@Composable
fun StartWorkoutDialog(
    request: StartWorkoutRequest,
    exercises: List<ExerciseEntity>,
    typeExercises: List<TypeExerciseEntity>,
    dayPresets: List<DayPresetEntity>,
    onConfirm: (exerciseIds: List<Long>?, savePresetDiaSemana: Int?) -> Unit,
    onDeletePreset: (Int) -> Unit,
    onDismiss: () -> Unit,
) {
    val diaLabel = DIAS_SEMANA.getOrElse(request.diaSemana) { "día" }
    val porId = remember(exercises) { exercises.associateBy { it.id } }
    val recomendados = remember(exercises, typeExercises, request.tipos) {
        planSessionExercises(exercises, typeExercises, request.tipos)
    }
    val preset = remember(dayPresets, exercises, request.diaSemana) {
        dayPresets
            .filter { it.diaSemana == request.diaSemana }
            .sortedBy { it.orden }
            .mapNotNull { porId[it.exerciseId] }
    }
    var showPicker by remember { mutableStateOf(false) }

    if (showPicker) {
        CustomExercisePickerDialog(
            exercises = exercises,
            sessionTypes = request.tipos,
            diaLabel = diaLabel,
            initialSelected = preset.map { it.id },
            onConfirm = { ids, guardarComoPlantilla ->
                onConfirm(ids, if (guardarComoPlantilla) request.diaSemana else null)
            },
            onBack = { showPicker = false },
        )
        return
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = TrenoSurface,
        title = {
            Column {
                Text("Empezar entrenamiento", color = TrenoText, fontWeight = FontWeight.Bold)
                Text(
                    request.tipos.displayLabel(),
                    color = TrenoMuted,
                    fontSize = 12.sp,
                )
            }
        },
        text = {
            Column {
                Text(
                    "¿Con qué ejercicios quieres entrenar hoy?",
                    color = TrenoMuted,
                    fontSize = 12.sp,
                    lineHeight = 17.sp,
                )
                Spacer(Modifier.height(12.dp))
                StartOptionCard(
                    title = "Plantilla recomendada",
                    subtitle = when (recomendados.size) {
                        0 -> "No hay ejercicios recomendados; elige los tuyos."
                        1 -> "1 ejercicio recomendado para ${request.tipos.displayLabel()} · podrás añadir más en la sesión"
                        else -> "${recomendados.size} ejercicios recomendados para ${request.tipos.displayLabel()} · podrás añadir más en la sesión"
                    },
                    icon = Icons.Rounded.Recommend,
                    onClick = { onConfirm(null, null) },
                )
                if (preset.isNotEmpty()) {
                    Spacer(Modifier.height(8.dp))
                    StartOptionCard(
                        title = "Plantilla de los $diaLabel",
                        subtitle = if (preset.size == 1) {
                            "Tu plantilla guardada · 1 ejercicio"
                        } else {
                            "Tu plantilla guardada · ${preset.size} ejercicios"
                        },
                        icon = Icons.Rounded.Bookmark,
                        onClick = { onConfirm(preset.map { it.id }, null) },
                        trailing = {
                            TextButton(
                                onClick = { onDeletePreset(request.diaSemana) },
                                contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp),
                            ) {
                                Text("Quitar", color = Danger, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                            }
                        },
                    )
                }
                Spacer(Modifier.height(8.dp))
                StartOptionCard(
                    title = "Ejercicios personalizados",
                    subtitle = "Elige tú los ejercicios. Podrás guardarlos como plantilla para todos los $diaLabel.",
                    icon = Icons.Rounded.Tune,
                    onClick = { showPicker = true },
                )
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancelar", color = TrenoMuted)
            }
        },
    )
}

@Composable
private fun StartOptionCard(
    title: String,
    subtitle: String,
    icon: ImageVector,
    onClick: () -> Unit,
    trailing: @Composable (() -> Unit)? = null,
) {
    val shape = RoundedCornerShape(14.dp)
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(shape)
            .background(TrenoSurface2)
            .border(1.dp, TrenoBorder, shape)
            .clickable(onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            modifier = Modifier
                .size(38.dp)
                .clip(RoundedCornerShape(11.dp))
                .background(BrandGreen.copy(alpha = 0.14f)),
            contentAlignment = Alignment.Center,
        ) {
            Icon(icon, contentDescription = null, tint = BrandGreen, modifier = Modifier.size(20.dp))
        }
        Spacer(Modifier.width(10.dp))
        Column(Modifier.weight(1f)) {
            Text(title, color = TrenoText, fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
            Spacer(Modifier.height(2.dp))
            Text(subtitle, color = TrenoMuted, fontSize = 11.sp, lineHeight = 15.sp)
        }
        if (trailing != null) {
            Spacer(Modifier.width(4.dp))
            trailing()
        } else {
            Icon(Icons.Rounded.Add, contentDescription = null, tint = TrenoMuted, modifier = Modifier.size(18.dp))
        }
    }
}

@Composable
private fun CustomExercisePickerDialog(
    exercises: List<ExerciseEntity>,
    sessionTypes: List<WorkoutType>,
    diaLabel: String,
    initialSelected: List<Long>,
    onConfirm: (List<Long>, Boolean) -> Unit,
    onBack: () -> Unit,
) {
    var query by remember { mutableStateOf("") }
    var selected by remember { mutableStateOf(initialSelected) }
    var guardarPlantilla by remember { mutableStateOf(true) }
    val lista = remember(exercises, query, sessionTypes) {
        filterExercises(exercises, query = query)
            .sortedWith(
                compareBy<ExerciseEntity> { it.tipo !in sessionTypes }
                    .thenBy { it.tipo.ordinal }
                    .thenBy { it.orden }
                    .thenBy { it.nombre }
            )
    }
    val selectedSet = selected.toSet()

    AlertDialog(
        onDismissRequest = onBack,
        containerColor = TrenoSurface,
        title = {
            Column {
                Text("Elige tus ejercicios", color = TrenoText, fontWeight = FontWeight.Bold)
                Text(
                    "Toca para añadir o quitar · ${selected.size} seleccionados",
                    color = TrenoMuted,
                    fontSize = 12.sp,
                )
            }
        },
        text = {
            Column {
                OutlinedTextField(
                    value = query,
                    onValueChange = { query = it },
                    placeholder = { Text("Buscar en la biblioteca…", fontSize = 13.sp) },
                    leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null, tint = TrenoMuted) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                )
                Spacer(Modifier.height(8.dp))
                LazyColumn(modifier = Modifier.heightIn(max = 280.dp)) {
                    items(lista, key = { it.id }) { ex ->
                        val marcado = ex.id in selectedSet
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(10.dp))
                                .background(if (marcado) BrandGreen.copy(alpha = 0.08f) else Color.Transparent)
                                .clickable {
                                    selected = if (marcado) selected - ex.id else selected + ex.id
                                }
                                .padding(horizontal = 4.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            ExerciseThumb(exercise = ex, size = 38.dp, corner = 9.dp)
                            Spacer(Modifier.width(8.dp))
                            Column(Modifier.weight(1f)) {
                                Text(
                                    ex.nombre,
                                    color = TrenoText,
                                    fontSize = 13.sp,
                                    fontWeight = if (marcado) FontWeight.SemiBold else FontWeight.Normal,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                                Text(
                                    "${ex.tipo.label} · ${ex.equipo.label}",
                                    color = TrenoMuted,
                                    fontSize = 11.sp,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                            }
                            Icon(
                                imageVector = if (marcado) Icons.Rounded.CheckCircle else Icons.Rounded.Add,
                                contentDescription = if (marcado) "Quitar de la selección" else "Añadir a la selección",
                                tint = if (marcado) BrandGreen else TrenoMuted,
                                modifier = Modifier.size(20.dp),
                            )
                        }
                    }
                    if (lista.isEmpty()) {
                        item {
                            Text(
                                "No hay ejercicios con esa búsqueda.",
                                color = TrenoMuted,
                                fontSize = 12.sp,
                                modifier = Modifier.padding(vertical = 12.dp),
                            )
                        }
                    }
                }
                Spacer(Modifier.height(8.dp))
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(TrenoSurface2)
                        .border(1.dp, TrenoBorder, RoundedCornerShape(12.dp))
                        .clickable { guardarPlantilla = !guardarPlantilla }
                        .padding(horizontal = 4.dp, vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Checkbox(
                        checked = guardarPlantilla,
                        onCheckedChange = { guardarPlantilla = it },
                        colors = CheckboxDefaults.colors(
                            checkedColor = BrandGreen,
                            uncheckedColor = TrenoMuted,
                            checkmarkColor = Color(0xFF182108),
                        ),
                    )
                    Column(Modifier.weight(1f)) {
                        Text(
                            "Guardar como plantilla de los $diaLabel",
                            color = TrenoText,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold,
                        )
                        Text(
                            "Se propondrá por defecto en las próximas sesiones de los $diaLabel.",
                            color = TrenoMuted,
                            fontSize = 10.sp,
                            lineHeight = 14.sp,
                        )
                    }
                }
            }
        },
        confirmButton = {
            TextButton(
                onClick = { onConfirm(selected, guardarPlantilla) },
                enabled = selected.isNotEmpty(),
            ) {
                Text(
                    if (selected.isEmpty()) "Empezar" else "Empezar (${selected.size})",
                    color = if (selected.isNotEmpty()) BrandGreen else TrenoMuted,
                    fontWeight = FontWeight.SemiBold,
                )
            }
        },
        dismissButton = {
            TextButton(onClick = onBack) {
                Text("Atrás", color = TrenoMuted)
            }
        },
    )
}
