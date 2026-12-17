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
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.treno.app.data.model.DayStatus
import com.treno.app.data.model.WorkoutType
import com.treno.app.data.model.displayLabel
import com.treno.app.ui.components.PillarCard
import com.treno.app.ui.components.PillarUi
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
import com.treno.app.ui.theme.TrenoBorder
import com.treno.app.ui.theme.TrenoMuted
import com.treno.app.ui.theme.TrenoSurface
import com.treno.app.ui.theme.TrenoSurface2
import com.treno.app.ui.theme.TrenoText

@Composable
fun HomeScreen(
    modifier: Modifier = Modifier,
    unidad: String = "kg",
    objetivoSemanal: Int = 4,
    sesionesSemana: Int = 0,
    tiposHoy: List<WorkoutType> = emptyList(),
    estadoHoy: DayStatus? = null,
    diaSemanaHoy: String = "",
    entrenando: Boolean = false,
    hayEntrenoHoy: Boolean = false,
    onStartWorkout: () -> Unit = {},
) {
    val pillars = listOf(
        PillarUi("Fuerza", 4, 0.72f, "1.440 / 2.000 XP", BrandGreenSoft, BrandGreen, BrandGreenTrack, active = true),
        PillarUi("Cardio", 2, 0.45f, "540 / 1.200 XP", CardioStart, CardioEnd, CardioTrack),
        PillarUi("Enfoque", 3, 0.61f, "980 / 1.600 XP", FocusStart, FocusEnd, FocusTrack),
    )

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(com.treno.app.ui.theme.TrenoBg)
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 16.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text("BUENAS NOCHES", color = TrenoMuted, fontSize = 10.sp, fontWeight = FontWeight.SemiBold, letterSpacing = 1.6.sp)
                Spacer(Modifier.height(4.dp))
                Text("Mauro", color = TrenoText, fontSize = 28.sp, fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(4.dp))
                Text("Listo para entrenar · $unidad", color = BrandGreen, fontSize = 13.sp, fontWeight = FontWeight.Medium)
            }
            Box(
                modifier = Modifier
                    .size(46.dp)
                    .clip(CircleShape)
                    .background(Brush.linearGradient(listOf(BrandGreen, CardioEnd))),
                contentAlignment = Alignment.Center
            ) {
                Text("M", color = Color.White, fontWeight = FontWeight.Bold)
            }
        }

        Spacer(Modifier.height(22.dp))

        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            pillars.forEach { pillar ->
                PillarCard(pillar = pillar, modifier = Modifier.weight(1f))
            }
        }

        Spacer(Modifier.height(18.dp))

        Surface(
            color = TrenoSurface,
            shape = RoundedCornerShape(20.dp),
            modifier = Modifier
                .fillMaxWidth()
                .border(1.dp, TrenoBorder, RoundedCornerShape(20.dp))
        ) {
            Column(Modifier.padding(16.dp)) {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Column {
                        Text(
                            text = if (diaSemanaHoy.isBlank()) "HOY" else "HOY · $diaSemanaHoy",
                            color = TrenoMuted,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.SemiBold,
                            letterSpacing = 1.4.sp,
                        )
                        Spacer(Modifier.height(6.dp))
                        Text(
                            text = tiposHoy.displayLabel(),
                            color = TrenoText,
                            fontSize = 20.sp,
                            fontWeight = FontWeight.Bold,
                        )
                        Spacer(Modifier.height(4.dp))
                        Text(
                            text = when {
                                estadoHoy == DayStatus.SALTADO_EVENTO -> "No entrenado por evento inesperado"
                                tiposHoy.isEmpty() -> "Toca Plan para asignar tu entrenamiento"
                                WorkoutType.DESCANSO in tiposHoy -> "Descanso planificado · la racha sigue"
                                else -> "Entrenamiento planificado para hoy"
                            },
                            color = if (estadoHoy == DayStatus.SALTADO_EVENTO) Amber else TrenoMuted,
                            fontSize = 13.sp,
                        )
                    }
                    Box(
                        modifier = Modifier
                            .size(44.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .background(BrandGreen.copy(alpha = 0.15f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Rounded.Bolt, contentDescription = null, tint = BrandGreen)
                    }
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
                        text = when {
                            entrenando -> "Continuar entrenamiento"
                            hayEntrenoHoy -> "Empezar entrenamiento"
                            else -> "Elegir entrenamiento"
                        },
                        color = Color(0xFF182108),
                        fontWeight = FontWeight.SemiBold,
                    )
                    Icon(Icons.Rounded.ChevronRight, contentDescription = null, tint = Color(0xFF182108))
                }
            }
        }

        Spacer(Modifier.height(14.dp))

        Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
            StatCard(label = "Racha", value = "3", suffix = " sem", iconTint = Amber, modifier = Modifier.weight(1f))
            StatCard(
                label = "Semana",
                value = sesionesSemana.toString(),
                suffix = "/$objetivoSemanal",
                iconTint = CardioEnd,
                modifier = Modifier.weight(1f),
            )
            StatCard(label = "Volumen", value = "12,4", suffix = " t", iconTint = FocusEnd, modifier = Modifier.weight(1f))
        }

        Spacer(Modifier.height(14.dp))

        Surface(
            color = TrenoSurface,
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier
                .fillMaxWidth()
                .border(1.dp, TrenoBorder, RoundedCornerShape(16.dp))
        ) {
            Row(
                Modifier.padding(14.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(Modifier.size(8.dp).clip(CircleShape).background(CardioEnd))
                Spacer(Modifier.width(10.dp))
                Column(Modifier.weight(1f)) {
                    Text("Próximo", color = TrenoMuted, fontSize = 10.sp, fontWeight = FontWeight.SemiBold, letterSpacing = 1.sp)
                    Spacer(Modifier.height(2.dp))
                    Text("Cardio · Zona 2", color = TrenoText, fontWeight = FontWeight.SemiBold)
                    Text("Viernes · 30 min en cinta", color = TrenoMuted, fontSize = 12.sp)
                }
                Icon(Icons.Rounded.ChevronRight, contentDescription = null, tint = TrenoMuted)
            }
        }

        Spacer(Modifier.height(100.dp))
    }
}

@Composable
private fun StatCard(
    label: String,
    value: String,
    suffix: String,
    iconTint: Color,
    modifier: Modifier = Modifier,
) {
    Surface(
        color = TrenoSurface,
        shape = RoundedCornerShape(16.dp),
        modifier = modifier.border(1.dp, TrenoBorder, RoundedCornerShape(16.dp))
    ) {
        Column(Modifier.padding(14.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Rounded.LocalFireDepartment, contentDescription = null, tint = iconTint, modifier = Modifier.size(14.dp))
                Spacer(Modifier.width(6.dp))
                Text(label.uppercase(), color = TrenoMuted, fontSize = 9.sp, fontWeight = FontWeight.SemiBold, letterSpacing = 1.sp)
            }
            Spacer(Modifier.height(8.dp))
            Row(verticalAlignment = Alignment.Bottom) {
                Text(value, color = TrenoText, fontSize = 24.sp, fontWeight = FontWeight.Bold)
                Text(suffix, color = TrenoMuted, fontSize = 12.sp, modifier = Modifier.padding(bottom = 3.dp))
            }
        }
    }
}
