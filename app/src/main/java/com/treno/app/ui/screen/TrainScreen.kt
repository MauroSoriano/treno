package com.treno.app.ui.screen

import android.Manifest
import android.content.pm.PackageManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Notes
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Flag
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.KeyboardArrowUp
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material.icons.rounded.MicOff
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import com.treno.app.data.entity.ExerciseEntity
import com.treno.app.data.entity.SessionEntity
import com.treno.app.data.entity.SessionExerciseEntity
import com.treno.app.data.entity.SetEntryEntity
import com.treno.app.data.entity.TypeExerciseEntity
import com.treno.app.data.library.filterExercises
import com.treno.app.data.library.normalizeSearch
import com.treno.app.data.model.IntensidadCardio
import com.treno.app.data.model.SensacionEntrenamiento
import com.treno.app.data.model.WeightUnit
import com.treno.app.data.model.WorkoutType
import com.treno.app.data.model.displayLabel
import com.treno.app.data.progress.averageSessionMinutesOrFallback
import com.treno.app.data.progress.recomendacionPorSensacion
import com.treno.app.data.reminder.ReminderScheduler
import com.treno.app.data.session.SetInput
import com.treno.app.data.session.duracionSegundosEfectivos
import com.treno.app.data.session.esCardio
import com.treno.app.data.session.esResistenciaPorTiempo
import com.treno.app.data.session.exercisesWithSets
import com.treno.app.data.session.formatCronometro
import com.treno.app.data.session.formatDuracion
import com.treno.app.data.session.formatElapsed
import com.treno.app.data.session.formatRest
import com.treno.app.data.session.formatVolume
import com.treno.app.data.session.formatWeight
import com.treno.app.data.session.isTimeBased
import com.treno.app.data.session.parseWeightInput
import com.treno.app.data.session.planSessionExercises
import com.treno.app.data.session.restElapsedSeconds
import com.treno.app.data.session.resumenTimeBased
import com.treno.app.data.session.sessionVolumeKg
import com.treno.app.data.session.weightInputValue
import com.treno.app.data.voice.VOICE_HELP_IDLE
import com.treno.app.data.voice.VOICE_HELP_IN_SESSION
import com.treno.app.data.voice.VoiceCommand
import com.treno.app.data.voice.parseVoiceCommands
import com.treno.app.ui.components.ExerciseThumb
import com.treno.app.ui.components.EditSetDialog
import com.treno.app.ui.components.ExerciseThumbByName
import com.treno.app.ui.components.IntensitySelector
import com.treno.app.ui.components.SessionDetailDialog
import com.treno.app.ui.components.WeightUnitToggle
import com.treno.app.ui.components.intensidadColor
import com.treno.app.ui.theme.Amber
import com.treno.app.ui.theme.BrandGreen
import com.treno.app.ui.theme.Danger
import com.treno.app.ui.theme.Good
import com.treno.app.ui.theme.TrenoBg
import com.treno.app.ui.theme.TrenoBorder
import com.treno.app.ui.theme.TrenoBorderStrong
import com.treno.app.ui.theme.TrenoMuted
import com.treno.app.ui.theme.TrenoSurface
import com.treno.app.ui.theme.TrenoSurface2
import com.treno.app.ui.theme.TrenoSurface3
import com.treno.app.ui.theme.TrenoText
import com.treno.app.ui.theme.workoutColor
import com.treno.app.ui.voice.rememberVoiceController
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale
import kotlin.math.ceil
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

private val TIPOS_ENTRENAMIENTO: List<WorkoutType> =
    WorkoutType.entries.filter { it != WorkoutType.DESCANSO }

private val REST_OPTIONS = listOf(60, 90, 120, 150, 180)

@Composable
fun TrainScreen(
    activeSession: SessionEntity?,
    sessionExercises: List<SessionExerciseEntity>,
    activeSets: List<SetEntryEntity>,
    allSets: List<SetEntryEntity>,
    allSessionExercises: List<SessionExerciseEntity>,
    sessions: List<SessionEntity>,
    exercises: List<ExerciseEntity>,
    typeExercises: List<TypeExerciseEntity>,
    todayTypes: List<WorkoutType>,
    todayPlanDayId: Long?,
    weightUnit: WeightUnit,
    onRequestStart: (List<WorkoutType>, Long?) -> Unit,
    onStartByVoice: (List<WorkoutType>, Long?) -> Unit = { _, _ -> },
    onAddSessionExercise: (Long, Long) -> Unit,
    onRemoveSessionExercise: (Long) -> Unit,
    onUpdateNotes: (Long, String) -> Unit,
    onSetRest: (Long, Int) -> Unit,
    onExtendRest: (Long) -> Unit,
    onSkipRest: (Long) -> Unit,
    onRegisterSet: (Long, SetInput) -> Unit,
    onUpdateSet: (Long, SetInput) -> Unit,
    onDeleteSet: (Long) -> Unit,
    onMoveSet: (Long, Int) -> Unit,
    onFinishSession: (Long, Boolean, String, SensacionEntrenamiento?) -> Unit,
    onDiscardSession: (Long) -> Unit,
    onDeleteSession: (Long) -> Unit = {},
    avisoDescanso: Boolean = true,
    assistantCommand: String? = null,
    onAssistantCommandHandled: () -> Unit = {},
    modifier: Modifier = Modifier,
) {
    val promedioMinutos = remember(sessions) { averageSessionMinutesOrFallback(sessions) }
    if (activeSession == null) {
        TrainIdleContent(
            sessions = sessions,
            allSets = allSets,
            allSessionExercises = allSessionExercises,
            exercises = exercises,
            typeExercises = typeExercises,
            todayTypes = todayTypes,
            todayPlanDayId = todayPlanDayId,
            weightUnit = weightUnit,
            onRequestStart = onRequestStart,
            onStartByVoice = onStartByVoice,
            onUpdateSet = onUpdateSet,
            onDeleteSet = onDeleteSet,
            onDeleteSession = onDeleteSession,
            modifier = modifier,
        )
    } else {
        LiveSessionContent(
            session = activeSession,
            sessionExercises = sessionExercises,
            activeSets = activeSets,
            exercises = exercises,
            weightUnit = weightUnit,
            onAddSessionExercise = onAddSessionExercise,
            onRemoveSessionExercise = onRemoveSessionExercise,
            onUpdateNotes = onUpdateNotes,
            onSetRest = onSetRest,
            onExtendRest = onExtendRest,
            onSkipRest = onSkipRest,
            onRegisterSet = onRegisterSet,
            onUpdateSet = onUpdateSet,
            onDeleteSet = onDeleteSet,
            onMoveSet = onMoveSet,
            onFinishSession = onFinishSession,
            onDiscardSession = onDiscardSession,
            avisoDescanso = avisoDescanso,
            promedioMinutos = promedioMinutos,
            assistantCommand = assistantCommand,
            onAssistantCommandHandled = onAssistantCommandHandled,
            modifier = modifier,
        )
    }
}

@Composable
private fun TrainIdleContent(
    sessions: List<SessionEntity>,
    allSets: List<SetEntryEntity>,
    allSessionExercises: List<SessionExerciseEntity>,
    exercises: List<ExerciseEntity>,
    typeExercises: List<TypeExerciseEntity>,
    todayTypes: List<WorkoutType>,
    todayPlanDayId: Long?,
    weightUnit: WeightUnit,
    onRequestStart: (List<WorkoutType>, Long?) -> Unit,
    onStartByVoice: (List<WorkoutType>, Long?) -> Unit,
    onUpdateSet: (Long, SetInput) -> Unit,
    onDeleteSet: (Long) -> Unit,
    onDeleteSession: (Long) -> Unit,
    modifier: Modifier = Modifier,
) {
    val esLocale = remember { Locale.forLanguageTag("es-ES") }
    val context = LocalContext.current
    var detalle by remember { mutableStateOf<SessionEntity?>(null) }
    var editarSerie by remember { mutableStateOf<SetEntryEntity?>(null) }
    var editarSerieTimeBased by remember { mutableStateOf(false) }
    var editarSerieEsCardio by remember { mutableStateOf(false) }
    val ejerciciosPorSesion = remember(allSessionExercises) { allSessionExercises.groupBy { it.sessionId } }
    val tiposHoy = todayTypes.filter { it != WorkoutType.DESCANSO }
    val esDescanso = WorkoutType.DESCANSO in todayTypes
    val ejerciciosHoy = remember(exercises, typeExercises, tiposHoy) {
        planSessionExercises(exercises, typeExercises, tiposHoy)
    }
    val historial = remember(sessions) {
        sessions.filter { it.finMillis != null }.take(6)
    }
    val setsPorSesion = remember(allSets) { allSets.groupBy { it.sessionId } }

    var vozFeedback by remember { mutableStateOf<String?>(null) }
    val voz = rememberVoiceController(
        onResult = { texto ->
            val comandos = parseVoiceCommands(texto, weightUnit, inSession = false)
            val inicio = comandos.filterIsInstance<VoiceCommand.StartWorkout>().firstOrNull()
            when {
                inicio != null -> {
                    val tipos = inicio.tipos.ifEmpty { tiposHoy }
                    if (tipos.isEmpty()) {
                        vozFeedback = "Hoy toca descanso. Di por ejemplo «empezar entrenamiento piernas»."
                    } else {
                        onStartByVoice(tipos, if (inicio.tipos.isEmpty()) todayPlanDayId else null)
                        vozFeedback = "¡Vamos! Entrenamiento de ${tipos.displayLabel()}."
                    }
                }
                comandos.any { it is VoiceCommand.Help } -> vozFeedback = VOICE_HELP_IDLE
                else -> vozFeedback = "No te he entendido. $VOICE_HELP_IDLE"
            }
        },
        onFeedback = { vozFeedback = it },
    )
    val permisoMicro = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { concedido ->
        if (concedido) {
            voz.start()
        } else {
            vozFeedback = "Sin permiso de micrófono no puedo escucharte. Actívalo en los ajustes del sistema."
        }
    }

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
                    "ENTRENAR",
                    color = BrandGreen,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.SemiBold,
                    letterSpacing = 1.6.sp,
                )
                Spacer(Modifier.height(2.dp))
                Text("Tu sesión", color = TrenoText, fontSize = 28.sp, fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(4.dp))
                Text(
                    "Registra peso, series y repeticiones. Todo queda en este dispositivo.",
                    color = TrenoMuted,
                    fontSize = 12.sp,
                    lineHeight = 17.sp,
                )
            }
        }

        item {
            TodayWorkoutCard(
                tiposHoy = tiposHoy,
                esDescanso = esDescanso,
                ejerciciosCount = ejerciciosHoy.size,
                esLocale = esLocale,
                onStart = { onRequestStart(tiposHoy, todayPlanDayId) },
            )
        }

        item {
            VoiceStartCard(
                listening = voz.listening,
                feedback = vozFeedback
                    ?: if (voz.listening) {
                        "Escuchando… Di «empezar entrenamiento» o «empezar entrenamiento piernas»."
                    } else {
                        null
                    },
                onClick = {
                    if (voz.listening) {
                        voz.stopAll()
                    } else if (
                        ContextCompat.checkSelfPermission(context, Manifest.permission.RECORD_AUDIO) ==
                        PackageManager.PERMISSION_GRANTED
                    ) {
                        voz.start()
                    } else {
                        permisoMicro.launch(Manifest.permission.RECORD_AUDIO)
                    }
                },
            )
        }

        item {
            QuickStartCard(onStart = { onRequestStart(listOf(it), null) })
        }

        if (historial.isNotEmpty()) {
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Icon(
                        Icons.Rounded.History,
                        contentDescription = null,
                        tint = TrenoMuted,
                        modifier = Modifier.size(14.dp),
                    )
                    Spacer(Modifier.width(6.dp))
                    Text(
                        "ÚLTIMAS SESIONES",
                        color = TrenoMuted,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.SemiBold,
                        letterSpacing = 1.4.sp,
                    )
                }
            }
            items(historial, key = { it.id }) { session ->
                SessionHistoryCard(
                    session = session,
                    sets = setsPorSesion[session.id].orEmpty(),
                    unit = weightUnit,
                    esLocale = esLocale,
                    onClick = { detalle = session },
                )
            }
        }
    }

    detalle?.let { session ->
        SessionDetailDialog(
            session = session,
            sessionExercises = ejerciciosPorSesion[session.id].orEmpty(),
            sets = setsPorSesion[session.id].orEmpty(),
            unit = weightUnit,
            onDismiss = { detalle = null },
            onEditSet = { set, timeBased, esCardio ->
                editarSerieTimeBased = timeBased
                editarSerieEsCardio = esCardio
                editarSerie = set
            },
            onDeleteSession = {
                onDeleteSession(session.id)
                detalle = null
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
}

@Composable
private fun TodayWorkoutCard(
    tiposHoy: List<WorkoutType>,
    esDescanso: Boolean,
    ejerciciosCount: Int,
    esLocale: Locale,
    onStart: () -> Unit,
) {
    val shape = RoundedCornerShape(20.dp)
    val fecha = remember(esLocale) {
        val texto = DateTimeFormatter.ofPattern("EEEE d MMM", esLocale).format(LocalDate.now())
        texto.replaceFirstChar { if (it.isLowerCase()) it.titlecase(esLocale) else it.toString() }
    }
    Surface(
        color = TrenoSurface,
        shape = shape,
        modifier = Modifier
            .fillMaxWidth()
            .border(
                1.dp,
                if (tiposHoy.isNotEmpty()) BrandGreen.copy(alpha = 0.45f) else TrenoBorder,
                shape,
            ),
    ) {
        Column(Modifier.padding(18.dp)) {
            Text(
                "HOY · ${fecha.uppercase(esLocale)}",
                color = TrenoMuted,
                fontSize = 10.sp,
                fontWeight = FontWeight.SemiBold,
                letterSpacing = 1.4.sp,
            )
            Spacer(Modifier.height(6.dp))
            Text(
                text = when {
                    tiposHoy.isNotEmpty() -> tiposHoy.displayLabel()
                    esDescanso -> "Descanso"
                    else -> "Sin planificar"
                },
                color = TrenoText,
                fontSize = 24.sp,
                fontWeight = FontWeight.Bold,
            )
            Spacer(Modifier.height(4.dp))
            Text(
                text = when {
                    tiposHoy.isNotEmpty() -> if (ejerciciosCount == 1) {
                        "1 ejercicio preparado para la sesión"
                    } else {
                        "$ejerciciosCount ejercicios preparados para la sesión"
                    }
                    esDescanso -> "Descanso planificado · la racha sigue. Si te apetece moverte, elige un entreno rápido."
                    else -> "No tienes entrenamiento asignado para hoy. Elige un entreno rápido o Planifícalo en Plan."
                },
                color = TrenoMuted,
                fontSize = 12.sp,
                lineHeight = 17.sp,
            )
            if (tiposHoy.isNotEmpty()) {
                Spacer(Modifier.height(16.dp))
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(14.dp))
                        .background(Brush.horizontalGradient(listOf(BrandGreen, Color(0xFF8FCF52))))
                        .clickable(onClick = onStart)
                        .padding(horizontal = 16.dp, vertical = 14.dp),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Icon(
                        Icons.Rounded.PlayArrow,
                        contentDescription = null,
                        tint = Color(0xFF182108),
                        modifier = Modifier.size(20.dp),
                    )
                    Spacer(Modifier.width(8.dp))
                    Text(
                        "Empezar entrenamiento",
                        color = Color(0xFF182108),
                        fontWeight = FontWeight.SemiBold,
                    )
                }
            }
        }
    }
}

@Composable
private fun VoiceStartCard(
    listening: Boolean,
    feedback: String?,
    onClick: () -> Unit,
) {
    val shape = RoundedCornerShape(16.dp)
    Surface(
        color = TrenoSurface,
        shape = shape,
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, if (listening) BrandGreen.copy(alpha = 0.5f) else TrenoBorder, shape),
    ) {
        Column(Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(999.dp))
                    .clickable(onClick = onClick),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Box(
                    modifier = Modifier
                        .size(38.dp)
                        .clip(CircleShape)
                        .background(if (listening) BrandGreen else BrandGreen.copy(alpha = 0.15f)),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        Icons.Rounded.Mic,
                        contentDescription = if (listening) "Detener voz" else "Iniciar por voz",
                        tint = if (listening) Color(0xFF182108) else BrandGreen,
                        modifier = Modifier.size(19.dp),
                    )
                }
                Spacer(Modifier.width(10.dp))
                Column(Modifier.weight(1f)) {
                    Text(
                        text = if (listening) "Escuchando…" else "Iniciar con la voz",
                        color = TrenoText,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.SemiBold,
                    )
                    Text(
                        "Di «empezar entrenamiento» o «empezar entrenamiento piernas»",
                        color = TrenoMuted,
                        fontSize = 11.sp,
                        lineHeight = 15.sp,
                    )
                }
            }
            if (feedback != null) {
                Spacer(Modifier.height(8.dp))
                Text(feedback, color = TrenoMuted, fontSize = 11.sp, lineHeight = 15.sp)
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun QuickStartCard(onStart: (WorkoutType) -> Unit) {
    val shape = RoundedCornerShape(18.dp)
    Surface(
        color = TrenoSurface,
        shape = shape,
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, TrenoBorder, shape),
    ) {
        Column(Modifier.padding(16.dp)) {
            Text(
                "ENTRENAMIENTO RÁPIDO",
                color = TrenoMuted,
                fontSize = 10.sp,
                fontWeight = FontWeight.SemiBold,
                letterSpacing = 1.4.sp,
            )
            Spacer(Modifier.height(4.dp))
            Text(
                "Empieza sin planificar. La sesión se guarda en tu historial igualmente.",
                color = TrenoMuted,
                fontSize = 12.sp,
                lineHeight = 17.sp,
            )
            Spacer(Modifier.height(12.dp))
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                TIPOS_ENTRENAMIENTO.forEach { tipo ->
                    val pill = RoundedCornerShape(999.dp)
                    Row(
                        modifier = Modifier
                            .clip(pill)
                            .background(TrenoSurface2)
                            .border(1.dp, TrenoBorder, pill)
                            .clickable { onStart(tipo) }
                            .padding(horizontal = 12.dp, vertical = 9.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Box(
                            modifier = Modifier
                                .size(7.dp)
                                .clip(CircleShape)
                                .background(workoutColor(tipo)),
                        )
                        Spacer(Modifier.width(7.dp))
                        Text(tipo.label, color = TrenoText, fontSize = 13.sp)
                    }
                }
            }
        }
    }
}

@Composable
private fun SessionHistoryCard(
    session: SessionEntity,
    sets: List<SetEntryEntity>,
    unit: WeightUnit,
    esLocale: Locale,
    onClick: () -> Unit,
) {
    val fin = session.finMillis ?: return
    val tipos = session.tipos.ifEmpty { listOf(session.tipo) }
    val shape = RoundedCornerShape(16.dp)
    val volumen = remember(sets) { sessionVolumeKg(sets) }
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
                    .height(46.dp)
                    .clip(RoundedCornerShape(2.dp))
                    .background(workoutColor(tipos.first())),
            )
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        formatSessionDate(session.inicioMillis, esLocale),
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
                    tipos.displayLabel(),
                    color = TrenoMuted,
                    fontSize = 12.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Spacer(Modifier.height(2.dp))
                val series = if (sets.size == 1) "1 serie" else "${sets.size} series"
                val volumenTexto = if (volumen > 0.0) {
                    " · ${formatVolume(volumen, unit)} ${unit.label}"
                } else {
                    ""
                }
                Text(
                    "$series$volumenTexto",
                    color = TrenoMuted,
                    fontSize = 11.sp,
                )
                if (session.notas.isNotBlank()) {
                    Spacer(Modifier.height(3.dp))
                    Text(
                        session.notas,
                        color = TrenoMuted,
                        fontSize = 11.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
                if (!session.completada) {
                    Spacer(Modifier.height(3.dp))
                    Text(
                        text = if (session.motivoIncompleta.isBlank()) "Incompleta" else "Incompleta · ${session.motivoIncompleta}",
                        color = Amber,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.SemiBold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
                session.sensacion?.let { sensacion ->
                    Spacer(Modifier.height(2.dp))
                    Text(
                        "Se sintió: ${sensacion.label}",
                        color = sensacionColor(sensacion),
                        fontSize = 11.sp,
                        fontWeight = FontWeight.SemiBold,
                    )
                }
                Spacer(Modifier.height(4.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        "Ver sesión",
                        color = BrandGreen,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold,
                    )
                    Icon(
                        Icons.Rounded.ChevronRight,
                        contentDescription = null,
                        tint = BrandGreen,
                        modifier = Modifier.size(15.dp),
                    )
                }
            }
        }
    }
}

@Composable
private fun LiveSessionContent(
    session: SessionEntity,
    sessionExercises: List<SessionExerciseEntity>,
    activeSets: List<SetEntryEntity>,
    exercises: List<ExerciseEntity>,
    weightUnit: WeightUnit,
    onAddSessionExercise: (Long, Long) -> Unit,
    onRemoveSessionExercise: (Long) -> Unit,
    onUpdateNotes: (Long, String) -> Unit,
    onSetRest: (Long, Int) -> Unit,
    onExtendRest: (Long) -> Unit,
    onSkipRest: (Long) -> Unit,
    onRegisterSet: (Long, SetInput) -> Unit,
    onUpdateSet: (Long, SetInput) -> Unit,
    onDeleteSet: (Long) -> Unit,
    onMoveSet: (Long, Int) -> Unit,
    onFinishSession: (Long, Boolean, String, SensacionEntrenamiento?) -> Unit,
    onDiscardSession: (Long) -> Unit,
    avisoDescanso: Boolean = true,
    promedioMinutos: Int = 90,
    assistantCommand: String? = null,
    onAssistantCommandHandled: () -> Unit = {},
    modifier: Modifier = Modifier,
) {
    var now by remember { mutableLongStateOf(System.currentTimeMillis()) }
    LaunchedEffect(session.id) {
        while (true) {
            now = System.currentTimeMillis()
            delay(1000)
        }
    }

    // Aviso al llegar al tiempo objetivo del descanso (cuenta ascendente): solo cuando se
    // cruza el objetivo estando en la app (no si la sesión se reabre mucho después).
    val context = LocalContext.current
    val descansosAvisados = remember(session.id) { mutableSetOf<String>() }
    LaunchedEffect(now) {
        if (!avisoDescanso) return@LaunchedEffect
        sessionExercises.forEach { ejercicio ->
            val inicio = ejercicio.descansoInicioMillis ?: return@forEach
            val objetivoMs = ejercicio.descansoSegundos * 1000L
            val transcurrido = now - inicio
            if (transcurrido >= objetivoMs &&
                transcurrido - objetivoMs in 0..2000L &&
                descansosAvisados.add("${ejercicio.id}_$inicio")
            ) {
                ReminderScheduler.notifyRestFinished(context, ejercicio.nombre)
            }
        }
    }

    var showFinish by remember { mutableStateOf(false) }
    var showDiscard by remember { mutableStateOf(false) }
    var showAdd by remember { mutableStateOf(false) }
    var editingSet by remember { mutableStateOf<SetEntryEntity?>(null) }
    var notesExercise by remember { mutableStateOf<SessionExerciseEntity?>(null) }
    var restExercise by remember { mutableStateOf<SessionExerciseEntity?>(null) }
    var removeExercise by remember { mutableStateOf<SessionExerciseEntity?>(null) }

    val tipos = session.tipos.ifEmpty { listOf(session.tipo) }
    val setsPorOrden = remember(activeSets) { activeSets.groupBy { it.orden } }
    val volumen = remember(activeSets) { sessionVolumeKg(activeSets) }
    val conSeries = remember(activeSets) { exercisesWithSets(activeSets) }
    val totalEjercicios = sessionExercises.size
    val progreso = if (totalEjercicios == 0) 0f else conSeries.toFloat() / totalEjercicios

    // ---- Voz: borradores compartidos con los campos y ejercicio activo ----
    val borradoresPeso = remember(session.id) { mutableStateMapOf<Long, String>() }
    val borradoresReps = remember(session.id) { mutableStateMapOf<Long, String>() }
    LaunchedEffect(activeSets, sessionExercises) {
        sessionExercises.forEach { ex ->
            val ultima = activeSets.lastOrNull { it.orden == ex.orden }
            if (ultima != null) {
                if (borradoresPeso[ex.id].isNullOrBlank() && ultima.pesoKg != null) {
                    borradoresPeso[ex.id] = weightInputValue(ultima.pesoKg, weightUnit)
                }
                val esCardioTiempo = ex.isTimeBased() && ex.esCardio()
                if (borradoresReps[ex.id].isNullOrBlank() && ultima.reps != null && !esCardioTiempo) {
                    borradoresReps[ex.id] = ultima.reps.toString()
                }
            }
        }
    }
    var ejercicioActivoId by remember(session.id) { mutableStateOf<Long?>(null) }
    var vozFeedback by remember { mutableStateOf<String?>(null) }
    val listState = rememberLazyListState()
    val scope = rememberCoroutineScope()
    val voiceContext = LocalContext.current

    fun activoActual(): SessionExerciseEntity? {
        ejercicioActivoId?.let { id -> sessionExercises.firstOrNull { it.id == id }?.let { return it } }
        return sessionExercises.firstOrNull { ex ->
            activeSets.none { it.orden == ex.orden && !it.calentamiento }
        } ?: sessionExercises.firstOrNull()
    }

    fun activarEjercicio(indice: Int): String {
        if (sessionExercises.isEmpty()) return "La sesión no tiene ejercicios."
        val i = indice.coerceIn(0, sessionExercises.lastIndex)
        val ex = sessionExercises[i]
        ejercicioActivoId = ex.id
        scope.launch {
            runCatching { listState.animateScrollToItem(2 + i) }
        }
        return "Ejercicio activo: ${ex.nombre} (${i + 1}/$totalEjercicios)."
    }

    fun manejarVoz(texto: String) {
        val comandos = parseVoiceCommands(texto, weightUnit, inSession = true)
        val mensajes = mutableListOf<String>()
        comandos.forEach { cmd ->
            val activo = activoActual()
            when (cmd) {
                is VoiceCommand.StartWorkout -> mensajes += "Ya estás entrenando."
                is VoiceCommand.SetWeight -> {
                    if (activo == null) {
                        mensajes += "No hay ejercicios en la sesión."
                    } else if (activo.isTimeBased()) {
                        mensajes += "${activo.nombre} va por tiempo; di los minutos."
                    } else {
                        ejercicioActivoId = activo.id
                        borradoresPeso[activo.id] = weightInputValue(cmd.pesoKg, weightUnit)
                        mensajes += "Peso ${formatWeight(cmd.pesoKg, weightUnit)} ${weightUnit.label} en ${activo.nombre}."
                    }
                }
                VoiceCommand.Bodyweight -> {
                    if (activo != null) {
                        ejercicioActivoId = activo.id
                        borradoresPeso[activo.id] = ""
                        mensajes += "Sin peso en ${activo.nombre}."
                    }
                }
                is VoiceCommand.SetReps -> {
                    if (activo == null) {
                        mensajes += "No hay ejercicios en la sesión."
                    } else {
                        ejercicioActivoId = activo.id
                        borradoresReps[activo.id] = cmd.reps.toString()
                        mensajes += if (activo.isTimeBased()) {
                            "${cmd.reps} min en ${activo.nombre}."
                        } else {
                            "${cmd.reps} repeticiones en ${activo.nombre}."
                        }
                    }
                }
                VoiceCommand.CompleteSet -> {
                    if (activo == null) {
                        mensajes += "No hay ejercicios en la sesión."
                    } else {
                        val timeBased = activo.isTimeBased()
                        val reps = borradoresReps[activo.id]?.trim()?.toIntOrNull()?.takeIf { it > 0 }
                        val pesoTexto = borradoresPeso[activo.id].orEmpty()
                        val pesoKg = when {
                            timeBased -> null
                            pesoTexto.isBlank() -> null
                            else -> parseWeightInput(pesoTexto, weightUnit)
                        }
                        when {
                            reps == null -> mensajes += if (timeBased) {
                                "Di primero los minutos, por ejemplo «veinte minutos»."
                            } else {
                                "Di primero las repeticiones, por ejemplo «diez repeticiones»."
                            }
                            !timeBased && pesoTexto.isNotBlank() && pesoKg == null ->
                                mensajes += "No entiendo el peso. Di por ejemplo «peso 60»."
                            else -> {
                                ejercicioActivoId = activo.id
                                onRegisterSet(
                                    activo.id,
                                    SetInput(
                                        pesoKg = pesoKg,
                                        unidad = weightUnit,
                                        reps = reps,
                                        intensidad = null,
                                        duracionSegundos = if (timeBased) reps * 60 else null,
                                    ),
                                )
                                val resumen = if (timeBased) {
                                    "$reps min"
                                } else {
                                    val p = pesoKg?.let { "${formatWeight(it, weightUnit)} ${weightUnit.label}" } ?: "sin peso"
                                    "$p × $reps reps"
                                }
                                mensajes += "Serie registrada en ${activo.nombre}: $resumen. Descanso iniciado."
                            }
                        }
                    }
                }
                VoiceCommand.SkipRest -> {
                    val conDescanso = sessionExercises.firstOrNull { it.id == activo?.id && it.descansoInicioMillis != null }
                        ?: sessionExercises.firstOrNull { it.descansoInicioMillis != null }
                    if (conDescanso == null) {
                        mensajes += "No hay descanso activo."
                    } else {
                        onSkipRest(conDescanso.id)
                        mensajes += "Descanso saltado."
                    }
                }
                VoiceCommand.ExtendRest -> {
                    val conDescanso = sessionExercises.firstOrNull { it.id == activo?.id && it.descansoInicioMillis != null }
                        ?: sessionExercises.firstOrNull { it.descansoInicioMillis != null }
                    if (conDescanso == null) {
                        mensajes += "No hay descanso activo."
                    } else {
                        onExtendRest(conDescanso.id)
                        mensajes += "+15 s de descanso."
                    }
                }
                is VoiceCommand.SetRest -> {
                    if (activo == null) {
                        mensajes += "No hay ejercicios en la sesión."
                    } else {
                        ejercicioActivoId = activo.id
                        onSetRest(activo.id, cmd.segundos)
                        mensajes += "Descanso de ${cmd.segundos} s para ${activo.nombre}."
                    }
                }
                VoiceCommand.NextExercise -> {
                    val actual = sessionExercises.indexOfFirst { it.id == activo?.id }
                    if (actual >= sessionExercises.lastIndex) {
                        mensajes += if (sessionExercises.isEmpty()) "La sesión no tiene ejercicios." else "Ya estás en el último ejercicio (${activo?.nombre})."
                    } else {
                        mensajes += activarEjercicio(actual + 1)
                    }
                }
                VoiceCommand.PreviousExercise -> {
                    val actual = sessionExercises.indexOfFirst { it.id == activo?.id }
                    if (actual <= 0) {
                        mensajes += "Ya estás en el primer ejercicio."
                    } else {
                        mensajes += activarEjercicio(actual - 1)
                    }
                }
                is VoiceCommand.SelectExercise -> {
                    val indice = cmd.numero - 1
                    if (indice in sessionExercises.indices) {
                        mensajes += activarEjercicio(indice)
                    } else {
                        mensajes += "Solo hay $totalEjercicios ejercicios en la sesión."
                    }
                }
                is VoiceCommand.AddExercise -> {
                    val buscado = normalizeSearch(cmd.nombre)
                    val candidato = exercises.firstOrNull {
                        val n = normalizeSearch(it.nombre)
                        n.contains(buscado) || buscado.contains(n)
                    }
                    when {
                        candidato == null -> mensajes += "No encontré «${cmd.nombre}» en tu biblioteca."
                        sessionExercises.any { it.exerciseId == candidato.id } ->
                            mensajes += "«${candidato.nombre}» ya está en la sesión."
                        else -> {
                            onAddSessionExercise(session.id, candidato.id)
                            mensajes += "Añadido: ${candidato.nombre}."
                        }
                    }
                }
                VoiceCommand.FinishWorkout -> {
                    showFinish = true
                    mensajes += "Abrí el resumen: pulsa Finalizar para terminar o Seguir para continuar."
                }
                VoiceCommand.AskStatus -> {
                    val textoSeries = if (activeSets.size == 1) "1 serie" else "${activeSets.size} series"
                    mensajes += "Llevas $textoSeries, ${formatVolume(volumen, weightUnit)} ${weightUnit.label} y $conSeries de $totalEjercicios ejercicios."
                }
                VoiceCommand.Help -> mensajes += VOICE_HELP_IN_SESSION
                is VoiceCommand.Unknown -> mensajes += "No te he entendido. Di «ayuda» para ver los comandos."
            }
        }
        vozFeedback = mensajes.lastOrNull() ?: "Hecho."
    }

    val voz = rememberVoiceController(
        onResult = { texto -> manejarVoz(texto) },
        onFeedback = { vozFeedback = it },
    )
    val permisoMicro = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { concedido ->
        if (concedido) {
            ejercicioActivoId = activoActual()?.id
            voz.start()
        } else {
            vozFeedback = "Sin permiso de micrófono no puedo escucharte. Actívalo en los ajustes del sistema."
        }
    }

    // Orden llegada desde el Asistente de Google / deep link: se ejecuta igual que si se
    // hubiera dicho por el micrófono de la app (misma lógica de manejarVoz).
    LaunchedEffect(assistantCommand, session.id) {
        val texto = assistantCommand
        if (!texto.isNullOrBlank()) {
            manejarVoz(texto)
            onAssistantCommandHandled()
        }
    }

    Box(modifier = modifier.fillMaxSize().background(TrenoBg)) {
        LazyColumn(
            state = listState,
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 14.dp, bottom = 190.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
        item {
            LiveHeader(
                inicioMillis = session.inicioMillis,
                nowMillis = now,
                tipos = tipos,
                onFinish = { showFinish = true },
            )
        }

        item {
            LiveSummary(
                series = activeSets.size,
                volumeKg = volumen,
                unit = weightUnit,
                conSeries = conSeries,
                totalEjercicios = totalEjercicios,
                progreso = progreso,
            )
        }

        val minutosTranscurridos = ((now - session.inicioMillis).coerceAtLeast(0L) / 60_000L).toInt()
        if (minutosTranscurridos > promedioMinutos) {
            item {
                val shape = RoundedCornerShape(14.dp)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(shape)
                        .background(Danger.copy(alpha = 0.12f))
                        .border(1.dp, Danger.copy(alpha = 0.55f), shape)
                        .padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Icon(
                        Icons.Rounded.Timer,
                        contentDescription = null,
                        tint = Danger,
                        modifier = Modifier.size(20.dp),
                    )
                    Spacer(Modifier.width(10.dp))
                    Column {
                        Text(
                            "¿Sigues entrenando?",
                            color = Danger,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold,
                        )
                        Text(
                            "Llevas $minutosTranscurridos min, más que tu promedio ($promedioMinutos min). Finaliza la sesión si ya acabaste para no registrar tiempo de más.",
                            color = TrenoText,
                            fontSize = 11.sp,
                            lineHeight = 15.sp,
                        )
                    }
                }
            }
        }

        if (sessionExercises.isEmpty()) {
            item {
                val shape = RoundedCornerShape(16.dp)
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(shape)
                        .background(TrenoSurface)
                        .border(1.dp, TrenoBorder, shape)
                        .padding(16.dp),
                ) {
                    Text("Esta sesión no tiene ejercicios", color = TrenoText, fontWeight = FontWeight.SemiBold)
                    Spacer(Modifier.height(4.dp))
                    Text(
                        "Añade ejercicios de tu biblioteca para empezar a registrar series.",
                        color = TrenoMuted,
                        fontSize = 12.sp,
                        lineHeight = 17.sp,
                    )
                }
            }
        } else {
            items(sessionExercises, key = { it.id }) { sessionExercise ->
                val sets = setsPorOrden[sessionExercise.orden].orEmpty()
                val esActivo = (voz.listening || ejercicioActivoId != null) &&
                    activoActual()?.id == sessionExercise.id
                SessionExerciseCard(
                    sessionExercise = sessionExercise,
                    sets = sets,
                    unit = weightUnit,
                    nowMillis = now,
                    peso = borradoresPeso[sessionExercise.id].orEmpty(),
                    reps = borradoresReps[sessionExercise.id].orEmpty(),
                    onPesoChange = { borradoresPeso[sessionExercise.id] = it },
                    onRepsChange = { borradoresReps[sessionExercise.id] = it },
                    esActivoVoz = esActivo,
                    onOpenNotes = { notesExercise = sessionExercise },
                    onOpenRest = { restExercise = sessionExercise },
                    onExtendRest = { onExtendRest(sessionExercise.id) },
                    onSkipRest = { onSkipRest(sessionExercise.id) },
                    onRegisterSet = { input ->
                        onRegisterSet(sessionExercise.id, input)
                        // En cardio, tras registrar un tramo se limpia el tiempo para escribir
                        // el siguiente con otra intensidad sin borrar a mano.
                        if (sessionExercise.isTimeBased() && sessionExercise.esCardio()) {
                            borradoresReps[sessionExercise.id] = ""
                        }
                    },
                    onEditSet = { editingSet = it },
                    onRemove = { removeExercise = sessionExercise },
                )
            }
        }

        item {
            SecondaryActionButton(
                text = "Añadir ejercicio",
                icon = Icons.Rounded.Add,
                onClick = { showAdd = true },
            )
        }

        item {
            PrimaryActionButton(
                text = "Finalizar sesión",
                icon = Icons.Rounded.Flag,
                onClick = { showFinish = true },
            )
        }
        }

        // Control de voz flotante: cada toque escucha una sola orden y luego se apaga.
        Column(
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(end = 16.dp, bottom = 12.dp),
            horizontalAlignment = Alignment.End,
        ) {
            val textoVoz = if (voz.listening) "Escuchando… di tu orden (una frase)" else vozFeedback
            if (textoVoz != null) {
                val bubble = RoundedCornerShape(14.dp)
                Box(
                    modifier = Modifier
                        .widthIn(max = 290.dp)
                        .padding(bottom = 8.dp)
                        .clip(bubble)
                        .background(TrenoSurface)
                        .border(1.dp, TrenoBorder, bubble)
                        .padding(horizontal = 12.dp, vertical = 9.dp),
                ) {
                    Text(textoVoz, color = TrenoText, fontSize = 11.sp, lineHeight = 15.sp)
                }
            }
            Box(
                modifier = Modifier
                    .size(58.dp)
                    .clip(CircleShape)
                    .background(if (voz.listening) BrandGreen else TrenoSurface)
                    .border(1.5.dp, if (voz.listening) BrandGreen else TrenoBorderStrong, CircleShape)
                    .clickable {
                        if (voz.listening) {
                            voz.stopAll()
                        } else if (
                            ContextCompat.checkSelfPermission(voiceContext, Manifest.permission.RECORD_AUDIO) ==
                            PackageManager.PERMISSION_GRANTED
                        ) {
                            ejercicioActivoId = activoActual()?.id
                            voz.start()
                        } else {
                            permisoMicro.launch(Manifest.permission.RECORD_AUDIO)
                        }
                    },
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = if (voz.listening) Icons.Rounded.MicOff else Icons.Rounded.Mic,
                    contentDescription = if (voz.listening) "Detener voz" else "Hablar con Treno",
                    tint = if (voz.listening) Color(0xFF182108) else BrandGreen,
                    modifier = Modifier.size(26.dp),
                )
            }
            Spacer(Modifier.height(4.dp))
            val chip = RoundedCornerShape(999.dp)
            Box(
                modifier = Modifier
                    .clip(chip)
                    .background(TrenoSurface.copy(alpha = 0.9f))
                    .border(1.dp, TrenoBorder, chip)
                    .padding(horizontal = 8.dp, vertical = 3.dp),
            ) {
                Text(
                    text = if (voz.listening) "Toca para parar" else "Toca para hablar",
                    color = TrenoMuted,
                    fontSize = 9.sp,
                    fontWeight = FontWeight.SemiBold,
                )
            }
        }
    }

    if (showAdd) {
        AddSessionExerciseDialog(
            exercises = exercises,
            sessionTypes = tipos,
            addedIds = sessionExercises.mapNotNull { it.exerciseId }.toSet(),
            onAdd = { exerciseId -> onAddSessionExercise(session.id, exerciseId) },
            onDismiss = { showAdd = false },
        )
    }

    notesExercise?.let { ejercicio ->
        SessionNotesDialog(
            sessionExercise = ejercicio,
            onSave = { notas ->
                onUpdateNotes(ejercicio.id, notas)
                notesExercise = null
            },
            onDismiss = { notesExercise = null },
        )
    }

    restExercise?.let { ejercicio ->
        RestPickerDialog(
            sessionExercise = ejercicio,
            onSelect = { segundos ->
                onSetRest(ejercicio.id, segundos)
                restExercise = null
            },
            onDismiss = { restExercise = null },
        )
    }

    editingSet?.let { set ->
        val ejercicioEdicion = sessionExercises.firstOrNull { it.orden == set.orden }
        EditSetDialog(
            set = set,
            timeBased = ejercicioEdicion?.isTimeBased() ?: false,
            esCardio = ejercicioEdicion?.esCardio() ?: false,
            unit = weightUnit,
            onSave = { input ->
                onUpdateSet(set.id, input)
                editingSet = null
            },
            onDelete = {
                onDeleteSet(set.id)
                editingSet = null
            },
            onMove = { delta ->
                onMoveSet(set.id, delta)
                editingSet = null
            },
            onDismiss = { editingSet = null },
        )
    }

    removeExercise?.let { ejercicio ->
        ConfirmActionDialog(
            title = "Quitar ejercicio",
            message = "Se quitará «${ejercicio.nombre}» y sus series de esta sesión.",
            confirmText = "Quitar",
            onConfirm = {
                onRemoveSessionExercise(ejercicio.id)
                removeExercise = null
            },
            onDismiss = { removeExercise = null },
        )
    }

    if (showFinish) {
        FinishSessionDialog(
            session = session,
            sets = activeSets,
            exercisesCount = totalEjercicios,
            unit = weightUnit,
            onConfirm = { completada, motivo, sensacion ->
                onFinishSession(session.id, completada, motivo, sensacion)
                showFinish = false
            },
            onDiscardRequest = {
                showFinish = false
                showDiscard = true
            },
            onDismiss = { showFinish = false },
        )
    }

    if (showDiscard) {
        ConfirmActionDialog(
            title = "Descartar sesión",
            message = "Se borrarán todas las series registradas en esta sesión. Esta acción no se puede deshacer.",
            confirmText = "Descartar",
            onConfirm = {
                onDiscardSession(session.id)
                showDiscard = false
            },
            onDismiss = { showDiscard = false },
        )
    }
}

@Composable
private fun LiveHeader(
    inicioMillis: Long,
    nowMillis: Long,
    tipos: List<WorkoutType>,
    onFinish: () -> Unit,
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(Modifier.weight(1f)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(8.dp)
                        .clip(CircleShape)
                        .background(BrandGreen),
                )
                Spacer(Modifier.width(6.dp))
                Text(
                    "ENTRENANDO",
                    color = BrandGreen,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.SemiBold,
                    letterSpacing = 1.6.sp,
                )
            }
            Spacer(Modifier.height(4.dp))
            Text(
                formatElapsed(inicioMillis, nowMillis),
                color = TrenoText,
                fontSize = 32.sp,
                fontWeight = FontWeight.Bold,
            )
            Spacer(Modifier.height(2.dp))
            Text(
                tipos.displayLabel(),
                color = TrenoMuted,
                fontSize = 13.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
        Row(
            modifier = Modifier
                .clip(RoundedCornerShape(12.dp))
                .background(BrandGreen)
                .clickable(onClick = onFinish)
                .padding(horizontal = 14.dp, vertical = 11.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(
                Icons.Rounded.Check,
                contentDescription = null,
                tint = Color(0xFF182108),
                modifier = Modifier.size(16.dp),
            )
            Spacer(Modifier.width(6.dp))
            Text(
                "Finalizar",
                color = Color(0xFF182108),
                fontWeight = FontWeight.SemiBold,
                fontSize = 13.sp,
            )
        }
    }
}

@Composable
private fun LiveSummary(
    series: Int,
    volumeKg: Double,
    unit: WeightUnit,
    conSeries: Int,
    totalEjercicios: Int,
    progreso: Float,
) {
    val shape = RoundedCornerShape(18.dp)
    Surface(
        color = TrenoSurface,
        shape = shape,
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, TrenoBorder, shape),
    ) {
        Column(Modifier.padding(14.dp)) {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                LiveStat(label = "Series", value = series.toString(), modifier = Modifier.weight(1f))
                LiveStat(
                    label = "Volumen",
                    value = "${formatVolume(volumeKg, unit)} ${unit.label}",
                    modifier = Modifier.weight(1f),
                )
                LiveStat(
                    label = "Ejercicios",
                    value = "$conSeries/$totalEjercicios",
                    modifier = Modifier.weight(1f),
                )
            }
            Spacer(Modifier.height(10.dp))
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(6.dp)
                    .clip(RoundedCornerShape(999.dp))
                    .background(TrenoSurface3),
            ) {
                if (progreso > 0f) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth(progreso.coerceIn(0f, 1f))
                            .fillMaxHeight()
                            .clip(RoundedCornerShape(999.dp))
                            .background(BrandGreen),
                    )
                }
            }
            Spacer(Modifier.height(6.dp))
            Text(
                text = if (totalEjercicios == 0) {
                    "Añade ejercicios para empezar"
                } else {
                    "$conSeries de $totalEjercicios ejercicios con series"
                },
                color = TrenoMuted,
                fontSize = 11.sp,
            )
        }
    }
}

@Composable
private fun LiveStat(label: String, value: String, modifier: Modifier = Modifier) {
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
            fontSize = 15.sp,
            fontWeight = FontWeight.Bold,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

@Composable
private fun SessionExerciseCard(
    sessionExercise: SessionExerciseEntity,
    sets: List<SetEntryEntity>,
    unit: WeightUnit,
    nowMillis: Long,
    peso: String,
    reps: String,
    onPesoChange: (String) -> Unit,
    onRepsChange: (String) -> Unit,
    esActivoVoz: Boolean = false,
    onOpenNotes: () -> Unit,
    onOpenRest: () -> Unit,
    onExtendRest: () -> Unit,
    onSkipRest: () -> Unit,
    onRegisterSet: (SetInput) -> Unit,
    onEditSet: (SetEntryEntity) -> Unit,
    onRemove: () -> Unit,
) {
    val timeBased = sessionExercise.isTimeBased()
    val esCardio = timeBased && sessionExercise.esCardio()
    val esResistencia = sessionExercise.esResistenciaPorTiempo()
    val shape = RoundedCornerShape(18.dp)
    val focus = LocalFocusManager.current
    // Unidad en la que se escribe el peso de esta serie: por defecto la de la cuenta,
    // pero se puede cambiar a la otra solo para este registro (se guarda en kg canónicos).
    var unidadPeso by remember(sessionExercise.id) { mutableStateOf(unit) }
    // Intensidad del siguiente tramo de cardio (se guarda en cada serie registrada).
    var intensidad by remember(sessionExercise.id) { mutableStateOf(IntensidadCardio.MODERADA) }
    // Cronómetro para ejercicios de resistencia/movilidad por tiempo (planchas…): es el único modo.
    var cronoInicioMs by remember(sessionExercise.id) { mutableStateOf<Long?>(null) }
    var cronoAcumuladoMs by remember(sessionExercise.id) { mutableStateOf(0L) }
    val cronoCorriendo = cronoInicioMs != null
    val cronoTranscurridoMs = cronoAcumuladoMs +
        (cronoInicioMs?.let { (nowMillis - it).coerceAtLeast(0L) } ?: 0L)
    val cronoSegundos = (cronoTranscurridoMs / 1000L).toInt()
    val cronoActivo = esResistencia

    val pesoKg = when {
        timeBased -> null
        peso.isBlank() -> null
        else -> parseWeightInput(peso, unidadPeso)
    }
    val pesoInvalido = !timeBased && peso.isNotBlank() && pesoKg == null
    val repsInt = reps.trim().toIntOrNull()?.takeIf { it > 0 }
    val puedeRegistrar = if (cronoActivo) {
        cronoTranscurridoMs >= 500L
    } else {
        repsInt != null && !pesoInvalido
    }
    val volumen = remember(sets) { sessionVolumeKg(sets) }

    Surface(
        color = TrenoSurface,
        shape = shape,
        modifier = Modifier
            .fillMaxWidth()
            .border(
                if (esActivoVoz) 1.5.dp else 1.dp,
                when {
                    esActivoVoz -> BrandGreen
                    sets.isNotEmpty() -> TrenoBorderStrong.copy(alpha = 0.30f)
                    else -> TrenoBorder
                },
                shape,
            ),
    ) {
        Column(Modifier.padding(12.dp)) {
            if (esActivoVoz) {
                Row(
                    modifier = Modifier
                        .padding(bottom = 8.dp)
                        .clip(RoundedCornerShape(999.dp))
                        .background(BrandGreen.copy(alpha = 0.16f))
                        .padding(horizontal = 8.dp, vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Icon(Icons.Rounded.Mic, contentDescription = null, tint = BrandGreen, modifier = Modifier.size(12.dp))
                    Spacer(Modifier.width(4.dp))
                    Text(
                        "ACTIVO POR VOZ",
                        color = BrandGreen,
                        fontSize = 9.sp,
                        fontWeight = FontWeight.SemiBold,
                        letterSpacing = 0.8.sp,
                    )
                }
            }
            Row(verticalAlignment = Alignment.CenterVertically) {
                ExerciseThumbByName(
                    nombre = sessionExercise.nombre,
                    tipo = sessionExercise.tipo,
                    size = 52.dp,
                    corner = 12.dp,
                )
                Spacer(Modifier.width(10.dp))
                Column(Modifier.weight(1f)) {
                    Text(
                        sessionExercise.nombre,
                        color = TrenoText,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.SemiBold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Spacer(Modifier.height(2.dp))
                    Text(
                        "${sessionExercise.tipo.label} · ${sessionExercise.equipo.label}",
                        color = TrenoMuted,
                        fontSize = 11.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    if (sets.isNotEmpty()) {
                        Spacer(Modifier.height(2.dp))
                        val texto = if (timeBased) {
                            val base = if (sets.size == 1) "1 serie" else "${sets.size} series"
                            val total = sets.sumOf { it.duracionSegundosEfectivos() }
                            if (total > 0) "$base · ${formatDuracion(total)}" else base
                        } else {
                            val base = if (sets.size == 1) "1 serie" else "${sets.size} series"
                            if (volumen > 0.0) {
                                "$base · ${formatVolume(volumen, unit)} ${unit.label}"
                            } else {
                                base
                            }
                        }
                        Text(texto, color = TrenoMuted, fontSize = 11.sp)
                    }
                }
                IconButton(onClick = onRemove, modifier = Modifier.size(38.dp)) {
                    Icon(
                        Icons.Rounded.Close,
                        contentDescription = "Quitar ${sessionExercise.nombre}",
                        tint = TrenoMuted,
                        modifier = Modifier.size(18.dp),
                    )
                }
            }

            Spacer(Modifier.height(8.dp))

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                val pill = RoundedCornerShape(999.dp)
                Row(
                    modifier = Modifier
                        .clip(pill)
                        .background(TrenoSurface2)
                        .border(1.dp, TrenoBorder, pill)
                        .clickable(onClick = onOpenNotes)
                        .padding(horizontal = 10.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Icon(
                        Icons.AutoMirrored.Rounded.Notes,
                        contentDescription = null,
                        tint = TrenoMuted,
                        modifier = Modifier.size(13.dp),
                    )
                    Spacer(Modifier.width(5.dp))
                    Text(
                        text = if (sessionExercise.notas.isBlank()) "Notas" else sessionExercise.notas,
                        color = if (sessionExercise.notas.isBlank()) TrenoMuted else TrenoText,
                        fontSize = 11.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.widthIn(max = 150.dp),
                    )
                }
                Row(
                    modifier = Modifier
                        .clip(pill)
                        .background(TrenoSurface2)
                        .border(1.dp, TrenoBorder, pill)
                        .clickable(onClick = onOpenRest)
                        .padding(horizontal = 10.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Icon(
                        Icons.Rounded.Timer,
                        contentDescription = null,
                        tint = TrenoMuted,
                        modifier = Modifier.size(13.dp),
                    )
                    Spacer(Modifier.width(5.dp))
                    Text(
                        "${sessionExercise.descansoSegundos} s",
                        color = TrenoMuted,
                        fontSize = 11.sp,
                    )
                }
            }

            val descansoInicio = sessionExercise.descansoInicioMillis
            if (descansoInicio != null) {
                RestTimerBar(
                    elapsedSeconds = restElapsedSeconds(descansoInicio, nowMillis),
                    targetSeconds = sessionExercise.descansoSegundos,
                    onExtend = onExtendRest,
                    onFinish = onSkipRest,
                )
            }

            if (sets.isNotEmpty()) {
                Spacer(Modifier.height(10.dp))
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    sets.forEach { set ->
                        SessionSetRow(
                            set = set,
                            timeBased = timeBased,
                            unit = unit,
                            onClick = { onEditSet(set) },
                        )
                    }
                }
            }

            Spacer(Modifier.height(10.dp))

            if (esCardio) {
                Text(
                    "INTENSIDAD DEL TRAMO",
                    color = TrenoMuted,
                    fontSize = 9.sp,
                    fontWeight = FontWeight.SemiBold,
                    letterSpacing = 1.sp,
                )
                Spacer(Modifier.height(5.dp))
                IntensitySelector(
                    selected = intensidad,
                    onSelect = { intensidad = it },
                )
                Spacer(Modifier.height(9.dp))
            }

            val fieldTextStyle = LocalTextStyle.current.copy(
                color = TrenoText,
                fontSize = 15.sp,
                fontWeight = FontWeight.SemiBold,
            )

            if (cronoActivo) {
                val panelShape = RoundedCornerShape(14.dp)
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(panelShape)
                        .background(TrenoSurface2)
                        .border(1.dp, TrenoBorder, panelShape)
                        .padding(12.dp),
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            formatCronometro(cronoSegundos),
                            color = TrenoText,
                            fontSize = 30.sp,
                            fontWeight = FontWeight.Bold,
                        )
                        Spacer(Modifier.weight(1f))
                        Box(
                            modifier = Modifier
                                .size(9.dp)
                                .clip(CircleShape)
                                .background(
                                    when {
                                        cronoCorriendo -> BrandGreen
                                        cronoSegundos > 0 -> Amber
                                        else -> TrenoMuted
                                    }
                                ),
                        )
                        Spacer(Modifier.width(6.dp))
                        Text(
                            when {
                                cronoCorriendo -> "EN MARCHA"
                                cronoSegundos > 0 -> "EN PAUSA"
                                else -> "LISTO"
                            },
                            color = if (cronoCorriendo) BrandGreen else TrenoMuted,
                            fontSize = 9.sp,
                            fontWeight = FontWeight.SemiBold,
                            letterSpacing = 1.sp,
                        )
                    }
                    Spacer(Modifier.height(10.dp))
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        val btnShape = RoundedCornerShape(12.dp)
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .clip(btnShape)
                                .background(if (cronoCorriendo) TrenoSurface3 else BrandGreen)
                                .clickable {
                                    if (cronoCorriendo) {
                                        val ahora = System.currentTimeMillis()
                                        cronoAcumuladoMs += (ahora - (cronoInicioMs ?: ahora)).coerceAtLeast(0L)
                                        cronoInicioMs = null
                                    } else {
                                        cronoInicioMs = System.currentTimeMillis()
                                    }
                                }
                                .padding(vertical = 11.dp),
                            contentAlignment = Alignment.Center,
                        ) {
                            Text(
                                text = when {
                                    cronoCorriendo -> "Pausar"
                                    cronoSegundos > 0 -> "Reanudar"
                                    else -> "Iniciar"
                                },
                                color = if (cronoCorriendo) TrenoText else Color(0xFF182108),
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 13.sp,
                            )
                        }
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .clip(btnShape)
                                .background(if (puedeRegistrar) Good.copy(alpha = 0.22f) else TrenoSurface3)
                                .border(1.dp, if (puedeRegistrar) Good else TrenoBorder, btnShape)
                                .clickable(enabled = puedeRegistrar) {
                                    val ahora = System.currentTimeMillis()
                                    val totalMs = cronoAcumuladoMs +
                                        (cronoInicioMs?.let { (ahora - it).coerceAtLeast(0L) } ?: 0L)
                                    val segundos = ceil(totalMs / 1000.0).toInt().coerceAtLeast(1)
                                    onRegisterSet(
                                        SetInput(
                                            pesoKg = null,
                                            unidad = unit,
                                            reps = ceil(segundos / 60.0).toInt().coerceAtLeast(1),
                                            intensidad = null,
                                            duracionSegundos = segundos,
                                        )
                                    )
                                    cronoInicioMs = null
                                    cronoAcumuladoMs = 0L
                                }
                                .padding(vertical = 11.dp),
                            contentAlignment = Alignment.Center,
                        ) {
                            Text(
                                "Detener",
                                color = if (puedeRegistrar) Good else TrenoMuted,
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 13.sp,
                            )
                        }
                    }
                    if (!cronoCorriendo && cronoSegundos > 0) {
                        Spacer(Modifier.height(4.dp))
                        TextButton(
                            onClick = {
                                cronoInicioMs = null
                                cronoAcumuladoMs = 0L
                            },
                            contentPadding = PaddingValues(0.dp),
                        ) {
                            Text("Reiniciar cronómetro", color = TrenoMuted, fontSize = 11.sp)
                        }
                    }
                }
            } else {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    if (!timeBased) {
                        OutlinedTextField(
                            value = peso,
                            onValueChange = onPesoChange,
                            placeholder = { Text("0", fontSize = 14.sp) },
                            singleLine = true,
                            isError = pesoInvalido,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                            textStyle = fieldTextStyle,
                            modifier = Modifier.weight(1f),
                        )
                        WeightUnitToggle(
                            selected = unidadPeso,
                            onSelect = { nueva ->
                                if (nueva != unidadPeso) {
                                    val kg = parseWeightInput(peso, unidadPeso)
                                    if (kg != null) onPesoChange(weightInputValue(kg, nueva))
                                    unidadPeso = nueva
                                }
                            },
                        )
                    }
                    OutlinedTextField(
                        value = reps,
                        onValueChange = { valor -> onRepsChange(valor.filter(Char::isDigit).take(4)) },
                        placeholder = { Text(if (timeBased) "0" else "10", fontSize = 14.sp) },
                        suffix = {
                            Text(if (timeBased) "min" else "reps", color = TrenoMuted, fontSize = 11.sp)
                        },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        textStyle = fieldTextStyle,
                        modifier = Modifier.weight(if (timeBased) 1f else 0.85f),
                    )
                    Box(
                        modifier = Modifier
                            .size(48.dp)
                            .clip(RoundedCornerShape(13.dp))
                            .background(if (puedeRegistrar) BrandGreen else TrenoSurface3)
                            .clickable(enabled = puedeRegistrar) {
                                onRegisterSet(
                                    SetInput(
                                        pesoKg = if (timeBased) null else parseWeightInput(peso, unidadPeso),
                                        unidad = unidadPeso,
                                        reps = repsInt,
                                        intensidad = if (esCardio) intensidad else null,
                                        duracionSegundos = if (timeBased) repsInt?.times(60) else null,
                                    )
                                )
                                focus.clearFocus()
                            },
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            Icons.Rounded.Check,
                            contentDescription = "Registrar serie de ${sessionExercise.nombre}",
                            tint = if (puedeRegistrar) Color(0xFF182108) else TrenoMuted,
                            modifier = Modifier.size(22.dp),
                        )
                    }
                }
            }

            when {
                pesoInvalido -> {
                    Spacer(Modifier.height(4.dp))
                    Text(
                        "Escribe un peso válido, por ejemplo 60 o 60,5.",
                        color = Danger,
                        fontSize = 11.sp,
                    )
                }
                cronoActivo -> {
                    Spacer(Modifier.height(4.dp))
                    Text(
                        "Pulsa Iniciar; al pulsar Detener se registra la serie con ese tiempo.",
                        color = TrenoMuted,
                        fontSize = 11.sp,
                    )
                }
                esCardio -> {
                    Spacer(Modifier.height(4.dp))
                    Text(
                        "Escribe los minutos, elige la intensidad y toca ✓ para registrar el tramo. Puedes añadir otro tiempo con otra intensidad.",
                        color = TrenoMuted,
                        fontSize = 11.sp,
                    )
                }
                timeBased && sets.isEmpty() -> {
                    Spacer(Modifier.height(4.dp))
                    Text(
                        "Escribe los minutos y toca ✓ para registrar la serie.",
                        color = TrenoMuted,
                        fontSize = 11.sp,
                    )
                }
                !timeBased && sets.isEmpty() -> {
                    Spacer(Modifier.height(4.dp))
                    Text(
                        "Escribe peso y reps y toca ✓ para registrar la serie.",
                        color = TrenoMuted,
                        fontSize = 11.sp,
                    )
                }
            }
        }
    }
}

@Composable
private fun RestTimerBar(
    elapsedSeconds: Int,
    targetSeconds: Int,
    onExtend: () -> Unit,
    onFinish: () -> Unit,
) {
    val excedido = elapsedSeconds > targetSeconds
    val objetivoAlcanzado = !excedido && elapsedSeconds >= targetSeconds
    val accent = when {
        excedido -> Danger
        objetivoAlcanzado -> Good
        else -> Amber
    }
    val shape = RoundedCornerShape(12.dp)
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 10.dp)
            .clip(shape)
            .background(accent.copy(alpha = if (excedido) 0.16f else 0.10f))
            .border(1.dp, accent.copy(alpha = if (excedido) 0.70f else 0.35f), shape)
            .padding(horizontal = 10.dp, vertical = 6.dp),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(
                Icons.Rounded.Timer,
                contentDescription = null,
                tint = accent,
                modifier = Modifier.size(16.dp),
            )
            Spacer(Modifier.width(6.dp))
            val texto = when {
                excedido -> "Descanso excedido · ${formatCronometro(elapsedSeconds)} " +
                    "(+${formatCronometro(elapsedSeconds - targetSeconds)})"
                objetivoAlcanzado -> "Descanso completo · ${formatCronometro(elapsedSeconds)} · ya puedes seguir"
                else -> "Descanso ${formatCronometro(elapsedSeconds)} / ${formatCronometro(targetSeconds)}"
            }
            Text(
                text = texto,
                color = accent,
                fontSize = 12.sp,
                fontWeight = FontWeight.SemiBold,
                modifier = Modifier.weight(1f),
            )
            TextButton(
                onClick = onExtend,
                contentPadding = PaddingValues(horizontal = 6.dp, vertical = 0.dp),
            ) {
                Text("+15 s", color = Amber, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
            }
            TextButton(
                onClick = onFinish,
                contentPadding = PaddingValues(horizontal = 6.dp, vertical = 0.dp),
            ) {
                Text(
                    "Terminar",
                    color = if (excedido) Danger else TrenoText,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold,
                )
            }
        }
        Spacer(Modifier.height(4.dp))
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(4.dp)
                .clip(RoundedCornerShape(999.dp))
                .background(TrenoSurface3),
        ) {
            val fraccion = if (targetSeconds <= 0) 1f else (elapsedSeconds.toFloat() / targetSeconds).coerceIn(0f, 1f)
            if (fraccion > 0f) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth(fraccion)
                        .fillMaxHeight()
                        .clip(RoundedCornerShape(999.dp))
                        .background(accent),
                )
            }
        }
        if (excedido) {
            Spacer(Modifier.height(4.dp))
            Text(
                "Puedes registrar la siguiente serie o pulsar Terminar; el exceso quedará en tus estadísticas.",
                color = Danger,
                fontSize = 10.sp,
                lineHeight = 14.sp,
            )
        }
    }
}

@Composable
private fun SessionSetRow(
    set: SetEntryEntity,
    timeBased: Boolean,
    unit: WeightUnit,
    onClick: () -> Unit,
) {
    val shape = RoundedCornerShape(11.dp)
    val accent = if (set.calentamiento) Amber else Good
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(shape)
            .background(accent.copy(alpha = 0.05f))
            .border(1.dp, accent.copy(alpha = 0.22f), shape)
            .clickable(onClick = onClick)
            .padding(horizontal = 10.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            modifier = Modifier
                .size(24.dp)
                .clip(RoundedCornerShape(7.dp))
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
        Spacer(Modifier.width(10.dp))
        if (timeBased) {
            Text(
                set.resumenTimeBased(),
                color = TrenoText,
                fontSize = 13.sp,
                fontWeight = FontWeight.SemiBold,
                modifier = Modifier.weight(1f),
            )
        } else {
            val pesoTexto = set.pesoKg?.let { "${formatWeight(it, unit)} ${unit.label}" } ?: "Sin peso"
            Text(
                pesoTexto,
                color = TrenoText,
                fontSize = 13.sp,
                fontWeight = FontWeight.SemiBold,
                modifier = Modifier.weight(1f),
            )
            Text(
                "${set.reps ?: 0} reps",
                color = TrenoText,
                fontSize = 13.sp,
                fontWeight = FontWeight.SemiBold,
                modifier = Modifier.weight(1f),
            )
        }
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
            Spacer(Modifier.width(6.dp))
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
            Spacer(Modifier.width(6.dp))
        }
        Icon(
            Icons.Rounded.Edit,
            contentDescription = "Editar serie",
            tint = TrenoMuted,
            modifier = Modifier.size(14.dp),
        )
    }
}

@Composable
private fun SecondaryActionButton(
    text: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    onClick: () -> Unit,
) {
    val shape = RoundedCornerShape(14.dp)
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(shape)
            .background(TrenoSurface)
            .border(1.dp, TrenoBorder, shape)
            .clickable(onClick = onClick)
            .padding(vertical = 14.dp),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(icon, contentDescription = null, tint = BrandGreen, modifier = Modifier.size(18.dp))
        Spacer(Modifier.width(6.dp))
        Text(text, color = TrenoText, fontWeight = FontWeight.SemiBold)
    }
}

@Composable
private fun PrimaryActionButton(
    text: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    onClick: () -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(BrandGreen)
            .clickable(onClick = onClick)
            .padding(vertical = 14.dp),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(icon, contentDescription = null, tint = Color(0xFF182108), modifier = Modifier.size(18.dp))
        Spacer(Modifier.width(6.dp))
        Text(text, color = Color(0xFF182108), fontWeight = FontWeight.SemiBold)
    }
}

@Composable
private fun SessionNotesDialog(
    sessionExercise: SessionExerciseEntity,
    onSave: (String) -> Unit,
    onDismiss: () -> Unit,
) {
    var notas by remember { mutableStateOf(sessionExercise.notas) }
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = TrenoSurface,
        title = {
            Column {
                Text("Notas del ejercicio", color = TrenoText, fontWeight = FontWeight.Bold)
                Text(sessionExercise.nombre, color = TrenoMuted, fontSize = 12.sp)
            }
        },
        text = {
            OutlinedTextField(
                value = notas,
                onValueChange = { notas = it },
                placeholder = { Text("Ajuste de máquina, agarre, sensaciones…") },
                minLines = 3,
                modifier = Modifier.fillMaxWidth(),
            )
        },
        confirmButton = {
            TextButton(onClick = { onSave(notas) }) {
                Text("Guardar", color = BrandGreen, fontWeight = FontWeight.SemiBold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancelar", color = TrenoMuted)
            }
        },
    )
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun RestPickerDialog(
    sessionExercise: SessionExerciseEntity,
    onSelect: (Int) -> Unit,
    onDismiss: () -> Unit,
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = TrenoSurface,
        title = { Text("Descanso entre series", color = TrenoText, fontWeight = FontWeight.Bold) },
        text = {
            Column {
                Text(
                    "Elige cuánto esperar tras registrar una serie de ${sessionExercise.nombre}.",
                    color = TrenoMuted,
                    fontSize = 12.sp,
                    lineHeight = 17.sp,
                )
                Spacer(Modifier.height(12.dp))
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    REST_OPTIONS.forEach { segundos ->
                        val selected = segundos == sessionExercise.descansoSegundos
                        val shape = RoundedCornerShape(10.dp)
                        Box(
                            modifier = Modifier
                                .clip(shape)
                                .background(if (selected) BrandGreen.copy(alpha = 0.18f) else TrenoSurface2)
                                .border(1.dp, if (selected) BrandGreen else TrenoBorder, shape)
                                .clickable { onSelect(segundos) }
                                .padding(horizontal = 14.dp, vertical = 10.dp),
                        ) {
                            Text(
                                "$segundos s",
                                color = if (selected) TrenoText else TrenoMuted,
                                fontSize = 13.sp,
                                fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal,
                            )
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
private fun AddSessionExerciseDialog(
    exercises: List<ExerciseEntity>,
    sessionTypes: List<WorkoutType>,
    addedIds: Set<Long>,
    onAdd: (Long) -> Unit,
    onDismiss: () -> Unit,
) {
    var query by remember { mutableStateOf("") }
    val lista = remember(exercises, query, sessionTypes) {
        filterExercises(exercises, query = query)
            .sortedWith(
                compareBy<ExerciseEntity> { it.tipo !in sessionTypes }
                    .thenBy { it.tipo.ordinal }
                    .thenBy { it.orden }
                    .thenBy { it.nombre }
            )
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = TrenoSurface,
        title = {
            Column {
                Text("Añadir ejercicio", color = TrenoText, fontWeight = FontWeight.Bold)
                Text(
                    "Toca para añadir los que quieras a la sesión",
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
                LazyColumn(modifier = Modifier.heightIn(max = 420.dp)) {
                    items(lista, key = { it.id }) { ex ->
                        val anadido = ex.id in addedIds
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(10.dp))
                                .clickable(enabled = !anadido) { onAdd(ex.id) }
                                .padding(horizontal = 4.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            ExerciseThumb(exercise = ex, size = 40.dp, corner = 9.dp)
                            Spacer(Modifier.width(8.dp))
                            Column(Modifier.weight(1f)) {
                                Text(
                                    ex.nombre,
                                    color = if (anadido) TrenoMuted else TrenoText,
                                    fontSize = 13.sp,
                                    fontWeight = if (anadido) FontWeight.Normal else FontWeight.SemiBold,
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
                            if (anadido) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(
                                        Icons.Rounded.Check,
                                        contentDescription = "Añadido",
                                        tint = Good,
                                        modifier = Modifier.size(16.dp),
                                    )
                                    Spacer(Modifier.width(4.dp))
                                    Text("Añadido", color = Good, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
                                }
                            } else {
                                Icon(
                                    Icons.Rounded.Add,
                                    contentDescription = "Añadir",
                                    tint = BrandGreen,
                                    modifier = Modifier.size(20.dp),
                                )
                            }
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
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text("Listo", color = BrandGreen, fontWeight = FontWeight.SemiBold)
            }
        },
    )
}

private fun sensacionColor(sensacion: SensacionEntrenamiento): Color = when (sensacion) {
    SensacionEntrenamiento.EXCELENTE -> Good
    SensacionEntrenamiento.BIEN -> BrandGreen
    SensacionEntrenamiento.MEDIO -> Amber
    SensacionEntrenamiento.MAL -> Color(0xFFFF8A3D)
    SensacionEntrenamiento.FATAL -> Danger
}

@Composable
private fun FinishSessionDialog(
    session: SessionEntity,
    sets: List<SetEntryEntity>,
    exercisesCount: Int,
    unit: WeightUnit,
    onConfirm: (Boolean, String, SensacionEntrenamiento?) -> Unit,
    onDiscardRequest: () -> Unit,
    onDismiss: () -> Unit,
) {
    var completada by remember { mutableStateOf(true) }
    var motivo by remember { mutableStateOf("") }
    var sensacion by remember { mutableStateOf<SensacionEntrenamiento?>(null) }
    val now = System.currentTimeMillis()
    val volumen = remember(sets) { sessionVolumeKg(sets) }
    val puedeFinalizar = completada || motivo.isNotBlank()

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = TrenoSurface,
        title = {
            Text(
                if (sets.isEmpty()) "Finalizar sin series" else "Finalizar sesión",
                color = TrenoText,
                fontWeight = FontWeight.Bold,
            )
        },
        text = {
            Column(Modifier.verticalScroll(rememberScrollState())) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    FinishStat("Duración", formatElapsed(session.inicioMillis, now), Modifier.weight(1f))
                    FinishStat("Series", sets.size.toString(), Modifier.weight(1f))
                    FinishStat("Volumen", "${formatVolume(volumen, unit)} ${unit.label}", Modifier.weight(1f))
                }
                Spacer(Modifier.height(12.dp))
                Text(
                    text = if (sets.isEmpty()) {
                        "No has registrado ninguna serie. Puedes finalizar igualmente o descartar la sesión."
                    } else {
                        "Se guardará en tu historial con $exercisesCount ejercicios preparados."
                    },
                    color = TrenoMuted,
                    fontSize = 12.sp,
                    lineHeight = 17.sp,
                )
                Spacer(Modifier.height(12.dp))
                Text(
                    "¿COMPLETASTE LA SESIÓN?",
                    color = TrenoMuted,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.SemiBold,
                    letterSpacing = 1.1.sp,
                )
                Spacer(Modifier.height(6.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf(true to "Completada", false to "Incompleta").forEach { (valor, label) ->
                        val activa = completada == valor
                        val color = if (valor) Good else Amber
                        val chipShape = RoundedCornerShape(12.dp)
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .clip(chipShape)
                                .background(if (activa) color.copy(alpha = 0.22f) else TrenoSurface2)
                                .border(1.dp, if (activa) color else TrenoBorder, chipShape)
                                .clickable { completada = valor }
                                .padding(vertical = 10.dp),
                            contentAlignment = Alignment.Center,
                        ) {
                            Text(
                                label,
                                color = if (activa) color else TrenoMuted,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.SemiBold,
                            )
                        }
                    }
                }
                if (!completada) {
                    Spacer(Modifier.height(10.dp))
                    OutlinedTextField(
                        value = motivo,
                        onValueChange = { motivo = it },
                        label = { Text("¿Por qué no la completaste? *") },
                        placeholder = { Text("Falta de tiempo, molestia, fatiga…") },
                        minLines = 2,
                        modifier = Modifier.fillMaxWidth(),
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(
                        "La actividad física que hiciste se registrará igualmente (series, XP, calorías y racha).",
                        color = TrenoMuted,
                        fontSize = 11.sp,
                        lineHeight = 15.sp,
                    )
                }
                Spacer(Modifier.height(14.dp))
                Text(
                    "¿CÓMO TE SENTISTE CON EL ENTRENAMIENTO?",
                    color = TrenoMuted,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.SemiBold,
                    letterSpacing = 1.1.sp,
                )
                Spacer(Modifier.height(6.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                    // De peor a mejor, de izquierda a derecha: Fatal · Mal · Medio · Bien · Excelente.
                    SensacionEntrenamiento.entries.reversed().forEach { opcion ->
                        val activa = sensacion == opcion
                        val color = sensacionColor(opcion)
                        val chipShape = RoundedCornerShape(10.dp)
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .clip(chipShape)
                                .background(if (activa) color.copy(alpha = 0.24f) else TrenoSurface2)
                                .border(1.dp, if (activa) color else TrenoBorder, chipShape)
                                .clickable { sensacion = if (activa) null else opcion }
                                .padding(vertical = 9.dp, horizontal = 2.dp),
                            contentAlignment = Alignment.Center,
                        ) {
                            Text(
                                opcion.label,
                                color = if (activa) color else TrenoText,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.SemiBold,
                                maxLines = 1,
                            )
                        }
                    }
                }
                Spacer(Modifier.height(4.dp))
                Text(
                    if (sensacion == null) {
                        "Opcional. Se usa para darte mejores recomendaciones en Progreso."
                    } else {
                        recomendacionPorSensacion(sensacion!!)
                    },
                    color = TrenoMuted,
                    fontSize = 11.sp,
                    lineHeight = 15.sp,
                )
                Spacer(Modifier.height(4.dp))
                TextButton(
                    onClick = onDiscardRequest,
                    contentPadding = PaddingValues(0.dp),
                ) {
                    Text("Descartar sesión", color = Danger, fontWeight = FontWeight.SemiBold)
                }
            }
        },
        confirmButton = {
            TextButton(
                onClick = { onConfirm(completada, motivo.trim(), sensacion) },
                enabled = puedeFinalizar,
            ) {
                Text(
                    "Finalizar",
                    color = if (puedeFinalizar) BrandGreen else TrenoMuted,
                    fontWeight = FontWeight.SemiBold,
                )
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Seguir", color = TrenoMuted)
            }
        },
    )
}

@Composable
private fun FinishStat(label: String, value: String, modifier: Modifier = Modifier) {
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
private fun ConfirmActionDialog(
    title: String,
    message: String,
    confirmText: String,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit,
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = TrenoSurface,
        title = { Text(title, color = TrenoText, fontWeight = FontWeight.Bold) },
        text = {
            Text(message, color = TrenoMuted, fontSize = 14.sp, lineHeight = 20.sp)
        },
        confirmButton = {
            TextButton(onClick = onConfirm) {
                Text(confirmText, color = Danger, fontWeight = FontWeight.SemiBold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancelar", color = TrenoMuted)
            }
        },
    )
}

private fun formatSessionDate(millis: Long, locale: Locale): String {
    val fecha = Instant.ofEpochMilli(millis).atZone(ZoneId.systemDefault()).toLocalDate()
    val texto = DateTimeFormatter.ofPattern("EEE d MMM", locale).format(fecha)
    return texto.replaceFirstChar { if (it.isLowerCase()) it.titlecase(locale) else it.toString() }
}
