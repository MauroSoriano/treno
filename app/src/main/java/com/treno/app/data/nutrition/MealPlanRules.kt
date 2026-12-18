package com.treno.app.data.nutrition

import com.treno.app.data.entity.MealPlanEntity
import com.treno.app.data.entity.MealPlanMealEntity
import com.treno.app.data.entity.SavedMealItemEntity
import com.treno.app.data.model.TipoComida
import kotlin.math.abs

/** Aptitud de un plato para una franja del plan (desayuno, comida principal o merienda). */
enum class AptitudPlan { DESAYUNO, PRINCIPAL, SNACK }

/** Franja de comida de un día del plan, con la parte del objetivo diario que le corresponde. */
data class PlanSlot(
    val tipoComida: TipoComida,
    val etiqueta: String,
    val fraccion: Double,
    val aptitud: AptitudPlan,
)

/** Franjas de comida según cuántas comidas al día consume el usuario (2–6). */
fun slotsDelDia(comidasPorDia: Int): List<PlanSlot> = when (comidasPorDia.coerceIn(2, 6)) {
    2 -> listOf(
        PlanSlot(TipoComida.ALMUERZO, "Almuerzo", 0.55, AptitudPlan.PRINCIPAL),
        PlanSlot(TipoComida.CENA, "Cena", 0.45, AptitudPlan.PRINCIPAL),
    )
    3 -> listOf(
        PlanSlot(TipoComida.DESAYUNO, "Desayuno", 0.25, AptitudPlan.DESAYUNO),
        PlanSlot(TipoComida.ALMUERZO, "Almuerzo", 0.40, AptitudPlan.PRINCIPAL),
        PlanSlot(TipoComida.CENA, "Cena", 0.35, AptitudPlan.PRINCIPAL),
    )
    4 -> listOf(
        PlanSlot(TipoComida.DESAYUNO, "Desayuno", 0.25, AptitudPlan.DESAYUNO),
        PlanSlot(TipoComida.ALMUERZO, "Almuerzo", 0.35, AptitudPlan.PRINCIPAL),
        PlanSlot(TipoComida.SNACK, "Merienda", 0.10, AptitudPlan.SNACK),
        PlanSlot(TipoComida.CENA, "Cena", 0.30, AptitudPlan.PRINCIPAL),
    )
    5 -> listOf(
        PlanSlot(TipoComida.DESAYUNO, "Desayuno", 0.22, AptitudPlan.DESAYUNO),
        PlanSlot(TipoComida.SNACK, "Media mañana", 0.08, AptitudPlan.SNACK),
        PlanSlot(TipoComida.ALMUERZO, "Almuerzo", 0.32, AptitudPlan.PRINCIPAL),
        PlanSlot(TipoComida.SNACK, "Merienda", 0.08, AptitudPlan.SNACK),
        PlanSlot(TipoComida.CENA, "Cena", 0.30, AptitudPlan.PRINCIPAL),
    )
    else -> listOf(
        PlanSlot(TipoComida.DESAYUNO, "Desayuno", 0.20, AptitudPlan.DESAYUNO),
        PlanSlot(TipoComida.SNACK, "Media mañana", 0.08, AptitudPlan.SNACK),
        PlanSlot(TipoComida.ALMUERZO, "Almuerzo", 0.30, AptitudPlan.PRINCIPAL),
        PlanSlot(TipoComida.SNACK, "Merienda", 0.08, AptitudPlan.SNACK),
        PlanSlot(TipoComida.CENA, "Cena", 0.26, AptitudPlan.PRINCIPAL),
        PlanSlot(TipoComida.SNACK, "Recena", 0.08, AptitudPlan.SNACK),
    )
}

/** Plato candidato para el plan: una receta (id positivo) o una comida guardada. */
data class PlatoPlan(
    val clave: String,
    val recetaId: Long? = null,
    val savedMealId: Long? = null,
    val nombre: String,
    val kcal: Int,
    val proteG: Int,
    val carbG: Int,
    val grasG: Int,
    val fibraG: Int,
    val imagen: String = "",
    val aptoDesayuno: Boolean = false,
    val aptoPrincipal: Boolean = true,
    val aptoSnack: Boolean = false,
) {
    fun aptoPara(aptitud: AptitudPlan): Boolean = when (aptitud) {
        AptitudPlan.DESAYUNO -> aptoDesayuno
        AptitudPlan.PRINCIPAL -> aptoPrincipal
        AptitudPlan.SNACK -> aptoSnack
    }
}

private val DESAYUNO_CLAVES = listOf(
    "huevo", "perico", "ranchero", "avena", "tortita", "yogur", "batido", "tostada", "cafe",
    "arepa", "bunuelo", "pandebono", "almojabana", "changua", "tamal", "empanada", "calentado",
    "chilaquiles", "omelette", "panqueque", "tortitas", "bol de yogur", "quesadilla",
)
private val SNACK_CLAVES = listOf(
    "batido", "yogur", "hummus", "guacamole", "tostada", "cafe", "bunuelo", "churro", "flan",
    "tortita", "avena", "fruta", "crema catalana", "arroz con leche", "torrijas", "empanada",
    "guacamole", "palomitas", "galleta", "panqueque",
)
private val NO_PRINCIPAL_CLAVES = listOf(
    "batido", "cafe con leche", "cafe solo", "flan", "churros con chocolate", "tortitas de avena",
    "bol de yogur", "crema catalana", "arroz con leche", "torrijas", "avena con fruta",
)

/** Convierte una receta (del recetario o propia) en un plato candidato del plan. */
fun platoDesdeReceta(receta: Receta): PlatoPlan {
    val n = normalizarAlimento(receta.nombre)
    fun tiene(claves: List<String>) = claves.any { n.contains(it) }
    return PlatoPlan(
        clave = "r:${receta.id}",
        recetaId = receta.id,
        nombre = receta.nombre,
        kcal = receta.kcal,
        proteG = receta.proteG,
        carbG = receta.carbG,
        grasG = receta.grasG,
        fibraG = receta.fibraG,
        imagen = receta.imagen,
        aptoDesayuno = tiene(DESAYUNO_CLAVES),
        aptoPrincipal = !tiene(NO_PRINCIPAL_CLAVES),
        aptoSnack = tiene(SNACK_CLAVES),
    )
}

/** Convierte una comida guardada en un plato candidato del plan (según su tipo de comida). */
fun platoDesdeComidaGuardada(
    savedMealId: Long,
    nombre: String,
    tipoComida: TipoComida,
    kcal: Int,
    proteG: Int,
    carbG: Int,
    grasG: Int,
    fibraG: Int,
    imagen: String = "",
): PlatoPlan = PlatoPlan(
    clave = "g:$savedMealId",
    savedMealId = savedMealId,
    nombre = nombre,
    kcal = kcal,
    proteG = proteG,
    carbG = carbG,
    grasG = grasG,
    fibraG = fibraG,
    imagen = imagen,
    aptoDesayuno = tipoComida == TipoComida.DESAYUNO,
    aptoPrincipal = tipoComida == TipoComida.ALMUERZO || tipoComida == TipoComida.CENA,
    aptoSnack = tipoComida == TipoComida.SNACK || kcal <= 220,
)

/** Comida concreta de un día del plan, con su ración ya ajustada. */
data class PlanComida(
    val tipoComida: TipoComida,
    val etiqueta: String,
    val plato: PlatoPlan,
    val raciones: Double,
    val kcal: Double,
    val proteG: Double,
    val carbG: Double,
    val grasG: Double,
    val fibraG: Double,
)

/** Un día del plan generado (totales ya calculados). */
data class PlanDia(
    val dia: Int,
    val comidas: List<PlanComida>,
) {
    val totalKcal: Double get() = comidas.sumOf { it.kcal }
    val totalProteG: Double get() = comidas.sumOf { it.proteG }
    val totalCarbG: Double get() = comidas.sumOf { it.carbG }
    val totalGrasG: Double get() = comidas.sumOf { it.grasG }
    val totalFibraG: Double get() = comidas.sumOf { it.fibraG }
}

/** Raciones posibles de un plato en el plan (medias, una, ración y media o doble). */
val RACIONES_PLAN: List<Double> = listOf(0.5, 1.0, 1.5, 2.0)

private fun minDiffMultiplicador(kcal: Int, objetivo: Double): Double =
    RACIONES_PLAN.minOf { abs(kcal * it - objetivo) }

/** Qué tan bien encaja un plato (con su mejor ración) en los kcal y macros de una franja. */
private fun aptitudPlato(
    plato: PlatoPlan,
    objetivoKcal: Double,
    objetivoProteG: Double,
    objetivoCarbG: Double,
    objetivoGrasG: Double,
): Double {
    var mejor = Double.MAX_VALUE
    for (m in RACIONES_PLAN) {
        val dk = if (objetivoKcal > 0) abs(plato.kcal * m - objetivoKcal) / objetivoKcal else 0.0
        val dp = if (objetivoProteG > 0) abs(plato.proteG * m - objetivoProteG) / objetivoProteG else 0.0
        val dc = if (objetivoCarbG > 0) abs(plato.carbG * m - objetivoCarbG) / objetivoCarbG else 0.0
        val dg = if (objetivoGrasG > 0) abs(plato.grasG * m - objetivoGrasG) / objetivoGrasG else 0.0
        val score = dk + dp * 0.8 + dc * 0.8 + dg * 0.5
        if (score < mejor) mejor = score
    }
    return mejor
}

private fun mejorMultiplicadorPara(kcal: Int, objetivo: Double): Double =
    RACIONES_PLAN.minByOrNull { abs(kcal * it - objetivo) } ?: 1.0

private data class Combo(val raciones: List<Double>, val score: Double)

private fun mejorCombinacion(
    platos: List<PlatoPlan>,
    objetivoKcal: Int,
    objetivoProteG: Int,
    objetivoCarbG: Int,
    objetivoGrasG: Int,
    objetivoFibraG: Int,
): Combo {
    val n = platos.size
    val actual = DoubleArray(n)
    var mejor: Combo? = null
    fun evaluar() {
        var k = 0.0
        var p = 0.0
        var c = 0.0
        var g = 0.0
        var f = 0.0
        var medias = 0
        for (j in 0 until n) {
            val r = actual[j]
            if (r == 0.5) medias++
            k += platos[j].kcal * r
            p += platos[j].proteG * r
            c += platos[j].carbG * r
            g += platos[j].grasG * r
            f += platos[j].fibraG * r
        }
        val dk = if (objetivoKcal > 0) abs(k - objetivoKcal) / objetivoKcal else 0.0
        val dp = if (objetivoProteG > 0) abs(p - objetivoProteG) / objetivoProteG else 0.0
        val dc = if (objetivoCarbG > 0) abs(c - objetivoCarbG) / objetivoCarbG else 0.0
        val dg = if (objetivoGrasG > 0) abs(g - objetivoGrasG) / objetivoGrasG else 0.0
        val df = if (objetivoFibraG > 0) abs(f - objetivoFibraG) / objetivoFibraG else 0.0
        var score = dk * 2.0 + dp + dc + dg + df * 0.25
        if (dk > 0.07) score += 1.0 + dk
        if (dp > 0.15) score += 0.5 + dp
        if (dc > 0.15) score += 0.5 + dc
        if (dg > 0.15) score += 0.5 + dg
        score += medias * 0.002
        if (mejor == null || score < mejor!!.score) mejor = Combo(actual.toList(), score)
    }
    fun rec(i: Int) {
        if (i == n) {
            evaluar()
            return
        }
        for (m in RACIONES_PLAN) {
            actual[i] = m
            rec(i + 1)
        }
    }
    rec(0)
    return mejor ?: Combo(List(n) { 1.0 }, Double.MAX_VALUE)
}

/** ¿El día generado cumple el objetivo: kcal ±7 % y macros ±15 %? */
fun cumpleObjetivo(
    dia: PlanDia,
    objetivoKcal: Int,
    objetivoProteG: Int,
    objetivoCarbG: Int,
    objetivoGrasG: Int,
): Boolean {
    fun ok(real: Double, obj: Int, tol: Double) = obj <= 0 || abs(real - obj) <= obj * tol
    return ok(dia.totalKcal, objetivoKcal, 0.07) &&
        ok(dia.totalProteG, objetivoProteG, 0.15) &&
        ok(dia.totalCarbG, objetivoCarbG, 0.15) &&
        ok(dia.totalGrasG, objetivoGrasG, 0.15)
}

/**
 * Genera un plan de [dias] (1–7) con las franjas de [slotsDelDia] según [comidasPorDia].
 * - Solo usa platos permitidos (los ya filtrados por restricciones/alimentos evitados).
 * - Reparte el objetivo diario por franjas y ajusta las raciones (0,5/1/1,5/2) para que el
 *   total del día quede dentro de kcal ±7 % y macros ±15 %.
 * - Varía los platos entre días y evita repetir el mismo plato principal el mismo día o dos
 *   días seguidos en la misma franja (siempre que haya alternativas).
 */
fun generarPlan(
    objetivoKcal: Int,
    objetivoProteG: Int,
    objetivoCarbG: Int,
    objetivoGrasG: Int,
    objetivoFibraG: Int,
    comidasPorDia: Int,
    dias: Int,
    platos: List<PlatoPlan>,
    semilla: Long = 0L,
): List<PlanDia> {
    if (objetivoKcal <= 0 || platos.isEmpty() || dias <= 0) return emptyList()
    val slots = slotsDelDia(comidasPorDia)
    val base = platos.sortedWith(compareBy<PlatoPlan> { it.nombre }.thenBy { it.clave })
    val pools = slots.map { slot ->
        val aptos = base.filter { it.aptoPara(slot.aptitud) }
        if (aptos.size >= 2) aptos else base
    }
    val resultado = mutableListOf<PlanDia>()
    var ayerPorSlot: Map<Int, String> = emptyMap()
    val semillaInt = ((semilla % 997L) + 997L).toInt()
    for (dia in 0 until dias.coerceAtMost(7)) {
        var mejorDia: PlanDia? = null
        var mejorScore = Double.MAX_VALUE
        for (intento in 0 until 24) {
            val elegidos = mutableListOf<PlatoPlan>()
            val usadosHoy = mutableSetOf<String>()
            for ((idx, slot) in slots.withIndex()) {
                val objetivoSlot = objetivoKcal * slot.fraccion
                val ordenados = pools[idx].sortedWith(
                    compareBy<PlatoPlan> {
                        aptitudPlato(
                            it, objetivoSlot, objetivoProteG * slot.fraccion,
                            objetivoCarbG * slot.fraccion, objetivoGrasG * slot.fraccion,
                        )
                    }
                        .thenBy { it.nombre }
                        .thenBy { it.clave }
                )
                val tope = minOf(ordenados.size, 12)
                val inicio = semillaInt + dia * 7 + idx * 11 + intento * (13 + idx * 4)
                var elegido: PlatoPlan? = null
                for (paso in 0 until tope) {
                    val pos = Math.floorMod(inicio + paso, tope)
                    val candidato = ordenados[pos]
                    val repetidoAyer = ayerPorSlot[idx] == candidato.clave
                    val repetidoHoy = candidato.clave in usadosHoy
                    if (repetidoAyer) continue
                    if (slot.aptitud == AptitudPlan.PRINCIPAL && repetidoHoy) continue
                    elegido = candidato
                    break
                }
                if (elegido == null) {
                    val pos = Math.floorMod(inicio, tope)
                    elegido = ordenados[pos]
                }
                elegidos += elegido
                usadosHoy += elegido.clave
            }
            val combo = mejorCombinacion(
                elegidos, objetivoKcal, objetivoProteG, objetivoCarbG, objetivoGrasG, objetivoFibraG,
            )
            val comidas = slots.mapIndexed { i, slot ->
                val plato = elegidos[i]
                val r = combo.raciones[i]
                PlanComida(
                    tipoComida = slot.tipoComida,
                    etiqueta = slot.etiqueta,
                    plato = plato,
                    raciones = r,
                    kcal = plato.kcal * r,
                    proteG = plato.proteG * r,
                    carbG = plato.carbG * r,
                    grasG = plato.grasG * r,
                    fibraG = plato.fibraG * r,
                )
            }
            val diaPlan = PlanDia(dia = dia, comidas = comidas)
            if (combo.score < mejorScore) {
                mejorScore = combo.score
                mejorDia = diaPlan
            }
            if (cumpleObjetivo(diaPlan, objetivoKcal, objetivoProteG, objetivoCarbG, objetivoGrasG)) break
        }
        val final = mejorDia ?: continue
        resultado += final
        ayerPorSlot = slots.indices.associateWith { i -> final.comidas[i].plato.clave }
    }
    return resultado
}

// ---------------------------------------------------------------------------
// Modelos para la UI / repositorio (plan guardado y comidas guardadas)
// ---------------------------------------------------------------------------

/** Comida frecuente guardada con sus alimentos. */
data class ComidaGuardada(
    val id: Long,
    val nombre: String,
    val tipoComida: TipoComida,
    val descripcion: String,
    val items: List<SavedMealItemEntity>,
) {
    val kcal: Double get() = items.sumOf { it.kcal }
    val proteG: Double get() = items.sumOf { it.proteG }
    val carbG: Double get() = items.sumOf { it.carbG }
    val grasG: Double get() = items.sumOf { it.grasG }
    val fibraG: Double get() = items.sumOf { it.fibraG }
}

/** Plan guardado en la base de datos con sus comidas. */
data class PlanGuardado(
    val plan: MealPlanEntity,
    val comidas: List<MealPlanMealEntity>,
) {
    fun comidasDelDia(dia: Int): List<MealPlanMealEntity> =
        comidas.filter { it.dia == dia }.sortedBy { it.orden }

    fun diasDisponibles(): List<Int> = comidas.map { it.dia }.distinct().sorted()

    fun totalesDelDia(dia: Int): MealTotals {
        val lista = comidasDelDia(dia)
        return MealTotals(
            kcal = lista.sumOf { it.kcal },
            proteG = lista.sumOf { it.proteG },
            carbG = lista.sumOf { it.carbG },
            grasG = lista.sumOf { it.grasG },
            fibraG = lista.sumOf { it.fibraG },
        )
    }
}

/** Próxima ración/plato alternativo para «Cambiar comida» dentro del mismo tipo de franja. */
fun siguienteAlternativa(
    actual: MealPlanMealEntity,
    candidatos: List<PlatoPlan>,
    nombresUsadosHoy: Set<String>,
): PlatoPlan? {
    if (candidatos.isEmpty()) return null
    val objetivoKcal = if (actual.kcal > 0.0) actual.kcal else 1.0
    val aptitud = when (actual.tipoComida) {
        TipoComida.DESAYUNO -> AptitudPlan.DESAYUNO
        TipoComida.SNACK -> AptitudPlan.SNACK
        else -> AptitudPlan.PRINCIPAL
    }
    val aptos = candidatos.filter { it.aptoPara(aptitud) }.ifEmpty { candidatos }
    val ordenados = aptos.sortedWith(
        compareBy<PlatoPlan> { minDiffMultiplicador(it.kcal, objetivoKcal) }
            .thenBy { it.nombre }
            .thenBy { it.clave }
    )
    val inicio = ordenados.indexOfFirst { it.clave == claveDeComida(actual) }.let { if (it >= 0) it else 0 }
    val n = ordenados.size
    for (paso in 1..n) {
        val cand = ordenados[(inicio + paso) % n]
        if (cand.clave == claveDeComida(actual)) continue
        if (cand.clave in nombresUsadosHoy) continue
        return cand
    }
    // si todos están usados, al menos uno distinto del actual
    return ordenados.firstOrNull { it.clave != claveDeComida(actual) }
}

/** Clave de un plato guardado en una comida del plan. */
fun claveDeComida(meal: MealPlanMealEntity): String = when {
    meal.recetaId != null -> "r:${meal.recetaId}"
    meal.savedMealId != null -> "g:${meal.savedMealId}"
    else -> "n:${meal.nombre}"
}

/** Mejor ración para un plato si se cambia manteniendo aproximadamente las kcal de la comida. */
fun racionesParaObjetivo(kcalPlato: Int, objetivoKcal: Double): Double =
    mejorMultiplicadorPara(kcalPlato, objetivoKcal)
