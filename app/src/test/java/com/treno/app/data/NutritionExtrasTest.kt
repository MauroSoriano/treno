package com.treno.app.data

import com.treno.app.data.entity.FoodItemEntity
import com.treno.app.data.entity.MealEntryEntity
import com.treno.app.data.entity.MealItemEntity
import com.treno.app.data.model.FuenteAlimento
import com.treno.app.data.model.OrigenComida
import com.treno.app.data.model.TipoComida
import com.treno.app.data.nutrition.DiaNutricion
import com.treno.app.data.nutrition.generarCsvNutricion
import com.treno.app.data.nutrition.normalizarCodigoBarras
import com.treno.app.data.nutrition.parseOpenFoodFactsBarcode
import com.treno.app.data.nutrition.productUrl
import com.treno.app.data.nutrition.resumenNutricionSemanal
import com.treno.app.data.nutrition.weeklyNutritionSummaryNotificationText
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class NutritionExtrasTest {

    // ------------------------------------------------------------ CSV de nutrición

    @Test
    fun csvNutricionIncluyeTodasLasColumnasYEscapaComas() {
        val fecha = LocalDate.of(2026, 12, 18).toEpochDay()
        val desayuno = MealEntryEntity(
            id = 10,
            fecha = fecha,
            tipoComida = TipoComida.DESAYUNO,
            horaMillis = Instant.parse("2026-12-18T07:30:00Z").toEpochMilli(), // 08:30 en Madrid
            descripcion = "Café con leche y tostada",
            origen = OrigenComida.TEXTO,
        )
        val cena = MealEntryEntity(
            id = 11,
            fecha = fecha,
            tipoComida = TipoComida.CENA,
            horaMillis = Instant.parse("2026-12-18T20:05:00Z").toEpochMilli(), // 21:05 en Madrid
            origen = OrigenComida.PLAN,
        )
        val itemTostada = MealItemEntity(
            id = 1, mealId = 10, foodId = null, nombre = "Pan, integral \"artesano\"",
            cantidad = 1.0, unidad = "rebanada", gramos = 30.0, kcal = 80.4, proteG = 3.2,
            carbG = 14.0, grasG = 1.1, fibraG = 2.4, fuente = FuenteAlimento.USUARIO, createdAt = 1L,
        )
        val itemCafe = MealItemEntity(
            id = 2, mealId = 10, foodId = 3, nombre = "Café con leche",
            cantidad = 1.0, unidad = "taza", gramos = 240.0, kcal = 120.0, proteG = 6.2,
            carbG = 11.5, grasG = 5.8, fibraG = 0.0, fuente = FuenteAlimento.LOCAL, createdAt = 2L,
        )
        val itemCena = MealItemEntity(
            id = 3, mealId = 11, foodId = null, nombre = "Lentejas guisadas",
            cantidad = 1.0, unidad = "ración", gramos = 300.0, kcal = 420.0, proteG = 24.0,
            carbG = 52.0, grasG = 11.0, fibraG = 12.0, fuente = FuenteAlimento.RECETA, createdAt = 3L,
        )
        val csv = generarCsvNutricion(
            comidas = listOf(cena, desayuno), // desordenadas a propósito
            items = listOf(itemCafe, itemCena, itemTostada),
            zone = ZoneId.of("Europe/Madrid"),
        )
        assertEquals(3, csv.filas)
        val lineas = csv.texto.trimEnd().split("\r\n")
        assertEquals(4, lineas.size)
        assertEquals(
            "fecha,hora,tipo_comida,alimento,cantidad,unidad,gramos,kcal,proteina_g,carbohidratos_g,grasa_g,fibra_g,origen_comida,fuente_alimento",
            lineas[0],
        )
        assertEquals(
            "2026-12-18,08:30,Desayuno,\"Pan, integral \"\"artesano\"\"\",1.0,rebanada,30.0,80.4,3.2,14.0,1.1,2.4,Texto,Propio",
            lineas[1],
        )
        assertEquals(
            "2026-12-18,08:30,Desayuno,Café con leche,1.0,taza,240.0,120.0,6.2,11.5,5.8,0.0,Texto,Local",
            lineas[2],
        )
        assertEquals(
            "2026-12-18,21:05,Cena,Lentejas guisadas,1.0,ración,300.0,420.0,24.0,52.0,11.0,12.0,Plan,Receta",
            lineas[3],
        )

        val vacio = generarCsvNutricion(emptyList(), emptyList())
        assertEquals(0, vacio.filas)
        assertEquals(1, vacio.texto.trimEnd().split("\r\n").size)
    }

    // ------------------------------------------------------------ código de barras

    @Test
    fun normalizaCodigoDeBarras() {
        assertEquals("8410000810000", normalizarCodigoBarras("8410 0008-1000 0"))
        assertEquals("7702001010299", normalizarCodigoBarras(" 7702001010299 "))
        assertEquals("12345678", normalizarCodigoBarras("12345678"))
        assertNull(normalizarCodigoBarras("1234567"))
        assertNull(normalizarCodigoBarras("123456789012345"))
        assertNull(normalizarCodigoBarras("8410ABC810000"))
        assertNull(normalizarCodigoBarras(""))
        assertTrue(productUrl("8410 0008 10000").contains("/product/8410000810000?"))
    }

    @Test
    fun interpretaProductoDeOpenFoodFactsPorCodigo() {
        val json = """
            {
              "code": "8410000810000",
              "status": 1,
              "product": {
                "code": "8410000810000",
                "product_name": "Galletas integrales de avena",
                "brands": "Marca Prueba",
                "serving_quantity": "30",
                "nutriments": {
                  "energy-kcal_100g": 410,
                  "proteins_100g": 9.5,
                  "carbohydrates_100g": 62.3,
                  "fat_100g": 13.2,
                  "fiber_100g": 6.4
                }
              }
            }
        """.trimIndent()
        val food: FoodItemEntity? = parseOpenFoodFactsBarcode(json, nowMillis = 123L)
        assertNotNull(food)
        food!!
        assertEquals("Galletas integrales de avena (Marca Prueba)", food.nombre)
        assertEquals("8410000810000", food.codigoBarras)
        assertEquals(FuenteAlimento.OPEN_FOOD_FACTS, food.fuente)
        assertEquals(410.0, food.kcal100, 0.001)
        assertEquals(9.5, food.prote100, 0.001)
        assertEquals(62.3, food.carb100, 0.001)
        assertEquals(13.2, food.grasa100, 0.001)
        assertEquals(6.4, food.fibra100, 0.001)
        assertEquals("porción", food.unidadHabitual)
        assertEquals(30.0, food.gramosPorUnidad!!, 0.001)

        assertNull(parseOpenFoodFactsBarcode("""{"status":0,"status_verbose":"product not found"}""", 1L))
        assertNull(
            parseOpenFoodFactsBarcode(
                """{"status":1,"product":{"product_name":"Sin macros","nutriments":{}}}""",
                1L,
            ),
        )
        assertNull(parseOpenFoodFactsBarcode("no es json", 1L))
    }

    // ------------------------------------------------------------ resumen semanal de nutrición

    @Test
    fun resumenSemanalNutricionCalculaMediaAdherenciaYRacha() {
        // Semana del lunes 14 al domingo 20 de diciembre de 2026; hoy miércoles 16.
        val lunes = LocalDate.of(2026, 12, 14).toEpochDay()
        val dias = listOf(
            DiaNutricion(fecha = lunes, comidas = 3, kcal = 2000.0, proteG = 140.0, carbG = 220.0, grasG = 65.0, fibraG = 30.0),
            DiaNutricion(fecha = lunes + 1, comidas = 2, kcal = 2200.0, proteG = 150.0, carbG = 250.0, grasG = 70.0, fibraG = 28.0),
            DiaNutricion(fecha = lunes + 2, comidas = 3, kcal = 1800.0, proteG = 130.0, carbG = 190.0, grasG = 60.0, fibraG = 27.0),
            // Día de una semana anterior: no debe contar en la media ni en la adherencia
            DiaNutricion(fecha = lunes - 10, comidas = 4, kcal = 3500.0, proteG = 100.0, carbG = 300.0, grasG = 150.0, fibraG = 10.0),
        )
        val resumen = resumenNutricionSemanal(dias, objetivoKcal = 2000, hoy = lunes + 2)
        assertEquals(lunes, resumen.mondayEpochDay)
        assertEquals(3, resumen.diasRegistrados)
        assertEquals(2000.0, resumen.mediaKcal, 0.001)
        assertEquals(3, resumen.diasEnObjetivo)
        assertEquals(100, resumen.adherenciaPct)
        assertEquals(3, resumen.rachaActual)
        assertTrue(resumen.tieneDatos)
        val texto = weeklyNutritionSummaryNotificationText(resumen)
        assertTrue(texto, texto.contains("3 días registrados"))
        assertTrue(texto, texto.contains("media 2.000 kcal/día"))
        assertTrue(texto, texto.contains("100 % dentro del objetivo"))
        assertTrue(texto, texto.contains("racha 3 días"))
        assertTrue(texto, texto.contains("Buen trabajo"))

        // Con objetivo distinto baja la adherencia
        val estricto = resumenNutricionSemanal(dias, objetivoKcal = 1500, hoy = lunes + 2)
        assertEquals(0, estricto.diasEnObjetivo)
        assertEquals(0, estricto.adherenciaPct)
        assertTrue(weeklyNutritionSummaryNotificationText(estricto).contains("Sin presión"))

        // Sin objetivo no hay adherencia
        val sinObjetivo = resumenNutricionSemanal(dias, objetivoKcal = null, hoy = lunes + 2)
        assertNull(sinObjetivo.adherenciaPct)
        assertEquals(3, sinObjetivo.diasRegistrados)

        // Semana sin registros
        val vacio = resumenNutricionSemanal(emptyList(), objetivoKcal = 2000, hoy = lunes + 2)
        assertEquals(0, vacio.diasRegistrados)
        assertNull(vacio.adherenciaPct)
        assertTrue(weeklyNutritionSummaryNotificationText(vacio).contains("aún no has registrado comidas"))
    }
}
