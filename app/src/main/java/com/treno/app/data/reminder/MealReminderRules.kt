package com.treno.app.data.reminder

import com.treno.app.data.entity.MealEntryEntity
import com.treno.app.data.entity.MealReminderEntity
import com.treno.app.data.model.TipoComida
import java.time.Instant
import java.time.ZoneId
import kotlin.math.roundToInt

/**
 * Franja de recordatorio de una comida: hora de inicio del aviso y, opcionalmente, hora de fin
 * de la ventana en la que se puede registrar esa comida (se muestra en la notificación).
 */
data class MealReminderSlot(
    val id: Int = 0,
    val orden: Int = 0,
    val tipoComida: TipoComida,
    val etiqueta: String,
    val hora: Int,
    val minuto: Int,
    val horaFin: Int? = null,
    val minutoFin: Int? = null,
    val activo: Boolean = true,
) {
    val horaTexto: String get() = formatReminderTime(hora, minuto)
    val finTexto: String? get() = if (horaFin != null && minutoFin != null) formatReminderTime(horaFin, minutoFin) else null
    val tieneFin: Boolean get() = horaFin != null && minutoFin != null
    /** «13:00» o «13:00–15:00». */
    val horarioTexto: String get() = finTexto?.let { "$horaTexto–$it" } ?: horaTexto
}

/** Configuración completa de recordatorios de comidas (interruptor general + franjas). */
data class MealReminderConfig(
    val activo: Boolean = false,
    val slots: List<MealReminderSlot> = emptyList(),
    val comidasPorDia: Int = 3,
)

fun MealReminderEntity.aSlot(): MealReminderSlot = MealReminderSlot(
    id = id, orden = orden, tipoComida = tipoComida, etiqueta = etiqueta,
    hora = hora, minuto = minuto, horaFin = horaFin, minutoFin = minutoFin, activo = activo,
)

fun MealReminderSlot.aEntidad(): MealReminderEntity = MealReminderEntity(
    id = id, orden = orden, tipoComida = tipoComida, etiqueta = etiqueta,
    hora = hora, minuto = minuto, horaFin = horaFin, minutoFin = minutoFin, activo = activo,
)

private val PLANTILLAS: Map<Int, List<Triple<TipoComida, String, Pair<Int, Int>>>> = mapOf(
    2 to listOf(
        Triple(TipoComida.ALMUERZO, "Almuerzo", 13 to 0),
        Triple(TipoComida.CENA, "Cena", 20 to 0),
    ),
    3 to listOf(
        Triple(TipoComida.DESAYUNO, "Desayuno", 8 to 0),
        Triple(TipoComida.ALMUERZO, "Almuerzo", 13 to 0),
        Triple(TipoComida.CENA, "Cena", 20 to 0),
    ),
    4 to listOf(
        Triple(TipoComida.DESAYUNO, "Desayuno", 8 to 0),
        Triple(TipoComida.ALMUERZO, "Almuerzo", 12 to 30),
        Triple(TipoComida.SNACK, "Merienda", 17 to 0),
        Triple(TipoComida.CENA, "Cena", 20 to 30),
    ),
    5 to listOf(
        Triple(TipoComida.DESAYUNO, "Desayuno", 7 to 30),
        Triple(TipoComida.SNACK, "Media mañana", 10 to 30),
        Triple(TipoComida.ALMUERZO, "Almuerzo", 13 to 0),
        Triple(TipoComida.SNACK, "Merienda", 17 to 0),
        Triple(TipoComida.CENA, "Cena", 20 to 30),
    ),
    6 to listOf(
        Triple(TipoComida.DESAYUNO, "Desayuno", 7 to 0),
        Triple(TipoComida.SNACK, "Media mañana", 10 to 0),
        Triple(TipoComida.ALMUERZO, "Almuerzo", 12 to 30),
        Triple(TipoComida.SNACK, "Merienda", 16 to 30),
        Triple(TipoComida.CENA, "Cena", 19 to 30),
        Triple(TipoComida.SNACK, "Recena", 22 to 0),
    ),
)

private fun redondear5(minutosDelDia: Int): Pair<Int, Int> {
    val total = minutosDelDia.coerceIn(0, 23 * 60 + 59)
    val redondeado = (((total + 2) / 5) * 5).coerceAtMost(23 * 60 + 55)
    return (redondeado / 60) to (redondeado % 60)
}

private fun promedioMinutos(valores: List<Int>): Int =
    if (valores.isEmpty()) 0 else (valores.sum().toDouble() / valores.size).roundToInt()

/**
 * Franjas por defecto según cuántas comidas al día consume el usuario (2–6). Si hay historial
 * de comidas registradas, ajusta los horarios a la hora habitual a la que suele comer cada
 * tipo (redondeada a 5 minutos). Con varias franjas del mismo tipo (p. ej. 2 snacks) reparte
 * las horas observadas ordenadas entre ellas.
 */
fun defaultMealReminderSlots(
    comidasPorDia: Int,
    historial: List<MealEntryEntity> = emptyList(),
    zone: ZoneId = ZoneId.systemDefault(),
): List<MealReminderSlot> {
    val n = comidasPorDia.coerceIn(2, 6)
    val plantilla = PLANTILLAS.getValue(n)
    val minutosPorTipo: Map<TipoComida, List<Int>> = historial
        .groupBy { it.tipoComida }
        .mapValues { (_, lista) ->
            lista.map { entrada ->
                val hora = Instant.ofEpochMilli(entrada.horaMillis).atZone(zone).toLocalTime()
                hora.hour * 60 + hora.minute
            }.sorted()
        }
    val totalPorTipo = plantilla.groupingBy { it.first }.eachCount()
    val indicePorTipo = mutableMapOf<TipoComida, Int>()
    return plantilla.mapIndexed { i, (tipo, etiqueta, horaDefecto) ->
        val observados = minutosPorTipo[tipo].orEmpty()
        val idx = indicePorTipo.getOrDefault(tipo, 0)
        indicePorTipo[tipo] = idx + 1
        val totalSlots = totalPorTipo[tipo] ?: 1
        val minutos: Int? = when {
            observados.isEmpty() -> null
            totalSlots <= 1 -> promedioMinutos(observados)
            observados.size >= totalSlots -> {
                val tam = observados.size / totalSlots
                val desde = idx * tam
                val hasta = if (idx == totalSlots - 1) observados.size else desde + tam
                promedioMinutos(observados.subList(desde, hasta))
            }
            idx < observados.size -> observados[idx]
            else -> null
        }
        val (h, m) = if (minutos != null) redondear5(minutos) else horaDefecto
        MealReminderSlot(
            id = i,
            orden = i,
            tipoComida = tipo,
            etiqueta = etiqueta,
            hora = h,
            minuto = m,
            activo = true,
        )
    }
}

/** Corrige rangos inválidos: horas/minutos fuera de rango, fin anterior o igual al inicio, etiqueta vacía. */
fun sanitizarSlot(slot: MealReminderSlot, id: Int, orden: Int): MealReminderSlot {
    val hora = slot.hora.coerceIn(0, 23)
    val minuto = slot.minuto.coerceIn(0, 59)
    val fin = if (slot.horaFin != null && slot.minutoFin != null) {
        slot.horaFin.coerceIn(0, 23) to slot.minutoFin.coerceIn(0, 59)
    } else {
        null
    }
    val inicioMin = hora * 60 + minuto
    val finValido = fin?.takeIf { it.first * 60 + it.second > inicioMin }
    return slot.copy(
        id = id,
        orden = orden,
        etiqueta = slot.etiqueta.trim().ifBlank { slot.tipoComida.label }.take(30),
        hora = hora,
        minuto = minuto,
        horaFin = finValido?.first,
        minutoFin = finValido?.second,
    )
}

/**
 * Devuelve las franjas vigentes: si ya hay tantas como comidas al día configuradas se
 * conservan (solo saneadas); si no, se generan las de por defecto según el historial.
 */
fun asegurarSlots(
    comidasPorDia: Int,
    existentes: List<MealReminderSlot>,
    historial: List<MealEntryEntity> = emptyList(),
    zone: ZoneId = ZoneId.systemDefault(),
): List<MealReminderSlot> {
    val n = comidasPorDia.coerceIn(2, 6)
    val ordenados = existentes.sortedBy { it.orden }
    return if (ordenados.size == n) {
        ordenados.mapIndexed { i, slot -> sanitizarSlot(slot, id = i, orden = i) }
    } else {
        defaultMealReminderSlots(n, historial, zone)
    }
}

/** Título corto y texto de la notificación según la franja. */
fun tituloNotificacionComida(slot: MealReminderSlot): String = when (slot.tipoComida) {
    TipoComida.DESAYUNO -> "Hora de tu desayuno"
    TipoComida.ALMUERZO -> "Hora de tu almuerzo"
    TipoComida.CENA -> "Hora de tu cena"
    TipoComida.SNACK -> if (slot.etiqueta.equals("Snack", ignoreCase = true)) "¿Un snack?" else "Hora de tu ${slot.etiqueta.lowercase()}"
}

fun textoNotificacionComida(slot: MealReminderSlot): String {
    val etiqueta = slot.etiqueta.lowercase()
    val rango = slot.finTexto?.let { " · ventana hasta las $it" } ?: ""
    return "Toca para registrar tu $etiqueta$rango. Un minuto y listo."
}
