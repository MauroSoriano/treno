package com.treno.app.data.plan

import com.treno.app.data.entity.PlanDayEntity
import com.treno.app.data.model.DayStatus
import com.treno.app.data.model.WorkoutType
import java.time.DayOfWeek
import java.time.LocalDate

/** Día con entrenamiento activo (excluye descanso, días vacíos y días saltados por evento). */
fun PlanDayEntity.isActiveTraining(): Boolean =
    estado == DayStatus.NORMAL &&
        tipos.isNotEmpty() &&
        tipos != listOf(WorkoutType.DESCANSO)

/** Lunes (epochDay) de la semana que contiene [fecha]. */
fun weekMonday(fecha: Long): Long =
    fecha - (LocalDate.ofEpochDay(fecha).dayOfWeek.value - 1)

/** Domingo (epochDay) de la semana que contiene [fecha]. */
fun weekSunday(fecha: Long): Long = weekMonday(fecha) + 6

fun isSunday(fecha: Long): Boolean = LocalDate.ofEpochDay(fecha).dayOfWeek == DayOfWeek.SUNDAY

/** Serializa los 7 días de la semana para poder deshacer un cambio con exactitud. */
fun encodeWeekSnapshot(weekDays: List<PlanDayEntity>, monday: Long): String {
    val porFecha = weekDays.associateBy { it.fecha }
    return (0L..6L).joinToString(";") { offset ->
        val dia = porFecha[monday + offset]
        when {
            dia == null -> "-"
            else -> dia.tipos.joinToString(",") { it.name } + "|" + dia.estado.name
        }
    }
}

fun decodeWeekSnapshot(snapshot: String, monday: Long): List<PlanDayEntity> {
    if (snapshot.isBlank()) return emptyList()
    return snapshot.split(";").mapIndexedNotNull { index, token ->
        if (token == "-") {
            null
        } else {
            val partes = token.split("|")
            val tipos = partes[0].split(",")
                .filter { it.isNotBlank() }
                .map { WorkoutType.valueOf(it) }
            val estado = partes.getOrNull(1)?.let { DayStatus.valueOf(it) } ?: DayStatus.NORMAL
            PlanDayEntity(fecha = monday + index, tipos = tipos, estado = estado)
        }
    }
}

/** Resultado de correr el plan 1 día tras un evento: filas desde el día del evento hasta el domingo. */
data class ShiftOutcome(
    val diasResultantes: List<PlanDayEntity>,
    val tiposSaltadosSinDia: List<WorkoutType>,
)

/**
 * "Mover plan 1 día": el día del evento pasa a descanso; cada día siguiente toma el
 * contenido del anterior hasta el domingo. Lo que cae del domingo ya no tiene día en
 * esta semana: se salta y nunca se empuja a la semana siguiente.
 */
fun shiftWeekForEvent(weekDays: List<PlanDayEntity>, fecha: Long): ShiftOutcome {
    val domingo = weekSunday(fecha)
    val porFecha = weekDays.associateBy { it.fecha }
    val contenidoDomingo = porFecha[domingo]
    val saltados = if (contenidoDomingo?.isActiveTraining() == true) contenidoDomingo.tipos else emptyList()

    val resultado = mutableListOf(
        PlanDayEntity(fecha = fecha, tipos = listOf(WorkoutType.DESCANSO), estado = DayStatus.NORMAL)
    )
    for (dia in (fecha + 1)..domingo) {
        val origen = porFecha[dia - 1] ?: continue
        if (origen.tipos.isNotEmpty()) {
            resultado += PlanDayEntity(
                fecha = dia,
                tipos = origen.tipos,
                estado = origen.estado,
            )
        }
    }
    return ShiftOutcome(resultado, saltados)
}
