package com.treno.app.data.voice

import com.treno.app.data.library.normalizeSearch
import com.treno.app.data.model.WorkoutType

/**
 * Petición de inicio de entrenamiento llegada desde fuera de la app: el Asistente de Google
 * (App Actions), un atajo del launcher o un deep link `treno://entrenar/...`.
 * [tipos] vacío significa «usa el plan de hoy».
 */
data class AssistantStartRequest(
    val tipos: List<WorkoutType> = emptyList(),
    val origen: String? = null,
)

const val ACTION_START_WORKOUT = "com.treno.app.action.START_WORKOUT"

private val WORKOUT_WORDS = Regex(
    "\\b(entrenamiento|entrenar|entrena|sesion|rutina|workout|pesas|gimnasio|ejercicio|exercise|workout)\\b"
)

/**
 * Traduce lo recibido en el `Intent` a una petición de inicio, o null si el intent es una
 * apertura normal de la app.
 *
 * - [action] + [exerciseName]: App Action `actions.intent.START_EXERCISE` (extra `exerciseType`).
 * - [feature]: App Action `actions.intent.OPEN_APP_FEATURE` (solo inicia si habla de entreno).
 * - [data]: deep link `treno://entrenar/hoy`, `treno://entrenar?tipo=piernas`,
 *   `https://treno.app/entrenar...`.
 * - [extraTipos]: atajo directo con extra `tipos` (p. ej. `cardio,piernas`).
 */
fun parseAssistantStart(
    action: String?,
    exerciseName: String? = null,
    feature: String? = null,
    data: String? = null,
    extraTipos: String? = null,
): AssistantStartRequest? {
    val dataLower = data?.trim()?.lowercase().orEmpty()
    val esVista = action == "android.intent.action.VIEW"
    val deepLink = esVista && (
        dataLower.startsWith("treno://entrenar") ||
            dataLower.startsWith("treno://workout") ||
            dataLower.startsWith("https://treno.app/entrenar")
        )
    val accionPropia = action == ACTION_START_WORKOUT
    // START_EXERCISE puede llegar sin parámetros (fallback sin exercise.name): es un VIEW
    // sin datos ni extras, distinto de una apertura normal (MAIN) o de un enlace ajeno.
    val vistaSinDatos = esVista && data.isNullOrBlank() && exerciseName.isNullOrBlank() &&
        feature.isNullOrBlank() && extraTipos.isNullOrBlank()

    if (!vistaSinDatos && !accionPropia && !deepLink &&
        exerciseName.isNullOrBlank() && extraTipos.isNullOrBlank() && feature.isNullOrBlank()
    ) {
        return null
    }

    // OPEN_APP_FEATURE puede pedir cualquier función ("perfil", "progreso"…): solo
    // arrancamos entrenamiento si la función mencionada tiene que ver con entrenar.
    val featureEsEntreno = feature?.takeIf { it.isNotBlank() }?.let { texto ->
        WORKOUT_WORDS.containsMatchIn(normalizeVoiceText(texto)) ||
            workoutTypesInText(texto).isNotEmpty()
    } == true
    if (!vistaSinDatos && !accionPropia && !deepLink && exerciseName.isNullOrBlank() &&
        extraTipos.isNullOrBlank() && !featureEsEntreno
    ) {
        return null
    }

    val fuentes = buildList {
        exerciseName?.takeIf { it.isNotBlank() }?.let { add(it) }
        if (featureEsEntreno) feature?.let { add(it) }
        extraTipos?.takeIf { it.isNotBlank() }?.let { add(it) }
        queryValues(dataLower).forEach { add(it) }
    }
    val tipos = fuentes.flatMap { workoutTypesInText(it) }.distinct()
    val ordenados = WorkoutType.entries.filter { it in tipos }
    return AssistantStartRequest(
        tipos = ordenados,
        origen = fuentes.firstOrNull(),
    )
}

/** Valores de `tipo`, `exercise` o `feature` en la query de un deep link. */
private fun queryValues(dataLower: String): List<String> {
    val query = dataLower.substringAfter('?', "").substringBefore('#')
    if (query.isBlank()) return emptyList()
    return query.split('&').mapNotNull { par ->
        val clave = par.substringBefore('=')
        val valor = par.substringAfter('=', "")
        if (clave in setOf("tipo", "tipos", "exercise", "feature") && valor.isNotBlank()) {
            valor.replace("%20", " ").replace('+', ' ')
        } else {
            null
        }
    }
}
