package com.treno.app.ui.theme

import androidx.compose.ui.graphics.Color
import com.treno.app.data.model.WorkoutType

/** Color identificativo de cada tipo de entrenamiento (coherente en toda la app). */
fun workoutColor(tipo: WorkoutType): Color = when (tipo) {
    WorkoutType.PECHO,
    WorkoutType.ESPALDA,
    WorkoutType.PIERNAS,
    WorkoutType.HOMBROS,
    WorkoutType.BRAZOS,
    WorkoutType.CUERPO_COMPLETO,
    -> StrengthEnd

    WorkoutType.CORE,
    WorkoutType.MOVILIDAD,
    -> FocusEnd

    WorkoutType.CARDIO -> CardioEnd
    WorkoutType.DESCANSO -> TrenoMuted
}
