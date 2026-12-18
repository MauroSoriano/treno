package com.treno.app.data.nutrition

import com.treno.app.data.progress.formatInteger
import java.time.LocalDate
import kotlin.math.abs
import kotlin.math.roundToInt

/** Resumen de nutrición de la semana en curso (lunes–domingo) para la notificación opcional. */
data class WeeklyNutritionSummary(
    val mondayEpochDay: Long,
    val diasRegistrados: Int,
    val mediaKcal: Double,
    val objetivoKcal: Int?,
    val diasEnObjetivo: Int,
    /** Porcentaje de días registrados dentro del ±10 % del objetivo; null si no hay objetivo o datos. */
    val adherenciaPct: Int?,
    val rachaActual: Int,
) {
    val tieneDatos: Boolean get() = diasRegistrados > 0
}

/**
 * Calcula el resumen semanal de nutrición a partir de los días con registro (solo cuenta
 * días con al menos [minimoComidas] comidas y dentro de la semana de [hoy]).
 */
fun resumenNutricionSemanal(
    dias: List<DiaNutricion>,
    objetivoKcal: Int?,
    hoy: Long,
    minimoComidas: Int = 1,
): WeeklyNutritionSummary {
    val dow = LocalDate.ofEpochDay(hoy).dayOfWeek.value
    val lunes = hoy - (dow - 1)
    val domingo = lunes + 6
    val exigidas = minimoComidas.coerceAtLeast(1)
    val semana = dias.filter { it.fecha in lunes..domingo && it.fecha <= hoy && it.comidas >= exigidas }
    val objetivo = objetivoKcal?.takeIf { it > 0 }
    val n = semana.size
    if (n == 0) {
        return WeeklyNutritionSummary(
            mondayEpochDay = lunes,
            diasRegistrados = 0,
            mediaKcal = 0.0,
            objetivoKcal = objetivo,
            diasEnObjetivo = 0,
            adherenciaPct = null,
            rachaActual = calcularRacha(dias, hoy, exigidas).actual,
        )
    }
    val enObjetivo = if (objetivo == null) 0 else semana.count { abs(it.kcal - objetivo) <= objetivo * 0.10 }
    return WeeklyNutritionSummary(
        mondayEpochDay = lunes,
        diasRegistrados = n,
        mediaKcal = semana.sumOf { it.kcal } / n,
        objetivoKcal = objetivo,
        diasEnObjetivo = enObjetivo,
        adherenciaPct = if (objetivo == null) null else ((enObjetivo * 100.0) / n).roundToInt(),
        rachaActual = calcularRacha(dias, hoy, exigidas).actual,
    )
}

fun weeklyNutritionSummaryNotificationTitle(): String = "Tu nutrición de la semana"

/** Texto breve y sin culpabilizar para la notificación semanal de nutrición. */
fun weeklyNutritionSummaryNotificationText(resumen: WeeklyNutritionSummary): String {
    if (!resumen.tieneDatos) {
        return "Esta semana aún no has registrado comidas. Registra una hoy para empezar; sin prisa."
    }
    val partes = mutableListOf<String>()
    partes += "${resumen.diasRegistrados} día${if (resumen.diasRegistrados == 1) "" else "s"} registrado${if (resumen.diasRegistrados == 1) "" else "s"}"
    partes += "media ${formatInteger(resumen.mediaKcal.roundToInt())} kcal/día"
    if (resumen.objetivoKcal != null && resumen.adherenciaPct != null) {
        partes += "${resumen.adherenciaPct} % dentro del objetivo"
    }
    if (resumen.rachaActual > 0) {
        partes += "racha ${resumen.rachaActual} día${if (resumen.rachaActual == 1) "" else "s"}"
    }
    val cierre = when {
        resumen.adherenciaPct == null -> "Sigue registrando para ver tu adherencia."
        resumen.adherenciaPct >= 70 -> "¡Buen trabajo, mantén el rumbo!"
        else -> "Sin presión: una comida más al día ayuda a acercarte a tu objetivo."
    }
    return "Nutrición: ${partes.joinToString(" · ")}. $cierre"
}
