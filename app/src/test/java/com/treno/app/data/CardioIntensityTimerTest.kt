package com.treno.app.data

import com.treno.app.data.backup.BackupCodec
import com.treno.app.data.backup.BackupData
import com.treno.app.data.entity.SessionEntity
import com.treno.app.data.entity.SessionExerciseEntity
import com.treno.app.data.entity.SetEntryEntity
import com.treno.app.data.model.Equipment
import com.treno.app.data.model.IntensidadCardio
import com.treno.app.data.model.TipoRegistro
import com.treno.app.data.model.WorkoutType
import com.treno.app.data.progress.exerciseRecords
import com.treno.app.data.progress.newPrsForSession
import com.treno.app.data.progress.pillarXpForSets
import com.treno.app.data.progress.xpForWorkingSet
import com.treno.app.data.session.duracionSegundosEfectivos
import com.treno.app.data.session.formatCronometro
import com.treno.app.data.session.formatDuracion
import com.treno.app.data.session.resumenTimeBased
import java.time.LocalDate
import java.time.ZoneOffset
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class CardioIntensityTimerTest {
    private val utc = ZoneOffset.UTC
    private val base = LocalDate.parse("2026-12-14").atStartOfDay(utc).toInstant().toEpochMilli()

    private fun session(id: Long, dia: Int, tipo: WorkoutType = WorkoutType.CARDIO) = SessionEntity(
        id = id,
        inicioMillis = base + (dia - 1) * 86_400_000L + 10 * 3_600_000L,
        finMillis = base + (dia - 1) * 86_400_000L + 11 * 3_600_000L,
        tipo = tipo,
        tipos = listOf(tipo),
    )

    private fun snap(
        sessionId: Long,
        orden: Int,
        nombre: String,
        tipo: WorkoutType,
        registro: TipoRegistro = TipoRegistro.TIEMPO,
    ) = SessionExerciseEntity(
        id = sessionId * 100 + orden,
        sessionId = sessionId,
        orden = orden,
        nombre = nombre,
        tipo = tipo,
        equipo = Equipment.CINTA,
        tipoRegistro = registro,
    )

    private fun set(
        id: Long,
        sessionId: Long,
        orden: Int,
        nombre: String,
        reps: Int? = null,
        pesoKg: Double? = null,
        duracionSegundos: Int? = null,
        intensidad: IntensidadCardio? = null,
    ) = SetEntryEntity(
        id = id,
        sessionId = sessionId,
        nombreEjercicio = nombre,
        equipo = Equipment.CINTA,
        orden = orden,
        numeroSerie = id.toInt(),
        pesoKg = pesoKg,
        reps = reps,
        intensidad = intensidad,
        duracionSegundos = duracionSegundos,
    )

    @Test
    fun duracionYIntensidadSeFormateanParaListasEHistorial() {
        // Tramo de cardio con intensidad y segundos exactos
        val tramo = set(1, 1, 0, "Cinta de correr", reps = 2, duracionSegundos = 95, intensidad = IntensidadCardio.INTENSA)
        assertEquals(95, tramo.duracionSegundosEfectivos())
        assertEquals("1:35 min · Intensa", tramo.resumenTimeBased())

        // Serie antigua (solo minutos en reps, sin duración ni intensidad)
        val antigua = set(2, 1, 0, "Cinta de correr", reps = 20)
        assertEquals(1200, antigua.duracionSegundosEfectivos())
        assertEquals("20 min", antigua.resumenTimeBased())

        // Plancha registrada con cronómetro
        val plancha = set(3, 1, 1, "Plancha", reps = 2, duracionSegundos = 95)
        assertEquals("1:35 min", plancha.resumenTimeBased())

        assertEquals("25 min", formatDuracion(1500))
        assertEquals("1:35 min", formatDuracion(95))
        assertEquals("45 s", formatDuracion(45))
        assertEquals("1:02:05", formatDuracion(3725))
        assertEquals("00:00", formatCronometro(0))
        assertEquals("01:35", formatCronometro(95))
        assertEquals("1:01:01", formatCronometro(3661))
    }

    @Test
    fun xpDeSeriesPorTiempoUsaLaDuracionExactaEnSegundos() {
        // 90 s de cardio = 1,5 min × 5 XP/min = 7,5 → 8 XP (aunque reps valga 2 minutos legados)
        assertEquals(8, xpForWorkingSet(WorkoutType.CARDIO, null, 2, timeBased = true, duracionSegundos = 90))
        // 95 s de plancha = 1,58 min × 8 XP/min ≈ 12,7 → 13 XP de Enfoque
        assertEquals(13, xpForWorkingSet(WorkoutType.CORE, null, 2, timeBased = true, duracionSegundos = 95))
        // Sin duración exacta se mantiene el cálculo por minutos (compatibilidad)
        assertEquals(10, xpForWorkingSet(WorkoutType.CARDIO, null, 2, timeBased = true))

        val sets = listOf(
            set(1, 1, 0, "Cinta de correr", reps = 2, duracionSegundos = 90, intensidad = IntensidadCardio.SUAVE),
            set(2, 1, 1, "Cinta de correr", reps = 2, duracionSegundos = 90, intensidad = IntensidadCardio.INTENSA),
        )
        val xp = pillarXpForSets(
            sets,
            listOf(snap(1, 0, "Cinta de correr", WorkoutType.CARDIO), snap(1, 1, "Cinta de correr", WorkoutType.CARDIO)),
            listOf(session(1, 1)),
        )
        assertEquals(16, xp.cardio)
    }

    @Test
    fun recordsYPrsComparanSegundosExactos() {
        val snaps = listOf(
            snap(1, 0, "Cinta de correr", WorkoutType.CARDIO),
            snap(2, 0, "Cinta de correr", WorkoutType.CARDIO),
            snap(2, 1, "Plancha", WorkoutType.CORE),
        )
        val sets = listOf(
            set(1, 1, 0, "Cinta de correr", reps = 2, duracionSegundos = 90, intensidad = IntensidadCardio.MODERADA),
            set(2, 2, 0, "Cinta de correr", reps = 2, duracionSegundos = 95, intensidad = IntensidadCardio.INTENSA),
            set(3, 2, 1, "Plancha", reps = 1, duracionSegundos = 75),
        )
        val sesiones = listOf(session(1, 1), session(2, 2))

        val cinta = exerciseRecords(sets, snaps, sesiones).first { it.nombre == "Cinta de correr" }
        assertTrue(cinta.timeBased)
        assertEquals(95, cinta.bestSeconds)
        assertEquals(2, cinta.bestMinutes)
        assertEquals("1:35 min", formatDuracion(cinta.bestSeconds!!))
        val plancha = exerciseRecords(sets, snaps, sesiones).first { it.nombre == "Plancha" }
        assertEquals(75, plancha.bestSeconds)
        assertEquals("1:15 min", formatDuracion(plancha.bestSeconds!!))

        val prs = newPrsForSession(sets, snaps, sesiones, sessionId = 2)
        val prCinta = prs.first { it.nombre == "Cinta de correr" }
        assertEquals(95, prCinta.duracionSegundos)
        assertEquals(2, prCinta.minutos)
        // Plancha: primera vez que se hace → no es nuevo récord
        assertTrue(prs.none { it.nombre == "Plancha" })

        // Sesión 3: mismo tiempo exacto (95 s) que la mejor anterior → no hay nuevo récord; 96 s sí
        val snaps3 = snaps + snap(3, 0, "Cinta de correr", WorkoutType.CARDIO)
        val sesiones3 = sesiones + session(3, 3)
        val igual = sets + set(4, 3, 0, "Cinta de correr", reps = 2, duracionSegundos = 95)
        assertTrue(newPrsForSession(igual, snaps3, sesiones3, sessionId = 3).none { it.nombre == "Cinta de correr" })
        val mejor = sets + set(5, 3, 0, "Cinta de correr", reps = 2, duracionSegundos = 96)
        assertEquals(96, newPrsForSession(mejor, snaps3, sesiones3, sessionId = 3).first { it.nombre == "Cinta de correr" }.duracionSegundos)
    }

    @Test
    fun backupConservaIntensidadYDuracionEnSegundos() {
        val data = BackupData(
            sets = listOf(
                set(1, 1, 0, "Cinta de correr", reps = 2, duracionSegundos = 95, intensidad = IntensidadCardio.INTENSA),
                set(2, 1, 1, "Plancha", reps = 2, duracionSegundos = 95),
                set(3, 1, 2, "Sentadilla", reps = 10, pesoKg = 60.0),
            ),
        )
        val decodificado = BackupCodec.decode(BackupCodec.encode(data))!!
        assertEquals(data.sets, decodificado.sets)
        assertEquals(IntensidadCardio.INTENSA, decodificado.sets[0].intensidad)
        assertEquals(95, decodificado.sets[0].duracionSegundos)
        assertEquals(null, decodificado.sets[1].intensidad)
        assertEquals(null, decodificado.sets[2].duracionSegundos)
    }
}
