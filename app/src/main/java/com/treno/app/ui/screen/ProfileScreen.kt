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
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.FitnessCenter
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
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
import com.treno.app.data.model.NivelActividad
import com.treno.app.data.model.ObjetivoNutricion
import com.treno.app.data.model.RestriccionNutricion
import com.treno.app.data.model.Sexo
import com.treno.app.data.model.WeightUnit
import com.treno.app.data.nutrition.PAISES_NUTRICION
import com.treno.app.data.nutrition.nutritionTargetFor
import com.treno.app.data.nutrition.nombrePais
import com.treno.app.data.nutrition.paisSugeridoPorRegion
import com.treno.app.data.nutrition.ritmoOpciones
import com.treno.app.data.nutrition.ritmoPorDefecto
import com.treno.app.data.profile.AvatarStorage
import com.treno.app.data.progress.estimateBodyComposition
import com.treno.app.data.progress.formatInteger
import com.treno.app.data.progress.estimateMuscleKg
import com.treno.app.data.progress.formatOneDecimal
import com.treno.app.data.progress.parseDecimalInput
import com.treno.app.data.progress.parseIntInput
import com.treno.app.data.reminder.formatReminderTime
import com.treno.app.data.reminder.shiftReminderHour
import com.treno.app.data.reminder.shiftReminderMinute
import com.treno.app.data.session.parseWeightInput
import com.treno.app.data.session.weightInputValue
import com.treno.app.ui.components.ProfileAvatar
import com.treno.app.ui.theme.Amber
import com.treno.app.ui.theme.BrandGreen
import com.treno.app.ui.theme.Danger
import com.treno.app.ui.theme.TrenoBg
import com.treno.app.ui.theme.TrenoBorder
import com.treno.app.ui.theme.TrenoMuted
import com.treno.app.ui.theme.TrenoSurface
import com.treno.app.ui.theme.TrenoSurface2
import com.treno.app.ui.theme.TrenoText
import java.time.LocalDate
import java.util.Locale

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
        cuelloCm: Double?,
        cinturaCm: Double?,
        caderaCm: Double?,
        pechoCm: Double?,
        brazoCm: Double?,
    ) -> Unit = { _, _, _, _, _, _, _, _, _ -> },
    onSaveManualComposition: (grasaPct: Double?, masaMuscularKg: Double?) -> Unit = { _, _ -> },
    onClearManualComposition: () -> Unit = {},
    onSaveName: (String) -> Unit = {},
    onChangeReminder: (activo: Boolean, hora: Int, minuto: Int) -> Unit = { _, _, _ -> },
    onChangeRestAlert: (Boolean) -> Unit = {},
    onChangeWeeklySummary: (Boolean) -> Unit = {},
    onChangeWeeklyNutritionSummary: (Boolean) -> Unit = {},
    backupMessage: String? = null,
    onExportJson: (Uri) -> Unit = {},
    onExportCsv: (Uri) -> Unit = {},
    onExportNutritionCsv: (Uri) -> Unit = {},
    onImportJson: (Uri) -> Unit = {},
    onRestoreLocal: () -> Unit = {},
    onDeleteAllData: () -> Unit = {},
    onClearBackupMessage: () -> Unit = {},
    onSavePhoto: (String?) -> Unit = {},
    onBack: () -> Unit = {},
    onSaveNutrition: (
        pais: String?,
        objetivoNutricion: ObjetivoNutricion?,
        ritmoNutricion: Int,
        comidasPorDia: Int,
        restriccionesNutricion: List<RestriccionNutricion>,
        alimentosEvitados: List<String>,
        actividadDiaria: NivelActividad?,
        macrosPorTipoDia: Boolean,
        objetivoEntrenoKcal: Int?,
        objetivoEntrenoProteG: Int?,
        objetivoEntrenoCarbG: Int?,
        objetivoEntrenoGrasG: Int?,
        objetivoDescansoKcal: Int?,
        objetivoDescansoProteG: Int?,
        objetivoDescansoCarbG: Int?,
        objetivoDescansoGrasG: Int?,
    ) -> Unit = { _, _, _, _, _, _, _, _, _, _, _, _, _, _, _, _ -> },
    modifier: Modifier = Modifier,
) {
    val unidad = profile?.weightUnit ?: WeightUnit.KG
    val objetivo = profile?.weeklyGoal ?: 4
    val recordatorioActivo = profile?.recordatorioActivo ?: false
    val recordatorioHora = profile?.recordatorioHora ?: 20
    val recordatorioMinuto = profile?.recordatorioMinuto ?: 0
    val avisoDescanso = profile?.avisoDescanso ?: true
    val resumenSemanalActivo = profile?.resumenSemanalActivo ?: false
    val resumenSemanalNutricionActivo = profile?.resumenSemanalNutricion ?: false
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
    val exportarCsvNutricion = rememberLauncherForActivityResult(
        ActivityResultContracts.CreateDocument("text/csv")
    ) { uri -> if (uri != null) onExportNutritionCsv(uri) }
    val importarJson = rememberLauncherForActivityResult(
        ActivityResultContracts.OpenDocument()
    ) { uri -> if (uri != null) onImportJson(uri) }
    val elegirFoto = rememberLauncherForActivityResult(
        ActivityResultContracts.GetContent()
    ) { uri ->
        if (uri != null) {
            val ruta = AvatarStorage.saveFromUri(context, uri)
            if (ruta != null) onSavePhoto(ruta)
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(TrenoBg)
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 20.dp)
    ) {
        Row(
            modifier = Modifier
                .clip(RoundedCornerShape(10.dp))
                .clickable(onClick = onBack)
                .padding(vertical = 4.dp, horizontal = 2.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(
                Icons.AutoMirrored.Rounded.ArrowBack,
                contentDescription = "Volver",
                tint = TrenoMuted,
                modifier = Modifier.size(18.dp),
            )
            Spacer(Modifier.width(4.dp))
            Text("Volver", color = TrenoMuted, fontSize = 13.sp, fontWeight = FontWeight.Medium)
        }
        Spacer(Modifier.height(6.dp))
        Text("PERFIL", color = TrenoMuted, fontSize = 10.sp, fontWeight = FontWeight.SemiBold, letterSpacing = 1.6.sp)
        Spacer(Modifier.height(6.dp))
        Text("Ajustes", color = TrenoText, fontSize = 28.sp, fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(18.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            ProfileAvatar(
                photoPath = profile?.fotoPerfil,
                nombre = profile?.nombre.orEmpty(),
                size = 84.dp,
                textSize = 30.sp,
            )
            Spacer(Modifier.width(18.dp))
            Column {
                Text(
                    "FOTO DE PERFIL",
                    color = TrenoMuted,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.SemiBold,
                    letterSpacing = 1.1.sp,
                )
                Spacer(Modifier.height(4.dp))
                TextButton(
                    onClick = { elegirFoto.launch("image/*") },
                    contentPadding = PaddingValues(0.dp),
                ) {
                    Text(
                        if (profile?.fotoPerfil.isNullOrBlank()) "Elegir foto" else "Cambiar foto",
                        color = BrandGreen,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 13.sp,
                    )
                }
                if (!profile?.fotoPerfil.isNullOrBlank()) {
                    TextButton(
                        onClick = {
                            AvatarStorage.delete(context)
                            onSavePhoto(null)
                        },
                        contentPadding = PaddingValues(0.dp),
                    ) {
                        Text("Quitar foto", color = TrenoMuted, fontSize = 12.sp)
                    }
                }
            }
        }
        Spacer(Modifier.height(20.dp))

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
            Spacer(Modifier.height(12.dp))
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(1.dp)
                    .background(TrenoBorder),
            )
            Spacer(Modifier.height(12.dp))
            ToggleRow(
                title = "Resumen semanal de nutrición",
                subtitle = "Notificación los domingos a las 20:00 con tus días registrados, media de calorías, adherencia y racha.",
                checked = resumenSemanalNutricionActivo,
                onChange = { activo ->
                    if (activo &&
                        Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
                        ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) !=
                        PackageManager.PERMISSION_GRANTED
                    ) {
                        permisoNotificaciones.launch(Manifest.permission.POST_NOTIFICATIONS)
                    }
                    onChangeWeeklyNutritionSummary(activo)
                },
            )
        }

        Spacer(Modifier.height(14.dp))

        BodyDataSection(
            profile = profile,
            unidad = unidad,
            onSaveBody = onSaveBody,
            onSaveManualComposition = onSaveManualComposition,
            onClearManualComposition = onClearManualComposition,
        )

        Spacer(Modifier.height(14.dp))

        NutritionProfileSection(
            profile = profile,
            onSave = onSaveNutrition,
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
                    title = "Exportar nutrición (CSV)",
                    subtitle = "Comidas y alimentos del diario con porciones, macros y fuente.",
                    onClick = { exportarCsvNutricion.launch("treno-nutricion-${LocalDate.now()}.csv") },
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
private fun NutritionProfileSection(
    profile: ProfileEntity?,
    onSave: (
        String?,
        ObjetivoNutricion?,
        Int,
        Int,
        List<RestriccionNutricion>,
        List<String>,
        NivelActividad?,
        Boolean,
        Int?,
        Int?,
        Int?,
        Int?,
        Int?,
        Int?,
        Int?,
        Int?,
    ) -> Unit,
) {
    var pais by remember(profile?.pais) { mutableStateOf(profile?.pais) }
    LaunchedEffect(profile?.pais) {
        if (pais == null) {
            pais = paisSugeridoPorRegion(Locale.getDefault().country)
        }
    }
    var objetivo by remember(profile?.objetivoNutricion) { mutableStateOf(profile?.objetivoNutricion) }
    var ritmo by remember(profile?.ritmoNutricion) { mutableStateOf(profile?.ritmoNutricion ?: 0) }
    var comidas by remember(profile?.comidasPorDia) { mutableStateOf(profile?.comidasPorDia ?: 3) }
    var actividad by remember(profile?.actividadDiaria) { mutableStateOf(profile?.actividadDiaria) }
    var restricciones by remember(profile?.restriccionesNutricion) {
        mutableStateOf(profile?.restriccionesNutricion?.toSet() ?: emptySet())
    }
    var evitados by remember(profile?.alimentosEvitados) {
        mutableStateOf(profile?.alimentosEvitados.orEmpty())
    }
    var nuevoEvitado by remember { mutableStateOf("") }
    var mostrarPaises by remember { mutableStateOf(false) }
    var guardado by remember { mutableStateOf(false) }
    var macrosPorTipoDia by remember(profile?.macrosPorTipoDia) {
        mutableStateOf(profile?.macrosPorTipoDia ?: false)
    }
    var entrenoKcal by remember(profile?.objetivoEntrenoKcal) { mutableStateOf(profile?.objetivoEntrenoKcal?.toString().orEmpty()) }
    var entrenoProte by remember(profile?.objetivoEntrenoProteG) { mutableStateOf(profile?.objetivoEntrenoProteG?.toString().orEmpty()) }
    var entrenoCarb by remember(profile?.objetivoEntrenoCarbG) { mutableStateOf(profile?.objetivoEntrenoCarbG?.toString().orEmpty()) }
    var entrenoGras by remember(profile?.objetivoEntrenoGrasG) { mutableStateOf(profile?.objetivoEntrenoGrasG?.toString().orEmpty()) }
    var descansoKcal by remember(profile?.objetivoDescansoKcal) { mutableStateOf(profile?.objetivoDescansoKcal?.toString().orEmpty()) }
    var descansoProte by remember(profile?.objetivoDescansoProteG) { mutableStateOf(profile?.objetivoDescansoProteG?.toString().orEmpty()) }
    var descansoCarb by remember(profile?.objetivoDescansoCarbG) { mutableStateOf(profile?.objetivoDescansoCarbG?.toString().orEmpty()) }
    var descansoGras by remember(profile?.objetivoDescansoGrasG) { mutableStateOf(profile?.objetivoDescansoGrasG?.toString().orEmpty()) }

    val opcionesRitmo = remember(objetivo) { objetivo?.let { ritmoOpciones(it) }.orEmpty() }
    val ritmoSeleccionado = if (opcionesRitmo.any { it.kcal == ritmo }) {
        ritmo
    } else {
        objetivo?.let { ritmoPorDefecto(it) } ?: 0
    }
    val actividadEfectiva = actividad ?: NivelActividad.LIGERO
    val target = remember(profile, objetivo, ritmoSeleccionado, actividad) {
        nutritionTargetFor(profile, objetivo, ritmoSeleccionado, actividad)
    }
    val etiquetaCampo = 10.sp

    Section("Nutrición") {
        Text(
            "País",
            color = TrenoText,
            fontSize = 13.sp,
            fontWeight = FontWeight.SemiBold,
        )
        Spacer(Modifier.height(2.dp))
        Text(
            "Se usa para priorizar alimentos y distinguir platos típicos de tu país.",
            color = TrenoMuted,
            fontSize = 11.sp,
            lineHeight = 15.sp,
        )
        Spacer(Modifier.height(6.dp))
        val rowShape = RoundedCornerShape(12.dp)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(rowShape)
                .background(TrenoSurface2)
                .border(1.dp, TrenoBorder, rowShape)
                .clickable { mostrarPaises = true }
                .padding(horizontal = 12.dp, vertical = 11.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = nombrePais(pais) ?: "Elegir país",
                color = if (pais != null) TrenoText else TrenoMuted,
                fontSize = 13.sp,
                fontWeight = FontWeight.SemiBold,
                modifier = Modifier.weight(1f),
            )
            Icon(Icons.Rounded.ChevronRight, contentDescription = "Elegir país", tint = TrenoMuted)
        }

        Spacer(Modifier.height(14.dp))
        Text(
            "OBJETIVO",
            color = TrenoMuted,
            fontSize = etiquetaCampo,
            fontWeight = FontWeight.SemiBold,
            letterSpacing = 1.sp,
        )
        Spacer(Modifier.height(6.dp))
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            ObjetivoNutricion.entries.forEach { opcion ->
                NutritionChip(
                    text = opcion.label,
                    selected = objetivo == opcion,
                    onClick = {
                        objetivo = opcion
                        ritmo = ritmoPorDefecto(opcion)
                        guardado = false
                    },
                )
            }
        }
        objetivo?.let { opcion ->
            Spacer(Modifier.height(4.dp))
            Text(opcion.descripcion, color = TrenoMuted, fontSize = 11.sp, lineHeight = 15.sp)
        }

        if (objetivo != null) {
            Spacer(Modifier.height(12.dp))
            Text(
                "RITMO",
                color = TrenoMuted,
                fontSize = etiquetaCampo,
                fontWeight = FontWeight.SemiBold,
                letterSpacing = 1.sp,
            )
            Spacer(Modifier.height(6.dp))
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                opcionesRitmo.forEach { opcion ->
                    val etiqueta = if (opcion.kcal == 0) {
                        "${opcion.etiqueta} (0 kcal)"
                    } else {
                        val signo = if (opcion.kcal > 0) "+" else ""
                        "${opcion.etiqueta} ($signo${opcion.kcal} kcal)"
                    }
                    NutritionChip(
                        text = etiqueta,
                        selected = ritmoSeleccionado == opcion.kcal,
                        onClick = {
                            ritmo = opcion.kcal
                            guardado = false
                        },
                    )
                }
            }
            opcionesRitmo.firstOrNull { it.kcal == ritmoSeleccionado }?.let { opcion ->
                Spacer(Modifier.height(4.dp))
                Text(opcion.descripcion, color = TrenoMuted, fontSize = 11.sp)
            }
        }

        Spacer(Modifier.height(12.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(Modifier.weight(1f)) {
                Text("Comidas al día", color = TrenoText, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                Text("Entre 2 y 6", color = TrenoMuted, fontSize = 11.sp)
            }
            Stepper(
                value = comidas,
                onChange = {
                    comidas = it.coerceIn(2, 6)
                    guardado = false
                },
            )
        }

        Spacer(Modifier.height(12.dp))
        Text(
            "ACTIVIDAD DIARIA",
            color = TrenoMuted,
            fontSize = etiquetaCampo,
            fontWeight = FontWeight.SemiBold,
            letterSpacing = 1.sp,
        )
        Spacer(Modifier.height(6.dp))
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            NivelActividad.entries.forEach { nivel ->
                NutritionChip(
                    text = nivel.label,
                    selected = actividadEfectiva == nivel,
                    onClick = {
                        actividad = nivel
                        guardado = false
                    },
                )
            }
        }
        Spacer(Modifier.height(4.dp))
        Text(actividadEfectiva.descripcion, color = TrenoMuted, fontSize = 11.sp, lineHeight = 15.sp)

        Spacer(Modifier.height(14.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(Modifier.weight(1f)) {
                Text("Objetivos por tipo de día", color = TrenoText, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                Text(
                    "Distintos macros para días de entrenamiento y de descanso.",
                    color = TrenoMuted,
                    fontSize = 11.sp,
                    lineHeight = 15.sp,
                )
            }
            Switch(
                checked = macrosPorTipoDia,
                onCheckedChange = { activar ->
                    if (activar) {
                        val base = target
                        if (base != null && entrenoKcal.isBlank() && descansoKcal.isBlank()) {
                            entrenoKcal = base.kcal.toString()
                            entrenoProte = base.proteinG.toString()
                            entrenoCarb = base.carbsG.toString()
                            entrenoGras = base.fatG.toString()
                            descansoKcal = base.kcal.toString()
                            descansoProte = base.proteinG.toString()
                            descansoCarb = base.carbsG.toString()
                            descansoGras = base.fatG.toString()
                        }
                    }
                    macrosPorTipoDia = activar
                    guardado = false
                },
                colors = SwitchDefaults.colors(
                    checkedThumbColor = Color(0xFF182108),
                    checkedTrackColor = BrandGreen,
                    uncheckedThumbColor = TrenoMuted,
                    uncheckedTrackColor = TrenoSurface2,
                    uncheckedBorderColor = TrenoBorder,
                ),
            )
        }
        if (macrosPorTipoDia) {
            Spacer(Modifier.height(10.dp))
            if (target == null) {
                Text(
                    "Completa primero tu objetivo general para prellenar los macros; puedes escribirlos a mano.",
                    color = TrenoMuted,
                    fontSize = 10.sp,
                    lineHeight = 14.sp,
                )
                Spacer(Modifier.height(6.dp))
            }
            MacroDiaFields(
                titulo = "DÍA DE ENTRENAMIENTO",
                kcal = entrenoKcal,
                prote = entrenoProte,
                carb = entrenoCarb,
                gras = entrenoGras,
                onKcal = { entrenoKcal = it; guardado = false },
                onProte = { entrenoProte = it; guardado = false },
                onCarb = { entrenoCarb = it; guardado = false },
                onGras = { entrenoGras = it; guardado = false },
            )
            Spacer(Modifier.height(10.dp))
            MacroDiaFields(
                titulo = "DÍA DE DESCANSO",
                kcal = descansoKcal,
                prote = descansoProte,
                carb = descansoCarb,
                gras = descansoGras,
                onKcal = { descansoKcal = it; guardado = false },
                onProte = { descansoProte = it; guardado = false },
                onCarb = { descansoCarb = it; guardado = false },
                onGras = { descansoGras = it; guardado = false },
            )
            Spacer(Modifier.height(4.dp))
            Text(
                "Se usan en el diario cuando el día está planificado como entrenamiento o descanso. " +
                    "La fibra se calcula a partir de las kcal. Si falta algún dato se usa el objetivo general.",
                color = TrenoMuted,
                fontSize = 10.sp,
                lineHeight = 14.sp,
            )
        }

        Spacer(Modifier.height(12.dp))
        Text(
            "RESTRICCIONES Y ALERGIAS",
            color = TrenoMuted,
            fontSize = etiquetaCampo,
            fontWeight = FontWeight.SemiBold,
            letterSpacing = 1.sp,
        )
        Spacer(Modifier.height(6.dp))
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            RestriccionNutricion.entries.forEach { restriccion ->
                NutritionChip(
                    text = restriccion.label,
                    selected = restriccion in restricciones,
                    accent = Amber,
                    onClick = {
                        restricciones = if (restriccion in restricciones) {
                            restricciones - restriccion
                        } else {
                            restricciones + restriccion
                        }
                        guardado = false
                    },
                )
            }
        }

        Spacer(Modifier.height(12.dp))
        Text(
            "ALIMENTOS QUE NO TE GUSTAN",
            color = TrenoMuted,
            fontSize = etiquetaCampo,
            fontWeight = FontWeight.SemiBold,
            letterSpacing = 1.sp,
        )
        Spacer(Modifier.height(6.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            OutlinedTextField(
                value = nuevoEvitado,
                onValueChange = {
                    nuevoEvitado = it.take(40)
                    guardado = false
                },
                placeholder = { Text("Ej. cebolla, hígado", fontSize = 12.sp) },
                singleLine = true,
                modifier = Modifier.weight(1f),
            )
            Spacer(Modifier.width(6.dp))
            TextButton(
                onClick = {
                    val texto = nuevoEvitado.trim()
                    if (texto.isNotEmpty() && evitados.none { it.equals(texto, ignoreCase = true) }) {
                        evitados = evitados + texto
                        nuevoEvitado = ""
                        guardado = false
                    }
                },
                enabled = nuevoEvitado.isNotBlank(),
            ) {
                Text(
                    "Añadir",
                    color = if (nuevoEvitado.isNotBlank()) BrandGreen else TrenoMuted,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 12.sp,
                )
            }
        }
        if (evitados.isNotEmpty()) {
            Spacer(Modifier.height(6.dp))
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                evitados.forEach { alimento ->
                    val chipShape = RoundedCornerShape(999.dp)
                    Row(
                        modifier = Modifier
                            .clip(chipShape)
                            .background(TrenoSurface2)
                            .border(1.dp, TrenoBorder, chipShape)
                            .padding(start = 10.dp, end = 6.dp, top = 6.dp, bottom = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(alimento, color = TrenoText, fontSize = 11.sp)
                        Spacer(Modifier.width(4.dp))
                        Icon(
                            Icons.Rounded.Close,
                            contentDescription = "Quitar $alimento",
                            tint = TrenoMuted,
                            modifier = Modifier
                                .size(14.dp)
                                .clickable {
                                    evitados = evitados - alimento
                                    guardado = false
                                },
                        )
                    }
                }
            }
        }

        Spacer(Modifier.height(14.dp))
        if (target != null) {
            val boxShape = RoundedCornerShape(12.dp)
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(boxShape)
                    .background(BrandGreen.copy(alpha = 0.10f))
                    .border(1.dp, BrandGreen.copy(alpha = 0.35f), boxShape)
                    .padding(12.dp),
            ) {
                Text(
                    "OBJETIVO DIARIO ESTIMADO",
                    color = TrenoMuted,
                    fontSize = 9.sp,
                    fontWeight = FontWeight.SemiBold,
                    letterSpacing = 1.sp,
                )
                Spacer(Modifier.height(2.dp))
                Row(verticalAlignment = Alignment.Bottom) {
                    Text(
                        formatInteger(target.kcal),
                        color = TrenoText,
                        fontSize = 24.sp,
                        fontWeight = FontWeight.Bold,
                    )
                    Spacer(Modifier.width(4.dp))
                    Text(
                        "kcal / día",
                        color = TrenoMuted,
                        fontSize = 11.sp,
                        modifier = Modifier.padding(bottom = 3.dp),
                    )
                }
                Spacer(Modifier.height(6.dp))
                Text(
                    "Proteína ${target.proteinG} g · Carbohidratos ${target.carbsG} g · " +
                        "Grasa ${target.fatG} g · Fibra ${target.fiberG} g",
                    color = TrenoText,
                    fontSize = 11.sp,
                    lineHeight = 15.sp,
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    "Gasto diario estimado: ${formatInteger(target.tdee)} kcal " +
                        "(metabolismo basal ${formatInteger(target.bmr)} kcal)",
                    color = TrenoMuted,
                    fontSize = 10.sp,
                )
                if (target.ajustado && target.nota != null) {
                    Spacer(Modifier.height(4.dp))
                    Text(target.nota, color = Amber, fontSize = 10.sp, lineHeight = 14.sp)
                }
            }
        } else {
            val faltanDatosCorporales = profile?.pesoKg == null || profile?.alturaCm == null ||
                profile?.edad == null || profile?.sexo == null
            Text(
                if (faltanDatosCorporales) {
                    "Completa peso, altura, edad y sexo en Datos corporales para calcular tu objetivo diario."
                } else {
                    "Elige un objetivo para calcular tu objetivo diario."
                },
                color = TrenoMuted,
                fontSize = 11.sp,
                lineHeight = 15.sp,
            )
        }

        Spacer(Modifier.height(12.dp))
        val saveShape = RoundedCornerShape(14.dp)
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(saveShape)
                .background(BrandGreen)
                .clickable {
                    onSave(
                        pais,
                        objetivo,
                        if (objetivo == null) 0 else ritmoSeleccionado,
                        comidas,
                        restricciones.toList(),
                        evitados,
                        actividad,
                        macrosPorTipoDia,
                        entrenoKcal.trim().toIntOrNull(),
                        entrenoProte.trim().toIntOrNull(),
                        entrenoCarb.trim().toIntOrNull(),
                        entrenoGras.trim().toIntOrNull(),
                        descansoKcal.trim().toIntOrNull(),
                        descansoProte.trim().toIntOrNull(),
                        descansoCarb.trim().toIntOrNull(),
                        descansoGras.trim().toIntOrNull(),
                    )
                    guardado = true
                }
                .padding(vertical = 12.dp),
            contentAlignment = Alignment.Center,
        ) {
            Text(
                "Guardar nutrición",
                color = Color(0xFF182108),
                fontWeight = FontWeight.SemiBold,
                fontSize = 14.sp,
            )
        }
        if (guardado) {
            Spacer(Modifier.height(8.dp))
            Text(
                "Datos de nutrición guardados.",
                color = BrandGreen,
                fontSize = 11.sp,
                fontWeight = FontWeight.SemiBold,
            )
        }
    }

    if (mostrarPaises) {
        AlertDialog(
            onDismissRequest = { mostrarPaises = false },
            containerColor = TrenoSurface,
            title = { Text("País", color = TrenoText, fontWeight = FontWeight.Bold) },
            text = {
                Column(
                    modifier = Modifier
                        .heightIn(max = 430.dp)
                        .verticalScroll(rememberScrollState()),
                ) {
                    Text(
                        "Se usa para priorizar alimentos y distinguir platos típicos de tu país.",
                        color = TrenoMuted,
                        fontSize = 11.sp,
                        lineHeight = 15.sp,
                    )
                    Spacer(Modifier.height(10.dp))
                    PAISES_NUTRICION.forEach { opcion ->
                        val seleccionado = pais == opcion.codigo
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(10.dp))
                                .background(
                                    if (seleccionado) BrandGreen.copy(alpha = 0.16f) else Color.Transparent
                                )
                                .clickable {
                                    pais = opcion.codigo
                                    guardado = false
                                    mostrarPaises = false
                                }
                                .padding(horizontal = 10.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(
                                opcion.nombre,
                                color = if (seleccionado) BrandGreen else TrenoText,
                                fontSize = 13.sp,
                                fontWeight = if (seleccionado) FontWeight.SemiBold else FontWeight.Normal,
                                modifier = Modifier.weight(1f),
                            )
                            if (seleccionado) {
                                Icon(
                                    Icons.Rounded.Check,
                                    contentDescription = "Seleccionado",
                                    tint = BrandGreen,
                                    modifier = Modifier.size(16.dp),
                                )
                            }
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { mostrarPaises = false }) {
                    Text("Cerrar", color = BrandGreen, fontWeight = FontWeight.SemiBold)
                }
            },
        )
    }
}

@Composable
private fun MacroDiaFields(
    titulo: String,
    kcal: String,
    prote: String,
    carb: String,
    gras: String,
    onKcal: (String) -> Unit,
    onProte: (String) -> Unit,
    onCarb: (String) -> Unit,
    onGras: (String) -> Unit,
) {
    val labelStyle = 10.sp
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Text(
            titulo,
            color = TrenoMuted,
            fontSize = 10.sp,
            fontWeight = FontWeight.SemiBold,
            letterSpacing = 1.sp,
        )
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedTextField(
                value = kcal,
                onValueChange = { onKcal(it.filter(Char::isDigit).take(5)) },
                label = { Text("Kcal", fontSize = labelStyle) },
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                modifier = Modifier.weight(1f),
            )
            OutlinedTextField(
                value = prote,
                onValueChange = { onProte(it.filter(Char::isDigit).take(4)) },
                label = { Text("Proteína g", fontSize = labelStyle) },
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                modifier = Modifier.weight(1f),
            )
        }
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedTextField(
                value = carb,
                onValueChange = { onCarb(it.filter(Char::isDigit).take(4)) },
                label = { Text("Carbos g", fontSize = labelStyle) },
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                modifier = Modifier.weight(1f),
            )
            OutlinedTextField(
                value = gras,
                onValueChange = { onGras(it.filter(Char::isDigit).take(4)) },
                label = { Text("Grasa g", fontSize = labelStyle) },
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                modifier = Modifier.weight(1f),
            )
        }
    }
}

@Composable
private fun NutritionChip(
    text: String,
    selected: Boolean,
    onClick: () -> Unit,
    accent: Color = BrandGreen,
) {
    val shape = RoundedCornerShape(999.dp)
    Box(
        modifier = Modifier
            .clip(shape)
            .background(if (selected) accent.copy(alpha = 0.20f) else TrenoSurface2)
            .border(1.dp, if (selected) accent else TrenoBorder, shape)
            .clickable(onClick = onClick)
            .padding(horizontal = 11.dp, vertical = 7.dp),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text,
            color = if (selected) accent else TrenoMuted,
            fontSize = 11.sp,
            fontWeight = FontWeight.SemiBold,
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun BodyDataSection(
    profile: ProfileEntity?,
    unidad: WeightUnit,
    onSaveBody: (Double?, Int?, Int?, Sexo?, Double?, Double?, Double?, Double?, Double?) -> Unit,
    onSaveManualComposition: (Double?, Double?) -> Unit,
    onClearManualComposition: () -> Unit,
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
    var editandoManual by remember { mutableStateOf(false) }
    val focus = LocalFocusManager.current
    val manual = profile?.composicionManual == true

    fun editar(cambio: () -> Unit) {
        guardado = false
        cambio()
    }

    val soloDecimales: (String) -> String = { valor ->
        valor.filter { it.isDigit() || it == ',' || it == '.' }
    }

    // La estimación se recalcula en vivo con lo que hay escrito en el formulario.
    val estimacion = estimateBodyComposition(
        pesoKg = parseWeightInput(peso, unidad),
        alturaCm = parseIntInput(altura),
        edad = parseIntInput(edad),
        sexo = sexo,
        cuelloCm = parseDecimalInput(cuello),
        cinturaCm = parseDecimalInput(cintura),
        caderaCm = parseDecimalInput(cadera),
    )
    val grasaMostrada = if (manual) profile?.grasaCorporalPct else estimacion.grasaPct
    val musculoMostrado = if (manual) profile?.masaMuscularKg else estimacion.masaMuscularKg

    Section("Datos corporales") {
        Text(
            "Opcionales. Rellena peso, altura, edad, sexo y tus medidas: la grasa y la masa muscular se calculan solas. Al guardar se registra tu medición de hoy en el historial.",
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

        // Tarjeta viva: grasa y músculo calculados con las medidas (o fijados a mano).
        Spacer(Modifier.height(12.dp))
        val cardShape = RoundedCornerShape(16.dp)
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(cardShape)
                .background(BrandGreen.copy(alpha = 0.07f))
                .border(1.dp, BrandGreen.copy(alpha = if (manual) 0.5f else 0.22f), cardShape)
                .padding(12.dp),
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    "GRASA Y MÚSCULO",
                    color = TrenoMuted,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.SemiBold,
                    letterSpacing = 1.2.sp,
                    modifier = Modifier.weight(1f),
                )
                if (manual) {
                    val pill = RoundedCornerShape(999.dp)
                    Box(
                        modifier = Modifier
                            .clip(pill)
                            .background(Amber.copy(alpha = 0.16f))
                            .padding(horizontal = 7.dp, vertical = 3.dp),
                    ) {
                        Text(
                            "Ajustado a mano",
                            color = Amber,
                            fontSize = 9.sp,
                            fontWeight = FontWeight.SemiBold,
                        )
                    }
                }
            }
            Spacer(Modifier.height(10.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                CompositionStat(
                    label = "GRASA CORPORAL",
                    value = grasaMostrada?.let { "${formatOneDecimal(it)} %" } ?: "—",
                    modifier = Modifier.weight(1f),
                )
                CompositionStat(
                    label = "MASA MUSCULAR",
                    value = musculoMostrado?.let { "${weightInputValue(it, unidad)} ${unidad.label}" } ?: "—",
                    modifier = Modifier.weight(1f),
                )
            }
            Spacer(Modifier.height(8.dp))
            Text(
                text = when {
                    manual -> "Valores fijados a mano. Se conservarán al guardar tus medidas; pulsa «Volver a estimar» para calcularlos otra vez."
                    grasaMostrada != null && musculoMostrado != null ->
                        "Estimado con ${estimacion.metodo}. Se actualiza al cambiar peso, altura, edad, sexo o medidas."
                    else -> "Añade peso, altura, edad y sexo (Deurenberg) o cintura, cuello y altura (US Navy; cadera también en mujeres) para calcularlos."
                },
                color = TrenoMuted,
                fontSize = 10.sp,
                lineHeight = 14.sp,
            )
            Spacer(Modifier.height(10.dp))
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                val editShape = RoundedCornerShape(12.dp)
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .clip(editShape)
                        .background(TrenoSurface2)
                        .border(1.dp, TrenoBorder, editShape)
                        .clickable { editandoManual = true }
                        .padding(vertical = 10.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        "Editar grasa y músculo a mano",
                        color = TrenoText,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold,
                        textAlign = TextAlign.Center,
                    )
                }
                if (manual) {
                    TextButton(
                        onClick = onClearManualComposition,
                        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp),
                    ) {
                        Text("Volver a estimar", color = BrandGreen, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                    }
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

    if (editandoManual) {
        ManualCompositionDialog(
            grasaActual = grasaMostrada,
            musculoActualKg = musculoMostrado,
            unidad = unidad,
            onSave = { grasaPct, musculoKg ->
                onSaveManualComposition(grasaPct, musculoKg)
                editandoManual = false
                guardado = false
            },
            onDismiss = { editandoManual = false },
        )
    }
}

@Composable
private fun CompositionStat(label: String, value: String, modifier: Modifier = Modifier) {
    val shape = RoundedCornerShape(12.dp)
    Column(
        modifier = modifier
            .clip(shape)
            .background(TrenoSurface2)
            .border(1.dp, TrenoBorder, shape)
            .padding(horizontal = 10.dp, vertical = 9.dp),
    ) {
        Text(
            label,
            color = TrenoMuted,
            fontSize = 8.sp,
            fontWeight = FontWeight.SemiBold,
            letterSpacing = 0.8.sp,
            maxLines = 1,
        )
        Spacer(Modifier.height(3.dp))
        Text(
            value,
            color = TrenoText,
            fontSize = 18.sp,
            fontWeight = FontWeight.Bold,
            maxLines = 1,
        )
    }
}

/** Popup para fijar grasa y masa muscular a mano en lugar de la estimación. */
@Composable
private fun ManualCompositionDialog(
    grasaActual: Double?,
    musculoActualKg: Double?,
    unidad: WeightUnit,
    onSave: (Double?, Double?) -> Unit,
    onDismiss: () -> Unit,
) {
    var grasaTxt by remember {
        mutableStateOf(grasaActual?.let { formatOneDecimal(it) }.orEmpty())
    }
    var musculoTxt by remember {
        mutableStateOf(musculoActualKg?.let { weightInputValue(it, unidad) }.orEmpty())
    }
    val grasa = parseDecimalInput(grasaTxt)
    val musculoKg = parseWeightInput(musculoTxt, unidad)
    val grasaInvalida = grasaTxt.isNotBlank() && (grasa == null || grasa !in 2.0..70.0)
    val musculoInvalido = musculoTxt.isNotBlank() && (musculoKg == null || musculoKg !in 5.0..200.0)
    val valido = !grasaInvalida && !musculoInvalido && (grasa != null || musculoKg != null)
    val soloDecimales: (String) -> String = { valor ->
        valor.filter { it.isDigit() || it == ',' || it == '.' }
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = TrenoSurface,
        title = { Text("Grasa y músculo a mano", color = TrenoText, fontWeight = FontWeight.Bold) },
        text = {
            Column {
                Text(
                    "Sustituye los valores estimados. Puedes rellenar uno o ambos; se conservarán al guardar tus medidas hasta que pulses «Volver a estimar».",
                    color = TrenoMuted,
                    fontSize = 12.sp,
                    lineHeight = 17.sp,
                )
                Spacer(Modifier.height(10.dp))
                OutlinedTextField(
                    value = grasaTxt,
                    onValueChange = { grasaTxt = soloDecimales(it) },
                    label = { Text("Grasa (%)") },
                    singleLine = true,
                    isError = grasaInvalida,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    modifier = Modifier.fillMaxWidth(),
                )
                Spacer(Modifier.height(8.dp))
                OutlinedTextField(
                    value = musculoTxt,
                    onValueChange = { musculoTxt = soloDecimales(it) },
                    label = { Text("Masa muscular (${unidad.label})") },
                    singleLine = true,
                    isError = musculoInvalido,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    modifier = Modifier.fillMaxWidth(),
                )
                if (grasaInvalida || musculoInvalido) {
                    Spacer(Modifier.height(6.dp))
                    Text(
                        "Revisa los valores: grasa entre 2 y 70 %, músculo entre 5 y 200 kg.",
                        color = Danger,
                        fontSize = 11.sp,
                    )
                }
            }
        },
        confirmButton = {
            TextButton(onClick = { onSave(grasa, musculoKg) }, enabled = valido) {
                Text(
                    "Guardar",
                    color = if (valido) BrandGreen else TrenoMuted,
                    fontWeight = FontWeight.SemiBold,
                )
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancelar", color = TrenoMuted)
            }
        },
    )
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
