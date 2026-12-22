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
    "cachapa", "tequeno",
)
private val SNACK_CLAVES = listOf(
    "batido", "yogur", "hummus", "guacamole", "tostada", "cafe", "bunuelo", "churro", "flan",
    "tortita", "avena", "fruta", "crema catalana", "arroz con leche", "torrijas", "empanada",
    "guacamole", "palomitas", "galleta", "panqueque", "cachapa", "tequeno",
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

/** Offset determinista y bien repartido (0 until [n]) para recorrer una lista desde un punto. */
private fun offsetMezclado(semilla: Int, dia: Int, slot: Int, intento: Int, n: Int): Int {
    if (n <= 1) return 0
    var x = semilla + dia * 7919 + slot * 104729 + intento * 1299709
    x = (x xor (x ushr 16)) * 0x45d9f3b
    x = (x xor (x ushr 16)) * 0x45d9f3b
    x = x xor (x ushr 16)
    return Math.floorMod(x, n)
}

private data class Combo(val raciones: List<Double>, val score: Double)

private data class EvaluacionPlan(val costo: Double, val dia: PlanDia, val ceroRepeticiones: Boolean)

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
 * - Busca variedad de verdad: cada día recorre todos los platos aptos de la biblioteca y
 *   prioriza platos que aún no se han usado en la semana (y en esa misma franja) para que
 *   los 7 días tengan combinaciones distintas; solo repite cuando no hay alternativas
 *   suficientes (p. ej. muchas meriendas al día) y elige la mejor combinación que cuadre
 *   con las calorías y macros del día, no la primera que aparezca.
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
    // Cada franja ordena sus platos aptos por encaje con la parte del objetivo que le toca.
    val ordenadosPorSlot = slots.mapIndexed { index, slot ->
        val objetivoSlot = objetivoKcal * slot.fraccion
        pools[index].sortedWith(
            compareBy<PlatoPlan> {
                aptitudPlato(
                    it, objetivoSlot, objetivoProteG * slot.fraccion,
                    objetivoCarbG * slot.fraccion, objetivoGrasG * slot.fraccion,
                )
            }
                .thenBy { it.nombre }
                .thenBy { it.clave }
        )
    }
    val resultado = mutableListOf<PlanDia>()
    var ayerPorSlot: Map<Int, String> = emptyMap()
    val usadosSemana = mutableSetOf<String>()
    val usadosPorSlot = Array(slots.size) { mutableSetOf<String>() }
    val semillaInt = ((semilla % 997L) + 997L).toInt()
    // Fases de búsqueda por franja: primero los platos con mejor encaje (12), luego 24 y
    // finalmente toda la biblioteca. Así se encuentran combinaciones que cuadran kcal y
    // macros casi siempre sin renunciar a platos nuevos cuando se acaban los mejores.
    val fases = listOf(12, 24, Int.MAX_VALUE)
        .map { limite -> slots.indices.map { i -> minOf(ordenadosPorSlot[i].size, limite) } }
        .distinct()
    for (dia in 0 until dias.coerceAtMost(7)) {
        // Evalúa una selección de platos: mejor combinación de raciones, si cumple el
        // objetivo y cuántos platos repite respecto a la semana y al mismo día.
        fun evaluar(elegidos: List<PlatoPlan>): EvaluacionPlan {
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
            val cumple = cumpleObjetivo(diaPlan, objetivoKcal, objetivoProteG, objetivoCarbG, objetivoGrasG)
            // Repetir un plato en desayuno/comida principal pesa más que repetir una merienda
            // (cuando hay muchas comidas al día las meriendas se acaban antes).
            fun peso(i: Int): Double = if (slots[i].aptitud == AptitudPlan.SNACK) 1.0 else 4.0
            val repetidosSemana = elegidos.withIndex().sumOf { (i, c) ->
                if (c.clave in usadosSemana) peso(i) else 0.0
            }
            val repetidosSlot = elegidos.withIndex().sumOf { (i, c) ->
                if (c.clave in usadosPorSlot[i] || ayerPorSlot[i] == c.clave) peso(i) else 0.0
            }
            val repetidosHoy = elegidos.size - elegidos.map { it.clave }.distinct().size
            // Coste lexicográfico: cumplir objetivo > no repetir plato en el mismo día >
            // evitar repetir platos de días anteriores > mejor encaje.
            val costo = (if (cumple) 0.0 else 1_000_000.0) +
                repetidosHoy * 10_000.0 + repetidosSemana * 100.0 + repetidosSlot * 10.0 +
                combo.score
            val cero = cumple && repetidosSemana == 0.0 && repetidosSlot == 0.0 && repetidosHoy == 0
            return EvaluacionPlan(costo, diaPlan, cero)
        }

        var mejorDia: PlanDia? = null
        var mejorElegidos: List<PlatoPlan>? = null
        var mejorCosto = Double.MAX_VALUE
        var ceroEncontrado = false
        val base = when {
            slots.size <= 3 -> 200
            slots.size == 4 -> 100
            else -> 32
        }
        for ((faseIdx, topes) in fases.withIndex()) {
            if (ceroEncontrado) break
            val intentos = if (faseIdx == 0 || slots.size > 4) base else base * 2
            for (intento in 0 until intentos) {
                val elegidos = mutableListOf<PlatoPlan>()
                val usadosHoy = mutableSetOf<String>()
                // La mitad de intentos exploran sin sesgo (prioriza encaje y permite repetir
                // si hace falta); la otra mitad prefiere platos nuevos de la semana.
                val prefiereNuevos = intento % 2 == 1
                for ((idx, slot) in slots.withIndex()) {
                    val ordenados = ordenadosPorSlot[idx]
                    val tope = topes[idx]
                    val inicio = offsetMezclado(semillaInt + faseIdx * 17, dia, idx, intento, tope)
                    fun buscar(condicion: (PlatoPlan) -> Boolean): PlatoPlan? {
                        for (paso in 0 until tope) {
                            val candidato = ordenados[(inicio + paso) % tope]
                            if (condicion(candidato)) return candidato
                        }
                        return null
                    }
                    // Evitar repetir plato dentro del mismo día es prioritario; repetir un
                    // plato de ayer en la misma franja solo se penaliza en el coste (así una
                    // cocina con pocos platos puede usar el mismo desayuno otro día sin
                    // repetir el mismo plato en dos comidas del día).
                    val sinRepetirHoy: (PlatoPlan) -> Boolean = { c -> c.clave !in usadosHoy }
                    val elegido = if (prefiereNuevos) {
                        buscar { c ->
                            sinRepetirHoy(c) && c.clave !in usadosSemana && c.clave !in usadosPorSlot[idx]
                        } ?: buscar { c ->
                            sinRepetirHoy(c) && c.clave !in usadosPorSlot[idx]
                        } ?: buscar(sinRepetirHoy)
                            ?: ordenados[inicio]
                    } else {
                        buscar(sinRepetirHoy)
                            ?: ordenados[inicio]
                    }
                    elegidos += elegido
                    usadosHoy += elegido.clave
                }
                val ev = evaluar(elegidos)
                if (ev.costo < mejorCosto) {
                    mejorCosto = ev.costo
                    mejorDia = ev.dia
                    mejorElegidos = elegidos.toList()
                }
                if (ev.ceroRepeticiones) {
                    ceroEncontrado = true
                    break
                }
            }
        }
        // Si la búsqueda por muestreo no logró un día con platos nuevos que cuadre, se
        // pule cambiando una franja cada vez por todos los platos de la biblioteca.
        if (!ceroEncontrado && mejorDia != null && mejorElegidos != null) {
            val actual = mejorElegidos.toMutableList()
            var costoActual = mejorCosto
            var planActual = mejorDia
            var pasada = 0
            val slotsAPulir = if (slots.size <= 4) slots.indices.toList()
                else slots.indices.filter { slots[it].aptitud != AptitudPlan.SNACK }
            while (pasada < 4 && !ceroEncontrado) {
                pasada++
                var mejoro = false
                for (i in slotsAPulir) {
                    var mejorCand = actual[i]
                    val vistos = mutableSetOf<String>()
                    for (c in ordenadosPorSlot[i]) {
                        if (!vistos.add(c.clave)) continue
                        actual[i] = c
                        val ev = evaluar(actual)
                        if (ev.costo < costoActual - 1e-9) {
                            costoActual = ev.costo
                            planActual = ev.dia
                            mejorCand = c
                            mejoro = true
                            if (ev.ceroRepeticiones) {
                                ceroEncontrado = true
                                break
                            }
                        }
                    }
                    actual[i] = mejorCand
                    if (ceroEncontrado) break
                }
                if (!mejoro) break
            }
            // Si cambiando una sola franja no basta, se prueban cambios de dos franjas a la
            // vez (barato con pocas comidas) para encontrar un día 100 % nuevo que cuadre.
            if (!ceroEncontrado && slots.size <= 4) {
                val topePar = if (slots.size <= 3) Int.MAX_VALUE else 24
                buscarPar@ for (i in slots.indices) {
                    for (j in i + 1 until slots.size) {
                        val guardadoI = actual[i]
                        val guardadoJ = actual[j]
                        val candI = ordenadosPorSlot[i].take(topePar)
                        val candJ = ordenadosPorSlot[j].take(topePar)
                        for (ci in candI) {
                            for (cj in candJ) {
                                if (ci.clave == cj.clave) continue
                                actual[i] = ci
                                actual[j] = cj
                                val ev = evaluar(actual)
                                if (ev.ceroRepeticiones) {
                                    planActual = ev.dia
                                    ceroEncontrado = true
                                    break@buscarPar
                                }
                            }
                        }
                        actual[i] = guardadoI
                        actual[j] = guardadoJ
                    }
                }
            }
            mejorDia = planActual
        }
        val final = mejorDia ?: continue
        resultado += final
        final.comidas.forEachIndexed { i, comida ->
            usadosPorSlot[i] += comida.plato.clave
            usadosSemana += comida.plato.clave
        }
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

    /** Antojo de gastronomía para un día concreto del plan (null = todas las cocinas). */
    fun cocinaDelDia(dia: Int): String? = plan.cocinaParaDia(dia)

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

/** Propuesta de cambio de una comida del día (antojo de cocina para esa comida). */
data class PropuestaComidaDia(
    val comida: PlanComida,
    val dia: PlanDia,
    val kcalObjetivoComida: Double,
    val cumpleObjetivoDia: Boolean,
    val dentroCaloriasDia: Boolean,
)

/**
 * Sustituye una sola comida del día ([ordenComida]) por uno de los [platos] candidatos
 * (ya filtrados por cocina, restricciones y alimentos evitados) y la ración (0,5/1/1,5/2)
 * que mejor mantiene las calorías de esa franja y el objetivo total del día.
 *
 * - Nunca repite un plato que ya esté en otra comida del mismo día.
 * - Intenta además que el día siga dentro de kcal ±7 % y macros ±15 %.
 * - Cada franja usa su fracción del objetivo diario (p. ej. Cena 35 % con 3 comidas).
 */
fun sustituirComidaDelDia(
    diaActual: PlanDia,
    ordenComida: Int,
    objetivoKcal: Int,
    objetivoProteG: Int,
    objetivoCarbG: Int,
    objetivoGrasG: Int,
    objetivoFibraG: Int,
    comidasPorDia: Int,
    platos: List<PlatoPlan>,
): PropuestaComidaDia? {
    if (objetivoKcal <= 0 || platos.isEmpty()) return null
    val actual = diaActual.comidas.getOrNull(ordenComida) ?: return null
    val slots = slotsDelDia(comidasPorDia)
    val slot = slots.firstOrNull { it.etiqueta.equals(actual.etiqueta, ignoreCase = true) }
        ?: slots.firstOrNull { it.tipoComida == actual.tipoComida }
        ?: return null
    val objetivoComida = objetivoKcal * slot.fraccion

    val otrosClaves = diaActual.comidas.filterIndexed { index, _ -> index != ordenComida }
        .map { it.plato.clave }.toSet()
    val disponibles = platos.distinctBy { it.clave }.filter { it.clave !in otrosClaves }
    if (disponibles.isEmpty()) return null
    val aptos = disponibles.filter { it.aptoPara(slot.aptitud) }
    val candidatosBase = aptos.ifEmpty { disponibles }
    val distintosAlActual = candidatosBase.filter { it.clave != actual.plato.clave }
    val candidatos = distintosAlActual.ifEmpty { candidatosBase }

    fun desvio(real: Double, objetivo: Int): Double =
        if (objetivo <= 0) 0.0 else abs(real - objetivo) / objetivo.toDouble()

    var mejor: PropuestaComidaDia? = null
    var mejorCosto = Double.MAX_VALUE
    val comidasNuevas = diaActual.comidas.toMutableList()
    for (plato in candidatos) {
        for (m in RACIONES_PLAN) {
            val comida = PlanComida(
                tipoComida = actual.tipoComida,
                etiqueta = actual.etiqueta,
                plato = plato,
                raciones = m,
                kcal = plato.kcal * m,
                proteG = plato.proteG * m,
                carbG = plato.carbG * m,
                grasG = plato.grasG * m,
                fibraG = plato.fibraG * m,
            )
            comidasNuevas[ordenComida] = comida
            val diaNuevo = diaActual.copy(comidas = comidasNuevas.toList())
            val diffKcal = diaNuevo.totalKcal - objetivoKcal
            val dentroKcal = abs(diffKcal) <= objetivoKcal * 0.07
            val cumple = cumpleObjetivo(diaNuevo, objetivoKcal, objetivoProteG, objetivoCarbG, objetivoGrasG)
            val macrosFuera = listOf(
                desvio(diaNuevo.totalProteG, objetivoProteG) > 0.15,
                desvio(diaNuevo.totalCarbG, objetivoCarbG) > 0.15,
                desvio(diaNuevo.totalGrasG, objetivoGrasG) > 0.15,
            ).count { it }
            val desvioComida = abs(comida.kcal - objetivoComida) / objetivoComida.coerceAtLeast(1.0)
            var costo = 0.0
            // Prioridad: calorías del día dentro de ±7 %, luego macros del día, luego
            // encaje de la comida con su franja (kcal de la cena, comida, etc.).
            if (!dentroKcal) costo += 1_000_000.0 + abs(diffKcal) * 100.0
            if (!cumple) costo += macrosFuera * 20_000.0
            costo += desvioComida * 5_000.0
            costo += abs(diffKcal) * 5.0
            costo += (
                desvio(diaNuevo.totalProteG, objetivoProteG) +
                    desvio(diaNuevo.totalCarbG, objetivoCarbG) +
                    desvio(diaNuevo.totalGrasG, objetivoGrasG)
                ) * 30.0
            costo += desvio(diaNuevo.totalFibraG, objetivoFibraG) * 5.0
            if (m == 0.5) costo += 0.1 // leve preferencia por raciones enteras ante empate
            if (costo < mejorCosto - 1e-9) {
                mejorCosto = costo
                mejor = PropuestaComidaDia(
                    comida = comida,
                    dia = diaNuevo,
                    kcalObjetivoComida = objetivoComida,
                    cumpleObjetivoDia = cumple,
                    dentroCaloriasDia = dentroKcal,
                )
            }
        }
    }
    return mejor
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
