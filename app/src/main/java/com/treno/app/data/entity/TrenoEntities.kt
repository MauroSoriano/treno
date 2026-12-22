package com.treno.app.data.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import com.treno.app.data.model.AvailableUnits
import com.treno.app.data.model.DayStatus
import com.treno.app.data.model.Equipment
import com.treno.app.data.model.EventAction
import com.treno.app.data.model.FuenteAlimento
import com.treno.app.data.model.IntensidadCardio
import com.treno.app.data.model.NivelActividad
import com.treno.app.data.model.ObjetivoNutricion
import com.treno.app.data.model.OrigenComida
import com.treno.app.data.model.RestriccionNutricion
import com.treno.app.data.model.SensacionEntrenamiento
import com.treno.app.data.model.Sexo
import com.treno.app.data.model.TipoComida
import com.treno.app.data.model.TipoRegistro
import com.treno.app.data.model.WeightUnit
import com.treno.app.data.model.WorkoutType
import com.treno.app.data.model.defaultTipoRegistro

/**
 * Preferencias y datos corporales del usuario. Una sola fila (id = 1).
 * Los datos corporales son opcionales: si faltan, Progreso usa un peso de referencia
 * para estimar calorías y oculta las métricas que no se puedan calcular.
 */
@Entity(tableName = "profile")
data class ProfileEntity(
    @PrimaryKey val id: Int = 1,
    val weightUnit: WeightUnit = WeightUnit.KG,
    val weeklyGoal: Int = 4,
    val onboardingDone: Boolean = false,
    @ColumnInfo(defaultValue = "''")
    val nombre: String = "",
    val pesoKg: Double? = null,
    val alturaCm: Int? = null,
    val edad: Int? = null,
    val sexo: Sexo? = null,
    val grasaCorporalPct: Double? = null,
    val masaMuscularKg: Double? = null,
    @ColumnInfo(defaultValue = "0")
    val recordatorioActivo: Boolean = false,
    @ColumnInfo(defaultValue = "20")
    val recordatorioHora: Int = 20,
    @ColumnInfo(defaultValue = "0")
    val recordatorioMinuto: Int = 0,
    @ColumnInfo(defaultValue = "1")
    val avisoDescanso: Boolean = true,
    @ColumnInfo(defaultValue = "0")
    val resumenSemanalActivo: Boolean = false,
    // Medidas corporales opcionales (cm): se usan para estimar grasa y masa muscular.
    val cuelloCm: Double? = null,
    val cinturaCm: Double? = null,
    val caderaCm: Double? = null,
    val pechoCm: Double? = null,
    val brazoCm: Double? = null,
    /** true si el usuario fijó grasa/músculo a mano (no se recalculan con las fórmulas). */
    @ColumnInfo(defaultValue = "0")
    val composicionManual: Boolean = false,
    /** Ruta local de la foto de perfil elegida por el usuario (null = inicial con degradado). */
    val fotoPerfil: String? = null,
    // ---- Nutrición (v18) ----
    /** País del usuario en ISO-2 (CO, MX, ES…); necesario para buscar alimentos y desambiguar platos. */
    val pais: String? = null,
    val objetivoNutricion: ObjetivoNutricion? = null,
    /** Ajuste diario en kcal: negativo = déficit, positivo = volumen, 0 = mantenimiento. */
    @ColumnInfo(defaultValue = "0")
    val ritmoNutricion: Int = 0,
    @ColumnInfo(defaultValue = "3")
    val comidasPorDia: Int = 3,
    @ColumnInfo(defaultValue = "''")
    val restriccionesNutricion: List<RestriccionNutricion> = emptyList(),
    @ColumnInfo(defaultValue = "''")
    val alimentosEvitados: List<String> = emptyList(),
    val actividadDiaria: NivelActividad? = null,
    @ColumnInfo(defaultValue = "0")
    val recordatorioComidasActivo: Boolean = false,
    @ColumnInfo(defaultValue = "13")
    val recordatorioComidaHora: Int = 13,
    @ColumnInfo(defaultValue = "0")
    val recordatorioComidaMinuto: Int = 0,
    @ColumnInfo(defaultValue = "0")
    val resumenSemanalNutricion: Boolean = false,
    @ColumnInfo(defaultValue = "0")
    val nutricionOnboardingDone: Boolean = false,
    // ---- Objetivos por tipo de día (v26) ----
    /** true si el usuario definió macros objetivo distintos para día de entrenamiento y de descanso. */
    @ColumnInfo(defaultValue = "0")
    val macrosPorTipoDia: Boolean = false,
    val objetivoEntrenoKcal: Int? = null,
    val objetivoEntrenoProteG: Int? = null,
    val objetivoEntrenoCarbG: Int? = null,
    val objetivoEntrenoGrasG: Int? = null,
    val objetivoDescansoKcal: Int? = null,
    val objetivoDescansoProteG: Int? = null,
    val objetivoDescansoCarbG: Int? = null,
    val objetivoDescansoGrasG: Int? = null,
)

/**
 * Alimento de la biblioteca de nutrición: tabla local curada (platos típicos y básicos),
 * resultados de Open Food Facts en caché y alimentos propios. Nutrientes por 100 g/ml.
 */
@Entity(
    tableName = "food_items",
    indices = [Index(value = ["nombreNormalizado"]), Index(value = ["codigoBarras"])],
)
data class FoodItemEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val nombre: String,
    val nombreNormalizado: String,
    /** País para el que es típico (ISO-2); null = básico global o producto sin país. */
    val pais: String? = null,
    val fuente: FuenteAlimento = FuenteAlimento.LOCAL,
    val codigoBarras: String? = null,
    val porcionBaseGramos: Double = 100.0,
    val kcal100: Double = 0.0,
    val prote100: Double = 0.0,
    val carb100: Double = 0.0,
    val grasa100: Double = 0.0,
    val fibra100: Double = 0.0,
    val azucares100: Double? = null,
    val sodio100Mg: Double? = null,
    val unidadHabitual: String? = null,
    val gramosPorUnidad: Double? = null,
    val imagenUrl: String? = null,
    val esFavorito: Boolean = false,
    val vecesUsado: Int = 0,
    val ultimoUsoMillis: Long? = null,
    val actualizadoMillis: Long = 0L,
)

/**
 * Comida (desayuno, almuerzo, cena o snack) de un día. Agrupa sus alimentos en `meal_items`.
 */
@Entity(tableName = "meal_entries", indices = [Index(value = ["fecha"])])
data class MealEntryEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val fecha: Long,
    val tipoComida: TipoComida,
    val horaMillis: Long = System.currentTimeMillis(),
    val descripcion: String = "",
    val origen: OrigenComida = OrigenComida.MANUAL,
    val createdAt: Long = System.currentTimeMillis(),
)

/**
 * Alimento registrado dentro de una comida, con su porción y nutrientes ya calculados
 * (kcal/macros/fibra) para que el historial no cambie si luego se edita el alimento base.
 */
@Entity(
    tableName = "meal_items",
    foreignKeys = [
        ForeignKey(
            entity = MealEntryEntity::class,
            parentColumns = ["id"],
            childColumns = ["mealId"],
            onDelete = ForeignKey.CASCADE,
        ),
    ],
    indices = [Index(value = ["mealId"])],
)
data class MealItemEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val mealId: Long,
    val foodId: Long? = null,
    val nombre: String,
    val cantidad: Double,
    val unidad: String,
    val gramos: Double,
    val kcal: Double,
    val proteG: Double,
    val carbG: Double,
    val grasG: Double,
    val fibraG: Double,
    val fuente: FuenteAlimento = FuenteAlimento.LOCAL,
    val createdAt: Long = System.currentTimeMillis(),
)

/**
 * Alias recordado por el usuario para un nombre hablado/escrito: p. ej. «buñuelo» →
 * «Buñuelo colombiano». Lo crea el asistente de comidas al confirmar o elegir un alimento.
 */
@Entity(tableName = "food_aliases")
data class FoodAliasEntity(
    @PrimaryKey val alias: String,
    val foodId: Long,
    val createdAt: Long = System.currentTimeMillis(),
)

/**
 * Franja de recordatorio de comida configurada por el usuario (una por comida del día según
 * `comidasPorDia`). [hora]/[minuto] es el inicio del aviso; [horaFin]/[minutoFin] es un
 * rango opcional que se muestra en la notificación.
 */
@Entity(tableName = "meal_reminders")
data class MealReminderEntity(
    @PrimaryKey val id: Int,
    val orden: Int,
    val tipoComida: TipoComida,
    val etiqueta: String,
    val hora: Int,
    val minuto: Int,
    val horaFin: Int? = null,
    val minutoFin: Int? = null,
    val activo: Boolean = true,
)

/**
 * Medición corporal de un día (epochDay). Se guarda una por fecha: al guardar los datos
 * corporales en Perfil se actualiza la de hoy. Base del historial y de las gráficas.
 */
@Entity(
    tableName = "body_entries",
    indices = [Index(value = ["fecha"], unique = true)],
)
data class BodyEntryEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val fecha: Long,
    val pesoKg: Double? = null,
    val grasaCorporalPct: Double? = null,
    val masaMuscularKg: Double? = null,
    val cuelloCm: Double? = null,
    val cinturaCm: Double? = null,
    val caderaCm: Double? = null,
    val pechoCm: Double? = null,
    val brazoCm: Double? = null,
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
    /** Cómo se registra en la sesión en vivo: por repeticiones (peso + reps) o por tiempo (min). */
    @ColumnInfo(defaultValue = "'REPETICIONES'")
    val tipoRegistro: TipoRegistro = defaultTipoRegistro(tipo, nombre),
)

/**
 * Ejercicios habituales elegidos de la biblioteca para cada tipo de entrenamiento
 * (Pecho, Espalda, Piernas…). Base para la sesión en vivo.
 */
@Entity(
    tableName = "type_exercises",
    primaryKeys = ["tipo", "exerciseId"],
    foreignKeys = [
        ForeignKey(
            entity = ExerciseEntity::class,
            parentColumns = ["id"],
            childColumns = ["exerciseId"],
            onDelete = ForeignKey.CASCADE,
        ),
    ],
    indices = [Index(value = ["exerciseId"])],
)
data class TypeExerciseEntity(
    val tipo: WorkoutType,
    val exerciseId: Long,
    val orden: Int = 0,
)

/**
 * Plantilla propia guardada para un día de la semana (0 = lunes … 6 = domingo).
 * Por ejemplo, la selección de ejercicios de los jueves de pierna: se reutiliza en
 * todas las sesiones que se inicien ese día mientras exista la plantilla.
 */
@Entity(
    tableName = "day_presets",
    primaryKeys = ["diaSemana", "exerciseId"],
    foreignKeys = [
        ForeignKey(
            entity = ExerciseEntity::class,
            parentColumns = ["id"],
            childColumns = ["exerciseId"],
            onDelete = ForeignKey.CASCADE,
        ),
    ],
    indices = [Index(value = ["exerciseId"])],
)
data class DayPresetEntity(
    val diaSemana: Int,
    val exerciseId: Long,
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
    @ColumnInfo(defaultValue = "'NORMAL'")
    val estado: DayStatus = DayStatus.NORMAL,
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

/**
 * Sesión realizada. Guarda los tipos para que el historial no cambie si se edita el plan.
 * `tipo` se conserva como tipo principal (compatibilidad y resúmenes rápidos).
 */
@Entity(tableName = "sessions")
data class SessionEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val inicioMillis: Long,
    val finMillis: Long? = null,
    val tipo: WorkoutType,
    @ColumnInfo(defaultValue = "''")
    val tipos: List<WorkoutType> = emptyList(),
    val planDayId: Long? = null,
    val notas: String = "",
    /** true = sesión completada tal como estaba prevista; false = terminada incompleta. */
    val completada: Boolean = true,
    /** Motivo indicado por el usuario cuando la sesión se termina incompleta. */
    @ColumnInfo(defaultValue = "''")
    val motivoIncompleta: String = "",
    /** Cómo se sintió el usuario con el entrenamiento (opcional). */
    val sensacion: SensacionEntrenamiento? = null,
)

/**
 * Copia de un ejercicio dentro de una sesión. Se guarda el nombre y el equipo para que
 * editar o borrar la biblioteca no altere el historial. `descansoHastaMillis` permite
 * reanudar el temporizador aunque se cierre la app.
 */
@Entity(
    tableName = "session_exercises",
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
data class SessionExerciseEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val sessionId: Long,
    val orden: Int,
    val exerciseId: Long? = null,
    val nombre: String,
    val tipo: WorkoutType,
    val equipo: Equipment,
    val notas: String = "",
    val descansoSegundos: Int = 90,
    val descansoHastaMillis: Long? = null,
    /** Inicio del descanso actual (cuenta ascendente desde 0); null si no hay descanso activo. */
    val descansoInicioMillis: Long? = null,
    /** Copia del tipo de registro del ejercicio para que el historial no cambie si se edita. */
    @ColumnInfo(defaultValue = "'REPETICIONES'")
    val tipoRegistro: TipoRegistro = defaultTipoRegistro(tipo, nombre),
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
    /** Intensidad en series de cardio por tiempo (null en fuerza, movilidad o reps). */
    val intensidad: IntensidadCardio? = null,
    /** Duración exacta en segundos de series por tiempo (cronómetro o minutos × 60). */
    val duracionSegundos: Int? = null,
    /** Segundos que el descanso posterior a esta serie superó el objetivo (0 si no se pasó). */
    @ColumnInfo(defaultValue = "0")
    val descansoExcedidoSegundos: Int = 0,
)

/** Plan estándar: rutina base persistente que se puede editar y aplicar a cualquier semana. */
@Entity(tableName = "standard_plans")
data class StandardPlanEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val nombre: String,
    val esPredeterminado: Boolean = false,
)

@Entity(
    tableName = "standard_plan_days",
    primaryKeys = ["planId", "diaSemana"],
    foreignKeys = [
        ForeignKey(
            entity = StandardPlanEntity::class,
            parentColumns = ["id"],
            childColumns = ["planId"],
            onDelete = ForeignKey.CASCADE,
        ),
    ],
    indices = [Index(value = ["planId"])],
)
data class StandardPlanDayEntity(
    val planId: Long,
    val diaSemana: Int, // 0 = lunes … 6 = domingo
    val tipos: List<WorkoutType>,
)

/**
 * Resolución de un día de entrenamiento cubierto por un evento inesperado:
 * SALTAR (queda "no entrenado por evento") o MOVER (se corre el plan 1 día).
 * `snapshotBefore` guarda la semana previa para poder deshacer con exactitud.
 */
@Entity(
    tableName = "event_resolutions",
    foreignKeys = [
        ForeignKey(
            entity = UnexpectedEventEntity::class,
            parentColumns = ["id"],
            childColumns = ["eventId"],
            onDelete = ForeignKey.CASCADE,
        ),
    ],
    indices = [
        Index(value = ["fecha"]),
        Index(value = ["eventId", "fecha"], unique = true),
    ],
)
data class EventResolutionEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val eventId: Long,
    val fecha: Long,
    val accion: EventAction,
    val tiposAfectados: List<WorkoutType> = emptyList(),
    val tiposSaltadosSinDia: List<WorkoutType> = emptyList(),
    val snapshotBefore: String = "",
)

/** Comida frecuente guardada («mi desayuno habitual»): nombre + alimentos que la componen. */
@Entity(tableName = "saved_meals")
data class SavedMealEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val nombre: String,
    val tipoComida: TipoComida = TipoComida.DESAYUNO,
    val descripcion: String = "",
    val createdAt: Long = System.currentTimeMillis(),
)

@Entity(
    tableName = "saved_meal_items",
    foreignKeys = [
        ForeignKey(
            entity = SavedMealEntity::class,
            parentColumns = ["id"],
            childColumns = ["savedMealId"],
            onDelete = ForeignKey.CASCADE,
        ),
    ],
    indices = [Index(value = ["savedMealId"])],
)
data class SavedMealItemEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val savedMealId: Long,
    val foodId: Long? = null,
    val nombre: String,
    val cantidad: Double,
    val unidad: String,
    val gramos: Double,
    val kcal: Double,
    val proteG: Double,
    val carbG: Double,
    val grasG: Double,
    val fibraG: Double,
    val fuente: FuenteAlimento = FuenteAlimento.LOCAL,
    val createdAt: Long = System.currentTimeMillis(),
)

/** Plan de comidas guardado (1 o 7 días) con sus objetivos diarios. */
@Entity(tableName = "meal_plans")
data class MealPlanEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val nombre: String = "",
    val creadoMillis: Long = System.currentTimeMillis(),
    val dias: Int,
    val objetivoKcal: Int,
    val objetivoProteG: Int,
    val objetivoCarbG: Int,
    val objetivoGrasG: Int,
    val objetivoFibraG: Int,
    /** Antojo del día 0 (compatibilidad); null = todas las gastronomías. */
    val cocina: String? = null,
    /** Antojos por día del plan, p. ej. «0=Mexicana;2=Italiana». Null = ninguno. */
    val antojosPorDia: String? = null,
)

@Entity(
    tableName = "meal_plan_meals",
    foreignKeys = [
        ForeignKey(
            entity = MealPlanEntity::class,
            parentColumns = ["id"],
            childColumns = ["planId"],
            onDelete = ForeignKey.CASCADE,
        ),
    ],
    indices = [Index(value = ["planId"])],
)
data class MealPlanMealEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val planId: Long,
    val dia: Int,
    val orden: Int,
    val tipoComida: TipoComida,
    val etiqueta: String,
    val recetaId: Long? = null,
    val savedMealId: Long? = null,
    val nombre: String,
    val raciones: Double,
    val kcal: Double,
    val proteG: Double,
    val carbG: Double,
    val grasG: Double,
    val fibraG: Double,
    val imagen: String = "",
    /** Antojo de gastronomía aplicado solo a esta comida (null = hereda el del día). */
    val cocina: String? = null,
)

/** Ítem de la lista de la compra (agrupado por categoría, con casilla para marcar). */
@Entity(tableName = "shopping_items")
data class ShoppingItemEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val nombre: String,
    val categoria: String,
    val cantidadTexto: String,
    val marcado: Boolean = false,
    val createdAt: Long = System.currentTimeMillis(),
)

/** Receta propia del usuario (ingredientes y pasos como texto separado por saltos de línea). */
@Entity(tableName = "user_recipes")
data class UserRecipeEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val nombre: String,
    val descripcion: String,
    val raciones: Int,
    val minutos: Int,
    val ingredientesTexto: String,
    val pasosTexto: String,
    val kcal: Int,
    val proteG: Int,
    val carbG: Int,
    val grasG: Int,
    val fibraG: Int,
    val createdAt: Long = System.currentTimeMillis(),
)
