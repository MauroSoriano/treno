package com.treno.app.data

import com.treno.app.data.backup.BackupCodec
import com.treno.app.data.backup.BackupData
import com.treno.app.data.entity.MealPlanEntity
import com.treno.app.data.entity.MealPlanMealEntity
import com.treno.app.data.entity.SavedMealEntity
import com.treno.app.data.entity.SavedMealItemEntity
import com.treno.app.data.entity.ShoppingItemEntity
import com.treno.app.data.entity.UserRecipeEntity
import com.treno.app.data.model.RestriccionNutricion
import com.treno.app.data.model.TipoComida
import com.treno.app.data.nutrition.AptitudPlan
import com.treno.app.data.nutrition.RACIONES_PLAN
import com.treno.app.data.nutrition.RecipeBook
import com.treno.app.data.nutrition.UserRecipeInput
import com.treno.app.data.nutrition.aReceta
import com.treno.app.data.nutrition.agregarIngredientes
import com.treno.app.data.nutrition.categoriaIngrediente
import com.treno.app.data.nutrition.claveDeComida
import com.treno.app.data.nutrition.cumpleObjetivo
import com.treno.app.data.nutrition.etiquetaOrigenReceta
import com.treno.app.data.nutrition.generarPlan
import com.treno.app.data.nutrition.parsearIngrediente
import com.treno.app.data.nutrition.platoDesdeComidaGuardada
import com.treno.app.data.nutrition.platoDesdeReceta
import com.treno.app.data.nutrition.racionesParaObjetivo
import com.treno.app.data.nutrition.recetaPermitida
import com.treno.app.data.nutrition.siguienteAlternativa
import com.treno.app.data.nutrition.slotsDelDia
import com.treno.app.data.nutrition.validarRecetaPropia
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class MealPlanShoppingTest {

    private val platos = RecipeBook.recetas.map { platoDesdeReceta(it) }

    // ------------------------------------------------------------ plan

    @Test
    fun franjasDelDiaRepartenElObjetivo() {
        for (n in 2..6) {
            val slots = slotsDelDia(n)
            assertEquals(n, slots.size)
            assertEquals("Fracciones de $n", 1.0, slots.sumOf { it.fraccion }, 0.0001)
            assertTrue(slots.any { it.aptitud == AptitudPlan.PRINCIPAL })
            if (n >= 3) assertTrue(slots.any { it.aptitud == AptitudPlan.DESAYUNO })
            if (n >= 4) assertTrue(slots.any { it.aptitud == AptitudPlan.SNACK })
        }
        // Límites 2–6
        assertEquals(2, slotsDelDia(1).size)
        assertEquals(6, slotsDelDia(9).size)
        assertEquals(listOf("Desayuno", "Almuerzo", "Cena"), slotsDelDia(3).map { it.etiqueta })
        assertEquals(listOf("Desayuno", "Media mañana", "Almuerzo", "Merienda", "Cena"), slotsDelDia(5).map { it.etiqueta })
    }

    @Test
    fun aptitudesDeRecetasYSalvadas() {
        val avena = platoDesdeReceta(RecipeBook.porId(23)!!)
        assertTrue(avena.aptoDesayuno)
        assertTrue(avena.aptoSnack)
        assertFalse(avena.aptoPrincipal)

        val arrozPollo = platoDesdeReceta(RecipeBook.porId(3)!!)
        assertTrue(arrozPollo.aptoPrincipal)
        assertFalse(arrozPollo.aptoDesayuno)

        val cafe = platoDesdeReceta(RecipeBook.porId(25)!!)
        assertTrue(cafe.aptoDesayuno)
        assertTrue(cafe.aptoSnack)
        assertFalse(cafe.aptoPrincipal)

        val tortitas = platoDesdeReceta(RecipeBook.porId(34)!!)
        assertTrue(tortitas.aptoDesayuno && tortitas.aptoSnack && !tortitas.aptoPrincipal)

        val guacamole = platoDesdeReceta(RecipeBook.porId(12)!!)
        assertTrue(guacamole.aptoSnack)
        assertTrue(guacamole.aptoPrincipal)

        val guardadaDesayuno = platoDesdeComidaGuardada(7, "Mi desayuno habitual", TipoComida.DESAYUNO, 350, 18, 40, 12, 4)
        assertTrue(guardadaDesayuno.aptoDesayuno)
        assertFalse(guardadaDesayuno.aptoPrincipal)
        assertEquals("g:7", guardadaDesayuno.clave)

        val guardadaCena = platoDesdeComidaGuardada(8, "Mi cena", TipoComida.CENA, 450, 30, 45, 15, 5)
        assertTrue(guardadaCena.aptoPrincipal)
        assertFalse(guardadaCena.aptoDesayuno)
        assertFalse(guardadaCena.aptoSnack)
    }

    @Test
    fun planDe7DiasCumpleObjetivoYVaríaLosPlatos() {
        val objetivo = intArrayOf(2200, 150, 240, 70, 30)
        val plan = generarPlan(
            objetivoKcal = objetivo[0], objetivoProteG = objetivo[1], objetivoCarbG = objetivo[2],
            objetivoGrasG = objetivo[3], objetivoFibraG = objetivo[4],
            comidasPorDia = 3, dias = 7, platos = platos, semilla = 20_805L,
        )
        assertEquals(7, plan.size)
        plan.forEach { dia ->
            assertEquals(3, dia.comidas.size)
            assertEquals(listOf(TipoComida.DESAYUNO, TipoComida.ALMUERZO, TipoComida.CENA), dia.comidas.map { it.tipoComida })
            assertTrue("Día ${dia.dia}: ${dia.totalKcal} kcal", cumpleObjetivo(dia, objetivo[0], objetivo[1], objetivo[2], objetivo[3]))
            assertTrue("Kcal día ${dia.dia}", kotlin.math.abs(dia.totalKcal - objetivo[0]) <= objetivo[0] * 0.07)
            assertTrue(dia.comidas.all { it.raciones in RACIONES_PLAN })
            // Los platos principales del día no se repiten entre sí
            assertNotEquals(dia.comidas[1].plato.clave, dia.comidas[2].plato.clave)
        }
        // No se repite la misma franja dos días seguidos
        for (i in 0 until 7) {
            val dia = plan[i].comidas
            val apto = dia.all { c -> platos.any { it.clave == c.plato.clave } }
            assertTrue(apto)
            if (i > 0) {
                for (slot in 0 until 3) {
                    assertNotEquals(
                        "Franja $slot repetida el día ${i + 1}",
                        plan[i - 1].comidas[slot].plato.clave,
                        plan[i].comidas[slot].plato.clave,
                    )
                }
            }
        }
        // Los 7 días son distintos y, con 3 comidas, los 21 platos de la semana no se repiten
        val firmas = plan.map { dia -> dia.comidas.map { it.plato.clave } }
        assertEquals("Días repetidos en el plan", 7, firmas.distinct().size)
        val clavesSemana = firmas.flatten()
        assertEquals(
            "Platos repetidos en la semana: ${clavesSemana.groupingBy { it }.eachCount().filter { it.value > 1 }}",
            clavesSemana.size,
            clavesSemana.distinct().size,
        )
    }

    @Test
    fun planDe7DiasEsVariadoEnTodasLasFrecuenciasDeComidas() {
        val objetivo = intArrayOf(2209, 156, 239, 70, 31)
        for (comidas in 2..6) {
            val plan = generarPlan(
                objetivoKcal = objetivo[0], objetivoProteG = objetivo[1], objetivoCarbG = objetivo[2],
                objetivoGrasG = objetivo[3], objetivoFibraG = objetivo[4],
                comidasPorDia = comidas, dias = 7, platos = platos, semilla = 20_806L,
            )
            assertEquals("comidas=$comidas", 7, plan.size)
            val firmas = plan.map { dia -> dia.comidas.map { it.plato.clave } }
            assertEquals("comidas=$comidas: días repetidos", 7, firmas.distinct().size)
            plan.forEach { dia ->
                assertEquals(comidas, dia.comidas.size)
                assertEquals(slotsDelDia(comidas).map { it.tipoComida }, dia.comidas.map { it.tipoComida })
                assertTrue(
                    "comidas=$comidas, día=${dia.dia}: kcal=${dia.totalKcal}, P=${dia.totalProteG}, C=${dia.totalCarbG}, G=${dia.totalGrasG}",
                    cumpleObjetivo(dia, objetivo[0], objetivo[1], objetivo[2], objetivo[3]),
                )
                assertTrue("raciones válidas", dia.comidas.all { it.raciones in RACIONES_PLAN })
            }
            // Sin repetir la misma franja dos días seguidos
            for (i in 1 until 7) {
                for (slot in 0 until comidas) {
                    assertNotEquals(
                        "comidas=$comidas, franja $slot repetida el día ${i + 1}",
                        plan[i - 1].comidas[slot].plato.clave,
                        plan[i].comidas[slot].plato.clave,
                    )
                }
            }
            // Con 2 a 4 comidas al día hay platos suficientes para no repetir ninguno en la semana
            if (comidas in 2..4) {
                val claves = firmas.flatten()
                assertEquals(
                    "comidas=$comidas: platos repetidos en la semana",
                    claves.size,
                    claves.distinct().size,
                )
            }
            // Desayunos y comidas principales no se repiten en la semana (cualquier frecuencia)
            val slots = slotsDelDia(comidas)
            slots.forEachIndexed { idx, slot ->
                if (slot.aptitud != AptitudPlan.SNACK) {
                    val usados = plan.map { it.comidas[idx].plato.clave }
                    assertEquals(
                        "comidas=$comidas, ${slot.etiqueta} repetida en la semana",
                        usados.size,
                        usados.distinct().size,
                    )
                }
            }
        }
    }

    @Test
    fun planSeAdaptaANumeroDeComidasYADistintosObjetivos() {
        val casos = listOf(
            Triple(2, intArrayOf(2000, 130, 220, 60, 28), 3),
            Triple(3, intArrayOf(1600, 110, 160, 50, 25), 2),
            Triple(4, intArrayOf(2400, 160, 280, 75, 32), 2),
            Triple(5, intArrayOf(2200, 150, 240, 70, 30), 2),
            Triple(6, intArrayOf(2800, 170, 330, 80, 35), 2),
        )
        for ((comidas, obj, dias) in casos) {
            val plan = generarPlan(
                objetivoKcal = obj[0], objetivoProteG = obj[1], objetivoCarbG = obj[2],
                objetivoGrasG = obj[3], objetivoFibraG = obj[4],
                comidasPorDia = comidas, dias = dias, platos = platos, semilla = 7L,
            )
            assertEquals("comidas=$comidas", dias, plan.size)
            plan.forEach { dia ->
                assertEquals("comidas=$comidas", comidas, dia.comidas.size)
                assertEquals(slotsDelDia(comidas).map { it.tipoComida }, dia.comidas.map { it.tipoComida })
                assertTrue(
                    "comidas=$comidas, obj=${obj[0]}, kcal=${dia.totalKcal}, P=${dia.totalProteG}, C=${dia.totalCarbG}, G=${dia.totalGrasG}",
                    cumpleObjetivo(dia, obj[0], obj[1], obj[2], obj[3]),
                )
            }
        }
    }

    @Test
    fun planRespetaPlatosPermitidosYUsaComidasGuardadas() {
        val veg = listOf(RestriccionNutricion.VEGETARIANO)
        val permitidos = RecipeBook.recetas.filter { recetaPermitida(it, veg, emptyList()) }
        assertTrue(permitidos.size >= 20)
        val plan = generarPlan(
            objetivoKcal = 2000, objetivoProteG = 105, objetivoCarbG = 220, objetivoGrasG = 64, objetivoFibraG = 30,
            comidasPorDia = 3, dias = 3, platos = permitidos.map { platoDesdeReceta(it) }, semilla = 3L,
        )
        assertEquals(3, plan.size)
        val nombres = permitidos.map { it.nombre }.toSet()
        plan.forEach { dia ->
            assertTrue(dia.comidas.all { it.plato.nombre in nombres })
            assertTrue("kcal veg=${dia.totalKcal}", kotlin.math.abs(dia.totalKcal - 2000) <= 2000 * 0.07)
        }

        // Con muy pocos platos (p. ej. recetas propias + una comida guardada) también genera
        val guardada = platoDesdeComidaGuardada(1, "Mi desayuno", TipoComida.DESAYUNO, 350, 20, 40, 12, 4)
        val pocos = listOf(
            guardada,
            platoDesdeReceta(RecipeBook.porId(1)!!),
            platoDesdeReceta(RecipeBook.porId(3)!!),
            platoDesdeReceta(RecipeBook.porId(23)!!),
        )
        val planPequeno = generarPlan(
            objetivoKcal = 2000, objetivoProteG = 130, objetivoCarbG = 210, objetivoGrasG = 65, objetivoFibraG = 28,
            comidasPorDia = 3, dias = 2, platos = pocos, semilla = 1L,
        )
        assertEquals(2, planPequeno.size)
        assertTrue(planPequeno.all { it.comidas.size == 3 && it.comidas.all { c -> c.plato.clave in pocos.map { p -> p.clave } } })

        // Sin platos o sin objetivo no hay plan
        assertTrue(generarPlan(0, 0, 0, 0, 0, 3, 7, platos).isEmpty())
        assertTrue(generarPlan(2200, 150, 240, 70, 30, 3, 0, platos).isEmpty())
        assertTrue(generarPlan(2200, 150, 240, 70, 30, 3, 7, emptyList()).isEmpty())
    }

    @Test
    fun cambiarComidaProponeOtraAlternativaYRaciones() {
        val actual = MealPlanMealEntity(
            id = 1, planId = 1, dia = 0, orden = 1, tipoComida = TipoComida.CENA, etiqueta = "Cena",
            recetaId = 3, nombre = "Arroz con pollo casero", raciones = 1.0,
            kcal = 480.0, proteG = 34.0, carbG = 55.0, grasG = 12.0, fibraG = 3.0, imagen = "food_arroz_pollo",
        )
        assertEquals("r:3", claveDeComida(actual))
        val alternativa = siguienteAlternativa(actual, platos, emptySet())!!
        assertNotEquals("r:3", alternativa.clave)
        assertTrue(alternativa.aptoPrincipal)
        assertTrue(alternativa.kcal in 100..1200)
        // Evita los platos ya usados ese día
        val conBloqueo = siguienteAlternativa(actual, platos, setOf(alternativa.clave))!!
        assertNotEquals("r:3", conBloqueo.clave)
        assertNotEquals(alternativa.clave, conBloqueo.clave)

        // Ración que más se acerca al objetivo de kcal
        assertEquals(1.5, racionesParaObjetivo(200, 300.0), 0.0001)
        assertEquals(0.5, racionesParaObjetivo(550, 300.0), 0.0001)
        assertEquals(2.0, racionesParaObjetivo(180, 340.0), 0.0001)

        // cumpleObjetivo
        val diaOk = generarPlan(2200, 150, 240, 70, 30, 3, 1, platos, 1L).first()
        assertTrue(cumpleObjetivo(diaOk, 2200, 150, 240, 70))
        assertFalse(cumpleObjetivo(diaOk, 1600, 150, 240, 70))
    }

    // ------------------------------------------------------------ lista de la compra

    @Test
    fun interpretaLineasDeIngredientesYCategorias() {
        val espaguetis = parsearIngrediente("320 g de espaguetis")!!
        assertEquals("Espaguetis", espaguetis.nombre)
        assertEquals(320.0, espaguetis.cantidad!!, 0.0001)
        assertEquals("g", espaguetis.unidad)
        assertEquals("Cereales y pan", espaguetis.categoria)

        val arepas = parsearIngrediente("2 arepas de maíz (160 g)")!!
        assertEquals("Arepas de maíz", arepas.nombre)
        assertEquals(160.0, arepas.cantidad!!, 0.0001)
        assertEquals("g", arepas.unidad)
        assertEquals("Cereales y pan", arepas.categoria)

        val leche = parsearIngrediente("1/2 taza de leche")!!
        assertEquals("Leche", leche.nombre)
        assertEquals(0.5, leche.cantidad!!, 0.0001)
        assertEquals("taza", leche.unidad)
        assertEquals("Lácteos y huevos", leche.categoria)

        val patatas = parsearIngrediente("1,5 kg de patatas")!!
        assertEquals("Patatas", patatas.nombre)
        assertEquals(1.5, patatas.cantidad!!, 0.0001)
        assertEquals("kg", patatas.unidad)
        assertEquals("Verduras y frutas", patatas.categoria)

        val aceite = parsearIngrediente("2 cucharadas de aceite de oliva")!!
        assertEquals("Aceite de oliva", aceite.nombre)
        assertEquals("cucharada", aceite.unidad)
        assertEquals("Despensa", aceite.categoria)

        val ajo = parsearIngrediente("1 diente de ajo")!!
        assertEquals("Ajo", ajo.nombre)
        assertEquals("diente", ajo.unidad)
        assertEquals("Verduras y frutas", ajo.categoria)

        val sal = parsearIngrediente("Sal y pimienta al gusto")!!
        assertNull(sal.cantidad)
        assertEquals("Sal y pimienta", sal.nombre)
        assertEquals("Despensa", sal.categoria)

        val pizca = parsearIngrediente("1 pizca de sal")!!
        assertEquals("Sal", pizca.nombre)
        assertEquals("pizca", pizca.unidad)
        assertEquals("Despensa", pizca.categoria)

        val coco = parsearIngrediente("200 ml de leche de coco")!!
        assertEquals("Leche de coco", coco.nombre)
        assertEquals("ml", coco.unidad)
        assertEquals("Despensa", coco.categoria)

        val caldo = parsearIngrediente("1 taza de caldo de pollo")!!
        assertEquals("Caldo de pollo", caldo.nombre)
        assertEquals("Despensa", caldo.categoria)

        val pechuga = parsearIngrediente("2 pechugas de pollo")!!
        assertEquals("Pechugas de pollo", pechuga.nombre)
        assertEquals("Proteínas", pechuga.categoria)

        val cebolla = parsearIngrediente("1/2 cebolla")!!
        assertEquals("Cebolla", cebolla.nombre)
        assertEquals(0.5, cebolla.cantidad!!, 0.0001)
        assertEquals("uds", cebolla.unidad)
        assertEquals("Verduras y frutas", cebolla.categoria)

        val freir = parsearIngrediente("Aceite para freír o air fryer")!!
        assertEquals("Aceite", freir.nombre)
        assertNull(freir.cantidad)
        assertEquals("Despensa", freir.categoria)

        val huevos = parsearIngrediente("3 huevos")!!
        assertEquals("Huevos", huevos.nombre)
        assertEquals("Lácteos y huevos", huevos.categoria)

        val queso = parsearIngrediente("80 g de queso feta")!!
        assertEquals("Lácteos y huevos", queso.categoria)

        assertNull(parsearIngrediente(""))
        assertNull(parsearIngrediente("- "))
        assertNull(parsearIngrediente("(opcional)"))
        assertEquals("Verduras y frutas", categoriaIngrediente("Judías verdes"))
        assertEquals("Cereales y pan", categoriaIngrediente("Pan rallado"))
    }

    @Test
    fun agregaIngredientesPorCategoriaYSumaCantidades() {
        val items = agregarIngredientes(
            listOf(
                "2 tomates" to 1.0,
                "1 tomate" to 1.0,
                "2 huevos" to 1.0,
                "3 huevos" to 1.0,
                "Sal y pimienta al gusto" to 1.32,
                "Sal y pimienta al gusto" to 0.5,
                "100 g de arroz" to 0.5,
                "100 g de arroz" to 1.0,
                "200 g de algo" to 0.0, // factor 0: se ignora
            )
        )
        val tomate = items.first { it.nombre == "Tomate" }
        assertEquals("360 g", tomate.cantidadTexto)
        assertEquals("Verduras y frutas", tomate.categoria)
        val huevo = items.first { it.nombre == "Huevo" }
        assertEquals("5 uds", huevo.cantidadTexto)
        assertEquals("Lácteos y huevos", huevo.categoria)
        val sal = items.first { it.nombre == "Sal" }
        assertEquals("al gusto", sal.cantidadTexto)
        val pimienta = items.first { it.nombre == "Pimienta" }
        assertEquals("al gusto", pimienta.cantidadTexto)
        val arroz = items.first { it.nombre == "Arroz" }
        assertEquals("150 g", arroz.cantidadTexto)
        assertEquals("Cereales y pan", arroz.categoria)
        assertTrue(items.none { it.nombre == "Algo" })
        // Ordenadas por categoría
        val orden = items.map { com.treno.app.data.nutrition.CATEGORIAS_COMPRA.indexOf(it.categoria) }
        assertEquals(orden.sorted(), orden)
        // También acepta líneas de recetas reales
        val recetaItems = agregarIngredientes(RecipeBook.porId(30)!!.ingredientes.map { it to 1.0 })
        assertTrue(recetaItems.any { it.nombre == "Tomate" })
        assertTrue(recetaItems.any { it.nombre == "Queso" })
        assertTrue(agregarIngredientes(emptyList()).isEmpty())
    }

    @Test
    fun unificaPresentacionesDelMismoIngredienteYSazonadores() {
        val items = agregarIngredientes(
            listOf(
                "200 g de pechuga de pollo en cubos" to 1.0,
                "300 g de pollo desmenuzado" to 1.0,
                "1 cucharadita de sal" to 1.0,
                "Sal y pimienta al gusto" to 1.0,
                "1/2 cucharadita de pimienta" to 1.0,
                "Ajo, pimentón y sal" to 1.0,
                "2 dientes de ajo" to 1.0,
                "100 g de queso fresco" to 1.0,
                "80 g de queso parmesano" to 1.0,
                "100 g de tomate triturado" to 1.0,
                "2 tomates triturados" to 1.0,
                "200 g de tomate" to 1.0,
                "150 g de pechuga de pollo" to 1.0,
                "1 kg de papa" to 1.0,
                "2 papas medianas" to 1.0,
                "Aceite de oliva y sal" to 1.0,
                "2 cucharadas de aceite" to 1.0,
                "Zumo de 4 limones" to 1.0,
                "Zumo de 1 limón" to 1.0,
            )
        )
        // Pollo de distintas presentaciones en una sola línea con el peso total.
        assertEquals("650 g", items.first { it.nombre == "Pollo" }.cantidadTexto)
        // Quesos distintos se unifican por peso.
        assertEquals("180 g", items.first { it.nombre == "Queso" }.cantidadTexto)
        // Tomate fresco aparte del tomate triturado/salsa de tomate.
        assertEquals("200 g", items.first { it.nombre == "Tomate" }.cantidadTexto)
        assertEquals("340 g", items.first { it.nombre == "Tomate triturado" }.cantidadTexto)
        // Papas en una sola línea.
        assertTrue(items.first { it.nombre == "Patata" }.cantidadTexto.contains("kg") || items.first { it.nombre == "Patata" }.cantidadTexto.contains("g"))
        // Limones de varios zumos y no líneas separadas.
        assertTrue(items.none { it.nombre.startsWith("Zumo") })
        assertEquals("500 g", items.first { it.nombre == "Limón" }.cantidadTexto)
        // Sazonadores agrupados (sin entradas duplicadas tipo «Sal y pimienta» o «Sal y pimienta al gusto»).
        assertEquals(1, items.count { it.nombre == "Sal" })
        assertEquals(1, items.count { it.nombre == "Pimienta" })
        assertEquals(1, items.count { it.nombre == "Ajo" })
        assertEquals(1, items.count { it.nombre == "Pimentón" })
        assertEquals(1, items.count { it.nombre == "Aceite de oliva" })
        assertTrue(items.none { it.nombre.contains(" y ") && !it.nombre.startsWith("Hojas") })
    }

    // ------------------------------------------------------------ recetas propias

    @Test
    fun recetaPropiaValidacionYConversion() {
        fun input(
            nombre: String = "Sopa de la abuela",
            raciones: Int = 2,
            minutos: Int = 20,
            ingredientes: String = "2 huevos\n1 cucharada de aceite",
            pasos: String = "Paso 1\nPaso 2",
            kcal: Int = 320,
            prote: Int = 15,
        ) = UserRecipeInput(nombre, "Casera", raciones, minutos, ingredientes, pasos, kcal, prote, 30, 12, 3)

        assertNull(validarRecetaPropia(input()))
        assertNotNull(validarRecetaPropia(input(nombre = "ab")))
        assertNotNull(validarRecetaPropia(input(raciones = 0)))
        assertNotNull(validarRecetaPropia(input(minutos = 0)))
        assertNotNull(validarRecetaPropia(input(ingredientes = "  \n ")))
        assertNotNull(validarRecetaPropia(input(pasos = "\n")))
        assertNotNull(validarRecetaPropia(input(kcal = 0)))
        assertNotNull(validarRecetaPropia(input(prote = -1)))

        val entidad = UserRecipeEntity(
            id = 5, nombre = "Sopa de la abuela", descripcion = "", raciones = 2, minutos = 20,
            ingredientesTexto = "2 huevos\n\n1 cucharada de aceite",
            pasosTexto = "Paso 1\n Paso 2 ",
            kcal = 320, proteG = 15, carbG = 30, grasG = 12, fibraG = 3,
        )
        val receta = entidad.aReceta()
        assertEquals(-5L, receta.id)
        assertTrue(receta.esPropia)
        assertEquals("Propia", etiquetaOrigenReceta(receta))
        assertEquals(listOf("2 huevos", "1 cucharada de aceite"), receta.ingredientes)
        assertEquals(listOf("Paso 1", "Paso 2"), receta.pasos)
        assertEquals(320, receta.kcal)
        assertEquals("Receta propia", receta.descripcion)
        assertTrue(receta.videoBusqueda.contains("casera"))
        assertFalse(recetaPermitida(receta, emptyList(), listOf("huevo")))
        assertTrue(recetaPermitida(receta, emptyList(), emptyList()))
    }

    // ------------------------------------------------------------ backup

    @Test
    fun backupConservaComidasGuardadasPlanCompraYRecetasPropias() {
        val savedMeal = SavedMealEntity(id = 3, nombre = "Mi desayuno", tipoComida = TipoComida.DESAYUNO, descripcion = "d", createdAt = 5L)
        val savedItem = SavedMealItemEntity(
            id = 4, savedMealId = 3, foodId = 22, nombre = "Arepa con queso", cantidad = 2.0, unidad = "unidad",
            gramos = 200.0, kcal = 520.0, proteG = 19.0, carbG = 84.0, grasG = 14.0, fibraG = 3.0, createdAt = 6L,
        )
        val plan = MealPlanEntity(id = 2, nombre = "Plan de 7 días", creadoMillis = 9L, dias = 7, objetivoKcal = 2200, objetivoProteG = 150, objetivoCarbG = 240, objetivoGrasG = 70, objetivoFibraG = 30, cocina = "Mexicana", antojosPorDia = "0=Mexicana;3=Venezolana")
        val planMeal = MealPlanMealEntity(
            id = 8, planId = 2, dia = 0, orden = 0, tipoComida = TipoComida.DESAYUNO, etiqueta = "Desayuno",
            recetaId = 23, savedMealId = null, nombre = "Avena con fruta", raciones = 1.5, kcal = 540.0,
            proteG = 19.5, carbG = 90.0, grasG = 13.5, fibraG = 12.0, imagen = "food_avena",
            cocina = "Mexicana",
        )
        val shop = ShoppingItemEntity(id = 5, nombre = "Tomate", categoria = "Verduras y frutas", cantidadTexto = "3 uds", marcado = true, createdAt = 10L)
        val userRecipe = UserRecipeEntity(
            id = 4, nombre = "Sopa de la abuela", descripcion = "Casera", raciones = 2, minutos = 20,
            ingredientesTexto = "2 huevos", pasosTexto = "Cocer", kcal = 320, proteG = 15, carbG = 30, grasG = 12, fibraG = 3, createdAt = 11L,
        )
        val data = BackupData(
            savedMeals = listOf(savedMeal), savedMealItems = listOf(savedItem), mealPlans = listOf(plan),
            mealPlanMeals = listOf(planMeal), shoppingItems = listOf(shop), userRecipes = listOf(userRecipe),
        )
        assertFalse(data.isEmpty)
        val decodificado = BackupCodec.decode(BackupCodec.encode(data))!!
        assertEquals(listOf(savedMeal), decodificado.savedMeals)
        assertEquals(listOf(savedItem), decodificado.savedMealItems)
        assertEquals(listOf(plan), decodificado.mealPlans)
        assertEquals(listOf(planMeal), decodificado.mealPlanMeals)
        assertEquals(listOf(shop), decodificado.shoppingItems)
        assertEquals(listOf(userRecipe), decodificado.userRecipes)
        // Backup antiguo sin estas secciones
        val viejo = BackupCodec.decode("""{"app":"treno","schema":1,"exercises":[]}""")!!
        assertTrue(viejo.savedMeals.isEmpty() && viejo.mealPlans.isEmpty() && viejo.shoppingItems.isEmpty() && viejo.userRecipes.isEmpty())
    }
}
