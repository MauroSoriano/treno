package com.treno.app.ui.components

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.animateIntAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.treno.app.data.model.Pillar
import com.treno.app.data.progress.formatXp
import com.treno.app.ui.theme.TrenoBorder
import com.treno.app.ui.theme.TrenoBorderStrong
import com.treno.app.ui.theme.TrenoMuted
import com.treno.app.ui.theme.TrenoSurface
import com.treno.app.ui.theme.TrenoText

data class PillarUi(
    val pillar: Pillar,
    val name: String,
    val level: Int,
    val progress: Float,
    val xp: Int,
    val nextLevelXp: Int?,
    val startColor: Color,
    val endColor: Color,
    val trackColor: Color,
    val active: Boolean = false,
)

@Composable
fun PillarCard(
    pillar: PillarUi,
    modifier: Modifier = Modifier,
    onClick: () -> Unit = {},
) {
    val shape = RoundedCornerShape(18.dp)
    // La tarjeta "late" cuando cambian los datos: el anillo, el nivel y la XP se animan.
    val animatedProgress by animateFloatAsState(
        targetValue = pillar.progress.coerceIn(0f, 1f),
        animationSpec = spring(dampingRatio = Spring.DampingRatioLowBouncy, stiffness = Spring.StiffnessVeryLow),
        label = "pillar-progress",
    )
    val animatedLevel by animateIntAsState(
        targetValue = pillar.level,
        animationSpec = tween(durationMillis = 450),
        label = "pillar-level",
    )
    val animatedXp by animateIntAsState(
        targetValue = pillar.xp,
        animationSpec = tween(durationMillis = 700),
        label = "pillar-xp",
    )
    val xpLabel = if (pillar.nextLevelXp == null) {
        "${formatXp(animatedXp)} XP · Nivel máximo"
    } else {
        "${formatXp(animatedXp)} / ${formatXp(pillar.nextLevelXp)} XP"
    }

    Surface(
        modifier = modifier
            .clip(shape)
            .clickable(onClick = onClick)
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
                    level = animatedLevel,
                    progress = animatedProgress,
                    startColor = pillar.startColor,
                    endColor = pillar.endColor,
                    trackColor = pillar.trackColor,
                    size = 64.dp,
                    strokeWidth = 5.dp,
                )
                if (pillar.active) {
                    Box(
                        modifier = Modifier
                            .padding(top = 2.dp, end = 2.dp)
                            .size(8.dp)
                            .clip(CircleShape)
                            .background(pillar.endColor)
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
                text = xpLabel,
                color = TrenoMuted,
                fontSize = 11.sp,
                maxLines = 1,
            )
            Spacer(Modifier.height(10.dp))
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(3.dp)
                    .clip(RoundedCornerShape(999.dp))
                    .background(pillar.trackColor)
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth(animatedProgress)
                        .height(3.dp)
                        .clip(RoundedCornerShape(999.dp))
                        .background(
                            brush = Brush.horizontalGradient(
                                listOf(pillar.startColor, pillar.endColor)
                            )
                        )
                )
            }
        }
    }
}
