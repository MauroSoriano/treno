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
    /** Número de ejercicios del catálogo original (1.0/1.1); los siguientes se añaden como novedades. */
    const val LEGACY_COUNT = 71

    /** Ejercicios añadidos después del catálogo original; se sincronizan en instalaciones existentes. */
    fun addedList(): List<ExerciseEntity> = seedList().drop(LEGACY_COUNT)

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
            val notasFinales = notas.ifBlank {
                if (registro == TipoRegistro.TIEMPO && tipo != CARDIO && tipo != MOVILIDAD) {
                    "Isométrico: se mide con el cronómetro."
                } else ""
            }
            return ExerciseEntity(
                nombre = nombre,
                tipo = tipo,
                musculoPrincipal = musculo,
                musculosSecundarios = secundarios,
                equipo = equipo,
                unidades = unidades,
                notas = notasFinales,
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

            // ------------------------- Ampliación de biblioteca (v1.2) -------------------------

            // Pecho
            ex("Press banca inclinado con barra", PECHO, "Pecho superior", "Hombros, tríceps", BARRA),
            ex("Press banca declinado con mancuernas", PECHO, "Pecho inferior", "Tríceps", MANCUERNAS),
            ex("Press de pecho en máquina", PECHO, "Pecho", "Tríceps, hombros", MAQUINA, LB),
            ex("Press inclinado en máquina", PECHO, "Pecho superior", "Hombros, tríceps", MAQUINA),
            ex("Press declinado en máquina", PECHO, "Pecho inferior", "Tríceps", MAQUINA),
            ex("Press de pecho en Smith", PECHO, "Pecho", "Tríceps, hombros", SMITH),
            ex("Press de suelo con mancuernas", PECHO, "Pecho", "Tríceps", MANCUERNAS),
            ex("Aperturas inclinadas con mancuernas", PECHO, "Pecho superior", "", MANCUERNAS),
            ex("Aperturas en máquina", PECHO, "Pecho", "", MAQUINA, LB),
            ex("Aperturas en polea alta", PECHO, "Pecho inferior", "", POLEA),
            ex("Flexiones inclinadas", PECHO, "Pecho superior", "Tríceps, hombros", PESO_CORPORAL, KG),
            ex("Flexiones declinadas", PECHO, "Pecho superior", "Hombros, tríceps", PESO_CORPORAL, KG),
            ex("Flexiones diamante", PECHO, "Pecho", "Tríceps", PESO_CORPORAL, KG),
            ex("Flexiones con palmada", PECHO, "Pecho", "Tríceps, core", PESO_CORPORAL, KG),
            ex("Fondos en máquina asistida", PECHO, "Pecho inferior", "Tríceps", MAQUINA, KG),
            ex("Fondos con lastre", PECHO, "Pecho inferior", "Tríceps", PESO_CORPORAL, KG),
            ex("Pullover en polea alta", PECHO, "Pecho", "Dorsal ancho, tríceps", POLEA),
            ex("Isométrico: Press de pecho en máquina", PECHO, "Pecho", "Tríceps", MAQUINA),
            ex("Isométrico: Flexión en pared", PECHO, "Pecho", "Tríceps, core", PESO_CORPORAL, KG),
            ex("Isométrico: Apertura con mancuernas", PECHO, "Pecho", "", MANCUERNAS),

            // Espalda
            ex("Remo con barra T", ESPALDA, "Espalda media", "Bíceps, core", BARRA),
            ex("Remo en barra a una mano", ESPALDA, "Dorsal ancho", "Bíceps", BARRA),
            ex("Remo a una mano con mancuerna", ESPALDA, "Dorsal ancho", "Bíceps, core", MANCUERNAS),
            ex("Remo con mancuernas a dos manos", ESPALDA, "Espalda media", "Bíceps", MANCUERNAS),
            ex("Remo en máquina agarre neutro", ESPALDA, "Espalda media", "Bíceps", MAQUINA),
            ex("Remo sentado en polea alta", ESPALDA, "Espalda media", "Bíceps", POLEA),
            ex("Remo en polea a una mano", ESPALDA, "Dorsal ancho", "Bíceps", POLEA),
            ex("Jalón unilateral en polea", ESPALDA, "Dorsal ancho", "Bíceps", POLEA),
            ex("Jalón con agarre neutro", ESPALDA, "Dorsal ancho", "Bíceps", POLEA),
            ex("Dominadas con agarre neutro", ESPALDA, "Dorsal ancho", "Bíceps, core", PESO_CORPORAL, KG),
            ex("Dominadas supinas", ESPALDA, "Dorsal ancho", "Bíceps", PESO_CORPORAL, KG),
            ex("Dominadas asistidas en máquina", ESPALDA, "Dorsal ancho", "Bíceps", MAQUINA, KG),
            ex("Dominadas con lastre", ESPALDA, "Dorsal ancho", "Bíceps, core", PESO_CORPORAL, KG),
            ex("Extensiones de espalda en banco", ESPALDA, "Espalda baja", "Glúteos, isquiotibiales", PESO_CORPORAL, KG),
            ex("Extensiones de espalda en máquina", ESPALDA, "Espalda baja", "Glúteos", MAQUINA),
            ex("Buenos días con barra", ESPALDA, "Espalda baja", "Isquiotibiales, glúteos", BARRA),
            ex("Peso muerto sumo", ESPALDA, "Espalda baja", "Glúteos, cuádriceps", BARRA),
            ex("Peso muerto con mancuernas", ESPALDA, "Espalda baja", "Glúteos, isquiotibiales", MANCUERNAS),
            ex("Remo alto con barra", ESPALDA, "Espalda alta", "Trapecio, bíceps", BARRA),
            ex("Face pull en polea", ESPALDA, "Deltoide posterior", "Trapecio, manguito rotador", POLEA),
            ex("Superman isométrico", ESPALDA, "Espalda baja", "Glúteos, core", PESO_CORPORAL, KG),
            ex("Isométrico: Remo en polea", ESPALDA, "Espalda media", "Bíceps", POLEA),
            ex("Isométrico: Jalón en polea", ESPALDA, "Dorsal ancho", "Bíceps", POLEA),
            ex("Isométrico: Dominada en barra", ESPALDA, "Dorsal ancho", "Bíceps, antebrazo", PESO_CORPORAL, KG),

            // Piernas
            ex("Sentadilla frontal con barra", PIERNAS, "Cuádriceps", "Glúteos, core", BARRA),
            ex("Sentadilla búlgara con mancuernas", PIERNAS, "Cuádriceps", "Glúteos", MANCUERNAS),
            ex("Sentadilla sumo con mancuerna", PIERNAS, "Glúteos", "Aductores, cuádriceps", MANCUERNAS),
            ex("Sentadilla hack en máquina", PIERNAS, "Cuádriceps", "Glúteos", PRENSA, LB),
            ex("Sentadilla pistola", PIERNAS, "Cuádriceps", "Glúteos, core", PESO_CORPORAL, KG),
            ex("Sentadilla con salto", PIERNAS, "Cuádriceps", "Glúteos, gemelos", PESO_CORPORAL, KG),
            ex("Zancada atrás con mancuernas", PIERNAS, "Cuádriceps", "Glúteos", MANCUERNAS),
            ex("Zancada caminando con mancuernas", PIERNAS, "Cuádriceps", "Glúteos", MANCUERNAS),
            ex("Step up con mancuernas", PIERNAS, "Cuádriceps", "Glúteos", MANCUERNAS),
            ex("Peso muerto rumano con mancuernas", PIERNAS, "Isquiotibiales", "Glúteos, espalda baja", MANCUERNAS),
            ex("Peso muerto a una pierna con mancuerna", PIERNAS, "Isquiotibiales", "Glúteos, core", MANCUERNAS),
            ex("Curl femoral con mancuerna tumbado", PIERNAS, "Isquiotibiales", "", MANCUERNAS),
            ex("Curl femoral con mancuerna de pie", PIERNAS, "Isquiotibiales", "", MANCUERNAS),
            ex("Extensión de cuádriceps a una pierna en máquina", PIERNAS, "Cuádriceps", "", MAQUINA),
            ex("Patada de glúteo en polea", PIERNAS, "Glúteos", "Isquiotibiales", POLEA),
            ex("Patada de glúteo en máquina", PIERNAS, "Glúteos", "Isquiotibiales", MAQUINA),
            ex("Abducción de cadera en máquina", PIERNAS, "Glúteo medio", "", MAQUINA),
            ex("Aducción de cadera en máquina", PIERNAS, "Aductores", "", MAQUINA),
            ex("Hip thrust con mancuerna", PIERNAS, "Glúteos", "Isquiotibiales", MANCUERNAS),
            ex("Puente de glúteo a una pierna", PIERNAS, "Glúteos", "Isquiotibiales, core", PESO_CORPORAL, KG),
            ex("Elevación de gemelos en Smith", PIERNAS, "Gemelos", "", SMITH),
            ex("Elevación de gemelos sentado en máquina", PIERNAS, "Sóleo", "Gemelos", MAQUINA),
            ex("Elevación de gemelos con mancuerna a una pierna", PIERNAS, "Gemelos", "", MANCUERNAS),
            ex("Elevación de gemelos de pie en máquina", PIERNAS, "Gemelos", "", MAQUINA),
            ex("Sentadilla isométrica en pared", PIERNAS, "Cuádriceps", "Glúteos, core", PESO_CORPORAL, KG),
            ex("Zancada isométrica con mancuernas", PIERNAS, "Cuádriceps", "Glúteos", MANCUERNAS),
            ex("Isométrico: Prensa en máquina", PIERNAS, "Cuádriceps", "Glúteos", PRENSA),
            ex("Isométrico: Extensión de cuádriceps en máquina", PIERNAS, "Cuádriceps", "", MAQUINA),
            ex("Elevación de gemelos isométrica", PIERNAS, "Gemelos", "", PESO_CORPORAL, KG),

            // Hombros
            ex("Press militar con mancuernas", HOMBROS, "Hombros", "Tríceps, core", MANCUERNAS),
            ex("Press de hombros en Smith", HOMBROS, "Hombros", "Tríceps", SMITH),
            ex("Press de hombros en polea", HOMBROS, "Hombros", "Tríceps", POLEA),
            ex("Press con mancuernas sentado", HOMBROS, "Hombros", "Tríceps", MANCUERNAS),
            ex("Elevaciones laterales en polea", HOMBROS, "Deltoide lateral", "", POLEA),
            ex("Elevaciones laterales en máquina", HOMBROS, "Deltoide lateral", "", MAQUINA),
            ex("Elevaciones laterales inclinado con mancuerna", HOMBROS, "Deltoide lateral", "", MANCUERNAS),
            ex("Elevaciones frontales en polea", HOMBROS, "Deltoide anterior", "", POLEA),
            ex("Elevaciones frontales con barra", HOMBROS, "Deltoide anterior", "", BARRA),
            ex("Elevaciones frontales en máquina", HOMBROS, "Deltoide anterior", "", MAQUINA),
            ex("Pájaros en máquina", HOMBROS, "Deltoide posterior", "Espalda alta", MAQUINA),
            ex("Pájaros en polea", HOMBROS, "Deltoide posterior", "Espalda alta", POLEA),
            ex("Remo al mentón con mancuernas", HOMBROS, "Deltoide lateral", "Trapecio", MANCUERNAS),
            ex("Remo al mentón con barra", HOMBROS, "Deltoide lateral", "Trapecio", BARRA),
            ex("Rotaciones externas con mancuerna", HOMBROS, "Manguito rotador", "", MANCUERNAS),
            ex("Rotaciones externas en polea", HOMBROS, "Manguito rotador", "", POLEA),
            ex("Encogimientos con barra", HOMBROS, "Trapecio", "", BARRA),
            ex("Encogimientos con mancuernas", HOMBROS, "Trapecio", "", MANCUERNAS),
            ex("Isométrico: Press de hombros en máquina", HOMBROS, "Hombros", "Tríceps", MAQUINA),
            ex("Isométrico: Elevación lateral con mancuerna", HOMBROS, "Deltoide lateral", "", MANCUERNAS),
            ex("Isométrico: Pájaro con mancuernas", HOMBROS, "Deltoide posterior", "", MANCUERNAS),
            ex("Isométrico: Encogimiento con barra", HOMBROS, "Trapecio", "", BARRA),

            // Brazos (bíceps, tríceps y antebrazo)
            ex("Curl con mancuernas sentado", BRAZOS, "Bíceps", "", MANCUERNAS),
            ex("Curl con mancuernas de pie", BRAZOS, "Bíceps", "", MANCUERNAS),
            ex("Curl en banco Scott con barra", BRAZOS, "Bíceps", "", BARRA),
            ex("Curl en banco Scott con mancuerna", BRAZOS, "Bíceps", "", MANCUERNAS),
            ex("Curl en máquina", BRAZOS, "Bíceps", "", MAQUINA),
            ex("Curl en polea alta", BRAZOS, "Bíceps", "", POLEA),
            ex("Curl con barra Z", BRAZOS, "Bíceps", "Antebrazo", BARRA),
            ex("Curl de bíceps con banda", BRAZOS, "Bíceps", "", BANDA),
            ex("Curl inverso con barra", BRAZOS, "Antebrazo", "Bíceps", BARRA),
            ex("Curl predicador en máquina", BRAZOS, "Bíceps", "", MAQUINA),
            ex("Curl 21 con barra", BRAZOS, "Bíceps", "", BARRA),
            ex("Curl de bíceps en TRX", BRAZOS, "Bíceps", "Core", TRX),
            ex("Isométrico: Curl con mancuerna", BRAZOS, "Bíceps", "", MANCUERNAS),
            ex("Isométrico: Curl en polea", BRAZOS, "Bíceps", "", POLEA),

            ex("Extensión de tríceps con barra en polea", BRAZOS, "Tríceps", "", POLEA),
            ex("Extensión de tríceps con cuerda en polea", BRAZOS, "Tríceps", "", POLEA),
            ex("Extensión de tríceps sobre la cabeza con mancuerna", BRAZOS, "Tríceps", "", MANCUERNAS),
            ex("Extensión de tríceps sobre la cabeza en polea", BRAZOS, "Tríceps", "", POLEA),
            ex("Extensión de tríceps a una mano en polea", BRAZOS, "Tríceps", "", POLEA),
            ex("Press francés con barra", BRAZOS, "Tríceps", "", BARRA),
            ex("Press francés con mancuernas", BRAZOS, "Tríceps", "", MANCUERNAS),
            ex("Patada de tríceps con mancuerna", BRAZOS, "Tríceps", "", MANCUERNAS),
            ex("Patada de tríceps en polea", BRAZOS, "Tríceps", "", POLEA),
            ex("Extensión de tríceps en máquina", BRAZOS, "Tríceps", "", MAQUINA),
            ex("Fondos de tríceps en máquina asistida", BRAZOS, "Tríceps", "Pecho, hombros", MAQUINA, KG),
            ex("Fondos de tríceps en banco con lastre", BRAZOS, "Tríceps", "Pecho, hombros", PESO_CORPORAL, KG),
            ex("Flexiones cerradas para tríceps", BRAZOS, "Tríceps", "Pecho", PESO_CORPORAL, KG),
            ex("Extensión de tríceps en TRX", BRAZOS, "Tríceps", "Core", TRX),
            ex("Extensión de tríceps con banda", BRAZOS, "Tríceps", "", BANDA),
            ex("Isométrico: Extensión de tríceps en polea", BRAZOS, "Tríceps", "", POLEA),
            ex("Isométrico: Press francés con mancuernas", BRAZOS, "Tríceps", "", MANCUERNAS),

            ex("Curl de muñeca con barra", BRAZOS, "Antebrazo", "", BARRA),
            ex("Curl de muñeca con mancuernas", BRAZOS, "Antebrazo", "", MANCUERNAS),
            ex("Curl de muñeca en polea baja", BRAZOS, "Antebrazo", "", POLEA),
            ex("Curl de muñeca invertido con barra", BRAZOS, "Antebrazo", "", BARRA),
            ex("Curl de muñeca invertido con mancuernas", BRAZOS, "Antebrazo", "", MANCUERNAS),
            ex("Curl de antebrazo en máquina", BRAZOS, "Antebrazo", "", MAQUINA),
            ex("Curl inverso con polea baja", BRAZOS, "Antebrazo", "Bíceps", POLEA),
            ex("Rodillo de muñeca con barra", BRAZOS, "Antebrazo", "", BARRA),
            ex("Rotación de muñeca con mancuerna", BRAZOS, "Antebrazo", "", MANCUERNAS),
            ex("Extensión de dedos con banda elástica", BRAZOS, "Antebrazo", "", BANDA),
            ex("Paseo del granjero con mancuernas", BRAZOS, "Antebrazo", "Core, trapecio", MANCUERNAS),
            ex("Paseo del granjero con kettlebells", BRAZOS, "Antebrazo", "Core, trapecio", KETTLEBELL),
            ex("Cuelgue en barra", BRAZOS, "Antebrazo", "Dorsal ancho, hombros", PESO_CORPORAL, KG),
            ex("Agarre isométrico con mancuerna", BRAZOS, "Antebrazo", "", MANCUERNAS),
            ex("Isométrico: Curl de muñeca con barra", BRAZOS, "Antebrazo", "", BARRA),
            ex("Apretón isométrico de agarre", BRAZOS, "Antebrazo", "", Equipment.OTRO, KG),

            // Core
            ex("Plancha con toque de hombros", CORE, "Core", "Hombros, tríceps", PESO_CORPORAL, KG),
            ex("Plancha con elevación de pierna", CORE, "Core", "Glúteos, hombros", PESO_CORPORAL, KG),
            ex("Plancha invertida", CORE, "Core", "Hombros, glúteos", PESO_CORPORAL, KG),
            ex("Plancha lateral con elevación de cadera", CORE, "Oblicuos", "Core, glúteo medio", PESO_CORPORAL, KG),
            ex("Plancha Copenhague", CORE, "Oblicuos", "Aductores, core", PESO_CORPORAL, KG),
            ex("Hollow hold", CORE, "Core", "Abdominales", PESO_CORPORAL, KG),
            ex("L-sit en paralelas", CORE, "Core", "Abdominales, hombros", PESO_CORPORAL, KG),
            ex("Pallof press isométrico en polea", CORE, "Oblicuos", "Core", POLEA),
            ex("Crunch en polea alta arrodillado", CORE, "Abdominales", "", POLEA),
            ex("Crunch en máquina", CORE, "Abdominales", "", MAQUINA),
            ex("Elevación de rodillas en barra", CORE, "Abdominales bajos", "Core, agarre", PESO_CORPORAL, KG),
            ex("Elevación de piernas en barra", CORE, "Abdominales bajos", "Core, agarre", PESO_CORPORAL, KG),
            ex("Elevación de piernas en máquina", CORE, "Abdominales bajos", "", MAQUINA),
            ex("Toques de talón", CORE, "Oblicuos", "Abdominales", PESO_CORPORAL, KG),
            ex("Bicicleta abdominal", CORE, "Oblicuos", "Abdominales", PESO_CORPORAL, KG),
            ex("Mountain climbers", CORE, "Core", "Hombros, piernas", PESO_CORPORAL, KG),
            ex("Giro ruso con mancuerna", CORE, "Oblicuos", "Core", MANCUERNAS),
            ex("V-ups", CORE, "Abdominales", "Core", PESO_CORPORAL, KG),
            ex("Dead bug con banda", CORE, "Core", "", BANDA, KG),
            ex("Bird dog", CORE, "Core", "Glúteos, espalda baja", PESO_CORPORAL, KG),
            ex("Leñador en polea", CORE, "Oblicuos", "Core, hombros", POLEA),
            ex("Abdominales declinados", CORE, "Abdominales", "Core", PESO_CORPORAL, KG),
            ex("Crunch con mancuerna", CORE, "Abdominales", "Core", MANCUERNAS),

            // Cuerpo completo
            ex("Thruster con mancuernas", CUERPO_COMPLETO, "Cuerpo completo", "Pecho, piernas, hombros", MANCUERNAS),
            ex("Snatch con kettlebell", CUERPO_COMPLETO, "Cuerpo completo", "Hombros, core", KETTLEBELL),
            ex("Clean con mancuernas", CUERPO_COMPLETO, "Cuerpo completo", "Piernas, espalda", MANCUERNAS),
            ex("Swing con kettlebell a una mano", CUERPO_COMPLETO, "Glúteos", "Core, espalda", KETTLEBELL),
            ex("Swing con mancuerna", CUERPO_COMPLETO, "Glúteos", "Core, espalda", MANCUERNAS),
            ex("Sentadilla + press con mancuernas", CUERPO_COMPLETO, "Cuerpo completo", "Piernas, hombros", MANCUERNAS),
            ex("Peso muerto + remo con mancuernas", CUERPO_COMPLETO, "Cuerpo completo", "Espalda, glúteos", MANCUERNAS),
            ex("Burpee con flexión", CUERPO_COMPLETO, "Cuerpo completo", "Pecho, piernas, core", PESO_CORPORAL, KG),
            ex("Burpee con salto", CUERPO_COMPLETO, "Cuerpo completo", "Piernas, core", PESO_CORPORAL, KG),
            ex("Renegade row con mancuernas", CUERPO_COMPLETO, "Core", "Espalda, hombros", MANCUERNAS),
            ex("Cuerdas de batalla", CUERPO_COMPLETO, "Cuerpo completo", "Hombros, core", Equipment.OTRO, KG),
            ex("Lanzamiento de balón a pared", CUERPO_COMPLETO, "Cuerpo completo", "Piernas, hombros", Equipment.OTRO, KG),
            ex("Empuje de trineo", CUERPO_COMPLETO, "Piernas", "Core, hombros", Equipment.OTRO, KG),

            // Cardio
            ex("Cinta de correr en pendiente", CARDIO, "Cardio", "Piernas, glúteos", CINTA, KG),
            ex("Caminata rápida en cinta", CARDIO, "Cardio", "Piernas", CINTA, KG),
            ex("Correr al aire libre", CARDIO, "Cardio", "Piernas, core", PESO_CORPORAL, KG),
            ex("Caminata al aire libre", CARDIO, "Cardio", "Piernas", PESO_CORPORAL, KG),
            ex("Bicicleta de spinning", CARDIO, "Cardio", "Piernas", BICI, KG),
            ex("Bici de montaña", CARDIO, "Cardio", "Piernas, core", BICI, KG),
            ex("Saltos de tijera", CARDIO, "Cardio", "Piernas, hombros", PESO_CORPORAL, KG),
            ex("Saltar la cuerda doble", CARDIO, "Cardio", "Piernas, hombros", PESO_CORPORAL, KG),
            ex("Boxeo con sombra", CARDIO, "Cardio", "Hombros, core", PESO_CORPORAL, KG),
            ex("Golpeo de saco", CARDIO, "Cardio", "Hombros, core", Equipment.OTRO, KG),
            ex("Máquina de esquí (SkiErg)", CARDIO, "Cardio", "Espalda, piernas", REMO, KG),
            ex("Subida de escalones", CARDIO, "Cardio", "Piernas, glúteos", PESO_CORPORAL, KG),

            // Movilidad
            ex("Movilidad de tobillo", MOVILIDAD, "Tobillos", "", PESO_CORPORAL, KG),
            ex("Movilidad de hombro con banda", MOVILIDAD, "Hombros", "", BANDA, KG),
            ex("Movilidad torácica con foam roller", MOVILIDAD, "Columna", "Pecho, hombros", Equipment.OTRO, KG),
            ex("Estiramiento de flexor de cadera", MOVILIDAD, "Caderas", "Cuádriceps", PESO_CORPORAL, KG),
            ex("Estiramiento de glúteo", MOVILIDAD, "Glúteos", "Caderas", PESO_CORPORAL, KG),
            ex("Estiramiento de cuádriceps de pie", MOVILIDAD, "Cuádriceps", "Caderas", PESO_CORPORAL, KG),
            ex("Estiramiento de gemelos en pared", MOVILIDAD, "Gemelos", "Tobillos", PESO_CORPORAL, KG),
            ex("Estiramiento de dorsal en TRX", MOVILIDAD, "Dorsal ancho", "Hombros", TRX, KG),
            ex("Movilidad de muñeca", MOVILIDAD, "Muñecas", "Antebrazo", PESO_CORPORAL, KG),
            ex("Movilidad de cadera 90/90", MOVILIDAD, "Caderas", "Glúteos", PESO_CORPORAL, KG),
            ex("Movilidad de columna gato-vaca", MOVILIDAD, "Columna", "Core", PESO_CORPORAL, KG),
            ex("Estiramiento de isquiotibiales con banda", MOVILIDAD, "Isquiotibiales", "Caderas", BANDA, KG),
            ex("Movilidad de cadera con banda", MOVILIDAD, "Caderas", "Glúteos", BANDA, KG),
            ex("Estiramiento de hombro en TRX", MOVILIDAD, "Hombros", "Pecho", TRX, KG),
            ex("Movilidad de cuello y trapecio", MOVILIDAD, "Cuello", "Trapecio", PESO_CORPORAL, KG),
            ex("Movilidad de columna torácica en cuadrupedia", MOVILIDAD, "Columna", "Hombros", PESO_CORPORAL, KG),
        )
    }
}
