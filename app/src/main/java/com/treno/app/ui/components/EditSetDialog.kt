package com.treno.app.ui.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.KeyboardArrowUp
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedButton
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.treno.app.data.entity.SetEntryEntity
import com.treno.app.data.model.IntensidadCardio
import com.treno.app.data.model.WeightUnit
import com.treno.app.data.session.SetInput
import com.treno.app.data.session.duracionSegundosEfectivos
import com.treno.app.data.session.parseWeightInput
import com.treno.app.data.session.weightInputValue
import com.treno.app.ui.theme.BrandGreen
import com.treno.app.ui.theme.Danger
import com.treno.app.ui.theme.TrenoMuted
import com.treno.app.ui.theme.TrenoSurface
import com.treno.app.ui.theme.TrenoText
import kotlin.math.ceil

/**
 * Edita una serie ya registrada (peso/reps, minutos+segundos, intensidad en cardio,
 * calentamiento). Se usa tanto en la sesión en vivo como al revisar una sesión pasada;
 * [onMove] es opcional y, si es null, no muestra los botones para reordenar la serie.
 */
@Composable
fun EditSetDialog(
    set: SetEntryEntity,
    timeBased: Boolean,
    esCardio: Boolean,
    unit: WeightUnit,
    onSave: (SetInput) -> Unit,
    onDelete: () -> Unit,
    onDismiss: () -> Unit,
    onMove: ((Int) -> Unit)? = null,
) {
    var peso by remember { mutableStateOf(if (timeBased) "" else weightInputValue(set.pesoKg, unit)) }
    var unidadSel by remember { mutableStateOf(unit) }
    var reps by remember { mutableStateOf(if (timeBased) "" else (set.reps?.toString() ?: "")) }
    val segundosIniciales = if (timeBased) set.duracionSegundosEfectivos() else 0
    var minutos by remember { mutableStateOf(if (timeBased) (segundosIniciales / 60).toString() else "") }
    var segundos by remember { mutableStateOf(if (timeBased) (segundosIniciales % 60).let { if (it == 0) "" else it.toString() } else "") }
    var intensidad by remember { mutableStateOf(set.intensidad ?: IntensidadCardio.MODERADA) }
    var calentamiento by remember { mutableStateOf(set.calentamiento) }

    val pesoKg = when {
        timeBased -> null
        peso.isBlank() -> null
        else -> parseWeightInput(peso, unidadSel)
    }
    val pesoInvalido = !timeBased && peso.isNotBlank() && pesoKg == null
    val repsInt = reps.trim().toIntOrNull()?.takeIf { it > 0 }
    val minutosInt = minutos.trim().toIntOrNull() ?: 0
    val segundosInt = segundos.trim().toIntOrNull() ?: 0
    val segundosInvalidos = timeBased && segundosInt > 59
    val totalSegundos = minutosInt * 60 + segundosInt
    val duracionInvalida = timeBased && (segundosInvalidos || totalSegundos <= 0)
    val valido = if (timeBased) !duracionInvalida else repsInt != null && !pesoInvalido

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = TrenoSurface,
        title = { Text("Editar serie ${set.numeroSerie}", color = TrenoText, fontWeight = FontWeight.Bold) },
        text = {
            Column {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    if (!timeBased) {
                        OutlinedTextField(
                            value = peso,
                            onValueChange = { peso = it },
                            placeholder = { Text("0") },
                            singleLine = true,
                            isError = pesoInvalido,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                            modifier = Modifier.weight(1f),
                        )
                        WeightUnitToggle(
                            selected = unidadSel,
                            onSelect = { nueva ->
                                if (nueva != unidadSel) {
                                    val kg = parseWeightInput(peso, unidadSel)
                                    if (kg != null) peso = weightInputValue(kg, nueva)
                                    unidadSel = nueva
                                }
                            },
                        )
                        OutlinedTextField(
                            value = reps,
                            onValueChange = { reps = it.filter(Char::isDigit).take(4) },
                            label = { Text("Reps") },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            modifier = Modifier.weight(1f),
                        )
                    } else {
                        OutlinedTextField(
                            value = minutos,
                            onValueChange = { minutos = it.filter(Char::isDigit).take(3) },
                            label = { Text("Min") },
                            singleLine = true,
                            isError = duracionInvalida && minutosInt == 0 && segundosInt == 0,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            modifier = Modifier.weight(1f),
                        )
                        OutlinedTextField(
                            value = segundos,
                            onValueChange = { segundos = it.filter(Char::isDigit).take(2) },
                            label = { Text("Seg") },
                            placeholder = { Text("0") },
                            singleLine = true,
                            isError = segundosInvalidos,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            modifier = Modifier.weight(1f),
                        )
                    }
                }
                if (pesoInvalido) {
                    Spacer(Modifier.height(4.dp))
                    Text(
                        "Escribe un peso válido, por ejemplo 60 o 60,5.",
                        color = Danger,
                        fontSize = 11.sp,
                    )
                }
                if (duracionInvalida) {
                    Spacer(Modifier.height(4.dp))
                    Text(
                        if (segundosInvalidos) "Los segundos deben estar entre 0 y 59."
                        else "Escribe una duración mayor que cero.",
                        color = Danger,
                        fontSize = 11.sp,
                    )
                }
                if (timeBased && esCardio) {
                    Spacer(Modifier.height(12.dp))
                    Text(
                        "INTENSIDAD",
                        color = TrenoMuted,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.SemiBold,
                        letterSpacing = 1.1.sp,
                    )
                    Spacer(Modifier.height(6.dp))
                    IntensitySelector(
                        selected = intensidad,
                        onSelect = { intensidad = it },
                    )
                }
                Spacer(Modifier.height(8.dp))
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(10.dp))
                        .clickable { calentamiento = !calentamiento },
                ) {
                    Checkbox(
                        checked = calentamiento,
                        onCheckedChange = { calentamiento = it },
                        colors = CheckboxDefaults.colors(
                            checkedColor = BrandGreen,
                            uncheckedColor = TrenoMuted,
                            checkmarkColor = Color(0xFF182108),
                        ),
                    )
                    Column {
                        Text("Calentamiento", color = TrenoText, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                        Text("No cuenta para el volumen", color = TrenoMuted, fontSize = 11.sp)
                    }
                }
                if (onMove != null) {
                    Spacer(Modifier.height(10.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedButton(
                            onClick = { onMove(-1) },
                            modifier = Modifier.weight(1f),
                            contentPadding = PaddingValues(vertical = 8.dp),
                        ) {
                            Icon(
                                Icons.Rounded.KeyboardArrowUp,
                                contentDescription = null,
                                tint = TrenoMuted,
                                modifier = Modifier.size(16.dp),
                            )
                            Spacer(Modifier.width(4.dp))
                            Text("Subir", color = TrenoMuted, fontSize = 12.sp)
                        }
                        OutlinedButton(
                            onClick = { onMove(1) },
                            modifier = Modifier.weight(1f),
                            contentPadding = PaddingValues(vertical = 8.dp),
                        ) {
                            Icon(
                                Icons.Rounded.KeyboardArrowDown,
                                contentDescription = null,
                                tint = TrenoMuted,
                                modifier = Modifier.size(16.dp),
                            )
                            Spacer(Modifier.width(4.dp))
                            Text("Bajar", color = TrenoMuted, fontSize = 12.sp)
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(
                onClick = {
                    val input = if (timeBased) {
                        SetInput(
                            pesoKg = null,
                            unidad = unidadSel,
                            reps = ceil(totalSegundos / 60.0).toInt().coerceAtLeast(1),
                            calentamiento = calentamiento,
                            intensidad = if (esCardio) intensidad else null,
                            duracionSegundos = totalSegundos,
                        )
                    } else {
                        SetInput(
                            pesoKg = pesoKg,
                            unidad = unidadSel,
                            reps = repsInt,
                            calentamiento = calentamiento,
                        )
                    }
                    onSave(input)
                },
                enabled = valido,
            ) {
                Text(
                    "Guardar",
                    color = if (valido) BrandGreen else TrenoMuted,
                    fontWeight = FontWeight.SemiBold,
                )
            }
        },
        dismissButton = {
            Row {
                TextButton(onClick = onDelete) {
                    Text("Eliminar", color = Danger, fontWeight = FontWeight.SemiBold)
                }
                TextButton(onClick = onDismiss) {
                    Text("Cancelar", color = TrenoMuted)
                }
            }
        },
    )
}
