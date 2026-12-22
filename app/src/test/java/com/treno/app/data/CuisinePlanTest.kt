package com.treno.app.data

import com.treno.app.data.entity.ProfileEntity
import com.treno.app.data.model.NivelActividad
import com.treno.app.data.model.ObjetivoNutricion
import com.treno.app.data.model.Sexo
import com.treno.app.data.nutrition.RecipeBook
import com.treno.app.data.nutrition.Receta
import com.treno.app.data.nutrition.cocinaDeReceta
import com.treno.app.data.nutrition.cocinaParaDia
import com.treno.app.data.nutrition.cocinasPlanDisponibles
import com.treno.app.data.nutrition.encodeAntojosPorDia
import com.treno.app.data.nutrition.parseAntojosPorDia
import com.treno.app.data.nutrition.cumpleObjetivo
import com.treno.app.data.nutrition.datosFaltantesObjetivo
import com.treno.app.data.nutrition.detectarCocina
import com.treno.app.data.nutrition.generarPlan
import com.treno.app.data.nutrition.nutritionTargetFor
import com.treno.app.data.nutrition.platoDesdeReceta
import com.treno.app.data.nutrition.recetasDeCocina
import com.treno.app.data.nutrition.sustituirComidaDelDia
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.math.abs

class CuisinePlanTest {

    private val perfil = ProfileEntity(
        pesoKg = 78.0,
        alturaCm = 178,
        edad = 30,
        sexo = Sexo.HOMBRE,
        actividadDiaria = NivelActividad.MODERADO,
        objetivoNutricion = ObjetivoNutricion.DEFICIT,
        ritmoNutricion = -500,
        comidasPorDia = 3,
        pais = "CO",
    )

    @Test
    fun cocinaDeCadaRecetaYDisponibles() {
        assertEquals("Colombiana", cocinaDeReceta(RecipeBook.porId(3)!!))
        assertEquals("Mexicana", cocinaDeReceta(RecipeBook.porId(9)!!))
        assertEquals("Mexicana", cocinaDeReceta(RecipeBook.porId(68)!!))
        assertEquals("Española", cocinaDeReceta(RecipeBook.porId(17)!!))
        assertEquals("Italiana", cocinaDeReceta(RecipeBook.porId(49)!!))
        assertEquals("Venezolana", cocinaDeReceta(RecipeBook.porId(81)!!))
        assertEquals("Internacional", cocinaDeReceta(RecipeBook.porId(52)!!))
        assertEquals("Propia", cocinaDeReceta(RecipeBook.porId(1)!!.copy(id = -1, esPropia = true)))
        assertEquals("Básica", cocinaDeReceta(RecipeBook.porId(1)!!.copy(pais = null, cocina = "")))

        val disponibles = cocinasPlanDisponibles(RecipeBook.recetas)
        assertEquals(disponibles, disponibles.distinct())
        assertTrue(disponibles.containsAll(listOf("Colombiana", "Mexicana", "Española", "Italiana", "India", "Venezolana")))
        assertTrue(disponibles.indexOf("Colombiana") < disponibles.indexOf("Mexicana"))
        assertTrue(recetasDeCocina(RecipeBook.recetas, "Mexicana").all { cocinaDeReceta(it) == "Mexicana" })
        assertEquals(RecipeBook.recetas.size, recetasDeCocina(RecipeBook.recetas, null).size)
    }

    @Test
    fun reconoceElAntojoDeCocinaEnFrases() {
        assertEquals("Mexicana", detectarCocina("hoy quiero comida mexicana"))
        assertEquals("Mexicana", detectarCocina("Antojo de tacos y pozole"))
        assertEquals("Italiana", detectarCocina("me apetece pasta italiana"))
        assertEquals("Colombiana", detectarCocina("algo colombiano con arepa"))
        assertEquals("Española", detectarCocina("quiero paella española"))
        assertEquals("India", detectarCocina("comida india con curry"))
        assertEquals("Peruana", detectarCocina("ceviche peruano"))
        assertEquals("Argentina", detectarCocina("milanesa argentina"))
        assertEquals("Venezolana", detectarCocina("pabellón venezolano"))
        assertEquals("Asiática", detectarCocina("sushi y ramen"))
        assertEquals("Mediterránea", detectarCocina("dieta mediterránea"))
        assertEquals("Propia", detectarCocina("mis recetas"))
        assertNull(detectarCocina("no sé qué comer hoy"))
        assertNull(detectarCocina("   "))
        assertNull(detectarCocina("hamburguesa con patatas"))
    }

    @Test
    fun planDe7DiasSoloConRecetasDeLaCocinaElegida() {
        val recetasMex = recetasDeCocina(RecipeBook.recetas, "Mexicana")
        assertTrue("Recetas mexicanas: ${recetasMex.size}", recetasMex.size >= 10)
        val platos = recetasMex.map { platoDesdeReceta(it) }
        val target = nutritionTargetFor(perfil)!!
        val plan = generarPlan(
            objetivoKcal = target.kcal,
            objetivoProteG = target.proteinG,
            objetivoCarbG = target.carbsG,
            objetivoGrasG = target.fatG,
            objetivoFibraG = target.fiberG,
            comidasPorDia = 3,
            dias = 7,
            platos = platos,
            semilla = 20_805L,
        )
        assertEquals(7, plan.size)
        val nombres = recetasMex.map { it.nombre }.toSet()
        plan.forEach { dia ->
            assertEquals(3, dia.comidas.size)
            assertTrue("Plato no mexicano: ${dia.comidas.map { it.plato.nombre }}", dia.comidas.all { it.plato.nombre in nombres })
            assertTrue(
                "Día ${dia.dia}: kcal=${dia.totalKcal} P=${dia.totalProteG} C=${dia.totalCarbG} G=${dia.totalGrasG}",
                cumpleObjetivo(dia, target.kcal, target.proteinG, target.carbsG, target.fatG),
            )
        }
        assertTrue(plan.map { d -> d.comidas.map { it.plato.clave } }.distinct().size >= 2)
    }

    @Test
    fun antojosPorDiaSeCodificanYResuelvenPorDia() {
        val mapa = mapOf(0 to "Mexicana", 2 to "Colombiana", 6 to "Italiana")
        val raw = encodeAntojosPorDia(mapa)
        assertEquals("0=Mexicana;2=Colombiana;6=Italiana", raw)
        assertEquals(mapa, parseAntojosPorDia(raw))
        assertNull(encodeAntojosPorDia(emptyMap()))
        assertEquals(emptyMap<Int, String>(), parseAntojosPorDia(null))
        // Días inválidos o entradas vacías se ignoran
        assertEquals(mapOf(1 to "India"), parseAntojosPorDia("9=Mexicana;1=India;2=;bad;3"))
        val plan = com.treno.app.data.entity.MealPlanEntity(dias = 7, objetivoKcal = 2000, objetivoProteG = 150, objetivoCarbG = 200, objetivoGrasG = 70, objetivoFibraG = 30, antojosPorDia = "0=Mexicana;4=Venezolana")
        assertEquals("Mexicana", plan.cocinaParaDia(0))
        assertNull(plan.cocinaParaDia(1))
        assertEquals("Venezolana", plan.cocinaParaDia(4))
        // Compatibilidad: plan antiguo con solo `cocina` = antojo del día 0
        val antiguo = plan.copy(cocina = "Colombiana", antojosPorDia = null)
        assertEquals("Colombiana", antiguo.cocinaParaDia(0))
        assertNull(antiguo.cocinaParaDia(1))
    }

    @Test
    fun cadaGastronomiaTieneVariedadSuficientePara3Comidas() {
        val recetas = RecipeBook.recetas
        val porCocina = recetas.groupBy { cocinaDeReceta(it) }
        for (cocina in listOf("Colombiana", "Mexicana", "Española", "Italiana", "India", "Peruana", "Argentina", "Griega", "Francesa", "Asiática", "Venezolana")) {
            val lista = porCocina[cocina].orEmpty()
            assertTrue("Cocina $cocina tiene ${lista.size} recetas", lista.size >= 3)
        }
        // Cocinas concretas con recetas nuevas
        assertTrue(porCocina["Venezolana"]!!.size >= 6)
        assertTrue(porCocina["Italiana"]!!.size >= 4)
        assertTrue(porCocina["India"]!!.size >= 4)
    }

    @Test
    fun datosFaltantesParaCalcularObjetivoYPlan() {
        assertEquals(emptyList<String>(), datosFaltantesObjetivo(perfil))
        val sinCuerpo = ProfileEntity(pesoKg = 78.0, pais = "CO", objetivoNutricion = ObjetivoNutricion.DEFICIT)
        assertEquals(listOf("altura", "edad"), datosFaltantesObjetivo(sinCuerpo))
        assertEquals(listOf("perfil"), datosFaltantesObjetivo(null))
        // Sin altura/edad no se puede calcular; el sexo sí es opcional (fórmula neutra)
        assertNull(nutritionTargetFor(sinCuerpo))
        val sinSexo = perfil.copy(sexo = null)
        assertTrue(datosFaltantesObjetivo(sinSexo).isEmpty())
        val targetSinSexo = nutritionTargetFor(sinSexo)!!
        assertEquals(targetSinSexo, nutritionTargetFor(perfil.copy(sexo = Sexo.OTRO)))
    }

    @Test
    fun planVenezolanoDe3ComidasNoRepitePlatoEnElDia() {
        val recetasVen = recetasDeCocina(RecipeBook.recetas, "Venezolana")
        assertTrue("Recetas venezolanas: ${recetasVen.size}", recetasVen.size >= 6)
        val platos = recetasVen.map { platoDesdeReceta(it) }
        val target = nutritionTargetFor(perfil)!!
        for (semilla in listOf(20_808L, 20_809L, 20_810L)) {
            val plan = generarPlan(
                objetivoKcal = target.kcal, objetivoProteG = target.proteinG,
                objetivoCarbG = target.carbsG, objetivoGrasG = target.fatG, objetivoFibraG = target.fiberG,
                comidasPorDia = 3, dias = 7, platos = platos, semilla = semilla,
            )
            assertEquals(7, plan.size)
            plan.forEach { dia ->
                val claves = dia.comidas.map { it.plato.clave }
                assertEquals("Semilla $semilla día ${dia.dia}: $claves", 3, claves.distinct().size)
                assertTrue("Semilla $semilla día ${dia.dia}", cumpleObjetivo(dia, target.kcal, target.proteinG, target.carbsG, target.fatG))
            }
        }
    }

    @Test
    fun antojoDeCocinaParaUnaComidaMantieneCaloriasDelDia() {
        val target = nutritionTargetFor(perfil)!!
        val platosTodos = RecipeBook.recetas.map { platoDesdeReceta(it) }
        val planGeneral = generarPlan(
            objetivoKcal = target.kcal, objetivoProteG = target.proteinG,
            objetivoCarbG = target.carbsG, objetivoGrasG = target.fatG, objetivoFibraG = target.fiberG,
            comidasPorDia = 3, dias = 1, platos = platosTodos, semilla = 20_808L,
        )
        assertEquals(1, planGeneral.size)
        val dia = planGeneral.first()
        val cenaIdx = dia.comidas.indexOfFirst { it.tipoComida == com.treno.app.data.model.TipoComida.CENA }
        assertTrue(cenaIdx >= 0)
        val cenaAntes = dia.comidas[cenaIdx]
        val recetasMex = recetasDeCocina(RecipeBook.recetas, "Mexicana")
        val platosMex = recetasMex.map { platoDesdeReceta(it) }
        val propuesta = sustituirComidaDelDia(
            diaActual = dia,
            ordenComida = cenaIdx,
            objetivoKcal = target.kcal,
            objetivoProteG = target.proteinG,
            objetivoCarbG = target.carbsG,
            objetivoGrasG = target.fatG,
            objetivoFibraG = target.fiberG,
            comidasPorDia = 3,
            platos = platosMex,
        )
        assertNotNull(propuesta)
        val p = propuesta!!
        assertEquals("Cena", p.comida.etiqueta)
        assertEquals(cenaAntes.tipoComida, p.comida.tipoComida)
        assertTrue("Plato no mexicano: ${p.comida.plato.nombre}", p.comida.plato.nombre in recetasMex.map { it.nombre }.toSet())
        // El resto de comidas no se toca
        dia.comidas.forEachIndexed { i, comida ->
            if (i != cenaIdx) assertEquals(comida, p.dia.comidas[i])
        }
        // Sin repetir plato dentro del mismo día
        assertEquals(3, p.dia.comidas.map { it.plato.clave }.distinct().size)
        // La comida encaja en su franja (35 % del objetivo con 3 comidas) y el día sigue en kcal ±7 %
        assertEquals(target.kcal * 0.35, p.kcalObjetivoComida, 0.001)
        assertTrue(p.dentroCaloriasDia)
        assertTrue(abs(p.dia.totalKcal - target.kcal) <= target.kcal * 0.07)
        assertTrue(
            "Diferencia de la cena: ${p.comida.kcal} vs ${p.kcalObjetivoComida}",
            abs(p.comida.kcal - p.kcalObjetivoComida) <= p.kcalObjetivoComida * 0.35,
        )
        // La suma del día cambia solo por la diferencia de la cena
        assertEquals(
            dia.totalKcal - cenaAntes.kcal + p.comida.kcal,
            p.dia.totalKcal,
            0.001,
        )
        // Nunca repite un plato de otra comida del día
        val otrasClaves = dia.comidas.filterIndexed { i, _ -> i != cenaIdx }.map { it.plato.clave }.toSet()
        assertTrue(p.comida.plato.clave !in otrasClaves)
        // Si no hay platos candidatos, no inventa nada
        assertNull(
            sustituirComidaDelDia(
                dia, cenaIdx, target.kcal, target.proteinG, target.carbsG, target.fatG,
                target.fiberG, 3, emptyList(),
            )
        )
    }

    @Test
    fun cocinaPropiaSeFiltraPorSuEtiqueta() {
        val propia = RecipeBook.porId(1)!!.copy(id = -9, nombre = "Sopa de la abuela", esPropia = true)
        val recetas: List<Receta> = RecipeBook.recetas + propia
        assertEquals("Propia", cocinaDeReceta(propia))
        assertEquals(listOf(propia), recetasDeCocina(recetas, "Propia"))
    }
}
