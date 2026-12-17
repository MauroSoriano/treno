package com.treno.app.data.repository

import androidx.room.withTransaction
import com.treno.app.data.db.TrenoDatabase
import com.treno.app.data.entity.EventResolutionEntity
import com.treno.app.data.entity.ExerciseEntity
import com.treno.app.data.entity.PlanDayEntity
import com.treno.app.data.entity.ProfileEntity
import com.treno.app.data.entity.SessionEntity
import com.treno.app.data.entity.SetEntryEntity
import com.treno.app.data.entity.StandardPlanDayEntity
import com.treno.app.data.entity.StandardPlanEntity
import com.treno.app.data.entity.TypeExerciseEntity
import com.treno.app.data.entity.UnexpectedEventEntity
import com.treno.app.data.model.DayStatus
import com.treno.app.data.model.EventAction
import com.treno.app.data.model.ExerciseDraft
import com.treno.app.data.model.ExerciseSaveResult
import com.treno.app.data.model.WeightUnit
import com.treno.app.data.model.WorkoutType
import com.treno.app.data.model.normalizeWorkoutTypes
import com.treno.app.data.library.validateExerciseName
import com.treno.app.data.plan.decodeWeekSnapshot
import com.treno.app.data.plan.encodeWeekSnapshot
import com.treno.app.data.plan.isActiveTraining
import com.treno.app.data.plan.isSunday
import com.treno.app.data.plan.shiftWeekForEvent
import com.treno.app.data.plan.weekMonday
import kotlinx.coroutines.flow.Flow

/** Capa única de acceso a datos locales: la UI no habla directamente con Room. */
class TrenoRepository(private val database: TrenoDatabase) {
    private val dao = database.dao()

    val profile: Flow<ProfileEntity?> = dao.observeProfile()
    val exercises: Flow<List<ExerciseEntity>> = dao.observeExercises()
    val sessions: Flow<List<SessionEntity>> = dao.observeSessions()
    val standardPlan: Flow<StandardPlanEntity?> = dao.observeStandardPlan()
    val standardPlanDays: Flow<List<StandardPlanDayEntity>> = dao.observeStandardPlanDays()
    val typeExercises: Flow<List<TypeExerciseEntity>> = dao.observeTypeExercises()

    suspend fun initialize() = dao.ensureSeed()

    suspend fun allExercises(): List<ExerciseEntity> = dao.exercises()

    // Biblioteca de ejercicios
    suspend fun addCustomExercise(draft: ExerciseDraft): ExerciseSaveResult {
        if (draft.tipo == WorkoutType.DESCANSO) return ExerciseSaveResult.TIPO_INVALIDO
        val nombre = draft.nombre.trim()
        val existentes = dao.exercises().map { it.nombre }
        val validacion = validateExerciseName(nombre, existentes)
        if (validacion != ExerciseSaveResult.GUARDADO) return validacion

        val orden = dao.maxExerciseOrder() + 1
        dao.upsertExercise(
            ExerciseEntity(
                nombre = nombre,
                tipo = draft.tipo,
                musculoPrincipal = draft.musculoPrincipal.trim().ifBlank { draft.tipo.label },
                musculosSecundarios = draft.musculosSecundarios.trim(),
                equipo = draft.equipo,
                unidades = draft.unidades,
                notas = draft.notas.trim(),
                esPropio = true,
                orden = orden,
            )
        )
        return ExerciseSaveResult.GUARDADO
    }

    /** Solo se pueden borrar ejercicios propios; los del seed quedan siempre disponibles. */
    suspend fun deleteOwnExercise(id: Long): Boolean = database.withTransaction {
        val ejercicio = dao.exercise(id) ?: return@withTransaction false
        if (!ejercicio.esPropio) return@withTransaction false
        dao.deleteExercise(id) // las selecciones por tipo se borran en cascada
        true
    }

    // Ejercicios habituales por tipo
    suspend fun toggleTypeExercise(tipo: WorkoutType, exerciseId: Long) = database.withTransaction {
        if (tipo == WorkoutType.DESCANSO) return@withTransaction
        val actuales = dao.typeExercisesFor(tipo)
        if (actuales.any { it.exerciseId == exerciseId }) {
            dao.deleteTypeExercise(tipo, exerciseId)
        } else {
            val orden = (actuales.maxOfOrNull { it.orden } ?: 0) + 1
            dao.insertTypeExercise(TypeExerciseEntity(tipo = tipo, exerciseId = exerciseId, orden = orden))
        }
    }

    // Perfil
    suspend fun setWeightUnit(unit: WeightUnit) {
        val current = dao.profile() ?: ProfileEntity()
        dao.upsertProfile(current.copy(weightUnit = unit))
    }

    suspend fun setWeeklyGoal(goal: Int) {
        val current = dao.profile() ?: ProfileEntity()
        dao.upsertProfile(current.copy(weeklyGoal = goal.coerceIn(1, 7)))
    }

    suspend fun completeOnboarding() {
        val current = dao.profile() ?: ProfileEntity()
        dao.upsertProfile(current.copy(onboardingDone = true))
    }

    // Plan semanal
    fun planWeek(desde: Long, hasta: Long): Flow<List<PlanDayEntity>> = dao.observePlanDays(desde, hasta)

    suspend fun setPlanDay(fecha: Long, tipos: List<WorkoutType>, notas: String = "") {
        val normalizados = normalizeWorkoutTypes(tipos)
        if (normalizados.isEmpty()) {
            dao.deletePlanDay(fecha)
            return
        }
        val anterior = dao.planDay(fecha)
        dao.upsertPlanDay(
            PlanDayEntity(
                id = anterior?.id ?: 0,
                fecha = fecha,
                tipos = normalizados,
                estado = DayStatus.NORMAL,
                notas = notas,
                plantillaId = anterior?.plantillaId,
            )
        )
    }

    suspend fun clearPlanDay(fecha: Long) = dao.deletePlanDay(fecha)

    // Plan estándar
    suspend fun setStandardDay(diaSemana: Int, tipos: List<WorkoutType>) {
        val plan = dao.standardPlan() ?: return
        val normalizados = normalizeWorkoutTypes(tipos)
        if (normalizados.isEmpty()) {
            dao.deleteStandardPlanDay(plan.id, diaSemana)
        } else {
            dao.upsertStandardPlanDay(
                StandardPlanDayEntity(planId = plan.id, diaSemana = diaSemana, tipos = normalizados)
            )
        }
    }

    /** Reemplaza el plan de la semana indicada (lunes = weekStart) por el plan estándar. */
    suspend fun applyStandardToWeek(weekStart: Long) = database.withTransaction {
        val plan = dao.standardPlan() ?: return@withTransaction
        val diasEstandar = dao.standardPlanDays(plan.id).associateBy { it.diaSemana }
        dao.deleteResolutionsBetween(weekStart, weekStart + 6)
        for (dia in 0..6) {
            val fecha = weekStart + dia
            val tipos = diasEstandar[dia]?.tipos?.let(::normalizeWorkoutTypes).orEmpty()
            if (tipos.isEmpty()) {
                dao.deletePlanDay(fecha)
            } else {
                dao.upsertPlanDay(PlanDayEntity(fecha = fecha, tipos = tipos, estado = DayStatus.NORMAL))
            }
        }
    }

    /** Guarda la semana mostrada como nuevo plan estándar (los días vacíos quedan sin planificar). */
    suspend fun saveCurrentWeekAsStandard(weekStart: Long) = database.withTransaction {
        val plan = dao.standardPlan() ?: return@withTransaction
        val diasSemana = dao.planDaysBetween(weekStart, weekStart + 6).associateBy { it.fecha }
        for (dia in 0..6) {
            val tipos = diasSemana[weekStart + dia]?.tipos?.let(::normalizeWorkoutTypes).orEmpty()
            if (tipos.isEmpty()) {
                dao.deleteStandardPlanDay(plan.id, dia)
            } else {
                dao.upsertStandardPlanDay(
                    StandardPlanDayEntity(planId = plan.id, diaSemana = dia, tipos = tipos)
                )
            }
        }
    }

    // Eventos inesperados
    fun events(desde: Long, hasta: Long): Flow<List<UnexpectedEventEntity>> = dao.observeEvents(desde, hasta)

    fun resolutions(desde: Long, hasta: Long): Flow<List<EventResolutionEntity>> =
        dao.observeResolutions(desde, hasta)

    suspend fun addEvent(fechaInicio: Long, fechaFin: Long, motivo: String) {
        val inicio = minOf(fechaInicio, fechaFin)
        val fin = maxOf(fechaInicio, fechaFin)
        dao.upsertEvent(UnexpectedEventEntity(fechaInicio = inicio, fechaFin = fin, motivo = motivo.trim()))
    }

    /** Elimina el evento y deshace sus resoluciones (en orden inverso) antes de borrarlo. */
    suspend fun deleteEvent(id: Long) = database.withTransaction {
        val resoluciones = dao.resolutionsForEvent(id) // ya vienen de id mayor a menor
        for (resolucion in resoluciones) {
            restoreSnapshot(resolucion)
            dao.deleteResolution(resolucion.id)
        }
        dao.deleteEvent(id)
    }

    /**
     * Saltar el entrenamiento del día por el evento: el día conserva sus tipos pero queda
     * marcado como "No entrenado por evento inesperado" (neutro para la racha).
     */
    suspend fun skipEventDay(eventId: Long, fecha: Long): Boolean = database.withTransaction {
        if (dao.resolutionFor(eventId, fecha) != null) return@withTransaction false
        val dia = dao.planDay(fecha) ?: return@withTransaction false
        if (!dia.isActiveTraining()) return@withTransaction false

        val monday = weekMonday(fecha)
        val snapshot = encodeWeekSnapshot(dao.planDaysBetween(monday, monday + 6), monday)

        dao.upsertPlanDay(dia.copy(estado = DayStatus.SALTADO_EVENTO))
        dao.upsertResolution(
            EventResolutionEntity(
                eventId = eventId,
                fecha = fecha,
                accion = EventAction.SALTAR,
                tiposAfectados = dia.tipos,
                snapshotBefore = snapshot,
            )
        )
        true
    }

    /**
     * Mover el plan 1 día: el día del evento queda como descanso y los días siguientes de la
     * semana toman el contenido del día anterior. Lo que sale del domingo se salta (no pasa
     * a la semana siguiente). No permitido en domingo.
     */
    suspend fun moveEventDay(eventId: Long, fecha: Long): Boolean = database.withTransaction {
        if (dao.resolutionFor(eventId, fecha) != null) return@withTransaction false
        if (isSunday(fecha)) return@withTransaction false
        val dia = dao.planDay(fecha) ?: return@withTransaction false
        if (!dia.isActiveTraining()) return@withTransaction false

        val monday = weekMonday(fecha)
        val domingo = monday + 6
        val semana = dao.planDaysBetween(monday, domingo)
        val snapshot = encodeWeekSnapshot(semana, monday)
        val resultado = shiftWeekForEvent(semana, fecha)

        dao.deletePlanDaysBetween(fecha, domingo)
        for (nuevo in resultado.diasResultantes) {
            dao.upsertPlanDay(nuevo)
        }
        dao.upsertResolution(
            EventResolutionEntity(
                eventId = eventId,
                fecha = fecha,
                accion = EventAction.MOVER,
                tiposAfectados = dia.tipos,
                tiposSaltadosSinDia = resultado.tiposSaltadosSinDia,
                snapshotBefore = snapshot,
            )
        )
        true
    }

    /** Deshace una resolución y deja la semana tal como estaba antes de aplicarla. */
    suspend fun undoResolution(resolutionId: Long) = database.withTransaction {
        val resolucion = dao.resolution(resolutionId) ?: return@withTransaction
        restoreSnapshot(resolucion)
        dao.deleteResolution(resolucion.id)
    }

    private suspend fun restoreSnapshot(resolucion: EventResolutionEntity) {
        val monday = weekMonday(resolucion.fecha)
        val domingo = monday + 6
        if (resolucion.snapshotBefore.isNotBlank()) {
            val dias = decodeWeekSnapshot(resolucion.snapshotBefore, monday)
            dao.deletePlanDaysBetween(monday, domingo)
            for (dia in dias) {
                dao.upsertPlanDay(dia)
            }
        }
    }

    // Entrenamiento (base para la pantalla de sesión)
    fun sets(sessionId: Long): Flow<List<SetEntryEntity>> = dao.observeSets(sessionId)

    suspend fun startSession(tipo: WorkoutType, planDayId: Long? = null, inicioMillis: Long = System.currentTimeMillis()): Long =
        dao.upsertSession(SessionEntity(inicioMillis = inicioMillis, tipo = tipo, planDayId = planDayId))

    suspend fun finishSession(sessionId: Long, notas: String = "") {
        val session = dao.session(sessionId) ?: return
        dao.upsertSession(session.copy(finMillis = System.currentTimeMillis(), notas = notas, completada = true))
    }

    suspend fun deleteSession(sessionId: Long) {
        dao.deleteSets(sessionId)
        dao.deleteSession(sessionId)
    }

    suspend fun saveSet(set: SetEntryEntity): Long = dao.upsertSet(set)
}
