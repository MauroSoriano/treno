package com.treno.app.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.treno.app.ui.theme.TrenoBorder
import com.treno.app.ui.theme.TrenoBorderStrong
import com.treno.app.ui.theme.TrenoMuted
import com.treno.app.ui.theme.TrenoSurface2
import com.treno.app.ui.theme.TrenoText

data class DayChipUi(
    val dow: String,
    val day: Int,
    val selected: Boolean = false,
    val today: Boolean = false,
    val dotColor: Color? = null,
)

@Composable
fun DayChip(day: DayChipUi, modifier: Modifier = Modifier) {
    val shape = RoundedCornerShape(14.dp)
    val bg = when {
        day.selected -> Color.White.copy(alpha = 0.08f)
        else -> Color.Transparent
    }
    val border = when {
        day.selected -> TrenoBorderStrong
        day.today -> TrenoBorderStrong.copy(alpha = 0.5f)
        else -> TrenoBorder
    }
    Column(
        modifier = modifier
            .width(44.dp)
            .clip(shape)
            .background(bg)
            .border(1.dp, border, shape)
            .padding(vertical = 8.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Text(
            text = day.dow,
            color = if (day.selected) TrenoText else TrenoMuted,
            fontSize = 9.sp,
            fontWeight = FontWeight.SemiBold,
            letterSpacing = 0.5.sp
        )
        Text(
            text = day.day.toString(),
            color = TrenoText,
            fontSize = 14.sp,
            fontWeight = if (day.selected || day.today) FontWeight.Bold else FontWeight.Medium
        )
        Box(
            modifier = Modifier
                .size(5.dp)
                .clip(RoundedCornerShape(999.dp))
                .background(day.dotColor ?: TrenoSurface2)
        )
    }
}
