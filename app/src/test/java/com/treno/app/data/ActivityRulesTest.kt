package com.treno.app.data

import com.treno.app.data.entity.SessionEntity
import com.treno.app.data.model.Sexo
import com.treno.app.data.model.WorkoutType
import com.treno.app.data.progress.WEEKLY_CARDIO_MINUTES
import com.treno.app.data.progress.WEEKLY_FOCUS_MINUTES
import com.treno.app.data.progress.WEEKLY_STRENGTH_DAYS
import com.treno.app.data.progress.activeCalories
import com.treno.app.data.progress.activityFactor
import com.treno.app.data.progress.bmi
import com.treno.app.data.progress.bmiCategory
import com.treno.app.data.progress.bmrMifflin
import com.treno.app.data.progress.estimatedMaintenanceKcal
import com.treno.app.data.progress.formatInteger
import com.treno.app.data.progress.formatOneDecimal
import com.treno.app.data.progress.metForType
import com.treno.app.data.progress.parseDecimalInput
import com.treno.app.data.progress.parseIntInput
import com.treno.app.data.progress.sessionActiveCalories
import com.treno.app.data.progress.sessionDurationMinutes
import com.treno.app.data.progress.sessionMet
import com.treno.app.data.progress.weeklyActivitySeries
import com.treno.app.data.progress.weeklyRecommendations
import java.time.LocalDate
import java.time.ZoneOffset
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class ActivityRulesTest {
    private val utc = ZoneOffset.UTC

    private fun millis(fecha: String, hora: Int, minuto: Int = 0): Long =
        LocalDate.parse(fecha).atStartOfDay(utc).toInstant().toEpochMilli() + hora * 3_600_000L + minuto * 60_000L

    private fun session(
        id: Long,
        fecha: String,
        tipo: WorkoutType,
        desdeHora: Int,
        minutos: Int,
        terminada: Boolean = true,
        tipos: List<WorkoutType> = listOf(tipo),
    ): SessionEntity {
        val inicio = millis(fecha, desdeHora)
        return SessionEntity(
            id = id,
            inicioMillis = inicio,
            finMillis = if (terminada) inicio + minutos * 60_000L else null,
            tipo = tipo,
            tipos = tipos,
            completada = terminada,
        )
    }

    @Test
    fun metPorTipoYMediaEnSesionesMixtas() {
        assertEquals(5.0, metForType(WorkoutType.PIERNAS), 0.0001)
        assertEquals(8.0, metForType(WorkoutType.CARDIO), 0.0001)
        assertEquals(2.8, metForType(WorkoutType.MOVILIDAD), 0.0001)
        assertEquals(3.8, metForType(WorkoutType.CORE), 0.0001)
        assertEquals(6.0, metForType(WorkoutType.CUERPO_COMPLETO), 0.0001)

        assertEquals(5.0, sessionMet(listOf(WorkoutType.PECHO)), 0.0001)
        assertEquals(6.5, sessionMet(listOf(WorkoutType.PIERNAS, WorkoutType.CARDIO)), 0.0001)
        // Descanso no entra en la media; sin tipos activos usa fuerza por defecto
        assertEquals(5.0, sessionMet(listOf(WorkoutType.DESCANSO)), 0.0001)
        assertEquals(5.0, sessionMet(emptyList()), 0.0001)
    }

    @Test
    fun tiempoMedioPorSesionSoloCuentaTerminadas() {
        assertNull(com.treno.app.data.progress.averageSessionMinutes(emptyList()))
        val sesiones = listOf(
            session(1, "2026-12-14", WorkoutType.PIERNAS, 10, 60),
            session(2, "2026-12-15", WorkoutType.PECHO, 10, 30),
            session(3, "2026-12-16", WorkoutType.CARDIO, 10, 45),
            session(4, "2026-12-17", WorkoutType.PIERNAS, 10, 120, terminada = false), // activa: no
        )
        // (60 + 30 + 45) / 3 = 45 min
        assertEquals(45, com.treno.app.data.progress.averageSessionMinutes(sesiones))
        // Solo activas → null
        assertNull(com.treno.app.data.progress.averageSessionMinutes(listOf(sesiones.last())))
    }

    @Test
    fun caloriasActivasDescuentanElReposo() {
        // Fuerza 5 MET, 70 kg, 60 min: (5-1) × 70 × 1 h = 280 kcal
        assertEquals(280, activeCalories(60.0, 5.0, 70.0))
        // Cardio 8 MET, 80 kg, 30 min: (8-1) × 80 × 0,5 h = 280 kcal
        assertEquals(280, activeCalories(30.0, 8.0, 80.0))
        // Movilidad 2.8 MET, 70 kg, 15 min: 1,8 × 70 × 0,25 ≈ 31,5 → 31 kcal
        assertEquals(31, activeCalories(15.0, 2.8, 70.0))
        // Duración o peso nulos → 0
        assertEquals(0, activeCalories(0.0, 5.0, 70.0))
        assertEquals(0, activeCalories(30.0, 5.0, 0.0))
    }

    @Test
    fun duracionYCaloriasDeUnaSesion() {
        val fuerza = session(1, "2026-12-15", WorkoutType.PIERNAS, 10, 60)
        assertEquals(60, sessionDurationMinutes(fuerza))
        assertEquals(280, sessionActiveCalories(fuerza, 70.0))

        // Duración con segundos: 42 s → 1 min; 20 s → 0 min
        assertEquals(1, sessionDurationMinutes(fuerza.copy(finMillis = fuerza.inicioMillis + 42_000)))
        assertEquals(0, sessionDurationMinutes(fuerza.copy(finMillis = fuerza.inicioMillis + 20_000)))

        // Sesión mixta Piernas + Cardio (6,5 MET), 60 min, 70 kg → 5,5 × 70 = 385 kcal
        val mixta = session(
            2, "2026-12-15", WorkoutType.PIERNAS, 12, 60,
            tipos = listOf(WorkoutType.PIERNAS, WorkoutType.CARDIO),
        )
        assertEquals(385, sessionActiveCalories(mixta, 70.0))

        // Sesión en curso: 0
        val activa = session(3, "2026-12-17", WorkoutType.PIERNAS, 10, 60, terminada = false)
        assertEquals(0, sessionDurationMinutes(activa))
        assertEquals(0, sessionActiveCalories(activa, 70.0))
    }

    @Test
    fun serieSemanalDeActividadCuentaDiasFuerzaCardioYEnfoque() {
        val hoy = LocalDate.parse("2026-12-17") // jueves; lunes 14 dic
        val sesiones = listOf(
            // Semana actual: dos días de fuerza (el jueves dos sesiones de fuerza cuentan como 1 día)
            session(1, "2026-12-14", WorkoutType.PIERNAS, 10, 60), // 280 kcal a 70 kg
            session(2, "2026-12-15", WorkoutType.PECHO, 10, 45), // 210 kcal
            session(3, "2026-12-15", WorkoutType.ESPALDA, 18, 30), // 140 kcal, mismo día
            // Cardio 30 min
            session(4, "2026-12-16", WorkoutType.CARDIO, 10, 30), // 7×70×0,5 = 245 kcal
            // Movilidad 15 min
            session(5, "2026-12-17", WorkoutType.MOVILIDAD, 9, 15), // 31 kcal
            // Activa: no cuenta
            session(6, "2026-12-17", WorkoutType.PIERNAS, 20, 60, terminada = false),
            // Semana anterior: 1 sesión de fuerza de 60 min
            session(7, "2026-12-10", WorkoutType.PIERNAS, 10, 60),
        )
        val serie = weeklyActivitySeries(sesiones, 70.0, hoy.toEpochDay(), weeks = 8, zone = utc)
        assertEquals(8, serie.size)
        val actual = serie.last()
        assertEquals(LocalDate.parse("2026-12-14").toEpochDay(), actual.mondayEpochDay)
        assertEquals(5, actual.sessionsCount)
        assertEquals(4, actual.activeDays) // lun, mar, mié, jue
        assertEquals(2, actual.strengthDays) // lun y mar (las dos del mar son el mismo día)
        assertEquals(30, actual.cardioMinutes)
        assertEquals(15, actual.focusMinutes)
        assertEquals(60 + 45 + 30 + 30 + 15, actual.totalMinutes)
        assertEquals(280 + 210 + 140 + 245 + 31, actual.calories)

        val anterior = serie.first { it.mondayEpochDay == LocalDate.parse("2026-12-07").toEpochDay() }
        assertEquals(1, anterior.sessionsCount)
        assertEquals(1, anterior.strengthDays)
        assertEquals(280, anterior.calories)
        // Semanas sin sesiones: todo a 0
        assertEquals(6, serie.count { it.sessionsCount == 0 && it.calories == 0 })
    }

    @Test
    fun recomendacionesSemanalesFrenteALaReferenciaOms() {
        val hoy = LocalDate.parse("2026-12-17")
        val sesiones = listOf(
            session(1, "2026-12-14", WorkoutType.PIERNAS, 10, 60),
            session(2, "2026-12-15", WorkoutType.PECHO, 10, 60),
            session(3, "2026-12-16", WorkoutType.CARDIO, 10, 150),
            session(4, "2026-12-17", WorkoutType.MOVILIDAD, 9, 20),
        )
        val semana = weeklyActivitySeries(sesiones, 70.0, hoy.toEpochDay(), weeks = 1, zone = utc).single()
        val recs = weeklyRecommendations(semana).associateBy { it.key }
        assertEquals(setOf("strength", "cardio", "focus"), recs.keys)
        assertEquals(WEEKLY_STRENGTH_DAYS, recs.getValue("strength").target)
        assertEquals(WEEKLY_CARDIO_MINUTES, recs.getValue("cardio").target)
        assertEquals(WEEKLY_FOCUS_MINUTES, recs.getValue("focus").target)
        assertTrue(recs.getValue("strength").done)
        assertTrue(recs.getValue("cardio").done)
        assertTrue(recs.getValue("focus").done)
        assertEquals("días", recs.getValue("strength").unit)

        // Semana a medias: fracciones y sin marcar como cumplido
        val floja = weeklyActivitySeries(
            listOf(session(1, "2026-12-14", WorkoutType.PIERNAS, 10, 60)),
            70.0, hoy.toEpochDay(), weeks = 1, zone = utc,
        ).single()
        val recsFlaja = weeklyRecommendations(floja).associateBy { it.key }
        assertEquals(1, recsFlaja.getValue("strength").current)
        assertEquals(0.5f, recsFlaja.getValue("strength").fraction, 0.0001f)
        assertTrue(!recsFlaja.getValue("strength").done)
        assertEquals(0f, recsFlaja.getValue("cardio").fraction, 0.0001f)
    }

    @Test
    fun perfilCorporalImcYMetabolismoBasal() {
        assertNull(bmi(null, 180))
        assertNull(bmi(80.0, null))
        assertNull(bmi(80.0, 40))
        assertEquals(24.4, bmi(80.0, 181)!!, 0.05)

        assertEquals("Bajo peso", bmiCategory(18.4))
        assertEquals("Rango saludable", bmiCategory(18.5))
        assertEquals("Rango saludable", bmiCategory(24.9))
        assertEquals("Sobrepeso", bmiCategory(25.0))
        assertEquals("Obesidad", bmiCategory(30.0))

        // Hombre 80 kg, 180 cm, 30 años: 800 + 1125 - 150 + 5 = 1780
        assertEquals(1780.0, bmrMifflin(80.0, 180, 30, Sexo.HOMBRE)!!, 0.01)
        // Mujer 60 kg, 165 cm, 28 años: 600 + 1031,25 - 140 - 161 = 1330,25
        assertEquals(1330.25, bmrMifflin(60.0, 165, 28, Sexo.MUJER)!!, 0.01)
        // Otro: media de los dos factores (+5 y -161)
        assertEquals(1780.0 - 83.0, bmrMifflin(80.0, 180, 30, Sexo.OTRO)!!, 0.01)
        // Faltan datos → null
        assertNull(bmrMifflin(80.0, 180, null, Sexo.HOMBRE))
        assertNull(bmrMifflin(80.0, 180, 30, null))
        assertNull(bmrMifflin(null, 180, 30, Sexo.HOMBRE))

        assertEquals(1.2, activityFactor(0), 0.0001)
        assertEquals(1.2, activityFactor(1), 0.0001)
        assertEquals(1.375, activityFactor(2), 0.0001)
        assertEquals(1.55, activityFactor(5), 0.0001)
        assertEquals(1.725, activityFactor(6), 0.0001)
        assertEquals(1.9, activityFactor(7), 0.0001)

        // 1780 × 1.55 = 2759
        assertEquals(2759, estimatedMaintenanceKcal(1780.0, 4))
        assertNull(estimatedMaintenanceKcal(null, 4))
    }

    @Test
    fun parseoYFormatoDeDatosCorporales() {
        assertEquals(72.5, parseDecimalInput("72,5")!!, 0.0001)
        assertEquals(72.5, parseDecimalInput("72.5")!!, 0.0001)
        assertNull(parseDecimalInput(""))
        assertNull(parseDecimalInput("abc"))
        assertNull(parseDecimalInput("0"))
        assertNull(parseDecimalInput("-3"))
        assertEquals(30, parseIntInput("30"))
        assertNull(parseIntInput("0"))
        assertNull(parseIntInput("12,5"))
        assertNull(parseIntInput(""))
        assertEquals("1.240", formatInteger(1240))
        assertEquals("24,6", formatOneDecimal(24.6))
    }
}
