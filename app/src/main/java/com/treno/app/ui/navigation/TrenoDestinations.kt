package com.treno.app.ui.navigation

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ShowChart
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.FitnessCenter
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Restaurant
import androidx.compose.ui.graphics.vector.ImageVector

enum class TrenoDestination(
    val route: String,
    val label: String,
    val icon: ImageVector,
) {
    Inicio("inicio", "Inicio", Icons.Rounded.Home),
    Plan("plan", "Plan", Icons.Rounded.CalendarMonth),
    Entrenar("entrenar", "Entrenar", Icons.Rounded.FitnessCenter),
    Progreso("progreso", "Progreso", Icons.AutoMirrored.Rounded.ShowChart),
    Nutricion("nutricion", "Nutrición", Icons.Rounded.Restaurant),
}

/** Subpestañas de Nutrición. */
enum class NutritionTab(val label: String) {
    Diario("Diario"),
    Plan("Plan"),
    Recetario("Recetario"),
    Compra("Compra"),
}

/** Subpestañas de Progreso. */
enum class ProgresoSeccion(val label: String) {
    Resumen("Resumen"),
    Fuerza("Fuerza"),
    Cardio("Cardio"),
    Cuerpo("Cuerpo"),
    Historial("Historial"),
}

/** ¿La ruta pertenece a la pestaña indicada de la barra inferior? */
fun TrenoDestination.contieneRuta(route: String?): Boolean = when (this) {
    TrenoDestination.Nutricion -> route == routeBase || route?.startsWith("$routeBase/") == true
    else -> route == routeBase
}

private val TrenoDestination.routeBase: String
    get() = route
