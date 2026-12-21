package com.treno.app

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.content.ContextCompat
import androidx.lifecycle.ViewModelProvider
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.treno.app.data.model.DayStatus
import com.treno.app.data.model.WeightUnit
import com.treno.app.data.model.WorkoutType
import com.treno.app.data.progress.epochDayOfMillis
import com.treno.app.data.progress.pillarXpForSets
import com.treno.app.data.progress.recentSessions
import com.treno.app.data.progress.averageSessionMinutesOrFallback
import com.treno.app.data.progress.averageStrengthOneRmKg
import com.treno.app.data.progress.weeklyStreak
import com.treno.app.data.reminder.ReminderScheduler
import com.treno.app.data.voice.AssistantAction
import com.treno.app.data.voice.parseAssistantAction
import com.treno.app.ui.TrenoViewModel
import com.treno.app.ui.components.StartWorkoutDialog
import com.treno.app.ui.components.StartWorkoutRequest
import com.treno.app.ui.navigation.TrenoDestination
import com.treno.app.ui.screen.ExercisesScreen
import com.treno.app.ui.screen.HomeScreen
import com.treno.app.ui.screen.PlanActions
import com.treno.app.ui.screen.RecipesActions
import com.treno.app.ui.screen.NutritionAssistantRequest
import com.treno.app.ui.screen.NutritionScreen
import com.treno.app.ui.screen.OnboardingScreen
import com.treno.app.ui.screen.PlanScreen
import com.treno.app.ui.screen.ProfileScreen
import com.treno.app.ui.screen.ProgressScreen
import com.treno.app.ui.screen.TrainScreen
import com.treno.app.ui.theme.BrandGreen
import com.treno.app.ui.theme.TrenoBg
import com.treno.app.ui.theme.TrenoMuted
import com.treno.app.ui.theme.TrenoSurface
import com.treno.app.ui.theme.TrenoText
import com.treno.app.ui.theme.TrenoTheme
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.ZoneId
import java.time.format.TextStyle
import java.util.Locale
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow

private const val EJERCICIOS_ROUTE = "ejercicios"
private const val PERFIL_ROUTE = "perfil"

class MainActivity : ComponentActivity() {
    /** Petición venida del Asistente (App Actions), atajo o deep link: iniciar o ejecutar una orden. */
    private val pendingAssistantAction = MutableStateFlow<AssistantAction?>(null)

    override fun onCreate(savedInstanceState: Bundle?) {
        installSplashScreen()
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        handleAssistantIntent(intent)
        val viewModel: TrenoViewModel = ViewModelProvider(this)[TrenoViewModel::class.java]
        setContent {
            TrenoTheme {
                var showSplash by remember { mutableStateOf(true) }
                LaunchedEffect(Unit) {
                    delay(900)
                    showSplash = false
                }
                val assistantAction by pendingAssistantAction.collectAsState()
                Box(Modifier.fillMaxSize()) {
                    TrenoApp(
                        viewModel = viewModel,
                        assistantAction = assistantAction,
                        onAssistantActionHandled = { pendingAssistantAction.value = null },
                    )
                    if (showSplash) {
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(Color.Black),
                            contentAlignment = Alignment.Center
                        ) {
                            Image(
                                painter = painterResource(id = R.drawable.splash_logo),
                                contentDescription = "Treno",
                                modifier = Modifier.fillMaxWidth(0.78f),
                                contentScale = ContentScale.Fit
                            )
                        }
                    }
                }
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        handleAssistantIntent(intent)
    }

    /**
     * Detecta aperturas con intención de entrenar o de ejecutar una orden de la sesión:
     * App Actions del Asistente (`exerciseType`, `feature`, `comando`), deep link
     * `treno://entrenar/...` o acción propia.
     */
    private fun handleAssistantIntent(intent: Intent?) {
        intent ?: return
        val accion = parseAssistantAction(
            action = intent.action,
            exerciseName = intent.getStringExtra("exerciseType") ?: intent.getStringExtra("exercise_name"),
            feature = intent.getStringExtra("feature"),
            data = intent.dataString,
            extraTipos = intent.getStringExtra("tipos"),
            extraComando = intent.getStringExtra("comando")
                ?: intent.getStringExtra("command")
                ?: intent.getStringExtra("texto"),
        ) ?: return
        pendingAssistantAction.value = accion
    }
}

@Composable
fun TrenoApp(
    viewModel: TrenoViewModel,
    assistantAction: AssistantAction? = null,
    onAssistantActionHandled: () -> Unit = {},
) {
    val profileState by viewModel.profile.collectAsState()
    val profile = profileState

    // Primera vez: bienvenida en 3 pasos antes de entrar a la app.
    if (profile != null && !profile.onboardingDone) {
        OnboardingScreen(
            initialName = profile.nombre,
            initialGoal = profile.weeklyGoal,
            initialUnit = profile.weightUnit,
            onFinish = { nombre, objetivo, unidad ->
                viewModel.completeOnboarding(nombre, objetivo, unidad)
            },
            modifier = Modifier.fillMaxSize(),
        )
        return
    }

    val navController = rememberNavController()
    val backStack by navController.currentBackStackEntryAsState()
    val currentRoute = backStack?.destination?.route

    val exercises by viewModel.exercises.collectAsState()
    val sessions by viewModel.sessions.collectAsState()
    val standardPlan by viewModel.standardPlan.collectAsState()
    val standardPlanDays by viewModel.standardPlanDays.collectAsState()
    val typeExercises by viewModel.typeExercises.collectAsState()
    val activeSession by viewModel.activeSession.collectAsState()
    val activeSessionExercises by viewModel.activeSessionExercises.collectAsState()
    val activeSets by viewModel.activeSets.collectAsState()
    val allSets by viewModel.allSets.collectAsState()
    val allSessionExercises by viewModel.allSessionExercises.collectAsState()
    val dayPresets by viewModel.dayPresets.collectAsState()
    val bodyEntries by viewModel.bodyEntries.collectAsState()
    val dataMessage by viewModel.dataMessage.collectAsState()
    val weekStart = remember {
        LocalDate.now().with(DayOfWeek.MONDAY)
            .atStartOfDay(ZoneId.systemDefault()).toInstant().toEpochMilli()
    }
    val weekEnd = weekStart + 7L * 24 * 60 * 60 * 1000
    val sesionesSemana = sessions.count { it.finMillis != null && it.inicioMillis in weekStart until weekEnd }
    val hoy = remember { LocalDate.now() }
    val hoyEpochDay = hoy.toEpochDay()
    val esLocale = remember { Locale.forLanguageTag("es-ES") }
    val planSemana by remember(hoyEpochDay) {
        viewModel.planWeek(hoyEpochDay, hoyEpochDay + 6)
    }.collectAsState(initial = emptyList())
    val planHoy = planSemana.filter { it.fecha == hoyEpochDay }
    val tiposHoy = planHoy.firstOrNull()?.tipos ?: emptyList()
    val estadoHoy = planHoy.firstOrNull()?.estado
    val eventosRacha by remember(hoyEpochDay) {
        viewModel.events(hoyEpochDay - 7L * 260, hoyEpochDay)
    }.collectAsState(initial = emptyList())

    // Datos reales de Inicio: XP de pilares, racha, volumen, próximo entreno y recientes.
    val xp = remember(allSets, allSessionExercises, sessions) {
        pillarXpForSets(allSets, allSessionExercises, sessions)
    }
    val rachaSemanas = remember(sessions, eventosRacha, hoyEpochDay, profile?.weeklyGoal) {
        weeklyStreak(
            sessionEpochDays = sessions.filter { it.finMillis != null }
                .map { epochDayOfMillis(it.inicioMillis) },
            eventRanges = eventosRacha.map { it.fechaInicio to it.fechaFin },
            todayEpochDay = hoyEpochDay,
            weeklyGoal = profile?.weeklyGoal ?: 4,
        )
    }
    val fuerzaSemanaKg = remember(allSets, allSessionExercises, sessions, hoyEpochDay) {
        val lunes = hoy.with(DayOfWeek.MONDAY).toEpochDay()
        averageStrengthOneRmKg(allSets, allSessionExercises, sessions, lunes)
    }
    val sesionesRecientes = remember(sessions, hoyEpochDay) {
        recentSessions(sessions, hoyEpochDay, days = 2)
    }
    val proximoPlan = planSemana.firstOrNull {
        it.fecha > hoyEpochDay &&
            it.estado == DayStatus.NORMAL &&
            it.tipos.isNotEmpty() &&
            it.tipos != listOf(WorkoutType.DESCANSO)
    }
    val proximoDia = remember(proximoPlan?.fecha, esLocale) {
        proximoPlan?.let { dia ->
            val texto = LocalDate.ofEpochDay(dia.fecha).dayOfWeek
                .getDisplayName(TextStyle.FULL, esLocale)
            texto.replaceFirstChar { if (it.isLowerCase()) it.titlecase(esLocale) else it.toString() }
        }.orEmpty()
    }
    var startRequest by remember { mutableStateOf<StartWorkoutRequest?>(null) }
    var nutritionRequest by remember { mutableStateOf<NutritionAssistantRequest?>(null) }
    val navigateToTrain: () -> Unit = {
        navController.navigate(TrenoDestination.Entrenar.route) {
            popUpTo(TrenoDestination.Inicio.route) { saveState = true }
            launchSingleTop = true
            restoreState = true
        }
    }

    // ---- Notificación de sesión en curso ----
    // Pide permiso de notificaciones (Android 13+) al iniciar una sesión, para poder mostrar
    // el cronómetro persistente y el aviso de sesión más larga que el promedio.
    val appContext = LocalContext.current
    val permisoNotificaciones = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { }
    LaunchedEffect(activeSession?.id) {
        if (activeSession != null && Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
            ContextCompat.checkSelfPermission(appContext, Manifest.permission.POST_NOTIFICATIONS) !=
            PackageManager.PERMISSION_GRANTED
        ) {
            permisoNotificaciones.launch(Manifest.permission.POST_NOTIFICATIONS)
        }
    }
    LaunchedEffect(activeSession?.id, sessions.size) {
        val sesion = activeSession
        if (sesion == null) {
            ReminderScheduler.cancelWorkoutNotifications(appContext)
            return@LaunchedEffect
        }
        val promedio = averageSessionMinutesOrFallback(sessions)
        val titulo = "Entrenando · " +
            sesion.tipos.ifEmpty { listOf(sesion.tipo) }.joinToString(" + ") { it.label }
        var ultimoMinuto = -1
        var ultimoExcedido = false
        var ultimoAvisoMin = Int.MIN_VALUE
        while (true) {
            val ahora = System.currentTimeMillis()
            val minutos = ((ahora - sesion.inicioMillis).coerceAtLeast(0L) / 60_000L).toInt()
            val excedido = minutos > promedio
            if (minutos != ultimoMinuto || excedido != ultimoExcedido) {
                ReminderScheduler.showWorkoutOngoing(
                    context = appContext,
                    titulo = titulo,
                    inicioMillis = sesion.inicioMillis,
                    overtime = excedido,
                    averageMinutes = promedio,
                )
                ultimoMinuto = minutos
                ultimoExcedido = excedido
            }
            if (excedido) {
                // Aviso al pasarse del promedio y, si sigue abierta, como máximo cada hora.
                val tocaAviso = ultimoAvisoMin == Int.MIN_VALUE || minutos - ultimoAvisoMin >= 60
                if (tocaAviso) {
                    ReminderScheduler.showWorkoutOvertimeAlert(appContext, titulo, minutos, promedio)
                    ultimoAvisoMin = minutos
                }
            }
            delay(1000)
        }
    }

    // Acción pedida desde el Asistente de Google / atajo / deep link:
    // - Start: abre Entrenar y arranca la sesión recomendada (de hoy o del tipo pedido).
    // - SessionCommand: con sesión activa abre Entrenar y la sesión ejecuta la orden;
    //   sin sesión activa solo abre Entrenar (no inicia nada).
    LaunchedEffect(assistantAction, profileState?.onboardingDone) {
        val accion = assistantAction ?: return@LaunchedEffect
        val perfil = profileState
        if (perfil == null || !perfil.onboardingDone) return@LaunchedEffect
        when (accion) {
            is AssistantAction.Start -> {
                // Lee el plan de hoy directamente de la base de datos para no depender de si
                // los flujos de la pantalla ya emitieron (arranques en frío desde el Asistente).
                val planDeHoy = if (accion.tipos.isEmpty()) viewModel.planDayFor(hoyEpochDay) else null
                val tiposHoyActivos = planDeHoy?.tipos.orEmpty().filter { it != WorkoutType.DESCANSO }
                val tipos = accion.tipos.ifEmpty { tiposHoyActivos }
                if (tipos.isNotEmpty()) {
                    viewModel.startSession(tipos, planDeHoy?.id, null)
                }
                navigateToTrain()
                onAssistantActionHandled()
            }
            is AssistantAction.SessionCommand -> {
                navigateToTrain()
                if (activeSession == null) onAssistantActionHandled()
            }
            is AssistantAction.RegistrarComida -> {
                nutritionRequest = NutritionAssistantRequest(
                    texto = accion.texto,
                    escanear = accion.escanear,
                )
                navController.navigate(TrenoDestination.Nutricion.route) {
                    popUpTo(TrenoDestination.Inicio.route) { saveState = true }
                    launchSingleTop = true
                    restoreState = true
                }
                onAssistantActionHandled()
            }
        }
    }

    Scaffold(
        containerColor = TrenoBg,
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        bottomBar = {
            NavigationBar(
                containerColor = TrenoSurface,
                tonalElevation = 0.dp,
            ) {
                TrenoDestination.entries.forEach { destination ->
                    val selected = currentRoute == destination.route
                    val isCenter = destination == TrenoDestination.Entrenar
                    NavigationBarItem(
                        selected = selected,
                        onClick = {
                            if (currentRoute != destination.route) {
                                navController.navigate(destination.route) {
                                    popUpTo(TrenoDestination.Inicio.route) { saveState = true }
                                    launchSingleTop = true
                                    restoreState = true
                                }
                            }
                        },
                        icon = {
                            if (isCenter) {
                                Box(
                                    modifier = Modifier
                                        .size(44.dp)
                                        .background(BrandGreen, CircleShape),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Add,
                                        contentDescription = destination.label,
                                        tint = Color(0xFF182108),
                                        modifier = Modifier.size(22.dp)
                                    )
                                }
                            } else {
                                Icon(destination.icon, contentDescription = destination.label)
                            }
                        },
                        label = { if (!isCenter) Text(destination.label, fontSize = 10.sp) },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = TrenoText,
                            selectedTextColor = TrenoText,
                            unselectedIconColor = TrenoMuted,
                            unselectedTextColor = TrenoMuted,
                            indicatorColor = Color.Transparent,
                        )
                    )
                }
            }
        }
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = TrenoDestination.Inicio.route,
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .statusBarsPadding()
        ) {
            composable(TrenoDestination.Inicio.route) {
                HomeScreen(
                    nombre = profile?.nombre.orEmpty(),
                    fotoPerfil = profile?.fotoPerfil,
                    onOpenProfile = {
                        navController.navigate(PERFIL_ROUTE) { launchSingleTop = true }
                    },
                    unidad = profile?.weightUnit?.label ?: "kg",
                    weightUnit = profile?.weightUnit ?: WeightUnit.KG,
                    objetivoSemanal = profile?.weeklyGoal ?: 4,
                    sesionesSemana = sesionesSemana,
                    tiposHoy = tiposHoy,
                    estadoHoy = estadoHoy,
                    diaSemanaHoy = hoy.dayOfWeek
                        .getDisplayName(TextStyle.FULL, esLocale)
                        .uppercase(esLocale),
                    xp = xp,
                    rachaSemanas = rachaSemanas,
                    fuerzaSemanaKg = fuerzaSemanaKg,
                    proximoTipos = proximoPlan?.tipos.orEmpty(),
                    proximoDia = proximoDia,
                    sesionesRecientes = sesionesRecientes,
                    sessionExercises = allSessionExercises,
                    sets = allSets,
                    exercises = exercises,
                    entrenando = activeSession != null,
                    hayEntrenoHoy = tiposHoy.any { it != WorkoutType.DESCANSO },
                    onStartWorkout = {
                        val tipos = tiposHoy.filter { it != WorkoutType.DESCANSO }
                        when {
                            activeSession != null -> navigateToTrain()
                            tipos.isNotEmpty() -> {
                                startRequest = StartWorkoutRequest(
                                    tipos = tipos,
                                    planDayId = planHoy.firstOrNull()?.id,
                                    diaSemana = hoy.dayOfWeek.value - 1,
                                )
                            }
                            else -> navigateToTrain()
                        }
                    },
                    onUpdateSet = { id, input -> viewModel.updateSet(id, input) },
                    onDeleteSet = { id -> viewModel.deleteSet(id) },
                    onDeleteSession = { id -> viewModel.deleteSession(id) },
                )
            }
            composable(TrenoDestination.Plan.route) {
                PlanScreen(
                    planWeek = viewModel::planWeek,
                    events = viewModel::events,
                    resolutions = viewModel::resolutions,
                    standardPlan = standardPlan,
                    standardDays = standardPlanDays,
                    onSetDay = { fecha, tipos -> viewModel.setPlanDay(fecha, tipos) },
                    onClearDay = { fecha -> viewModel.clearPlanDay(fecha) },
                    onAddEvent = { inicio, fin, motivo -> viewModel.addEvent(inicio, fin, motivo) },
                    onDeleteEvent = { id -> viewModel.deleteEvent(id) },
                    onSkipEventDay = { eventId, fecha -> viewModel.skipEventDay(eventId, fecha) },
                    onMoveEventDay = { eventId, fecha -> viewModel.moveEventDay(eventId, fecha) },
                    onUndoResolution = { id -> viewModel.undoResolution(id) },
                    onSetStandardDay = { dia, tipos -> viewModel.setStandardDay(dia, tipos) },
                    onApplyStandard = { weekStart -> viewModel.applyStandardToWeek(weekStart) },
                    onSaveCurrentWeekAsStandard = { weekStart -> viewModel.saveCurrentWeekAsStandard(weekStart) },
                )
            }
            composable(TrenoDestination.Entrenar.route) {
                TrainScreen(
                    activeSession = activeSession,
                    sessionExercises = activeSessionExercises,
                    activeSets = activeSets,
                    allSets = allSets,
                    allSessionExercises = allSessionExercises,
                    sessions = sessions,
                    exercises = exercises,
                    typeExercises = typeExercises,
                    todayTypes = tiposHoy,
                    todayPlanDayId = planHoy.firstOrNull()?.id,
                    weightUnit = profile?.weightUnit ?: WeightUnit.KG,
                    onRequestStart = { tipos, planDayId ->
                        startRequest = StartWorkoutRequest(
                            tipos = tipos,
                            planDayId = planDayId,
                            diaSemana = hoy.dayOfWeek.value - 1,
                        )
                    },
                    onStartByVoice = { tipos, planDayId ->
                        viewModel.startSession(tipos, planDayId, null)
                    },
                    onAddSessionExercise = { sessionId, exerciseId ->
                        viewModel.addSessionExercise(sessionId, exerciseId)
                    },
                    onRemoveSessionExercise = { id -> viewModel.removeSessionExercise(id) },
                    onUpdateNotes = { id, notas -> viewModel.updateSessionExerciseNotes(id, notas) },
                    onSetRest = { id, segundos -> viewModel.setSessionExerciseRest(id, segundos) },
                    onExtendRest = { id -> viewModel.extendRest(id) },
                    onSkipRest = { id -> viewModel.skipRest(id) },
                    onRegisterSet = { id, input -> viewModel.registerSet(id, input) },
                    onUpdateSet = { id, input -> viewModel.updateSet(id, input) },
                    onDeleteSet = { id -> viewModel.deleteSet(id) },
                    onMoveSet = { id, delta -> viewModel.moveSet(id, delta) },
                    onFinishSession = { id, completada, motivo, sensacion ->
                        viewModel.finishSession(id, completada, motivo, sensacion)
                    },
                    onDiscardSession = { id -> viewModel.discardSession(id) },
                    onDeleteSession = { id -> viewModel.deleteSession(id) },
                    avisoDescanso = profile?.avisoDescanso ?: true,
                    assistantCommand = (assistantAction as? AssistantAction.SessionCommand)?.texto,
                    onAssistantCommandHandled = onAssistantActionHandled,
                )
            }
            composable(TrenoDestination.Progreso.route) {
                ProgressScreen(
                    sessions = sessions,
                    sessionExercises = allSessionExercises,
                    allSets = allSets,
                    rachaSemanas = rachaSemanas,
                    weightUnit = profile?.weightUnit ?: WeightUnit.KG,
                    profile = profile,
                    bodyEntries = bodyEntries,
                    onUpdateSet = { id, input -> viewModel.updateSet(id, input) },
                    onDeleteSet = { id -> viewModel.deleteSet(id) },
                    onDeleteSession = { id -> viewModel.deleteSession(id) },
                    onUpdateBodyEntry = { id, pesoKg, grasaPct, musculoKg, cuello, cintura, cadera, pecho, brazo ->
                        viewModel.updateBodyEntry(id, pesoKg, grasaPct, musculoKg, cuello, cintura, cadera, pecho, brazo)
                    },
                    onDeleteBodyEntry = { id -> viewModel.deleteBodyEntry(id) },
                )
            }
            composable(PERFIL_ROUTE) {
                ProfileScreen(
                    profile = profile,
                    exerciseCount = exercises.size,
                    onBack = {
                        if (!navController.popBackStack()) {
                            navController.navigate(TrenoDestination.Inicio.route) {
                                launchSingleTop = true
                            }
                        }
                    },
                    onSavePhoto = { ruta -> viewModel.updateProfilePhoto(ruta) },
                    onChangeUnit = { viewModel.setWeightUnit(it) },
                    onChangeGoal = { viewModel.setWeeklyGoal(it) },
                    onOpenExercises = {
                        navController.navigate(EJERCICIOS_ROUTE) { launchSingleTop = true }
                    },
                    onSaveBody = { pesoKg, alturaCm, edad, sexo, cuelloCm, cinturaCm, caderaCm, pechoCm, brazoCm ->
                        viewModel.updateBodyData(
                            pesoKg, alturaCm, edad, sexo,
                            cuelloCm, cinturaCm, caderaCm, pechoCm, brazoCm,
                        )
                    },
                    onSaveManualComposition = { grasaPct, musculoKg ->
                        viewModel.saveManualComposition(grasaPct, musculoKg)
                    },
                    onClearManualComposition = { viewModel.clearManualComposition() },
                    onSaveName = { nombre -> viewModel.updateName(nombre) },
                    onSaveNutrition = { pais, objetivo, ritmo, comidas, restricciones, evitados, actividad ->
                        viewModel.saveNutritionProfile(
                            pais = pais,
                            objetivoNutricion = objetivo,
                            ritmoNutricion = ritmo,
                            comidasPorDia = comidas,
                            restriccionesNutricion = restricciones,
                            alimentosEvitados = evitados,
                            actividadDiaria = actividad,
                        )
                    },
                    onChangeReminder = { activo, hora, minuto ->
                        viewModel.setReminder(activo, hora, minuto)
                    },
                    onChangeRestAlert = { activo -> viewModel.setRestAlert(activo) },
                    onChangeWeeklySummary = { activo -> viewModel.setWeeklySummary(activo) },
                    onChangeWeeklyNutritionSummary = { activo -> viewModel.setWeeklyNutritionSummary(activo) },
                    backupMessage = dataMessage,
                    onExportJson = { uri -> viewModel.exportBackupJson(uri) },
                    onExportCsv = { uri -> viewModel.exportBackupCsv(uri) },
                    onExportNutritionCsv = { uri -> viewModel.exportNutritionCsv(uri) },
                    onImportJson = { uri -> viewModel.importBackupJson(uri) },
                    onRestoreLocal = { viewModel.restoreLatestLocalBackup() },
                    onDeleteAllData = { viewModel.deleteAllData() },
                    onClearBackupMessage = { viewModel.clearDataMessage() },
                )
            }
            composable(TrenoDestination.Nutricion.route) {
                NutritionScreen(
                    profile = profile,
                    onOpenProfile = {
                        navController.navigate(PERFIL_ROUTE) { launchSingleTop = true }
                    },
                    onSearchFoods = { query, pais -> viewModel.searchFoods(query, pais) },
                    onLookupBarcode = { codigo, pais -> viewModel.lookupBarcode(codigo, pais) },
                    onLoadDay = { fecha -> viewModel.dayDiary(fecha) },
                    onAddMealItem = { fecha, tipo, foodId, cantidad, unidad, gramos ->
                        viewModel.addMealItem(fecha, tipo, foodId, cantidad, unidad, gramos)
                    },
                    onUpdateMealItem = { itemId, gramos -> viewModel.updateMealItem(itemId, gramos) },
                    onDeleteMealItem = { itemId -> viewModel.deleteMealItem(itemId) },
                    onToggleFavorite = { foodId -> viewModel.toggleFoodFavorite(foodId) },
                    onAddCustomFood = { input -> viewModel.addCustomFood(input) },
                    onLoadMyFoods = { filtro, query -> viewModel.myFoods(filtro, query) },
                    onLoadFood = { id -> viewModel.foodItem(id) },
                    onInterpretMeal = { texto, pais, hora, origen ->
                        viewModel.interpretMeal(texto, pais, hora, origen)
                    },
                    onConfirmMeal = { fecha, tipo, origen, descripcion, items ->
                        viewModel.confirmAssistantMeal(fecha, tipo, origen, descripcion, items)
                    },
                    onLoadInsights = { perfilActual, hoy -> viewModel.nutritionInsights(perfilActual, hoy) },
                    onLoadReminderConfig = { viewModel.mealReminderConfig() },
                    onSaveReminders = { activo, slots -> viewModel.saveMealReminderConfig(activo, slots) },
                    onAddRecipeToDiary = { fecha, tipo, receta ->
                        viewModel.addRecipeToDiary(fecha, tipo, receta)
                    },
                    recipesActions = RecipesActions(
                        loadUserRecipes = { viewModel.userRecipes() },
                        addUserRecipe = { input -> viewModel.addUserRecipe(input) },
                        deleteUserRecipe = { id -> viewModel.deleteUserRecipe(id) },
                        addRecipeToShopping = { receta -> viewModel.addRecipeToShopping(receta) },
                    ),
                    planActions = PlanActions(
                        loadSavedMeals = { viewModel.savedMeals() },
                        saveMealAsSaved = { fecha, tipo, nombre -> viewModel.saveMealAsSaved(fecha, tipo, nombre) },
                        deleteSavedMeal = { id -> viewModel.deleteSavedMeal(id) },
                        registerSavedMeal = { fecha, tipo, id -> viewModel.registerSavedMeal(fecha, tipo, id) },
                        loadPlan = { viewModel.currentPlan() },
                        generatePlan = { dias, perfil -> viewModel.generateMealPlan(dias, perfil) },
                        setCravingsForDay = { dia, cocina, perfil -> viewModel.setCravingsForDay(dia, cocina, perfil) },
                        deletePlan = { viewModel.deleteCurrentPlan() },
                        swapMeal = { mealId, perfil -> viewModel.swapPlanMeal(mealId, perfil) },
                        addPlanMealToDiary = { fecha, mealId -> viewModel.addPlanMealToDiary(fecha, mealId) },
                        addPlanDayToDiary = { fecha, dia -> viewModel.addPlanDayToDiary(fecha, dia) },
                        removeMealItems = { ids -> viewModel.removeMealItems(ids) },
                        loadShopping = { viewModel.shoppingItems() },
                        generateShoppingFromPlan = { viewModel.generateShoppingFromPlan() },
                        toggleShopping = { id, marcado -> viewModel.setShoppingItemChecked(id, marcado) },
                        deleteShopping = { id -> viewModel.deleteShoppingItem(id) },
                        deleteCheckedShopping = { viewModel.deleteCheckedShoppingItems() },
                        clearShopping = { viewModel.clearShoppingItems() },
                    ),
                    assistantCommand = nutritionRequest,
                    onAssistantCommandHandled = { nutritionRequest = null },
                )
            }
            composable(EJERCICIOS_ROUTE) {
                ExercisesScreen(
                    exercises = exercises,
                    typeExercises = typeExercises,
                    onBack = { navController.popBackStack() },
                    onAddExercise = { draft -> viewModel.addCustomExercise(draft) },
                    onDeleteExercise = { id -> viewModel.deleteOwnExercise(id) },
                    onToggleTypeExercise = { tipo, exerciseId ->
                        viewModel.toggleTypeExercise(tipo, exerciseId)
                    },
                )
            }
        }
    }

    startRequest?.let { request ->
        StartWorkoutDialog(
            request = request,
            exercises = exercises,
            typeExercises = typeExercises,
            dayPresets = dayPresets,
            onConfirm = { exerciseIds, guardarDia ->
                if (guardarDia != null && exerciseIds != null) {
                    viewModel.saveDayPreset(guardarDia, exerciseIds)
                }
                viewModel.startSession(request.tipos, request.planDayId, exerciseIds)
                startRequest = null
                navigateToTrain()
            },
            onDeletePreset = { dia -> viewModel.deleteDayPreset(dia) },
            onDismiss = { startRequest = null },
        )
    }
}
