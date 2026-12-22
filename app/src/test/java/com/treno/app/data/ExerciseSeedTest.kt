package com.treno.app.data

import com.treno.app.data.model.AvailableUnits
import com.treno.app.data.model.Equipment
import com.treno.app.data.model.TipoRegistro
import com.treno.app.data.model.WeightUnit
import com.treno.app.data.model.WorkoutType
import com.treno.app.data.model.fromUnitToKg
import com.treno.app.data.model.displayLabel
import com.treno.app.data.model.kgTo
import com.treno.app.data.model.normalizeWorkoutTypes
import com.treno.app.data.model.step
import com.treno.app.data.seed.ExerciseSeed
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ExerciseSeedTest {
    private val seed = ExerciseSeed.seedList()

    @Test
    fun seedHasEnoughExercises() {
        assertTrue("Seed size=${seed.size}", seed.size >= 250)
        assertTrue("Nuevos ejercicios=${ExerciseSeed.addedList().size}", ExerciseSeed.addedList().size >= 180)
    }

    @Test
    fun seedIncluyeAntebrazoTricepsEIsometricos() {
        val antebrazo = seed.filter { it.musculoPrincipal == "Antebrazo" }
        val triceps = seed.filter { it.musculoPrincipal == "Tríceps" }
        val isometricos = seed.filter {
            it.tipoRegistro == TipoRegistro.TIEMPO &&
                (it.nombre.contains("Isométric", ignoreCase = true) ||
                    it.nombre.contains("Plancha", ignoreCase = true) ||
                    it.nombre == "Hollow hold" || it.nombre.startsWith("L-sit") ||
                    it.nombre == "Cuelgue en barra")
        }
        assertTrue("Antebrazo=${antebrazo.size}", antebrazo.size >= 15)
        assertTrue("Tríceps=${triceps.size}", triceps.size >= 15)
        assertTrue("Isométricos=${isometricos.size}", isometricos.size >= 20)
        assertTrue(antebrazo.all { it.tipo == WorkoutType.BRAZOS })
        assertTrue(triceps.all { it.tipo == WorkoutType.BRAZOS })
        // Variedad de equipos para registrar con mancuernas, máquinas, poleas, barras y peso corporal
        assertTrue(seed.count { it.equipo == Equipment.MANCUERNAS } >= 30)
        assertTrue(seed.count { it.equipo == Equipment.MAQUINA } >= 25)
        assertTrue(seed.count { it.equipo == Equipment.PESO_CORPORAL } >= 40)
        assertTrue(seed.count { it.equipo == Equipment.BARRA } >= 20)
        assertTrue(seed.count { it.equipo == Equipment.POLEA } >= 20)
    }

    @Test
    fun seedNamesAreUnique() {
        assertEquals(seed.size, seed.map { it.nombre }.distinct().size)
    }

    @Test
    fun seedCoversAllTrainingTypes() {
        val tipos = seed.map { it.tipo }.toSet()
        val esperados = WorkoutType.entries.toSet() - WorkoutType.DESCANSO
        assertEquals(esperados, tipos)
    }

    @Test
    fun seedCoversKgLbAndBoth() {
        val unidades = seed.map { it.unidades }.toSet()
        assertEquals(setOf(AvailableUnits.KG, AvailableUnits.LB, AvailableUnits.AMBAS), unidades)
    }

    @Test
    fun seedIsNotOwnByDefault() {
        assertTrue(seed.none { it.esPropio })
    }

    @Test
    fun kgLbRoundTrip() {
        val kg = 100.0
        val lb = kg.kgTo(WeightUnit.LB)
        assertEquals(220.46226218, lb, 0.00001)
        assertEquals(kg, lb.fromUnitToKg(WeightUnit.LB), 0.00001)
        assertEquals(kg, kg.kgTo(WeightUnit.KG), 0.0)
    }

    @Test
    fun stepSizes() {
        assertEquals(2.5, WeightUnit.KG.step(), 0.0)
        assertEquals(5.0, WeightUnit.LB.step(), 0.0)
    }

    @Test
    fun multiTypeDayKeepsCanonicalOrderWithoutDuplicates() {
        val resultado = normalizeWorkoutTypes(
            listOf(WorkoutType.BRAZOS, WorkoutType.PECHO, WorkoutType.BRAZOS)
        )
        assertEquals(listOf(WorkoutType.PECHO, WorkoutType.BRAZOS), resultado)
        assertEquals("Pecho + Brazos", resultado.displayLabel())
    }

    @Test
    fun descansoIsExclusive() {
        assertEquals(
            listOf(WorkoutType.DESCANSO),
            normalizeWorkoutTypes(listOf(WorkoutType.PECHO, WorkoutType.DESCANSO)),
        )
        assertEquals(emptyList<WorkoutType>(), normalizeWorkoutTypes(emptyList()))
        assertEquals("Sin planificar", emptyList<WorkoutType>().displayLabel())
    }
}
