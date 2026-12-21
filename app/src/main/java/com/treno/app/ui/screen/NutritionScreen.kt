package com.treno.app.ui.screen

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ChevronLeft
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.material.icons.rounded.BookmarkAdd
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Restaurant
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.StarBorder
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
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import com.treno.app.data.entity.FoodItemEntity
import com.treno.app.data.entity.MealItemEntity
import com.treno.app.data.entity.ProfileEntity
import com.treno.app.data.model.FuenteAlimento
import com.treno.app.data.model.OrigenComida
import com.treno.app.data.model.TipoComida
import com.treno.app.data.nutrition.AssistantConfirmItem
import com.treno.app.data.nutrition.AssistantFoodItem
import com.treno.app.data.nutrition.BarcodeLookupResult
import com.treno.app.data.nutrition.CustomFoodInput
import com.treno.app.data.nutrition.DayDiary
import com.treno.app.data.nutrition.EstadoAsistente
import com.treno.app.data.nutrition.FiltroMisAlimentos
import com.treno.app.data.nutrition.FoodSearchResult
import com.treno.app.data.nutrition.MealBlock
import com.treno.app.data.nutrition.MealInterpretation
import com.treno.app.data.nutrition.NutritionInsights
import com.treno.app.data.nutrition.NutritionTarget
import com.treno.app.data.nutrition.RecipeBook
import com.treno.app.data.nutrition.Receta
import com.treno.app.data.nutrition.UnidadPorcion
import com.treno.app.data.nutrition.aConfirmar
import com.treno.app.data.nutrition.aplicarRespuestaAsistente
import com.treno.app.data.nutrition.conGramos
import com.treno.app.data.nutrition.elegirAlimento
import com.treno.app.data.nutrition.foodItemPaisLabel
import com.treno.app.data.nutrition.gramosDePorcion
import com.treno.app.data.nutrition.kcalForGrams
import com.treno.app.data.nutrition.macroPorGramos
import com.treno.app.data.nutrition.nutritionProfileComplete
import com.treno.app.data.nutrition.nutritionTargetFor
import com.treno.app.data.nutrition.nutritionTargetForDay
import com.treno.app.data.nutrition.nombrePais
import com.treno.app.data.nutrition.SugerenciasRegistroRapido
import com.treno.app.data.nutrition.TipoDiaEntreno
import com.treno.app.data.nutrition.porcionPorDefecto
import com.treno.app.data.nutrition.tipoComidaPorHora
import com.treno.app.data.nutrition.unidadesPorcion
import com.treno.app.data.progress.formatInteger
import com.treno.app.data.reminder.MealReminderConfig
import com.treno.app.data.reminder.MealReminderSlot
import com.treno.app.ui.components.SubtabsRow
import com.treno.app.ui.navigation.NutritionTab
import com.treno.app.ui.theme.Amber
import com.treno.app.ui.voice.rememberVoiceController
import com.treno.app.ui.theme.BrandGreen
import com.treno.app.ui.theme.CardioEnd
import com.treno.app.ui.theme.Danger
import com.treno.app.ui.theme.FocusEnd
import com.treno.app.ui.theme.TrenoBg
import com.treno.app.ui.theme.TrenoBorder
import com.treno.app.ui.theme.TrenoMuted
import com.treno.app.ui.theme.TrenoSurface
import com.treno.app.ui.theme.TrenoSurface2
import com.treno.app.ui.theme.TrenoText
import java.time.LocalDate
import java.time.LocalTime
import java.time.format.DateTimeFormatter
import java.util.Locale
import kotlin.math.roundToInt
import kotlinx.coroutines.launch

/**
 * Pestaña Nutrición (fases N0.1 + N0.2 + N1 + N2):
 * - Si falta país u objetivo en el perfil, invita a completarlo en Perfil.
 * - Diario por día con navegación, anillo de kcal objetivo, macros/fibra y comidas.
 * - Asistente de comidas por texto o voz (una frase por toque): interpreta la frase en el
 *   teléfono, resuelve alimentos con la biblioteca local/caché/Open Food Facts, pregunta
 *   porción o candidatos, y abre una vista previa editable antes de añadir al diario.
 * - Buscador de alimentos (biblioteca local + Open Food Facts con caché) y añadir
 *   con porción (gramos o unidad habitual) a desayuno/almuerzo/cena/snack.
 * - Editar gramos / borrar alimentos, favoritos, recientes y alimentos propios.
 */
@Composable
fun NutritionScreen(
    profile: ProfileEntity? = null,
    onOpenProfile: () -> Unit = {},
    onSearchFoods: suspend (query: String, pais: String?) -> FoodSearchResult = { _, _ -> FoodSearchResult() },
    onLookupBarcode: suspend (codigo: String, pais: String?) -> BarcodeLookupResult =
        { _, _ -> BarcodeLookupResult(aviso = "No se pudo consultar el código.") },
    onLoadDay: suspend (fecha: Long) -> DayDiary = { DayDiary(it) },
    onAddMealItem: suspend (fecha: Long, tipo: TipoComida, foodId: Long, cantidad: Double, unidad: String, gramos: Double) -> Long =
        { _, _, _, _, _, _ -> 0L },
    onUpdateMealItem: suspend (itemId: Long, gramos: Double) -> Boolean = { _, _ -> false },
    onDeleteMealItem: suspend (itemId: Long) -> Unit = {},
    onToggleFavorite: suspend (foodId: Long) -> Boolean? = { null },
    onAddCustomFood: suspend (CustomFoodInput) -> Long? = { null },
    onLoadMyFoods: suspend (FiltroMisAlimentos, String) -> List<FoodItemEntity> = { _, _ -> emptyList() },
    onInterpretMeal: suspend (texto: String, pais: String?, hora: Int, origen: OrigenComida) -> MealInterpretation =
        { texto, _, hora, origen -> MealInterpretation(texto, tipoComidaPorHora(hora), origen) },
    onConfirmMeal: suspend (fecha: Long, tipoComida: TipoComida, origen: OrigenComida, descripcion: String, items: List<AssistantConfirmItem>) -> Int =
        { _, _, _, _, _ -> 0 },
    onLoadFood: suspend (id: Long) -> FoodItemEntity? = { null },
    onLoadInsights: suspend (profile: ProfileEntity?, hoy: Long) -> NutritionInsights? = { _, _ -> null },
    onLoadReminderConfig: suspend () -> MealReminderConfig = { MealReminderConfig() },
    onSaveReminders: suspend (activo: Boolean, slots: List<MealReminderSlot>) -> Unit = { _, _ -> },
    onAddRecipeToDiary: suspend (fecha: Long, tipoComida: TipoComida, receta: Receta) -> Long =
        { _, _, _ -> 0L },
    recipesActions: RecipesActions = RecipesActions(),
    planActions: PlanActions = PlanActions(),
    assistantCommand: NutritionAssistantRequest? = null,
    onAssistantCommandHandled: () -> Unit = {},
    onOpenPlan: (() -> Unit)? = null,
    onOpenCompra: (() -> Unit)? = null,
    onOpenRecetario: ((Long?) -> Unit)? = null,
    onOpenRecordatorios: (() -> Unit)? = null,
    onLoadDayType: suspend (Long) -> TipoDiaEntreno? = { null },
    onLoadQuickSuggestions: suspend (Long) -> SugerenciasRegistroRapido = { SugerenciasRegistroRapido() },
    onCopyMeal: suspend (Long, TipoComida, Long, TipoComida) -> List<Long> = { _, _, _, _ -> emptyList() },
    onCopyDay: suspend (Long, Long) -> List<Long> = { _, _ -> emptyList() },
    onMoveMealItem: suspend (Long, TipoComida) -> Boolean = { _, _ -> false },
    scrollToTopSignal: Int = 0,
    modifier: Modifier = Modifier,
) {
    val completa = nutritionProfileComplete(profile)
    val esLocale = remember { Locale.forLanguageTag("es-ES") }
    val hoyEpochDay = remember { LocalDate.now().toEpochDay() }
    val scope = rememberCoroutineScope()

    var tipoDia by remember { mutableStateOf<TipoDiaEntreno?>(null) }
    var sugerencias by remember { mutableStateOf(SugerenciasRegistroRapido()) }
    var copiarComida by remember { mutableStateOf<MealBlock?>(null) }
    var copiarDia by remember { mutableStateOf(false) }
    val target = remember(profile, tipoDia) { nutritionTargetForDay(profile, tipoDia) }

    var fechaSel by remember { mutableStateOf(hoyEpochDay) }
    var diary by remember { mutableStateOf<DayDiary?>(null) }
    var refreshKey by remember { mutableStateOf(0) }
    var feedback by remember { mutableStateOf<String?>(null) }
    var undoItemIds by remember { mutableStateOf<List<Long>>(emptyList()) }

    // Buscador
    var consulta by remember { mutableStateOf("") }
    var buscando by remember { mutableStateOf(false) }
    var resultado by remember { mutableStateOf<FoodSearchResult?>(null) }
    // Diálogos
    var alimentoParaAnadir by remember { mutableStateOf<FoodItemEntity?>(null) }
    var itemParaEditar by remember { mutableStateOf<MealItemEntity?>(null) }
    var tipoComidaEditar by remember { mutableStateOf<TipoComida?>(null) }
    var mostrarMisAlimentos by remember { mutableStateOf(false) }
    var mostrarNuevoAlimento by remember { mutableStateOf(false) }
    var mostrarEscaner by remember { mutableStateOf(false) }

    // Asistente de texto/voz (N2)
    val contexto = LocalContext.current
    var frase by remember { mutableStateOf("") }
    var interpretando by remember { mutableStateOf(false) }
    var asistente by remember { mutableStateOf<MealInterpretation?>(null) }
    var confirmandoComida by remember { mutableStateOf(false) }
    var vozFeedback by remember { mutableStateOf<String?>(null) }
    var itemGramos by remember { mutableStateOf<AssistantFoodItem?>(null) }
    var itemCambiar by remember { mutableStateOf<AssistantFoodItem?>(null) }
    var itemPropio by remember { mutableStateOf<AssistantFoodItem?>(null) }

    // Racha, promedio, proyección y recomendaciones (N3)
    var insights by remember { mutableStateOf<NutritionInsights?>(null) }

    // Recetario y recordatorios de comidas
    var mostrarRecetario by remember { mutableStateOf(false) }
    var recetaInicialId by remember { mutableStateOf<Long?>(null) }
    var mostrarRecordatorios by remember { mutableStateOf(false) }
    var recordatorioConfig by remember { mutableStateOf<MealReminderConfig?>(null) }
    // Recetario propio, plan de comidas y comidas guardadas (N4)
    var recetasPropias by remember { mutableStateOf<List<Receta>>(emptyList()) }
    var mostrarPlan by remember { mutableStateOf(false) }
    var comidaAGuardar by remember { mutableStateOf<TipoComida?>(null) }
    val permisoNotificaciones = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission(),
    ) { /* Si se concede o no, el recordatorio queda guardado; la notificación depende del permiso. */ }
    val scrollState = rememberScrollState()
    LaunchedEffect(scrollToTopSignal) {
        if (scrollToTopSignal > 0) scrollState.animateScrollTo(0)
    }
    val abrirPlan: () -> Unit = { if (onOpenPlan != null) onOpenPlan() else mostrarPlan = true }
    val abrirCompra: () -> Unit = { if (onOpenCompra != null) onOpenCompra() else mostrarPlan = true }
    val abrirRecetario: (Long?) -> Unit = { id ->
        if (onOpenRecetario != null) onOpenRecetario(id) else {
            recetaInicialId = id
            mostrarRecetario = true
        }
    }
    val abrirRecordatorios: () -> Unit = {
        if (onOpenRecordatorios != null) onOpenRecordatorios() else {
            scope.launch {
                recordatorioConfig = runCatching { onLoadReminderConfig() }
                    .getOrElse { MealReminderConfig() }
                mostrarRecordatorios = true
            }
        }
    }

    LaunchedEffect(fechaSel, refreshKey) {
        diary = runCatching { onLoadDay(fechaSel) }.getOrElse { DayDiary(fechaSel) }
    }

    LaunchedEffect(fechaSel, refreshKey, profile) {
        tipoDia = runCatching { onLoadDayType(fechaSel) }.getOrNull()
    }

    LaunchedEffect(refreshKey, hoyEpochDay) {
        sugerencias = runCatching { onLoadQuickSuggestions(hoyEpochDay - 1) }
            .getOrElse { SugerenciasRegistroRapido() }
    }

    LaunchedEffect(refreshKey) {
        recetasPropias = runCatching { recipesActions.loadUserRecipes() }.getOrElse { emptyList() }
    }

    LaunchedEffect(profile, refreshKey, hoyEpochDay, completa) {
        if (completa) {
            insights = runCatching { onLoadInsights(profile, hoyEpochDay) }.getOrNull()
        } else {
            insights = null
        }
    }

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

    val anadirAlimento: (FoodItemEntity) -> Unit = { food ->
        alimentoParaAnadir = food
    }

    // Registro rápido de una receta en la comida que corresponde por la hora actual.
    val registrarRecetaRapida: suspend (Receta) -> Long = { receta ->
        val tipo = tipoComidaPorHora(LocalTime.now().hour)
        val id = runCatching { onAddRecipeToDiary(hoyEpochDay, tipo, receta) }.getOrElse { 0L }
        if (id > 0L) {
            undoItemIds = listOf(id)
            refreshKey += 1
            feedback = "«${receta.nombre}» añadido a ${tipo.label.lowercase(esLocale)} de hoy (1 ración · ${receta.kcal} kcal)."
        } else {
            undoItemIds = emptyList()
            feedback = "No se pudo añadir «${receta.nombre}» al diario."
        }
        id
    }
    val agregarRecetaRapida: (Receta) -> Unit = { receta ->
        scope.launch { registrarRecetaRapida(receta) }
    }

    val alternarFavorito: (FoodItemEntity) -> Unit = { food ->
        scope.launch {
            val nuevo = runCatching { onToggleFavorite(food.id) }.getOrNull()
            if (nuevo != null) {
                resultado = resultado?.let { res ->
                    res.copy(items = res.items.map { if (it.id == food.id) it.copy(esFavorito = nuevo) else it })
                }
                feedback = if (nuevo) "«${food.nombre}» añadido a favoritos." else "«${food.nombre}» quitado de favoritos."
            }
        }
    }

    // ---- Asistente de comidas: interpretar texto/voz, responder preguntas y confirmar ----
    val interpretarFrase: (String, OrigenComida) -> Unit = { texto, origen ->
        val limpio = texto.trim()
        if (limpio.isNotEmpty() && !interpretando) {
            scope.launch {
                interpretando = true
                feedback = null
                vozFeedback = null
                val hora = LocalTime.now().hour
                val res = runCatching { onInterpretMeal(limpio, profile?.pais, hora, origen) }
                    .getOrElse {
                        MealInterpretation(
                            original = limpio,
                            tipoComida = tipoComidaPorHora(hora),
                            origen = origen,
                            aviso = "No se pudo interpretar la comida. Inténtalo de nuevo.",
                        )
                    }
                interpretando = false
                if (res.items.isEmpty()) {
                    feedback = res.aviso ?: "No he reconocido ningún alimento."
                    asistente = null
                } else {
                    asistente = res
                    frase = ""
                }
            }
        }
    }

    // Petición externa (deep link treno://nutricion?texto=... o Asistente «registrar comida»):
    // analiza el texto, abre el escáner o deja el asistente listo para escribir/dictar.
    LaunchedEffect(assistantCommand?.id) {
        val orden = assistantCommand ?: return@LaunchedEffect
        onAssistantCommandHandled()
        val texto = orden.texto?.trim().orEmpty()
        if (texto.isNotEmpty()) {
            frase = texto.take(240)
            interpretarFrase(texto, OrigenComida.TEXTO)
        } else if (orden.escanear) {
            mostrarEscaner = true
        } else {
            feedback = "Escribe o dicta tu comida, o toca «Código de barras» para escanear un producto."
        }
    }

    val actualizarItemAsistente: (AssistantFoodItem) -> Unit = { nuevo ->
        asistente = asistente?.let { actual ->
            actual.copy(items = actual.items.map { if (it.clave == nuevo.clave) nuevo else it })
        }
    }

    val quitarItemAsistente: (Int) -> Unit = { clave ->
        val actual = asistente
        if (actual != null) {
            val restantes = actual.items.filter { it.clave != clave }
            asistente = if (restantes.isEmpty()) null else actual.copy(items = restantes)
            if (restantes.isEmpty()) feedback = "Vista previa descartada."
        }
    }

    val voz = rememberVoiceController(
        onResult = { texto ->
            vozFeedback = "Has dicho: «$texto»"
            val actual = asistente
            if (actual != null && actual.pendientes > 0) {
                val r = aplicarRespuestaAsistente(actual, texto, profile?.pais)
                asistente = r.interpretacion
                feedback = r.feedback
                if (r.aplicada) frase = ""
            } else {
                interpretarFrase(texto, OrigenComida.VOZ)
            }
        },
        onFeedback = { vozFeedback = it },
    )

    val permisoMicro = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission(),
    ) { concedido ->
        if (concedido) {
            voz.start()
        } else {
            vozFeedback = "Sin permiso de micrófono no puedo escucharte. Actívalo en los ajustes del sistema."
        }
    }

    val pulsarMicro: () -> Unit = {
        if (voz.listening) {
            voz.stopAll()
            vozFeedback = null
        } else if (
            ContextCompat.checkSelfPermission(contexto, Manifest.permission.RECORD_AUDIO) ==
            PackageManager.PERMISSION_GRANTED
        ) {
            voz.start()
        } else {
            permisoMicro.launch(Manifest.permission.RECORD_AUDIO)
        }
    }

    val enviarFrase: () -> Unit = {
        val texto = frase.trim()
        if (texto.isNotEmpty() && !interpretando) {
            val actual = asistente
            if (actual != null && actual.pendientes > 0) {
                val r = aplicarRespuestaAsistente(actual, texto, profile?.pais)
                asistente = r.interpretacion
                feedback = r.feedback
                if (r.aplicada) frase = ""
                vozFeedback = null
            } else {
                interpretarFrase(texto, OrigenComida.TEXTO)
            }
        }
    }

    val confirmarAsistente: () -> Unit = {
        val actual = asistente
        if (actual != null && actual.pendientes == 0 && !confirmandoComida) {
            val items = actual.items.mapNotNull { it.aConfirmar() }
            if (items.isNotEmpty()) {
                scope.launch {
                    confirmandoComida = true
                    val guardados = runCatching {
                        onConfirmMeal(fechaSel, actual.tipoComida, actual.origen, actual.original, items)
                    }.getOrElse { 0 }
                    confirmandoComida = false
                    if (guardados > 0) {
                        val kcal = actual.totales.kcal
                        asistente = null
                        frase = ""
                        vozFeedback = null
                        refreshKey += 1
                        feedback = "Comida añadida a ${actual.tipoComida.label.lowercase(esLocale)}: " +
                            "${kcalEntera(kcal)} kcal ($guardados alimento${if (guardados == 1) "" else "s"})."
                    } else {
                        feedback = "No se pudo guardar la comida. Inténtalo de nuevo."
                    }
                }
            }
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(TrenoBg)
            .pointerInput(fechaSel, hoyEpochDay) {
                var total = 0f
                detectHorizontalDragGestures(
                    onDragStart = { total = 0f },
                    onHorizontalDrag = { change, dragAmount ->
                        total += dragAmount
                        change.consume()
                    },
                    onDragCancel = { total = 0f },
                    onDragEnd = {
                        if (total > 90f) {
                            fechaSel -= 1
                            feedback = null
                        } else if (total < -90f && fechaSel < hoyEpochDay) {
                            fechaSel += 1
                            feedback = null
                        }
                    },
                )
            }
            .verticalScroll(scrollState)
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
        Spacer(Modifier.height(12.dp))
        SubtabsRow(
            labels = NutritionTab.entries.map { it.label },
            selectedIndex = 0,
            onSelect = { index ->
                when (NutritionTab.entries[index]) {
                    NutritionTab.Diario -> Unit
                    NutritionTab.Plan -> abrirPlan()
                    NutritionTab.Recetario -> abrirRecetario(null)
                    NutritionTab.Compra -> abrirCompra()
                }
            },
            modifier = Modifier.fillMaxWidth(),
        )
        Spacer(Modifier.height(12.dp))

        if (!completa) {
            IncompleteNutritionCard(profile = profile, onOpenProfile = onOpenProfile)
        } else {
            // ---- Navegación de día ----
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                val arrowShape = RoundedCornerShape(10.dp)
                Box(
                    modifier = Modifier
                        .size(34.dp)
                        .clip(arrowShape)
                        .background(TrenoSurface)
                        .border(1.dp, TrenoBorder, arrowShape)
                        .clickable {
                            fechaSel -= 1
                            feedback = null
                        },
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        Icons.Rounded.ChevronLeft,
                        contentDescription = "Día anterior",
                        tint = TrenoMuted,
                        modifier = Modifier.size(20.dp),
                    )
                }
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .padding(horizontal = 8.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    Text(
                        fechaLarga(fechaSel, esLocale),
                        color = TrenoText,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.SemiBold,
                        textAlign = TextAlign.Center,
                    )
                    val sub = listOfNotNull(
                        nombrePais(profile?.pais),
                        profile?.objetivoNutricion?.label,
                        tipoDia?.takeIf { profile?.macrosPorTipoDia == true }?.let {
                            "Día de ${it.label.lowercase(esLocale)}"
                        },
                    ).joinToString(" · ")
                    Text(sub, color = BrandGreen, fontSize = 10.sp, fontWeight = FontWeight.SemiBold)
                }
                if (fechaSel < hoyEpochDay) {
                    TextButton(
                        onClick = { fechaSel = hoyEpochDay },
                        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 0.dp),
                    ) {
                        Text("Hoy", color = BrandGreen, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
                    }
                }
                Box(
                    modifier = Modifier
                        .size(34.dp)
                        .clip(arrowShape)
                        .background(if (fechaSel < hoyEpochDay) TrenoSurface else TrenoSurface2)
                        .border(1.dp, TrenoBorder, arrowShape)
                        .clickable(enabled = fechaSel < hoyEpochDay) {
                            fechaSel += 1
                            feedback = null
                        },
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        Icons.Rounded.ChevronRight,
                        contentDescription = "Día siguiente",
                        tint = if (fechaSel < hoyEpochDay) TrenoMuted else TrenoSurface2,
                        modifier = Modifier.size(20.dp),
                    )
                }
            }

            Spacer(Modifier.height(6.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End,
            ) {
                val copiarShape = RoundedCornerShape(999.dp)
                Row(
                    modifier = Modifier
                        .clip(copiarShape)
                        .background(TrenoSurface)
                        .border(1.dp, TrenoBorder, copiarShape)
                        .clickable { copiarDia = true }
                        .padding(horizontal = 11.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Icon(
                        Icons.Rounded.ContentCopy,
                        contentDescription = null,
                        tint = BrandGreen,
                        modifier = Modifier.size(13.dp),
                    )
                    Spacer(Modifier.width(5.dp))
                    Text("Copiar día", color = BrandGreen, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
                }
            }

            feedback?.let { mensaje ->
                Spacer(Modifier.height(8.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        mensaje,
                        color = BrandGreen,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier.weight(1f),
                    )
                    if (undoItemIds.isNotEmpty()) {
                        TextButton(
                            onClick = {
                                val ids = undoItemIds
                                undoItemIds = emptyList()
                                scope.launch {
                                    ids.forEach { id -> runCatching { onDeleteMealItem(id) } }
                                    refreshKey += 1
                                    feedback = "Registro rápido deshecho."
                                }
                            },
                            contentPadding = PaddingValues(horizontal = 6.dp, vertical = 0.dp),
                        ) {
                            Text("Deshacer", color = Amber, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
                        }
                    }
                }
            }

            Spacer(Modifier.height(10.dp))
            insights?.let { datos ->
                StreakCard(racha = datos.racha, hoy = hoyEpochDay)
                Spacer(Modifier.height(10.dp))
            }
            DaySummaryCard(
                diary = diary ?: DayDiary(fechaSel),
                target = target,
                cargando = diary == null,
            )

            if (sugerencias.hayAlgo) {
                Spacer(Modifier.height(12.dp))
                QuickSuggestionsCard(
                    sugerencias = sugerencias,
                    onAddFood = { food -> alimentoParaAnadir = food },
                )
            }

            Spacer(Modifier.height(12.dp))
            // ---- Registro por texto y voz (N2) ----
            val respondible = asistente?.items?.firstOrNull {
                it.estado == EstadoAsistente.ELEGIR || it.estado == EstadoAsistente.PORCION
            }
            RegisterMealCard(
                value = frase,
                onValueChange = { frase = it.take(240) },
                onSubmit = enviarFrase,
                analizando = interpretando,
                listening = voz.listening,
                onMicClick = pulsarMicro,
                prompt = respondible?.let { preguntaPendiente(it) },
                vozFeedback = vozFeedback,
            )
            asistente?.let { actual ->
                Spacer(Modifier.height(12.dp))
                MealAssistantPanel(
                    interpretacion = actual,
                    fechaTexto = if (fechaSel == hoyEpochDay) "Hoy" else fechaLarga(fechaSel, esLocale).lowercase(esLocale),
                    confirmando = confirmandoComida,
                    onTipoComida = { tipo -> asistente = actual.copy(tipoComida = tipo) },
                    onUpdateItem = actualizarItemAsistente,
                    onRemoveItem = quitarItemAsistente,
                    onOpenGramos = { itemGramos = it },
                    onOpenCambiar = { itemCambiar = it },
                    onOpenPropio = { itemPropio = it },
                    onConfirmar = confirmarAsistente,
                    onDescartar = {
                        asistente = null
                        frase = ""
                        vozFeedback = null
                    },
                )
            }

            Spacer(Modifier.height(12.dp))
            // ---- Buscador de alimentos ----
            Surface(
                color = TrenoSurface,
                shape = RoundedCornerShape(18.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, TrenoBorder, RoundedCornerShape(18.dp)),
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
                                .background(if (consulta.isNotBlank() && !buscando) BrandGreen else TrenoSurface2)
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
                        "Local + Open Food Facts. Lo consultado queda guardado en el teléfono.",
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
                                    when {
                                        res.aproximado -> "aproximado de internet (USDA)"
                                        res.fromNetwork -> "con Open Food Facts"
                                        else -> "guardados en el teléfono"
                                    },
                                color = TrenoMuted,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.SemiBold,
                                letterSpacing = 0.6.sp,
                            )
                            Spacer(Modifier.height(6.dp))
                            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                res.items.take(12).forEach { item ->
                                    FoodResultRow(
                                        item = item,
                                        onAdd = { anadirAlimento(item) },
                                        onToggleFavorite = { alternarFavorito(item) },
                                    )
                                }
                            }
                            if (res.items.size > 12) {
                                Spacer(Modifier.height(6.dp))
                                Text(
                                    "Mostrando 12 de ${res.items.size}. Afina la búsqueda.",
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
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                ActionTile(
                    title = "Mis alimentos",
                    subtitle = "Favoritos, recientes y propios",
                    onClick = { mostrarMisAlimentos = true },
                    modifier = Modifier.weight(1f),
                )
                ActionTile(
                    title = "Crear alimento propio",
                    subtitle = "Con los datos de la etiqueta",
                    onClick = { mostrarNuevoAlimento = true },
                    modifier = Modifier.weight(1f),
                )
            }
            Spacer(Modifier.height(10.dp))
            ActionTile(
                title = "Código de barras",
                subtitle = "Escanea el envase o escribe el código",
                onClick = { mostrarEscaner = true },
                modifier = Modifier.fillMaxWidth(),
            )

            // ---- Comidas del día ----
            Spacer(Modifier.height(16.dp))
            Text(
                "COMIDAS DEL DÍA",
                color = TrenoMuted,
                fontSize = 10.sp,
                fontWeight = FontWeight.SemiBold,
                letterSpacing = 1.2.sp,
            )
            Spacer(Modifier.height(8.dp))
            val dia = diary
            if (dia == null) {
                Text("Cargando diario…", color = TrenoMuted, fontSize = 12.sp)
            } else if (dia.comidas.isEmpty()) {
                Surface(
                    color = TrenoSurface,
                    shape = RoundedCornerShape(18.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(1.dp, TrenoBorder, RoundedCornerShape(18.dp)),
                ) {
                    Column(Modifier.padding(16.dp)) {
                        Text(
                            "Aún no has registrado comidas este día.",
                            color = TrenoText,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.SemiBold,
                        )
                        Spacer(Modifier.height(4.dp))
                        Text(
                            "Busca o dicta tu comida para empezar.",
                            color = TrenoMuted,
                            fontSize = 11.sp,
                            lineHeight = 15.sp,
                        )
                    }
                }
            } else {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    dia.comidas.forEach { bloque ->
                        MealBlockCard(
                            bloque = bloque,
                            onEdit = { item ->
                                itemParaEditar = item
                                tipoComidaEditar = bloque.meal.tipoComida
                            },
                            onCopyMeal = { copiarComida = bloque },
                            onSaveAsFrequent = { comidaAGuardar = bloque.meal.tipoComida },
                            onDelete = { item ->
                                scope.launch {
                                    onDeleteMealItem(item.id)
                                    refreshKey += 1
                                    feedback = "«${item.nombre}» eliminado del diario."
                                }
                            },
                        )
                    }
                }
            }

            insights?.let { datos ->
                Spacer(Modifier.height(14.dp))
                PromedioSection(
                    target = datos.target ?: target,
                    promedios = datos.promedios,
                    dias = datos.dias,
                    hoy = hoyEpochDay,
                    proyeccion = datos.proyeccion,
                    onOpenProfile = onOpenProfile,
                )
                if (datos.recomendacionesHoy.isNotEmpty() || datos.recomendacionesSemana.isNotEmpty()) {
                    Spacer(Modifier.height(12.dp))
                    RecommendationsSection(
                        recomendacionesHoy = datos.recomendacionesHoy,
                        recomendacionesSemana = datos.recomendacionesSemana,
                        onOpenReceta = { id -> abrirRecetario(id) },
                        onQuickAddReceta = { id ->
                            val receta = (RecipeBook.recetas + recetasPropias).firstOrNull { it.id == id }
                            if (receta != null) {
                                agregarRecetaRapida(receta)
                            } else {
                                abrirRecetario(id)
                            }
                        },
                    )
                }
            }

            Spacer(Modifier.height(14.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                ActionTile(
                    title = "Plan y compras",
                    subtitle = "Plan, guardadas y compra",
                    onClick = abrirPlan,
                    modifier = Modifier.weight(1f),
                )
                ActionTile(
                    title = "Recetario",
                    subtitle = "Platos con foto y vídeo",
                    onClick = { abrirRecetario(null) },
                    modifier = Modifier.weight(1f),
                )
            }
            Spacer(Modifier.height(10.dp))
            ActionTile(
                title = "Recordatorios",
                subtitle = "Avisos por comida",
                onClick = abrirRecordatorios,
                modifier = Modifier.fillMaxWidth(),
            )
        }
    }

    if (mostrarEscaner) {
        BarcodeLookupDialog(
            pais = profile?.pais,
            onDismiss = { mostrarEscaner = false },
            onLookup = onLookupBarcode,
            onFound = { food ->
                mostrarEscaner = false
                alimentoParaAnadir = food
                feedback = "Producto encontrado: «${food.nombre}». Elige comida y porción para añadirlo."
            },
        )
    }

    alimentoParaAnadir?.let { food ->
        AddMealItemDialog(
            food = food,
            fecha = fechaSel,
            onDismiss = { alimentoParaAnadir = null },
            onConfirm = { tipo, cantidad, unidad, gramos ->
                scope.launch {
                    val id = runCatching {
                        onAddMealItem(fechaSel, tipo, food.id, cantidad, unidad, gramos)
                    }.getOrElse { 0L }
                    if (id > 0L) {
                        alimentoParaAnadir = null
                        refreshKey += 1
                        feedback = "«${food.nombre}» añadido a ${tipo.label.lowercase(esLocale)} (${kcalEntera(kcalForGrams(food, gramos))} kcal)."
                    } else {
                        feedback = "No se pudo añadir «${food.nombre}». Inténtalo de nuevo."
                        alimentoParaAnadir = null
                    }
                }
            },
        )
    }

    itemParaEditar?.let { item ->
        val tipoActual = tipoComidaEditar ?: TipoComida.DESAYUNO
        EditMealItemDialog(
            item = item,
            tipoActual = tipoActual,
            onDismiss = {
                itemParaEditar = null
                tipoComidaEditar = null
            },
            onSave = { gramos ->
                scope.launch {
                    val ok = runCatching { onUpdateMealItem(item.id, gramos) }.getOrElse { false }
                    itemParaEditar = null
                    tipoComidaEditar = null
                    if (ok) {
                        refreshKey += 1
                        feedback = "Porción de «${item.nombre}» actualizada."
                    } else {
                        feedback = "No se pudo actualizar la porción."
                    }
                }
            },
            onMove = { tipoDestino ->
                itemParaEditar = null
                tipoComidaEditar = null
                scope.launch {
                    val ok = runCatching { onMoveMealItem(item.id, tipoDestino) }.getOrElse { false }
                    refreshKey += 1
                    feedback = if (ok) {
                        "«${item.nombre}» movido a ${tipoDestino.label.lowercase(esLocale)}."
                    } else {
                        "No se pudo mover «${item.nombre}»."
                    }
                }
            },
            onDelete = {
                scope.launch {
                    runCatching { onDeleteMealItem(item.id) }
                    itemParaEditar = null
                    tipoComidaEditar = null
                    refreshKey += 1
                    feedback = "«${item.nombre}» eliminado del diario."
                }
            },
        )
    }

    if (copiarDia) {
        val origen = fechaSel
        CopyDiaryDialog(
            titulo = "Copiar día",
            descripcion = "Se copiarán todas las comidas de ${fechaLarga(origen, esLocale)} en la fecha de destino. Se suman a lo que ya exista.",
            fechaOrigen = origen,
            hoyEpochDay = hoyEpochDay,
            tipoOrigen = null,
            onDismiss = { copiarDia = false },
            onConfirm = { destino, _ ->
                copiarDia = false
                scope.launch {
                    val ids = runCatching { onCopyDay(origen, destino) }.getOrElse { emptyList() }
                    if (ids.isNotEmpty()) {
                        undoItemIds = ids
                        refreshKey += 1
                        feedback = "Se copió el día a ${fechaLarga(destino, esLocale).lowercase(esLocale)} " +
                            "(${ids.size} alimento${if (ids.size == 1) "" else "s"})."
                    } else {
                        feedback = if (origen == destino) {
                            "Elige una fecha distinta para copiar."
                        } else {
                            "No hay comidas que copiar en ese día."
                        }
                    }
                }
            },
        )
    }

    copiarComida?.let { bloque ->
        val origen = fechaSel
        CopyDiaryDialog(
            titulo = "Copiar ${bloque.meal.tipoComida.label.lowercase(esLocale)}",
            descripcion = "Se copiarán ${bloque.items.size} alimento${if (bloque.items.size == 1) "" else "s"} " +
                "de ${fechaLarga(origen, esLocale)} en la fecha y comida de destino.",
            fechaOrigen = origen,
            hoyEpochDay = hoyEpochDay,
            tipoOrigen = bloque.meal.tipoComida,
            onDismiss = { copiarComida = null },
            onConfirm = { destino, tipoDestino ->
                val tipo = tipoDestino ?: bloque.meal.tipoComida
                copiarComida = null
                scope.launch {
                    val ids = runCatching {
                        onCopyMeal(origen, bloque.meal.tipoComida, destino, tipo)
                    }.getOrElse { emptyList() }
                    if (ids.isNotEmpty()) {
                        undoItemIds = ids
                        refreshKey += 1
                        feedback = "«${bloque.meal.tipoComida.label}» copiado a ${tipo.label.lowercase(esLocale)} " +
                            "del ${fechaLarga(destino, esLocale).lowercase(esLocale)}."
                    } else {
                        feedback = if (origen == destino && bloque.meal.tipoComida == tipo) {
                            "Elige otra fecha o comida de destino."
                        } else {
                            "No hay alimentos que copiar en esta comida."
                        }
                    }
                }
            },
        )
    }

    if (mostrarMisAlimentos) {
        MyFoodsDialog(
            onDismiss = { mostrarMisAlimentos = false },
            onLoad = { filtro, query -> onLoadMyFoods(filtro, query) },
            onToggleFavorite = { foodId -> onToggleFavorite(foodId) },
            onAddFood = { food ->
                mostrarMisAlimentos = false
                alimentoParaAnadir = food
            },
        )
    }

    if (mostrarNuevoAlimento) {
        CustomFoodDialog(
            onDismiss = { mostrarNuevoAlimento = false },
            onSave = { input ->
                scope.launch {
                    val id = runCatching { onAddCustomFood(input) }.getOrNull()
                    if (id != null && id > 0L) {
                        mostrarNuevoAlimento = false
                        feedback = "«${input.nombre.trim()}» creado en Mis alimentos."
                    }
                }
            },
        )
    }

    // ---- Diálogos del asistente (N2) ----
    val gramosItem = itemGramos
    if (gramosItem != null && gramosItem.food != null) {
        val foodDialog = gramosItem.food
        QuickGramsDialog(
            food = foodDialog,
            actualGramos = gramosItem.gramos,
            onDismiss = { itemGramos = null },
            onConfirm = { gramos ->
                actualizarItemAsistente(gramosItem.conGramos(gramos))
                itemGramos = null
                feedback = "«${foodDialog.nombre}»: ${foodNumber(gramos)} g."
            },
        )
    }

    itemCambiar?.let { item ->
        ChangeFoodDialog(
            consultaInicial = item.nombreBuscado,
            pais = profile?.pais,
            onSearch = onSearchFoods,
            onDismiss = { itemCambiar = null },
            onPick = { food ->
                actualizarItemAsistente(item.elegirAlimento(food))
                itemCambiar = null
            },
        )
    }

    itemPropio?.let { item ->
        val nombreInicial = item.nombreBuscado.replaceFirstChar {
            if (it.isLowerCase()) it.titlecase(esLocale) else it.toString()
        }
        CustomFoodDialog(
            initialName = nombreInicial,
            onDismiss = { itemPropio = null },
            onSave = { input ->
                scope.launch {
                    val id = runCatching { onAddCustomFood(input) }.getOrNull()
                    val nuevo = if (id != null && id > 0L) {
                        runCatching { onLoadFood(id) }.getOrNull()
                    } else {
                        null
                    }
                    itemPropio = null
                    if (nuevo != null) {
                        actualizarItemAsistente(item.elegirAlimento(nuevo))
                        feedback = "«${nuevo.nombre}» creado y añadido a la vista previa."
                    } else {
                        feedback = "Ya existe un alimento propio con ese nombre o los datos no son válidos."
                    }
                }
            },
        )
    }

    // ---- Recetario y recordatorios de comidas ----
    if (mostrarRecordatorios) {
        recordatorioConfig?.let { cfg ->
            MealReminderDialog(
                config = cfg,
                onDismiss = { mostrarRecordatorios = false },
                onSave = { activo, slots ->
                    scope.launch {
                        runCatching { onSaveReminders(activo, slots) }
                        mostrarRecordatorios = false
                        feedback = if (activo) "Recordatorios de comidas activados." else "Recordatorios de comidas desactivados."
                    }
                    if (activo && Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
                        ContextCompat.checkSelfPermission(contexto, Manifest.permission.POST_NOTIFICATIONS) !=
                        PackageManager.PERMISSION_GRANTED
                    ) {
                        permisoNotificaciones.launch(Manifest.permission.POST_NOTIFICATIONS)
                    }
                },
            )
        }
    }

    if (mostrarRecetario) {
        RecipesDialog(
            recetas = RecipeBook.recetas + recetasPropias,
            pais = profile?.pais,
            recetaInicialId = recetaInicialId,
            onDismiss = { mostrarRecetario = false },
            onAddToDiary = { tipo, receta ->
                scope.launch {
                    val id = runCatching { onAddRecipeToDiary(fechaSel, tipo, receta) }.getOrElse { 0L }
                    if (id > 0L) {
                        refreshKey += 1
                        feedback = "«${receta.nombre}» añadido a ${tipo.label.lowercase(esLocale)} (1 ración · ${receta.kcal} kcal)."
                    } else {
                        feedback = "No se pudo añadir la receta al diario."
                    }
                }
            },
            onQuickAddToDiary = registrarRecetaRapida,
            onRefreshRecipes = { refreshKey += 1 },
            onAddToShopping = { receta -> recipesActions.addRecipeToShopping(receta) },
            onSaveUserRecipe = { input -> recipesActions.addUserRecipe(input) },
            onDeleteUserRecipe = { recetaId -> recipesActions.deleteUserRecipe(recetaId) },
        )
    }

    if (mostrarPlan) {
        MealPlanDialog(
            profile = profile,
            recetas = RecipeBook.recetas + recetasPropias,
            fechaHoy = hoyEpochDay,
            actions = planActions,
            onDismiss = { mostrarPlan = false },
            onOpenRecipe = { id ->
                mostrarPlan = false
                recetaInicialId = id
                mostrarRecetario = true
            },
            onRefresh = { refreshKey += 1 },
        )
    }

    comidaAGuardar?.let { tipo ->
        SaveMealDialog(
            tipoComida = tipo,
            nombreInicial = "${tipo.label} habitual",
            onDismiss = { comidaAGuardar = null },
            onSave = { nombre ->
                scope.launch {
                    val id = runCatching { planActions.saveMealAsSaved(fechaSel, tipo, nombre) }.getOrNull()
                    comidaAGuardar = null
                    feedback = if (id != null) {
                        "«$nombre» guardada como comida frecuente."
                    } else {
                        "No se pudo guardar la comida."
                    }
                }
            },
        )
    }
}

// ---------------------------------------------------------------------------
// Tarjetas y resumen
// ---------------------------------------------------------------------------

@Composable
private fun DaySummaryCard(
    diary: DayDiary,
    target: NutritionTarget?,
    cargando: Boolean,
) {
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
                    "RESUMEN DEL DÍA",
                    color = TrenoMuted,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.SemiBold,
                    letterSpacing = 1.2.sp,
                    modifier = Modifier.weight(1f),
                )
                Text(
                    if (cargando) "Cargando…" else if (target != null) "Objetivo diario" else "Sin objetivo",
                    color = TrenoMuted,
                    fontSize = 10.sp,
                )
            }
            Spacer(Modifier.height(10.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                CalorieRing(consumido = diary.totals.kcal, objetivo = target?.kcal)
                Spacer(Modifier.width(16.dp))
                Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    MacroBar("Proteína", diary.totals.proteG, target?.proteinG?.toDouble(), BrandGreen)
                    MacroBar("Carbohidratos", diary.totals.carbG, target?.carbsG?.toDouble(), CardioEnd)
                    MacroBar("Grasa", diary.totals.grasG, target?.fatG?.toDouble(), Amber)
                    MacroBar("Fibra", diary.totals.fibraG, target?.fiberG?.toDouble(), FocusEnd)
                }
            }
            if (target != null) {
                Spacer(Modifier.height(8.dp))
                val restante = target.kcal - diary.totals.kcal
                Text(
                    if (restante >= 0.0) {
                        "Te quedan ${kcalEntera(restante)} kcal de tu objetivo."
                    } else {
                        "Te has pasado ${kcalEntera(-restante)} kcal de tu objetivo."
                    },
                    color = if (restante >= 0.0) TrenoMuted else Amber,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Medium,
                )
                val nota = target.nota
                if (!nota.isNullOrBlank()) {
                    Spacer(Modifier.height(4.dp))
                    Text(nota, color = Amber, fontSize = 10.sp, lineHeight = 14.sp)
                }
            } else {
                Spacer(Modifier.height(8.dp))
                Text(
                    "Completa tus datos corporales en Perfil para calcular tu objetivo diario.",
                    color = TrenoMuted,
                    fontSize = 11.sp,
                    lineHeight = 15.sp,
                )
            }
        }
    }
}

@Composable
private fun CalorieRing(consumido: Double, objetivo: Int?) {
    val fraccion = if (objetivo == null || objetivo <= 0) 0f else (consumido / objetivo).toFloat().coerceIn(0f, 1f)
    val excedido = objetivo != null && consumido > objetivo
    val color = if (excedido) Danger else BrandGreen
    Box(modifier = Modifier.size(108.dp), contentAlignment = Alignment.Center) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val stroke = 9.dp.toPx()
            val inset = stroke / 2f
            val arcSize = Size(size.width - stroke, size.height - stroke)
            drawArc(
                color = TrenoSurface2,
                startAngle = -90f,
                sweepAngle = 360f,
                useCenter = false,
                topLeft = Offset(inset, inset),
                size = arcSize,
                style = Stroke(width = stroke, cap = StrokeCap.Round),
            )
            if (fraccion > 0f) {
                drawArc(
                    color = color,
                    startAngle = -90f,
                    sweepAngle = 360f * fraccion,
                    useCenter = false,
                    topLeft = Offset(inset, inset),
                    size = arcSize,
                    style = Stroke(width = stroke, cap = StrokeCap.Round),
                )
            }
        }
        Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.padding(horizontal = 8.dp)) {
            Text(
                kcalEntera(consumido),
                color = TrenoText,
                fontSize = 21.sp,
                fontWeight = FontWeight.Bold,
                maxLines = 1,
            )
            Text(
                if (objetivo != null) "de ${kcalEntera(objetivo.toDouble())}" else "kcal",
                color = TrenoMuted,
                fontSize = 9.sp,
                maxLines = 1,
            )
        }
    }
}

@Composable
private fun MacroBar(label: String, actual: Double, objetivo: Double?, color: Color) {
    val fraccion = if (objetivo == null || objetivo <= 0.0) 0f else (actual / objetivo).toFloat().coerceIn(0f, 1f)
    Column {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(label, color = TrenoMuted, fontSize = 10.sp, modifier = Modifier.weight(1f))
            Text(
                if (objetivo != null && objetivo > 0.0) {
                    "${foodNumber(actual)} / ${foodNumber(objetivo)} g"
                } else {
                    "${foodNumber(actual)} g"
                },
                color = TrenoText,
                fontSize = 10.sp,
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
        ) {
            if (fraccion > 0f) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth(fraccion)
                        .fillMaxHeight()
                        .clip(RoundedCornerShape(999.dp))
                        .background(color),
                )
            }
        }
    }
}

@Composable
private fun ActionTile(
    title: String,
    subtitle: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val shape = RoundedCornerShape(15.dp)
    Column(
        modifier = modifier
            .clip(shape)
            .background(TrenoSurface)
            .border(1.dp, TrenoBorder, shape)
            .clickable(onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 11.dp),
    ) {
        Text(title, color = TrenoText, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
        Spacer(Modifier.height(2.dp))
        Text(subtitle, color = TrenoMuted, fontSize = 10.sp, lineHeight = 14.sp)
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun QuickSuggestionsCard(
    sugerencias: SugerenciasRegistroRapido,
    onAddFood: (FoodItemEntity) -> Unit,
) {
    val shape = RoundedCornerShape(18.dp)
    Surface(
        color = TrenoSurface,
        shape = shape,
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, TrenoBorder, shape),
    ) {
        Column(Modifier.padding(16.dp)) {
            Text(
                "REGISTRO RÁPIDO",
                color = TrenoMuted,
                fontSize = 10.sp,
                fontWeight = FontWeight.SemiBold,
                letterSpacing = 1.2.sp,
            )
            Spacer(Modifier.height(2.dp))
            Text(
                "Toca un alimento para añadirlo al día seleccionado.",
                color = TrenoMuted,
                fontSize = 10.sp,
            )
            if (sugerencias.favoritos.isNotEmpty()) {
                Spacer(Modifier.height(10.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        Icons.Rounded.Star,
                        contentDescription = null,
                        tint = Amber,
                        modifier = Modifier.size(14.dp),
                    )
                    Spacer(Modifier.width(5.dp))
                    Text("Favoritos", color = TrenoText, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                }
                Spacer(Modifier.height(6.dp))
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(7.dp),
                    verticalArrangement = Arrangement.spacedBy(7.dp),
                ) {
                    sugerencias.favoritos.forEach { food ->
                        QuickSuggestionPill(food = food, onClick = { onAddFood(food) })
                    }
                }
            }
            if (sugerencias.loDeAyer.isNotEmpty()) {
                Spacer(Modifier.height(10.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        Icons.Rounded.Restaurant,
                        contentDescription = null,
                        tint = BrandGreen,
                        modifier = Modifier.size(14.dp),
                    )
                    Spacer(Modifier.width(5.dp))
                    Text("Lo de ayer", color = TrenoText, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                }
                Spacer(Modifier.height(6.dp))
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(7.dp),
                    verticalArrangement = Arrangement.spacedBy(7.dp),
                ) {
                    sugerencias.loDeAyer.forEach { food ->
                        QuickSuggestionPill(food = food, onClick = { onAddFood(food) })
                    }
                }
            }
        }
    }
}

@Composable
private fun QuickSuggestionPill(
    food: FoodItemEntity,
    onClick: () -> Unit,
) {
    val pill = RoundedCornerShape(999.dp)
    Row(
        modifier = Modifier
            .clip(pill)
            .background(TrenoSurface2)
            .border(1.dp, TrenoBorder, pill)
            .clickable(onClick = onClick)
            .padding(horizontal = 11.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text("＋", color = BrandGreen, fontSize = 12.sp, fontWeight = FontWeight.Bold)
        Spacer(Modifier.width(5.dp))
        Text(
            food.nombre,
            color = TrenoText,
            fontSize = 12.sp,
            fontWeight = FontWeight.Medium,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.widthIn(max = 190.dp),
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun CopyDiaryDialog(
    titulo: String,
    descripcion: String,
    fechaOrigen: Long,
    hoyEpochDay: Long,
    tipoOrigen: TipoComida?,
    onDismiss: () -> Unit,
    onConfirm: (Long, TipoComida?) -> Unit,
) {
    val esLocale = remember { Locale.forLanguageTag("es-ES") }
    var destino by remember(fechaOrigen, hoyEpochDay) {
        mutableStateOf(if (fechaOrigen == hoyEpochDay) hoyEpochDay + 1 else hoyEpochDay)
    }
    var tipoDestino by remember(tipoOrigen) {
        mutableStateOf(tipoOrigen ?: TipoComida.ALMUERZO)
    }
    val mismoDia = destino == fechaOrigen
    val mismaComida = tipoOrigen == null || tipoDestino == tipoOrigen
    val valido = !(mismoDia && mismaComida)

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = TrenoSurface,
        title = { Text(titulo, color = TrenoText, fontWeight = FontWeight.Bold) },
        text = {
            Column(
                modifier = Modifier
                    .heightIn(max = 480.dp)
                    .verticalScroll(rememberScrollState()),
            ) {
                Text(descripcion, color = TrenoMuted, fontSize = 11.sp, lineHeight = 15.sp)
                Spacer(Modifier.height(12.dp))
                Text(
                    "FECHA DE DESTINO",
                    color = TrenoMuted,
                    fontSize = 9.sp,
                    fontWeight = FontWeight.SemiBold,
                    letterSpacing = 1.sp,
                )
                Spacer(Modifier.height(6.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    val arrowShape = RoundedCornerShape(10.dp)
                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .clip(arrowShape)
                            .background(TrenoSurface2)
                            .border(1.dp, TrenoBorder, arrowShape)
                            .clickable { destino -= 1 },
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            Icons.Rounded.ChevronLeft,
                            contentDescription = "Día anterior",
                            tint = TrenoMuted,
                            modifier = Modifier.size(18.dp),
                        )
                    }
                    Text(
                        fechaLarga(destino, esLocale),
                        color = TrenoText,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.SemiBold,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.weight(1f),
                    )
                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .clip(arrowShape)
                            .background(TrenoSurface2)
                            .border(1.dp, TrenoBorder, arrowShape)
                            .clickable { destino += 1 },
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            Icons.Rounded.ChevronRight,
                            contentDescription = "Día siguiente",
                            tint = TrenoMuted,
                            modifier = Modifier.size(18.dp),
                        )
                    }
                }
                Spacer(Modifier.height(8.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(7.dp)) {
                    listOf(
                        "Ayer" to (hoyEpochDay - 1),
                        "Hoy" to hoyEpochDay,
                        "Mañana" to (hoyEpochDay + 1),
                    ).forEach { (label, fecha) ->
                        val selected = destino == fecha
                        val chip = RoundedCornerShape(999.dp)
                        Box(
                            modifier = Modifier
                                .clip(chip)
                                .background(if (selected) BrandGreen.copy(alpha = 0.20f) else TrenoSurface2)
                                .border(1.dp, if (selected) BrandGreen else TrenoBorder, chip)
                                .clickable { destino = fecha }
                                .padding(horizontal = 12.dp, vertical = 7.dp),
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
                if (tipoOrigen != null) {
                    Spacer(Modifier.height(12.dp))
                    Text(
                        "COMIDA DE DESTINO",
                        color = TrenoMuted,
                        fontSize = 9.sp,
                        fontWeight = FontWeight.SemiBold,
                        letterSpacing = 1.sp,
                    )
                    Spacer(Modifier.height(6.dp))
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(7.dp),
                        verticalArrangement = Arrangement.spacedBy(7.dp),
                    ) {
                        TipoComida.entries.forEach { tipo ->
                            val selected = tipoDestino == tipo
                            val chip = RoundedCornerShape(999.dp)
                            Box(
                                modifier = Modifier
                                    .clip(chip)
                                    .background(if (selected) BrandGreen.copy(alpha = 0.20f) else TrenoSurface2)
                                    .border(1.dp, if (selected) BrandGreen else TrenoBorder, chip)
                                    .clickable { tipoDestino = tipo }
                                    .padding(horizontal = 12.dp, vertical = 8.dp),
                            ) {
                                Text(
                                    tipo.label,
                                    color = if (selected) BrandGreen else TrenoMuted,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.SemiBold,
                                )
                            }
                        }
                    }
                }
                if (!valido) {
                    Spacer(Modifier.height(8.dp))
                    Text(
                        "Elige una fecha o comida distinta a la de origen.",
                        color = Amber,
                        fontSize = 10.sp,
                    )
                }
            }
        },
        confirmButton = {
            TextButton(
                onClick = { onConfirm(destino, if (tipoOrigen != null) tipoDestino else null) },
                enabled = valido,
            ) {
                Text(
                    "Copiar",
                    color = if (valido) BrandGreen else TrenoMuted,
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

@Composable
private fun MealBlockCard(
    bloque: MealBlock,
    onEdit: (MealItemEntity) -> Unit,
    onCopyMeal: () -> Unit,
    onSaveAsFrequent: () -> Unit,
    onDelete: (MealItemEntity) -> Unit,
) {
    val shape = RoundedCornerShape(18.dp)
    Surface(
        color = TrenoSurface,
        shape = shape,
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, TrenoBorder, shape),
    ) {
        Column(Modifier.padding(14.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    bloque.meal.tipoComida.label.uppercase(Locale.forLanguageTag("es-ES")),
                    color = BrandGreen,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.SemiBold,
                    letterSpacing = 1.1.sp,
                    modifier = Modifier.weight(1f),
                )
                Box(
                    modifier = Modifier
                        .size(30.dp)
                        .clip(RoundedCornerShape(9.dp))
                        .clickable(onClick = onCopyMeal),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        Icons.Rounded.ContentCopy,
                        contentDescription = "Copiar ${bloque.meal.tipoComida.label} a otra fecha",
                        tint = TrenoMuted,
                        modifier = Modifier.size(16.dp),
                    )
                }
                Spacer(Modifier.width(2.dp))
                Box(
                    modifier = Modifier
                        .size(30.dp)
                        .clip(RoundedCornerShape(9.dp))
                        .clickable(onClick = onSaveAsFrequent),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        Icons.Rounded.BookmarkAdd,
                        contentDescription = "Guardar ${bloque.meal.tipoComida.label} como comida frecuente",
                        tint = TrenoMuted,
                        modifier = Modifier.size(17.dp),
                    )
                }
                Spacer(Modifier.width(2.dp))
                Text(
                    "${kcalEntera(bloque.totalKcal)} kcal",
                    color = TrenoText,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                )
            }
            Spacer(Modifier.height(8.dp))
            Column(verticalArrangement = Arrangement.spacedBy(7.dp)) {
                bloque.items.forEach { item ->
                    val rowShape = RoundedCornerShape(12.dp)
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(rowShape)
                            .background(TrenoSurface2)
                            .border(1.dp, TrenoBorder, rowShape)
                            .padding(horizontal = 10.dp, vertical = 8.dp),
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            FoodThumb(nombre = item.nombre, size = 46.dp, corner = 11.dp)
                            Spacer(Modifier.width(9.dp))
                            Column(Modifier.weight(1f)) {
                                Text(
                                    item.nombre,
                                    color = TrenoText,
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis,
                                )
                                val esReceta = item.unidad == "ración"
                                val unidadVisible = if (item.unidad == "unidad" && item.cantidad != 1.0) "unidades" else item.unidad
                                Text(
                                    when {
                                        esReceta -> "${foodNumber(item.cantidad)} ración${if (item.cantidad == 1.0) "" else "es"} · ${kcalEntera(item.kcal)} kcal"
                                        item.unidad == "g" -> "${foodNumber(item.gramos)} g · ${kcalEntera(item.kcal)} kcal"
                                        else -> "${foodNumber(item.cantidad)} $unidadVisible · ${foodNumber(item.gramos)} g · ${kcalEntera(item.kcal)} kcal"
                                    },
                                    color = TrenoMuted,
                                    fontSize = 10.sp,
                                    lineHeight = 14.sp,
                                )
                                Text(
                                    "P ${foodNumber(item.proteG)} g · C ${foodNumber(item.carbG)} g · " +
                                        "G ${foodNumber(item.grasG)} g · Fibra ${foodNumber(item.fibraG)} g",
                                    color = TrenoMuted,
                                    fontSize = 10.sp,
                                    lineHeight = 14.sp,
                                )
                            }
                            Box(
                                modifier = Modifier
                                    .size(34.dp)
                                    .clip(RoundedCornerShape(10.dp))
                                    .clickable { onEdit(item) },
                                contentAlignment = Alignment.Center,
                            ) {
                                Icon(
                                    Icons.Rounded.Edit,
                                    contentDescription = "Editar ${item.nombre}",
                                    tint = TrenoMuted,
                                    modifier = Modifier.size(16.dp),
                                )
                            }
                            Box(
                                modifier = Modifier
                                    .size(34.dp)
                                    .clip(RoundedCornerShape(10.dp))
                                    .clickable { onDelete(item) },
                                contentAlignment = Alignment.Center,
                            ) {
                                Icon(
                                    Icons.Rounded.Delete,
                                    contentDescription = "Eliminar ${item.nombre}",
                                    tint = Danger,
                                    modifier = Modifier.size(16.dp),
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun FoodResultRow(
    item: FoodItemEntity,
    onAdd: (() -> Unit)? = null,
    onToggleFavorite: (() -> Unit)? = null,
) {
    val shape = RoundedCornerShape(12.dp)
    val origen = when {
        item.fuente == FuenteAlimento.OPEN_FOOD_FACTS ->
            "Open Food Facts" + (item.pais?.let { p -> " · ${nombrePais(p) ?: p}" } ?: "")
        item.fuente == FuenteAlimento.USDA -> "Aprox. internet (USDA)"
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
            .then(if (onAdd != null) Modifier.clickable(onClick = onAdd) else Modifier)
            .padding(10.dp),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            FoodThumb(nombre = item.nombre, size = 46.dp, corner = 11.dp)
            Spacer(Modifier.width(9.dp))
            Column(Modifier.weight(1f)) {
                Text(
                    item.nombre,
                    color = TrenoText,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
                Spacer(Modifier.height(2.dp))
                val chip = RoundedCornerShape(999.dp)
                Box(
                    modifier = Modifier
                        .clip(chip)
                        .background(BrandGreen.copy(alpha = 0.12f))
                        .padding(horizontal = 7.dp, vertical = 2.dp),
                ) {
                    Text(origen, color = BrandGreen, fontSize = 8.sp, fontWeight = FontWeight.SemiBold, maxLines = 1)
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
            if (onToggleFavorite != null) {
                Box(
                    modifier = Modifier
                        .size(30.dp)
                        .clip(RoundedCornerShape(9.dp))
                        .clickable(onClick = onToggleFavorite),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        if (item.esFavorito) Icons.Rounded.Star else Icons.Rounded.StarBorder,
                        contentDescription = if (item.esFavorito) "Quitar de favoritos" else "Añadir a favoritos",
                        tint = if (item.esFavorito) Amber else TrenoMuted,
                        modifier = Modifier.size(18.dp),
                    )
                }
            }
            if (onAdd != null) {
                val addShape = RoundedCornerShape(999.dp)
                Box(
                    modifier = Modifier
                        .clip(addShape)
                        .background(BrandGreen.copy(alpha = 0.18f))
                        .border(1.dp, BrandGreen.copy(alpha = 0.55f), addShape)
                        .clickable(onClick = onAdd)
                        .padding(horizontal = 10.dp, vertical = 5.dp),
                ) {
                    Text("Añadir", color = BrandGreen, fontSize = 10.sp, fontWeight = FontWeight.SemiBold)
                }
            }
        }
    }
}

// ---------------------------------------------------------------------------
// Diálogos: añadir con porción, editar, mis alimentos, alimento propio
// ---------------------------------------------------------------------------

@Composable
internal fun SelectorChip(
    text: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    accent: Color = BrandGreen,
) {
    val shape = RoundedCornerShape(999.dp)
    Box(
        modifier = modifier
            .clip(shape)
            .background(if (selected) accent.copy(alpha = 0.20f) else TrenoSurface2)
            .border(1.dp, if (selected) accent else TrenoBorder, shape)
            .clickable(onClick = onClick)
            .padding(horizontal = 6.dp, vertical = 8.dp),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text,
            color = if (selected) accent else TrenoMuted,
            fontSize = 11.sp,
            fontWeight = FontWeight.SemiBold,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

@Composable
private fun AddMealItemDialog(
    food: FoodItemEntity,
    fecha: Long,
    onDismiss: () -> Unit,
    onConfirm: (TipoComida, Double, String, Double) -> Unit,
) {
    val opciones = remember(food.id) { unidadesPorcion(food) }
    val (unidadInicial, cantidadInicial) = remember(food.id) { porcionPorDefecto(food) }
    var tipoComida by remember(food.id) { mutableStateOf(tipoComidaPorHora(LocalTime.now().hour)) }
    var unidadSel by remember(food.id) { mutableStateOf(unidadInicial) }
    var cantidadTexto by remember(food.id) {
        mutableStateOf(cantidadInicial.let { if (it % 1.0 == 0.0) it.toInt().toString() else foodNumber(it) })
    }
    val cantidad = parseNumero(cantidadTexto)
    val gramos = if (cantidad != null && cantidad > 0.0) gramosDePorcion(cantidad, unidadSel) else 0.0
    val valido = gramos > 0.0
    val kcal = kcalForGrams(food, gramos)
    val prote = macroPorGramos(food.prote100, gramos)
    val carb = macroPorGramos(food.carb100, gramos)
    val grasa = macroPorGramos(food.grasa100, gramos)
    val fibra = macroPorGramos(food.fibra100, gramos)

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = TrenoSurface,
        title = {
            Column {
                Text("Añadir alimento", color = TrenoText, fontWeight = FontWeight.Bold)
                Text(food.nombre, color = TrenoMuted, fontSize = 12.sp, maxLines = 2, overflow = TextOverflow.Ellipsis)
            }
        },
        text = {
            Column(
                modifier = Modifier
                    .heightIn(max = 460.dp)
                    .verticalScroll(rememberScrollState()),
            ) {
                val fechaTxt = if (fecha == LocalDate.now().toEpochDay()) "Hoy" else fechaLarga(fecha, Locale.forLanguageTag("es-ES"))
                Text("Se añadirá a $fechaTxt.", color = TrenoMuted, fontSize = 11.sp)
                Spacer(Modifier.height(10.dp))
                Text(
                    "COMIDA",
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
                            selected = tipoComida == tipo,
                            onClick = { tipoComida = tipo },
                            modifier = Modifier.weight(1f),
                        )
                    }
                }
                Spacer(Modifier.height(12.dp))
                Text(
                    "PORCIÓN",
                    color = TrenoMuted,
                    fontSize = 9.sp,
                    fontWeight = FontWeight.SemiBold,
                    letterSpacing = 1.1.sp,
                )
                Spacer(Modifier.height(5.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                    opciones.forEach { opcion ->
                        SelectorChip(
                            text = opcion.etiqueta,
                            selected = unidadSel.id == opcion.id,
                            onClick = { unidadSel = opcion },
                            modifier = Modifier.weight(1f),
                        )
                    }
                }
                Spacer(Modifier.height(8.dp))
                OutlinedTextField(
                    value = cantidadTexto,
                    onValueChange = { texto ->
                        cantidadTexto = texto.filter { it.isDigit() || it == ',' || it == '.' }.take(7)
                    },
                    label = { Text(if (unidadSel.id == "g") "Gramos" else "Cantidad (${unidadSel.id})") },
                    singleLine = true,
                    isError = cantidadTexto.isNotBlank() && !valido,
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
                        "${kcalEntera(kcal)} kcal · ${foodNumber(gramos)} g",
                        color = TrenoText,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                    )
                    Spacer(Modifier.height(3.dp))
                    Text(
                        "P ${foodNumber(prote)} g · C ${foodNumber(carb)} g · G ${foodNumber(grasa)} g · Fibra ${foodNumber(fibra)} g",
                        color = TrenoMuted,
                        fontSize = 11.sp,
                        lineHeight = 15.sp,
                    )
                    if (unidadSel.id != "g") {
                        Spacer(Modifier.height(3.dp))
                        Text(
                            "1 ${unidadSel.id} ≈ ${foodNumber(unidadSel.gramosPorUnidad)} g",
                            color = TrenoMuted,
                            fontSize = 10.sp,
                        )
                    }
                }
            }
        },
        confirmButton = {
            TextButton(
                onClick = {
                    if (valido && cantidad != null) {
                        onConfirm(tipoComida, cantidad, unidadSel.id, gramos)
                    }
                },
                enabled = valido,
            ) {
                Text(
                    "Añadir",
                    color = if (valido) BrandGreen else TrenoMuted,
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

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun EditMealItemDialog(
    item: MealItemEntity,
    tipoActual: TipoComida,
    onDismiss: () -> Unit,
    onSave: (Double) -> Unit,
    onMove: (TipoComida) -> Unit,
    onDelete: () -> Unit,
) {
    var gramosTexto by remember(item.id) {
        mutableStateOf(
            if (item.gramos % 1.0 == 0.0) item.gramos.toInt().toString() else foodNumber(item.gramos)
        )
    }
    val gramos = parseNumero(gramosTexto)
    val valido = gramos != null && gramos > 0.0
    val factor = if (item.gramos > 0.0 && gramos != null) gramos / item.gramos else 0.0

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = TrenoSurface,
        title = {
            Column {
                Text("Editar porción", color = TrenoText, fontWeight = FontWeight.Bold)
                Text(item.nombre, color = TrenoMuted, fontSize = 12.sp, maxLines = 2, overflow = TextOverflow.Ellipsis)
            }
        },
        text = {
            Column {
                Text(
                    "Cambia los gramos de esta porción; las calorías y macros se recalculan.",
                    color = TrenoMuted,
                    fontSize = 11.sp,
                    lineHeight = 15.sp,
                )
                Spacer(Modifier.height(8.dp))
                OutlinedTextField(
                    value = gramosTexto,
                    onValueChange = { texto ->
                        gramosTexto = texto.filter { it.isDigit() || it == ',' || it == '.' }.take(7)
                    },
                    label = { Text("Gramos") },
                    singleLine = true,
                    isError = gramosTexto.isNotBlank() && !valido,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    modifier = Modifier.fillMaxWidth(),
                )
                Spacer(Modifier.height(8.dp))
                val shape = RoundedCornerShape(12.dp)
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(shape)
                        .background(TrenoSurface2)
                        .border(1.dp, TrenoBorder, shape)
                        .padding(10.dp),
                ) {
                    Text(
                        "${kcalEntera(item.kcal * factor)} kcal",
                        color = TrenoText,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold,
                    )
                    Text(
                        "P ${foodNumber(item.proteG * factor)} g · C ${foodNumber(item.carbG * factor)} g · " +
                            "G ${foodNumber(item.grasG * factor)} g · Fibra ${foodNumber(item.fibraG * factor)} g",
                        color = TrenoMuted,
                        fontSize = 10.sp,
                        lineHeight = 14.sp,
                    )
                }
                Spacer(Modifier.height(12.dp))
                Text(
                    "MOVER A OTRA COMIDA",
                    color = TrenoMuted,
                    fontSize = 9.sp,
                    fontWeight = FontWeight.SemiBold,
                    letterSpacing = 1.sp,
                )
                Spacer(Modifier.height(6.dp))
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(7.dp),
                    verticalArrangement = Arrangement.spacedBy(7.dp),
                ) {
                    TipoComida.entries.filter { it != tipoActual }.forEach { tipo ->
                        val pill = RoundedCornerShape(999.dp)
                        Box(
                            modifier = Modifier
                                .clip(pill)
                                .background(TrenoSurface2)
                                .border(1.dp, TrenoBorder, pill)
                                .clickable { onMove(tipo) }
                                .padding(horizontal = 12.dp, vertical = 8.dp),
                        ) {
                            Text(tipo.label, color = TrenoText, fontSize = 12.sp, fontWeight = FontWeight.Medium)
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(
                onClick = { gramos?.let(onSave) },
                enabled = valido,
            ) {
                Text(
                    "Guardar",
                    color = if (valido) BrandGreen else TrenoMuted,
                    fontWeight = FontWeight.SemiBold,
                )
            }
        },
        dismissButton = {
            Row {
                TextButton(onClick = onDelete) {
                    Text("Eliminar", color = Danger, fontWeight = FontWeight.SemiBold)
                }
                TextButton(onClick = onDismiss) {
                    Text("Cancelar", color = TrenoMuted)
                }
            }
        },
    )
}

@Composable
private fun MyFoodsDialog(
    onDismiss: () -> Unit,
    onLoad: suspend (FiltroMisAlimentos, String) -> List<FoodItemEntity>,
    onToggleFavorite: suspend (Long) -> Boolean?,
    onAddFood: (FoodItemEntity) -> Unit,
) {
    val scope = rememberCoroutineScope()
    var filtro by remember { mutableStateOf(FiltroMisAlimentos.TODOS) }
    var query by remember { mutableStateOf("") }
    var alimentos by remember { mutableStateOf<List<FoodItemEntity>>(emptyList()) }
    var refrescar by remember { mutableStateOf(0) }
    var cargando by remember { mutableStateOf(true) }

    LaunchedEffect(filtro, query, refrescar) {
        cargando = true
        alimentos = runCatching { onLoad(filtro, query) }.getOrElse { emptyList() }
        cargando = false
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = TrenoSurface,
        title = {
            Column {
                Text("Mis alimentos", color = TrenoText, fontWeight = FontWeight.Bold)
                Text("Favoritos, recientes y alimentos propios", color = TrenoMuted, fontSize = 11.sp)
            }
        },
        text = {
            Column(modifier = Modifier.heightIn(max = 470.dp)) {
                Row(horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                    FiltroMisAlimentos.entries.forEach { opcion ->
                        SelectorChip(
                            text = opcion.label,
                            selected = filtro == opcion,
                            onClick = { filtro = opcion },
                            modifier = Modifier.weight(1f),
                        )
                    }
                }
                Spacer(Modifier.height(8.dp))
                OutlinedTextField(
                    value = query,
                    onValueChange = { query = it.take(50) },
                    placeholder = { Text("Buscar en mis alimentos…", fontSize = 12.sp) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                )
                Spacer(Modifier.height(8.dp))
                if (cargando) {
                    Text("Cargando…", color = TrenoMuted, fontSize = 12.sp)
                } else if (alimentos.isEmpty()) {
                    Text(
                        when (filtro) {
                            FiltroMisAlimentos.FAVORITOS -> "Aún no tienes alimentos favoritos. Toca la estrella en cualquier resultado."
                            FiltroMisAlimentos.RECIENTES -> "Aún no has añadido alimentos al diario."
                            FiltroMisAlimentos.PROPIOS -> "Aún no has creado alimentos propios (botón «Crear alimento propio»)."
                            FiltroMisAlimentos.TODOS -> "No hay resultados con esa búsqueda."
                        },
                        color = TrenoMuted,
                        fontSize = 12.sp,
                        lineHeight = 16.sp,
                    )
                } else {
                    Column(
                        modifier = Modifier
                            .heightIn(max = 320.dp)
                            .verticalScroll(rememberScrollState()),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        alimentos.forEach { food ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(11.dp))
                                    .background(TrenoSurface2)
                                    .border(1.dp, TrenoBorder, RoundedCornerShape(11.dp))
                                    .clickable { onAddFood(food) }
                                    .padding(start = 10.dp, end = 4.dp, top = 8.dp, bottom = 8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                FoodThumb(nombre = food.nombre, size = 40.dp, corner = 10.dp)
                                Spacer(Modifier.width(9.dp))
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
                                        "${foodNumber(food.kcal100)} kcal/100 g · " +
                                            when (food.fuente) {
                                                FuenteAlimento.LOCAL -> if (food.pais != null) "Local · ${nombrePais(food.pais)}" else "Básico"
                                                FuenteAlimento.USUARIO -> "Propio"
                                                FuenteAlimento.RECETA -> "Receta"
                                                FuenteAlimento.OPEN_FOOD_FACTS -> "Open Food Facts"
                                                FuenteAlimento.USDA -> "Aprox. internet (USDA)"
                                            },
                                        color = TrenoMuted,
                                        fontSize = 10.sp,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                }
                                Box(
                                    modifier = Modifier
                                        .size(32.dp)
                                        .clip(RoundedCornerShape(9.dp))
                                        .clickable {
                                            scope.launch {
                                                if (onToggleFavorite(food.id) != null) refrescar += 1
                                            }
                                        },
                                    contentAlignment = Alignment.Center,
                                ) {
                                    Icon(
                                        if (food.esFavorito) Icons.Rounded.Star else Icons.Rounded.StarBorder,
                                        contentDescription = if (food.esFavorito) "Quitar de favoritos" else "Añadir a favoritos",
                                        tint = if (food.esFavorito) Amber else TrenoMuted,
                                        modifier = Modifier.size(18.dp),
                                    )
                                }
                                Box(
                                    modifier = Modifier
                                        .size(32.dp)
                                        .clip(RoundedCornerShape(9.dp))
                                        .clickable { onAddFood(food) },
                                    contentAlignment = Alignment.Center,
                                ) {
                                    Icon(
                                        Icons.Rounded.Restaurant,
                                        contentDescription = "Añadir ${food.nombre}",
                                        tint = BrandGreen,
                                        modifier = Modifier.size(17.dp),
                                    )
                                }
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

@Composable
internal fun CustomFoodDialog(
    onDismiss: () -> Unit,
    onSave: (CustomFoodInput) -> Unit,
    initialName: String = "",
) {
    var nombre by remember { mutableStateOf(initialName.take(80)) }
    var kcal by remember { mutableStateOf("") }
    var prote by remember { mutableStateOf("") }
    var carb by remember { mutableStateOf("") }
    var grasa by remember { mutableStateOf("") }
    var fibra by remember { mutableStateOf("") }
    var unidad by remember { mutableStateOf("") }
    var gramosUnidad by remember { mutableStateOf("") }
    var intentado by remember { mutableStateOf(false) }

    val kcalVal = parseNumero(kcal)?.takeIf { it > 0.0 && it <= 900.0 }
    val nombreValido = nombre.trim().isNotEmpty()
    val valido = nombreValido && kcalVal != null
    val gramosUnidadVal = parseNumero(gramosUnidad)?.takeIf { it > 0.0 }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = TrenoSurface,
        title = {
            Column {
                Text("Crear alimento propio", color = TrenoText, fontWeight = FontWeight.Bold)
                Text("Valores por 100 g/ml, como en la etiqueta", color = TrenoMuted, fontSize = 11.sp)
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
                    isError = intentado && !nombreValido,
                    modifier = Modifier.fillMaxWidth(),
                )
                Spacer(Modifier.height(8.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = kcal,
                        onValueChange = { kcal = soloDecimales(it).take(6) },
                        label = { Text("Kcal *") },
                        singleLine = true,
                        isError = intentado && kcalVal == null,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        modifier = Modifier.weight(1f),
                    )
                    OutlinedTextField(
                        value = prote,
                        onValueChange = { prote = soloDecimales(it).take(6) },
                        label = { Text("Proteína (g)") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        modifier = Modifier.weight(1f),
                    )
                }
                Spacer(Modifier.height(8.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = carb,
                        onValueChange = { carb = soloDecimales(it).take(6) },
                        label = { Text("Carbohidratos (g)") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        modifier = Modifier.weight(1f),
                    )
                    OutlinedTextField(
                        value = grasa,
                        onValueChange = { grasa = soloDecimales(it).take(6) },
                        label = { Text("Grasa (g)") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        modifier = Modifier.weight(1f),
                    )
                }
                Spacer(Modifier.height(8.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = fibra,
                        onValueChange = { fibra = soloDecimales(it).take(6) },
                        label = { Text("Fibra (g)") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        modifier = Modifier.weight(1f),
                    )
                    OutlinedTextField(
                        value = gramosUnidad,
                        onValueChange = { gramosUnidad = soloDecimales(it).take(6) },
                        label = { Text("Gramos por porción") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        modifier = Modifier.weight(1f),
                    )
                }
                Spacer(Modifier.height(8.dp))
                OutlinedTextField(
                    value = unidad,
                    onValueChange = { unidad = it.take(20) },
                    label = { Text("Unidad habitual (opcional)") },
                    placeholder = { Text("Ej. unidad, taza, porción, plato") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                )
                Spacer(Modifier.height(6.dp))
                Text(
                    "Si indicas unidad habitual y gramos por porción, podrás añadir este alimento por unidades (p. ej. 1 plato ≈ 350 g).",
                    color = TrenoMuted,
                    fontSize = 10.sp,
                    lineHeight = 14.sp,
                )
                if (intentado && !valido) {
                    Spacer(Modifier.height(6.dp))
                    Text(
                        "Escribe un nombre y unas kcal válidas (mayor que 0 y hasta 900 por 100 g).",
                        color = Danger,
                        fontSize = 11.sp,
                    )
                }
            }
        },
        confirmButton = {
            TextButton(
                onClick = {
                    intentado = true
                    if (valido && kcalVal != null) {
                        onSave(
                            CustomFoodInput(
                                nombre = nombre.trim(),
                                kcal100 = kcalVal,
                                prote100 = parseNumero(prote)?.coerceAtLeast(0.0) ?: 0.0,
                                carb100 = parseNumero(carb)?.coerceAtLeast(0.0) ?: 0.0,
                                grasa100 = parseNumero(grasa)?.coerceAtLeast(0.0) ?: 0.0,
                                fibra100 = parseNumero(fibra)?.coerceAtLeast(0.0) ?: 0.0,
                                unidadHabitual = unidad.trim().takeIf { it.isNotBlank() },
                                gramosPorUnidad = gramosUnidadVal,
                            )
                        )
                    }
                },
                enabled = !intentado || valido,
            ) {
                Text(
                    "Crear",
                    color = if (valido || !intentado) BrandGreen else TrenoMuted,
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

// ---------------------------------------------------------------------------
// Puerta de perfil incompleto y piezas menores
// ---------------------------------------------------------------------------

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
                "Elige tu país y objetivo para calcular tus calorías y priorizar platos de tu zona.",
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

// ---------------------------------------------------------------------------
// Formato y helpers
// ---------------------------------------------------------------------------

internal fun foodNumber(value: Double): String =
    String.format(Locale.forLanguageTag("es-ES"), "%.1f", value).removeSuffix(",0")

internal fun kcalEntera(value: Double): String =
    String.format(Locale.forLanguageTag("es-ES"), "%,.0f", value).ifBlank { "0" }

internal fun parseNumero(texto: String): Double? =
    texto.trim().replace(',', '.').toDoubleOrNull()?.takeIf { it.isFinite() && it >= 0.0 }

internal fun soloDecimales(texto: String): String =
    texto.filter { it.isDigit() || it == ',' || it == '.' }

private fun fechaLarga(epochDay: Long, locale: Locale): String {
    val fecha = LocalDate.ofEpochDay(epochDay)
    val texto = fecha.format(DateTimeFormatter.ofPattern("EEEE d MMM", locale))
        .replaceFirstChar { if (it.isLowerCase()) it.titlecase(locale) else it.toString() }
    return texto.uppercase(locale)
}
