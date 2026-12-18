package com.treno.app.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.treno.app.data.model.IntensidadCardio
import com.treno.app.ui.theme.Amber
import com.treno.app.ui.theme.BrandGreen
import com.treno.app.ui.theme.Danger
import com.treno.app.ui.theme.TrenoBorder
import com.treno.app.ui.theme.TrenoMuted
import com.treno.app.ui.theme.TrenoSurface2
import com.treno.app.ui.theme.TrenoText

/** Color asociado a cada intensidad de cardio (suave verde, moderada ámbar, intensa roja). */
fun intensidadColor(intensidad: IntensidadCardio): Color = when (intensidad) {
    IntensidadCardio.SUAVE -> BrandGreen
    IntensidadCardio.MODERADA -> Amber
    IntensidadCardio.INTENSA -> Danger
}

/**
 * Selector de intensidad para los tramos de cardio (Suave · Moderada · Intensa).
 * Cada tramo registrado guarda la intensidad elegida junto a su duración.
 */
@Composable
fun IntensitySelector(
    selected: IntensidadCardio?,
    onSelect: (IntensidadCardio) -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        IntensidadCardio.entries.forEach { opcion ->
            val activa = opcion == selected
            val color = intensidadColor(opcion)
            val shape = RoundedCornerShape(999.dp)
            Box(
                modifier = Modifier
                    .weight(1f)
                    .clip(shape)
                    .background(if (activa) color else TrenoSurface2)
                    .border(1.dp, if (activa) color else TrenoBorder, shape)
                    .semantics { this.selected = activa }
                    .clickable(role = Role.RadioButton) { onSelect(opcion) }
                    .padding(vertical = 8.dp),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = opcion.label,
                    color = if (activa) Color(0xFF182108) else TrenoText,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold,
                )
            }
        }
    }
}
