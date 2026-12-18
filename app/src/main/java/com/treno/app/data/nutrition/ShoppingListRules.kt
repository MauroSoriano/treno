package com.treno.app.data.nutrition

import java.util.Locale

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
    "cucharada" to "cucharada", "cucharadas" to "cucharada", "cda" to "cucharada", "cdas" to "cucharada",
    "cucharadita" to "cucharadita", "cucharaditas" to "cucharadita", "cdta" to "cucharadita", "cdtas" to "cucharadita",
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
    val redondeado = kotlin.math.round(valor * 100.0) / 100.0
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
)
private val CATEGORIA_CEREALES = listOf(
    "arroz", "pasta", "espagueti", "pan", "avena", "harina", "tortilla", "quinoa", "fideo",
    "maicena", "almidon", "cuscus", "bulgur", "copos", "cereal", "galleta", "hojaldre", "semola",
    "macarron", "tallarin", "risotto", "arboreo", "pan rallado", "pan de hamburguesa", "panes",
    "biscote", "tostada", "tortitas", "arepa",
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
    "piloncillo", "panela", "guascas", "alga", "wasabi", "sesamo", "sésamo",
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
    if (n.contains("jedia verde") || n.contains("judia verde") || n.contains("judias verdes") || n.contains("judías verdes")) return "Verduras y frutas"
    if (n.contains("pan rallado") || n.contains("pan de hamburguesa")) return "Cereales y pan"
    if (n.contains("pure de tomate") || n.contains("tomate triturado") || n.contains("tomate frito")) return "Despensa"
    if (n.contains("queso")) return "Lácteos y huevos"
    if (contieneClave(n, CATEGORIA_VERDURAS)) return "Verduras y frutas"
    if (contieneClave(n, CATEGORIA_LACTEOS)) return "Lácteos y huevos"
    if (contieneClave(n, CATEGORIA_PROTEINAS)) return "Proteínas"
    if (contieneClave(n, CATEGORIA_CEREALES)) return "Cereales y pan"
    if (contieneClave(n, CATEGORIA_BEBIDAS)) return "Bebidas"
    if (contieneClave(n, CATEGORIA_DESPENSA)) return "Despensa"
    return "Otros"
}

/**
 * Interpreta una línea de ingrediente («320 g de espaguetis», «1/2 taza de leche»,
 * «Sal y pimienta al gusto»…) extrayendo cantidad, unidad y nombre.
 */
fun parsearIngrediente(linea: String): IngredienteCompra? {
    var texto = linea.trim().trimStart('-', '•', '*', '·').trim()
    if (texto.isBlank()) return null
    texto = texto.replace(Regex("\\([^)]*\\)"), " ").replace(Regex("\\s+"), " ").trim()
    // Quitar coletillas: "al gusto", "opcional", "para decorar"...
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
    val m = Regex("^(\\d+\\s*/\\s*\\d+|\\d+(?:[.,]\\d+)?)\\s*(.*)$").find(texto)
    if (m == null) {
        val nombre = capitalizar(texto.trim().trimEnd(',', '.', ';').trim())
        if (nombre.isBlank() || nombre.length < 2) return null
        return IngredienteCompra(nombre = nombre, categoria = categoriaIngrediente(nombre), cantidad = null, unidad = null)
    }
    val cantTxt = m.groupValues[1].replace(" ", "")
    val cantidad = if (cantTxt.contains('/')) {
        val partes = cantTxt.split('/')
        val a = partes.getOrNull(0)?.toDoubleOrNull()
        val b = partes.getOrNull(1)?.toDoubleOrNull()
        if (a != null && b != null && b != 0.0) a / b else null
    } else {
        cantTxt.replace(',', '.').toDoubleOrNull()
    }
    if (cantidad == null || cantidad <= 0.0) return null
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
    return IngredienteCompra(nombre = nombre, categoria = categoriaIngrediente(nombre), cantidad = cantidad, unidad = unidad)
}

private fun claveIngrediente(nombre: String): String {
    val tokens = normalizarAlimento(nombre).split(Regex("\\s+")).filter { it.isNotBlank() }
    val alias = mapOf("limones" to "limon", "limone" to "limon", "limon" to "limon", "huevos" to "huevo", "huevo" to "huevo")
    return tokens.joinToString(" ") { t ->
        alias[t] ?: if (t.length > 3 && t.endsWith("s")) t.dropLast(1) else t
    }
}

/**
 * Agrega ingredientes de una o varias recetas/plan (cada uno con su factor de escala:
 * 1.0 = receta entera; raciones/racionesReceta = una porción del plan) sumando cantidades
 * por nombre y unidad, y agrupando por categorías.
 */
fun agregarIngredientes(entradas: List<Pair<String, Double>>): List<ItemCompra> {
    data class Grupo(
        var nombre: String,
        val categoria: String,
        val unidad: String,
        var cantidad: Double,
        var tieneCantidad: Boolean,
    )

    val grupos = LinkedHashMap<String, Grupo>()
    for ((linea, factor) in entradas) {
        if (factor <= 0.0) continue
        val ing = parsearIngrediente(linea) ?: continue
        val unidad = ing.unidad ?: "al_gusto"
        val clave = claveIngrediente(ing.nombre) + "|" + unidad
        val actual = grupos[clave]
        if (actual == null) {
            grupos[clave] = Grupo(
                nombre = ing.nombre,
                categoria = ing.categoria,
                unidad = unidad,
                cantidad = (ing.cantidad ?: 0.0) * factor,
                tieneCantidad = ing.cantidad != null,
            )
        } else if (ing.cantidad != null) {
            actual.cantidad += ing.cantidad * factor
            actual.tieneCantidad = true
        }
    }
    return grupos.values.map { g ->
        val texto = if (!g.tieneCantidad || g.cantidad <= 0.0) {
            "al gusto"
        } else {
            val num = numeroCorto(g.cantidad)
            if (g.unidad == "al_gusto") num else "$num ${unidadDisplay(g.unidad, g.cantidad)}"
        }
        ItemCompra(nombre = g.nombre, categoria = g.categoria, cantidadTexto = texto)
    }.sortedWith(
        compareBy<ItemCompra> { item ->
            CATEGORIAS_COMPRA.indexOf(item.categoria).let { if (it >= 0) it else CATEGORIAS_COMPRA.lastIndex }
        }.thenBy { normalizarAlimento(it.nombre) }.thenBy { it.cantidadTexto }
    )
}
