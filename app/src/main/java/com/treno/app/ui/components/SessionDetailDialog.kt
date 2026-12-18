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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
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
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.treno.app.data.entity.SessionEntity
import com.treno.app.data.entity.SessionExerciseEntity
import com.treno.app.data.entity.SetEntryEntity
import com.treno.app.data.model.SensacionEntrenamiento
import com.treno.app.data.model.TipoRegistro
import com.treno.app.data.model.WeightUnit
import com.treno.app.data.model.WorkoutType
import com.treno.app.data.model.displayLabel
import com.treno.app.data.progress.epochDayOfMillis
import com.treno.app.data.progress.formatShortDate
import com.treno.app.data.progress.formatTime
import com.treno.app.data.progress.recentDateLabel
import com.treno.app.data.session.formatCronometro
import com.treno.app.data.session.formatElapsed
import com.treno.app.data.session.formatDuracion
import com.treno.app.data.session.formatVolume
import com.treno.app.data.session.formatCronometro
import com.treno.app.data.session.formatWeight
import com.treno.app.data.session.isTimeBased
import com.treno.app.data.session.resumenTimeBased
import com.treno.app.data.session.sessionVolumeKg
import com.treno.app.data.progress.sessionRestOvertimeSeconds
import com.treno.app.ui.theme.Amber
import com.treno.app.ui.theme.BrandGreen
import com.treno.app.ui.theme.Danger
import com.treno.app.ui.theme.Good
import com.treno.app.ui.theme.TrenoBorder
import com.treno.app.ui.theme.TrenoMuted
import com.treno.app.ui.theme.TrenoSurface
import com.treno.app.ui.theme.TrenoSurface2
import com.treno.app.ui.theme.TrenoText
import com.treno.app.ui.theme.TrenoSurface3
import java.time.LocalDate
import java.util.Locale

private fun feelingColor(sensacion: SensacionEntrenamiento): Color = when (sensacion) {
    SensacionEntrenamiento.EXCELENTE -> Good
    SensacionEntrenamiento.BIEN -> BrandGreen
    SensacionEntrenamiento.MEDIO -> Amber
    SensacionEntrenamiento.MAL -> Color(0xFFFF8A3D)
    SensacionEntrenamiento.FATAL -> Danger
}

private data class DetailExercise(
    val nombre: String,
    val tipo: WorkoutType,
    val equipo: String?,
    val sets: List<SetEntryEntity>,
    val timeBased: Boolean,
    val esCardio: Boolean,
)

/**
 * Ficha de una sesión terminada: duración, series, volumen, notas y el detalle de cada
 * ejercicio con sus pesos, repeticiones o minutos. Usa la copia (snapshot) de la sesión,
 * así que sigue siendo fiel aunque después se edite la biblioteca.
 * Si se pasan [onEditSet] / [onDeleteSession], permite corregir series pasadas o borrar
 * la sesión completa (los récords, la XP y la racha se recalculan solos).
 */
@Composable
fun SessionDetailDialog(
    session: SessionEntity,
    sessionExercises: List<SessionExerciseEntity>,
    sets: List<SetEntryEntity>,
    unit: WeightUnit,
    onDismiss: () -> Unit,
    onEditSet: ((SetEntryEntity, Boolean, Boolean) -> Unit)? = null,
    onDeleteSession: (() -> Unit)? = null,
) {
    var confirmDelete by remember { mutableStateOf(false) }
    val fin = session.finMillis ?: session.inicioMillis
    val esLocale = remember { Locale.forLanguageTag("es-ES") }
    val tipos = session.tipos.ifEmpty { listOf(session.tipo) }
    val volumen = remember(sets) { sessionVolumeKg(sets) }
    val descansoExcedido = remember(sets) { sessionRestOvertimeSeconds(sets) }
    val setsPorOrden = remember(sets) { sets.groupBy { it.orden } }
    val detalle = remember(sessionExercises, sets, tipos) {
        val ejercicios = sessionExercises.sortedBy { it.orden }
        if (ejercicios.isNotEmpty()) {
            ejercicios.map { ex ->
                DetailExercise(
                    nombre = ex.nombre,
                    tipo = ex.tipo,
                    equipo = ex.equipo.label,
                    sets = setsPorOrden[ex.orden].orEmpty().sortedBy { it.numeroSerie },
                    timeBased = ex.tipoRegistro == TipoRegistro.TIEMPO,
                    esCardio = ex.tipo == WorkoutType.CARDIO,
                )
            }
        } else {
            // Sesiones antiguas sin snapshot: se reconstruye desde las series guardadas.
            sets.groupBy { it.orden }
                .toSortedMap()
                .map { (_, lista) ->
                    val primera = lista.first()
                    val tipo = tipos.first()
                    DetailExercise(
                        nombre = primera.nombreEjercicio,
                        tipo = tipo,
                        equipo = primera.equipo.label,
                        sets = lista.sortedBy { it.numeroSerie },
                        timeBased = tipo.isTimeBased(),
                        esCardio = tipo == WorkoutType.CARDIO,
                    )
                }
        }
    }

    val hoy = remember { LocalDate.now().toEpochDay() }
    val diaSesion = remember(session.inicioMillis) { epochDayOfMillis(session.inicioMillis) }
    val etiquetaFecha = remember(diaSesion, hoy, esLocale) {
        if (diaSesion == hoy || diaSesion == hoy - 1) {
            recentDateLabel(session.inicioMillis, hoy, esLocale)
        } else {
            formatShortDate(LocalDate.ofEpochDay(diaSesion), esLocale)
        }
    }

    if (confirmDelete && onDeleteSession != null) {
        AlertDialog(
            onDismissRequest = { confirmDelete = false },
            containerColor = TrenoSurface,
            title = { Text("Borrar sesión", color = TrenoText, fontWeight = FontWeight.Bold) },
            text = {
                Text(
                    "Se borrará esta sesión con todas sus series. La XP, los récords y la racha se recalcularán sin ella. Esta acción no se puede deshacer.",
                    color = TrenoMuted,
                    fontSize = 14.sp,
                    lineHeight = 20.sp,
                )
            },
            confirmButton = {
                TextButton(onClick = {
                    confirmDelete = false
                    onDeleteSession()
                }) {
                    Text("Borrar", color = Danger, fontWeight = FontWeight.SemiBold)
                }
            },
            dismissButton = {
                TextButton(onClick = { confirmDelete = false }) {
                    Text("Cancelar", color = TrenoMuted)
                }
            },
        )
        return
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = TrenoSurface,
        title = {
            Column {
                Text("Detalle de la sesión", color = TrenoText, fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(2.dp))
                Text(
                    "$etiquetaFecha · ${formatTime(session.inicioMillis)} – ${formatTime(fin)}",
                    color = TrenoMuted,
                    fontSize = 12.sp,
                )
                Spacer(Modifier.height(2.dp))
                Text(
                    tipos.displayLabel(),
                    color = BrandGreen,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold,
                )
                if (!session.completada) {
                    Spacer(Modifier.height(2.dp))
                    Text(
                        text = if (session.motivoIncompleta.isBlank()) "Incompleta" else "Incompleta · ${session.motivoIncompleta}",
                        color = Amber,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold,
                    )
                }
                session.sensacion?.let { sensacion ->
                    Spacer(Modifier.height(2.dp))
                    Text(
                        "Se sintió: ${sensacion.label}",
                        color = feelingColor(sensacion),
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold,
                    )
                }
            }
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = 480.dp)
                    .verticalScroll(rememberScrollState()),
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    DetailStat("Duración", formatElapsed(session.inicioMillis, fin), Modifier.weight(1f))
                    DetailStat("Series", sets.size.toString(), Modifier.weight(1f))
                    DetailStat("Volumen", "${formatVolume(volumen, unit)} ${unit.label}", Modifier.weight(1f))
                }
                if (descansoExcedido > 0) {
                    Spacer(Modifier.height(8.dp))
                    val shape = RoundedCornerShape(10.dp)
                    Text(
                        text = "Descanso excedido: ${formatDuracion(descansoExcedido)} · afecta a la densidad del entrenamiento.",
                        color = Danger,
                        fontSize = 11.sp,
                        lineHeight = 15.sp,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(shape)
                            .background(Danger.copy(alpha = 0.10f))
                            .border(1.dp, Danger.copy(alpha = 0.40f), shape)
                            .padding(horizontal = 10.dp, vertical = 7.dp),
                    )
                }
                if (session.notas.isNotBlank()) {
                    Spacer(Modifier.height(10.dp))
                    val shape = RoundedCornerShape(10.dp)
                    Text(
                        text = "“${session.notas}”",
                        color = TrenoText,
                        fontSize = 12.sp,
                        lineHeight = 17.sp,
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(shape)
                            .background(TrenoSurface2)
                            .border(1.dp, TrenoBorder, shape)
                            .padding(horizontal = 10.dp, vertical = 8.dp),
                    )
                }
                Spacer(Modifier.height(12.dp))
                if (detalle.isEmpty()) {
                    Text(
                        "Esta sesión no tiene ejercicios registrados.",
                        color = TrenoMuted,
                        fontSize = 12.sp,
                    )
                } else {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        detalle.forEach { ejercicio ->
                            DetailExerciseBlock(
                                ejercicio = ejercicio,
                                unit = unit,
                                onEditSet = onEditSet,
                            )
                        }
                    }
                    if (onEditSet != null) {
                        Spacer(Modifier.height(8.dp))
                        Text(
                            "Toca una serie para corregir su peso, repeticiones o minutos.",
                            color = TrenoMuted,
                            fontSize = 10.sp,
                            lineHeight = 14.sp,
                        )
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text("Cerrar", color = BrandGreen, fontWeight = FontWeight.SemiBold)
            }
        },
        dismissButton = if (onDeleteSession != null) {
            {
                TextButton(onClick = { confirmDelete = true }) {
                    Text("Eliminar sesión", color = Danger, fontWeight = FontWeight.SemiBold)
                }
            }
        } else {
            null
        },
    )
}

@Composable
private fun DetailStat(label: String, value: String, modifier: Modifier = Modifier) {
    Column(modifier) {
        Text(
            label.uppercase(Locale.forLanguageTag("es-ES")),
            color = TrenoMuted,
            fontSize = 9.sp,
            fontWeight = FontWeight.SemiBold,
            letterSpacing = 1.sp,
        )
        Spacer(Modifier.height(3.dp))
        Text(
            value,
            color = TrenoText,
            fontSize = 14.sp,
            fontWeight = FontWeight.Bold,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

@Composable
private fun DetailExerciseBlock(
    ejercicio: DetailExercise,
    unit: WeightUnit,
    onEditSet: ((SetEntryEntity, Boolean, Boolean) -> Unit)? = null,
) {
    val shape = RoundedCornerShape(14.dp)
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(shape)
            .background(TrenoSurface2)
            .border(1.dp, TrenoBorder, shape)
            .padding(10.dp),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            ExerciseThumbByName(
                nombre = ejercicio.nombre,
                tipo = ejercicio.tipo,
                size = 40.dp,
                corner = 10.dp,
            )
            Spacer(Modifier.width(9.dp))
            Column(Modifier.weight(1f)) {
                Text(
                    ejercicio.nombre,
                    color = TrenoText,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = listOfNotNull(ejercicio.tipo.label, ejercicio.equipo).joinToString(" · "),
                    color = TrenoMuted,
                    fontSize = 11.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            val texto = if (ejercicio.sets.size == 1) "1 serie" else "${ejercicio.sets.size} series"
            Text(texto, color = TrenoMuted, fontSize = 11.sp)
        }
        if (ejercicio.sets.isEmpty()) {
            Spacer(Modifier.height(6.dp))
            Text("Sin series registradas", color = TrenoMuted, fontSize = 12.sp)
        } else {
            Spacer(Modifier.height(8.dp))
            Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
                ejercicio.sets.forEach { set ->
                    val accent = if (set.calentamiento) Amber else Good
                    val rowShape = RoundedCornerShape(9.dp)
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(rowShape)
                            .background(TrenoSurface3.copy(alpha = 0.6f))
                            .then(
                                if (onEditSet != null) {
                                    Modifier.clickable { onEditSet(set, ejercicio.timeBased, ejercicio.esCardio) }
                                } else {
                                    Modifier
                                }
                            )
                            .padding(horizontal = 8.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Box(
                            modifier = Modifier
                                .size(22.dp)
                                .clip(RoundedCornerShape(6.dp))
                                .background(accent.copy(alpha = 0.18f)),
                            contentAlignment = Alignment.Center,
                        ) {
                            Text(
                                set.numeroSerie.toString(),
                                color = accent,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                            )
                        }
                        Spacer(Modifier.width(8.dp))
                        Text(
                            text = if (ejercicio.timeBased) {
                                set.resumenTimeBased()
                            } else {
                                val peso = set.pesoKg?.let { "${formatWeight(it, unit)} ${unit.label}" } ?: "Peso corporal"
                                "$peso × ${set.reps ?: 0} reps"
                            },
                            color = TrenoText,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold,
                            modifier = Modifier.weight(1f),
                        )
                        if (set.descansoExcedidoSegundos > 0) {
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(6.dp))
                                    .background(Danger.copy(alpha = 0.16f))
                                    .padding(horizontal = 5.dp, vertical = 2.dp),
                            ) {
                                Text(
                                    "DESC. +${formatCronometro(set.descansoExcedidoSegundos)}",
                                    color = Danger,
                                    fontSize = 8.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    letterSpacing = 0.3.sp,
                                )
                            }
                            Spacer(Modifier.width(5.dp))
                        }
                        if (set.calentamiento) {
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(6.dp))
                                    .background(Amber.copy(alpha = 0.16f))
                                    .padding(horizontal = 5.dp, vertical = 2.dp),
                            ) {
                                Text(
                                    "CALENT.",
                                    color = Amber,
                                    fontSize = 8.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    letterSpacing = 0.5.sp,
                                )
                            }
                        }
                        if (onEditSet != null) {
                            Spacer(Modifier.width(6.dp))
                            Icon(
                                Icons.Rounded.Edit,
                                contentDescription = "Editar serie",
                                tint = TrenoMuted,
                                modifier = Modifier.size(14.dp),
                            )
                        }
                    }
                }
            }
        }
    }
}
