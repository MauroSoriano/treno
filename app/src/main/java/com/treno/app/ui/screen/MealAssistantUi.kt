package com.treno.app.ui.screen

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material.icons.rounded.MicOff
import androidx.compose.material.icons.rounded.Restaurant
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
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
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.treno.app.data.entity.FoodItemEntity
import com.treno.app.data.model.FuenteAlimento
import com.treno.app.data.model.OrigenComida
import com.treno.app.data.model.TipoComida
import com.treno.app.data.nutrition.AssistantFoodItem
import com.treno.app.data.nutrition.EstadoAsistente
import com.treno.app.data.nutrition.FoodSearchResult
import com.treno.app.data.nutrition.MealInterpretation
import com.treno.app.data.nutrition.abrirEleccion
import com.treno.app.data.nutrition.conGramos
import com.treno.app.data.nutrition.elegirAlimento
import com.treno.app.data.nutrition.etiquetaUnidad
import com.treno.app.data.nutrition.kcalForGrams
import com.treno.app.data.nutrition.macroPorGramos
import com.treno.app.data.nutrition.nombrePais
import com.treno.app.data.nutrition.porcionesRapidas
import com.treno.app.ui.theme.Amber
import com.treno.app.ui.theme.BrandGreen
import com.treno.app.ui.theme.Danger
import com.treno.app.ui.theme.TrenoBorder
import com.treno.app.ui.theme.TrenoMuted
import com.treno.app.ui.theme.TrenoSurface
import com.treno.app.ui.theme.TrenoSurface2
import com.treno.app.ui.theme.TrenoText
import java.util.Locale
import kotlinx.coroutines.launch

// ---------------------------------------------------------------------------
// Tarjeta para escribir o dictar la comida
// ---------------------------------------------------------------------------

@Composable
internal fun RegisterMealCard(
    value: String,
    onValueChange: (String) -> Unit,
    onSubmit: () -> Unit,
    analizando: Boolean,
    listening: Boolean,
    onMicClick: () -> Unit,
    prompt: String?,
    vozFeedback: String?,
    modifier: Modifier = Modifier,
) {
    val shape = RoundedCornerShape(18.dp)
    Surface(
        color = TrenoSurface,
        shape = shape,
        modifier = modifier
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
            OutlinedTextField(
                value = value,
                onValueChange = { onValueChange(it.replace("\n", " ")) },
                placeholder = {
                    Text(
                        if (prompt != null) "Responde aquí…" else "Ej. dos arepas con queso, 200 g de arroz con pollo…",
                        fontSize = 13.sp,
                    )
                },
                textStyle = androidx.compose.ui.text.TextStyle(fontSize = 14.sp, color = TrenoText),
                minLines = 2,
                maxLines = 3,
                modifier = Modifier.fillMaxWidth(),
            )
            Spacer(Modifier.height(9.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                // Micrófono: una frase por toque, nunca se reactiva solo
                val micShape = RoundedCornerShape(13.dp)
                Row(
                    modifier = Modifier
                        .clip(micShape)
                        .background(if (listening) BrandGreen.copy(alpha = 0.22f) else TrenoSurface2)
                        .border(1.dp, if (listening) BrandGreen else TrenoBorder, micShape)
                        .clickable(onClick = onMicClick)
                        .padding(horizontal = 12.dp, vertical = 11.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Icon(
                        if (listening) Icons.Rounded.MicOff else Icons.Rounded.Mic,
                        contentDescription = if (listening) "Detener micrófono" else "Hablar por micrófono",
                        tint = if (listening) BrandGreen else TrenoText,
                        modifier = Modifier.size(18.dp),
                    )
                    Spacer(Modifier.width(6.dp))
                    Text(
                        if (listening) "Escuchando…" else "Hablar",
                        color = if (listening) BrandGreen else TrenoText,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold,
                    )
                }
                val puedeEnviar = value.isNotBlank() && !analizando
                val botonShape = RoundedCornerShape(13.dp)
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .clip(botonShape)
                        .background(if (puedeEnviar) BrandGreen else TrenoSurface2)
                        .clickable(enabled = puedeEnviar, onClick = onSubmit)
                        .padding(vertical = 12.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        when {
                            analizando -> "Analizando…"
                            prompt != null -> "Responder"
                            else -> "Entender"
                        },
                        color = if (puedeEnviar) Color(0xFF182108) else TrenoMuted,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.SemiBold,
                    )
                }
            }
            Spacer(Modifier.height(8.dp))
            when {
                prompt != null -> Text(prompt, color = Amber, fontSize = 11.sp, lineHeight = 15.sp)
                else -> Text(
                    "Escribe o dicta lo que comiste («dos arepas con queso», «200 g de arroz con pollo»). " +
                        "Se entiende en el teléfono, sin IA externa; el micro escucha una frase por toque.",
                    color = TrenoMuted,
                    fontSize = 10.sp,
                    lineHeight = 14.sp,
                )
            }
            vozFeedback?.let { aviso ->
                Spacer(Modifier.height(6.dp))
                Text(aviso, color = Amber, fontSize = 11.sp, lineHeight = 15.sp)
            }
        }
    }
}

/** Pregunta que la vista previa está esperando para el primer alimento respondible. */
internal fun preguntaPendiente(item: AssistantFoodItem): String? = when (item.estado) {
    EstadoAsistente.ELEGIR ->
        "¿Cuál era «${item.nombreBuscado}»? Elige abajo o escribe/di una opción: " +
            item.candidatos.take(3).joinToString(" / ") { it.nombre } + "."
    EstadoAsistente.PORCION ->
        "¿Qué porción de «${item.food?.nombre.orEmpty()}»? Toca una opción abajo o escribe/di «mediana», «2» o «200 g»."
    else -> null
}

// ---------------------------------------------------------------------------
// Vista previa / asistente de comida
// ---------------------------------------------------------------------------

@Composable
internal fun MealAssistantPanel(
    interpretacion: MealInterpretation,
    fechaTexto: String,
    confirmando: Boolean,
    onTipoComida: (TipoComida) -> Unit,
    onUpdateItem: (AssistantFoodItem) -> Unit,
    onRemoveItem: (Int) -> Unit,
    onOpenGramos: (AssistantFoodItem) -> Unit,
    onOpenCambiar: (AssistantFoodItem) -> Unit,
    onOpenPropio: (AssistantFoodItem) -> Unit,
    onConfirmar: () -> Unit,
    onDescartar: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val shape = RoundedCornerShape(18.dp)
    Surface(
        color = TrenoSurface,
        shape = shape,
        modifier = modifier
            .fillMaxWidth()
            .border(1.dp, BrandGreen.copy(alpha = 0.55f), shape),
    ) {
        Column(Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    "ASISTENTE DE COMIDA",
                    color = BrandGreen,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.SemiBold,
                    letterSpacing = 1.2.sp,
                    modifier = Modifier.weight(1f),
                )
                val chipShape = RoundedCornerShape(999.dp)
                Box(
                    modifier = Modifier
                        .clip(chipShape)
                        .background(BrandGreen.copy(alpha = 0.14f))
                        .padding(horizontal = 8.dp, vertical = 2.dp),
                ) {
                    Text(
                        when (interpretacion.origen) {
                            OrigenComida.VOZ -> "Por voz"
                            OrigenComida.TEXTO -> "Por texto"
                            else -> interpretacion.origen.label
                        },
                        color = BrandGreen,
                        fontSize = 9.sp,
                        fontWeight = FontWeight.SemiBold,
                    )
                }
            }
            Spacer(Modifier.height(6.dp))
            Text(
                "«${interpretacion.original}»",
                color = TrenoText,
                fontSize = 13.sp,
                fontWeight = FontWeight.Medium,
                lineHeight = 18.sp,
            )
            Spacer(Modifier.height(12.dp))
            Text(
                "COMIDA · $fechaTexto",
                color = TrenoMuted,
                fontSize = 9.sp,
                fontWeight = FontWeight.SemiBold,
                letterSpacing = 1.1.sp,
            )
            Spacer(Modifier.height(5.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                TipoComida.entries.forEach { tipo ->
                    SelectorChip(
                        text = tipo.label,
                        selected = interpretacion.tipoComida == tipo,
                        onClick = { onTipoComida(tipo) },
                        modifier = Modifier.weight(1f),
                    )
                }
            }
            Spacer(Modifier.height(10.dp))
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                interpretacion.items.forEach { item ->
                    AssistantItemCard(
                        item = item,
                        onUpdateItem = onUpdateItem,
                        onRemove = { onRemoveItem(item.clave) },
                        onOpenGramos = { onOpenGramos(item) },
                        onOpenCambiar = { onOpenCambiar(item) },
                        onOpenPropio = { onOpenPropio(item) },
                    )
                }
            }
            interpretacion.aviso?.let { aviso ->
                Spacer(Modifier.height(8.dp))
                Text(aviso, color = Amber, fontSize = 11.sp, lineHeight = 15.sp)
            }
            Spacer(Modifier.height(12.dp))
            // Totales estimados
            val totales = interpretacion.totales
            val totalShape = RoundedCornerShape(14.dp)
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(totalShape)
                    .background(TrenoSurface2)
                    .border(1.dp, TrenoBorder, totalShape)
                    .padding(12.dp),
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        "TOTAL ESTIMADO",
                        color = TrenoMuted,
                        fontSize = 9.sp,
                        fontWeight = FontWeight.SemiBold,
                        letterSpacing = 1.1.sp,
                        modifier = Modifier.weight(1f),
                    )
                    Text(
                        "${kcalEntera(totales.kcal)} kcal",
                        color = TrenoText,
                        fontSize = 17.sp,
                        fontWeight = FontWeight.Bold,
                    )
                }
                Spacer(Modifier.height(4.dp))
                Text(
                    "Proteína ${foodNumber(totales.proteG)} g · Carbohidratos ${foodNumber(totales.carbG)} g · " +
                        "Grasa ${foodNumber(totales.grasG)} g · Fibra ${foodNumber(totales.fibraG)} g",
                    color = TrenoMuted,
                    fontSize = 11.sp,
                    lineHeight = 15.sp,
                )
            }
            if (interpretacion.pendientes > 0) {
                Spacer(Modifier.height(8.dp))
                Text(
                    "Faltan ${interpretacion.pendientes} alimento${if (interpretacion.pendientes == 1) "" else "s"} " +
                        "por confirmar. Elige las opciones o responde arriba.",
                    color = Amber,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Medium,
                    lineHeight = 15.sp,
                )
            }
            Spacer(Modifier.height(12.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                val descartarShape = RoundedCornerShape(13.dp)
                Box(
                    modifier = Modifier
                        .clip(descartarShape)
                        .background(TrenoSurface2)
                        .border(1.dp, TrenoBorder, descartarShape)
                        .clickable(enabled = !confirmando, onClick = onDescartar)
                        .padding(horizontal = 14.dp, vertical = 12.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    Text("Descartar", color = TrenoMuted, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                }
                val listo = interpretacion.pendientes == 0 && interpretacion.items.isNotEmpty() && !confirmando
                val confirmarShape = RoundedCornerShape(13.dp)
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .clip(confirmarShape)
                        .background(if (listo) BrandGreen else TrenoSurface2)
                        .clickable(enabled = listo, onClick = onConfirmar)
                        .padding(vertical = 12.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        if (confirmando) "Guardando…" else "Añadir a ${interpretacion.tipoComida.label.lowercase(Locale.forLanguageTag("es-ES"))}",
                        color = if (listo) Color(0xFF182108) else TrenoMuted,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.SemiBold,
                    )
                }
            }
        }
    }
}

@Composable
private fun AssistantItemCard(
    item: AssistantFoodItem,
    onUpdateItem: (AssistantFoodItem) -> Unit,
    onRemove: () -> Unit,
    onOpenGramos: () -> Unit,
    onOpenCambiar: () -> Unit,
    onOpenPropio: () -> Unit,
) {
    val shape = RoundedCornerShape(12.dp)
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(shape)
            .background(TrenoSurface2)
            .border(1.dp, TrenoBorder, shape)
            .padding(10.dp),
    ) {
        when (item.estado) {
            EstadoAsistente.ELEGIR -> {
                val resaltado = Amber
                Text(
                    "¿Cuál querías decir?",
                    color = TrenoText,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.SemiBold,
                )
                Spacer(Modifier.height(2.dp))
                Text(
                    "He encontrado ${item.candidatos.size} opciones para «${item.nombreBuscado}». Toca la tuya:",
                    color = TrenoMuted,
                    fontSize = 11.sp,
                    lineHeight = 15.sp,
                )
                Spacer(Modifier.height(6.dp))
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    item.candidatos.forEach { candidato ->
                        val candShape = RoundedCornerShape(10.dp)
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(candShape)
                                .background(TrenoSurface)
                                .border(1.dp, resaltado.copy(alpha = 0.45f), candShape)
                                .clickable { onUpdateItem(item.elegirAlimento(candidato)) }
                                .padding(horizontal = 10.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Column(Modifier.weight(1f)) {
                                Text(
                                    candidato.nombre,
                                    color = TrenoText,
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis,
                                )
                                Text(
                                    "${origenAlimento(candidato)} · ${porcionHabitualTexto(candidato)}",
                                    color = TrenoMuted,
                                    fontSize = 10.sp,
                                    lineHeight = 14.sp,
                                )
                            }
                            Spacer(Modifier.width(6.dp))
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(999.dp))
                                    .background(BrandGreen.copy(alpha = 0.16f))
                                    .padding(horizontal = 9.dp, vertical = 5.dp),
                            ) {
                                Text("Elegir", color = BrandGreen, fontSize = 10.sp, fontWeight = FontWeight.SemiBold)
                            }
                        }
                    }
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    TextButton(
                        onClick = onOpenCambiar,
                        contentPadding = PaddingValues(horizontal = 6.dp, vertical = 0.dp),
                    ) {
                        Text("Buscar otro alimento", color = BrandGreen, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
                    }
                    Spacer(Modifier.weight(1f))
                    TextButton(
                        onClick = onRemove,
                        contentPadding = PaddingValues(horizontal = 6.dp, vertical = 0.dp),
                    ) {
                        Text("Quitar", color = Danger, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
                    }
                }
            }

            EstadoAsistente.PORCION -> {
                val food = item.food
                if (food != null) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            food.nombre,
                            color = TrenoText,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.SemiBold,
                            modifier = Modifier.weight(1f),
                        )
                        val chipShape = RoundedCornerShape(999.dp)
                        Box(
                            modifier = Modifier
                                .clip(chipShape)
                                .background(Amber.copy(alpha = 0.18f))
                                .padding(horizontal = 8.dp, vertical = 3.dp),
                        ) {
                            Text("Falta la porción", color = Amber, fontSize = 9.sp, fontWeight = FontWeight.SemiBold)
                        }
                    }
                    if (item.nombreBuscado.isNotBlank() &&
                        food.nombreNormalizado != item.nombreBuscado &&
                        food.nombreNormalizado != item.nombreBuscado.removeSuffix("s")
                    ) {
                        Text("Entendido: «${item.nombreBuscado}»", color = TrenoMuted, fontSize = 10.sp)
                    }
                    Spacer(Modifier.height(6.dp))
                    Text(
                        "¿Qué porción de «${food.nombre}»?",
                        color = TrenoText,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Medium,
                    )
                    Spacer(Modifier.height(6.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        porcionesRapidas(food).forEach { opcion ->
                            val optShape = RoundedCornerShape(11.dp)
                            Column(
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(optShape)
                                    .background(TrenoSurface)
                                    .border(1.dp, TrenoBorder, optShape)
                                    .clickable { onUpdateItem(item.conGramos(opcion.gramos)) }
                                    .padding(vertical = 8.dp, horizontal = 4.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                            ) {
                                Text(
                                    opcion.tamano.label,
                                    color = TrenoText,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    maxLines = 1,
                                )
                                Text(
                                    "≈ ${foodNumber(opcion.gramos)} g",
                                    color = TrenoMuted,
                                    fontSize = 9.sp,
                                    maxLines = 1,
                                )
                                Text(
                                    "${kcalEntera(kcalForGrams(food, opcion.gramos))} kcal",
                                    color = BrandGreen,
                                    fontSize = 9.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    maxLines = 1,
                                )
                            }
                        }
                    }
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        TextButton(
                            onClick = onOpenGramos,
                            contentPadding = PaddingValues(horizontal = 6.dp, vertical = 0.dp),
                        ) {
                            Text("Otros gramos…", color = BrandGreen, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
                        }
                        Spacer(Modifier.weight(1f))
                        TextButton(
                            onClick = { onUpdateItem(item.abrirEleccion()) },
                            contentPadding = PaddingValues(horizontal = 6.dp, vertical = 0.dp),
                        ) {
                            Text("Cambiar", color = TrenoMuted, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
                        }
                        TextButton(
                            onClick = onRemove,
                            contentPadding = PaddingValues(horizontal = 6.dp, vertical = 0.dp),
                        ) {
                            Text("Quitar", color = Danger, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
                        }
                    }
                }
            }

            EstadoAsistente.LISTO, EstadoAsistente.NO_ENCONTRADO -> {
                val food = item.food
                if (item.estado == EstadoAsistente.LISTO && food != null) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            food.nombre,
                            color = TrenoText,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.SemiBold,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f),
                        )
                        Spacer(Modifier.width(6.dp))
                        Text(
                            "${kcalEntera(item.kcal)} kcal",
                            color = TrenoText,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold,
                        )
                    }
                    Spacer(Modifier.height(2.dp))
                    Text(
                        porcionResueltaTexto(item, food),
                        color = TrenoText,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Medium,
                    )
                    Text(
                        "Proteína ${foodNumber(item.proteG)} g · Carbohidratos ${foodNumber(item.carbG)} g · " +
                            "Grasa ${foodNumber(item.grasG)} g · Fibra ${foodNumber(item.fibraG)} g",
                        color = TrenoMuted,
                        fontSize = 10.sp,
                        lineHeight = 14.sp,
                    )
                    val entendido = item.nombreBuscado
                    if (entendido.isNotBlank() && !nombreEquivale(entendido, food.nombreNormalizado)) {
                        Text("Entendido: «$entendido»", color = TrenoMuted, fontSize = 10.sp)
                    }
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        TextButton(
                            onClick = onOpenGramos,
                            contentPadding = PaddingValues(horizontal = 6.dp, vertical = 0.dp),
                        ) {
                            Text("Porción", color = BrandGreen, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
                        }
                        TextButton(
                            onClick = { onUpdateItem(item.abrirEleccion()) },
                            contentPadding = PaddingValues(horizontal = 6.dp, vertical = 0.dp),
                        ) {
                            Text("Cambiar", color = TrenoMuted, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
                        }
                        Spacer(Modifier.weight(1f))
                        TextButton(
                            onClick = onRemove,
                            contentPadding = PaddingValues(horizontal = 6.dp, vertical = 0.dp),
                        ) {
                            Text("Quitar", color = Danger, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
                        }
                    }
                } else {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(26.dp)
                                .clip(RoundedCornerShape(8.dp))
                                .background(Amber.copy(alpha = 0.18f)),
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(
                                Icons.Rounded.Restaurant,
                                contentDescription = null,
                                tint = Amber,
                                modifier = Modifier.size(14.dp),
                            )
                        }
                        Spacer(Modifier.width(8.dp))
                        Text(
                            "No he encontrado «${item.nombreBuscado}»",
                            color = TrenoText,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.SemiBold,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                    Spacer(Modifier.height(4.dp))
                    Text(
                        "Puedes crearlo como alimento propio con los datos de la etiqueta o quitarlo de la vista previa.",
                        color = TrenoMuted,
                        fontSize = 10.sp,
                        lineHeight = 14.sp,
                    )
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        TextButton(
                            onClick = onOpenPropio,
                            contentPadding = PaddingValues(horizontal = 6.dp, vertical = 0.dp),
                        ) {
                            Text("Crear alimento propio", color = BrandGreen, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
                        }
                        Spacer(Modifier.weight(1f))
                        TextButton(
                            onClick = onRemove,
                            contentPadding = PaddingValues(horizontal = 6.dp, vertical = 0.dp),
                        ) {
                            Text("Quitar", color = Danger, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
                        }
                    }
                }
            }
        }
    }
}

private fun nombreEquivale(entendido: String, normalizado: String): Boolean {
    val e = com.treno.app.data.nutrition.normalizarAlimento(entendido)
    if (e == normalizado) return true
    if (e.removeSuffix("s") == normalizado || normalizado.removeSuffix("s") == e) return true
    // «arepas con queso» → «arepa con queso»
    val sinS = e.split(" ").joinToString(" ") { t -> if (t.length > 3 && t.endsWith("s")) t.dropLast(1) else t }
    return sinS == normalizado
}

private fun origenAlimento(item: FoodItemEntity): String = when {
    item.fuente == FuenteAlimento.OPEN_FOOD_FACTS -> "Open Food Facts"
    item.fuente == FuenteAlimento.USUARIO -> "Propio"
    item.fuente == FuenteAlimento.RECETA -> "Receta"
    item.pais != null -> "Local · ${nombrePais(item.pais) ?: item.pais}"
    else -> "Básico"
}

private fun porcionHabitualTexto(food: FoodItemEntity): String {
    val gramos = food.gramosPorUnidad
    val unidad = food.unidadHabitual
    return if (gramos != null && gramos > 0.0 && !unidad.isNullOrBlank()) {
        "1 $unidad ≈ ${foodNumber(gramos)} g · ${kcalEntera(kcalForGrams(food, gramos))} kcal"
    } else {
        "100 g · ${kcalEntera(food.kcal100)} kcal"
    }
}

private fun porcionResueltaTexto(item: AssistantFoodItem, food: FoodItemEntity): String {
    val gramos = item.gramos ?: 0.0
    val cantidad = item.cantidad ?: 1.0
    val unidad = etiquetaUnidad(item.unidad, food)
    return if (unidad == "g" || unidad == "ml") {
        "${foodNumber(gramos)} $unidad"
    } else {
        "${foodNumber(cantidad)} $unidad · ${foodNumber(gramos)} g"
    }
}

// ---------------------------------------------------------------------------
// Diálogo: elegir gramos exactos o tamaño
// ---------------------------------------------------------------------------

@Composable
internal fun QuickGramsDialog(
    food: FoodItemEntity,
    actualGramos: Double?,
    onDismiss: () -> Unit,
    onConfirm: (Double) -> Unit,
) {
    fun textoDe(valor: Double): String =
        if (valor % 1.0 == 0.0) valor.toInt().toString() else foodNumber(valor)

    var gramosTexto by remember(food.id) {
        mutableStateOf(actualGramos?.let { textoDe(it) } ?: "")
    }
    val gramos = parseNumero(gramosTexto)?.takeIf { it > 0.0 }
    val gramosValidos = gramos?.let { redondearCorto(it) }
    val g = gramos ?: 0.0
    val kcal = kcalForGrams(food, g)
    val prote = macroPorGramos(food.prote100, g)
    val carb = macroPorGramos(food.carb100, g)
    val grasa = macroPorGramos(food.grasa100, g)
    val fibra = macroPorGramos(food.fibra100, g)

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = TrenoSurface,
        title = {
            Column {
                Text("Porción", color = TrenoText, fontWeight = FontWeight.Bold)
                Text(
                    food.nombre,
                    color = TrenoMuted,
                    fontSize = 12.sp,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        },
        text = {
            Column(
                modifier = Modifier
                    .heightIn(max = 460.dp)
                    .verticalScroll(rememberScrollState()),
            ) {
                Text(
                    "Tamaño o unidad habitual",
                    color = TrenoMuted,
                    fontSize = 9.sp,
                    fontWeight = FontWeight.SemiBold,
                    letterSpacing = 1.1.sp,
                )
                Spacer(Modifier.height(5.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                    porcionesRapidas(food).forEach { opcion ->
                        SelectorChip(
                            text = "${opcion.tamano.label} ≈ ${foodNumber(opcion.gramos)} g",
                            selected = gramos != null && kotlin.math.abs((gramos ?: 0.0) - opcion.gramos) < 0.05,
                            onClick = { gramosTexto = textoDe(opcion.gramos) },
                            modifier = Modifier.weight(1f),
                        )
                    }
                }
                Spacer(Modifier.height(10.dp))
                OutlinedTextField(
                    value = gramosTexto,
                    onValueChange = { texto -> gramosTexto = soloDecimales(texto).take(7) },
                    label = { Text("Gramos") },
                    singleLine = true,
                    isError = gramosTexto.isNotBlank() && gramos == null,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    modifier = Modifier.fillMaxWidth(),
                )
                Spacer(Modifier.height(8.dp))
                val previewShape = RoundedCornerShape(12.dp)
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(previewShape)
                        .background(BrandGreen.copy(alpha = 0.10f))
                        .border(1.dp, BrandGreen.copy(alpha = 0.35f), previewShape)
                        .padding(12.dp),
                ) {
                    Text(
                        "${kcalEntera(kcal)} kcal · ${foodNumber(g)} g",
                        color = TrenoText,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold,
                    )
                    Text(
                        "Proteína ${foodNumber(prote)} g · Carbohidratos ${foodNumber(carb)} g · " +
                            "Grasa ${foodNumber(grasa)} g · Fibra ${foodNumber(fibra)} g",
                        color = TrenoMuted,
                        fontSize = 10.sp,
                        lineHeight = 14.sp,
                    )
                }
            }
        },
        confirmButton = {
            TextButton(
                onClick = { gramosValidos?.let(onConfirm) },
                enabled = gramosValidos != null,
            ) {
                Text(
                    "Guardar",
                    color = if (gramosValidos != null) BrandGreen else TrenoMuted,
                    fontWeight = FontWeight.SemiBold,
                )
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancelar", color = TrenoMuted)
            }
        },
    )
}

private fun redondearCorto(valor: Double): Double = kotlin.math.round(valor * 10.0) / 10.0

// ---------------------------------------------------------------------------
// Diálogo: cambiar alimento buscando otro
// ---------------------------------------------------------------------------

@Composable
internal fun ChangeFoodDialog(
    consultaInicial: String,
    pais: String?,
    onSearch: suspend (String, String?) -> FoodSearchResult,
    onDismiss: () -> Unit,
    onPick: (FoodItemEntity) -> Unit,
) {
    val scope = rememberCoroutineScope()
    var query by remember { mutableStateOf(consultaInicial) }
    var resultado by remember { mutableStateOf<FoodSearchResult?>(null) }
    var buscando by remember { mutableStateOf(false) }
    var buscado by remember { mutableStateOf(false) }

    suspend fun ejecutarBusqueda(texto: String) {
        val limpio = texto.trim()
        if (limpio.isEmpty() || buscando) return
        buscando = true
        resultado = runCatching { onSearch(limpio, pais) }
            .getOrElse { FoodSearchResult(aviso = "No se pudo buscar: ${it.message ?: "error"}") }
        buscando = false
        buscado = true
    }

    LaunchedEffect(Unit) {
        if (query.isNotBlank()) ejecutarBusqueda(query)
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = TrenoSurface,
        title = {
            Column {
                Text("Cambiar alimento", color = TrenoText, fontWeight = FontWeight.Bold)
                Text(
                    "Busca otro alimento para «$consultaInicial»",
                    color = TrenoMuted,
                    fontSize = 11.sp,
                    lineHeight = 15.sp,
                )
            }
        },
        text = {
            Column(modifier = Modifier.heightIn(max = 470.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    OutlinedTextField(
                        value = query,
                        onValueChange = { query = it.take(60) },
                        placeholder = { Text("Nombre del alimento…", fontSize = 12.sp) },
                        singleLine = true,
                        modifier = Modifier.weight(1f),
                    )
                    Spacer(Modifier.width(6.dp))
                    val puedeBuscar = query.isNotBlank() && !buscando
                    val bShape = RoundedCornerShape(12.dp)
                    Box(
                        modifier = Modifier
                            .clip(bShape)
                            .background(if (puedeBuscar) BrandGreen else TrenoSurface2)
                            .clickable(enabled = puedeBuscar) {
                                scope.launch { ejecutarBusqueda(query) }
                            }
                            .padding(horizontal = 12.dp, vertical = 14.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(
                            if (buscando) "…" else "Buscar",
                            color = if (puedeBuscar) Color(0xFF182108) else TrenoMuted,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold,
                        )
                    }
                }
                Spacer(Modifier.height(8.dp))
                when {
                    buscando -> Text("Buscando…", color = TrenoMuted, fontSize = 12.sp)
                    resultado == null && !buscado -> Text(
                        "Escribe el nombre y pulsa Buscar.",
                        color = TrenoMuted,
                        fontSize = 12.sp,
                    )
                    else -> {
                        val res = resultado
                        if (res == null || res.items.isEmpty()) {
                            Text(
                                res?.aviso ?: "Sin resultados para «${query.trim()}».",
                                color = TrenoMuted,
                                fontSize = 12.sp,
                                lineHeight = 16.sp,
                            )
                        } else {
                            Column(
                                modifier = Modifier
                                    .heightIn(max = 320.dp)
                                    .verticalScroll(rememberScrollState()),
                                verticalArrangement = Arrangement.spacedBy(6.dp),
                            ) {
                                res.items.take(10).forEach { food ->
                                    val rowShape = RoundedCornerShape(10.dp)
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clip(rowShape)
                                            .background(TrenoSurface2)
                                            .border(1.dp, TrenoBorder, rowShape)
                                            .clickable { onPick(food) }
                                            .padding(horizontal = 10.dp, vertical = 8.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                    ) {
                                        Column(Modifier.weight(1f)) {
                                            Text(
                                                food.nombre,
                                                color = TrenoText,
                                                fontSize = 13.sp,
                                                fontWeight = FontWeight.SemiBold,
                                                maxLines = 2,
                                                overflow = TextOverflow.Ellipsis,
                                            )
                                            Text(
                                                "${origenAlimento(food)} · ${porcionHabitualTexto(food)}",
                                                color = TrenoMuted,
                                                fontSize = 10.sp,
                                                lineHeight = 14.sp,
                                            )
                                        }
                                        Spacer(Modifier.width(6.dp))
                                        Box(
                                            modifier = Modifier
                                                .clip(RoundedCornerShape(999.dp))
                                                .background(BrandGreen.copy(alpha = 0.16f))
                                                .padding(horizontal = 9.dp, vertical = 5.dp),
                                        ) {
                                            Text("Elegir", color = BrandGreen, fontSize = 10.sp, fontWeight = FontWeight.SemiBold)
                                        }
                                    }
                                }
                            }
                            res.aviso?.let { aviso ->
                                Spacer(Modifier.height(6.dp))
                                Text(aviso, color = Amber, fontSize = 10.sp, lineHeight = 14.sp)
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text("Cerrar", color = BrandGreen, fontWeight = FontWeight.SemiBold)
            }
        },
    )
}
