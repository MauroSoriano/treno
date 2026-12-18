package com.treno.app.data

import com.treno.app.data.backup.BackupCodec
import com.treno.app.data.backup.BackupData
import com.treno.app.data.entity.FoodItemEntity
import com.treno.app.data.model.FuenteAlimento
import com.treno.app.data.nutrition.OpenFoodFactsSource
import com.treno.app.data.nutrition.foodItemPaisLabel
import com.treno.app.data.nutrition.kcalForGrams
import com.treno.app.data.nutrition.normalizarAlimento
import com.treno.app.data.nutrition.legacySearchUrl
import com.treno.app.data.nutrition.parseOpenFoodFactsProducts
import com.treno.app.data.nutrition.rankFoods
import com.treno.app.data.nutrition.searchUrl
import com.treno.app.data.seed.FoodSeed
import java.io.IOException
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlinx.coroutines.runBlocking

class FoodSearchTest {
    @Test
    fun seedCubreBasicosYPlatosTipicosPorPais() {
        val seed = FoodSeed.seedList()
        val basicos = seed.filter { it.pais == null }
        val co = seed.filter { it.pais == "CO" }
        val mx = seed.filter { it.pais == "MX" }
        val es = seed.filter { it.pais == "ES" }
        assertTrue("Básicos: ${basicos.size}", basicos.size >= 20)
        assertTrue("Colombia: ${co.size}", co.size in 20..40)
        assertTrue("México: ${mx.size}", mx.size in 20..40)
        assertTrue("España: ${es.size}", es.size in 20..40)
        assertTrue(seed.all { it.fuente == FuenteAlimento.LOCAL && it.kcal100 > 0.0 })
        assertTrue(seed.all { it.nombreNormalizado == normalizarAlimento(it.nombre) })
        assertEquals(seed.size, seed.map { it.nombreNormalizado + "|" + it.pais.orEmpty() }.distinct().size)

        val bunueloCo = co.first { it.nombre == "Buñuelo colombiano" }
        val bunueloMx = mx.first { it.nombre == "Buñuelo mexicano" }
        assertEquals("CO", bunueloCo.pais)
        assertEquals("MX", bunueloMx.pais)
        assertTrue(bunueloCo.gramosPorUnidad != null && bunueloCo.gramosPorUnidad!! > 0)
        assertTrue(seed.any { it.nombre == "Arepa de maíz" && it.pais == "CO" && it.gramosPorUnidad == 80.0 })
    }

    @Test
    fun rankingPriorizaPaisYDesambiguaSinTildes() {
        val seed = FoodSeed.seedList()
        // En Colombia, "buñuelo" encuentra el colombiano primero y el mexicano después
        val enCo = rankFoods(seed, "buñuelo", "CO")
        assertEquals("Buñuelo colombiano", enCo.first().nombre)
        assertTrue(enCo.any { it.nombre == "Buñuelo mexicano" })
        // Sin tildes y en México, primero el mexicano
        val enMx = rankFoods(seed, "bunuelo", "MX")
        assertEquals("Buñuelo mexicano", enMx.first().nombre)
        // "arepa queso" exige ambos términos y prioriza Colombia
        val arepaQueso = rankFoods(seed, "arepa queso", "CO")
        assertEquals("Arepa con queso", arepaQueso.first().nombre)
        assertEquals("CO", arepaQueso.first().pais)
        // "arroz" trae básicos y platos de varios países
        val arroz = rankFoods(seed, "arroz", "CO")
        assertTrue(arroz.any { it.nombre == "Arroz blanco cocido" && it.pais == null })
        assertTrue(arroz.any { it.nombre == "Arroz con pollo" && it.pais == "CO" })
        // Consulta vacía → vacío; límite respetado
        assertTrue(rankFoods(seed, "  ", "CO").isEmpty())
        assertEquals(3, rankFoods(seed, "a", "CO", limit = 3).size)
    }

    @Test
    fun rankingPrefiereLocalSobreOpenFoodFactsYFavoritos() {
        val base = normalizarAlimento("Arepa")
        val local = FoodItemEntity(
            id = 1, nombre = "Arepa local", nombreNormalizado = normalizarAlimento("Arepa local"),
            pais = "CO", fuente = FuenteAlimento.LOCAL, kcal100 = 218.0,
        )
        val remoto = FoodItemEntity(
            id = 2, nombre = "Arepa industrial", nombreNormalizado = normalizarAlimento("Arepa industrial"),
            pais = "CO", fuente = FuenteAlimento.OPEN_FOOD_FACTS, kcal100 = 300.0,
        )
        val favoritoRemoto = remoto.copy(id = 3, nombre = "Arepa favorita", nombreNormalizado = normalizarAlimento("Arepa favorita"), esFavorito = true, vecesUsado = 5)
        assertTrue(base.isNotBlank())
        // Sin favoritismo, la local gana a la remota
        val ranking1 = rankFoods(listOf(remoto, local), "arepa", "CO")
        assertEquals("Arepa local", ranking1.first().nombre)
        // Un producto remoto muy usado/favorito puede adelantar
        val ranking2 = rankFoods(listOf(remoto, local, favoritoRemoto), "arepa", "CO")
        assertEquals("Arepa favorita", ranking2.first().nombre)
    }

    @Test
    fun porcionesYKcalPorGramos() {
        val arepa = FoodSeed.seedList().first { it.nombre == "Arepa de maíz" }
        assertEquals(174.4, kcalForGrams(arepa, 80.0), 0.0001)
        assertEquals(0.0, kcalForGrams(arepa, 0.0), 0.0)
        assertEquals("Colombia", foodItemPaisLabel(arepa))
        val basico = FoodSeed.seedList().first { it.pais == null }
        assertEquals("Básico", foodItemPaisLabel(basico))
        val remoto = FoodItemEntity(nombre = "X", nombreNormalizado = "x", pais = "MX", fuente = FuenteAlimento.OPEN_FOOD_FACTS)
        assertEquals("México", foodItemPaisLabel(remoto))
    }

    @Test
    fun urlDeBusquedaUsaSearchApiYRespaldoClasico() {
        val nueva = searchUrl("arepa de queso", 20)
        assertTrue(nueva.startsWith("https://search.openfoodfacts.org/search?"))
        assertTrue(nueva.contains("q=arepa+de+queso"))
        assertTrue(nueva.contains("page_size=20"))
        assertTrue(nueva.contains("fields="))
        assertFalse(nueva.contains("tag_0="))
        val clasica = legacySearchUrl("arroz", 5)
        assertTrue(clasica.contains("search_terms=arroz"))
        assertTrue(clasica.contains("page_size=5"))
    }

    @Test
    fun parseaProductosDeOpenFoodFactsYDescartaInvalidos() {
        val json = """
        {
          "products": [
            {
              "code": "7701234567890",
              "product_name_es": "Arepa de maíz",
              "brands": "Marca Uno, Otra",
              "serving_quantity": "80",
              "image_front_small_url": "https://images.openfoodfacts.org/front.jpg",
              "nutriments": {
                "energy-kcal_100g": 218.4,
                "proteins_100g": 5.7,
                "carbohydrates_100g": 45.0,
                "fat_100g": 1.8,
                "fiber_100g": 2.0,
                "sugars_100g": 1.5,
                "sodium_100g": 0.35
              }
            },
            {
              "code": "123",
              "product_name": "Galleta en kJ",
              "brands": "",
              "nutriments": {
                "energy-kj_100g": 2000,
                "proteins_100g": 6,
                "carbohydrates_100g": 60,
                "fat_100g": 20
              }
            },
            {
              "code": "999",
              "product_name": "",
              "nutriments": { "energy-kcal_100g": 100 }
            },
            {
              "code": "000",
              "product_name": "Sin energía",
              "nutriments": { "energy-kcal_100g": 0 }
            }
          ]
        }
        """.trimIndent()
        val items = parseOpenFoodFactsProducts(json, "CO", nowMillis = 1234L, limit = 10)
        assertEquals(2, items.size)
        val arepa = items[0]
        assertEquals("Arepa de maíz (Marca Uno)", arepa.nombre)
        assertEquals(FuenteAlimento.OPEN_FOOD_FACTS, arepa.fuente)
        assertEquals("CO", arepa.pais)
        assertEquals("7701234567890", arepa.codigoBarras)
        assertEquals(218.4, arepa.kcal100, 0.0001)
        assertEquals(5.7, arepa.prote100, 0.0001)
        assertEquals(45.0, arepa.carb100, 0.0001)
        assertEquals(1.8, arepa.grasa100, 0.0001)
        assertEquals(2.0, arepa.fibra100, 0.0001)
        assertEquals(1.5, arepa.azucares100!!, 0.0001)
        assertEquals(350.0, arepa.sodio100Mg!!, 0.0001)
        assertEquals("porción", arepa.unidadHabitual)
        assertEquals(80.0, arepa.gramosPorUnidad!!, 0.0001)
        assertEquals(174.72, kcalForGrams(arepa, 80.0), 0.0001)
        assertEquals(1234L, arepa.actualizadoMillis)
        // El de kJ se convierte a kcal (2000 / 4,184 ≈ 478,0)
        val galleta = items[1]
        assertEquals(478.0, galleta.kcal100, 0.05)
        assertEquals("Galleta en kJ", galleta.nombre)
        assertEquals("123", galleta.codigoBarras)
        assertNull(galleta.unidadHabitual)
    }

    @Test
    fun fuenteUsaSearchApiYReintentaConLaClasicaSiFalla() = runBlocking {
        val llamadas = mutableListOf<String>()
        val jsonHits = """{"hits":[{"code":"1","product_name_es":"Arroz","nutriments":{"energy-kcal_100g":130}}]}"""
        val conFallo = OpenFoodFactsSource(
            httpGet = { url ->
                llamadas += url
                if (url.contains("search.openfoodfacts.org")) throw IOException("503")
                jsonHits
            },
            nowMillis = { 10L },
        )
        val fallback = conFallo.search("arroz", "CO", limit = 5)
        assertEquals(2, llamadas.size)
        assertTrue(llamadas[0].startsWith("https://search.openfoodfacts.org/search?"))
        assertTrue(llamadas[1].contains("search.pl?search_terms=arroz"))
        assertEquals(1, fallback.size)
        assertEquals("Arroz", fallback[0].nombre)
        assertEquals(130.0, fallback[0].kcal100, 0.0001)
        // Los resultados remotos no se etiquetan con país inventado: el país se usa al ordenar en el teléfono
        assertNull(fallback[0].pais)

        llamadas.clear()
        val ok = OpenFoodFactsSource(
            httpGet = { url -> llamadas += url; jsonHits },
            nowMillis = { 10L },
        ).search("arroz", "CO", limit = 5)
        assertEquals(1, llamadas.size)
        assertTrue(llamadas[0].contains("search.openfoodfacts.org"))
        assertEquals(1, ok.size)
        // Consultas demasiado cortas no llaman a la red
        llamadas.clear()
        assertTrue(OpenFoodFactsSource(httpGet = { llamadas += it; jsonHits }).search("a", "CO").isEmpty())
        assertTrue(llamadas.isEmpty())
    }

    @Test
    fun backupIncluyeAlimentosYBackupsAntiguosDecodificanSinEllos() {
        val item = FoodItemEntity(
            id = 7,
            nombre = "Buñuelo colombiano",
            nombreNormalizado = "bunuelo colombiano",
            pais = "CO",
            fuente = FuenteAlimento.LOCAL,
            codigoBarras = null,
            kcal100 = 310.0,
            prote100 = 8.0,
            carb100 = 36.0,
            grasa100 = 15.0,
            fibra100 = 0.8,
            azucares100 = 4.0,
            sodio100Mg = 210.0,
            unidadHabitual = "unidad",
            gramosPorUnidad = 90.0,
            imagenUrl = null,
            esFavorito = true,
            vecesUsado = 3,
            ultimoUsoMillis = 999L,
            actualizadoMillis = 5L,
        )
        val data = BackupData(foodItems = listOf(item))
        val roundtrip = BackupCodec.decode(BackupCodec.encode(data))
        assertNotNull(roundtrip)
        assertEquals(listOf(item), roundtrip!!.foodItems)
        assertFalse(roundtrip.isEmpty)
        // Backup antiguo sin sección de alimentos
        val viejo = BackupCodec.decode("""{"app":"treno","schema":1,"exercises":[]}""")
        assertNotNull(viejo)
        assertTrue(viejo!!.foodItems.isEmpty())
    }
}
