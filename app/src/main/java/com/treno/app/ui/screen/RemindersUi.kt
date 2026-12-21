package com.treno.app.ui.screen

import android.app.TimePickerDialog
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.treno.app.data.reminder.MealReminderConfig
import com.treno.app.data.reminder.MealReminderSlot
import com.treno.app.data.reminder.sanitizarSlot
import com.treno.app.ui.theme.BrandGreen
import com.treno.app.ui.theme.Danger
import com.treno.app.ui.theme.TrenoBg
import com.treno.app.ui.theme.TrenoBorder
import com.treno.app.ui.theme.TrenoMuted
import com.treno.app.ui.theme.TrenoSurface
import com.treno.app.ui.theme.TrenoSurface2
import com.treno.app.ui.theme.TrenoText

@Composable
private fun switchColors() = SwitchDefaults.colors(
    checkedThumbColor = Color(0xFF182108),
    checkedTrackColor = BrandGreen,
    uncheckedThumbColor = TrenoMuted,
    uncheckedTrackColor = TrenoSurface,
    uncheckedBorderColor = TrenoBorder,
)

/**
 * Diálogo de recordatorios de comidas: interruptor general y una franja por comida según
 * `comidasPorDia` (2–6), con hora de aviso y rango horario opcional por comida.
 */
@Composable
internal fun MealReminderDialog(
    config: MealReminderConfig,
    onDismiss: () -> Unit,
    onSave: (activo: Boolean, slots: List<MealReminderSlot>) -> Unit,
    enRuta: Boolean = false,
) {
    var activo by remember(config) { mutableStateOf(config.activo) }
    var slots by remember(config) { mutableStateOf(config.slots) }
    var editando by remember { mutableStateOf<MealReminderSlot?>(null) }

    val guardar: () -> Unit = {
        val saneados = slots.mapIndexed { i, s -> sanitizarSlot(s, id = i, orden = i) }
        onSave(activo, saneados)
    }

    val cuerpo: @Composable () -> Unit = {
        Column(
            modifier = if (enRuta) {
                Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
            } else {
                Modifier
                    .heightIn(max = 480.dp)
                    .verticalScroll(rememberScrollState())
            },
        ) {
            val masterShape = RoundedCornerShape(12.dp)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(masterShape)
                    .background(TrenoSurface2)
                    .border(1.dp, TrenoBorder, masterShape)
                    .padding(start = 12.dp, end = 4.dp, top = 6.dp, bottom = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(Modifier.weight(1f)) {
                    Text("Activar recordatorios", color = TrenoText, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                    Text(
                        if (activo) "Se avisará a la hora de cada comida." else "Desactivados",
                        color = TrenoMuted,
                        fontSize = 10.sp,
                    )
                }
                Switch(checked = activo, onCheckedChange = { activo = it }, colors = switchColors())
            }
            Spacer(Modifier.height(10.dp))
            if (slots.isEmpty()) {
                Text("Cargando franjas…", color = TrenoMuted, fontSize = 12.sp)
            }
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                slots.forEach { slot ->
                    val shape = RoundedCornerShape(12.dp)
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(shape)
                            .background(TrenoSurface2)
                            .border(
                                1.dp,
                                if (activo && slot.activo) BrandGreen.copy(alpha = 0.45f) else TrenoBorder,
                                shape,
                            )
                            .clickable { editando = slot }
                            .padding(start = 12.dp, end = 4.dp, top = 8.dp, bottom = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Column(Modifier.weight(1f)) {
                            Text(
                                slot.etiqueta,
                                color = TrenoText,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.SemiBold,
                            )
                            Text(
                                slot.horarioTexto + if (!slot.activo) " · silenciada" else "",
                                color = if (slot.activo) BrandGreen else TrenoMuted,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Medium,
                            )
                        }
                        Switch(
                            checked = slot.activo,
                            onCheckedChange = { on ->
                                slots = slots.map { s -> if (s.id == slot.id) s.copy(activo = on) else s }
                            },
                            colors = switchColors(),
                        )
                    }
                }
            }
            Spacer(Modifier.height(8.dp))
            Text(
                "Toca una franja para cambiar la hora o añadir un rango (p. ej. 13:00–15:00).",
                color = TrenoMuted,
                fontSize = 10.sp,
                lineHeight = 14.sp,
            )
            if (enRuta) {
                Spacer(Modifier.height(18.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End,
                ) {
                    TextButton(onClick = onDismiss) {
                        Text("Cancelar", color = TrenoMuted)
                    }
                    Spacer(Modifier.width(8.dp))
                    TextButton(onClick = guardar, enabled = slots.isNotEmpty()) {
                        Text(
                            "Guardar",
                            color = if (slots.isNotEmpty()) BrandGreen else TrenoMuted,
                            fontWeight = FontWeight.SemiBold,
                        )
                    }
                }
            }
        }
    }

    if (enRuta) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(TrenoBg)
                .padding(horizontal = 18.dp, vertical = 12.dp),
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(38.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(TrenoSurface)
                        .border(1.dp, TrenoBorder, RoundedCornerShape(12.dp))
                        .clickable(onClick = onDismiss),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        Icons.Rounded.ArrowBack,
                        contentDescription = "Volver",
                        tint = TrenoText,
                        modifier = Modifier.size(18.dp),
                    )
                }
                Spacer(Modifier.width(10.dp))
                Column {
                    Text(
                        "RECORDATORIOS",
                        color = BrandGreen,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.SemiBold,
                        letterSpacing = 1.4.sp,
                    )
                    Text("Recordatorios de comidas", color = TrenoText, fontSize = 21.sp, fontWeight = FontWeight.Bold)
                    Text(
                        "${config.comidasPorDia} comidas al día · avisos a tu hora",
                        color = TrenoMuted,
                        fontSize = 11.sp,
                    )
                }
            }
            Spacer(Modifier.height(14.dp))
            cuerpo()
        }
    } else {
        AlertDialog(
            onDismissRequest = onDismiss,
            containerColor = TrenoSurface,
            title = {
                Column {
                    Text("Recordatorios de comidas", color = TrenoText, fontWeight = FontWeight.Bold)
                    Text(
                        "${config.comidasPorDia} comidas al día · avisos a tu hora",
                        color = TrenoMuted,
                        fontSize = 11.sp,
                    )
                }
            },
            text = { cuerpo() },
            confirmButton = {
                TextButton(onClick = guardar, enabled = slots.isNotEmpty()) {
                    Text(
                        "Guardar",
                        color = if (slots.isNotEmpty()) BrandGreen else TrenoMuted,
                        fontWeight = FontWeight.SemiBold,
                    )
                }
            },
            dismissButton = {
                TextButton(onClick = onDismiss) {
                    Text("Cancelar", color = TrenoMuted)
                }
            },
        )
    }

    editando?.let { slot ->
        EditMealSlotDialog(
            slot = slot,
            onDismiss = { editando = null },
            onSave = { nuevo ->
                slots = slots.map { if (it.id == nuevo.id) nuevo else it }
                editando = null
            },
        )
    }
}

@Composable
private fun BotonHora(texto: String, onClick: () -> Unit) {
    val shape = RoundedCornerShape(12.dp)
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
        Icon(
            Icons.Rounded.Schedule,
            contentDescription = null,
            tint = BrandGreen,
            modifier = Modifier.size(16.dp),
        )
        Spacer(Modifier.width(8.dp))
        Text(texto, color = TrenoText, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
    }
}

@Composable
private fun EditMealSlotDialog(
    slot: MealReminderSlot,
    onDismiss: () -> Unit,
    onSave: (MealReminderSlot) -> Unit,
) {
    val context = LocalContext.current
    var actual by remember(slot) { mutableStateOf(slot) }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = TrenoSurface,
        title = {
            Column {
                Text(actual.etiqueta, color = TrenoText, fontWeight = FontWeight.Bold)
                Text("Recordatorio de comida", color = TrenoMuted, fontSize = 11.sp)
            }
        },
        text = {
            Column {
                Text(
                    "HORA DEL AVISO",
                    color = TrenoMuted,
                    fontSize = 9.sp,
                    fontWeight = FontWeight.SemiBold,
                    letterSpacing = 1.sp,
                )
                Spacer(Modifier.height(5.dp))
                BotonHora(texto = "Inicio  ${actual.horaTexto}") {
                    TimePickerDialog(
                        context,
                        { _, h, m -> actual = actual.copy(hora = h, minuto = m) },
                        actual.hora,
                        actual.minuto,
                        true,
                    ).show()
                }
                Spacer(Modifier.height(10.dp))
                Text(
                    "RANGO HORARIO (OPCIONAL)",
                    color = TrenoMuted,
                    fontSize = 9.sp,
                    fontWeight = FontWeight.SemiBold,
                    letterSpacing = 1.sp,
                )
                Spacer(Modifier.height(5.dp))
                if (actual.tieneFin) {
                    BotonHora(texto = "Fin  ${actual.finTexto}") {
                        TimePickerDialog(
                            context,
                            { _, h, m -> actual = actual.copy(horaFin = h, minutoFin = m) },
                            actual.horaFin ?: actual.hora,
                            actual.minutoFin ?: actual.minuto,
                            true,
                        ).show()
                    }
                    Spacer(Modifier.height(4.dp))
                    TextButton(
                        onClick = { actual = actual.copy(horaFin = null, minutoFin = null) },
                        contentPadding = PaddingValues(horizontal = 4.dp, vertical = 0.dp),
                    ) {
                        Text("Quitar rango", color = Danger, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
                    }
                } else {
                    BotonHora(texto = "Añadir hora de fin") {
                        val total = (actual.hora * 60 + actual.minuto + 60).coerceAtMost(23 * 60 + 55)
                        actual = actual.copy(horaFin = total / 60, minutoFin = total % 60)
                    }
                }
                Spacer(Modifier.height(6.dp))
                val nombre = actual.etiqueta.lowercase()
                Text(
                    if (actual.tieneFin) {
                        "Aviso a las ${actual.horaTexto}. La ventana ${actual.horarioTexto} se muestra en la notificación para recordarte hasta qué hora puedes registrar «$nombre»."
                    } else {
                        "Aviso a las ${actual.horaTexto}. Puedes añadir una hora de fin para indicar hasta cuándo puedes registrar «$nombre»."
                    },
                    color = TrenoMuted,
                    fontSize = 10.sp,
                    lineHeight = 14.sp,
                )
            }
        },
        confirmButton = {
            TextButton(onClick = { onSave(sanitizarSlot(actual, actual.id, actual.orden)) }) {
                Text("Listo", color = BrandGreen, fontWeight = FontWeight.SemiBold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancelar", color = TrenoMuted)
            }
        },
    )
}
