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
