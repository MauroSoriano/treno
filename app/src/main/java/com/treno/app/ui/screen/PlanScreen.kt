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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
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
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.treno.app.data.entity.PlanDayEntity
import com.treno.app.data.entity.UnexpectedEventEntity
import com.treno.app.data.model.WorkoutType
import com.treno.app.ui.theme.Amber
import com.treno.app.ui.theme.BrandGreen
import com.treno.app.ui.theme.CardioEnd
import com.treno.app.ui.theme.FocusEnd
import com.treno.app.ui.theme.StrengthEnd
import com.treno.app.ui.theme.TrenoBg
import com.treno.app.ui.theme.TrenoBorder
import com.treno.app.ui.theme.TrenoBorderStrong
import com.treno.app.ui.theme.TrenoMuted
import com.treno.app.ui.theme.TrenoSurface
import com.treno.app.ui.theme.TrenoText
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.time.format.TextStyle
import java.util.Locale
import kotlinx.coroutines.flow.Flow

private val esLocale: Locale = Locale.forLanguageTag("es-ES")
private val rangoFormatter = DateTimeFormatter.ofPattern("d MMM", esLocale)

@Composable
fun PlanScreen(
    planWeek: (Long, Long) -> Flow<List<PlanDayEntity>>,
    events: (Long, Long) -> Flow<List<UnexpectedEventEntity>>,
    onSetDay: (Long, WorkoutType) -> Unit,
    onClearDay: (Long) -> Unit,
    onAddEvent: (Long, Long, String) -> Unit,
    onDeleteEvent: (Long) -> Unit,
    modifier: Modifier = Modifier,
) {
    val hoy = remember { LocalDate.now() }
    var weekStart by remember { mutableStateOf(hoy.with(DayOfWeek.MONDAY)) }
    val desde = weekStart.toEpochDay()
    val hasta = desde + 6

    val planDays by remember(desde) { planWeek(desde, hasta) }
        .collectAsState(initial = emptyList())
    val eventos by remember(desde) { events(desde, hasta) }
        .collectAsState(initial = emptyList())

    var editandoDia by remember { mutableStateOf<LocalDate?>(null) }
    var mostrandoEvento by remember { mutableStateOf(false) }

    val dias = (0L..6L).map { weekStart.plusDays(it) }
    val planPorFecha = planDays.associateBy { it.fecha }
    val entrenos = planDays.count { it.tipo != WorkoutType.DESCANSO }
    val descansos = planDays.count { it.tipo == WorkoutType.DESCANSO }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(TrenoBg)
            .verticalScroll(rememberScrollState())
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
            text = "$entrenos entrenos · $descansos descansos · ${7 - planDays.size} sin planificar",
            color = TrenoMuted,
            fontSize = 12.sp,
        )

        Spacer(Modifier.height(14.dp))

        dias.forEach { fecha ->
            val plan = planPorFecha[fecha.toEpochDay()]
            DayPlanCard(
                fecha = fecha,
                tipo = plan?.tipo,
                esHoy = fecha == hoy,
                onClick = { editandoDia = fecha },
            )
            Spacer(Modifier.height(8.dp))
        }

        Spacer(Modifier.height(18.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column {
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
                    "No hay eventos en esta semana. Los días protegidos no cuentan como sesión ni rompen tu racha.",
                    color = TrenoMuted,
                    fontSize = 12.sp,
                    lineHeight = 18.sp,
                )
            }
        } else {
            eventos.forEach { evento ->
                EventRow(evento = evento, onDelete = { onDeleteEvent(evento.id) })
                Spacer(Modifier.height(8.dp))
            }
        }

        Spacer(Modifier.height(80.dp))
    }

    editandoDia?.let { fecha ->
        val actual = planPorFecha[fecha.toEpochDay()]?.tipo
        TypePickerDialog(
            fecha = fecha,
            seleccionado = actual,
            onDismiss = { editandoDia = null },
            onSelect = { tipo ->
                onSetDay(fecha.toEpochDay(), tipo)
                editandoDia = null
            },
            onClear = {
                onClearDay(fecha.toEpochDay())
                editandoDia = null
            },
        )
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
}

@Composable
private fun DayPlanCard(
    fecha: LocalDate,
    tipo: WorkoutType?,
    esHoy: Boolean,
    onClick: () -> Unit,
) {
    val color = tipo?.let(::workoutColor) ?: TrenoMuted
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
        Box(
            modifier = Modifier
                .size(8.dp)
                .clip(CircleShape)
                .background(color),
        )
        Spacer(Modifier.width(10.dp))
        Column(Modifier.weight(1f)) {
            Text(
                text = tipo?.label ?: "Sin planificar",
                color = if (tipo == null) TrenoMuted else TrenoText,
                fontWeight = FontWeight.SemiBold,
            )
            Text(
                text = when (tipo) {
                    null -> "Toca para asignar entrenamiento o descanso"
                    WorkoutType.DESCANSO -> "Descanso · no rompe la racha"
                    else -> "Entrenamiento planificado"
                },
                color = TrenoMuted,
                fontSize = 12.sp,
            )
        }
        Icon(Icons.Rounded.ChevronRight, contentDescription = null, tint = TrenoMuted)
    }
}

@Composable
private fun TypePickerDialog(
    fecha: LocalDate,
    seleccionado: WorkoutType?,
    onDismiss: () -> Unit,
    onSelect: (WorkoutType) -> Unit,
    onClear: () -> Unit,
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = TrenoSurface,
        title = {
            Column {
                Text("Planificar día", color = TrenoText, fontWeight = FontWeight.Bold)
                Text(
                    fecha.dayOfWeek.getDisplayName(TextStyle.FULL, esLocale).replaceFirstChar { it.uppercase(esLocale) } +
                        " ${fecha.dayOfMonth}",
                    color = TrenoMuted,
                    fontSize = 13.sp,
                )
            }
        },
        text = {
            Column(modifier = Modifier.verticalScroll(rememberScrollState())) {
                WorkoutType.entries.forEach { tipo ->
                    val selected = tipo == seleccionado
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .background(if (selected) workoutColor(tipo).copy(alpha = 0.16f) else Color.Transparent)
                            .clickable { onSelect(tipo) }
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
            }
        },
        confirmButton = {
            if (seleccionado != null) {
                TextButton(onClick = onClear) {
                    Text("Quitar plan", color = Amber)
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
private fun EventRow(evento: UnexpectedEventEntity, onDelete: () -> Unit) {
    val inicio = LocalDate.ofEpochDay(evento.fechaInicio)
    val fin = LocalDate.ofEpochDay(evento.fechaFin)
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(TrenoSurface)
            .border(1.dp, TrenoBorder, RoundedCornerShape(16.dp))
            .padding(horizontal = 14.dp, vertical = 12.dp),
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
                    "Estos días quedan protegidos: no cuentan como sesión ni rompen la racha.",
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

private fun workoutColor(tipo: WorkoutType): Color = when (tipo) {
    WorkoutType.PECHO,
    WorkoutType.ESPALDA,
    WorkoutType.PIERNAS,
    WorkoutType.HOMBROS,
    WorkoutType.BRAZOS,
    WorkoutType.CUERPO_COMPLETO,
    -> StrengthEnd

    WorkoutType.CORE,
    WorkoutType.MOVILIDAD,
    -> FocusEnd

    WorkoutType.CARDIO -> CardioEnd
    WorkoutType.DESCANSO -> TrenoMuted
}

private fun rangoSemana(weekStart: LocalDate): String {
    val fin = weekStart.plusDays(6)
    return "${weekStart.format(rangoFormatter)} – ${fin.format(rangoFormatter)}"
}

private fun rangoTexto(inicio: LocalDate, fin: LocalDate): String =
    if (inicio == fin) {
        "${inicio.dayOfWeek.getDisplayName(TextStyle.SHORT, esLocale).replaceFirstChar { it.uppercase(esLocale) }} ${inicio.dayOfMonth} ${inicio.format(DateTimeFormatter.ofPattern("MMM", esLocale))}"
    } else {
        "${inicio.format(rangoFormatter)} – ${fin.format(rangoFormatter)}"
    }
