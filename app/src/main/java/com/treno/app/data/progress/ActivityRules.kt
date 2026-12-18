package com.treno.app.data.progress

import com.treno.app.data.entity.SessionEntity
import com.treno.app.data.model.Pillar
import com.treno.app.data.model.Sexo
import com.treno.app.data.model.WorkoutType
import com.treno.app.data.model.pillar
import com.treno.app.data.plan.weekMonday
import java.time.ZoneId
import java.util.Locale
import kotlin.math.roundToInt

/** Peso usado para estimar calorías cuando el perfil aún no tiene peso corporal. */
const val PESO_REFERENCIA_KG = 70.0

/**
 * Equivalente metabólico (MET) aproximado por tipo de entrenamiento (Compendio de
 * Actividad Física). Se usa con la duración real de la sesión y el peso corporal:
 * kcal activas ≈ (MET − 1) × peso_kg × horas (se descuenta el gasto en reposo).
 */
fun metForType(tipo: WorkoutType): Double = when (tipo) {
    WorkoutType.CARDIO -> 8.0
    WorkoutType.MOVILIDAD -> 2.8
    WorkoutType.CORE -> 3.8
    WorkoutType.CUERPO_COMPLETO -> 6.0
    WorkoutType.DESCANSO -> 1.3
    WorkoutType.PECHO,
    WorkoutType.ESPALDA,
    WorkoutType.PIERNAS,
    WorkoutType.HOMBROS,
    WorkoutType.BRAZOS,
    -> 5.0
}

/** MET efectivo de una sesión: media de los tipos entrenados ese día. */
fun sessionMet(tipos: List<WorkoutType>): Double {
    val activos = tipos.filter { it != WorkoutType.DESCANSO }
    if (activos.isEmpty()) return 5.0
    return activos.map { metForType(it) }.average()
}

/** Calorías activas estimadas (kcal) para una duración en minutos, MET y peso en kg. */
fun activeCalories(durationMinutes: Double, met: Double, pesoKg: Double): Int {
    if (durationMinutes <= 0.0 || pesoKg <= 0.0) return 0
    return ((met - 1.0).coerceAtLeast(0.0) * pesoKg * durationMinutes / 60.0).roundToInt()
}

/** Duración de la sesión en minutos (redondeo al minuto más cercano; 0 si no ha terminado). */
fun sessionDurationMinutes(session: SessionEntity): Int {
    val fin = session.finMillis ?: return 0
    val ms = (fin - session.inicioMillis).coerceAtLeast(0L)
    return ((ms + 30_000L) / 60_000L).toInt()
}

/** Duración media en minutos de las sesiones terminadas (null si no hay ninguna). */
fun averageSessionMinutes(sessions: List<SessionEntity>): Int? {
    val terminadas = sessions.filter { it.finMillis != null }
    if (terminadas.isEmpty()) return null
    val total = terminadas.sumOf { sessionDurationMinutes(it) }
    return (total.toDouble() / terminadas.size).roundToInt()
}

/** Minutos de referencia para avisar de una sesión que se alarga: media del usuario o 90. */
const val DEFAULT_AVERAGE_SESSION_MINUTES = 90

fun averageSessionMinutesOrFallback(sessions: List<SessionEntity>): Int =
    (averageSessionMinutes(sessions) ?: DEFAULT_AVERAGE_SESSION_MINUTES).coerceAtLeast(10)

/** Calorías activas estimadas de una sesión terminada. */
fun sessionActiveCalories(session: SessionEntity, pesoKg: Double): Int {
    if (session.finMillis == null) return 0
    val tipos = session.tipos.ifEmpty { listOf(session.tipo) }
    return activeCalories(sessionDurationMinutes(session).toDouble(), sessionMet(tipos), pesoKg)
}

/** Actividad física de una semana (lunes = epochDay). */
data class WeekActivity(
    val mondayEpochDay: Long,
    val calories: Int,
    val totalMinutes: Int,
    val sessionsCount: Int,
    val activeDays: Int,
    val strengthDays: Int,
    val cardioMinutes: Int,
    val focusMinutes: Int,
)

private fun isStrengthType(tipo: WorkoutType): Boolean =
    tipo != WorkoutType.DESCANSO && tipo.pillar() == Pillar.FUERZA

private fun weekActivityFromSessions(
    weekSessions: List<SessionEntity>,
    pesoKg: Double,
    mondayEpochDay: Long,
    zone: ZoneId,
): WeekActivity {
    var calorias = 0
    var minutos = 0
    var cardio = 0
    var enfoque = 0
    val diasActivos = HashSet<Long>()
    val diasFuerza = HashSet<Long>()
    for (session in weekSessions) {
        val tipos = session.tipos.ifEmpty { listOf(session.tipo) }
        val min = sessionDurationMinutes(session)
        val dia = epochDayOfMillis(session.inicioMillis, zone)
        calorias += sessionActiveCalories(session, pesoKg)
        minutos += min
        diasActivos += dia
        if (tipos.any { isStrengthType(it) }) diasFuerza += dia
        if (WorkoutType.CARDIO in tipos) cardio += min
        if (tipos.any { it == WorkoutType.MOVILIDAD || it == WorkoutType.CORE }) enfoque += min
    }
    return WeekActivity(
        mondayEpochDay = mondayEpochDay,
        calories = calorias,
        totalMinutes = minutos,
        sessionsCount = weekSessions.size,
        activeDays = diasActivos.size,
        strengthDays = diasFuerza.size,
        cardioMinutes = cardio,
        focusMinutes = enfoque,
    )
}

/**
 * Serie de las últimas [weeks] semanas (de la más antigua a la más reciente, incluida la
 * en curso) con calorías activas estimadas, minutos, sesiones y días de fuerza/cardio/enfoque.
 */
fun weeklyActivitySeries(
    sessions: List<SessionEntity>,
    pesoKg: Double,
    todayEpochDay: Long,
    weeks: Int = 8,
    zone: ZoneId = ZoneId.systemDefault(),
): List<WeekActivity> {
    val n = weeks.coerceAtLeast(1)
    val lunesActual = weekMonday(todayEpochDay)
    val terminadas = sessions.filter { it.finMillis != null }
    return (n - 1 downTo 0).map { atras ->
        val lunes = lunesActual - 7L * atras
        val domingo = lunes + 6
        val deLaSemana = terminadas.filter {
            epochDayOfMillis(it.inicioMillis, zone) in lunes..domingo
        }
        weekActivityFromSessions(deLaSemana, pesoKg, lunes, zone)
    }
}

/** Progreso frente a una recomendación semanal (p. ej. 2 días de fuerza). */
data class WeeklyRecommendation(
    val key: String,
    val label: String,
    val current: Int,
    val target: Int,
    val unit: String,
) {
    val done: Boolean get() = current >= target
    val fraction: Float get() = if (target <= 0) 1f else (current.toFloat() / target).coerceIn(0f, 1f)
}

// Referencias para adultos (OMS): 150–300 min/semana de actividad aeróbica moderada y
// fortalecimiento muscular al menos 2 días/semana. El enfoque (movilidad/core) es orientativo.
const val WEEKLY_CARDIO_MINUTES = 150
const val WEEKLY_STRENGTH_DAYS = 2
const val WEEKLY_FOCUS_MINUTES = 20

fun weeklyRecommendations(week: WeekActivity): List<WeeklyRecommendation> = listOf(
    WeeklyRecommendation("strength", "Fuerza", week.strengthDays, WEEKLY_STRENGTH_DAYS, "días"),
    WeeklyRecommendation("cardio", "Cardio", week.cardioMinutes, WEEKLY_CARDIO_MINUTES, "min"),
    WeeklyRecommendation("focus", "Enfoque", week.focusMinutes, WEEKLY_FOCUS_MINUTES, "min"),
)

// ---- Perfil corporal ----

/** Índice de masa corporal (kg / m²). */
fun bmi(pesoKg: Double?, alturaCm: Int?): Double? {
    if (pesoKg == null || alturaCm == null || pesoKg <= 0.0 || alturaCm < 50) return null
    val metros = alturaCm / 100.0
    return pesoKg / (metros * metros)
}

fun bmiCategory(imc: Double): String = when {
    imc < 18.5 -> "Bajo peso"
    imc < 25.0 -> "Rango saludable"
    imc < 30.0 -> "Sobrepeso"
    else -> "Obesidad"
}

/** Metabolismo basal estimado (Mifflin-St Jeor). Requiere peso, altura, edad y sexo. */
fun bmrMifflin(pesoKg: Double?, alturaCm: Int?, edad: Int?, sexo: Sexo?): Double? {
    if (pesoKg == null || alturaCm == null || edad == null || sexo == null) return null
    if (pesoKg <= 0.0 || alturaCm < 50 || edad <= 0) return null
    val base = 10.0 * pesoKg + 6.25 * alturaCm - 5.0 * edad
    return base + when (sexo) {
        Sexo.HOMBRE -> 5.0
        Sexo.MUJER -> -161.0
        Sexo.OTRO -> -78.0
    }
}

/** Factor de actividad diaria según los días activos de la semana. */
fun activityFactor(activeDays: Int): Double = when {
    activeDays <= 1 -> 1.2
    activeDays <= 3 -> 1.375
    activeDays <= 5 -> 1.55
    activeDays <= 6 -> 1.725
    else -> 1.9
}

/** Gasto energético diario aproximado de mantenimiento (kcal). */
fun estimatedMaintenanceKcal(bmr: Double?, activeDays: Int): Int? =
    bmr?.let { (it * activityFactor(activeDays)).roundToInt() }

/** Número decimal positivo con coma o punto; null si no es válido. */
fun parseDecimalInput(text: String): Double? {
    val limpio = text.trim().replace(',', '.')
    if (limpio.isEmpty()) return null
    val valor = limpio.toDoubleOrNull() ?: return null
    if (!valor.isFinite() || valor <= 0.0) return null
    return valor
}

/** Entero positivo; null si no es válido. */
fun parseIntInput(text: String): Int? = text.trim().toIntOrNull()?.takeIf { it > 0 }

/** Número entero con separador de miles español ("1.240"). */
fun formatInteger(value: Int): String =
    String.format(Locale.forLanguageTag("es-ES"), "%,d", value)

/** Decimal con coma española y un decimal ("24,6"). */
fun formatOneDecimal(value: Double): String =
    String.format(Locale.forLanguageTag("es-ES"), "%.1f", value)
