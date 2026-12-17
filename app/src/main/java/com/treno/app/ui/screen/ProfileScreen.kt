package com.treno.app.ui.screen

import android.Manifest
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import com.treno.app.data.entity.ProfileEntity
import com.treno.app.data.model.Sexo
import com.treno.app.data.model.WeightUnit
import com.treno.app.data.progress.estimateBodyComposition
import com.treno.app.data.progress.estimateMuscleKg
import com.treno.app.data.progress.formatOneDecimal
import com.treno.app.data.progress.parseDecimalInput
import com.treno.app.data.progress.parseIntInput
import com.treno.app.data.reminder.formatReminderTime
import com.treno.app.data.reminder.shiftReminderHour
import com.treno.app.data.reminder.shiftReminderMinute
import com.treno.app.data.session.parseWeightInput
import com.treno.app.data.session.weightInputValue
import com.treno.app.ui.theme.BrandGreen
import com.treno.app.ui.theme.Danger
import com.treno.app.ui.theme.TrenoBg
import com.treno.app.ui.theme.TrenoBorder
import com.treno.app.ui.theme.TrenoMuted
import com.treno.app.ui.theme.TrenoSurface
import com.treno.app.ui.theme.TrenoSurface2
import com.treno.app.ui.theme.TrenoText
import java.time.LocalDate

@Composable
fun ProfileScreen(
    profile: ProfileEntity?,
    exerciseCount: Int,
    onChangeUnit: (WeightUnit) -> Unit,
    onChangeGoal: (Int) -> Unit,
    onOpenExercises: () -> Unit,
    onSaveBody: (
        pesoKg: Double?,
        alturaCm: Int?,
        edad: Int?,
        sexo: Sexo?,
        grasaPct: Double?,
        masaMuscularKg: Double?,
        cuelloCm: Double?,
        cinturaCm: Double?,
        caderaCm: Double?,
        pechoCm: Double?,
        brazoCm: Double?,
    ) -> Unit = { _, _, _, _, _, _, _, _, _, _, _ -> },
    onSaveName: (String) -> Unit = {},
    onChangeReminder: (activo: Boolean, hora: Int, minuto: Int) -> Unit = { _, _, _ -> },
    onChangeRestAlert: (Boolean) -> Unit = {},
    onChangeWeeklySummary: (Boolean) -> Unit = {},
    backupMessage: String? = null,
    onExportJson: (Uri) -> Unit = {},
    onExportCsv: (Uri) -> Unit = {},
    onImportJson: (Uri) -> Unit = {},
    onRestoreLocal: () -> Unit = {},
    onDeleteAllData: () -> Unit = {},
    onClearBackupMessage: () -> Unit = {},
    modifier: Modifier = Modifier,
) {
    val unidad = profile?.weightUnit ?: WeightUnit.KG
    val objetivo = profile?.weeklyGoal ?: 4
    val recordatorioActivo = profile?.recordatorioActivo ?: false
    val recordatorioHora = profile?.recordatorioHora ?: 20
    val recordatorioMinuto = profile?.recordatorioMinuto ?: 0
    val avisoDescanso = profile?.avisoDescanso ?: true
    val resumenSemanalActivo = profile?.resumenSemanalActivo ?: false
    val context = LocalContext.current
    var nombre by remember(profile?.nombre) { mutableStateOf(profile?.nombre.orEmpty()) }
    var nombreGuardado by remember { mutableStateOf(false) }
    var confirmarBorrado by remember { mutableStateOf(false) }
    val focusNombre = LocalFocusManager.current
    val permisoNotificaciones = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { /* Si se concede o no, el recordatorio queda activado; la notificación depende del permiso. */ }
    val exportarJson = rememberLauncherForActivityResult(
        ActivityResultContracts.CreateDocument("application/json")
    ) { uri -> if (uri != null) onExportJson(uri) }
    val exportarCsv = rememberLauncherForActivityResult(
        ActivityResultContracts.CreateDocument("text/csv")
    ) { uri -> if (uri != null) onExportCsv(uri) }
    val importarJson = rememberLauncherForActivityResult(
        ActivityResultContracts.OpenDocument()
    ) { uri -> if (uri != null) onImportJson(uri) }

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

        Section("Recordatorios") {
            ToggleRow(
                title = "Recordatorio diario",
                subtitle = if (recordatorioActivo) {
                    "Cada día a las ${formatReminderTime(recordatorioHora, recordatorioMinuto)}. Se reprograma si reinicias el teléfono."
                } else {
                    "Aviso opcional a la hora que elijas para entrenar."
                },
                checked = recordatorioActivo,
                onChange = { activo ->
                    if (activo &&
                        Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
                        ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) !=
                        PackageManager.PERMISSION_GRANTED
                    ) {
                        permisoNotificaciones.launch(Manifest.permission.POST_NOTIFICATIONS)
                    }
                    onChangeReminder(activo, recordatorioHora, recordatorioMinuto)
                },
            )
            if (recordatorioActivo) {
                Spacer(Modifier.height(10.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column(Modifier.weight(1f)) {
                        Text("Hora del aviso", color = TrenoText, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                        Text(
                            formatReminderTime(recordatorioHora, recordatorioMinuto),
                            color = BrandGreen,
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold,
                        )
                    }
                    PillButton(text = "−") {
                        val (h, m) = shiftReminderHour(recordatorioHora, recordatorioMinuto, -1)
                        onChangeReminder(true, h, m)
                    }
                    Spacer(Modifier.width(6.dp))
                    PillButton(text = "+") {
                        val (h, m) = shiftReminderHour(recordatorioHora, recordatorioMinuto, 1)
                        onChangeReminder(true, h, m)
                    }
                }
                Spacer(Modifier.height(8.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column(Modifier.weight(1f)) {
                        Text("Minutos", color = TrenoText, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                        Text("En pasos de 15 min", color = TrenoMuted, fontSize = 11.sp)
                    }
                    PillButton(text = "−") {
                        val (h, m) = shiftReminderMinute(recordatorioHora, recordatorioMinuto, -15)
                        onChangeReminder(true, h, m)
                    }
                    Spacer(Modifier.width(6.dp))
                    PillButton(text = "+") {
                        val (h, m) = shiftReminderMinute(recordatorioHora, recordatorioMinuto, 15)
                        onChangeReminder(true, h, m)
                    }
                }
            }
            Spacer(Modifier.height(12.dp))
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(1.dp)
                    .background(TrenoBorder),
            )
            Spacer(Modifier.height(12.dp))
            ToggleRow(
                title = "Aviso al terminar el descanso",
                subtitle = "Suena, vibra y muestra una notificación cuando acaba el descanso entre series.",
                checked = avisoDescanso,
                onChange = onChangeRestAlert,
            )
            Spacer(Modifier.height(12.dp))
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(1.dp)
                    .background(TrenoBorder),
            )
            Spacer(Modifier.height(12.dp))
            ToggleRow(
                title = "Resumen semanal",
                subtitle = "Notificación los domingos a las 20:00 con tus sesiones, minutos y calorías de la semana.",
                checked = resumenSemanalActivo,
                onChange = { activo ->
                    if (activo &&
                        Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
                        ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) !=
                        PackageManager.PERMISSION_GRANTED
                    ) {
                        permisoNotificaciones.launch(Manifest.permission.POST_NOTIFICATIONS)
                    }
                    onChangeWeeklySummary(activo)
                },
            )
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

        Section("Backup y datos") {
            Text(
                "Tus datos no salen del teléfono. Se guarda una copia automática diaria (últimos 7 días) dentro de la app; puedes exportarlos o restaurarlos cuando quieras.",
                color = TrenoMuted,
                fontSize = 12.sp,
                lineHeight = 17.sp,
            )
            if (backupMessage != null) {
                Spacer(Modifier.height(10.dp))
                val bannerShape = RoundedCornerShape(12.dp)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(bannerShape)
                        .background(BrandGreen.copy(alpha = 0.1f))
                        .border(1.dp, BrandGreen.copy(alpha = 0.35f), bannerShape)
                        .padding(start = 12.dp, end = 4.dp, top = 4.dp, bottom = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        backupMessage,
                        color = TrenoText,
                        fontSize = 12.sp,
                        lineHeight = 16.sp,
                        modifier = Modifier.weight(1f),
                    )
                    TextButton(onClick = onClearBackupMessage) {
                        Text("OK", color = BrandGreen, fontWeight = FontWeight.SemiBold, fontSize = 12.sp)
                    }
                }
            }
            Spacer(Modifier.height(10.dp))
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                SettingAction(
                    title = "Exportar backup (JSON)",
                    subtitle = "Copia completa: perfil, plan, biblioteca, sesiones y récords.",
                    onClick = { exportarJson.launch("treno-backup-${LocalDate.now()}.json") },
                )
                SettingAction(
                    title = "Exportar historial (CSV)",
                    subtitle = "Tus series en una hoja de cálculo, para leer o analizar.",
                    onClick = { exportarCsv.launch("treno-sesiones-${LocalDate.now()}.csv") },
                )
                SettingAction(
                    title = "Importar backup (JSON)",
                    subtitle = "Sustituye los datos actuales por los del archivo.",
                    onClick = { importarJson.launch(arrayOf("*/*")) },
                )
                SettingAction(
                    title = "Restaurar última copia local",
                    subtitle = "Vuelve a la copia automática más reciente de este teléfono.",
                    onClick = onRestoreLocal,
                )
                SettingAction(
                    title = "Borrar todos los datos",
                    subtitle = "Deja la app como recién instalada. No se puede deshacer.",
                    danger = true,
                    onClick = { confirmarBorrado = true },
                )
            }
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

    if (confirmarBorrado) {
        AlertDialog(
            onDismissRequest = { confirmarBorrado = false },
            containerColor = TrenoSurface,
            title = { Text("Borrar todos los datos", color = TrenoText, fontWeight = FontWeight.Bold) },
            text = {
                Text(
                    "Se borrarán todas tus sesiones, plan, eventos, ejercicios propios, ajustes y copias locales. La app quedará como recién instalada. Esta acción no se puede deshacer.",
                    color = TrenoMuted,
                    fontSize = 14.sp,
                    lineHeight = 20.sp,
                )
            },
            confirmButton = {
                TextButton(onClick = {
                    confirmarBorrado = false
                    onDeleteAllData()
                }) {
                    Text("Borrar todo", color = Danger, fontWeight = FontWeight.SemiBold)
                }
            },
            dismissButton = {
                TextButton(onClick = { confirmarBorrado = false }) {
                    Text("Cancelar", color = TrenoMuted)
                }
            },
        )
    }
}

@Composable
private fun ToggleRow(
    title: String,
    subtitle: String,
    checked: Boolean,
    onChange: (Boolean) -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onChange(!checked) },
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(Modifier.weight(1f)) {
            Text(title, color = TrenoText, fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
            Spacer(Modifier.height(2.dp))
            Text(subtitle, color = TrenoMuted, fontSize = 11.sp, lineHeight = 15.sp)
        }
        Spacer(Modifier.width(10.dp))
        Switch(
            checked = checked,
            onCheckedChange = onChange,
            colors = SwitchDefaults.colors(
                checkedThumbColor = TrenoBg,
                checkedTrackColor = BrandGreen,
                uncheckedThumbColor = TrenoMuted,
                uncheckedTrackColor = TrenoSurface2,
                uncheckedBorderColor = TrenoBorder,
            ),
        )
    }
}

@Composable
private fun SettingAction(
    title: String,
    subtitle: String,
    onClick: () -> Unit,
    danger: Boolean = false,
) {
    val shape = RoundedCornerShape(14.dp)
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(shape)
            .background(TrenoSurface2)
            .border(1.dp, if (danger) Danger.copy(alpha = 0.35f) else TrenoBorder, shape)
            .clickable(onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 11.dp),
    ) {
        Text(
            title,
            color = if (danger) Danger else TrenoText,
            fontSize = 14.sp,
            fontWeight = FontWeight.SemiBold,
        )
        Spacer(Modifier.height(2.dp))
        Text(subtitle, color = TrenoMuted, fontSize = 11.sp, lineHeight = 15.sp)
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun BodyDataSection(
    profile: ProfileEntity?,
    unidad: WeightUnit,
    onSaveBody: (Double?, Int?, Int?, Sexo?, Double?, Double?, Double?, Double?, Double?, Double?, Double?) -> Unit,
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
    var cuello by remember(profile?.cuelloCm) {
        mutableStateOf(profile?.cuelloCm?.let { formatOneDecimal(it) }.orEmpty())
    }
    var cintura by remember(profile?.cinturaCm) {
        mutableStateOf(profile?.cinturaCm?.let { formatOneDecimal(it) }.orEmpty())
    }
    var cadera by remember(profile?.caderaCm) {
        mutableStateOf(profile?.caderaCm?.let { formatOneDecimal(it) }.orEmpty())
    }
    var pecho by remember(profile?.pechoCm) {
        mutableStateOf(profile?.pechoCm?.let { formatOneDecimal(it) }.orEmpty())
    }
    var brazo by remember(profile?.brazoCm) {
        mutableStateOf(profile?.brazoCm?.let { formatOneDecimal(it) }.orEmpty())
    }
    var guardado by remember { mutableStateOf(false) }
    var notaCalculo by remember { mutableStateOf<String?>(null) }
    val focus = LocalFocusManager.current

    fun editar(cambio: () -> Unit) {
        guardado = false
        cambio()
    }

    fun calcular() = estimateBodyComposition(
        pesoKg = parseWeightInput(peso, unidad),
        alturaCm = parseIntInput(altura),
        edad = parseIntInput(edad),
        sexo = sexo,
        cuelloCm = parseDecimalInput(cuello),
        cinturaCm = parseDecimalInput(cintura),
        caderaCm = parseDecimalInput(cadera),
    )

    val soloDecimales: (String) -> String = { valor ->
        valor.filter { it.isDigit() || it == ',' || it == '.' }
    }

    Section("Datos corporales") {
        Text(
            "Opcionales. Se usan en Progreso para calorías, IMC, recomendaciones y tu evolución corporal. Al guardar se registra tu medición de hoy en el historial.",
            color = TrenoMuted,
            fontSize = 12.sp,
            lineHeight = 17.sp,
        )
        Spacer(Modifier.height(10.dp))

        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedTextField(
                value = peso,
                onValueChange = { value -> editar { peso = soloDecimales(value) } },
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
                onValueChange = { value -> editar { grasa = soloDecimales(value) } },
                label = { Text("Grasa (%)") },
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                modifier = Modifier.weight(1f),
            )
        }
        Spacer(Modifier.height(8.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedTextField(
                value = musculo,
                onValueChange = { value -> editar { musculo = soloDecimales(value) } },
                label = { Text("Músculo (${unidad.label})") },
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                modifier = Modifier.weight(1f),
            )
            OutlinedTextField(
                value = cuello,
                onValueChange = { value -> editar { cuello = soloDecimales(value) } },
                label = { Text("Cuello (cm)") },
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                modifier = Modifier.weight(1f),
            )
        }
        Spacer(Modifier.height(8.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedTextField(
                value = cintura,
                onValueChange = { value -> editar { cintura = soloDecimales(value) } },
                label = { Text("Cintura (cm)") },
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                modifier = Modifier.weight(1f),
            )
            OutlinedTextField(
                value = cadera,
                onValueChange = { value -> editar { cadera = soloDecimales(value) } },
                label = { Text("Cadera (cm)") },
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                modifier = Modifier.weight(1f),
            )
        }
        Spacer(Modifier.height(8.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedTextField(
                value = pecho,
                onValueChange = { value -> editar { pecho = soloDecimales(value) } },
                label = { Text("Pecho (cm)") },
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                modifier = Modifier.weight(1f),
            )
            OutlinedTextField(
                value = brazo,
                onValueChange = { value -> editar { brazo = soloDecimales(value) } },
                label = { Text("Brazo (cm)") },
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                modifier = Modifier.weight(1f),
            )
        }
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
        Spacer(Modifier.height(10.dp))
        val calcShape = RoundedCornerShape(14.dp)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(calcShape)
                .background(TrenoSurface2)
                .border(1.dp, TrenoBorder, calcShape)
                .clickable {
                    val est = calcular()
                    if (est.grasaPct != null && est.masaMuscularKg != null) {
                        grasa = formatOneDecimal(est.grasaPct)
                        musculo = weightInputValue(est.masaMuscularKg, unidad)
                        notaCalculo = "Estimado con ${est.metodo}: ${formatOneDecimal(est.grasaPct)} % de grasa y " +
                            "${weightInputValue(est.masaMuscularKg, unidad)} ${unidad.label} de masa muscular. " +
                            "Puedes ajustar los valores a mano."
                        guardado = false
                    } else {
                        notaCalculo = "Para calcularlo añade peso, altura, edad y sexo, o cintura y cuello " +
                            "(y cadera si eres mujer)."
                    }
                }
                .padding(vertical = 12.dp),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text("Calcular grasa y músculo", color = BrandGreen, fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
        }
        if (notaCalculo != null) {
            Spacer(Modifier.height(6.dp))
            Text(notaCalculo!!, color = TrenoMuted, fontSize = 11.sp, lineHeight = 15.sp)
        }
        Spacer(Modifier.height(6.dp))
        Text(
            "Fórmulas orientativas: US Navy con cintura, cuello y cadera (o Deurenberg con IMC, edad y sexo). " +
                "La masa muscular se estima como masa libre de grasa × 0,52. No sustituyen una medición profesional.",
            color = TrenoMuted,
            fontSize = 10.sp,
            lineHeight = 14.sp,
        )
        Spacer(Modifier.height(12.dp))
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(14.dp))
                .background(BrandGreen)
                .clickable {
                    focus.clearFocus()
                    // Si grasa o músculo están vacíos, se completan con la estimación antes de guardar.
                    val est = calcular()
                    if (grasa.isBlank() && est.grasaPct != null) grasa = formatOneDecimal(est.grasaPct)
                    if (musculo.isBlank()) {
                        val g = parseDecimalInput(grasa) ?: est.grasaPct
                        estimateMuscleKg(parseWeightInput(peso, unidad), g)?.let { m ->
                            musculo = weightInputValue(m, unidad)
                        }
                    }
                    onSaveBody(
                        parseWeightInput(peso, unidad),
                        parseIntInput(altura),
                        parseIntInput(edad),
                        sexo,
                        parseDecimalInput(grasa),
                        parseWeightInput(musculo, unidad),
                        parseDecimalInput(cuello),
                        parseDecimalInput(cintura),
                        parseDecimalInput(cadera),
                        parseDecimalInput(pecho),
                        parseDecimalInput(brazo),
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
