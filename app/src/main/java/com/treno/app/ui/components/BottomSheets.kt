package com.treno.app.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.FitnessCenter
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.treno.app.data.model.WorkoutType
import com.treno.app.data.model.displayLabel
import com.treno.app.ui.theme.BrandGreen
import com.treno.app.ui.theme.TrenoBorder
import com.treno.app.ui.theme.TrenoMuted
import com.treno.app.ui.theme.TrenoSurface
import com.treno.app.ui.theme.TrenoSurface2
import com.treno.app.ui.theme.TrenoText
import com.treno.app.ui.theme.workoutColor

/** Opción de un atajo mostrado por pulsación larga en la barra inferior. */
data class ShortcutItem(
    val label: String,
    val subtitle: String = "",
    val icon: ImageVector? = null,
    val onClick: () -> Unit,
)

@Composable
private fun OpcionSheet(
    titulo: String,
    subtitulo: String,
    icono: ImageVector?,
    destacada: Boolean = false,
    habilitada: Boolean = true,
    onClick: () -> Unit,
) {
    val shape = RoundedCornerShape(16.dp)
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(shape)
            .background(
                when {
                    !habilitada -> TrenoSurface2.copy(alpha = 0.5f)
                    destacada -> BrandGreen.copy(alpha = 0.18f)
                    else -> TrenoSurface2
                }
            )
            .border(
                1.dp,
                if (destacada && habilitada) BrandGreen.copy(alpha = 0.55f) else TrenoBorder,
                shape,
            )
            .clickable(enabled = habilitada, onClick = onClick)
            .padding(horizontal = 14.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (icono != null) {
            Box(
                modifier = Modifier
                    .size(34.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(if (destacada && habilitada) BrandGreen.copy(alpha = 0.22f) else TrenoSurface),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    icono,
                    contentDescription = null,
                    tint = if (destacada && habilitada) BrandGreen else TrenoMuted,
                    modifier = Modifier.size(18.dp),
                )
            }
            Spacer(Modifier.width(12.dp))
        }
        Column(Modifier.weight(1f)) {
            Text(
                titulo,
                color = if (habilitada) TrenoText else TrenoMuted,
                fontSize = 14.sp,
                fontWeight = FontWeight.SemiBold,
            )
            if (subtitulo.isNotBlank()) {
                Text(subtitulo, color = TrenoMuted, fontSize = 11.sp, lineHeight = 15.sp)
            }
        }
        Icon(
            Icons.Rounded.ChevronRight,
            contentDescription = null,
            tint = if (habilitada) TrenoMuted else TrenoSurface,
            modifier = Modifier.size(18.dp),
        )
    }
}

/**
 * Bottom sheet del botón central Entrenar: entrenar lo de hoy, entrenamiento libre,
 * elegir rutina por tipo o continuar la sesión activa.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TrainQuickSheet(
    activeSession: Boolean,
    todayTypes: List<WorkoutType>,
    esDescanso: Boolean,
    onDismiss: () -> Unit,
    onTrainToday: () -> Unit,
    onFreeWorkout: () -> Unit,
    onContinue: () -> Unit,
    onChooseRoutine: (WorkoutType) -> Unit,
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var mostrarRutinas by remember { mutableStateOf(false) }
    val tiposHoy = todayTypes.filter { it != WorkoutType.DESCANSO }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = TrenoSurface,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 18.dp)
                .padding(bottom = 26.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Text("ENTRENAR", color = BrandGreen, fontSize = 10.sp, fontWeight = FontWeight.SemiBold, letterSpacing = 1.4.sp)
            Text("¿Qué quieres hacer?", color = TrenoText, fontSize = 22.sp, fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(2.dp))

            if (activeSession) {
                OpcionSheet(
                    titulo = "Continuar sesión activa",
                    subtitulo = "Vuelve a la sesión en curso donde la dejaste.",
                    icono = Icons.Rounded.Bolt,
                    destacada = true,
                    onClick = onContinue,
                )
            }

            OpcionSheet(
                titulo = "Entrenar lo de hoy",
                subtitulo = when {
                    tiposHoy.isNotEmpty() -> tiposHoy.displayLabel() + " · planificado para hoy"
                    esDescanso -> "Hoy toca descanso. Puedes entrenar igualmente si quieres."
                    else -> "No hay entrenamiento planificado hoy. Elige un tipo o entrena libre."
                },
                icono = Icons.Rounded.FitnessCenter,
                onClick = onTrainToday,
            )

            OpcionSheet(
                titulo = "Entrenamiento libre",
                subtitulo = "Empieza sin planificar; la sesión se guarda en tu historial.",
                icono = Icons.Rounded.Bolt,
                onClick = onFreeWorkout,
            )

            OpcionSheet(
                titulo = "Elegir rutina",
                subtitulo = "Elige el tipo de entrenamiento para empezar ahora.",
                icono = Icons.Rounded.ChevronRight,
                onClick = { mostrarRutinas = !mostrarRutinas },
            )

            if (mostrarRutinas) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    WorkoutType.entries.filter { it != WorkoutType.DESCANSO }.forEach { tipo ->
                        val pill = RoundedCornerShape(999.dp)
                        Row(
                            modifier = Modifier
                                .clip(pill)
                                .background(TrenoSurface2)
                                .border(1.dp, TrenoBorder, pill)
                                .clickable { onChooseRoutine(tipo) }
                                .padding(horizontal = 13.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(7.dp)
                                    .clip(CircleShape)
                                    .background(workoutColor(tipo)),
                            )
                            Spacer(Modifier.width(7.dp))
                            Text(tipo.label, color = TrenoText, fontSize = 13.sp, fontWeight = FontWeight.Medium)
                        }
                    }
                }
            }
        }
    }
}

/** Bottom sheet de atajos mostrado al mantener pulsada una pestaña de la barra inferior. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ShortcutsSheet(
    titulo: String,
    opciones: List<ShortcutItem>,
    onDismiss: () -> Unit,
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = TrenoSurface,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 18.dp)
                .padding(bottom = 26.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Text("ATAJOS", color = BrandGreen, fontSize = 10.sp, fontWeight = FontWeight.SemiBold, letterSpacing = 1.4.sp)
            Text(titulo, color = TrenoText, fontSize = 22.sp, fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(2.dp))
            opciones.forEach { opcion ->
                OpcionSheet(
                    titulo = opcion.label,
                    subtitulo = opcion.subtitle,
                    icono = opcion.icon,
                    onClick = {
                        onDismiss()
                        opcion.onClick()
                    },
                )
            }
        }
    }
}

/** Pequeño indicador de color para mantener consistencia en listas. */
@Composable
internal fun DotColor(color: Color) {
    Box(
        Modifier
            .size(8.dp)
            .clip(CircleShape)
            .background(color)
    )
}
