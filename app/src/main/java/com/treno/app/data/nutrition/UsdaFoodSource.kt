package com.treno.app.data.nutrition

import com.treno.app.data.entity.FoodItemEntity
import com.treno.app.data.model.FuenteAlimento
import java.net.URLEncoder
import kotlin.math.roundToInt
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject

/** Fuente de valores aproximados por internet para platos que no están en la biblioteca. */
interface ApproxFoodSource {
    suspend fun search(dish: String, limit: Int = 4): List<FoodItemEntity> = emptyList()
}

/**
 * Consulta los platos que no están en la biblioteca/recetario ni en Open Food Facts en
 * **USDA FoodData Central** (datos abiertos, sin clave propia con `DEMO_KEY`) para ofrecer
 * un valor aproximado. Solo se envía el nombre del plato, nunca datos del usuario.
 */
class UsdaFoodSource(
    private val httpGet: (String) -> String = ::httpGetDefault,
    private val nowMillis: () -> Long = { System.currentTimeMillis() },
) : ApproxFoodSource {
    override suspend fun search(dish: String, limit: Int): List<FoodItemEntity> =
        withContext(Dispatchers.IO) {
            val texto = dish.trim()
            if (texto.length < 2) return@withContext emptyList()
            val body = httpGet(usdaSearchUrl(texto, limit))
            parseUsdaFoods(body, texto, nowMillis(), limit)
        }
}

/** URL de búsqueda de alimentos de USDA FoodData Central (DEMO_KEY para uso moderado). */
internal fun usdaSearchUrl(dish: String, limit: Int = 4, apiKey: String = "DEMO_KEY"): String {
    val q = URLEncoder.encode(dish.trim(), "UTF-8")
    val key = URLEncoder.encode(apiKey, "UTF-8")
    val n = limit.coerceIn(1, 20)
    return "https://api.nal.usda.gov/fdc/v1/foods/search?api_key=$key&query=$q&pageSize=$n" +
        "&dataType=Foundation,SR%20Legacy,Branded"
}

private val PALABRAS_SIN_APORTE = setOf(
    "de", "del", "con", "al", "a", "en", "el", "la", "los", "las", "y", "o", "u", "un", "una", "para",
)

private fun tokensAproximados(texto: String): List<String> =
    normalizarAlimento(texto).split(Regex("[^a-z0-9]+"))
        .filter { it.length >= 2 && it !in PALABRAS_SIN_APORTE }
        .distinct()

private fun capitalizarPlato(texto: String): String =
    texto.trim().replaceFirstChar { if (it.isLowerCase()) it.titlecase(java.util.Locale.forLanguageTag("es-ES")) else it.toString() }

private fun descripcionLegible(descripcion: String): String {
    val limpia = descripcion.trim().lowercase(java.util.Locale.forLanguageTag("es-ES"))
    return limpia.replaceFirstChar { if (it.isLowerCase()) it.titlecase(java.util.Locale.forLanguageTag("es-ES")) else it.toString() }
}

private fun nutrienteDe(food: JSONObject, ids: Set<Int>, numeros: Set<String>): Double? {
    val lista = food.optJSONArray("foodNutrients") ?: return null
    for (i in 0 until lista.length()) {
        val n = lista.optJSONObject(i) ?: continue
        val id = n.optInt("nutrientId", -1)
        val numero = n.optString("nutrientNumber").trim()
        if (id in ids || numero in numeros) {
            val v = n.optDouble("value", Double.NaN)
            if (v.isFinite()) return v
        }
    }
    return null
}

private fun r1(value: Double): Double = (value * 10.0).roundToInt() / 10.0

/**
 * Convierte la respuesta de búsqueda de USDA FoodData Central en alimentos aproximados.
 * Descarta resultados sin calorías válidas o sin relación con el plato buscado (al menos
 * una palabra significativa del plato debe aparecer en la descripción). El nombre del
 * alimento incluye el plato pedido para que aparezca en los resultados y sea reutilizable
 * sin conexión desde la caché local.
 */
internal fun parseUsdaFoods(
    json: String,
    consulta: String,
    nowMillis: Long,
    limit: Int = 4,
): List<FoodItemEntity> {
    val root = runCatching { JSONObject(json) }.getOrNull() ?: return emptyList()
    val foods = root.optJSONArray("foods") ?: return emptyList()
    val consultaTokens = tokensAproximados(consulta)
    val consultaLimpia = consulta.trim().take(40)
    if (consultaLimpia.isBlank()) return emptyList()
    data class Candidato(val item: FoodItemEntity, val puntos: Int, val orden: Int)

    val salida = mutableListOf<Candidato>()
    for (i in 0 until foods.length()) {
        val f = foods.optJSONObject(i) ?: continue
        val descripcion = f.optString("description").trim()
        if (descripcion.isBlank()) continue
        val marca = f.optString("brandName").trim().ifBlank { f.optString("brandOwner").trim() }
        val normDesc = normalizarAlimento("$descripcion $marca")
        val coincidencias = consultaTokens.count { normDesc.contains(it) }
        if (consultaTokens.isNotEmpty() && coincidencias == 0) continue
        val kcal = nutrienteDe(f, setOf(1008), setOf("208")) ?: continue
        if (!kcal.isFinite() || kcal <= 0.0 || kcal > 900.0) continue
        val prote = (nutrienteDe(f, setOf(1003), setOf("203")) ?: 0.0).coerceIn(0.0, 100.0)
        val carb = (nutrienteDe(f, setOf(1005), setOf("205")) ?: 0.0).coerceIn(0.0, 100.0)
        val grasa = (nutrienteDe(f, setOf(1004), setOf("204")) ?: 0.0).coerceIn(0.0, 100.0)
        val fibra = (nutrienteDe(f, setOf(1079), setOf("291")) ?: 0.0).coerceIn(0.0, 100.0)
        val tipo = f.optString("dataType")
        val puntos = coincidencias * 10 + (if (tipo == "SR Legacy" || tipo == "Foundation") 3 else 0)
        val descCorta = descripcionLegible(descripcion).take(55)
        val nombre = "$consultaLimpia (aprox. ${descCorta}${if (marca.isNotBlank()) " · $marca" else ""})".take(100)
        salida += Candidato(
            item = FoodItemEntity(
                nombre = nombre,
                nombreNormalizado = normalizarAlimento(nombre),
                pais = null,
                fuente = FuenteAlimento.USDA,
                porcionBaseGramos = 100.0,
                kcal100 = r1(kcal),
                prote100 = r1(prote),
                carb100 = r1(carb),
                grasa100 = r1(grasa),
                fibra100 = r1(fibra),
                actualizadoMillis = nowMillis,
            ),
            puntos = puntos,
            orden = i,
        )
    }
    return salida
        .sortedWith(compareByDescending<Candidato> { it.puntos }.thenBy { it.orden })
        .map { it.item }
        .distinctBy { it.nombreNormalizado }
        .take(limit.coerceIn(1, 20))
}
