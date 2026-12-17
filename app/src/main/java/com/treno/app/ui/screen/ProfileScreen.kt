package com.treno.app.ui.screen

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.FitnessCenter
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.treno.app.data.entity.ProfileEntity
import com.treno.app.data.model.Sexo
import com.treno.app.data.model.WeightUnit
import com.treno.app.data.progress.formatOneDecimal
import com.treno.app.data.progress.parseDecimalInput
import com.treno.app.data.progress.parseIntInput
import com.treno.app.data.session.parseWeightInput
import com.treno.app.data.session.weightInputValue
import com.treno.app.ui.theme.BrandGreen
import com.treno.app.ui.theme.TrenoBg
import com.treno.app.ui.theme.TrenoBorder
import com.treno.app.ui.theme.TrenoMuted
import com.treno.app.ui.theme.TrenoSurface
import com.treno.app.ui.theme.TrenoSurface2
import com.treno.app.ui.theme.TrenoText

@Composable
fun ProfileScreen(
    profile: ProfileEntity?,
    exerciseCount: Int,
    onChangeUnit: (WeightUnit) -> Unit,
    onChangeGoal: (Int) -> Unit,
    onOpenExercises: () -> Unit,
    onSaveBody: (pesoKg: Double?, alturaCm: Int?, edad: Int?, sexo: Sexo?, grasaPct: Double?, masaMuscularKg: Double?) -> Unit = { _, _, _, _, _, _ -> },
    onSaveName: (String) -> Unit = {},
    modifier: Modifier = Modifier,
) {
    val unidad = profile?.weightUnit ?: WeightUnit.KG
    val objetivo = profile?.weeklyGoal ?: 4
    var nombre by remember(profile?.nombre) { mutableStateOf(profile?.nombre.orEmpty()) }
    var nombreGuardado by remember { mutableStateOf(false) }
    val focusNombre = LocalFocusManager.current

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

        Section("Tu nombre") {
            OutlinedTextField(
                value = nombre,
                onValueChange = { value ->
                    nombreGuardado = false
                    nombre = value.take(40)
                },
                placeholder = { Text("Cómo quieres que te llamemos") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
            )
            Spacer(Modifier.height(8.dp))
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .background(BrandGreen)
                    .clickable {
                        focusNombre.clearFocus()
                        onSaveName(nombre)
                        nombreGuardado = true
                    }
                    .padding(vertical = 13.dp),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                if (nombreGuardado) {
                    Icon(
                        Icons.Rounded.Check,
                        contentDescription = null,
                        tint = TrenoBg,
                        modifier = Modifier.size(17.dp),
                    )
                    Spacer(Modifier.width(5.dp))
                }
                Text(
                    text = if (nombreGuardado) "Nombre guardado" else "Guardar nombre",
                    color = TrenoBg,
                    fontWeight = FontWeight.SemiBold,
                )
            }
            Spacer(Modifier.height(6.dp))
            Text(
                "Se muestra en Inicio. Si lo dejas vacío aparece «Atleta».",
                color = TrenoMuted,
                fontSize = 10.sp,
                lineHeight = 14.sp,
            )
        }

        Spacer(Modifier.height(14.dp))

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
                            textAlign = TextAlign.Center,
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

        BodyDataSection(
            profile = profile,
            unidad = unidad,
            onSaveBody = onSaveBody,
        )

        Spacer(Modifier.height(14.dp))

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(18.dp))
                .background(TrenoSurface)
                .border(1.dp, TrenoBorder, RoundedCornerShape(18.dp))
                .clickable(onClick = onOpenExercises)
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(
                modifier = Modifier
                    .size(42.dp)
                    .clip(RoundedCornerShape(13.dp))
                    .background(BrandGreen.copy(alpha = 0.14f)),
                contentAlignment = Alignment.Center,
            ) {
                Icon(Icons.Rounded.FitnessCenter, contentDescription = null, tint = BrandGreen)
            }
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                Text("Ejercicios", color = TrenoText, fontSize = 16.sp, fontWeight = FontWeight.SemiBold)
                Spacer(Modifier.height(2.dp))
                Text(
                    "Biblioteca ($exerciseCount) y habituales por tipo de entreno",
                    color = TrenoMuted,
                    fontSize = 12.sp,
                    lineHeight = 17.sp,
                )
            }
            Icon(Icons.Rounded.ChevronRight, contentDescription = "Abrir ejercicios", tint = TrenoMuted)
        }

        Spacer(Modifier.height(14.dp))

        Section("Datos locales") {
            Text("Todo se guarda en este dispositivo", color = TrenoText, fontWeight = FontWeight.SemiBold)
            Spacer(Modifier.height(6.dp))
            Text(
                "Los descansos y eventos inesperados no rompen tu racha. Los ejercicios que crees tú también se guardan solo aquí.",
                color = TrenoMuted,
                fontSize = 12.sp,
                lineHeight = 18.sp,
            )
        }

        Spacer(Modifier.height(80.dp))
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun BodyDataSection(
    profile: ProfileEntity?,
    unidad: WeightUnit,
    onSaveBody: (pesoKg: Double?, alturaCm: Int?, edad: Int?, sexo: Sexo?, grasaPct: Double?, masaMuscularKg: Double?) -> Unit,
) {
    // Los campos se reinician cuando cambia lo guardado (tras guardar) o la unidad elegida.
    var peso by remember(profile?.pesoKg, unidad) {
        mutableStateOf(profile?.pesoKg?.let { weightInputValue(it, unidad) }.orEmpty())
    }
    var altura by remember(profile?.alturaCm) {
        mutableStateOf(profile?.alturaCm?.toString().orEmpty())
    }
    var edad by remember(profile?.edad) {
        mutableStateOf(profile?.edad?.toString().orEmpty())
    }
    var sexo by remember(profile?.sexo) { mutableStateOf(profile?.sexo) }
    var grasa by remember(profile?.grasaCorporalPct) {
        mutableStateOf(profile?.grasaCorporalPct?.let { formatOneDecimal(it) }.orEmpty())
    }
    var musculo by remember(profile?.masaMuscularKg, unidad) {
        mutableStateOf(profile?.masaMuscularKg?.let { weightInputValue(it, unidad) }.orEmpty())
    }
    var guardado by remember { mutableStateOf(false) }
    val focus = LocalFocusManager.current

    fun editar(cambio: () -> Unit) {
        guardado = false
        cambio()
    }

    Section("Datos corporales") {
        Text(
            "Opcionales. Se usan en Progreso para estimar calorías quemadas, recomendaciones semanales y tu IMC.",
            color = TrenoMuted,
            fontSize = 12.sp,
            lineHeight = 17.sp,
        )
        Spacer(Modifier.height(10.dp))

        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedTextField(
                value = peso,
                onValueChange = { value ->
                    editar { peso = value.filter { it.isDigit() || it == ',' || it == '.' } }
                },
                label = { Text("Peso (${unidad.label})") },
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                modifier = Modifier.weight(1f),
            )
            OutlinedTextField(
                value = altura,
                onValueChange = { value -> editar { altura = value.filter(Char::isDigit).take(3) } },
                label = { Text("Altura (cm)") },
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                modifier = Modifier.weight(1f),
            )
        }
        Spacer(Modifier.height(8.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedTextField(
                value = edad,
                onValueChange = { value -> editar { edad = value.filter(Char::isDigit).take(3) } },
                label = { Text("Edad") },
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                modifier = Modifier.weight(1f),
            )
            OutlinedTextField(
                value = grasa,
                onValueChange = { value ->
                    editar { grasa = value.filter { it.isDigit() || it == ',' || it == '.' } }
                },
                label = { Text("Grasa (%)") },
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                modifier = Modifier.weight(1f),
            )
        }
        Spacer(Modifier.height(8.dp))
        OutlinedTextField(
            value = musculo,
            onValueChange = { value ->
                editar { musculo = value.filter { it.isDigit() || it == ',' || it == '.' } }
            },
            label = { Text("Masa muscular (${unidad.label})") },
            singleLine = true,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
            modifier = Modifier.fillMaxWidth(),
        )
        Spacer(Modifier.height(10.dp))
        Text("Sexo", color = TrenoMuted, fontSize = 11.sp, fontWeight = FontWeight.SemiBold, letterSpacing = 1.sp)
        Spacer(Modifier.height(6.dp))
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Sexo.entries.forEach { option ->
                val selected = option == sexo
                val shape = RoundedCornerShape(999.dp)
                Box(
                    modifier = Modifier
                        .clip(shape)
                        .background(if (selected) BrandGreen.copy(alpha = 0.18f) else TrenoSurface2)
                        .border(1.dp, if (selected) BrandGreen else TrenoBorder, shape)
                        .clickable { editar { sexo = if (selected) null else option } }
                        .padding(horizontal = 14.dp, vertical = 8.dp),
                ) {
                    Text(
                        option.label,
                        color = if (selected) TrenoText else TrenoMuted,
                        fontSize = 13.sp,
                        fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal,
                    )
                }
            }
        }
        Spacer(Modifier.height(12.dp))
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(14.dp))
                .background(BrandGreen)
                .clickable {
                    focus.clearFocus()
                    onSaveBody(
                        parseWeightInput(peso, unidad),
                        parseIntInput(altura),
                        parseIntInput(edad),
                        sexo,
                        parseDecimalInput(grasa),
                        parseWeightInput(musculo, unidad),
                    )
                    guardado = true
                }
                .padding(vertical = 13.dp),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            if (guardado) {
                Icon(
                    Icons.Rounded.Check,
                    contentDescription = null,
                    tint = TrenoBg,
                    modifier = Modifier.size(17.dp),
                )
                Spacer(Modifier.width(5.dp))
            }
            Text(
                text = if (guardado) "Datos guardados" else "Guardar datos corporales",
                color = TrenoBg,
                fontWeight = FontWeight.SemiBold,
            )
        }
        Spacer(Modifier.height(6.dp))
        Text(
            "Se guardan solo en este dispositivo. Deja en blanco lo que no quieras rellenar.",
            color = TrenoMuted,
            fontSize = 10.sp,
            lineHeight = 14.sp,
        )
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
