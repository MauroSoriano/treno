package com.treno.app.data.progress

import com.treno.app.data.model.Pillar
import com.treno.app.data.model.WorkoutType
import com.treno.app.data.model.pillar

/** Una recomendación concreta para añadir ejercicios a las rutinas y subir de nivel el pilar. */
data class PillarTip(
    val title: String,
    val detail: String,
    val exercises: List<String>,
)

/** Guía de un pilar: cómo se gana XP, qué tipos entran y recomendaciones con ejercicios. */
data class PillarGuide(
    val pillar: Pillar,
    val title: String,
    val intro: String,
    val xpRules: List<String>,
    val types: List<WorkoutType>,
    val exampleExercises: List<String>,
    val tips: List<PillarTip>,
)

/** Tipos de entrenamiento que pertenecen a cada pilar (la misma regla que reparte la XP). */
fun workoutTypesForPillar(pillar: Pillar): List<WorkoutType> =
    WorkoutType.entries.filter { it != WorkoutType.DESCANSO && it.pillar() == pillar }

fun pillarGuide(pillar: Pillar): PillarGuide = when (pillar) {
    Pillar.FUERZA -> PillarGuide(
        pillar = Pillar.FUERZA,
        title = "Fuerza",
        intro = "Entrenas con peso y repeticiones. Cada serie de trabajo completada en una sesión terminada suma XP; los calentamientos no cuentan.",
        xpRules = listOf(
            "10 XP base por serie de trabajo completada",
            "+1 XP por cada 10 kg levantados (hasta +10 XP)",
            "+1 XP por repetición (hasta +12 XP) → hasta 32 XP por serie",
            "Un ejercicio de 3–4 series con buen peso suma unos 80–120 XP",
            "Solo cuentan sesiones finalizadas; nunca se resta XP",
        ),
        types = workoutTypesForPillar(Pillar.FUERZA),
        exampleExercises = listOf(
            "Press banca con barra",
            "Sentadilla con barra",
            "Peso muerto",
            "Remo con barra",
            "Press militar con barra",
            "Dominadas",
        ),
        tips = listOf(
            PillarTip(
                title = "Abre tu día con un ejercicio básico",
                detail = "Elige un multiarticular al inicio de la rutina y haz 3–4 series de 6–10 reps: es el que más peso mueve y el que más XP aporta.",
                exercises = listOf("Press banca con barra", "Sentadilla con barra", "Peso muerto", "Remo con barra"),
            ),
            PillarTip(
                title = "Cierra con 1–2 accesorios",
                detail = "Añade un ejercicio de máquina o polea de 3 series de 10–12 reps para sumar series de trabajo sin alargar demasiado la sesión.",
                exercises = listOf("Jalón abierto en polea", "Prensa de piernas", "Elevaciones laterales", "Curl de bíceps con barra"),
            ),
            PillarTip(
                title = "Un día corto de fuerza también cuenta",
                detail = "Si es un día fuera de plan, lanza un entrenamiento rápido de Fuerza con 3 ejercicios (por ejemplo, Press banca + Remo con barra + Press militar). La sesión terminada suma XP igual.",
                exercises = listOf("Press banca con barra", "Remo con barra", "Press militar con barra"),
            ),
            PillarTip(
                title = "Sube peso o repeticiones",
                detail = "El tope de XP por serie es 32: en vez de añadir series sin fin, sube el peso o las repeticiones de tus 3–4 series principales.",
                exercises = listOf("Sentadilla con barra", "Press banca con barra", "Peso muerto rumano"),
            ),
        ),
    )

    Pillar.CARDIO -> PillarGuide(
        pillar = Pillar.CARDIO,
        title = "Cardio",
        intro = "Registra el tiempo en minutos: cada minuto de cardio suma XP y cuenta para la recomendación semanal de 150 minutos.",
        xpRules = listOf(
            "5 XP por minuto registrado",
            "20 min en cinta o bici = 100 XP; 30 min = 150 XP",
            "Cuenta cualquier ejercicio de tipo Cardio (cinta, bici, remo, elíptica, escaladora, cuerda)",
            "Solo cuentan sesiones finalizadas; nunca se resta XP",
        ),
        types = workoutTypesForPillar(Pillar.CARDIO),
        exampleExercises = listOf(
            "Cinta de correr",
            "Bici estática",
            "Remoergómetro",
            "Elíptica",
            "Escaladora",
            "Saltar la cuerda",
        ),
        tips = listOf(
            PillarTip(
                title = "Añade 10–15 min al final de tu día de fuerza",
                detail = "Incluye un ejercicio de cardio al final de la sesión (por ejemplo, Cinta de correr o Bici estática) y registra los minutos. Suma XP de Cardio sin necesitar otro día.",
                exercises = listOf("Cinta de correr", "Bici estática"),
            ),
            PillarTip(
                title = "Días de descanso activo",
                detail = "En un día de descanso, un entrenamiento rápido de Cardio de 20–30 min suma XP y no rompe la racha.",
                exercises = listOf("Elíptica", "Remoergómetro", "Escaladora"),
            ),
            PillarTip(
                title = "Elige lo que te resulte cómodo",
                detail = "Cinta o bici para ritmo constante; remo o elíptica para trabajar todo el cuerpo; la cuerda para sesiones cortas e intensas.",
                exercises = listOf("Cinta de correr", "Remoergómetro", "Saltar la cuerda"),
            ),
            PillarTip(
                title = "Acumula 150 min por semana",
                detail = "Reparte los minutos en 5 días de 30 min (o 3 de 50). En Progreso ves cuántos minutos llevas frente a la recomendación semanal.",
                exercises = listOf("Bici estática", "Cinta de correr"),
            ),
        ),
    )

    Pillar.ENFOQUE -> PillarGuide(
        pillar = Pillar.ENFOQUE,
        title = "Enfoque",
        intro = "Combina movilidad y core: cuida cómo te mueves y fortalece tu zona media. Cada minuto de movilidad o serie de core suma XP.",
        xpRules = listOf(
            "Movilidad: 8 XP por minuto (15 min = 120 XP)",
            "Core: 10 XP base por serie + 1 XP por repetición (hasta +12) → 12–22 XP por serie",
            "Los calentamientos no cuentan; solo sesiones terminadas",
            "Nunca se resta XP",
        ),
        types = workoutTypesForPillar(Pillar.ENFOQUE),
        exampleExercises = listOf(
            "Plancha",
            "Abdominales crunch",
            "Elevación de piernas",
            "Dead bug",
            "Estiramiento de pecho",
            "Movilidad de cadera",
        ),
        tips = listOf(
            PillarTip(
                title = "Termina con 10–15 min de movilidad",
                detail = "Añade Estiramiento de pecho, Movilidad de cadera o Rotación torácica al final de una sesión de fuerza. Cuenta como XP de Enfoque y ayuda a tu recuperación.",
                exercises = listOf("Estiramiento de pecho", "Movilidad de cadera", "Rotación torácica"),
            ),
            PillarTip(
                title = "Un bloque corto de core",
                detail = "Añade 2–3 ejercicios de core de 2–3 series de 10–15 reps en días de fuerza o de descanso.",
                exercises = listOf("Plancha", "Dead bug", "Elevación de piernas"),
            ),
            PillarTip(
                title = "Rutina rápida de 15–20 min",
                detail = "Si hoy toca descanso, elige un entrenamiento rápido de Movilidad: Flow de yoga o Foam roll de cuádriceps y estiramiento de isquiotibiales.",
                exercises = listOf("Flow de yoga", "Foam roll de cuádriceps", "Estiramiento de isquiotibiales"),
            ),
            PillarTip(
                title = "Constancia semanal",
                detail = "Bastan 2–3 bloques de 10 min por semana; no necesitas días completos dedicados. En Progreso llevas el seguimiento de 20 min semanales.",
                exercises = listOf("Movilidad de cadera", "Plancha"),
            ),
        ),
    )
}
