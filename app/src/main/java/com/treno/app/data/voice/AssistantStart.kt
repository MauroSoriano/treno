package com.treno.app.data.voice

import com.treno.app.data.library.normalizeSearch
import com.treno.app.data.model.WeightUnit
import com.treno.app.data.model.WorkoutType

/**
 * Acción pedida desde fuera de la app (Asistente de Google / App Actions, atajo del launcher
 * o deep link `treno://entrenar/...`):
 * - [Start]: abre Entrenar y arranca la sesión recomendada de hoy (o del tipo pedido).
 * - [SessionCommand]: ejecuta una orden de la sesión en vivo (peso, reps, serie terminada,
 *   descanso, cambiar de ejercicio, finalizar…). Requiere una sesión activa.
 */
sealed interface AssistantAction {
    data class Start(
        val tipos: List<WorkoutType> = emptyList(),
        val origen: String? = null,
    ) : AssistantAction

    data class SessionCommand(val texto: String) : AssistantAction
}

const val ACTION_START_WORKOUT = "com.treno.app.action.START_WORKOUT"

private val WORKOUT_WORDS = Regex(
    "\\b(entrenamiento|entrenar|entrena|sesion|rutina|workout|pesas|gimnasio|ejercicio|exercise)\\b"
)

/**
 * Traduce lo recibido en el `Intent` a una [AssistantAction], o null si es una apertura
 * normal de la app o una función que no gestionamos.
 *
 * Fuentes admitidas:
 * - `exerciseType` / `exercise_name`: App Action `actions.intent.START_EXERCISE`.
 * - `feature`: App Action `actions.intent.OPEN_APP_FEATURE`; si es una orden de sesión
 *   («serie terminada», «siguiente ejercicio», «peso 60»…) se ejecuta como comando; si habla
 *   de entrenamiento, inicia sesión; otras funciones («perfil») se ignoran.
 * - `comando` / `command` / `texto` (extra o query): orden directa para la sesión.
 * - `data`: `treno://entrenar/hoy`, `treno://entrenar?comando=...`,
 *   `treno://entrenar?tipo=piernas`, `https://treno.app/entrenar...`.
 * - `tipos`: atajo directo con tipos (`cardio,piernas`).
 * - `action` = [ACTION_START_WORKOUT] o `VIEW` sin datos: iniciar hoy.
 */
fun parseAssistantAction(
    action: String?,
    exerciseName: String? = null,
    feature: String? = null,
    data: String? = null,
    extraTipos: String? = null,
    extraComando: String? = null,
): AssistantAction? {
    val dataLower = data?.trim()?.lowercase().orEmpty()
    val esVista = action == "android.intent.action.VIEW"
    val deepLink = esVista && (
        dataLower.startsWith("treno://entrenar") ||
            dataLower.startsWith("treno://workout") ||
            dataLower.startsWith("https://treno.app/entrenar")
        )
    val accionPropia = action == ACTION_START_WORKOUT

    // 1) Orden explícita para la sesión (extra o query del deep link)
    extraComando?.trim()?.takeIf { it.isNotBlank() }?.let { return AssistantAction.SessionCommand(it) }
    queryValue(dataLower, setOf("comando", "command", "texto"))
        ?.let { return AssistantAction.SessionCommand(it) }

    // 2) OPEN_APP_FEATURE: primero como orden de sesión, luego como entrenamiento
    feature?.trim()?.takeIf { it.isNotBlank() }?.let { texto ->
        if (esComandoDeSesion(texto)) return AssistantAction.SessionCommand(texto)
        if (esTextoDeEntreno(texto)) {
            return AssistantAction.Start(tipos = workoutTypesInText(texto), origen = texto)
        }
        // Función no gestionada (perfil, progreso…): se abre la app sin más.
        if (exerciseName.isNullOrBlank() && extraTipos.isNullOrBlank() && !deepLink && !accionPropia) {
            return null
        }
    }

    // 3) START_EXERCISE con exercise.name
    exerciseName?.trim()?.takeIf { it.isNotBlank() }?.let { texto ->
        return AssistantAction.Start(tipos = workoutTypesInText(texto), origen = texto)
    }

    // 4) Atajo/directo con tipos
    extraTipos?.trim()?.takeIf { it.isNotBlank() }?.let { texto ->
        return AssistantAction.Start(tipos = workoutTypesInText(texto), origen = texto)
    }

    // 5) Deep link de inicio (con ?tipo= / ?exercise= opcional)
    if (deepLink) {
        val queryStart = queryValues(dataLower)
        return AssistantAction.Start(tipos = workoutTypesInText(queryStart), origen = data)
    }

    // 6) START_EXERCISE sin parámetros (VIEW sin datos) o acción propia
    val vistaSinDatos = esVista && data.isNullOrBlank() && exerciseName.isNullOrBlank() &&
        feature.isNullOrBlank() && extraTipos.isNullOrBlank() && extraComando.isNullOrBlank()
    if (vistaSinDatos || accionPropia) return AssistantAction.Start()

    return null
}

/** ¿El texto de `feature` es una orden reconocible para la sesión en vivo? */
private fun esComandoDeSesion(texto: String): Boolean =
    parseVoiceCommands(texto, WeightUnit.KG, inSession = true).any { it !is VoiceCommand.Unknown }

private fun esTextoDeEntreno(texto: String): Boolean {
    val normalizado = normalizeSearch(texto)
    return WORKOUT_WORDS.containsMatchIn(normalizado) || workoutTypesInText(texto).isNotEmpty()
}

private fun queryValue(dataLower: String, claves: Set<String>): String? {
    val query = dataLower.substringAfter('?', "").substringBefore('#')
    if (query.isBlank()) return null
    return query.split('&').firstNotNullOfOrNull { par ->
        val clave = par.substringBefore('=')
        val valor = par.substringAfter('=', "")
        if (clave in claves && valor.isNotBlank()) valor.replace("%20", " ").replace('+', ' ') else null
    }
}

/** Valores de `tipo`, `tipos` o `exercise` en la query de un deep link. */
private fun queryValues(dataLower: String): String {
    val query = dataLower.substringAfter('?', "").substringBefore('#')
    if (query.isBlank()) return ""
    return query.split('&').mapNotNull { par ->
        val clave = par.substringBefore('=')
        val valor = par.substringAfter('=', "")
        if (clave in setOf("tipo", "tipos", "exercise") && valor.isNotBlank()) {
            valor.replace("%20", " ").replace('+', ' ')
        } else {
            null
        }
    }.joinToString(" ")
}
