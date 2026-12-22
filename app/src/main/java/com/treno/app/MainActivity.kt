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
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.FitnessCenter
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Restaurant
import androidx.compose.material.icons.rounded.ShowChart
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
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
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
import com.treno.app.data.model.TipoComida
import com.treno.app.data.model.WeightUnit
import com.treno.app.data.model.WorkoutType
import com.treno.app.data.nutrition.DayDiary
import com.treno.app.data.nutrition.RecipeBook
import com.treno.app.data.nutrition.Receta
import com.treno.app.data.nutrition.nutritionProfileComplete
import com.treno.app.data.nutrition.nutritionTargetFor
import com.treno.app.data.nutrition.tipoComidaPorHora
import com.treno.app.data.progress.epochDayOfMillis
import com.treno.app.data.progress.pillarXpForSets
import com.treno.app.data.progress.recentSessions
import com.treno.app.data.progress.averageSessionMinutesOrFallback
import com.treno.app.data.progress.averageStrengthOneRmKg
import com.treno.app.data.progress.weeklyStreak
import com.treno.app.data.reminder.MealReminderConfig
import com.treno.app.data.reminder.MealReminderSlot
import com.treno.app.data.reminder.ReminderScheduler
import com.treno.app.data.voice.AssistantAction
import com.treno.app.data.voice.parseAssistantAction
import com.treno.app.ui.TrenoViewModel
import com.treno.app.ui.components.ShortcutItem
import com.treno.app.ui.components.ShortcutsSheet
import com.treno.app.ui.components.StartWorkoutDialog
import com.treno.app.ui.components.StartWorkoutRequest
import com.treno.app.ui.components.SubtabsRow
import com.treno.app.ui.components.TrainQuickSheet
import com.treno.app.ui.components.TrenoBottomBar
import com.treno.app.ui.navigation.NutritionTab
import com.treno.app.ui.navigation.ProgresoSeccion
import com.treno.app.ui.navigation.TrenoDestination
import com.treno.app.ui.navigation.contieneRuta
import com.treno.app.ui.screen.ExercisesScreen
import com.treno.app.ui.screen.HomeScreen
import com.treno.app.ui.screen.MealPlanDialog
import com.treno.app.ui.screen.MealReminderDialog
import com.treno.app.ui.screen.PlanActions
import com.treno.app.ui.screen.RecipesActions
import com.treno.app.ui.screen.RecipesDialog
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
import java.time.LocalTime
import java.time.ZoneId
import java.time.format.TextStyle
import java.util.Locale
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.launch

private const val EJERCICIOS_ROUTE = "ejercicios"
private const val PERFIL_ROUTE = "perfil"
private const val NUTRICION_PLAN_ROUTE = "nutricion/plan"
private const val NUTRICION_COMPRA_ROUTE = "nutricion/compra"
private const val NUTRICION_RECETARIO_ROUTE = "nutricion/recetario"
private const val NUTRICION_RECORDATORIOS_ROUTE = "nutricion/recordatorios"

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
    val appScope = rememberCoroutineScope()
    var homeScrollSignal by remember { mutableIntStateOf(0) }
    var planScrollSignal by remember { mutableIntStateOf(0) }
    var progressScrollSignal by remember { mutableIntStateOf(0) }
    var nutritionScrollSignal by remember { mutableIntStateOf(0) }
    var seccionProgreso by remember { mutableStateOf(ProgresoSeccion.Resumen) }
    var showTrainSheet by remember { mutableStateOf(false) }
    var shortcutsDestino by remember { mutableStateOf<TrenoDestination?>(null) }
    var recetaInicialRuta by remember { mutableStateOf<Long?>(null) }
    val hoyDiary by produceState<DayDiary?>(initialValue = null, hoyEpochDay, currentRoute) {
        value = runCatching { viewModel.dayDiary(hoyEpochDay) }.getOrNull()
    }
    val nutricionCompleta = remember(profile) { nutritionProfileComplete(profile) }
    val nutricionTarget = remember(profile) { nutritionTargetFor(profile) }
    val tiempoEstimadoMin = remember(sessions) { averageSessionMinutesOrFallback(sessions) }

    val navigateToTrain: () -> Unit = {
        navController.navigate(TrenoDestination.Entrenar.route) {
            popUpTo(TrenoDestination.Inicio.route) { saveState = true }
            launchSingleTop = true
            restoreState = true
        }
    }
    val abrirNutricionPrincipal: () -> Unit = {
        if (!navController.popBackStack(TrenoDestination.Nutricion.route, inclusive = false)) {
            navController.navigate(TrenoDestination.Nutricion.route) {
                popUpTo(TrenoDestination.Inicio.route) { saveState = true }
                launchSingleTop = true
                restoreState = true
            }
        }
    }
    val abrirNutricionSubruta: (String) -> Unit = { ruta ->
        navController.navigate(ruta) {
            popUpTo(TrenoDestination.Nutricion.route) { inclusive = false }
            launchSingleTop = true
        }
    }
    val cerrarRutaNutricion: () -> Unit = {
        if (!navController.popBackStack(TrenoDestination.Nutricion.route, inclusive = false)) {
            val actual = currentRoute
            if (actual != null) {
                navController.navigate(TrenoDestination.Nutricion.route) {
                    popUpTo(actual) { inclusive = true }
                    launchSingleTop = true
                }
            } else {
                navController.navigate(TrenoDestination.Nutricion.route) { launchSingleTop = true }
            }
        }
    }
    val irATabNutricion: (NutritionTab) -> Unit = { tab ->
        when (tab) {
            NutritionTab.Diario -> abrirNutricionPrincipal()
            NutritionTab.Plan -> {
                if (currentRoute == NUTRICION_PLAN_ROUTE) {
                    navController.navigate(NUTRICION_PLAN_ROUTE) {
                        popUpTo(NUTRICION_PLAN_ROUTE) { inclusive = true }
                        launchSingleTop = true
                    }
                } else {
                    abrirNutricionSubruta(NUTRICION_PLAN_ROUTE)
                }
            }
            NutritionTab.Recetario -> {
                recetaInicialRuta = null
                if (currentRoute == NUTRICION_RECETARIO_ROUTE) {
                    navController.navigate(NUTRICION_RECETARIO_ROUTE) {
                        popUpTo(NUTRICION_RECETARIO_ROUTE) { inclusive = true }
                        launchSingleTop = true
                    }
                } else {
                    abrirNutricionSubruta(NUTRICION_RECETARIO_ROUTE)
                }
            }
            NutritionTab.Compra -> {
                if (currentRoute == NUTRICION_COMPRA_ROUTE) {
                    navController.navigate(NUTRICION_COMPRA_ROUTE) {
                        popUpTo(NUTRICION_COMPRA_ROUTE) { inclusive = true }
                        launchSingleTop = true
                    }
                } else {
                    abrirNutricionSubruta(NUTRICION_COMPRA_ROUTE)
                }
            }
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
                val seccion = accion.seccion
                val abrirAsistente = accion.texto != null || accion.escanear
                if (abrirAsistente) {
                    nutritionRequest = NutritionAssistantRequest(
                        texto = accion.texto,
                        escanear = accion.escanear,
                    )
                }
                when (seccion) {
                    "plan" -> navController.navigate(NUTRICION_PLAN_ROUTE) {
                        popUpTo(TrenoDestination.Inicio.route) { saveState = true }
                        launchSingleTop = true
                    }
                    "compra" -> navController.navigate(NUTRICION_COMPRA_ROUTE) {
                        popUpTo(TrenoDestination.Inicio.route) { saveState = true }
                        launchSingleTop = true
                    }
                    "recetario" -> {
                        recetaInicialRuta = null
                        navController.navigate(NUTRICION_RECETARIO_ROUTE) {
                            popUpTo(TrenoDestination.Inicio.route) { saveState = true }
                            launchSingleTop = true
                        }
                    }
                    "recordatorios" -> navController.navigate(NUTRICION_RECORDATORIOS_ROUTE) {
                        popUpTo(TrenoDestination.Inicio.route) { saveState = true }
                        launchSingleTop = true
                    }
                    else -> navController.navigate(TrenoDestination.Nutricion.route) {
                        popUpTo(TrenoDestination.Inicio.route) { saveState = true }
                        launchSingleTop = true
                        restoreState = true
                    }
                }
                onAssistantActionHandled()
            }
        }
    }

    val planActions = PlanActions(
        loadSavedMeals = { viewModel.savedMeals() },
        saveMealAsSaved = { fecha, tipo, nombre -> viewModel.saveMealAsSaved(fecha, tipo, nombre) },
        deleteSavedMeal = { id -> viewModel.deleteSavedMeal(id) },
        registerSavedMeal = { fecha, tipo, id -> viewModel.registerSavedMeal(fecha, tipo, id) },
        loadPlan = { viewModel.currentPlan() },
        generatePlan = { dias, perfil -> viewModel.generateMealPlan(dias, perfil) },
        setCravingsForDay = { dia, cocina, perfil -> viewModel.setCravingsForDay(dia, cocina, perfil) },
        setMealCravings = { dia, mealId, cocina, perfil ->
            viewModel.setMealCravingsForDay(dia, mealId, cocina, perfil)
        },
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
    )
    val recipesActions = RecipesActions(
        loadUserRecipes = { viewModel.userRecipes() },
        addUserRecipe = { input -> viewModel.addUserRecipe(input) },
        deleteUserRecipe = { id -> viewModel.deleteUserRecipe(id) },
        addRecipeToShopping = { receta -> viewModel.addRecipeToShopping(receta) },
    )

    Scaffold(
        containerColor = TrenoBg,
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        bottomBar = {
            TrenoBottomBar(
                currentRoute = currentRoute,
                onSelect = { destination ->
                    when (destination) {
                        TrenoDestination.Entrenar -> showTrainSheet = true
                        else -> {
                            val esActual = destination.contieneRuta(currentRoute)
                            when {
                                esActual && currentRoute == destination.route -> when (destination) {
                                    TrenoDestination.Inicio -> homeScrollSignal += 1
                                    TrenoDestination.Plan -> planScrollSignal += 1
                                    TrenoDestination.Progreso -> progressScrollSignal += 1
                                    TrenoDestination.Nutricion -> nutritionScrollSignal += 1
                                    else -> Unit
                                }
                                destination == TrenoDestination.Nutricion && esActual -> abrirNutricionPrincipal()
                                else -> navController.navigate(destination.route) {
                                    popUpTo(TrenoDestination.Inicio.route) { saveState = true }
                                    launchSingleTop = true
                                    restoreState = true
                                }
                            }
                        }
                    }
                },
                onLongPress = { destination ->
                    if (destination == TrenoDestination.Entrenar) {
                        showTrainSheet = true
                    } else {
                        shortcutsDestino = destination
                    }
                },
            )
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
                    nutricionCompleta = nutricionCompleta,
                    nutricionKcal = hoyDiary?.totals?.kcal,
                    nutricionObjetivoKcal = nutricionTarget?.kcal,
                    tiempoEstimadoMin = tiempoEstimadoMin,
                    scrollToTopSignal = homeScrollSignal,
                    onOpenNutrition = abrirNutricionPrincipal,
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
                    scrollToTopSignal = planScrollSignal,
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
                    seccion = seccionProgreso,
                    onSeccionChange = { seccionProgreso = it },
                    scrollToTopSignal = progressScrollSignal,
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
                    onSaveNutrition = { pais, objetivo, ritmo, comidas, restricciones, evitados, actividad,
                        macrosPorTipoDia, entrenoKcal, entrenoProte, entrenoCarb, entrenoGras,
                        descansoKcal, descansoProte, descansoCarb, descansoGras ->
                        viewModel.saveNutritionProfile(
                            pais = pais,
                            objetivoNutricion = objetivo,
                            ritmoNutricion = ritmo,
                            comidasPorDia = comidas,
                            restriccionesNutricion = restricciones,
                            alimentosEvitados = evitados,
                            actividadDiaria = actividad,
                            macrosPorTipoDia = macrosPorTipoDia,
                            objetivoEntrenoKcal = entrenoKcal,
                            objetivoEntrenoProteG = entrenoProte,
                            objetivoEntrenoCarbG = entrenoCarb,
                            objetivoEntrenoGrasG = entrenoGras,
                            objetivoDescansoKcal = descansoKcal,
                            objetivoDescansoProteG = descansoProte,
                            objetivoDescansoCarbG = descansoCarb,
                            objetivoDescansoGrasG = descansoGras,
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
                    recipesActions = recipesActions,
                    planActions = planActions,
                    assistantCommand = nutritionRequest,
                    onAssistantCommandHandled = { nutritionRequest = null },
                    onOpenPlan = { abrirNutricionSubruta(NUTRICION_PLAN_ROUTE) },
                    onOpenCompra = { abrirNutricionSubruta(NUTRICION_COMPRA_ROUTE) },
                    onOpenRecetario = { id ->
                        recetaInicialRuta = id
                        abrirNutricionSubruta(NUTRICION_RECETARIO_ROUTE)
                    },
                    onOpenRecordatorios = { abrirNutricionSubruta(NUTRICION_RECORDATORIOS_ROUTE) },
                    onLoadDayType = { fecha -> viewModel.tipoDiaEntreno(fecha) },
                    onLoadQuickSuggestions = { ayer -> viewModel.quickFoodSuggestions(ayer) },
                    onCopyMeal = { origenFecha, origenTipo, destinoFecha, destinoTipo ->
                        viewModel.copyMeal(origenFecha, origenTipo, destinoFecha, destinoTipo)
                    },
                    onCopyDay = { origenFecha, destinoFecha ->
                        viewModel.copyDay(origenFecha, destinoFecha)
                    },
                    onMoveMealItem = { itemId, tipoDestino -> viewModel.moveMealItem(itemId, tipoDestino) },
                    scrollToTopSignal = nutritionScrollSignal,
                )
            }
            composable(NUTRICION_PLAN_ROUTE) {
                NutricionPlanRoute(
                    profile = profile,
                    initialTab = 0,
                    fechaHoy = hoyEpochDay,
                    actions = planActions,
                    recipesActions = recipesActions,
                    onTabNutricion = irATabNutricion,
                    onClose = cerrarRutaNutricion,
                    onOpenRecipe = { id ->
                        recetaInicialRuta = id
                        abrirNutricionSubruta(NUTRICION_RECETARIO_ROUTE)
                    },
                )
            }
            composable(NUTRICION_COMPRA_ROUTE) {
                NutricionPlanRoute(
                    profile = profile,
                    initialTab = 2,
                    fechaHoy = hoyEpochDay,
                    actions = planActions,
                    recipesActions = recipesActions,
                    onTabNutricion = irATabNutricion,
                    onClose = cerrarRutaNutricion,
                    onOpenRecipe = { id ->
                        recetaInicialRuta = id
                        abrirNutricionSubruta(NUTRICION_RECETARIO_ROUTE)
                    },
                )
            }
            composable(NUTRICION_RECETARIO_ROUTE) {
                NutricionRecetarioRoute(
                    profile = profile,
                    recetaInicialId = recetaInicialRuta,
                    recipesActions = recipesActions,
                    onTabNutricion = irATabNutricion,
                    onClose = {
                        recetaInicialRuta = null
                        cerrarRutaNutricion()
                    },
                    onAddRecipeToDiary = { fecha, tipo, receta ->
                        viewModel.addRecipeToDiary(fecha, tipo, receta)
                    },
                )
            }
            composable(NUTRICION_RECORDATORIOS_ROUTE) {
                NutricionRecordatoriosRoute(
                    onLoadConfig = { viewModel.mealReminderConfig() },
                    onSaveConfig = { activo, slots -> viewModel.saveMealReminderConfig(activo, slots) },
                    onRequestNotificationPermission = {
                        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
                            ContextCompat.checkSelfPermission(
                                appContext,
                                Manifest.permission.POST_NOTIFICATIONS,
                            ) != PackageManager.PERMISSION_GRANTED
                        ) {
                            permisoNotificaciones.launch(Manifest.permission.POST_NOTIFICATIONS)
                        }
                    },
                    onClose = cerrarRutaNutricion,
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

    if (showTrainSheet) {
        val tiposEntrenoHoy = tiposHoy.filter { it != WorkoutType.DESCANSO }
        TrainQuickSheet(
            activeSession = activeSession != null,
            todayTypes = tiposHoy,
            esDescanso = WorkoutType.DESCANSO in tiposHoy,
            onDismiss = { showTrainSheet = false },
            onTrainToday = {
                showTrainSheet = false
                when {
                    activeSession != null -> navigateToTrain()
                    tiposEntrenoHoy.isNotEmpty() -> {
                        startRequest = StartWorkoutRequest(
                            tipos = tiposEntrenoHoy,
                            planDayId = planHoy.firstOrNull()?.id,
                            diaSemana = hoy.dayOfWeek.value - 1,
                        )
                    }
                    else -> navigateToTrain()
                }
            },
            onFreeWorkout = {
                showTrainSheet = false
                navigateToTrain()
            },
            onContinue = {
                showTrainSheet = false
                navigateToTrain()
            },
            onChooseRoutine = { tipo ->
                showTrainSheet = false
                if (activeSession != null) {
                    navigateToTrain()
                } else {
                    startRequest = StartWorkoutRequest(
                        tipos = listOf(tipo),
                        planDayId = null,
                        diaSemana = hoy.dayOfWeek.value - 1,
                    )
                }
            },
        )
    }

    shortcutsDestino?.let { destino ->
        val irAProgreso: (ProgresoSeccion) -> Unit = { seccion ->
            seccionProgreso = seccion
            navController.navigate(TrenoDestination.Progreso.route) {
                popUpTo(TrenoDestination.Inicio.route) { saveState = true }
                launchSingleTop = true
                restoreState = true
            }
        }
        val opciones: List<ShortcutItem> = when (destino) {
            TrenoDestination.Inicio -> listOf(
                ShortcutItem(
                    label = "Perfil",
                    subtitle = "Foto, datos corporales y backup",
                    icon = Icons.Rounded.Home,
                    onClick = { navController.navigate(PERFIL_ROUTE) { launchSingleTop = true } },
                ),
                ShortcutItem(
                    label = "Registrar comida",
                    subtitle = "Abre Nutrición para añadir al diario",
                    icon = Icons.Rounded.Restaurant,
                    onClick = abrirNutricionPrincipal,
                ),
                ShortcutItem(
                    label = "Plan de comidas",
                    subtitle = "Plan, guardadas y lista de la compra",
                    icon = Icons.Rounded.CalendarMonth,
                    onClick = { abrirNutricionSubruta(NUTRICION_PLAN_ROUTE) },
                ),
                ShortcutItem(
                    label = "Ver progreso",
                    subtitle = "Resumen semanal, récords y cuerpo",
                    icon = Icons.Rounded.ShowChart,
                    onClick = { irAProgreso(seccionProgreso) },
                ),
            )
            TrenoDestination.Plan -> listOf(
                ShortcutItem(
                    label = "Entrenar hoy",
                    subtitle = "Elige cómo empezar tu sesión",
                    icon = Icons.Rounded.FitnessCenter,
                    onClick = { showTrainSheet = true },
                ),
                ShortcutItem(
                    label = "Nutrición",
                    subtitle = "Diario, plan, recetario y compra",
                    icon = Icons.Rounded.Restaurant,
                    onClick = abrirNutricionPrincipal,
                ),
                ShortcutItem(
                    label = "Progreso",
                    subtitle = "Actividad semanal y evolución",
                    icon = Icons.Rounded.ShowChart,
                    onClick = { irAProgreso(seccionProgreso) },
                ),
            )
            TrenoDestination.Progreso -> ProgresoSeccion.entries.map { seccion ->
                ShortcutItem(
                    label = seccion.label,
                    subtitle = when (seccion) {
                        ProgresoSeccion.Resumen -> "Resumen semanal y última sesión"
                        ProgresoSeccion.Fuerza -> "Volumen, series, récords y descansos"
                        ProgresoSeccion.Cardio -> "Actividad semanal y sesiones de cardio"
                        ProgresoSeccion.Cuerpo -> "Medidas y evolución corporal"
                        ProgresoSeccion.Historial -> "Todas las sesiones terminadas"
                    },
                    icon = Icons.Rounded.ShowChart,
                    onClick = { irAProgreso(seccion) },
                )
            }
            TrenoDestination.Nutricion -> listOf(
                ShortcutItem(
                    label = "Diario",
                    subtitle = "Registrar comidas y ver el resumen del día",
                    icon = Icons.Rounded.Restaurant,
                    onClick = abrirNutricionPrincipal,
                ),
                ShortcutItem(
                    label = "Plan",
                    subtitle = "Plan de comidas, antojos y guardadas",
                    icon = Icons.Rounded.CalendarMonth,
                    onClick = { abrirNutricionSubruta(NUTRICION_PLAN_ROUTE) },
                ),
                ShortcutItem(
                    label = "Recetario",
                    subtitle = "Recetas con foto y vídeo",
                    icon = Icons.Rounded.Restaurant,
                    onClick = {
                        recetaInicialRuta = null
                        abrirNutricionSubruta(NUTRICION_RECETARIO_ROUTE)
                    },
                ),
                ShortcutItem(
                    label = "Compra",
                    subtitle = "Lista de la compra semanal",
                    icon = Icons.Rounded.CalendarMonth,
                    onClick = { abrirNutricionSubruta(NUTRICION_COMPRA_ROUTE) },
                ),
                ShortcutItem(
                    label = "Recordatorios",
                    subtitle = "Avisos por comida",
                    icon = Icons.Rounded.Restaurant,
                    onClick = { abrirNutricionSubruta(NUTRICION_RECORDATORIOS_ROUTE) },
                ),
            )
            TrenoDestination.Entrenar -> emptyList()
        }
        ShortcutsSheet(
            titulo = "Atajos · ${destino.label}",
            opciones = opciones,
            onDismiss = { shortcutsDestino = null },
        )
    }
}

@Composable
private fun NutricionPlanRoute(
    profile: com.treno.app.data.entity.ProfileEntity?,
    initialTab: Int,
    fechaHoy: Long,
    actions: PlanActions,
    recipesActions: RecipesActions,
    onTabNutricion: (NutritionTab) -> Unit,
    onClose: () -> Unit,
    onOpenRecipe: (Long) -> Unit,
) {
    var tabSeleccionado by remember(initialTab) { mutableIntStateOf(initialTab) }
    var recetasKey by remember { mutableIntStateOf(0) }
    val recetasPropias by produceState(initialValue = emptyList<Receta>(), recetasKey) {
        value = runCatching { recipesActions.loadUserRecipes() }.getOrElse { emptyList() }
    }
    val tabActual = if (tabSeleccionado == 2) NutritionTab.Compra else NutritionTab.Plan
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(TrenoBg),
    ) {
        SubtabsRow(
            labels = NutritionTab.entries.map { it.label },
            selectedIndex = tabActual.ordinal,
            onSelect = { index ->
                NutritionTab.entries.getOrNull(index)?.let(onTabNutricion)
            },
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 18.dp, vertical = 8.dp),
        )
        Box(Modifier.weight(1f)) {
            MealPlanDialog(
                profile = profile,
                recetas = RecipeBook.recetas + recetasPropias,
                fechaHoy = fechaHoy,
                actions = actions,
                onDismiss = onClose,
                onOpenRecipe = onOpenRecipe,
                onRefresh = { recetasKey += 1 },
                enRuta = true,
                initialTab = initialTab,
                onTabChange = { tabSeleccionado = it },
            )
        }
    }
}

@Composable
private fun NutricionRecetarioRoute(
    profile: com.treno.app.data.entity.ProfileEntity?,
    recetaInicialId: Long?,
    recipesActions: RecipesActions,
    onTabNutricion: (NutritionTab) -> Unit,
    onClose: () -> Unit,
    onAddRecipeToDiary: suspend (Long, TipoComida, Receta) -> Long,
) {
    val scope = rememberCoroutineScope()
    val hoyEpochDay = remember { LocalDate.now().toEpochDay() }
    var recetasKey by remember { mutableIntStateOf(0) }
    val recetasPropias by produceState(initialValue = emptyList<Receta>(), recetasKey) {
        value = runCatching { recipesActions.loadUserRecipes() }.getOrElse { emptyList() }
    }
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(TrenoBg),
    ) {
        SubtabsRow(
            labels = NutritionTab.entries.map { it.label },
            selectedIndex = NutritionTab.Recetario.ordinal,
            onSelect = { index ->
                NutritionTab.entries.getOrNull(index)?.let(onTabNutricion)
            },
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 18.dp, vertical = 8.dp),
        )
        Box(Modifier.weight(1f)) {
            RecipesDialog(
                recetas = RecipeBook.recetas + recetasPropias,
                pais = profile?.pais,
                recetaInicialId = recetaInicialId,
                onDismiss = onClose,
                onAddToDiary = { tipo, receta ->
                    scope.launch {
                        runCatching { onAddRecipeToDiary(hoyEpochDay, tipo, receta) }
                    }
                },
                onQuickAddToDiary = { receta ->
                    runCatching {
                        onAddRecipeToDiary(hoyEpochDay, tipoComidaPorHora(LocalTime.now().hour), receta)
                    }.getOrElse { 0L }
                },
                onRefreshRecipes = { recetasKey += 1 },
                onAddToShopping = { receta -> runCatching { recipesActions.addRecipeToShopping(receta) }.getOrElse { 0 } },
                onSaveUserRecipe = { input -> runCatching { recipesActions.addUserRecipe(input) }.getOrNull() },
                onDeleteUserRecipe = { id -> runCatching { recipesActions.deleteUserRecipe(id) }.getOrElse { false } },
                enRuta = true,
            )
        }
    }
}

@Composable
private fun NutricionRecordatoriosRoute(
    onLoadConfig: suspend () -> MealReminderConfig,
    onSaveConfig: suspend (Boolean, List<MealReminderSlot>) -> Unit,
    onRequestNotificationPermission: () -> Unit,
    onClose: () -> Unit,
) {
    val scope = rememberCoroutineScope()
    val config by produceState<MealReminderConfig?>(initialValue = null) {
        value = runCatching { onLoadConfig() }.getOrElse { MealReminderConfig() }
    }
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(TrenoBg),
    ) {
        val cfg = config
        if (cfg == null) {
            Text(
                "Cargando recordatorios…",
                color = TrenoMuted,
                modifier = Modifier.align(Alignment.Center),
            )
        } else {
            MealReminderDialog(
                config = cfg,
                onDismiss = onClose,
                onSave = { activo, slots ->
                    scope.launch {
                        runCatching { onSaveConfig(activo, slots) }
                        if (activo) onRequestNotificationPermission()
                        onClose()
                    }
                },
                enRuta = true,
            )
        }
    }
}
