package com.treno.app.data.nutrition

import com.treno.app.data.entity.UserRecipeEntity

/** Datos de una receta propia que llegan del formulario de la app. */
data class UserRecipeInput(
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
)

/** Líneas no vacías de un texto multlínea (ingredientes o pasos). */
fun lineasNoVacias(texto: String): List<String> =
    texto.lines().map { it.trim() }.filter { it.isNotBlank() }

/**
 * Valida el formulario de receta propia. Devuelve null si es válido o un mensaje de error
 * para mostrar al usuario.
 */
fun validarRecetaPropia(input: UserRecipeInput): String? {
    val nombre = input.nombre.trim()
    if (nombre.length < 3) return "Escribe un nombre de al menos 3 letras."
    if (nombre.length > 80) return "El nombre es demasiado largo (máximo 80)."
    if (input.raciones !in 1..20) return "Las raciones deben estar entre 1 y 20."
    if (input.minutos !in 1..600) return "El tiempo debe estar entre 1 y 600 minutos."
    if (lineasNoVacias(input.ingredientesTexto).isEmpty()) return "Añade al menos un ingrediente (uno por línea)."
    if (lineasNoVacias(input.pasosTexto).isEmpty()) return "Añade al menos un paso de preparación."
    if (input.kcal !in 1..5000) return "Las kcal por ración deben estar entre 1 y 5000."
    if (input.proteG < 0 || input.carbG < 0 || input.grasG < 0 || input.fibraG < 0) {
        return "Los macros y la fibra no pueden ser negativos."
    }
    return null
}

/** Convierte una receta propia guardada en el modelo común [Receta] (id negativo). */
fun UserRecipeEntity.aReceta(): Receta = Receta(
    id = -id,
    nombre = nombre,
    pais = null,
    descripcion = descripcion.ifBlank { "Receta propia" },
    minutos = minutos.coerceAtLeast(1),
    raciones = raciones.coerceAtLeast(1),
    ingredientes = lineasNoVacias(ingredientesTexto),
    pasos = lineasNoVacias(pasosTexto),
    kcal = kcal,
    proteG = proteG,
    carbG = carbG,
    grasG = grasG,
    fibraG = fibraG,
    videoBusqueda = "$nombre casera",
    imagen = "",
    cocina = "",
    esPropia = true,
)
