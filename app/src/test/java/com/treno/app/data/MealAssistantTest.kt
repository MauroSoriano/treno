package com.treno.app.data

import com.treno.app.data.backup.BackupCodec
import com.treno.app.data.backup.BackupData
import com.treno.app.data.entity.FoodAliasEntity
import com.treno.app.data.model.FuenteAlimento
import com.treno.app.data.model.OrigenComida
import com.treno.app.data.model.TipoComida
import com.treno.app.data.nutrition.AssistantFoodItem
import com.treno.app.data.nutrition.EstadoAsistente
import com.treno.app.data.nutrition.MealInterpretation
import com.treno.app.data.nutrition.TamanoPorcion
import com.treno.app.data.nutrition.aConfirmar
import com.treno.app.data.nutrition.aplicarRespuestaAsistente
import com.treno.app.data.nutrition.elegirAlimento
import com.treno.app.data.nutrition.gramosPara
import com.treno.app.data.nutrition.parseMealPhrase
import com.treno.app.data.nutrition.parsearFragmento
import com.treno.app.data.nutrition.porcionesRapidas
import com.treno.app.data.nutrition.resolverAlimento
import com.treno.app.data.nutrition.variantesBusqueda
import com.treno.app.data.seed.FoodSeed
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class MealAssistantTest {

    private fun seedConIds() = FoodSeed.seedList().mapIndexed { i, f -> f.copy(id = (i + 1).toLong()) }

    private fun seedFood(nombre: String, id: Long = 1L) =
        FoodSeed.seedList().first { it.nombre == nombre }.copy(id = id)

    // ---------------------------------------------------------------- parser

    @Test
    fun parseaCantidadesUnidadesYComidas() {
        val dosArepas = parseMealPhrase("dos arepas con queso")!!
        assertNull(dosArepas.tipoComida)
        assertEquals(1, dosArepas.alimentos.size)
        val arepas = dosArepas.alimentos[0]
        assertEquals("arepas con queso", arepas.nombre)
        assertEquals(2.0, arepas.cantidad!!, 0.0001)
        assertNull(arepas.unidad)
        assertNull(arepas.tamano)

        val arroz = parseMealPhrase("200 g de arroz con pollo")!!
        assertEquals(1, arroz.alimentos.size)
        assertEquals("arroz con pollo", arroz.alimentos[0].nombre)
        assertEquals(200.0, arroz.alimentos[0].cantidad!!, 0.0001)
        assertEquals("g", arroz.alimentos[0].unidad)

        val almuerzo = parseMealPhrase("Almuerzo: dos empanadas de carne y una limonada")!!
        assertEquals(TipoComida.ALMUERZO, almuerzo.tipoComida)
        assertEquals(listOf("empanadas de carne", "limonada"), almuerzo.alimentos.map { it.nombre })
        assertEquals(listOf(2.0, 1.0), almuerzo.alimentos.map { it.cantidad })

        val desayuno = parseMealPhrase("desayuné dos huevos revueltos con una arepa y café")!!
        assertEquals(TipoComida.DESAYUNO, desayuno.tipoComida)
        assertEquals(listOf("huevos revueltos con una arepa", "cafe"), desayuno.alimentos.map { it.nombre })
        assertEquals(2.0, desayuno.alimentos[0].cantidad!!, 0.0001)
        // «café» sin cantidad queda pendiente de porción (el asistente la preguntará)
        assertNull(desayuno.alimentos[1].cantidad)

        val cafe = parsearFragmento("un café con leche")!!
        assertEquals("cafe con leche", cafe.nombre)
        assertEquals(1.0, cafe.cantidad!!, 0.0001)
        assertNull(cafe.unidad)

        val avena = parsearFragmento("media taza de avena")!!
        assertEquals("avena", avena.nombre)
        assertEquals(0.5, avena.cantidad!!, 0.0001)
        assertEquals("taza", avena.unidad)

        val litros = parsearFragmento("1,5 kg de pollo")!!
        assertEquals("pollo", litros.nombre)
        assertEquals(1500.0, litros.cantidad!!, 0.0001)
        assertEquals("g", litros.unidad)

        val grandes = parsearFragmento("tres arepas grandes")!!
        assertEquals("arepas", grandes.nombre)
        assertEquals(3.0, grandes.cantidad!!, 0.0001)
        assertEquals(TamanoPorcion.GRANDE, grandes.tamano)
        assertNull(grandes.unidad)

        val mitad = parsearFragmento("1/2 taza de arroz")!!
        assertEquals("arroz", mitad.nombre)
        assertEquals(0.5, mitad.cantidad!!, 0.0001)
        assertEquals("taza", mitad.unidad)

        val par = parsearFragmento("un par de arepas")!!
        assertEquals("arepas", par.nombre)
        assertEquals(2.0, par.cantidad!!, 0.0001)

        val ml = parsearFragmento("200 ml de leche")!!
        assertEquals(200.0, ml.cantidad!!, 0.0001)
        assertEquals("ml", ml.unidad)
        assertEquals("leche", ml.nombre)

        val pechuga = parsearFragmento("una pechuga de pollo")!!
        assertEquals("pechuga de pollo", pechuga.nombre)
        assertEquals(1.0, pechuga.cantidad!!, 0.0001)
        assertNull(pechuga.unidad)
    }

    @Test
    fun frasesSinPorcionQuedanPendientesYLasRarasNoSonComida() {
        val sinPorcion = parseMealPhrase("arroz con pollo")!!
        assertEquals(1, sinPorcion.alimentos.size)
        assertNull(sinPorcion.alimentos[0].cantidad)
        assertEquals("arroz con pollo", sinPorcion.alimentos[0].nombre)

        val poco = parseMealPhrase("un poco de arroz")!!
        assertNull(poco.alimentos[0].cantidad)
        assertEquals("arroz", poco.alimentos[0].nombre)

        val soloComida = parseMealPhrase("para el desayuno")!!
        assertEquals(TipoComida.DESAYUNO, soloComida.tipoComida)
        assertTrue(soloComida.alimentos.isEmpty())

        // Respuestas sueltas del asistente (solo porción / tamaño)
        val gramos = parsearFragmento("200 g")!!
        assertEquals("", gramos.nombre)
        assertEquals(200.0, gramos.cantidad!!, 0.0001)
        assertEquals("g", gramos.unidad)
        val mediana = parsearFragmento("mediana")!!
        assertEquals("", mediana.nombre)
        assertEquals(TamanoPorcion.MEDIANO, mediana.tamano)
        assertEquals(1.0, mediana.cantidad!!, 0.0001)
        assertNull(parseMealPhrase("   "))
        assertTrue(parseMealPhrase("y , ,")!!.alimentos.isEmpty())
    }

    // ---------------------------------------------------------------- porciones

    @Test
    fun gramosParaConvierteUnidadesTamanosYUsaUnidadHabitual() {
        val arepa = seedFood("Arepa con queso", 1)
        assertEquals(200.0, gramosPara(arepa, 2.0, null, null)!!, 0.0001)
        assertEquals(280.0, gramosPara(arepa, 2.0, null, TamanoPorcion.GRANDE)!!, 0.0001)
        assertEquals(140.0, gramosPara(arepa, 2.0, null, TamanoPorcion.PEQUENO)!!, 0.0001)
        // En gramos exactos el tamaño no altera la cantidad
        assertEquals(200.0, gramosPara(arepa, 200.0, "g", TamanoPorcion.GRANDE)!!, 0.0001)
        // «una arepa grande» sin número → 1 unidad × 1,4
        assertEquals(140.0, gramosPara(arepa, 1.0, null, TamanoPorcion.GRANDE)!!, 0.0001)
        assertNull(gramosPara(arepa, null, null, null))

        val arroz = seedFood("Arroz blanco cocido", 2) // taza = 200 g
        assertEquals(200.0, gramosPara(arroz, 1.0, "taza", null)!!, 0.0001)
        assertEquals(400.0, gramosPara(arroz, 2.0, "taza", null)!!, 0.0001)
        assertEquals(250.0, gramosPara(arroz, 1.0, "vaso", null)!!, 0.0001) // tabla general
        assertEquals(14.0, gramosPara(arroz, 1.0, "cucharada", null)!!, 0.0001)

        val cafeLeche = seedFood("Café con leche", 3) // taza = 240 g
        assertEquals(240.0, gramosPara(cafeLeche, 1.0, "taza", null)!!, 0.0001)
        val leche = seedFood("Leche entera", 4) // vaso = 240 g
        assertEquals(240.0, gramosPara(leche, 1.0, "vaso", null)!!, 0.0001)
        assertEquals(200.0, gramosPara(leche, 1.0, "taza", null)!!, 0.0001)

        val rapidas = porcionesRapidas(arepa)
        assertEquals(listOf(TamanoPorcion.PEQUENO, TamanoPorcion.MEDIANO, TamanoPorcion.GRANDE), rapidas.map { it.tamano })
        assertEquals(listOf(70.0, 100.0, 140.0), rapidas.map { it.gramos })
    }

    // ---------------------------------------------------------------- resolución

    @Test
    fun resuelveFrasesTipicasContraLaBibliotecaLocal() {
        val seed = seedConIds()
        val arepaQueso = resolverAlimento(seed, "arepas con queso", "CO")
        assertFalse(arepaQueso.ambiguo)
        assertEquals("Arepa con queso", arepaQueso.food?.nombre)

        val arrozPollo = resolverAlimento(seed, "arroz con pollo", "CO")
        assertFalse(arrozPollo.ambiguo)
        assertEquals("Arroz con pollo", arrozPollo.food?.nombre)
        assertEquals("CO", arrozPollo.food?.pais)

        val empanada = resolverAlimento(seed, "empanada", "CO")
        assertEquals("Empanada colombiana de carne", empanada.food?.nombre)

        val huevos = resolverAlimento(seed, "huevos revueltos", "CO")
        assertEquals("Huevos revueltos", huevos.food?.nombre)

        val cafeLeche = resolverAlimento(seed, "cafe con leche", "CO")
        assertEquals("Café con leche", cafeLeche.food?.nombre)

        val inexistente = resolverAlimento(seed, "sushi de dragon", "CO")
        assertNull(inexistente.food)
        assertTrue(inexistente.candidatos.isEmpty())
        assertFalse(inexistente.ambiguo)
    }

    @Test
    fun detectaAmbiguedadPorPaisYRespetaAlias() {
        val seed = seedConIds()
        // «arepa» en Colombia: arepa de maíz o arepa con queso → preguntar
        val arepa = resolverAlimento(seed, "arepa", "CO")
        assertTrue(arepa.ambiguo)
        assertNull(arepa.food)
        assertEquals(setOf("Arepa de maíz", "Arepa con queso"), arepa.candidatos.map { it.nombre }.toSet())

        // «arroz» en Colombia: arroz blanco o arroz con pollo → preguntar
        val arroz = resolverAlimento(seed, "arroz", "CO")
        assertTrue(arroz.ambiguo)
        assertTrue(arroz.candidatos.map { it.nombre }.containsAll(listOf("Arroz blanco cocido", "Arroz con pollo")))

        // «buñuelo» fuera de CO/MX → dos opciones etiquetadas por país
        val bunueloEs = resolverAlimento(seed, "bunuelo", "ES")
        assertTrue(bunueloEs.ambiguo)
        assertEquals(setOf("Buñuelo colombiano", "Buñuelo mexicano"), bunueloEs.candidatos.map { it.nombre }.toSet())
        // En Colombia se elige el colombiano; en México, el mexicano
        assertEquals("Buñuelo colombiano", resolverAlimento(seed, "bunuelo", "CO").food?.nombre)
        assertEquals("Buñuelo mexicano", resolverAlimento(seed, "bunuelo", "MX").food?.nombre)

        // El alias recordado manda aunque el país no coincida
        val mexicano = seed.first { it.nombre == "Buñuelo mexicano" }
        val conAlias = resolverAlimento(seed, "bunuelo", "ES", aliasId = mexicano.id)
        assertFalse(conAlias.ambiguo)
        assertEquals("Buñuelo mexicano", conAlias.food?.nombre)
    }

    @Test
    fun variantesDePluralAyudaAEncontrarAlimentos() {
        assertTrue(variantesBusqueda("arepas con queso").contains("arepa con queso"))
        assertTrue(variantesBusqueda("bunuelos").contains("bunuelo"))
        assertTrue(variantesBusqueda("flanes").contains("flan"))
        assertTrue(variantesBusqueda("cafes").contains("cafe"))
        assertEquals(listOf("arroz"), variantesBusqueda("arroz"))
        // «empanadas» resuelve «Empanada colombiana de carne» mediante variantes
        val empanadas = resolverAlimento(seedConIds(), "empanadas", "CO")
        assertEquals("Empanada colombiana de carne", empanadas.food?.nombre)
    }

    // ---------------------------------------------------------------- respuestas del asistente

    private fun itemPendiente(foodNombre: String, cantidad: Double? = null, candidatos: List<String> = emptyList(), eligiendo: Boolean = false): AssistantFoodItem {
        val food = if (eligiendo) null else seedFood(foodNombre, 7)
        val cands = candidatos.mapIndexed { i, n -> seedFood(n, 20L + i) }
        return AssistantFoodItem(
            clave = 0,
            textoOriginal = "arepa",
            nombreBuscado = "arepa",
            cantidad = cantidad,
            unidad = null,
            tamano = null,
            food = food,
            gramos = null,
            candidatos = cands,
            eligiendo = eligiendo,
        )
    }

    @Test
    fun respuestasEligenyAplicanPorciones() {
        // Pendiente de porción: «mediana», «dos», «200 g»
        val pendiente = MealInterpretation(
            original = "arepa",
            tipoComida = TipoComida.ALMUERZO,
            origen = OrigenComida.VOZ,
            items = listOf(itemPendiente("Arepa de maíz")),
        )
        assertEquals(EstadoAsistente.PORCION, pendiente.items[0].estado)
        assertEquals(1, pendiente.pendientes)

        val mediana = aplicarRespuestaAsistente(pendiente, "mediana", "CO")
        assertTrue(mediana.aplicada)
        assertEquals(80.0, mediana.interpretacion.items[0].gramos!!, 0.0001)
        assertEquals(EstadoAsistente.LISTO, mediana.interpretacion.items[0].estado)
        assertEquals(0, mediana.interpretacion.pendientes)
        assertEquals(174.4, mediana.interpretacion.totales.kcal, 0.05)

        val dos = aplicarRespuestaAsistente(pendiente, "dos", "CO")
        assertTrue(dos.aplicada)
        assertEquals(160.0, dos.interpretacion.items[0].gramos!!, 0.0001)

        val gramos = aplicarRespuestaAsistente(pendiente, "200 g", "CO")
        assertTrue(gramos.aplicada)
        assertEquals(200.0, gramos.interpretacion.items[0].gramos!!, 0.0001)

        val grande = aplicarRespuestaAsistente(pendiente, "grande", "CO")
        assertEquals(112.0, grande.interpretacion.items[0].gramos!!, 0.0001)

        val noEntendida = aplicarRespuestaAsistente(pendiente, "xyz", "CO")
        assertFalse(noEntendida.aplicada)
        assertEquals(EstadoAsistente.PORCION, noEntendida.interpretacion.items[0].estado)

        // Ambigüedad: «buñuelo» con dos candidatos
        val ambiguo = MealInterpretation(
            original = "dos buñuelos",
            tipoComida = TipoComida.SNACK,
            origen = OrigenComida.TEXTO,
            items = listOf(itemPendiente("", cantidad = 2.0, candidatos = listOf("Buñuelo colombiano", "Buñuelo mexicano"), eligiendo = true)),
        )
        assertEquals(EstadoAsistente.ELEGIR, ambiguo.items[0].estado)
        val rara = aplicarRespuestaAsistente(ambiguo, "arepa", "CO")
        assertFalse(rara.aplicada)
        assertTrue(rara.feedback.contains("Buñuelo colombiano"))
        val mexicano = aplicarRespuestaAsistente(ambiguo, "mexicano", "CO")
        assertTrue(mexicano.aplicada)
        val itemMex = mexicano.interpretacion.items[0]
        assertEquals("Buñuelo mexicano", itemMex.food?.nombre)
        assertEquals(120.0, itemMex.gramos!!, 0.0001) // 2 × 60 g
        assertEquals(EstadoAsistente.LISTO, itemMex.estado)
        val confirmable = itemMex.aConfirmar()!!
        assertEquals(2.0, confirmable.cantidad, 0.0001)
        assertEquals("unidad", confirmable.unidad)
        assertEquals(120.0, confirmable.gramos, 0.0001)

        // Ambigüedad sin cantidad: al elegir queda pendiente la porción
        val ambiguoSin = MealInterpretation(
            original = "arepa",
            tipoComida = TipoComida.DESAYUNO,
            origen = OrigenComida.TEXTO,
            items = listOf(itemPendiente("", candidatos = listOf("Arepa de maíz", "Arepa con queso"), eligiendo = true)),
        )
        val elegida = aplicarRespuestaAsistente(ambiguoSin, "arepa con queso", "CO")
        assertTrue(elegida.aplicada)
        assertEquals("Arepa con queso", elegida.interpretacion.items[0].food?.nombre)
        assertEquals(EstadoAsistente.PORCION, elegida.interpretacion.items[0].estado)
        val porcion = aplicarRespuestaAsistente(elegida.interpretacion, "grande", "CO")
        assertTrue(porcion.aplicada)
        assertEquals(140.0, porcion.interpretacion.items[0].gramos!!, 0.0001) // 1 × 100 g × 1,4
    }

    @Test
    fun noEncontradoNoSePuedeConfirmarHastaResolverlo() {
        val sinEncontrar = AssistantFoodItem(
            clave = 0,
            textoOriginal = "sushi de dragon",
            nombreBuscado = "sushi de dragon",
            cantidad = 1.0,
            unidad = null,
            tamano = null,
        )
        assertEquals(EstadoAsistente.NO_ENCONTRADO, sinEncontrar.estado)
        assertNull(sinEncontrar.aConfirmar())
        val nueva = seedFood("Empanada colombiana de carne", 33).copy(
            nombre = "Sushi de dragón",
            nombreNormalizado = "sushi de dragon",
            fuente = FuenteAlimento.USUARIO,
        )
        val elegido = sinEncontrar.elegirAlimento(nueva)
        assertEquals(EstadoAsistente.LISTO, elegido.estado)
        assertEquals(100.0, elegido.gramos!!, 0.0001)

        val interpretacion = MealInterpretation(
            original = "sushi de dragon",
            tipoComida = TipoComida.CENA,
            origen = OrigenComida.TEXTO,
            items = listOf(sinEncontrar),
        )
        val respuesta = aplicarRespuestaAsistente(interpretacion, "200 g", "CO")
        assertFalse(respuesta.aplicada)
        assertTrue(respuesta.feedback.contains("alimento propio"))
    }

    @Test
    fun backupConservaAliasDeAlimentos() {
        val alias = FoodAliasEntity(alias = "bunuelo", foodId = 42, createdAt = 99L)
        val json = BackupCodec.encode(BackupData(foodAliases = listOf(alias)))
        val data = BackupCodec.decode(json)!!
        assertEquals(listOf(alias), data.foodAliases)
        assertFalse(data.isEmpty)
        val viejo = BackupCodec.decode("""{"app":"treno","schema":1,"exercises":[]}""")!!
        assertTrue(viejo.foodAliases.isEmpty())
        assertNotNull(json)
    }
}
