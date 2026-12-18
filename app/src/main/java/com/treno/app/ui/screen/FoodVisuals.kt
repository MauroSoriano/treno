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
import com.treno.app.data.nutrition.Receta
import com.treno.app.data.nutrition.normalizarAlimento
import com.treno.app.ui.theme.TrenoBorder

/** Foto local (Wikimedia Commons / Openverse, ver docs/CREDITS_IMAGENES.md) a partir de su clave. */
@DrawableRes
fun imagenDeClave(clave: String): Int = when (clave) {
    "food_aceite" -> R.drawable.food_aceite
    "food_aguacate" -> R.drawable.food_aguacate
    "food_aguapanela" -> R.drawable.food_aguapanela
    "food_ajiaco" -> R.drawable.food_ajiaco
    "food_almendra" -> R.drawable.food_almendra
    "food_almojabana" -> R.drawable.food_almojabana
    "food_arepa" -> R.drawable.food_arepa
    "food_arepa_maiz" -> R.drawable.food_arepa_maiz
    "food_arroz_blanco" -> R.drawable.food_arroz_blanco
    "food_arroz_leche" -> R.drawable.food_arroz_leche
    "food_arroz_pollo" -> R.drawable.food_arroz_pollo
    "food_arroz_rojo" -> R.drawable.food_arroz_rojo
    "food_arroz_salteado" -> R.drawable.food_arroz_salteado
    "food_atun" -> R.drawable.food_atun
    "food_avena" -> R.drawable.food_avena
    "food_bandeja_paisa" -> R.drawable.food_bandeja_paisa
    "food_batido" -> R.drawable.food_batido
    "food_bocadillo" -> R.drawable.food_bocadillo
    "food_bunuelo" -> R.drawable.food_bunuelo
    "food_bunuelo_mexicano" -> R.drawable.food_bunuelo_mexicano
    "food_burrito" -> R.drawable.food_burrito
    "food_cafe" -> R.drawable.food_cafe
    "food_cafe_solo" -> R.drawable.food_cafe_solo
    "food_calentado" -> R.drawable.food_calentado
    "food_cebolla" -> R.drawable.food_cebolla
    "food_ceviche" -> R.drawable.food_ceviche
    "food_changua" -> R.drawable.food_changua
    "food_chilaquiles" -> R.drawable.food_chilaquiles
    "food_chocolate" -> R.drawable.food_chocolate
    "food_churros" -> R.drawable.food_churros
    "food_coctel_gambas" -> R.drawable.food_coctel_gambas
    "food_crema_calabaza" -> R.drawable.food_crema_calabaza
    "food_crema_catalana" -> R.drawable.food_crema_catalana
    "food_croquetas" -> R.drawable.food_croquetas
    "food_curry" -> R.drawable.food_curry
    "food_dal" -> R.drawable.food_dal
    "food_elote" -> R.drawable.food_elote
    "food_empanada" -> R.drawable.food_empanada
    "food_enchiladas" -> R.drawable.food_enchiladas
    "food_ensalada" -> R.drawable.food_ensalada
    "food_ensalada_griega" -> R.drawable.food_ensalada_griega
    "food_esquites" -> R.drawable.food_esquites
    "food_fabada" -> R.drawable.food_fabada
    "food_falafel" -> R.drawable.food_falafel
    "food_flan" -> R.drawable.food_flan
    "food_frijoles" -> R.drawable.food_frijoles
    "food_frijoles_charros" -> R.drawable.food_frijoles_charros
    "food_fruta" -> R.drawable.food_fruta
    "food_garbanzos" -> R.drawable.food_garbanzos
    "food_gazpacho" -> R.drawable.food_gazpacho
    "food_guacamole" -> R.drawable.food_guacamole
    "food_hamburguesa_pollo" -> R.drawable.food_hamburguesa_pollo
    "food_huevo" -> R.drawable.food_huevo
    "food_huevos_pericos" -> R.drawable.food_huevos_pericos
    "food_huevos_rancheros" -> R.drawable.food_huevos_rancheros
    "food_huevos_revueltos" -> R.drawable.food_huevos_revueltos
    "food_hummus" -> R.drawable.food_hummus
    "food_jamon" -> R.drawable.food_jamon
    "food_jugo" -> R.drawable.food_jugo
    "food_lacteo" -> R.drawable.food_lacteo
    "food_leche" -> R.drawable.food_leche
    "food_lentejas" -> R.drawable.food_lentejas
    "food_lomo_saltado" -> R.drawable.food_lomo_saltado
    "food_manzana" -> R.drawable.food_manzana
    "food_mazamorra" -> R.drawable.food_mazamorra
    "food_milanesa" -> R.drawable.food_milanesa
    "food_mole" -> R.drawable.food_mole
    "food_omelette" -> R.drawable.food_omelette
    "food_paella" -> R.drawable.food_paella
    "food_pan" -> R.drawable.food_pan
    "food_pancakes" -> R.drawable.food_pancakes
    "food_pandebono" -> R.drawable.food_pandebono
    "food_papa" -> R.drawable.food_papa
    "food_pasta" -> R.drawable.food_pasta
    "food_patatas_bravas" -> R.drawable.food_patatas_bravas
    "food_pechuga" -> R.drawable.food_pechuga
    "food_pescado" -> R.drawable.food_pescado
    "food_pimientos" -> R.drawable.food_pimientos
    "food_pisto" -> R.drawable.food_pisto
    "food_platano" -> R.drawable.food_platano
    "food_platano_maduro" -> R.drawable.food_platano_maduro
    "food_pollo" -> R.drawable.food_pollo
    "food_pozole" -> R.drawable.food_pozole
    "food_pulpo" -> R.drawable.food_pulpo
    "food_quesadilla" -> R.drawable.food_quesadilla
    "food_queso" -> R.drawable.food_queso
    "food_quinoa_bowl" -> R.drawable.food_quinoa_bowl
    "food_ratatouille" -> R.drawable.food_ratatouille
    "food_risotto" -> R.drawable.food_risotto
    "food_salmorejo" -> R.drawable.food_salmorejo
    "food_sincronizada" -> R.drawable.food_sincronizada
    "food_sofrito" -> R.drawable.food_sofrito
    "food_sopa" -> R.drawable.food_sopa
    "food_sope" -> R.drawable.food_sope
    "food_sudado" -> R.drawable.food_sudado
    "food_tacos" -> R.drawable.food_tacos
    "food_tamal" -> R.drawable.food_tamal
    "food_tamal_mexicano" -> R.drawable.food_tamal_mexicano
    "food_te" -> R.drawable.food_te
    "food_tlacoyo" -> R.drawable.food_tlacoyo
    "food_tomate" -> R.drawable.food_tomate
    "food_torrijas" -> R.drawable.food_torrijas
    "food_tortilla_harina" -> R.drawable.food_tortilla_harina
    "food_tortilla_maiz" -> R.drawable.food_tortilla_maiz
    "food_tortilla_patatas" -> R.drawable.food_tortilla_patatas
    "food_tostada_aguacate" -> R.drawable.food_tostada_aguacate
    "food_wrap" -> R.drawable.food_wrap
    else -> R.drawable.food_ensalada
}

/**
 * Foto exacta de cada alimento de la biblioteca local (nombre normalizado → recurso).
 * Se usa antes que las reglas por palabras clave para que platos distintos no compartan foto
 * (p. ej. Buñuelo colombiano ≠ Buñuelo mexicano, tortilla de maíz ≠ de harina ≠ de patatas).
 */
private val POR_NOMBRE: Map<String, Int> = mapOf(
    // ----- básicos -----
    "arroz blanco cocido" to R.drawable.food_arroz_blanco,
    "pechuga de pollo cocida" to R.drawable.food_pechuga,
    "huevo entero cocido" to R.drawable.food_huevo,
    "platano maduro" to R.drawable.food_platano_maduro,
    "pan blanco" to R.drawable.food_pan,
    "leche entera" to R.drawable.food_leche,
    "aceite de oliva" to R.drawable.food_aceite,
    "lentejas cocidas" to R.drawable.food_lentejas,
    "frijoles negros cocidos" to R.drawable.food_frijoles,
    "aguacate" to R.drawable.food_aguacate,
    "tomate" to R.drawable.food_tomate,
    "cebolla" to R.drawable.food_cebolla,
    "pasta cocida" to R.drawable.food_pasta,
    "atun en agua escurrido" to R.drawable.food_atun,
    "yogur natural" to R.drawable.food_lacteo,
    "manzana" to R.drawable.food_manzana,
    "avena en hojuelas" to R.drawable.food_avena,
    "papa cocida" to R.drawable.food_papa,
    "almendra" to R.drawable.food_almendra,
    "queso fresco" to R.drawable.food_queso,
    "huevos revueltos" to R.drawable.food_huevos_revueltos,
    "cafe con leche" to R.drawable.food_cafe,
    "cafe solo" to R.drawable.food_cafe_solo,
    "te" to R.drawable.food_te,
    "jugo de naranja" to R.drawable.food_jugo,
    // ----- Colombia -----
    "arepa de maiz" to R.drawable.food_arepa_maiz,
    "arepa con queso" to R.drawable.food_arepa,
    "bunuelo colombiano" to R.drawable.food_bunuelo,
    "empanada colombiana de carne" to R.drawable.food_empanada,
    "ajiaco santafereño" to R.drawable.food_ajiaco,
    "bandeja paisa" to R.drawable.food_bandeja_paisa,
    "sancocho de pollo" to R.drawable.food_sopa,
    "frijoles con arroz" to R.drawable.food_arroz_rojo,
    "huevos pericos" to R.drawable.food_huevos_pericos,
    "calentado" to R.drawable.food_calentado,
    "pandebono" to R.drawable.food_pandebono,
    "almojabana" to R.drawable.food_almojabana,
    "changua" to R.drawable.food_changua,
    "tamal colombiano" to R.drawable.food_tamal,
    "patacon de platano verde" to R.drawable.food_platano,
    "platano maduro frito" to R.drawable.food_platano_maduro,
    "aguapanela con queso" to R.drawable.food_aguapanela,
    "arroz con pollo" to R.drawable.food_arroz_pollo,
    "sudado de pollo" to R.drawable.food_sudado,
    "lentejas guisadas" to R.drawable.food_lentejas,
    "chocolate santafereño con queso" to R.drawable.food_chocolate,
    "mazamorra con panela" to R.drawable.food_mazamorra,
    // ----- México -----
    "tortilla de maiz" to R.drawable.food_tortilla_maiz,
    "tortilla de harina" to R.drawable.food_tortilla_harina,
    "bunuelo mexicano" to R.drawable.food_bunuelo_mexicano,
    "taco al pastor" to R.drawable.food_tacos,
    "taco de pollo" to R.drawable.food_tacos,
    "quesadilla de queso" to R.drawable.food_quesadilla,
    "enchiladas verdes" to R.drawable.food_enchiladas,
    "chilaquiles verdes" to R.drawable.food_chilaquiles,
    "tamal mexicano" to R.drawable.food_tamal_mexicano,
    "pozole rojo" to R.drawable.food_pozole,
    "mole poblano con pollo" to R.drawable.food_mole,
    "arroz rojo" to R.drawable.food_arroz_rojo,
    "frijoles charros" to R.drawable.food_frijoles_charros,
    "guacamole" to R.drawable.food_guacamole,
    "elote cocido" to R.drawable.food_elote,
    "esquites" to R.drawable.food_esquites,
    "churros" to R.drawable.food_churros,
    "flan napolitano" to R.drawable.food_flan,
    "huevos rancheros" to R.drawable.food_huevos_rancheros,
    "sincronizada" to R.drawable.food_sincronizada,
    "burrito de carne" to R.drawable.food_burrito,
    "sope de pollo" to R.drawable.food_sope,
    "tlacoyo" to R.drawable.food_tlacoyo,
    // ----- España -----
    "tortilla de patatas" to R.drawable.food_tortilla_patatas,
    "paella" to R.drawable.food_paella,
    "cocido madrileño" to R.drawable.food_sopa,
    "gazpacho" to R.drawable.food_gazpacho,
    "salmorejo" to R.drawable.food_salmorejo,
    "jamon serrano" to R.drawable.food_jamon,
    "croquetas de jamon" to R.drawable.food_croquetas,
    "patatas bravas" to R.drawable.food_patatas_bravas,
    "pulpo a la gallega" to R.drawable.food_pulpo,
    "bocadillo de jamon" to R.drawable.food_bocadillo,
    "churros con chocolate" to R.drawable.food_churros,
    "arroz con leche" to R.drawable.food_arroz_leche,
    "lentejas estofadas" to R.drawable.food_lentejas,
    "garbanzos con espinacas" to R.drawable.food_garbanzos,
    "pan integral" to R.drawable.food_pan,
    "sofrito de tomate y cebolla" to R.drawable.food_sofrito,
    "pisto manchego" to R.drawable.food_pisto,
    "fabada asturiana" to R.drawable.food_fabada,
    "torrijas" to R.drawable.food_torrijas,
    "crema catalana" to R.drawable.food_crema_catalana,
    "pimientos de padron" to R.drawable.food_pimientos,
    "coctel de gambas" to R.drawable.food_coctel_gambas,
)

private fun coincidePalabra(nombreNorm: String, clave: String): Boolean {
    if (clave.contains(' ')) return nombreNorm.contains(clave)
    val tokens = nombreNorm.split(' ', ',', '(', ')', '/', '-').filter { it.isNotBlank() }
    return tokens.any { t ->
        t == clave || t == clave + "s" || t == clave + "es" ||
            (clave.endsWith("s") && t == clave.dropLast(1)) ||
            (clave.endsWith("es") && t == clave.dropLast(2))
    }
}

/**
 * Foto de un alimento por su nombre. Para los alimentos de la biblioteca usa la foto exacta;
 * para productos de Open Food Facts, alimentos propios o variantes aplica reglas por palabras
 * clave (sin mezclar platos distintos: maíz ≠ harina ≠ patatas, colombiano ≠ mexicano…).
 */
@DrawableRes
fun imagenAlimento(nombre: String): Int {
    val n = normalizarAlimento(nombre)
    if (n.isBlank()) return R.drawable.food_ensalada
    POR_NOMBRE[n]?.let { return it }

    // Reglas con matices (varias palabras)
    if (n.contains("tortilla")) {
        return when {
            n.contains("harina") || n.contains("trigo") -> R.drawable.food_tortilla_harina
            n.contains("patata") || n.contains("espanola") -> R.drawable.food_tortilla_patatas
            n.contains("francesa") -> R.drawable.food_omelette
            else -> R.drawable.food_tortilla_maiz
        }
    }
    if (n.contains("bunuelo")) {
        return if (n.contains("mexican")) R.drawable.food_bunuelo_mexicano else R.drawable.food_bunuelo
    }
    if (n.contains("arepa")) {
        return if (n.contains("queso")) R.drawable.food_arepa else R.drawable.food_arepa_maiz
    }
    if (n.contains("tamal")) {
        return if (n.contains("mexican")) R.drawable.food_tamal_mexicano else R.drawable.food_tamal
    }
    if (n.contains("arroz")) {
        return when {
            n.contains("con pollo") -> R.drawable.food_arroz_pollo
            n.contains("con leche") -> R.drawable.food_arroz_leche
            n.contains("rojo") || n.contains("mexican") -> R.drawable.food_arroz_rojo
            n.contains("frito") || n.contains("salteado") || n.contains("integral") -> R.drawable.food_arroz_salteado
            else -> R.drawable.food_arroz_blanco
        }
    }
    if (n.contains("huevo")) {
        return when {
            n.contains("perico") -> R.drawable.food_huevos_pericos
            n.contains("ranchero") -> R.drawable.food_huevos_rancheros
            n.contains("revuelto") -> R.drawable.food_huevos_revueltos
            else -> R.drawable.food_huevo
        }
    }
    if (n.contains("frijol") || n.contains("judia") || n.contains("alubia") || n.contains("poroto")) {
        return if (n.contains("charro")) R.drawable.food_frijoles_charros else R.drawable.food_frijoles
    }
    if (n.contains("cafe")) {
        return if (n.contains("solo") || n.contains("negro") || n.contains("expreso") || n.contains("espresso")) R.drawable.food_cafe_solo else R.drawable.food_cafe
    }
    if (n.contains("chocolate") || n.contains("cacao")) {
        return if (n.contains("taza") || n.contains("caliente") || n.contains("bebida") || n.contains("santafere")) R.drawable.food_chocolate else R.drawable.food_flan
    }
    if (n.contains("ensalada")) {
        return when {
            n.contains("griega") -> R.drawable.food_ensalada_griega
            n.contains("quinoa") -> R.drawable.food_quinoa_bowl
            else -> R.drawable.food_ensalada
        }
    }
    if (n.contains("platano") || n.contains("banana") || n.contains("plantain")) {
        return if (n.contains("patacon") || n.contains("toston") || n.contains("verde")) R.drawable.food_platano else R.drawable.food_platano_maduro
    }
    if (n.contains("tostada")) {
        return if (n.contains("aguacate") || n.contains("palta") || n.contains("huevo")) R.drawable.food_tostada_aguacate else R.drawable.food_pan
    }
    if (n.contains("pasta") || n.contains("espagueti") || n.contains("spaghetti") || n.contains("fideo") || n.contains("macarron") || n.contains("tallarin") || n.contains("tagliatelle")) {
        return if (n.contains("risotto")) R.drawable.food_risotto else R.drawable.food_pasta
    }
    if (n.contains("pollo") || n.contains("chicken")) {
        return when {
            n.contains("sudado") -> R.drawable.food_sudado
            n.contains("curry") -> R.drawable.food_curry
            n.contains("milanesa") -> R.drawable.food_milanesa
            n.contains("hamburguesa") || n.contains("burger") || n.contains("sandwich") || n.contains("bocadillo") -> R.drawable.food_hamburguesa_pollo
            n.contains("pechuga") || n.contains("grill") || n.contains("plancha") -> R.drawable.food_pechuga
            else -> R.drawable.food_pollo
        }
    }
    if (n.contains("carne") || n.contains("bistec") || coincidePalabra(n, "res") || coincidePalabra(n, "vacuno") || n.contains("cerdo") || n.contains("ternera")) {
        return when {
            n.contains("lomo") -> R.drawable.food_lomo_saltado
            n.contains("hamburguesa") || n.contains("burger") -> R.drawable.food_hamburguesa_pollo
            n.contains("burrito") -> R.drawable.food_burrito
            n.contains("empanada") -> R.drawable.food_empanada
            else -> R.drawable.food_lomo_saltado
        }
    }
    if (n.contains("pescado") || n.contains("salmon") || n.contains("merluza") || n.contains("bacalao") || n.contains("sardina")) {
        return if (n.contains("ceviche")) R.drawable.food_ceviche else R.drawable.food_pescado
    }
    if (n.contains("atun")) return R.drawable.food_atun
    if (n.contains("pulpo") || n.contains("calamar")) return R.drawable.food_pulpo
    if (n.contains("gamba") || n.contains("marisco") || n.contains("langostino") || n.contains("camaron")) return R.drawable.food_coctel_gambas

    val reglas: List<Pair<List<String>, Int>> = listOf(
        listOf("empanada", "catibía") to R.drawable.food_empanada,
        listOf("churro") to R.drawable.food_churros,
        listOf("flan", "natilla", "crema catalana", "pudin", "pudín") to R.drawable.food_flan,
        listOf("torrija") to R.drawable.food_torrijas,
        listOf("waffle", "gofre", "crepe", "pancake", "tortita", "panqueque") to R.drawable.food_pancakes,
        listOf("ajiaco") to R.drawable.food_ajiaco,
        listOf("bandeja paisa") to R.drawable.food_bandeja_paisa,
        listOf("sancocho", "cocido", "fabada", "sopa", "caldo", "crema", "changua", "pozole", "menestra") to R.drawable.food_sopa,
        listOf("changua") to R.drawable.food_changua,
        listOf("mazamorra") to R.drawable.food_mazamorra,
        listOf("calentado") to R.drawable.food_calentado,
        listOf("pandebono") to R.drawable.food_pandebono,
        listOf("almojabana") to R.drawable.food_almojabana,
        listOf("aguapanela") to R.drawable.food_aguapanela,
        listOf("lenteja", "lentejas", "dal", "dhal") to R.drawable.food_lentejas,
        listOf("garbanzo") to R.drawable.food_garbanzos,
        listOf("guacamole") to R.drawable.food_guacamole,
        listOf("chilaquile") to R.drawable.food_chilaquiles,
        listOf("enchilada") to R.drawable.food_enchiladas,
        listOf("taco", "taquito") to R.drawable.food_tacos,
        listOf("quesadilla") to R.drawable.food_quesadilla,
        listOf("sincronizada") to R.drawable.food_sincronizada,
        listOf("sope") to R.drawable.food_sope,
        listOf("tlacoyo") to R.drawable.food_tlacoyo,
        listOf("burrito") to R.drawable.food_burrito,
        listOf("wrap", "shawarma", "kebab", "fajita") to R.drawable.food_wrap,
        listOf("mole") to R.drawable.food_mole,
        listOf("elote") to R.drawable.food_elote,
        listOf("esquite") to R.drawable.food_esquites,
        listOf("pisto") to R.drawable.food_pisto,
        listOf("ratatouille") to R.drawable.food_ratatouille,
        listOf("paella") to R.drawable.food_paella,
        listOf("risotto") to R.drawable.food_risotto,
        listOf("gazpacho") to R.drawable.food_gazpacho,
        listOf("salmorejo") to R.drawable.food_salmorejo,
        listOf("curry") to R.drawable.food_curry,
        listOf("hummus") to R.drawable.food_hummus,
        listOf("falafel") to R.drawable.food_falafel,
        listOf("ceviche") to R.drawable.food_ceviche,
        listOf("lomo saltado") to R.drawable.food_lomo_saltado,
        listOf("milanesa") to R.drawable.food_milanesa,
        listOf("omelette", "tortilla francesa") to R.drawable.food_omelette,
        listOf("quinoa") to R.drawable.food_quinoa_bowl,
        listOf("calabaza", "pumpkin", "auyama", "zapallo") to R.drawable.food_crema_calabaza,
        listOf("croqueta") to R.drawable.food_croquetas,
        listOf("patatas bravas", "papas bravas", "bravas") to R.drawable.food_patatas_bravas,
        listOf("jamon") to R.drawable.food_jamon,
        listOf("bocadillo") to R.drawable.food_bocadillo,
        listOf("sofrito", "hogao") to R.drawable.food_sofrito,
        listOf("pimiento") to R.drawable.food_pimientos,
        listOf("avena", "porridge", "muesli", "granola") to R.drawable.food_avena,
        listOf("batido", "smoothie", "licuado") to R.drawable.food_batido,
        listOf("jugo", "zumo", "néctar", "nectar") to R.drawable.food_jugo,
        listOf("té", "te", "infusion", "infusión", "matcha") to R.drawable.food_te,
        listOf("leche") to R.drawable.food_leche,
        listOf("yogur", "yogurt") to R.drawable.food_lacteo,
        listOf("queso") to R.drawable.food_queso,
        listOf("mantequilla", "nata") to R.drawable.food_lacteo,
        listOf("manzana", "pera", "plátano", "banana", "fresa", "kiwi", "naranja", "mandarina", "uvas", "fruta", "frutas") to R.drawable.food_fruta,
        listOf("almendra", "nuez", "avellana", "cacahuete", "maní", "pistacho", "anacardo") to R.drawable.food_almendra,
        listOf("aguacate", "palta") to R.drawable.food_aguacate,
        listOf("tomate") to R.drawable.food_tomate,
        listOf("cebolla") to R.drawable.food_cebolla,
        listOf("papa", "patata") to R.drawable.food_papa,
        listOf("pan ", "pan integral", "pan blanco", "baguette", "chapata", "tostada") to R.drawable.food_pan,
        listOf("galleta", "bizcocho", "magdalena", "croissant", "cruasán", "bollo") to R.drawable.food_pan,
        listOf("aceite") to R.drawable.food_aceite,
        listOf("mermelada", "miel", "azúcar", "azucar", "salsa", "especia", "sal ") to R.drawable.food_ensalada,
    )
    reglas.firstOrNull { (claves, _) -> claves.any { coincidePalabra(n, it) } }?.let { return it.second }
    return R.drawable.food_ensalada
}

/** Foto de una receta: su clave local si la tiene o, para recetas propias, por su nombre. */
@DrawableRes
fun imagenDeReceta(receta: Receta): Int =
    if (receta.imagen.startsWith("food_")) imagenDeClave(receta.imagen) else imagenAlimento(receta.nombre)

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

/** Imagen de un alimento en tamaño grande (p. ej. tarjeta «Plato del día»). */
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
