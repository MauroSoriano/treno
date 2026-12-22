package com.treno.app.data.library

import com.treno.app.data.entity.ExerciseEntity
import com.treno.app.data.model.Equipment
import com.treno.app.data.model.ExerciseSaveResult
import com.treno.app.data.model.WorkoutType
import java.text.Normalizer
import java.util.Locale

/** Busca sin distinguir mayúsculas ni tildes ("biceps" encuentra "Bíceps"). */
fun normalizeSearch(text: String): String {
    val descompuesto = Normalizer.normalize(text, Normalizer.Form.NFD)
    return descompuesto.replace(Regex("\\p{Mn}+"), "").lowercase(Locale.ROOT).trim()
}

/**
 * Filtra la biblioteca por texto (nombre, músculo principal, secundarios o equipo),
 * tipo de entrenamiento y equipo. Todos los filtros son opcionales.
 */
fun filterExercises(
    exercises: List<ExerciseEntity>,
    query: String = "",
    tipo: WorkoutType? = null,
    equipo: Equipment? = null,
): List<ExerciseEntity> {
    val q = normalizeSearch(query)
    return exercises.filter { ex ->
        (tipo == null || ex.tipo == tipo) &&
            (equipo == null || ex.equipo == equipo) &&
            (
                q.isEmpty() ||
                    normalizeSearch(ex.nombre).contains(q) ||
                    normalizeSearch(ex.musculoPrincipal).contains(q) ||
                    normalizeSearch(ex.musculosSecundarios).contains(q) ||
                    normalizeSearch(ex.equipo.label).contains(q) ||
                    normalizeSearch(ex.notas).contains(q)
                )
    }
}

/** Valida el nombre de un ejercicio nuevo contra los nombres ya existentes. */
fun validateExerciseName(nombre: String, existingNames: Collection<String>): ExerciseSaveResult {
    val limpio = normalizeSearch(nombre)
    if (limpio.isEmpty()) return ExerciseSaveResult.NOMBRE_VACIO
    if (existingNames.any { normalizeSearch(it) == limpio }) return ExerciseSaveResult.DUPLICADO
    return ExerciseSaveResult.GUARDADO
}

/** Ordena la biblioteca para elegir ejercicios de un tipo: primero los del propio tipo. */
fun sortLibraryForType(exercises: List<ExerciseEntity>, tipo: WorkoutType): List<ExerciseEntity> =
    exercises.sortedWith(
        compareBy<ExerciseEntity> { it.tipo != tipo }
            .thenBy { it.orden }
            .thenBy { it.nombre }
    )

/** Ejercicios habituales de un tipo, en el orden en que se eligieron. */
fun selectedExercisesForType(
    exercises: List<ExerciseEntity>,
    typeExercises: List<Pair<WorkoutType, Long>>,
    tipo: WorkoutType,
): List<ExerciseEntity> {
    val porId = exercises.associateBy { it.id }
    return typeExercises
        .filter { it.first == tipo }
        .mapNotNull { porId[it.second] }
}
