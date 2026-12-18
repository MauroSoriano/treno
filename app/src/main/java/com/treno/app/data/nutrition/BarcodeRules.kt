package com.treno.app.data.nutrition

import com.treno.app.data.entity.FoodItemEntity

/** Resultado de buscar un producto por su código de barras (caché local u Open Food Facts). */
data class BarcodeLookupResult(
    val food: FoodItemEntity? = null,
    val fromCache: Boolean = false,
    val aviso: String? = null,
)

/**
 * Normaliza un código de barras escrito o leído: quita espacios y guiones y exige solo
 * dígitos con longitud de EAN-8, UPC-A/EAN-13 o GTIN-14 (8–14). Devuelve null si no es válido.
 */
fun normalizarCodigoBarras(texto: String): String? {
    val limpio = texto.trim().replace(" ", "").replace("-", "").replace("\u00A0", "")
    if (limpio.length !in 8..14 || limpio.any { !it.isDigit() }) return null
    return limpio
}
