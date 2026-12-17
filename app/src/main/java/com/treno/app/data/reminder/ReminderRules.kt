package com.treno.app.data.reminder

import java.time.Instant
import java.time.LocalTime
import java.time.ZoneId
import java.util.Locale

/** Próximo instante (milisegundos) en que deben ser las [hora]:[minuto] a partir de [nowMillis]. */
fun nextReminderMillis(
    nowMillis: Long,
    hora: Int,
    minuto: Int,
    zone: ZoneId = ZoneId.systemDefault(),
): Long {
    val h = hora.coerceIn(0, 23)
    val m = minuto.coerceIn(0, 59)
    val ahora = Instant.ofEpochMilli(nowMillis).atZone(zone)
    val objetivoHoy = ahora.with(LocalTime.of(h, m)).withSecond(0).withNano(0)
    return if (objetivoHoy.isAfter(ahora)) {
        objetivoHoy.toInstant().toEpochMilli()
    } else {
        objetivoHoy.plusDays(1).toInstant().toEpochMilli()
    }
}

/** Hora local a la que se envía el resumen semanal (domingo). */
const val WEEKLY_SUMMARY_HOUR = 20

/**
 * Próximo domingo a las [hour]:00 a partir de [nowMillis]. Si hoy es domingo y aún no han
 * pasado las [hour], el resumen se envía hoy mismo; si no, el domingo siguiente.
 */
fun nextWeeklySummaryMillis(
    nowMillis: Long,
    zone: ZoneId = ZoneId.systemDefault(),
    hour: Int = WEEKLY_SUMMARY_HOUR,
): Long {
    val ahora = Instant.ofEpochMilli(nowMillis).atZone(zone)
    val diasHastaDomingo = (java.time.DayOfWeek.SUNDAY.value - ahora.dayOfWeek.value + 7) % 7
    var objetivo = ahora.plusDays(diasHastaDomingo.toLong())
        .with(LocalTime.of(hour.coerceIn(0, 23), 0))
        .withSecond(0).withNano(0)
    if (!objetivo.isAfter(ahora)) objetivo = objetivo.plusWeeks(1)
    return objetivo.toInstant().toEpochMilli()
}

/** Texto de hora "20:30" con dos dígitos. */
fun formatReminderTime(hora: Int, minuto: Int): String =
    String.format(Locale.ROOT, "%02d:%02d", hora.coerceIn(0, 23), minuto.coerceIn(0, 59))

/** Desplaza los minutos en [deltaMinutos] (en pasos de 15) dentro de 0:00–23:45. */
fun shiftReminderMinute(hora: Int, minuto: Int, deltaMinutos: Int): Pair<Int, Int> {
    val total = (hora.coerceIn(0, 23) * 60 + minuto.coerceIn(0, 59) + deltaMinutos)
        .coerceIn(0, 23 * 60 + 45)
    val redondeado = (total / 15) * 15
    return (redondeado / 60) to (redondeado % 60)
}

/** Suma [deltaHoras] a la hora manteniendo los minutos, sin dar la vuelta. */
fun shiftReminderHour(hora: Int, minuto: Int, deltaHoras: Int): Pair<Int, Int> =
    (hora.coerceIn(0, 23) + deltaHoras).coerceIn(0, 23) to minuto.coerceIn(0, 59)
