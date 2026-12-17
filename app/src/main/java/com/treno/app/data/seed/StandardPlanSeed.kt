package com.treno.app.data.seed

import com.treno.app.data.model.WorkoutType

/** Rutina base que siempre está disponible en el plan estándar (editable por el usuario). */
object StandardPlanSeed {
    const val DEFAULT_NAME = "Plan estándar"

    /** Pares (día de la semana: 0 = lunes … 6 = domingo, tipos). */
    fun defaultDays(): List<Pair<Int, List<WorkoutType>>> = listOf(
        0 to listOf(WorkoutType.PECHO, WorkoutType.BRAZOS),
        1 to listOf(WorkoutType.PIERNAS),
        2 to listOf(WorkoutType.DESCANSO),
        3 to listOf(WorkoutType.ESPALDA, WorkoutType.BRAZOS),
        4 to listOf(WorkoutType.HOMBROS, WorkoutType.CORE),
        5 to listOf(WorkoutType.DESCANSO),
        6 to listOf(WorkoutType.DESCANSO),
    )
}
