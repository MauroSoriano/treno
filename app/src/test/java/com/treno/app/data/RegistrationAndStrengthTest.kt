package com.treno.app.data

import com.treno.app.data.backup.BackupCodec
import com.treno.app.data.backup.BackupData
import com.treno.app.data.entity.ExerciseEntity
import com.treno.app.data.entity.SessionEntity
import com.treno.app.data.entity.SessionExerciseEntity
import com.treno.app.data.entity.SetEntryEntity
import com.treno.app.data.model.AvailableUnits
import com.treno.app.data.model.Equipment
import com.treno.app.data.model.TipoRegistro
import com.treno.app.data.model.WeightUnit
import com.treno.app.data.model.WorkoutType
import com.treno.app.data.model.defaultTipoRegistro
import com.treno.app.data.progress.averageStrengthOneRmKg
import com.treno.app.data.progress.exerciseRecords
import com.treno.app.data.progress.pillarXpForSets
import com.treno.app.data.progress.strengthStatParts
import com.treno.app.data.progress.xpForWorkingSet
import com.treno.app.data.seed.ExerciseSeed
import com.treno.app.data.session.isTimeBased
import com.treno.app.data.session.parseWeightInput
import java.time.LocalDate
import java.time.ZoneOffset
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class RegistrationAndStrengthTest {
    private val utc = ZoneOffset.UTC
    private val base = LocalDate.parse("2026-12-14").atStartOfDay(utc).toInstant().toEpochMilli()

    private fun session(id: Long, dia: Int, tipo: WorkoutType = WorkoutType.PIERNAS) = SessionEntity(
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
        registro: TipoRegistro,
    ) = SessionExerciseEntity(
        id = sessionId * 100 + orden,
        sessionId = sessionId,
        orden = orden,
        nombre = nombre,
        tipo = tipo,
        equipo = Equipment.BARRA,
        tipoRegistro = registro,
    )

    private fun set(
        id: Long,
        sessionId: Long,
        orden: Int,
        nombre: String,
        pesoKg: Double? = null,
        reps: Int? = null,
        calentamiento: Boolean = false,
    ) = SetEntryEntity(
        id = id,
        sessionId = sessionId,
        nombreEjercicio = nombre,
        equipo = Equipment.BARRA,
        orden = orden,
        numeroSerie = id.toInt(),
        pesoKg = pesoKg,
        reps = reps,
        calentamiento = calentamiento,
    )

    @Test
    fun seedClasificaCardioMovilidadYPlanchasPorTiempo() {
        val seed = ExerciseSeed.seedList()
        val porTiempo = seed.filter { it.tipoRegistro == TipoRegistro.TIEMPO }
        assertTrue(
            porTiempo.all {
                it.tipo == WorkoutType.CARDIO || it.tipo == WorkoutType.MOVILIDAD ||
                    it.nombre.startsWith("Plancha") || it.nombre.contains("Isométric", ignoreCase = true) ||
                    it.nombre == "Hollow hold" || it.nombre.startsWith("L-sit") ||
                    it.nombre == "Cuelgue en barra"
            }
        )
        assertEquals(18, seed.count { it.tipo == WorkoutType.CARDIO && it.tipoRegistro == TipoRegistro.TIEMPO })
        assertEquals(22, seed.count { it.tipo == WorkoutType.MOVILIDAD && it.tipoRegistro == TipoRegistro.TIEMPO })
        val corePorTiempo = seed.filter { it.tipo == WorkoutType.CORE && it.tipoRegistro == TipoRegistro.TIEMPO }
        assertEquals(10, corePorTiempo.size)
        assertTrue(corePorTiempo.map { it.nombre }.containsAll(listOf("Plancha", "Plancha lateral", "Hollow hold", "L-sit en paralelas")))
        // El resto de ejercicios (fuerza, core por reps, cuerpo completo) sigue por repeticiones
        val reps = seed.filter { it.tipoRegistro == TipoRegistro.REPETICIONES }
        assertEquals(seed.size - porTiempo.size, reps.size)
        assertTrue(reps.none { it.tipo == WorkoutType.CARDIO || it.tipo == WorkoutType.MOVILIDAD })
        assertEquals(WorkoutType.PECHO, seed.first { it.nombre == "Press banca con barra" }.tipo)
        assertTrue(seed.all { it.tipoRegistro == defaultTipoRegistro(it.tipo, it.nombre) })
    }

    @Test
    fun registroMandaSobreElTipoDeEntrenamiento() {
        val plancha = ExerciseEntity(
            id = 1, nombre = "Plancha", tipo = WorkoutType.CORE, musculoPrincipal = "Core",
            equipo = Equipment.PESO_CORPORAL, unidades = AvailableUnits.KG, tipoRegistro = TipoRegistro.TIEMPO,
        )
        val cuerda = ExerciseEntity(
            id = 2, nombre = "Saltar la cuerda", tipo = WorkoutType.CARDIO, musculoPrincipal = "Cardio",
            equipo = Equipment.PESO_CORPORAL, unidades = AvailableUnits.KG, tipoRegistro = TipoRegistro.REPETICIONES,
        )
        assertTrue(plancha.isTimeBased())
        assertFalse(cuerda.isTimeBased())
        val snapPlancha = snap(1, 0, "Plancha", WorkoutType.CORE, TipoRegistro.TIEMPO)
        val snapCuerda = snap(1, 1, "Saltar la cuerda", WorkoutType.CARDIO, TipoRegistro.REPETICIONES)
        assertTrue(snapPlancha.isTimeBased())
        assertFalse(snapCuerda.isTimeBased())

        // XP: plancha por tiempo da 8 XP/min a Enfoque; cuerda por reps da XP de fuerza a Cardio
        assertEquals(16, xpForWorkingSet(WorkoutType.CORE, null, 2, timeBased = true))
        val sets = listOf(
            set(1, 1, 0, "Plancha", null, 2),
            set(2, 1, 1, "Saltar la cuerda", null, 100),
        )
        val xp = pillarXpForSets(sets, listOf(snapPlancha, snapCuerda), listOf(session(1, 1, WorkoutType.CORE)))
        assertEquals(16, xp.enfoque)
        assertEquals(0, xp.fuerza)
        assertEquals(10 + 12, xp.cardio)
    }

    @Test
    fun recordsUsanElTipoDeRegistroDelEjercicio() {
        val sesiones = listOf(session(1, 1, WorkoutType.CORE), session(2, 2, WorkoutType.CARDIO))
        val snaps = listOf(
            snap(1, 0, "Plancha", WorkoutType.CORE, TipoRegistro.TIEMPO),
            snap(1, 1, "Flexiones", WorkoutType.PECHO, TipoRegistro.REPETICIONES),
            snap(2, 0, "Saltar la cuerda", WorkoutType.CARDIO, TipoRegistro.REPETICIONES),
            snap(2, 1, "Cinta de correr", WorkoutType.CARDIO, TipoRegistro.TIEMPO),
        )
        val sets = listOf(
            set(1, 1, 0, "Plancha", null, 2),
            set(2, 1, 1, "Flexiones", null, 15),
            set(3, 2, 0, "Saltar la cuerda", 0.0, 200),
            set(4, 2, 1, "Cinta de correr", null, 25),
        )
        val records = exerciseRecords(sets, snaps, sesiones).associateBy { it.nombre }
        // Plancha: por tiempo → récord en minutos, sin récord de peso ni 1RM
        assertTrue(records.getValue("Plancha").timeBased)
        assertEquals(2, records.getValue("Plancha").bestMinutes)
        assertNull(records.getValue("Plancha").bestWeightSet)
        // Cinta: por tiempo
        assertTrue(records.getValue("Cinta de correr").timeBased)
        assertEquals(25, records.getValue("Cinta de correr").bestMinutes)
        // Cuerda por repeticiones: no es tiempo (récord de reps, no de minutos)
        assertFalse(records.getValue("Saltar la cuerda").timeBased)
        assertNull(records.getValue("Saltar la cuerda").bestMinutes)
        assertEquals(200, records.getValue("Saltar la cuerda").bestRepsSet?.reps)
        // Flexiones por repeticiones
        assertFalse(records.getValue("Flexiones").timeBased)
        assertEquals(15, records.getValue("Flexiones").bestRepsSet?.reps)
    }

    @Test
    fun promedioDeFuerzaEsLaMediaDel1RmPorEjercicioDeLaSemana() {
        // Semana del lunes 14 dic 2026: sesión 1 (dentro) y sesión 2 (semana siguiente)
        val sesiones = listOf(session(1, 1), session(2, 8))
        val snaps = listOf(
            snap(1, 0, "Press banca", WorkoutType.PECHO, TipoRegistro.REPETICIONES),
            snap(1, 1, "Sentadilla", WorkoutType.PIERNAS, TipoRegistro.REPETICIONES),
            snap(1, 2, "Cinta de correr", WorkoutType.CARDIO, TipoRegistro.TIEMPO),
            snap(1, 3, "Plancha", WorkoutType.CORE, TipoRegistro.TIEMPO),
            snap(1, 4, "Flexiones", WorkoutType.PECHO, TipoRegistro.REPETICIONES),
            snap(2, 0, "Press banca", WorkoutType.PECHO, TipoRegistro.REPETICIONES),
        )
        val sets = listOf(
            // Press banca: 100×5 → 116,67; 90×12 → 126 (mejor); calentamiento fuera; 200×15 >12 reps fuera
            set(1, 1, 0, "Press banca", 100.0, 5),
            set(2, 1, 0, "Press banca", 90.0, 12),
            set(3, 1, 0, "Press banca", 60.0, 10, calentamiento = true),
            set(4, 1, 0, "Press banca", 200.0, 15),
            // Sentadilla: 60×10 → 80
            set(5, 1, 1, "Sentadilla", 60.0, 10),
            // Cardio y plancha por tiempo: fuera aunque tengan reps/minutos
            set(6, 1, 2, "Cinta de correr", 0.0, 30),
            set(7, 1, 3, "Plancha", 0.0, 2),
            // Peso corporal: sin peso → fuera
            set(8, 1, 4, "Flexiones", 0.0, 15),
            // Otra semana: fuera
            set(9, 2, 0, "Press banca", 300.0, 1),
        )
        val lunes = LocalDate.parse("2026-12-14").toEpochDay()
        val promedio = averageStrengthOneRmKg(sets, snaps, sesiones, lunes, utc)
        assertNotNull(promedio)
        // (126 + 80) / 2 = 103
        assertEquals(103.0, promedio!!, 0.0001)

        // Sin datos de fuerza válidos devuelve null
        assertNull(averageStrengthOneRmKg(emptyList(), snaps, sesiones, lunes, utc))
        assertNull(averageStrengthOneRmKg(sets.filter { it.sessionId == 2L }, snaps, sesiones, lunes, utc))

        // Tarjeta: formateada en la unidad de la cuenta (no cambia el dato canónico)
        assertEquals("—" to "", strengthStatParts(null, WeightUnit.KG))
        assertEquals("103" to " kg", strengthStatParts(103.0, WeightUnit.KG))
        assertEquals("227,1" to " lb", strengthStatParts(103.0, WeightUnit.LB))
    }

    @Test
    fun pesoEscritoEnLibrasSeGuardaEnKgYOtraVezEnLaUnidadDeLaCuenta() {
        // El usuario escribe 135 lb en un ejercicio: se guarda 61,23 kg (canónico)
        val kg = parseWeightInput("135", WeightUnit.LB)!!
        assertEquals(61.23496995, kg, 0.0001)
        // En la cuenta en kg se muestra 61,2; en una cuenta en lb se muestra 135
        assertEquals("61,2", strengthStatParts(kg, WeightUnit.KG).first)
        assertEquals("135" to " lb", strengthStatParts(kg, WeightUnit.LB))
    }

    @Test
    fun backupConservaElTipoDeRegistroYLoDeduceEnBackupsAntiguos() {
        val data = BackupData(
            exercises = listOf(
                ExerciseEntity(
                    id = 1, nombre = "Plancha", tipo = WorkoutType.CORE, musculoPrincipal = "Core",
                    equipo = Equipment.PESO_CORPORAL, unidades = AvailableUnits.KG,
                    tipoRegistro = TipoRegistro.TIEMPO,
                ),
                ExerciseEntity(
                    id = 2, nombre = "Saltar la cuerda", tipo = WorkoutType.CARDIO, musculoPrincipal = "Cardio",
                    equipo = Equipment.PESO_CORPORAL, unidades = AvailableUnits.KG,
                    tipoRegistro = TipoRegistro.REPETICIONES,
                ),
            ),
            sessionExercises = listOf(
                snap(1, 0, "Plancha", WorkoutType.CORE, TipoRegistro.TIEMPO),
                snap(1, 1, "Saltar la cuerda", WorkoutType.CARDIO, TipoRegistro.REPETICIONES),
            ),
        )
        val json = BackupCodec.encode(data)
        val decodificado = BackupCodec.decode(json)
        assertEquals(data.exercises, decodificado!!.exercises)
        assertEquals(data.sessionExercises, decodificado.sessionExercises)
        // Backup antiguo sin el campo: se deduce por tipo/nombre
        val root = org.json.JSONObject(json)
        listOf("exercises", "sessionExercises").forEach { clave ->
            val arr = root.getJSONArray(clave)
            for (i in 0 until arr.length()) arr.getJSONObject(i).remove("tipoRegistro")
        }
        val viejo = BackupCodec.decode(root.toString())!!
        assertEquals(TipoRegistro.TIEMPO, viejo.exercises[0].tipoRegistro)
        assertEquals(TipoRegistro.TIEMPO, viejo.exercises[1].tipoRegistro) // CARDIO → tiempo por defecto
        assertEquals(TipoRegistro.TIEMPO, viejo.sessionExercises[0].tipoRegistro)
    }
}
