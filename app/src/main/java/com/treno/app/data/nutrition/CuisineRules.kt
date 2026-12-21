package com.treno.app.data.nutrition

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
