package com.treno.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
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
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.treno.app.ui.navigation.TrenoDestination
import com.treno.app.ui.screen.HomeScreen
import com.treno.app.ui.screen.PlaceholderScreen
import com.treno.app.ui.theme.BrandGreen
import com.treno.app.ui.theme.TrenoBg
import com.treno.app.ui.theme.TrenoMuted
import com.treno.app.ui.theme.TrenoSurface
import com.treno.app.ui.theme.TrenoText
import com.treno.app.ui.theme.TrenoTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        installSplashScreen()
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            TrenoTheme {
                TrenoApp()
            }
        }
    }
}

@Composable
fun TrenoApp() {
    val navController = rememberNavController()
    val backStack by navController.currentBackStackEntryAsState()
    val currentRoute = backStack?.destination?.route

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
            composable(TrenoDestination.Inicio.route) { HomeScreen() }
            composable(TrenoDestination.Plan.route) {
                PlaceholderScreen("Plan", "Aquí irá el calendario semanal, los tipos de entrenamiento y tus plantillas.")
            }
            composable(TrenoDestination.Entrenar.route) {
                PlaceholderScreen("Entrenar", "Aquí podrás iniciar una sesión, registrar series y ver el resumen.")
            }
            composable(TrenoDestination.Progreso.route) {
                PlaceholderScreen("Progreso", "Aquí verás tus niveles, racha, récords y métricas corporales.")
            }
            composable(TrenoDestination.Perfil.route) {
                PlaceholderScreen("Perfil", "Aquí podrás ajustar tu objetivo semanal, unidades, recordatorios y backup.")
            }
        }
    }
}
