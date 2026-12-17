package com.treno.app.data

import com.treno.app.data.model.Pillar
import com.treno.app.data.model.WorkoutType
import com.treno.app.data.model.pillar
import com.treno.app.data.progress.pillarGuide
import com.treno.app.data.progress.workoutTypesForPillar
import com.treno.app.data.seed.ExerciseSeed
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class PillarGuideTest {
    @Test
    fun cadaTipoDeEntrenamientoPerteneceASuPilar() {
        val fuerza = workoutTypesForPillar(Pillar.FUERZA)
        val cardio = workoutTypesForPillar(Pillar.CARDIO)
        val enfoque = workoutTypesForPillar(Pillar.ENFOQUE)

        assertEquals(
            listOf(
                WorkoutType.PECHO,
                WorkoutType.ESPALDA,
                WorkoutType.PIERNAS,
                WorkoutType.HOMBROS,
                WorkoutType.BRAZOS,
                WorkoutType.CUERPO_COMPLETO,
            ),
            fuerza,
        )
        assertEquals(listOf(WorkoutType.CARDIO), cardio)
        assertEquals(listOf(WorkoutType.CORE, WorkoutType.MOVILIDAD), enfoque)

        // Todos los tipos activos están en un único pilar; Descanso no entra en ninguno
        val todos = fuerza + cardio + enfoque
        assertEquals(WorkoutType.entries.count { it != WorkoutType.DESCANSO }, todos.size)
        assertFalse(WorkoutType.DESCANSO in todos)
        todos.forEach { tipo ->
            val guia = pillarGuide(tipo.pillar())
            assertTrue("${tipo.name} falta en la guía de ${guia.title}", tipo in guia.types)
        }
    }

    @Test
    fun lasGuiasExplicanComoSubirDeNivelYRecomiendanEjerciciosExistentes() {
        val nombresDelSeed = ExerciseSeed.seedList().map { it.nombre }.toSet()
        Pillar.entries.forEach { pillar ->
            val guia = pillarGuide(pillar)
            assertEquals(pillar, guia.pillar)
            assertTrue(guia.intro.isNotBlank())
            // Reglas de XP concretas (al menos 3 por pilar)
            assertTrue("${pillar.name} sin reglas de XP", guia.xpRules.size >= 3)
            guia.xpRules.forEach { assertTrue(it.isNotBlank()) }
            // Tipos y ejemplos
            assertTrue(guia.types.isNotEmpty())
            assertTrue(guia.exampleExercises.isNotEmpty())
            // Recomendaciones con ejercicios concretos
            assertTrue("${pillar.name} sin recomendaciones", guia.tips.size >= 3)
            guia.tips.forEach { tip ->
                assertTrue(tip.title.isNotBlank())
                assertTrue(tip.detail.isNotBlank())
                assertTrue("${tip.title} sin ejercicios", tip.exercises.isNotEmpty())
                tip.exercises.forEach { nombre ->
                    assertTrue(
                        "El ejercicio recomendado «$nombre» no existe en el catálogo inicial",
                        nombre in nombresDelSeed,
                    )
                }
            }
            // Los ejemplos de cada pilar también existen en la biblioteca
            guia.exampleExercises.forEach { nombre ->
                assertTrue("Ejemplo desconocido «$nombre»", nombre in nombresDelSeed)
            }
        }
    }

    @Test
    fun lasReglasDeXpDeLasGuiasCoincidenConLasReglasReales() {
        val fuerza = pillarGuide(Pillar.FUERZA).xpRules.joinToString(" ")
        assertTrue(fuerza.contains("10 XP"))
        assertTrue(fuerza.contains("32 XP"))
        val cardio = pillarGuide(Pillar.CARDIO).xpRules.joinToString(" ")
        assertTrue(cardio.contains("5 XP por minuto"))
        val enfoque = pillarGuide(Pillar.ENFOQUE).xpRules.joinToString(" ")
        assertTrue(enfoque.contains("8 XP por minuto"))
        assertTrue(enfoque.contains("core", ignoreCase = true))
    }
}
