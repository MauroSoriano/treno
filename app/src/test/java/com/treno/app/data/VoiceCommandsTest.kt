package com.treno.app.data

import com.treno.app.data.model.WeightUnit
import com.treno.app.data.model.WorkoutType
import com.treno.app.data.voice.VoiceCommand
import com.treno.app.data.voice.extractNumbers
import com.treno.app.data.voice.parseVoiceCommands
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class VoiceCommandsTest {
    private fun live(texto: String, unidad: WeightUnit = WeightUnit.KG) =
        parseVoiceCommands(texto, unidad, inSession = true)

    private fun idle(texto: String) =
        parseVoiceCommands(texto, WeightUnit.KG, inSession = false)

    // ---- Iniciar entrenamiento (pantalla Entrenar sin sesión) ----

    @Test
    fun iniciarEntrenamientoPorVoz() {
        assertEquals(listOf(VoiceCommand.StartWorkout(emptyList())), idle("Empezar entrenamiento"))
        assertEquals(listOf(VoiceCommand.StartWorkout(emptyList())), idle("iniciar entrenamiento"))
        assertEquals(listOf(VoiceCommand.StartWorkout(emptyList())), idle("vamos a entrenar"))
        assertEquals(listOf(VoiceCommand.StartWorkout(emptyList())), idle("empezar"))
        assertEquals(listOf(VoiceCommand.StartWorkout(listOf(WorkoutType.PIERNAS))), idle("empezar entrenamiento piernas"))
        assertEquals(listOf(VoiceCommand.StartWorkout(listOf(WorkoutType.PIERNAS))), idle("iniciar entrenamiento de piernas"))
        assertEquals(listOf(VoiceCommand.StartWorkout(listOf(WorkoutType.PECHO))), idle("entrenar pecho"))
        assertEquals(
            listOf(VoiceCommand.StartWorkout(listOf(WorkoutType.PECHO, WorkoutType.BRAZOS))),
            idle("Empezar entrenamiento de pecho y brazos"),
        )
        assertEquals(
            listOf(VoiceCommand.StartWorkout(listOf(WorkoutType.CUERPO_COMPLETO))),
            idle("empezar cuerpo completo"),
        )
        assertEquals(
            listOf(VoiceCommand.StartWorkout(listOf(WorkoutType.CARDIO))),
            idle("iniciar entrenamiento cardio"),
        )
        assertEquals(listOf(VoiceCommand.Help), idle("ayuda"))
        assertTrue(idle("piernas")[0] is VoiceCommand.Unknown)
        assertTrue(idle("hola qué tal")[0] is VoiceCommand.Unknown)
    }

    // ---- Números en español ----

    @Test
    fun numerosEnDigitosYEnPalabras() {
        assertEquals(listOf(60.0), extractNumbers("peso 60"))
        assertEquals(listOf(62.5), extractNumbers("sesenta y dos coma cinco"))
        assertEquals(listOf(60.5), extractNumbers("peso 60,5 kilos"))
        assertEquals(listOf(120.0), extractNumbers("ciento veinte"))
        assertEquals(listOf(250.0), extractNumbers("doscientos cincuenta"))
        assertEquals(listOf(35.0), extractNumbers("treinta y cinco"))
        assertEquals(listOf(16.0), extractNumbers("dieciseis"))
        assertEquals(listOf(8.0), extractNumbers("ocho"))
        assertEquals(listOf(1.0), extractNumbers("un minuto"))
        assertEquals(listOf(25.0), extractNumbers("veinticinco"))
        assertTrue(extractNumbers("hola que tal").isEmpty())
    }

    // ---- Peso y repeticiones ----

    @Test
    fun pesoEnKilosLibrasYUnidadDelUsuario() {
        assertEquals(listOf(VoiceCommand.SetWeight(60.0)), live("peso 60", WeightUnit.KG))
        assertEquals(listOf(VoiceCommand.SetWeight(60.0)), live("Peso sesenta kilos", WeightUnit.LB))
        assertEquals(listOf(VoiceCommand.SetWeight(62.5)), live("peso 62,5 kg"))
        assertEquals(listOf(VoiceCommand.SetWeight(62.5)), live("peso sesenta y dos coma cinco"))
        assertEquals(listOf(VoiceCommand.SetWeight(80.0)), live("ochenta kilos", WeightUnit.LB))
        // Sin unidad explícita se usa la del usuario: "peso ochenta" en libras son 80 lb → kg
        assertEquals(
            80.0 * 0.45359237,
            (live("peso ochenta", WeightUnit.LB).single() as VoiceCommand.SetWeight).pesoKg,
            0.001,
        )
        // 60 libras → kg (sin unidad explícita se usa la del usuario)
        assertEquals(27.2155, (live("peso 60", WeightUnit.LB).single() as VoiceCommand.SetWeight).pesoKg, 0.001)
        assertEquals(45.3592, (live("cien libras", WeightUnit.KG).single() as VoiceCommand.SetWeight).pesoKg, 0.001)
        assertEquals(listOf(VoiceCommand.Bodyweight), live("sin peso"))
        assertEquals(listOf(VoiceCommand.Bodyweight), live("peso corporal"))
    }

    @Test
    fun repeticionesYMinutos() {
        assertEquals(listOf(VoiceCommand.SetReps(10)), live("diez repeticiones"))
        assertEquals(listOf(VoiceCommand.SetReps(12)), live("Reps 12"))
        assertEquals(listOf(VoiceCommand.SetReps(12)), live("doce reps"))
        assertEquals(listOf(VoiceCommand.SetReps(8)), live("repite ocho"))
        assertEquals(listOf(VoiceCommand.SetReps(10)), live("diez veces"))
        assertEquals(
            listOf(VoiceCommand.SetWeight(50.0), VoiceCommand.SetReps(10)),
            live("peso 50 por 10"),
        )
        assertEquals(listOf(VoiceCommand.SetReps(20)), live("veinte minutos"))
        assertEquals(listOf(VoiceCommand.SetReps(30)), live("30 min"))
    }

    @Test
    fun frasesCombinadasMantienenElOrden() {
        assertEquals(
            listOf(VoiceCommand.SetWeight(60.0), VoiceCommand.SetReps(10)),
            live("peso 60 y diez repeticiones"),
        )
        assertEquals(
            listOf(VoiceCommand.SetWeight(60.0), VoiceCommand.SetReps(10)),
            live("diez repeticiones con sesenta kilos"),
        )
        assertEquals(
            listOf(VoiceCommand.SetWeight(60.0), VoiceCommand.SetReps(10), VoiceCommand.CompleteSet),
            live("sesenta kilos diez repeticiones serie terminada"),
        )
        assertEquals(
            listOf(VoiceCommand.Bodyweight, VoiceCommand.SetReps(12)),
            live("sin peso doce repeticiones"),
        )
        assertEquals(
            listOf(VoiceCommand.SetWeight(50.0), VoiceCommand.SetReps(8), VoiceCommand.CompleteSet),
            live("peso 50 por 8 registrar serie"),
        )
    }

    // ---- Serie completada y descanso ----

    @Test
    fun marcarSerieTerminada() {
        listOf(
            "serie terminada", "¡Serie terminada!", "serie completada", "terminé la serie",
            "acabé la serie", "registrar serie", "siguiente serie", "otra serie", "serie lista",
        ).forEach { frase ->
            assertTrue("No reconoció: $frase", live(frase).any { it is VoiceCommand.CompleteSet })
        }
        // "terminar serie" no debe confundirse con terminar entrenamiento
        assertTrue(live("terminar serie").none { it is VoiceCommand.FinishWorkout })
    }

    @Test
    fun comandosDeDescanso() {
        assertEquals(listOf(VoiceCommand.SkipRest), live("saltar descanso"))
        assertEquals(listOf(VoiceCommand.SkipRest), live("saltar"))
        assertEquals(listOf(VoiceCommand.SkipRest), live("terminar descanso"))
        assertEquals(listOf(VoiceCommand.SkipRest), live("omitir el descanso"))
        assertEquals(listOf(VoiceCommand.ExtendRest), live("más descanso"))
        assertEquals(listOf(VoiceCommand.ExtendRest), live("ampliar descanso"))
        assertEquals(listOf(VoiceCommand.ExtendRest), live("añadir descanso"))
        assertEquals(listOf(VoiceCommand.ExtendRest), live("quince segundos más"))
        assertEquals(listOf(VoiceCommand.SetRest(120)), live("descanso 120"))
        assertEquals(listOf(VoiceCommand.SetRest(120)), live("descanso dos minutos"))
        assertEquals(listOf(VoiceCommand.SetRest(120)), live("descanso 2"))
        assertEquals(listOf(VoiceCommand.SetRest(90)), live("descanso 90 segundos"))
        assertEquals(listOf(VoiceCommand.SetRest(600)), live("descanso 20 minutos"))
        assertEquals(listOf(VoiceCommand.SetRest(30)), live("descanso 5 segundos"))
    }

    // ---- Navegación y otros ----

    @Test
    fun cambiarDeEjercicio() {
        assertEquals(listOf(VoiceCommand.NextExercise), live("siguiente ejercicio"))
        assertEquals(listOf(VoiceCommand.NextExercise), live("ejercicio siguiente"))
        assertEquals(listOf(VoiceCommand.NextExercise), live("siguiente"))
        assertEquals(listOf(VoiceCommand.PreviousExercise), live("ejercicio anterior"))
        assertEquals(listOf(VoiceCommand.PreviousExercise), live("anterior"))
        assertEquals(listOf(VoiceCommand.SelectExercise(3)), live("ejercicio 3"))
        assertEquals(listOf(VoiceCommand.SelectExercise(2)), live("ejercicio dos"))
        assertEquals(listOf(VoiceCommand.SelectExercise(1)), live("ejercicio número uno"))
    }

    @Test
    fun anadirEjercicioFinalizarEstadoYAyuda() {
        assertEquals(listOf(VoiceCommand.AddExercise("press banca")), live("añadir ejercicio press banca"))
        assertEquals(listOf(VoiceCommand.AddExercise("remo con barra")), live("agrega ejercicio remo con barra"))

        assertEquals(listOf(VoiceCommand.FinishWorkout), live("finalizar entrenamiento"))
        assertEquals(listOf(VoiceCommand.FinishWorkout), live("terminar sesión"))
        assertEquals(listOf(VoiceCommand.FinishWorkout), live("sesión terminada"))

        assertEquals(listOf(VoiceCommand.AskStatus), live("cómo voy"))
        assertEquals(listOf(VoiceCommand.AskStatus), live("cuántas series llevo"))
        assertEquals(listOf(VoiceCommand.AskStatus), live("estado"))
        assertEquals(listOf(VoiceCommand.Help), live("ayuda"))
        assertEquals(listOf(VoiceCommand.Help), live("qué puedo decir"))
    }

    @Test
    fun frasesDesconocidasOEnPantallaEquivocada() {
        assertTrue(live("hola qué tal")[0] is VoiceCommand.Unknown)
        assertTrue(live("   ")[0] is VoiceCommand.Unknown)
        // En sesión no se "inicia" otra sesión; en inicio no se registran series
        assertTrue(live("empezar entrenamiento")[0] is VoiceCommand.Unknown)
        assertTrue(idle("peso 60")[0] is VoiceCommand.Unknown)
        assertTrue(idle("serie terminada")[0] is VoiceCommand.Unknown)
    }
}
