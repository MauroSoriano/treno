package com.treno.app.data.nutrition

import java.util.Locale
import kotlin.math.round

/** Ingrediente de una receta ya interpretado (nombre, categoría y cantidad). */
data class IngredienteCompra(
    val nombre: String,
    val categoria: String,
    val cantidad: Double?,
    val unidad: String?,
)

/** Ítem agregado de la lista de la compra listo para mostrar. */
data class ItemCompra(
    val nombre: String,
    val categoria: String,
    val cantidadTexto: String,
)

/** Categorías de la lista de la compra, en el orden en que se muestran. */
val CATEGORIAS_COMPRA: List<String> = listOf(
    "Proteínas",
    "Verduras y frutas",
    "Lácteos y huevos",
    "Cereales y pan",
    "Despensa",
    "Bebidas",
    "Otros",
)

private val UNIDADES_COMPRA: Map<String, String> = mapOf(
    "g" to "g", "gr" to "g", "gramo" to "g", "gramos" to "g",
    "kg" to "kg", "kilo" to "kg", "kilos" to "kg", "kilogramo" to "kg", "kilogramos" to "kg",
    "ml" to "ml", "cc" to "ml", "mililitro" to "ml", "mililitros" to "ml",
    "l" to "l", "litro" to "l", "litros" to "l",
    "taza" to "taza", "tazas" to "taza",
    "vaso" to "vaso", "vasos" to "vaso",
    "botella" to "botella", "botellas" to "botella",
    "cuenco" to "cuenco", "cuencos" to "cuenco",
    "cucharada" to "cucharada", "cucharadas" to "cucharada", "cda" to "cucharada", "cdas" to "cucharada",
    "cucharadita" to "cucharadita", "cucharaditas" to "cucharadita", "cdta" to "cucharadita", "cdtas" to "cucharadita",
    "placa" to "placa", "placas" to "placa",
    "diente" to "diente", "dientes" to "diente",
    "rama" to "rama", "ramas" to "rama",
    "punado" to "punado", "punados" to "punado",
    "pizca" to "pizca", "pizcas" to "pizca",
    "lata" to "lata", "latas" to "lata",
    "bote" to "bote", "botes" to "bote",
    "loncha" to "loncha", "lonchas" to "loncha",
    "rebanada" to "rebanada", "rebanadas" to "rebanada",
    "manojo" to "manojo", "manojos" to "manojo",
    "sobre" to "sobre", "sobres" to "sobre",
    "bolsa" to "bolsa", "bolsas" to "bolsa",
    "hoja" to "hoja", "hojas" to "hoja",
    "unidad" to "uds", "unidades" to "uds",
)

private fun unidadDisplay(unidad: String, cantidad: Double): String {
    val plural = cantidad > 1.0001
    return when (unidad) {
        "uds" -> if (plural) "uds" else "ud"
        "g", "kg", "ml", "l" -> unidad
        "taza" -> if (plural) "tazas" else "taza"
        "vaso" -> if (plural) "vasos" else "vaso"
        "botella" -> if (plural) "botellas" else "botella"
        "cuenco" -> if (plural) "cuencos" else "cuenco"
        "cucharada" -> if (plural) "cucharadas" else "cucharada"
        "cucharadita" -> if (plural) "cucharaditas" else "cucharadita"
        "diente" -> if (plural) "dientes" else "diente"
        "rama" -> if (plural) "ramas" else "rama"
        "punado" -> if (plural) "puñados" else "puñado"
        "pizca" -> if (plural) "pizcas" else "pizca"
        "lata" -> if (plural) "latas" else "lata"
        "bote" -> if (plural) "botes" else "bote"
        "loncha" -> if (plural) "lonchas" else "loncha"
        "rebanada" -> if (plural) "rebanadas" else "rebanada"
        "manojo" -> if (plural) "manojos" else "manojo"
        "sobre" -> if (plural) "sobres" else "sobre"
        "bolsa" -> if (plural) "bolsas" else "bolsa"
        "hoja" -> if (plural) "hojas" else "hoja"
        else -> unidad
    }
}

private fun capitalizar(texto: String): String =
    texto.replaceFirstChar { if (it.isLowerCase()) it.titlecase(Locale.forLanguageTag("es-ES")) else it.toString() }

private fun numeroCorto(valor: Double): String {
    val redondeado = round(valor * 100.0) / 100.0
    return if (kotlin.math.abs(redondeado - redondeado.toLong()) < 0.0001) {
        redondeado.toLong().toString()
    } else {
        String.format(Locale.forLanguageTag("es-ES"), "%.2f", redondeado).trimEnd('0').trimEnd(',', '.')
    }
}

private val CATEGORIA_VERDURAS = listOf(
    "tomate", "cebolla", "ajo", "zanahoria", "patata", "papa", "calabaza", "calabacin", "berenjena",
    "pimiento", "pepino", "lechuga", "espinaca", "aguacate", "platano", "banana", "manzana",
    "limon", "lima", "cilantro", "perejil", "champinon", "seta", "guisante", "maiz", "mazorca",
    "aceituna", "boniato", "apio", "repollo", "brocoli", "coliflor", "chile", "aji", "albahaca",
    "jengibre", "mango", "fresa", "arandano", "naranja", "fruta", "guascas", "puerro", "calabacines",
    "berros", "canonigos", "rúcula", "rucula", "hierbabuena", "menta", "cogollos", "champiñones",
    "yuca", "batata", "col", "lombarda", "judia", "judias", "elote", "pepitas", "cebollin", "rabano",
    "nopal", "nopales", "ensalada", "guacamole",
)
private val CATEGORIA_LACTEOS = listOf(
    "leche", "queso", "yogur", "mantequilla", "nata", "huevo", "parmesano", "feta", "mozzarella",
    "requeson", "kefir", "cuajada",
)
private val CATEGORIA_PROTEINAS = listOf(
    "pollo", "pechuga", "carne", "res", "lomo", "cerdo", "jamon", "pescado", "salmon", "atun",
    "gamba", "pulpo", "calamar", "lenteja", "garbanzo", "frijol", "alubia", "tofu", "tempeh",
    "chorizo", "salchicha", "bacon", "almeja", "mejillon", "bacalao", "merluza", "anchoa",
    "sardina", "soja", "carne picada", "ternera", "pavo", "costilla", "jamon serrano", "cangrejo",
    "morcilla", "tocino", "chicharron", "langostino",
)
private val CATEGORIA_CEREALES = listOf(
    "arroz", "pasta", "espagueti", "pan", "avena", "harina", "tortilla", "quinoa", "fideo",
    "maicena", "almidon", "cuscus", "bulgur", "copos", "cereal", "galleta", "hojaldre", "semola",
    "macarron", "tallarin", "risotto", "arboreo", "pan rallado", "pan de hamburguesa", "panes",
    "biscote", "tostada", "tortitas", "arepa", "lasaña", "canelones", "granola", "pasta",
)
private val CATEGORIA_BEBIDAS = listOf(
    "cafe", "te", "vino", "cerveza", "agua", "zumo", "jugo", "bebida vegetal", "infusion",
    "caldo", "cocacola", "refresco",
)
private val CATEGORIA_DESPENSA = listOf(
    "aceite", "sal", "azucar", "pimienta", "especia", "pimenton", "comino", "curcuma", "oregano",
    "tomillo", "romero", "canela", "laurel", "vinagre", "salsa", "tahini", "miel", "chocolate",
    "cacao", "alcaparra", "azafran", "nuez moscada", "semilla", "fruto seco", "almendra", "nuez",
    "pasa", "levadura", "mostaza", "mayonesa", "ketchup", "sirope", "vainilla", "edulcorante",
    "caldo de", "coco", "conserva", "tomate triturado", "tomate frito", "pure de tomate",
    "piloncillo", "panela", "guascas", "alga", "wasabi", "sesamo", "sésamo", "curry", "albahaca",
    "perejil", "cilantro", "epazote", "menta", "jengibre", "apio", "puerro", "ajo en polvo",
    "color", "maicena", "almidon de yuca", "pecana",
)

private fun contieneClave(normalizado: String, claves: List<String>): Boolean =
    claves.any { k ->
        if (k.contains(' ')) normalizado.contains(k)
        else normalizado.split(' ', ',', '(', ')', '/').any { t -> t == k || t == k + "s" || t == k + "es" }
    }

/** Categoría de la lista de la compra para un ingrediente (por palabras clave de su nombre). */
fun categoriaIngrediente(nombre: String): String {
    val n = normalizarAlimento(nombre)
    if (n.isBlank()) return "Otros"
    // Casos con prioridad: frases que contienen palabras de otra categoría
    if (n.contains("leche de coco")) return "Despensa"
    if (n.contains("caldo")) return "Despensa"
    if (n.contains("salsa")) return "Despensa"
    if (n.contains("aceite")) return "Despensa"
    if (n.contains("arepa") || n.contains("tortilla")) return "Cereales y pan"
    if (n.contains("harina") || n.contains("masa") || n.contains("oblea")) return "Cereales y pan"
    if (n.contains("judia verde") || n.contains("judias verdes") || n.contains("judía verde") || n.contains("judías verdes")) return "Verduras y frutas"
    if (n.contains("pan rallado") || n.contains("pan de hamburguesa")) return "Cereales y pan"
    if (n.contains("pure de tomate") || n.contains("tomate triturado") || n.contains("tomate frito")) return "Despensa"
    if (n.contains("queso")) return "Lácteos y huevos"
    if (n.contains("maicena") || n.contains("almidon")) return "Cereales y pan"
    if (contieneClave(n, CATEGORIA_VERDURAS)) return "Verduras y frutas"
    if (contieneClave(n, CATEGORIA_LACTEOS)) return "Lácteos y huevos"
    if (contieneClave(n, CATEGORIA_PROTEINAS)) return "Proteínas"
    if (contieneClave(n, CATEGORIA_CEREALES)) return "Cereales y pan"
    if (contieneClave(n, CATEGORIA_BEBIDAS)) return "Bebidas"
    if (contieneClave(n, CATEGORIA_DESPENSA)) return "Despensa"
    return "Otros"
}

// ---------------------------------------------------------------------------
// Normalización culinaria: presentaciones distintas del mismo ingrediente
// ---------------------------------------------------------------------------

private fun tokensDe(normalizado: String): List<String> =
    normalizado.split(Regex("[^a-z0-9]+")).filter { it.isNotBlank() }

private fun tieneToken(normalizado: String, vararg palabras: String): Boolean {
    val tokens = tokensDe(normalizado)
    return palabras.any { p -> tokens.any { it == p } }
}

private val GRAMOS_POR_PIEZA: Map<String, Double> = mapOf(
    "pollo" to 150.0,
    "pavo" to 150.0,
    "carne de res" to 150.0,
    "carne picada" to 100.0,
    "cebolla" to 120.0,
    "cebolla larga" to 30.0,
    "tomate" to 120.0,
    "tomate triturado" to 120.0,
    "patata" to 180.0,
    "zanahoria" to 100.0,
    "pimiento" to 150.0,
    "aguacate" to 150.0,
    "limon" to 100.0,
    "lima" to 80.0,
    "platano" to 120.0,
    "manzana" to 180.0,
    "arepa de maiz" to 80.0,
    "masa de maiz" to 80.0,
    "tortilla de maiz" to 30.0,
    "chorizo" to 100.0,
    "morcilla" to 100.0,
    "tortilla de harina" to 45.0,
    "calabacin" to 200.0,
    "berenjena" to 250.0,
    "pepino" to 150.0,
    "lechuga" to 200.0,
    "maiz" to 200.0,
    "pan" to 60.0,
    "mango" to 200.0,
    "naranja" to 180.0,
    "boniato" to 180.0,
    "yuca" to 250.0,
    "huevo" to 55.0,
)
private val UNIDADES_PREFERIDAS: Set<String> = setOf("huevo")

private val GRAMOS_POR_LATA: Map<String, Double> = mapOf(
    "atun" to 120.0,
    "tomate triturado" to 400.0,
    "frijol" to 240.0,
    "garbanzo" to 240.0,
    "lenteja" to 240.0,
    "maiz" to 160.0,
    "aceituna" to 120.0,
    "conserva" to 150.0,
)
private val GRAMOS_POR_LONCHA: Map<String, Double> = mapOf(
    "jamon" to 25.0,
    "queso" to 20.0,
    "bacon" to 20.0,
    "pavo" to 25.0,
)
private val GRAMOS_POR_REBANADA: Map<String, Double> = mapOf(
    "pan" to 30.0,
    "queso" to 20.0,
    "jamon" to 20.0,
)
private val GRAMOS_POR_PUNADO: Map<String, Double> = mapOf(
    "almendra" to 30.0,
    "nuez" to 30.0,
    "fresa" to 60.0,
    "espinaca" to 30.0,
)

private val LIQUIDOS: Set<String> = setOf(
    "leche", "leche de coco", "leche evaporada", "leche condensada", "agua", "aceite de oliva", "caldo",
    "jugo", "zumo", "vinagre", "salsa de soja", "crema de leche", "nata",
    "bebida vegetal", "cafe", "te",
)
private val GRAMOS_POR_TAZA_SOLIDO: Map<String, Double> = mapOf(
    "arroz" to 200.0,
    "avena" to 80.0,
    "harina de trigo" to 120.0,
    "harina de maiz" to 120.0,
    "masa de maiz" to 200.0,
    "azucar" to 200.0,
    "lenteja" to 200.0,
    "garbanzo" to 200.0,
    "frijol" to 180.0,
    "alubia" to 185.0,
    "quinoa" to 170.0,
    "maiz" to 165.0,
    "pan rallado" to 100.0,
    "espinaca" to 30.0,
    "lechuga" to 50.0,
    "perejil" to 60.0,
    "cilantro" to 40.0,
    "albahaca" to 40.0,
    "almendra" to 140.0,
    "nuez" to 120.0,
    "pasa" to 150.0,
    "cacao" to 85.0,
    "copos de avena" to 80.0,
    "granola" to 100.0,
)

/**
 * Lleva cualquier presentación de un ingrediente a un nombre canónico de compra:
 * «filete de pollo», «pollo desmenuzado», «pechugas de pollo» → «Pollo»;
 * «sal en escamas» → «Sal»; «orégano» → «Orégano». Devuelve null para el agua (no se compra).
 */
fun canonizarIngrediente(nombre: String): String? {
    val n = normalizarAlimento(nombre)
    if (n.isBlank()) return null
    val t = tokensDe(n)
    fun tok(vararg words: String) = words.any { t.contains(it) }
    fun sub(vararg parts: String) = parts.any { n.contains(it) }

    if (n == "agua" || (n.startsWith("agua ") && !n.contains("coco"))) return null

    // --- Sazonadores y especias (antes que pimiento/tomate/etc.) ---
    if (tieneToken(n, "sal")) {
        // Evitar salsa/salchicha/salmón ya cubiertos abajo; aquí «sal» es el condimento.
        if (!sub("salsa", "salchicha", "salmon")) return "Sal"
    }
    if (n.contains("pimienta") && !n.contains("pimiento")) return "Pimienta"
    if (n.contains("pimenton")) return "Pimentón"
    if (tieneToken(n, "color") && sub("color")) return "Color"
    if (tieneToken(n, "comino")) return "Comino"
    if (tieneToken(n, "oregano")) return "Orégano"
    if (tieneToken(n, "tomillo")) return "Tomillo"
    if (tieneToken(n, "romero")) return "Romero"
    if (tieneToken(n, "laurel")) return "Laurel"
    if (tieneToken(n, "canela")) return "Canela"
    if (tieneToken(n, "curcuma")) return "Cúrcuma"
    if (n.contains("nuez moscada")) return "Nuez moscada"
    if (tieneToken(n, "azafran")) return "Azafrán"
    if (tieneToken(n, "sesamo", "ajonjoli")) return "Sésamo"
    if (tieneToken(n, "alcaparra", "alcaparras")) return "Alcaparras"
    if (tieneToken(n, "guascas")) return "Guascas"
    if (tieneToken(n, "albahaca")) return "Albahaca"
    if (tieneToken(n, "perejil")) return "Perejil"
    if (tieneToken(n, "cilantro")) return "Cilantro"
    if (tieneToken(n, "epazote")) return "Epazote"
    if (tieneToken(n, "menta", "hierbabuena")) return "Menta"
    if (tieneToken(n, "jengibre")) return "Jengibre"
    if (tieneToken(n, "curry")) return "Curry"
    if (tieneToken(n, "vainilla")) return "Vainilla"
    if (tieneToken(n, "levadura")) return "Levadura"
    if (tieneToken(n, "wasabi")) return "Wasabi"
    if (tieneToken(n, "alga")) return "Alga"
    if (tieneToken(n, "semilla", "semillas")) return "Semillas"

    // --- Lácteos y huevos ---
    if (n.contains("leche de coco")) return "Leche de coco"
    if (n.contains("leche condensada")) return "Leche condensada"
    if (n.contains("leche evaporada")) return "Leche evaporada"
    if (n.contains("crema de leche")) return "Crema de leche"
    if (tieneToken(n, "leche", "leches")) return "Leche"
    if (tieneToken(n, "queso", "quesos", "mozzarella", "burrata", "ricotta")) return "Queso"
    if (tieneToken(n, "yogur", "yogures")) return "Yogur"
    if (tieneToken(n, "huevo", "huevos", "yema", "yemas", "clara", "claras")) return "Huevo"
    if (tieneToken(n, "mantequilla")) return "Mantequilla"
    if (tieneToken(n, "nata", "crema")) return "Crema de leche"
    if (tieneToken(n, "cafe")) return "Café"

    // --- Carnes, pescados y legumbres ---
    // Los caldos (de pollo, de verduras o genérico) se compran como un solo ingrediente.
    if (tieneToken(n, "caldo", "caldos")) return "Caldo"
    if (tieneToken(n, "pollo", "pollos") || (tieneToken(n, "pechuga", "pechugas") && !tieneToken(n, "pavo"))) return "Pollo"
    if (tieneToken(n, "pavo")) return "Pavo"
    if (n.contains("croqueta")) return "Croquetas"
    if (tieneToken(n, "jamon", "jamones")) return "Jamón"
    if (n.contains("carne picada") || n.contains("carne molida")) return "Carne picada"
    if (tieneToken(n, "carne", "carnes", "bistec", "res", "falda", "ternera", "lomo") || n.contains("asado de tira") || tieneToken(n, "costilla", "costillas")) return "Carne de res"
    if (tieneToken(n, "chicharron", "chicharrones")) return "Chicharrón"
    if (tieneToken(n, "chorizo")) return "Chorizo"
    if (tieneToken(n, "salchicha")) return "Salchicha"
    if (tieneToken(n, "bacon", "tocino")) return "Bacon"
    if (tieneToken(n, "morcilla")) return "Morcilla"
    if (tieneToken(n, "atun")) return "Atún"
    if (tieneToken(n, "salmon")) return "Salmón"
    if (tieneToken(n, "merluza")) return "Merluza"
    if (tieneToken(n, "bacalao")) return "Bacalao"
    if (tieneToken(n, "gamba", "gambas", "langostino", "langostinos")) return "Gambas"
    if (tieneToken(n, "pulpo")) return "Pulpo"
    if (tieneToken(n, "calamar")) return "Calamar"
    if (tieneToken(n, "mejillon", "mejillones")) return "Mejillón"
    if (tieneToken(n, "almeja", "almejas")) return "Almeja"
    if (tieneToken(n, "anchoa", "anchoas")) return "Anchoa"
    if (tieneToken(n, "sardina", "sardinas")) return "Sardina"
    if (tieneToken(n, "pescado")) return "Pescado"
    if (tieneToken(n, "tofu")) return "Tofu"
    if (tieneToken(n, "tempeh")) return "Tempeh"
    if (tieneToken(n, "lenteja", "lentejas")) return "Lenteja"
    if (tieneToken(n, "garbanzo", "garbanzos")) return "Garbanzo"
    if (tieneToken(n, "frijol", "frijoles")) return "Frijol"
    if (tieneToken(n, "alubia", "alubias", "fabes")) return "Alubia"

    // --- Hidratos y panadería ---
    if (tieneToken(n, "arroz")) return "Arroz"
    if (tieneToken(n, "pasta", "espagueti", "espaguetis", "fideo", "fideos", "tallarin", "tallarines", "macarron", "macarrones", "lasana", "canelones", "placa", "placas")) return "Pasta"
    if (tieneToken(n, "pan", "panes") && !tieneToken(n, "panela")) {
        if (n.contains("pan rallado")) return "Pan rallado"
        return "Pan"
    }
    if (tieneToken(n, "arepa", "arepas")) return "Arepa de maíz"
    if (tieneToken(n, "tortilla", "tortillas")) {
        if (n.contains("harina") || n.contains("trigo")) return "Tortilla de harina"
        if (n.contains("patata")) return "Tortilla de patatas"
        return "Tortilla de maíz"
    }
    if (tieneToken(n, "harina")) {
        return if (n.contains("maiz")) "Harina de maíz" else "Harina de trigo"
    }
    if (tieneToken(n, "maicena")) return "Maicena"
    if (n.contains("almidon de yuca")) return "Almidón de yuca"
    if (tieneToken(n, "avena") || n.contains("copos de avena")) return "Avena"
    if (tieneToken(n, "quinoa")) return "Quinoa"
    if (tieneToken(n, "cuscus")) return "Cuscús"
    if (tieneToken(n, "bulgur")) return "Bulgur"
    if (tieneToken(n, "granola")) return "Granola"
    if (tieneToken(n, "azucar")) return "Azúcar"
    if (tieneToken(n, "panela", "papelon", "piloncillo")) return "Panela"

    // --- Grasas, salsas y despensa ---
    if (tieneToken(n, "aceite")) return "Aceite de oliva"
    if (tieneToken(n, "vinagre")) return "Vinagre"
    if (n.contains("salsa de soja")) return "Salsa de soja"
    if (n.contains("tomate triturado") || n.contains("tomates triturados") ||
        n.contains("tomate frito") || n.contains("pure de tomate") || n.contains("salsa de tomate")
    ) return "Tomate triturado"
    if (tieneToken(n, "tomate", "tomates")) return "Tomate"
    if (n.contains("salsa de mole")) return "Salsa de mole"
    if (tieneToken(n, "salsa", "salsas")) return "Salsa"
    if (tieneToken(n, "miel")) return "Miel"
    if (tieneToken(n, "sirope")) return "Sirope"
    if (tieneToken(n, "chocolate")) return "Chocolate"
    if (tieneToken(n, "cacao")) return "Cacao"
    if (tieneToken(n, "tahini")) return "Tahini"
    if (tieneToken(n, "mostaza")) return "Mostaza"
    if (tieneToken(n, "mayonesa")) return "Mayonesa"
    if (tieneToken(n, "ketchup")) return "Ketchup"
    if (tieneToken(n, "edulcorante")) return "Edulcorante"
    if (tieneToken(n, "almendra", "almendras")) return "Almendra"
    if (tieneToken(n, "nuez", "nueces")) return "Nuez"
    if (tieneToken(n, "pecana", "pecanas")) return "Pecana"
    if (tieneToken(n, "aceituna", "aceitunas")) return "Aceituna"
    if (tieneToken(n, "pasa", "pasas")) return "Pasa"
    if (tieneToken(n, "coco")) return "Coco"

    // --- Verduras y frutas ---
    if (n.contains("hojas de platano")) return "Hojas de plátano"
    if (n.contains("hojas de maiz")) return "Hojas de maíz"
    if (n.contains("masa de maiz")) return "Masa de maíz"
    if (n.contains("cebolla larga")) return "Cebolla larga"
    if (tieneToken(n, "cebollin", "cebollines")) return "Cebollín"
    if (tieneToken(n, "cebolla", "cebollas")) return "Cebolla"
    if (tieneToken(n, "ajo", "ajos")) {
        return if (n.contains("polvo")) "Ajo en polvo" else "Ajo"
    }
    if (tieneToken(n, "pimiento", "pimientos")) return "Pimiento"
    if (tieneToken(n, "patata", "patatas", "papa", "papas")) return "Patata"
    if (tieneToken(n, "calabaza", "calabazas")) return "Calabaza"
    if (tieneToken(n, "calabacin", "calabacines")) return "Calabacín"
    if (tieneToken(n, "berenjena", "berenjenas")) return "Berenjena"
    if (tieneToken(n, "zanahoria", "zanahorias")) return "Zanahoria"
    if (tieneToken(n, "pepino", "pepinos")) return "Pepino"
    if (tieneToken(n, "lechuga", "lechugas")) return "Lechuga"
    if (tieneToken(n, "espinaca", "espinacas")) return "Espinaca"
    if (tieneToken(n, "col", "repollo", "lombarda")) return "Col"
    if (tieneToken(n, "brocoli")) return "Brócoli"
    if (tieneToken(n, "coliflor")) return "Coliflor"
    if (tieneToken(n, "champinon", "champinones", "seta", "setas")) return "Champiñón"
    if (tieneToken(n, "guisante", "guisantes")) return "Guisante"
    if (tieneToken(n, "judia", "judias")) return "Judía verde"
    if (tieneToken(n, "maiz", "mazorca", "mazorcas", "elote", "elotes")) return "Maíz"
    if (tieneToken(n, "puerro", "puerros")) return "Puerro"
    if (tieneToken(n, "apio")) return "Apio"
    if (tieneToken(n, "boniato", "batata")) return "Boniato"
    if (tieneToken(n, "yuca")) return "Yuca"
    if (tieneToken(n, "aguacate", "aguacates")) return "Aguacate"
    if (tieneToken(n, "limon", "limones")) return "Limón"
    if (tieneToken(n, "lima", "limas")) return "Lima"
    if (tieneToken(n, "platano", "platanos")) return "Plátano"
    if (tieneToken(n, "manzana", "manzanas")) return "Manzana"
    if (tieneToken(n, "fresa", "fresas")) return "Fresa"
    if (tieneToken(n, "arandano", "arandanos")) return "Arándano"
    if (tieneToken(n, "mango", "mangos")) return "Mango"
    if (tieneToken(n, "naranja", "naranjas")) return "Naranja"
    if (tieneToken(n, "fruta", "frutas")) return "Fruta"
    if (n.contains("oblea") || n.contains("discos de masa")) return "Discos de masa"

    // Fallback: nombre capitalizado y limpio (sin perder nombres propios de productos).
    return capitalizar(nombre.trim())
}

private fun dividirNombreCompuesto(nombre: String): List<String> =
    nombre.split(Regex("\\s*,\\s*|\\s+y\\s+", RegexOption.IGNORE_CASE))
        .map { it.trim() }
        .filter { it.length >= 2 }

/**
 * Interpreta una línea de ingrediente («320 g de espaguetis», «1/2 taza de leche»,
 * «Sal y pimienta al gusto»…) extrayendo cantidad, unidad y nombre. Si la línea trae
 * un peso entre paréntesis («2 arepas de maíz (160 g)») se usa ese peso para la compra.
 */
fun parsearIngrediente(linea: String): IngredienteCompra? {
    var texto = linea.trim().trimStart('-', '•', '*', '·').trim()
    if (texto.isBlank()) return null

    // Peso/volumen orientativo entre paréntesis, p. ej. «(160 g)» o «(200 g cocido)».
    var qtyParen: Double? = null
    var unitParen: String? = null
    val parenRegex = Regex("\\(([^)]*)\\)")
    for (match in parenRegex.findAll(texto)) {
        val inner = match.groupValues[1]
        val m = Regex("(?i)(\\d+(?:[.,]\\d+)?)\\s*(kg|kilos?|kilogramos?|gr|gramos?|g|ml|mililitros?|l|litros?)\\b")
            .find(inner)
        if (m != null) {
            qtyParen = m.groupValues[1].replace(',', '.').toDoubleOrNull()
            unitParen = UNIDADES_COMPRA[normalizarAlimento(m.groupValues[2])]
            break
        }
    }

    texto = texto.replace(parenRegex, " ").replace(Regex("\\s+"), " ").trim()
    val sinColetilla = texto
        .replace(Regex("(?i)\\b(al gusto|opcional|para decorar|para servir|para acompañar)\\b.*$"), "")
        .trim().trimEnd(',', '.', ';').trim()
    if (sinColetilla.isBlank()) return null
    texto = sinColetilla
    // Cortar "para ..." del nombre (p. ej. "Aceite para freír")
    Regex("(?i)\\bpara\\b").find(texto)?.let { m ->
        if (m.range.first > 0) texto = texto.substring(0, m.range.first).trim().trimEnd(',', '.').trim()
    }
    if (texto.isBlank()) return null
    // Expresiones sin cantidad delante: «Zumo de 1 limón», «Puñado de fresas (60 g)».
    texto = texto.replace(Regex("(?i)^(zumo|jugo)\\s+de\\s+"), "")
        .replace(Regex("(?i)^puñado\\s+de\\s+"), "")
        .trim()
    if (texto.isBlank()) return null
    val m = Regex("^(\\d+\\s*/\\s*\\d+|\\d+(?:[.,]\\d+)?)\\s*(.*)$").find(texto.trim())
    if (m == null) {
        val nombre = capitalizar(texto.trim().trimEnd(',', '.', ';').trim())
        if (nombre.isBlank() || nombre.length < 2) return null
        return IngredienteCompra(
            nombre = nombre,
            categoria = categoriaIngrediente(nombre),
            cantidad = qtyParen,
            unidad = unitParen,
        )
    }
    val cantTxt = m.groupValues[1].replace(" ", "")
    val cantidadBase = if (cantTxt.contains('/')) {
        val partes = cantTxt.split('/')
        val a = partes.getOrNull(0)?.toDoubleOrNull()
        val b = partes.getOrNull(1)?.toDoubleOrNull()
        if (a != null && b != null && b != 0.0) a / b else null
    } else {
        cantTxt.replace(',', '.').toDoubleOrNull()
    }
    if (cantidadBase == null || cantidadBase <= 0.0) return null
    val resto = m.groupValues[2].trim()
    val tokens = resto.split(Regex("\\s+")).filter { it.isNotBlank() }.toMutableList()
    var unidad = "uds"
    if (tokens.isNotEmpty()) {
        val primeraNorm = normalizarAlimento(tokens[0].trim(',', '.', ';'))
        val canon = UNIDADES_COMPRA[primeraNorm]
        if (canon != null) {
            unidad = canon
            tokens.removeAt(0)
        }
    }
    var nombre = tokens.joinToString(" ").trim().trim(',', '.', ';').trim()
    nombre = nombre.replace(Regex("(?i)^de\\s+"), "").trim()
    if (nombre.isBlank() || nombre.length < 2) return null
    nombre = capitalizar(nombre)
    // El peso/volumen explícito entre paréntesis manda para la compra.
    val cantidad = qtyParen ?: cantidadBase
    val unidadFinal = unitParen ?: unidad
    return IngredienteCompra(nombre = nombre, categoria = categoriaIngrediente(nombre), cantidad = cantidad, unidad = unidadFinal)
}

// ---------------------------------------------------------------------------
// Agregación por ingrediente canónico y unidades
// ---------------------------------------------------------------------------

private data class GrupoCompra(
    val nombre: String,
    val categoria: String,
    val clave: String,
    var gramos: Double = 0.0,
    var tieneGramos: Boolean = false,
    var ml: Double = 0.0,
    var tieneMl: Boolean = false,
    val unidades: LinkedHashMap<String, Double> = LinkedHashMap(),
    var alGusto: Boolean = false,
)

private fun GrupoCompra.sumarGramos(cantidad: Double) {
    if (cantidad <= 0.0) return
    gramos += cantidad
    tieneGramos = true
}

private fun GrupoCompra.sumarMl(cantidad: Double) {
    if (cantidad <= 0.0) return
    ml += cantidad
    tieneMl = true
}

private fun GrupoCompra.sumarUnidad(unidad: String, cantidad: Double) {
    if (cantidad <= 0.0) return
    unidades[unidad] = (unidades[unidad] ?: 0.0) + cantidad
}

private fun agregarIngredienteAlGrupo(
    grupo: GrupoCompra,
    cantidad: Double?,
    unidad: String?,
) {
    if (cantidad == null || cantidad <= 0.0) {
        grupo.alGusto = true
        return
    }
    val u = unidad ?: "uds"
    when (u) {
        "g" -> grupo.sumarGramos(cantidad)
        "kg" -> grupo.sumarGramos(cantidad * 1000.0)
        "ml" -> grupo.sumarMl(cantidad)
        "l" -> grupo.sumarMl(cantidad * 1000.0)
        "pizca" -> grupo.alGusto = true
        "taza", "vaso", "cucharada", "cucharadita", "botella", "cuenco" -> {
            if (grupo.clave in LIQUIDOS) {
                val factor = when (u) {
                    "taza" -> 240.0
                    "vaso" -> 250.0
                    "botella" -> 500.0
                    "cuenco" -> 250.0
                    "cucharada" -> 15.0
                    else -> 5.0
                }
                grupo.sumarMl(cantidad * factor)
            } else {
                val factor = when (u) {
                    "taza" -> GRAMOS_POR_TAZA_SOLIDO[grupo.clave] ?: 200.0
                    "vaso", "cuenco", "botella" -> 200.0
                    "cucharada" -> 14.0
                    else -> 5.0
                }
                grupo.sumarGramos(cantidad * factor)
            }
        }
        "uds" -> {
            if (grupo.clave in UNIDADES_PREFERIDAS) {
                grupo.sumarUnidad("uds", cantidad)
            } else {
                val porPieza = GRAMOS_POR_PIEZA[grupo.clave]
                if (porPieza != null) grupo.sumarGramos(cantidad * porPieza)
                else grupo.sumarUnidad("uds", cantidad)
            }
        }
        "lata" -> {
            val porLata = GRAMOS_POR_LATA[grupo.clave]
            if (porLata != null) grupo.sumarGramos(cantidad * porLata)
            else grupo.sumarUnidad("lata", cantidad)
        }
        "loncha" -> {
            val porLoncha = GRAMOS_POR_LONCHA[grupo.clave]
            if (porLoncha != null) grupo.sumarGramos(cantidad * porLoncha)
            else grupo.sumarUnidad("loncha", cantidad)
        }
        "rebanada" -> {
            val porRebanada = GRAMOS_POR_REBANADA[grupo.clave]
            if (porRebanada != null) grupo.sumarGramos(cantidad * porRebanada)
            else grupo.sumarUnidad("rebanada", cantidad)
        }
        "sobre" -> {
            if (grupo.clave == "levadura") grupo.sumarGramos(cantidad * 7.0)
            else grupo.sumarUnidad("sobre", cantidad)
        }
        "punado" -> {
            val porPuñado = GRAMOS_POR_PUNADO[grupo.clave]
            if (porPuñado != null) grupo.sumarGramos(cantidad * porPuñado)
            else grupo.sumarUnidad("punado", cantidad)
        }
        "placa" -> {
            if (grupo.clave == "pasta") grupo.sumarGramos(cantidad * 15.0)
            else grupo.sumarUnidad("placa", cantidad)
        }
        else -> grupo.sumarUnidad(u, cantidad)
    }
}

private fun textoCantidad(grupo: GrupoCompra): String {
    val partes = mutableListOf<String>()
    if (grupo.tieneGramos && grupo.gramos > 0.0) {
        partes += if (grupo.gramos >= 1000.0) {
            "${numeroCorto(grupo.gramos / 1000.0)} kg"
        } else {
            "${numeroCorto(grupo.gramos)} g"
        }
    }
    if (grupo.tieneMl && grupo.ml > 0.0) {
        partes += if (grupo.ml >= 1000.0) {
            "${numeroCorto(grupo.ml / 1000.0)} l"
        } else {
            "${numeroCorto(grupo.ml)} ml"
        }
    }
    for ((unidad, cantidad) in grupo.unidades) {
        if (cantidad > 0.0) partes += "${numeroCorto(cantidad)} ${unidadDisplay(unidad, cantidad)}"
    }
    if (partes.isEmpty()) return "al gusto"
    val texto = partes.joinToString(" + ")
    return if (grupo.alGusto) "$texto + al gusto" else texto
}

/**
 * Agrega ingredientes de una o varias recetas/plan (cada uno con su factor de escala:
 * 1.0 = receta entera; raciones/racionesReceta = una porción del plan) unificando
 * presentaciones del mismo ingrediente («pechuga de pollo», «pollo desmenuzado» → «Pollo»)
 * y convirtiendo unidades compatibles a gramos o mililitros para mostrar una sola cantidad.
 */
fun agregarIngredientes(entradas: List<Pair<String, Double>>): List<ItemCompra> {
    val grupos = LinkedHashMap<String, GrupoCompra>()
    for ((linea, factor) in entradas) {
        if (factor <= 0.0) continue
        val base = parsearIngrediente(linea) ?: continue
        val componentes = if (base.cantidad == null) dividirNombreCompuesto(base.nombre) else listOf(base.nombre)
        for (componente in componentes) {
            val canon = canonizarIngrediente(componente) ?: continue
            val clave = normalizarAlimento(canon)
            val grupo = grupos.getOrPut(clave) {
                GrupoCompra(nombre = canon, categoria = categoriaIngrediente(canon), clave = clave)
            }
            agregarIngredienteAlGrupo(
                grupo,
                base.cantidad?.times(factor),
                base.unidad,
            )
        }
    }
    return grupos.values.map { g ->
        // Formatear kg para pesos >= 1000 g (p. ej. 1,5 kg) manteniendo g para el resto.
        val texto = if (g.tieneGramos && g.gramos >= 1000.0) {
            val partes = mutableListOf("${numeroCorto(g.gramos / 1000.0)} kg")
            if (g.tieneMl && g.ml > 0.0) {
                partes += if (g.ml >= 1000.0) "${numeroCorto(g.ml / 1000.0)} l" else "${numeroCorto(g.ml)} ml"
            }
            for ((unidad, cantidad) in g.unidades) {
                if (cantidad > 0.0) partes += "${numeroCorto(cantidad)} ${unidadDisplay(unidad, cantidad)}"
            }
            if (g.alGusto) partes.joinToString(" + ") + " + al gusto" else partes.joinToString(" + ")
        } else {
            textoCantidad(g)
        }
        ItemCompra(nombre = g.nombre, categoria = g.categoria, cantidadTexto = texto)
    }.sortedWith(
        compareBy<ItemCompra> { item ->
            CATEGORIAS_COMPRA.indexOf(item.categoria).let { if (it >= 0) it else CATEGORIAS_COMPRA.lastIndex }
        }.thenBy { normalizarAlimento(it.nombre) }.thenBy { it.cantidadTexto }
    )
}
