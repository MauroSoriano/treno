package com.treno.app.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.treno.app.TrenoApplication
import com.treno.app.data.entity.ExerciseEntity
import com.treno.app.data.entity.ProfileEntity
import com.treno.app.data.entity.SessionEntity
import com.treno.app.data.entity.StandardPlanDayEntity
import com.treno.app.data.entity.StandardPlanEntity
import com.treno.app.data.entity.TypeExerciseEntity
import com.treno.app.data.model.ExerciseDraft
import com.treno.app.data.model.WeightUnit
import com.treno.app.data.model.WorkoutType
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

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

    init {
        viewModelScope.launch { repository.initialize() }
    }

    fun setWeightUnit(unit: WeightUnit) = viewModelScope.launch { repository.setWeightUnit(unit) }

    fun setWeeklyGoal(goal: Int) = viewModelScope.launch { repository.setWeeklyGoal(goal) }

    fun completeOnboarding() = viewModelScope.launch { repository.completeOnboarding() }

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

    fun startSession(tipo: WorkoutType, planDayId: Long? = null): Unit {
        viewModelScope.launch { repository.startSession(tipo, planDayId) }
    }
}
