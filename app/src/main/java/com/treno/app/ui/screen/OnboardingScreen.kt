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
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.FitnessCenter
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.treno.app.data.model.WeightUnit
import com.treno.app.ui.theme.BrandGreen
import com.treno.app.ui.theme.TrenoBg
import com.treno.app.ui.theme.TrenoBorder
import com.treno.app.ui.theme.TrenoMuted
import com.treno.app.ui.theme.TrenoSurface
import com.treno.app.ui.theme.TrenoSurface2
import com.treno.app.ui.theme.TrenoSurface3
import com.treno.app.ui.theme.TrenoText

private const val TOTAL_PASOS = 3

/**
 * Bienvenida en 3 pasos para instalaciones nuevas: nombre, objetivo semanal y unidad de peso.
 * Al terminar guarda todo en el perfil y marca el onboarding como completado; a partir de
 * ahí la app abre directamente en Inicio. También se puede omitir el nombre (será «Atleta»).
 */
@Composable
fun OnboardingScreen(
    initialName: String = "",
    initialGoal: Int = 4,
    initialUnit: WeightUnit = WeightUnit.KG,
    onFinish: (nombre: String, objetivoSemanal: Int, unidad: WeightUnit) -> Unit,
    modifier: Modifier = Modifier,
) {
    var paso by rememberSaveable { mutableIntStateOf(0) }
    var nombre by rememberSaveable { mutableStateOf(initialName) }
    var objetivo by rememberSaveable { mutableIntStateOf(initialGoal.coerceIn(1, 7)) }
    var unidad by rememberSaveable { mutableStateOf(initialUnit) }
    val focus = LocalFocusManager.current

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(TrenoBg)
            .statusBarsPadding()
            .navigationBarsPadding()
            .imePadding()
            .padding(horizontal = 24.dp, vertical = 14.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(22.dp)
                        .clip(CircleShape)
                        .background(Brush.linearGradient(listOf(BrandGreen, Color(0xFF63D89A)))),
                    contentAlignment = Alignment.Center,
                ) {
                    Text("T", color = Color(0xFF182108), fontWeight = FontWeight.Black, fontSize = 13.sp)
                }
                Spacer(Modifier.width(7.dp))
                Text(
                    "TRENO",
                    color = TrenoText,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 2.4.sp,
                )
            }
            Text(
                "PASO ${paso + 1} DE $TOTAL_PASOS",
                color = TrenoMuted,
                fontSize = 10.sp,
                fontWeight = FontWeight.SemiBold,
                letterSpacing = 1.4.sp,
            )
        }

        Spacer(Modifier.height(16.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            repeat(TOTAL_PASOS) { indice ->
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .height(4.dp)
                        .clip(RoundedCornerShape(999.dp))
                        .background(
                            when {
                                indice < paso -> BrandGreen.copy(alpha = 0.55f)
                                indice == paso -> BrandGreen
                                else -> TrenoSurface3
                            }
                        ),
                )
            }
        }

        Spacer(Modifier.height(26.dp))
        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .verticalScroll(rememberScrollState()),
        ) {
            when (paso) {
                0 -> OnboardingNameStep(
                    nombre = nombre,
                    onChange = { value -> nombre = value.take(40) },
                )
                1 -> OnboardingGoalStep(
                    objetivo = objetivo,
                    onChange = { objetivo = it.coerceIn(1, 7) },
                )
                else -> OnboardingUnitStep(
                    unidad = unidad,
                    onChange = { unidad = it },
                )
            }
        }

        Spacer(Modifier.height(12.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            if (paso > 0) {
                val backShape = RoundedCornerShape(16.dp)
                Box(
                    modifier = Modifier
                        .weight(0.42f)
                        .height(54.dp)
                        .clip(backShape)
                        .background(TrenoSurface)
                        .border(1.dp, TrenoBorder, backShape)
                        .clickable {
                            focus.clearFocus()
                            paso--
                        },
                    contentAlignment = Alignment.Center,
                ) {
                    Text("Atrás", color = TrenoText, fontWeight = FontWeight.SemiBold)
                }
            }
            Box(
                modifier = Modifier
                    .weight(1f)
                    .height(54.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .background(Brush.horizontalGradient(listOf(BrandGreen, Color(0xFF8FCF52))))
                    .clickable {
                        if (paso < TOTAL_PASOS - 1) {
                            focus.clearFocus()
                            paso++
                        } else {
                            focus.clearFocus()
                            onFinish(nombre.trim(), objetivo, unidad)
                        }
                    },
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = if (paso < TOTAL_PASOS - 1) "Continuar" else "Empezar",
                    color = Color(0xFF182108),
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp,
                )
            }
        }
        Spacer(Modifier.height(10.dp))
        Text(
            "Todo se guarda solo en tu teléfono · Podrás cambiar esto en Perfil",
            color = TrenoMuted,
            fontSize = 10.sp,
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth(),
        )
    }
}

@Composable
private fun OnboardingKicker(text: String) {
    Text(
        text,
        color = BrandGreen,
        fontSize = 10.sp,
        fontWeight = FontWeight.SemiBold,
        letterSpacing = 1.8.sp,
    )
}

@Composable
private fun OnboardingNameStep(nombre: String, onChange: (String) -> Unit) {
    OnboardingKicker("BIENVENIDO A TRENO")
    Spacer(Modifier.height(8.dp))
    Text(
        "Tu nombre,\npara empezar",
        color = TrenoText,
        fontSize = 32.sp,
        fontWeight = FontWeight.Bold,
        lineHeight = 36.sp,
    )
    Spacer(Modifier.height(10.dp))
    Text(
        "Lo usamos para saludarte en Inicio. Si lo dejas vacío aparecerás como «Atleta»; puedes cambiarlo cuando quieras en Perfil.",
        color = TrenoMuted,
        fontSize = 13.sp,
        lineHeight = 19.sp,
    )
    Spacer(Modifier.height(20.dp))
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(
            modifier = Modifier
                .size(46.dp)
                .clip(RoundedCornerShape(14.dp))
                .background(BrandGreen.copy(alpha = 0.15f)),
            contentAlignment = Alignment.Center,
        ) {
            Icon(Icons.Rounded.Person, contentDescription = null, tint = BrandGreen)
        }
        Spacer(Modifier.width(12.dp))
        OutlinedTextField(
            value = nombre,
            onValueChange = onChange,
            placeholder = { Text("Tu nombre", color = TrenoMuted) },
            singleLine = true,
            keyboardOptions = KeyboardOptions(
                capitalization = KeyboardCapitalization.Words,
                imeAction = ImeAction.Done,
            ),
            textStyle = androidx.compose.ui.text.TextStyle(
                color = TrenoText,
                fontSize = 18.sp,
                fontWeight = FontWeight.SemiBold,
            ),
            modifier = Modifier.weight(1f),
        )
    }
    Spacer(Modifier.height(22.dp))
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        OnboardingBullet("Planifica tu semana por tipos de entrenamiento")
        OnboardingBullet("Registra peso, series y repeticiones en cada sesión")
        OnboardingBullet("Sin castigos: los descansos y eventos no rompen la racha")
        OnboardingBullet("Tus datos y copias se quedan en este dispositivo")
    }
}

@Composable
private fun OnboardingBullet(text: String) {
    Row(verticalAlignment = Alignment.Top) {
        Box(
            modifier = Modifier
                .padding(top = 6.dp)
                .size(6.dp)
                .clip(CircleShape)
                .background(BrandGreen),
        )
        Spacer(Modifier.width(9.dp))
        Text(text, color = TrenoMuted, fontSize = 12.sp, lineHeight = 18.sp)
    }
}

@Composable
private fun OnboardingGoalStep(objetivo: Int, onChange: (Int) -> Unit) {
    OnboardingKicker("TU SEMANA")
    Spacer(Modifier.height(8.dp))
    Text(
        "¿Cuántos días\nquieres entrenar?",
        color = TrenoText,
        fontSize = 32.sp,
        fontWeight = FontWeight.Bold,
        lineHeight = 36.sp,
    )
    Spacer(Modifier.height(10.dp))
    Text(
        "Es tu objetivo semanal. Podrás cambiarlo en Perfil. Los descansos y los eventos inesperados no rompen la racha.",
        color = TrenoMuted,
        fontSize = 13.sp,
        lineHeight = 19.sp,
    )
    Spacer(Modifier.height(22.dp))
    val shape = RoundedCornerShape(20.dp)
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(shape)
            .background(TrenoSurface)
            .border(1.dp, TrenoBorder, shape)
            .padding(horizontal = 16.dp, vertical = 18.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            OnboardingRoundButton("−", enabled = objetivo > 1) { onChange(objetivo - 1) }
            Column(
                modifier = Modifier.width(150.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Text(
                    objetivo.toString(),
                    color = BrandGreen,
                    fontSize = 58.sp,
                    fontWeight = FontWeight.Bold,
                    lineHeight = 60.sp,
                )
                Text(
                    if (objetivo == 1) "día por semana" else "días por semana",
                    color = TrenoMuted,
                    fontSize = 12.sp,
                )
            }
            OnboardingRoundButton("+", enabled = objetivo < 7) { onChange(objetivo + 1) }
        }
        Spacer(Modifier.height(16.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(7.dp)) {
            (1..7).forEach { dia ->
                val selected = dia == objetivo
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .height(36.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(if (selected) BrandGreen else TrenoSurface2)
                        .border(1.dp, if (selected) BrandGreen else TrenoBorder, RoundedCornerShape(10.dp))
                        .clickable { onChange(dia) },
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        dia.toString(),
                        color = if (selected) Color(0xFF182108) else TrenoMuted,
                        fontSize = 13.sp,
                        fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal,
                    )
                }
            }
        }
    }
    Spacer(Modifier.height(16.dp))
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(BrandGreen.copy(alpha = 0.08f))
            .border(1.dp, BrandGreen.copy(alpha = 0.25f), RoundedCornerShape(14.dp))
            .padding(12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(Icons.Rounded.FitnessCenter, contentDescription = null, tint = BrandGreen, modifier = Modifier.size(18.dp))
        Spacer(Modifier.width(9.dp))
        Text(
            "Por defecto 4 días. La OMS recomienda al menos 2 días de fuerza y 150 min de cardio por semana; aquí lo adaptas a tu ritmo.",
            color = TrenoMuted,
            fontSize = 11.sp,
            lineHeight = 16.sp,
        )
    }
}

@Composable
private fun OnboardingRoundButton(text: String, enabled: Boolean, onClick: () -> Unit) {
    Box(
        modifier = Modifier
            .size(48.dp)
            .clip(CircleShape)
            .background(TrenoSurface2)
            .border(1.dp, if (enabled) TrenoBorder else TrenoSurface3, CircleShape)
            .clickable(enabled = enabled, onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text,
            color = if (enabled) BrandGreen else TrenoMuted.copy(alpha = 0.4f),
            fontSize = 24.sp,
            fontWeight = FontWeight.Bold,
        )
    }
}

@Composable
private fun OnboardingUnitStep(unidad: WeightUnit, onChange: (WeightUnit) -> Unit) {
    OnboardingKicker("TUS UNIDADES")
    Spacer(Modifier.height(8.dp))
    Text(
        "¿Cómo prefieres\nel peso?",
        color = TrenoText,
        fontSize = 32.sp,
        fontWeight = FontWeight.Bold,
        lineHeight = 36.sp,
    )
    Spacer(Modifier.height(10.dp))
    Text(
        "Elige kg o lb para mostrarlo en toda la app. Internamente todo se guarda en kg; si una máquina usa otra unidad, Treno convierte y te lo muestra en la tuya.",
        color = TrenoMuted,
        fontSize = 13.sp,
        lineHeight = 19.sp,
    )
    Spacer(Modifier.height(20.dp))
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        UnitOptionCard(
            titulo = "Kilogramos",
            sigla = "kg",
            descripcion = "Barras, mancuernas, máquinas y discos en kilos.",
            selected = unidad == WeightUnit.KG,
            onClick = { onChange(WeightUnit.KG) },
        )
        UnitOptionCard(
            titulo = "Libras",
            sigla = "lb",
            descripcion = "Máquinas con pila en libras o mancuernas en lb.",
            selected = unidad == WeightUnit.LB,
            onClick = { onChange(WeightUnit.LB) },
        )
    }
    Spacer(Modifier.height(14.dp))
    Text(
        "Podrás cambiarlo en cualquier momento en Perfil; Treno convierte automáticamente los pesos que ya hayas registrado.",
        color = TrenoMuted,
        fontSize = 11.sp,
        lineHeight = 16.sp,
    )
}

@Composable
private fun UnitOptionCard(
    titulo: String,
    sigla: String,
    descripcion: String,
    selected: Boolean,
    onClick: () -> Unit,
) {
    val shape = RoundedCornerShape(18.dp)
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(shape)
            .background(if (selected) BrandGreen.copy(alpha = 0.1f) else TrenoSurface)
            .border(1.5.dp, if (selected) BrandGreen else TrenoBorder, shape)
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 16.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            modifier = Modifier
                .size(56.dp)
                .clip(RoundedCornerShape(16.dp))
                .background(if (selected) BrandGreen else TrenoSurface2),
            contentAlignment = Alignment.Center,
        ) {
            Text(
                sigla,
                color = if (selected) Color(0xFF182108) else TrenoText,
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
            )
        }
        Spacer(Modifier.width(14.dp))
        Column(Modifier.weight(1f)) {
            Text(titulo, color = TrenoText, fontSize = 17.sp, fontWeight = FontWeight.SemiBold)
            Spacer(Modifier.height(2.dp))
            Text(descripcion, color = TrenoMuted, fontSize = 12.sp, lineHeight = 17.sp)
        }
        if (selected) {
            Spacer(Modifier.width(8.dp))
            Box(
                modifier = Modifier
                    .size(26.dp)
                    .clip(CircleShape)
                    .background(BrandGreen),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    Icons.Rounded.Check,
                    contentDescription = "Seleccionado",
                    tint = Color(0xFF182108),
                    modifier = Modifier.size(17.dp),
                )
            }
        }
    }
}
