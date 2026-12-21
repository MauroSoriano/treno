package com.treno.app.ui.screen

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.ChevronLeft
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.treno.app.data.entity.EventResolutionEntity
import com.treno.app.data.entity.PlanDayEntity
import com.treno.app.data.entity.StandardPlanDayEntity
import com.treno.app.data.entity.StandardPlanEntity
import com.treno.app.data.entity.UnexpectedEventEntity
import com.treno.app.data.model.DayStatus
import com.treno.app.data.model.EventAction
import com.treno.app.data.model.WorkoutType
import com.treno.app.data.model.displayLabel
import com.treno.app.data.model.normalizeWorkoutTypes
import com.treno.app.data.plan.isActiveTraining
import com.treno.app.data.plan.isSunday
import com.treno.app.ui.theme.Amber
import com.treno.app.ui.theme.BrandGreen
import com.treno.app.ui.theme.TrenoBg
import com.treno.app.ui.theme.TrenoBorder
import com.treno.app.ui.theme.TrenoBorderStrong
import com.treno.app.ui.theme.TrenoMuted
import com.treno.app.ui.theme.TrenoSurface
import com.treno.app.ui.theme.TrenoText
import com.treno.app.ui.theme.workoutColor
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.time.format.TextStyle
import java.util.Locale
import kotlinx.coroutines.flow.Flow

private val esLocale: Locale = Locale.forLanguageTag("es-ES")
private val rangoFormatter = DateTimeFormatter.ofPattern("d MMM", esLocale)
private val mesFormatter = DateTimeFormatter.ofPattern("MMM", esLocale)

private val DIAS_CORTOS = listOf("LUN", "MAR", "MIÉ", "JUE", "VIE", "SÁB", "DOM")
private val DIAS_LARGOS = listOf("Lunes", "Martes", "Miércoles", "Jueves", "Viernes", "Sábado", "Domingo")

@Composable
fun PlanScreen(
    planWeek: (Long, Long) -> Flow<List<PlanDayEntity>>,
    events: (Long, Long) -> Flow<List<UnexpectedEventEntity>>,
    resolutions: (Long, Long) -> Flow<List<EventResolutionEntity>>,
    standardPlan: StandardPlanEntity?,
    standardDays: List<StandardPlanDayEntity>,
    onSetDay: (Long, List<WorkoutType>) -> Unit,
    onClearDay: (Long) -> Unit,
    onAddEvent: (Long, Long, String) -> Unit,
    onDeleteEvent: (Long) -> Unit,
    onSkipEventDay: (eventId: Long, fecha: Long) -> Unit,
    onMoveEventDay: (eventId: Long, fecha: Long) -> Unit,
    onUndoResolution: (Long) -> Unit,
    onSetStandardDay: (Int, List<WorkoutType>) -> Unit,
    onApplyStandard: (Long) -> Unit,
    onSaveCurrentWeekAsStandard: (Long) -> Unit,
    scrollToTopSignal: Int = 0,
    modifier: Modifier = Modifier,
) {
    val hoy = remember { LocalDate.now() }
    var weekStart by remember { mutableStateOf(hoy.with(DayOfWeek.MONDAY)) }
    val scrollState = rememberScrollState()
    LaunchedEffect(scrollToTopSignal) {
        if (scrollToTopSignal > 0) scrollState.animateScrollTo(0)
    }
    val desde = weekStart.toEpochDay()
    val hasta = desde + 6

    val planDays by remember(desde) { planWeek(desde, hasta) }
        .collectAsState(initial = emptyList())
    val eventos by remember(desde) { events(desde, hasta) }
        .collectAsState(initial = emptyList())
    val resoluciones by remember(desde) { resolutions(desde, hasta) }
        .collectAsState(initial = emptyList())

    var editandoDia by remember { mutableStateOf<LocalDate?>(null) }
    var mostrandoEvento by remember { mutableStateOf(false) }
    var editandoEstandar by remember { mutableStateOf(false) }
    var confirmarAplicarEstandar by remember { mutableStateOf(false) }
    var confirmarGuardarEstandar by remember { mutableStateOf(false) }

    if (editandoEstandar) {
        StandardPlanEditor(
            days = standardDays,
            onBack = { editandoEstandar = false },
            onSetDay = onSetStandardDay,
        )
    } else {
        val dias = (0L..6L).map { weekStart.plusDays(it) }
        val planPorFecha = planDays.associateBy { it.fecha }
        val entrenos = planDays.count { it.isActiveTraining() }
        val descansos = planDays.count { it.tipos == listOf(WorkoutType.DESCANSO) }
        val saltados = planDays.count { it.estado == DayStatus.SALTADO_EVENTO }
        val sinPlanificar = 7 - planDays.size

        Column(
            modifier = modifier
                .fillMaxSize()
                .background(TrenoBg)
                .pointerInput(weekStart) {
                    var total = 0f
                    detectHorizontalDragGestures(
                        onDragStart = { total = 0f },
                        onHorizontalDrag = { change, dragAmount ->
                            total += dragAmount
                            change.consume()
                        },
                        onDragCancel = { total = 0f },
                        onDragEnd = {
                            if (total > 90f) {
                                weekStart = weekStart.minusWeeks(1)
                            } else if (total < -90f) {
                                weekStart = weekStart.plusWeeks(1)
                            }
                        },
                    )
                }
                .verticalScroll(scrollState)
                .padding(horizontal = 20.dp, vertical = 20.dp)
        ) {
            Text("PLAN", color = TrenoMuted, fontSize = 10.sp, fontWeight = FontWeight.SemiBold, letterSpacing = 1.6.sp)
            Spacer(Modifier.height(6.dp))
            Text("Tu semana", color = TrenoText, fontSize = 28.sp, fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(16.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                IconButton(onClick = { weekStart = weekStart.minusWeeks(1) }) {
                    Icon(Icons.Rounded.ChevronLeft, contentDescription = "Semana anterior", tint = TrenoText)
                }
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = rangoSemana(weekStart),
                        color = TrenoText,
                        fontWeight = FontWeight.SemiBold,
                    )
                    if (weekStart != hoy.with(DayOfWeek.MONDAY)) {
                        Text(
                            "Hoy",
                            color = BrandGreen,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold,
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .clickable { weekStart = hoy.with(DayOfWeek.MONDAY) }
                                .padding(horizontal = 8.dp, vertical = 2.dp),
                        )
                    } else {
                        Text("Semana actual", color = TrenoMuted, fontSize = 12.sp)
                    }
                }
                IconButton(onClick = { weekStart = weekStart.plusWeeks(1) }) {
                    Icon(Icons.Rounded.ChevronRight, contentDescription = "Semana siguiente", tint = TrenoText)
                }
            }

            Spacer(Modifier.height(8.dp))

            Text(
                text = buildString {
                    append("$entrenos entrenos · $descansos descansos")
                    if (saltados > 0) append(" · $saltados por evento")
                    append(" · $sinPlanificar sin planificar")
                },
                color = TrenoMuted,
                fontSize = 12.sp,
            )

            Spacer(Modifier.height(14.dp))

            dias.forEach { fecha ->
                val plan = planPorFecha[fecha.toEpochDay()]
                DayPlanCard(
                    fecha = fecha,
                    tipos = plan?.tipos ?: emptyList(),
                    estado = plan?.estado ?: DayStatus.NORMAL,
                    esHoy = fecha == hoy,
                    onClick = { editandoDia = fecha },
                )
                Spacer(Modifier.height(8.dp))
            }

            Spacer(Modifier.height(18.dp))

            StandardPlanCard(
                standardPlan = standardPlan,
                days = standardDays,
                onApply = { confirmarAplicarEstandar = true },
                onEdit = { editandoEstandar = true },
                onUseCurrentWeek = { confirmarGuardarEstandar = true },
            )

            Spacer(Modifier.height(18.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(Modifier.weight(1f)) {
                    Text("EVENTOS INESPERADOS", color = TrenoMuted, fontSize = 10.sp, fontWeight = FontWeight.SemiBold, letterSpacing = 1.2.sp)
                    Text("Viajes, enfermedad o imprevistos", color = TrenoMuted, fontSize = 12.sp)
                }
                TextButton(onClick = { mostrandoEvento = true }) {
                    Icon(Icons.Rounded.Add, contentDescription = null, tint = BrandGreen, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("Añadir", color = BrandGreen, fontWeight = FontWeight.SemiBold)
                }
            }

            Spacer(Modifier.height(8.dp))

            if (eventos.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .background(TrenoSurface)
                        .border(1.dp, TrenoBorder, RoundedCornerShape(16.dp))
                        .padding(14.dp),
                ) {
                    Text(
                        "Si un evento te pilla un día de entreno, podrás saltarlo (queda “no entrenado por evento”) o mover el plan 1 día hasta el domingo. Los días protegidos no cuentan como sesión ni rompen tu racha.",
                        color = TrenoMuted,
                        fontSize = 12.sp,
                        lineHeight = 18.sp,
                    )
                }
            } else {
                eventos.forEach { evento ->
                    val resolucionesEvento = resoluciones.filter { it.eventId == evento.id }
                    EventRow(
                        evento = evento,
                        pendientes = pendingDaysForEvent(
                            evento = evento,
                            planPorFecha = planPorFecha,
                            resolucionesEvento = resolucionesEvento,
                            desde = desde,
                            hasta = hasta,
                        ),
                        resoluciones = resolucionesEvento,
                        onSkip = { fecha -> onSkipEventDay(evento.id, fecha) },
                        onMove = { fecha -> onMoveEventDay(evento.id, fecha) },
                        onUndo = onUndoResolution,
                        onDelete = { onDeleteEvent(evento.id) },
                    )
                    Spacer(Modifier.height(8.dp))
                }
            }

            Spacer(Modifier.height(80.dp))
        }

        editandoDia?.let { fecha ->
            val actuales = planPorFecha[fecha.toEpochDay()]?.tipos ?: emptyList()
            key(fecha) {
                TypePickerDialog(
                    titulo = "Planificar día",
                    subtitulo = fecha.dayOfWeek
                        .getDisplayName(TextStyle.FULL, esLocale)
                        .replaceFirstChar { it.uppercase(esLocale) } + " ${fecha.dayOfMonth}",
                    seleccionados = actuales,
                    onDismiss = { editandoDia = null },
                    onSave = { tipos ->
                        onSetDay(fecha.toEpochDay(), tipos)
                        editandoDia = null
                    },
                    onClear = {
                        onClearDay(fecha.toEpochDay())
                        editandoDia = null
                    },
                )
            }
        }

        if (mostrandoEvento) {
            AddEventDialog(
                onDismiss = { mostrandoEvento = false },
                onSave = { inicio, fin, motivo ->
                    onAddEvent(inicio.toEpochDay(), fin.toEpochDay(), motivo)
                    mostrandoEvento = false
                },
            )
        }

        if (confirmarAplicarEstandar) {
            ConfirmDialog(
                title = "Aplicar plan estándar",
                message = "Se reemplazará lo planificado en la semana ${rangoSemana(weekStart)} por tu plan estándar.",
                confirm = "Aplicar",
                onDismiss = { confirmarAplicarEstandar = false },
                onConfirm = {
                    onApplyStandard(desde)
                    confirmarAplicarEstandar = false
                },
            )
        }

        if (confirmarGuardarEstandar) {
            ConfirmDialog(
                title = "Usar semana actual",
                message = "Tu plan estándar se guardará con lo planificado en la semana ${rangoSemana(weekStart)}. Se reemplazará el plan estándar actual.",
                confirm = "Guardar",
                onDismiss = { confirmarGuardarEstandar = false },
                onConfirm = {
                    onSaveCurrentWeekAsStandard(desde)
                    confirmarGuardarEstandar = false
                },
            )
        }
    }
}

private data class PendingEventDay(val fecha: Long, val tipos: List<WorkoutType>)

private fun pendingDaysForEvent(
    evento: UnexpectedEventEntity,
    planPorFecha: Map<Long, PlanDayEntity>,
    resolucionesEvento: List<EventResolutionEntity>,
    desde: Long,
    hasta: Long,
): List<PendingEventDay> {
    val inicio = maxOf(evento.fechaInicio, desde)
    val fin = minOf(evento.fechaFin, hasta)
    if (inicio > fin) return emptyList()
    val resueltas = resolucionesEvento.map { it.fecha }.toSet()
    return (inicio..fin).mapNotNull { fecha ->
        if (fecha in resueltas) {
            null
        } else {
            val dia = planPorFecha[fecha]
            if (dia != null && dia.isActiveTraining()) PendingEventDay(fecha, dia.tipos) else null
        }
    }
}

@Composable
private fun DayPlanCard(
    fecha: LocalDate,
    tipos: List<WorkoutType>,
    estado: DayStatus,
    esHoy: Boolean,
    onClick: () -> Unit,
) {
    val saltado = estado == DayStatus.SALTADO_EVENTO
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(if (esHoy) TrenoSurface else TrenoSurface.copy(alpha = 0.6f))
            .border(
                width = if (esHoy) 1.5.dp else 1.dp,
                color = if (esHoy) TrenoBorderStrong else TrenoBorder,
                shape = RoundedCornerShape(16.dp),
            )
            .clickable(onClick = onClick)
            .padding(horizontal = 14.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(
            modifier = Modifier.width(46.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Text(
                text = fecha.dayOfWeek.getDisplayName(TextStyle.SHORT, esLocale).uppercase(esLocale),
                color = if (esHoy) BrandGreen else TrenoMuted,
                fontSize = 10.sp,
                fontWeight = FontWeight.SemiBold,
                letterSpacing = 1.sp,
            )
            Text(
                text = fecha.dayOfMonth.toString(),
                color = TrenoText,
                fontSize = 22.sp,
                fontWeight = FontWeight.Bold,
            )
        }
        Spacer(Modifier.width(12.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
            if (tipos.isEmpty()) {
                Box(
                    modifier = Modifier
                        .size(8.dp)
                        .clip(CircleShape)
                        .background(TrenoMuted),
                )
            } else {
                tipos.forEach { tipo ->
                    Box(
                        modifier = Modifier
                            .size(8.dp)
                            .clip(CircleShape)
                            .background(workoutColor(tipo).let { if (saltado) it.copy(alpha = 0.35f) else it }),
                    )
                }
            }
        }
        Spacer(Modifier.width(10.dp))
        Column(Modifier.weight(1f)) {
            Text(
                text = tipos.displayLabel(),
                color = when {
                    tipos.isEmpty() -> TrenoMuted
                    saltado -> TrenoMuted
                    else -> TrenoText
                },
                fontWeight = FontWeight.SemiBold,
            )
            Text(
                text = when {
                    saltado -> "No entrenado por evento inesperado"
                    tipos.isEmpty() -> "Toca para asignar entrenamiento o descanso"
                    tipos == listOf(WorkoutType.DESCANSO) -> "Descanso · no rompe la racha"
                    tipos.size > 1 -> "${tipos.size} tipos · toca para editar"
                    else -> "Entrenamiento planificado"
                },
                color = if (saltado) Amber else TrenoMuted,
                fontSize = 12.sp,
            )
        }
        Icon(Icons.Rounded.ChevronRight, contentDescription = null, tint = TrenoMuted)
    }
}

@Composable
private fun StandardPlanCard(
    standardPlan: StandardPlanEntity?,
    days: List<StandardPlanDayEntity>,
    onApply: () -> Unit,
    onEdit: () -> Unit,
    onUseCurrentWeek: () -> Unit,
) {
    val porDia = days.associateBy { it.diaSemana }
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .background(TrenoSurface)
            .border(1.dp, TrenoBorder, RoundedCornerShape(18.dp))
            .padding(16.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column {
                Text(
                    "PLAN ESTÁNDAR",
                    color = BrandGreen,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.SemiBold,
                    letterSpacing = 1.2.sp,
                )
                Text(
                    standardPlan?.nombre ?: "Plan estándar",
                    color = TrenoText,
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp,
                )
            }
            Text("Siempre disponible", color = TrenoMuted, fontSize = 11.sp)
        }
        Spacer(Modifier.height(10.dp))
        for (dia in 0..6) {
            val tipos = porDia[dia]?.tipos.orEmpty()
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    DIAS_CORTOS[dia],
                    color = TrenoMuted,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.SemiBold,
                    letterSpacing = 0.8.sp,
                    modifier = Modifier.width(44.dp),
                )
                Text(
                    tipos.displayLabel(),
                    color = if (tipos.isEmpty()) TrenoMuted else TrenoText,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Medium,
                )
            }
        }
        Spacer(Modifier.height(12.dp))
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(14.dp))
                .background(BrandGreen)
                .clickable(onClick = onApply)
                .padding(vertical = 13.dp),
            contentAlignment = Alignment.Center,
        ) {
            Text(
                "Aplicar a esta semana",
                color = Color(0xFF182108),
                fontWeight = FontWeight.SemiBold,
            )
        }
        Spacer(Modifier.height(4.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            TextButton(onClick = onEdit) {
                Text("Editar plan", color = TrenoText, fontWeight = FontWeight.SemiBold)
            }
            TextButton(onClick = onUseCurrentWeek) {
                Text("Usar semana actual", color = TrenoMuted, fontWeight = FontWeight.Medium)
            }
        }
    }
}

@Composable
private fun StandardPlanEditor(
    days: List<StandardPlanDayEntity>,
    onBack: () -> Unit,
    onSetDay: (Int, List<WorkoutType>) -> Unit,
) {
    val porDia = days.associateBy { it.diaSemana }
    var editandoDia by remember { mutableStateOf<Int?>(null) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(TrenoBg)
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 16.dp),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = onBack) {
                Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Volver", tint = TrenoText)
            }
            Column {
                Text("PLAN ESTÁNDAR", color = BrandGreen, fontSize = 10.sp, fontWeight = FontWeight.SemiBold, letterSpacing = 1.4.sp)
                Text("Editar rutina", color = TrenoText, fontSize = 24.sp, fontWeight = FontWeight.Bold)
            }
        }
        Spacer(Modifier.height(8.dp))
        Text(
            "Toca un día para elegir uno o varios tipos. Este plan queda guardado siempre y puedes aplicarlo a cualquier semana.",
            color = TrenoMuted,
            fontSize = 12.sp,
            lineHeight = 18.sp,
        )
        Spacer(Modifier.height(16.dp))
        for (dia in 0..6) {
            val tipos = porDia[dia]?.tipos.orEmpty()
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .background(TrenoSurface)
                    .border(1.dp, TrenoBorder, RoundedCornerShape(16.dp))
                    .clickable { editandoDia = dia }
                    .padding(horizontal = 14.dp, vertical = 14.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    DIAS_CORTOS[dia],
                    color = BrandGreen,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.SemiBold,
                    letterSpacing = 1.sp,
                    modifier = Modifier.width(44.dp),
                )
                Text(
                    tipos.displayLabel(),
                    color = if (tipos.isEmpty()) TrenoMuted else TrenoText,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier.weight(1f),
                )
                Icon(Icons.Rounded.ChevronRight, contentDescription = null, tint = TrenoMuted)
            }
            Spacer(Modifier.height(8.dp))
        }
        Spacer(Modifier.height(14.dp))
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(14.dp))
                .background(BrandGreen)
                .clickable(onClick = onBack)
                .padding(vertical = 15.dp),
            contentAlignment = Alignment.Center,
        ) {
            Text("Listo", color = Color(0xFF182108), fontWeight = FontWeight.SemiBold)
        }
        Spacer(Modifier.height(60.dp))
    }

    editandoDia?.let { dia ->
        key(dia) {
            TypePickerDialog(
                titulo = "Plan estándar",
                subtitulo = DIAS_LARGOS[dia],
                seleccionados = porDia[dia]?.tipos.orEmpty(),
                onDismiss = { editandoDia = null },
                onSave = { tipos ->
                    onSetDay(dia, tipos)
                    editandoDia = null
                },
                onClear = {
                    onSetDay(dia, emptyList())
                    editandoDia = null
                },
            )
        }
    }
}

@Composable
private fun TypePickerDialog(
    titulo: String,
    subtitulo: String,
    seleccionados: List<WorkoutType>,
    onDismiss: () -> Unit,
    onSave: (List<WorkoutType>) -> Unit,
    onClear: () -> Unit,
) {
    var seleccion by remember { mutableStateOf(seleccionados.toSet()) }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = TrenoSurface,
        title = {
            Column {
                Text(titulo, color = TrenoText, fontWeight = FontWeight.Bold)
                Text(subtitulo, color = TrenoMuted, fontSize = 13.sp)
                Spacer(Modifier.height(4.dp))
                Text("Puedes elegir varios tipos a la vez", color = TrenoMuted, fontSize = 12.sp)
            }
        },
        text = {
            Column(modifier = Modifier.verticalScroll(rememberScrollState())) {
                WorkoutType.entries.forEach { tipo ->
                    val selected = tipo in seleccion
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .background(if (selected) workoutColor(tipo).copy(alpha = 0.16f) else Color.Transparent)
                            .clickable {
                                seleccion = if (tipo == WorkoutType.DESCANSO) {
                                    if (selected) emptySet() else setOf(WorkoutType.DESCANSO)
                                } else {
                                    val next = seleccion.toMutableSet()
                                    next.remove(WorkoutType.DESCANSO)
                                    if (selected) next.remove(tipo) else next.add(tipo)
                                    next.toSet()
                                }
                            }
                            .padding(horizontal = 10.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Box(
                            modifier = Modifier
                                .size(8.dp)
                                .clip(CircleShape)
                                .background(workoutColor(tipo)),
                        )
                        Spacer(Modifier.width(12.dp))
                        Text(
                            text = tipo.label,
                            color = TrenoText,
                            fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal,
                            modifier = Modifier.weight(1f),
                        )
                        if (selected) {
                            Icon(Icons.Rounded.Check, contentDescription = null, tint = BrandGreen, modifier = Modifier.size(18.dp))
                        }
                    }
                }
                Spacer(Modifier.height(4.dp))
                Text(
                    "Descanso es excluyente: si lo eliges, el día queda solo como descanso.",
                    color = TrenoMuted,
                    fontSize = 11.sp,
                    lineHeight = 15.sp,
                )
            }
        },
        confirmButton = {
            Row(verticalAlignment = Alignment.CenterVertically) {
                if (seleccionados.isNotEmpty()) {
                    TextButton(onClick = onClear) {
                        Text("Quitar", color = Amber)
                    }
                }
                TextButton(
                    onClick = { onSave(normalizeWorkoutTypes(seleccion.toList())) },
                    enabled = seleccion.isNotEmpty(),
                ) {
                    Text(
                        "Guardar",
                        color = if (seleccion.isEmpty()) TrenoMuted else BrandGreen,
                        fontWeight = FontWeight.SemiBold,
                    )
                }
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancelar", color = TrenoMuted)
            }
        },
    )
}

@Composable
private fun EventRow(
    evento: UnexpectedEventEntity,
    pendientes: List<PendingEventDay>,
    resoluciones: List<EventResolutionEntity>,
    onSkip: (Long) -> Unit,
    onMove: (Long) -> Unit,
    onUndo: (Long) -> Unit,
    onDelete: () -> Unit,
) {
    val inicio = LocalDate.ofEpochDay(evento.fechaInicio)
    val fin = LocalDate.ofEpochDay(evento.fechaFin)
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(TrenoSurface)
            .border(1.dp, TrenoBorder, RoundedCornerShape(16.dp)),
    ) {
        Row(
            modifier = Modifier.padding(start = 14.dp, end = 4.dp, top = 10.dp, bottom = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(
                modifier = Modifier
                    .size(8.dp)
                    .clip(CircleShape)
                    .background(Amber),
            )
            Spacer(Modifier.width(10.dp))
            Column(Modifier.weight(1f)) {
                Text(evento.motivo.ifBlank { "Evento inesperado" }, color = TrenoText, fontWeight = FontWeight.SemiBold)
                Text(rangoTexto(inicio, fin), color = TrenoMuted, fontSize = 12.sp)
            }
            IconButton(onClick = onDelete) {
                Icon(Icons.Rounded.Delete, contentDescription = "Eliminar evento", tint = TrenoMuted, modifier = Modifier.size(20.dp))
            }
        }

        pendientes.forEach { pendiente ->
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(TrenoBg.copy(alpha = 0.45f))
                    .padding(horizontal = 14.dp, vertical = 10.dp),
            ) {
                Text(
                    "${fechaCorta(pendiente.fecha)} · ${pendiente.tipos.displayLabel()}",
                    color = TrenoText,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.SemiBold,
                )
                Spacer(Modifier.height(2.dp))
                Text(
                    "¿Qué haces con este entrenamiento?",
                    color = TrenoMuted,
                    fontSize = 11.sp,
                )
                Spacer(Modifier.height(8.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    ActionPill(text = "Saltar", tint = Amber) { onSkip(pendiente.fecha) }
                    if (!isSunday(pendiente.fecha)) {
                        ActionPill(text = "Mover plan 1 día", tint = BrandGreen) { onMove(pendiente.fecha) }
                    }
                }
                if (isSunday(pendiente.fecha)) {
                    Spacer(Modifier.height(6.dp))
                    Text(
                        "Es domingo: no hay día siguiente en la semana, así que este entreno solo puede saltarse.",
                        color = TrenoMuted,
                        fontSize = 11.sp,
                        lineHeight = 15.sp,
                    )
                }
            }
        }

        resoluciones.forEach { resolucion ->
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(TrenoBg.copy(alpha = 0.45f))
                    .padding(start = 14.dp, end = 4.dp, top = 6.dp, bottom = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(Modifier.weight(1f)) {
                    Text(
                        "${fechaCorta(resolucion.fecha)} · ${resolucion.tiposAfectados.displayLabel()}",
                        color = TrenoText,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.SemiBold,
                    )
                    Text(
                        text = when (resolucion.accion) {
                            EventAction.SALTAR -> "No entrenado por evento inesperado"
                            EventAction.MOVER -> if (resolucion.tiposSaltadosSinDia.isEmpty()) {
                                "Plan movido 1 día · el evento quedó como descanso"
                            } else {
                                "Plan movido 1 día · sin día para ${resolucion.tiposSaltadosSinDia.displayLabel()} (saltado)"
                            }
                        },
                        color = if (resolucion.accion == EventAction.SALTAR) Amber else BrandGreen,
                        fontSize = 12.sp,
                        lineHeight = 16.sp,
                    )
                }
                TextButton(onClick = { onUndo(resolucion.id) }) {
                    Text("Deshacer", color = TrenoMuted, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                }
            }
        }
    }
}

@Composable
private fun ActionPill(text: String, tint: Color, onClick: () -> Unit) {
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(10.dp))
            .background(tint.copy(alpha = 0.14f))
            .border(1.dp, tint.copy(alpha = 0.5f), RoundedCornerShape(10.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 8.dp),
    ) {
        Text(text, color = tint, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
    }
}

@Composable
private fun ConfirmDialog(
    title: String,
    message: String,
    confirm: String,
    onDismiss: () -> Unit,
    onConfirm: () -> Unit,
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = TrenoSurface,
        title = { Text(title, color = TrenoText, fontWeight = FontWeight.Bold) },
        text = { Text(message, color = TrenoMuted, fontSize = 14.sp, lineHeight = 20.sp) },
        confirmButton = {
            TextButton(onClick = onConfirm) {
                Text(confirm, color = BrandGreen, fontWeight = FontWeight.SemiBold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancelar", color = TrenoMuted)
            }
        },
    )
}

@Composable
private fun AddEventDialog(
    onDismiss: () -> Unit,
    onSave: (LocalDate, LocalDate, String) -> Unit,
) {
    var motivo by remember { mutableStateOf("") }
    var inicio by remember { mutableStateOf(LocalDate.now()) }
    var fin by remember { mutableStateOf(LocalDate.now()) }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = TrenoSurface,
        title = { Text("Evento inesperado", color = TrenoText, fontWeight = FontWeight.Bold) },
        text = {
            Column {
                OutlinedTextField(
                    value = motivo,
                    onValueChange = { motivo = it },
                    label = { Text("Motivo") },
                    placeholder = { Text("Viaje, enfermedad, trabajo…") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                )
                Spacer(Modifier.height(16.dp))
                DateStepper(
                    label = "Desde",
                    fecha = inicio,
                    onChange = { nueva ->
                        inicio = nueva
                        if (fin.isBefore(inicio)) fin = inicio
                    },
                )
                Spacer(Modifier.height(10.dp))
                DateStepper(
                    label = "Hasta",
                    fecha = fin,
                    onChange = { nueva -> fin = if (nueva.isBefore(inicio)) inicio else nueva },
                )
                Spacer(Modifier.height(10.dp))
                Text(
                    "Estos días quedan protegidos: no cuentan como sesión ni rompen la racha. Si hay entrenamientos, podrás saltarlos o mover el plan 1 día.",
                    color = TrenoMuted,
                    fontSize = 12.sp,
                    lineHeight = 17.sp,
                )
            }
        },
        confirmButton = {
            TextButton(
                onClick = { onSave(inicio, fin, motivo) },
                enabled = motivo.isNotBlank(),
            ) {
                Text("Guardar", color = if (motivo.isBlank()) TrenoMuted else BrandGreen, fontWeight = FontWeight.SemiBold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancelar", color = TrenoMuted)
            }
        },
    )
}

@Composable
private fun DateStepper(label: String, fecha: LocalDate, onChange: (LocalDate) -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(TrenoBg)
            .padding(horizontal = 10.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(label, color = TrenoMuted, fontSize = 12.sp, modifier = Modifier.width(52.dp))
        IconButton(onClick = { onChange(fecha.minusDays(1)) }) {
            Icon(Icons.Rounded.ChevronLeft, contentDescription = "Día anterior", tint = TrenoText, modifier = Modifier.size(18.dp))
        }
        Text(
            text = rangoTexto(fecha, fecha),
            color = TrenoText,
            fontWeight = FontWeight.SemiBold,
            textAlign = TextAlign.Center,
            modifier = Modifier.weight(1f),
        )
        IconButton(onClick = { onChange(fecha.plusDays(1)) }) {
            Icon(Icons.Rounded.ChevronRight, contentDescription = "Día siguiente", tint = TrenoText, modifier = Modifier.size(18.dp))
        }
    }
}

private fun rangoSemana(weekStart: LocalDate): String {
    val fin = weekStart.plusDays(6)
    return "${weekStart.format(rangoFormatter)} – ${fin.format(rangoFormatter)}"
}

private fun fechaCorta(fecha: Long): String {
    val d = LocalDate.ofEpochDay(fecha)
    val dia = d.dayOfWeek.getDisplayName(TextStyle.SHORT, esLocale).replaceFirstChar { it.uppercase(esLocale) }
    return "$dia ${d.dayOfMonth} ${d.format(mesFormatter)}"
}

private fun rangoTexto(inicio: LocalDate, fin: LocalDate): String =
    if (inicio == fin) {
        fechaCorta(inicio.toEpochDay())
    } else {
        "${inicio.format(rangoFormatter)} – ${fin.format(rangoFormatter)}"
    }
