package com.treno.app.data

import com.treno.app.data.entity.SessionEntity
import com.treno.app.data.entity.SessionExerciseEntity
import com.treno.app.data.entity.SetEntryEntity
import com.treno.app.data.model.Equipment
import com.treno.app.data.model.Pillar
import com.treno.app.data.model.WeightUnit
import com.treno.app.data.model.WorkoutType
import com.treno.app.data.progress.PillarXp
import com.treno.app.data.progress.epochDayOfMillis
import com.treno.app.data.progress.exerciseRecords
import com.treno.app.data.progress.formatShortDate
import com.treno.app.data.progress.formatTime
import com.treno.app.data.progress.greetingForHour
import com.treno.app.data.progress.pillarLevel
import com.treno.app.data.progress.pillarXpForSets
import com.treno.app.data.progress.recentDateLabel
import com.treno.app.data.progress.recentSessions
import com.treno.app.data.progress.totalVolumeKg
import com.treno.app.data.progress.volumeStatParts
import com.treno.app.data.progress.weekVolumeKg
import com.treno.app.data.progress.weeklyStreak
import com.treno.app.data.progress.weeklyVolumeSeries
import com.treno.app.data.progress.xpForWorkingSet
import java.time.LocalDate
import java.time.LocalTime
import java.time.ZoneId
import java.time.ZoneOffset
import java.util.Locale
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ProgressRulesTest {
    private val utc: ZoneId = ZoneOffset.UTC
    private val es: Locale = Locale.forLanguageTag("es-ES")

    private fun millisOf(fecha: String): Long =
        LocalDate.parse(fecha).atStartOfDay(utc).toInstant().toEpochMilli()

    private fun session(
        id: Long,
        fecha: String = "2026-12-17",
        tipo: WorkoutType = WorkoutType.PIERNAS,
        terminada: Boolean = true,
    ) = SessionEntity(
        id = id,
        inicioMillis = millisOf(fecha) + 10 * 60 * 60 * 1000,
        finMillis = if (terminada) millisOf(fecha) + 11 * 60 * 60 * 1000 else null,
        tipo = tipo,
        tipos = listOf(tipo),
        completada = terminada,
    )

    private fun set(
        id: Long,
        sessionId: Long = 1,
        orden: Int = 0,
        pesoKg: Double? = 60.0,
        reps: Int? = 10,
        calentamiento: Boolean = false,
        completada: Boolean = true,
    ) = SetEntryEntity(
        id = id,
        sessionId = sessionId,
        exerciseId = 1,
        nombreEjercicio = "Sentadilla",
        equipo = Equipment.BARRA,
        orden = orden,
        numeroSerie = id.toInt(),
        pesoKg = pesoKg,
        reps = reps,
        completada = completada,
        calentamiento = calentamiento,
    )

    private fun sessionExercise(
        sessionId: Long = 1,
        orden: Int = 0,
        tipo: WorkoutType = WorkoutType.PIERNAS,
    ) = SessionExerciseEntity(
        id = sessionId * 10 + orden,
        sessionId = sessionId,
        orden = orden,
        nombre = "Ejercicio",
        tipo = tipo,
        equipo = Equipment.BARRA,
    )

    // ---- XP ----

    @Test
    fun xpDeFuerzaSumaBasePesoYRepsConTope() {
        // 60 kg × 10: 10 base + 6 (60/10) + 10 reps = 26
        assertEquals(26, xpForWorkingSet(WorkoutType.PIERNAS, 60.0, 10))
        // 200 kg × 15: topes de +10 por peso y +12 por reps → 32
        assertEquals(32, xpForWorkingSet(WorkoutType.PECHO, 200.0, 15))
        // Peso corporal: 10 + 0 + reps
        assertEquals(22, xpForWorkingSet(WorkoutType.ESPALDA, null, 15))
        // Series inválidas no dan XP
        assertEquals(0, xpForWorkingSet(WorkoutType.PIERNAS, 60.0, 0))
        assertEquals(0, xpForWorkingSet(WorkoutType.PIERNAS, 60.0, null))
    }

    @Test
    fun xpDeCardioYEnfoquePorMinuto() {
        assertEquals(5 * 20, xpForWorkingSet(WorkoutType.CARDIO, null, 20))
        assertEquals(8 * 15, xpForWorkingSet(WorkoutType.MOVILIDAD, null, 15))
        assertEquals(10 + 12, xpForWorkingSet(WorkoutType.CORE, null, 20))
    }

    @Test
    fun dosSesionesExigentesNoSubenAlNivel2() {
        // Incluso dos sesiones muy exigentes (21 series de 60 kg × 10 = 26 XP) → 1.092 XP < 1.500
        val dosSesiones = 2 * 21 * xpForWorkingSet(WorkoutType.PIERNAS, 60.0, 10)
        assertTrue(dosSesiones < 1_500)
        assertEquals(1, pillarLevel(dosSesiones).level)
        // 15 series de ~26 XP durante 4 sesiones (unas semanas) sí alcanzan el nivel 2
        val cuatroSesiones = 4 * 15 * 26
        assertEquals(1_560, cuatroSesiones)
        assertEquals(2, pillarLevel(cuatroSesiones).level)
    }

    @Test
    fun pillarXpIgnoraCalentamientosIncompletasYSesionActiva() {
        val sets = listOf(
            set(1, orden = 0, pesoKg = 60.0, reps = 10), // fuerza 26
            set(2, orden = 0, pesoKg = 40.0, reps = 10, calentamiento = true), // 0
            set(3, orden = 1, pesoKg = 60.0, reps = 10, completada = false), // 0
            set(4, orden = 2, pesoKg = null, reps = 20), // cardio 100
            set(5, orden = 3, pesoKg = null, reps = 10), // enfoque 80
            set(6, sessionId = 2, orden = 0, pesoKg = 100.0, reps = 5), // sesión activa → no cuenta
        )
        val ejercicios = listOf(
            sessionExercise(1, 0, WorkoutType.PIERNAS),
            sessionExercise(1, 1, WorkoutType.PIERNAS),
            sessionExercise(1, 2, WorkoutType.CARDIO),
            sessionExercise(1, 3, WorkoutType.MOVILIDAD),
            sessionExercise(2, 0, WorkoutType.PECHO),
        )
        val sesiones = listOf(
            session(1, terminada = true),
            session(2, terminada = false),
        )
        val xp = pillarXpForSets(sets, ejercicios, sesiones)
        assertEquals(26, xp.fuerza)
        assertEquals(100, xp.cardio)
        assertEquals(80, xp.enfoque)
        assertEquals(206, xp.total)
    }

    @Test
    fun coreVaAlPilarEnfoque() {
        val xp = pillarXpForSets(
            sets = listOf(set(1, pesoKg = null, reps = 15)),
            sessionExercises = listOf(sessionExercise(1, 0, WorkoutType.CORE)),
            sessions = listOf(session(1)),
        )
        assertEquals(0, xp.fuerza)
        assertEquals(22, xp.enfoque)
    }

    @Test
    fun nivelesConUmbralesYProgreso() {
        val l1 = pillarLevel(0)
        assertEquals(1, l1.level)
        assertEquals(0f, l1.progress, 0.0001f)
        assertEquals(1_500, l1.nextLevelXp)
        assertEquals("0 / 1.500 XP", l1.label)

        val mitad = pillarLevel(750)
        assertEquals(1, mitad.level)
        assertEquals(0.5f, mitad.progress, 0.0001f)

        val l2 = pillarLevel(1_500)
        assertEquals(2, l2.level)
        assertEquals(0f, l2.progress, 0.0001f)
        assertEquals(4_000, l2.nextLevelXp)

        val casi3 = pillarLevel(2_750)
        assertEquals(2, casi3.level)
        assertEquals(0.5f, casi3.progress, 0.0001f)

        val l3 = pillarLevel(4_000)
        assertEquals(3, l3.level)
        assertEquals(0f, l3.progress, 0.0001f)
        assertEquals(0.5f, pillarLevel(6_500).progress, 0.0001f)

        val l4 = pillarLevel(9_000)
        assertEquals(4, l4.level)
        assertEquals(1f, l4.progress, 0.0001f)
        assertEquals(null, l4.nextLevelXp)
        assertEquals("9.000 XP · Nivel máximo", l4.label)

        val excedido = pillarLevel(12_345)
        assertEquals(4, excedido.level)
        assertEquals(1f, excedido.progress, 0.0001f)
    }

    // ---- Racha ----

    @Test
    fun rachaCuentaSemanasConsecutivasCumplidas() {
        val goal = 4
        val sesiones = buildList {
            // semana actual (lun 14 dic 2026): 4 sesiones
            addAll(listOf("2026-12-14", "2026-12-15", "2026-12-16", "2026-12-17").map { LocalDate.parse(it).toEpochDay() })
            // semana pasada: 4 sesiones
            addAll(listOf("2026-12-07", "2026-12-08", "2026-12-09", "2026-12-10").map { LocalDate.parse(it).toEpochDay() })
            // semana anterior: solo 2 → rompe
            addAll(listOf("2026-11-30", "2026-12-01").map { LocalDate.parse(it).toEpochDay() })
        }
        val hoy = LocalDate.parse("2026-12-17").toEpochDay()
        assertEquals(2, weeklyStreak(sesiones, emptyList(), hoy, goal))
    }

    @Test
    fun semanaEnCursoSinCumplirNoRompLaRachaAnterior() {
        val hoy = LocalDate.parse("2026-12-17").toEpochDay()
        val sesiones = listOf("2026-12-08", "2026-12-09", "2026-12-10", "2026-12-11")
            .map { LocalDate.parse(it).toEpochDay() }
        // semana actual solo con 1 sesión: sigue abierta, no rompe
        val conUna = sesiones + LocalDate.parse("2026-12-14").toEpochDay()
        assertEquals(1, weeklyStreak(conUna, emptyList(), hoy, 4))
        // sin sesiones esta semana: la racha de la semana pasada sigue viva
        assertEquals(1, weeklyStreak(sesiones, emptyList(), hoy, 4))
    }

    @Test
    fun descansoSinSesionesNoDaRacha() {
        val hoy = LocalDate.parse("2026-12-17").toEpochDay()
        assertEquals(0, weeklyStreak(emptyList(), emptyList(), hoy, 4))
    }

    @Test
    fun eventosProtegidosReducenElObjetivoDeLaSemana() {
        val hoy = LocalDate.parse("2026-12-17").toEpochDay()
        val sesiones = listOf("2026-12-02", "2026-12-03", "2026-12-08", "2026-12-09")
            .map { LocalDate.parse(it).toEpochDay() }
        // Semana del 30 nov: evento cubre 3 días → objetivo 4-3 = 1, con 2 sesiones cumple
        // Semana del 7 dic: evento cubre 2 días → objetivo 2, cumple
        val eventos = listOf(
            LocalDate.parse("2026-12-01").toEpochDay() to LocalDate.parse("2026-12-03").toEpochDay(),
            LocalDate.parse("2026-12-10").toEpochDay() to LocalDate.parse("2026-12-11").toEpochDay(),
        )
        assertEquals(2, weeklyStreak(sesiones, eventos, hoy, 4))
    }

    @Test
    fun semanaCompletamenteProtegidaEsNeutra() {
        val hoy = LocalDate.parse("2026-12-21").toEpochDay() // lunes 21 dic
        val sesiones = listOf("2026-12-08", "2026-12-09", "2026-12-10", "2026-12-11")
            .map { LocalDate.parse(it).toEpochDay() }
        // Semana del 14 dic completamente cubierta por un evento: ni suma ni rompe
        val eventos = listOf(
            LocalDate.parse("2026-12-14").toEpochDay() to LocalDate.parse("2026-12-20").toEpochDay(),
        )
        assertEquals(1, weeklyStreak(sesiones, eventos, hoy, 4))
    }

    // ---- Recientes ----

    @Test
    fun recientesSoloMuestranHoyYAyerTerminadas() {
        val hoy = LocalDate.parse("2026-12-17").toEpochDay()
        val sesiones = listOf(
            session(1, fecha = "2026-12-14", terminada = true),
            session(2, fecha = "2026-12-16", terminada = true),
            session(3, fecha = "2026-12-17", terminada = true),
            session(4, fecha = "2026-12-17", terminada = false), // activa
            session(5, fecha = "2026-12-15", terminada = true),
        )
        val recientes = recentSessions(sesiones, hoy, days = 2, zone = utc)
        assertEquals(listOf(3L, 2L), recientes.map { it.id })
    }

    @Test
    fun etiquetasDeFechaHoraYSaludo() {
        val hoy = LocalDate.parse("2026-12-17").toEpochDay()
        assertEquals(
            "Hoy · jue 17 dic",
            recentDateLabel(millisOf("2026-12-17") + 9 * 3600_000 + 5 * 60_000, hoy, es, utc),
        )
        assertEquals(
            "Ayer · mié 16 dic",
            recentDateLabel(millisOf("2026-12-16") + 23 * 3600_000, hoy, es, utc),
        )
        assertEquals("lun 14 dic", formatShortDate(LocalDate.parse("2026-12-14"), es))
        assertEquals("09:05", formatTime(millisOf("2026-12-17") + 9 * 3600_000 + 5 * 60_000, utc))
        assertEquals("BUENOS DÍAS", greetingForHour(8))
        assertEquals("BUENAS TARDES", greetingForHour(15))
        assertEquals("BUENAS NOCHES", greetingForHour(23))
        assertEquals(hoy, epochDayOfMillis(millisOf("2026-12-17") + 86_400_000 - 1, utc))
    }

    // ---- Volumen ----

    @Test
    fun volumenSemanalEnToneladasOKilos() {
        assertEquals("12,4" to " t", volumeStatParts(12_400.0, WeightUnit.KG))
        assertEquals("1,2" to " t", volumeStatParts(1_240.0, WeightUnit.KG))
        assertEquals("600" to " kg", volumeStatParts(600.0, WeightUnit.KG))
        assertEquals("0" to " kg", volumeStatParts(0.0, WeightUnit.KG))
        assertEquals("2.205" to " lb", volumeStatParts(1_000.0, WeightUnit.LB))
    }

    @Test
    fun volumenSemanaSoloCuentaSesionesTerminadasDeEsaSemana() {
        val monday = LocalDate.parse("2026-12-14")
        val lunesEpoch = monday.toEpochDay()
        val sesiones = listOf(
            session(1, fecha = "2026-12-14"),
            session(2, fecha = "2026-12-17"),
            session(3, fecha = "2026-12-17", terminada = false),
            session(4, fecha = "2026-12-13"), // semana anterior
        )
        val sets = listOf(
            set(1, sessionId = 1, pesoKg = 60.0, reps = 10), // 600
            set(2, sessionId = 1, pesoKg = 40.0, reps = 10, calentamiento = true), // no
            set(3, sessionId = 2, pesoKg = 50.0, reps = 10), // 500
            set(4, sessionId = 3, pesoKg = 100.0, reps = 10), // activa: no
            set(5, sessionId = 4, pesoKg = 100.0, reps = 10), // otra semana
        )
        assertEquals(1_100.0, weekVolumeKg(sets, sesiones, lunesEpoch, utc), 0.0001)
        assertEquals(0.0, weekVolumeKg(emptyList(), sesiones, lunesEpoch, utc), 0.0001)
    }

    @Test
    fun pillarXpCeroSinSeries() {
        assertEquals(PillarXp.Zero, pillarXpForSets(emptyList()))
    }

    // ---- Progreso: serie semanal ----

    @Test
    fun serieSemanalCubreLasUltimasOchoSemanasConCeros() {
        val hoy = LocalDate.parse("2026-12-17") // jueves; lunes de su semana = 14 dic
        val sesiones = listOf(
            session(1, fecha = "2026-12-15"),
            session(2, fecha = "2026-12-17"),
            session(3, fecha = "2026-12-03"), // 2 semanas atrás
            session(4, fecha = "2026-12-17", terminada = false), // activa: no
        )
        val sets = listOf(
            set(1, sessionId = 1, pesoKg = 50.0, reps = 10), // 500
            set(2, sessionId = 2, pesoKg = 40.0, reps = 10), // 400
            set(3, sessionId = 3, pesoKg = 100.0, reps = 10), // 1000
            set(4, sessionId = 4, pesoKg = 200.0, reps = 10), // activa: no
        )
        val serie = weeklyVolumeSeries(sesiones, sets, hoy.toEpochDay(), weeks = 8, zone = utc)
        assertEquals(8, serie.size)
        // De la más antigua a la más reciente
        assertTrue(serie.zipWithNext().all { (a, b) -> a.mondayEpochDay < b.mondayEpochDay })
        val actual = serie.last()
        assertEquals(LocalDate.parse("2026-12-14").toEpochDay(), actual.mondayEpochDay)
        assertEquals(900.0, actual.volumeKg, 0.0001)
        assertEquals(2, actual.sessionsCount)
        // Semana del 30 nov: 1000 kg y 1 sesión
        val haceDos = serie.first { it.mondayEpochDay == LocalDate.parse("2026-11-30").toEpochDay() }
        assertEquals(1_000.0, haceDos.volumeKg, 0.0001)
        assertEquals(1, haceDos.sessionsCount)
        // Semanas vacías presentes con 0
        assertEquals(6, serie.count { it.volumeKg == 0.0 && it.sessionsCount == 0 })
    }

    // ---- Progreso: récords por ejercicio ----

    @Test
    fun recordsPorEjercicioCalculanMejorSerieY1Rm() {
        val sesiones = listOf(
            session(1, fecha = "2026-12-10", tipo = WorkoutType.PECHO),
            session(2, fecha = "2026-12-15", tipo = WorkoutType.PECHO),
            session(3, fecha = "2026-12-17", tipo = WorkoutType.PECHO, terminada = false),
        )
        val sets = listOf(
            // Press banca: 80×10 (e1RM 106,67) y 100×5 (e1RM 116,67) y 90×10 (e1RM 120)
            set(1, sessionId = 1, orden = 0, pesoKg = 80.0, reps = 10).copy(nombreEjercicio = "Press banca"),
            set(2, sessionId = 1, orden = 0, pesoKg = 60.0, reps = 10, calentamiento = true).copy(nombreEjercicio = "Press banca"),
            set(3, sessionId = 2, orden = 0, pesoKg = 100.0, reps = 5).copy(nombreEjercicio = "Press banca"),
            set(4, sessionId = 2, orden = 0, pesoKg = 90.0, reps = 10).copy(nombreEjercicio = "Press banca"),
            // Sesión activa: no cuenta
            set(5, sessionId = 3, orden = 0, pesoKg = 200.0, reps = 5).copy(nombreEjercicio = "Press banca"),
            // Flexiones a peso corporal
            set(6, sessionId = 1, orden = 1, pesoKg = null, reps = 12).copy(nombreEjercicio = "Flexiones"),
            set(7, sessionId = 2, orden = 1, pesoKg = null, reps = 18).copy(nombreEjercicio = "Flexiones"),
            // Cinta: 20 y 30 minutos
            set(8, sessionId = 1, orden = 2, pesoKg = null, reps = 20).copy(nombreEjercicio = "Cinta de correr"),
            set(9, sessionId = 2, orden = 2, pesoKg = null, reps = 30).copy(nombreEjercicio = "Cinta de correr"),
        )
        val ejercicios = listOf(
            sessionExercise(1, 0, WorkoutType.PECHO),
            sessionExercise(1, 1, WorkoutType.PECHO),
            sessionExercise(1, 2, WorkoutType.CARDIO),
            sessionExercise(2, 0, WorkoutType.PECHO),
            sessionExercise(2, 1, WorkoutType.PECHO),
            sessionExercise(2, 2, WorkoutType.CARDIO),
            sessionExercise(3, 0, WorkoutType.PECHO),
        )
        val records = exerciseRecords(sets, ejercicios, sesiones).associateBy { it.nombre }
        assertEquals(setOf("Press banca", "Flexiones", "Cinta de correr"), records.keys)

        val banca = records.getValue("Press banca")
        assertEquals(false, banca.timeBased)
        assertEquals(100.0, banca.bestWeightSet!!.pesoKg!!, 0.0001)
        assertEquals(5, banca.bestWeightSet!!.reps)
        // 90×10 da mejor 1RM estimado (120) que 100×5 (116,67)
        assertEquals(120.0, banca.bestE1RmKg!!, 0.01)
        assertEquals(90.0, banca.bestE1RmSet!!.pesoKg!!, 0.0001)
        assertEquals(10, banca.bestRepsSet!!.reps)
        assertEquals(2, banca.sessionsCount)
        assertEquals(3, banca.totalSets) // el calentamiento y la sesión activa no cuentan
        assertEquals(800.0 + 500.0 + 900.0, banca.totalVolumeKg, 0.0001)
        assertEquals(millisOf("2026-12-15") + 10 * 60 * 60 * 1000, banca.lastMillis)

        val flexiones = records.getValue("Flexiones")
        assertEquals(null, flexiones.bestWeightSet)
        assertEquals(null, flexiones.bestE1RmKg)
        assertEquals(18, flexiones.bestRepsSet!!.reps)
        assertEquals(2, flexiones.sessionsCount)

        val cinta = records.getValue("Cinta de correr")
        assertTrue(cinta.timeBased)
        assertEquals(30, cinta.bestMinutes)
        assertEquals(null, cinta.bestWeightSet)
        assertEquals(0.0, cinta.totalVolumeKg, 0.0001)
    }

    @Test
    fun recordsSeparadosPorNombreYCalentamientoNoCuenta() {
        val sesiones = listOf(
            session(1, fecha = "2026-12-10", tipo = WorkoutType.PECHO),
            session(2, fecha = "2026-12-15", tipo = WorkoutType.CARDIO),
        )
        val sets = listOf(
            set(1, sessionId = 1, orden = 0, pesoKg = 80.0, reps = 10).copy(nombreEjercicio = "Press banca"),
            set(2, sessionId = 1, orden = 0, pesoKg = 60.0, reps = 10, calentamiento = true).copy(nombreEjercicio = "Press banca"),
            set(3, sessionId = 1, orden = 1, pesoKg = null, reps = 12).copy(nombreEjercicio = "Flexiones"),
            set(4, sessionId = 2, orden = 0, pesoKg = null, reps = 25).copy(nombreEjercicio = "Cinta de correr"),
            set(5, sessionId = 2, orden = 0, pesoKg = null, reps = 10).copy(nombreEjercicio = "Cinta de correr"),
        )
        val ejercicios = listOf(
            sessionExercise(1, 0, WorkoutType.PECHO).copy(equipo = Equipment.BARRA),
            sessionExercise(1, 1, WorkoutType.PECHO).copy(equipo = Equipment.PESO_CORPORAL),
            sessionExercise(2, 0, WorkoutType.CARDIO).copy(equipo = Equipment.CINTA),
        )
        val records = exerciseRecords(sets, ejercicios, sesiones).associateBy { it.nombre }

        val press = records.getValue("Press banca")
        assertEquals(1, press.totalSets) // el calentamiento no cuenta
        assertEquals(80.0, press.bestWeightSet!!.pesoKg!!, 0.0001)
        assertEquals(106.67, press.bestE1RmKg!!, 0.05)
        assertEquals(800.0, press.totalVolumeKg, 0.0001)
        assertEquals("Barra", press.equipo)

        val flex = records.getValue("Flexiones")
        assertEquals(null, flex.bestWeightSet)
        assertEquals(null, flex.bestE1RmKg)
        assertEquals(12, flex.bestRepsSet!!.reps)
        assertEquals(false, flex.timeBased)
        assertEquals("Peso corporal", flex.equipo)

        val cinta = records.getValue("Cinta de correr")
        assertTrue(cinta.timeBased)
        assertEquals(25, cinta.bestMinutes)
        assertEquals(null, cinta.bestWeightSet)
        assertEquals(0.0, cinta.totalVolumeKg, 0.0001)
    }

    @Test
    fun recordsIgnoranSesionesSinTerminarYVolumenTotal() {
        val sesiones = listOf(
            session(1, fecha = "2026-12-10"),
            session(2, fecha = "2026-12-17", terminada = false),
        )
        val sets = listOf(
            set(1, sessionId = 1, pesoKg = 50.0, reps = 10),
            set(2, sessionId = 2, pesoKg = 100.0, reps = 10),
        )
        assertEquals(500.0, totalVolumeKg(sets, setOf(1L)), 0.0001)
        assertEquals(1_500.0, totalVolumeKg(sets), 0.0001)
        assertTrue(exerciseRecords(sets, emptyList(), listOf(sesiones[1])).isEmpty())
        assertEquals(1, exerciseRecords(sets, emptyList(), sesiones).size)
        assertTrue(exerciseRecords(emptyList(), emptyList(), emptyList()).isEmpty())
    }

    @Test
    fun pilarDeCadaTipo() {
        assertEquals(Pillar.FUERZA, com.treno.app.data.progress.pillarForExerciseType(WorkoutType.PIERNAS))
        assertEquals(Pillar.CARDIO, com.treno.app.data.progress.pillarForExerciseType(WorkoutType.CARDIO))
        assertEquals(Pillar.ENFOQUE, com.treno.app.data.progress.pillarForExerciseType(WorkoutType.CORE))
        assertEquals(Pillar.ENFOQUE, com.treno.app.data.progress.pillarForExerciseType(WorkoutType.MOVILIDAD))
    }
}
