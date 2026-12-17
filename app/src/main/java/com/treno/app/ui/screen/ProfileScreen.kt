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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.treno.app.data.entity.ProfileEntity
import com.treno.app.data.model.WeightUnit
import com.treno.app.ui.theme.BrandGreen
import com.treno.app.ui.theme.TrenoBg
import com.treno.app.ui.theme.TrenoBorder
import com.treno.app.ui.theme.TrenoMuted
import com.treno.app.ui.theme.TrenoSurface
import com.treno.app.ui.theme.TrenoText

@Composable
fun ProfileScreen(
    profile: ProfileEntity?,
    exerciseCount: Int,
    onChangeUnit: (WeightUnit) -> Unit,
    onChangeGoal: (Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    val unidad = profile?.weightUnit ?: WeightUnit.KG
    val objetivo = profile?.weeklyGoal ?: 4

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(TrenoBg)
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 20.dp)
    ) {
        Text("PERFIL", color = TrenoMuted, fontSize = 10.sp, fontWeight = FontWeight.SemiBold, letterSpacing = 1.6.sp)
        Spacer(Modifier.height(6.dp))
        Text("Ajustes", color = TrenoText, fontSize = 28.sp, fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(24.dp))

        Section("Unidad de peso") {
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                WeightUnit.entries.forEach { option ->
                    val selected = option == unidad
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(14.dp))
                            .background(if (selected) BrandGreen else TrenoSurface)
                            .border(1.dp, if (selected) BrandGreen else TrenoBorder, RoundedCornerShape(14.dp))
                            .clickable { onChangeUnit(option) }
                            .padding(vertical = 16.dp),
                    ) {
                        Text(
                            text = when (option) {
                                WeightUnit.KG -> "Kilogramos (kg)"
                                WeightUnit.LB -> "Libras (lb)"
                            },
                            color = if (selected) TrenoBg else TrenoText,
                            fontWeight = FontWeight.SemiBold,
                            modifier = Modifier.fillMaxWidth(),
                            textAlign = androidx.compose.ui.text.style.TextAlign.Center,
                        )
                    }
                }
            }
            Spacer(Modifier.height(8.dp))
            Text(
                "El peso se guarda siempre en kg. Si una máquina usa libras, Treno convierte y muestra el resultado en tu unidad.",
                color = TrenoMuted,
                fontSize = 12.sp,
                lineHeight = 18.sp,
            )
        }

        Spacer(Modifier.height(14.dp))

        Section("Objetivo semanal") {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = androidx.compose.ui.Alignment.CenterVertically,
            ) {
                Column {
                    Text("Sesiones por semana", color = TrenoText, fontWeight = FontWeight.SemiBold)
                    Text("Por defecto 4 · de lunes a domingo", color = TrenoMuted, fontSize = 12.sp)
                }
                Stepper(value = objetivo, onChange = onChangeGoal)
            }
        }

        Spacer(Modifier.height(14.dp))

        Section("Datos locales") {
            Text("$exerciseCount ejercicios en tu biblioteca", color = TrenoText, fontWeight = FontWeight.SemiBold)
            Spacer(Modifier.height(6.dp))
            Text(
                "Todo se guarda en este dispositivo. Los descansos y eventos inesperados no rompen tu racha.",
                color = TrenoMuted,
                fontSize = 12.sp,
                lineHeight = 18.sp,
            )
        }

        Spacer(Modifier.height(80.dp))
    }
}

@Composable
private fun Section(title: String, content: @Composable () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .background(TrenoSurface)
            .border(1.dp, TrenoBorder, RoundedCornerShape(18.dp))
            .padding(16.dp)
    ) {
        Text(title.uppercase(), color = TrenoMuted, fontSize = 10.sp, fontWeight = FontWeight.SemiBold, letterSpacing = 1.2.sp)
        Spacer(Modifier.height(12.dp))
        content()
    }
}

@Composable
private fun Stepper(value: Int, onChange: (Int) -> Unit) {
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = androidx.compose.ui.Alignment.CenterVertically) {
        PillButton(text = "−") { onChange(value - 1) }
        Text(value.toString(), color = TrenoText, fontSize = 24.sp, fontWeight = FontWeight.Bold)
        PillButton(text = "+") { onChange(value + 1) }
    }
}

@Composable
private fun PillButton(text: String, onClick: () -> Unit) {
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(12.dp))
            .background(TrenoSurface)
            .border(1.dp, TrenoBorder, RoundedCornerShape(12.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 14.dp, vertical = 8.dp),
    ) {
        Text(text, color = BrandGreen, fontSize = 18.sp, fontWeight = FontWeight.Bold)
    }
}
