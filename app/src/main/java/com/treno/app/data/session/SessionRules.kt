package com.treno.app.data.session

import com.treno.app.data.entity.ExerciseEntity
import com.treno.app.data.entity.SessionExerciseEntity
import com.treno.app.data.entity.SetEntryEntity
import com.treno.app.data.entity.TypeExerciseEntity
import com.treno.app.data.model.IntensidadCardio
import com.treno.app.data.model.TipoRegistro
import com.treno.app.data.model.WeightUnit
import com.treno.app.data.model.WorkoutType
import com.treno.app.data.model.fromUnitToKg
import com.treno.app.data.model.kgTo
import java.util.Locale
import kotlin.math.ceil

/**
 * Cuántos ejercicios se recomiendan por defecto (una sesión estándar de 1–2 h).
 * Es solo una sugerencia: durante la sesión el usuario puede añadir todos los que quiera.
 */
const val MAX_RECOMMENDED_SESSION_EXERCISES = 6

/**
 * Ejercicios recomendados con los que arranca una sesión para los [tipos] indicados:
 * primero los habituales elegidos en Ejercicios, en su orden; si un tipo no tiene
 * ninguno, se usan los de la biblioteca de ese tipo. Sin duplicados entre tipos y
 * como máximo [max] ejercicios (6 por defecto, en el orden de los tipos del día).
 * No es un límite de la sesión: después se pueden añadir más ejercicios.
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
    val resultado = LinkedHashMap<Long, ExerciseEntity>()
    for (tipo in tipos.filter { it != WorkoutType.DESCANSO }) {
        if (resultado.size >= limite) break
        val habituales = typeExercises
            .filter { it.tipo == tipo }
            .sortedBy { it.orden }
            .mapNotNull { porId[it.exerciseId] }
        val lista = habituales.ifEmpty {
            exercises
                .filter { it.tipo == tipo }
                .sortedWith(compareBy({ it.orden }, { it.nombre }))
        }
        for (ejercicio in lista) {
            if (resultado.size >= limite) break
            resultado.putIfAbsent(ejercicio.id, ejercicio)
        }
    }
    return resultado.values.toList()
}

/** Cardio y movilidad se registran por minutos; el resto, por peso y repeticiones. */
fun WorkoutType.isTimeBased(): Boolean =
    this == WorkoutType.CARDIO || this == WorkoutType.MOVILIDAD

/** El registro real manda: cada ejercicio decide si va por tiempo (minutos) o repeticiones. */
fun ExerciseEntity.isTimeBased(): Boolean = tipoRegistro == TipoRegistro.TIEMPO

fun SessionExerciseEntity.isTimeBased(): Boolean = tipoRegistro == TipoRegistro.TIEMPO

/** Cardio por tiempo: admite intensidad (suave / moderada / intensa) en cada tramo. */
fun ExerciseEntity.esCardio(): Boolean = tipo == WorkoutType.CARDIO

fun SessionExerciseEntity.esCardio(): Boolean = tipo == WorkoutType.CARDIO

/** Resistencia por tiempo (planchas, isométricos, movilidad…): admite cronómetro o minutos. */
fun SessionExerciseEntity.esResistenciaPorTiempo(): Boolean =
    isTimeBased() && tipo != WorkoutType.CARDIO

/**
 * Valores con los que se registra o edita una serie, vengan de los campos, del cronómetro
 * o de la voz. En series de tiempo [duracionSegundos] manda sobre [reps] (minutos legado).
 */
data class SetInput(
    val pesoKg: Double?,
    val unidad: WeightUnit = WeightUnit.KG,
    val reps: Int?,
    val calentamiento: Boolean = false,
    val intensidad: IntensidadCardio? = null,
    val duracionSegundos: Int? = null,
)

/** Segundos reales de una serie por tiempo (duración exacta o los minutos legados × 60). */
fun SetEntryEntity.duracionSegundosEfectivos(): Int =
    duracionSegundos ?: ((reps ?: 0) * 60)

/** Cronómetro en marcha: "mm:ss" o "h:mm:ss". */
fun formatCronometro(segundos: Int): String {
    val s = segundos.coerceAtLeast(0)
    val horas = s / 3600
    val minutos = (s % 3600) / 60
    val seg = s % 60
    return if (horas > 0) {
        String.format(Locale.ROOT, "%d:%02d:%02d", horas, minutos, seg)
    } else {
        String.format(Locale.ROOT, "%02d:%02d", minutos, seg)
    }
}

/** Duración legible: "20 min", "1:35 min", "45 s", "1:02:10". */
fun formatDuracion(segundos: Int): String {
    val s = segundos.coerceAtLeast(0)
    val horas = s / 3600
    val minutos = (s % 3600) / 60
    val seg = s % 60
    return when {
        horas > 0 -> String.format(Locale.ROOT, "%d:%02d:%02d", horas, minutos, seg)
        minutos > 0 && seg == 0 -> "$minutos min"
        minutos > 0 -> String.format(Locale.ROOT, "%d:%02d min", minutos, seg)
        else -> "$seg s"
    }
}

/** Resumen de una serie por tiempo para listas e historial: duración e intensidad si la hay. */
fun SetEntryEntity.resumenTimeBased(): String {
    val base = formatDuracion(duracionSegundosEfectivos())
    val intensidad = intensidad?.let { " · ${it.label}" }.orEmpty()
    return base + intensidad
}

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

/** Segundos transcurridos desde el inicio del descanso (cuenta ascendente desde 0). */
fun restElapsedSeconds(inicioMillis: Long?, nowMillis: Long): Int {
    if (inicioMillis == null) return 0
    return ((nowMillis - inicioMillis).coerceAtLeast(0L) / 1000L).toInt()
}

/** Segundos que el descanso lleva pasados del objetivo (0 mientras no se pase). */
fun restOvertimeSeconds(inicioMillis: Long?, descansoSegundos: Int, nowMillis: Long): Int {
    if (inicioMillis == null) return 0
    return (restElapsedSeconds(inicioMillis, nowMillis) - descansoSegundos).coerceAtLeast(0)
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
