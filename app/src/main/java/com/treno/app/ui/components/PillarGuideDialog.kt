package com.treno.app.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.treno.app.data.entity.ExerciseEntity
import com.treno.app.data.model.Pillar
import com.treno.app.data.progress.pillarGuide
import com.treno.app.data.progress.pillarLevel
import com.treno.app.data.progress.formatXp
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
import com.treno.app.ui.theme.TrenoSurface3
import com.treno.app.ui.theme.TrenoText
import com.treno.app.ui.theme.workoutColor

private data class PillarColors(
    val start: Color,
    val end: Color,
    val track: Color,
)

private fun colorsFor(pillar: Pillar): PillarColors = when (pillar) {
    Pillar.FUERZA -> PillarColors(BrandGreenSoft, BrandGreen, BrandGreenTrack)
    Pillar.CARDIO -> PillarColors(CardioStart, CardioEnd, CardioTrack)
    Pillar.ENFOQUE -> PillarColors(FocusStart, FocusEnd, FocusTrack)
}

/**
 * Explica al tocar una tarjeta de pilar en Inicio: cómo subir de nivel ese pilar, qué tipos
 * de entrenamiento entran y recomendaciones con ejercicios para añadir a las rutinas.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun PillarGuideDialog(
    pillar: Pillar,
    xp: Int,
    exercises: List<ExerciseEntity>,
    onDismiss: () -> Unit,
) {
    val guide = remember(pillar) { pillarGuide(pillar) }
    val colors = colorsFor(pillar)
    val nivel = remember(xp) { pillarLevel(xp) }
    val porNombre = remember(exercises) { exercises.associateBy { it.nombre } }
    val faltan = nivel.nextLevelXp?.let { (it - xp).coerceAtLeast(0) }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = TrenoSurface,
        title = {
            Row(verticalAlignment = Alignment.CenterVertically) {
                LevelRing(
                    level = nivel.level,
                    progress = nivel.progress,
                    startColor = colors.start,
                    endColor = colors.end,
                    trackColor = colors.track,
                    size = 56.dp,
                    strokeWidth = 5.dp,
                )
                Spacer(Modifier.width(12.dp))
                Column {
                    Text(
                        "Subir ${guide.title}",
                        color = TrenoText,
                        fontSize = 19.sp,
                        fontWeight = FontWeight.Bold,
                    )
                    Spacer(Modifier.height(2.dp))
                    Text(
                        "Nivel ${nivel.level} · ${formatXp(xp)} XP${nivel.nextLevelXp?.let { " / ${formatXp(it)} XP" } ?: " · máximo"}",
                        color = TrenoMuted,
                        fontSize = 12.sp,
                    )
                }
            }
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = 500.dp)
                    .verticalScroll(rememberScrollState()),
            ) {
                val resumenShape = RoundedCornerShape(14.dp)
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(resumenShape)
                        .background(colors.end.copy(alpha = 0.09f))
                        .border(1.dp, colors.end.copy(alpha = 0.28f), resumenShape)
                        .padding(12.dp),
                ) {
                    Text(
                        text = if (faltan != null && faltan > 0) {
                            "Te faltan ${formatXp(faltan)} XP para el nivel ${nivel.level + 1}."
                        } else {
                            "¡Nivel máximo alcanzado! Sigue sumando XP igualmente."
                        },
                        color = TrenoText,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.SemiBold,
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(guide.intro, color = TrenoMuted, fontSize = 12.sp, lineHeight = 17.sp)
                }

                Spacer(Modifier.height(14.dp))
                GuideSectionLabel("CÓMO SUBIR DE NIVEL")
                Spacer(Modifier.height(6.dp))
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    guide.xpRules.forEach { regla ->
                        Row(verticalAlignment = Alignment.Top) {
                            Box(
                                modifier = Modifier
                                    .padding(top = 6.dp)
                                    .size(5.dp)
                                    .clip(CircleShape)
                                    .background(colors.end),
                            )
                            Spacer(Modifier.width(8.dp))
                            Text(regla, color = TrenoText, fontSize = 12.sp, lineHeight = 17.sp)
                        }
                    }
                }

                Spacer(Modifier.height(14.dp))
                GuideSectionLabel("TIPOS Y EJERCICIOS QUE ENTRAN")
                Spacer(Modifier.height(8.dp))
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    guide.types.forEach { tipo ->
                        val ejemplos = remember(tipo, exercises) {
                            exercises
                                .filter { it.tipo == tipo }
                                .sortedWith(compareBy({ it.orden }, { it.nombre }))
                                .take(3)
                                .joinToString(", ") { it.nombre }
                        }
                        val shape = RoundedCornerShape(12.dp)
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(shape)
                                .background(TrenoSurface2)
                                .border(1.dp, TrenoBorder, shape)
                                .padding(horizontal = 10.dp, vertical = 8.dp),
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Box(
                                    modifier = Modifier
                                        .size(8.dp)
                                        .clip(CircleShape)
                                        .background(workoutColor(tipo)),
                                )
                                Spacer(Modifier.width(7.dp))
                                Text(
                                    tipo.label,
                                    color = TrenoText,
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    modifier = Modifier.weight(1f),
                                )
                                if (tipo == com.treno.app.data.model.WorkoutType.CARDIO) {
                                    Text("minutos", color = TrenoMuted, fontSize = 10.sp)
                                } else if (tipo == com.treno.app.data.model.WorkoutType.CORE) {
                                    Text("series y reps", color = TrenoMuted, fontSize = 10.sp)
                                } else if (tipo == com.treno.app.data.model.WorkoutType.MOVILIDAD) {
                                    Text("minutos", color = TrenoMuted, fontSize = 10.sp)
                                } else {
                                    Text("peso y reps", color = TrenoMuted, fontSize = 10.sp)
                                }
                            }
                            if (ejemplos.isNotBlank()) {
                                Spacer(Modifier.height(3.dp))
                                Text(
                                    "En tu biblioteca: $ejemplos",
                                    color = TrenoMuted,
                                    fontSize = 11.sp,
                                    lineHeight = 15.sp,
                                )
                            }
                        }
                    }
                }

                Spacer(Modifier.height(14.dp))
                GuideSectionLabel("RECOMENDACIONES PARA TUS RUTINAS")
                Spacer(Modifier.height(8.dp))
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    guide.tips.forEach { tip ->
                        val shape = RoundedCornerShape(14.dp)
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(shape)
                                .background(TrenoSurface2)
                                .border(1.dp, TrenoBorder, shape)
                                .padding(12.dp),
                        ) {
                            Text(
                                tip.title,
                                color = TrenoText,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.SemiBold,
                            )
                            Spacer(Modifier.height(3.dp))
                            Text(tip.detail, color = TrenoMuted, fontSize = 12.sp, lineHeight = 17.sp)
                            Spacer(Modifier.height(8.dp))
                            FlowRow(
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp),
                            ) {
                                tip.exercises.forEach { nombre ->
                                    val ej = porNombre[nombre]
                                    val pill = RoundedCornerShape(999.dp)
                                    Row(
                                        modifier = Modifier
                                            .clip(pill)
                                            .background(TrenoSurface3)
                                            .border(1.dp, TrenoBorder, pill)
                                            .padding(
                                                start = if (ej != null) 3.dp else 9.dp,
                                                end = 9.dp,
                                                top = 3.dp,
                                                bottom = 3.dp,
                                            ),
                                        verticalAlignment = Alignment.CenterVertically,
                                    ) {
                                        if (ej != null) {
                                            ExerciseThumb(exercise = ej, size = 22.dp, corner = 11.dp)
                                        } else {
                                            Box(
                                                modifier = Modifier
                                                    .size(5.dp)
                                                    .clip(CircleShape)
                                                    .background(colors.end),
                                            )
                                        }
                                        Spacer(Modifier.width(5.dp))
                                        Text(nombre, color = TrenoText, fontSize = 11.sp)
                                    }
                                }
                            }
                        }
                    }
                }
                Spacer(Modifier.height(4.dp))
                Text(
                    "Puedes añadir estos ejercicios al plan desde Plan o dentro de una sesión con «Añadir ejercicio».",
                    color = TrenoMuted,
                    fontSize = 10.sp,
                    lineHeight = 14.sp,
                )
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text("Entendido", color = BrandGreen, fontWeight = FontWeight.SemiBold)
            }
        },
    )
}

@Composable
private fun GuideSectionLabel(text: String) {
    Text(
        text,
        color = TrenoMuted,
        fontSize = 10.sp,
        fontWeight = FontWeight.SemiBold,
        letterSpacing = 1.4.sp,
    )
}
