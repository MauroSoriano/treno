package com.treno.app.ui.screen

import androidx.compose.foundation.Canvas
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.FitnessCenter
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.Restaurant
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.treno.app.data.entity.ExerciseEntity
import com.treno.app.data.entity.SessionEntity
import com.treno.app.data.entity.SessionExerciseEntity
import com.treno.app.data.entity.SetEntryEntity
import com.treno.app.data.model.DayStatus
import com.treno.app.data.model.Pillar
import com.treno.app.data.model.WeightUnit
import com.treno.app.data.model.WorkoutType
import com.treno.app.data.model.displayLabel
import com.treno.app.data.progress.PillarXp
import com.treno.app.data.progress.formatTime
import com.treno.app.data.progress.greetingForHour
import com.treno.app.data.progress.pillarLevel
import com.treno.app.data.progress.recentDateLabel
import com.treno.app.data.progress.strengthStatParts
import com.treno.app.data.session.SetInput
import com.treno.app.data.session.formatElapsed
import com.treno.app.data.session.formatVolume
import com.treno.app.data.session.sessionVolumeKg
import com.treno.app.ui.components.EditSetDialog
import com.treno.app.ui.components.PillarCard
import com.treno.app.ui.components.PillarGuideDialog
import com.treno.app.ui.components.PillarUi
import com.treno.app.ui.components.ProfileAvatar
import com.treno.app.ui.components.SessionDetailDialog
import com.treno.app.ui.theme.Amber
import com.treno.app.ui.theme.BrandGreen
import com.treno.app.ui.theme.BrandGreenSoft
import com.treno.app.ui.theme.BrandGreenTrack
import com.treno.app.ui.theme.CardioEnd
import com.treno.app.ui.theme.CardioStart
import com.treno.app.ui.theme.CardioTrack
import com.treno.app.ui.theme.FocusEnd
import com.treno.app.ui.theme.FocusStart
import com.treno.app.ui.theme.FocusTrack
import com.treno.app.ui.theme.TrenoBg
import com.treno.app.ui.theme.TrenoBorder
import com.treno.app.ui.theme.TrenoMuted
import com.treno.app.ui.theme.TrenoSurface
import com.treno.app.ui.theme.TrenoSurface2
import com.treno.app.ui.theme.TrenoText
import com.treno.app.ui.theme.workoutColor
import java.time.LocalDate
import java.time.LocalTime
import java.util.Locale
import kotlin.math.roundToInt

@Composable
fun HomeScreen(
    modifier: Modifier = Modifier,
    nombre: String = "",
    unidad: String = "kg",
    weightUnit: WeightUnit = WeightUnit.KG,
    objetivoSemanal: Int = 4,
    sesionesSemana: Int = 0,
    tiposHoy: List<WorkoutType> = emptyList(),
    estadoHoy: DayStatus? = null,
    diaSemanaHoy: String = "",
    xp: PillarXp = PillarXp.Zero,
    rachaSemanas: Int = 0,
    fuerzaSemanaKg: Double? = null,
    proximoTipos: List<WorkoutType> = emptyList(),
    proximoDia: String = "",
    sesionesRecientes: List<SessionEntity> = emptyList(),
    sessionExercises: List<SessionExerciseEntity> = emptyList(),
    sets: List<SetEntryEntity> = emptyList(),
    exercises: List<ExerciseEntity> = emptyList(),
    entrenando: Boolean = false,
    hayEntrenoHoy: Boolean = false,
    fotoPerfil: String? = null,
    // Resumen compacto de nutrición y tiempo estimado (S2)
    nutricionCompleta: Boolean = false,
    nutricionKcal: Double? = null,
    nutricionObjetivoKcal: Int? = null,
    tiempoEstimadoMin: Int? = null,
    scrollToTopSignal: Int = 0,
    onOpenProfile: () -> Unit = {},
    onStartWorkout: () -> Unit = {},
    onOpenNutrition: () -> Unit = {},
    onUpdateSet: (Long, SetInput) -> Unit = { _, _ -> },
    onDeleteSet: (Long) -> Unit = {},
    onDeleteSession: (Long) -> Unit = {},
) {
    val esLocale = remember { Locale.forLanguageTag("es-ES") }
    val nombreVisible = nombre.trim().ifBlank { "Atleta" }
    val hoyEpochDay = remember { LocalDate.now().toEpochDay() }
    val saludo = remember { greetingForHour(LocalTime.now().hour) }
    val pillars = remember(xp) { buildPillars(xp) }
    val fuerza = remember(fuerzaSemanaKg, weightUnit) { strengthStatParts(fuerzaSemanaKg, weightUnit) }
    val exercisesBySession = remember(sessionExercises) { sessionExercises.groupBy { it.sessionId } }
    val setsBySession = remember(sets) { sets.groupBy { it.sessionId } }
    var detalle by remember { mutableStateOf<SessionEntity?>(null) }
    var guiaPilar by remember { mutableStateOf<Pillar?>(null) }
    var editarSerie by remember { mutableStateOf<SetEntryEntity?>(null) }
    var editarSerieTimeBased by remember { mutableStateOf(false) }
    var editarSerieEsCardio by remember { mutableStateOf(false) }
    val scrollState = rememberScrollState()
    LaunchedEffect(scrollToTopSignal) {
        if (scrollToTopSignal > 0) scrollState.animateScrollTo(0)
    }

    val esDescanso = WorkoutType.DESCANSO in tiposHoy
    val entrenoPlanificado = hayEntrenoHoy || tiposHoy.any { it != WorkoutType.DESCANSO }
    val tituloHoy = when {
        entrenando -> tiposHoy.filter { it != WorkoutType.DESCANSO }.displayLabel().ifBlank { "Entrenamiento en curso" }
        tiposHoy.isNotEmpty() -> tiposHoy.displayLabel()
        else -> "Sin planificar"
    }
    val subtituloHoy = when {
        estadoHoy == DayStatus.SALTADO_EVENTO -> "No entrenado por evento inesperado"
        entrenando -> "Sesión en curso · puedes continuar donde la dejaste"
        tiposHoy.isEmpty() -> "Toca Plan para asignar tu entrenamiento"
        esDescanso -> "Descanso planificado · la racha sigue"
        else -> "Entrenamiento planificado para hoy"
    }
    val botonHoy = when {
        entrenando -> "Continuar entrenamiento"
        entrenoPlanificado -> "Empezar entrenamiento"
        esDescanso -> "Entrenar igualmente"
        else -> "Elegir entrenamiento"
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(TrenoBg)
            .verticalScroll(scrollState)
            .padding(horizontal = 20.dp, vertical = 16.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(
                    saludo,
                    color = TrenoMuted,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.SemiBold,
                    letterSpacing = 1.6.sp,
                )
                Spacer(Modifier.height(4.dp))
                Text(nombreVisible, color = TrenoText, fontSize = 28.sp, fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(4.dp))
                Text(
                    text = if (sesionesSemana >= 3) "En racha · $unidad" else "Listo para entrenar · $unidad",
                    color = BrandGreen,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Medium,
                )
            }
            Box(
                modifier = Modifier
                    .size(46.dp)
                    .clip(CircleShape)
                    .clickable(onClick = onOpenProfile),
                contentAlignment = Alignment.Center,
            ) {
                ProfileAvatar(
                    photoPath = fotoPerfil,
                    nombre = nombreVisible,
                    size = 46.dp,
                    textSize = 16.sp,
                )
            }
        }

        Spacer(Modifier.height(18.dp))

        // ---- Tarjeta principal «Hoy» ----
        val hoyShape = RoundedCornerShape(22.dp)
        Surface(
            color = TrenoSurface,
            shape = hoyShape,
            modifier = Modifier
                .fillMaxWidth()
                .border(
                    1.dp,
                    if (entrenoPlanificado || entrenando) BrandGreen.copy(alpha = 0.45f) else TrenoBorder,
                    hoyShape,
                )
        ) {
            Column(Modifier.padding(18.dp)) {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Text(
                            text = if (diaSemanaHoy.isBlank()) "HOY" else "HOY · $diaSemanaHoy",
                            color = TrenoMuted,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.SemiBold,
                            letterSpacing = 1.4.sp,
                        )
                        Spacer(Modifier.height(6.dp))
                        Text(
                            text = tituloHoy,
                            color = TrenoText,
                            fontSize = 23.sp,
                            fontWeight = FontWeight.Bold,
                        )
                        Spacer(Modifier.height(4.dp))
                        Text(
                            text = subtituloHoy,
                            color = if (estadoHoy == DayStatus.SALTADO_EVENTO) Amber else TrenoMuted,
                            fontSize = 13.sp,
                            lineHeight = 18.sp,
                        )
                    }
                    Box(
                        modifier = Modifier
                            .size(44.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .background(BrandGreen.copy(alpha = 0.15f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            if (esDescanso && !entrenando) Icons.Rounded.CalendarMonth else Icons.Rounded.Bolt,
                            contentDescription = null,
                            tint = BrandGreen,
                        )
                    }
                }
                if (tiempoEstimadoMin != null && (entrenoPlanificado || entrenando)) {
                    Spacer(Modifier.height(10.dp))
                    Text(
                        text = "≈ $tiempoEstimadoMin min estimados",
                        color = TrenoMuted,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Medium,
                    )
                }
                Spacer(Modifier.height(14.dp))
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(14.dp))
                        .background(Brush.horizontalGradient(listOf(BrandGreen, Color(0xFF8FCF52))))
                        .clickable(onClick = onStartWorkout)
                        .padding(horizontal = 16.dp, vertical = 14.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = botonHoy,
                        color = Color(0xFF182108),
                        fontWeight = FontWeight.SemiBold,
                    )
                    Icon(Icons.Rounded.ChevronRight, contentDescription = null, tint = Color(0xFF182108))
                }
            }
        }

        Spacer(Modifier.height(12.dp))

        // ---- Resumen compacto de nutrición ----
        NutritionTodayCard(
            completa = nutricionCompleta,
            kcal = nutricionKcal,
            objetivo = nutricionObjetivoKcal,
            onOpen = onOpenNutrition,
        )

        Spacer(Modifier.height(12.dp))

        // ---- Adherencia semanal y racha ----
        val objetivo = objetivoSemanal.coerceAtLeast(1)
        val adherencia = (sesionesSemana.toFloat() / objetivo.toFloat()).coerceIn(0f, 1f)
        val semanaShape = RoundedCornerShape(18.dp)
        Surface(
            color = TrenoSurface,
            shape = semanaShape,
            modifier = Modifier
                .fillMaxWidth()
                .border(1.dp, TrenoBorder, semanaShape)
        ) {
            Row(
                modifier = Modifier.padding(16.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                AdherenceRing(
                    progress = adherencia,
                    centerText = "$sesionesSemana/$objetivo",
                    size = 86.dp,
                    strokeWidth = 7.dp,
                )
                Spacer(Modifier.width(16.dp))
                Column(Modifier.weight(1f)) {
                    Text(
                        "ADHERENCIA SEMANAL",
                        color = TrenoMuted,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.SemiBold,
                        letterSpacing = 1.2.sp,
                    )
                    Spacer(Modifier.height(3.dp))
                    Text(
                        text = when {
                            sesionesSemana >= objetivo -> "¡Semana cumplida!"
                            objetivo - sesionesSemana == 1 -> "Te falta 1 sesión esta semana"
                            else -> "Te faltan ${objetivo - sesionesSemana} sesiones"
                        },
                        color = TrenoText,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.SemiBold,
                    )
                    Spacer(Modifier.height(8.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        MiniStat(
                            icon = Icons.Rounded.LocalFireDepartment,
                            tint = Amber,
                            value = "$rachaSemanas sem",
                            label = "Racha",
                        )
                        MiniStat(
                            icon = Icons.Rounded.FitnessCenter,
                            tint = FocusEnd,
                            value = "${fuerza.first}${fuerza.second}",
                            label = "Fuerza",
                        )
                    }
                }
            }
        }

        Spacer(Modifier.height(10.dp))

        CollapsibleSection(
            title = "Tus pilares",
            subtitle = "Fuerza · Cardio · Enfoque",
            icon = Icons.Rounded.FitnessCenter,
        ) {
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                pillars.forEach { pillar ->
                    PillarCard(
                        pillar = pillar,
                        modifier = Modifier.weight(1f),
                        onClick = { guiaPilar = pillar.pillar },
                    )
                }
            }
        }

        Spacer(Modifier.height(10.dp))

        CollapsibleSection(
            title = "Próximo entrenamiento",
            subtitle = if (proximoTipos.isNotEmpty()) {
                val dia = if (proximoDia.isBlank()) "Próximamente" else proximoDia
                "${proximoTipos.displayLabel()} · $dia"
            } else {
                "Sin más entrenamientos esta semana"
            },
            icon = Icons.Rounded.CalendarMonth,
        ) {
            val shape = RoundedCornerShape(14.dp)
            Row(
                Modifier
                    .fillMaxWidth()
                    .clip(shape)
                    .background(TrenoSurface2)
                    .border(1.dp, TrenoBorder, shape)
                    .padding(14.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    Modifier
                        .size(8.dp)
                        .clip(CircleShape)
                        .background(if (proximoTipos.isNotEmpty()) workoutColor(proximoTipos.first()) else TrenoMuted)
                )
                Spacer(Modifier.width(10.dp))
                Column(Modifier.weight(1f)) {
                    if (proximoTipos.isNotEmpty()) {
                        Text(proximoTipos.displayLabel(), color = TrenoText, fontWeight = FontWeight.SemiBold)
                        val dia = if (proximoDia.isBlank()) "Próximamente" else proximoDia
                        Text("$dia · entrenamiento planificado", color = TrenoMuted, fontSize = 12.sp)
                    } else {
                        Text("Sin más entrenamientos esta semana", color = TrenoText, fontWeight = FontWeight.SemiBold)
                        Text("Puedes añadir días en Plan", color = TrenoMuted, fontSize = 12.sp)
                    }
                }
            }
        }

        Spacer(Modifier.height(10.dp))

        CollapsibleSection(
            title = "Sesiones recientes",
            subtitle = when {
                sesionesRecientes.isEmpty() -> "Sin sesiones en los últimos 2 días"
                sesionesRecientes.size == 1 -> "1 sesión en los últimos 2 días"
                else -> "${sesionesRecientes.size} sesiones en los últimos 2 días"
            },
            icon = Icons.Rounded.History,
        ) {
            if (sesionesRecientes.isEmpty()) {
                val shape = RoundedCornerShape(14.dp)
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(shape)
                        .background(TrenoSurface2)
                        .border(1.dp, TrenoBorder, shape)
                        .padding(14.dp),
                ) {
                    Text("Sin sesiones en los últimos 2 días", color = TrenoText, fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
                    Spacer(Modifier.height(4.dp))
                    Text(
                        "Cuando termines un entrenamiento aparecerá aquí con su fecha. El historial completo está en Entrenar.",
                        color = TrenoMuted,
                        fontSize = 12.sp,
                        lineHeight = 17.sp,
                    )
                }
            } else {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    sesionesRecientes.forEach { session ->
                        RecentSessionCard(
                            session = session,
                            sets = setsBySession[session.id].orEmpty(),
                            weightUnit = weightUnit,
                            todayEpochDay = hoyEpochDay,
                            esLocale = esLocale,
                            onOpen = { detalle = session },
                        )
                    }
                }
            }
        }

        Spacer(Modifier.height(100.dp))
    }

    detalle?.let { session ->
        SessionDetailDialog(
            session = session,
            sessionExercises = exercisesBySession[session.id].orEmpty(),
            sets = setsBySession[session.id].orEmpty(),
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

    guiaPilar?.let { pilar ->
        PillarGuideDialog(
            pillar = pilar,
            xp = xp.of(pilar),
            exercises = exercises,
            onDismiss = { guiaPilar = null },
        )
    }
}

@Composable
private fun NutritionTodayCard(
    completa: Boolean,
    kcal: Double?,
    objetivo: Int?,
    onOpen: () -> Unit,
) {
    val shape = RoundedCornerShape(18.dp)
    Surface(
        color = TrenoSurface,
        shape = shape,
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, TrenoBorder, shape)
            .clickable(onClick = onOpen),
    ) {
        Column(Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    Icons.Rounded.Restaurant,
                    contentDescription = null,
                    tint = BrandGreen,
                    modifier = Modifier.size(16.dp),
                )
                Spacer(Modifier.width(6.dp))
                Text(
                    "NUTRICIÓN HOY",
                    color = TrenoMuted,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.SemiBold,
                    letterSpacing = 1.2.sp,
                    modifier = Modifier.weight(1f),
                )
                Text("Abrir", color = BrandGreen, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
                Icon(
                    Icons.Rounded.ChevronRight,
                    contentDescription = null,
                    tint = BrandGreen,
                    modifier = Modifier.size(16.dp),
                )
            }
            Spacer(Modifier.height(8.dp))
            when {
                !completa -> {
                    Text("Completa tu perfil de nutrición", color = TrenoText, fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
                    Spacer(Modifier.height(2.dp))
                    Text(
                        "Añade país, objetivo y comidas para ver tu resumen diario y registrar alimentos.",
                        color = TrenoMuted,
                        fontSize = 11.sp,
                        lineHeight = 15.sp,
                    )
                }
                objetivo != null && objetivo > 0 -> {
                    val consumido = kcal ?: 0.0
                    val fraccion = (consumido / objetivo.toDouble()).coerceIn(0.0, 1.0).toFloat()
                    Row(verticalAlignment = Alignment.Bottom) {
                        Text(
                            "${consumido.roundToInt()}",
                            color = TrenoText,
                            fontSize = 22.sp,
                            fontWeight = FontWeight.Bold,
                        )
                        Spacer(Modifier.width(4.dp))
                        Text(
                            "/ $objetivo kcal",
                            color = TrenoMuted,
                            fontSize = 12.sp,
                            modifier = Modifier.padding(bottom = 3.dp),
                        )
                        Spacer(Modifier.weight(1f))
                        Text("Registrar comida", color = BrandGreen, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
                    }
                    Spacer(Modifier.height(7.dp))
                    Box(
                        Modifier
                            .fillMaxWidth()
                            .height(7.dp)
                            .clip(RoundedCornerShape(999.dp))
                            .background(TrenoSurface2)
                    ) {
                        Box(
                            Modifier
                                .fillMaxWidth(fraccion)
                                .height(7.dp)
                                .clip(RoundedCornerShape(999.dp))
                                .background(BrandGreen)
                        )
                    }
                    if (consumido <= 0.0) {
                        Spacer(Modifier.height(5.dp))
                        Text("Aún no has registrado comidas hoy. Toca para añadir la primera.", color = TrenoMuted, fontSize = 10.sp)
                    }
                }
                else -> {
                    Text("Sin objetivo diario", color = TrenoText, fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
                    Spacer(Modifier.height(2.dp))
                    Text(
                        "Revisa tus datos corporales y de nutrición en Perfil para calcular tus calorías.",
                        color = TrenoMuted,
                        fontSize = 11.sp,
                        lineHeight = 15.sp,
                    )
                }
            }
        }
    }
}

@Composable
private fun MiniStat(
    icon: ImageVector,
    tint: Color,
    value: String,
    label: String,
) {
    val shape = RoundedCornerShape(10.dp)
    Row(
        modifier = Modifier
            .clip(shape)
            .background(TrenoSurface2)
            .border(1.dp, TrenoBorder, shape)
            .padding(horizontal = 8.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(icon, contentDescription = null, tint = tint, modifier = Modifier.size(13.dp))
        Spacer(Modifier.width(5.dp))
        Column {
            Text(value, color = TrenoText, fontSize = 11.sp, fontWeight = FontWeight.SemiBold, maxLines = 1)
            Text(label, color = TrenoMuted, fontSize = 8.sp, letterSpacing = 0.6.sp)
        }
    }
}

@Composable
private fun AdherenceRing(
    progress: Float,
    centerText: String,
    size: Dp,
    strokeWidth: Dp,
) {
    val clamped = progress.coerceIn(0f, 1f)
    Box(modifier = Modifier.size(size), contentAlignment = Alignment.Center) {
        Canvas(modifier = Modifier.matchParentSize()) {
            val stroke = strokeWidth.toPx()
            val diameter = this.size.minDimension - stroke
            val topLeft = Offset((this.size.width - diameter) / 2f, (this.size.height - diameter) / 2f)
            val arcSize = Size(diameter, diameter)
            drawArc(
                color = BrandGreenTrack,
                startAngle = -90f,
                sweepAngle = 360f,
                useCenter = false,
                topLeft = topLeft,
                size = arcSize,
                style = Stroke(width = stroke, cap = StrokeCap.Round),
            )
            if (clamped > 0f) {
                drawArc(
                    brush = Brush.sweepGradient(
                        colors = listOf(BrandGreenSoft, BrandGreen, BrandGreenSoft),
                        center = Offset(this.size.width / 2f, this.size.height / 2f),
                    ),
                    startAngle = -90f,
                    sweepAngle = 360f * clamped,
                    useCenter = false,
                    topLeft = topLeft,
                    size = arcSize,
                    style = Stroke(width = stroke, cap = StrokeCap.Round),
                )
            }
        }
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(centerText, color = TrenoText, fontSize = 18.sp, fontWeight = FontWeight.Bold, lineHeight = 20.sp)
            Text("SEMANA", color = TrenoMuted, fontSize = 8.sp, fontWeight = FontWeight.Medium, letterSpacing = 0.8.sp)
        }
    }
}

@Composable
private fun CollapsibleSection(
    title: String,
    subtitle: String,
    icon: ImageVector,
    initiallyExpanded: Boolean = false,
    content: @Composable () -> Unit,
) {
    var expanded by remember { mutableStateOf(initiallyExpanded) }
    val shape = RoundedCornerShape(16.dp)
    Surface(
        color = TrenoSurface,
        shape = shape,
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, TrenoBorder, shape)
            .clickable { expanded = !expanded },
    ) {
        Column(Modifier.padding(14.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(34.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(TrenoSurface2),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(icon, contentDescription = null, tint = TrenoMuted, modifier = Modifier.size(17.dp))
                }
                Spacer(Modifier.width(10.dp))
                Column(Modifier.weight(1f)) {
                    Text(title, color = TrenoText, fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
                    Text(subtitle, color = TrenoMuted, fontSize = 11.sp, lineHeight = 15.sp)
                }
                Icon(
                    Icons.Rounded.ChevronRight,
                    contentDescription = if (expanded) "Contraer $title" else "Expandir $title",
                    tint = TrenoMuted,
                    modifier = Modifier
                        .size(20.dp)
                        .rotate(if (expanded) 90f else 0f),
                )
            }
            if (expanded) {
                Spacer(Modifier.height(12.dp))
                content()
            }
        }
    }
}

private fun buildPillars(xp: PillarXp): List<PillarUi> {
    val activo = when {
        xp.total <= 0 -> Pillar.FUERZA
        else -> Pillar.entries.maxByOrNull { xp.of(it) } ?: Pillar.FUERZA
    }
    fun ui(
        nombre: String,
        pilar: Pillar,
        start: Color,
        end: Color,
        track: Color,
    ): PillarUi {
        val nivel = pillarLevel(xp.of(pilar))
        return PillarUi(
            pillar = pilar,
            name = nombre,
            level = nivel.level,
            progress = nivel.progress,
            xp = nivel.xp,
            nextLevelXp = nivel.nextLevelXp,
            startColor = start,
            endColor = end,
            trackColor = track,
            active = xp.total > 0 && pilar == activo,
        )
    }
    return listOf(
        ui("Fuerza", Pillar.FUERZA, BrandGreenSoft, BrandGreen, BrandGreenTrack),
        ui("Cardio", Pillar.CARDIO, CardioStart, CardioEnd, CardioTrack),
        ui("Enfoque", Pillar.ENFOQUE, FocusStart, FocusEnd, FocusTrack),
    )
}

@Composable
private fun RecentSessionCard(
    session: SessionEntity,
    sets: List<SetEntryEntity>,
    weightUnit: WeightUnit,
    todayEpochDay: Long,
    esLocale: Locale,
    onOpen: () -> Unit,
) {
    val fin = session.finMillis ?: return
    val tipos = session.tipos.ifEmpty { listOf(session.tipo) }
    val shape = RoundedCornerShape(16.dp)
    val volumen = remember(sets) { sessionVolumeKg(sets) }
    val fecha = remember(session.inicioMillis, todayEpochDay, esLocale) {
        recentDateLabel(session.inicioMillis, todayEpochDay, esLocale)
    }
    Surface(
        color = TrenoSurface,
        shape = shape,
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, TrenoBorder, shape),
    ) {
        Column(Modifier.padding(14.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .width(4.dp)
                        .height(40.dp)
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
                    Text(
                        "$series$volumenTexto",
                        color = TrenoMuted,
                        fontSize = 11.sp,
                    )
                }
            }
            Spacer(Modifier.height(6.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End,
            ) {
                TextButton(
                    onClick = onOpen,
                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                ) {
                    Text("Ver sesión", color = BrandGreen, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                    Spacer(Modifier.width(2.dp))
                    Icon(
                        Icons.Rounded.ChevronRight,
                        contentDescription = null,
                        tint = BrandGreen,
                        modifier = Modifier.size(16.dp),
                    )
                }
            }
        }
    }
}
