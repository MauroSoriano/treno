package com.treno.app.data.repository

import com.treno.app.data.dao.TrenoDao
import com.treno.app.data.entity.ExerciseEntity
import com.treno.app.data.entity.PlanDayEntity
import com.treno.app.data.entity.ProfileEntity
import com.treno.app.data.entity.SessionEntity
import com.treno.app.data.entity.SetEntryEntity
import com.treno.app.data.entity.UnexpectedEventEntity
import com.treno.app.data.model.WeightUnit
import com.treno.app.data.model.WorkoutType
import com.treno.app.data.model.normalizeWorkoutTypes
import kotlinx.coroutines.flow.Flow

/** Capa única de acceso a datos locales: la UI no habla directamente con Room. */
class TrenoRepository(private val dao: TrenoDao) {
    val profile: Flow<ProfileEntity?> = dao.observeProfile()
    val exercises: Flow<List<ExerciseEntity>> = dao.observeExercises()
    val sessions: Flow<List<SessionEntity>> = dao.observeSessions()

    suspend fun initialize() = dao.ensureSeed()

    suspend fun allExercises(): List<ExerciseEntity> = dao.exercises()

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
                notas = notas,
                plantillaId = anterior?.plantillaId,
            )
        )
    }

    suspend fun clearPlanDay(fecha: Long) = dao.deletePlanDay(fecha)

    fun events(desde: Long, hasta: Long): Flow<List<UnexpectedEventEntity>> = dao.observeEvents(desde, hasta)

    suspend fun addEvent(fechaInicio: Long, fechaFin: Long, motivo: String) {
        val inicio = minOf(fechaInicio, fechaFin)
        val fin = maxOf(fechaInicio, fechaFin)
        dao.upsertEvent(UnexpectedEventEntity(fechaInicio = inicio, fechaFin = fin, motivo = motivo.trim()))
    }

    suspend fun deleteEvent(id: Long) = dao.deleteEvent(id)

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
