package com.treno.app.data

import com.treno.app.data.model.WorkoutType
import com.treno.app.data.voice.ACTION_START_WORKOUT
import com.treno.app.data.voice.AssistantStartRequest
import com.treno.app.data.voice.parseAssistantStart
import com.treno.app.data.voice.parseVoiceCommands
import com.treno.app.data.voice.VoiceCommand
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class AssistantStartTest {
    private val view = "android.intent.action.VIEW"

    @Test
    fun aperturaNormalDeLaAppNoIniciaNada() {
        assertNull(parseAssistantStart("android.intent.action.MAIN"))
        assertNull(parseAssistantStart(view, data = "https://ejemplo.com/otra-cosa"))
        assertNull(parseAssistantStart(null))
        // Un VIEW sin datos ni extras es el fulfillment sin parámetros de START_EXERCISE
        assertEquals(emptyList<WorkoutType>(), parseAssistantStart(view)!!.tipos)
    }

    @Test
    fun deepLinkTrenoEntrenarIniciaHoyOElTipoPedido() {
        assertEquals(
            AssistantStartRequest(emptyList(), origen = null),
            parseAssistantStart(view, data = "treno://entrenar/hoy"),
        )
        assertEquals(
            listOf(WorkoutType.PIERNAS),
            parseAssistantStart(view, data = "treno://entrenar?tipo=piernas")!!.tipos,
        )
        assertEquals(
            listOf(WorkoutType.CUERPO_COMPLETO),
            parseAssistantStart(view, data = "https://treno.app/entrenar/hoy?tipo=cuerpo%20completo")!!.tipos,
        )
        assertEquals(
            listOf(WorkoutType.MOVILIDAD),
            parseAssistantStart(view, data = "treno://workout?exercise=movilidad")!!.tipos,
        )
        assertEquals(
            listOf(WorkoutType.CARDIO),
            parseAssistantStart(view, data = "treno://entrenar?tipos=cardio")!!.tipos,
        )
    }

    @Test
    fun appActionsStartExerciseConExerciseType() {
        // «Hey Google, inicia mi entrenamiento con Treno» → exercise.name = "mi entrenamiento"
        val hoy = parseAssistantStart(view, exerciseName = "entrenamiento de hoy")
        assertEquals(emptyList<WorkoutType>(), hoy!!.tipos)
        assertEquals("entrenamiento de hoy", hoy.origen)

        assertEquals(
            listOf(WorkoutType.PIERNAS, WorkoutType.CORE),
            parseAssistantStart(view, exerciseName = "Entrenamiento de piérnas y core")!!.tipos,
        )
        assertEquals(
            listOf(WorkoutType.CARDIO),
            parseAssistantStart(view, exerciseName = "correr")!!.tipos,
        )
        // Sin exercise.name también es válido (fallback sin parámetros)
        assertEquals(emptyList<WorkoutType>(), parseAssistantStart(view)!!.tipos)
    }

    @Test
    fun appActionsOpenAppFeatureSoloIniciaSiEsEntrenamiento() {
        assertEquals(
            emptyList<WorkoutType>(),
            parseAssistantStart(view, feature = "entrenamiento")!!.tipos,
        )
        assertEquals(
            listOf(WorkoutType.PIERNAS),
            parseAssistantStart(view, feature = "entrenamiento de piernas")!!.tipos,
        )
        assertNull(parseAssistantStart(view, feature = "perfil"))
        assertNull(parseAssistantStart(view, feature = "progreso"))
    }

    @Test
    fun accionPropiaYExtraTipos() {
        assertEquals(
            emptyList<WorkoutType>(),
            parseAssistantStart(ACTION_START_WORKOUT)!!.tipos,
        )
        assertEquals(
            listOf(WorkoutType.PIERNAS, WorkoutType.CARDIO),
            parseAssistantStart(ACTION_START_WORKOUT, extraTipos = "cardio,piernas")!!.tipos,
        )
    }

    @Test
    fun vozDeInicioEntiendeCorrerYogaYCorrerEnElGimnasio() {
        assertEquals(
            listOf(VoiceCommand.StartWorkout(listOf(WorkoutType.CARDIO))),
            parseVoiceCommands("empezar entrenamiento correr", inSession = false),
        )
        assertEquals(
            listOf(VoiceCommand.StartWorkout(listOf(WorkoutType.MOVILIDAD))),
            parseVoiceCommands("iniciar entrenamiento de yoga", inSession = false),
        )
    }
}
