package com.treno.app.data

import com.treno.app.data.entity.ExerciseEntity
import com.treno.app.data.library.filterExercises
import com.treno.app.data.library.normalizeSearch
import com.treno.app.data.library.selectedExercisesForType
import com.treno.app.data.library.sortLibraryForType
import com.treno.app.data.library.validateExerciseName
import com.treno.app.data.model.AvailableUnits
import com.treno.app.data.model.Equipment
import com.treno.app.data.model.ExerciseSaveResult
import com.treno.app.data.model.WorkoutType
import com.treno.app.data.seed.ExerciseSeed
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ExerciseRulesTest {
    private val seed = ExerciseSeed.seedList()

    @Test
    fun busquedaIgnoraMayusculasYTildes() {
        assertEquals("biceps", normalizeSearch("BÍCEPS"))
        val resultados = filterExercises(seed, query = "biceps")
        assertTrue(resultados.any { it.nombre == "Curl de bíceps con barra" })
        assertTrue(resultados.all {
            normalizeSearch(it.nombre + it.musculoPrincipal + it.musculosSecundarios + it.equipo.label)
                .contains("biceps")
        })
    }

    @Test
    fun bibliotecaAmpliadaEncuentraAntebrazoTricepsEIsometricos() {
        val antebrazo = filterExercises(seed, query = "antebrazo")
        val triceps = filterExercises(seed, query = "triceps")
        val isometricos = filterExercises(seed, query = "isometrico")
        assertTrue("Antebrazo=${antebrazo.size}", antebrazo.size >= 15)
        assertTrue("Tríceps=${triceps.size}", triceps.size >= 15)
        assertTrue("Isométricos=${isometricos.size}", isometricos.size >= 15)
        assertTrue(antebrazo.any { it.nombre == "Curl de muñeca con barra" })
        assertTrue(antebrazo.any { it.nombre == "Paseo del granjero con mancuernas" })
        assertTrue(triceps.any { it.nombre == "Press francés con barra" })
        assertTrue(triceps.any { it.nombre == "Extensión de tríceps con cuerda en polea" })
        assertTrue(isometricos.any { it.nombre == "Hollow hold" })
        assertTrue(isometricos.any { it.nombre == "Plancha Copenhague" })
        // Se pueden filtrar por mancuernas, máquina y peso corporal
        assertTrue(filterExercises(seed, query = "antebrazo", equipo = Equipment.MANCUERNAS).isNotEmpty())
        assertTrue(filterExercises(seed, tipo = WorkoutType.CORE, equipo = Equipment.PESO_CORPORAL).size >= 15)
    }

    @Test
    fun filtraPorTipoYEquipo() {
        val pecho = filterExercises(seed, tipo = WorkoutType.PECHO)
        assertTrue(pecho.isNotEmpty())
        assertTrue(pecho.all { it.tipo == WorkoutType.PECHO })

        val pechoMancuernas = filterExercises(seed, tipo = WorkoutType.PECHO, equipo = Equipment.MANCUERNAS)
        assertTrue(pechoMancuernas.isNotEmpty())
        assertTrue(pechoMancuernas.all { it.tipo == WorkoutType.PECHO && it.equipo == Equipment.MANCUERNAS })

        val combinado = filterExercises(seed, query = "press", tipo = WorkoutType.PECHO, equipo = Equipment.BARRA)
        assertTrue(combinado.any { it.nombre == "Press banca con barra" })
        assertTrue(combinado.none { it.equipo != Equipment.BARRA })
    }

    @Test
    fun sinCoincidenciasDevuelveVacio() {
        assertTrue(filterExercises(seed, query = "tzatziki imposible").isEmpty())
    }

    @Test
    fun validaNombreNuevo() {
        assertEquals(ExerciseSaveResult.NOMBRE_VACIO, validateExerciseName("   ", seed.map { it.nombre }))
        assertEquals(
            ExerciseSaveResult.DUPLICADO,
            validateExerciseName("press banca con barra", seed.map { it.nombre }),
        )
        assertEquals(
            ExerciseSaveResult.DUPLICADO,
            validateExerciseName("Press banca con BARRA", seed.map { it.nombre }),
        )
        assertEquals(
            ExerciseSaveResult.GUARDADO,
            validateExerciseName("Press inclinado inventado", seed.map { it.nombre }),
        )
    }

    @Test
    fun ordenaPrimeroLosDelTipoElegido() {
        val ordenados = sortLibraryForType(seed, WorkoutType.CARDIO)
        assertEquals(WorkoutType.CARDIO, ordenados.first().tipo)
        val primerNoCardio = ordenados.indexOfFirst { it.tipo != WorkoutType.CARDIO }
        assertTrue(ordenados.drop(primerNoCardio).none { it.tipo == WorkoutType.CARDIO })
    }

    @Test
    fun seleccionadosPorTipoRespetanOrdenEIgnoranHuerfanos() {
        val ejercicios = listOf(
            ExerciseEntity(id = 10, nombre = "A", tipo = WorkoutType.PECHO, musculoPrincipal = "P", equipo = Equipment.BARRA, unidades = AvailableUnits.AMBAS),
            ExerciseEntity(id = 11, nombre = "B", tipo = WorkoutType.PECHO, musculoPrincipal = "P", equipo = Equipment.BARRA, unidades = AvailableUnits.AMBAS),
            ExerciseEntity(id = 12, nombre = "C", tipo = WorkoutType.ESPALDA, musculoPrincipal = "E", equipo = Equipment.POLEA, unidades = AvailableUnits.AMBAS),
        )
        val seleccion = listOf(
            WorkoutType.PECHO to 11L,
            WorkoutType.PECHO to 999L,
            WorkoutType.ESPALDA to 12L,
            WorkoutType.PECHO to 10L,
        )
        val resultado = selectedExercisesForType(ejercicios, seleccion, WorkoutType.PECHO)
        assertEquals(listOf("B", "A"), resultado.map { it.nombre })
    }
}
