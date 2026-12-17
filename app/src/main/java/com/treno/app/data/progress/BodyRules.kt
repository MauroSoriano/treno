package com.treno.app.data.progress

import com.treno.app.data.entity.BodyEntryEntity
import com.treno.app.data.model.Sexo
import com.treno.app.data.model.WeightUnit
import com.treno.app.data.model.kgTo
import kotlin.math.log10
import kotlin.math.pow

/** Fracción aproximada de masa muscular dentro de la masa libre de grasa (referencia habitual). */
const val MUSCLE_FRACTION_OF_FFM = 0.52

/** Resultado de estimar la composición corporal con fórmulas a partir de medidas. */
data class BodyEstimate(
    val grasaPct: Double? = null,
    val masaMuscularKg: Double? = null,
    val metodo: String? = null,
) {
    val valido: Boolean get() = grasaPct != null && masaMuscularKg != null
}

/**
 * Estima el % de grasa corporal y la masa muscular a partir de peso, altura, edad, sexo y
 * medidas (cintura, cuello y, en mujeres, cadera):
 *
 * 1. **Fórmula de la Marina de EE. UU. (US Navy)** con circunferencias:
 *    - Hombres:  % = 495 / (1,0324 − 0,19077·log10(cintura − cuello) + 0,15456·log10(altura)) − 450
 *    - Mujeres:  % = 495 / (1,29579 − 0,35004·log10(cintura + cadera − cuello) + 0,22100·log10(altura)) − 450
 * 2. **Deurenberg (a partir del IMC)** si falta alguna circunferencia pero hay peso, altura,
 *    edad y sexo: % = 1,20·IMC + 0,23·edad − 10,8·sexo − 5,4 (sexo: hombre 1, mujer 0, otro 0,5).
 * 3. **Masa muscular estimada** = masa libre de grasa × 0,52, donde masa libre de grasa =
 *    peso × (1 − %grasa/100). Es una aproximación orientativa (no sustituye bioimpedancia/DEXA).
 *
 * Devuelve null en los campos que no se puedan calcular con los datos dados.
 */
fun estimateBodyComposition(
    pesoKg: Double?,
    alturaCm: Int?,
    edad: Int?,
    sexo: Sexo?,
    cuelloCm: Double?,
    cinturaCm: Double?,
    caderaCm: Double?,
): BodyEstimate {
    val altura = alturaCm?.takeIf { it in 80..260 }?.toDouble() ?: 0.0
    val cintura = cinturaCm?.takeIf { it > 0.0 }
    val cuello = cuelloCm?.takeIf { it > 0.0 }
    val cadera = caderaCm?.takeIf { it > 0.0 }

    var grasa: Double? = null
    var metodo: String? = null

    // 1) US Navy con circunferencias
    if (altura > 0.0 && cintura != null && cuello != null) {
        val sexoEfectivo = when (sexo) {
            Sexo.MUJER -> Sexo.MUJER
            Sexo.HOMBRE -> Sexo.HOMBRE
            else -> if (cadera != null) Sexo.MUJER else Sexo.HOMBRE // OTRO/sin sexo: la que se pueda
        }
        val navy = if (sexoEfectivo == Sexo.MUJER) {
            val circunferencia = cadera?.let { cintura + it - cuello }
            if (circunferencia != null && circunferencia > 0.0) navyFemale(circunferencia, altura) else null
        } else {
            val diferencia = cintura - cuello
            if (diferencia > 0.0) navyMale(diferencia, altura) else null
        }
        if (navy != null && navy in 2.0..70.0) {
            grasa = navy
            metodo = "US Navy (medidas)"
        }
    }

    // 2) Deurenberg (IMC, edad y sexo)
    if (grasa == null) {
        val imc = bmi(pesoKg, alturaCm)
        if (imc != null && edad != null && edad in 10..110 && sexo != null) {
            val factorSexo = when (sexo) {
                Sexo.HOMBRE -> 1.0
                Sexo.MUJER -> 0.0
                Sexo.OTRO -> 0.5
            }
            val deurenberg = 1.20 * imc + 0.23 * edad - 10.8 * factorSexo - 5.4
            if (deurenberg in 2.0..70.0) {
                grasa = deurenberg
                metodo = "Deurenberg (IMC, edad y sexo)"
            }
        }
    }

    // 3) Masa muscular estimada a partir de la masa libre de grasa
    val musculo = estimateMuscleKg(pesoKg, grasa)

    return BodyEstimate(
        grasaPct = grasa?.let { round1(it) },
        masaMuscularKg = musculo,
        metodo = metodo,
    )
}

/** Masa muscular estimada (kg) = peso × (1 − %grasa/100) × 0,52. Null si faltan datos. */
fun estimateMuscleKg(pesoKg: Double?, grasaPct: Double?): Double? {
    if (pesoKg == null || pesoKg <= 0.0 || grasaPct == null || grasaPct !in 2.0..70.0) return null
    val masaLibre = pesoKg * (1.0 - grasaPct / 100.0)
    return (masaLibre * MUSCLE_FRACTION_OF_FFM).takeIf { it > 0.0 }?.let { round1(it) }
}

private fun navyMale(diferenciaCm: Double, alturaCm: Double): Double =
    495.0 / (1.0324 - 0.19077 * log10(diferenciaCm) + 0.15456 * log10(alturaCm)) - 450.0

private fun navyFemale(circunferenciaCm: Double, alturaCm: Double): Double =
    495.0 / (1.29579 - 0.35004 * log10(circunferenciaCm) + 0.22100 * log10(alturaCm)) - 450.0

private fun round1(value: Double): Double = kotlin.math.round(value * 10.0) / 10.0

// ---- Historial corporal: series para las gráficas ----

/** Métricas que se pueden graficar en la evolución corporal. */
enum class BodyMetric(val label: String, val unidad: String) {
    PESO("Peso", "kg"),
    GRASA("Grasa", "%"),
    MUSCULO("Músculo", "kg"),
    CINTURA("Cintura", "cm"),
    PECHO("Pecho", "cm"),
    BRAZO("Brazo", "cm"),
    CADERA("Cadera", "cm"),
    CUELLO("Cuello", "cm"),
}

/** Valor de una métrica en una medición (peso y músculo se guardan en kg). */
fun bodyMetricValue(entry: BodyEntryEntity, metric: BodyMetric): Double? = when (metric) {
    BodyMetric.PESO -> entry.pesoKg
    BodyMetric.GRASA -> entry.grasaCorporalPct
    BodyMetric.MUSCULO -> entry.masaMuscularKg
    BodyMetric.CINTURA -> entry.cinturaCm
    BodyMetric.PECHO -> entry.pechoCm
    BodyMetric.BRAZO -> entry.brazoCm
    BodyMetric.CADERA -> entry.caderaCm
    BodyMetric.CUELLO -> entry.cuelloCm
}

/** Punto de la gráfica: fecha (epochDay) y valor en la unidad de la métrica. */
data class BodyPoint(val fecha: Long, val valor: Double)

/**
 * Serie ordenada de la métrica (de la fecha más antigua a la más reciente) en la unidad
 * elegida. El peso y el músculo se convierten de kg a [unidadPeso]; el resto no cambia.
 */
fun bodyMetricSeries(
    entries: List<BodyEntryEntity>,
    metric: BodyMetric,
    unidadPeso: WeightUnit = WeightUnit.KG,
): List<BodyPoint> = entries
    .mapNotNull { entry ->
        bodyMetricValue(entry, metric)?.let { valor ->
            val convertido = if (metric == BodyMetric.PESO || metric == BodyMetric.MUSCULO) {
                valor.kgTo(unidadPeso)
            } else {
                valor
            }
            BodyPoint(fecha = entry.fecha, valor = convertido)
        }
    }
    .sortedBy { it.fecha }

/** Métricas que tienen al menos un dato en el historial (para mostrar solo chips útiles). */
fun availableBodyMetrics(entries: List<BodyEntryEntity>): List<BodyMetric> =
    BodyMetric.entries.filter { metric -> entries.any { bodyMetricValue(it, metric) != null } }

/** Cambio entre el primer y el último punto de la serie (null si hay menos de 2). */
fun bodyChange(series: List<BodyPoint>): Double? =
    if (series.size < 2) null else round1(series.last().valor - series.first().valor)
