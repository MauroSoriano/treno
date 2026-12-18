package com.treno.app.data

import com.treno.app.data.backup.BackupCodec
import com.treno.app.data.backup.BackupData
import com.treno.app.data.entity.FoodItemEntity
import com.treno.app.data.entity.MealEntryEntity
import com.treno.app.data.entity.MealItemEntity
import com.treno.app.data.model.FuenteAlimento
import com.treno.app.data.model.OrigenComida
import com.treno.app.data.model.TipoComida
import com.treno.app.data.nutrition.FiltroMisAlimentos
import com.treno.app.data.nutrition.buildDayDiary
import com.treno.app.data.nutrition.filtrarMisAlimentos
import com.treno.app.data.nutrition.gramosDePorcion
import com.treno.app.data.nutrition.macroPorGramos
import com.treno.app.data.nutrition.porcionPorDefecto
import com.treno.app.data.nutrition.redondear1
import com.treno.app.data.nutrition.tipoComidaPorHora
import com.treno.app.data.nutrition.unidadesPorcion
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

class DiaryTest {

    private fun food(
        id: Long = 1,
        nombre: String,
        pais: String? = null,
        fuente: FuenteAlimento = FuenteAlimento.LOCAL,
        kcal100: Double = 200.0,
        unidad: String? = null,
        gramosUnidad: Double? = null,
        favorito: Boolean = false,
        usos: Int = 0,
        ultimoUso: Long? = null,
    ) = FoodItemEntity(
        id = id,
        nombre = nombre,
        nombreNormalizado = nombre.lowercase(),
        pais = pais,
        fuente = fuente,
        kcal100 = kcal100,
        unidadHabitual = unidad,
        gramosPorUnidad = gramosUnidad,
        esFavorito = favorito,
        vecesUsado = usos,
        ultimoUsoMillis = ultimoUso,
        actualizadoMillis = 1L,
    )

    private fun item(id: Long, mealId: Long, kcal: Double, p: Double = 1.0, c: Double = 2.0, g: Double = 3.0, f: Double = 4.0) =
        MealItemEntity(
            id = id,
            mealId = mealId,
            nombre = "Alimento $id",
            cantidad = 100.0,
            unidad = "g",
            gramos = 100.0,
            kcal = kcal,
            proteG = p,
            carbG = c,
            grasG = g,
            fibraG = f,
        )

    @Test
    fun diarioAgrupaComidasEnOrdenYSumaTotales() {
        val dia = 20_000L
        val meals = listOf(
            MealEntryEntity(id = 5, fecha = dia, tipoComida = TipoComida.SNACK, origen = OrigenComida.MANUAL),
            MealEntryEntity(id = 3, fecha = dia, tipoComida = TipoComida.ALMUERZO, origen = OrigenComida.MANUAL),
            MealEntryEntity(id = 4, fecha = dia, tipoComida = TipoComida.DESAYUNO, origen = OrigenComida.MANUAL),
            // Comida sin alimentos: no debe mostrarse
            MealEntryEntity(id = 6, fecha = dia, tipoComida = TipoComida.CENA, origen = OrigenComida.MANUAL),
        )
        val items = listOf(
            item(10, 3, 500.0, p = 30.0, c = 50.0, g = 20.0, f = 6.0),
            item(11, 3, 150.0, p = 5.0, c = 20.0, g = 5.0, f = 2.0),
            item(12, 4, 300.0, p = 12.0, c = 40.0, g = 8.0, f = 4.0),
            item(13, 5, 120.0, p = 2.0, c = 20.0, g = 3.0, f = 1.0),
        )
        val diario = buildDayDiary(dia, meals, items)
        assertEquals(listOf(TipoComida.DESAYUNO, TipoComida.ALMUERZO, TipoComida.SNACK), diario.comidas.map { it.meal.tipoComida })
        assertEquals(listOf(300.0, 650.0, 120.0), diario.comidas.map { it.totalKcal })
        assertEquals(4, diario.totalItems)
        assertEquals(1070.0, diario.totals.kcal, 0.0001)
        assertEquals(49.0, diario.totals.proteG, 0.0001)
        assertEquals(130.0, diario.totals.carbG, 0.0001)
        assertEquals(36.0, diario.totals.grasG, 0.0001)
        assertEquals(13.0, diario.totals.fibraG, 0.0001)
        // Día vacío
        val vacio = buildDayDiary(dia, emptyList(), emptyList())
        assertTrue(vacio.comidas.isEmpty())
        assertEquals(0.0, vacio.totals.kcal, 0.0001)
    }

    @Test
    fun porcionesUsanUnidadHabitualYConviertenAGramos() {
        val arepa = food(nombre = "Arepa de maíz", unidad = "unidad", gramosUnidad = 80.0)
        val opciones = unidadesPorcion(arepa)
        assertEquals(listOf("g", "unidad"), opciones.map { it.id })
        assertEquals("Gramos (g)", opciones[0].etiqueta)
        assertEquals("unidad (~80 g)", opciones[1].etiqueta)
        assertEquals(80.0, opciones[1].gramosPorUnidad, 0.0001)

        val (unidadDef, cantidadDef) = porcionPorDefecto(arepa)
        assertEquals("unidad", unidadDef.id)
        assertEquals(1.0, cantidadDef, 0.0001)
        assertEquals(160.0, gramosDePorcion(2.0, unidadDef), 0.0001)

        // Alimento sin unidad habitual: 100 g por defecto
        val arroz = food(nombre = "Arroz", unidad = null, gramosUnidad = null)
        val (unidadArroz, cantidadArroz) = porcionPorDefecto(arroz)
        assertEquals("g", unidadArroz.id)
        assertEquals(100.0, cantidadArroz, 0.0001)
        assertEquals(250.0, gramosDePorcion(250.0, unidadArroz), 0.0001)
        assertEquals(400.0, macroPorGramos(200.0, 200.0), 0.0001)
        assertEquals(0.0, macroPorGramos(200.0, 0.0), 0.0001)
        assertEquals(12.3, redondear1(12.34), 0.0001)
    }

    @Test
    fun comidaSugeridaSegunLaHora() {
        assertEquals(TipoComida.DESAYUNO, tipoComidaPorHora(7))
        assertEquals(TipoComida.ALMUERZO, tipoComidaPorHora(13))
        assertEquals(TipoComida.CENA, tipoComidaPorHora(20))
        assertEquals(TipoComida.SNACK, tipoComidaPorHora(23))
        assertEquals(TipoComida.SNACK, tipoComidaPorHora(2))
    }

    @Test
    fun misAlimentosFiltraFavoritosRecientesPropiosYTodos() {
        val favorito = food(id = 1, nombre = "Avena con fruta", favorito = true)
        val reciente = food(id = 2, nombre = "Arepa de maíz", pais = "CO", usos = 2, ultimoUso = 500L)
        val usadoAntes = food(id = 3, nombre = "Arroz blanco", usos = 1, ultimoUso = 100L)
        val propio = food(id = 4, nombre = "Sopa de la abuela", fuente = FuenteAlimento.USUARIO)
        val mio = food(id = 5, nombre = "Batido casero", fuente = FuenteAlimento.USUARIO, favorito = true, usos = 3, ultimoUso = 900L)
        val todos = listOf(favorito, reciente, usadoAntes, propio, mio)

        assertEquals(
            listOf("Batido casero", "Avena con fruta"),
            filtrarMisAlimentos(todos, FiltroMisAlimentos.FAVORITOS, "").map { it.nombre },
        )
        assertEquals(
            listOf("Batido casero", "Arepa de maíz", "Arroz blanco"),
            filtrarMisAlimentos(todos, FiltroMisAlimentos.RECIENTES, "").map { it.nombre },
        )
        assertEquals(
            listOf("Batido casero", "Sopa de la abuela"),
            filtrarMisAlimentos(todos, FiltroMisAlimentos.PROPIOS, "").map { it.nombre },
        )
        assertEquals(
            listOf("Batido casero", "Avena con fruta", "Arepa de maíz", "Arroz blanco", "Sopa de la abuela"),
            filtrarMisAlimentos(todos, FiltroMisAlimentos.TODOS, "").map { it.nombre },
        )
        // Búsqueda sin tildes dentro del filtro
        assertEquals(
            listOf("Sopa de la abuela"),
            filtrarMisAlimentos(todos, FiltroMisAlimentos.PROPIOS, "ABUELA").map { it.nombre },
        )
        assertTrue(filtrarMisAlimentos(todos, FiltroMisAlimentos.FAVORITOS, "arepa").isEmpty())
    }

    @Test
    fun backupConservaDiarioComidasYAlimentos() {
        val entry = MealEntryEntity(
            id = 9,
            fecha = 20_100L,
            tipoComida = TipoComida.ALMUERZO,
            horaMillis = 123_456L,
            descripcion = "Almuerzo casero",
            origen = OrigenComida.MANUAL,
            createdAt = 111L,
        )
        val item = MealItemEntity(
            id = 4,
            mealId = 9,
            foodId = 7,
            nombre = "Arepa con queso",
            cantidad = 2.0,
            unidad = "unidad",
            gramos = 200.0,
            kcal = 520.0,
            proteG = 19.0,
            carbG = 84.0,
            grasG = 14.0,
            fibraG = 3.0,
            fuente = FuenteAlimento.LOCAL,
            createdAt = 222L,
        )
        val json = BackupCodec.encode(BackupData(mealEntries = listOf(entry), mealItems = listOf(item)))
        val data = BackupCodec.decode(json)
        assertNotNull(data)
        assertEquals(listOf(entry), data!!.mealEntries)
        assertEquals(listOf(item), data.mealItems)
        assertFalse(data.isEmpty)
        // Backup antiguo sin diario
        val viejo = BackupCodec.decode("""{"app":"treno","schema":1,"exercises":[]}""")
        assertNotNull(viejo)
        assertTrue(viejo!!.mealEntries.isEmpty())
        assertTrue(viejo.mealItems.isEmpty())
    }
}
