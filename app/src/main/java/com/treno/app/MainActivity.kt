package com.treno.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.lifecycle.ViewModelProvider
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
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
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.treno.app.data.model.WeightUnit
import com.treno.app.data.model.WorkoutType
import com.treno.app.ui.TrenoViewModel
import com.treno.app.ui.navigation.TrenoDestination
import com.treno.app.ui.screen.ExercisesScreen
import com.treno.app.ui.screen.HomeScreen
import com.treno.app.ui.screen.PlanScreen
import com.treno.app.ui.screen.PlaceholderScreen
import com.treno.app.ui.screen.ProfileScreen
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

private const val EJERCICIOS_ROUTE = "ejercicios"

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        installSplashScreen()
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val viewModel: TrenoViewModel = ViewModelProvider(this)[TrenoViewModel::class.java]
        setContent {
            TrenoTheme {
                var showSplash by remember { mutableStateOf(true) }
                LaunchedEffect(Unit) {
                    delay(900)
                    showSplash = false
                }
                Box(Modifier.fillMaxSize()) {
                    TrenoApp(viewModel)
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
}

@Composable
fun TrenoApp(viewModel: TrenoViewModel) {
    val navController = rememberNavController()
    val backStack by navController.currentBackStackEntryAsState()
    val currentRoute = backStack?.destination?.route

    val profile by viewModel.profile.collectAsState()
    val exercises by viewModel.exercises.collectAsState()
    val sessions by viewModel.sessions.collectAsState()
    val standardPlan by viewModel.standardPlan.collectAsState()
    val standardPlanDays by viewModel.standardPlanDays.collectAsState()
    val typeExercises by viewModel.typeExercises.collectAsState()
    val activeSession by viewModel.activeSession.collectAsState()
    val activeSessionExercises by viewModel.activeSessionExercises.collectAsState()
    val activeSets by viewModel.activeSets.collectAsState()
    val allSets by viewModel.allSets.collectAsState()
    val weekStart = remember {
        LocalDate.now().with(DayOfWeek.MONDAY)
            .atStartOfDay(ZoneId.systemDefault()).toInstant().toEpochMilli()
    }
    val weekEnd = weekStart + 7L * 24 * 60 * 60 * 1000
    val sesionesSemana = sessions.count { it.inicioMillis in weekStart until weekEnd }
    val hoy = remember { LocalDate.now() }
    val esLocale = remember { Locale.forLanguageTag("es-ES") }
    val planHoy by remember(hoy.toEpochDay()) {
        viewModel.planWeek(hoy.toEpochDay(), hoy.toEpochDay())
    }.collectAsState(initial = emptyList())
    val tiposHoy = planHoy.firstOrNull()?.tipos ?: emptyList()
    val estadoHoy = planHoy.firstOrNull()?.estado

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
        ) {
            composable(TrenoDestination.Inicio.route) {
                HomeScreen(
                    unidad = profile?.weightUnit?.label ?: "kg",
                    objetivoSemanal = profile?.weeklyGoal ?: 4,
                    sesionesSemana = sesionesSemana,
                    tiposHoy = tiposHoy,
                    estadoHoy = estadoHoy,
                    diaSemanaHoy = hoy.dayOfWeek
                        .getDisplayName(TextStyle.FULL, esLocale)
                        .uppercase(esLocale),
                    entrenando = activeSession != null,
                    hayEntrenoHoy = tiposHoy.any { it != WorkoutType.DESCANSO },
                    onStartWorkout = {
                        val tipos = tiposHoy.filter { it != WorkoutType.DESCANSO }
                        if (tipos.isNotEmpty()) {
                            viewModel.startSession(tipos, planHoy.firstOrNull()?.id)
                        }
                        navController.navigate(TrenoDestination.Entrenar.route) {
                            popUpTo(TrenoDestination.Inicio.route) { saveState = true }
                            launchSingleTop = true
                            restoreState = true
                        }
                    },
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
                    sessions = sessions,
                    exercises = exercises,
                    typeExercises = typeExercises,
                    todayTypes = tiposHoy,
                    todayPlanDayId = planHoy.firstOrNull()?.id,
                    weightUnit = profile?.weightUnit ?: WeightUnit.KG,
                    onStartSession = { tipos, planDayId -> viewModel.startSession(tipos, planDayId) },
                    onAddSessionExercise = { sessionId, exerciseId ->
                        viewModel.addSessionExercise(sessionId, exerciseId)
                    },
                    onRemoveSessionExercise = { id -> viewModel.removeSessionExercise(id) },
                    onUpdateNotes = { id, notas -> viewModel.updateSessionExerciseNotes(id, notas) },
                    onSetRest = { id, segundos -> viewModel.setSessionExerciseRest(id, segundos) },
                    onExtendRest = { id -> viewModel.extendRest(id) },
                    onSkipRest = { id -> viewModel.skipRest(id) },
                    onRegisterSet = { id, pesoKg, unidad, reps, calentamiento ->
                        viewModel.registerSet(id, pesoKg, unidad, reps, calentamiento)
                    },
                    onUpdateSet = { id, pesoKg, unidad, reps, calentamiento ->
                        viewModel.updateSet(id, pesoKg, unidad, reps, calentamiento)
                    },
                    onDeleteSet = { id -> viewModel.deleteSet(id) },
                    onMoveSet = { id, delta -> viewModel.moveSet(id, delta) },
                    onFinishSession = { id, notas -> viewModel.finishSession(id, notas) },
                    onDiscardSession = { id -> viewModel.discardSession(id) },
                )
            }
            composable(TrenoDestination.Progreso.route) {
                PlaceholderScreen("Progreso", "Aquí verás tus niveles, racha, récords y métricas corporales.")
            }
            composable(TrenoDestination.Perfil.route) {
                ProfileScreen(
                    profile = profile,
                    exerciseCount = exercises.size,
                    onChangeUnit = { viewModel.setWeightUnit(it) },
                    onChangeGoal = { viewModel.setWeeklyGoal(it) },
                    onOpenExercises = {
                        navController.navigate(EJERCICIOS_ROUTE) { launchSingleTop = true }
                    },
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
}
