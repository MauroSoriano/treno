package com.treno.app.data.nutrition

import com.treno.app.data.entity.FoodItemEntity
import com.treno.app.data.library.normalizeSearch
import com.treno.app.data.model.FuenteAlimento

/** Resultado de una búsqueda de alimentos (biblioteca local + caché + Open Food Facts). */
data class FoodSearchResult(
    val items: List<FoodItemEntity> = emptyList(),
    val fromNetwork: Boolean = false,
    /** Aviso para mostrar (sin conexión, fallo del servicio, sin resultados…). */
    val aviso: String? = null,
)

/** Nombre normalizado para búsquedas (sin tildes, minúsculas). */
fun normalizarAlimento(texto: String): String = normalizeSearch(texto)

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
): List<FoodItemEntity> {
    val q = normalizarAlimento(query)
    if (q.isBlank()) return emptyList()
    val tokens = q.split(Regex("\\s+")).filter { it.isNotBlank() }
    if (tokens.isEmpty()) return emptyList()
    data class Puntuado(val item: FoodItemEntity, val puntos: Int)

    val puntuados = items.mapNotNull { item ->
        val nombre = item.nombreNormalizado.ifBlank { normalizarAlimento(item.nombre) }
        if (!tokens.all { nombre.contains(it) }) return@mapNotNull null
        var puntos = when {
            nombre == q -> 100
            nombre.startsWith(q) -> 60
            nombre.contains(q) -> 40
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
            FuenteAlimento.OPEN_FOOD_FACTS -> 0
        }
        if (item.esFavorito) puntos += 50
        puntos += item.vecesUsado.coerceIn(0, 10) * 2
        Puntuado(item, puntos)
    }
    return puntuados
        .sortedWith(
            compareByDescending<Puntuado> { it.puntos }
                .thenBy { it.item.nombreNormalizado }
                .thenBy { it.item.nombre }
        )
        .map { it.item }
        .distinctBy { item ->
            if (!item.codigoBarras.isNullOrBlank()) "b:${item.codigoBarras}"
            else "${item.fuente.name}:${item.nombreNormalizado}:${item.pais.orEmpty()}"
        }
        .take(limit.coerceAtLeast(1))
}

/** kcal y macros para una cantidad en gramos (redondeo a 1 decimal en kcal y enteros en macros para mostrar). */
fun kcalForGrams(item: FoodItemEntity, gramos: Double): Double =
    if (gramos <= 0.0) 0.0 else item.kcal100 * gramos / item.porcionBaseGramos.coerceAtLeast(1.0)

/** Etiqueta corta de origen/detalle para mostrar en la lista de resultados. */
fun foodItemPaisLabel(item: FoodItemEntity): String = when {
    item.fuente == FuenteAlimento.OPEN_FOOD_FACTS -> item.pais?.let { nombrePais(it) } ?: "Open Food Facts"
    item.pais != null -> nombrePais(item.pais) ?: item.pais
    else -> "Básico"
}
