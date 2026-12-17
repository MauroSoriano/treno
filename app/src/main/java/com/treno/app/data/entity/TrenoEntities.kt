package com.treno.app.data.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import com.treno.app.data.model.AvailableUnits
import com.treno.app.data.model.Equipment
import com.treno.app.data.model.WeightUnit
import com.treno.app.data.model.WorkoutType

/** Preferencias del usuario. Una sola fila (id = 1). */
@Entity(tableName = "profile")
data class ProfileEntity(
    @PrimaryKey val id: Int = 1,
    val weightUnit: WeightUnit = WeightUnit.KG,
    val weeklyGoal: Int = 4,
    val onboardingDone: Boolean = false,
)

/** Biblioteca de ejercicios: seed + ejercicios creados por el usuario. */
@Entity(
    tableName = "exercises",
    indices = [Index(value = ["nombre"]), Index(value = ["tipo"])],
)
data class ExerciseEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val nombre: String,
    val tipo: WorkoutType,
    val musculoPrincipal: String,
    val musculosSecundarios: String = "",
    val equipo: Equipment,
    val unidades: AvailableUnits,
    val notas: String = "",
    val esPropio: Boolean = false,
    val orden: Int = 0,
)

/**
 * Un día del plan semanal. La fecha es epochDay (semana de lunes a domingo).
 * `tipos` admite varios tipos combinados (ej. Pecho + Brazos) o solo Descanso.
 */
@Entity(
    tableName = "plan_days",
    indices = [Index(value = ["fecha"], unique = true)],
)
data class PlanDayEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val fecha: Long,
    val tipos: List<WorkoutType>,
    val notas: String = "",
    val plantillaId: Long? = null,
)

/** Eventos inesperados: protegen la racha, no cuentan como sesión. */
@Entity(tableName = "unexpected_events")
data class UnexpectedEventEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val fechaInicio: Long,
    val fechaFin: Long,
    val motivo: String,
)

/** Sesión realizada. Guarda el tipo para que el historial no cambie si se edita el plan. */
@Entity(tableName = "sessions")
data class SessionEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val inicioMillis: Long,
    val finMillis: Long? = null,
    val tipo: WorkoutType,
    val planDayId: Long? = null,
    val notas: String = "",
    val completada: Boolean = true,
)

/**
 * Serie registrada. El peso canónico está en kg; se conserva la unidad original
 * para auditoría (por ejemplo, máquinas con pila en lb).
 */
@Entity(
    tableName = "set_entries",
    foreignKeys = [
        ForeignKey(
            entity = SessionEntity::class,
            parentColumns = ["id"],
            childColumns = ["sessionId"],
            onDelete = ForeignKey.CASCADE,
        ),
    ],
    indices = [Index(value = ["sessionId"])],
)
data class SetEntryEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val sessionId: Long,
    val exerciseId: Long? = null,
    val nombreEjercicio: String,
    val equipo: Equipment,
    val orden: Int,
    val numeroSerie: Int,
    val pesoKg: Double? = null,
    val unidadOriginal: WeightUnit = WeightUnit.KG,
    val reps: Int? = null,
    val completada: Boolean = true,
    val calentamiento: Boolean = false,
    val rir: Int? = null,
    val notas: String = "",
)
