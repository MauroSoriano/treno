package com.treno.app.data.nutrition

import com.treno.app.data.library.normalizeSearch
import com.treno.app.data.model.TipoComida
import java.util.Locale

/** Tamaño casero de una porción (se aplica como factor sobre la unidad habitual o 100 g). */
enum class TamanoPorcion(val label: String, val factor: Double) {
    PEQUENO("Pequeña", 0.7),
    MEDIANO("Mediana", 1.0),
    GRANDE("Grande", 1.4),
}

/**
 * Alimento detectado en una frase escrita o dictada.
 * - [cantidad] nula (y sin [tamano]) significa que falta la porción.
 * - [unidad] nula con cantidad significa unidades/piezas («dos arepas»).
 * - [unidad] `"g"` o `"ml"` son gramos/mililitros exactos.
 * - Otras unidades: `taza`, `vaso`, `cucharada`, `cucharadita`, `rebanada`, `loncha`,
 *   `plato`, `porcion`, `lata`, `cuenco`, `botella`, `punado`, `pieza`, `unidad`.
 */
data class ParsedFood(
    val textoOriginal: String,
    val nombre: String,
    val cantidad: Double?,
    val unidad: String?,
    val tamano: TamanoPorcion?,
)

/** Resultado de interpretar una frase completa: tipo de comida detectado y alimentos. */
data class ParsedMealPhrase(
    val original: String,
    val tipoComida: TipoComida?,
    val alimentos: List<ParsedFood>,
    val textoLimpio: String,
)

private val NUMEROS: Map<String, Double> = mapOf(
    "un" to 1.0, "uno" to 1.0, "una" to 1.0,
    "dos" to 2.0, "tres" to 3.0, "cuatro" to 4.0, "cinco" to 5.0,
    "seis" to 6.0, "siete" to 7.0, "ocho" to 8.0, "nueve" to 9.0, "diez" to 10.0,
    "once" to 11.0, "doce" to 12.0, "trece" to 13.0, "catorce" to 14.0, "quince" to 15.0,
    "dieciseis" to 16.0, "diecisiete" to 17.0, "dieciocho" to 18.0, "diecinueve" to 19.0,
    "veinte" to 20.0, "veintiun" to 21.0, "veintiuno" to 21.0, "veintiuna" to 21.0,
    "veintidos" to 22.0, "veintitres" to 23.0, "veinticuatro" to 24.0, "veinticinco" to 25.0,
    "veintiseis" to 26.0, "veintisiete" to 27.0, "veintiocho" to 28.0, "veintinueve" to 29.0,
    "treinta" to 30.0, "cuarenta" to 40.0, "cincuenta" to 50.0, "sesenta" to 60.0,
    "setenta" to 70.0, "ochenta" to 80.0, "noventa" to 90.0,
    "cien" to 100.0, "ciento" to 100.0,
    "doscientos" to 200.0, "doscientas" to 200.0,
    "trescientos" to 300.0, "trescientas" to 300.0,
    "cuatrocientos" to 400.0, "cuatrocientas" to 400.0,
    "quinientos" to 500.0, "quinientas" to 500.0,
    "medio" to 0.5, "media" to 0.5, "cuarto" to 0.25, "cuarta" to 0.25,
)

/** Palabra de unidad → unidad canónica del parser. */
private val UNIDADES: Map<String, String> = mapOf(
    "g" to "g", "gr" to "g", "grs" to "g", "gramo" to "g", "gramos" to "g",
    "kg" to "kg", "kilo" to "kg", "kilos" to "kg", "kilogramo" to "kg", "kilogramos" to "kg",
    "ml" to "ml", "cc" to "ml", "mililitro" to "ml", "mililitros" to "ml",
    "l" to "l", "litro" to "l", "litros" to "l",
    "taza" to "taza", "tazas" to "taza",
    "vaso" to "vaso", "vasos" to "vaso",
    "cucharada" to "cucharada", "cucharadas" to "cucharada", "cda" to "cucharada", "cdas" to "cucharada",
    "cucharadita" to "cucharadita", "cucharaditas" to "cucharadita", "cdta" to "cucharadita", "cdtas" to "cucharadita",
    "rebanada" to "rebanada", "rebanadas" to "rebanada", "tajada" to "rebanada", "tajadas" to "rebanada",
    "rodaja" to "rebanada", "rodajas" to "rebanada",
    "loncha" to "loncha", "lonchas" to "loncha",
    "plato" to "plato", "platos" to "plato",
    "porcion" to "porcion", "porciones" to "porcion", "racion" to "porcion", "raciones" to "porcion",
    "lata" to "lata", "latas" to "lata",
    "cuenco" to "cuenco", "cuencos" to "cuenco",
    "botella" to "botella", "botellas" to "botella",
    "punado" to "punado", "punados" to "punado",
    "pieza" to "pieza", "piezas" to "pieza",
    "unidad" to "unidad", "unidades" to "unidad",
    "docena" to "docena", "docenas" to "docena",
)

/** Palabras de relleno al principio de un fragmento («comí…», «para…», «unos…»). */
private val RELLENOS_INICIO: Set<String> = setOf(
    "comi", "comido", "tome", "tomado", "bebi", "bebido",
    "desayune", "desayunado", "almorce", "almorzado", "cene", "cenado",
    "merende", "merendado", "meriendo",
    "me", "he", "acabo", "acabe", "de", "del", "hoy", "solo", "solamente",
    "tambien", "ademas", "luego", "despues", "aparte",
    "aprox", "aproximadamente", "como", "sobre", "cerca", "unos", "unas",
)

private val TAMANOS: Map<String, TamanoPorcion> = mapOf(
    "pequeno" to TamanoPorcion.PEQUENO, "pequena" to TamanoPorcion.PEQUENO,
    "pequenito" to TamanoPorcion.PEQUENO, "pequenita" to TamanoPorcion.PEQUENO,
    "chico" to TamanoPorcion.PEQUENO, "chica" to TamanoPorcion.PEQUENO, "mini" to TamanoPorcion.PEQUENO,
    "mediano" to TamanoPorcion.MEDIANO, "mediana" to TamanoPorcion.MEDIANO,
    "grande" to TamanoPorcion.GRANDE, "grandes" to TamanoPorcion.GRANDE,
    "grandote" to TamanoPorcion.GRANDE, "grandota" to TamanoPorcion.GRANDE, "xl" to TamanoPorcion.GRANDE,
)

private val PALABRAS_SIN_ALIMENTO: Set<String> = setOf(
    "y", "e", "o", "con", "de", "del", "al", "a", "mas", "ademas", "tambien",
    "para", "el", "la", "mi", "lo", "que", "por", "favor", "gracias", "nada",
)

private val CONECTORES_LISTA = Regex("\\s*,\\s*|\\s+y\\s+|\\s+e\\s+(?=[ih])|\\s+mas\\s+|\\s+ademas\\s+|\\s+tambien\\s+")

/** Normaliza una frase en español: minúsculas, sin tildes, números de fracción a decimal. */
fun normalizarFrase(texto: String): String {
    var s = normalizeSearch(texto)
    if (s.isBlank()) return ""
    s = s.replace("½", " 0.5 ").replace("¼", " 0.25 ").replace("¾", " 0.75 ")
        .replace("⅓", " 0.33 ").replace("⅔", " 0.66 ")
    // Coma decimal: 1,5 → 1.5 (solo entre dígitos)
    s = s.replace(Regex("(\\d),(\\d)"), "$1.$2")
    // Fracciones 1/2 → 0.5
    s = s.replace(Regex("(\\d+)\\s*/\\s*(\\d+)")) { m ->
        val a = m.groupValues[1].toDoubleOrNull()
        val b = m.groupValues[2].toDoubleOrNull()
        if (a != null && b != null && b != 0.0) String.format(Locale.ROOT, "%.2f", a / b) else m.value
    }
    // Separadores y signos que no son decimales
    s = s.replace(Regex("[;:+]"), " , ")
    val tokens = s.split(Regex("\\s+")).map { limpiarToken(it) }.filter { it.isNotBlank() }
    return tokens.joinToString(" ").trim()
}

private fun limpiarToken(token: String): String {
    if (token.toDoubleOrNull() != null) return token
    return token.trim('.', ',', ';', ':', '!', '?', '¡', '¿', '"', '(', ')', '…')
}

private fun cantidadDeToken(token: String): Double? {
    val numero = token.toDoubleOrNull()
    if (numero != null) return numero.takeIf { it.isFinite() && it > 0.0 }
    return NUMEROS[token]
}

/** Detecta el tipo de comida por palabras clave y las quita del texto. */
private fun detectarComida(texto: String): Pair<TipoComida?, String> {
    var trabajo = texto
    val grupos = listOf(
        TipoComida.DESAYUNO to listOf("desayuno", "desayune", "desayuna", "desayunar", "desayunando", "desayunamos"),
        TipoComida.ALMUERZO to listOf("almuerzo", "almorce", "almuerza", "almorzar", "almorzando", "almorzamos"),
        TipoComida.CENA to listOf("cena", "cene", "ceno", "cenar", "cenando", "cenamos"),
        TipoComida.SNACK to listOf("snack", "snacks", "merienda", "merende", "meriendo", "merendar", "picoteo", "tentempie"),
    )
    for ((comida, palabras) in grupos) {
        val alternancia = palabras.joinToString("|")
        val regex = Regex("\\b($alternancia)\\b")
        if (!regex.containsMatchIn(trabajo)) continue
        // Primero frases con preposición: «para el desayuno», «de cena», «en el almuerzo»…
        trabajo = trabajo.replace(
            Regex("\\b(para|en|de|del|al|como|mi|el|la)\\s+(el\\s+|la\\s+|mi\\s+|un\\s+|una\\s+)?($alternancia)\\b"),
            " ",
        )
        trabajo = regex.replace(trabajo, " ")
        return comida to trabajo
    }
    return null to trabajo
}

/**
 * Parsea un fragmento suelto («dos arepas con queso», «200 g de arroz», «mediana»,
 * «200 g»). Devuelve null si no hay ni cantidad ni nombre. [nombre] puede quedar vacío
 * cuando la respuesta es solo una porción («200 g», «mediana»).
 */
fun parsearFragmento(texto: String, original: String? = null): ParsedFood? {
    val norm = normalizarFrase(texto)
    if (norm.isBlank()) return null
    val tokens = norm.split(" ").filter { it.isNotBlank() }
    var i = 0
    while (i < tokens.size && tokens[i] in RELLENOS_INICIO) i++
    if (i >= tokens.size) return null
    val textoChunk = (original ?: norm).trim().trim(',').trim()
    var cantidad: Double? = null
    var unidad: String? = null
    var tamano: TamanoPorcion? = null

    // «un poco de arroz» → sin cantidad (se preguntará la porción)
    if (tokens[i] == "un" && i + 1 < tokens.size && tokens[i + 1] in setOf("poco", "poquito", "pizca")) {
        i += 2
        if (i < tokens.size && tokens[i] == "de") i++
        return construirFragmento(tokens, i, textoChunk, null, null, null)
    }
    // «un par de arepas» → 2
    if (tokens[i] == "un" && i + 1 < tokens.size && tokens[i + 1] == "par") {
        cantidad = 2.0
        i += 2
        if (i < tokens.size && tokens[i] == "de") i++
    } else {
        val q = cantidadDeToken(tokens[i])
        if (q != null) {
            cantidad = q
            i++
        }
    }
    // Unidad (si ya hay cantidad o si el fragmento empieza por una medida casera: «taza de arroz»)
    if (i < tokens.size) {
        val u = UNIDADES[tokens[i]]
        if (u != null) {
            when (u) {
                "kg" -> { cantidad = (cantidad ?: 1.0) * 1000.0; unidad = "g"; i++ }
                "l" -> { cantidad = (cantidad ?: 1.0) * 1000.0; unidad = "ml"; i++ }
                "docena" -> { cantidad = (cantidad ?: 1.0) * 12.0; i++ }
                else -> { if (cantidad == null) cantidad = 1.0; unidad = u; i++ }
            }
        }
    }
    return construirFragmento(tokens, i, textoChunk, cantidad, unidad, tamano)
}

private fun construirFragmento(
    tokens: List<String>,
    desde: Int,
    textoChunk: String,
    cantidadInicial: Double?,
    unidad: String?,
    tamanoInicial: TamanoPorcion?,
): ParsedFood? {
    val resto = tokens.subList(desde.coerceAtMost(tokens.size), tokens.size).toMutableList()
    while (resto.isNotEmpty() && resto.first() in setOf("de", "del")) resto.removeAt(0)
    var tamano = tamanoInicial
    val nombres = mutableListOf<String>()
    for (t in resto) {
        val sz = TAMANOS[t]
        if (sz != null) tamano = sz else if (t.isNotBlank()) nombres += t
    }
    val nombre = nombres.joinToString(" ").trim()
    var cantidad = cantidadInicial
    if (cantidad == null && tamano != null) cantidad = 1.0
    if (nombre.isBlank() && cantidad == null) return null
    return ParsedFood(
        textoOriginal = textoChunk,
        nombre = nombre,
        cantidad = cantidad,
        unidad = unidad,
        tamano = tamano,
    )
}

/**
 * Interpreta una frase de comida («Almuerzo: dos empanadas de carne y una limonada»,
 * «desayuné dos huevos revueltos con una arepa y café», «200 g de arroz con pollo»).
 * No usa base de datos: la resolución de alimentos se hace después.
 */
fun parseMealPhrase(input: String, hora: Int? = null): ParsedMealPhrase? {
    val norm = normalizarFrase(input)
    if (norm.isBlank()) return null
    val (tipo, sinComida) = detectarComida(norm)
    val limpio = sinComida.replace(Regex("\\s+"), " ").trim().trim(',').trim()
    if (limpio.isBlank()) {
        return ParsedMealPhrase(original = input.trim(), tipoComida = tipo, alimentos = emptyList(), textoLimpio = limpio)
    }
    val partes = limpio.split(CONECTORES_LISTA).map { it.trim() }.filter { it.isNotBlank() }
    val alimentos = partes.mapNotNull { parte ->
        if (parte in PALABRAS_SIN_ALIMENTO) return@mapNotNull null
        val pf = parsearFragmento(parte, original = parte)
        if (pf == null || pf.nombre.isBlank()) null else pf
    }
    return ParsedMealPhrase(
        original = input.trim(),
        tipoComida = tipo,
        alimentos = alimentos,
        textoLimpio = limpio,
    )
}
