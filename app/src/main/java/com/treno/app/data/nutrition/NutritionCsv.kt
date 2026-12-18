package com.treno.app.data.nutrition

import com.treno.app.data.entity.MealEntryEntity
import com.treno.app.data.entity.MealItemEntity
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale

/** CSV de nutrición listo para guardar o compartir, con el número de filas de alimentos. */
data class CsvNutricion(val texto: String, val filas: Int)

private const val CSV_NUTRICION_HEADER =
    "fecha,hora,tipo_comida,alimento,cantidad,unidad,gramos,kcal,proteina_g,carbohidratos_g,grasa_g,fibra_g,origen_comida,fuente_alimento"

private fun csvNutricionEscape(value: String): String {
    val necesita = value.any { it == ',' || it == '"' || it == '\n' || it == '\r' }
    return if (necesita) "\"" + value.replace("\"", "\"\"") + "\"" else value
}

private fun decimalCsv(value: Double): String = String.format(Locale.US, "%.1f", value)

/**
 * Exporta una fila por alimento registrado en el diario, ordenadas por fecha, hora y orden
 * de registro. [zone] permite fijar la zona horaria en tests (por defecto la del teléfono).
 */
fun generarCsvNutricion(
    comidas: List<MealEntryEntity>,
    items: List<MealItemEntity>,
    zone: ZoneId = ZoneId.systemDefault(),
): CsvNutricion {
    val itemsPorComida = items.groupBy { it.mealId }
    val fechaFmt = DateTimeFormatter.ISO_LOCAL_DATE
    val horaFmt = DateTimeFormatter.ofPattern("HH:mm", Locale.ROOT)
    val sb = StringBuilder()
    sb.append(CSV_NUTRICION_HEADER).append("\r\n")
    var filas = 0
    for (comida in comidas.sortedWith(compareBy<MealEntryEntity> { it.fecha }.thenBy { it.horaMillis }.thenBy { it.id })) {
        val delComida = itemsPorComida[comida.id].orEmpty().sortedWith(compareBy<MealItemEntity> { it.createdAt }.thenBy { it.id })
        if (delComida.isEmpty()) continue
        val fecha = LocalDate.ofEpochDay(comida.fecha).format(fechaFmt)
        val hora = Instant.ofEpochMilli(comida.horaMillis).atZone(zone).toLocalTime().format(horaFmt)
        for (item in delComida) {
            val celdas = listOf(
                fecha,
                hora,
                comida.tipoComida.label,
                item.nombre,
                decimalCsv(item.cantidad),
                item.unidad,
                decimalCsv(item.gramos),
                decimalCsv(item.kcal),
                decimalCsv(item.proteG),
                decimalCsv(item.carbG),
                decimalCsv(item.grasG),
                decimalCsv(item.fibraG),
                comida.origen.label,
                item.fuente.label,
            )
            sb.append(celdas.joinToString(",") { csvNutricionEscape(it) }).append("\r\n")
            filas++
        }
    }
    return CsvNutricion(texto = sb.toString(), filas = filas)
}
