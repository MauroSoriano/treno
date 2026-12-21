package com.treno.app.data.nutrition

import com.treno.app.data.entity.MealPlanEntity

/** Gastronomía de una receta del recetario (o «Propia»/«Básica»). */
fun cocinaDeReceta(receta: Receta): String = when {
    receta.esPropia -> "Propia"
    receta.pais == "CO" -> "Colombiana"
    receta.pais == "MX" -> "Mexicana"
    receta.pais == "ES" -> "Española"
    receta.cocina.isNotBlank() -> receta.cocina.trim()
    else -> "Básica"
}

private val ORDEN_COCINAS = listOf(
    "Colombiana", "Mexicana", "Española", "Italiana", "India", "Peruana", "Argentina",
    "Griega", "Francesa", "Asiática", "Mediterránea", "Venezolana", "Internacional",
    "Propia", "Básica",
)

/** Gastronomías disponibles en el recetario, en orden estable (sin duplicados). */
fun cocinasPlanDisponibles(recetas: List<Receta>): List<String> {
    val presentes = recetas.map { cocinaDeReceta(it) }.toSet()
    val conocidas = ORDEN_COCINAS.filter { it in presentes }
    val extra = presentes.filter { it !in ORDEN_COCINAS }.sorted()
    return conocidas + extra
}

/** Recetas que pertenecen a una gastronomía concreta (sin filtrar aún por restricciones). */
fun recetasDeCocina(recetas: List<Receta>, cocina: String?): List<Receta> =
    if (cocina.isNullOrBlank()) recetas else recetas.filter { cocinaDeReceta(it) == cocina }

/** Decodifica el mapa de antojos por día guardado como «0=Mexicana;2=Italiana». */
fun parseAntojosPorDia(raw: String?): Map<Int, String> {
    if (raw.isNullOrBlank()) return emptyMap()
    val salida = LinkedHashMap<Int, String>()
    for (parte in raw.split(';')) {
        val i = parte.indexOf('=')
        if (i <= 0) continue
        val dia = parte.substring(0, i).trim().toIntOrNull()?.takeIf { it in 0..6 } ?: continue
        val cocina = parte.substring(i + 1).trim()
        if (cocina.isNotEmpty()) salida[dia] = cocina
    }
    return salida
}

/** Codifica el mapa de antojos por día; null si no hay ninguno. */
fun encodeAntojosPorDia(mapa: Map<Int, String>): String? =
    mapa.entries
        .filter { it.key in 0..6 && it.value.isNotBlank() }
        .sortedBy { it.key }
        .joinToString(";") { "${it.key}=${it.value.trim()}" }
        .takeIf { it.isNotBlank() }

/**
 * Gastronomía del día [dia] de un plan: primero el mapa de antojos por día; si el plan es
 * antiguo (sin mapa) se usa la columna `cocina` como antojo del día 0.
 */
fun MealPlanEntity.cocinaParaDia(dia: Int): String? {
    if (antojosPorDia.isNullOrBlank()) return if (dia == 0) cocina?.takeIf { it.isNotBlank() } else null
    return parseAntojosPorDia(antojosPorDia)[dia]?.takeIf { it.isNotBlank() }
}

/**
 * Reconoce una gastronomía en una frase escrita por el usuario («hoy quiero comida mexicana»,
 * «antojo de pasta italiana», «algo colombiano»…). Devuelve null si no reconoce ninguna.
 */
fun detectarCocina(texto: String): String? {
    val t = normalizarAlimento(texto)
    if (t.isBlank()) return null
    fun contiene(vararg claves: String): Boolean = claves.any { clave ->
        val k = normalizarAlimento(clave)
        t == k || t.contains(k)
    }
    return when {
        contiene("mexican", "mexico", "taco", "tamal", "pozole", "enchilada", "quesadilla", "mole", "chilaquil", "burrito", "sope", "tlacoyo", "sincronizada", "elote", "esquite") -> "Mexicana"
        contiene("venezolan", "pabellon") -> "Venezolana"
        contiene("colombian", "arepa", "ajiaco", "bandeja paisa", "sancocho", "sudado", "calentado", "changua") -> "Colombiana"
        contiene("espanol", "espana", "paella", "tapas", "croqueta", "pulpo", "fabada", "gazpacho", "salmorejo", "tortilla de patatas", "crema catalana") -> "Española"
        contiene("italian", "pasta", "espagueti", "risotto", "lasana", "pizza") -> "Italiana"
        contiene("india", "indio", "curry", "dal de lentejas") -> "India"
        contiene("peruan", "ceviche", "lomo saltado", "causa") -> "Peruana"
        contiene("argent", "milanesa", "asado") -> "Argentina"
        contiene("grieg", "tzatziki", "moussaka", "ensalada griega") -> "Griega"
        contiene("frances", "francia", "ratatouille", "omelette", "quiche") -> "Francesa"
        contiene("asiatic", "asiatica", "china", "chino", "japon", "japones", "tailand", "wok", "sushi", "ramen") -> "Asiática"
        contiene("mediterran") -> "Mediterránea"
        contiene("internacional") -> "Internacional"
        contiene("basica", "basico") -> "Básica"
        contiene("propia", "mis recetas", "mi receta") -> "Propia"
        else -> null
    }
}
