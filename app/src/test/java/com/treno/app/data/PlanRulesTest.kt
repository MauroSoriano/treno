package com.treno.app.data

import com.treno.app.data.entity.PlanDayEntity
import com.treno.app.data.model.DayStatus
import com.treno.app.data.model.WorkoutType
import com.treno.app.data.plan.decodeWeekSnapshot
import com.treno.app.data.plan.encodeWeekSnapshot
import com.treno.app.data.plan.isActiveTraining
import com.treno.app.data.plan.isSunday
import com.treno.app.data.plan.shiftWeekForEvent
import com.treno.app.data.plan.weekMonday
import com.treno.app.data.plan.weekSunday
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class PlanRulesTest {
    private val lunes = 20801L // lunes 14 dic 2026
    private val martes = lunes + 1
    private val domingo = lunes + 6

    private fun semana(clasePorDia: List<List<WorkoutType>>) =
        clasePorDia.mapIndexed { i, tipos -> PlanDayEntity(fecha = lunes + i, tipos = tipos) }

    @Test
    fun semanaVaDeLunesADomingo() {
        assertEquals(lunes, weekMonday(martes))
        assertEquals(domingo, weekSunday(martes))
        assertTrue(isSunday(domingo))
        assertFalse(isSunday(martes))
    }

    @Test
    fun moverPlanCorreTodoUnDiaHastaElDomingo() {
        val original = semana(
            listOf(
                listOf(WorkoutType.PECHO),
                listOf(WorkoutType.PIERNAS),
                listOf(WorkoutType.ESPALDA),
                listOf(WorkoutType.HOMBROS),
                listOf(WorkoutType.BRAZOS),
                listOf(WorkoutType.CORE),
                listOf(WorkoutType.DESCANSO),
            )
        )
        val resultado = shiftWeekForEvent(original, martes)
        val porFecha = resultado.diasResultantes.associateBy { it.fecha }

        assertEquals(listOf(WorkoutType.DESCANSO), porFecha[martes]!!.tipos)
        assertEquals(listOf(WorkoutType.PIERNAS), porFecha[martes + 1]!!.tipos)
        assertEquals(listOf(WorkoutType.ESPALDA), porFecha[martes + 2]!!.tipos)
        assertEquals(listOf(WorkoutType.HOMBROS), porFecha[martes + 3]!!.tipos)
        assertEquals(listOf(WorkoutType.BRAZOS), porFecha[martes + 4]!!.tipos)
        assertEquals(listOf(WorkoutType.CORE), porFecha[domingo]!!.tipos)
        assertTrue(resultado.tiposSaltadosSinDia.isEmpty())
        // El lunes no se toca: solo se devuelven filas desde el día del evento hasta el domingo.
        assertTrue(resultado.diasResultantes.none { it.fecha == lunes })
    }

    @Test
    fun loQueSaleDelDomingoSeSaltaYNoSeEmpujaAOtraSemana() {
        val original = semana(
            listOf(
                listOf(WorkoutType.PECHO),
                listOf(WorkoutType.PIERNAS),
                listOf(WorkoutType.ESPALDA),
                listOf(WorkoutType.HOMBROS),
                listOf(WorkoutType.BRAZOS),
                listOf(WorkoutType.DESCANSO),
                listOf(WorkoutType.CARDIO),
            )
        )
        val resultado = shiftWeekForEvent(original, martes)
        val porFecha = resultado.diasResultantes.associateBy { it.fecha }

        assertEquals(listOf(WorkoutType.CARDIO), resultado.tiposSaltadosSinDia)
        assertEquals(listOf(WorkoutType.DESCANSO), porFecha[domingo]!!.tipos)
        assertEquals(listOf(WorkoutType.PIERNAS), porFecha[martes + 1]!!.tipos)
    }

    @Test
    fun moverEnSabadoSoloMueveElDomingo() {
        val sabado = lunes + 5
        val original = semana(
            listOf(
                listOf(WorkoutType.PECHO),
                listOf(WorkoutType.PIERNAS),
                listOf(WorkoutType.ESPALDA),
                listOf(WorkoutType.HOMBROS),
                listOf(WorkoutType.BRAZOS),
                listOf(WorkoutType.CORE),
                listOf(WorkoutType.DESCANSO),
            )
        )
        val resultado = shiftWeekForEvent(original, sabado)
        val porFecha = resultado.diasResultantes.associateBy { it.fecha }
        assertEquals(listOf(WorkoutType.DESCANSO), porFecha[sabado]!!.tipos)
        assertEquals(listOf(WorkoutType.CORE), porFecha[domingo]!!.tipos)
        assertTrue(resultado.diasResultantes.none { it.fecha < sabado })
    }

    @Test
    fun snapshotReconstruyeLaSemanaExacta() {
        val original = semana(
            listOf(
                listOf(WorkoutType.PECHO, WorkoutType.BRAZOS),
                listOf(WorkoutType.PIERNAS),
                emptyList(),
                listOf(WorkoutType.HOMBROS).also { },
                listOf(WorkoutType.DESCANSO),
                listOf(WorkoutType.CARDIO),
                listOf(WorkoutType.CORE),
            )
        ).toMutableList().also { dias ->
            dias[3] = dias[3].copy(estado = DayStatus.SALTADO_EVENTO)
        }
        val snapshot = encodeWeekSnapshot(original, lunes)
        val reconstruida = decodeWeekSnapshot(snapshot, lunes)
        assertEquals(original, reconstruida)
    }

    @Test
    fun saltadoPorEventoNoCuentaComoEntrenamientoActivo() {
        val dia = PlanDayEntity(fecha = martes, tipos = listOf(WorkoutType.PIERNAS), estado = DayStatus.SALTADO_EVENTO)
        assertFalse(dia.isActiveTraining())
        assertTrue(dia.copy(estado = DayStatus.NORMAL).isActiveTraining())
        assertFalse(PlanDayEntity(fecha = martes, tipos = listOf(WorkoutType.DESCANSO)).isActiveTraining())
    }
}
