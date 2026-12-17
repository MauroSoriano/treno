package com.treno.app.data

import com.treno.app.data.entity.SessionEntity
import com.treno.app.data.entity.SessionExerciseEntity
import com.treno.app.data.entity.SetEntryEntity
import com.treno.app.data.model.Equipment
import com.treno.app.data.model.WorkoutType
import com.treno.app.data.progress.newPrsForSession
import com.treno.app.data.progress.sessionEffortSeries
import com.treno.app.data.progress.volumeByWorkoutType
import java.time.LocalDate
import java.time.ZoneOffset
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ProgressExtrasTest {
    private val utc = ZoneOffset.UTC
    private val base = LocalDate.parse("2026-12-14").atStartOfDay(utc).toInstant().toEpochMilli()

    private fun session(
        id: Long,
        dia: Int,
        tipo: WorkoutType = WorkoutType.PIERNAS,
        terminada: Boolean = true,
    ) = SessionEntity(
        id = id,
        inicioMillis = base + (dia - 1) * 86_400_000L + 10 * 3_600_000L,
        finMillis = if (terminada) base + (dia - 1) * 86_400_000L + 11 * 3_600_000L else null,
        tipo = tipo,
        tipos = listOf(tipo),
        completada = terminada,
    )

    private fun ejercicio(
        sessionId: Long,
        orden: Int,
        tipo: WorkoutType,
        nombre: String = "Ejercicio $orden",
    ) = SessionExerciseEntity(
        id = sessionId * 100 + orden,
        sessionId = sessionId,
        orden = orden,
        nombre = nombre,
        tipo = tipo,
        equipo = Equipment.BARRA,
    )

    private fun serie(
        id: Long,
        sessionId: Long,
        orden: Int = 0,
        pesoKg: Double? = 60.0,
        reps: Int? = 10,
        calentamiento: Boolean = false,
        completada: Boolean = true,
        nombre: String = "Ejercicio $orden",
    ) = SetEntryEntity(
        id = id,
        sessionId = sessionId,
        exerciseId = null,
        nombreEjercicio = nombre,
        equipo = Equipment.BARRA,
        orden = orden,
        numeroSerie = id.toInt(),
        pesoKg = pesoKg,
        reps = reps,
        completada = completada,
        calentamiento = calentamiento,
    )

    @Test
    fun volumenPorTipoSoloCuentaTrabajoDeSesionesTerminadas() {
        val sesiones = listOf(
            session(1, 1, WorkoutType.PIERNAS),
            session(2, 2, WorkoutType.PECHO),
            session(3, 3, WorkoutType.PIERNAS, terminada = false),
        )
        val ejercicios = listOf(
            ejercicio(1, 0, WorkoutType.PIERNAS),
            ejercicio(1, 1, WorkoutType.PIERNAS),
            ejercicio(2, 0, WorkoutType.PECHO),
            ejercicio(2, 1, WorkoutType.PECHO),
            ejercicio(3, 0, WorkoutType.PIERNAS),
        )
        val sets = listOf(
            serie(1, 1, 0, 100.0, 10), // 1.000 PIERNAS
            serie(2, 1, 0, 60.0, 10, calentamiento = true), // fuera
            serie(3, 1, 1, 60.0, 10), // 600 PIERNAS
            serie(4, 2, 0, 80.0, 10), // 800 PECHO
            serie(5, 2, 1, null, 12), // peso corporal: 0 pero cuenta serie
            serie(6, 3, 0, 200.0, 10), // sesión activa: fuera
        )
        val resultado = volumeByWorkoutType(sets, ejercicios, sesiones)
        assertEquals(listOf(WorkoutType.PIERNAS, WorkoutType.PECHO), resultado.map { it.tipo })
        assertEquals(1_600.0, resultado[0].volumeKg, 0.0001)
        assertEquals(2, resultado[0].sets)
        assertEquals(800.0, resultado[1].volumeKg, 0.0001)
        assertEquals(2, resultado[1].sets)

        // Sin snapshot usa el tipo de la sesión
        assertEquals(1_000.0, volumeByWorkoutType(listOf(serie(1, 1, 0, 100.0, 10)), emptyList(), sesiones).single().volumeKg, 0.0001)
        assertTrue(volumeByWorkoutType(emptyList(), emptyList(), sesiones).isEmpty())
    }

    @Test
    fun esfuerzoPorSesionExcluyeCalentamientosYActivas() {
        val sesiones = listOf(
            session(1, 1),
            session(2, 2),
            session(3, 3, terminada = false),
        )
        val sets = listOf(
            serie(1, 1, 0, 100.0, 10), // 1000
            serie(2, 1, 0, 50.0, 10, calentamiento = true), // fuera
            serie(3, 1, 1, 60.0, 12), // 720
            serie(4, 2, 0, 70.0, 8), // 560
            serie(5, 3, 0, 90.0, 10), // activa: fuera
        )
        val serie = sessionEffortSeries(sets, sesiones, limit = 10, zone = utc)
        assertEquals(2, serie.size)
        assertEquals(LocalDate.parse("2026-12-14").toEpochDay(), serie[0].fecha)
        assertEquals(2, serie[0].series)
        assertEquals(22, serie[0].reps)
        assertEquals(1_720.0, serie[0].volumeKg, 0.0001)
        assertEquals(1, serie[1].series)
        assertEquals(8, serie[1].reps)
        assertEquals(560.0, serie[1].volumeKg, 0.0001)

        // limit toma las últimas N sesiones (de la más antigua a la más reciente)
        val ultima = sessionEffortSeries(sets, sesiones, limit = 1, zone = utc)
        assertEquals(1, ultima.size)
        assertEquals(LocalDate.parse("2026-12-15").toEpochDay(), ultima[0].fecha)
        assertEquals(2L, ultima[0].sessionId)
    }

    @Test
    fun nuevosRecordsFrenteASesionesAnteriores() {
        val sesiones = listOf(
            session(1, 1, WorkoutType.PECHO),
            session(2, 2, WorkoutType.PECHO),
            session(3, 3, WorkoutType.PECHO),
            session(4, 4, WorkoutType.PECHO, terminada = false),
        )
        val ejercicios = listOf(
            ejercicio(1, 0, WorkoutType.PECHO, "Press banca"),
            ejercicio(1, 1, WorkoutType.CARDIO, "Cinta"),
            ejercicio(2, 0, WorkoutType.PECHO, "Press banca"),
            ejercicio(2, 1, WorkoutType.PECHO, "Sentadilla"),
            ejercicio(2, 2, WorkoutType.CARDIO, "Cinta"),
            ejercicio(3, 0, WorkoutType.PECHO, "Press banca"),
            ejercicio(3, 1, WorkoutType.CARDIO, "Cinta"),
            ejercicio(4, 0, WorkoutType.PECHO, "Press banca"),
        )
        val sets = listOf(
            // Sesión 1: Press 80 kg×10, Cinta 20 min
            serie(1, 1, 0, 80.0, 10, nombre = "Press banca"),
            serie(2, 1, 1, null, 20, nombre = "Cinta"),
            // Sesión 2: Press 90 kg×8 y 85×10 (supera 80), Cinta 25 min (supera 20), Sentadilla 100×5 (primera vez, no es "nuevo")
            serie(3, 2, 0, 90.0, 8, nombre = "Press banca"),
            serie(4, 2, 0, 85.0, 10, nombre = "Press banca"),
            serie(5, 2, 1, 100.0, 5, nombre = "Sentadilla"),
            serie(6, 2, 2, null, 25, nombre = "Cinta"),
            // Sesión activa: no cuenta
            serie(7, 4, 0, 200.0, 5, nombre = "Press banca"),
        )

        val prsSesion2 = newPrsForSession(sets, ejercicios, sesiones, sessionId = 2)
        assertEquals(listOf("Cinta", "Press banca"), prsSesion2.map { it.nombre })
        val cinta = prsSesion2.first { it.nombre == "Cinta" }
        assertEquals(25, cinta.minutos)
        val press = prsSesion2.first { it.nombre == "Press banca" }
        assertEquals(90.0, press.pesoKg!!, 0.0001)
        assertEquals(8, press.reps)
        // La primera sesión (sin histórico anterior) no genera avisos
        assertTrue(newPrsForSession(sets, ejercicios, sesiones, sessionId = 1).isEmpty())

        // Sesión 3: mismo peso máximo (90) con más reps y mismos minutos → no es nuevo récord
        val sets3 = sets + listOf(
            serie(8, 3, 0, 90.0, 12, nombre = "Press banca"),
            serie(9, 3, 1, null, 25, nombre = "Cinta"),
        )
        assertTrue(newPrsForSession(sets3, ejercicios, sesiones, sessionId = 3).isEmpty())
        // Sesión activa o inexistente: nada
        assertTrue(newPrsForSession(sets, ejercicios, sesiones, sessionId = 4).isEmpty())
        assertTrue(newPrsForSession(sets, ejercicios, sesiones, sessionId = 999).isEmpty())
    }
}
