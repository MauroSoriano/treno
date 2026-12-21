package com.treno.app.data

import com.treno.app.data.entity.FoodItemEntity
import com.treno.app.data.model.FuenteAlimento
import com.treno.app.data.nutrition.normalizarAlimento
import com.treno.app.data.nutrition.sugerenciasRegistroRapido
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class S3RulesTest {
    private fun food(
        id: Long,
        nombre: String,
        favorito: Boolean = false,
        usos: Int = 0,
        ultimoUso: Long? = null,
    ) = FoodItemEntity(
        id = id,
        nombre = nombre,
        nombreNormalizado = normalizarAlimento(nombre),
        fuente = FuenteAlimento.LOCAL,
        kcal100 = 100.0,
        esFavorito = favorito,
        vecesUsado = usos,
        ultimoUsoMillis = ultimoUso,
        actualizadoMillis = 1L,
    )

    @Test
    fun registroRapidoPoneFavoritosPrimeroYLoDeAyer() {
        val foods = listOf(
            food(1, "Avena"),
            food(2, "Arepa", favorito = true, usos = 2, ultimoUso = 100L),
            food(3, "Huevo", favorito = true, usos = 5, ultimoUso = 200L),
            food(4, "Arroz"),
            food(5, "Pollo"),
        )
        val sugerencias = sugerenciasRegistroRapido(foods, idsAyer = listOf(4L, 5L, 4L, 999L, 0L), limit = 3)
        // Favoritos primero, ordenados por uso
        assertEquals(listOf("Huevo", "Arepa"), sugerencias.favoritos.map { it.nombre })
        // Lo de ayer respeta el orden recibido (más reciente primero), sin duplicados ni ids inexistentes
        assertEquals(listOf("Arroz", "Pollo"), sugerencias.loDeAyer.map { it.nombre })
        assertTrue(sugerencias.hayAlgo)

        val sinFavoritos = sugerenciasRegistroRapido(foods.filter { !it.esFavorito }, emptyList(), limit = 3)
        assertTrue(sinFavoritos.favoritos.isEmpty())
        assertTrue(sinFavoritos.loDeAyer.isEmpty())
        assertFalse(sinFavoritos.hayAlgo)
    }

    @Test
    fun registroRapidoRespetaElTopeDeSugerencias() {
        val foods = (1L..10L).map { food(it, "Alimento $it", favorito = it <= 8) }
        val sugerencias = sugerenciasRegistroRapido(foods, (1L..10L).toList(), limit = 4)
        assertEquals(4, sugerencias.favoritos.size)
        assertEquals(4, sugerencias.loDeAyer.size)
        assertEquals(listOf(1L, 2L, 3L, 4L), sugerencias.loDeAyer.map { it.id })
    }
}
