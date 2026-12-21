package com.treno.app.ui.screen

import androidx.compose.foundation.Canvas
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Lightbulb
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.treno.app.data.nutrition.DiaNutricion
import com.treno.app.data.nutrition.NutritionTarget
import com.treno.app.data.nutrition.PeriodoPromedio
import com.treno.app.data.nutrition.PromedioNutricion
import com.treno.app.data.nutrition.ProyeccionPeso
import com.treno.app.data.nutrition.RachaNutricion
import com.treno.app.data.nutrition.Recomendacion
import com.treno.app.ui.theme.Amber
import com.treno.app.ui.theme.BrandGreen
import com.treno.app.ui.theme.TrenoBorder
import com.treno.app.ui.theme.TrenoMuted
import com.treno.app.ui.theme.TrenoSurface
import com.treno.app.ui.theme.TrenoSurface2
import com.treno.app.ui.theme.TrenoText
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Locale
import kotlin.math.abs
import kotlin.math.max

private val esLocaleInsights = Locale.forLanguageTag("es-ES")

// ---------------------------------------------------------------------------
// Racha
// ---------------------------------------------------------------------------

private fun inicialDiaSemana(epochDay: Long): String =
    when (LocalDate.ofEpochDay(epochDay).dayOfWeek.value) {
        1 -> "L"
        2 -> "M"
        3 -> "X"
        4 -> "J"
        5 -> "V"
        6 -> "S"
        else -> "D"
    }

@Composable
internal fun StreakCard(
    racha: RachaNutricion,
    hoy: Long,
    modifier: Modifier = Modifier,
) {
    val shape = RoundedCornerShape(18.dp)
    Surface(
        color = TrenoSurface,
        shape = shape,
        modifier = modifier
            .fillMaxWidth()
            .border(1.dp, TrenoBorder, shape),
    ) {
        Column(Modifier.padding(14.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(BrandGreen.copy(alpha = 0.16f)),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        Icons.Rounded.LocalFireDepartment,
                        contentDescription = null,
                        tint = BrandGreen,
                        modifier = Modifier.size(22.dp),
                    )
                }
                Spacer(Modifier.width(10.dp))
                Column(Modifier.weight(1f)) {
                    Text(
                        "RACHA",
                        color = TrenoMuted,
                        fontSize = 9.sp,
                        fontWeight = FontWeight.SemiBold,
                        letterSpacing = 1.1.sp,
                    )
                    Text(
                        if (racha.actual == 1) "1 día seguido" else "${racha.actual} días seguidos",
                        color = TrenoText,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                    )
                }
                if (racha.maxima > 0) {
                    Column(horizontalAlignment = Alignment.End) {
                        Text(
                            "MEJOR",
                            color = TrenoMuted,
                            fontSize = 8.sp,
                            fontWeight = FontWeight.SemiBold,
                            letterSpacing = 1.sp,
                        )
                        Text(
                            "${racha.maxima} día${if (racha.maxima == 1) "" else "s"}",
                            color = TrenoMuted,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.SemiBold,
                        )
                    }
                }
            }
            Spacer(Modifier.height(10.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(5.dp),
            ) {
                for (i in 0..6) {
                    val fecha = hoy - 6 + i
                    val registrado = fecha in racha.diasConRegistro
                    val esHoy = fecha == hoy
                    Column(
                        modifier = Modifier.weight(1f),
                        horizontalAlignment = Alignment.CenterHorizontally,
                    ) {
                        Box(
                            modifier = Modifier
                                .size(27.dp)
                                .clip(CircleShape)
                                .background(
                                    if (registrado) BrandGreen.copy(alpha = if (esHoy) 0.95f else 0.55f)
                                    else TrenoSurface2
                                )
                                .border(1.dp, if (esHoy) BrandGreen else TrenoBorder, CircleShape),
                            contentAlignment = Alignment.Center,
                        ) {
                            Text(
                                inicialDiaSemana(fecha),
                                color = if (registrado) Color(0xFF182108) else TrenoMuted,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                            )
                        }
                        Spacer(Modifier.height(3.dp))
                        Text(
                            if (esHoy) "Hoy" else "",
                            color = if (esHoy) BrandGreen else TrenoMuted,
                            fontSize = 8.sp,
                            fontWeight = FontWeight.SemiBold,
                            maxLines = 1,
                        )
                    }
                }
            }
            Spacer(Modifier.height(7.dp))
            Text(
                racha.mensaje,
                color = if (racha.hoyRegistrado) TrenoMuted else Amber,
                fontSize = 11.sp,
                lineHeight = 15.sp,
            )
        }
    }
}

// ---------------------------------------------------------------------------
// Promedio + gráfica + proyección
// ---------------------------------------------------------------------------

private fun kcalFmt(valor: Double): String =
    String.format(esLocaleInsights, "%,.0f", valor).ifBlank { "0" }

private fun gramosFmt(valor: Double): String =
    String.format(esLocaleInsights, "%.1f", valor).removeSuffix(",0")

private fun kcalConSigno(valor: Double): String =
    (if (valor > 0) "+" else if (valor < 0) "−" else "") + kcalFmt(abs(valor))

@Composable
internal fun PromedioSection(
    target: NutritionTarget?,
    promedios: List<PromedioNutricion>,
    dias: List<DiaNutricion>,
    hoy: Long,
    proyeccion: ProyeccionPeso?,
    onOpenProfile: () -> Unit,
    modifier: Modifier = Modifier,
) {
    var seleccionado by remember { mutableStateOf(PeriodoPromedio.DIAS_7) }
    val promedio = promedios.firstOrNull { it.periodo == seleccionado }
        ?: promedios.firstOrNull()
        ?: return
    val shape = RoundedCornerShape(18.dp)
    Surface(
        color = TrenoSurface,
        shape = shape,
        modifier = modifier
            .fillMaxWidth()
            .border(1.dp, TrenoBorder, shape),
    ) {
        Column(Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    "TU PROMEDIO",
                    color = TrenoMuted,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.SemiBold,
                    letterSpacing = 1.2.sp,
                    modifier = Modifier.weight(1f),
                )
                if (target != null) {
                    Text(
                        "Cambiar objetivo",
                        color = BrandGreen,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .clickable(onClick = onOpenProfile)
                            .padding(horizontal = 6.dp, vertical = 3.dp),
                    )
                }
            }
            Spacer(Modifier.height(6.dp))
            if (target != null) {
                Text(
                    "Objetivo diario: ${kcalFmt(target.kcal.toDouble())} kcal · P ${target.proteinG} g · " +
                        "C ${target.carbsG} g · G ${target.fatG} g · Fibra ${target.fiberG} g",
                    color = TrenoText,
                    fontSize = 11.sp,
                    lineHeight = 15.sp,
                    fontWeight = FontWeight.Medium,
                )
            } else {
                Text(
                    "Completa peso, altura, edad y sexo en Perfil para calcular tu objetivo y comparar tus medias.",
                    color = TrenoMuted,
                    fontSize = 11.sp,
                    lineHeight = 15.sp,
                )
            }
            Spacer(Modifier.height(10.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                PeriodoPromedio.entries.forEach { periodo ->
                    SelectorChip(
                        text = periodo.label,
                        selected = promedio.periodo == periodo,
                        onClick = { seleccionado = periodo },
                        modifier = Modifier.weight(1f),
                    )
                }
            }
            Spacer(Modifier.height(12.dp))

            if (promedio.diasConRegistro == 0) {
                Text(
                    "Aún no hay comidas registradas en los últimos ${promedio.periodo.dias} días. " +
                        "Cuando anotes alguna, verás aquí tu media frente al objetivo y tu gráfica.",
                    color = TrenoMuted,
                    fontSize = 12.sp,
                    lineHeight = 17.sp,
                )
            } else {
                val objetivo = target?.kcal
                Row(verticalAlignment = Alignment.Bottom) {
                    Column(Modifier.weight(1f)) {
                        Text(
                            "${kcalFmt(promedio.mediaKcal)} kcal",
                            color = TrenoText,
                            fontSize = 26.sp,
                            fontWeight = FontWeight.Bold,
                        )
                        Text(
                            "media diaria · ${promedio.diasConRegistro} día${if (promedio.diasConRegistro == 1) "" else "s"} " +
                                "con registro de ${promedio.periodo.dias}",
                            color = TrenoMuted,
                            fontSize = 10.sp,
                            lineHeight = 14.sp,
                        )
                    }
                    if (objetivo != null) {
                        val diff = promedio.diferencia(objetivo)
                        val dentro = abs(diff) <= objetivo * 0.10
                        Column(horizontalAlignment = Alignment.End) {
                            Text(
                                "${kcalConSigno(diff)} kcal/día",
                                color = if (dentro) BrandGreen else Amber,
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold,
                            )
                            Text(
                                "frente al objetivo",
                                color = TrenoMuted,
                                fontSize = 9.sp,
                            )
                        }
                    }
                }
                Spacer(Modifier.height(10.dp))

                // Gráfica de barras: últimos N días con línea de objetivo
                val inicio = hoy - promedio.periodo.dias + 1
                val serie = remember(dias, hoy, promedio.periodo) {
                    (inicio..hoy).map { f -> dias.firstOrNull { it.fecha == f } }
                }
                val maxKcal = serie.maxOfOrNull { it?.kcal ?: 0.0 } ?: 0.0
                val escala = maxOf((objetivo ?: 0).toDouble(), maxKcal, 1.0) * 1.15
                val verde = BrandGreen
                val pista = TrenoSurface2
                val amber = Amber
                Column {
                    Canvas(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(120.dp),
                    ) {
                        val n = serie.size
                        if (n == 0) return@Canvas
                        val gap = if (n > 20) 1.5.dp.toPx() else if (n > 10) 2.dp.toPx() else 4.dp.toPx()
                        val barW = ((size.width - gap * (n - 1)) / n).coerceAtLeast(1f)
                        val radio = CornerRadius(minOf(barW / 2f, 6.dp.toPx()), minOf(barW / 2f, 6.dp.toPx()))
                        for (i in 0 until n) {
                            val kcal = serie[i]?.kcal ?: 0.0
                            val x = i * (barW + gap)
                            if (kcal <= 0.0) {
                                val h = 2.dp.toPx()
                                drawRoundRect(
                                    color = pista,
                                    topLeft = Offset(x, size.height - h),
                                    size = Size(barW, h),
                                )
                            } else {
                                val dentro = objetivo != null && abs(kcal - objetivo) <= objetivo * 0.10
                                val h = ((kcal / escala) * size.height.toDouble()).toFloat().coerceAtLeast(3.dp.toPx())
                                drawRoundRect(
                                    color = if (dentro) verde else verde.copy(alpha = 0.45f),
                                    topLeft = Offset(x, size.height - h),
                                    size = Size(barW, h),
                                    cornerRadius = radio,
                                )
                            }
                        }
                        if (objetivo != null && objetivo > 0) {
                            val y = size.height - ((objetivo.toDouble() / escala) * size.height.toDouble()).toFloat()
                            drawLine(
                                color = amber,
                                start = Offset(0f, y),
                                end = Offset(size.width, y),
                                strokeWidth = 1.6.dp.toPx(),
                                pathEffect = PathEffect.dashPathEffect(floatArrayOf(14f, 10f), 0f),
                            )
                        }
                    }
                    Spacer(Modifier.height(4.dp))
                    val fmt = DateTimeFormatter.ofPattern("d MMM", esLocaleInsights)
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            LocalDate.ofEpochDay(inicio).format(fmt),
                            color = TrenoMuted,
                            fontSize = 9.sp,
                        )
                        Spacer(Modifier.weight(1f))
                        if (objetivo != null) {
                            Box(
                                modifier = Modifier
                                    .width(14.dp)
                                    .height(2.dp)
                                    .background(Amber),
                            )
                            Spacer(Modifier.width(4.dp))
                            Text("Objetivo ${kcalFmt(objetivo.toDouble())}", color = TrenoMuted, fontSize = 9.sp)
                            Spacer(Modifier.width(8.dp))
                        }
                        Box(
                            modifier = Modifier
                                .size(8.dp)
                                .clip(RoundedCornerShape(2.dp))
                                .background(BrandGreen),
                        )
                        Spacer(Modifier.width(4.dp))
                        Text("En objetivo", color = TrenoMuted, fontSize = 9.sp)
                        Spacer(Modifier.weight(1f))
                        Text(LocalDate.ofEpochDay(hoy).format(fmt), color = TrenoMuted, fontSize = 9.sp)
                    }
                }
                Spacer(Modifier.height(8.dp))
                if (objetivo != null) {
                    Text(
                        "Días dentro del ±10 % del objetivo: ${promedio.diasEnObjetivo} de ${promedio.diasConRegistro}" +
                            (promedio.adherenciaPct?.let { " (${it} %)" } ?: ""),
                        color = TrenoMuted,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Medium,
                    )
                    Spacer(Modifier.height(2.dp))
                }
                Text(
                    "Media de macros: P ${gramosFmt(promedio.mediaProteG)} g · C ${gramosFmt(promedio.mediaCarbG)} g · " +
                        "G ${gramosFmt(promedio.mediaGrasG)} g · Fibra ${gramosFmt(promedio.mediaFibraG)} g",
                    color = TrenoMuted,
                    fontSize = 10.sp,
                    lineHeight = 14.sp,
                )
                Spacer(Modifier.height(10.dp))
                val projShape = RoundedCornerShape(14.dp)
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(projShape)
                        .background(TrenoSurface2)
                        .border(1.dp, TrenoBorder, projShape)
                        .padding(12.dp),
                ) {
                    Text(
                        "PROYECCIÓN ORIENTATIVA",
                        color = TrenoMuted,
                        fontSize = 9.sp,
                        fontWeight = FontWeight.SemiBold,
                        letterSpacing = 1.1.sp,
                    )
                    Spacer(Modifier.height(3.dp))
                    if (proyeccion != null && target != null) {
                        Text(
                            proyeccion.texto,
                            color = TrenoText,
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold,
                        )
                        Spacer(Modifier.height(3.dp))
                        Text(
                            "Según tu media de 7 días frente a tu GET (≈ ${kcalFmt(target.tdee.toDouble())} kcal). " +
                                "El peso real fluctúa; es orientativo.",
                            color = TrenoMuted,
                            fontSize = 10.sp,
                            lineHeight = 14.sp,
                        )
                    } else {
                        Text(
                            "Registra comidas varios días y completa tus datos corporales para ver una proyección orientativa de peso.",
                            color = TrenoMuted,
                            fontSize = 10.sp,
                            lineHeight = 14.sp,
                        )
                    }
                }
            }
        }
    }
}

// ---------------------------------------------------------------------------
// Recomendaciones
// ---------------------------------------------------------------------------

@Composable
internal fun RecommendationsSection(
    recomendacionesHoy: List<Recomendacion>,
    recomendacionesSemana: List<Recomendacion>,
    onOpenReceta: (Long) -> Unit = {},
    onQuickAddReceta: ((Long) -> Unit)? = null,
    modifier: Modifier = Modifier,
) {
    if (recomendacionesHoy.isEmpty() && recomendacionesSemana.isEmpty()) return
    val shape = RoundedCornerShape(18.dp)
    Surface(
        color = TrenoSurface,
        shape = shape,
        modifier = modifier
            .fillMaxWidth()
            .border(1.dp, TrenoBorder, shape),
    ) {
        Column(Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    Icons.Rounded.Lightbulb,
                    contentDescription = null,
                    tint = BrandGreen,
                    modifier = Modifier.size(15.dp),
                )
                Spacer(Modifier.width(6.dp))
                Text(
                    "RECOMENDACIONES PARA TI",
                    color = TrenoMuted,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.SemiBold,
                    letterSpacing = 1.2.sp,
                )
            }
            if (recomendacionesHoy.isNotEmpty()) {
                Spacer(Modifier.height(10.dp))
                Text(
                    "HOY",
                    color = BrandGreen,
                    fontSize = 9.sp,
                    fontWeight = FontWeight.SemiBold,
                    letterSpacing = 1.1.sp,
                )
                Spacer(Modifier.height(6.dp))
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    recomendacionesHoy.forEach { RecomendacionCard(it, onOpenReceta, onQuickAddReceta) }
                }
            }
            if (recomendacionesSemana.isNotEmpty()) {
                Spacer(Modifier.height(12.dp))
                Text(
                    "ESTA SEMANA",
                    color = BrandGreen,
                    fontSize = 9.sp,
                    fontWeight = FontWeight.SemiBold,
                    letterSpacing = 1.1.sp,
                )
                Spacer(Modifier.height(6.dp))
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    recomendacionesSemana.forEach { RecomendacionCard(it, onOpenReceta, onQuickAddReceta) }
                }
            }
            Spacer(Modifier.height(10.dp))
            Text(
                "Sugerencias orientativas según tus registros.",
                color = TrenoMuted,
                fontSize = 9.sp,
                lineHeight = 13.sp,
            )
        }
    }
}

@Composable
private fun RecomendacionCard(
    rec: Recomendacion,
    onOpenReceta: (Long) -> Unit,
    onQuickAddReceta: ((Long) -> Unit)? = null,
) {
    val shape = RoundedCornerShape(12.dp)
    val recetaId = rec.recetaId
    if (recetaId != null) {
        // Recomendación con receta (plato típico del día): foto + toque para abrir la receta
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(shape)
                .background(TrenoSurface2)
                .border(1.dp, BrandGreen.copy(alpha = 0.40f), shape)
                .clickable { onOpenReceta(recetaId) }
                .padding(10.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            FoodImage(
                res = rec.recetaImagen?.let { imagenDeClave(it) }
                    ?: imagenAlimento(rec.titulo.substringAfterLast(": ")),
                contentDescription = rec.titulo,
                size = 68.dp,
                corner = 12.dp,
            )
            Spacer(Modifier.width(10.dp))
            Column(Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(999.dp))
                            .background(BrandGreen.copy(alpha = 0.14f))
                            .padding(horizontal = 7.dp, vertical = 2.dp),
                    ) {
                        Text(
                            "Plato del día",
                            color = BrandGreen,
                            fontSize = 8.sp,
                            fontWeight = FontWeight.SemiBold,
                        )
                    }
                    Spacer(Modifier.weight(1f))
                    Text("Ver receta ›", color = BrandGreen, fontSize = 10.sp, fontWeight = FontWeight.SemiBold)
                }
                Spacer(Modifier.height(3.dp))
                Text(
                    rec.titulo,
                    color = TrenoText,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.SemiBold,
                )
                Spacer(Modifier.height(2.dp))
                Text(
                    rec.detalle,
                    color = TrenoMuted,
                    fontSize = 10.sp,
                    lineHeight = 14.sp,
                )
                if (onQuickAddReceta != null) {
                    Spacer(Modifier.height(4.dp))
                    val quickShape = RoundedCornerShape(999.dp)
                    Box(
                        modifier = Modifier
                            .clip(quickShape)
                            .background(BrandGreen.copy(alpha = 0.16f))
                            .border(1.dp, BrandGreen.copy(alpha = 0.45f), quickShape)
                            .clickable { onQuickAddReceta(recetaId) }
                            .padding(horizontal = 8.dp, vertical = 4.dp),
                    ) {
                        Text(
                            "＋ Añadir hoy",
                            color = BrandGreen,
                            fontSize = 9.sp,
                            fontWeight = FontWeight.SemiBold,
                        )
                    }
                }
            }
        }
        return
    }
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(shape)
            .background(TrenoSurface2)
            .border(1.dp, TrenoBorder, shape)
            .padding(10.dp),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                rec.titulo,
                color = TrenoText,
                fontSize = 12.sp,
                fontWeight = FontWeight.SemiBold,
                modifier = Modifier.weight(1f),
            )
            if (rec.etiqueta.isNotBlank()) {
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(999.dp))
                        .background(BrandGreen.copy(alpha = 0.14f))
                        .padding(horizontal = 7.dp, vertical = 2.dp),
                ) {
                    Text(
                        rec.etiqueta,
                        color = BrandGreen,
                        fontSize = 8.sp,
                        fontWeight = FontWeight.SemiBold,
                        textAlign = TextAlign.Center,
                    )
                }
            }
        }
        Spacer(Modifier.height(3.dp))
        Text(
            rec.detalle,
            color = TrenoMuted,
            fontSize = 11.sp,
            lineHeight = 15.sp,
        )
    }
}
