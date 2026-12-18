package com.treno.app.data.model

/** Datos de un ejercicio que el usuario crea desde la biblioteca. */
data class ExerciseDraft(
    val nombre: String,
    val tipo: WorkoutType,
    val musculoPrincipal: String = "",
    val musculosSecundarios: String = "",
    val equipo: Equipment = Equipment.MAQUINA,
    val unidades: AvailableUnits = AvailableUnits.AMBAS,
    val notas: String = "",
    val tipoRegistro: TipoRegistro = defaultTipoRegistro(tipo, nombre),
)

/** Resultado de guardar un ejercicio propio en la biblioteca. */
enum class ExerciseSaveResult(val message: String) {
    GUARDADO("Ejercicio creado"),
    NOMBRE_VACIO("Escribe un nombre para el ejercicio"),
    DUPLICADO("Ya existe un ejercicio con ese nombre"),
    TIPO_INVALIDO("Elige un tipo de entrenamiento"),
}
