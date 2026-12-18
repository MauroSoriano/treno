package com.treno.app.data

import com.treno.app.data.entity.FoodItemEntity
import com.treno.app.data.entity.MealEntryEntity
import com.treno.app.data.entity.MealItemEntity
import com.treno.app.data.model.FuenteAlimento
import com.treno.app.data.model.ObjetivoNutricion
import com.treno.app.data.model.RestriccionNutricion
import com.treno.app.data.model.TipoComida
import com.treno.app.data.nutrition.DiaNutricion
import com.treno.app.data.nutrition.MealTotals
import com.treno.app.data.nutrition.NutritionTarget
import com.treno.app.data.nutrition.PeriodoPromedio
import com.treno.app.data.nutrition.PromedioNutricion
import com.treno.app.data.nutrition.RachaNutricion
import com.treno.app.data.nutrition.alimentoPermitido
import com.treno.app.data.nutrition.calcularPromedio
import com.treno.app.data.nutrition.calcularProyeccion
import com.treno.app.data.nutrition.calcularRacha
import com.treno.app.data.nutrition.construirDiasNutricion
import com.treno.app.data.nutrition.normalizarAlimento
import com.treno.app.data.nutrition.recomendacionesDiarias
import com.treno.app.data.nutrition.recomendacionesSemanales
import com.treno.app.data.seed.FoodSeed
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class NutritionInsightsTest {

    private val hoy = 20_000L

    private fun dia(fecha: Long, comidas: Int = 1, kcal: Double = 2000.0, prote: Double = 100.0, carb: Double = 220.0, gras: Double = 65.0, fibra: Double = 25.0) =
        DiaNutricion(fecha, comidas, kcal, prote, carb, gras, fibra)

    private fun mealItem(id: Long, mealId: Long, kcal: Double, prote: Double = 10.0) = MealItemEntity(
        id = id,
        mealId = mealId,
        nombre = "Alimento $id",
        cantidad = 100.0,
        unidad = "g",
        gramos = 100.0,
        kcal = kcal,
        proteG = prote,
        carbG = 20.0,
        grasG = 5.0,
        fibraG = 2.0,
    )

    private val target = NutritionTarget(
        kcal = 2200,
        proteinG = 150,
        carbsG = 240,
        fatG = 70,
        fiberG = 30,
        bmr = 1700,
        tdee = 2700,
        ajustado = false,
    )

    @Test
    fun construirDiasAgrupaPorFechaYCuentaComidas() {
        val comidas = listOf(
            MealEntryEntity(id = 1, fecha = hoy, tipoComida = TipoComida.DESAYUNO),
            MealEntryEntity(id = 2, fecha = hoy, tipoComida = TipoComida.ALMUERZO),
            MealEntryEntity(id = 3, fecha = hoy - 2, tipoComida = TipoComida.CENA),
        )
        val items = listOf(
            mealItem(10, 1, 400.0, 20.0),
            mealItem(11, 2, 600.0, 30.0),
            mealItem(12, 3, 500.0, 25.0),
            mealItem(13, 99, 999.0), // comida inexistente: se ignora
        )
        val dias = construirDiasNutricion(comidas, items)
        assertEquals(listOf(hoy - 2, hoy), dias.map { it.fecha })
        val deHoy = dias.last()
        assertEquals(2, deHoy.comidas)
        assertEquals(1000.0, deHoy.kcal, 0.0001)
        assertEquals(50.0, deHoy.proteG, 0.0001)
        assertEquals(40.0, deHoy.carbG, 0.0001)
        assertEquals(10.0, deHoy.grasG, 0.0001)
        assertEquals(4.0, deHoy.fibraG, 0.0001)
        assertEquals(1, dias.first().comidas)
        assertEquals(500.0, dias.first().kcal, 0.0001)
        assertTrue(construirDiasNutricion(emptyList(), emptyList()).isEmpty())
        assertTrue(construirDiasNutricion(comidas, emptyList()).isEmpty())
    }

    @Test
    fun rachaCuentaDiasConsecutivosYSinRomperPorHoy() {
        // Racha de 4 días con hoy registrado
        val conHoy = listOf(hoy - 3, hoy - 2, hoy - 1, hoy).map { dia(it) }
        val r1 = calcularRacha(conHoy, hoy)
        assertEquals(4, r1.actual)
        assertEquals(4, r1.maxima)
        assertTrue(r1.hoyRegistrado)
        assertTrue(r1.ayerRegistrado)
        assertTrue(r1.mensaje.contains("Hoy ya registraste"))

        // Hoy sin registro no rompe la racha hasta que acabe el día
        val sinHoy = listOf(hoy - 3, hoy - 2, hoy - 1).map { dia(it) }
        val r2 = calcularRacha(sinHoy, hoy)
        assertEquals(3, r2.actual)
        assertEquals(3, r2.maxima)
        assertFalse(r2.hoyRegistrado)
        assertTrue(r2.ayerRegistrado)
        assertEquals("Registra algo hoy para mantener tu racha de 3 días.", r2.mensaje)

        // Racha antigua rota: ni hoy ni ayer
        val antigua = listOf(hoy - 5, hoy - 4).map { dia(it) }
        val r3 = calcularRacha(antigua, hoy)
        assertEquals(0, r3.actual)
        assertEquals(2, r3.maxima)
        assertFalse(r3.ayerRegistrado)
        assertTrue(r3.mensaje.contains("empezar una nueva racha"))

        // Sin registros
        val r0 = calcularRacha(emptyList(), hoy)
        assertEquals(0, r0.actual)
        assertEquals(0, r0.maxima)
        assertTrue(r0.mensaje.contains("primera comida"))

        // Racha máxima histórica mayor que la actual
        val historica = listOf(hoy - 10, hoy - 9, hoy - 8, hoy - 7, hoy - 1).map { dia(it) }
        val r4 = calcularRacha(historica, hoy)
        assertEquals(1, r4.actual)
        assertEquals(4, r4.maxima)

        // Mínimo de comidas por día configurable (2)
        val mixto = listOf(dia(hoy - 2, comidas = 2), dia(hoy - 1, comidas = 1), dia(hoy, comidas = 2))
        val r5 = calcularRacha(mixto, hoy, minimoComidas = 2)
        assertEquals(1, r5.actual)
        assertEquals(1, r5.maxima)
        assertEquals(2, r5.minimoComidas)
        assertEquals(setOf(hoy - 2L, hoy), r5.diasConRegistro)
    }

    @Test
    fun promedioSoloCuentaDiasConRegistro() {
        val dias = listOf(
            dia(hoy - 40, kcal = 3000.0), // fuera de ventana
            dia(hoy - 10, kcal = 1800.0, prote = 90.0),
            dia(hoy - 3, kcal = 2400.0, prote = 120.0),
            dia(hoy - 1, kcal = 2000.0, prote = 110.0),
            // día con 0 comidas no cuenta
            dia(hoy - 2, comidas = 0, kcal = 500.0),
        )
        val p7 = calcularPromedio(dias, PeriodoPromedio.DIAS_7, hoy, 2200)
        assertEquals(2, p7.diasConRegistro)
        assertEquals(2200.0, p7.mediaKcal, 0.0001)
        assertEquals(115.0, p7.mediaProteG, 0.0001)
        assertEquals(2, p7.diasEnObjetivo)
        assertEquals(100, p7.adherenciaPct)
        assertEquals(0.0, p7.diferencia(2200), 0.0001)

        val p14 = calcularPromedio(dias, PeriodoPromedio.DIAS_14, hoy, 2200)
        assertEquals(3, p14.diasConRegistro)
        assertEquals((1800.0 + 2400.0 + 2000.0) / 3, p14.mediaKcal, 0.0001)
        // 1800 queda fuera de 1980..2420; 2000 y 2400 dentro
        assertEquals(2, p14.diasEnObjetivo)
        assertEquals(67, p14.adherenciaPct)

        val p30 = calcularPromedio(dias, PeriodoPromedio.DIAS_30, hoy, 2200)
        assertEquals(3, p30.diasConRegistro)

        // Bordes de la ventana: hoy-6 entra en 7 días; hoy-7 no
        val bordes = listOf(dia(hoy - 7, kcal = 9000.0), dia(hoy - 6, kcal = 2100.0))
        val pb = calcularPromedio(bordes, PeriodoPromedio.DIAS_7, hoy, 2200)
        assertEquals(1, pb.diasConRegistro)
        assertEquals(2100.0, pb.mediaKcal, 0.0001)

        // Sin registros
        val vacio = calcularPromedio(emptyList(), PeriodoPromedio.DIAS_7, hoy, 2200)
        assertEquals(0, vacio.diasConRegistro)
        assertEquals(0.0, vacio.mediaKcal, 0.0001)
        assertNull(vacio.adherenciaPct)
        assertEquals(0.0, vacio.diferencia(2200), 0.0001)

        // Sin objetivo no hay días en objetivo
        val sinObjetivo = calcularPromedio(dias, PeriodoPromedio.DIAS_7, hoy, null)
        assertEquals(0, sinObjetivo.diasEnObjetivo)
        assertEquals(0, sinObjetivo.adherenciaPct)
    }

    @Test
    fun proyeccionUsaDiferenciaConElGastoDiario() {
        val deficit = calcularProyeccion(2000.0, 2700)!!
        assertEquals((2000.0 - 2700.0) * 7.0 / 7700.0, deficit.kgPorSemana, 0.0001)
        assertEquals("≈ −0,6 kg/semana", deficit.texto)
        assertTrue(deficit.rangoMinKg < deficit.kgPorSemana && deficit.rangoMaxKg > deficit.kgPorSemana)

        val mant = calcularProyeccion(2700.0, 2700)!!
        assertEquals("≈ 0,0 kg/semana (mantenimiento)", mant.texto)

        val superavit = calcularProyeccion(3000.0, 2700)!!
        assertEquals("≈ +0,3 kg/semana", superavit.texto)

        assertNull(calcularProyeccion(null, 2700))
        assertNull(calcularProyeccion(0.0, 2700))
        assertNull(calcularProyeccion(2000.0, 0))
    }

    @Test
    fun alimentoPermitidoFiltraRestriccionesYEvitados() {
        val ninguno = emptyList<RestriccionNutricion>()
        // Vegetariano
        val veg = listOf(RestriccionNutricion.VEGETARIANO)
        assertFalse(alimentoPermitido("Pechuga de pollo cocida", veg, emptyList()))
        assertFalse(alimentoPermitido("Bandeja paisa", veg, emptyList()))
        assertFalse(alimentoPermitido("Ajiaco santafereño", veg, emptyList()))
        assertFalse(alimentoPermitido("Atún en agua escurrido", veg, emptyList()))
        assertTrue(alimentoPermitido("Arepa con queso", veg, emptyList()))
        assertTrue(alimentoPermitido("Lentejas cocidas", veg, emptyList()))
        assertTrue(alimentoPermitido("Huevo entero cocido", veg, emptyList()))
        // Vegano
        val vegan = listOf(RestriccionNutricion.VEGANO)
        assertFalse(alimentoPermitido("Arepa con queso", vegan, emptyList()))
        assertFalse(alimentoPermitido("Huevo entero cocido", vegan, emptyList()))
        assertFalse(alimentoPermitido("Leche entera", vegan, emptyList()))
        assertFalse(alimentoPermitido("Café con leche", vegan, emptyList()))
        assertFalse(alimentoPermitido("Tortilla de patatas", vegan, emptyList()))
        assertFalse(alimentoPermitido("Pechuga de pollo cocida", vegan, emptyList()))
        assertTrue(alimentoPermitido("Arroz blanco cocido", vegan, emptyList()))
        assertTrue(alimentoPermitido("Lentejas cocidas", vegan, emptyList()))
        // Sin lactosa
        val sinLactosa = listOf(RestriccionNutricion.SIN_LACTOSA)
        assertFalse(alimentoPermitido("Leche entera", sinLactosa, emptyList()))
        assertFalse(alimentoPermitido("Café con leche", sinLactosa, emptyList()))
        assertFalse(alimentoPermitido("Arepa con queso", sinLactosa, emptyList()))
        assertFalse(alimentoPermitido("Pandebono", sinLactosa, emptyList()))
        assertTrue(alimentoPermitido("Arroz blanco cocido", sinLactosa, emptyList()))
        assertTrue(alimentoPermitido("Huevo entero cocido", sinLactosa, emptyList()))
        assertTrue(alimentoPermitido("Café solo", sinLactosa, emptyList()))
        // Sin gluten
        val sinGluten = listOf(RestriccionNutricion.SIN_GLUTEN)
        assertFalse(alimentoPermitido("Pan blanco", sinGluten, emptyList()))
        assertFalse(alimentoPermitido("Pasta cocida", sinGluten, emptyList()))
        assertFalse(alimentoPermitido("Buñuelo colombiano", sinGluten, emptyList()))
        assertFalse(alimentoPermitido("Tortilla de harina", sinGluten, emptyList()))
        assertTrue(alimentoPermitido("Tortilla de maíz", sinGluten, emptyList()))
        assertTrue(alimentoPermitido("Arepa de maíz", sinGluten, emptyList()))
        assertTrue(alimentoPermitido("Arroz blanco cocido", sinGluten, emptyList()))
        assertTrue(alimentoPermitido("Pandebono", sinGluten, emptyList()))
        // Alergias
        val frutos = listOf(RestriccionNutricion.ALERGIA_FRUTOS_SECOS)
        assertFalse(alimentoPermitido("Almendra", frutos, emptyList()))
        assertTrue(alimentoPermitido("Manzana", frutos, emptyList()))
        val marisco = listOf(RestriccionNutricion.ALERGIA_MARISCO)
        assertFalse(alimentoPermitido("Atún en agua escurrido", marisco, emptyList()))
        assertFalse(alimentoPermitido("Pulpo a la gallega", marisco, emptyList()))
        assertTrue(alimentoPermitido("Pechuga de pollo cocida", marisco, emptyList()))
        val huevo = listOf(RestriccionNutricion.ALERGIA_HUEVO)
        assertFalse(alimentoPermitido("Huevo entero cocido", huevo, emptyList()))
        assertFalse(alimentoPermitido("Huevos pericos", huevo, emptyList()))
        assertFalse(alimentoPermitido("Tortilla de patatas", huevo, emptyList()))
        assertTrue(alimentoPermitido("Arroz blanco cocido", huevo, emptyList()))
        // Alimentos evitados (por texto)
        assertFalse(alimentoPermitido("Cebolla", ninguno, listOf("Cebolla")))
        assertFalse(alimentoPermitido("Sofrito de tomate y cebolla", ninguno, listOf("cebolla")))
        assertFalse(alimentoPermitido("Arroz con pollo", ninguno, listOf("pollo")))
        assertTrue(alimentoPermitido("Arroz blanco cocido", ninguno, listOf("pollo")))
        assertTrue(alimentoPermitido("Arroz blanco cocido", ninguno, emptyList()))
    }

    private fun food(
        nombre: String,
        pais: String? = null,
        kcal: Double = 200.0,
        prote: Double = 10.0,
        fibra: Double = 2.0,
        unidad: String? = null,
        gramos: Double? = null,
        favorito: Boolean = false,
    ) = FoodItemEntity(
        nombre = nombre,
        nombreNormalizado = normalizarAlimento(nombre),
        pais = pais,
        fuente = FuenteAlimento.LOCAL,
        kcal100 = kcal,
        prote100 = prote,
        carb100 = 20.0,
        grasa100 = 5.0,
        fibra100 = fibra,
        unidadHabitual = unidad,
        gramosPorUnidad = gramos,
        esFavorito = favorito,
        actualizadoMillis = 1L,
    )

    @Test
    fun recomendacionesDiariasCalculanFaltantesYProponenProteinas() {
        val biblioteca = listOf(
            food("Pechuga de pollo", kcal = 165.0, prote = 31.0, unidad = "porción", gramos = 150.0),
            food("Arroz blanco", kcal = 130.0, prote = 2.7, fibra = 0.4),
        )
        val recs = recomendacionesDiarias(
            target = target,
            totalesHoy = MealTotals(kcal = 1000.0, proteG = 110.0, carbG = 100.0, grasG = 30.0, fibraG = 10.0),
            pais = null,
            restricciones = emptyList(),
            evitados = emptyList(),
            alimentos = biblioteca,
            entrenoHoy = false,
            fuerzaHoy = false,
        )
        val principal = recs.first()
        assertEquals("Hoy", principal.etiqueta)
        assertEquals("Te faltan 1.200 kcal y 40 g de proteína", principal.titulo)
        // 40 g / (31 g/100 g) = 129 → 130 g; 130 g × 165 kcal/100 g ≈ 215 kcal
        assertTrue(principal.detalle, principal.detalle.contains("130 g de Pechuga de pollo"))
        assertTrue(principal.detalle, principal.detalle.contains("215 kcal"))
        assertTrue(principal.detalle, principal.detalle.contains("40,3 g de proteína"))
        // Fibra: faltan 20 g
        val fibra = recs.first { it.titulo.contains("fibra") }
        assertTrue(fibra.titulo, fibra.titulo.contains("20 g"))
        // Entreno: hoy toca descanso
        assertTrue(recs.any { it.etiqueta == "Entreno" && it.titulo == "Hoy toca descanso" })
        // Sin país no hay sugerencia de país
        assertFalse(recs.any { it.etiqueta == "País" })

        val fuerza = recomendacionesDiarias(target, MealTotals(kcal = 1000.0), null, emptyList(), emptyList(), biblioteca, true, true)
        assertTrue(fuerza.any { it.etiqueta == "Entreno" && it.titulo == "Hoy entrenas fuerza" })
        val cardio = recomendacionesDiarias(target, MealTotals(kcal = 1000.0), null, emptyList(), emptyList(), biblioteca, true, false)
        assertTrue(cardio.any { it.etiqueta == "Entreno" && it.titulo == "Hoy tienes entrenamiento" })
    }

    @Test
    fun recomendacionesDiariasRespetanRestriccionesYPais() {
        val seed = FoodSeed.seedList()
        val recs = recomendacionesDiarias(
            target = target,
            totalesHoy = MealTotals(kcal = 1000.0, proteG = 110.0, carbG = 100.0, grasG = 30.0, fibraG = 12.0),
            pais = "CO",
            restricciones = listOf(RestriccionNutricion.VEGETARIANO),
            evitados = listOf("huevo", "lentejas", "frijoles"),
            alimentos = seed,
            entrenoHoy = false,
            fuerzaHoy = false,
        )
        val principal = recs.first()
        val detalleNorm = normalizarAlimento(principal.detalle)
        // No debe proponer carne/pescado ni alimentos evitados
        listOf("pollo", "carne", "pechuga", "atun", "huevo", "lentejas", "frijoles").forEach { prohibido ->
            assertFalse("No debe contener $prohibido: ${principal.detalle}", detalleNorm.contains(prohibido))
        }
        assertTrue(principal.detalle.contains("Puedes completar con"))
        // Sugerencia típica de Colombia presente
        val pais = recs.firstOrNull { it.etiqueta == "País" }
        assertNotNull(pais)
        assertEquals("Típico de Colombia", pais!!.titulo)
        assertFalse(normalizarAlimento(pais.detalle).contains("huevo"))
        assertFalse(normalizarAlimento(pais.detalle).contains("pollo"))

        // País sin alimentos locales en la biblioteca: no hay recomendación de país
        val sinPais = recomendacionesDiarias(target, MealTotals(), "AR", emptyList(), emptyList(), seed, false, false)
        assertFalse(sinPais.any { it.etiqueta == "País" })

        // Objetivo nulo: sin recomendaciones
        assertTrue(recomendacionesDiarias(null, MealTotals(), "CO", emptyList(), emptyList(), seed, false, false).isEmpty())
    }

    @Test
    fun recomendacionesDiariasMensajesSinCulpaSegunLoConsumido() {
        val biblioteca = listOf(food("Arroz blanco", kcal = 130.0, prote = 2.7))
        // Muy por encima del objetivo (>10 %)
        val pasado = recomendacionesDiarias(target, MealTotals(kcal = 2600.0, proteG = 150.0, fibraG = 40.0), null, emptyList(), emptyList(), biblioteca, false, false).first()
        assertEquals("Te has pasado 400 kcal de tu objetivo", pasado.titulo)
        assertTrue(pasado.detalle.contains("No pasa nada"))
        // Ligeramente por encima (dentro del 10 %)
        val cerca = recomendacionesDiarias(target, MealTotals(kcal = 2280.0, proteG = 150.0, fibraG = 40.0), null, emptyList(), emptyList(), biblioteca, false, false).first()
        assertEquals("Estás muy cerca de tu objetivo de calorías", cerca.titulo)
        // Casi completo por debajo
        val casi = recomendacionesDiarias(target, MealTotals(kcal = 2150.0, proteG = 145.0, fibraG = 35.0), null, emptyList(), emptyList(), biblioteca, false, false).first()
        assertEquals("Casi completas tu objetivo de hoy", casi.titulo)
        // Sin nada registrado hoy
        val inicio = recomendacionesDiarias(target, MealTotals(), null, emptyList(), emptyList(), biblioteca, false, false).first()
        assertTrue(inicio.titulo, inicio.titulo.startsWith("Aún no has registrado nada hoy: te quedan 2.200 kcal y 150 g de proteína"))
    }

    private fun promedio7(
        n: Int = 5,
        media: Double = 2100.0,
        enObjetivo: Int = 4,
    ) = PromedioNutricion(
        periodo = PeriodoPromedio.DIAS_7,
        diasConRegistro = n,
        mediaKcal = media,
        mediaProteG = 110.0,
        mediaCarbG = 230.0,
        mediaGrasG = 70.0,
        mediaFibraG = 24.0,
        diasEnObjetivo = enObjetivo,
    )

    private fun racha(actual: Int, maxima: Int = actual, hoyRegistrado: Boolean = actual > 0) =
        RachaNutricion(actual, maxima, hoyRegistrado, actual > 0, emptySet())

    @Test
    fun recomendacionesSemanalesResumenAdherenciaRachaYPeso() {
        // Sin registros esta semana
        val vacia = recomendacionesSemanales(ObjetivoNutricion.DEFICIT, 2200, promedio7(n = 0, media = 0.0, enObjetivo = 0), racha(0, hoyRegistrado = false))
        assertTrue(vacia.first().titulo.contains("Aún no hay registros esta semana"))

        // Media cerca del objetivo y adherencia
        val cerca = recomendacionesSemanales(ObjetivoNutricion.DEFICIT, 2200, promedio7(n = 5, media = 2100.0, enObjetivo = 4), racha(3))
        val semana = cerca.first()
        assertEquals("Tu semana frente al objetivo", semana.titulo)
        assertTrue(semana.detalle, semana.detalle.contains("Registraste 5 de 7 días."))
        assertTrue(semana.detalle, semana.detalle.contains("4 días dentro del ±10 % del objetivo (80 %)."))
        assertTrue(semana.detalle, semana.detalle.contains("muy cerca del objetivo"))
        val r = cerca.first { it.etiqueta == "Racha" }
        assertEquals("Racha de 3 días", r.titulo)
        assertTrue(r.detalle, r.detalle.contains("Llevas 3 días seguidos registrando"))

        // Muy por debajo (déficit vs volumen)
        val bajoDeficit = recomendacionesSemanales(ObjetivoNutricion.DEFICIT, 2200, promedio7(media = 1400.0, enObjetivo = 0), racha(1)).first()
        assertTrue(bajoDeficit.detalle, bajoDeficit.detalle.contains("bastante por debajo del objetivo"))
        assertTrue(bajoDeficit.detalle, bajoDeficit.detalle.contains("no hace falta pasar hambre"))
        assertTrue(bajoDeficit.detalle, bajoDeficit.detalle.contains("Ningún día quedó dentro del ±10 % del objetivo"))
        val bajoVolumen = recomendacionesSemanales(ObjetivoNutricion.VOLUMEN, 2800, promedio7(media = 1800.0, enObjetivo = 0), racha(1)).first()
        assertTrue(bajoVolumen.detalle, bajoVolumen.detalle.contains("Para ganar músculo"))

        // Algo por debajo (entre 80 % y 90 % del objetivo)
        val algoBajo = recomendacionesSemanales(ObjetivoNutricion.DEFICIT, 2200, promedio7(media = 1870.0, enObjetivo = 0), racha(2)).first()
        assertTrue(algoBajo.detalle, algoBajo.detalle.contains("algo por debajo del objetivo"))

        // Por encima del objetivo
        val alto = recomendacionesSemanales(ObjetivoNutricion.DEFICIT, 2200, promedio7(n = 6, media = 2700.0, enObjetivo = 0), racha(2)).first()
        assertTrue(alto.detalle, alto.detalle.contains("por encima del objetivo"))
        assertTrue(alto.detalle, alto.detalle.contains("revisa bebidas"))

        // Sin objetivo: no compara, pero informa de los días
        val sinObjetivo = recomendacionesSemanales(null, null, promedio7(), racha(0, maxima = 5, hoyRegistrado = false))
        assertTrue(sinObjetivo.first().detalle.contains("Registraste 5 de 7 días."))
        val rachaRetomar = sinObjetivo.first { it.etiqueta == "Racha" }
        assertEquals("Racha de 0 días", rachaRetomar.titulo)
        assertTrue(rachaRetomar.detalle, rachaRetomar.detalle.contains("mejor racha es de 5 días"))

        // Peso registrado: bajada, subida, estable y periodo corto
        val conPeso = recomendacionesSemanales(
            ObjetivoNutricion.DEFICIT, 2200, promedio7(), racha(3),
            pesoInicioKg = 80.0, pesoFinKg = 78.5, diasEntrePesos = 30,
        )
        val peso = conPeso.first { it.etiqueta == "Peso" }
        assertEquals("Evolución del peso", peso.titulo)
        assertTrue(peso.detalle, peso.detalle.contains("bajó 1,5 kg"))
        assertTrue(peso.detalle, peso.detalle.contains("80,0 → 78,5 kg"))
        val subio = recomendacionesSemanales(ObjetivoNutricion.VOLUMEN, 2800, promedio7(), racha(2), 79.0, 80.2, 21).first { it.etiqueta == "Peso" }
        assertTrue(subio.detalle, subio.detalle.contains("subió 1,2 kg"))
        val estable = recomendacionesSemanales(ObjetivoNutricion.MANTENIMIENTO, null, promedio7(), racha(2), 80.0, 80.1, 30).first { it.etiqueta == "Peso" }
        assertTrue(estable.detalle, estable.detalle.contains("se mantiene estable"))
        val corto = recomendacionesSemanales(ObjetivoNutricion.DEFICIT, 2200, promedio7(), racha(3), 80.0, 78.5, 5)
        assertFalse(corto.any { it.etiqueta == "Peso" })
    }
}
