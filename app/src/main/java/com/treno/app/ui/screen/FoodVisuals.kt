package com.treno.app.ui.screen

import androidx.annotation.DrawableRes
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.treno.app.R
import com.treno.app.data.nutrition.normalizarAlimento
import com.treno.app.ui.theme.TrenoBorder

/** Foto local (Wikimedia Commons / Openverse, ver docs/CREDITS_IMAGENES.md) a partir de su clave. */
@DrawableRes
fun imagenDeClave(clave: String): Int = when (clave) {
    "food_aceite" -> R.drawable.food_aceite
    "food_ajiaco" -> R.drawable.food_ajiaco
    "food_arepa" -> R.drawable.food_arepa
    "food_arroz_pollo" -> R.drawable.food_arroz_pollo
    "food_avena" -> R.drawable.food_avena
    "food_bandeja_paisa" -> R.drawable.food_bandeja_paisa
    "food_bunuelo" -> R.drawable.food_bunuelo
    "food_cafe" -> R.drawable.food_cafe
    "food_chilaquiles" -> R.drawable.food_chilaquiles
    "food_churros" -> R.drawable.food_churros
    "food_empanada" -> R.drawable.food_empanada
    "food_ensalada" -> R.drawable.food_ensalada
    "food_flan" -> R.drawable.food_flan
    "food_fruta" -> R.drawable.food_fruta
    "food_gazpacho" -> R.drawable.food_gazpacho
    "food_guacamole" -> R.drawable.food_guacamole
    "food_huevo" -> R.drawable.food_huevo
    "food_huevos_pericos" -> R.drawable.food_huevos_pericos
    "food_huevos_rancheros" -> R.drawable.food_huevos_rancheros
    "food_lacteo" -> R.drawable.food_lacteo
    "food_lentejas" -> R.drawable.food_lentejas
    "food_paella" -> R.drawable.food_paella
    "food_pan" -> R.drawable.food_pan
    "food_pasta" -> R.drawable.food_pasta
    "food_pescado" -> R.drawable.food_pescado
    "food_pisto" -> R.drawable.food_pisto
    "food_platano" -> R.drawable.food_platano
    "food_pollo" -> R.drawable.food_pollo
    "food_quesadilla" -> R.drawable.food_quesadilla
    "food_salmorejo" -> R.drawable.food_salmorejo
    "food_sopa" -> R.drawable.food_sopa
    "food_tacos" -> R.drawable.food_tacos
    "food_tortilla_patatas" -> R.drawable.food_tortilla_patatas
    else -> R.drawable.food_ensalada
}

private fun coincideClave(nombreNormalizado: String, clave: String): Boolean {
    if (clave.contains(' ')) return nombreNormalizado.contains(clave)
    val tokens = nombreNormalizado.split(' ', ',', '(', ')', '/', '-').filter { it.isNotBlank() }
    return tokens.any { t ->
        t == clave || t == clave + "s" || t == clave + "es" ||
            (clave.endsWith("s") && t == clave.dropLast(1)) ||
            (clave.endsWith("es") && t == clave.dropLast(2))
    }
}

private val REGLAS_IMAGEN: List<Pair<List<String>, Int>> = listOf(
    listOf("arepa") to R.drawable.food_arepa,
    listOf("bunuelo", "pandebono", "almojabana") to R.drawable.food_bunuelo,
    listOf("empanada", "tamal") to R.drawable.food_empanada,
    listOf("arroz con pollo") to R.drawable.food_arroz_pollo,
    listOf("churros") to R.drawable.food_churros,
    listOf("arroz con leche", "flan", "crema catalana", "torrijas") to R.drawable.food_flan,
    listOf("ajiaco") to R.drawable.food_ajiaco,
    listOf("huevos pericos") to R.drawable.food_huevos_pericos,
    listOf("huevos rancheros") to R.drawable.food_huevos_rancheros,
    listOf("tortilla de patatas") to R.drawable.food_tortilla_patatas,
    listOf("huevo") to R.drawable.food_huevo,
    listOf("bandeja paisa") to R.drawable.food_bandeja_paisa,
    listOf("guacamole") to R.drawable.food_guacamole,
    listOf("chilaquiles") to R.drawable.food_chilaquiles,
    listOf("tortilla", "taco", "tacos", "burrito", "sope", "tlacoyo", "sancocho", "elote", "esquites") to R.drawable.food_tacos,
    listOf("quesadilla", "sincronizada", "enchiladas") to R.drawable.food_quesadilla,
    listOf("pisto") to R.drawable.food_pisto,
    listOf("paella", "arroz", "risotto") to R.drawable.food_arroz_pollo,
    listOf("gazpacho") to R.drawable.food_gazpacho,
    listOf("salmorejo") to R.drawable.food_salmorejo,
    listOf("lentejas", "frijoles", "garbanzos", "guisadas", "estofadas") to R.drawable.food_lentejas,
    listOf("sopa", "caldo", "crema", "changua", "cocido", "fabada", "pozole", "mole", "mazamorra") to R.drawable.food_sopa,
    listOf("avena") to R.drawable.food_avena,
    listOf("cafe", "te", "chocolate", "aguapanela", "cappuccino") to R.drawable.food_cafe,
    listOf("patacon", "platano") to R.drawable.food_platano,
    listOf("pasta", "espagueti", "fideos", "macarrones") to R.drawable.food_pasta,
    listOf("ensalada", "verdura", "espinaca", "pimiento", "tomate", "cebolla", "aguacate") to R.drawable.food_ensalada,
    listOf("pollo", "pechuga", "carne", "res", "cerdo", "jamon", "bistec", "costilla", "hamburguesa", "pavo", "cordero", "tocino", "chorizo", "salchicha", "lomo") to R.drawable.food_pollo,
    listOf("pescado", "salmon", "atun", "pulpo", "gamba", "marisco", "calamar", "mejillon", "almeja", "bacalao") to R.drawable.food_pescado,
    listOf("leche", "yogur", "queso") to R.drawable.food_lacteo,
    listOf("fruta", "manzana", "banana", "fresa", "naranja", "jugo", "limonada", "almendra", "nuez", "arandano") to R.drawable.food_fruta,
    listOf("pan", "bocadillo", "tostada") to R.drawable.food_pan,
    listOf("aceite", "oliva", "mantequilla") to R.drawable.food_aceite,
)

/** Elige la foto local de un alimento según su nombre (arepa, café, pollo, fruta…). */
@DrawableRes
fun imagenAlimento(nombre: String): Int {
    val n = normalizarAlimento(nombre)
    if (n.isBlank()) return R.drawable.food_ensalada
    REGLAS_IMAGEN.firstOrNull { (claves, _) -> claves.any { coincideClave(n, it) } }?.let { return it.second }
    return R.drawable.food_ensalada
}

/** Miniatura cuadrada con la foto de un alimento. */
@Composable
fun FoodThumb(
    nombre: String,
    size: Dp = 46.dp,
    modifier: Modifier = Modifier,
    corner: Dp = 12.dp,
) {
    FoodImage(
        res = imagenAlimento(nombre),
        contentDescription = nombre,
        size = size,
        modifier = modifier,
        corner = corner,
    )
}

/** Imagen local con esquinas redondeadas; si [size] es null ocupa el espacio que le den. */
@Composable
fun FoodImage(
    @DrawableRes res: Int,
    contentDescription: String?,
    modifier: Modifier = Modifier,
    size: Dp? = 46.dp,
    corner: Dp = 12.dp,
) {
    val shape = RoundedCornerShape(corner)
    Box(
        modifier = modifier
            .then(if (size != null) Modifier.size(size) else Modifier)
            .clip(shape)
            .background(Color(0xFF20241C))
            .border(1.dp, TrenoBorder, shape),
    ) {
        Image(
            painter = painterResource(res),
            contentDescription = contentDescription,
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize(),
        )
    }
}

/** Imagen de un alimento en tamaño grande (p. ej. tarjeta «Típico de tu país»). */
@Composable
fun FoodPhoto(
    nombre: String,
    modifier: Modifier = Modifier,
    corner: Dp = 14.dp,
) {
    FoodImage(
        res = imagenAlimento(nombre),
        contentDescription = nombre,
        modifier = modifier,
        size = null,
        corner = corner,
    )
}
