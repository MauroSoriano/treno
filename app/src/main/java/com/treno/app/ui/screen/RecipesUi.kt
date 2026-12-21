package com.treno.app.ui.screen

import android.content.Intent
import android.net.Uri
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.treno.app.data.model.TipoComida
import com.treno.app.data.nutrition.Receta
import com.treno.app.data.nutrition.UserRecipeInput
import com.treno.app.data.nutrition.etiquetaOrigenReceta
import com.treno.app.data.nutrition.nombrePais
import com.treno.app.data.nutrition.recetasParaUsuario
import com.treno.app.data.nutrition.tipoComidaPorHora
import com.treno.app.data.nutrition.urlVideoReceta
import com.treno.app.data.nutrition.validarRecetaPropia
import com.treno.app.ui.theme.Amber
import com.treno.app.ui.theme.BrandGreen
import com.treno.app.ui.theme.Danger
import com.treno.app.ui.theme.TrenoBg
import com.treno.app.ui.theme.TrenoBorder
import com.treno.app.ui.theme.TrenoMuted
import com.treno.app.ui.theme.TrenoSurface
import com.treno.app.ui.theme.TrenoSurface2
import com.treno.app.ui.theme.TrenoText
import java.time.LocalTime
import java.util.Locale
import kotlinx.coroutines.launch

/**
 * Recetario a pantalla completa: lista con filtro por país (por defecto el del perfil) y
 * detalle con foto, macros por ración, ingredientes, pasos, añadir al diario, añadir
 * ingredientes a la compra, vídeo en español y, en recetas propias, eliminarlas.
 */
@Composable
internal fun RecipesDialog(
    recetas: List<Receta>,
    pais: String?,
    recetaInicialId: Long?,
    onDismiss: () -> Unit,
    onAddToDiary: (TipoComida, Receta) -> Unit,
    onQuickAddToDiary: (suspend (Receta) -> Long)? = null,
    onRefreshRecipes: () -> Unit = {},
    onAddToShopping: suspend (Receta) -> Int = { 0 },
    onSaveUserRecipe: suspend (UserRecipeInput) -> Long? = { null },
    onDeleteUserRecipe: suspend (Long) -> Boolean = { false },
    enRuta: Boolean = false,
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var seleccionadaId by remember(recetaInicialId) { mutableStateOf(recetaInicialId) }
    val seleccionada = seleccionadaId?.let { id -> recetas.firstOrNull { it.id == id } }
    var filtro by remember { mutableStateOf(if (pais != null) "MI_PAIS" else "TODOS") }
    var videoError by remember { mutableStateOf<String?>(null) }
    var agregarA by remember { mutableStateOf<Receta?>(null) }
    var mostrarNueva by remember { mutableStateOf(false) }
    var confirmarEliminar by remember { mutableStateOf<Receta?>(null) }
    var aviso by remember { mutableStateOf<String?>(null) }

    BackHandler(enabled = seleccionada != null) {
        seleccionadaId = null
        videoError = null
        aviso = null
    }

    val contenido: @Composable () -> Unit = {
        Surface(modifier = Modifier.fillMaxSize(), color = TrenoBg) {
            Box(
                modifier = if (enRuta) {
                    Modifier.fillMaxSize()
                } else {
                    Modifier.fillMaxSize().systemBarsPadding()
                },
            ) {
                val rec = seleccionada
                if (rec != null) {
                    RecetaDetalle(
                        receta = rec,
                        aviso = aviso,
                        videoError = videoError,
                        onBack = {
                            seleccionadaId = null
                            videoError = null
                            aviso = null
                        },
                        onClose = onDismiss,
                        onAdd = { agregarA = rec },
                        onAddToShopping = {
                            scope.launch {
                                val n = runCatching { onAddToShopping(rec) }.getOrElse { 0 }
                                aviso = if (n > 0) "Se añadieron $n ingredientes a la lista de la compra." else "No se pudieron añadir ingredientes."
                            }
                        },
                        onDelete = { confirmarEliminar = rec },
                        onVideo = {
                            videoError = null
                            val url = urlVideoReceta(rec, "es")
                            runCatching {
                                context.startActivity(
                                    Intent(Intent.ACTION_VIEW, Uri.parse(url))
                                        .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK),
                                )
                            }.onFailure {
                                videoError = "No se pudo abrir el navegador para ver el vídeo."
                            }
                        },
                    )
                } else {
                    RecetaLista(
                        recetas = recetas,
                        pais = pais,
                        filtro = filtro,
                        onFiltro = { filtro = it },
                        onOpen = { r ->
                            seleccionadaId = r.id
                            aviso = null
                            videoError = null
                        },
                        aviso = aviso,
                        onQuickAdd = onQuickAddToDiary?.let { quick ->
                            { receta ->
                                scope.launch {
                                    val id = runCatching { quick(receta) }.getOrElse { 0L }
                                    aviso = if (id > 0L) {
                                        "«${receta.nombre}» añadido al diario de hoy (1 ración · ${receta.kcal} kcal)."
                                    } else {
                                        "No se pudo añadir «${receta.nombre}» al diario."
                                    }
                                }
                            }
                        },
                        onNueva = { mostrarNueva = true },
                        onClose = onDismiss,
                        enRuta = enRuta,
                    )
                }
            }
        }
    }

    if (enRuta) {
        contenido()
    } else {
        Dialog(
            onDismissRequest = onDismiss,
            properties = DialogProperties(usePlatformDefaultWidth = false),
        ) {
            contenido()
        }
    }

    agregarA?.let { receta ->
        AddRecipeToDiaryDialog(
            receta = receta,
            onDismiss = { agregarA = null },
            onConfirm = { tipo ->
                agregarA = null
                onAddToDiary(tipo, receta)
                onDismiss()
            },
        )
    }

    if (mostrarNueva) {
        NuevaRecetaDialog(
            onDismiss = { mostrarNueva = false },
            onSave = { input ->
                val id = runCatching { onSaveUserRecipe(input) }.getOrNull()
                if (id != null && id > 0L) {
                    mostrarNueva = false
                    onRefreshRecipes()
                    true
                } else {
                    false
                }
            },
        )
    }

    confirmarEliminar?.let { receta ->
        AlertDialog(
            onDismissRequest = { confirmarEliminar = null },
            containerColor = TrenoSurface,
            title = { Text("Eliminar receta", color = TrenoText, fontWeight = FontWeight.Bold) },
            text = {
                Text(
                    "¿Seguro que quieres eliminar «${receta.nombre}»? No se puede deshacer.",
                    color = TrenoMuted,
                    fontSize = 12.sp,
                    lineHeight = 17.sp,
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        confirmarEliminar = null
                        scope.launch {
                            runCatching { onDeleteUserRecipe(receta.id) }
                            seleccionadaId = null
                            onRefreshRecipes()
                        }
                    },
                ) {
                    Text("Eliminar", color = Danger, fontWeight = FontWeight.SemiBold)
                }
            },
            dismissButton = {
                TextButton(onClick = { confirmarEliminar = null }) {
                    Text("Cancelar", color = TrenoMuted)
                }
            },
        )
    }
}

@Composable
private fun RecetaLista(
    recetas: List<Receta>,
    pais: String?,
    filtro: String,
    aviso: String? = null,
    onFiltro: (String) -> Unit,
    onOpen: (Receta) -> Unit,
    onQuickAdd: ((Receta) -> Unit)? = null,
    onNueva: () -> Unit,
    onClose: () -> Unit,
    enRuta: Boolean = false,
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 18.dp),
    ) {
        Spacer(Modifier.height(12.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier
                    .size(38.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(TrenoSurface)
                    .border(1.dp, TrenoBorder, RoundedCornerShape(12.dp))
                    .clickable(onClick = onClose),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    if (enRuta) Icons.Rounded.ArrowBack else Icons.Rounded.Close,
                    contentDescription = if (enRuta) "Volver" else "Cerrar recetario",
                    tint = TrenoText,
                    modifier = Modifier.size(18.dp),
                )
            }
            Spacer(Modifier.width(10.dp))
            Column(Modifier.weight(1f)) {
                Text(
                    "RECETARIO",
                    color = BrandGreen,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.SemiBold,
                    letterSpacing = 1.4.sp,
                )
                Text("Recetas con foto y vídeo", color = TrenoText, fontSize = 21.sp, fontWeight = FontWeight.Bold)
            }
            val nuevaShape = RoundedCornerShape(12.dp)
            Row(
                modifier = Modifier
                    .clip(nuevaShape)
                    .background(TrenoSurface)
                    .border(1.dp, BrandGreen.copy(alpha = 0.55f), nuevaShape)
                    .clickable(onClick = onNueva)
                    .padding(horizontal = 9.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Icon(
                    Icons.Rounded.Add,
                    contentDescription = null,
                    tint = BrandGreen,
                    modifier = Modifier.size(16.dp),
                )
                Spacer(Modifier.width(2.dp))
                Text("Nueva", color = BrandGreen, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
            }
        }
        Spacer(Modifier.height(12.dp))

        val opciones = buildList {
            if (pais != null) {
                add("MI_PAIS" to "Mi país")
                listOf("MX", "ES", "CO").filter { it != pais }.forEach { add(it to (nombrePais(it) ?: it)) }
            } else {
                listOf("CO", "MX", "ES").forEach { add(it to (nombrePais(it) ?: it)) }
            }
            if (recetas.any { it.esPropia }) add("MIAS" to "Mías")
            add("TODOS" to "Todas")
        }
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(7.dp),
        ) {
            opciones.forEach { (clave, label) ->
                val selected = filtro == clave
                val shape = RoundedCornerShape(999.dp)
                Box(
                    modifier = Modifier
                        .clip(shape)
                        .background(if (selected) BrandGreen.copy(alpha = 0.20f) else TrenoSurface)
                        .border(1.dp, if (selected) BrandGreen else TrenoBorder, shape)
                        .clickable { onFiltro(clave) }
                        .padding(horizontal = 13.dp, vertical = 7.dp),
                ) {
                    Text(
                        label,
                        color = if (selected) BrandGreen else TrenoMuted,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.SemiBold,
                    )
                }
            }
        }
        aviso?.let { texto ->
            Spacer(Modifier.height(8.dp))
            Text(
                texto,
                color = BrandGreen,
                fontSize = 11.sp,
                fontWeight = FontWeight.SemiBold,
                lineHeight = 15.sp,
            )
        }
        Spacer(Modifier.height(12.dp))

        val filtradas = remember(recetas, pais, filtro) {
            val base = when (filtro) {
                "TODOS" -> recetas
                "MI_PAIS" -> recetas.filter { it.pais == pais }
                "MIAS" -> recetas.filter { it.esPropia }
                else -> recetas.filter { it.pais == filtro }
            }
            when (filtro) {
                "TODOS" -> recetasParaUsuario(base, pais)
                "MIAS" -> base.sortedBy { it.nombre }
                else -> base.sortedBy { it.id }
            }
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            if (filtradas.isEmpty()) {
                Text(
                    when (filtro) {
                        "MI_PAIS" -> "Aún no hay recetas típicas de tu país en el recetario. Mira «Todas» o los básicos saludables."
                        "MIAS" -> "Aún no has creado recetas propias. Toca «+ Nueva» para añadir la tuya."
                        else -> "No hay recetas para este filtro."
                    },
                    color = TrenoMuted,
                    fontSize = 12.sp,
                    lineHeight = 17.sp,
                )
            }
            filtradas.forEach { receta ->
                RecetaCard(
                    receta = receta,
                    paisUsuario = pais,
                    onClick = { onOpen(receta) },
                    onQuickAdd = onQuickAdd?.let { quick -> { quick(receta) } },
                )
            }
            Spacer(Modifier.height(18.dp))
        }
    }
}

@Composable
private fun RecetaCard(
    receta: Receta,
    paisUsuario: String?,
    onClick: () -> Unit,
    onQuickAdd: (() -> Unit)? = null,
) {
    val shape = RoundedCornerShape(16.dp)
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(shape)
            .background(TrenoSurface)
            .border(1.dp, TrenoBorder, shape)
            .clickable(onClick = onClick)
            .padding(10.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        FoodImage(
            res = imagenDeReceta(receta),
            contentDescription = receta.nombre,
            size = 92.dp,
            corner = 14.dp,
        )
        Spacer(Modifier.width(12.dp))
        Column(Modifier.weight(1f)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                val etiquetaPais = when {
                    receta.esPropia -> "Propia"
                    receta.pais == null -> receta.cocina.ifBlank { "Básico" }
                    receta.pais == paisUsuario -> "${nombrePais(receta.pais)} · Tu país"
                    else -> nombrePais(receta.pais) ?: receta.pais
                }
                Text(
                    etiquetaPais,
                    color = BrandGreen,
                    fontSize = 9.sp,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1,
                )
                Text(
                    " · ${receta.minutos} min",
                    color = TrenoMuted,
                    fontSize = 9.sp,
                    maxLines = 1,
                )
            }
            Spacer(Modifier.height(2.dp))
            Text(
                receta.nombre,
                color = TrenoText,
                fontSize = 15.sp,
                fontWeight = FontWeight.SemiBold,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                receta.descripcion,
                color = TrenoMuted,
                fontSize = 11.sp,
                lineHeight = 15.sp,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
            Spacer(Modifier.height(4.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    "${receta.kcal} kcal/ración · P ${receta.proteG} g",
                    color = TrenoText,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.SemiBold,
                )
                Spacer(Modifier.weight(1f))
                if (onQuickAdd != null) {
                    val quickShape = RoundedCornerShape(999.dp)
                    Text(
                        "＋ Hoy",
                        color = BrandGreen,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier
                            .clip(quickShape)
                            .background(BrandGreen.copy(alpha = 0.14f))
                            .clickable(onClick = onQuickAdd)
                            .padding(horizontal = 7.dp, vertical = 3.dp),
                    )
                    Spacer(Modifier.width(5.dp))
                }
                Text("Ver ›", color = BrandGreen, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
            }
        }
    }
}

@Composable
private fun RecetaDetalle(
    receta: Receta,
    aviso: String?,
    videoError: String?,
    onBack: () -> Unit,
    onClose: () -> Unit,
    onAdd: () -> Unit,
    onAddToShopping: () -> Unit,
    onDelete: () -> Unit,
    onVideo: () -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 18.dp),
    ) {
        Spacer(Modifier.height(12.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier
                    .size(38.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(TrenoSurface)
                    .border(1.dp, TrenoBorder, RoundedCornerShape(12.dp))
                    .clickable(onClick = onBack),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    Icons.AutoMirrored.Rounded.ArrowBack,
                    contentDescription = "Volver al recetario",
                    tint = TrenoText,
                    modifier = Modifier.size(19.dp),
                )
            }
            Spacer(Modifier.width(10.dp))
            Text(
                "RECETARIO",
                color = BrandGreen,
                fontSize = 10.sp,
                fontWeight = FontWeight.SemiBold,
                letterSpacing = 1.4.sp,
                modifier = Modifier.weight(1f),
            )
            Box(
                modifier = Modifier
                    .size(38.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(TrenoSurface)
                    .border(1.dp, TrenoBorder, RoundedCornerShape(12.dp))
                    .clickable(onClick = onClose),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    Icons.Rounded.Close,
                    contentDescription = "Cerrar recetario",
                    tint = TrenoText,
                    modifier = Modifier.size(18.dp),
                )
            }
        }
        Spacer(Modifier.height(12.dp))
        FoodImage(
            res = imagenDeReceta(receta),
            contentDescription = receta.nombre,
            size = null,
            corner = 18.dp,
            modifier = Modifier
                .fillMaxWidth()
                .height(190.dp),
        )
        Spacer(Modifier.height(12.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            val shape = RoundedCornerShape(999.dp)
            Box(
                modifier = Modifier
                    .clip(shape)
                    .background(if (receta.esPropia) Amber.copy(alpha = 0.18f) else BrandGreen.copy(alpha = 0.14f))
                    .padding(horizontal = 9.dp, vertical = 3.dp),
            ) {
                Text(
                    etiquetaOrigenReceta(receta),
                    color = if (receta.esPropia) Amber else BrandGreen,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.SemiBold,
                )
            }
            Spacer(Modifier.width(8.dp))
            Text(
                "${receta.minutos} min · ${receta.raciones} ración${if (receta.raciones == 1) "" else "es"}",
                color = TrenoMuted,
                fontSize = 11.sp,
                fontWeight = FontWeight.Medium,
            )
        }
        Spacer(Modifier.height(6.dp))
        Text(receta.nombre, color = TrenoText, fontSize = 22.sp, fontWeight = FontWeight.Bold, lineHeight = 27.sp)
        Spacer(Modifier.height(4.dp))
        Text(receta.descripcion, color = TrenoMuted, fontSize = 12.sp, lineHeight = 17.sp)
        Spacer(Modifier.height(12.dp))

        val macrosShape = RoundedCornerShape(16.dp)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(macrosShape)
                .background(TrenoSurface)
                .border(1.dp, TrenoBorder, macrosShape)
                .padding(vertical = 12.dp, horizontal = 6.dp),
        ) {
            MacroDetalle("${receta.kcal}", "kcal", BrandGreen)
            MacroDetalle("${receta.proteG} g", "Proteína", TrenoText)
            MacroDetalle("${receta.carbG} g", "Carbos", TrenoText)
            MacroDetalle("${receta.grasG} g", "Grasa", TrenoText)
            MacroDetalle("${receta.fibraG} g", "Fibra", TrenoText)
        }
        Spacer(Modifier.height(14.dp))

        Text(
            "INGREDIENTES",
            color = TrenoMuted,
            fontSize = 10.sp,
            fontWeight = FontWeight.SemiBold,
            letterSpacing = 1.2.sp,
        )
        Spacer(Modifier.height(6.dp))
        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            receta.ingredientes.forEach { ing ->
                Row(verticalAlignment = Alignment.Top) {
                    Box(
                        modifier = Modifier
                            .padding(top = 6.dp)
                            .size(5.dp)
                            .clip(CircleShape)
                            .background(BrandGreen),
                    )
                    Spacer(Modifier.width(8.dp))
                    Text(ing, color = TrenoText, fontSize = 13.sp, lineHeight = 18.sp)
                }
            }
        }
        Spacer(Modifier.height(14.dp))

        Text(
            "PREPARACIÓN",
            color = TrenoMuted,
            fontSize = 10.sp,
            fontWeight = FontWeight.SemiBold,
            letterSpacing = 1.2.sp,
        )
        Spacer(Modifier.height(6.dp))
        Column(verticalArrangement = Arrangement.spacedBy(9.dp)) {
            receta.pasos.forEachIndexed { i, paso ->
                Row(verticalAlignment = Alignment.Top) {
                    Box(
                        modifier = Modifier
                            .size(22.dp)
                            .clip(CircleShape)
                            .background(BrandGreen.copy(alpha = 0.18f)),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text("${i + 1}", color = BrandGreen, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    }
                    Spacer(Modifier.width(9.dp))
                    Text(paso, color = TrenoText, fontSize = 13.sp, lineHeight = 18.sp)
                }
            }
        }
        Spacer(Modifier.height(16.dp))
        aviso?.let { texto ->
            Text(texto, color = BrandGreen, fontSize = 11.sp, fontWeight = FontWeight.SemiBold, lineHeight = 15.sp)
            Spacer(Modifier.height(6.dp))
        }
        videoError?.let { error ->
            Text(error, color = Amber, fontSize = 11.sp, lineHeight = 15.sp)
            Spacer(Modifier.height(6.dp))
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            val primaryShape = RoundedCornerShape(14.dp)
            Box(
                modifier = Modifier
                    .weight(1f)
                    .clip(primaryShape)
                    .background(BrandGreen)
                    .clickable(onClick = onAdd)
                    .padding(vertical = 13.dp),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    "Añadir al diario",
                    color = Color(0xFF182108),
                    fontSize = 13.sp,
                    fontWeight = FontWeight.SemiBold,
                )
            }
            val videoShape = RoundedCornerShape(14.dp)
            Row(
                modifier = Modifier
                    .weight(1f)
                    .clip(videoShape)
                    .background(TrenoSurface)
                    .border(1.dp, BrandGreen.copy(alpha = 0.55f), videoShape)
                    .clickable(onClick = onVideo)
                    .padding(vertical = 13.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center,
            ) {
                Icon(
                    Icons.Rounded.PlayArrow,
                    contentDescription = null,
                    tint = BrandGreen,
                    modifier = Modifier.size(17.dp),
                )
                Spacer(Modifier.width(3.dp))
                Text(
                    "Vídeo en español",
                    color = BrandGreen,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1,
                )
            }
        }
        Spacer(Modifier.height(8.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            TextButton(
                onClick = onAddToShopping,
                contentPadding = PaddingValues(horizontal = 4.dp, vertical = 0.dp),
            ) {
                Text(
                    "Añadir ingredientes a la compra",
                    color = BrandGreen,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.SemiBold,
                )
            }
            Spacer(Modifier.weight(1f))
            if (receta.esPropia) {
                TextButton(
                    onClick = onDelete,
                    contentPadding = PaddingValues(horizontal = 4.dp, vertical = 0.dp),
                ) {
                    Text("Eliminar receta", color = Danger, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
                }
            }
        }
        Text(
            "El vídeo se abre en YouTube con resultados en español.",
            color = TrenoMuted,
            fontSize = 9.sp,
            lineHeight = 13.sp,
        )
        Spacer(Modifier.height(40.dp))
    }
}

@Composable
private fun androidx.compose.foundation.layout.RowScope.MacroDetalle(valor: String, label: String, color: Color) {
    Column(modifier = Modifier.weight(1f), horizontalAlignment = Alignment.CenterHorizontally) {
        Text(valor, color = color, fontSize = 14.sp, fontWeight = FontWeight.Bold, maxLines = 1)
        Text(label, color = TrenoMuted, fontSize = 9.sp, maxLines = 1)
    }
}

@Composable
private fun NuevaRecetaDialog(
    onDismiss: () -> Unit,
    onSave: suspend (UserRecipeInput) -> Boolean,
) {
    val scope = rememberCoroutineScope()
    var nombre by remember { mutableStateOf("") }
    var descripcion by remember { mutableStateOf("") }
    var raciones by remember { mutableStateOf("2") }
    var minutos by remember { mutableStateOf("20") }
    var kcal by remember { mutableStateOf("") }
    var prote by remember { mutableStateOf("") }
    var carb by remember { mutableStateOf("") }
    var grasa by remember { mutableStateOf("") }
    var fibra by remember { mutableStateOf("") }
    var ingredientes by remember { mutableStateOf("") }
    var pasos by remember { mutableStateOf("") }
    var error by remember { mutableStateOf<String?>(null) }
    var enviando by remember { mutableStateOf(false) }

    AlertDialog(
        onDismissRequest = { if (!enviando) onDismiss() },
        containerColor = TrenoSurface,
        title = {
            Column {
                Text("Nueva receta propia", color = TrenoText, fontWeight = FontWeight.Bold)
                Text("Se guardará en «Mías» y podrá usarse en el plan", color = TrenoMuted, fontSize = 11.sp)
            }
        },
        text = {
            Column(
                modifier = Modifier
                    .heightIn(max = 480.dp)
                    .verticalScroll(rememberScrollState()),
            ) {
                OutlinedTextField(
                    value = nombre,
                    onValueChange = { nombre = it.take(80) },
                    label = { Text("Nombre *") },
                    placeholder = { Text("Ej. Sopa de la abuela") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                )
                Spacer(Modifier.height(7.dp))
                OutlinedTextField(
                    value = descripcion,
                    onValueChange = { descripcion = it.take(120) },
                    label = { Text("Descripción corta") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                )
                Spacer(Modifier.height(7.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(7.dp)) {
                    OutlinedTextField(
                        value = raciones,
                        onValueChange = { raciones = it.filter(Char::isDigit).take(2) },
                        label = { Text("Raciones") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.weight(1f),
                    )
                    OutlinedTextField(
                        value = minutos,
                        onValueChange = { minutos = it.filter(Char::isDigit).take(3) },
                        label = { Text("Minutos") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.weight(1f),
                    )
                    OutlinedTextField(
                        value = kcal,
                        onValueChange = { kcal = soloDecimales(it).take(5) },
                        label = { Text("Kcal/ración *") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        modifier = Modifier.weight(1.2f),
                    )
                }
                Spacer(Modifier.height(7.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(7.dp)) {
                    OutlinedTextField(
                        value = prote,
                        onValueChange = { prote = soloDecimales(it).take(4) },
                        label = { Text("Proteína (g)") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        modifier = Modifier.weight(1f),
                    )
                    OutlinedTextField(
                        value = carb,
                        onValueChange = { carb = soloDecimales(it).take(4) },
                        label = { Text("Carbos (g)") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        modifier = Modifier.weight(1f),
                    )
                    OutlinedTextField(
                        value = grasa,
                        onValueChange = { grasa = soloDecimales(it).take(4) },
                        label = { Text("Grasa (g)") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        modifier = Modifier.weight(1f),
                    )
                    OutlinedTextField(
                        value = fibra,
                        onValueChange = { fibra = soloDecimales(it).take(4) },
                        label = { Text("Fibra (g)") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        modifier = Modifier.weight(1f),
                    )
                }
                Spacer(Modifier.height(7.dp))
                OutlinedTextField(
                    value = ingredientes,
                    onValueChange = { ingredientes = it.take(1200) },
                    label = { Text("Ingredientes * (uno por línea)") },
                    placeholder = { Text("2 huevos\n1/2 taza de leche\nSal al gusto") },
                    minLines = 3,
                    maxLines = 5,
                    modifier = Modifier.fillMaxWidth(),
                )
                Spacer(Modifier.height(7.dp))
                OutlinedTextField(
                    value = pasos,
                    onValueChange = { pasos = it.take(2000) },
                    label = { Text("Preparación * (un paso por línea)") },
                    placeholder = { Text("Bate los huevos…\nCuaja en la sartén…") },
                    minLines = 3,
                    maxLines = 5,
                    modifier = Modifier.fillMaxWidth(),
                )
                error?.let { texto ->
                    Spacer(Modifier.height(6.dp))
                    Text(texto, color = Danger, fontSize = 11.sp, lineHeight = 15.sp)
                }
            }
        },
        confirmButton = {
            TextButton(
                onClick = {
                    val input = UserRecipeInput(
                        nombre = nombre,
                        descripcion = descripcion,
                        raciones = raciones.toIntOrNull() ?: 0,
                        minutos = minutos.toIntOrNull() ?: 0,
                        ingredientesTexto = ingredientes,
                        pasosTexto = pasos,
                        kcal = parseNumero(kcal)?.let { kotlin.math.round(it).toInt() } ?: 0,
                        proteG = parseNumero(prote)?.let { kotlin.math.round(it).toInt() } ?: 0,
                        carbG = parseNumero(carb)?.let { kotlin.math.round(it).toInt() } ?: 0,
                        grasG = parseNumero(grasa)?.let { kotlin.math.round(it).toInt() } ?: 0,
                        fibraG = parseNumero(fibra)?.let { kotlin.math.round(it).toInt() } ?: 0,
                    )
                    val msg = validarRecetaPropia(input)
                    if (msg != null) {
                        error = msg
                        return@TextButton
                    }
                    error = null
                    enviando = true
                    scope.launch {
                        val ok = runCatching { onSave(input) }.getOrElse { false }
                        enviando = false
                        if (!ok) error = "No se pudo guardar la receta. Revisa los datos."
                    }
                },
                enabled = !enviando,
            ) {
                Text(
                    if (enviando) "Guardando…" else "Guardar receta",
                    color = if (enviando) TrenoMuted else BrandGreen,
                    fontWeight = FontWeight.SemiBold,
                )
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss, enabled = !enviando) {
                Text("Cancelar", color = TrenoMuted)
            }
        },
    )
}

@Composable
private fun AddRecipeToDiaryDialog(
    receta: Receta,
    onDismiss: () -> Unit,
    onConfirm: (TipoComida) -> Unit,
) {
    var tipo by remember(receta.id) { mutableStateOf(tipoComidaPorHora(LocalTime.now().hour)) }
    val esLocale = Locale.forLanguageTag("es-ES")
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = TrenoSurface,
        title = {
            Column {
                Text("Añadir al diario", color = TrenoText, fontWeight = FontWeight.Bold)
                Text(
                    "«${receta.nombre}» · 1 ración · ${receta.kcal} kcal",
                    color = TrenoMuted,
                    fontSize = 11.sp,
                    lineHeight = 15.sp,
                )
            }
        },
        text = {
            Column {
                Text(
                    "¿En qué comida de hoy?",
                    color = TrenoText,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Medium,
                )
                Spacer(Modifier.height(8.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                    TipoComida.entries.forEach { opcion ->
                        SelectorChip(
                            text = opcion.label,
                            selected = tipo == opcion,
                            onClick = { tipo = opcion },
                            modifier = Modifier.weight(1f),
                        )
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = { onConfirm(tipo) }) {
                Text(
                    "Añadir a ${tipo.label.lowercase(esLocale)}",
                    color = BrandGreen,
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
