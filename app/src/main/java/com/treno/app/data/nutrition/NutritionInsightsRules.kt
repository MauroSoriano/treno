package com.treno.app.data.nutrition

import com.treno.app.data.entity.FoodItemEntity
import com.treno.app.data.entity.MealEntryEntity
import com.treno.app.data.entity.MealItemEntity
import com.treno.app.data.model.FuenteAlimento
import com.treno.app.data.model.ObjetivoNutricion
import com.treno.app.data.model.RestriccionNutricion
import java.util.Locale
import kotlin.math.abs
import kotlin.math.roundToInt

/** Periodo de promedio de consumo (solo días con al menos una comida registrada). */
enum class PeriodoPromedio(val dias: Int, val label: String) {
    DIAS_7(7, "7 días"),
    DIAS_14(14, "14 días"),
    DIAS_30(30, "30 días"),
}

/** Totales de un día con comidas registradas (epochDay). */
data class DiaNutricion(
    val fecha: Long,
    val comidas: Int,
    val kcal: Double,
    val proteG: Double,
    val carbG: Double,
    val grasG: Double,
    val fibraG: Double,
)

/** Media diaria de un periodo contando solo los días con registro. */
data class PromedioNutricion(
    val periodo: PeriodoPromedio,
    val diasConRegistro: Int,
    val mediaKcal: Double,
    val mediaProteG: Double,
    val mediaCarbG: Double,
    val mediaGrasG: Double,
    val mediaFibraG: Double,
    /** Días cuya media de kcal quedó dentro del ±10 % del objetivo. */
    val diasEnObjetivo: Int,
) {
    fun diferencia(objetivoKcal: Int): Double = if (diasConRegistro == 0) 0.0 else mediaKcal - objetivoKcal
    val adherenciaPct: Int?
        get() = if (diasConRegistro == 0) null else ((diasEnObjetivo * 100.0) / diasConRegistro).roundToInt()
}

/** Racha de días consecutivos con al menos [minimoComidas] comidas registradas. */
data class RachaNutricion(
    val actual: Int,
    val maxima: Int,
    val hoyRegistrado: Boolean,
    val ayerRegistrado: Boolean,
    val diasConRegistro: Set<Long>,
    val minimoComidas: Int = 1,
) {
    val mensaje: String
        get() = when {
            hoyRegistrado && actual == 1 -> "Hoy ya registraste. Buen comienzo."
            hoyRegistrado && actual > 1 -> "Hoy ya registraste. Llevas $actual días seguidos."
            !hoyRegistrado && actual > 0 ->
                "Registra algo hoy para mantener tu racha de $actual día${if (actual == 1) "" else "s"}."
            actual == 0 && maxima > 0 -> "Registra una comida hoy para empezar una nueva racha."
            else -> "Registra tu primera comida para empezar la racha."
        }
}

/** Proyección orientativa de cambio de peso a partir de la media frente al GET. */
data class ProyeccionPeso(
    /** kg/semana estimados: (media diaria − GET) × 7 / 7.700. Negativo = pérdida. */
    val kgPorSemana: Double,
    val rangoMinKg: Double,
    val rangoMaxKg: Double,
    val texto: String,
)

/** Tarjeta de recomendación (diaria, semanal, de entreno, país…). */
data class Recomendacion(
    val titulo: String,
    val detalle: String,
    val etiqueta: String = "",
    /** Si la recomendación enlaza con una receta del recetario (p. ej. «Receta del día»). */
    val recetaId: Long? = null,
    /** Clave de la foto local de esa receta (para no adivinar la imagen por el título). */
    val recetaImagen: String? = null,
)

/** Resumen de nutrición para la pestaña: objetivo, racha, promedios, proyección y recomendaciones. */
data class NutritionInsights(
    val target: NutritionTarget? = null,
    val racha: RachaNutricion = RachaNutricion(0, 0, false, false, emptySet()),
    val promedios: List<PromedioNutricion> = emptyList(),
    val dias: List<DiaNutricion> = emptyList(),
    val proyeccion: ProyeccionPeso? = null,
    val recomendacionesHoy: List<Recomendacion> = emptyList(),
    val recomendacionesSemana: List<Recomendacion> = emptyList(),
)

// ---------------------------------------------------------------------------
// Racha, promedio y proyección
// ---------------------------------------------------------------------------

/** Agrupa comidas y alimentos registrados por día (epochDay), ascendente. */
fun construirDiasNutricion(
    comidas: List<MealEntryEntity>,
    items: List<MealItemEntity>,
): List<DiaNutricion> {
    if (comidas.isEmpty() || items.isEmpty()) return emptyList()
    val fechaPorComida = comidas.associate { it.id to it.fecha }
    val itemsPorFecha = LinkedHashMap<Long, MutableList<MealItemEntity>>()
    for (item in items) {
        val fecha = fechaPorComida[item.mealId] ?: continue
        itemsPorFecha.getOrPut(fecha) { mutableListOf() }.add(item)
    }
    val idsConItems = items.map { it.mealId }.toSet()
    val comidasPorFecha = comidas.filter { it.id in idsConItems }.groupingBy { it.fecha }.eachCount()
    return itemsPorFecha.map { (fecha, lista) ->
        DiaNutricion(
            fecha = fecha,
            comidas = comidasPorFecha[fecha] ?: 1,
            kcal = lista.sumOf { it.kcal },
            proteG = lista.sumOf { it.proteG },
            carbG = lista.sumOf { it.carbG },
            grasG = lista.sumOf { it.grasG },
            fibraG = lista.sumOf { it.fibraG },
        )
    }.sortedBy { it.fecha }
}

/**
 * Calcula la racha actual y máxima. Hoy sin registro no rompe la racha hasta que acabe el
 * día: la racha se cuenta desde ayer hacia atrás. [minimoComidas] permite exigir más de
 * una comida al día (por defecto 1).
 */
fun calcularRacha(
    dias: List<DiaNutricion>,
    hoy: Long,
    minimoComidas: Int = 1,
): RachaNutricion {
    val exigidas = minimoComidas.coerceAtLeast(1)
    val validos = dias.filter { it.comidas >= exigidas }.map { it.fecha }.toSet()
    val hoyRegistrado = hoy in validos
    var actual = 0
    var cursor = if (hoyRegistrado) hoy else hoy - 1
    while (cursor in validos) {
        actual++
        cursor--
    }
    var maxima = 0
    var corrida = 0
    var previo: Long? = null
    for (fecha in validos.sorted()) {
        corrida = if (previo != null && fecha == previo + 1) corrida + 1 else 1
        if (corrida > maxima) maxima = corrida
        previo = fecha
    }
    return RachaNutricion(
        actual = actual,
        maxima = maxOf(maxima, actual),
        hoyRegistrado = hoyRegistrado,
        ayerRegistrado = (hoy - 1) in validos,
        diasConRegistro = validos,
        minimoComidas = exigidas,
    )
}

/**
 * Media diaria de los últimos [periodo].dias días contando solo días con al menos una
 * comida registrada; también cuenta cuántos quedaron dentro del ±10 % del objetivo.
 */
fun calcularPromedio(
    dias: List<DiaNutricion>,
    periodo: PeriodoPromedio,
    hoy: Long,
    objetivoKcal: Int?,
): PromedioNutricion {
    val desde = hoy - periodo.dias + 1
    val enRango = dias.filter { it.fecha in desde..hoy && it.comidas > 0 }
    val n = enRango.size
    if (n == 0) {
        return PromedioNutricion(
            periodo = periodo,
            diasConRegistro = 0,
            mediaKcal = 0.0,
            mediaProteG = 0.0,
            mediaCarbG = 0.0,
            mediaGrasG = 0.0,
            mediaFibraG = 0.0,
            diasEnObjetivo = 0,
        )
    }
    val objetivo = objetivoKcal?.takeIf { it > 0 }
    val enObjetivo = if (objetivo == null) 0 else enRango.count { abs(it.kcal - objetivo) <= objetivo * 0.10 }
    return PromedioNutricion(
        periodo = periodo,
        diasConRegistro = n,
        mediaKcal = enRango.sumOf { it.kcal } / n,
        mediaProteG = enRango.sumOf { it.proteG } / n,
        mediaCarbG = enRango.sumOf { it.carbG } / n,
        mediaGrasG = enRango.sumOf { it.grasG } / n,
        mediaFibraG = enRango.sumOf { it.fibraG } / n,
        diasEnObjetivo = enObjetivo,
    )
}

/**
 * Proyección orientativa de peso: kg/semana ≈ (media diaria − GET) × 7 / 7.700.
 * Devuelve null si no hay media o GET válidos. El rango usa ±25 % (mínimo ±0,05 kg).
 */
fun calcularProyeccion(mediaKcal: Double?, tdee: Int): ProyeccionPeso? {
    if (mediaKcal == null || mediaKcal <= 0.0 || tdee <= 0) return null
    val kg = (mediaKcal - tdee) * 7.0 / 7700.0
    val margen = maxOf(0.05, abs(kg) * 0.25)
    val redondeado = (kg * 10.0).roundToInt() / 10.0
    val locale = Locale.forLanguageTag("es-ES")
    val texto = if (abs(redondeado) < 0.05) {
        "≈ 0,0 kg/semana (mantenimiento)"
    } else {
        val valor = String.format(locale, "%.1f", abs(redondeado))
        "≈ ${if (redondeado > 0) "+" else "−"}$valor kg/semana"
    }
    return ProyeccionPeso(
        kgPorSemana = kg,
        rangoMinKg = kg - margen,
        rangoMaxKg = kg + margen,
        texto = texto,
    )
}

// ---------------------------------------------------------------------------
// Restricciones y alimentos evitados
// ---------------------------------------------------------------------------

private val PALABRAS_VEGETARIANO: List<String> = listOf(
    "pollo", "carne", "res", "cerdo", "jamon", "tocino", "pescado", "atun", "salmon",
    "marisco", "mariscos", "gamba", "gambas", "pulpo", "calamar", "mejillon", "mejillones",
    "almeja", "almejas", "chorizo", "salchicha", "salchichas", "pechuga", "muslo", "lomo",
    "cordero", "pavo", "hamburguesa", "bistec", "costilla", "costillas", "higado", "morcilla",
    "bandeja paisa", "ajiaco", "tamal", "cocido madrileno", "fabada", "calentado", "pozole",
    "sincronizada", "taco al pastor", "pastor", "sancocho", "sudado de pollo", "mole poblano",
    "cocktel de gambas", "pulpo a la gallega", "croquetas de jamon", "bocadillo de jamon",
    "burrito de carne", "sope de pollo",
)

private val PALABRAS_VEGANO: List<String> = listOf(
    "leche", "queso", "yogur", "huevo", "huevos", "mantequilla", "nata", "crema", "miel",
    "mayonesa", "pandebono", "almojabana", "arepa con queso", "chocolate santafereño con queso",
    "aguapanela con queso", "queso fresco", "flan", "arroz con leche", "crema catalana",
    "torrijas", "croquetas", "bunuelo", "churros con chocolate", "tortilla de patatas",
    "huevos pericos", "huevos rancheros", "huevos revueltos", "cafe con leche",
)

private val PALABRAS_SIN_GLUTEN: List<String> = listOf(
    "pan", "panes", "pan blanco", "pan integral", "pasta", "harina", "trigo", "cebada",
    "centeno", "cuscus", "seitan", "fideos", "macarrones", "bocadillo", "bunuelo", "croquetas",
    "churros", "torrijas", "tortilla de harina", "burrito", "quesadilla", "sincronizada",
    "pizza", "cerveza",
)

private val PALABRAS_SIN_LACTOSA: List<String> = listOf(
    "leche", "queso", "yogur", "mantequilla", "nata", "crema", "helado", "pandebono",
    "almojabana", "arepa con queso", "chocolate santafereño con queso", "aguapanela con queso",
    "queso fresco", "flan", "arroz con leche", "crema catalana", "torrijas", "croquetas",
    "bunuelo", "churros con chocolate", "cafe con leche", "sincronizada", "quesadilla de queso",
)

private val PALABRAS_FRUTOS_SECOS: List<String> = listOf(
    "almendra", "almendras", "nuez", "nueces", "cacahuete", "cacahuetes", "mani", "avellana",
    "avellanas", "anacardo", "anacardos", "pistacho", "pistachos", "frutos secos",
)

private val PALABRAS_MARISCO: List<String> = listOf(
    "marisco", "mariscos", "gamba", "gambas", "pulpo", "calamar", "mejillon", "mejillones",
    "almeja", "almejas", "pescado", "atun", "salmon", "bacalao", "anchoa", "sardina",
    "cangrejo", "langostino", "cocktel de gambas", "pulpo a la gallega",
)

private val PALABRAS_HUEVO: List<String> = listOf(
    "huevo", "huevos", "mayonesa", "tortilla de patatas", "flan", "crema catalana",
    "torrijas", "croquetas", "bunuelo", "huevos pericos", "huevos rancheros", "huevos revueltos",
)

private fun coincidePalabra(nombreNormalizado: String, palabra: String): Boolean {
    if (palabra.contains(' ')) return nombreNormalizado.contains(palabra)
    val tokens = nombreNormalizado.split(' ', ',', '(', ')', '/').filter { it.isNotBlank() }
    return tokens.any { t ->
        t == palabra ||
            t == palabra + "s" ||
            t == palabra + "es" ||
            (palabra.endsWith("s") && t == palabra.dropLast(1)) ||
            (palabra.endsWith("es") && t == palabra.dropLast(2))
    }
}

/**
 * ¿Se puede recomendar un alimento con estas restricciones/alergias y alimentos evitados?
 * La comprobación es por palabras clave del nombre (orientativa, no sustituye a leer la etiqueta).
 */
fun alimentoPermitido(
    nombre: String,
    restricciones: List<RestriccionNutricion>,
    evitados: List<String>,
): Boolean {
    val norm = normalizarAlimento(nombre)
    if (norm.isBlank()) return true
    for (evitado in evitados) {
        val e = normalizarAlimento(evitado)
        if (e.isNotBlank() && norm.contains(e)) return false
    }
    val aAplicar = LinkedHashSet<RestriccionNutricion>()
    if (RestriccionNutricion.VEGETARIANO in restricciones || RestriccionNutricion.VEGANO in restricciones) {
        aAplicar += RestriccionNutricion.VEGETARIANO
    }
    if (RestriccionNutricion.VEGANO in restricciones) aAplicar += RestriccionNutricion.VEGANO
    restricciones.forEach { r ->
        if (r != RestriccionNutricion.VEGETARIANO && r != RestriccionNutricion.VEGANO) aAplicar += r
    }
    for (r in aAplicar) {
        val palabras = when (r) {
            RestriccionNutricion.VEGETARIANO -> PALABRAS_VEGETARIANO
            RestriccionNutricion.VEGANO -> PALABRAS_VEGANO
            RestriccionNutricion.SIN_GLUTEN -> PALABRAS_SIN_GLUTEN
            RestriccionNutricion.SIN_LACTOSA -> PALABRAS_SIN_LACTOSA
            RestriccionNutricion.ALERGIA_FRUTOS_SECOS -> PALABRAS_FRUTOS_SECOS
            RestriccionNutricion.ALERGIA_MARISCO -> PALABRAS_MARISCO
            RestriccionNutricion.ALERGIA_HUEVO -> PALABRAS_HUEVO
        }
        if (palabras.any { coincidePalabra(norm, it) }) return false
    }
    return true
}

// ---------------------------------------------------------------------------
// Recomendaciones
// ---------------------------------------------------------------------------

private fun kcalTexto(valor: Double): String =
    String.format(Locale.forLanguageTag("es-ES"), "%,.0f", maxOf(0.0, valor))

private fun gramosTexto(valor: Double): String =
    String.format(Locale.forLanguageTag("es-ES"), "%.1f", maxOf(0.0, valor)).removeSuffix(",0")

private fun redondear10(valor: Double): Double = (valor / 10.0).roundToInt() * 10.0

private fun porcionLegible(food: FoodItemEntity, gramos: Double): String {
    val unidad = food.unidadHabitual?.trim().orEmpty()
    val gramosUnidad = food.gramosPorUnidad
    return if (unidad.isNotBlank() && gramosUnidad != null && gramosUnidad > 0.0) {
        val unidades = (gramos / gramosUnidad).roundToInt().coerceIn(1, 4)
        val total = unidades * gramosUnidad
        val nombreUnidad = if (unidades == 1) unidad else if (unidad.endsWith("s")) unidad else "$unidad" + "s"
        "$unidades $nombreUnidad (≈ ${gramosTexto(total)} g)"
    } else {
        "${gramosTexto(redondear10(gramos))} g"
    }
}

/**
 * Recomendaciones del día a partir de lo que falta para el objetivo, el país, las
 * restricciones/alimentos evitados y si hoy hay entrenamiento (fuerza u otro).
 * Lenguaje cercano y sin culpabilidad; nunca propone alimentos restringidos.
 */
fun recomendacionesDiarias(
    target: NutritionTarget?,
    totalesHoy: MealTotals,
    pais: String?,
    restricciones: List<RestriccionNutricion>,
    evitados: List<String>,
    alimentos: List<FoodItemEntity>,
    entrenoHoy: Boolean,
    fuerzaHoy: Boolean,
    recetario: List<Receta> = emptyList(),
    hoy: Long = 0L,
): List<Recomendacion> {
    val t = target ?: return emptyList()
    val lista = mutableListOf<Recomendacion>()
    val permitidos = alimentos.filter {
        it.fuente != FuenteAlimento.OPEN_FOOD_FACTS && it.kcal100 > 0.0 &&
            alimentoPermitido(it.nombre, restricciones, evitados)
    }
    val restKcal = t.kcal - totalesHoy.kcal
    val restProte = t.proteinG - totalesHoy.proteG
    val restFibra = t.fiberG - totalesHoy.fibraG

    // 1) Energía y proteína que faltan
    if (restKcal > 150.0 || restProte > 10.0) {
        val falta = buildList {
            if (restKcal > 150.0) add("${kcalTexto(restKcal)} kcal")
            if (restProte > 10.0) add("${gramosTexto(restProte)} g de proteína")
        }.joinToString(" y ")
        val titulo = if (totalesHoy.kcal <= 0.0) "Aún no has registrado nada hoy: te quedan $falta" else "Te faltan $falta"
        val proteNecesaria = restProte.coerceIn(0.0, 55.0).takeIf { it > 5.0 } ?: 30.0
        val ordenados = permitidos.filter { it.prote100 >= 8.0 }.sortedWith(
            compareByDescending<FoodItemEntity> {
                (if (pais != null && it.pais == pais) 40 else if (it.pais == null) 25 else 0) +
                    (if (it.esFavorito) 30 else 0) +
                    it.vecesUsado.coerceIn(0, 5) * 3 +
                    ((it.prote100 * 100.0 / it.kcal100).coerceAtMost(35.0)).toInt()
            }.thenBy { it.nombreNormalizado }
        )
        val elegidos = mutableListOf<FoodItemEntity>()
        for (f in ordenados) {
            val primera = f.nombreNormalizado.split(" ").firstOrNull().orEmpty()
            if (elegidos.any { it.nombreNormalizado.split(" ").firstOrNull().orEmpty() == primera }) continue
            elegidos += f
            if (elegidos.size == 2) break
        }
        val sugerencias = elegidos.map { f ->
            val gramos = redondear10((proteNecesaria / (f.prote100 / 100.0)).coerceIn(40.0, 260.0))
            val kcal = f.kcal100 * gramos / 100.0
            val prote = f.prote100 * gramos / 100.0
            "${gramosTexto(gramos)} g de ${f.nombre} (≈ ${kcalTexto(kcal)} kcal · ${gramosTexto(prote)} g de proteína)"
        }
        val detalle = if (sugerencias.isEmpty()) {
            "Con tus restricciones actuales no encontré alimentos ricos en proteína en la biblioteca; puedes crear un alimento propio o ajustar las restricciones en Perfil."
        } else {
            val prefijo = if (restProte > 60.0) {
                "Algunas ideas para sumar proteína (ajusta la porción a lo que te quepa): "
            } else {
                "Puedes completar con "
            }
            prefijo + sugerencias.joinToString(" o ") + "."
        }
        lista += Recomendacion(titulo = titulo, detalle = detalle, etiqueta = "Hoy")
    } else if (restKcal < -t.kcal * 0.10) {
        lista += Recomendacion(
            titulo = "Te has pasado ${kcalTexto(-restKcal)} kcal de tu objetivo",
            detalle = "No pasa nada: no es un examen. Compensa en la siguiente comida con porciones algo más pequeñas, suma un paseo o simplemente vuelve a tu rutina mañana.",
            etiqueta = "Hoy",
        )
    } else if (restKcal < 0.0) {
        lista += Recomendacion(
            titulo = "Estás muy cerca de tu objetivo de calorías",
            detalle = "Mantén el rumbo. Si aún tienes hambre, opta por verduras o una pieza de fruta.",
            etiqueta = "Hoy",
        )
    } else {
        lista += Recomendacion(
            titulo = "Casi completas tu objetivo de hoy",
            detalle = "Te quedan ${kcalTexto(restKcal)} kcal. Si tienes hambre, algo ligero y con proteína (yogur, fruta o verduras) encaja bien.",
            etiqueta = "Hoy",
        )
    }

    // 2) Fibra
    if (restFibra >= 5.0 && restKcal > 80.0) {
        val ricosFibra = permitidos.filter { it.fibra100 >= 2.0 && it.kcal100 <= 350.0 }
            .sortedWith(
                compareByDescending<FoodItemEntity> {
                    (if (pais != null && it.pais == pais) 25 else if (it.pais == null) 18 else 0) +
                        (if (it.esFavorito) 20 else 0) +
                        (it.fibra100 * 4).toInt()
                }.thenBy { it.nombreNormalizado }
            )
        val f = ricosFibra.firstOrNull()
        val detalle = if (f != null) {
            val gramos = f.gramosPorUnidad?.takeIf { it in 40.0..300.0 } ?: 100.0
            val fibra = f.fibra100 * gramos / 100.0
            val unidad = f.unidadHabitual?.takeIf { it.isNotBlank() && f.gramosPorUnidad != null }
            val porcion = if (unidad != null) "1 $unidad (≈ ${gramosTexto(gramos)} g)" else "${gramosTexto(gramos)} g"
            "Para la fibra que falta (${gramosTexto(restFibra)} g) te puede ayudar: $porcion de ${f.nombre} (≈ ${gramosTexto(fibra)} g de fibra)."
        } else {
            "Para la fibra que falta (${gramosTexto(restFibra)} g), añade fruta, verduras o legumbres."
        }
        lista += Recomendacion(titulo = "Te falta fibra: ${gramosTexto(restFibra)} g", detalle = detalle, etiqueta = "Hoy")
    }

    // 3) Entrenamiento de hoy
    lista += when {
        fuerzaHoy -> Recomendacion(
            titulo = "Hoy entrenas fuerza",
            detalle = "Reparte proteína en las comidas (unos 20–30 g por comida) y toma carbohidratos y proteína antes o después de entrenar. Descansa bien e hidrátate.",
            etiqueta = "Entreno",
        )
        entrenoHoy -> Recomendacion(
            titulo = "Hoy tienes entrenamiento",
            detalle = "Asegura una comida con carbohidratos antes o después de la sesión y mantén la proteína en el resto del día.",
            etiqueta = "Entreno",
        )
        else -> Recomendacion(
            titulo = "Hoy toca descanso",
            detalle = "En días de descanso mantén la proteína para conservar músculo y prioriza verduras, frutas y buenas fuentes de energía.",
            etiqueta = "Entreno",
        )
    }

    // 4) Receta del día: con recetario rota cada día entre todas las recetas permitidas (de
    //    cualquier cocina, no solo del país) y elige una que encaje con lo que queda del día.
    //    Sin recetario (llamadas antiguas) se sugiere un alimento local del país que quepa.
    if (recetario.isNotEmpty()) {
        val recetaHoy = recetaDelDia(
            recetas = recetario,
            hoy = hoy,
            restricciones = restricciones,
            evitados = evitados,
            kcalRestantes = restKcal,
            proteFaltanteG = restProte,
            fibraFaltanteG = restFibra,
        )
        if (recetaHoy != null) {
            lista += Recomendacion(
                titulo = "Receta del día: ${recetaHoy.nombre}",
                detalle = "${etiquetaOrigenReceta(recetaHoy)} · ${recetaHoy.kcal} kcal · ${recetaHoy.minutos} min · ${recetaHoy.descripcion}",
                etiqueta = "Receta",
                recetaId = recetaHoy.id,
                recetaImagen = recetaHoy.imagen.takeIf { it.isNotBlank() },
            )
        }
    } else if (!pais.isNullOrBlank()) {
        val nombreP = nombrePais(pais) ?: pais
        run {
            val cabida = if (restKcal > 200.0) restKcal.coerceAtMost(700.0) else 350.0
            val tip = permitidos.filter { it.pais == pais }.filter { f ->
                val hab = f.gramosPorUnidad ?: 100.0
                f.kcal100 * hab / 100.0 <= cabida
            }.sortedWith(
                compareByDescending<FoodItemEntity> {
                    (if (it.esFavorito) 30 else 0) + it.vecesUsado.coerceIn(0, 5) * 4 +
                        (if (restProte > 10.0) (it.prote100 * 3).toInt() else 0) +
                        (if (restFibra > 5.0) (it.fibra100 * 3).toInt() else 0) +
                        (if (it.fuente == FuenteAlimento.USUARIO) 10 else 0)
                }.thenBy { it.nombreNormalizado }
            ).firstOrNull()
            if (tip != null) {
                val gramos = tip.gramosPorUnidad ?: 100.0
                val unidad = tip.unidadHabitual?.takeIf { it.isNotBlank() }
                val porcion = if (unidad != null) "1 $unidad (≈ ${gramosTexto(gramos)} g)" else "${gramosTexto(gramos)} g"
                lista += Recomendacion(
                    titulo = "Típico de $nombreP",
                    detalle = "$porcion de ${tip.nombre}: ≈ ${kcalTexto(tip.kcal100 * gramos / 100.0)} kcal y ${gramosTexto(tip.prote100 * gramos / 100.0)} g de proteína. Buena opción si te apetece algo de tu tierra.",
                    etiqueta = "País",
                )
            }
        }
    }
    return lista.take(5)
}

/**
 * Recomendaciones de la semana: adherencia, media frente al objetivo, racha y evolución
 * del peso registrado (si hay al menos dos pesos separados por una semana). Sin juicios.
 */
fun recomendacionesSemanales(
    objetivo: ObjetivoNutricion?,
    objetivoKcal: Int?,
    promedio7: PromedioNutricion,
    racha: RachaNutricion,
    pesoInicioKg: Double? = null,
    pesoFinKg: Double? = null,
    diasEntrePesos: Long = 0,
): List<Recomendacion> {
    val lista = mutableListOf<Recomendacion>()
    val locale = Locale.forLanguageTag("es-ES")
    if (promedio7.diasConRegistro == 0) {
        lista += Recomendacion(
            titulo = "Aún no hay registros esta semana",
            detalle = "Anota al menos una comida al día; con unos pocos días verás aquí tu media, la adherencia a tu objetivo y una proyección orientativa.",
            etiqueta = "Semana",
        )
    } else {
        val objetivoTxt = objetivoKcal?.takeIf { it > 0 }?.let { "${kcalTexto(it.toDouble())} kcal" } ?: "tu objetivo"
        val media = promedio7.mediaKcal
        val comparacion = when {
            objetivoKcal == null || objetivoKcal <= 0 -> null
            media < objetivoKcal * 0.80 -> when (objetivo) {
                ObjetivoNutricion.VOLUMEN ->
                    "Tu media (${kcalTexto(media)} kcal) está bastante por debajo del objetivo ($objetivoTxt). Para ganar músculo suele ayudar comer un poco más: prueba porciones algo mayores o un snack extra."
                else ->
                    "Tu media (${kcalTexto(media)} kcal) está bastante por debajo del objetivo ($objetivoTxt). Si tienes mucha hambre o poca energía, sube un poco las porciones; no hace falta pasar hambre."
            }
            media < objetivoKcal * 0.90 -> when (objetivo) {
                ObjetivoNutricion.VOLUMEN ->
                    "Tu media (${kcalTexto(media)} kcal) está algo por debajo del objetivo ($objetivoTxt). Para acercarte, añade una porción más en alguna comida o un snack con proteína."
                else ->
                    "Tu media (${kcalTexto(media)} kcal) está algo por debajo del objetivo ($objetivoTxt). Puedes acercarla con porciones un poco más completas; si te sientes bien, tampoco pasa nada."
            }
            media > objetivoKcal * 1.10 -> when (objetivo) {
                ObjetivoNutricion.VOLUMEN ->
                    "Tu media (${kcalTexto(media)} kcal) está por encima del objetivo ($objetivoTxt). Para un volumen más ordenado, revisa bebidas, aceites y picoteos."
                else ->
                    "Tu media (${kcalTexto(media)} kcal) está por encima del objetivo ($objetivoTxt). Si quieres acercarte, revisa bebidas, aceites y picoteos; sin agobios."
            }
            else ->
                "Tu media (${kcalTexto(media)} kcal) está muy cerca del objetivo ($objetivoTxt). Mantén el rumbo."
        }
        val detalle = buildString {
            append("Registraste ${promedio7.diasConRegistro} de 7 días. ")
            if (promedio7.diasEnObjetivo > 0) {
                append("${promedio7.diasEnObjetivo} día${if (promedio7.diasEnObjetivo == 1) "" else "s"} dentro del ±10 % del objetivo (${promedio7.adherenciaPct ?: 0} %). ")
            } else {
                append("Ningún día quedó dentro del ±10 % del objetivo; no pasa nada, es solo información. ")
            }
            comparacion?.let { append(it) }
        }.trim()
        lista += Recomendacion(titulo = "Tu semana frente al objetivo", detalle = detalle, etiqueta = "Semana")
    }

    val rachaDetalle = when {
        racha.actual >= 3 ->
            if (racha.hoyRegistrado) "Llevas ${racha.actual} días seguidos registrando. La constancia es lo que más ayuda; hoy ya está hecho."
            else "Llevas ${racha.actual} días seguidos; registra algo hoy para mantenerla."
        racha.actual in 1..2 ->
            if (racha.hoyRegistrado) "Llevas ${racha.actual} día${if (racha.actual == 1) "" else "s"} registrando. Con 3 seguidos ya se nota el hábito."
            else "Mantén tu racha de ${racha.actual} día${if (racha.actual == 1) "" else "s"}: registra algo hoy."
        racha.maxima > 0 ->
            "Hoy es buen momento para retomarla. Tu mejor racha es de ${racha.maxima} día${if (racha.maxima == 1) "" else "s"} y registrar una comida al día es suficiente."
        else ->
            "Registrar al menos una comida al día es suficiente para empezar una racha; no depende de comer más o menos."
    }
    lista += Recomendacion(
        titulo = "Racha de ${racha.actual} día${if (racha.actual == 1) "" else "s"}",
        detalle = rachaDetalle,
        etiqueta = "Racha",
    )

    if (pesoInicioKg != null && pesoFinKg != null && diasEntrePesos >= 7) {
        val diff = pesoFinKg - pesoInicioKg
        val texto = String.format(locale, "%.1f", abs(diff))
        val inicio = String.format(locale, "%.1f", pesoInicioKg)
        val fin = String.format(locale, "%.1f", pesoFinKg)
        val lectura = when {
            abs(diff) < 0.2 -> "Tu peso registrado se mantiene estable ($inicio → $fin kg)"
            diff < 0 -> "Tu peso registrado bajó ${texto} kg ($inicio → $fin kg)"
            else -> "Tu peso registrado subió ${texto} kg ($inicio → $fin kg)"
        }
        lista += Recomendacion(
            titulo = "Evolución del peso",
            detalle = "$lectura en los últimos $diasEntrePesos días. La báscula fluctúa por agua, sueño y entreno; la proyección es orientativa y no afirma causa.",
            etiqueta = "Peso",
        )
    }
    return lista
}
