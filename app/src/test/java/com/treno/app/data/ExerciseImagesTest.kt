package com.treno.app.data

import com.treno.app.data.seed.ExerciseImages
import com.treno.app.data.seed.ExerciseSeed
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertNull
import org.junit.Test

class ExerciseImagesTest {
    @Test
    fun todosLosEjerciciosDelSeedTienenImagenGuia() {
        val sinImagen = ExerciseSeed.seedList().filter { ExerciseImages.imageFor(it.nombre) == null }
        assertNotNull(ExerciseImages)
        assert(sinImagen.isEmpty()) { "Sin imagen guía: ${sinImagen.map { it.nombre }}" }
    }

    @Test
    fun ejercicioPropioSinImagenDevuelveNull() {
        assertNull(ExerciseImages.imageFor("Ejercicio inventado propio"))
    }

    @Test
    fun imagenesDelSeedSonDistintasEntreSi() {
        val ids = ExerciseSeed.seedList().mapNotNull { ExerciseImages.imageFor(it.nombre) }
        assertNotEquals(0, ids.first())
        // Cada ejercicio del catálogo debe apuntar a un recurso propio.
        assert(ids.distinct().size == ExerciseSeed.seedList().size)
    }
}
