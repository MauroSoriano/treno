package com.treno.app.data

import com.treno.app.data.entity.ExerciseEntity
import com.treno.app.data.entity.SetEntryEntity
import com.treno.app.data.entity.TypeExerciseEntity
import com.treno.app.data.model.AvailableUnits
import com.treno.app.data.model.Equipment
import com.treno.app.data.model.WeightUnit
import com.treno.app.data.model.WorkoutType
import com.treno.app.data.session.estimatedOneRmKg
import com.treno.app.data.session.exercisesWithSets
import com.treno.app.data.session.formatElapsed
import com.treno.app.data.session.formatRest
import com.treno.app.data.session.formatVolume
import com.treno.app.data.session.formatWeight
import com.treno.app.data.session.isTimeBased
import com.treno.app.data.session.nextSetNumber
import com.treno.app.data.session.parseWeightInput
import com.treno.app.data.session.planSessionExercises
import com.treno.app.data.session.restRemainingSeconds
import com.treno.app.data.session.sessionVolumeKg
import com.treno.app.data.session.weightInputValue
import com.treno.app.data.session.workingSetCount
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class SessionRulesTest {
    private fun ex(id: Long, nombre: String, tipo: WorkoutType, orden: Int = 0) = ExerciseEntity(
        id = id,
        nombre = nombre,
        tipo = tipo,
        musculoPrincipal = tipo.label,
        equipo = Equipment.BARRA,
        unidades = AvailableUnits.AMBAS,
        orden = orden,
    )

    private fun set(
        id: Long,
        orden: Int = 0,
        pesoKg: Double? = 50.0,
        reps: Int? = 10,
        calentamiento: Boolean = false,
        completada: Boolean = true,
        numeroSerie: Int = 1,
    ) = SetEntryEntity(
        id = id,
        sessionId = 1,
        exerciseId = 1,
        nombreEjercicio = "Press banca",
        equipo = Equipment.BARRA,
        orden = orden,
        numeroSerie = numeroSerie,
        pesoKg = pesoKg,
        reps = reps,
        completada = completada,
        calentamiento = calentamiento,
    )

    @Test
    fun armaSesionConHabitualesEnOrdenYSinDuplicados() {
        val library = listOf(
            ex(1, "Press banca", WorkoutType.PECHO, 0),
            ex(2, "Aperturas", WorkoutType.PECHO, 1),
            ex(3, "Flexiones", WorkoutType.PECHO, 2),
            ex(4, "Curl barra", WorkoutType.BRAZOS, 0),
        )
        val seleccion = listOf(
            TypeExerciseEntity(WorkoutType.PECHO, 3, 0),
            TypeExerciseEntity(WorkoutType.PECHO, 1, 1),
            TypeExerciseEntity(WorkoutType.BRAZOS, 1, 0),
            TypeExerciseEntity(WorkoutType.BRAZOS, 4, 1),
        )
        val resultado = planSessionExercises(
            library,
            seleccion,
            listOf(WorkoutType.PECHO, WorkoutType.BRAZOS, WorkoutType.DESCANSO),
        )
        assertEquals(listOf("Flexiones", "Press banca", "Curl barra"), resultado.map { it.nombre })
    }

    @Test
    fun siUnTipoNoTieneSeleccionUsaLaBibliotecaDeEseTipo() {
        val library = listOf(
            ex(10, "Remo barra", WorkoutType.ESPALDA, 0),
            ex(11, "Dominadas", WorkoutType.ESPALDA, 1),
            ex(12, "Press banca", WorkoutType.PECHO, 0),
        )
        val resultado = planSessionExercises(library, emptyList(), listOf(WorkoutType.ESPALDA))
        assertEquals(listOf("Remo barra", "Dominadas"), resultado.map { it.nombre })
    }

    @Test
    fun recomendadosSeLimitanASeisEjerciciosEnUnaSolaSesion() {
        val library = (1L..10L).map { id -> ex(id, "Pierna $id", WorkoutType.PIERNAS, orden = id.toInt()) }
        val seleccion = library.mapIndexed { index, e -> TypeExerciseEntity(WorkoutType.PIERNAS, e.id, index) }
        val resultado = planSessionExercises(library, seleccion, listOf(WorkoutType.PIERNAS))
        assertEquals(6, resultado.size)
        assertEquals(listOf("Pierna 1", "Pierna 2", "Pierna 3", "Pierna 4", "Pierna 5", "Pierna 6"), resultado.map { it.nombre })
        // Sin selección de habituales también se limita (usa la biblioteca del tipo)
        assertEquals(6, planSessionExercises(library, emptyList(), listOf(WorkoutType.PIERNAS)).size)
    }

    @Test
    fun recomendadosSiguenElOrdenDeLosTiposYLuegoElPrimeroLlenaElMaximo() {
        val pecho = (1L..8L).map { id -> ex(id, "Pecho $id", WorkoutType.PECHO, orden = id.toInt()) }
        val brazos = (11L..18L).map { id -> ex(id, "Brazos ${id - 10}", WorkoutType.BRAZOS, orden = id.toInt()) }
        val library = brazos + pecho
        val seleccion = pecho.mapIndexed { i, e -> TypeExerciseEntity(WorkoutType.PECHO, e.id, i) } +
            brazos.mapIndexed { i, e -> TypeExerciseEntity(WorkoutType.BRAZOS, e.id, i) }
        // Sin reparto por cupos: primero Pecho (en orden canónico) hasta 6
        val resultado = planSessionExercises(
            library,
            seleccion,
            listOf(WorkoutType.PECHO, WorkoutType.BRAZOS),
        )
        assertEquals(6, resultado.size)
        assertEquals(
            listOf("Pecho 1", "Pecho 2", "Pecho 3", "Pecho 4", "Pecho 5", "Pecho 6"),
            resultado.map { it.nombre },
        )
        // Si un tipo tiene menos de 6, el siguiente completa la recomendación
        val pocosPecho = pecho.take(2)
        val mixto = planSessionExercises(
            pocosPecho + brazos,
            pocosPecho.mapIndexed { i, e -> TypeExerciseEntity(WorkoutType.PECHO, e.id, i) } +
                brazos.mapIndexed { i, e -> TypeExerciseEntity(WorkoutType.BRAZOS, e.id, i) },
            listOf(WorkoutType.PECHO, WorkoutType.BRAZOS),
        )
        assertEquals(
            listOf("Pecho 1", "Pecho 2", "Brazos 1", "Brazos 2", "Brazos 3", "Brazos 4"),
            mixto.map { it.nombre },
        )
    }

    @Test
    fun tiposSinEjerciciosNoQuitanCupoAlResto() {
        val library = (1L..8L).map { id -> ex(id, "Pierna $id", WorkoutType.PIERNAS, orden = id.toInt()) }
        val resultado = planSessionExercises(library, emptyList(), listOf(WorkoutType.PECHO, WorkoutType.PIERNAS))
        assertEquals(6, resultado.size)
        assertTrue(resultado.all { it.tipo == WorkoutType.PIERNAS })
    }

    @Test
    fun descansoOTiposVaciosNoGeneranEjercicios() {
        val library = listOf(ex(1, "Press banca", WorkoutType.PECHO))
        assertTrue(planSessionExercises(library, emptyList(), listOf(WorkoutType.DESCANSO)).isEmpty())
        assertTrue(planSessionExercises(library, emptyList(), emptyList()).isEmpty())
    }

    @Test
    fun volumenExcluyeCalentamientoEIncompletas() {
        val sets = listOf(
            set(id = 1, pesoKg = 60.0, reps = 10), // 600
            set(id = 2, pesoKg = 60.0, reps = 8), // 480
            set(id = 3, pesoKg = 40.0, reps = 10, calentamiento = true), // no cuenta
            set(id = 4, pesoKg = 50.0, reps = 10, completada = false), // no cuenta
            set(id = 5, pesoKg = null, reps = 12), // peso corporal: 0
        )
        assertEquals(1080.0, sessionVolumeKg(sets), 0.0001)
        assertEquals(3, workingSetCount(sets))
    }

    @Test
    fun epleySoloEntreUnoYDoceReps() {
        assertEquals(66.666, estimatedOneRmKg(50.0, 10)!!, 0.01)
        assertNull(estimatedOneRmKg(50.0, 0))
        assertNull(estimatedOneRmKg(50.0, 15))
        assertNull(estimatedOneRmKg(null, 10))
        assertNull(estimatedOneRmKg(0.0, 10))
    }

    @Test
    fun parseaPesoConComaOPuntoYConvierteLB_aKG() {
        assertEquals(60.0, parseWeightInput("60", WeightUnit.KG)!!, 0.0001)
        assertEquals(62.5, parseWeightInput("62,5", WeightUnit.KG)!!, 0.0001)
        assertEquals(62.5, parseWeightInput("62.5", WeightUnit.KG)!!, 0.0001)
        assertEquals(45.359237, parseWeightInput("100", WeightUnit.LB)!!, 0.000001)
        assertNull(parseWeightInput("", WeightUnit.KG))
        assertNull(parseWeightInput("abc", WeightUnit.KG))
        assertNull(parseWeightInput("-5", WeightUnit.KG))
    }

    @Test
    fun formateaPesoYVolumenEnLaUnidadElegida() {
        assertEquals("60", formatWeight(60.0, WeightUnit.KG))
        assertEquals("62,5", formatWeight(62.5, WeightUnit.KG))
        assertEquals("220,5", formatWeight(100.0, WeightUnit.LB))
        assertEquals("—", formatWeight(null, WeightUnit.KG))
        assertEquals("60", weightInputValue(60.0, WeightUnit.KG))
        assertEquals("", weightInputValue(null, WeightUnit.KG))
        assertEquals("1.240", formatVolume(1240.0, WeightUnit.KG))
    }

    @Test
    fun formatoDeTiempoYDescanso() {
        assertEquals("00:00", formatElapsed(0, 0))
        assertEquals("01:05", formatElapsed(0, 65_000))
        assertEquals("1:01:01", formatElapsed(0, 3_661_000))
        assertEquals("00:00", formatElapsed(100, 50))

        assertEquals(2, restRemainingSeconds(10_000, 8_500))
        assertEquals(0, restRemainingSeconds(10_000, 10_000))
        assertEquals(0, restRemainingSeconds(10_000, 11_000))
        assertEquals(0, restRemainingSeconds(null, 0))
        assertEquals("1:30", formatRest(90))
        assertEquals("0:05", formatRest(5))
    }

    @Test
    fun numeracionDeSeriesYConteoDeEjercicios() {
        assertEquals(1, nextSetNumber(emptyList()))
        assertEquals(4, nextSetNumber(listOf(set(1, numeroSerie = 1), set(2, numeroSerie = 3))))
        assertEquals(2, exercisesWithSets(listOf(set(1, orden = 0), set(2, orden = 0), set(3, orden = 2))))
    }

    @Test
    fun cardioYMovilidadSonPorTiempo() {
        assertTrue(WorkoutType.CARDIO.isTimeBased())
        assertTrue(WorkoutType.MOVILIDAD.isTimeBased())
        assertFalse(WorkoutType.PECHO.isTimeBased())
        assertFalse(WorkoutType.CORE.isTimeBased())
    }
}
