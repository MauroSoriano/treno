package com.treno.app.data.progress

import com.treno.app.data.entity.SessionEntity
import com.treno.app.data.entity.SessionExerciseEntity
import com.treno.app.data.entity.SetEntryEntity
import com.treno.app.data.model.Pillar
import com.treno.app.data.model.SensacionEntrenamiento
import com.treno.app.data.model.TipoRegistro
import com.treno.app.data.model.WeightUnit
import com.treno.app.data.model.WorkoutType
import com.treno.app.data.model.kgTo
import com.treno.app.data.plan.weekMonday
import com.treno.app.data.session.duracionSegundosEfectivos
import com.treno.app.data.session.estimatedOneRmKg
import com.treno.app.data.session.formatWeight
import com.treno.app.data.session.isTimeBased
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.util.Locale
import kotlin.math.ceil
import kotlin.math.roundToInt

/**
 * XP acumulada de los tres pilares. Solo se gana: editar o borrar una sesión recalcula
 * el total, pero nunca existe una resta explícita ni una penalización.
 */
data class PillarXp(
    val fuerza: Int = 0,
    val cardio: Int = 0,
    val enfoque: Int = 0,
) {
    fun of(pilar: Pillar): Int = when (pilar) {
        Pillar.FUERZA -> fuerza
        Pillar.CARDIO -> cardio
        Pillar.ENFOQUE -> enfoque
    }

    val total: Int get() = fuerza + cardio + enfoque

    companion object {
        val Zero = PillarXp()
    }
}

// Reglas de XP (por serie de trabajo completada; calentamientos y series vacías no suman)
private const val STRENGTH_XP_BASE = 10
private const val STRENGTH_XP_MAX_WEIGHT = 10 // +1 XP por cada 10 kg, hasta +10
private const val STRENGTH_XP_MAX_REPS = 12 // +1 XP por repetición, hasta 12
private const val CARDIO_XP_PER_MINUTE = 5
private const val FOCUS_XP_PER_MINUTE = 8
private const val CORE_XP_BASE = 10

/**
 * XP que aporta una serie de trabajo. Los valores son deliberadamente contenidos para que
 * subir de nivel cueste varias semanas de entrenamiento real, no dos sesiones:
 * - Fuerza: 10 + hasta +10 por peso (1 XP / 10 kg) + hasta +12 por reps → 10..32 XP por serie.
 *   Una sesión típica de 12–18 series de trabajo ronda 250–450 XP.
 * - Cardio: 5 XP por minuto → 30 min = 150 XP.
 * - Enfoque: 8 XP por minuto de movilidad → 15 min = 120 XP; core suma como fuerza 10..22 XP/serie.
 * - Si el ejercicio va [timeBased] (minutos): cardio 5 XP/min y el resto (movilidad, planchas,
 *   isométricos) 8 XP/min, sea cual sea su tipo de entrenamiento.
 */
fun xpForWorkingSet(
    tipoEjercicio: WorkoutType,
    pesoKg: Double?,
    reps: Int?,
    timeBased: Boolean = tipoEjercicio.isTimeBased(),
    duracionSegundos: Int? = null,
): Int {
    if (reps == null || reps <= 0) return 0
    if (timeBased) {
        // Si hay duración exacta (cronómetro o minutos × 60) manda sobre los minutos en `reps`.
        val minutos = duracionSegundos?.div(60.0) ?: reps.toDouble()
        val rate = when (pillarForExerciseType(tipoEjercicio)) {
            Pillar.CARDIO -> CARDIO_XP_PER_MINUTE
            else -> FOCUS_XP_PER_MINUTE
        }
        return (minutos * rate).roundToInt()
    }
    return when (tipoEjercicio) {
        WorkoutType.CORE -> CORE_XP_BASE + reps.coerceAtMost(STRENGTH_XP_MAX_REPS)
        else -> STRENGTH_XP_BASE +
            ((pesoKg ?: 0.0) / 10.0).toInt().coerceIn(0, STRENGTH_XP_MAX_WEIGHT) +
            reps.coerceAtMost(STRENGTH_XP_MAX_REPS)
    }
}

/** Pilar al que va la XP de un tipo: cardio → Cardio; movilidad y core → Enfoque; resto → Fuerza. */
fun pillarForExerciseType(tipo: WorkoutType): Pillar = when (tipo) {
    WorkoutType.CARDIO -> Pillar.CARDIO
    WorkoutType.MOVILIDAD, WorkoutType.CORE -> Pillar.ENFOQUE
    else -> Pillar.FUERZA
}

/** Suma la XP de todas las series completadas de trabajo, agrupada por pilar. */
fun pillarXpForSets(
    sets: List<SetEntryEntity>,
    sessionExercises: List<SessionExerciseEntity> = emptyList(),
    sessions: List<SessionEntity> = emptyList(),
): PillarXp {
    if (sets.isEmpty()) return PillarXp.Zero
    val snapshotPorEjercicio = sessionExercises.associateBy { (it.sessionId to it.orden) }
    val tipoPorSesion = sessions.associate { it.id to it.tipo }
    // Si se pasa la lista de sesiones, solo cuentan las terminadas (la sesión activa no da XP aún).
    val sesionesTerminadas = sessions.filter { it.finMillis != null }.map { it.id }.toSet()
    var fuerza = 0
    var cardio = 0
    var enfoque = 0
    for (set in sets) {
        if (!set.completada || set.calentamiento) continue
        if (sessions.isNotEmpty() && set.sessionId !in sesionesTerminadas) continue
        val snapshot = snapshotPorEjercicio[set.sessionId to set.orden]
        val tipo = snapshot?.tipo
            ?: tipoPorSesion[set.sessionId]
            ?: WorkoutType.CUERPO_COMPLETO
        val timeBased = snapshot?.tipoRegistro == TipoRegistro.TIEMPO
        val xp = xpForWorkingSet(
            tipo,
            set.pesoKg,
            set.reps,
            timeBased = timeBased,
            duracionSegundos = if (timeBased && snapshot != null) set.duracionSegundos else null,
        )
        if (xp <= 0) continue
        when (pillarForExerciseType(tipo)) {
            Pillar.FUERZA -> fuerza += xp
            Pillar.CARDIO -> cardio += xp
            Pillar.ENFOQUE -> enfoque += xp
        }
    }
    return PillarXp(fuerza = fuerza, cardio = cardio, enfoque = enfoque)
}

/**
 * XP total acumulada que exige cada nivel (nivel 1 = 0 XP). Extensible: añade más umbrales.
 * Con ~250–450 XP por sesión de fuerza, el nivel 2 exige 4–6 sesiones sólidas y cada pilar
 * solo suma con sus propios entrenamientos: se sube de nivel en semanas, no en dos sesiones.
 */
val PILLAR_LEVEL_XP: List<Int> = listOf(0, 1_500, 4_000, 9_000)

data class PillarLevel(
    val level: Int,
    val progress: Float,
    val xp: Int,
    val nextLevelXp: Int?,
    val label: String,
)

/** Nivel y progreso dentro del nivel actual a partir de la XP total del pilar. */
fun pillarLevel(
    xp: Int,
    thresholds: List<Int> = PILLAR_LEVEL_XP,
): PillarLevel {
    val seguro = xp.coerceAtLeast(0)
    val indice = thresholds.indexOfLast { seguro >= it }.coerceAtLeast(0)
    val nivel = indice + 1
    val base = thresholds[indice]
    val siguiente = thresholds.getOrNull(indice + 1)
    val progreso = if (siguiente == null || siguiente <= base) {
        1f
    } else {
        ((seguro - base).toFloat() / (siguiente - base).toFloat()).coerceIn(0f, 1f)
    }
    val etiqueta = if (siguiente == null) {
        "${formatXp(seguro)} XP · Nivel máximo"
    } else {
        "${formatXp(seguro)} / ${formatXp(siguiente)} XP"
    }
    return PillarLevel(
        level = nivel,
        progress = progreso,
        xp = seguro,
        nextLevelXp = siguiente,
        label = etiqueta,
    )
}

/** Número con separador de miles español ("1.240"). */
fun formatXp(xp: Int): String =
    String.format(Locale.forLanguageTag("es-ES"), "%,d", xp)

/**
 * Semanas consecutivas de racha (la semana actual incluida si ya alcanzó el objetivo).
 * - Una semana suma si sus sesiones completadas alcanzan el objetivo semanal.
 * - Los días protegidos por eventos inesperados reducen el objetivo de esa semana; si
 *   cubren la semana entera, la semana es neutra (ni suma ni rompe).
 * - La semana en curso nunca rompe la racha mientras no haya terminado.
 * - Una semana pasada rompe la racha solo si quedó por debajo sin protección suficiente.
 */
fun weeklyStreak(
    sessionEpochDays: List<Long>,
    eventRanges: List<Pair<Long, Long>>,
    todayEpochDay: Long,
    weeklyGoal: Int,
    maxWeeks: Int = 260,
): Int {
    val objetivo = weeklyGoal.coerceIn(1, 7)
    val mondayActual = weekMonday(todayEpochDay)
    var racha = 0
    for (i in 0 until maxWeeks) {
        val lunes = mondayActual - 7L * i
        val domingo = lunes + 6
        val sesiones = sessionEpochDays.count { it in lunes..domingo }
        val protegidos = protectedDaysInWeek(lunes, domingo, eventRanges)
        val requerido = (objetivo - protegidos).coerceAtLeast(0)
        if (requerido == 0) continue // semana protegida por completo: neutra
        val cumplida = sesiones >= requerido
        if (cumplida) {
            racha++
        } else if (i > 0) {
            break // semana pasada sin alcanzar el objetivo: rompe
        }
        // i == 0 y sin cumplir: la semana en curso sigue abierta, no rompe ni suma
    }
    return racha
}

private fun protectedDaysInWeek(
    lunes: Long,
    domingo: Long,
    eventRanges: List<Pair<Long, Long>>,
): Int {
    val dias = HashSet<Long>()
    for ((inicio, fin) in eventRanges) {
        val a = maxOf(inicio, lunes)
        val b = minOf(fin, domingo)
        var dia = a
        while (dia <= b) {
            dias += dia
            dia++
        }
    }
    return dias.size
}

/** Día local (epochDay) de un instante en milisegundos. */
fun epochDayOfMillis(millis: Long, zone: ZoneId = ZoneId.systemDefault()): Long =
    Instant.ofEpochMilli(millis).atZone(zone).toLocalDate().toEpochDay()

/**
 * Sesiones recientes para Inicio: solo sesiones terminadas cuyo día local cae dentro de los
 * últimos [days] días contando hoy (por defecto hoy y ayer), de la más nueva a la más vieja.
 */
fun recentSessions(
    sessions: List<SessionEntity>,
    todayEpochDay: Long,
    days: Int = 2,
    zone: ZoneId = ZoneId.systemDefault(),
): List<SessionEntity> {
    val desde = todayEpochDay - (days.coerceAtLeast(1) - 1)
    return sessions
        .filter { it.finMillis != null }
        .filter { epochDayOfMillis(it.inicioMillis, zone) in desde..todayEpochDay }
        .sortedByDescending { it.inicioMillis }
}

/** Total de XP de una sesión concreta (solo sus series). */
fun sessionXp(set: SetEntryEntity, tipoEjercicio: WorkoutType): Int =
    if (!set.completada || set.calentamiento) 0 else xpForWorkingSet(tipoEjercicio, set.pesoKg, set.reps)

/**
 * Parte del volumen semanal para la tarjeta de Inicio: en kg se pasa a toneladas al llegar
 * a 1.000 kg; en libras se muestra el entero en lb. Devuelve (valor, sufijo).
 */
fun volumeStatParts(volumeKg: Double, unit: WeightUnit): Pair<String, String> {
    val es = Locale.forLanguageTag("es-ES")
    val valor = volumeKg.coerceAtLeast(0.0).kgTo(unit)
    return if (unit == WeightUnit.KG && valor >= 1_000.0) {
        String.format(es, "%.1f", valor / 1_000.0) to " t"
    } else {
        String.format(es, "%,.0f", valor) to " ${unit.label}"
    }
}

/** Volumen total de las sesiones terminadas de una semana (lunes..domingo en epochDay). */
fun weekVolumeKg(
    sets: List<SetEntryEntity>,
    sessions: List<SessionEntity>,
    mondayEpochDay: Long,
    zone: ZoneId = ZoneId.systemDefault(),
): Double {
    val domingo = mondayEpochDay + 6
    val sesionesSemana = sessions
        .filter { it.finMillis != null && epochDayOfMillis(it.inicioMillis, zone) in mondayEpochDay..domingo }
        .map { it.id }
        .toSet()
    if (sesionesSemana.isEmpty()) return 0.0
    return sets.filter { it.sessionId in sesionesSemana && it.completada && !it.calentamiento }
        .sumOf { (it.pesoKg ?: 0.0) * (it.reps ?: 0).toDouble() }
}

/**
 * Nivel de fuerza promedio de la semana para Inicio: media del 1RM estimado (Epley) de la
 * mejor serie de cada ejercicio de fuerza hecho en sesiones terminadas de la semana
 * (lunes..domingo). Excluye ejercicios por tiempo (cardio, movilidad, planchas) y series
 * sin peso o con más de 12 reps (donde Epley no es fiable). Null si no hay datos.
 */
fun averageStrengthOneRmKg(
    sets: List<SetEntryEntity>,
    sessionExercises: List<SessionExerciseEntity>,
    sessions: List<SessionEntity>,
    mondayEpochDay: Long,
    zone: ZoneId = ZoneId.systemDefault(),
): Double? {
    val domingo = mondayEpochDay + 6
    val terminadas = sessions
        .filter { it.finMillis != null && epochDayOfMillis(it.inicioMillis, zone) in mondayEpochDay..domingo }
        .associateBy { it.id }
    if (terminadas.isEmpty()) return null
    val snapshot = sessionExercises.associateBy { it.sessionId to it.orden }
    val mejorPorEjercicio = mutableMapOf<String, Double>()
    sets.forEach { set ->
        if (!set.completada || set.calentamiento) return@forEach
        val sesion = terminadas[set.sessionId] ?: return@forEach
        val ex = snapshot[set.sessionId to set.orden]
        val timeBased = ex?.let { it.tipoRegistro == TipoRegistro.TIEMPO } ?: sesion.tipo.isTimeBased()
        if (timeBased) return@forEach
        val e1rm = estimatedOneRmKg(set.pesoKg, set.reps) ?: return@forEach
        val actual = mejorPorEjercicio[set.nombreEjercicio]
        if (actual == null || e1rm > actual) mejorPorEjercicio[set.nombreEjercicio] = e1rm
    }
    if (mejorPorEjercicio.isEmpty()) return null
    return mejorPorEjercicio.values.average()
}

/** Texto para la tarjeta de fuerza de Inicio: (valor, sufijo) en la unidad de la cuenta. */
fun strengthStatParts(oneRmKg: Double?, unit: WeightUnit): Pair<String, String> =
    if (oneRmKg == null || oneRmKg <= 0.0) {
        "—" to ""
    } else {
        formatWeight(oneRmKg, unit) to " ${unit.label}"
    }

/** Etiqueta de fecha relativa para las sesiones recientes: "Hoy · jue 17 dic" / "Ayer · mié 16 dic". */
fun recentDateLabel(inicioMillis: Long, todayEpochDay: Long, locale: Locale, zone: ZoneId = ZoneId.systemDefault()): String {
    val dia = Instant.ofEpochMilli(inicioMillis).atZone(zone).toLocalDate()
    val prefijo = when (dia.toEpochDay()) {
        todayEpochDay -> "Hoy"
        todayEpochDay - 1 -> "Ayer"
        else -> ""
    }
    val fecha = formatShortDate(dia, locale)
    return if (prefijo.isEmpty()) fecha else "$prefijo · $fecha"
}

fun formatShortDate(date: LocalDate, locale: Locale): String {
    val dias = listOf("lun", "mar", "mié", "jue", "vie", "sáb", "dom")
    val meses = listOf("ene", "feb", "mar", "abr", "may", "jun", "jul", "ago", "sep", "oct", "nov", "dic")
    return "${dias[date.dayOfWeek.value - 1]} ${date.dayOfMonth} ${meses[date.monthValue - 1]}"
}

/** Hora local "HH:mm". */
fun formatTime(millis: Long, zone: ZoneId = ZoneId.systemDefault()): String {
    val hora = Instant.ofEpochMilli(millis).atZone(zone).toLocalTime()
    return String.format(Locale.ROOT, "%02d:%02d", hora.hour, hora.minute)
}

/** Saludo según la hora local del día (0–23). */
fun greetingForHour(hour: Int): String = when (hour) {
    in 5..11 -> "BUENOS DÍAS"
    in 12..19 -> "BUENAS TARDES"
    else -> "BUENAS NOCHES"
}

/** Series de una sesión agrupadas por orden de ejercicio, admitiendo snapshots ausentes. */
fun setsByExerciseOrder(sets: List<SetEntryEntity>): Map<Int, List<SetEntryEntity>> =
    sets.groupBy { it.orden }.mapValues { (_, lista) -> lista.sortedBy { it.numeroSerie } }

/** Volumen acumulado (kg) de las sesiones indicadas (normalmente todas las terminadas). */
fun totalVolumeKg(sets: List<SetEntryEntity>, sessionIds: Set<Long>? = null): Double =
    sets.filter { it.completada && !it.calentamiento && (sessionIds == null || it.sessionId in sessionIds) }
        .sumOf { (it.pesoKg ?: 0.0) * (it.reps ?: 0).toDouble() }

/** Volumen de una semana concreta (lunes = epochDay) y nº de sesiones terminadas de esa semana. */
data class WeekVolume(
    val mondayEpochDay: Long,
    val volumeKg: Double,
    val sessionsCount: Int,
)

/**
 * Serie de las últimas [weeks] semanas (de la más antigua a la más reciente, incluida la
 * semana en curso) con volumen y sesiones terminadas de cada una. Las semanas sin datos
 * aparecen con 0 para que la gráfica mantenga el eje temporal.
 */
fun weeklyVolumeSeries(
    sessions: List<SessionEntity>,
    sets: List<SetEntryEntity>,
    todayEpochDay: Long,
    weeks: Int = 8,
    zone: ZoneId = ZoneId.systemDefault(),
): List<WeekVolume> {
    val n = weeks.coerceAtLeast(1)
    val lunesActual = weekMonday(todayEpochDay)
    return (n - 1 downTo 0).map { atras ->
        val lunes = lunesActual - 7L * atras
        val domingo = lunes + 6
        val sesionesSemana = sessions.filter {
            it.finMillis != null && epochDayOfMillis(it.inicioMillis, zone) in lunes..domingo
        }
        WeekVolume(
            mondayEpochDay = lunes,
            volumeKg = weekVolumeKg(sets, sessions, lunes, zone),
            sessionsCount = sesionesSemana.size,
        )
    }
}

/**
 * Récords y progreso por ejercicio a partir de las series de trabajo de sesiones terminadas.
 * Agrupa por nombre (snapshot), así que sigue funcionando aunque el ejercicio se borre de
 * la biblioteca. Para ejercicios de tiempo (cardio/movilidad) el récord es el máximo de
 * minutos; para el resto, la mejor serie por peso y el 1RM estimado (Epley, reps ≤ 12).
 */
data class ExerciseRecord(
    val nombre: String,
    val tipo: WorkoutType,
    val equipo: String,
    val timeBased: Boolean,
    val sessionsCount: Int,
    val totalSets: Int,
    val totalVolumeKg: Double,
    val bestWeightSet: SetEntryEntity?,
    val bestE1RmKg: Double?,
    val bestE1RmSet: SetEntryEntity?,
    val bestRepsSet: SetEntryEntity?,
    val bestMinutes: Int?,
    val bestSeconds: Int?,
    val lastMillis: Long,
)

fun exerciseRecords(
    sets: List<SetEntryEntity>,
    sessionExercises: List<SessionExerciseEntity>,
    sessions: List<SessionEntity>,
): List<ExerciseRecord> {
    val sesionesTerminadas = sessions.filter { it.finMillis != null }.associateBy { it.id }
    if (sesionesTerminadas.isEmpty()) return emptyList()
    val ejercicioPorClave = sessionExercises.associateBy { it.sessionId to it.orden }

    val trabajo = sets.filter { set ->
        set.completada &&
            !set.calentamiento &&
            set.sessionId in sesionesTerminadas &&
            (set.reps ?: 0) > 0
    }
    if (trabajo.isEmpty()) return emptyList()

    return trabajo.groupBy { it.nombreEjercicio }
        .map { (nombre, lista) ->
            val primera = lista.first()
            val snapshot = ejercicioPorClave[primera.sessionId to primera.orden]
            val tipo = snapshot?.tipo ?: sesionesTerminadas[primera.sessionId]?.tipo ?: WorkoutType.CUERPO_COMPLETO
            val timeBased = snapshot?.tipoRegistro == TipoRegistro.TIEMPO
            val equipo = snapshot?.equipo?.label ?: primera.equipo.label
            val conPeso = lista.filter { (it.pesoKg ?: 0.0) > 0.0 }
            val bestWeight = if (timeBased) null else conPeso.maxWithOrNull(
                compareBy<SetEntryEntity> { it.pesoKg ?: 0.0 }.thenBy { it.reps ?: 0 }
            )
            val mejoresE1rm = if (timeBased) {
                emptyList()
            } else {
                conPeso.mapNotNull { set ->
                    estimatedOneRmKg(set.pesoKg, set.reps)?.let { set to it }
                }
            }
            val bestE1rm = mejoresE1rm.maxByOrNull { it.second }
            val bestSeconds = if (timeBased) lista.maxOfOrNull { it.duracionSegundosEfectivos() } else null
            ExerciseRecord(
                nombre = nombre,
                tipo = tipo,
                equipo = equipo,
                timeBased = timeBased,
                sessionsCount = lista.map { it.sessionId }.distinct().size,
                totalSets = lista.size,
                totalVolumeKg = if (timeBased) 0.0 else lista.sumOf { (it.pesoKg ?: 0.0) * (it.reps ?: 0).toDouble() },
                bestWeightSet = bestWeight,
                bestE1RmKg = bestE1rm?.second,
                bestE1RmSet = bestE1rm?.first,
                bestRepsSet = if (timeBased) null else lista.maxByOrNull { it.reps ?: 0 },
                bestMinutes = if (timeBased) bestSeconds?.let { ceil(it / 60.0).toInt() } else null,
                bestSeconds = bestSeconds,
                lastMillis = lista.maxOf { sesionesTerminadas[it.sessionId]?.inicioMillis ?: 0L },
            )
        }
        .sortedWith(compareByDescending<ExerciseRecord> { it.lastMillis }.thenBy { it.nombre })
}

fun isTimeBasedExercise(sessionExercise: SessionExerciseEntity?): Boolean =
    sessionExercise?.tipoRegistro == TipoRegistro.TIEMPO

// ---- Descansos: exceso sobre el objetivo y valoración de la sesión ----

/** Segundos de descanso excedido acumulados en las series de una sesión. */
fun sessionRestOvertimeSeconds(sets: List<SetEntryEntity>): Int =
    sets.sumOf { it.descansoExcedidoSegundos.coerceAtLeast(0) }

/** Estadísticas de descansos excedidos: esta semana (lunes = mondayEpochDay) y todo el historial. */
data class RestOvertimeStats(
    val weekSeconds: Int,
    val totalSeconds: Int,
    val setsOver: Int,
    val sessionsOver: Int,
)

/**
 * Reúne los segundos de descanso excedido anotados en las series de sesiones terminadas.
 * [weekSeconds] cuenta solo la semana indicada; el resto es histórico.
 */
fun restOvertimeStats(
    sets: List<SetEntryEntity>,
    sessions: List<SessionEntity>,
    mondayEpochDay: Long,
    zone: ZoneId = ZoneId.systemDefault(),
): RestOvertimeStats {
    val terminadas = sessions.filter { it.finMillis != null }.associateBy { it.id }
    if (terminadas.isEmpty()) return RestOvertimeStats(0, 0, 0, 0)
    val domingo = mondayEpochDay + 6
    var semana = 0
    var total = 0
    val series = HashSet<Long>()
    val sesiones = HashSet<Long>()
    sets.forEach { set ->
        val excedido = set.descansoExcedidoSegundos.coerceAtLeast(0)
        if (excedido <= 0) return@forEach
        val sesion = terminadas[set.sessionId] ?: return@forEach
        total += excedido
        series += set.id
        sesiones += set.sessionId
        val dia = epochDayOfMillis(sesion.inicioMillis, zone)
        if (dia in mondayEpochDay..domingo) semana += excedido
    }
    return RestOvertimeStats(
        weekSeconds = semana,
        totalSeconds = total,
        setsOver = series.size,
        sessionsOver = sesiones.size,
    )
}

/** Recomendación orientativa según cómo se sintió el usuario en la última sesión valorada. */
fun recomendacionPorSensacion(sensacion: SensacionEntrenamiento): String = when (sensacion) {
    SensacionEntrenamiento.EXCELENTE ->
        "Te sentiste excelente: es buen momento para subir un poco las cargas o añadir una serie."
    SensacionEntrenamiento.BIEN ->
        "Buenas sensaciones: mantén el plan y busca pequeñas mejoras (peso o repeticiones)."
    SensacionEntrenamiento.MEDIO ->
        "Sensación regular: ajusta las cargas y respeta el descanso entre series."
    SensacionEntrenamiento.MAL ->
        "Te sentiste mal: baja la intensidad y prioriza dormir y comer bien antes de la próxima."
    SensacionEntrenamiento.FATAL ->
        "Sesión fatal: descansa o haz una sesión suave; no fuerces cargas hasta recuperarte."
}

/** Última sesión terminada que tiene valoración de sensación (o null si no hay). */
fun latestRatedSession(sessions: List<SessionEntity>): SessionEntity? =
    sessions.filter { it.finMillis != null && it.sensacion != null }
        .maxByOrNull { it.inicioMillis }

// ---- Extras de progreso: volumen por grupo muscular, esfuerzo por sesión y nuevos récords ----

/** Volumen de trabajo acumulado por tipo de entrenamiento. */
data class MuscleGroupVolume(
    val tipo: WorkoutType,
    val volumeKg: Double,
    val sets: Int,
)

/**
 * Volumen (kg) y nº de series de trabajo acumulados por tipo de entrenamiento a partir de
 * las sesiones terminadas. Usa la copia del ejercicio en la sesión; si falta, el tipo de la
 * sesión. Ordenado de mayor a menor volumen; excluye calentamientos y descansos.
 */
fun volumeByWorkoutType(
    sets: List<SetEntryEntity>,
    sessionExercises: List<SessionExerciseEntity>,
    sessions: List<SessionEntity>,
): List<MuscleGroupVolume> {
    val terminadas = sessions.filter { it.finMillis != null }.associateBy { it.id }
    if (terminadas.isEmpty()) return emptyList()
    val tipoPorEjercicio = sessionExercises.associate { (it.sessionId to it.orden) to it.tipo }
    val acumulado = mutableMapOf<WorkoutType, Pair<Double, Int>>()
    sets.forEach { set ->
        if (!set.completada || set.calentamiento) return@forEach
        val sesion = terminadas[set.sessionId] ?: return@forEach
        val tipo = tipoPorEjercicio[set.sessionId to set.orden] ?: sesion.tipo
        if (tipo == WorkoutType.DESCANSO) return@forEach
        val volumen = (set.pesoKg ?: 0.0) * (set.reps ?: 0).toDouble()
        val actual = acumulado[tipo] ?: (0.0 to 0)
        acumulado[tipo] = (actual.first + volumen) to (actual.second + 1)
    }
    return acumulado
        .map { (tipo, valor) -> MuscleGroupVolume(tipo, valor.first, valor.second) }
        .sortedWith(
            compareByDescending<MuscleGroupVolume> { it.volumeKg }
                .thenByDescending { it.sets }
                .thenBy { it.tipo.ordinal }
        )
}

/** Esfuerzo de una sesión terminada: series de trabajo, repeticiones totales y volumen. */
data class SessionEffort(
    val sessionId: Long,
    val fecha: Long, // epochDay local
    val series: Int,
    val reps: Int,
    val volumeKg: Double,
)

/**
 * Serie de esfuerzo por sesión de las últimas [limit] sesiones terminadas (de la más antigua
 * a la más reciente): series de trabajo (sin calentamientos), repeticiones sumadas y volumen.
 */
fun sessionEffortSeries(
    sets: List<SetEntryEntity>,
    sessions: List<SessionEntity>,
    limit: Int = 10,
    zone: ZoneId = ZoneId.systemDefault(),
): List<SessionEffort> {
    val terminadas = sessions.filter { it.finMillis != null }
        .sortedBy { it.inicioMillis }
        .takeLast(limit.coerceAtLeast(1))
    return terminadas.map { sesion ->
        val suyas = sets.filter { it.sessionId == sesion.id && it.completada && !it.calentamiento }
        SessionEffort(
            sessionId = sesion.id,
            fecha = epochDayOfMillis(sesion.inicioMillis, zone),
            series = suyas.size,
            reps = suyas.sumOf { it.reps ?: 0 },
            volumeKg = suyas.sumOf { (it.pesoKg ?: 0.0) * (it.reps ?: 0).toDouble() },
        )
    }
}

/** Récord nuevo conseguido en una sesión (para el aviso al finalizar). */
data class NewPr(
    val nombre: String,
    val pesoKg: Double? = null,
    val reps: Int? = null,
    val minutos: Int? = null,
    val duracionSegundos: Int? = null,
)

/**
 * Récords superados en [sessionId] frente a sesiones terminadas anteriores: mejor peso en
 * ejercicios de fuerza (mismo o mayor peso no cuenta como récord) y más minutos en
 * cardio/movilidad. La primera vez que se hace un ejercicio no se considera "nuevo" récord.
 */
fun newPrsForSession(
    sets: List<SetEntryEntity>,
    sessionExercises: List<SessionExerciseEntity>,
    sessions: List<SessionEntity>,
    sessionId: Long,
): List<NewPr> {
    val terminadas = sessions.filter { it.finMillis != null }.associateBy { it.id }
    val actual = terminadas[sessionId] ?: return emptyList()
    val snapshotPorEjercicio = sessionExercises.associateBy { (it.sessionId to it.orden) }
    fun timeBasedDe(set: SetEntryEntity): Boolean =
        snapshotPorEjercicio[set.sessionId to set.orden]?.tipoRegistro == TipoRegistro.TIEMPO

    val trabajo = sets.filter { it.completada && !it.calentamiento && (it.reps ?: 0) > 0 }
    val deAhora = trabajo.filter { it.sessionId == sessionId }
    if (deAhora.isEmpty()) return emptyList()
    val anteriores = trabajo.filter { it.sessionId != sessionId && it.sessionId in terminadas }

    val prs = mutableListOf<NewPr>()
    deAhora.groupBy { it.nombreEjercicio }.forEach { (nombre, lista) ->
        val timeBased = timeBasedDe(lista.first())
        val previos = anteriores.filter { it.nombreEjercicio == nombre }
        if (previos.isEmpty()) return@forEach
        if (timeBased) {
            val maxAhora = lista.maxOf { it.duracionSegundosEfectivos() }
            val maxAntes = previos.maxOf { it.duracionSegundosEfectivos() }
            if (maxAhora > maxAntes) {
                prs += NewPr(
                    nombre = nombre,
                    minutos = ceil(maxAhora / 60.0).toInt(),
                    duracionSegundos = maxAhora,
                )
            }
        } else {
            val conPesoAhora = lista.filter { (it.pesoKg ?: 0.0) > 0.0 }
            val conPesoAntes = previos.filter { (it.pesoKg ?: 0.0) > 0.0 }
            if (conPesoAhora.isNotEmpty() && conPesoAntes.isNotEmpty()) {
                val mejorAhora = conPesoAhora.maxWithOrNull(
                    compareBy<SetEntryEntity> { it.pesoKg ?: 0.0 }.thenBy { it.reps ?: 0 }
                )
                val mejorAntes = conPesoAntes.maxOf { it.pesoKg ?: 0.0 }
                if (mejorAhora != null && (mejorAhora.pesoKg ?: 0.0) > mejorAntes) {
                    prs += NewPr(
                        nombre = nombre,
                        pesoKg = mejorAhora.pesoKg,
                        reps = mejorAhora.reps,
                    )
                }
            }
        }
    }
    return prs.sortedBy { it.nombre }
}
