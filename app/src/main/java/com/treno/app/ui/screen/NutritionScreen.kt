package com.treno.app.ui.screen

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.Restaurant
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.treno.app.data.entity.FoodItemEntity
import com.treno.app.data.entity.ProfileEntity
import com.treno.app.data.model.FuenteAlimento
import com.treno.app.data.nutrition.FoodSearchResult
import com.treno.app.data.nutrition.foodItemPaisLabel
import com.treno.app.data.nutrition.kcalForGrams
import com.treno.app.data.nutrition.nutritionProfileComplete
import com.treno.app.data.nutrition.nutritionTargetFor
import com.treno.app.data.nutrition.nombrePais
import com.treno.app.data.progress.formatInteger
import kotlinx.coroutines.launch
import com.treno.app.ui.theme.Amber
import com.treno.app.ui.theme.BrandGreen
import com.treno.app.ui.theme.TrenoBg
import com.treno.app.ui.theme.TrenoBorder
import com.treno.app.ui.theme.TrenoMuted
import com.treno.app.ui.theme.TrenoSurface
import com.treno.app.ui.theme.TrenoSurface2
import com.treno.app.ui.theme.TrenoText
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Locale

/**
 * Pestaña Nutrición (fase N0.1): si falta país u objetivo en el perfil muestra la
 * invitación a completarlo; cuando ya están, muestra el diario vacío con el objetivo
 * diario estimado y el aviso de que el registro de comidas llega en la siguiente fase.
 */
@Composable
fun NutritionScreen(
    profile: ProfileEntity? = null,
    onOpenProfile: () -> Unit = {},
    onSearchFoods: suspend (query: String, pais: String?) -> FoodSearchResult = { _, _ -> FoodSearchResult() },
    modifier: Modifier = Modifier,
) {
    val completa = nutritionProfileComplete(profile)
    val target = remember(profile) { nutritionTargetFor(profile) }
    val esLocale = remember { Locale.forLanguageTag("es-ES") }
    var consulta by remember { mutableStateOf("") }
    var buscando by remember { mutableStateOf(false) }
    var resultado by remember { mutableStateOf<FoodSearchResult?>(null) }
    val scope = rememberCoroutineScope()
    val lanzarBusqueda: () -> Unit = {
        val texto = consulta.trim()
        if (texto.isNotEmpty() && !buscando) {
            scope.launch {
                buscando = true
                resultado = runCatching { onSearchFoods(texto, profile?.pais) }
                    .getOrElse { FoodSearchResult(aviso = "No se pudo buscar: ${it.message ?: "error de red"}") }
                buscando = false
            }
        }
    }
    val fechaTexto = remember(esLocale) {
        val fecha = LocalDate.now()
        val dia = fecha.format(DateTimeFormatter.ofPattern("EEEE d MMM", esLocale))
            .replaceFirstChar { if (it.isLowerCase()) it.titlecase(esLocale) else it.toString() }
        dia.uppercase(esLocale)
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(TrenoBg)
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 16.dp),
    ) {
        Text(
            "NUTRICIÓN",
            color = BrandGreen,
            fontSize = 10.sp,
            fontWeight = FontWeight.SemiBold,
            letterSpacing = 1.6.sp,
        )
        Spacer(Modifier.height(2.dp))
        Text("Tu alimentación", color = TrenoText, fontSize = 28.sp, fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(4.dp))
        Text(
            "Comidas, calorías y recomendaciones según tu objetivo.",
            color = TrenoMuted,
            fontSize = 12.sp,
            lineHeight = 17.sp,
        )
        Spacer(Modifier.height(18.dp))

        if (!completa) {
            IncompleteNutritionCard(profile = profile, onOpenProfile = onOpenProfile)
        } else {
            val pais = nombrePais(profile?.pais).orEmpty()
            val objetivo = profile?.objetivoNutricion?.label.orEmpty()
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    fechaTexto,
                    color = TrenoMuted,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.SemiBold,
                    letterSpacing = 1.2.sp,
                    modifier = Modifier.weight(1f),
                )
                Text(
                    listOf(pais, objetivo).filter { it.isNotBlank() }.joinToString(" · "),
                    color = BrandGreen,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.SemiBold,
                )
            }

            Spacer(Modifier.height(10.dp))
            val shape = RoundedCornerShape(18.dp)
            Surface(
                color = TrenoSurface,
                shape = shape,
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, TrenoBorder, shape),
            ) {
                Column(Modifier.padding(16.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            "RESUMEN DE HOY",
                            color = TrenoMuted,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.SemiBold,
                            letterSpacing = 1.2.sp,
                            modifier = Modifier.weight(1f),
                        )
                        Text("Objetivo diario", color = TrenoMuted, fontSize = 10.sp)
                    }
                    Spacer(Modifier.height(8.dp))
                    if (target != null) {
                        Row(verticalAlignment = Alignment.Bottom) {
                            Text("0", color = TrenoText, fontSize = 34.sp, fontWeight = FontWeight.Bold)
                            Spacer(Modifier.width(4.dp))
                            Text(
                                "/ ${formatInteger(target.kcal)} kcal",
                                color = TrenoMuted,
                                fontSize = 14.sp,
                                fontWeight = FontWeight.SemiBold,
                                modifier = Modifier.padding(bottom = 5.dp),
                            )
                        }
                        Spacer(Modifier.height(10.dp))
                        MacroRow("Proteína", 0, target.proteinG)
                        Spacer(Modifier.height(6.dp))
                        MacroRow("Carbohidratos", 0, target.carbsG)
                        Spacer(Modifier.height(6.dp))
                        MacroRow("Grasa", 0, target.fatG)
                        Spacer(Modifier.height(6.dp))
                        MacroRow("Fibra", 0, target.fiberG)
                        if (target.ajustado && target.nota != null) {
                            Spacer(Modifier.height(8.dp))
                            Text(target.nota, color = Amber, fontSize = 10.sp, lineHeight = 14.sp)
                        }
                    } else {
                        Text(
                            "Completa peso, altura, edad y sexo en Datos corporales (Perfil) para calcular tu objetivo diario de calorías y macros.",
                            color = TrenoMuted,
                            fontSize = 12.sp,
                            lineHeight = 17.sp,
                        )
                    }
                }
            }

            Spacer(Modifier.height(12.dp))
            Surface(
                color = TrenoSurface,
                shape = shape,
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, TrenoBorder, shape),
            ) {
                Column(Modifier.padding(16.dp)) {
                    Text(
                        "REGISTRAR COMIDA",
                        color = TrenoMuted,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.SemiBold,
                        letterSpacing = 1.2.sp,
                    )
                    Spacer(Modifier.height(8.dp))
                    val fieldShape = RoundedCornerShape(12.dp)
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(fieldShape)
                            .background(TrenoSurface2)
                            .border(1.dp, TrenoBorder, fieldShape)
                            .padding(horizontal = 12.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            "Describe tu comida…",
                            color = TrenoMuted,
                            fontSize = 13.sp,
                            modifier = Modifier.weight(1f),
                        )
                        Box(
                            modifier = Modifier
                                .size(30.dp)
                                .clip(CircleShape)
                                .background(TrenoSurface),
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(
                                Icons.Rounded.Restaurant,
                                contentDescription = null,
                                tint = TrenoMuted,
                                modifier = Modifier.size(15.dp),
                            )
                        }
                    }
                    Spacer(Modifier.height(8.dp))
                    Text(
                        "El registro por texto y voz, las porciones y la búsqueda de alimentos llegarán en la siguiente fase. " +
                            "La búsqueda usará tu país (${pais}) para priorizar platos locales.",
                        color = TrenoMuted,
                        fontSize = 11.sp,
                        lineHeight = 15.sp,
                    )
                }
            }

            Spacer(Modifier.height(12.dp))
            Surface(
                color = TrenoSurface,
                shape = shape,
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, TrenoBorder, shape),
            ) {
                Column(Modifier.padding(16.dp)) {
                    Text(
                        "BUSCAR ALIMENTO",
                        color = TrenoMuted,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.SemiBold,
                        letterSpacing = 1.2.sp,
                    )
                    Spacer(Modifier.height(8.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        OutlinedTextField(
                            value = consulta,
                            onValueChange = {
                                consulta = it.take(60)
                                if (it.isBlank()) resultado = null
                            },
                            placeholder = { Text("Ej. arepa, buñuelo, arroz…", fontSize = 13.sp) },
                            singleLine = true,
                            modifier = Modifier.weight(1f),
                        )
                        Spacer(Modifier.width(8.dp))
                        val buscarShape = RoundedCornerShape(13.dp)
                        Box(
                            modifier = Modifier
                                .clip(buscarShape)
                                .background(
                                    if (consulta.isNotBlank() && !buscando) BrandGreen else TrenoSurface2
                                )
                                .clickable(enabled = consulta.isNotBlank() && !buscando) { lanzarBusqueda() }
                                .padding(horizontal = 16.dp, vertical = 15.dp),
                            contentAlignment = Alignment.Center,
                        ) {
                            Text(
                                if (buscando) "…" else "Buscar",
                                color = if (consulta.isNotBlank() && !buscando) Color(0xFF182108) else TrenoMuted,
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 13.sp,
                            )
                        }
                    }
                    Spacer(Modifier.height(6.dp))
                    Text(
                        "Biblioteca local + Open Food Facts (solo se envía el texto buscado; tu país se usa en el teléfono, sin datos personales). " +
                            "Los resultados quedan guardados en el teléfono para buscar sin conexión.",
                        color = TrenoMuted,
                        fontSize = 10.sp,
                        lineHeight = 14.sp,
                    )
                    if (buscando) {
                        Spacer(Modifier.height(10.dp))
                        Text("Buscando «${consulta.trim()}»…", color = BrandGreen, fontSize = 12.sp)
                    }
                    resultado?.let { res ->
                        if (res.items.isNotEmpty()) {
                            Spacer(Modifier.height(10.dp))
                            Text(
                                "${res.items.size} resultado${if (res.items.size == 1) "" else "s"} · " +
                                    if (res.fromNetwork) "con Open Food Facts" else "guardados en el teléfono",
                                color = TrenoMuted,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.SemiBold,
                                letterSpacing = 0.6.sp,
                            )
                            Spacer(Modifier.height(6.dp))
                            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                res.items.take(12).forEach { item ->
                                    FoodResultRow(item = item)
                                }
                            }
                            if (res.items.size > 12) {
                                Spacer(Modifier.height(6.dp))
                                Text(
                                    "Mostrando 12 de ${res.items.size} resultados. Afina la búsqueda si quieres ver menos.",
                                    color = TrenoMuted,
                                    fontSize = 10.sp,
                                )
                            }
                        }
                        res.aviso?.let { aviso ->
                            Spacer(Modifier.height(8.dp))
                            Text(aviso, color = Amber, fontSize = 11.sp, lineHeight = 15.sp)
                        }
                    }
                }
            }

            Spacer(Modifier.height(12.dp))
            Surface(
                color = TrenoSurface,
                shape = shape,
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, TrenoBorder, shape),
            ) {
                Column(Modifier.padding(16.dp)) {
                    Text(
                        "COMIDAS DE HOY",
                        color = TrenoMuted,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.SemiBold,
                        letterSpacing = 1.2.sp,
                    )
                    Spacer(Modifier.height(8.dp))
                    Text(
                        "Aún no has registrado comidas.",
                        color = TrenoText,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.SemiBold,
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(
                        "Muy pronto podrás escribirlas o dictarlas con sus porciones y ver aquí sus calorías y macros.",
                        color = TrenoMuted,
                        fontSize = 11.sp,
                        lineHeight = 15.sp,
                    )
                }
            }

            Spacer(Modifier.height(12.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                UpcomingFeature("Voz y texto", "Con porciones", Modifier.weight(1f))
                UpcomingFeature("Racha", "Días registrados", Modifier.weight(1f))
            }
            Spacer(Modifier.height(10.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                UpcomingFeature("Recomendaciones", "Según tu objetivo", Modifier.weight(1f))
                UpcomingFeature("Planes", "Comidas y recetas", Modifier.weight(1f))
            }
        }
    }
}

@Composable
private fun IncompleteNutritionCard(profile: ProfileEntity?, onOpenProfile: () -> Unit) {
    val shape = RoundedCornerShape(20.dp)
    Surface(
        color = TrenoSurface,
        shape = shape,
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, TrenoBorder, shape),
    ) {
        Column(
            modifier = Modifier.padding(20.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Box(
                modifier = Modifier
                    .size(64.dp)
                    .clip(RoundedCornerShape(18.dp))
                    .background(BrandGreen.copy(alpha = 0.15f)),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    Icons.Rounded.Restaurant,
                    contentDescription = null,
                    tint = BrandGreen,
                    modifier = Modifier.size(32.dp),
                )
            }
            Spacer(Modifier.height(16.dp))
            Text(
                "Completa tu perfil de nutrición",
                color = TrenoText,
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
            )
            Spacer(Modifier.height(8.dp))
            Text(
                "Para empezar necesitamos saber tu país y tu objetivo. Así calculamos tus calorías y priorizamos los platos típicos de tu zona.",
                color = TrenoMuted,
                fontSize = 13.sp,
                lineHeight = 19.sp,
            )
            Spacer(Modifier.height(12.dp))
            val pendientes = buildList {
                if (profile?.pais == null) add("País (Perfil → Nutrición)")
                if (profile?.objetivoNutricion == null) add("Objetivo: déficit, mantenimiento o volumen")
            }
            if (pendientes.isNotEmpty()) {
                Column(Modifier.fillMaxWidth()) {
                    pendientes.forEach { item ->
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .size(6.dp)
                                    .clip(CircleShape)
                                    .background(Amber),
                            )
                            Spacer(Modifier.width(8.dp))
                            Text(item, color = TrenoText, fontSize = 12.sp)
                        }
                        Spacer(Modifier.height(4.dp))
                    }
                }
                Spacer(Modifier.height(8.dp))
            }
            val buttonShape = RoundedCornerShape(14.dp)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(buttonShape)
                    .background(BrandGreen)
                    .clickable(onClick = onOpenProfile)
                    .padding(vertical = 13.dp),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    "Completar en Perfil",
                    color = Color(0xFF182108),
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 14.sp,
                )
                Spacer(Modifier.width(4.dp))
                Icon(
                    Icons.Rounded.ChevronRight,
                    contentDescription = null,
                    tint = Color(0xFF182108),
                    modifier = Modifier.size(18.dp),
                )
            }
            Spacer(Modifier.height(6.dp))
            Text(
                "También puedes abrir Perfil desde tu avatar en Inicio.",
                color = TrenoMuted,
                fontSize = 10.sp,
            )
        }
    }
}

@Composable
private fun MacroRow(label: String, actual: Int, objetivo: Int) {
    Column {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(label, color = TrenoMuted, fontSize = 11.sp, modifier = Modifier.weight(1f))
            Text(
                "$actual / $objetivo g",
                color = TrenoText,
                fontSize = 11.sp,
                fontWeight = FontWeight.SemiBold,
            )
        }
        Spacer(Modifier.height(3.dp))
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(5.dp)
                .clip(RoundedCornerShape(999.dp))
                .background(TrenoSurface2),
        )
    }
}

@Composable
private fun UpcomingFeature(title: String, subtitle: String, modifier: Modifier = Modifier) {
    val shape = RoundedCornerShape(16.dp)
    Column(
        modifier = modifier
            .clip(shape)
            .background(TrenoSurface)
            .border(1.dp, TrenoBorder, shape)
            .padding(horizontal = 12.dp, vertical = 12.dp),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier
                    .size(7.dp)
                    .clip(RoundedCornerShape(999.dp))
                    .background(BrandGreen.copy(alpha = 0.75f)),
            )
            Spacer(Modifier.width(6.dp))
            Text(title, color = TrenoText, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
        }
        Spacer(Modifier.height(4.dp))
        Text(subtitle, color = TrenoMuted, fontSize = 11.sp)
    }
}

@Composable
private fun FoodResultRow(item: FoodItemEntity) {
    val shape = RoundedCornerShape(12.dp)
    val origen = when {
        item.fuente == FuenteAlimento.OPEN_FOOD_FACTS ->
            "Open Food Facts" + (item.pais?.let { p -> " · ${nombrePais(p) ?: p}" } ?: "")
        item.fuente == FuenteAlimento.USUARIO -> "Propio"
        item.fuente == FuenteAlimento.RECETA -> "Receta"
        item.pais != null -> "Local · ${nombrePais(item.pais) ?: item.pais}"
        else -> "Básico"
    }
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(shape)
            .background(TrenoSurface2)
            .border(1.dp, TrenoBorder, shape)
            .padding(10.dp),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                item.nombre,
                color = TrenoText,
                fontSize = 13.sp,
                fontWeight = FontWeight.SemiBold,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f),
            )
            Spacer(Modifier.width(6.dp))
            val chip = RoundedCornerShape(999.dp)
            Box(
                modifier = Modifier
                    .clip(chip)
                    .background(BrandGreen.copy(alpha = 0.14f))
                    .padding(horizontal = 7.dp, vertical = 3.dp),
            ) {
                Text(origen, color = BrandGreen, fontSize = 8.sp, fontWeight = FontWeight.SemiBold, maxLines = 1)
            }
        }
        Spacer(Modifier.height(3.dp))
        Text(
            "${foodNumber(item.kcal100)} kcal · P ${foodNumber(item.prote100)} g · C ${foodNumber(item.carb100)} g · " +
                "G ${foodNumber(item.grasa100)} g · Fibra ${foodNumber(item.fibra100)} g (por 100 g)",
            color = TrenoMuted,
            fontSize = 10.sp,
            lineHeight = 14.sp,
        )
        val gramos = item.gramosPorUnidad
        val unidad = item.unidadHabitual
        if (gramos != null && gramos > 0.0 && !unidad.isNullOrBlank()) {
            Spacer(Modifier.height(2.dp))
            Text(
                "1 $unidad ≈ ${foodNumber(gramos)} g · ${kcalEntera(kcalForGrams(item, gramos))} kcal",
                color = TrenoText,
                fontSize = 10.sp,
                fontWeight = FontWeight.SemiBold,
            )
        }
    }
}

private fun foodNumber(value: Double): String =
    String.format(Locale.forLanguageTag("es-ES"), "%.1f", value).removeSuffix(",0")

private fun kcalEntera(value: Double): String =
    String.format(Locale.forLanguageTag("es-ES"), "%,.0f", value)
