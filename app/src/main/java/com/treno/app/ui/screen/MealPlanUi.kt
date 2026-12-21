package com.treno.app.ui.screen

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Delete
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
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.treno.app.data.entity.MealPlanMealEntity
import com.treno.app.data.entity.ProfileEntity
import com.treno.app.data.entity.ShoppingItemEntity
import com.treno.app.data.model.TipoComida
import com.treno.app.data.nutrition.CATEGORIAS_COMPRA
import com.treno.app.data.nutrition.ComidaGuardada
import com.treno.app.data.nutrition.PlanGuardado
import com.treno.app.data.nutrition.Receta
import com.treno.app.data.nutrition.cocinasPlanDisponibles
import com.treno.app.data.nutrition.detectarCocina
import com.treno.app.data.nutrition.nutritionTargetFor
import com.treno.app.ui.theme.Amber
import com.treno.app.ui.theme.BrandGreen
import com.treno.app.ui.theme.Danger
import com.treno.app.ui.theme.TrenoBg
import com.treno.app.ui.theme.TrenoBorder
import com.treno.app.ui.theme.TrenoMuted
import com.treno.app.ui.theme.TrenoSurface
import com.treno.app.ui.theme.TrenoSurface2
import com.treno.app.ui.theme.TrenoText
import java.util.Locale
import kotlin.math.abs
import kotlinx.coroutines.launch

private val esLocalePlan = Locale.forLanguageTag("es-ES")

private fun kcalConSignoPlan(valor: Double): String =
    (if (valor > 0) "+" else if (valor < 0) "−" else "") + kcalEntera(abs(valor))

private fun racionesTexto(r: Double): String {
    val n = if (r % 1.0 == 0.0) r.toInt().toString() else String.format(esLocalePlan, "%.1f", r).removeSuffix(",0")
    return "$n ${if (r == 1.0) "ración" else "raciones"}"
}

/**
 * Pantalla completa «Plan y compras»:
 * - Plan: generar plan de 1 o 7 días (según objetivo, comidas/día, restricciones y comidas
 *   guardadas), cambiar una comida, añadirla al diario, ver su receta, regenerar o borrar.
 * - Guardadas: comidas frecuentes guardadas desde el diario; registrar en un toque o borrar.
 * - Compra: lista agrupada por categorías con casillas, generar desde el plan, quitar marcados
 *   o vaciar.
 */
@Composable
internal fun MealPlanDialog(
    profile: ProfileEntity?,
    recetas: List<Receta>,
    fechaHoy: Long,
    actions: PlanActions,
    onDismiss: () -> Unit,
    onOpenRecipe: (Long) -> Unit,
    onRefresh: () -> Unit,
) {
    val scope = rememberCoroutineScope()
    var tab by remember { mutableStateOf(0) }
    var cargando by remember { mutableStateOf(true) }
    var plan by remember { mutableStateOf<PlanGuardado?>(null) }
    var guardadas by remember { mutableStateOf<List<ComidaGuardada>>(emptyList()) }
    var compra by remember { mutableStateOf<List<ShoppingItemEntity>>(emptyList()) }
    var diaSel by remember { mutableStateOf(0) }
    var generando by remember { mutableStateOf(false) }
    var aviso by remember { mutableStateOf<String?>(null) }
    var cocinaSel by remember { mutableStateOf<String?>(null) }
    var antojo by remember { mutableStateOf("") }
    var confirmarReemplazo by remember { mutableStateOf<Pair<Int, String?>?>(null) }
    var undoIds by remember { mutableStateOf<List<Long>>(emptyList()) }
    val target = remember(profile) { nutritionTargetFor(profile) }
    val cocinas = remember(recetas) { cocinasPlanDisponibles(recetas) }

    suspend fun recargar() {
        plan = runCatching { actions.loadPlan() }.getOrNull()
        if (plan != null) cocinaSel = plan?.plan?.cocina
        guardadas = runCatching { actions.loadSavedMeals() }.getOrElse { emptyList() }
        compra = runCatching { actions.loadShopping() }.getOrElse { emptyList() }
        if (plan == null) diaSel = 0
    }

    LaunchedEffect(Unit) {
        cargando = true
        recargar()
        cargando = false
    }

    fun generarAhora(dias: Int, cocina: String?) {
        if (generando) return
        scope.launch {
            generando = true
            undoIds = emptyList()
            val cocinaLimpia = cocina?.takeIf { it.isNotBlank() }
            val nuevo = runCatching { actions.generatePlan(dias, profile, cocinaLimpia) }.getOrNull()
            plan = nuevo
            if (nuevo != null) {
                cocinaSel = nuevo.plan.cocina
                diaSel = 0
            }
            guardadas = runCatching { actions.loadSavedMeals() }.getOrElse { guardadas }
            generando = false
            tab = 0
            aviso = when {
                nuevo != null -> "Plan de $dias día${if (dias == 1) "" else "s"}" +
                    (nuevo.plan.cocina?.let { " · $it" } ?: "") + " generado."
                target == null -> "No se pudo generar. Completa tus datos corporales en Perfil."
                !cocinaLimpia.isNullOrBlank() ->
                    "No hay suficientes platos de cocina $cocinaLimpia que cuadren con tu objetivo. Prueba otra cocina o «Todas»."
                else -> "No se pudo generar el plan con tus restricciones y comidas guardadas."
            }
        }
    }

    fun solicitarGenerar(dias: Int, cocina: String? = cocinaSel) {
        undoIds = emptyList()
        if (plan != null) confirmarReemplazo = dias to cocina else generarAhora(dias, cocina)
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false),
    ) {
        Surface(modifier = Modifier.fillMaxSize(), color = TrenoBg) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .systemBarsPadding(),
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
                                .clickable(onClick = onDismiss),
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(
                                Icons.Rounded.Close,
                                contentDescription = "Cerrar plan y compras",
                                tint = TrenoText,
                                modifier = Modifier.size(18.dp),
                            )
                        }
                        Spacer(Modifier.width(10.dp))
                        Column {
                            Text(
                                "PLAN Y COMPRAS",
                                color = BrandGreen,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.SemiBold,
                                letterSpacing = 1.4.sp,
                            )
                            Text("Tu plan de comidas", color = TrenoText, fontSize = 21.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                    Spacer(Modifier.height(10.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        listOf("Plan", "Guardadas", "Compra").forEachIndexed { i, label ->
                            val selected = tab == i
                            val shape = RoundedCornerShape(999.dp)
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(shape)
                                    .background(if (selected) BrandGreen.copy(alpha = 0.20f) else TrenoSurface)
                                    .border(1.dp, if (selected) BrandGreen else TrenoBorder, shape)
                                    .clickable {
                                        tab = i
                                        aviso = null
                                    }
                                    .padding(vertical = 8.dp),
                                contentAlignment = Alignment.Center,
                            ) {
                                Text(
                                    label,
                                    color = if (selected) BrandGreen else TrenoMuted,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.SemiBold,
                                )
                            }
                        }
                    }
                    Spacer(Modifier.height(8.dp))
                    if (aviso != null || undoIds.isNotEmpty()) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            aviso?.let { texto ->
                                Text(
                                    texto,
                                    color = BrandGreen,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    lineHeight = 15.sp,
                                    modifier = Modifier.weight(1f),
                                )
                            }
                            if (undoIds.isNotEmpty()) {
                                TextButton(
                                    onClick = {
                                        val ids = undoIds
                                        undoIds = emptyList()
                                        scope.launch {
                                            runCatching { actions.removeMealItems(ids) }
                                            onRefresh()
                                            aviso = "Registro rápido deshecho."
                                        }
                                    },
                                    contentPadding = PaddingValues(horizontal = 6.dp, vertical = 0.dp),
                                ) {
                                    Text("Deshacer", color = Amber, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
                                }
                            }
                        }
                        Spacer(Modifier.height(4.dp))
                    }
                    if (cargando) {
                        Text("Cargando…", color = TrenoMuted, fontSize = 12.sp)
                    } else {
                        when (tab) {
                            0 -> PlanTab(
                                plan = plan,
                                recetas = recetas,
                                diaSel = diaSel,
                                onDia = { diaSel = it },
                                profile = profile,
                                targetKcal = target?.kcal,
                                targetProte = target?.proteinG,
                                targetCarb = target?.carbsG,
                                targetGras = target?.fatG,
                                targetFibra = target?.fiberG,
                                cocinaSel = cocinaSel,
                                onCocina = { cocina ->
                                    cocinaSel = cocina
                                    antojo = ""
                                },
                                antojo = antojo,
                                onAntojo = { antojo = it.take(120) },
                                onAntojoAplicar = {
                                    val detectada = detectarCocina(antojo)
                                    if (detectada == null) {
                                        aviso = "No reconocí una cocina en «${antojo.trim()}». Prueba con «comida mexicana», «italiana», «colombiana»… o elige una opción."
                                    } else {
                                        cocinaSel = detectada
                                        aviso = null
                                        solicitarGenerar(7, detectada)
                                    }
                                },
                                generando = generando,
                                onGenerar = { dias, cocina -> solicitarGenerar(dias, cocina) },
                                onBorrar = {
                                    scope.launch {
                                        runCatching { actions.deletePlan() }
                                        plan = null
                                        undoIds = emptyList()
                                        aviso = "Plan borrado."
                                    }
                                },
                                onCambiar = { meal ->
                                    scope.launch {
                                        val ok = runCatching { actions.swapMeal(meal.id, profile) }.getOrElse { false }
                                        if (ok) {
                                            plan = runCatching { actions.loadPlan() }.getOrNull()
                                            aviso = "Comida cambiada por otra alternativa."
                                        } else {
                                            aviso = "No hay otra alternativa disponible."
                                        }
                                    }
                                },
                                onAlDiario = { meal ->
                                    scope.launch {
                                        val id = runCatching { actions.addPlanMealToDiary(fechaHoy, meal.id) }.getOrElse { 0L }
                                        if (id > 0L) {
                                            undoIds = listOf(id)
                                            onRefresh()
                                            aviso = "«${meal.nombre}» añadido al diario de hoy (${meal.tipoComida.label.lowercase(esLocalePlan)})."
                                        } else {
                                            aviso = "No se pudo añadir al diario."
                                        }
                                    }
                                },
                                onRegistrarDia = { dia ->
                                    scope.launch {
                                        val ids = runCatching { actions.addPlanDayToDiary(fechaHoy, dia) }
                                            .getOrElse { emptyList() }
                                        if (ids.isNotEmpty()) {
                                            undoIds = ids
                                            onRefresh()
                                            aviso = "Se añadieron ${ids.size} comidas del día ${dia + 1} al diario de hoy."
                                        } else {
                                            aviso = "No se pudo registrar el día del plan."
                                        }
                                    }
                                },
                                onVerReceta = { meal -> meal.recetaId?.let { onOpenRecipe(it) } },
                            )
                            1 -> GuardadasTab(
                                guardadas = guardadas,
                                onRegistrar = { comida ->
                                    scope.launch {
                                        val n = runCatching { actions.registerSavedMeal(fechaHoy, comida.tipoComida, comida.id) }.getOrElse { 0 }
                                        if (n > 0) {
                                            undoIds = emptyList()
                                            onRefresh()
                                            aviso = "«${comida.nombre}» registrada en ${comida.tipoComida.label.lowercase(esLocalePlan)} de hoy."
                                        } else {
                                            aviso = "No se pudo registrar la comida guardada."
                                        }
                                    }
                                },
                                onEliminar = { comida ->
                                    scope.launch {
                                        runCatching { actions.deleteSavedMeal(comida.id) }
                                        guardadas = runCatching { actions.loadSavedMeals() }.getOrElse { guardadas }
                                        aviso = "Comida guardada eliminada."
                                    }
                                },
                            )
                            else -> CompraTab(
                                items = compra,
                                hayPlan = plan != null,
                                onGenerarDelPlan = {
                                    scope.launch {
                                        val n = runCatching { actions.generateShoppingFromPlan() }.getOrElse { 0 }
                                        compra = runCatching { actions.loadShopping() }.getOrElse { compra }
                                        aviso = if (n > 0) "Lista generada con $n producto${if (n == 1) "" else "s"}." else "El plan no tiene recetas con ingredientes."
                                    }
                                },
                                onToggle = { item, marcado ->
                                    scope.launch {
                                        runCatching { actions.toggleShopping(item.id, marcado) }
                                        compra = runCatching { actions.loadShopping() }.getOrElse { compra }
                                    }
                                },
                                onBorrar = { item ->
                                    scope.launch {
                                        runCatching { actions.deleteShopping(item.id) }
                                        compra = runCatching { actions.loadShopping() }.getOrElse { compra }
                                    }
                                },
                                onQuitarMarcados = {
                                    scope.launch {
                                        runCatching { actions.deleteCheckedShopping() }
                                        compra = runCatching { actions.loadShopping() }.getOrElse { compra }
                                        aviso = "Productos marcados eliminados."
                                    }
                                },
                                onVaciar = {
                                    scope.launch {
                                        runCatching { actions.clearShopping() }
                                        compra = emptyList()
                                        aviso = "Lista de la compra vaciada."
                                    }
                                },
                            )
                        }
                    }
                }
            }
        }
    }

    confirmarReemplazo?.let { (dias, cocina) ->
        AlertDialog(
            onDismissRequest = { confirmarReemplazo = null },
            containerColor = TrenoSurface,
            title = { Text("Ya tienes un plan guardado", color = TrenoText, fontWeight = FontWeight.Bold) },
            text = {
                Text(
                    "Puedes conservar tu plan actual y registrarlo en el diario de hoy, o crear uno nuevo" +
                        (cocina?.takeIf { it.isNotBlank() }?.let { " de cocina $it" } ?: "") +
                        ". El plan actual solo se sustituirá si creas uno nuevo.",
                    color = TrenoMuted,
                    fontSize = 12.sp,
                    lineHeight = 17.sp,
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        confirmarReemplazo = null
                        generarAhora(dias, cocina)
                    },
                ) {
                    Text("Crear plan nuevo", color = BrandGreen, fontWeight = FontWeight.SemiBold)
                }
            },
            dismissButton = {
                TextButton(
                    onClick = {
                        confirmarReemplazo = null
                        aviso = "Se conservó tu plan actual. Puedes registrarlo en el diario con «Registrar todo el día»."
                    },
                ) {
                    Text("Conservar actual", color = TrenoMuted)
                }
            },
        )
    }
}

@Composable
private fun PlanTab(
    plan: PlanGuardado?,
    recetas: List<Receta>,
    diaSel: Int,
    onDia: (Int) -> Unit,
    profile: ProfileEntity?,
    targetKcal: Int?,
    targetProte: Int?,
    targetCarb: Int?,
    targetGras: Int?,
    targetFibra: Int?,
    cocinaSel: String?,
    onCocina: (String?) -> Unit,
    antojo: String,
    onAntojo: (String) -> Unit,
    onAntojoAplicar: () -> Unit,
    generando: Boolean,
    onGenerar: (Int, String?) -> Unit,
    onBorrar: () -> Unit,
    onCambiar: (MealPlanMealEntity) -> Unit,
    onAlDiario: (MealPlanMealEntity) -> Unit,
    onRegistrarDia: (Int) -> Unit,
    onVerReceta: (MealPlanMealEntity) -> Unit,
) {
    val shape = RoundedCornerShape(16.dp)
    val cocinas = remember(recetas) { cocinasPlanDisponibles(recetas) }
    var mostrarGenerador by remember(plan?.plan?.id) { mutableStateOf(false) }
    if (plan == null) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState()),
        ) {
            Spacer(Modifier.height(8.dp))
            PlanGeneratorCard(
                profile = profile,
                targetKcal = targetKcal,
                targetProte = targetProte,
                targetCarb = targetCarb,
                targetGras = targetGras,
                targetFibra = targetFibra,
                cocinas = cocinas,
                cocinaSel = cocinaSel,
                onCocina = onCocina,
                antojo = antojo,
                onAntojo = onAntojo,
                onAntojoAplicar = onAntojoAplicar,
                generando = generando,
                onGenerar = onGenerar,
                modifier = Modifier.fillMaxWidth(),
            )
            Spacer(Modifier.height(16.dp))
        }
        return
    }

    val dias = plan.plan.dias.coerceAtLeast(1)
    val dia = diaSel.coerceIn(0, dias - 1)
    val comidas = plan.comidasDelDia(dia)
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState()),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text(
                    plan.plan.nombre.ifBlank { if (plan.plan.dias == 1) "Plan de 1 día" else "Plan de 7 días" },
                    color = TrenoText,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold,
                )
                Text(
                    "Objetivo diario: ${kcalEntera(plan.plan.objetivoKcal.toDouble())} kcal · P ${plan.plan.objetivoProteG} g · C ${plan.plan.objetivoCarbG} g · G ${plan.plan.objetivoGrasG} g",
                    color = TrenoMuted,
                    fontSize = 9.sp,
                    lineHeight = 13.sp,
                )
            }
            TextButton(
                onClick = onBorrar,
                contentPadding = PaddingValues(horizontal = 6.dp, vertical = 0.dp),
            ) {
                Text("Borrar", color = Danger, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
            }
        }
        Spacer(Modifier.height(2.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            val chipShape = RoundedCornerShape(999.dp)
            Box(
                modifier = Modifier
                    .clip(chipShape)
                    .background(BrandGreen.copy(alpha = 0.14f))
                    .padding(horizontal = 8.dp, vertical = 3.dp),
            ) {
                Text(
                    "Cocina: ${plan.plan.cocina ?: "Todas"}",
                    color = BrandGreen,
                    fontSize = 9.sp,
                    fontWeight = FontWeight.SemiBold,
                )
            }
            Spacer(Modifier.weight(1f))
            TextButton(
                onClick = { mostrarGenerador = !mostrarGenerador },
                contentPadding = PaddingValues(horizontal = 6.dp, vertical = 0.dp),
            ) {
                Text(
                    if (mostrarGenerador) "Ocultar opciones" else "Otro plan",
                    color = BrandGreen,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.SemiBold,
                )
            }
            TextButton(
                onClick = { onGenerar(plan.plan.dias, plan.plan.cocina) },
                enabled = !generando,
                contentPadding = PaddingValues(horizontal = 6.dp, vertical = 0.dp),
            ) {
                Text(
                    if (generando) "…" else "Regenerar",
                    color = BrandGreen,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.SemiBold,
                )
            }
        }
        if (mostrarGenerador) {
            Spacer(Modifier.height(6.dp))
            PlanGeneratorCard(
                profile = profile,
                targetKcal = targetKcal,
                targetProte = targetProte,
                targetCarb = targetCarb,
                targetGras = targetGras,
                targetFibra = targetFibra,
                cocinas = cocinas,
                cocinaSel = cocinaSel,
                onCocina = onCocina,
                antojo = antojo,
                onAntojo = onAntojo,
                onAntojoAplicar = onAntojoAplicar,
                generando = generando,
                onGenerar = onGenerar,
                modifier = Modifier.fillMaxWidth(),
                compact = true,
            )
        }
        Spacer(Modifier.height(8.dp))
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            for (d in 0 until dias) {
                val selected = d == dia
                val s = RoundedCornerShape(999.dp)
                Box(
                    modifier = Modifier
                        .clip(s)
                        .background(if (selected) BrandGreen.copy(alpha = 0.20f) else TrenoSurface)
                        .border(1.dp, if (selected) BrandGreen else TrenoBorder, s)
                        .clickable { onDia(d) }
                        .padding(horizontal = 13.dp, vertical = 6.dp),
                ) {
                    Text(
                        "Día ${d + 1}",
                        color = if (selected) BrandGreen else TrenoMuted,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.SemiBold,
                    )
                }
            }
        }
        Spacer(Modifier.height(8.dp))

        val totales = plan.totalesDelDia(dia)
        val diffKcal = totales.kcal - plan.plan.objetivoKcal
        val enObjetivo = abs(diffKcal) <= plan.plan.objetivoKcal * 0.07
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(14.dp))
                .background(TrenoSurface)
                .border(1.dp, TrenoBorder, RoundedCornerShape(14.dp))
                .padding(horizontal = 12.dp, vertical = 10.dp),
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text("TOTAL DEL DÍA", color = TrenoMuted, fontSize = 9.sp, fontWeight = FontWeight.SemiBold, letterSpacing = 1.sp)
                    Text("${kcalEntera(totales.kcal)} kcal", color = TrenoText, fontSize = 18.sp, fontWeight = FontWeight.Bold)
                }
                Column(horizontalAlignment = Alignment.End) {
                    Text(
                        "${kcalConSignoPlan(diffKcal)} kcal",
                        color = if (enObjetivo) BrandGreen else Amber,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                    )
                    Text("frente al objetivo", color = TrenoMuted, fontSize = 9.sp)
                }
            }
            Spacer(Modifier.height(3.dp))
            Text(
                "Proteína ${foodNumber(totales.proteG)} / ${plan.plan.objetivoProteG} g · Carbos ${foodNumber(totales.carbG)} / ${plan.plan.objetivoCarbG} g · " +
                    "Grasa ${foodNumber(totales.grasG)} / ${plan.plan.objetivoGrasG} g · Fibra ${foodNumber(totales.fibraG)} g",
                color = TrenoMuted,
                fontSize = 9.sp,
                lineHeight = 13.sp,
            )
        }
        Spacer(Modifier.height(10.dp))

        val dayShape = RoundedCornerShape(14.dp)
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(dayShape)
                .background(if (comidas.isNotEmpty()) BrandGreen else TrenoSurface2)
                .clickable(enabled = comidas.isNotEmpty() && !generando) { onRegistrarDia(dia) }
                .padding(horizontal = 12.dp, vertical = 10.dp),
        ) {
            Text(
                "Registrar todo el día ${dia + 1} en el diario de hoy",
                color = if (comidas.isNotEmpty()) Color(0xFF182108) else TrenoMuted,
                fontSize = 13.sp,
                fontWeight = FontWeight.SemiBold,
            )
            Text(
                if (comidas.isNotEmpty()) {
                    "Se añadirán ${comidas.size} comida${if (comidas.size == 1) "" else "s"} a lo consumido hoy."
                } else {
                    "Este día no tiene comidas."
                },
                color = if (comidas.isNotEmpty()) Color(0xFF182108).copy(alpha = 0.75f) else TrenoMuted,
                fontSize = 10.sp,
            )
        }
        Spacer(Modifier.height(10.dp))
        Text(
            "Toca un plato para añadirlo a hoy al instante.",
            color = TrenoMuted,
            fontSize = 10.sp,
            lineHeight = 14.sp,
        )
        Spacer(Modifier.height(6.dp))

        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            comidas.forEach { meal ->
                PlanMealCard(
                    meal = meal,
                    onCambiar = { onCambiar(meal) },
                    onAlDiario = { onAlDiario(meal) },
                    onVerReceta = { onVerReceta(meal) },
                )
            }
        }
        Spacer(Modifier.height(28.dp))
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun PlanGeneratorCard(
    profile: ProfileEntity?,
    targetKcal: Int?,
    targetProte: Int?,
    targetCarb: Int?,
    targetGras: Int?,
    targetFibra: Int?,
    cocinas: List<String>,
    cocinaSel: String?,
    onCocina: (String?) -> Unit,
    antojo: String,
    onAntojo: (String) -> Unit,
    onAntojoAplicar: () -> Unit,
    generando: Boolean,
    onGenerar: (Int, String?) -> Unit,
    modifier: Modifier = Modifier,
    compact: Boolean = false,
) {
    val shape = RoundedCornerShape(16.dp)
    Column(
        modifier = modifier
            .clip(shape)
            .background(TrenoSurface)
            .border(1.dp, TrenoBorder, shape)
            .padding(14.dp),
    ) {
        Text(
            if (compact) "Cambia de cocina o pide un antojo" else "Genera tu plan de comidas",
            color = TrenoText,
            fontSize = 15.sp,
            fontWeight = FontWeight.Bold,
        )
        Spacer(Modifier.height(4.dp))
        Text(
            if (targetKcal != null) {
                "Ajustado a tu objetivo (${kcalEntera(targetKcal.toDouble())} kcal · P $targetProte g · C $targetCarb g · G $targetGras g · Fibra $targetFibra g), " +
                    "a tus ${profile?.comidasPorDia ?: 3} comidas al día y a tus preferencias."
            } else {
                "Completa tus datos corporales en Perfil para calcular tu objetivo y generar el plan."
            },
            color = TrenoMuted,
            fontSize = 11.sp,
            lineHeight = 15.sp,
        )
        Spacer(Modifier.height(10.dp))
        Text(
            "COCINA O GASTRONOMÍA",
            color = TrenoMuted,
            fontSize = 9.sp,
            fontWeight = FontWeight.SemiBold,
            letterSpacing = 1.sp,
        )
        Spacer(Modifier.height(5.dp))
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            val opciones: List<Pair<String?, String>> = listOf(null to "Todas") + cocinas.map { it to it }
            opciones.forEach { (valor, label) ->
                val selected = cocinaSel == valor
                val chipShape = RoundedCornerShape(999.dp)
                Box(
                    modifier = Modifier
                        .clip(chipShape)
                        .background(if (selected) BrandGreen.copy(alpha = 0.20f) else TrenoSurface2)
                        .border(1.dp, if (selected) BrandGreen else TrenoBorder, chipShape)
                        .clickable(enabled = !generando) { onCocina(valor) }
                        .padding(horizontal = 10.dp, vertical = 5.dp),
                ) {
                    Text(
                        label,
                        color = if (selected) BrandGreen else TrenoMuted,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.SemiBold,
                    )
                }
            }
        }
        Spacer(Modifier.height(10.dp))
        OutlinedTextField(
            value = antojo,
            onValueChange = onAntojo,
            placeholder = { Text("Ej. hoy quiero comida mexicana", fontSize = 12.sp) },
            singleLine = true,
            enabled = !generando,
            modifier = Modifier.fillMaxWidth(),
        )
        Spacer(Modifier.height(6.dp))
        val antojoShape = RoundedCornerShape(13.dp)
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(antojoShape)
                .background(
                    if (antojo.isNotBlank() && !generando) BrandGreen.copy(alpha = 0.20f) else TrenoSurface2,
                )
                .border(
                    1.dp,
                    if (antojo.isNotBlank() && !generando) BrandGreen else TrenoBorder,
                    antojoShape,
                )
                .clickable(enabled = antojo.isNotBlank() && !generando, onClick = onAntojoAplicar)
                .padding(vertical = 11.dp),
            contentAlignment = Alignment.Center,
        ) {
            Text(
                if (generando) "Generando…" else "Plan con antojo (7 días)",
                color = if (antojo.isNotBlank() && !generando) BrandGreen else TrenoMuted,
                fontSize = 12.sp,
                fontWeight = FontWeight.SemiBold,
            )
        }
        Spacer(Modifier.height(10.dp))
        Text(
            "O elige duración con ${cocinaSel ?: "cualquier cocina"}:",
            color = TrenoMuted,
            fontSize = 10.sp,
        )
        Spacer(Modifier.height(6.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            val b1 = RoundedCornerShape(13.dp)
            Box(
                modifier = Modifier
                    .weight(1f)
                    .clip(b1)
                    .background(TrenoSurface2)
                    .border(1.dp, BrandGreen.copy(alpha = 0.55f), b1)
                    .clickable(enabled = targetKcal != null && !generando) { onGenerar(1, cocinaSel) }
                    .padding(vertical = 12.dp),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    "Plan de 1 día",
                    color = if (targetKcal != null && !generando) BrandGreen else TrenoMuted,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold,
                )
            }
            val b2 = RoundedCornerShape(13.dp)
            Box(
                modifier = Modifier
                    .weight(1f)
                    .clip(b2)
                    .background(if (targetKcal != null && !generando) BrandGreen else TrenoSurface2)
                    .clickable(enabled = targetKcal != null && !generando) { onGenerar(7, cocinaSel) }
                    .padding(vertical = 12.dp),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    if (generando) "Generando…" else "Plan de 7 días",
                    color = if (targetKcal != null && !generando) Color(0xFF182108) else TrenoMuted,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold,
                )
            }
        }
        Spacer(Modifier.height(8.dp))
        Text(
            "Usa recetas de la cocina elegida que respeten tus restricciones y alimentos evitados. Puedes cambiar cualquier comida y añadirla al diario.",
            color = TrenoMuted,
            fontSize = 10.sp,
            lineHeight = 14.sp,
        )
    }
}

@Composable
private fun PlanMealCard(
    meal: MealPlanMealEntity,
    onCambiar: () -> Unit,
    onAlDiario: () -> Unit,
    onVerReceta: () -> Unit,
) {
    val shape = RoundedCornerShape(16.dp)
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(shape)
            .background(TrenoSurface)
            .border(1.dp, TrenoBorder, shape)
            .clickable(onClick = onAlDiario)
            .padding(10.dp),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            FoodImage(
                res = if (meal.imagen.startsWith("food_")) imagenDeClave(meal.imagen) else imagenAlimento(meal.nombre),
                contentDescription = meal.nombre,
                size = 56.dp,
                corner = 12.dp,
            )
            Spacer(Modifier.width(10.dp))
            Column(Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    val chip = RoundedCornerShape(999.dp)
                    Box(
                        modifier = Modifier
                            .clip(chip)
                            .background(BrandGreen.copy(alpha = 0.14f))
                            .padding(horizontal = 7.dp, vertical = 2.dp),
                    ) {
                        Text(
                            meal.etiqueta.ifBlank { meal.tipoComida.label },
                            color = BrandGreen,
                            fontSize = 8.sp,
                            fontWeight = FontWeight.SemiBold,
                            maxLines = 1,
                        )
                    }
                    Spacer(Modifier.width(6.dp))
                    Text(racionesTexto(meal.raciones), color = TrenoMuted, fontSize = 9.sp, maxLines = 1)
                    if (meal.savedMealId != null) {
                        Text(" · Guardada", color = Amber, fontSize = 9.sp, maxLines = 1)
                    }
                }
                Spacer(Modifier.height(2.dp))
                Text(
                    meal.nombre,
                    color = TrenoText,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    "${kcalEntera(meal.kcal)} kcal · P ${foodNumber(meal.proteG)} g · C ${foodNumber(meal.carbG)} g · " +
                        "G ${foodNumber(meal.grasG)} g · Fibra ${foodNumber(meal.fibraG)} g",
                    color = TrenoMuted,
                    fontSize = 10.sp,
                    lineHeight = 14.sp,
                )
            }
        }
        Row(verticalAlignment = Alignment.CenterVertically) {
            TextButton(onClick = onCambiar, contentPadding = PaddingValues(horizontal = 6.dp, vertical = 0.dp)) {
                Text("Cambiar", color = TrenoMuted, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
            }
            TextButton(onClick = onAlDiario, contentPadding = PaddingValues(horizontal = 6.dp, vertical = 0.dp)) {
                Text("＋ Añadir hoy", color = BrandGreen, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
            }
            Spacer(Modifier.weight(1f))
            if (meal.recetaId != null) {
                TextButton(onClick = onVerReceta, contentPadding = PaddingValues(horizontal = 6.dp, vertical = 0.dp)) {
                    Text("Ver receta ›", color = BrandGreen, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
                }
            }
        }
    }
}

@Composable
private fun GuardadasTab(
    guardadas: List<ComidaGuardada>,
    onRegistrar: (ComidaGuardada) -> Unit,
    onEliminar: (ComidaGuardada) -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState()),
    ) {
        if (guardadas.isEmpty()) {
            val shape = RoundedCornerShape(16.dp)
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(shape)
                    .background(TrenoSurface)
                    .border(1.dp, TrenoBorder, shape)
                    .padding(16.dp),
            ) {
                Text("Aún no tienes comidas guardadas", color = TrenoText, fontSize = 15.sp, fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(4.dp))
                Text(
                    "En el diario, toca el marcador de una comida (desayuno, almuerzo…) para guardarla como frecuente y registrarla después en un toque. También se usan como opciones al generar tu plan.",
                    color = TrenoMuted,
                    fontSize = 11.sp,
                    lineHeight = 15.sp,
                )
            }
        } else {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                guardadas.forEach { comida ->
                    val shape = RoundedCornerShape(16.dp)
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(shape)
                            .background(TrenoSurface)
                            .border(1.dp, TrenoBorder, shape)
                            .padding(12.dp),
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            val chip = RoundedCornerShape(999.dp)
                            Box(
                                modifier = Modifier
                                    .clip(chip)
                                    .background(BrandGreen.copy(alpha = 0.14f))
                                    .padding(horizontal = 7.dp, vertical = 2.dp),
                            ) {
                                Text(comida.tipoComida.label, color = BrandGreen, fontSize = 8.sp, fontWeight = FontWeight.SemiBold)
                            }
                            Spacer(Modifier.width(6.dp))
                            Text(
                                "${comida.items.size} alimento${if (comida.items.size == 1) "" else "s"}",
                                color = TrenoMuted,
                                fontSize = 9.sp,
                            )
                        }
                        Spacer(Modifier.height(3.dp))
                        Text(comida.nombre, color = TrenoText, fontSize = 15.sp, fontWeight = FontWeight.SemiBold)
                        Text(
                            "${kcalEntera(comida.kcal)} kcal · P ${foodNumber(comida.proteG)} g · C ${foodNumber(comida.carbG)} g · " +
                                "G ${foodNumber(comida.grasG)} g · Fibra ${foodNumber(comida.fibraG)} g",
                            color = TrenoMuted,
                            fontSize = 10.sp,
                            lineHeight = 14.sp,
                        )
                        if (comida.items.isNotEmpty()) {
                            Spacer(Modifier.height(2.dp))
                            Text(
                                comida.items.joinToString(", ") { it.nombre },
                                color = TrenoMuted,
                                fontSize = 10.sp,
                                lineHeight = 14.sp,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            TextButton(
                                onClick = { onRegistrar(comida) },
                                contentPadding = PaddingValues(horizontal = 6.dp, vertical = 0.dp),
                            ) {
                                Text("Registrar hoy", color = BrandGreen, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
                            }
                            Spacer(Modifier.weight(1f))
                            TextButton(
                                onClick = { onEliminar(comida) },
                                contentPadding = PaddingValues(horizontal = 6.dp, vertical = 0.dp),
                            ) {
                                Text("Eliminar", color = Danger, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
                            }
                        }
                    }
                }
            }
        }
        Spacer(Modifier.height(24.dp))
    }
}

@Composable
private fun CompraTab(
    items: List<ShoppingItemEntity>,
    hayPlan: Boolean,
    onGenerarDelPlan: () -> Unit,
    onToggle: (ShoppingItemEntity, Boolean) -> Unit,
    onBorrar: (ShoppingItemEntity) -> Unit,
    onQuitarMarcados: () -> Unit,
    onVaciar: () -> Unit,
) {
    val marcados = items.count { it.marcado }
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState()),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            val genShape = RoundedCornerShape(11.dp)
            Box(
                modifier = Modifier
                    .weight(1.3f)
                    .clip(genShape)
                    .background(if (hayPlan) BrandGreen else TrenoSurface2)
                    .clickable(enabled = hayPlan, onClick = onGenerarDelPlan)
                    .padding(vertical = 10.dp, horizontal = 6.dp),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    "Generar del plan",
                    color = if (hayPlan) Color(0xFF182108) else TrenoMuted,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1,
                )
            }
            val marcShape = RoundedCornerShape(11.dp)
            Box(
                modifier = Modifier
                    .weight(1.1f)
                    .clip(marcShape)
                    .background(TrenoSurface2)
                    .border(1.dp, TrenoBorder, marcShape)
                    .clickable(enabled = marcados > 0, onClick = onQuitarMarcados)
                    .padding(vertical = 10.dp, horizontal = 4.dp),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    if (marcados > 0) "Quitar ($marcados)" else "Quitar marcados",
                    color = if (marcados > 0) TrenoText else TrenoMuted,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1,
                )
            }
            val vacShape = RoundedCornerShape(11.dp)
            Box(
                modifier = Modifier
                    .clip(vacShape)
                    .background(TrenoSurface2)
                    .border(1.dp, TrenoBorder, vacShape)
                    .clickable(enabled = items.isNotEmpty(), onClick = onVaciar)
                    .padding(vertical = 10.dp, horizontal = 10.dp),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    "Vaciar",
                    color = if (items.isNotEmpty()) Danger else TrenoMuted,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.SemiBold,
                )
            }
        }
        Spacer(Modifier.height(10.dp))
        if (items.isEmpty()) {
            val shape = RoundedCornerShape(16.dp)
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(shape)
                    .background(TrenoSurface)
                    .border(1.dp, TrenoBorder, shape)
                    .padding(16.dp),
            ) {
                Text("Lista de la compra vacía", color = TrenoText, fontSize = 15.sp, fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(4.dp))
                Text(
                    "Genera la compra desde tu plan o añade los ingredientes de una receta con el botón «Añadir ingredientes a la compra» dentro del recetario.",
                    color = TrenoMuted,
                    fontSize = 11.sp,
                    lineHeight = 15.sp,
                )
            }
        } else {
            val categorias = CATEGORIAS_COMPRA + items.map { it.categoria }.filter { it !in CATEGORIAS_COMPRA }.distinct()
            categorias.forEach { categoria ->
                val delGrupo = items.filter { it.categoria == categoria }
                if (delGrupo.isNotEmpty()) {
                    Text(
                        categoria.uppercase(esLocalePlan),
                        color = BrandGreen,
                        fontSize = 9.sp,
                        fontWeight = FontWeight.SemiBold,
                        letterSpacing = 1.1.sp,
                    )
                    Spacer(Modifier.height(5.dp))
                    Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
                        delGrupo.forEach { item ->
                            val rowShape = RoundedCornerShape(12.dp)
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(rowShape)
                                    .background(TrenoSurface)
                                    .border(1.dp, TrenoBorder, rowShape)
                                    .clickable { onToggle(item, !item.marcado) }
                                    .padding(start = 10.dp, end = 2.dp, top = 6.dp, bottom = 6.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                val boxShape = RoundedCornerShape(5.dp)
                                Box(
                                    modifier = Modifier
                                        .size(20.dp)
                                        .clip(boxShape)
                                        .background(if (item.marcado) BrandGreen else TrenoSurface2)
                                        .border(1.dp, if (item.marcado) BrandGreen else TrenoBorder, boxShape),
                                    contentAlignment = Alignment.Center,
                                ) {
                                    if (item.marcado) {
                                        Text("✓", color = Color(0xFF182108), fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                    }
                                }
                                Spacer(Modifier.width(9.dp))
                                Column(Modifier.weight(1f)) {
                                    Text(
                                        item.nombre,
                                        color = if (item.marcado) TrenoMuted else TrenoText,
                                        fontSize = 13.sp,
                                        fontWeight = FontWeight.Medium,
                                        textDecoration = if (item.marcado) TextDecoration.LineThrough else TextDecoration.None,
                                    )
                                    if (item.cantidadTexto.isNotBlank()) {
                                        Text(item.cantidadTexto, color = TrenoMuted, fontSize = 10.sp)
                                    }
                                }
                                Box(
                                    modifier = Modifier
                                        .size(36.dp)
                                        .clip(RoundedCornerShape(10.dp))
                                        .clickable { onBorrar(item) },
                                    contentAlignment = Alignment.Center,
                                ) {
                                    Icon(
                                        Icons.Rounded.Delete,
                                        contentDescription = "Eliminar ${item.nombre}",
                                        tint = TrenoMuted,
                                        modifier = Modifier.size(16.dp),
                                    )
                                }
                            }
                        }
                    }
                    Spacer(Modifier.height(10.dp))
                }
            }
        }
        Spacer(Modifier.height(24.dp))
    }
}

/** Diálogo para guardar una comida del diario como comida frecuente («mi desayuno habitual»). */
@Composable
internal fun SaveMealDialog(
    tipoComida: TipoComida,
    nombreInicial: String,
    onDismiss: () -> Unit,
    onSave: (String) -> Unit,
) {
    var nombre by remember(tipoComida, nombreInicial) { mutableStateOf(nombreInicial) }
    val valido = nombre.trim().isNotEmpty()
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = TrenoSurface,
        title = {
            Column {
                Text("Guardar comida frecuente", color = TrenoText, fontWeight = FontWeight.Bold)
                Text(tipoComida.label, color = TrenoMuted, fontSize = 11.sp)
            }
        },
        text = {
            Column {
                Text(
                    "Se guardarán los alimentos de esta comida para registrarla en un toque cuando quieras.",
                    color = TrenoMuted,
                    fontSize = 11.sp,
                    lineHeight = 15.sp,
                )
                Spacer(Modifier.height(8.dp))
                OutlinedTextField(
                    value = nombre,
                    onValueChange = { nombre = it.take(60) },
                    label = { Text("Nombre") },
                    placeholder = { Text("Ej. Mi desayuno habitual") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                )
            }
        },
        confirmButton = {
            TextButton(onClick = { if (valido) onSave(nombre.trim()) }, enabled = valido) {
                Text("Guardar", color = if (valido) BrandGreen else TrenoMuted, fontWeight = FontWeight.SemiBold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancelar", color = TrenoMuted)
            }
        },
    )
}
