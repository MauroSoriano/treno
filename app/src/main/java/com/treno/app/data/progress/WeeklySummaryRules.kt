package com.treno.app.data.progress

/** Resumen de la semana en curso (lunes–domingo) para la tarjeta de Progreso y la notificación. */
data class WeeklySummary(
    val mondayEpochDay: Long,
    val sessionsCount: Int,
    val goal: Int,
    val totalMinutes: Int,
    val calories: Int,
    val volumeKg: Double,
    val strengthDays: Int,
    val cardioMinutes: Int,
    val focusMinutes: Int,
) {
    val achieved: Boolean get() = sessionsCount >= goal
    val remaining: Int get() = (goal - sessionsCount).coerceAtLeast(0)
}

fun weeklySummaryFor(week: WeekActivity, volumeKg: Double, goal: Int): WeeklySummary = WeeklySummary(
    mondayEpochDay = week.mondayEpochDay,
    sessionsCount = week.sessionsCount,
    goal = goal.coerceIn(1, 7),
    totalMinutes = week.totalMinutes,
    calories = week.calories,
    volumeKg = volumeKg,
    strengthDays = week.strengthDays,
    cardioMinutes = week.cardioMinutes,
    focusMinutes = week.focusMinutes,
)

/** Texto de una línea para la notificación del resumen semanal. */
fun weeklySummaryNotificationText(summary: WeeklySummary): String {
    val base = "${summary.sessionsCount}/${summary.goal} sesiones · ${summary.totalMinutes} min · ${summary.calories} kcal"
    return if (summary.achieved) {
        "$base · ¡Objetivo semanal cumplido!"
    } else {
        "$base · Aún te faltan ${summary.remaining} sesiones para tu objetivo."
    }
}

/** Título de la notificación del resumen semanal. */
fun weeklySummaryNotificationTitle(): String = "Tu semana en Treno"
