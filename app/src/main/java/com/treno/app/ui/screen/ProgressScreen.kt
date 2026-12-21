package com.treno.app.ui.screen

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.FitnessCenter
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.KeyboardArrowUp
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material.icons.rounded.TrendingUp
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.treno.app.data.entity.BodyEntryEntity
import com.treno.app.data.entity.ProfileEntity
import com.treno.app.data.entity.SessionEntity
import com.treno.app.data.entity.SessionExerciseEntity
import com.treno.app.data.entity.SetEntryEntity
import com.treno.app.data.model.SensacionEntrenamiento
import com.treno.app.data.model.WeightUnit
import com.treno.app.data.model.WorkoutType
import com.treno.app.data.model.displayLabel
import com.treno.app.data.plan.weekMonday
import com.treno.app.data.progress.BodyMetric
import com.treno.app.data.progress.BodyPoint
import com.treno.app.data.progress.ExerciseRecord
import com.treno.app.data.progress.MuscleGroupVolume
import com.treno.app.data.progress.PESO_REFERENCIA_KG
import com.treno.app.data.progress.RestOvertimeStats
import com.treno.app.data.progress.SessionEffort
import com.treno.app.data.progress.WeekActivity
import com.treno.app.data.progress.WeeklyRecommendation
import com.treno.app.data.progress.WeeklySummary
import com.treno.app.data.progress.availableBodyMetrics
import com.treno.app.data.progress.averageSessionMinutes
import com.treno.app.data.progress.bmi
import com.treno.app.data.progress.bodyChange
import com.treno.app.data.progress.bodyMetricSeries
import com.treno.app.data.progress.bodyMetricValue
import com.treno.app.data.progress.bmiCategory
import com.treno.app.data.progress.bmrMifflin
import com.treno.app.data.progress.estimatedMaintenanceKcal
import com.treno.app.data.progress.epochDayOfMillis
import com.treno.app.data.progress.exerciseRecords
import com.treno.app.data.progress.formatInteger
import com.treno.app.data.progress.parseDecimalInput
import com.treno.app.data.progress.formatOneDecimal
import com.treno.app.data.progress.formatShortDate
import com.treno.app.data.progress.formatTime
import com.treno.app.data.progress.latestRatedSession
import com.treno.app.data.progress.recentDateLabel
import com.treno.app.data.progress.recomendacionPorSensacion
import com.treno.app.data.progress.restOvertimeStats
import com.treno.app.data.progress.sessionEffortSeries
import com.treno.app.data.progress.volumeByWorkoutType
import com.treno.app.data.progress.weekVolumeKg
import com.treno.app.data.progress.weeklyActivitySeries
import com.treno.app.data.progress.weeklyRecommendations
import com.treno.app.data.progress.weeklySummaryFor
import com.treno.app.data.session.SetInput
import com.treno.app.data.session.formatElapsed
import com.treno.app.data.session.formatVolume
import com.treno.app.data.session.formatWeight
import com.treno.app.data.session.parseWeightInput
import com.treno.app.data.session.sessionVolumeKg
import com.treno.app.data.session.weightInputValue
import com.treno.app.data.session.formatDuracion
import com.treno.app.data.session.resumenTimeBased
import com.treno.app.ui.components.EditSetDialog
import com.treno.app.ui.components.ExerciseThumbByName
import com.treno.app.ui.components.SessionDetailDialog
import com.treno.app.ui.components.SubtabsRow
import com.treno.app.ui.navigation.ProgresoSeccion
import com.treno.app.ui.theme.Amber
import com.treno.app.ui.theme.BrandGreen
import com.treno.app.ui.theme.CardioEnd
import com.treno.app.ui.theme.Danger
import com.treno.app.ui.theme.FocusEnd
import com.treno.app.ui.theme.Good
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
    profile: ProfileEntity? = null,
    bodyEntries: List<BodyEntryEntity> = emptyList(),
    onUpdateSet: (Long, SetInput) -> Unit = { _, _ -> },
    onDeleteSet: (Long) -> Unit = {},
    onDeleteSession: (Long) -> Unit = {},
    onUpdateBodyEntry: (Long, Double?, Double?, Double?, Double?, Double?, Double?, Double?, Double?) -> Unit =
        { _, _, _, _, _, _, _, _, _ -> },
    onDeleteBodyEntry: (Long) -> Unit = {},
    seccion: ProgresoSeccion = ProgresoSeccion.Resumen,
    onSeccionChange: (ProgresoSeccion) -> Unit = {},
    scrollToTopSignal: Int = 0,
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
    val tiempoMedioMin = remember(terminadas) { averageSessionMinutes(terminadas) }
    val pesoUsado = profile?.pesoKg ?: PESO_REFERENCIA_KG
    val usandoPesoReferencia = profile?.pesoKg == null
    val semanas = remember(sessions, pesoUsado, hoyEpochDay) {
        weeklyActivitySeries(sessions, pesoUsado, hoyEpochDay, weeks = SEMANAS_GRAFICA)
    }
    val records = remember(allSets, sessionExercises, sessions) {
        exerciseRecords(allSets, sessionExercises, sessions)
    }
    val ejerciciosPorSesion = remember(sessionExercises) { sessionExercises.groupBy { it.sessionId } }
    val setsPorSesion = remember(allSets) { allSets.groupBy { it.sessionId } }

    var semanaSeleccionada by remember(semanas.size) { mutableIntStateOf(semanas.lastIndex.coerceAtLeast(0)) }
    var detalleSesion by remember { mutableStateOf<SessionEntity?>(null) }
    var detalleRecord by remember { mutableStateOf<ExerciseRecord?>(null) }
    var editarSerie by remember { mutableStateOf<SetEntryEntity?>(null) }
    var editarSerieTimeBased by remember { mutableStateOf(false) }
    var editarSerieEsCardio by remember { mutableStateOf(false) }
    var mostrarTodosRecords by remember { mutableStateOf(false) }
    val recordsVisibles = if (mostrarTodosRecords) records else records.take(RECORDS_VISIBLES_POR_DEFECTO)
    val semanaSeleccionadaActual = semanas.getOrNull(
        semanaSeleccionada.coerceIn(0, semanas.lastIndex.coerceAtLeast(0))
    )
    val resumenSemanal = remember(semanas, allSets, sessions, profile?.weeklyGoal, hoyEpochDay) {
        val actual = semanas.lastOrNull()
        if (actual == null) {
            null
        } else {
            val volumen = weekVolumeKg(allSets, sessions, actual.mondayEpochDay)
            weeklySummaryFor(actual, volumen, profile?.weeklyGoal ?: 4)
        }
    }
    val metricasDisponibles = remember(bodyEntries) { availableBodyMetrics(bodyEntries) }
    var metricaElegida by remember { mutableStateOf<BodyMetric?>(null) }
    val metricaCorporal = metricaElegida?.takeIf { it in metricasDisponibles } ?: metricasDisponibles.firstOrNull()
    var mostrarTodasMediciones by remember { mutableStateOf(false) }
    var editarMedicion by remember { mutableStateOf<BodyEntryEntity?>(null) }
    val medicionesOrdenadas = remember(bodyEntries) { bodyEntries.sortedByDescending { it.fecha } }
    val medicionesVisibles = if (mostrarTodasMediciones) medicionesOrdenadas else medicionesOrdenadas.take(6)
    val volumenPorTipo = remember(allSets, sessionExercises, sessions) {
        volumeByWorkoutType(allSets, sessionExercises, sessions)
    }
    val esfuerzoSesiones = remember(allSets, sessions, hoyEpochDay) {
        sessionEffortSeries(allSets, sessions, limit = 10)
    }
    val descansoStats = remember(allSets, sessions, semanas) {
        restOvertimeStats(
            sets = allSets,
            sessions = sessions,
            mondayEpochDay = semanas.lastOrNull()?.mondayEpochDay ?: hoyEpochDay,
        )
    }
    val sesionValorada = remember(terminadas) { latestRatedSession(terminadas) }

    val listState = rememberLazyListState()
    val sesionesCardio = remember(terminadas) {
        terminadas.filter { sesion ->
            (sesion.tipos.ifEmpty { listOf(sesion.tipo) }).contains(WorkoutType.CARDIO)
        }
    }
    LaunchedEffect(scrollToTopSignal) {
        if (scrollToTopSignal > 0) listState.animateScrollToItem(0)
    }
    LaunchedEffect(seccion) {
        listState.scrollToItem(0)
    }

    LazyColumn(
        state = listState,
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
                    "Actividad semanal, calorías estimadas, récords e historial completo.",
                    color = TrenoMuted,
                    fontSize = 12.sp,
                    lineHeight = 17.sp,
                )
            }
        }

        item {
            SubtabsRow(
                labels = ProgresoSeccion.entries.map { it.label },
                selectedIndex = seccion.ordinal,
                onSelect = { index ->
                    val nueva = ProgresoSeccion.entries.getOrNull(index) ?: return@SubtabsRow
                    onSeccionChange(nueva)
                },
                modifier = Modifier.fillMaxWidth(),
            )
        }

        when (seccion) {
            ProgresoSeccion.Resumen -> {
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
                            label = "Min/sesión",
                            value = tiempoMedioMin?.toString() ?: "—",
                            suffix = if (tiempoMedioMin != null) " min" else "",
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

                resumenSemanal?.let { resumen ->
                    item {
                        WeeklySummaryCard(resumen = resumen, rachaSemanas = rachaSemanas)
                    }
                }

                sesionValorada?.let { sesion ->
                    item {
                        SensacionCard(sesion = sesion)
                    }
                }
            }

            ProgresoSeccion.Fuerza -> {
                item {
                    SectionHeader(
                        icon = Icons.Rounded.FitnessCenter,
                        title = "VOLUMEN POR GRUPO MUSCULAR",
                        trailing = if (volumenPorTipo.isEmpty()) "" else "Todo el historial",
                    )
                }
                if (volumenPorTipo.isEmpty()) {
                    item {
                        EmptyProgressCard(
                            title = "Sin volumen por tipo todavía",
                            message = "Termina sesiones con series de trabajo y aquí verás cuánto volumen dedicas a cada grupo muscular.",
                        )
                    }
                } else {
                    item {
                        MuscleVolumeCard(
                            volumenes = volumenPorTipo,
                            weightUnit = weightUnit,
                        )
                    }
                }

                item {
                    SectionHeader(
                        icon = Icons.Rounded.TrendingUp,
                        title = "SERIES Y REPS POR SESIÓN",
                        trailing = if (esfuerzoSesiones.isEmpty()) "" else "Últimas ${esfuerzoSesiones.size}",
                    )
                }
                if (esfuerzoSesiones.isEmpty()) {
                    item {
                        EmptyProgressCard(
                            title = "Sin sesiones todavía",
                            message = "Cuando termines sesiones verás aquí tus series y repeticiones por sesión.",
                        )
                    }
                } else {
                    item {
                        SessionEffortCard(esfuerzos = esfuerzoSesiones)
                    }
                }

                item {
                    SectionHeader(
                        icon = Icons.Rounded.Timer,
                        title = "DESCANSO ENTRE SERIES",
                        trailing = "Esta semana",
                    )
                }
                item {
                    RestOvertimeCard(stats = descansoStats)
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
            }

            ProgresoSeccion.Cardio -> {
                item {
                    WeeklyActivityCard(
                        semanas = semanas,
                        seleccionada = semanaSeleccionada.coerceIn(0, semanas.lastIndex.coerceAtLeast(0)),
                        weightUnit = weightUnit,
                        pesoUsadoKg = pesoUsado,
                        usandoPesoReferencia = usandoPesoReferencia,
                        hoyEpochDay = hoyEpochDay,
                        esLocale = esLocale,
                        onSelect = { semanaSeleccionada = it },
                    )
                }

                item {
                    SectionHeader(
                        icon = Icons.Rounded.Timer,
                        title = "SESIONES DE CARDIO",
                        trailing = if (sesionesCardio.isEmpty()) "" else "${sesionesCardio.size} sesiones",
                    )
                }
                if (sesionesCardio.isEmpty()) {
                    item {
                        EmptyProgressCard(
                            title = "Sin sesiones de cardio todavía",
                            message = "Cuando termines un entrenamiento de cardio aparecerá aquí con su duración y calorías estimadas.",
                        )
                    }
                } else {
                    items(sesionesCardio, key = { "cardio-${it.id}" }) { session ->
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

            ProgresoSeccion.Cuerpo -> {
                item {
                    BodyProfileCard(
                        profile = profile,
                        weightUnit = weightUnit,
                        activeDaysThisWeek = semanas.lastOrNull()?.activeDays ?: 0,
                    )
                }

                item {
                    SectionHeader(
                        icon = Icons.Rounded.TrendingUp,
                        title = "EVOLUCIÓN CORPORAL",
                        trailing = if (bodyEntries.isEmpty()) "" else {
                            if (bodyEntries.size == 1) "1 medición" else "${bodyEntries.size} mediciones"
                        },
                    )
                }

                if (bodyEntries.isEmpty()) {
                    item {
                        EmptyProgressCard(
                            title = "Sin mediciones todavía",
                            message = "Rellena tus datos corporales en Perfil y pulsa «Guardar datos corporales»: cada guardado registra la medición de hoy y aquí verás tu gráfica de peso, grasa, músculo y medidas.",
                        )
                    }
                } else {
                    item {
                        BodyEvolutionCard(
                            entries = medicionesVisibles,
                            metricas = metricasDisponibles,
                            metrica = metricaCorporal,
                            weightUnit = weightUnit,
                            hoyEpochDay = hoyEpochDay,
                            esLocale = esLocale,
                            onSelectMetric = { metricaElegida = it },
                            onEditEntry = { editarMedicion = it },
                        )
                    }
                    if (medicionesOrdenadas.size > 6) {
                        item {
                            RecordsToggleButton(
                                expanded = mostrarTodasMediciones,
                                label = if (mostrarTodasMediciones) {
                                    "Ver menos"
                                } else {
                                    "Ver todas las mediciones (${medicionesOrdenadas.size})"
                                },
                                onClick = { mostrarTodasMediciones = !mostrarTodasMediciones },
                            )
                        }
                    }
                }
            }

            ProgresoSeccion.Historial -> {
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
        }
    }

    detalleSesion?.let { session ->
        SessionDetailDialog(
            session = session,
            sessionExercises = ejerciciosPorSesion[session.id].orEmpty(),
            sets = setsPorSesion[session.id].orEmpty(),
            unit = weightUnit,
            onDismiss = { detalleSesion = null },
            onEditSet = { set, timeBased, esCardio ->
                editarSerieTimeBased = timeBased
                editarSerieEsCardio = esCardio
                editarSerie = set
            },
            onDeleteSession = {
                onDeleteSession(session.id)
                detalleSesion = null
            },
        )
    }

    editarSerie?.let { set ->
        EditSetDialog(
            set = set,
            timeBased = editarSerieTimeBased,
            esCardio = editarSerieEsCardio,
            unit = weightUnit,
            onSave = { input ->
                onUpdateSet(set.id, input)
                editarSerie = null
            },
            onDelete = {
                onDeleteSet(set.id)
                editarSerie = null
            },
            onDismiss = { editarSerie = null },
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

    editarMedicion?.let { entry ->
        BodyEntryEditDialog(
            entry = entry,
            weightUnit = weightUnit,
            esLocale = esLocale,
            onSave = { pesoKg, grasaPct, musculoKg, cuello, cintura, cadera, pecho, brazo ->
                onUpdateBodyEntry(
                    entry.id, pesoKg, grasaPct, musculoKg,
                    cuello, cintura, cadera, pecho, brazo,
                )
                editarMedicion = null
            },
            onDelete = {
                onDeleteBodyEntry(entry.id)
                editarMedicion = null
            },
            onDismiss = { editarMedicion = null },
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
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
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
private fun WeeklyActivityCard(
    semanas: List<WeekActivity>,
    seleccionada: Int,
    weightUnit: WeightUnit,
    pesoUsadoKg: Double,
    usandoPesoReferencia: Boolean,
    hoyEpochDay: Long,
    esLocale: Locale,
    onSelect: (Int) -> Unit,
) {
    val shape = RoundedCornerShape(18.dp)
    val actual = semanas.getOrNull(seleccionada)
    val maxCalorias = remember(semanas) { semanas.maxOfOrNull { it.calories } ?: 0 }
    val esSemanaActual = actual != null && actual.mondayEpochDay == weekMonday(hoyEpochDay)
    val recomendaciones = remember(actual) { actual?.let { weeklyRecommendations(it) }.orEmpty() }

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
                    "ACTIVIDAD SEMANAL",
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
                Text(
                    text = if (esSemanaActual) "Esta semana" else weekStartLabel(actual.mondayEpochDay, esLocale),
                    color = TrenoMuted,
                    fontSize = 12.sp,
                )
                Spacer(Modifier.height(2.dp))
                Row(verticalAlignment = Alignment.Bottom) {
                    Text(
                        text = formatInteger(actual.calories),
                        color = TrenoText,
                        fontSize = 26.sp,
                        fontWeight = FontWeight.Bold,
                    )
                    Spacer(Modifier.width(4.dp))
                    Text(
                        text = "kcal activas",
                        color = TrenoMuted,
                        fontSize = 12.sp,
                        modifier = Modifier.padding(bottom = 4.dp),
                    )
                    Spacer(Modifier.weight(1f))
                    Text(
                        text = when (actual.sessionsCount) {
                            0 -> "Sin sesiones"
                            1 -> "${actual.totalMinutes} min · 1 sesión"
                            else -> "${actual.totalMinutes} min · ${actual.sessionsCount} sesiones"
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
                    .height(112.dp),
                horizontalArrangement = Arrangement.spacedBy(5.dp),
                verticalAlignment = Alignment.Bottom,
            ) {
                semanas.forEachIndexed { index, semana ->
                    val selected = index == seleccionada
                    val fraccion = if (maxCalorias <= 0) {
                        0f
                    } else {
                        (semana.calories.toFloat() / maxCalorias.toFloat()).coerceIn(0f, 1f)
                    }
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
                            if (semana.calories > 0) {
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

            Spacer(Modifier.height(14.dp))
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(1.dp)
                    .background(TrenoBorder),
            )
            Spacer(Modifier.height(12.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    "RECOMENDACIÓN SEMANAL",
                    color = TrenoMuted,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.SemiBold,
                    letterSpacing = 1.4.sp,
                    modifier = Modifier.weight(1f),
                )
                Text(
                    text = if (actual == null) "" else if (esSemanaActual) "Esta semana" else weekStartLabel(actual.mondayEpochDay, esLocale),
                    color = TrenoMuted,
                    fontSize = 10.sp,
                )
            }
            Spacer(Modifier.height(10.dp))
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                recomendaciones.forEach { recomendacion ->
                    RecommendationRow(recomendacion)
                }
            }
            Spacer(Modifier.height(10.dp))
            Text(
                text = if (usandoPesoReferencia) {
                    "Calorías activas estimadas con 70 kg de referencia: añade tu peso en Perfil para ajustarlas."
                } else {
                    "Calorías activas estimadas con tu peso (${formatWeight(pesoUsadoKg, weightUnit)} ${weightUnit.label}) según el tipo y la duración de cada sesión."
                },
                color = TrenoMuted,
                fontSize = 10.sp,
                lineHeight = 14.sp,
            )
            Spacer(Modifier.height(4.dp))
            Text(
                text = "Referencia OMS para adultos: 150 min de cardio y 2 días de fuerza por semana. El enfoque (movilidad/core) es orientativo: 20 min.",
                color = TrenoMuted,
                fontSize = 10.sp,
                lineHeight = 14.sp,
            )
        }
    }
}

@Composable
private fun RecommendationRow(recomendacion: WeeklyRecommendation) {
    val accent = when (recomendacion.key) {
        "strength" -> BrandGreen
        "cardio" -> CardioEnd
        else -> FocusEnd
    }
    Column {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                recomendacion.label,
                color = TrenoText,
                fontSize = 13.sp,
                fontWeight = FontWeight.SemiBold,
                modifier = Modifier.weight(1f),
            )
            Text(
                text = "${recomendacion.current}/${recomendacion.target} ${recomendacion.unit}",
                color = if (recomendacion.done) accent else TrenoMuted,
                fontSize = 12.sp,
                fontWeight = if (recomendacion.done) FontWeight.SemiBold else FontWeight.Normal,
            )
            if (recomendacion.done) {
                Spacer(Modifier.width(5.dp))
                Icon(
                    Icons.Rounded.CheckCircle,
                    contentDescription = "Objetivo cumplido",
                    tint = accent,
                    modifier = Modifier.size(15.dp),
                )
            }
        }
        Spacer(Modifier.height(5.dp))
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(5.dp)
                .clip(RoundedCornerShape(999.dp))
                .background(TrenoSurface3),
        ) {
            if (recomendacion.fraction > 0f) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth(recomendacion.fraction)
                        .fillMaxHeight()
                        .clip(RoundedCornerShape(999.dp))
                        .background(accent),
                )
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun BodyProfileCard(
    profile: ProfileEntity?,
    weightUnit: WeightUnit,
    activeDaysThisWeek: Int,
) {
    val shape = RoundedCornerShape(18.dp)
    val tieneDatos = profile != null && listOf(
        profile.pesoKg,
        profile.alturaCm,
        profile.edad,
        profile.sexo,
        profile.grasaCorporalPct,
        profile.masaMuscularKg,
    ).any { it != null }

    Surface(
        color = TrenoSurface,
        shape = shape,
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, TrenoBorder, shape),
    ) {
        Column(Modifier.padding(16.dp)) {
            Text(
                "TU PERFIL CORPORAL",
                color = TrenoMuted,
                fontSize = 10.sp,
                fontWeight = FontWeight.SemiBold,
                letterSpacing = 1.4.sp,
            )
            Spacer(Modifier.height(8.dp))
            if (!tieneDatos || profile == null) {
                Text(
                    "Completa tus datos en Perfil (peso, altura, edad y sexo) para personalizar las calorías, tu IMC y las recomendaciones semanales.",
                    color = TrenoMuted,
                    fontSize = 12.sp,
                    lineHeight = 17.sp,
                )
            } else {
                val imc = bmi(profile.pesoKg, profile.alturaCm)
                val bmr = bmrMifflin(profile.pesoKg, profile.alturaCm, profile.edad, profile.sexo)
                val mantenimiento = estimatedMaintenanceKcal(bmr, activeDaysThisWeek)
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    profile.pesoKg?.let {
                        ProfileChip("PESO", "${formatWeight(it, weightUnit)} ${weightUnit.label}")
                    }
                    profile.alturaCm?.let { ProfileChip("ALTURA", "$it cm") }
                    if (imc != null) {
                        ProfileChip("IMC", "${formatOneDecimal(imc)} · ${bmiCategory(imc)}")
                    }
                    profile.edad?.let { ProfileChip("EDAD", "$it años") }
                    profile.sexo?.let { ProfileChip("SEXO", it.label) }
                    profile.grasaCorporalPct?.let { ProfileChip("GRASA", "${formatOneDecimal(it)} %") }
                    profile.masaMuscularKg?.let {
                        ProfileChip("MÚSCULO", "${formatWeight(it, weightUnit)} ${weightUnit.label}")
                    }
                    if (mantenimiento != null) {
                        ProfileChip("GASTO DIARIO EST.", "~${formatInteger(mantenimiento)} kcal")
                    }
                }
                Spacer(Modifier.height(8.dp))
                Text(
                    "El gasto diario es una estimación de mantenimiento (Mifflin-St Jeor) según los días activos de esta semana. Puedes editar tus datos en Perfil.",
                    color = TrenoMuted,
                    fontSize = 10.sp,
                    lineHeight = 14.sp,
                )
            }
        }
    }
}

@Composable
private fun ProfileChip(label: String, value: String) {
    val shape = RoundedCornerShape(12.dp)
    Column(
        modifier = Modifier
            .clip(shape)
            .background(TrenoSurface2)
            .border(1.dp, TrenoBorder, shape)
            .padding(horizontal = 10.dp, vertical = 7.dp),
    ) {
        Text(
            label,
            color = TrenoMuted,
            fontSize = 8.sp,
            fontWeight = FontWeight.SemiBold,
            letterSpacing = 0.7.sp,
        )
        Spacer(Modifier.height(2.dp))
        Text(value, color = TrenoText, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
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
                    record.timeBased && (record.bestSeconds != null || record.bestMinutes != null) -> {
                        prLabel = "MEJOR DURACIÓN"
                        prValue = record.bestSeconds?.let { formatDuracion(it) }
                            ?: "${record.bestMinutes} min"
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
                            record.timeBased && (record.bestSeconds != null || record.bestMinutes != null) ->
                                record.bestSeconds?.let { formatDuracion(it) } ?: "${record.bestMinutes} min"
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
                                                set.resumenTimeBased()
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


@Composable
private fun WeeklySummaryCard(resumen: WeeklySummary, rachaSemanas: Int) {
    val shape = RoundedCornerShape(18.dp)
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
                    "RESUMEN SEMANAL",
                    color = TrenoMuted,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.SemiBold,
                    letterSpacing = 1.4.sp,
                    modifier = Modifier.weight(1f),
                )
                Text("Esta semana", color = TrenoMuted, fontSize = 10.sp)
            }
            Spacer(Modifier.height(8.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Row(verticalAlignment = Alignment.Bottom) {
                        Text(
                            "${resumen.sessionsCount}/${resumen.goal}",
                            color = TrenoText,
                            fontSize = 26.sp,
                            fontWeight = FontWeight.Bold,
                        )
                        Spacer(Modifier.width(4.dp))
                        Text(
                            if (resumen.sessionsCount == 1) "sesión" else "sesiones",
                            color = TrenoMuted,
                            fontSize = 12.sp,
                            modifier = Modifier.padding(bottom = 4.dp),
                        )
                    }
                }
                val pillShape = RoundedCornerShape(999.dp)
                val pillColor = if (resumen.achieved) BrandGreen else Amber
                Box(
                    modifier = Modifier
                        .clip(pillShape)
                        .background(pillColor.copy(alpha = 0.14f))
                        .border(1.dp, pillColor.copy(alpha = 0.4f), pillShape)
                        .padding(horizontal = 10.dp, vertical = 6.dp),
                ) {
                    Text(
                        text = if (resumen.achieved) {
                            "¡Objetivo cumplido!"
                        } else {
                            "Faltan ${resumen.remaining} sesiones"
                        },
                        color = pillColor,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.SemiBold,
                    )
                }
            }
            Spacer(Modifier.height(10.dp))
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(5.dp)
                    .clip(RoundedCornerShape(999.dp))
                    .background(TrenoSurface3),
            ) {
                if (resumen.sessionsCount > 0) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth((resumen.sessionsCount.toFloat() / resumen.goal).coerceIn(0f, 1f))
                            .fillMaxHeight()
                            .clip(RoundedCornerShape(999.dp))
                            .background(BrandGreen),
                    )
                }
            }
            Spacer(Modifier.height(12.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                SummaryStat("Minutos", resumen.totalMinutes.toString(), Modifier.weight(1f))
                SummaryStat("Kcal activas", formatInteger(resumen.calories), Modifier.weight(1f))
                SummaryStat("Fuerza", "${resumen.strengthDays} días", Modifier.weight(1f))
                SummaryStat("Racha", "$rachaSemanas sem", Modifier.weight(1f))
            }
            Spacer(Modifier.height(8.dp))
            Text(
                text = if (resumen.achieved) {
                    "Objetivo semanal cumplido · los descansos y eventos no rompen tu racha."
                } else {
                    "Cada sesión cuenta y los descansos no rompen la racha. Tú marcas el ritmo."
                },
                color = TrenoMuted,
                fontSize = 10.sp,
                lineHeight = 14.sp,
            )
        }
    }
}

@Composable
private fun SummaryStat(label: String, value: String, modifier: Modifier = Modifier) {
    Column(modifier) {
        Text(
            label.uppercase(esLocaleEs()),
            color = TrenoMuted,
            fontSize = 8.sp,
            fontWeight = FontWeight.SemiBold,
            letterSpacing = 0.6.sp,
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

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun BodyEvolutionCard(
    entries: List<BodyEntryEntity>,
    metricas: List<BodyMetric>,
    metrica: BodyMetric?,
    weightUnit: WeightUnit,
    hoyEpochDay: Long,
    esLocale: Locale,
    onSelectMetric: (BodyMetric) -> Unit,
    onEditEntry: (BodyEntryEntity) -> Unit,
) {
    val shape = RoundedCornerShape(18.dp)
    Surface(
        color = TrenoSurface,
        shape = shape,
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, TrenoBorder, shape),
    ) {
        Column(Modifier.padding(16.dp)) {
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                metricas.forEach { m ->
                    val selected = m == metrica
                    val chip = RoundedCornerShape(999.dp)
                    Box(
                        modifier = Modifier
                            .clip(chip)
                            .background(if (selected) BrandGreen.copy(alpha = 0.18f) else TrenoSurface2)
                            .border(1.dp, if (selected) BrandGreen else TrenoBorder, chip)
                            .clickable { onSelectMetric(m) }
                            .padding(horizontal = 10.dp, vertical = 6.dp),
                    ) {
                        Text(
                            m.label,
                            color = if (selected) TrenoText else TrenoMuted,
                            fontSize = 12.sp,
                            fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal,
                        )
                    }
                }
            }
            if (metrica == null) {
                Spacer(Modifier.height(10.dp))
                Text("Aún no hay valores para graficar.", color = TrenoMuted, fontSize = 12.sp)
            } else {
                val series = remember(entries, metrica, weightUnit) {
                    bodyMetricSeries(entries, metrica, weightUnit)
                }
                val cambio = remember(series) { bodyChange(series) }
                val unidadTexto = when (metrica) {
                    BodyMetric.PESO, BodyMetric.MUSCULO -> weightUnit.label
                    BodyMetric.GRASA -> "%"
                    else -> "cm"
                }
                Spacer(Modifier.height(12.dp))
                Row(verticalAlignment = Alignment.Bottom, modifier = Modifier.fillMaxWidth()) {
                    Column(Modifier.weight(1f)) {
                        Text(
                            metrica.label.uppercase(esLocaleEs()),
                            color = TrenoMuted,
                            fontSize = 9.sp,
                            fontWeight = FontWeight.SemiBold,
                            letterSpacing = 0.8.sp,
                        )
                        Row(verticalAlignment = Alignment.Bottom) {
                            Text(
                                text = if (series.isNotEmpty()) metricNumber(series.last().valor) else "—",
                                color = TrenoText,
                                fontSize = 24.sp,
                                fontWeight = FontWeight.Bold,
                            )
                            Spacer(Modifier.width(4.dp))
                            Text(
                                unidadTexto,
                                color = TrenoMuted,
                                fontSize = 12.sp,
                                modifier = Modifier.padding(bottom = 3.dp),
                            )
                        }
                    }
                    if (cambio != null && series.size >= 2) {
                        val signo = if (cambio > 0) "+" else ""
                        Column(horizontalAlignment = Alignment.End) {
                            Text(
                                "CAMBIO",
                                color = TrenoMuted,
                                fontSize = 8.sp,
                                fontWeight = FontWeight.SemiBold,
                                letterSpacing = 0.8.sp,
                            )
                            Text(
                                text = "$signo${formatOneDecimal(cambio)} $unidadTexto",
                                color = if (cambio > 0) Amber else if (cambio < 0) Good else TrenoMuted,
                                fontSize = 14.sp,
                                fontWeight = FontWeight.SemiBold,
                            )
                            Text(
                                text = "desde ${formatShortDate(LocalDate.ofEpochDay(series.first().fecha), esLocale)}",
                                color = TrenoMuted,
                                fontSize = 10.sp,
                            )
                        }
                    }
                }
                Spacer(Modifier.height(10.dp))
                BodyLineChart(
                    points = series,
                    lineColor = BrandGreen,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(140.dp),
                )
                Spacer(Modifier.height(4.dp))
                if (series.size >= 2) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Text(
                            formatShortDate(LocalDate.ofEpochDay(series.first().fecha), esLocale),
                            color = TrenoMuted,
                            fontSize = 9.sp,
                        )
                        Text(
                            formatShortDate(LocalDate.ofEpochDay(series.last().fecha), esLocale),
                            color = TrenoMuted,
                            fontSize = 9.sp,
                        )
                    }
                } else {
                    Text(
                        "Registra otra medición otro día para ver tu evolución en la gráfica.",
                        color = TrenoMuted,
                        fontSize = 10.sp,
                    )
                }
            }

            Spacer(Modifier.height(14.dp))
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(1.dp)
                    .background(TrenoBorder),
            )
            Spacer(Modifier.height(12.dp))
            Text(
                "MEDICIONES · TOCA PARA EDITAR O BORRAR",
                color = TrenoMuted,
                fontSize = 10.sp,
                fontWeight = FontWeight.SemiBold,
                letterSpacing = 1.2.sp,
            )
            Spacer(Modifier.height(8.dp))
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                entries.sortedByDescending { it.fecha }.forEach { entry ->
                    val rowShape = RoundedCornerShape(12.dp)
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(rowShape)
                            .background(TrenoSurface2)
                            .border(1.dp, TrenoBorder, rowShape)
                            .clickable { onEditEntry(entry) }
                            .padding(horizontal = 10.dp, vertical = 8.dp),
                    ) {
                        val fechaTexto = when (entry.fecha) {
                            hoyEpochDay -> "Hoy"
                            hoyEpochDay - 1 -> "Ayer"
                            else -> formatShortDate(LocalDate.ofEpochDay(entry.fecha), esLocale)
                        }
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                fechaTexto,
                                color = TrenoText,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.SemiBold,
                                modifier = Modifier.weight(1f),
                            )
                            Icon(
                                Icons.Rounded.Edit,
                                contentDescription = "Editar medición",
                                tint = TrenoMuted,
                                modifier = Modifier.size(14.dp),
                            )
                        }
                        Spacer(Modifier.height(2.dp))
                        Text(
                            bodyEntrySummary(entry, weightUnit),
                            color = TrenoMuted,
                            fontSize = 11.sp,
                            lineHeight = 15.sp,
                        )
                    }
                }
            }
        }
    }
}

private fun metricNumber(valor: Double): String = formatOneDecimal(valor).removeSuffix(",0")

private fun bodyEntrySummary(entry: BodyEntryEntity, weightUnit: WeightUnit): String {
    val partes = mutableListOf<String>()
    entry.pesoKg?.let { partes += "Peso ${formatWeight(it, weightUnit)} ${weightUnit.label}" }
    entry.grasaCorporalPct?.let { partes += "Grasa ${metricNumber(it)} %" }
    entry.masaMuscularKg?.let { partes += "Músculo ${formatWeight(it, weightUnit)} ${weightUnit.label}" }
    entry.cinturaCm?.let { partes += "Cintura ${metricNumber(it)} cm" }
    entry.pechoCm?.let { partes += "Pecho ${metricNumber(it)} cm" }
    entry.brazoCm?.let { partes += "Brazo ${metricNumber(it)} cm" }
    entry.caderaCm?.let { partes += "Cadera ${metricNumber(it)} cm" }
    entry.cuelloCm?.let { partes += "Cuello ${metricNumber(it)} cm" }
    return if (partes.isEmpty()) "Sin valores" else partes.joinToString(" · ")
}

@Composable
private fun BodyLineChart(
    points: List<BodyPoint>,
    lineColor: Color,
    modifier: Modifier = Modifier,
) {
    if (points.isEmpty()) return
    val minV = points.minOf { it.valor }
    val maxV = points.maxOf { it.valor }
    val rango = (maxV - minV).let { if (it < 0.0001) 1.0 else it }
    val margen = rango * 0.12
    val low = minV - margen
    val high = maxV + margen
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val left = 8.dp.toPx()
        val right = w - 8.dp.toPx()
        val top = 8.dp.toPx()
        val bottom = h - 8.dp.toPx()
        for (i in 0..2) {
            val y = top + (bottom - top) * i / 2f
            drawLine(
                color = TrenoBorder,
                start = Offset(left, y),
                end = Offset(right, y),
                strokeWidth = 1.dp.toPx(),
            )
        }
        fun punto(index: Int, valor: Double): Offset {
            val x = if (points.size == 1) {
                (left + right) / 2f
            } else {
                left + (right - left) * index / (points.size - 1).toFloat()
            }
            val fraccion = ((valor - low) / (high - low)).toFloat().coerceIn(0f, 1f)
            return Offset(x, bottom - (bottom - top) * fraccion)
        }
        val offsets = points.mapIndexed { index, p -> punto(index, p.valor) }
        if (offsets.size >= 2) {
            val path = Path().apply {
                moveTo(offsets.first().x, offsets.first().y)
                offsets.drop(1).forEach { lineTo(it.x, it.y) }
            }
            drawPath(
                path = path,
                color = lineColor,
                style = Stroke(
                    width = 2.5.dp.toPx(),
                    cap = StrokeCap.Round,
                    join = StrokeJoin.Round,
                ),
            )
        }
        offsets.forEach { o ->
            drawCircle(color = TrenoSurface, radius = 5.dp.toPx(), center = o)
            drawCircle(color = lineColor, radius = 3.5.dp.toPx(), center = o)
        }
    }
}

@Composable
private fun MuscleVolumeCard(volumenes: List<MuscleGroupVolume>, weightUnit: WeightUnit) {
    val shape = RoundedCornerShape(18.dp)
    val maxVolumen = remember(volumenes) { volumenes.maxOfOrNull { it.volumeKg } ?: 0.0 }
    Surface(
        color = TrenoSurface,
        shape = shape,
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, TrenoBorder, shape),
    ) {
        Column(Modifier.padding(16.dp)) {
            Text(
                "VOLUMEN POR TIPO DE ENTRENAMIENTO",
                color = TrenoMuted,
                fontSize = 10.sp,
                fontWeight = FontWeight.SemiBold,
                letterSpacing = 1.2.sp,
            )
            Spacer(Modifier.height(6.dp))
            Text(
                "Solo series de trabajo de sesiones terminadas (sin calentamientos).",
                color = TrenoMuted,
                fontSize = 10.sp,
                lineHeight = 14.sp,
            )
            Spacer(Modifier.height(12.dp))
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                volumenes.forEach { volumen ->
                    val color = workoutColor(volumen.tipo)
                    val fraccion = if (maxVolumen <= 0.0) {
                        0f
                    } else {
                        (volumen.volumeKg / maxVolumen).toFloat().coerceIn(0f, 1f)
                    }
                    Column {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .size(8.dp)
                                    .clip(CircleShape)
                                    .background(color),
                            )
                            Spacer(Modifier.width(6.dp))
                            Text(
                                volumen.tipo.label,
                                color = TrenoText,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.SemiBold,
                                modifier = Modifier.weight(1f),
                            )
                            Column(horizontalAlignment = Alignment.End) {
                                Text(
                                    "${formatVolume(volumen.volumeKg, weightUnit)} ${weightUnit.label}",
                                    color = TrenoText,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.SemiBold,
                                )
                                Text(
                                    if (volumen.sets == 1) "1 serie" else "${volumen.sets} series",
                                    color = TrenoMuted,
                                    fontSize = 9.sp,
                                )
                            }
                        }
                        Spacer(Modifier.height(5.dp))
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(8.dp)
                                .clip(RoundedCornerShape(999.dp))
                                .background(TrenoSurface3),
                        ) {
                            if (fraccion > 0f) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth(fraccion)
                                        .fillMaxHeight()
                                        .clip(RoundedCornerShape(999.dp))
                                        .background(color),
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SessionEffortCard(esfuerzos: List<SessionEffort>) {
    val shape = RoundedCornerShape(18.dp)
    val maxSeries = remember(esfuerzos) { esfuerzos.maxOfOrNull { it.series } ?: 0 }
    val mediaSeries = remember(esfuerzos) {
        if (esfuerzos.isEmpty()) 0.0 else esfuerzos.sumOf { it.series }.toDouble() / esfuerzos.size
    }
    val mediaReps = remember(esfuerzos) {
        if (esfuerzos.isEmpty()) 0.0 else esfuerzos.sumOf { it.reps }.toDouble() / esfuerzos.size
    }
    val ultima = esfuerzos.lastOrNull()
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
                    "ESFUERZO DE TUS SESIONES",
                    color = TrenoMuted,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.SemiBold,
                    letterSpacing = 1.2.sp,
                    modifier = Modifier.weight(1f),
                )
                Text("${esfuerzos.size} sesiones", color = TrenoMuted, fontSize = 10.sp)
            }
            Spacer(Modifier.height(8.dp))
            if (ultima != null) {
                Row(verticalAlignment = Alignment.Bottom) {
                    Text("${ultima.series}", color = TrenoText, fontSize = 24.sp, fontWeight = FontWeight.Bold)
                    Spacer(Modifier.width(4.dp))
                    Text(
                        if (ultima.series == 1) "serie" else "series",
                        color = TrenoMuted,
                        fontSize = 12.sp,
                        modifier = Modifier.padding(bottom = 3.dp),
                    )
                    Spacer(Modifier.width(10.dp))
                    Text("${ultima.reps}", color = TrenoText, fontSize = 24.sp, fontWeight = FontWeight.Bold)
                    Spacer(Modifier.width(4.dp))
                    Text("reps", color = TrenoMuted, fontSize = 12.sp, modifier = Modifier.padding(bottom = 3.dp))
                    Spacer(Modifier.weight(1f))
                    Text("Última sesión", color = TrenoMuted, fontSize = 10.sp, modifier = Modifier.padding(bottom = 4.dp))
                }
            }
            Spacer(Modifier.height(10.dp))
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(120.dp),
                horizontalArrangement = Arrangement.spacedBy(5.dp),
                verticalAlignment = Alignment.Bottom,
            ) {
                esfuerzos.forEachIndexed { index, esfuerzo ->
                    val fraccion = if (maxSeries <= 0) 0f else esfuerzo.series.toFloat() / maxSeries
                    val esUltima = index == esfuerzos.lastIndex
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight()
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
                            if (esfuerzo.series > 0) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .fillMaxHeight(fraccion.coerceAtLeast(0.08f))
                                        .clip(RoundedCornerShape(topStart = 6.dp, topEnd = 6.dp))
                                        .background(if (esUltima) BrandGreen else BrandGreen.copy(alpha = 0.32f)),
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
                        val fecha = LocalDate.ofEpochDay(esfuerzo.fecha)
                        Text(
                            text = String.format(Locale.ROOT, "%d/%d", fecha.dayOfMonth, fecha.monthValue),
                            color = if (esUltima) TrenoText else TrenoMuted,
                            fontSize = 8.sp,
                            fontWeight = if (esUltima) FontWeight.SemiBold else FontWeight.Normal,
                            maxLines = 1,
                        )
                    }
                }
            }
            Spacer(Modifier.height(8.dp))
            Text(
                "Media: ${metricNumber(mediaSeries)} series · ${metricNumber(mediaReps)} reps por sesión. Solo series de trabajo.",
                color = TrenoMuted,
                fontSize = 10.sp,
                lineHeight = 14.sp,
            )
        }
    }
}

@Composable
private fun BodyEntryEditDialog(
    entry: BodyEntryEntity,
    weightUnit: WeightUnit,
    esLocale: Locale,
    onSave: (Double?, Double?, Double?, Double?, Double?, Double?, Double?, Double?) -> Unit,
    onDelete: () -> Unit,
    onDismiss: () -> Unit,
) {
    val fechaTxt = formatShortDate(LocalDate.ofEpochDay(entry.fecha), esLocale)
    var peso by remember { mutableStateOf(entry.pesoKg?.let { weightInputValue(it, weightUnit) }.orEmpty()) }
    var grasa by remember { mutableStateOf(entry.grasaCorporalPct?.let { formatOneDecimal(it) }.orEmpty()) }
    var musculo by remember { mutableStateOf(entry.masaMuscularKg?.let { weightInputValue(it, weightUnit) }.orEmpty()) }
    var cuello by remember { mutableStateOf(entry.cuelloCm?.let { formatOneDecimal(it) }.orEmpty()) }
    var cintura by remember { mutableStateOf(entry.cinturaCm?.let { formatOneDecimal(it) }.orEmpty()) }
    var cadera by remember { mutableStateOf(entry.caderaCm?.let { formatOneDecimal(it) }.orEmpty()) }
    var pecho by remember { mutableStateOf(entry.pechoCm?.let { formatOneDecimal(it) }.orEmpty()) }
    var brazo by remember { mutableStateOf(entry.brazoCm?.let { formatOneDecimal(it) }.orEmpty()) }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = TrenoSurface,
        title = {
            Column {
                Text("Editar medición", color = TrenoText, fontWeight = FontWeight.Bold)
                Text(fechaTxt, color = TrenoMuted, fontSize = 12.sp)
            }
        },
        text = {
            Column(
                modifier = Modifier
                    .heightIn(max = 430.dp)
                    .verticalScroll(rememberScrollState()),
            ) {
                Text(
                    "Cambia los valores de ese día o elimínalo del historial. No modifica tu perfil actual.",
                    color = TrenoMuted,
                    fontSize = 11.sp,
                    lineHeight = 15.sp,
                )
                Spacer(Modifier.height(10.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    BodyEditField("Peso (${weightUnit.label})", peso, { peso = it }, Modifier.weight(1f))
                    BodyEditField("Grasa (%)", grasa, { grasa = it }, Modifier.weight(1f))
                }
                Spacer(Modifier.height(6.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    BodyEditField("Músculo (${weightUnit.label})", musculo, { musculo = it }, Modifier.weight(1f))
                    BodyEditField("Cuello (cm)", cuello, { cuello = it }, Modifier.weight(1f))
                }
                Spacer(Modifier.height(6.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    BodyEditField("Cintura (cm)", cintura, { cintura = it }, Modifier.weight(1f))
                    BodyEditField("Cadera (cm)", cadera, { cadera = it }, Modifier.weight(1f))
                }
                Spacer(Modifier.height(6.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    BodyEditField("Pecho (cm)", pecho, { pecho = it }, Modifier.weight(1f))
                    BodyEditField("Brazo (cm)", brazo, { brazo = it }, Modifier.weight(1f))
                }
            }
        },
        confirmButton = {
            TextButton(
                onClick = {
                    onSave(
                        parseWeightInput(peso, weightUnit),
                        parseDecimalInput(grasa),
                        parseWeightInput(musculo, weightUnit),
                        parseDecimalInput(cuello),
                        parseDecimalInput(cintura),
                        parseDecimalInput(cadera),
                        parseDecimalInput(pecho),
                        parseDecimalInput(brazo),
                    )
                },
            ) {
                Text("Guardar", color = BrandGreen, fontWeight = FontWeight.SemiBold)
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

@Composable
private fun BodyEditField(
    label: String,
    value: String,
    onChange: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    OutlinedTextField(
        value = value,
        onValueChange = { texto ->
            onChange(texto.filter { it.isDigit() || it == ',' || it == '.' })
        },
        label = { Text(label, fontSize = 11.sp) },
        singleLine = true,
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
        textStyle = androidx.compose.ui.text.TextStyle(color = TrenoText, fontSize = 13.sp),
        modifier = modifier,
    )
}

@Composable
private fun SensacionCard(sesion: SessionEntity) {
    val sensacion = sesion.sensacion ?: return
    val shape = RoundedCornerShape(18.dp)
    val color = colorSensacion(sensacion)
    val esLocale = remember { Locale.forLanguageTag("es-ES") }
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
                    "CÓMO TE SENTISTE",
                    color = TrenoMuted,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.SemiBold,
                    letterSpacing = 1.2.sp,
                    modifier = Modifier.weight(1f),
                )
                Text("Última sesión valorada", color = TrenoMuted, fontSize = 10.sp)
            }
            Spacer(Modifier.height(8.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(10.dp)
                        .clip(CircleShape)
                        .background(color),
                )
                Spacer(Modifier.width(8.dp))
                Text(sensacion.label, color = color, fontSize = 20.sp, fontWeight = FontWeight.Bold)
                Spacer(Modifier.weight(1f))
                val fecha = formatShortDate(LocalDate.ofEpochDay(epochDayOfMillis(sesion.inicioMillis)), esLocale)
                Text(fecha, color = TrenoMuted, fontSize = 11.sp)
            }
            Spacer(Modifier.height(8.dp))
            Text(
                recomendacionPorSensacion(sensacion),
                color = TrenoText,
                fontSize = 12.sp,
                lineHeight = 17.sp,
            )
        }
    }
}

@Composable
private fun RestOvertimeCard(stats: RestOvertimeStats) {
    val shape = RoundedCornerShape(18.dp)
    val hayExceso = stats.totalSeconds > 0
    Surface(
        color = TrenoSurface,
        shape = shape,
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, if (hayExceso && stats.weekSeconds > 0) Danger.copy(alpha = 0.55f) else TrenoBorder, shape),
    ) {
        Column(Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text(
                        "DESCANSO EXCEDIDO ESTA SEMANA",
                        color = TrenoMuted,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.SemiBold,
                        letterSpacing = 1.2.sp,
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(
                        formatDuracion(stats.weekSeconds),
                        color = if (stats.weekSeconds > 0) Danger else TrenoText,
                        fontSize = 24.sp,
                        fontWeight = FontWeight.Bold,
                    )
                }
                Column(horizontalAlignment = Alignment.End) {
                    Text("Total histórico", color = TrenoMuted, fontSize = 9.sp)
                    Text(
                        formatDuracion(stats.totalSeconds),
                        color = if (hayExceso) Danger else TrenoMuted,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.SemiBold,
                    )
                    Text(
                        if (stats.setsOver == 1) "1 descanso excedido" else "${stats.setsOver} descansos excedidos",
                        color = TrenoMuted,
                        fontSize = 9.sp,
                    )
                }
            }
            if (!hayExceso) {
                Spacer(Modifier.height(8.dp))
                Text(
                    "Aún no te has pasado del descanso objetivo. Si lo haces, se marcará en rojo y quedará anotado aquí.",
                    color = TrenoMuted,
                    fontSize = 11.sp,
                    lineHeight = 15.sp,
                )
            } else {
                Spacer(Modifier.height(10.dp))
                val boxShape = RoundedCornerShape(12.dp)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(boxShape)
                        .background(Danger.copy(alpha = 0.12f))
                        .border(1.dp, Danger.copy(alpha = 0.45f), boxShape)
                        .padding(10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Icon(
                        Icons.Rounded.Timer,
                        contentDescription = null,
                        tint = Danger,
                        modifier = Modifier.size(16.dp),
                    )
                    Spacer(Modifier.width(8.dp))
                    Column {
                        Text(
                            "Afecta a tu progreso",
                            color = Danger,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.SemiBold,
                        )
                        Text(
                            "Pasarse del descanso alarga la sesión y reduce la densidad del entrenamiento (menos trabajo en el mismo tiempo). Intenta respetar el tiempo objetivo.",
                            color = TrenoText,
                            fontSize = 11.sp,
                            lineHeight = 15.sp,
                        )
                    }
                }
                if (stats.sessionsOver > 0) {
                    Spacer(Modifier.height(6.dp))
                    Text(
                        if (stats.sessionsOver == 1) "En 1 sesión terminada."
                        else "En ${stats.sessionsOver} sesiones terminadas.",
                        color = TrenoMuted,
                        fontSize = 10.sp,
                    )
                }
            }
        }
    }
}

private fun colorSensacion(sensacion: SensacionEntrenamiento): Color = when (sensacion) {
    SensacionEntrenamiento.EXCELENTE -> Good
    SensacionEntrenamiento.BIEN -> BrandGreen
    SensacionEntrenamiento.MEDIO -> Amber
    SensacionEntrenamiento.MAL -> Color(0xFFFF8A3D)
    SensacionEntrenamiento.FATAL -> Danger
}
