package com.treno.app.data.nutrition

import com.treno.app.data.entity.FoodItemEntity
import com.treno.app.data.model.FuenteAlimento
import java.io.IOException
import java.net.HttpURLConnection
import java.net.URL
import java.net.URLEncoder
import kotlin.math.round
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject

/** Fuente remota de alimentos (se puede sustituir por otro proveedor sin tocar la UI). */
interface FoodDataSource {
    suspend fun search(query: String, pais: String?, limit: Int = 20): List<FoodItemEntity>

    /** Busca un producto por código de barras; null si no existe o no tiene datos válidos. */
    suspend fun lookupBarcode(barcode: String): FoodItemEntity? = null
}

/** Códigos ISO-2 → etiqueta de país de Open Food Facts (en inglés, minúsculas). */
internal val OFF_COUNTRY_TAGS: Map<String, String> = mapOf(
    "CO" to "colombia",
    "MX" to "mexico",
    "ES" to "spain",
    "AR" to "argentina",
    "PE" to "peru",
    "CL" to "chile",
    "EC" to "ecuador",
    "VE" to "venezuela",
    "GT" to "guatemala",
    "CU" to "cuba",
    "BO" to "bolivia",
    "DO" to "dominican-republic",
    "HN" to "honduras",
    "PY" to "paraguay",
    "SV" to "el-salvador",
    "NI" to "nicaragua",
    "CR" to "costa-rica",
    "PA" to "panama",
    "UY" to "uruguay",
    "PR" to "puerto-rico",
    "GQ" to "equatorial-guinea",
)

/**
 * Cliente de Open Food Facts (datos abiertos ODbL, sin API key):
 * - Busca primero limitando al país del perfil si se conoce la etiqueta; si no hay
 *   resultados (o el filtro falla) reintenta en el catálogo mundial.
 * - Solo se envía el texto buscado (y el país como filtro), nunca datos del usuario.
 */
class OpenFoodFactsSource(
    private val httpGet: (String) -> String = ::httpGetDefault,
    private val nowMillis: () -> Long = { System.currentTimeMillis() },
) : FoodDataSource {
    override suspend fun search(query: String, pais: String?, limit: Int): List<FoodItemEntity> =
        withContext(Dispatchers.IO) {
            val texto = query.trim()
            if (texto.length < 2) return@withContext emptyList()
            // Búsqueda nueva de Open Food Facts (rápida y estable); si falla, búsqueda clásica.
            try {
                val body = httpGet(searchUrl(texto, limit))
                val items = parseOpenFoodFactsProducts(body, pais = null, nowMillis = nowMillis(), limit = limit)
                if (items.isNotEmpty()) return@withContext items
            } catch (_: Exception) {
                // Se intenta la búsqueda clásica antes de rendirse.
            }
            try {
                val body = httpGet(legacySearchUrl(texto, limit))
                parseOpenFoodFactsProducts(body, pais = null, nowMillis = nowMillis(), limit = limit)
            } catch (e: Exception) {
                throw e
            }
        }

    override suspend fun lookupBarcode(barcode: String): FoodItemEntity? = withContext(Dispatchers.IO) {
        val codigo = normalizarCodigoBarras(barcode) ?: return@withContext null
        val body = httpGet(productUrl(codigo))
        parseOpenFoodFactsBarcode(body, nowMillis = nowMillis())
    }
}

/** URL del producto por código de barras en la API v2 de Open Food Facts (solo se envía el código). */
internal fun productUrl(barcode: String): String =
    "https://world.openfoodfacts.org/api/v2/product/${normalizarCodigoBarras(barcode) ?: barcode}?fields=$OFF_FIELDS"

/**
 * Interpreta la respuesta de «producto por código de barras» de Open Food Facts. Acepta
 * la respuesta v2 (`status` + `product`) y devuelve null si el producto no existe o no
 * tiene calorías válidas por 100 g/ml.
 */
internal fun parseOpenFoodFactsBarcode(
    json: String,
    nowMillis: Long,
    limit: Int = 1,
): FoodItemEntity? {
    val root = runCatching { JSONObject(json) }.getOrNull() ?: return null
    if (root.has("status") && root.optInt("status", 0) != 1) return null
    val product = root.optJSONObject("product") ?: return null
    // La respuesta v2 puede traer el código en la raíz y no dentro de `product`.
    val code = root.optString("code").trim().ifBlank { product.optString("code").trim() }
    val copia = JSONObject(product.toString())
    if (copia.optString("code").isBlank() && code.isNotBlank()) copia.put("code", code)
    val wrapper = JSONObject().put("products", JSONArray().put(copia))
    return parseOpenFoodFactsProducts(wrapper.toString(), pais = null, nowMillis = nowMillis, limit = limit).firstOrNull()
}

/**
 * Búsqueda actual de Open Food Facts (search.openfoodfacts.org): solo recibe el texto
 * buscado; el país se aplica en el teléfono para priorizar platos locales.
 */
internal fun searchUrl(query: String, limit: Int): String {
    val q = URLEncoder.encode(query, "UTF-8")
    val fields = OFF_FIELDS
    return "https://search.openfoodfacts.org/search?q=$q&page_size=${limit.coerceIn(1, 50)}&fields=$fields"
}

/** Búsqueda clásica de respaldo (cgi/search.pl) por si la nueva no responde. */
internal fun legacySearchUrl(query: String, limit: Int): String {
    val q = URLEncoder.encode(query, "UTF-8")
    return "https://world.openfoodfacts.org/cgi/search.pl?search_terms=$q&search_simple=1" +
        "&action=process&json=1&page_size=${limit.coerceIn(1, 50)}&lc=es&fields=$OFF_FIELDS"
}

private const val OFF_FIELDS =
    "code,product_name,product_name_es,generic_name,generic_name_es,brands,nutriments," +
        "serving_quantity,countries_tags,image_front_small_url"

internal fun httpGetDefault(url: String): String {
    val connection = (URL(url).openConnection() as HttpURLConnection).apply {
        requestMethod = "GET"
        connectTimeout = 8_000
        readTimeout = 14_000
        setRequestProperty("Accept", "application/json")
        setRequestProperty("User-Agent", "Treno/1.0 (Android; app de fitness offline)")
    }
    try {
        val code = connection.responseCode
        if (code !in 200..299) throw IOException("Open Food Facts respondió HTTP $code")
        return connection.inputStream.bufferedReader(Charsets.UTF_8).use { it.readText() }
    } finally {
        connection.disconnect()
    }
}

private fun r1(value: Double): Double = round(value * 10.0) / 10.0

private fun JSONObject.numberOrNull(key: String): Double? {
    if (!has(key) || isNull(key)) return null
    val value = optDouble(key, Double.NaN)
    return value.takeIf { it.isFinite() }
}

private fun JSONObject.macro(key: String): Double =
    (numberOrNull(key) ?: 0.0).coerceIn(0.0, 100.0)

/**
 * Convierte la respuesta de búsqueda de Open Food Facts en alimentos para Treno.
 * Descarta productos sin nombre o sin calorías válidas (0 < kcal ≤ 900 por 100 g).
 */
internal fun parseOpenFoodFactsProducts(
    json: String,
    pais: String?,
    nowMillis: Long,
    limit: Int = 20,
): List<FoodItemEntity> {
    val root = runCatching { JSONObject(json) }.getOrNull() ?: return emptyList()
    // La búsqueda nueva devuelve "hits"; la clásica devuelve "products".
    val products = root.optJSONArray("hits") ?: root.optJSONArray("products") ?: return emptyList()
    val salida = mutableListOf<FoodItemEntity>()
    for (i in 0 until products.length()) {
        val p = products.optJSONObject(i) ?: continue
        val nombreBase = sequenceOf(
            p.optString("product_name_es"),
            p.optString("product_name"),
            p.optString("generic_name_es"),
            p.optString("generic_name"),
        ).map { it.trim() }.firstOrNull { it.isNotBlank() } ?: continue
        val marca = brandName(p)
        val nombre = if (marca.isNotBlank() && !normalizarAlimento(nombreBase).contains(normalizarAlimento(marca))) {
            "$nombreBase ($marca)".take(100)
        } else {
            nombreBase.take(100)
        }
        val nutr = p.optJSONObject("nutriments") ?: continue
        val kcal = when {
            nutr.numberOrNull("energy-kcal_100g") != null -> nutr.numberOrNull("energy-kcal_100g")!!
            nutr.numberOrNull("energy-kj_100g") != null -> nutr.numberOrNull("energy-kj_100g")!! / 4.184
            nutr.numberOrNull("energy_100g") != null -> nutr.numberOrNull("energy_100g")!! / 4.184
            else -> Double.NaN
        }
        if (!kcal.isFinite() || kcal <= 0.0 || kcal > 900.0) continue
        val prote = nutr.macro("proteins_100g")
        val carb = nutr.macro("carbohydrates_100g")
        val grasa = nutr.macro("fat_100g")
        val fibra = nutr.macro("fiber_100g")
        val azucares = nutr.numberOrNull("sugars_100g")?.coerceIn(0.0, 100.0)
        val sodioMg = nutr.numberOrNull("sodium_100g")?.let { (it * 1000.0).coerceAtLeast(0.0) }
        val porcion = p.optString("serving_quantity").trim().toDoubleOrNull()?.takeIf { it in 1.0..2000.0 }
        val codigo = p.optString("code").trim().takeIf { it.isNotBlank() }
        val imagen = p.optString("image_front_small_url").trim().takeIf { it.startsWith("http") }
        salida += FoodItemEntity(
            nombre = nombre,
            nombreNormalizado = normalizarAlimento(nombre),
            pais = pais,
            fuente = FuenteAlimento.OPEN_FOOD_FACTS,
            codigoBarras = codigo,
            porcionBaseGramos = 100.0,
            kcal100 = r1(kcal),
            prote100 = r1(prote),
            carb100 = r1(carb),
            grasa100 = r1(grasa),
            fibra100 = r1(fibra),
            azucares100 = azucares?.let { r1(it) },
            sodio100Mg = sodioMg?.let { r1(it) },
            unidadHabitual = if (porcion != null) "porción" else null,
            gramosPorUnidad = porcion?.let { r1(it) },
            imagenUrl = imagen,
            actualizadoMillis = nowMillis,
        )
    }
    return salida
        .distinctBy { if (!it.codigoBarras.isNullOrBlank()) "b:${it.codigoBarras}" else it.nombreNormalizado }
        .take(limit.coerceAtLeast(1))
}

/** Marca del producto: texto en la búsqueda clásica o array (ignorando etiquetas con ":") en la nueva. */
private fun brandName(p: JSONObject): String {
    val raw = p.opt("brands")
    return when (raw) {
        is JSONArray -> (0 until raw.length())
            .map { raw.optString(it).trim() }
            .firstOrNull { it.isNotBlank() && !it.contains(":") }
            .orEmpty()
        is String -> raw.substringBefore(",").trim()
        else -> ""
    }
}
