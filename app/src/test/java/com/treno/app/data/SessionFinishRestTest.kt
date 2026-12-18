package com.treno.app.data

import com.treno.app.data.backup.BackupCodec
import com.treno.app.data.backup.BackupData
import com.treno.app.data.entity.SessionEntity
import com.treno.app.data.entity.SessionExerciseEntity
import com.treno.app.data.entity.SetEntryEntity
import com.treno.app.data.model.Equipment
import com.treno.app.data.model.SensacionEntrenamiento
import com.treno.app.data.model.WorkoutType
import com.treno.app.data.progress.averageSessionMinutesOrFallback
import com.treno.app.data.progress.latestRatedSession
import com.treno.app.data.progress.recomendacionPorSensacion
import com.treno.app.data.progress.restOvertimeStats
import com.treno.app.data.progress.sessionRestOvertimeSeconds
import com.treno.app.data.session.restElapsedSeconds
import com.treno.app.data.session.restOvertimeSeconds
import java.time.LocalDate
import java.time.ZoneOffset
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class SessionFinishRestTest {
    private val utc = ZoneOffset.UTC
    private val base = LocalDate.parse("2026-12-14").atStartOfDay(utc).toInstant().toEpochMilli()

    private fun session(
        id: Long,
        dia: Int,
        minutos: Int = 45,
        terminada: Boolean = true,
        completada: Boolean = true,
        motivo: String = "",
        sensacion: SensacionEntrenamiento? = null,
    ): SessionEntity {
        val inicio = base + (dia - 1) * 86_400_000L + 10 * 3_600_000L
        return SessionEntity(
            id = id,
            inicioMillis = inicio,
            finMillis = if (terminada) inicio + minutos * 60_000L else null,
            tipo = WorkoutType.PIERNAS,
            tipos = listOf(WorkoutType.PIERNAS),
            completada = completada,
            motivoIncompleta = motivo,
            sensacion = sensacion,
        )
    }

    private fun set(id: Long, sessionId: Long, descansoExcedido: Int = 0, orden: Int = 0) = SetEntryEntity(
        id = id,
        sessionId = sessionId,
        nombreEjercicio = "Sentadilla",
        equipo = Equipment.BARRA,
        orden = orden,
        numeroSerie = id.toInt(),
        pesoKg = 60.0,
        reps = 10,
        descansoExcedidoSegundos = descansoExcedido,
    )

    @Test
    fun descansoAsciendeDesdeCeroYElExcesoSeCalculaSobreElObjetivo() {
        val inicio = 1_000_000L
        assertEquals(0, restElapsedSeconds(inicio, inicio))
        assertEquals(45, restElapsedSeconds(inicio, inicio + 45_000L))
        assertEquals(89, restElapsedSeconds(inicio, inicio + 89_999L))
        assertEquals(0, restElapsedSeconds(null, inicio + 50_000L))
        // Objetivo 90 s: antes o justo en el objetivo no hay exceso
        assertEquals(0, restOvertimeSeconds(inicio, 90, inicio + 60_000L))
        assertEquals(0, restOvertimeSeconds(inicio, 90, inicio + 90_000L))
        // Pasado el objetivo: segundos de más
        assertEquals(20, restOvertimeSeconds(inicio, 90, inicio + 110_000L))
        assertEquals(0, restOvertimeSeconds(null, 90, inicio + 500_000L))
    }

    @Test
    fun descansoExcedidoEntraEnEstadisticasDeSemanaEHistorial() {
        val sesiones = listOf(
            session(1, 1), // lunes de la semana de referencia
            session(2, 8), // lunes de la semana siguiente (fuera de la semana)
            session(3, 2, terminada = false), // activa: no cuenta
        )
        val sets = listOf(
            set(1, 1, descansoExcedido = 25, orden = 0),
            set(2, 1, descansoExcedido = 0, orden = 0),
            set(3, 1, descansoExcedido = 40, orden = 1),
            set(4, 2, descansoExcedido = 60, orden = 0),
            set(5, 3, descansoExcedido = 500, orden = 0),
        )
        val lunes = LocalDate.parse("2026-12-14").toEpochDay()
        val stats = restOvertimeStats(sets, sesiones, lunes, utc)
        assertEquals(65, stats.weekSeconds)
        assertEquals(125, stats.totalSeconds)
        assertEquals(3, stats.setsOver)
        assertEquals(2, stats.sessionsOver)

        // Sin excesos no hay nada marcado
        val sinExcesos = restOvertimeStats(listOf(set(9, 1, 0)), sesiones, lunes, utc)
        assertEquals(0, sinExcesos.totalSeconds)
        assertEquals(0, sinExcesos.weekSeconds)
        // Solo series de sesiones terminadas
        assertEquals(0, restOvertimeStats(listOf(set(9, 3, 60)), sesiones, lunes, utc).totalSeconds)

        assertEquals(65, sessionRestOvertimeSeconds(sets.filter { it.sessionId == 1L }))
    }

    @Test
    fun recomendacionYUltimaSesionValorada() {
        val recomendaciones = SensacionEntrenamiento.entries.map { recomendacionPorSensacion(it) }
        assertTrue(recomendaciones.all { it.isNotBlank() })
        assertEquals(SensacionEntrenamiento.entries.size, recomendaciones.distinct().size)

        val sesiones = listOf(
            session(1, 1, sensacion = SensacionEntrenamiento.EXCELENTE),
            session(2, 2, sensacion = SensacionEntrenamiento.MAL),
            session(3, 3, terminada = false, sensacion = SensacionEntrenamiento.FATAL),
            session(4, 4),
        )
        val ultima = latestRatedSession(sesiones)
        assertNotNull(ultima)
        assertEquals(2L, ultima!!.id)
        assertEquals(SensacionEntrenamiento.MAL, ultima.sensacion)
        assertNull(latestRatedSession(sesiones.filter { it.sensacion == null }))
    }

    @Test
    fun promedioParaAvisoDeSesionLarga() {
        // Sin historial: referencia de 90 minutos
        assertEquals(90, averageSessionMinutesOrFallback(emptyList()))
        // Con historial: media de sesiones terminadas (30 y 50 → 40); ignora la activa
        val sesiones = listOf(
            session(1, 1, minutos = 30),
            session(2, 2, minutos = 50),
            session(3, 3, minutos = 500, terminada = false),
        )
        assertEquals(40, averageSessionMinutesOrFallback(sesiones))
        // Un promedio absurdamente bajo se limita a 10 minutos
        assertEquals(10, averageSessionMinutesOrFallback(listOf(session(1, 1, minutos = 3))))
    }

    @Test
    fun backupConservaSesionIncompletaSensacionYDescansos() {
        val data = BackupData(
            sessions = listOf(
                session(
                    id = 1, dia = 1, terminada = true, completada = false,
                    motivo = "Falta de tiempo", sensacion = SensacionEntrenamiento.MEDIO,
                )
            ),
            sessionExercises = listOf(
                SessionExerciseEntity(
                    id = 10, sessionId = 1, orden = 0, nombre = "Sentadilla",
                    tipo = WorkoutType.PIERNAS, equipo = Equipment.BARRA,
                    descansoSegundos = 120, descansoInicioMillis = 123456789L,
                )
            ),
            sets = listOf(set(11, 1, descansoExcedido = 33)),
        )
        val decodificado = BackupCodec.decode(BackupCodec.encode(data))!!
        assertEquals(data.sessions, decodificado.sessions)
        assertEquals(data.sessionExercises, decodificado.sessionExercises)
        assertEquals(data.sets, decodificado.sets)
        val sesion = decodificado.sessions.single()
        assertEquals(false, sesion.completada)
        assertEquals("Falta de tiempo", sesion.motivoIncompleta)
        assertEquals(SensacionEntrenamiento.MEDIO, sesion.sensacion)
        assertEquals(33, decodificado.sets.single().descansoExcedidoSegundos)
        assertEquals(123456789L, decodificado.sessionExercises.single().descansoInicioMillis)
    }
}
