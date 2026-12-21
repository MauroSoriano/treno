package com.treno.app.data.nutrition

import com.treno.app.data.entity.ProfileEntity
import com.treno.app.data.model.NivelActividad
import com.treno.app.data.model.ObjetivoNutricion
import com.treno.app.data.model.Sexo
import com.treno.app.data.model.WorkoutType
import com.treno.app.data.progress.bmrMifflin
import kotlin.math.roundToInt

/** País disponible para priorizar alimentos y desambiguar platos regionales. */
data class PaisNutricion(val codigo: String, val nombre: String)

/** Países hispanohablantes (ISO-2) + «Otro». El primero que coincida con la región del sistema se sugiere. */
val PAISES_NUTRICION: List<PaisNutricion> = listOf(
    PaisNutricion("CO", "Colombia"),
    PaisNutricion("MX", "México"),
    PaisNutricion("ES", "España"),
    PaisNutricion("AR", "Argentina"),
    PaisNutricion("PE", "Perú"),
    PaisNutricion("CL", "Chile"),
    PaisNutricion("EC", "Ecuador"),
    PaisNutricion("VE", "Venezuela"),
    PaisNutricion("GT", "Guatemala"),
    PaisNutricion("CU", "Cuba"),
    PaisNutricion("BO", "Bolivia"),
    PaisNutricion("DO", "República Dominicana"),
    PaisNutricion("HN", "Honduras"),
    PaisNutricion("PY", "Paraguay"),
    PaisNutricion("SV", "El Salvador"),
    PaisNutricion("NI", "Nicaragua"),
    PaisNutricion("CR", "Costa Rica"),
    PaisNutricion("PA", "Panamá"),
    PaisNutricion("UY", "Uruguay"),
    PaisNutricion("PR", "Puerto Rico"),
    PaisNutricion("GQ", "Guinea Ecuatorial"),
    PaisNutricion("OT", "Otro"),
)

fun nombrePais(codigo: String?): String? =
    codigo?.let { c -> PAISES_NUTRICION.firstOrNull { it.codigo == c }?.nombre }

fun esPaisValido(codigo: String?): Boolean =
    codigo != null && PAISES_NUTRICION.any { it.codigo == codigo }

/** Devuelve el código de país si la región del sistema (Locale.country) está en la lista. */
fun paisSugeridoPorRegion(region: String?): String? {
    val r = region?.trim()?.uppercase() ?: return null
    return PAISES_NUTRICION.firstOrNull { it.codigo == r && it.codigo != "OT" }?.codigo
}

/** Opción de ritmo (ajuste diario en kcal) para un objetivo. Negativo = déficit, positivo = volumen. */
data class RitmoNutricionOpcion(val kcal: Int, val etiqueta: String, val descripcion: String)

fun ritmoOpciones(objetivo: ObjetivoNutricion): List<RitmoNutricionOpcion> = when (objetivo) {
    ObjetivoNutricion.DEFICIT -> listOf(
        RitmoNutricionOpcion(-250, "Suave", "≈ 0,25 kg por semana"),
        RitmoNutricionOpcion(-500, "Moderado", "≈ 0,5 kg por semana"),
        RitmoNutricionOpcion(-750, "Intenso", "≈ 0,75 kg por semana (respeta el mínimo seguro de calorías)"),
    )
    ObjetivoNutricion.MANTENIMIENTO -> listOf(
        RitmoNutricionOpcion(0, "Mantener", "Mismo peso"),
    )
    ObjetivoNutricion.VOLUMEN -> listOf(
        RitmoNutricionOpcion(200, "Suave", "≈ 0,2 kg por semana"),
        RitmoNutricionOpcion(350, "Moderado", "≈ 0,35 kg por semana"),
    )
}

fun ritmoPorDefecto(objetivo: ObjetivoNutricion): Int = ritmoOpciones(objetivo).first().kcal

/** ¿El perfil ya tiene lo mínimo para usar Nutrición? */
fun nutritionProfileComplete(profile: ProfileEntity?): Boolean =
    profile != null && esPaisValido(profile.pais) && profile.objetivoNutricion != null

/**
 * Datos que faltan para poder calcular el objetivo diario y generar planes de comida:
 * peso, altura, edad y sexo (sección Datos corporales de Perfil).
 */
fun datosFaltantesObjetivo(profile: ProfileEntity?): List<String> {
    if (profile == null) return listOf("perfil")
    val faltan = mutableListOf<String>()
    if ((profile.pesoKg ?: 0.0) <= 0.0) faltan += "peso"
    if ((profile.alturaCm ?: 0) < 50) faltan += "altura"
    if ((profile.edad ?: 0) <= 0) faltan += "edad"
    return faltan
}

/**
 * Objetivo diario estimado de calorías, macros y fibra a partir del perfil corporal
 * (Mifflin-St Jeor + nivel de actividad) y del objetivo/ritmo elegidos.
 *
 * - Déficit: nunca baja de 1.200 kcal (mujeres) / 1.500 (hombres) ni del 85 % del BMR.
 * - Volumen: nunca supera el 115 % del gasto energético total (GET).
 * - Proteína 1,8 g/kg (mantenimiento) o 2,0 g/kg (déficit/volumen), grasa 0,9 g/kg con
 *   mínimo del 20 % de las kcal, carbohidratos el resto; fibra 14 g por cada 1.000 kcal
 *   (entre 25 y 35 g).
 */
data class NutritionTarget(
    val kcal: Int,
    val proteinG: Int,
    val carbsG: Int,
    val fatG: Int,
    val fiberG: Int,
    val bmr: Int,
    val tdee: Int,
    /** true si el ritmo pedido se recortó por los límites de seguridad. */
    val ajustado: Boolean,
    val nota: String? = null,
)

/** Tipo de día del plan para aplicar un objetivo de macros distinto. */
enum class TipoDiaEntreno(val label: String) {
    ENTRENO("Entrenamiento"),
    DESCANSO("Descanso"),
}

/**
 * Clasifica los tipos de entrenamiento planificados para una fecha:
 * - [TipoDiaEntreno.DESCANSO] si el día está planificado solo como descanso.
 * - [TipoDiaEntreno.ENTRENO] si hay al menos un entrenamiento activo.
 * - null si no hay plan para esa fecha (se usa el objetivo general).
 */
fun tipoDiaEntreno(tipos: List<WorkoutType>?): TipoDiaEntreno? {
    if (tipos.isNullOrEmpty()) return null
    val activos = tipos.filter { it != WorkoutType.DESCANSO }
    return if (activos.isEmpty()) TipoDiaEntreno.DESCANSO else TipoDiaEntreno.ENTRENO
}

/**
 * Objetivo diario según el tipo de día (entrenamiento o descanso). Si el perfil no
 * activó objetivos por tipo de día, o el día no tiene plan, devuelve el objetivo general.
 */
fun nutritionTargetForDay(
    profile: ProfileEntity?,
    tipoDia: TipoDiaEntreno?,
): NutritionTarget? {
    val base = nutritionTargetFor(profile) ?: return null
    if (profile == null || !profile.macrosPorTipoDia || tipoDia == null) return base
    val kcal = when (tipoDia) {
        TipoDiaEntreno.ENTRENO -> profile.objetivoEntrenoKcal
        TipoDiaEntreno.DESCANSO -> profile.objetivoDescansoKcal
    } ?: return base
    if (kcal <= 0) return base
    val prote = when (tipoDia) {
        TipoDiaEntreno.ENTRENO -> profile.objetivoEntrenoProteG
        TipoDiaEntreno.DESCANSO -> profile.objetivoDescansoProteG
    }?.takeIf { it >= 0 } ?: base.proteinG
    val carb = when (tipoDia) {
        TipoDiaEntreno.ENTRENO -> profile.objetivoEntrenoCarbG
        TipoDiaEntreno.DESCANSO -> profile.objetivoDescansoCarbG
    }?.takeIf { it >= 0 } ?: base.carbsG
    val gras = when (tipoDia) {
        TipoDiaEntreno.ENTRENO -> profile.objetivoEntrenoGrasG
        TipoDiaEntreno.DESCANSO -> profile.objetivoDescansoGrasG
    }?.takeIf { it >= 0 } ?: base.fatG
    val fibra = ((kcal / 1000.0) * 14.0).roundToInt().coerceIn(25, 35)
    return base.copy(
        kcal = kcal,
        proteinG = prote,
        carbsG = carb,
        fatG = gras,
        fiberG = fibra,
        ajustado = false,
        nota = "Objetivo personalizado para día de ${tipoDia.label.lowercase()}.",
    )
}

fun nutritionTargetFor(
    profile: ProfileEntity?,
    objetivo: ObjetivoNutricion? = profile?.objetivoNutricion,
    ritmoKcal: Int? = profile?.ritmoNutricion,
    actividad: NivelActividad? = profile?.actividadDiaria,
): NutritionTarget? {
    if (profile == null || objetivo == null) return null
    val peso = profile.pesoKg?.takeIf { it > 0.0 } ?: return null
    val altura = profile.alturaCm?.takeIf { it >= 50 } ?: return null
    val edad = profile.edad?.takeIf { it > 0 } ?: return null
    // El sexo es opcional en el perfil: si no se indicó se usa la fórmula neutra (Sexo.OTRO)
    // para poder calcular el objetivo y generar planes sin obligar a rellenarlo.
    val sexo = profile.sexo ?: Sexo.OTRO
    val bmrReal = bmrMifflin(peso, altura, edad, sexo) ?: return null
    val bmr = bmrReal.roundToInt().coerceAtLeast(1)
    val factor = (actividad ?: NivelActividad.LIGERO).factor
    val tdee = (bmr * factor).roundToInt()

    val opciones = ritmoOpciones(objetivo)
    val ritmoPedido = when (objetivo) {
        ObjetivoNutricion.MANTENIMIENTO -> 0
        ObjetivoNutricion.DEFICIT ->
            ritmoKcal?.takeIf { r -> r < 0 } ?: opciones.first().kcal
        ObjetivoNutricion.VOLUMEN ->
            ritmoKcal?.takeIf { r -> r > 0 } ?: opciones.first().kcal
    }
    val bruto = tdee + ritmoPedido

    var ajustado = false
    var nota: String? = null
    val kcal = when (objetivo) {
        ObjetivoNutricion.MANTENIMIENTO -> tdee
        ObjetivoNutricion.DEFICIT -> {
            val minimoPorSexo = if (sexo == Sexo.MUJER) 1_200 else 1_500
            val minimoPorBmr = (bmr * 0.85).roundToInt()
            val piso = maxOf(minimoPorSexo, minimoPorBmr)
            if (bruto < piso) {
                ajustado = true
                nota = "Se ajustó el déficit para no bajar de un mínimo seguro ($piso kcal)."
                piso
            } else {
                bruto
            }
        }
        ObjetivoNutricion.VOLUMEN -> {
            val techo = (tdee * 1.15).roundToInt()
            if (bruto > techo) {
                ajustado = true
                nota = "Se ajustó el superávit para no superar el 15 % de tu gasto diario ($techo kcal)."
                techo
            } else {
                bruto
            }
        }
    }

    val proteinRaw = (peso * if (objetivo == ObjetivoNutricion.MANTENIMIENTO) 1.8 else 2.0).roundToInt()
    val fatRaw = maxOf(
        (peso * 0.9).roundToInt(),
        ((kcal * 0.20) / 9.0).roundToInt(),
    )
    // Evitar que proteína o grasa se coman más del 40 % de las kcal cada una.
    val maxProtein = ((kcal * 0.40) / 4.0).roundToInt().coerceAtLeast(0)
    val maxFat = ((kcal * 0.40) / 9.0).roundToInt().coerceAtLeast(0)
    val proteinG = proteinRaw.coerceIn(0, maxProtein)
    val fatG = fatRaw.coerceIn(0, maxFat)
    val carbsG = ((kcal - proteinG * 4 - fatG * 9) / 4.0).roundToInt().coerceAtLeast(0)
    val fiberG = ((kcal / 1000.0) * 14.0).roundToInt().coerceIn(25, 35)

    return NutritionTarget(
        kcal = kcal,
        proteinG = proteinG,
        carbsG = carbsG,
        fatG = fatG,
        fiberG = fiberG,
        bmr = bmr,
        tdee = tdee,
        ajustado = ajustado,
        nota = nota,
    )
}
