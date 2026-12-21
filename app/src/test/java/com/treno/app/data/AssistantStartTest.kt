package com.treno.app.data

import com.treno.app.data.model.WorkoutType
import com.treno.app.data.voice.ACTION_START_WORKOUT
import com.treno.app.data.voice.AssistantAction
import com.treno.app.data.voice.VoiceCommand
import com.treno.app.data.voice.parseAssistantAction
import com.treno.app.data.voice.parseVoiceCommands
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class AssistantStartTest {
    private val view = "android.intent.action.VIEW"

    @Test
    fun aperturaNormalDeLaAppNoHaceNada() {
        assertNull(parseAssistantAction("android.intent.action.MAIN"))
        assertNull(parseAssistantAction(view, data = "https://ejemplo.com/otra-cosa"))
        assertNull(parseAssistantAction(null))
        // Un VIEW sin datos ni extras es el fulfillment sin parámetros de START_EXERCISE
        assertEquals(AssistantAction.Start(), parseAssistantAction(view))
    }

    @Test
    fun deepLinkTrenoEntrenarIniciaHoyOElTipoPedido() {
        assertEquals(
            AssistantAction.Start(emptyList(), origen = "treno://entrenar/hoy"),
            parseAssistantAction(view, data = "treno://entrenar/hoy"),
        )
        assertEquals(
            listOf(WorkoutType.PIERNAS),
            (parseAssistantAction(view, data = "treno://entrenar?tipo=piernas") as AssistantAction.Start).tipos,
        )
        assertEquals(
            listOf(WorkoutType.CUERPO_COMPLETO),
            (parseAssistantAction(view, data = "https://treno.app/entrenar/hoy?tipo=cuerpo%20completo") as AssistantAction.Start).tipos,
        )
        assertEquals(
            listOf(WorkoutType.MOVILIDAD),
            (parseAssistantAction(view, data = "treno://workout?exercise=movilidad") as AssistantAction.Start).tipos,
        )
        assertEquals(
            listOf(WorkoutType.CARDIO),
            (parseAssistantAction(view, data = "treno://entrenar?tipos=cardio") as AssistantAction.Start).tipos,
        )
    }

    @Test
    fun appActionsStartExerciseConExerciseType() {
        val hoy = parseAssistantAction(view, exerciseName = "entrenamiento de hoy") as AssistantAction.Start
        assertEquals(emptyList<WorkoutType>(), hoy.tipos)
        assertEquals("entrenamiento de hoy", hoy.origen)

        assertEquals(
            listOf(WorkoutType.PIERNAS, WorkoutType.CORE),
            (parseAssistantAction(view, exerciseName = "Entrenamiento de piérnas y core") as AssistantAction.Start).tipos,
        )
        assertEquals(
            listOf(WorkoutType.CARDIO),
            (parseAssistantAction(view, exerciseName = "correr") as AssistantAction.Start).tipos,
        )
    }

    @Test
    fun appActionsOpenAppFeatureIniciaSiEsEntrenamiento() {
        assertEquals(
            AssistantAction.Start(emptyList(), origen = "entrenamiento"),
            parseAssistantAction(view, feature = "entrenamiento"),
        )
        assertEquals(
            listOf(WorkoutType.PIERNAS),
            (parseAssistantAction(view, feature = "entrenamiento de piernas") as AssistantAction.Start).tipos,
        )
        assertNull(parseAssistantAction(view, feature = "perfil"))
        assertNull(parseAssistantAction(view, feature = "progreso"))
    }

    @Test
    fun openAppFeatureEjecutaOrdenesDeLaSesion() {
        assertEquals(
            AssistantAction.SessionCommand("serie terminada"),
            parseAssistantAction(view, feature = "serie terminada"),
        )
        assertEquals(
            AssistantAction.SessionCommand("siguiente serie"),
            parseAssistantAction(view, feature = "siguiente serie"),
        )
        // Aunque contenga «ejercicio», es una orden de navegación, no un inicio de entreno
        assertEquals(
            AssistantAction.SessionCommand("siguiente ejercicio"),
            parseAssistantAction(view, feature = "siguiente ejercicio"),
        )
        assertEquals(
            AssistantAction.SessionCommand("saltar descanso"),
            parseAssistantAction(view, feature = "saltar descanso"),
        )
        assertEquals(
            AssistantAction.SessionCommand("más descanso"),
            parseAssistantAction(view, feature = "más descanso"),
        )
        assertEquals(
            AssistantAction.SessionCommand("peso 60"),
            parseAssistantAction(view, feature = "peso 60"),
        )
        assertEquals(
            AssistantAction.SessionCommand("diez repeticiones"),
            parseAssistantAction(view, feature = "diez repeticiones"),
        )
        assertEquals(
            AssistantAction.SessionCommand("descanso 2 minutos"),
            parseAssistantAction(view, feature = "descanso 2 minutos"),
        )
        assertEquals(
            AssistantAction.SessionCommand("finalizar entrenamiento"),
            parseAssistantAction(view, feature = "finalizar entrenamiento"),
        )
        assertEquals(
            AssistantAction.SessionCommand("cómo voy"),
            parseAssistantAction(view, feature = "cómo voy"),
        )
    }

    @Test
    fun deepLinkYExtraConComandoEjecutanOrden() {
        assertEquals(
            AssistantAction.SessionCommand("serie terminada"),
            parseAssistantAction(view, data = "treno://entrenar?comando=serie%20terminada"),
        )
        assertEquals(
            AssistantAction.SessionCommand("peso 60"),
            parseAssistantAction(view, data = "treno://entrenar?command=peso+60"),
        )
        assertEquals(
            AssistantAction.SessionCommand("siguiente ejercicio"),
            parseAssistantAction(view, extraComando = "siguiente ejercicio"),
        )
        // El comando tiene prioridad sobre otros parámetros de inicio
        assertEquals(
            AssistantAction.SessionCommand("saltar descanso"),
            parseAssistantAction(view, feature = "entrenamiento", extraComando = "saltar descanso"),
        )
    }

    @Test
    fun deepLinkYFeatureDeNutricionAbrenNutricion() {
        assertEquals(
            AssistantAction.RegistrarComida(texto = "dos arepas con queso"),
            parseAssistantAction(view, data = "treno://nutricion?texto=dos%20arepas%20con%20queso"),
        )
        assertEquals(
            AssistantAction.RegistrarComida(texto = "200 g de arroz con pollo"),
            parseAssistantAction(view, data = "treno://nutricion?comida=200%20g%20de%20arroz%20con%20pollo"),
        )
        assertEquals(
            AssistantAction.RegistrarComida(escanear = true),
            parseAssistantAction(view, data = "treno://nutricion?escanear=1"),
        )
        assertEquals(
            AssistantAction.RegistrarComida(),
            parseAssistantAction(view, data = "treno://nutricion"),
        )
        assertEquals(
            AssistantAction.RegistrarComida(),
            parseAssistantAction(view, feature = "registrar comida"),
        )
        assertEquals(
            AssistantAction.RegistrarComida(),
            parseAssistantAction(view, feature = "nutrición"),
        )
        assertEquals(
            AssistantAction.RegistrarComida(escanear = true),
            parseAssistantAction(view, feature = "escanear código de barras"),
        )
        // Un texto vacío no es una orden de comida
        assertEquals(
            AssistantAction.RegistrarComida(),
            parseAssistantAction(view, data = "treno://nutricion?texto=%20"),
        )
        // No afecta a los deep links de entrenamiento
        assertTrue(parseAssistantAction(view, data = "treno://entrenar?tipo=piernas") is AssistantAction.Start)
        assertNull(parseAssistantAction(view, feature = "perfil"))
    }

    @Test
    fun subrutasDeNutricionSeAbrenPorDeepLink() {
        assertEquals(
            AssistantAction.RegistrarComida(seccion = "plan"),
            parseAssistantAction(view, data = "treno://nutricion/plan"),
        )
        assertEquals(
            AssistantAction.RegistrarComida(seccion = "recetario"),
            parseAssistantAction(view, data = "treno://nutricion/recetario"),
        )
        assertEquals(
            AssistantAction.RegistrarComida(seccion = "compra"),
            parseAssistantAction(view, data = "treno://nutricion/compra?origen=app"),
        )
        assertEquals(
            AssistantAction.RegistrarComida(seccion = "recordatorios"),
            parseAssistantAction(view, data = "https://treno.app/nutricion/recordatorios"),
        )
        assertEquals(
            AssistantAction.RegistrarComida(seccion = "plan"),
            parseAssistantAction(view, data = "treno://nutricion?tab=plan"),
        )
        assertEquals(
            AssistantAction.RegistrarComida(seccion = "compra"),
            parseAssistantAction(view, data = "treno://nutricion?seccion=compra"),
        )
        // Un texto o escaneo tiene prioridad y abre el Diario con el asistente
        assertEquals(
            AssistantAction.RegistrarComida(texto = "una manzana"),
            parseAssistantAction(view, data = "treno://nutricion/plan?texto=una%20manzana"),
        )
        // Una subruta desconocida no rompe: abre el Diario
        assertEquals(
            AssistantAction.RegistrarComida(),
            parseAssistantAction(view, data = "treno://nutricion/otra"),
        )
    }

    @Test
    fun accionPropiaYExtraTipos() {
        assertEquals(AssistantAction.Start(), parseAssistantAction(ACTION_START_WORKOUT))
        assertEquals(
            listOf(WorkoutType.PIERNAS, WorkoutType.CARDIO),
            (parseAssistantAction(ACTION_START_WORKOUT, extraTipos = "cardio,piernas") as AssistantAction.Start).tipos,
        )
    }

    @Test
    fun losComandosDelAsistenteUsanElMismoInterpreteDeVoz() {
        listOf(
            "serie terminada", "siguiente ejercicio", "saltar descanso",
            "más descanso", "finalizar entrenamiento", "cómo voy",
        ).forEach { frase ->
            val comandos = parseVoiceCommands(frase, inSession = true)
            assertTrue("No se reconoció como comando: $frase", comandos.any { it !is VoiceCommand.Unknown })
        }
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
