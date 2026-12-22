package com.treno.app.data

import com.treno.app.data.seed.ExerciseImages
import com.treno.app.data.seed.ExerciseSeed
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertNull
import org.junit.Test

class ExerciseImagesTest {
    @Test
    fun ejerciciosDelSeedConImagenTienenRecursoUnico() {
        val conImagen = ExerciseSeed.seedList().mapNotNull { ExerciseImages.imageFor(it.nombre) }
        assertNotNull(ExerciseImages)
        // El catálogo inicial tiene imagen guía; las ampliaciones usan el ícono de respaldo.
        assert(conImagen.size >= ExerciseSeed.LEGACY_COUNT) { "Imágenes=${conImagen.size}" }
        assert(conImagen.distinct().size == conImagen.size)
    }

    @Test
    fun ejercicioPropioSinImagenDevuelveNull() {
        assertNull(ExerciseImages.imageFor("Ejercicio inventado propio"))
    }

    @Test
    fun imagenesDelSeedSonDistintasEntreSi() {
        val ids = ExerciseSeed.seedList().mapNotNull { ExerciseImages.imageFor(it.nombre) }
        assertNotEquals(0, ids.first())
        // Cada ejercicio con imagen del catálogo apunta a un recurso propio.
        assert(ids.distinct().size == ids.size)
    }
}
