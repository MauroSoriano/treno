package com.treno.app.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Surface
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
import com.treno.app.ui.theme.TrenoSurface
import com.treno.app.ui.theme.TrenoText

data class PillarUi(
    val name: String,
    val level: Int,
    val progress: Float,
    val xpLabel: String,
    val startColor: Color,
    val endColor: Color,
    val trackColor: Color,
    val active: Boolean = false,
)

@Composable
fun PillarCard(pillar: PillarUi, modifier: Modifier = Modifier) {
    val shape = RoundedCornerShape(18.dp)
    Surface(
        modifier = modifier
            .clip(shape)
            .border(
                width = if (pillar.active) 1.5.dp else 1.dp,
                color = if (pillar.active) TrenoBorderStrong else TrenoBorder,
                shape = shape
            ),
        color = TrenoSurface,
        shape = shape,
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            horizontalAlignment = Alignment.Start
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                LevelRing(
                    level = pillar.level,
                    progress = pillar.progress,
                    startColor = pillar.startColor,
                    endColor = pillar.endColor,
                    trackColor = pillar.trackColor,
                    size = 64.dp,
                    strokeWidth = 5.dp,
                )
                if (pillar.active) {
                    Text(
                        text = "ACTIVO",
                        color = TrenoMuted,
                        fontSize = 9.sp,
                        fontWeight = FontWeight.SemiBold,
                        letterSpacing = 1.sp,
                        modifier = Modifier
                            .background(Color.White.copy(alpha = 0.05f), RoundedCornerShape(999.dp))
                            .padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
            }
            Spacer(Modifier.height(14.dp))
            Text(
                text = pillar.name,
                color = TrenoText,
                fontSize = 16.sp,
                fontWeight = FontWeight.SemiBold
            )
            Spacer(Modifier.height(2.dp))
            Text(
                text = pillar.xpLabel,
                color = TrenoMuted,
                fontSize = 11.sp
            )
            Spacer(Modifier.height(10.dp))
            androidx.compose.foundation.layout.Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(3.dp)
                    .clip(RoundedCornerShape(999.dp))
                    .background(pillar.trackColor)
            ) {
                androidx.compose.foundation.layout.Box(
                    modifier = Modifier
                        .fillMaxWidth(pillar.progress.coerceIn(0f, 1f))
                        .height(3.dp)
                        .clip(RoundedCornerShape(999.dp))
                        .background(
                            brush = androidx.compose.ui.graphics.Brush.horizontalGradient(
                                listOf(pillar.startColor, pillar.endColor)
                            )
                        )
                )
            }
        }
    }
}
