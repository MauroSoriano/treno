package com.treno.app.data.seed

import com.treno.app.data.entity.ExerciseEntity
import com.treno.app.data.model.AvailableUnits
import com.treno.app.data.model.AvailableUnits.AMBAS
import com.treno.app.data.model.AvailableUnits.KG
import com.treno.app.data.model.AvailableUnits.LB
import com.treno.app.data.model.TipoRegistro
import com.treno.app.data.model.defaultTipoRegistro
import com.treno.app.data.model.Equipment
import com.treno.app.data.model.Equipment.BANDA
import com.treno.app.data.model.Equipment.BARRA
import com.treno.app.data.model.Equipment.BICI
import com.treno.app.data.model.Equipment.CINTA
import com.treno.app.data.model.Equipment.ELIPTICA
import com.treno.app.data.model.Equipment.KETTLEBELL
import com.treno.app.data.model.Equipment.MANCUERNAS
import com.treno.app.data.model.Equipment.MAQUINA
import com.treno.app.data.model.Equipment.PESO_CORPORAL
import com.treno.app.data.model.Equipment.POLEA
import com.treno.app.data.model.Equipment.PRENSA
import com.treno.app.data.model.Equipment.REMO
import com.treno.app.data.model.Equipment.SMITH
import com.treno.app.data.model.Equipment.TRX
import com.treno.app.data.model.WorkoutType
import com.treno.app.data.model.WorkoutType.BRAZOS
import com.treno.app.data.model.WorkoutType.CARDIO
import com.treno.app.data.model.WorkoutType.CORE
import com.treno.app.data.model.WorkoutType.CUERPO_COMPLETO
import com.treno.app.data.model.WorkoutType.ESPALDA
import com.treno.app.data.model.WorkoutType.HOMBROS
import com.treno.app.data.model.WorkoutType.MOVILIDAD
import com.treno.app.data.model.WorkoutType.PECHO
import com.treno.app.data.model.WorkoutType.PIERNAS

/** Catálogo inicial curado. El usuario puede crear más ejercicios desde la app. */
object ExerciseSeed {
    fun seedList(): List<ExerciseEntity> {
        var orden = 0
        fun ex(
            nombre: String,
            tipo: WorkoutType,
            musculo: String,
            secundarios: String = "",
            equipo: Equipment,
            unidades: AvailableUnits = AMBAS,
            notas: String = "",
            registro: TipoRegistro = defaultTipoRegistro(tipo, nombre),
        ): ExerciseEntity {
            orden++
            return ExerciseEntity(
                nombre = nombre,
                tipo = tipo,
                musculoPrincipal = musculo,
                musculosSecundarios = secundarios,
                equipo = equipo,
                unidades = unidades,
                notas = notas,
                esPropio = false,
                orden = orden,
                tipoRegistro = registro,
            )
        }

        return listOf(
            // Pecho
            ex("Press banca con barra", PECHO, "Pecho", "Tríceps, hombros", BARRA),
            ex("Press banca con mancuernas", PECHO, "Pecho", "Tríceps, hombros", MANCUERNAS),
            ex("Press inclinado con mancuernas", PECHO, "Pecho superior", "Hombros, tríceps", MANCUERNAS),
            ex("Press declinado con barra", PECHO, "Pecho inferior", "Tríceps", BARRA),
            ex("Aperturas con mancuernas", PECHO, "Pecho", "", MANCUERNAS),
            ex("Aperturas en polea", PECHO, "Pecho", "", POLEA),
            ex("Peck deck", PECHO, "Pecho", "", MAQUINA, LB, "Pila en libras; Treno convierte a tu unidad."),
            ex("Flexiones", PECHO, "Pecho", "Tríceps, core", PESO_CORPORAL, KG),
            ex("Fondos en paralelas", PECHO, "Pecho inferior", "Tríceps", PESO_CORPORAL, KG),

            // Espalda
            ex("Dominadas", ESPALDA, "Dorsal ancho", "Bíceps, core", PESO_CORPORAL, KG),
            ex("Jalón abierto en polea", ESPALDA, "Dorsal ancho", "Bíceps", POLEA, LB, "Pila en libras."),
            ex("Jalón cerrado en polea", ESPALDA, "Dorsal ancho", "Bíceps", POLEA),
            ex("Remo con barra", ESPALDA, "Espalda media", "Bíceps, core", BARRA),
            ex("Remo con mancuerna", ESPALDA, "Espalda media", "Bíceps", MANCUERNAS),
            ex("Remo sentado en máquina", ESPALDA, "Espalda media", "Bíceps", MAQUINA),
            ex("Remo en polea baja", ESPALDA, "Espalda media", "Bíceps", POLEA),
            ex("Pull-over con mancuerna", ESPALDA, "Dorsal ancho", "Pecho, tríceps", MANCUERNAS),
            ex("Encogimientos de trapecio", ESPALDA, "Trapecio", "", MANCUERNAS),
            ex("Peso muerto", ESPALDA, "Espalda baja", "Glúteos, isquiotibiales", BARRA),

            // Piernas
            ex("Sentadilla con barra", PIERNAS, "Cuádriceps", "Glúteos, core", BARRA),
            ex("Sentadilla en Smith", PIERNAS, "Cuádriceps", "Glúteos", SMITH),
            ex("Sentadilla goblet", PIERNAS, "Cuádriceps", "Glúteos, core", KETTLEBELL),
            ex("Prensa de piernas", PIERNAS, "Cuádriceps", "Glúteos", PRENSA, LB, "Máquina con pila en libras."),
            ex("Zancadas con mancuernas", PIERNAS, "Cuádriceps", "Glúteos", MANCUERNAS),
            ex("Peso muerto rumano", PIERNAS, "Isquiotibiales", "Glúteos, espalda baja", BARRA),
            ex("Hip thrust", PIERNAS, "Glúteos", "Isquiotibiales", BARRA),
            ex("Extensiones de cuádriceps", PIERNAS, "Cuádriceps", "", MAQUINA, LB),
            ex("Curl femoral tumbado", PIERNAS, "Isquiotibiales", "", MAQUINA),
            ex("Curl femoral sentado", PIERNAS, "Isquiotibiales", "", MAQUINA),
            ex("Elevación de gemelos", PIERNAS, "Gemelos", "", MAQUINA),
            ex("Puente de glúteos", PIERNAS, "Glúteos", "Isquiotibiales", PESO_CORPORAL, KG),

            // Hombros
            ex("Press militar con barra", HOMBROS, "Hombros", "Tríceps, core", BARRA),
            ex("Press sentado en máquina", HOMBROS, "Hombros", "Tríceps", MAQUINA, LB),
            ex("Press Arnold", HOMBROS, "Hombros", "Tríceps", MANCUERNAS),
            ex("Elevaciones laterales", HOMBROS, "Deltoide lateral", "", MANCUERNAS),
            ex("Elevaciones frontales", HOMBROS, "Deltoide anterior", "", MANCUERNAS),
            ex("Remo al mentón en polea", HOMBROS, "Deltoide posterior", "Trapecio", POLEA),
            ex("Pájaros con mancuernas", HOMBROS, "Deltoide posterior", "Espalda media", MANCUERNAS),
            ex("Encogimientos en máquina", HOMBROS, "Trapecio", "", MAQUINA),

            // Brazos
            ex("Curl de bíceps con barra", BRAZOS, "Bíceps", "", BARRA),
            ex("Curl alterno con mancuernas", BRAZOS, "Bíceps", "", MANCUERNAS),
            ex("Curl en polea baja", BRAZOS, "Bíceps", "", POLEA),
            ex("Curl concentrado", BRAZOS, "Bíceps", "", MANCUERNAS),
            ex("Curl martillo", BRAZOS, "Bíceps", "Antebrazo", MANCUERNAS),
            ex("Extensión de tríceps en polea", BRAZOS, "Tríceps", "", POLEA),
            ex("Fondos en silla", BRAZOS, "Tríceps", "Pecho", PESO_CORPORAL, KG),
            ex("Press cerrado con barra", BRAZOS, "Tríceps", "Pecho", BARRA),

            // Core
            ex("Abdominales crunch", CORE, "Abdominales", "", PESO_CORPORAL, KG),
            ex("Plancha", CORE, "Core", "Hombros", PESO_CORPORAL, KG, "Se mide con el cronómetro.", TipoRegistro.TIEMPO),
            ex("Plancha lateral", CORE, "Oblicuos", "Core", PESO_CORPORAL, KG, "Se mide con el cronómetro.", TipoRegistro.TIEMPO),
            ex("Elevación de piernas", CORE, "Abdominales bajos", "", PESO_CORPORAL, KG),
            ex("Rueda abdominal", CORE, "Core", "Hombros", PESO_CORPORAL, KG),
            ex("Dead bug", CORE, "Core", "", PESO_CORPORAL, KG),
            ex("Giro ruso", CORE, "Oblicuos", "", KETTLEBELL),

            // Cuerpo completo
            ex("Sentadilla + press", CUERPO_COMPLETO, "Cuerpo completo", "Pecho, piernas", BARRA),
            ex("Burpees", CUERPO_COMPLETO, "Cuerpo completo", "", PESO_CORPORAL, KG),
            ex("Kettlebell swing", CUERPO_COMPLETO, "Glúteos", "Core, espalda", KETTLEBELL),
            ex("Clean and jerk", CUERPO_COMPLETO, "Cuerpo completo", "", BARRA),
            ex("Peso muerto con trap bar", CUERPO_COMPLETO, "Espalda baja", "Piernas", BARRA),

            // Cardio
            ex("Cinta de correr", CARDIO, "Cardio", "Piernas", CINTA, KG, "Registra duración en minutos."),
            ex("Bici estática", CARDIO, "Cardio", "Piernas", BICI, KG),
            ex("Remoergómetro", CARDIO, "Cardio", "Espalda, piernas", REMO, KG),
            ex("Elíptica", CARDIO, "Cardio", "Piernas", ELIPTICA, KG),
            ex("Escaladora", CARDIO, "Cardio", "Piernas", MAQUINA, KG),
            ex("Saltar la cuerda", CARDIO, "Cardio", "Piernas", PESO_CORPORAL, KG),

            // Movilidad
            ex("Estiramiento de pecho", MOVILIDAD, "Pecho", "", PESO_CORPORAL, KG),
            ex("Movilidad de cadera", MOVILIDAD, "Caderas", "", PESO_CORPORAL, KG),
            ex("Rotación torácica", MOVILIDAD, "Columna", "", PESO_CORPORAL, KG),
            ex("Flow de yoga", MOVILIDAD, "Cuerpo completo", "", PESO_CORPORAL, KG),
            ex("Foam roll de cuádriceps", MOVILIDAD, "Cuádriceps", "", BANDA, KG),
            ex("Estiramiento de isquiotibiales", MOVILIDAD, "Isquiotibiales", "", TRX, KG),
        )
    }
}
