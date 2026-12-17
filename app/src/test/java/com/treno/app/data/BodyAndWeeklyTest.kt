package com.treno.app.data

import com.treno.app.data.entity.BodyEntryEntity
import com.treno.app.data.entity.SessionEntity
import com.treno.app.data.model.Sexo
import com.treno.app.data.model.WeightUnit
import com.treno.app.data.model.WorkoutType
import com.treno.app.data.progress.BodyMetric
import com.treno.app.data.progress.availableBodyMetrics
import com.treno.app.data.progress.bodyChange
import com.treno.app.data.progress.bodyMetricSeries
import com.treno.app.data.progress.estimateBodyComposition
import com.treno.app.data.progress.estimateMuscleKg
import com.treno.app.data.progress.weeklyActivitySeries
import com.treno.app.data.progress.weeklySummaryFor
import com.treno.app.data.progress.weeklySummaryNotificationText
import com.treno.app.data.reminder.nextWeeklySummaryMillis
import java.time.LocalDate
import java.time.ZoneOffset
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class BodyAndWeeklyTest {
    // ---- Estimación de grasa y masa muscular ----

    @Test
    fun navyHombreConCinturaYCuello() {
        val est = estimateBodyComposition(
            pesoKg = 80.0,
            alturaCm = 180,
            edad = 30,
            sexo = Sexo.HOMBRE,
            cuelloCm = 38.0,
            cinturaCm = 85.0,
            caderaCm = null,
        )
        assertNotNull(est.grasaPct)
        assertEquals(16.1, est.grasaPct!!, 0.4)
        assertEquals("US Navy (medidas)", est.metodo)
        // Masa muscular = 80 × (1 − 0,161) × 0,52 ≈ 34,9
        assertEquals(80.0 * (1.0 - est.grasaPct / 100.0) * 0.52, est.masaMuscularKg!!, 0.15)
        assertTrue(est.valido)
    }

    @Test
    fun navyMujerUsaCaderaYCintura() {
        val est = estimateBodyComposition(
            pesoKg = 62.0,
            alturaCm = 165,
            edad = 28,
            sexo = Sexo.MUJER,
            cuelloCm = 32.0,
            cinturaCm = 72.0,
            caderaCm = 96.0,
        )
        assertNotNull(est.grasaPct)
        assertEquals(26.4, est.grasaPct!!, 0.5)
        assertEquals("US Navy (medidas)", est.metodo)
        // Sin cadera no se puede aplicar Navy en mujeres → cae a Deurenberg si hay edad/sexo
        val sinCadera = estimateBodyComposition(62.0, 165, 28, Sexo.MUJER, 32.0, 72.0, null)
        assertNotNull(sinCadera.grasaPct)
        assertTrue(sinCadera.metodo!!.startsWith("Deurenberg"))
    }

    @Test
    fun deurenbergConImcEdadYSexoCuandoNoHayMedidas() {
        // IMC = 80 / 1,8² = 24,691; hombre 30 años → 1,2×24,691 + 0,23×30 − 10,8 − 5,4 = 20,3
        val hombre = estimateBodyComposition(80.0, 180, 30, Sexo.HOMBRE, null, null, null)
        assertEquals(20.3, hombre.grasaPct!!, 0.05)
        assertEquals("Deurenberg (IMC, edad y sexo)", hombre.metodo)
        assertEquals(80.0 * (1.0 - hombre.grasaPct / 100.0) * 0.52, hombre.masaMuscularKg!!, 0.15)

        // Misma persona mujer: 29,63 + 6,9 − 0 − 5,4 = 31,1
        val mujer = estimateBodyComposition(80.0, 180, 30, Sexo.MUJER, null, null, null)
        assertEquals(31.1, mujer.grasaPct!!, 0.05)

        // Otro: factor 0,5 → 29,63 + 6,9 − 5,4 − 5,4 = 25,7
        val otro = estimateBodyComposition(80.0, 180, 30, Sexo.OTRO, null, null, null)
        assertEquals(25.7, otro.grasaPct!!, 0.05)
    }

    @Test
    fun datosInsuficientesOInvalidosDevuelvenNull() {
        assertNull(estimateBodyComposition(null, null, null, null, null, null, null).grasaPct)
        // Sin edad/sexo no hay Deurenberg, y sin cuello/cintura no hay Navy
        val sinEdadNiMedidas = estimateBodyComposition(80.0, 180, null, null, null, null, null)
        assertNull(sinEdadNiMedidas.grasaPct)
        assertNull(sinEdadNiMedidas.masaMuscularKg)
        assertNull(sinEdadNiMedidas.metodo)
        // Cintura menor que cuello en hombre → Navy inválido, sin edad/sexo → sin estimación
        val invalido = estimateBodyComposition(80.0, 180, null, Sexo.HOMBRE, 90.0, 80.0, null)
        assertNull(invalido.grasaPct)
        // Sin peso no hay IMC ni masa muscular; solo Navy con medidas puede dar % de grasa
        val sinPesoNiMedidas = estimateBodyComposition(null, 180, 30, Sexo.MUJER, null, null, null)
        assertNull(sinPesoNiMedidas.grasaPct)
        assertNull(sinPesoNiMedidas.masaMuscularKg)
        val navySinPeso = estimateBodyComposition(null, 180, 30, Sexo.MUJER, 32.0, 72.0, 96.0)
        assertNotNull(navySinPeso.grasaPct)
        assertNull(navySinPeso.masaMuscularKg)
    }

    @Test
    fun masaMuscularDesdePesoYGrasa() {
        assertEquals(33.3, estimateMuscleKg(80.0, 20.0)!!, 0.05) // 80 × 0,8 × 0,52 = 33,28
        assertNull(estimateMuscleKg(null, 20.0))
        assertNull(estimateMuscleKg(80.0, null))
        assertNull(estimateMuscleKg(80.0, 0.0))
        assertNull(estimateMuscleKg(80.0, 85.0))
    }

    // ---- Historial corporal ----

    @Test
    fun serieCorporalFiltraConvierteYOrdena() {
        val entries = listOf(
            BodyEntryEntity(id = 2, fecha = 20810, pesoKg = 78.0, grasaCorporalPct = 18.0, masaMuscularKg = 33.3, cinturaCm = 84.0),
            BodyEntryEntity(id = 1, fecha = 20804, pesoKg = 79.0, grasaCorporalPct = 19.0, masaMuscularKg = 33.0, cinturaCm = null),
            BodyEntryEntity(id = 3, fecha = 20815, pesoKg = null, grasaCorporalPct = null, cinturaCm = 82.0),
        )
        val peso = bodyMetricSeries(entries, BodyMetric.PESO, WeightUnit.KG)
        assertEquals(listOf(20804L to 79.0, 20810L to 78.0), peso.map { it.fecha to it.valor })
        assertEquals(-1.0, bodyChange(peso)!!, 0.0001)

        val pesoLb = bodyMetricSeries(entries, BodyMetric.PESO, WeightUnit.LB)
        assertEquals(79.0 / 0.45359237, pesoLb.first().valor, 0.001)

        val grasa = bodyMetricSeries(entries, BodyMetric.GRASA)
        assertEquals(listOf(20804L, 20810L), grasa.map { it.fecha })
        assertEquals(18.0, grasa.last().valor, 0.0001)

        val cintura = bodyMetricSeries(entries, BodyMetric.CINTURA)
        assertEquals(listOf(20810L, 20815L), cintura.map { it.fecha })

        val disponibles = availableBodyMetrics(entries)
        assertEquals(
            listOf(BodyMetric.PESO, BodyMetric.GRASA, BodyMetric.MUSCULO, BodyMetric.CINTURA),
            disponibles,
        )
        // Un solo punto → sin cambio
        assertNull(bodyChange(peso.take(1)))
    }

    // ---- Resumen semanal ----

    @Test
    fun resumenSemanalCumplidoYNoCumplido() {
        val utc = ZoneOffset.UTC
        val inicio = LocalDate.parse("2026-12-14").atStartOfDay(utc).toInstant().toEpochMilli() + 10 * 3_600_000L
        val sesiones = listOf(
            SessionEntity(id = 1, inicioMillis = inicio, finMillis = inicio + 3_600_000L, tipo = WorkoutType.PIERNAS, tipos = listOf(WorkoutType.PIERNAS)),
            SessionEntity(id = 2, inicioMillis = inicio + 86_400_000L, finMillis = inicio + 86_400_000L + 1_800_000L, tipo = WorkoutType.PECHO, tipos = listOf(WorkoutType.PECHO)),
        )
        val semana = weeklyActivitySeries(sesiones, 70.0, LocalDate.parse("2026-12-17").toEpochDay(), weeks = 1, zone = utc).single()
        val resumen = weeklySummaryFor(semana, volumeKg = 1200.0, goal = 2)
        assertEquals(2, resumen.sessionsCount)
        assertEquals(2, resumen.goal)
        assertTrue(resumen.achieved)
        assertEquals(0, resumen.remaining)
        assertEquals(90, resumen.totalMinutes)
        assertEquals(1200.0, resumen.volumeKg, 0.0001)
        assertTrue(weeklySummaryNotificationText(resumen).contains("2/2 sesiones"))
        assertTrue(weeklySummaryNotificationText(resumen).contains("Objetivo semanal cumplido"))

        val flojo = weeklySummaryFor(semana, 0.0, goal = 4)
        assertTrue(!flojo.achieved)
        assertEquals(2, flojo.remaining)
        assertTrue(weeklySummaryNotificationText(flojo).contains("faltan 2 sesiones"))
    }

    @Test
    fun proximoResumenSemanalEsElDomingoALas20() {
        val utc = ZoneOffset.UTC
        // Jueves 17 dic 2026, 14:00 → domingo 20 dic 2026, 20:00
        val jueves = LocalDate.parse("2026-12-17").atStartOfDay(utc).toInstant().toEpochMilli() + 14 * 3_600_000L
        val esperado = LocalDate.parse("2026-12-20").atStartOfDay(utc).toInstant().toEpochMilli() + 20 * 3_600_000L
        assertEquals(esperado, nextWeeklySummaryMillis(jueves, utc))

        // Domingo 20 dic a las 10:00 → ese mismo día a las 20:00
        val domingoManana = esperado - 10 * 3_600_000L
        assertEquals(esperado, nextWeeklySummaryMillis(domingoManana, utc))

        // Domingo 20 dic a las 20:00 en punto → domingo siguiente
        assertEquals(esperado + 7 * 86_400_000L, nextWeeklySummaryMillis(esperado, utc))
    }
}
