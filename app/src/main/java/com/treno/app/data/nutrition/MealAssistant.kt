package com.treno.app.data.nutrition

import com.treno.app.data.entity.FoodItemEntity
import com.treno.app.data.model.FuenteAlimento
import com.treno.app.data.model.OrigenComida
import com.treno.app.data.model.TipoComida

/** Estado de un alimento dentro de la vista previa del asistente de comidas. */
enum class EstadoAsistente { LISTO, ELEGIR, PORCION, NO_ENCONTRADO }

/** Gramos aproximados por unidad casera cuando el alimento no define su propia unidad. */
val GRAMOS_POR_UNIDAD: Map<String, Double> = mapOf(
    "taza" to 200.0,
    "vaso" to 250.0,
    "cucharada" to 14.0,
    "cucharadita" to 5.0,
    "rebanada" to 30.0,
    "loncha" to 25.0,
    "plato" to 350.0,
    "porcion" to 100.0,
    "lata" to 120.0,
    "cuenco" to 250.0,
    "botella" to 500.0,
    "punado" to 30.0,
    "pieza" to 80.0,
    "unidad" to 100.0,
)

/** Normaliza la unidad habitual de un alimento a la misma clave que usa el parser. */
fun normalizarUnidadHabitual(unidad: String?): String? {
    val n = normalizarAlimento(unidad ?: return null).trim()
    if (n.isEmpty()) return null
    return when (n) {
        "g", "gr", "gramo", "gramos" -> "g"
        "ml", "cc", "mililitro", "mililitros" -> "ml"
        "taza", "tazas" -> "taza"
        "vaso", "vasos" -> "vaso"
        "cucharada", "cucharadas", "cda", "cdas" -> "cucharada"
        "cucharadita", "cucharaditas", "cdta", "cdtas" -> "cucharadita"
        "rebanada", "rebanadas", "tajada", "tajadas", "rodaja", "rodajas" -> "rebanada"
        "loncha", "lonchas" -> "loncha"
        "plato", "platos" -> "plato"
        "porcion", "porciones", "racion", "raciones" -> "porcion"
        "lata", "latas" -> "lata"
        "cuenco", "cuencos" -> "cuenco"
        "botella", "botellas" -> "botella"
        "punado", "punados" -> "punado"
        "pieza", "piezas" -> "pieza"
        "unidad", "unidades" -> "unidad"
        else -> n
    }
}

/**
 * Gramos que corresponden a una porción de [food].
 * - [unidad] nula = unidades/piezas (usa la unidad habitual del alimento o 100 g).
 * - `"g"` / `"ml"` = gramos/mililitros exactos (el tamaño no altera una cantidad en gramos).
 * - Otras unidades: si coinciden con la unidad habitual del alimento usan sus gramos;
 *   si no, la tabla [GRAMOS_POR_UNIDAD].
 * - El [tamano] (pequeña/mediana/grande) multiplica por su factor.
 * Devuelve null si no se indicó ni cantidad ni tamaño (falta la porción).
 */
fun gramosPara(
    food: FoodItemEntity,
    cantidad: Double?,
    unidad: String?,
    tamano: TamanoPorcion?,
): Double? {
    if (cantidad == null && tamano == null) return null
    val n = cantidad ?: 1.0
    if (!n.isFinite() || n <= 0.0) return null
    val base = when (unidad) {
        "g", "ml" -> n
        null -> n * ((food.gramosPorUnidad ?: 0.0).takeIf { it > 0.0 } ?: 100.0)
        else -> {
            val habitual = normalizarUnidadHabitual(food.unidadHabitual)
            val gramosUnidad = if (habitual == unidad && (food.gramosPorUnidad ?: 0.0) > 0.0) {
                food.gramosPorUnidad!!
            } else {
                GRAMOS_POR_UNIDAD[unidad] ?: 100.0
            }
            n * gramosUnidad
        }
    }
    val factor = if (unidad == "g" || unidad == "ml") 1.0 else (tamano?.factor ?: 1.0)
    val gramos = base * factor
    return if (gramos > 0.0) redondear1(gramos) else null
}

/** Opciones rápidas Pequeña / Mediana / Grande para un alimento pendiente de porción. */
data class PorcionRapida(val tamano: TamanoPorcion, val gramos: Double)

fun porcionesRapidas(food: FoodItemEntity): List<PorcionRapida> =
    listOf(TamanoPorcion.PEQUENO, TamanoPorcion.MEDIANO, TamanoPorcion.GRANDE).map { tam ->
        PorcionRapida(tam, gramosPara(food, 1.0, null, tam) ?: 100.0)
    }

/** Etiqueta legible de la unidad usada al registrar: «g», «taza», «unidad»… */
fun etiquetaUnidad(unidad: String?, food: FoodItemEntity?): String = when (unidad) {
    null -> food?.unidadHabitual?.trim()?.takeIf { it.isNotBlank() } ?: "unidad"
    "g" -> "g"
    "ml" -> "ml"
    else -> unidad
}

// ---------------------------------------------------------------------------
// Resolución de nombres contra la biblioteca local/caché (sin red)
// ---------------------------------------------------------------------------

data class ResolucionAlimento(
    /** Alimento elegido automáticamente (null si hay ambigüedad o no se encontró). */
    val food: FoodItemEntity?,
    /** Candidatos ordenados; si [ambiguo] es true son las opciones que se preguntan. */
    val candidatos: List<FoodItemEntity> = emptyList(),
    val ambiguo: Boolean = false,
)

/** Variantes de un nombre normalizado probando a quitar la «s»/«es» del plural (arepas → arepa). */
fun variantesBusqueda(normalizada: String): List<String> {
    val tokens = normalizada.split(" ").filter { it.isNotBlank() }
    if (tokens.isEmpty()) return listOf(normalizada)
    fun singularSimple(t: String): String = if (t.length > 3 && t.endsWith("s")) t.dropLast(1) else t
    fun singularFuerte(t: String): String = when {
        t.length > 4 && t.endsWith("es") -> t.dropLast(2)
        t.length > 3 && t.endsWith("s") -> t.dropLast(1)
        else -> t
    }
    return listOf(
        normalizada,
        tokens.joinToString(" ") { singularSimple(it) },
        tokens.joinToString(" ") { singularFuerte(it) },
    ).distinct()
}

/**
 * Resuelve un nombre hablado/escrito contra los alimentos locales y propios (sin Open Food Facts):
 * 1. Si hay alias recordado para ese nombre, se usa directamente.
 * 2. Se puntúan los alimentos con [rankFoodsScored] probando el texto y sus variantes en plural.
 * 3. Si los dos primeros candidatos empatan (diferencia ≤ 8 puntos) se considera ambiguo y
 *    se devuelven las opciones para preguntar (p. ej. «buñuelo» fuera de Colombia/México,
 *    o «arepa» entre arepa de maíz y arepa con queso).
 */
fun resolverAlimento(
    alimentos: List<FoodItemEntity>,
    consulta: String,
    pais: String?,
    aliasId: Long? = null,
): ResolucionAlimento {
    val q = normalizarAlimento(consulta)
    if (q.isBlank()) return ResolucionAlimento(null)
    val biblioteca = alimentos.filter { it.fuente != FuenteAlimento.OPEN_FOOD_FACTS }
    if (aliasId != null) {
        val aliased = biblioteca.firstOrNull { it.id == aliasId } ?: alimentos.firstOrNull { it.id == aliasId }
        if (aliased != null) return ResolucionAlimento(food = aliased, candidatos = listOf(aliased))
    }
    if (biblioteca.isEmpty()) return ResolucionAlimento(null)
    val porClave = LinkedHashMap<String, ScoredFood>()
    fun clave(item: FoodItemEntity): String =
        if (item.id != 0L) "id:${item.id}"
        else "${item.fuente.name}:${item.nombreNormalizado}:${item.pais.orEmpty()}"
    variantesBusqueda(q).forEach { variante ->
        rankFoodsScored(biblioteca, variante, pais, limit = 12).forEach { scored ->
            val k = clave(scored.item)
            val actual = porClave[k]
            if (actual == null || scored.puntos > actual.puntos) porClave[k] = scored
        }
    }
    val ordenados = porClave.values.sortedWith(
        compareByDescending<ScoredFood> { it.puntos }
            .thenBy { it.item.nombreNormalizado }
            .thenBy { it.item.nombre }
    )
    if (ordenados.isEmpty()) return ResolucionAlimento(null)
    val primero = ordenados.first()
    // Solo compiten por ambigüedad los candidatos con el mismo tipo de coincidencia
    // (exacta / empieza por / contiene / solo tokens). Dentro de ellos, si el segundo está
    // a ≤ 40 puntos del primero (p. ej. mismo plato de otro país o básico vs local), se pregunta.
    val mismoNivel = ordenados.filter { it.nivel == primero.nivel }
    val segundo = mismoNivel.getOrNull(1)
    val ambiguo = segundo != null && segundo.puntos >= primero.puntos - 40
    return if (ambiguo) {
        val opciones = mismoNivel.filter { it.puntos >= primero.puntos - 40 }.take(4).map { it.item }
        ResolucionAlimento(food = null, candidatos = opciones, ambiguo = true)
    } else {
        ResolucionAlimento(food = primero.item, candidatos = ordenados.take(5).map { it.item }, ambiguo = false)
    }
}

// ---------------------------------------------------------------------------
// Vista previa del asistente
// ---------------------------------------------------------------------------

/** Un alimento dentro de la interpretación de una frase, con su porción ya calculada. */
data class AssistantFoodItem(
    val clave: Int,
    val textoOriginal: String,
    val nombreBuscado: String,
    val cantidad: Double?,
    val unidad: String?,
    val tamano: TamanoPorcion?,
    val food: FoodItemEntity? = null,
    val gramos: Double? = null,
    val candidatos: List<FoodItemEntity> = emptyList(),
    /** true cuando el usuario debe elegir entre [candidatos] (ambigüedad o «Cambiar alimento»). */
    val eligiendo: Boolean = false,
) {
    val estado: EstadoAsistente
        get() = when {
            eligiendo -> EstadoAsistente.ELEGIR
            food == null -> EstadoAsistente.NO_ENCONTRADO
            gramos == null || gramos <= 0.0 -> EstadoAsistente.PORCION
            else -> EstadoAsistente.LISTO
        }

    val kcal: Double get() = food?.let { kcalForGrams(it, gramos ?: 0.0) } ?: 0.0
    val proteG: Double get() = food?.let { macroPorGramos(it.prote100, gramos ?: 0.0) } ?: 0.0
    val carbG: Double get() = food?.let { macroPorGramos(it.carb100, gramos ?: 0.0) } ?: 0.0
    val grasG: Double get() = food?.let { macroPorGramos(it.grasa100, gramos ?: 0.0) } ?: 0.0
    val fibraG: Double get() = food?.let { macroPorGramos(it.fibra100, gramos ?: 0.0) } ?: 0.0
}

/** Frase interpretada: tipo de comida, origen y alimentos detectados. */
data class MealInterpretation(
    val original: String,
    val tipoComida: TipoComida,
    val origen: OrigenComida,
    val items: List<AssistantFoodItem> = emptyList(),
    val aviso: String? = null,
) {
    val pendientes: Int get() = items.count { it.estado != EstadoAsistente.LISTO }
    val totales: MealTotals
        get() = MealTotals(
            kcal = items.sumOf { it.kcal },
            proteG = items.sumOf { it.proteG },
            carbG = items.sumOf { it.carbG },
            grasG = items.sumOf { it.grasG },
            fibraG = items.sumOf { it.fibraG },
        )
}

/** Elige un alimento para un ítem (candidato, búsqueda o alimento propio) y calcula su porción. */
fun AssistantFoodItem.elegirAlimento(
    food: FoodItemEntity,
    candidatos: List<FoodItemEntity> = this.candidatos,
): AssistantFoodItem {
    val lista = (listOf(food) + candidatos).distinctBy {
        if (it.id != 0L) "id:${it.id}" else "${it.fuente.name}:${it.nombreNormalizado}:${it.pais.orEmpty()}"
    }
    return copy(
        food = food,
        gramos = gramosPara(food, cantidad, unidad, tamano),
        candidatos = lista,
        eligiendo = false,
    )
}

/** Fija los gramos de un ítem (porción rápida, gramos exactos o edición manual). */
fun AssistantFoodItem.conGramos(gramos: Double): AssistantFoodItem {
    if (!gramos.isFinite() || gramos <= 0.0) return this
    return copy(gramos = redondear1(gramos), eligiendo = false)
}

/** Abre la lista de candidatos para «Cambiar alimento». */
fun AssistantFoodItem.abrirEleccion(): AssistantFoodItem = copy(eligiendo = true)

/** Datos que se guardan al confirmar el asistente. */
data class AssistantConfirmItem(
    val foodId: Long,
    val nombreBuscado: String,
    val cantidad: Double,
    val unidad: String,
    val gramos: Double,
)

/** Convierte un ítem listo en el alimento que se añadirá al diario; null si falta algo. */
fun AssistantFoodItem.aConfirmar(): AssistantConfirmItem? {
    if (estado != EstadoAsistente.LISTO) return null
    val f = food ?: return null
    val g = gramos ?: return null
    if (f.id <= 0L || g <= 0.0) return null
    val unidadFinal = etiquetaUnidad(unidad, f).take(30)
    val cantidadFinal = when (unidad) {
        "g", "ml" -> g
        else -> cantidad ?: 1.0
    }
    return AssistantConfirmItem(
        foodId = f.id,
        nombreBuscado = nombreBuscado,
        cantidad = cantidadFinal,
        unidad = unidadFinal,
        gramos = g,
    )
}

/**
 * Aplica una respuesta hablada/escrita cuando la vista previa está esperando algo
 * (elegir entre candidatos o indicar la porción de un alimento pendiente).
 */
data class RespuestaAsistente(
    val interpretacion: MealInterpretation,
    val feedback: String,
    val aplicada: Boolean,
)

fun aplicarRespuestaAsistente(
    actual: MealInterpretation,
    respuesta: String,
    pais: String?,
): RespuestaAsistente {
    val pendiente = actual.items.firstOrNull {
        it.estado == EstadoAsistente.ELEGIR || it.estado == EstadoAsistente.PORCION
    }
    if (pendiente == null) {
        val texto = if (actual.pendientes > 0) {
            "Crea el alimento propio que falta o quítalo de la vista previa para poder confirmar."
        } else {
            "Todos los alimentos están listos para confirmar."
        }
        return RespuestaAsistente(actual, texto, false)
    }
    val idx = actual.items.indexOf(pendiente)
    fun actualizar(nuevo: AssistantFoodItem, texto: String, aplicada: Boolean = true): RespuestaAsistente {
        val lista = actual.items.toMutableList().also { it[idx] = nuevo }
        return RespuestaAsistente(actual.copy(items = lista), texto, aplicada)
    }
    when (pendiente.estado) {
        EstadoAsistente.ELEGIR -> {
            val q = normalizarAlimento(respuesta)
            if (q.isBlank()) {
                return RespuestaAsistente(
                    actual,
                    "Dime cuál: ${pendiente.candidatos.joinToString(" / ") { it.nombre }}.",
                    false,
                )
            }
            val elegido = pendiente.candidatos.firstOrNull { normalizarAlimento(it.nombre) == q }
                ?: rankFoods(pendiente.candidatos, q, pais, limit = 1).firstOrNull()
                ?: variantesBusqueda(q).drop(1).firstNotNullOfOrNull { variante ->
                    rankFoods(pendiente.candidatos, variante, pais, limit = 1).firstOrNull()
                }
            if (elegido == null) {
                return RespuestaAsistente(
                    actual,
                    "No he reconocido esa opción para «${pendiente.nombreBuscado}». " +
                        "Elige entre: ${pendiente.candidatos.take(4).joinToString(" / ") { it.nombre }}.",
                    false,
                )
            }
            val nuevo = pendiente.elegirAlimento(elegido, pendiente.candidatos)
            val texto = if (nuevo.estado == EstadoAsistente.PORCION) {
                "«${elegido.nombre}» elegido. Ahora dime la porción (p. ej. mediana, 2 o 200 g)."
            } else {
                "«${elegido.nombre}» elegido."
            }
            return actualizar(nuevo, texto)
        }

        EstadoAsistente.PORCION -> {
            val food = pendiente.food ?: return RespuestaAsistente(actual, "No he podido identificar ese alimento.", false)
            val pf = parsearFragmento(respuesta)
            val hayPorcion = pf != null && (pf.cantidad != null || pf.unidad != null || pf.tamano != null)
            if (hayPorcion && pf != null) {
                val gramos = gramosPara(food, pf.cantidad, pf.unidad, pf.tamano)
                if (gramos != null) {
                    return actualizar(
                        pendiente.conGramos(gramos),
                        "«${food.nombre}»: ${numeroCorto(gramos)} g.",
                    )
                }
            }
            // ¿Quiso cambiar de alimento? («mejor arepa con queso»)
            val q = normalizarAlimento(pf?.nombre.orEmpty())
            if (q.isNotBlank()) {
                val opciones = (listOf(food) + pendiente.candidatos).distinctBy { it.id }
                val otro = rankFoods(opciones, q, pais, limit = 1).firstOrNull()
                    ?: variantesBusqueda(q).drop(1).firstNotNullOfOrNull { v -> rankFoods(opciones, v, pais, limit = 1).firstOrNull() }
                if (otro != null && otro.id != food.id) {
                    val nuevo = pendiente.elegirAlimento(otro, pendiente.candidatos)
                    val texto = if (nuevo.estado == EstadoAsistente.PORCION) {
                        "«${otro.nombre}» elegido. Ahora dime la porción (p. ej. mediana, 2 o 200 g)."
                    } else {
                        "«${otro.nombre}» elegido."
                    }
                    return actualizar(nuevo, texto)
                }
            }
            val opciones = porcionesRapidas(food)
                .joinToString(" · ") { "${it.tamano.label} ≈ ${numeroCorto(it.gramos)} g" }
            return RespuestaAsistente(
                actual,
                "No he entendido la porción de «${food.nombre}». Prueba con $opciones o «200 g».",
                false,
            )
        }

        else -> return RespuestaAsistente(actual, "No hay nada pendiente.", false)
    }
}

private fun numeroCorto(valor: Double): String =
    String.format(java.util.Locale.forLanguageTag("es-ES"), "%.1f", valor).removeSuffix(",0")
