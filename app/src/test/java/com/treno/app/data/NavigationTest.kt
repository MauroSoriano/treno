package com.treno.app.data

import com.treno.app.ui.navigation.ProgresoSeccion
import com.treno.app.ui.navigation.TrenoDestination
import com.treno.app.ui.navigation.contieneRuta
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class NavigationTest {
    @Test
    fun nutricionAgrupaDiarioYSubrutas() {
        assertTrue(TrenoDestination.Nutricion.contieneRuta("nutricion"))
        assertTrue(TrenoDestination.Nutricion.contieneRuta("nutricion/plan"))
        assertTrue(TrenoDestination.Nutricion.contieneRuta("nutricion/recetario"))
        assertTrue(TrenoDestination.Nutricion.contieneRuta("nutricion/compra"))
        assertTrue(TrenoDestination.Nutricion.contieneRuta("nutricion/recordatorios"))
        assertFalse(TrenoDestination.Nutricion.contieneRuta("plan"))
        assertFalse(TrenoDestination.Nutricion.contieneRuta(null))
        // Las demás pestañas no capturan subrutas ajenas
        assertTrue(TrenoDestination.Inicio.contieneRuta("inicio"))
        assertFalse(TrenoDestination.Inicio.contieneRuta("inicio/otra"))
        assertTrue(TrenoDestination.Progreso.contieneRuta("progreso"))
        assertFalse(TrenoDestination.Plan.contieneRuta("nutricion/plan"))
    }

    @Test
    fun subpestanasDeProgresoTienenElOrdenPedido() {
        assertEquals(
            listOf("Resumen", "Fuerza", "Cardio", "Cuerpo", "Historial"),
            ProgresoSeccion.entries.map { it.label },
        )
    }
}
