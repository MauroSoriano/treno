package com.treno.app.data.nutrition

import com.treno.app.data.entity.FoodItemEntity
import com.treno.app.data.entity.MealEntryEntity
import com.treno.app.data.entity.MealItemEntity
import com.treno.app.data.model.FuenteAlimento
import com.treno.app.data.model.TipoComida
import kotlin.math.round

/** Filtros de la pantalla «Mis alimentos». */
enum class FiltroMisAlimentos(val label: String) {
    TODOS("Todos"),
    FAVORITOS("Favoritos"),
    RECIENTES("Recientes"),
    PROPIOS("Propios"),
}

/** Datos para crear un alimento propio (valores por 100 g/ml). */
data class CustomFoodInput(
    val nombre: String,
    val kcal100: Double,
    val prote100: Double,
    val carb100: Double,
    val grasa100: Double,
    val fibra100: Double = 0.0,
    val unidadHabitual: String? = null,
    val gramosPorUnidad: Double? = null,
)

/** Unidad de porción seleccionable al registrar un alimento. */
data class UnidadPorcion(
    val id: String,
    val etiqueta: String,
    val gramosPorUnidad: Double,
)

/** Totales de nutrientes de una comida o de un día. */
data class MealTotals(
    val kcal: Double = 0.0,
    val proteG: Double = 0.0,
    val carbG: Double = 0.0,
    val grasG: Double = 0.0,
    val fibraG: Double = 0.0,
)

/** Una comida del día con sus alimentos registrados. */
data class MealBlock(
    val meal: MealEntryEntity,
    val items: List<MealItemEntity>,
) {
    val totalKcal: Double get() = items.sumOf { it.kcal }
}

/** Diario de un día: comidas agrupadas por tipo y totales. */
data class DayDiary(
    val fecha: Long,
    val comidas: List<MealBlock> = emptyList(),
    val totals: MealTotals = MealTotals(),
) {
    val totalItems: Int get() = comidas.sumOf { it.items.size }
}

fun macroPorGramos(valor100: Double, gramos: Double): Double =
    if (gramos <= 0.0) 0.0 else valor100 * gramos / 100.0

fun redondear1(valor: Double): Double = round(valor * 10.0) / 10.0

fun totalsDe(items: List<MealItemEntity>): MealTotals = MealTotals(
    kcal = items.sumOf { it.kcal },
    proteG = items.sumOf { it.proteG },
    carbG = items.sumOf { it.carbG },
    grasG = items.sumOf { it.grasG },
    fibraG = items.sumOf { it.fibraG },
)

/** Agrupa comidas y alimentos de una fecha en el orden Desayuno → Almuerzo → Cena → Snack. */
fun buildDayDiary(
    fecha: Long,
    meals: List<MealEntryEntity>,
    items: List<MealItemEntity>,
): DayDiary {
    val itemsPorComida = items.groupBy { it.mealId }
    val bloques = meals
        .filter { !itemsPorComida[it.id].isNullOrEmpty() }
        .sortedWith(compareBy<MealEntryEntity> { it.tipoComida.ordinal }.thenBy { it.id })
        .map { meal ->
            MealBlock(
                meal = meal,
                items = itemsPorComida[meal.id].orEmpty().sortedBy { it.id },
            )
        }
    return DayDiary(fecha = fecha, comidas = bloques, totals = totalsDe(items))
}

/** Unidades disponibles para escribir una porción de [food]: gramos y su unidad habitual si la tiene. */
fun unidadesPorcion(food: FoodItemEntity): List<UnidadPorcion> = buildList {
    add(UnidadPorcion("g", "Gramos (g)", 1.0))
    val unidad = food.unidadHabitual?.trim().orEmpty()
    val gramos = food.gramosPorUnidad
    if (unidad.isNotBlank() && gramos != null && gramos > 0.0) {
        val g = redondear1(gramos)
        val visible = g.toString().removeSuffix(".0")
        add(UnidadPorcion(unidad, "$unidad (~$visible g)", gramos))
    }
}

/** Porción inicial al añadir un alimento: 1 unidad habitual si existe; si no, 100 g. */
fun porcionPorDefecto(food: FoodItemEntity): Pair<UnidadPorcion, Double> {
    val opciones = unidadesPorcion(food)
    val propia = opciones.firstOrNull { it.id != "g" }
    return if (propia != null) propia to 1.0 else opciones.first() to 100.0
}

fun gramosDePorcion(cantidad: Double, unidad: UnidadPorcion): Double =
    (cantidad.coerceAtLeast(0.0) * unidad.gramosPorUnidad)

/** Hora local → comida sugerida (Desayuno 5–10, Almuerzo 11–15, Cena 16–21, Snack resto). */
fun tipoComidaPorHora(hora: Int): TipoComida = when (hora) {
    in 5..10 -> TipoComida.DESAYUNO
    in 11..15 -> TipoComida.ALMUERZO
    in 16..21 -> TipoComida.CENA
    else -> TipoComida.SNACK
}

/** Filtra «Mis alimentos» por Favoritos/Recientes/Propios/Todos y por texto. */
fun filtrarMisAlimentos(
    items: List<FoodItemEntity>,
    filtro: FiltroMisAlimentos,
    query: String,
): List<FoodItemEntity> {
    val q = normalizarAlimento(query)
    val tokens = q.split(Regex("\\s+")).filter { it.isNotBlank() }
    val filtrados = items.filter { item ->
        val cumpleFiltro = when (filtro) {
            FiltroMisAlimentos.TODOS -> true
            FiltroMisAlimentos.FAVORITOS -> item.esFavorito
            FiltroMisAlimentos.RECIENTES -> item.ultimoUsoMillis != null
            FiltroMisAlimentos.PROPIOS -> item.fuente == FuenteAlimento.USUARIO
        }
        if (!cumpleFiltro) return@filter false
        if (tokens.isEmpty()) return@filter true
        val nombre = item.nombreNormalizado.ifBlank { normalizarAlimento(item.nombre) }
        tokens.all { nombre.contains(it) }
    }
    return when (filtro) {
        FiltroMisAlimentos.RECIENTES -> filtrados.sortedWith(
            compareByDescending<FoodItemEntity> { it.ultimoUsoMillis ?: 0L }
                .thenBy { it.nombreNormalizado }
        )
        else -> filtrados.sortedWith(
            compareByDescending<FoodItemEntity> { it.esFavorito }
                .thenByDescending { it.vecesUsado }
                .thenBy { it.nombreNormalizado }
        )
    }
}
