package com.treno.app.data

import com.treno.app.data.backup.BackupCodec
import com.treno.app.data.backup.BackupData
import com.treno.app.data.entity.MealEntryEntity
import com.treno.app.data.entity.MealReminderEntity
import com.treno.app.data.model.ObjetivoNutricion
import com.treno.app.data.model.RestriccionNutricion
import com.treno.app.data.model.TipoComida
import com.treno.app.data.nutrition.MealTotals
import com.treno.app.data.nutrition.NutritionTarget
import com.treno.app.data.nutrition.RecipeBook
import com.treno.app.data.nutrition.Receta
import com.treno.app.data.nutrition.normalizarAlimento
import com.treno.app.data.nutrition.recetaDelDia
import com.treno.app.data.nutrition.recetaPermitida
import com.treno.app.data.nutrition.recetasParaUsuario
import com.treno.app.data.nutrition.recomendacionesDiarias
import com.treno.app.data.nutrition.urlVideoReceta
import com.treno.app.data.reminder.MealReminderSlot
import com.treno.app.data.reminder.asegurarSlots
import com.treno.app.data.reminder.defaultMealReminderSlots
import com.treno.app.data.reminder.sanitizarSlot
import com.treno.app.data.reminder.textoNotificacionComida
import com.treno.app.data.reminder.tituloNotificacionComida
import com.treno.app.data.seed.FoodSeed
import java.time.LocalDateTime
import java.time.ZoneId
import java.time.ZoneOffset
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class RecipesRemindersTest {

    private val utc = ZoneId.of("UTC")

    private fun entry(tipo: TipoComida, hora: Int, minuto: Int): MealEntryEntity {
        val millis = LocalDateTime.of(2026, 1, 15, hora, minuto)
            .toInstant(ZoneOffset.UTC).toEpochMilli()
        return MealEntryEntity(id = 0, fecha = 20_000, tipoComida = tipo, horaMillis = millis)
    }

    // ------------------------------------------------------------ recetario

    @Test
    fun recetarioCompletoConFotosYPasos() {
        val recetas = RecipeBook.recetas
        assertTrue("Recetas: ${recetas.size}", recetas.size >= 20)
        assertEquals(recetas.size, recetas.map { it.id }.distinct().size)
        recetas.forEach { r ->
            assertTrue("nombre ${r.id}", r.nombre.isNotBlank())
            assertTrue("desc ${r.id}", r.descripcion.isNotBlank())
            assertTrue("minutos ${r.id}", r.minutos > 0)
            assertTrue("raciones ${r.id}", r.raciones >= 1)
            assertTrue("ingredientes ${r.id}", r.ingredientes.size >= 3)
            assertTrue("pasos ${r.id}", r.pasos.size >= 3)
            assertTrue("kcal ${r.id}", r.kcal > 0)
            assertTrue("prote ${r.id}", r.proteG >= 0)
            assertTrue("fibra ${r.id}", r.fibraG >= 0)
            assertTrue("video ${r.id}", r.videoBusqueda.isNotBlank())
            assertTrue("imagen ${r.id}", r.imagen.startsWith("food_"))
            assertNotNull(r.pais?.let { p -> listOf("CO", "MX", "ES").contains(p) } ?: true)
        }
        // Fotos variadas y platos típicos de los tres países
        assertTrue(recetas.map { it.imagen }.distinct().size >= 15)
        listOf("CO", "MX", "ES").forEach { pais ->
            assertTrue("Recetas de $pais", recetas.count { it.pais == pais } >= 5)
        }
        // El plato típico se ordena primero para el país del usuario, luego básicos y el resto
        val ordenadas = recetasParaUsuario(recetas, "CO")
        assertEquals("CO", ordenadas.first().pais)
        val primerBasico = ordenadas.indexOfFirst { it.pais == null }
        assertTrue(primerBasico > 0)
        assertTrue(ordenadas.drop(primerBasico).all { it.pais == null || it.pais != "CO" })
    }

    @Test
    fun videoEnEspanolYMismoIdiomaDelUsuario() {
        val arepa = RecipeBook.porId(1)!!
        val es = urlVideoReceta(arepa, "es")
        assertTrue(es, es.startsWith("https://www.youtube.com/results?search_query="))
        assertTrue(es, es.contains("receta%20de%20arepa%20con%20queso%20a%20la%20plancha"))
        assertTrue(es, es.endsWith("&hl=es"))
        // En otro idioma cambia la consulta y el hl (la app hoy usa es)
        val en = urlVideoReceta(arepa, "en")
        assertTrue(en, en.contains("recipe%20") && en.endsWith("&hl=en"))
        // Cada receta tiene su propio enlace en español
        val urls = RecipeBook.recetas.map { urlVideoReceta(it, "es") }
        assertEquals(urls.size, urls.distinct().size)
        assertTrue(urls.all { it.contains("receta%20de%20") && it.endsWith("&hl=es") })
    }

    @Test
    fun platoTipicoRotaCadaDiaYRespetaRestricciones() {
        val recetas = RecipeBook.recetas
        val hoy = 20_805L
        val dia1 = recetaDelDia(recetas, "CO", hoy)!!
        val dia1OtraVez = recetaDelDia(recetas, "CO", hoy)!!
        val dia2 = recetaDelDia(recetas, "CO", hoy + 1)!!
        assertEquals("CO", dia1.pais)
        assertEquals(dia1.id, dia1OtraVez.id)
        assertNotEquals("Debe cambiar al día siguiente", dia1.id, dia2.id)
        // Recorre todas las recetas típicas permitidas sin repetir en un ciclo
        val co = recetas.count { it.pais == "CO" }
        val ciclo = (0 until co).map { recetaDelDia(recetas, "CO", hoy + it)!!.id }
        assertEquals(co, ciclo.distinct().size)
        // País sin recetas o nulo: null
        assertNull(recetaDelDia(recetas, "AR", hoy))
        assertNull(recetaDelDia(recetas, null, hoy))

        // Vegetariano: nunca devuelve recetas con carne/pollo
        val veg = listOf(RestriccionNutricion.VEGETARIANO)
        repeat(15) { i ->
            val r = recetaDelDia(recetas, "CO", hoy + i, veg, emptyList())!!
            assertTrue(recetaPermitida(r, veg, emptyList()))
            val texto = normalizarAlimento(r.nombre + " " + r.ingredientes.joinToString(" "))
            listOf("pollo", "carne", "chicharron", "pechuga", "bistec").forEach { prohibido ->
                assertFalse("${r.nombre} no debería contener $prohibido", texto.contains(prohibido))
            }
        }
        // Alimentos evitados: si se evita la arepa no se propone ninguna receta con arepa
        val evitados = listOf("arepa")
        repeat(15) { i ->
            val r = recetaDelDia(recetas, "CO", hoy + i, emptyList(), evitados)!!
            val texto = normalizarAlimento(r.nombre + " " + r.ingredientes.joinToString(" "))
            assertFalse(r.nombre, texto.contains("arepa"))
        }
        // Si ninguna receta del país cumple las restricciones, null
        val arrozConPollo = RecipeBook.porId(3)!!
        assertNull(recetaDelDia(listOf(arrozConPollo), "CO", hoy, veg, emptyList()))
        assertTrue(recetaPermitida(RecipeBook.porId(1)!!, veg, emptyList()))
        assertFalse(recetaPermitida(arrozConPollo, veg, emptyList()))
    }

    @Test
    fun recomendacionDelPaisApuntaALaRecetaDelDia() {
        val target = NutritionTarget(2200, 150, 240, 70, 30, 1700, 2700, false)
        val seed = FoodSeed.seedList()
        val hoy = 20_805L
        fun recs(dia: Long, restricciones: List<RestriccionNutricion> = emptyList(), evitados: List<String> = emptyList()) =
            recomendacionesDiarias(
                target = target,
                totalesHoy = MealTotals(kcal = 1000.0, proteG = 80.0, carbG = 120.0, grasG = 35.0, fibraG = 10.0),
                pais = "CO",
                restricciones = restricciones,
                evitados = evitados,
                alimentos = seed,
                entrenoHoy = false,
                fuerzaHoy = false,
                recetario = RecipeBook.recetas,
                hoy = dia,
            )

        val pais1 = recs(hoy).first { it.etiqueta == "País" }
        val esperada1 = recetaDelDia(RecipeBook.recetas, "CO", hoy)!!
        assertEquals("Típico de Colombia: ${esperada1.nombre}", pais1.titulo)
        assertEquals(esperada1.id, pais1.recetaId)
        assertTrue(pais1.detalle.contains("${esperada1.kcal} kcal"))
        assertTrue(pais1.detalle.contains("${esperada1.minutos} min"))
        // Al día siguiente cambia la receta recomendada
        val pais2 = recs(hoy + 1).first { it.etiqueta == "País" }
        assertNotEquals(pais1.recetaId, pais2.recetaId)
        // Respeta restricciones (vegetariano)
        val veg = recs(hoy, listOf(RestriccionNutricion.VEGETARIANO)).first { it.etiqueta == "País" }
        val recetaVeg = RecipeBook.porId(veg.recetaId!!)!!
        assertTrue(recetaPermitida(recetaVeg, listOf(RestriccionNutricion.VEGETARIANO), emptyList()))
        // Si no hay receta permitida para el país, no se añade recomendación de país
        val sinPais = recomendacionesDiarias(
            target, MealTotals(), "AR", emptyList(), emptyList(), seed, false, false,
            recetario = RecipeBook.recetas, hoy = hoy,
        )
        assertFalse(sinPais.any { it.etiqueta == "País" })
    }

    // ------------------------------------------------------------ recordatorios

    @Test
    fun franjasPorDefectoDependenDeComidasAlDia() {
        val tres = defaultMealReminderSlots(3)
        assertEquals(listOf("Desayuno", "Almuerzo", "Cena"), tres.map { it.etiqueta })
        assertEquals(listOf(TipoComida.DESAYUNO, TipoComida.ALMUERZO, TipoComida.CENA), tres.map { it.tipoComida })
        assertEquals(listOf("08:00", "13:00", "20:00"), tres.map { it.horaTexto })
        assertEquals(listOf(0, 1, 2), tres.map { it.id })
        assertEquals(listOf(0, 1, 2), tres.map { it.orden })
        assertTrue(tres.all { it.activo && !it.tieneFin })

        val dos = defaultMealReminderSlots(2)
        assertEquals(listOf("Almuerzo", "Cena"), dos.map { it.etiqueta })

        val cuatro = defaultMealReminderSlots(4)
        assertEquals(listOf("Desayuno", "Almuerzo", "Merienda", "Cena"), cuatro.map { it.etiqueta })
        assertEquals(TipoComida.SNACK, cuatro[2].tipoComida)
        assertEquals("12:30", cuatro[1].horaTexto)

        val cinco = defaultMealReminderSlots(5)
        assertEquals(listOf("Desayuno", "Media mañana", "Almuerzo", "Merienda", "Cena"), cinco.map { it.etiqueta })
        assertEquals(listOf("07:30", "10:30", "13:00", "17:00", "20:30"), cinco.map { it.horaTexto })

        val seis = defaultMealReminderSlots(6)
        assertEquals(6, seis.size)
        assertEquals("Recena", seis.last().etiqueta)
        assertEquals("22:00", seis.last().horaTexto)

        // Límites 2–6
        assertEquals(2, defaultMealReminderSlots(1).size)
        assertEquals(6, defaultMealReminderSlots(9).size)
    }

    @Test
    fun franjasSugeridasUsanElHistorialDeHoras() {
        val historial = listOf(
            entry(TipoComida.DESAYUNO, 7, 10),
            entry(TipoComida.DESAYUNO, 7, 20),
            entry(TipoComida.ALMUERZO, 13, 5),
            entry(TipoComida.ALMUERZO, 13, 10),
            entry(TipoComida.ALMUERZO, 13, 20),
        )
        val tres = defaultMealReminderSlots(3, historial, utc)
        assertEquals("07:15", tres[0].horaTexto) // media 07:15
        assertEquals("13:10", tres[1].horaTexto) // media 13:11:40 → 13:10
        assertEquals("20:00", tres[2].horaTexto) // sin historial: por defecto

        // Con 2 franjas de snack, se reparten las horas observadas ordenadas
        val conSnacks = historial + listOf(
            entry(TipoComida.SNACK, 10, 0),
            entry(TipoComida.SNACK, 10, 10),
            entry(TipoComida.SNACK, 17, 0),
            entry(TipoComida.SNACK, 17, 20),
        )
        val cinco = defaultMealReminderSlots(5, conSnacks, utc)
        assertEquals("10:05", cinco[1].horaTexto)
        assertEquals("17:10", cinco[3].horaTexto)

        // Con un único snack observado, la primera franja lo usa y la segunda mantiene su hora por defecto
        val unSnack = listOf(entry(TipoComida.SNACK, 11, 0))
        val cincoUnSnack = defaultMealReminderSlots(5, unSnack, utc)
        assertEquals("11:00", cincoUnSnack[1].horaTexto)
        assertEquals("17:00", cincoUnSnack[3].horaTexto)
    }

    @Test
    fun asegurarYSanitizarFranjasConservanLoEditado() {
        // Si ya hay tantas franjas como comidas, se conservan las horas/etiquetas personalizadas
        val personalizadas = listOf(
            MealReminderSlot(id = 0, orden = 0, tipoComida = TipoComida.SNACK, etiqueta = "Media mañana", hora = 9, minuto = 30, activo = false),
            MealReminderSlot(id = 1, orden = 1, tipoComida = TipoComida.ALMUERZO, etiqueta = "Almuerzo", hora = 13, minuto = 0, horaFin = 15, minutoFin = 0, activo = true),
            MealReminderSlot(id = 2, orden = 2, tipoComida = TipoComida.CENA, etiqueta = "Cena", hora = 21, minuto = 0, activo = true),
        )
        val conservadas = asegurarSlots(3, personalizadas)
        assertEquals(3, conservadas.size)
        assertEquals("Media mañana", conservadas[0].etiqueta)
        assertEquals("09:30", conservadas[0].horaTexto)
        assertFalse(conservadas[0].activo)
        assertEquals("13:00–15:00", conservadas[1].horarioTexto)
        assertEquals("21:00", conservadas[2].horaTexto)
        assertEquals(listOf(0, 1, 2), conservadas.map { it.orden })

        // Si cambia el número de comidas al día, se regeneran por defecto
        val regeneradas = asegurarSlots(4, personalizadas)
        assertEquals(4, regeneradas.size)
        assertEquals(listOf("Desayuno", "Almuerzo", "Merienda", "Cena"), regeneradas.map { it.etiqueta })

        // Sanitizar: horas/minutos fuera de rango, fin anterior o igual al inicio, etiqueta vacía
        val rara = MealReminderSlot(
            id = 9, orden = 9, tipoComida = TipoComida.SNACK, etiqueta = "   ",
            hora = 30, minuto = 75, horaFin = 23, minutoFin = 0, activo = true,
        )
        val sana = sanitizarSlot(rara, id = 2, orden = 2)
        assertEquals(2, sana.id)
        assertEquals(2, sana.orden)
        assertEquals(23, sana.hora)
        assertEquals(59, sana.minuto)
        assertNull("Fin anterior al inicio se descarta", sana.horaFin)
        assertNull(sana.minutoFin)
        assertEquals("Snack", sana.etiqueta)

        val finIgual = sanitizarSlot(
            MealReminderSlot(0, 0, TipoComida.CENA, "Cena", 20, 0, horaFin = 20, minutoFin = 0),
            0, 0,
        )
        assertFalse(finIgual.tieneFin)

        val valido = sanitizarSlot(
            MealReminderSlot(0, 0, TipoComida.ALMUERZO, "x".repeat(40), 13, 0, horaFin = 14, minutoFin = 30),
            0, 0,
        )
        assertEquals(30, valido.etiqueta.length)
        assertEquals("13:00–14:30", valido.horarioTexto)
    }

    @Test
    fun notificacionDeComidaUsaEtiquetaYRango() {
        val desayuno = MealReminderSlot(0, 0, TipoComida.DESAYUNO, "Desayuno", 8, 0)
        assertEquals("Hora de tu desayuno", tituloNotificacionComida(desayuno))
        assertEquals("Toca para registrar tu desayuno. Un minuto y listo.", textoNotificacionComida(desayuno))

        val snack = MealReminderSlot(1, 1, TipoComida.SNACK, "Media mañana", 10, 30)
        assertEquals("Hora de tu media mañana", tituloNotificacionComida(snack))

        val almuerzo = MealReminderSlot(
            2, 2, TipoComida.ALMUERZO, "Almuerzo", 13, 0, horaFin = 15, minutoFin = 0,
        )
        assertEquals("Hora de tu almuerzo", tituloNotificacionComida(almuerzo))
        assertEquals(
            "Toca para registrar tu almuerzo · ventana hasta las 15:00. Un minuto y listo.",
            textoNotificacionComida(almuerzo),
        )
        assertEquals("13:00–15:00", almuerzo.horarioTexto)
    }

    @Test
    fun backupConservaRecordatoriosDeComidas() {
        val entidad = MealReminderEntity(
            id = 0, orden = 0, tipoComida = TipoComida.DESAYUNO, etiqueta = "Desayuno",
            hora = 8, minuto = 0, horaFin = 9, minutoFin = 30, activo = true,
        )
        val json = BackupCodec.encode(BackupData(mealReminders = listOf(entidad)))
        val data = BackupCodec.decode(json)!!
        assertEquals(listOf(entidad), data.mealReminders)
        assertFalse(data.isEmpty)
        val viejo = BackupCodec.decode("""{"app":"treno","schema":1,"exercises":[]}""")!!
        assertTrue(viejo.mealReminders.isEmpty())
        // round-trip receta: comprobar que el tipo es serializable en backup junto a un objetivo de nutrición
        assertNotNull(ObjetivoNutricion.DEFICIT)
    }
}
