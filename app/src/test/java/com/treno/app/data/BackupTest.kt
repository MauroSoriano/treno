package com.treno.app.data

import com.treno.app.data.backup.BackupCodec
import com.treno.app.data.backup.BackupData
import com.treno.app.data.backup.LocalBackupStore
import com.treno.app.data.entity.BodyEntryEntity
import com.treno.app.data.entity.DayPresetEntity
import com.treno.app.data.entity.EventResolutionEntity
import com.treno.app.data.entity.ExerciseEntity
import com.treno.app.data.entity.PlanDayEntity
import com.treno.app.data.entity.ProfileEntity
import com.treno.app.data.entity.SessionEntity
import com.treno.app.data.entity.SessionExerciseEntity
import com.treno.app.data.entity.SetEntryEntity
import com.treno.app.data.entity.StandardPlanDayEntity
import com.treno.app.data.entity.StandardPlanEntity
import com.treno.app.data.entity.TypeExerciseEntity
import com.treno.app.data.entity.UnexpectedEventEntity
import com.treno.app.data.model.AvailableUnits
import com.treno.app.data.model.DayStatus
import com.treno.app.data.model.Equipment
import com.treno.app.data.model.EventAction
import com.treno.app.data.model.Sexo
import com.treno.app.data.model.WeightUnit
import com.treno.app.data.model.WorkoutType
import com.treno.app.data.reminder.formatReminderTime
import com.treno.app.data.reminder.nextReminderMillis
import com.treno.app.data.reminder.shiftReminderHour
import com.treno.app.data.reminder.shiftReminderMinute
import java.io.File
import java.nio.file.Files
import java.time.LocalDate
import java.time.ZoneOffset
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class BackupTest {
    private fun sampleData() = BackupData(
        exportedAt = 1234L,
        profile = ProfileEntity(
            id = 1,
            weightUnit = WeightUnit.LB,
            weeklyGoal = 5,
            onboardingDone = true,
            nombre = "Mauro",
            pesoKg = 78.5,
            alturaCm = 178,
            edad = 30,
            sexo = Sexo.HOMBRE,
            grasaCorporalPct = 18.0,
            masaMuscularKg = 36.0,
            recordatorioActivo = true,
            recordatorioHora = 7,
            recordatorioMinuto = 30,
            avisoDescanso = false,
            resumenSemanalActivo = true,
            cuelloCm = 38.0,
            cinturaCm = 84.5,
            caderaCm = 95.0,
            pechoCm = 102.0,
            brazoCm = 35.5,
            composicionManual = true,
        ),
        exercises = listOf(
            ExerciseEntity(
                id = 1,
                nombre = "Press banca",
                tipo = WorkoutType.PECHO,
                musculoPrincipal = "Pectoral",
                musculosSecundarios = "Tríceps",
                equipo = Equipment.BARRA,
                unidades = AvailableUnits.AMBAS,
                notas = "nota",
                esPropio = true,
                orden = 3,
            )
        ),
        typeExercises = listOf(TypeExerciseEntity(WorkoutType.PECHO, 1, 2)),
        dayPresets = listOf(DayPresetEntity(3, 1, 0)),
        planDays = listOf(
            PlanDayEntity(
                id = 2,
                fecha = 20801,
                tipos = listOf(WorkoutType.PECHO, WorkoutType.BRAZOS),
                estado = DayStatus.SALTADO_EVENTO,
                notas = "día",
                plantillaId = null,
            )
        ),
        standardPlans = listOf(StandardPlanEntity(id = 1, nombre = "Mi plan", esPredeterminado = true)),
        standardPlanDays = listOf(StandardPlanDayEntity(1, 0, listOf(WorkoutType.PIERNAS))),
        events = listOf(UnexpectedEventEntity(id = 3, fechaInicio = 20804, fechaFin = 20804, motivo = "Viaje")),
        resolutions = listOf(
            EventResolutionEntity(
                id = 4,
                eventId = 3,
                fecha = 20804,
                accion = EventAction.MOVER,
                tiposAfectados = listOf(WorkoutType.PIERNAS),
                tiposSaltadosSinDia = listOf(WorkoutType.CARDIO),
                snapshotBefore = "PECHO|NORMAL",
            )
        ),
        sessions = listOf(
            SessionEntity(
                id = 5,
                inicioMillis = 1000,
                finMillis = 2000,
                tipo = WorkoutType.PIERNAS,
                tipos = listOf(WorkoutType.PIERNAS),
                planDayId = 47,
                notas = "ok",
                completada = true,
            ),
            SessionEntity(
                id = 6,
                inicioMillis = 3000,
                finMillis = null,
                tipo = WorkoutType.CARDIO,
                tipos = listOf(WorkoutType.CARDIO),
                completada = false,
            ),
        ),
        sessionExercises = listOf(
            SessionExerciseEntity(
                id = 7,
                sessionId = 5,
                orden = 0,
                exerciseId = 1,
                nombre = "Sentadilla",
                tipo = WorkoutType.PIERNAS,
                equipo = Equipment.BARRA,
                notas = "n",
                descansoSegundos = 120,
                descansoHastaMillis = null,
            )
        ),
        sets = listOf(
            SetEntryEntity(
                id = 8,
                sessionId = 5,
                exerciseId = 1,
                nombreEjercicio = "Sentadilla",
                equipo = Equipment.BARRA,
                orden = 0,
                numeroSerie = 1,
                pesoKg = 60.0,
                unidadOriginal = WeightUnit.KG,
                reps = 10,
                completada = true,
                calentamiento = false,
                rir = 2,
                notas = "",
            )
        ),
        bodyEntries = listOf(
            BodyEntryEntity(
                id = 9,
                fecha = 20801,
                pesoKg = 78.5,
                grasaCorporalPct = 16.1,
                masaMuscularKg = 34.2,
                cuelloCm = 38.0,
                cinturaCm = 84.5,
                caderaCm = 95.0,
                pechoCm = 102.0,
                brazoCm = 35.5,
            )
        ),
    )

    @Test
    fun backupJsonIdaYVueltaConservaTodosLosDatos() {
        val original = sampleData()
        val json = BackupCodec.encode(original)
        val decodificado = BackupCodec.decode(json)
        assertNotNull(decodificado)
        assertEquals(original, decodificado)
        // Campos opcionales nulos siguen siendo nulos (no 0)
        assertEquals(null, decodificado!!.planDays.first().plantillaId)
        assertEquals(null, decodificado.sessionExercises.first().descansoHastaMillis)
        assertNull(decodificado.sessions.last().finMillis)
    }

    @Test
    fun backupInvalidoDevuelveNull() {
        assertNull(BackupCodec.decode("esto no es json"))
        assertNull(BackupCodec.decode("{}"))
        assertNull(BackupCodec.decode("""{"app":"otra","schema":1}"""))
        assertNull(BackupCodec.decode("""{"app":"treno","schema":99}"""))
        assertNull(BackupCodec.decode("[]"))
    }

    @Test
    fun backupVacioSeDetecta() {
        assertTrue(BackupData().isEmpty)
        assertFalse(sampleData().isEmpty)
    }

    @Test
    fun csvExportaSeriesConCabeceraYEscapado() {
        val inicio = LocalDate.parse("2026-12-17").atStartOfDay(ZoneOffset.UTC).toInstant().toEpochMilli() + 10 * 3_600_000L
        val sesion = SessionEntity(
            id = 1,
            inicioMillis = inicio,
            finMillis = inicio + 3_600_000L,
            tipo = WorkoutType.PIERNAS,
            tipos = listOf(WorkoutType.PIERNAS, WorkoutType.CORE),
        )
        val sets = listOf(
            SetEntryEntity(
                id = 1, sessionId = 1, nombreEjercicio = "Sentadilla con barra",
                equipo = Equipment.BARRA, orden = 0, numeroSerie = 1,
                pesoKg = 60.0, unidadOriginal = WeightUnit.KG, reps = 10,
            ),
            SetEntryEntity(
                id = 2, sessionId = 1, nombreEjercicio = "Plancha, lateral",
                equipo = Equipment.PESO_CORPORAL, orden = 1, numeroSerie = 1,
                pesoKg = null, unidadOriginal = WeightUnit.KG, reps = 3, calentamiento = true,
            ),
        )
        val csv = BackupCodec.encodeCsv(listOf(sesion), emptyList(), sets, ZoneOffset.UTC)
        val lineas = csv.trim().split("\r\n")
        assertEquals(3, lineas.size)
        assertEquals(
            "fecha,hora,tipo_sesion,ejercicio,equipo,serie,peso_kg,unidad,reps_o_minutos,calentamiento,completada",
            lineas[0],
        )
        assertEquals("2026-12-17,10:00,Piernas + Core,Sentadilla con barra,Barra,1,60.00,KG,10,no,si", lineas[1])
        assertEquals("2026-12-17,10:00,Piernas + Core,\"Plancha, lateral\",Peso corporal,1,,,3,si,si", lineas[2])
    }

    @Test
    fun copiaLocalDiariaSeEscribeUnaVezYConservaLasUltimasSiete() {
        val dir = Files.createTempDirectory("treno-backup-test").toFile()
        try {
            val hoy = LocalDate.of(2026, 12, 17)
            assertTrue(LocalBackupStore.writeDailyIfNeeded(dir, """{"v":1}""", hoy))
            assertFalse(LocalBackupStore.writeDailyIfNeeded(dir, """{"v":2}""", hoy))
            assertEquals("""{"v":1}""", File(LocalBackupStore.backupDir(dir), "treno-backup-2026-12-17.json").readText())

            // 10 días más → solo se conservan los 7 más recientes
            for (dia in 1..10) {
                LocalBackupStore.writeDailyIfNeeded(dir, """{"v":${dia + 1}}""", hoy.plusDays(dia.toLong()))
            }
            val backups = LocalBackupStore.listBackups(dir)
            assertEquals(LocalBackupStore.MAX_BACKUPS, backups.size)
            // Del 17 al 27 hay 11 copias; se conservan las 7 más recientes (21–27)
            assertEquals("treno-backup-2026-12-21.json", backups.first().name)
            assertEquals("treno-backup-2026-12-27.json", backups.last().name)
            assertEquals("treno-backup-2026-12-27.json", LocalBackupStore.latestBackup(dir)?.name)

            LocalBackupStore.clear(dir)
            assertTrue(LocalBackupStore.listBackups(dir).isEmpty())
            assertNull(LocalBackupStore.latestBackup(dir))
        } finally {
            dir.deleteRecursively()
        }
    }

    @Test
    fun proximoRecordatorioEsHoySiAunNoHaPasadoONoManana() {
        val utc = ZoneOffset.UTC
        // 17 dic 2026, 10:00 UTC
        val ahora = LocalDate.parse("2026-12-17").atStartOfDay(utc).toInstant().toEpochMilli() + 10 * 3_600_000L
        val hoy2030 = nextReminderMillis(ahora, 20, 30, utc)
        assertEquals(ahora + 10 * 3_600_000L + 30 * 60_000L, hoy2030)
        val manana9 = nextReminderMillis(ahora, 9, 0, utc)
        assertEquals(ahora - 1 * 3_600_000L + 24 * 3_600_000L, manana9)
        // Justo a la hora exacta → siguiente día
        val justo = nextReminderMillis(ahora, 10, 0, utc)
        assertEquals(ahora + 24 * 3_600_000L, justo)
        // Límites de hora/minuto se recortan sin romper: 25:99 → 23:59 de hoy
        assertEquals(ahora + 13 * 3_600_000L + 59 * 60_000L, nextReminderMillis(ahora, 25, 99, utc))
    }

    @Test
    fun formatoYDesplazamientoDeHoraDelRecordatorio() {
        assertEquals("07:05", formatReminderTime(7, 5))
        assertEquals("20:30", formatReminderTime(20, 30))
        assertEquals("23:59", formatReminderTime(99, 99))
        assertEquals(23 to 30, shiftReminderHour(23, 30, 1)) // no da la vuelta
        assertEquals(0 to 30, shiftReminderHour(0, 30, -1))
        assertEquals(5 to 10, shiftReminderHour(4, 10, 1))
        assertEquals(21 to 0, shiftReminderMinute(20, 45, 15))
        assertEquals(20 to 30, shiftReminderMinute(20, 45, -15))
        assertEquals(0 to 0, shiftReminderMinute(0, 0, -15))
        assertEquals(23 to 45, shiftReminderMinute(23, 45, 15))
    }
}
