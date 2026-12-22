package com.treno.app.data.model

/** Unidad que prefiere ver el usuario. El peso siempre se guarda en kg. */
enum class WeightUnit(val label: String) {
    KG("kg"),
    LB("lb"),
}

/** Unidades en las que un ejercicio o máquina admite peso. */
enum class AvailableUnits(val label: String) {
    KG("kg"),
    LB("lb"),
    AMBAS("kg / lb"),
}

enum class Equipment(val label: String) {
    BARRA("Barra"),
    MANCUERNAS("Mancuernas"),
    MAQUINA("Máquina"),
    POLEA("Polea"),
    SMITH("Smith"),
    PRENSA("Prensa"),
    PESO_CORPORAL("Peso corporal"),
    KETTLEBELL("Kettlebell"),
    BANDA("Banda"),
    CINTA("Cinta"),
    BICI("Bici"),
    REMO("Remo"),
    ELIPTICA("Elíptica"),
    TRX("TRX"),
    OTRO("Otro"),
}

/** Tipos de día del plan. DESCANSO es neutro: no cuenta como sesión ni rompe la racha. */
enum class WorkoutType(val label: String) {
    PECHO("Pecho"),
    ESPALDA("Espalda"),
    PIERNAS("Piernas"),
    HOMBROS("Hombros"),
    BRAZOS("Brazos"),
    CORE("Core"),
    CUERPO_COMPLETO("Cuerpo completo"),
    CARDIO("Cardio"),
    MOVILIDAD("Movilidad"),
    DESCANSO("Descanso"),
}

/**
 * Cómo se registra cada serie de un ejercicio en la sesión en vivo:
 * REPETICIONES (peso + reps) o TIEMPO (minutos, p. ej. cardio, movilidad o planchas).
 */
enum class TipoRegistro(val label: String, val ayuda: String) {
    REPETICIONES("Por repeticiones", "Peso y repeticiones, como en una serie normal."),
    TIEMPO("Por tiempo", "Se registran minutos (cardio, movilidad, isométricos…)."),
}

/**
 * Intensidad percibida de una serie de cardio por tiempo (cinta, elíptica, bici…).
 * Permite registrar varios tramos con distinta intensidad en el mismo ejercicio.
 */
enum class IntensidadCardio(val label: String) {
    SUAVE("Suave"),
    MODERADA("Moderada"),
    INTENSA("Intensa"),
}

/** Objetivo nutricional elegido por el usuario en su perfil. */
enum class ObjetivoNutricion(val label: String, val descripcion: String) {
    DEFICIT("Déficit", "Perder grasa comiendo algo menos de lo que gastas."),
    MANTENIMIENTO("Mantenimiento", "Mantener tu peso actual."),
    VOLUMEN("Volumen", "Ganar músculo comiendo algo más de lo que gastas."),
}

/** Nivel de actividad diaria fuera de los entrenamientos (multiplicador del metabolismo basal). */
enum class NivelActividad(val label: String, val descripcion: String, val factor: Double) {
    SEDENTARIO("Sedentario", "Poco movimiento fuera de entrenar", 1.2),
    LIGERO("Ligero", "Camino o actividad suave varios días", 1.375),
    MODERADO("Moderado", "Actividad regular o trabajo en movimiento", 1.55),
    ALTO("Alto", "Trabajo físico o mucho movimiento diario", 1.725),
}

/** Comida del día a la que pertenece un registro de nutrición. */
enum class TipoComida(val label: String) {
    DESAYUNO("Desayuno"),
    ALMUERZO("Almuerzo"),
    CENA("Cena"),
    SNACK("Snack"),
}

/** Origen de un registro de comida (búsqueda manual, voz/texto, favorito, plan…). */
enum class OrigenComida(val label: String) {
    MANUAL("Manual"),
    VOZ("Voz"),
    TEXTO("Texto"),
    CODIGO_BARRAS("Código de barras"),
    FAVORITO("Favorito"),
    GUARDADA("Guardada"),
    PLAN("Plan"),
}

/** Origen de un alimento de la biblioteca de nutrición. */
enum class FuenteAlimento(val label: String) {
    LOCAL("Local"),
    OPEN_FOOD_FACTS("Open Food Facts"),
    USDA("Aprox. internet"),
    USUARIO("Propio"),
    RECETA("Receta"),
}

/** Restricciones y alergias alimentarias que se aplican a recomendaciones y planes. */
enum class RestriccionNutricion(val label: String) {
    VEGETARIANO("Vegetariano"),
    VEGANO("Vegano"),
    SIN_GLUTEN("Sin gluten"),
    SIN_LACTOSA("Sin lactosa"),
    ALERGIA_FRUTOS_SECOS("Alergia a frutos secos"),
    ALERGIA_MARISCO("Alergia a marisco"),
    ALERGIA_HUEVO("Alergia al huevo"),
}

/**
 * Cómo se sintió el usuario al terminar una sesión (opcional). Se guarda con la sesión
 * y se usa para dar recomendaciones ajustadas en Progreso.
 */
enum class SensacionEntrenamiento(val label: String) {
    EXCELENTE("Excelente"),
    BIEN("Bien"),
    MEDIO("Medio"),
    MAL("Mal"),
    FATAL("Fatal"),
}

/**
 * Tipo de registro por defecto según el tipo de entrenamiento y el nombre del ejercicio.
 * Cardio y movilidad van por tiempo; los isométricos de core (planchas) también.
 * Se usa en el seed, las migraciones y como respaldo de backups antiguos.
 */
fun defaultTipoRegistro(tipo: WorkoutType, nombre: String = ""): TipoRegistro {
    if (tipo == WorkoutType.CARDIO || tipo == WorkoutType.MOVILIDAD) return TipoRegistro.TIEMPO
    val n = nombre.trim().lowercase(java.util.Locale.ROOT)
    val esIsometrico = n.contains("plancha") || n.contains("isometric") || n.contains("isométric") ||
        n.contains("hollow") || n.contains("l-sit") || n.contains("cuelgue")
    if (esIsometrico) return TipoRegistro.TIEMPO
    return TipoRegistro.REPETICIONES
}

/** Sexo declarado en el perfil corporal (opcional; solo se usa para estimar metabolismo basal). */
enum class Sexo(val label: String) {
    HOMBRE("Hombre"),
    MUJER("Mujer"),
    OTRO("Otro"),
}

enum class Pillar(val label: String) {
    FUERZA("Fuerza"),
    CARDIO("Cardio"),
    ENFOQUE("Enfoque"),
}

/** Estado de un día del plan. SALTADO_EVENTO = no entrenado por evento inesperado (neutro). */
enum class DayStatus {
    NORMAL,
    SALTADO_EVENTO,
}

/** Qué hacer con un entrenamiento que cae en un día cubierto por un evento inesperado. */
enum class EventAction(val label: String) {
    SALTAR("Saltar entrenamiento"),
    MOVER("Mover plan 1 día"),
}

fun WorkoutType.pillar(): Pillar = when (this) {
    WorkoutType.CARDIO -> Pillar.CARDIO
    WorkoutType.MOVILIDAD, WorkoutType.CORE -> Pillar.ENFOQUE
    else -> Pillar.FUERZA
}

/**
 * Un día puede combinar varios tipos (Pecho + Brazos, Hombros + Core…).
 * Descanso es excluyente: si está presente, el día es solo descanso.
 * El resultado queda en el orden canónico y sin duplicados.
 */
fun normalizeWorkoutTypes(tipos: List<WorkoutType>): List<WorkoutType> {
    val seleccion = tipos.toSet()
    if (WorkoutType.DESCANSO in seleccion) return listOf(WorkoutType.DESCANSO)
    return WorkoutType.entries.filter { it != WorkoutType.DESCANSO && it in seleccion }
}

fun List<WorkoutType>.displayLabel(): String =
    if (isEmpty()) "Sin planificar" else joinToString(" + ") { it.label }

private const val KG_PER_LB = 0.45359237

fun Double.kgTo(unit: WeightUnit): Double = if (unit == WeightUnit.KG) this else this / KG_PER_LB

fun Double.fromUnitToKg(unit: WeightUnit): Double = if (unit == WeightUnit.KG) this else this * KG_PER_LB

/** Devuelve el incremento del stepper en la unidad indicada. */
fun WeightUnit.step(): Double = if (this == WeightUnit.KG) 2.5 else 5.0
