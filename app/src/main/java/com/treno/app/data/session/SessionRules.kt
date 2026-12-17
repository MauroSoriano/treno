package com.treno.app.data.session

import com.treno.app.data.entity.ExerciseEntity
import com.treno.app.data.entity.SetEntryEntity
import com.treno.app.data.entity.TypeExerciseEntity
import com.treno.app.data.model.WeightUnit
import com.treno.app.data.model.WorkoutType
import com.treno.app.data.model.fromUnitToKg
import com.treno.app.data.model.kgTo
import java.util.Locale
import kotlin.math.ceil

/** Tope de la plantilla recomendada: una sesión estándar de 1–2 h, no una lista interminable. */
const val MAX_RECOMMENDED_SESSION_EXERCISES = 6

/**
 * Ejercicios recomendados con los que arranca una sesión para los [tipos] indicados:
 * primero los habituales elegidos en Ejercicios, en su orden; si un tipo no tiene
 * ninguno, se usan los de la biblioteca de ese tipo. Sin duplicados entre tipos y
 * como máximo [max] ejercicios (6 por defecto). Si el día combina varios tipos, el
 * cupo se reparte por turnos entre ellos (p. ej. Pecho + Brazos → 3 y 3), y el
 * resultado queda agrupado por tipo en el orden canónico.
 */
fun planSessionExercises(
    exercises: List<ExerciseEntity>,
    typeExercises: List<TypeExerciseEntity>,
    tipos: List<WorkoutType>,
    max: Int = MAX_RECOMMENDED_SESSION_EXERCISES,
): List<ExerciseEntity> {
    val porId = exercises.associateBy { it.id }
    val limite = max.coerceAtLeast(0)
    if (limite == 0) return emptyList()
    val candidatosPorTipo = tipos
        .filter { it != WorkoutType.DESCANSO }
        .distinct()
        .map { tipo ->
            val habituales = typeExercises
                .filter { it.tipo == tipo }
                .sortedBy { it.orden }
                .mapNotNull { porId[it.exerciseId] }
            habituales.ifEmpty {
                exercises
                    .filter { it.tipo == tipo }
                    .sortedWith(compareBy({ it.orden }, { it.nombre }))
            }
        }

    // Reparte el cupo por turnos entre tipos (sin duplicados) y luego agrupa por tipo.
    val elegidosPorTipo = List(candidatosPorTipo.size) { LinkedHashMap<Long, ExerciseEntity>() }
    val yaElegidos = HashSet<Long>()
    var turno = 0
    var total = 0
    while (total < limite && candidatosPorTipo.any { turno < it.size }) {
        for ((indice, lista) in candidatosPorTipo.withIndex()) {
            if (total >= limite) break
            val ejercicio = lista.getOrNull(turno) ?: continue
            if (yaElegidos.add(ejercicio.id)) {
                elegidosPorTipo[indice][ejercicio.id] = ejercicio
                total++
            }
        }
        turno++
    }
    return elegidosPorTipo.flatMap { it.values.toList() }
}

/** Cardio y movilidad se registran por minutos; el resto, por peso y repeticiones. */
fun WorkoutType.isTimeBased(): Boolean =
    this == WorkoutType.CARDIO || this == WorkoutType.MOVILIDAD

fun SetEntryEntity.isWorkingSet(): Boolean = completada && !calentamiento

/** Volumen de trabajo en kg: peso × reps, sin calentamientos ni series incompletas. */
fun sessionVolumeKg(sets: List<SetEntryEntity>): Double =
    sets.filter { it.isWorkingSet() }
        .sumOf { (it.pesoKg ?: 0.0) * (it.reps ?: 0).toDouble() }

fun workingSetCount(sets: List<SetEntryEntity>): Int = sets.count { it.isWorkingSet() }

/** 1RM estimado (Epley). Solo tiene sentido entre 1 y 12 repeticiones. */
fun estimatedOneRmKg(pesoKg: Double?, reps: Int?): Double? {
    if (pesoKg == null || reps == null) return null
    if (pesoKg <= 0.0 || reps !in 1..12) return null
    return pesoKg * (1.0 + reps / 30.0)
}

/**
 * Convierte lo escrito por el usuario a kg canónicos. Acepta coma o punto decimal.
 * Devuelve null si el texto no es un número válido o es negativo.
 */
fun parseWeightInput(text: String, unit: WeightUnit): Double? {
    val limpio = text.trim().replace(',', '.')
    if (limpio.isEmpty()) return null
    val valor = limpio.toDoubleOrNull() ?: return null
    if (!valor.isFinite() || valor < 0.0) return null
    return valor.fromUnitToKg(unit)
}

/** Peso en kg mostrado en la unidad elegida, con 1 decimal y sin ceros sobrantes. */
fun formatWeight(pesoKg: Double?, unit: WeightUnit): String {
    if (pesoKg == null) return "—"
    return formatDecimal(pesoKg.kgTo(unit))
}

/** Valor de peso para precargar un campo de texto (sin unidad). */
fun weightInputValue(pesoKg: Double?, unit: WeightUnit): String {
    if (pesoKg == null) return ""
    return formatDecimal(pesoKg.kgTo(unit))
}

private fun formatDecimal(value: Double): String {
    val texto = String.format(Locale.forLanguageTag("es-ES"), "%.1f", value)
    return if (texto.endsWith(",0")) texto.dropLast(2) else texto
}

/** Volumen agregado en la unidad elegida, sin decimales y con separador de miles. */
fun formatVolume(volumeKg: Double, unit: WeightUnit): String =
    String.format(Locale.forLanguageTag("es-ES"), "%,.0f", volumeKg.kgTo(unit))

/** Duración de sesión en formato mm:ss o h:mm:ss. */
fun formatElapsed(startMillis: Long, endMillis: Long): String {
    val totalSegundos = ((endMillis - startMillis).coerceAtLeast(0L)) / 1000
    val horas = totalSegundos / 3600
    val minutos = (totalSegundos % 3600) / 60
    val segundos = totalSegundos % 60
    return if (horas > 0) {
        String.format(Locale.ROOT, "%d:%02d:%02d", horas, minutos, segundos)
    } else {
        String.format(Locale.ROOT, "%02d:%02d", minutos, segundos)
    }
}

/** Segundos que quedan de descanso, redondeando hacia arriba (nunca negativo). */
fun restRemainingSeconds(descansoHastaMillis: Long?, nowMillis: Long): Int {
    if (descansoHastaMillis == null) return 0
    val diferencia = descansoHastaMillis - nowMillis
    if (diferencia <= 0L) return 0
    return ceil(diferencia / 1000.0).toInt()
}

fun formatRest(segundos: Int): String =
    String.format(Locale.ROOT, "%d:%02d", segundos / 60, segundos % 60)

fun nextSetNumber(sets: List<SetEntryEntity>): Int =
    (sets.maxOfOrNull { it.numeroSerie } ?: 0) + 1

fun exercisesWithSets(sets: List<SetEntryEntity>): Int = sets.map { it.orden }.distinct().size
