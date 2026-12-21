package com.treno.app.data.nutrition

import com.treno.app.data.entity.FoodItemEntity
import com.treno.app.data.library.normalizeSearch
import com.treno.app.data.model.FuenteAlimento

/** Resultado de una búsqueda de alimentos (biblioteca local + caché + Open Food Facts). */
data class FoodSearchResult(
    val items: List<FoodItemEntity> = emptyList(),
    val fromNetwork: Boolean = false,
    /** true si los resultados son valores aproximados de internet (USDA) para un plato desconocido. */
    val aproximado: Boolean = false,
    /** Aviso para mostrar (sin conexión, fallo del servicio, sin resultados…). */
    val aviso: String? = null,
)

/** Nombre normalizado para búsquedas (sin tildes, minúsculas). */
fun normalizarAlimento(texto: String): String = normalizeSearch(texto)

/** Alimento con su puntuación de relevancia para la búsqueda. */
data class ScoredFood(
    val item: FoodItemEntity,
    val puntos: Int,
    /** Calidad del emparejamiento del texto: 4 exacto, 3 empieza por, 2 contiene, 1 solo tokens. */
    val nivel: Int = 0,
)

/**
 * Busca y ordena alimentos por relevancia:
 * - Todos los términos de la búsqueda deben aparecer en el nombre normalizado.
 * - Se prioriza el país del usuario (los platos típicos de su país primero), después los
 *   básicos globales y por último los de otros países (que siguen visibles, p. ej. para
 *   distinguir «buñuelo colombiano» de «buñuelo mexicano»).
 * - Fuentes locales/propias antes que resultados de Open Food Facts, y favoritos/usados.
 */
fun rankFoods(
    items: List<FoodItemEntity>,
    query: String,
    pais: String?,
    limit: Int = 30,
): List<FoodItemEntity> = rankFoodsScored(items, query, pais, limit).map { it.item }

/** Igual que [rankFoods] pero conservando la puntuación (la usa el asistente para detectar ambigüedad). */
fun rankFoodsScored(
    items: List<FoodItemEntity>,
    query: String,
    pais: String?,
    limit: Int = 30,
): List<ScoredFood> {
    val q = normalizarAlimento(query)
    if (q.isBlank()) return emptyList()
    val tokens = q.split(Regex("\\s+")).filter { it.isNotBlank() }
    if (tokens.isEmpty()) return emptyList()

    val puntuados = items.mapNotNull { item ->
        val nombre = item.nombreNormalizado.ifBlank { normalizarAlimento(item.nombre) }
        if (!tokens.all { nombre.contains(it) }) return@mapNotNull null
        val nivel = when {
            nombre == q -> 4
            nombre.startsWith(q) -> 3
            nombre.contains(q) -> 2
            else -> 1
        }
        var puntos = when (nivel) {
            4 -> 100
            3 -> 60
            2 -> 40
            else -> 15
        }
        puntos += when {
            pais != null && item.pais == pais -> 50
            item.pais == null -> 18
            else -> 0
        }
        puntos += when (item.fuente) {
            FuenteAlimento.USUARIO -> 48
            FuenteAlimento.LOCAL -> 45
            FuenteAlimento.RECETA -> 40
            FuenteAlimento.USDA -> 15
            FuenteAlimento.OPEN_FOOD_FACTS -> 0
        }
        if (item.esFavorito) puntos += 50
        puntos += item.vecesUsado.coerceIn(0, 10) * 2
        ScoredFood(item, puntos, nivel)
    }
    return puntuados
        .sortedWith(
            compareByDescending<ScoredFood> { it.puntos }
                .thenBy { it.item.nombreNormalizado }
                .thenBy { it.item.nombre }
        )
        .distinctBy { scored ->
            val item = scored.item
            if (!item.codigoBarras.isNullOrBlank()) "b:${item.codigoBarras}"
            else "${item.fuente.name}:${item.nombreNormalizado}:${item.pais.orEmpty()}"
        }
        .take(limit.coerceAtLeast(1))
}

/** Sugerencias para el registro rápido: favoritos primero y después lo que se comió ayer. */
data class SugerenciasRegistroRapido(
    val favoritos: List<FoodItemEntity> = emptyList(),
    val loDeAyer: List<FoodItemEntity> = emptyList(),
) {
    val hayAlgo: Boolean get() = favoritos.isNotEmpty() || loDeAyer.isNotEmpty()
}

/**
 * Construye las sugerencias de registro rápido a partir de la biblioteca y de los
 * alimentos registrados ayer: favoritos (por uso y nombre) primero, luego lo de ayer
 * en el orden recibido (más reciente primero), sin duplicados dentro de cada grupo.
 */
fun sugerenciasRegistroRapido(
    foods: List<FoodItemEntity>,
    idsAyer: List<Long>,
    limit: Int = 6,
): SugerenciasRegistroRapido {
    val tope = limit.coerceAtLeast(1)
    val favoritos = foods.filter { it.esFavorito }
        .sortedWith(
            compareByDescending<FoodItemEntity> { it.vecesUsado }
                .thenByDescending { it.ultimoUsoMillis ?: 0L }
                .thenBy { it.nombreNormalizado }
        )
        .take(tope)
    val porId = foods.associateBy { it.id }
    val ayer = idsAyer.asSequence()
        .filter { it > 0L }
        .distinct()
        .mapNotNull { porId[it] }
        .take(tope)
        .toList()
    return SugerenciasRegistroRapido(favoritos = favoritos, loDeAyer = ayer)
}

/** kcal y macros para una cantidad en gramos (redondeo a 1 decimal en kcal y enteros en macros para mostrar). */
fun kcalForGrams(item: FoodItemEntity, gramos: Double): Double =
    if (gramos <= 0.0) 0.0 else item.kcal100 * gramos / item.porcionBaseGramos.coerceAtLeast(1.0)

/** Etiqueta corta de origen/detalle para mostrar en la lista de resultados. */
fun foodItemPaisLabel(item: FoodItemEntity): String = when {
    item.fuente == FuenteAlimento.OPEN_FOOD_FACTS -> item.pais?.let { nombrePais(it) } ?: "Open Food Facts"
    item.fuente == FuenteAlimento.USDA -> "Aprox. internet (USDA)"
    item.pais != null -> nombrePais(item.pais) ?: item.pais
    else -> "Básico"
}
