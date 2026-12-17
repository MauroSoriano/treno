package com.treno.app.data.voice

import com.treno.app.data.library.normalizeSearch
import com.treno.app.data.model.WeightUnit
import com.treno.app.data.model.WorkoutType
import com.treno.app.data.model.fromUnitToKg
import kotlin.math.abs
import kotlin.math.floor

/** Comandos de voz reconocidos en español para la sesión en vivo y el inicio de entrenamiento. */
sealed interface VoiceCommand {
    /** Iniciar entrenamiento (desde la pantalla Entrenar sin sesión activa). */
    data class StartWorkout(val tipos: List<WorkoutType> = emptyList()) : VoiceCommand

    /** Fijar el peso de la serie en curso (siempre en kg canónicos). */
    data class SetWeight(val pesoKg: Double) : VoiceCommand

    /** Peso corporal / sin peso para el ejercicio activo. */
    data object Bodyweight : VoiceCommand

    /** Fijar repeticiones (o minutos en ejercicios por tiempo) de la serie en curso. */
    data class SetReps(val reps: Int) : VoiceCommand

    /** Registrar la serie con los valores indicados (inicia el descanso). */
    data object CompleteSet : VoiceCommand

    /** Saltar el descanso activo. */
    data object SkipRest : VoiceCommand

    /** Añadir 15 s al descanso activo. */
    data object ExtendRest : VoiceCommand

    /** Cambiar la duración del descanso del ejercicio activo (30–600 s). */
    data class SetRest(val segundos: Int) : VoiceCommand

    /** Pasar al siguiente ejercicio de la sesión. */
    data object NextExercise : VoiceCommand

    /** Volver al ejercicio anterior de la sesión. */
    data object PreviousExercise : VoiceCommand

    /** Elegir el ejercicio número [numero] (1 = primero). */
    data class SelectExercise(val numero: Int) : VoiceCommand

    /** Añadir a la sesión un ejercicio de la biblioteca por nombre. */
    data class AddExercise(val nombre: String) : VoiceCommand

    /** Abrir el resumen para finalizar la sesión. */
    data object FinishWorkout : VoiceCommand

    /** Resumen hablado del estado de la sesión. */
    data object AskStatus : VoiceCommand

    /** Ayuda con los comandos disponibles. */
    data object Help : VoiceCommand

    data class Unknown(val texto: String) : VoiceCommand
}

/** Comandos recomendados para la ayuda en pantalla. */
const val VOICE_HELP_IN_SESSION =
    "Di: «peso 60» · «diez repeticiones» · «serie terminada» · «saltar descanso» · «más descanso» · " +
        "«descanso 2 minutos» · «siguiente ejercicio» · «añadir ejercicio press banca» · «cómo voy» · «finalizar entrenamiento»."

const val VOICE_HELP_IDLE =
    "Di: «empezar entrenamiento» o «empezar entrenamiento piernas» (también pecho, espalda, hombros, brazos, core, cuerpo completo, cardio o movilidad)."

// ---- Números en español (0–999 y decimales con coma/punto) ----

private val NUMBER_WORDS: Map<String, Int> = buildMap {
    put("cero", 0)
    put("un", 1); put("uno", 1); put("una", 1)
    put("dos", 2); put("tres", 3); put("cuatro", 4); put("cinco", 5)
    put("seis", 6); put("siete", 7); put("ocho", 8); put("nueve", 9); put("diez", 10)
    put("once", 11); put("doce", 12); put("trece", 13); put("catorce", 14); put("quince", 15)
    put("dieciseis", 16); put("diecisiete", 17); put("dieciocho", 18); put("diecinueve", 19)
    put("veinte", 20)
    put("veintiuno", 21); put("veintiun", 21); put("veintiuna", 21); put("veintidos", 22)
    put("veintitres", 23); put("veinticuatro", 24); put("veinticinco", 25); put("veintiseis", 26)
    put("veintisiete", 27); put("veintiocho", 28); put("veintinueve", 29)
    put("treinta", 30); put("cuarenta", 40); put("cincuenta", 50)
    put("sesenta", 60); put("setenta", 70); put("ochenta", 80); put("noventa", 90)
    put("cien", 100); put("ciento", 100)
    put("doscientos", 200); put("doscientas", 200)
    put("trescientos", 300); put("trescientas", 300)
    put("cuatrocientos", 400); put("cuatrocientas", 400)
    put("quinientos", 500); put("quinientas", 500)
    put("seiscientos", 600); put("seiscientas", 600)
    put("setecientos", 700); put("setecientas", 700)
    put("ochocientos", 800); put("ochocientas", 800)
    put("novecientos", 900); put("novecientas", 900)
}

private val DIGITS = Regex("^\\d+(?:[.,]\\d+)?$")
private val NUMBER_TOKEN = Regex("\\d+(?:[.,]\\d+)?")

/** Normaliza el texto reconocido: minúsculas, sin tildes ni signos (salvo coma/punto numéricos). */
internal fun normalizeVoiceText(text: String): String =
    normalizeSearch(text)
        .replace(Regex("[^a-z0-9\\s,.]"), " ")
        .replace(Regex("\\s+"), " ")
        .trim()

/**
 * Extrae todos los números de una frase (dígitos o palabras en español, con decimales por
 * «coma»/«punto»). Ej.: "peso sesenta coma cinco kilos" → [60.5]; "sesenta kilos diez reps" → [60, 10].
 */
internal fun extractNumbers(text: String): List<Double> {
    val tokens = text.split(" ").filter { it.isNotBlank() }
    val resultado = mutableListOf<Double>()
    var i = 0
    while (i < tokens.size) {
        val token = tokens[i]
        if (DIGITS.matches(token)) {
            resultado += token.replace(',', '.').toDouble()
            i++
            continue
        }
        if (token in NUMBER_WORDS) {
            val (valor, siguiente) = parseNumberWords(tokens, i)
            if (valor != null) {
                resultado += valor
                i = siguiente
                continue
            }
        }
        i++
    }
    return resultado
}

private fun parseNumberWords(tokens: List<String>, start: Int): Pair<Double?, Int> {
    var entero = 0
    var decimales = 0.0
    var factorDecimal = 0.1
    var enDecimales = false
    var consumidos = 0
    var j = start
    while (j < tokens.size) {
        val token = tokens[j]
        if (token == "y" && consumidos > 0) {
            consumidos++
            j++
            continue
        }
        if ((token == "coma" || token == "punto") && consumidos > 0 && !enDecimales) {
            enDecimales = true
            consumidos++
            j++
            continue
        }
        val valor = NUMBER_WORDS[token] ?: break
        if (enDecimales) {
            if (valor in 0..9) {
                decimales += valor * factorDecimal
                factorDecimal /= 10.0
            } else if (valor in 10..99) {
                decimales += valor / 100.0
            } else {
                break
            }
        } else {
            entero += valor
        }
        consumidos++
        j++
    }
    if (consumidos == 0) return null to start
    return (entero + decimales) to j
}

// ---- Reconocimiento de tipos de entrenamiento ----

/**
 * Detecta tipos de entrenamiento mencionados en un texto (normalizado o no): «piernas»,
 * «pecho y brazos», «cuerpo completo», «correr», «yoga»… Sin duplicados y en orden canónico.
 */
fun workoutTypesInText(texto: String): List<WorkoutType> {
    val frase = normalizeVoiceText(texto).replace(",", " ")
    val encontrados = mutableSetOf<WorkoutType>()
    if (frase.contains("cuerpo completo")) encontrados += WorkoutType.CUERPO_COMPLETO
    val tokens = frase.split(" ")
    tokens.forEach { token ->
        when (token) {
            "pecho", "pectorales" -> encontrados += WorkoutType.PECHO
            "espalda" -> encontrados += WorkoutType.ESPALDA
            "pierna", "piernas" -> encontrados += WorkoutType.PIERNAS
            "hombro", "hombros" -> encontrados += WorkoutType.HOMBROS
            "brazo", "brazos" -> encontrados += WorkoutType.BRAZOS
            "core", "abdominales", "abdomen" -> encontrados += WorkoutType.CORE
            "cardio", "aerobico", "aerobica", "correr", "caminar", "bici", "bicicleta", "ciclismo" ->
                encontrados += WorkoutType.CARDIO
            "movilidad", "estiramientos", "estiramiento", "yoga", "stretching" ->
                encontrados += WorkoutType.MOVILIDAD
        }
    }
    return WorkoutType.entries.filter { it in encontrados }
}

// ---- Parseo principal ----

/**
 * Interpreta una frase reconocida por voz y devuelve las órdenes a ejecutar en orden.
 *
 * - [inSession] = false: solo entiende iniciar entrenamiento (y ayuda); el resto es [VoiceCommand.Unknown].
 * - [inSession] = true: peso, repeticiones, completar serie, descanso, cambio de ejercicio, añadir
 *   ejercicio, estado, ayuda y finalizar. Si no se reconoce nada devuelve [VoiceCommand.Unknown].
 * - [unidad] es la unidad preferida del usuario para números de peso sin unidad explícita
 *   («peso 60»); si se dicen «kilos» o «libras»/«lb» se respeta lo dicho.
 */
fun parseVoiceCommands(
    text: String,
    unidad: WeightUnit = WeightUnit.KG,
    inSession: Boolean = true,
): List<VoiceCommand> {
    val frase = normalizeVoiceText(text)
    if (frase.isBlank()) return listOf(VoiceCommand.Unknown(text))

    // ---- Pantalla Entrenar sin sesión: iniciar entrenamiento ----
    if (!inSession) {
        if (Regex("\\b(ayuda|comandos|que puedo decir)\\b").containsMatchIn(frase)) {
            return listOf(VoiceCommand.Help)
        }
        val tipos = workoutTypesInText(frase)
        val triggers = Regex("\\b(empezar|empieza|empezamos|iniciar|inicia|comenzar|comienza|entrenar|entrenemos)\\b")
        val tieneDisparador = triggers.containsMatchIn(frase)
        val mencionaEntreno = Regex("\\b(entrenamiento|sesion|rutina|workout|entrenar)\\b").containsMatchIn(frase)
        val palabras = frase.split(" ").filter { it.isNotBlank() }
        val empiezaPorDisparador = Regex("^(empezar|iniciar|comenzar|vamos a entrenar|entrenar|entrenemos)\\b")
            .containsMatchIn(frase)
        if (tieneDisparador && (mencionaEntreno || tipos.isNotEmpty() || palabras.size <= 2) && empiezaPorDisparador) {
            return listOf(VoiceCommand.StartWorkout(tipos))
        }
        return listOf(VoiceCommand.Unknown(text))
    }

    // ---- Sesión en vivo ----
    val comandos = mutableListOf<VoiceCommand>()

    // 1) Peso / peso corporal
    var pesoDetectado = false
    if (Regex("\\b(sin peso|peso corporal|corporal)\\b").containsMatchIn(frase)) {
        comandos += VoiceCommand.Bodyweight
        pesoDetectado = true
    } else {
        val pesoConPalabra = Regex("\\bpeso\\s+(.+)$").find(frase)
        if (pesoConPalabra != null) {
            val resto = pesoConPalabra.groupValues[1]
            val corte = Regex(
                "\\b(reps?|repeticiones?|repeticion|series?|descanso|siguiente|anterior|finalizar|terminar|registrar|saltar|anadir|agregar|como voy|ayuda)\\b"
            ).find(resto)
            val segmento = if (corte != null) resto.substring(0, corte.range.first) else resto
            val numeros = extractNumbers(segmento)
            if (numeros.isNotEmpty()) {
                val unidadDicha = unitFromText(segmento)
                comandos += VoiceCommand.SetWeight(numeros.first().fromUnitToKg(unidadDicha ?: unidad))
                pesoDetectado = true
            }
        }
        if (!pesoDetectado) {
            val unidadMatch = Regex("\\b(kilos?|kg|libras?|lb)\\b").find(frase)
            if (unidadMatch != null) {
                val prefijo = frase.substring(0, unidadMatch.range.first)
                val numeros = extractNumbers(prefijo)
                if (numeros.isNotEmpty()) {
                    val unidadDicha = unitFromText(unidadMatch.value) ?: unidad
                    comandos += VoiceCommand.SetWeight(numeros.last().fromUnitToKg(unidadDicha))
                    pesoDetectado = true
                }
            }
        }
    }

    // 2) Repeticiones (o minutos si no hay palabra de descanso)
    val reps = extractReps(frase)
    if (reps != null) comandos += VoiceCommand.SetReps(reps)

    // 3) Descanso: saltar / ampliar / fijar duración
    val tieneDescanso = Regex("\\bdescanso\\b").containsMatchIn(frase)
    val accionDescanso = Regex("\\b(saltar|salta|saltalo|omitir|omite|quitar|quita|terminar|termina|acabar|acaba)\\b")
    val accionAmpliar = Regex("\\b(mas|ampliar|amplia|anadir|anade|agregar|agrega|alargar|alarga|extra)\\b")
    var descansoProcesado = false
    if ((tieneDescanso && accionDescanso.containsMatchIn(frase)) ||
        frase == "saltar" || frase == "salta" || frase == "saltalo" || frase == "omitir"
    ) {
        comandos += VoiceCommand.SkipRest
        descansoProcesado = true
    } else if ((tieneDescanso && accionAmpliar.containsMatchIn(frase)) ||
        Regex("\\bmas\\b.*\\bsegundos?\\b|\\bsegundos?\\b.*\\bmas\\b").containsMatchIn(frase)
    ) {
        comandos += VoiceCommand.ExtendRest
        descansoProcesado = true
    } else if (tieneDescanso) {
        val resto = Regex("\\bdescanso\\s+(?:de\\s+)?(.+)$").find(frase)?.groupValues?.get(1)
        if (resto != null) {
            val numeros = extractNumbers(resto)
            if (numeros.isNotEmpty()) {
                val esMinutos = Regex("\\bminutos?\\b").containsMatchIn(resto)
                val esSegundos = Regex("\\bsegundos?\\b").containsMatchIn(resto)
                val valor = numeros.first()
                val segundos = when {
                    esMinutos -> (valor * 60.0).toInt()
                    esSegundos -> valor.toInt()
                    valor < 30.0 -> (valor * 60.0).toInt() // "descanso 2" = 2 minutos
                    else -> valor.toInt()
                }.coerceIn(30, 600)
                comandos += VoiceCommand.SetRest(segundos)
                descansoProcesado = true
            }
        }
    }
    if (!descansoProcesado && !tieneDescanso &&
        Regex("\\b(mas|ampliar|anadir|agregar|alargar)\\b.*\\bdescanso\\b").containsMatchIn(frase)
    ) {
        comandos += VoiceCommand.ExtendRest
    }

    // 4) Navegación entre ejercicios
    val pideSiguiente = Regex("\\b(siguiente ejercicio|ejercicio siguiente|cambiar de ejercicio|cambiar ejercicio|siguiente maquina|maquina siguiente)\\b")
        .containsMatchIn(frase) || frase == "siguiente"
    val pideAnterior = Regex("\\b(ejercicio anterior|anterior ejercicio|ejercicio previo|volver al ejercicio)\\b")
        .containsMatchIn(frase) || frase == "anterior"
    if (pideSiguiente) {
        comandos += VoiceCommand.NextExercise
    } else if (pideAnterior) {
        comandos += VoiceCommand.PreviousExercise
    } else {
        val sel = Regex("\\bejercicio\\s+(?:numero\\s+)?(.+)$").find(frase)
        if (sel != null) {
            val numeros = extractNumbers(sel.groupValues[1])
            if (numeros.isNotEmpty()) {
                val n = numeros.first()
                if (n >= 1.0 && n <= 50.0 && abs(n - floor(n)) < 0.001) {
                    comandos += VoiceCommand.SelectExercise(n.toInt())
                }
            }
        }
    }

    // 5) Añadir ejercicio de la biblioteca
    val agregar = Regex("\\b(?:anadir|anade|agregar|agrega|sumar|suma)\\s+ejercicio\\s+(.+)$").find(frase)
    if (agregar != null) {
        val nombre = agregar.groupValues[1].trim()
        if (nombre.isNotBlank()) comandos += VoiceCommand.AddExercise(nombre)
    }

    // 6) Completar serie
    if (Regex(
            "\\b(serie terminada|serie completada|serie lista|serie hecha|terminar serie|termina serie|" +
                "termine la serie|termine serie|acabe la serie|acabe serie|registrar serie|registra serie|" +
                "siguiente serie|otra serie|siguiente set|siguiente repeticion)\\b"
        ).containsMatchIn(frase)
    ) {
        comandos += VoiceCommand.CompleteSet
    }

    // 7) Finalizar entrenamiento / estado / ayuda
    if (Regex("\\b(finalizar|terminar|acabar)\\b.*\\b(entrenamiento|sesion|rutina)\\b").containsMatchIn(frase) ||
        Regex("\\b(entrenamiento|sesion|rutina)\\s+(finalizada|finalizado|terminada|terminado|acabada)\\b").containsMatchIn(frase)
    ) {
        comandos += VoiceCommand.FinishWorkout
    }
    if (Regex("\\b(como voy|como va|cuantas series|cuanto llevo|que llevo|estado de la sesion|cómo voy)\\b").containsMatchIn(frase) ||
        frase == "estado" || frase == "resumen"
    ) {
        comandos += VoiceCommand.AskStatus
    }
    if (Regex("\\b(ayuda|comandos|que puedo decir|que digo)\\b").containsMatchIn(frase)) {
        comandos += VoiceCommand.Help
    }

    if (comandos.isEmpty()) return listOf(VoiceCommand.Unknown(text))
    return comandos
}

private fun unitFromText(texto: String): WeightUnit? = when {
    Regex("\\b(kilos?|kg)\\b").containsMatchIn(texto) -> WeightUnit.KG
    Regex("\\b(libras?|lb)\\b").containsMatchIn(texto) -> WeightUnit.LB
    else -> null
}

private fun startsWithNumber(texto: String): Boolean {
    val primero = texto.trim().split(" ").firstOrNull() ?: return false
    return DIGITS.matches(primero) || primero in NUMBER_WORDS
}

private fun extractReps(frase: String): Int? {
    fun primeroEn(texto: String): Int? = extractNumbers(texto).firstOrNull()?.toInt()
    fun ultimoEn(texto: String): Int? = extractNumbers(texto).lastOrNull()?.toInt()

    // "reps 12" / "repeticiones diez" / "repite ocho" (solo si el número va justo después)
    Regex("\\b(?:reps?|repeticiones|repeticion|repite|repetir)\\s+(.+)$").find(frase)?.let { m ->
        val resto = m.groupValues[1]
        if (startsWithNumber(resto)) primeroEn(resto)?.let { return it }
    }
    // "diez repeticiones" / "12 reps" / "ocho veces"
    Regex("(.+?)\\s+(?:reps?|repeticiones|repeticion|veces)\\b").find(frase)?.let { m ->
        ultimoEn(m.groupValues[1])?.let { return it }
    }
    // "peso 60 por 10"
    Regex("\\bpor\\s+(.+)$").find(frase)?.let { m ->
        val resto = m.groupValues[1]
        if (startsWithNumber(resto)) primeroEn(resto)?.let { return it }
    }
    // Cardio/movilidad: "veinte minutos" / "20 min" (nunca si habla de descanso)
    if (!Regex("\\bdescanso\\b").containsMatchIn(frase)) {
        Regex("(.+?)\\s+(?:minutos?|min)\\b").find(frase)?.let { m ->
            ultimoEn(m.groupValues[1])?.let { return it }
        }
    }
    return null
}
