package com.treno.app.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.treno.app.TrenoApplication
import com.treno.app.data.entity.DayPresetEntity
import com.treno.app.data.entity.ExerciseEntity
import com.treno.app.data.entity.ProfileEntity
import com.treno.app.data.entity.SessionEntity
import com.treno.app.data.entity.SessionExerciseEntity
import com.treno.app.data.entity.SetEntryEntity
import com.treno.app.data.entity.StandardPlanDayEntity
import com.treno.app.data.entity.StandardPlanEntity
import com.treno.app.data.entity.TypeExerciseEntity
import com.treno.app.data.model.ExerciseDraft
import com.treno.app.data.model.Sexo
import com.treno.app.data.model.WeightUnit
import com.treno.app.data.model.WorkoutType
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

@OptIn(ExperimentalCoroutinesApi::class)
class TrenoViewModel(app: Application) : AndroidViewModel(app) {
    private val repository = (app as TrenoApplication).repository

    val profile: StateFlow<ProfileEntity?> = repository.profile.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = null,
    )

    val exercises: StateFlow<List<ExerciseEntity>> = repository.exercises.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = emptyList(),
    )

    val sessions: StateFlow<List<SessionEntity>> = repository.sessions.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = emptyList(),
    )

    val standardPlan: StateFlow<StandardPlanEntity?> = repository.standardPlan.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = null,
    )

    val standardPlanDays: StateFlow<List<StandardPlanDayEntity>> = repository.standardPlanDays.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = emptyList(),
    )

    val typeExercises: StateFlow<List<TypeExerciseEntity>> = repository.typeExercises.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = emptyList(),
    )

    val activeSession: StateFlow<SessionEntity?> = repository.activeSession.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = null,
    )

    val activeSessionExercises: StateFlow<List<SessionExerciseEntity>> =
        repository.activeSession.flatMapLatest { session ->
            if (session == null) flowOf(emptyList()) else repository.sessionExercises(session.id)
        }.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = emptyList(),
        )

    val allSets: StateFlow<List<SetEntryEntity>> = repository.allSets.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = emptyList(),
    )

    val activeSets: StateFlow<List<SetEntryEntity>> = combine(activeSession, allSets) { session, sets ->
        if (session == null) emptyList() else sets.filter { it.sessionId == session.id }
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = emptyList(),
    )

    val allSessionExercises: StateFlow<List<SessionExerciseEntity>> =
        repository.allSessionExercises.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = emptyList(),
        )

    val dayPresets: StateFlow<List<DayPresetEntity>> = repository.dayPresets.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = emptyList(),
    )

    init {
        viewModelScope.launch { repository.initialize() }
    }

    fun setWeightUnit(unit: WeightUnit) = viewModelScope.launch { repository.setWeightUnit(unit) }

    fun setWeeklyGoal(goal: Int) = viewModelScope.launch { repository.setWeeklyGoal(goal) }

    fun completeOnboarding() = viewModelScope.launch { repository.completeOnboarding() }

    fun updateName(nombre: String) = viewModelScope.launch { repository.setProfileName(nombre) }

    fun updateBodyData(
        pesoKg: Double?,
        alturaCm: Int?,
        edad: Int?,
        sexo: Sexo?,
        grasaCorporalPct: Double?,
        masaMuscularKg: Double?,
    ) {
        viewModelScope.launch {
            repository.setBodyData(pesoKg, alturaCm, edad, sexo, grasaCorporalPct, masaMuscularKg)
        }
    }

    fun planWeek(desde: Long, hasta: Long) = repository.planWeek(desde, hasta)

    fun events(desde: Long, hasta: Long) = repository.events(desde, hasta)

    fun resolutions(desde: Long, hasta: Long) = repository.resolutions(desde, hasta)

    fun sets(sessionId: Long) = repository.sets(sessionId)

    fun addCustomExercise(draft: ExerciseDraft) =
        viewModelScope.launch { repository.addCustomExercise(draft) }

    fun deleteOwnExercise(id: Long) =
        viewModelScope.launch { repository.deleteOwnExercise(id) }

    fun toggleTypeExercise(tipo: WorkoutType, exerciseId: Long) =
        viewModelScope.launch { repository.toggleTypeExercise(tipo, exerciseId) }

    fun setPlanDay(fecha: Long, tipos: List<WorkoutType>, notas: String = "") =
        viewModelScope.launch { repository.setPlanDay(fecha, tipos, notas) }

    fun clearPlanDay(fecha: Long) = viewModelScope.launch { repository.clearPlanDay(fecha) }

    fun setStandardDay(diaSemana: Int, tipos: List<WorkoutType>) =
        viewModelScope.launch { repository.setStandardDay(diaSemana, tipos) }

    fun applyStandardToWeek(weekStart: Long) =
        viewModelScope.launch { repository.applyStandardToWeek(weekStart) }

    fun saveCurrentWeekAsStandard(weekStart: Long) =
        viewModelScope.launch { repository.saveCurrentWeekAsStandard(weekStart) }

    fun addEvent(inicio: Long, fin: Long, motivo: String) =
        viewModelScope.launch { repository.addEvent(inicio, fin, motivo) }

    fun deleteEvent(id: Long) = viewModelScope.launch { repository.deleteEvent(id) }

    fun skipEventDay(eventId: Long, fecha: Long) =
        viewModelScope.launch { repository.skipEventDay(eventId, fecha) }

    fun moveEventDay(eventId: Long, fecha: Long) =
        viewModelScope.launch { repository.moveEventDay(eventId, fecha) }

    fun undoResolution(resolutionId: Long) =
        viewModelScope.launch { repository.undoResolution(resolutionId) }

    fun startSession(
        tipos: List<WorkoutType>,
        planDayId: Long? = null,
        exerciseIds: List<Long>? = null,
    ) {
        viewModelScope.launch { repository.startSession(tipos, planDayId, exerciseIds = exerciseIds) }
    }

    fun saveDayPreset(diaSemana: Int, exerciseIds: List<Long>) {
        viewModelScope.launch { repository.saveDayPreset(diaSemana, exerciseIds) }
    }

    fun deleteDayPreset(diaSemana: Int) {
        viewModelScope.launch { repository.deleteDayPreset(diaSemana) }
    }

    fun addSessionExercise(sessionId: Long, exerciseId: Long) {
        viewModelScope.launch { repository.addSessionExercise(sessionId, exerciseId) }
    }

    fun removeSessionExercise(sessionExerciseId: Long) {
        viewModelScope.launch { repository.removeSessionExercise(sessionExerciseId) }
    }

    fun updateSessionExerciseNotes(sessionExerciseId: Long, notas: String) {
        viewModelScope.launch { repository.updateSessionExerciseNotes(sessionExerciseId, notas) }
    }

    fun setSessionExerciseRest(sessionExerciseId: Long, segundos: Int) {
        viewModelScope.launch { repository.setSessionExerciseRest(sessionExerciseId, segundos) }
    }

    fun registerSet(
        sessionExerciseId: Long,
        pesoKg: Double?,
        unidad: WeightUnit,
        reps: Int?,
        calentamiento: Boolean = false,
    ) {
        viewModelScope.launch {
            repository.registerSet(sessionExerciseId, pesoKg, unidad, reps, calentamiento)
        }
    }

    fun updateSet(
        setId: Long,
        pesoKg: Double?,
        unidad: WeightUnit,
        reps: Int?,
        calentamiento: Boolean,
    ) {
        viewModelScope.launch { repository.updateSet(setId, pesoKg, unidad, reps, calentamiento) }
    }

    fun deleteSet(setId: Long) {
        viewModelScope.launch { repository.deleteSet(setId) }
    }

    fun moveSet(setId: Long, delta: Int) {
        viewModelScope.launch { repository.moveSet(setId, delta) }
    }

    fun extendRest(sessionExerciseId: Long) {
        viewModelScope.launch { repository.extendRest(sessionExerciseId) }
    }

    fun skipRest(sessionExerciseId: Long) {
        viewModelScope.launch { repository.skipRest(sessionExerciseId) }
    }

    fun finishSession(sessionId: Long, notas: String = "") {
        viewModelScope.launch { repository.finishSession(sessionId, notas) }
    }

    fun discardSession(sessionId: Long) {
        viewModelScope.launch { repository.discardSession(sessionId) }
    }

    fun deleteSession(sessionId: Long) {
        viewModelScope.launch { repository.deleteSession(sessionId) }
    }
}
