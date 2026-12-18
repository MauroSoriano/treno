package com.treno.app.data.db

import androidx.room.TypeConverter
import com.treno.app.data.model.AvailableUnits
import com.treno.app.data.model.DayStatus
import com.treno.app.data.model.Equipment
import com.treno.app.data.model.EventAction
import com.treno.app.data.model.FuenteAlimento
import com.treno.app.data.model.IntensidadCardio
import com.treno.app.data.model.NivelActividad
import com.treno.app.data.model.OrigenComida
import com.treno.app.data.model.ObjetivoNutricion
import com.treno.app.data.model.RestriccionNutricion
import com.treno.app.data.model.SensacionEntrenamiento
import com.treno.app.data.model.Sexo
import com.treno.app.data.model.TipoComida
import com.treno.app.data.model.TipoRegistro
import com.treno.app.data.model.WeightUnit
import com.treno.app.data.model.WorkoutType

/** Guarda los enums como texto legible en la base de datos local. */
class TrenoConverters {
    @TypeConverter
    fun weightUnitToName(value: WeightUnit): String = value.name

    @TypeConverter
    fun nameToWeightUnit(value: String): WeightUnit = WeightUnit.valueOf(value)

    @TypeConverter
    fun availableUnitsToName(value: AvailableUnits): String = value.name

    @TypeConverter
    fun nameToAvailableUnits(value: String): AvailableUnits = AvailableUnits.valueOf(value)

    @TypeConverter
    fun equipmentToName(value: Equipment): String = value.name

    @TypeConverter
    fun nameToEquipment(value: String): Equipment = Equipment.valueOf(value)

    @TypeConverter
    fun workoutTypeToName(value: WorkoutType): String = value.name

    @TypeConverter
    fun nameToWorkoutType(value: String): WorkoutType = WorkoutType.valueOf(value)

    @TypeConverter
    fun workoutTypesToNames(value: List<WorkoutType>): String =
        value.joinToString(",") { it.name }

    @TypeConverter
    fun namesToWorkoutTypes(value: String): List<WorkoutType> =
        if (value.isBlank()) emptyList() else value.split(",").map { WorkoutType.valueOf(it) }

    @TypeConverter
    fun dayStatusToName(value: DayStatus): String = value.name

    @TypeConverter
    fun nameToDayStatus(value: String): DayStatus = DayStatus.valueOf(value)

    @TypeConverter
    fun eventActionToName(value: EventAction): String = value.name

    @TypeConverter
    fun nameToEventAction(value: String): EventAction = EventAction.valueOf(value)

    @TypeConverter
    fun sexoToName(value: Sexo): String = value.name

    @TypeConverter
    fun nameToSexo(value: String): Sexo = Sexo.valueOf(value)

    @TypeConverter
    fun tipoRegistroToName(value: TipoRegistro): String = value.name

    @TypeConverter
    fun nameToTipoRegistro(value: String): TipoRegistro = TipoRegistro.valueOf(value)

    @TypeConverter
    fun intensidadToName(value: IntensidadCardio): String = value.name

    @TypeConverter
    fun nameToIntensidad(value: String): IntensidadCardio = IntensidadCardio.valueOf(value)

    @TypeConverter
    fun sensacionToName(value: SensacionEntrenamiento): String = value.name

    @TypeConverter
    fun nameToSensacion(value: String): SensacionEntrenamiento = SensacionEntrenamiento.valueOf(value)

    @TypeConverter
    fun objetivoNutricionToName(value: ObjetivoNutricion): String = value.name

    @TypeConverter
    fun nameToObjetivoNutricion(value: String): ObjetivoNutricion = ObjetivoNutricion.valueOf(value)

    @TypeConverter
    fun nivelActividadToName(value: NivelActividad): String = value.name

    @TypeConverter
    fun nameToNivelActividad(value: String): NivelActividad = NivelActividad.valueOf(value)

    @TypeConverter
    fun restriccionesToNames(value: List<RestriccionNutricion>): String =
        value.joinToString(",") { it.name }

    @TypeConverter
    fun namesToRestricciones(value: String): List<RestriccionNutricion> =
        if (value.isBlank()) emptyList()
        else value.split(",").mapNotNull { name -> RestriccionNutricion.entries.firstOrNull { it.name == name } }

    @TypeConverter
    fun stringListToText(value: List<String>): String = value.joinToString("\u001F")

    @TypeConverter
    fun textToStringList(value: String): List<String> =
        if (value.isBlank()) emptyList() else value.split("\u001F").map { it.trim() }.filter { it.isNotEmpty() }

    @TypeConverter
    fun fuenteAlimentoToName(value: FuenteAlimento): String = value.name

    @TypeConverter
    fun nameToFuenteAlimento(value: String): FuenteAlimento = FuenteAlimento.valueOf(value)

    @TypeConverter
    fun tipoComidaToName(value: TipoComida): String = value.name

    @TypeConverter
    fun nameToTipoComida(value: String): TipoComida = TipoComida.valueOf(value)

    @TypeConverter
    fun origenComidaToName(value: OrigenComida): String = value.name

    @TypeConverter
    fun nameToOrigenComida(value: String): OrigenComida = OrigenComida.valueOf(value)
}
