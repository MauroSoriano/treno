package com.treno.app.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.treno.app.data.model.WeightUnit
import com.treno.app.ui.theme.BrandGreen
import com.treno.app.ui.theme.TrenoBorder
import com.treno.app.ui.theme.TrenoMuted
import com.treno.app.ui.theme.TrenoSurface2

/**
 * Selector compacto de unidad para el peso de una serie (kg / lb). No cambia la unidad de
 * la cuenta: solo la unidad en la que se escribe ese registro; las estadísticas y el
 * historial siempre muestran el peso convertido a la unidad de la cuenta.
 */
@Composable
fun WeightUnitToggle(
    selected: WeightUnit,
    onSelect: (WeightUnit) -> Unit,
    modifier: Modifier = Modifier,
) {
    val shape = RoundedCornerShape(10.dp)
    Column(
        modifier = modifier
            .width(42.dp)
            .height(54.dp)
            .clip(shape)
            .background(TrenoSurface2)
            .border(1.dp, TrenoBorder, shape)
            .padding(3.dp)
            .semantics { contentDescription = "Unidad de peso: ${selected.label}" },
        verticalArrangement = Arrangement.spacedBy(2.dp),
    ) {
        WeightUnit.entries.forEach { unit ->
            val active = unit == selected
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .clip(RoundedCornerShape(7.dp))
                    .background(if (active) BrandGreen else Color.Transparent)
                    .clickable(role = Role.RadioButton) { onSelect(unit) },
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = unit.label,
                    color = if (active) Color(0xFF182108) else TrenoMuted,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                )
            }
        }
    }
}
