package com.treno.app.ui.screen

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.FitnessCenter
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.KeyboardArrowUp
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.TrendingUp
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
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
import com.treno.app.data.entity.SessionEntity
import com.treno.app.data.entity.SessionExerciseEntity
import com.treno.app.data.entity.SetEntryEntity
import com.treno.app.data.model.WeightUnit
import com.treno.app.data.model.displayLabel
import com.treno.app.data.plan.weekMonday
import com.treno.app.data.progress.ExerciseRecord
import com.treno.app.data.progress.WeekVolume
import com.treno.app.data.progress.epochDayOfMillis
import com.treno.app.data.progress.exerciseRecords
import com.treno.app.data.progress.formatShortDate
import com.treno.app.data.progress.formatTime
import com.treno.app.data.progress.recentDateLabel
import com.treno.app.data.progress.totalVolumeKg
import com.treno.app.data.progress.volumeStatParts
import com.treno.app.data.progress.weeklyVolumeSeries
import com.treno.app.data.session.formatElapsed
import com.treno.app.data.session.formatVolume
import com.treno.app.data.session.formatWeight
import com.treno.app.data.session.isTimeBased
import com.treno.app.data.session.sessionVolumeKg
import com.treno.app.ui.components.ExerciseThumbByName
import com.treno.app.ui.components.SessionDetailDialog
import com.treno.app.ui.theme.Amber
import com.treno.app.ui.theme.BrandGreen
import com.treno.app.ui.theme.CardioEnd
import com.treno.app.ui.theme.FocusEnd
import com.treno.app.ui.theme.TrenoBg
import com.treno.app.ui.theme.TrenoBorder
import com.treno.app.ui.theme.TrenoMuted
import com.treno.app.ui.theme.TrenoSurface
import com.treno.app.ui.theme.TrenoSurface2
import com.treno.app.ui.theme.TrenoSurface3
import com.treno.app.ui.theme.TrenoText
import com.treno.app.ui.theme.workoutColor
import java.time.LocalDate
import java.util.Locale

private const val SEMANAS_GRAFICA = 8
private const val RECORDS_VISIBLES_POR_DEFECTO = 4

@Composable
fun ProgressScreen(
    sessions: List<SessionEntity>,
    sessionExercises: List<SessionExerciseEntity>,
    allSets: List<SetEntryEntity>,
    rachaSemanas: Int,
    weightUnit: WeightUnit,
    modifier: Modifier = Modifier,
) {
    val esLocale = remember { Locale.forLanguageTag("es-ES") }
    val hoyEpochDay = remember { LocalDate.now().toEpochDay() }
    val terminadas = remember(sessions) {
        sessions.filter { it.finMillis != null }.sortedByDescending { it.inicioMillis }
    }
    val idsTerminadas = remember(terminadas) { terminadas.map { it.id }.toSet() }
    val setsTerminadas = remember(allSets, idsTerminadas) {
        allSets.filter { it.sessionId in idsTerminadas }
    }
    val volumenTotal = remember(setsTerminadas) { totalVolumeKg(setsTerminadas) }
    val volumenPartes = remember(volumenTotal, weightUnit) { volumeStatParts(volumenTotal, weightUnit) }
    val semanas = remember(sessions, allSets, hoyEpochDay) {
        weeklyVolumeSeries(sessions, allSets, hoyEpochDay, weeks = SEMANAS_GRAFICA)
    }
    val records = remember(allSets, sessionExercises, sessions) {
        exerciseRecords(allSets, sessionExercises, sessions)
    }
    val ejerciciosPorSesion = remember(sessionExercises) { sessionExercises.groupBy { it.sessionId } }
    val setsPorSesion = remember(allSets) { allSets.groupBy { it.sessionId } }

    var semanaSeleccionada by remember(semanas.size) { mutableIntStateOf(semanas.lastIndex.coerceAtLeast(0)) }
    var detalleSesion by remember { mutableStateOf<SessionEntity?>(null) }
    var detalleRecord by remember { mutableStateOf<ExerciseRecord?>(null) }
    var mostrarTodosRecords by remember { mutableStateOf(false) }
    val recordsVisibles = if (mostrarTodosRecords) records else records.take(RECORDS_VISIBLES_POR_DEFECTO)

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(TrenoBg),
        contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 16.dp, bottom = 110.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item {
            Column {
                Text(
                    "PROGRESO",
                    color = BrandGreen,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.SemiBold,
                    letterSpacing = 1.6.sp,
                )
                Spacer(Modifier.height(2.dp))
                Text("Tu evolución", color = TrenoText, fontSize = 28.sp, fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(4.dp))
                Text(
                    "Volumen semanal, récords por ejercicio e historial completo.",
                    color = TrenoMuted,
                    fontSize = 12.sp,
                    lineHeight = 17.sp,
                )
            }
        }

        item {
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                ProgressStatCard(
                    label = "Sesiones",
                    value = terminadas.size.toString(),
                    suffix = "",
                    icon = Icons.Rounded.FitnessCenter,
                    iconTint = BrandGreen,
                    modifier = Modifier.weight(1f),
                )
                ProgressStatCard(
                    label = "Volumen",
                    value = volumenPartes.first,
                    suffix = volumenPartes.second,
                    icon = Icons.Rounded.TrendingUp,
                    iconTint = CardioEnd,
                    modifier = Modifier.weight(1f),
                )
                ProgressStatCard(
                    label = "Racha",
                    value = rachaSemanas.toString(),
                    suffix = " sem",
                    icon = Icons.Rounded.LocalFireDepartment,
                    iconTint = Amber,
                    modifier = Modifier.weight(1f),
                )
            }
        }

        item {
            WeeklyVolumeCard(
                semanas = semanas,
                seleccionada = semanaSeleccionada.coerceIn(0, semanas.lastIndex.coerceAtLeast(0)),
                weightUnit = weightUnit,
                hoyEpochDay = hoyEpochDay,
                esLocale = esLocale,
                onSelect = { semanaSeleccionada = it },
            )
        }

        item {
            SectionHeader(
                icon = Icons.Rounded.TrendingUp,
                title = "RÉCORDS POR EJERCICIO",
                trailing = if (records.isEmpty()) "" else "${records.size} ejercicios",
            )
        }

        if (records.isEmpty()) {
            item {
                EmptyProgressCard(
                    title = "Aún no hay récords",
                    message = "Termina una sesión con series registradas y aquí verás tu mejor serie, tu 1RM estimado y tu evolución.",
                )
            }
        } else {
            items(recordsVisibles, key = { "record-${it.nombre}" }) { record ->
                ExerciseRecordCard(
                    record = record,
                    weightUnit = weightUnit,
                    hoyEpochDay = hoyEpochDay,
                    esLocale = esLocale,
                    onClick = { detalleRecord = record },
                )
            }
            if (records.size > RECORDS_VISIBLES_POR_DEFECTO) {
                item {
                    val restantes = records.size - RECORDS_VISIBLES_POR_DEFECTO
                    RecordsToggleButton(
                        expanded = mostrarTodosRecords,
                        label = if (mostrarTodosRecords) {
                            "Ver menos"
                        } else if (restantes == 1) {
                            "Ver 1 récord más"
                        } else {
                            "Ver los demás récords ($restantes)"
                        },
                        onClick = { mostrarTodosRecords = !mostrarTodosRecords },
                    )
                }
            }
        }

        item {
            SectionHeader(
                icon = Icons.Rounded.History,
                title = "HISTORIAL DE SESIONES",
                trailing = if (terminadas.isEmpty()) "" else "${terminadas.size} sesiones",
            )
        }

        if (terminadas.isEmpty()) {
            item {
                EmptyProgressCard(
                    title = "Sin sesiones terminadas",
                    message = "Cuando termines tu primer entrenamiento aparecerá aquí con su ficha completa.",
                )
            }
        } else {
            items(terminadas, key = { "session-${it.id}" }) { session ->
                ProgressSessionCard(
                    session = session,
                    sets = setsPorSesion[session.id].orEmpty(),
                    weightUnit = weightUnit,
                    hoyEpochDay = hoyEpochDay,
                    esLocale = esLocale,
                    onClick = { detalleSesion = session },
                )
            }
        }
    }

    detalleSesion?.let { session ->
        SessionDetailDialog(
            session = session,
            sessionExercises = ejerciciosPorSesion[session.id].orEmpty(),
            sets = setsPorSesion[session.id].orEmpty(),
            unit = weightUnit,
            onDismiss = { detalleSesion = null },
        )
    }

    detalleRecord?.let { record ->
        val setsDelEjercicio = remember(record.nombre, allSets, idsTerminadas) {
            allSets.filter { it.nombreEjercicio == record.nombre && it.sessionId in idsTerminadas }
        }
        ExerciseHistoryDialog(
            record = record,
            sets = setsDelEjercicio,
            sessions = terminadas,
            weightUnit = weightUnit,
            hoyEpochDay = hoyEpochDay,
            esLocale = esLocale,
            onDismiss = { detalleRecord = null },
        )
    }
}

@Composable
private fun SectionHeader(icon: ImageVector, title: String, trailing: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(icon, contentDescription = null, tint = TrenoMuted, modifier = Modifier.size(14.dp))
        Spacer(Modifier.width(6.dp))
        Text(
            title,
            color = TrenoMuted,
            fontSize = 10.sp,
            fontWeight = FontWeight.SemiBold,
            letterSpacing = 1.4.sp,
            modifier = Modifier.weight(1f),
        )
        if (trailing.isNotBlank()) {
            Text(trailing, color = TrenoMuted, fontSize = 10.sp)
        }
    }
}

@Composable
private fun RecordsToggleButton(expanded: Boolean, label: String, onClick: () -> Unit) {
    val shape = RoundedCornerShape(14.dp)
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(shape)
            .background(TrenoSurface)
            .border(1.dp, TrenoBorder, shape)
            .clickable(onClick = onClick)
            .padding(vertical = 13.dp),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(label, color = TrenoText, fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
        Spacer(Modifier.width(6.dp))
        Icon(
            imageVector = if (expanded) Icons.Rounded.KeyboardArrowUp else Icons.Rounded.KeyboardArrowDown,
            contentDescription = null,
            tint = BrandGreen,
            modifier = Modifier.size(18.dp),
        )
    }
}

@Composable
private fun EmptyProgressCard(title: String, message: String) {
    val shape = RoundedCornerShape(16.dp)
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(shape)
            .background(TrenoSurface)
            .border(1.dp, TrenoBorder, shape)
            .padding(16.dp),
    ) {
        Text(title, color = TrenoText, fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
        Spacer(Modifier.height(4.dp))
        Text(message, color = TrenoMuted, fontSize = 12.sp, lineHeight = 17.sp)
    }
}

@Composable
private fun ProgressStatCard(
    label: String,
    value: String,
    suffix: String,
    icon: ImageVector,
    iconTint: Color,
    modifier: Modifier = Modifier,
) {
    val shape = RoundedCornerShape(16.dp)
    Surface(
        color = TrenoSurface,
        shape = shape,
        modifier = modifier.border(1.dp, TrenoBorder, shape),
    ) {
        Column(Modifier.padding(12.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(icon, contentDescription = null, tint = iconTint, modifier = Modifier.size(13.dp))
                Spacer(Modifier.width(5.dp))
                Text(
                    label.uppercase(esLocaleEs()),
                    color = TrenoMuted,
                    fontSize = 9.sp,
                    fontWeight = FontWeight.SemiBold,
                    letterSpacing = 0.8.sp,
                    maxLines = 1,
                )
            }
            Spacer(Modifier.height(8.dp))
            Row(verticalAlignment = Alignment.Bottom) {
                Text(
                    value,
                    color = TrenoText,
                    fontSize = 22.sp,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                )
                if (suffix.isNotBlank()) {
                    Text(
                        suffix,
                        color = TrenoMuted,
                        fontSize = 11.sp,
                        modifier = Modifier.padding(bottom = 3.dp),
                        maxLines = 1,
                    )
                }
            }
        }
    }
}

private fun esLocaleEs(): Locale = Locale.forLanguageTag("es-ES")

@Composable
private fun WeeklyVolumeCard(
    semanas: List<WeekVolume>,
    seleccionada: Int,
    weightUnit: WeightUnit,
    hoyEpochDay: Long,
    esLocale: Locale,
    onSelect: (Int) -> Unit,
) {
    val shape = RoundedCornerShape(18.dp)
    val actual = semanas.getOrNull(seleccionada)
    val maxVolumen = remember(semanas) { semanas.maxOfOrNull { it.volumeKg } ?: 0.0 }
    val esSemanaActual = actual != null && actual.mondayEpochDay == weekMonday(hoyEpochDay)

    Surface(
        color = TrenoSurface,
        shape = shape,
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, TrenoBorder, shape),
    ) {
        Column(Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    "VOLUMEN SEMANAL",
                    color = TrenoMuted,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.SemiBold,
                    letterSpacing = 1.4.sp,
                    modifier = Modifier.weight(1f),
                )
                Text("Últimas ${semanas.size} semanas", color = TrenoMuted, fontSize = 10.sp)
            }
            Spacer(Modifier.height(10.dp))
            if (actual != null) {
                Row(verticalAlignment = Alignment.Bottom) {
                    Text(
                        text = if (esSemanaActual) "Esta semana" else weekStartLabel(actual.mondayEpochDay, esLocale),
                        color = TrenoMuted,
                        fontSize = 12.sp,
                        modifier = Modifier.padding(bottom = 4.dp),
                    )
                }
                Spacer(Modifier.height(2.dp))
                Row(verticalAlignment = Alignment.Bottom) {
                    Text(
                        text = formatVolume(actual.volumeKg, weightUnit),
                        color = TrenoText,
                        fontSize = 26.sp,
                        fontWeight = FontWeight.Bold,
                    )
                    Spacer(Modifier.width(4.dp))
                    Text(
                        text = weightUnit.label,
                        color = TrenoMuted,
                        fontSize = 12.sp,
                        modifier = Modifier.padding(bottom = 4.dp),
                    )
                    Spacer(Modifier.weight(1f))
                    Text(
                        text = when (actual.sessionsCount) {
                            0 -> "Sin sesiones"
                            1 -> "1 sesión"
                            else -> "${actual.sessionsCount} sesiones"
                        },
                        color = TrenoMuted,
                        fontSize = 11.sp,
                        modifier = Modifier.padding(bottom = 4.dp),
                    )
                }
            }
            Spacer(Modifier.height(14.dp))
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(118.dp),
                horizontalArrangement = Arrangement.spacedBy(5.dp),
                verticalAlignment = Alignment.Bottom,
            ) {
                semanas.forEachIndexed { index, semana ->
                    val selected = index == seleccionada
                    val fraccion = if (maxVolumen <= 0.0) 0f else (semana.volumeKg / maxVolumen).toFloat().coerceIn(0f, 1f)
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight()
                            .clip(RoundedCornerShape(8.dp))
                            .clickable { onSelect(index) }
                            .padding(vertical = 2.dp),
                        verticalArrangement = Arrangement.Bottom,
                        horizontalAlignment = Alignment.CenterHorizontally,
                    ) {
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxWidth(),
                            contentAlignment = Alignment.BottomCenter,
                        ) {
                            if (semana.volumeKg > 0.0) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .fillMaxHeight(fraccion.coerceAtLeast(0.06f))
                                        .clip(RoundedCornerShape(topStart = 6.dp, topEnd = 6.dp))
                                        .background(if (selected) BrandGreen else BrandGreen.copy(alpha = 0.32f)),
                                )
                            } else {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(4.dp)
                                        .clip(RoundedCornerShape(999.dp))
                                        .background(TrenoSurface3),
                                )
                            }
                        }
                        Spacer(Modifier.height(6.dp))
                        Text(
                            text = weekTickLabel(semana.mondayEpochDay),
                            color = if (selected) TrenoText else TrenoMuted,
                            fontSize = 9.sp,
                            fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal,
                            maxLines = 1,
                        )
                    }
                }
            }
            Spacer(Modifier.height(4.dp))
            Text(
                text = "Toca una barra para ver su detalle. La sesión en curso no suma hasta finalizar.",
                color = TrenoMuted,
                fontSize = 10.sp,
                lineHeight = 14.sp,
            )
        }
    }
}

/** "Semana del 14 dic" a partir del lunes (epochDay). */
private fun weekStartLabel(mondayEpochDay: Long, locale: Locale): String {
    val corto = formatShortDate(LocalDate.ofEpochDay(mondayEpochDay), locale)
    val diaMes = corto.substringAfter(' ')
    return "Semana del $diaMes"
}

/** "14/12" para el eje de la gráfica. */
private fun weekTickLabel(mondayEpochDay: Long): String {
    val fecha = LocalDate.ofEpochDay(mondayEpochDay)
    return "${fecha.dayOfMonth}/${fecha.monthValue}"
}

@Composable
private fun ExerciseRecordCard(
    record: ExerciseRecord,
    weightUnit: WeightUnit,
    hoyEpochDay: Long,
    esLocale: Locale,
    onClick: () -> Unit,
) {
    val shape = RoundedCornerShape(16.dp)
    Surface(
        color = TrenoSurface,
        shape = shape,
        modifier = Modifier
            .fillMaxWidth()
            .clip(shape)
            .border(1.dp, TrenoBorder, shape)
            .clickable(onClick = onClick),
    ) {
        Column(Modifier.padding(12.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                ExerciseThumbByName(
                    nombre = record.nombre,
                    tipo = record.tipo,
                    size = 46.dp,
                    corner = 11.dp,
                )
                Spacer(Modifier.width(10.dp))
                Column(Modifier.weight(1f)) {
                    Text(
                        record.nombre,
                        color = TrenoText,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.SemiBold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Spacer(Modifier.height(2.dp))
                    val sesiones = if (record.sessionsCount == 1) "1 sesión" else "${record.sessionsCount} sesiones"
                    Text(
                        "${record.tipo.label} · ${record.equipo} · $sesiones",
                        color = TrenoMuted,
                        fontSize = 11.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
                Icon(
                    Icons.Rounded.ChevronRight,
                    contentDescription = "Ver historial del ejercicio",
                    tint = TrenoMuted,
                    modifier = Modifier.size(18.dp),
                )
            }
            Spacer(Modifier.height(10.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                val prLabel: String
                val prValue: String
                when {
                    record.timeBased && record.bestMinutes != null -> {
                        prLabel = "MEJOR DURACIÓN"
                        prValue = "${record.bestMinutes} min"
                    }
                    record.bestWeightSet?.pesoKg != null -> {
                        prLabel = "MEJOR SERIE"
                        prValue = "${formatWeight(record.bestWeightSet.pesoKg, weightUnit)} ${weightUnit.label} × ${record.bestWeightSet.reps ?: 0}"
                    }
                    record.bestRepsSet != null -> {
                        prLabel = "MEJOR SERIE"
                        prValue = "${record.bestRepsSet.reps ?: 0} reps"
                    }
                    else -> {
                        prLabel = "MEJOR SERIE"
                        prValue = "—"
                    }
                }
                RecordStat(
                    label = prLabel,
                    value = prValue,
                    accent = BrandGreen,
                    modifier = Modifier.weight(1f),
                )
                if (record.bestE1RmKg != null) {
                    val reps = record.bestE1RmSet?.reps
                    RecordStat(
                        label = if (reps != null) "1RM EST. · $reps REPS" else "1RM EST.",
                        value = "${formatWeight(record.bestE1RmKg, weightUnit)} ${weightUnit.label}",
                        accent = CardioEnd,
                        modifier = Modifier.weight(1f),
                    )
                } else {
                    RecordStat(
                        label = "ÚLTIMA VEZ",
                        value = recentDateLabel(record.lastMillis, hoyEpochDay, esLocale)
                            .substringBefore(" · "),
                        accent = FocusEnd,
                        modifier = Modifier.weight(1f),
                    )
                }
            }
            Spacer(Modifier.height(6.dp))
            Text(
                text = "${record.totalSets} ${if (record.totalSets == 1) "serie" else "series"} · última vez ${recentDateLabel(record.lastMillis, hoyEpochDay, esLocale)}",
                color = TrenoMuted,
                fontSize = 10.sp,
            )
        }
    }
}

@Composable
private fun RecordStat(label: String, value: String, accent: Color, modifier: Modifier = Modifier) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(10.dp))
            .background(accent.copy(alpha = 0.08f))
            .border(1.dp, accent.copy(alpha = 0.18f), RoundedCornerShape(10.dp))
            .padding(horizontal = 9.dp, vertical = 7.dp),
    ) {
        Text(
            label,
            color = accent,
            fontSize = 8.sp,
            fontWeight = FontWeight.SemiBold,
            letterSpacing = 0.7.sp,
            maxLines = 1,
        )
        Spacer(Modifier.height(2.dp))
        Text(
            value,
            color = TrenoText,
            fontSize = 13.sp,
            fontWeight = FontWeight.SemiBold,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

@Composable
private fun ProgressSessionCard(
    session: SessionEntity,
    sets: List<SetEntryEntity>,
    weightUnit: WeightUnit,
    hoyEpochDay: Long,
    esLocale: Locale,
    onClick: () -> Unit,
) {
    val fin = session.finMillis ?: return
    val tipos = session.tipos.ifEmpty { listOf(session.tipo) }
    val shape = RoundedCornerShape(16.dp)
    val volumen = remember(sets) { sessionVolumeKg(sets) }
    val fecha = remember(session.inicioMillis, hoyEpochDay, esLocale) {
        recentDateLabel(session.inicioMillis, hoyEpochDay, esLocale)
    }
    Surface(
        color = TrenoSurface,
        shape = shape,
        modifier = Modifier
            .fillMaxWidth()
            .clip(shape)
            .border(1.dp, TrenoBorder, shape)
            .clickable(onClick = onClick),
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(
                modifier = Modifier
                    .width(4.dp)
                    .height(42.dp)
                    .clip(RoundedCornerShape(2.dp))
                    .background(workoutColor(tipos.first())),
            )
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        fecha,
                        color = TrenoText,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier.weight(1f),
                    )
                    Text(
                        formatElapsed(session.inicioMillis, fin),
                        color = TrenoMuted,
                        fontSize = 12.sp,
                    )
                }
                Spacer(Modifier.height(2.dp))
                Text(
                    "${formatTime(session.inicioMillis)} · ${tipos.displayLabel()}",
                    color = TrenoMuted,
                    fontSize = 12.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Spacer(Modifier.height(2.dp))
                val series = if (sets.size == 1) "1 serie" else "${sets.size} series"
                val volumenTexto = if (volumen > 0.0) {
                    " · ${formatVolume(volumen, weightUnit)} ${weightUnit.label}"
                } else {
                    ""
                }
                Text("$series$volumenTexto", color = TrenoMuted, fontSize = 11.sp)
            }
            Spacer(Modifier.width(6.dp))
            Icon(
                Icons.Rounded.ChevronRight,
                contentDescription = "Ver sesión",
                tint = TrenoMuted,
                modifier = Modifier.size(18.dp),
            )
        }
    }
}

@Composable
private fun ExerciseHistoryDialog(
    record: ExerciseRecord,
    sets: List<SetEntryEntity>,
    sessions: List<SessionEntity>,
    weightUnit: WeightUnit,
    hoyEpochDay: Long,
    esLocale: Locale,
    onDismiss: () -> Unit,
) {
    // Sesiones donde se hizo este ejercicio, de la más reciente a la más antigua.
    val sesionesPorId = remember(sessions) { sessions.associateBy { it.id } }
    val bloques = remember(sets, sessions) {
        sets.groupBy { it.sessionId }
            .mapNotNull { (sessionId, lista) ->
                val session = sesionesPorId[sessionId] ?: return@mapNotNull null
                session to lista.sortedWith(compareBy({ it.orden }, { it.numeroSerie }))
            }
            .sortedByDescending { it.first.inicioMillis }
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = TrenoSurface,
        title = {
            Row(verticalAlignment = Alignment.CenterVertically) {
                ExerciseThumbByName(
                    nombre = record.nombre,
                    tipo = record.tipo,
                    size = 44.dp,
                    corner = 11.dp,
                )
                Spacer(Modifier.width(10.dp))
                Column {
                    Text(
                        record.nombre,
                        color = TrenoText,
                        fontWeight = FontWeight.Bold,
                        fontSize = 17.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Text(
                        "${record.tipo.label} · ${record.equipo}",
                        color = TrenoMuted,
                        fontSize = 12.sp,
                    )
                }
            }
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = 460.dp)
                    .verticalScroll(rememberScrollState()),
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    RecordStat(
                        label = "RÉCORD",
                        value = when {
                            record.timeBased && record.bestMinutes != null -> "${record.bestMinutes} min"
                            record.bestWeightSet?.pesoKg != null ->
                                "${formatWeight(record.bestWeightSet.pesoKg, weightUnit)} ${weightUnit.label} × ${record.bestWeightSet.reps ?: 0}"
                            record.bestRepsSet != null -> "${record.bestRepsSet.reps ?: 0} reps"
                            else -> "—"
                        },
                        accent = BrandGreen,
                        modifier = Modifier.weight(1f),
                    )
                    if (record.bestE1RmKg != null) {
                        RecordStat(
                            label = "1RM EST.",
                            value = "${formatWeight(record.bestE1RmKg, weightUnit)} ${weightUnit.label}",
                            accent = CardioEnd,
                            modifier = Modifier.weight(1f),
                        )
                    } else {
                        RecordStat(
                            label = "SESIONES",
                            value = record.sessionsCount.toString(),
                            accent = FocusEnd,
                            modifier = Modifier.weight(1f),
                        )
                    }
                }
                Spacer(Modifier.height(12.dp))
                if (bloques.isEmpty()) {
                    Text("Sin registros todavía.", color = TrenoMuted, fontSize = 12.sp)
                } else {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        bloques.forEach { (session, listaSets) ->
                            val shape = RoundedCornerShape(12.dp)
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(shape)
                                    .background(TrenoSurface2)
                                    .border(1.dp, TrenoBorder, shape)
                                    .padding(10.dp),
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text(
                                        recentDateLabel(session.inicioMillis, hoyEpochDay, esLocale),
                                        color = TrenoText,
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        modifier = Modifier.weight(1f),
                                    )
                                    Text(
                                        "${formatTime(session.inicioMillis)} · ${formatElapsed(session.inicioMillis, session.finMillis ?: session.inicioMillis)}",
                                        color = TrenoMuted,
                                        fontSize = 11.sp,
                                    )
                                }
                                Spacer(Modifier.height(6.dp))
                                listaSets.forEach { set ->
                                    val accent = if (set.calentamiento) Amber else BrandGreen
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(vertical = 2.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .size(6.dp)
                                                .clip(RoundedCornerShape(999.dp))
                                                .background(accent),
                                        )
                                        Spacer(Modifier.width(8.dp))
                                        Text(
                                            text = if (record.timeBased) {
                                                "${set.reps ?: 0} min"
                                            } else {
                                                val peso = set.pesoKg?.let { "${formatWeight(it, weightUnit)} ${weightUnit.label}" }
                                                    ?: "Peso corporal"
                                                "$peso × ${set.reps ?: 0} reps"
                                            },
                                            color = TrenoText,
                                            fontSize = 12.sp,
                                            modifier = Modifier.weight(1f),
                                        )
                                        if (set.calentamiento) {
                                            Text(
                                                "CALENT.",
                                                color = Amber,
                                                fontSize = 8.sp,
                                                fontWeight = FontWeight.SemiBold,
                                                letterSpacing = 0.5.sp,
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text("Cerrar", color = BrandGreen, fontWeight = FontWeight.SemiBold)
            }
        },
    )
}
