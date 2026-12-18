package com.treno.app.ui.screen

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.treno.app.data.entity.ExerciseEntity
import com.treno.app.data.entity.TypeExerciseEntity
import com.treno.app.data.library.filterExercises
import com.treno.app.data.library.selectedExercisesForType
import com.treno.app.data.library.sortLibraryForType
import com.treno.app.data.library.validateExerciseName
import com.treno.app.data.model.AvailableUnits
import com.treno.app.data.model.Equipment
import com.treno.app.data.model.ExerciseDraft
import com.treno.app.data.model.ExerciseSaveResult
import com.treno.app.data.model.TipoRegistro
import com.treno.app.data.model.WorkoutType
import com.treno.app.data.model.defaultTipoRegistro
import com.treno.app.data.seed.ExerciseImages
import com.treno.app.ui.components.ExerciseThumb
import com.treno.app.ui.theme.BrandGreen
import com.treno.app.ui.theme.Danger
import com.treno.app.ui.theme.TrenoBg
import com.treno.app.ui.theme.TrenoBorder
import com.treno.app.ui.theme.TrenoMuted
import com.treno.app.ui.theme.TrenoSurface
import com.treno.app.ui.theme.TrenoText
import com.treno.app.ui.theme.workoutColor
import java.util.Locale

private enum class ExerciseTab(val label: String) {
    POR_TIPO("Por tipo"),
    BIBLIOTECA("Biblioteca"),
}

private val TIPOS_ENTRENAMIENTO: List<WorkoutType> =
    WorkoutType.entries.filter { it != WorkoutType.DESCANSO }

@Composable
fun ExercisesScreen(
    exercises: List<ExerciseEntity>,
    typeExercises: List<TypeExerciseEntity>,
    onBack: () -> Unit,
    onAddExercise: (ExerciseDraft) -> Unit,
    onDeleteExercise: (Long) -> Unit,
    onToggleTypeExercise: (WorkoutType, Long) -> Unit,
    modifier: Modifier = Modifier,
) {
    var tab by remember { mutableStateOf(ExerciseTab.POR_TIPO) }
    var tipoSeleccionado by remember { mutableStateOf(WorkoutType.PECHO) }
    var query by remember { mutableStateOf("") }
    var filtroTipo by remember { mutableStateOf<WorkoutType?>(null) }
    var filtroEquipo by remember { mutableStateOf<Equipment?>(null) }
    var detalle by remember { mutableStateOf<ExerciseEntity?>(null) }
    var pickerTipo by remember { mutableStateOf<WorkoutType?>(null) }
    var mostrarNuevo by remember { mutableStateOf(false) }
    var eliminar by remember { mutableStateOf<ExerciseEntity?>(null) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(TrenoBg)
    ) {
        Column(Modifier.padding(horizontal = 20.dp).padding(top = 12.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = onBack) {
                    Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Volver", tint = TrenoText)
                }
                Column {
                    Text(
                        "EJERCICIOS",
                        color = BrandGreen,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.SemiBold,
                        letterSpacing = 1.6.sp,
                    )
                    Text("Biblioteca y rutinas", color = TrenoText, fontSize = 24.sp, fontWeight = FontWeight.Bold)
                }
            }
            Spacer(Modifier.height(8.dp))
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .background(TrenoSurface)
                    .padding(4.dp),
                horizontalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                ExerciseTab.entries.forEach { option ->
                    val selected = option == tab
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(11.dp))
                            .background(if (selected) BrandGreen else Color.Transparent)
                            .clickable { tab = option }
                            .padding(vertical = 10.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(
                            text = option.label,
                            color = if (selected) Color(0xFF182108) else TrenoMuted,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.SemiBold,
                        )
                    }
                }
            }
        }

        when (tab) {
            ExerciseTab.POR_TIPO -> TypeExercisesTab(
                exercises = exercises,
                typeExercises = typeExercises,
                tipoSeleccionado = tipoSeleccionado,
                onSelectTipo = { tipoSeleccionado = it },
                onOpenDetail = { detalle = it },
                onRemove = { ex -> onToggleTypeExercise(tipoSeleccionado, ex.id) },
                onAdd = { pickerTipo = tipoSeleccionado },
            )

            ExerciseTab.BIBLIOTECA -> LibraryTab(
                exercises = exercises,
                query = query,
                onQueryChange = { query = it },
                filtroTipo = filtroTipo,
                onFiltroTipoChange = { filtroTipo = it },
                filtroEquipo = filtroEquipo,
                onFiltroEquipoChange = { filtroEquipo = it },
                onOpenDetail = { detalle = it },
                onNew = { mostrarNuevo = true },
            )
        }
    }

    pickerTipo?.let { tipo ->
        TypeExercisePickerDialog(
            tipo = tipo,
            exercises = exercises,
            seleccionados = typeExercises.filter { it.tipo == tipo }.map { it.exerciseId }.toSet(),
            onToggle = { exerciseId -> onToggleTypeExercise(tipo, exerciseId) },
            onDismiss = { pickerTipo = null },
        )
    }

    detalle?.let { ex ->
        ExerciseDetailDialog(
            exercise = ex,
            onDismiss = { detalle = null },
            onDeleteRequest = {
                detalle = null
                eliminar = ex
            },
        )
    }

    if (mostrarNuevo) {
        AddExerciseDialog(
            existingNames = exercises.map { it.nombre },
            initialTipo = filtroTipo ?: tipoSeleccionado,
            onDismiss = { mostrarNuevo = false },
            onSave = onAddExercise,
        )
    }

    eliminar?.let { ex ->
        ConfirmDeleteDialog(
            exercise = ex,
            onDismiss = { eliminar = null },
            onConfirm = {
                onDeleteExercise(ex.id)
                eliminar = null
            },
        )
    }
}

@Composable
private fun TypeExercisesTab(
    exercises: List<ExerciseEntity>,
    typeExercises: List<TypeExerciseEntity>,
    tipoSeleccionado: WorkoutType,
    onSelectTipo: (WorkoutType) -> Unit,
    onOpenDetail: (ExerciseEntity) -> Unit,
    onRemove: (ExerciseEntity) -> Unit,
    onAdd: () -> Unit,
) {
    val pares = remember(typeExercises) { typeExercises.map { it.tipo to it.exerciseId } }
    val seleccionados = remember(exercises, pares, tipoSeleccionado) {
        selectedExercisesForType(exercises, pares, tipoSeleccionado)
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 16.dp, bottom = 28.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        item {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(TIPOS_ENTRENAMIENTO, key = { it.name }) { tipo ->
                    val selected = tipo == tipoSeleccionado
                    val color = workoutColor(tipo)
                    Row(
                        modifier = Modifier
                            .clip(RoundedCornerShape(999.dp))
                            .background(if (selected) color.copy(alpha = 0.18f) else TrenoSurface)
                            .border(1.dp, if (selected) color else TrenoBorder, RoundedCornerShape(999.dp))
                            .clickable { onSelectTipo(tipo) }
                            .padding(horizontal = 13.dp, vertical = 9.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Box(
                            modifier = Modifier
                                .size(7.dp)
                                .clip(CircleShape)
                                .background(color),
                        )
                        Spacer(Modifier.width(7.dp))
                        Text(
                            text = tipo.label,
                            color = if (selected) TrenoText else TrenoMuted,
                            fontSize = 13.sp,
                            fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal,
                        )
                    }
                }
            }
        }

        item {
            Column {
                Text(
                    "HABITUALES · ${tipoSeleccionado.label.uppercase(Locale.forLanguageTag("es-ES"))}",
                    color = TrenoMuted,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.SemiBold,
                    letterSpacing = 1.2.sp,
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    "Elige de tu biblioteca los ejercicios que sueles hacer para ${tipoSeleccionado.label.lowercase(Locale.forLanguageTag("es-ES"))}. Se usarán para preparar tus sesiones.",
                    color = TrenoMuted,
                    fontSize = 12.sp,
                    lineHeight = 17.sp,
                )
            }
        }

        if (seleccionados.isEmpty()) {
            item {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .background(TrenoSurface)
                        .border(1.dp, TrenoBorder, RoundedCornerShape(16.dp))
                        .padding(16.dp),
                ) {
                    Text(
                        "Aún no has elegido ejercicios para ${tipoSeleccionado.label}.",
                        color = TrenoText,
                        fontWeight = FontWeight.SemiBold,
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(
                        "Añade los que sueles hacer y aparecerán aquí guardados para la próxima vez.",
                        color = TrenoMuted,
                        fontSize = 12.sp,
                        lineHeight = 17.sp,
                    )
                }
            }
        } else {
            items(seleccionados, key = { it.id }) { ex ->
                SelectedExerciseRow(
                    exercise = ex,
                    onOpen = { onOpenDetail(ex) },
                    onRemove = { onRemove(ex) },
                )
            }
        }

        item {
            PrimaryActionButton(
                text = "Añadir ejercicio",
                icon = true,
                onClick = onAdd,
            )
        }
    }
}

@Composable
private fun SelectedExerciseRow(
    exercise: ExerciseEntity,
    onOpen: () -> Unit,
    onRemove: () -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(TrenoSurface)
            .border(1.dp, TrenoBorder, RoundedCornerShape(16.dp))
            .clickable(onClick = onOpen)
            .padding(start = 10.dp, end = 4.dp, top = 10.dp, bottom = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        ExerciseThumb(exercise = exercise, size = 48.dp, corner = 10.dp)
        Spacer(Modifier.width(10.dp))
        Column(Modifier.weight(1f)) {
            Text(
                text = exercise.nombre,
                color = TrenoText,
                fontSize = 14.sp,
                fontWeight = FontWeight.SemiBold,
            )
            Spacer(Modifier.height(2.dp))
            Text(
                text = "${exercise.musculoPrincipal} · ${exercise.equipo.label} · ${exercise.unidades.label}",
                color = TrenoMuted,
                fontSize = 11.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
        IconButton(onClick = onRemove) {
            Icon(
                imageVector = Icons.Rounded.Close,
                contentDescription = "Quitar ${exercise.nombre}",
                tint = TrenoMuted,
                modifier = Modifier.size(20.dp),
            )
        }
    }
}

@Composable
private fun LibraryTab(
    exercises: List<ExerciseEntity>,
    query: String,
    onQueryChange: (String) -> Unit,
    filtroTipo: WorkoutType?,
    onFiltroTipoChange: (WorkoutType?) -> Unit,
    filtroEquipo: Equipment?,
    onFiltroEquipoChange: (Equipment?) -> Unit,
    onOpenDetail: (ExerciseEntity) -> Unit,
    onNew: () -> Unit,
) {
    val filtrados = remember(exercises, query, filtroTipo, filtroEquipo) {
        filterExercises(exercises, query = query, tipo = filtroTipo, equipo = filtroEquipo)
    }
    val equipos = remember(exercises) {
        exercises.map { it.equipo }.distinct().sortedBy { it.label }
    }
    val hayFiltros = query.isNotBlank() || filtroTipo != null || filtroEquipo != null

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 16.dp, bottom = 28.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        item {
            OutlinedTextField(
                value = query,
                onValueChange = onQueryChange,
                placeholder = { Text("Buscar ejercicio, músculo o equipo…", fontSize = 13.sp) },
                leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null, tint = TrenoMuted) },
                trailingIcon = if (query.isNotEmpty()) {
                    {
                        IconButton(onClick = { onQueryChange("") }) {
                            Icon(Icons.Rounded.Close, contentDescription = "Borrar búsqueda", tint = TrenoMuted)
                        }
                    }
                } else {
                    null
                },
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
            )
        }

        item {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                item {
                    ChoiceChip(
                        text = "Todos",
                        selected = filtroTipo == null,
                        color = BrandGreen,
                        onClick = { onFiltroTipoChange(null) },
                    )
                }
                items(TIPOS_ENTRENAMIENTO, key = { it.name }) { tipo ->
                    ChoiceChip(
                        text = tipo.label,
                        selected = filtroTipo == tipo,
                        color = workoutColor(tipo),
                        onClick = { onFiltroTipoChange(if (filtroTipo == tipo) null else tipo) },
                    )
                }
            }
        }

        item {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                item {
                    ChoiceChip(
                        text = "Todo equipo",
                        selected = filtroEquipo == null,
                        color = BrandGreen,
                        onClick = { onFiltroEquipoChange(null) },
                    )
                }
                items(equipos, key = { it.name }) { equipo ->
                    ChoiceChip(
                        text = equipo.label,
                        selected = filtroEquipo == equipo,
                        color = BrandGreen,
                        onClick = { onFiltroEquipoChange(if (filtroEquipo == equipo) null else equipo) },
                    )
                }
            }
        }

        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Text(
                    text = if (filtrados.size == 1) "1 ejercicio" else "${filtrados.size} ejercicios",
                    color = TrenoMuted,
                    fontSize = 12.sp,
                )
                if (hayFiltros) {
                    TextButton(onClick = {
                        onQueryChange("")
                        onFiltroTipoChange(null)
                        onFiltroEquipoChange(null)
                    }) {
                        Text("Limpiar filtros", color = TrenoMuted, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                    }
                }
            }
        }

        if (filtrados.isEmpty()) {
            item {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .background(TrenoSurface)
                        .border(1.dp, TrenoBorder, RoundedCornerShape(16.dp))
                        .padding(16.dp),
                ) {
                    Text("Sin resultados", color = TrenoText, fontWeight = FontWeight.SemiBold)
                    Spacer(Modifier.height(4.dp))
                    Text(
                        "No hay ejercicios que coincidan con la búsqueda o los filtros.",
                        color = TrenoMuted,
                        fontSize = 12.sp,
                        lineHeight = 17.sp,
                    )
                }
            }
        } else {
            items(filtrados, key = { it.id }) { ex ->
                ExerciseCard(exercise = ex, onClick = { onOpenDetail(ex) })
            }
        }

        item {
            PrimaryActionButton(
                text = "Nuevo ejercicio",
                icon = true,
                onClick = onNew,
            )
        }
    }
}

@Composable
private fun ExerciseCard(exercise: ExerciseEntity, onClick: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(TrenoSurface)
            .border(1.dp, TrenoBorder, RoundedCornerShape(16.dp))
            .clickable(onClick = onClick)
            .padding(10.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        ExerciseThumb(exercise = exercise, size = 66.dp, corner = 12.dp)
        Spacer(Modifier.width(12.dp))
        Column(Modifier.weight(1f)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = exercise.nombre,
                    color = TrenoText,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f),
                )
                if (exercise.esPropio) {
                    Spacer(Modifier.width(6.dp))
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(6.dp))
                            .background(BrandGreen.copy(alpha = 0.14f))
                            .padding(horizontal = 6.dp, vertical = 2.dp),
                    ) {
                        Text("PROPIO", color = BrandGreen, fontSize = 9.sp, fontWeight = FontWeight.SemiBold, letterSpacing = 0.6.sp)
                    }
                }
            }
            Spacer(Modifier.height(2.dp))
            Text(
                text = "${exercise.tipo.label} · ${exercise.musculoPrincipal}",
                color = TrenoMuted,
                fontSize = 12.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Spacer(Modifier.height(1.dp))
            Text(
                text = "${exercise.equipo.label} · ${exercise.unidades.label}",
                color = TrenoMuted,
                fontSize = 11.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
        Icon(Icons.Rounded.ChevronRight, contentDescription = null, tint = TrenoMuted)
    }
}

@Composable
private fun PrimaryActionButton(
    text: String,
    icon: Boolean,
    onClick: () -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(BrandGreen)
            .clickable(onClick = onClick)
            .padding(vertical = 14.dp),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (icon) {
            Icon(Icons.Rounded.Add, contentDescription = null, tint = Color(0xFF182108), modifier = Modifier.size(18.dp))
            Spacer(Modifier.width(6.dp))
        }
        Text(text, color = Color(0xFF182108), fontWeight = FontWeight.SemiBold)
    }
}

@Composable
private fun ChoiceChip(
    text: String,
    selected: Boolean,
    color: Color,
    onClick: () -> Unit,
) {
    val shape = RoundedCornerShape(10.dp)
    Box(
        modifier = Modifier
            .clip(shape)
            .background(if (selected) color.copy(alpha = 0.18f) else TrenoSurface)
            .border(1.dp, if (selected) color else TrenoBorder, shape)
            .clickable(onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 8.dp),
    ) {
        Text(
            text = text,
            color = if (selected) TrenoText else TrenoMuted,
            fontSize = 12.sp,
            fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal,
        )
    }
}

@Composable
private fun TypeExercisePickerDialog(
    tipo: WorkoutType,
    exercises: List<ExerciseEntity>,
    seleccionados: Set<Long>,
    onToggle: (Long) -> Unit,
    onDismiss: () -> Unit,
) {
    var query by remember { mutableStateOf("") }
    val lista = remember(exercises, tipo, query) {
        sortLibraryForType(filterExercises(exercises, query = query), tipo)
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = TrenoSurface,
        title = {
            Column {
                Text("Elegir para ${tipo.label}", color = TrenoText, fontWeight = FontWeight.Bold)
                Text(
                    text = if (seleccionados.size == 1) "1 seleccionado" else "${seleccionados.size} seleccionados",
                    color = TrenoMuted,
                    fontSize = 12.sp,
                )
            }
        },
        text = {
            Column {
                OutlinedTextField(
                    value = query,
                    onValueChange = { query = it },
                    placeholder = { Text("Buscar en la biblioteca…", fontSize = 13.sp) },
                    leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null, tint = TrenoMuted) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                )
                Spacer(Modifier.height(8.dp))
                LazyColumn(modifier = Modifier.heightIn(max = 420.dp)) {
                    items(lista, key = { it.id }) { ex ->
                        val marcado = ex.id in seleccionados
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(10.dp))
                                .clickable { onToggle(ex.id) }
                                .padding(horizontal = 4.dp, vertical = 7.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            ExerciseThumb(exercise = ex, size = 40.dp, corner = 9.dp)
                            Spacer(Modifier.width(10.dp))
                            Column(Modifier.weight(1f)) {
                                Text(
                                    text = ex.nombre,
                                    color = TrenoText,
                                    fontSize = 14.sp,
                                    fontWeight = if (marcado) FontWeight.SemiBold else FontWeight.Normal,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                                Text(
                                    text = "${ex.tipo.label} · ${ex.equipo.label}",
                                    color = TrenoMuted,
                                    fontSize = 11.sp,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                            }
                            Spacer(Modifier.width(8.dp))
                            Box(
                                modifier = Modifier
                                    .size(22.dp)
                                    .clip(RoundedCornerShape(7.dp))
                                    .background(if (marcado) BrandGreen else Color.Transparent)
                                    .border(
                                        1.dp,
                                        if (marcado) BrandGreen else TrenoBorder,
                                        RoundedCornerShape(7.dp),
                                    ),
                                contentAlignment = Alignment.Center,
                            ) {
                                if (marcado) {
                                    Icon(
                                        Icons.Rounded.Check,
                                        contentDescription = "Seleccionado",
                                        tint = Color(0xFF0A1A12),
                                        modifier = Modifier.size(14.dp),
                                    )
                                }
                            }
                        }
                    }
                    if (lista.isEmpty()) {
                        item {
                            Text(
                                "No hay ejercicios con esa búsqueda.",
                                color = TrenoMuted,
                                fontSize = 12.sp,
                                modifier = Modifier.padding(vertical = 12.dp),
                            )
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text("Listo", color = BrandGreen, fontWeight = FontWeight.SemiBold)
            }
        },
    )
}

@Composable
private fun ExerciseDetailDialog(
    exercise: ExerciseEntity,
    onDismiss: () -> Unit,
    onDeleteRequest: () -> Unit,
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = TrenoSurface,
        title = {
            Column {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(7.dp)
                            .clip(CircleShape)
                            .background(workoutColor(exercise.tipo)),
                    )
                    Spacer(Modifier.width(6.dp))
                    Text(
                        text = exercise.tipo.label.uppercase(Locale.forLanguageTag("es-ES")),
                        color = TrenoMuted,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.SemiBold,
                        letterSpacing = 1.2.sp,
                    )
                }
                Spacer(Modifier.height(4.dp))
                Text(exercise.nombre, color = TrenoText, fontWeight = FontWeight.Bold, fontSize = 19.sp)
            }
        },
        text = {
            Column(Modifier.verticalScroll(rememberScrollState())) {
                val resId = ExerciseImages.imageFor(exercise.nombre)
                if (resId != null) {
                    Image(
                        painter = painterResource(id = resId),
                        contentDescription = "Imagen guía de ${exercise.nombre}",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(165.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .border(1.dp, TrenoBorder, RoundedCornerShape(14.dp)),
                    )
                    Spacer(Modifier.height(14.dp))
                }
                DetailRow("Músculo principal", exercise.musculoPrincipal)
                if (exercise.musculosSecundarios.isNotBlank()) {
                    DetailRow("Músculos secundarios", exercise.musculosSecundarios)
                }
                DetailRow("Equipo / máquina", exercise.equipo.label)
                DetailRow("Unidades", exercise.unidades.label)
                DetailRow("Registro en sesión", exercise.tipoRegistro.label)
                if (exercise.notas.isNotBlank()) {
                    DetailRow("Notas", exercise.notas)
                }
                if (exercise.esPropio) {
                    Spacer(Modifier.height(8.dp))
                    TextButton(onClick = onDeleteRequest, contentPadding = PaddingValues(0.dp)) {
                        Text("Eliminar ejercicio", color = Danger, fontWeight = FontWeight.SemiBold)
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
private fun DetailRow(label: String, value: String) {
    Column(Modifier.padding(bottom = 12.dp)) {
        Text(
            text = label.uppercase(Locale.forLanguageTag("es-ES")),
            color = TrenoMuted,
            fontSize = 10.sp,
            fontWeight = FontWeight.SemiBold,
            letterSpacing = 1.sp,
        )
        Spacer(Modifier.height(2.dp))
        Text(value, color = TrenoText, fontSize = 14.sp, lineHeight = 20.sp)
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun AddExerciseDialog(
    existingNames: List<String>,
    initialTipo: WorkoutType,
    onDismiss: () -> Unit,
    onSave: (ExerciseDraft) -> Unit,
) {
    var nombre by remember { mutableStateOf("") }
    var musculo by remember { mutableStateOf("") }
    var secundarios by remember { mutableStateOf("") }
    var notas by remember { mutableStateOf("") }
    var tipo by remember {
        mutableStateOf(if (initialTipo == WorkoutType.DESCANSO) WorkoutType.PECHO else initialTipo)
    }
    var tipoRegistro by remember {
        mutableStateOf(defaultTipoRegistro(if (initialTipo == WorkoutType.DESCANSO) WorkoutType.PECHO else initialTipo))
    }
    var equipo by remember { mutableStateOf(Equipment.MAQUINA) }
    var unidades by remember { mutableStateOf(AvailableUnits.AMBAS) }
    var intentado by remember { mutableStateOf(false) }

    val validacion = validateExerciseName(nombre, existingNames)
    val errorNombre = when {
        validacion == ExerciseSaveResult.DUPLICADO -> "Ya existe un ejercicio con ese nombre"
        intentado && validacion == ExerciseSaveResult.NOMBRE_VACIO -> "Escribe un nombre para el ejercicio"
        else -> null
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = TrenoSurface,
        title = { Text("Nuevo ejercicio", color = TrenoText, fontWeight = FontWeight.Bold) },
        text = {
            Column(
                modifier = Modifier
                    .heightIn(max = 460.dp)
                    .verticalScroll(rememberScrollState()),
            ) {
                OutlinedTextField(
                    value = nombre,
                    onValueChange = { nombre = it },
                    label = { Text("Nombre *") },
                    placeholder = { Text("Ej. Press inclinado en máquina") },
                    isError = errorNombre != null,
                    supportingText = errorNombre?.let { { Text(it) } },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                )
                Spacer(Modifier.height(8.dp))
                OutlinedTextField(
                    value = musculo,
                    onValueChange = { musculo = it },
                    label = { Text("Músculo principal") },
                    placeholder = { Text("Pecho, cuádriceps…") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                )
                Spacer(Modifier.height(8.dp))
                OutlinedTextField(
                    value = secundarios,
                    onValueChange = { secundarios = it },
                    label = { Text("Músculos secundarios (opcional)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                )
                Spacer(Modifier.height(14.dp))
                FieldLabel("Tipo")
                Spacer(Modifier.height(6.dp))
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    TIPOS_ENTRENAMIENTO.forEach { option ->
                        ChoiceChip(
                            text = option.label,
                            selected = tipo == option,
                            color = workoutColor(option),
                            onClick = {
                                tipo = option
                                tipoRegistro = defaultTipoRegistro(option)
                            },
                        )
                    }
                }
                Spacer(Modifier.height(14.dp))
                FieldLabel("Tipo de registro en la sesión")
                Spacer(Modifier.height(6.dp))
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    TipoRegistro.entries.forEach { option ->
                        ChoiceChip(
                            text = option.label,
                            selected = tipoRegistro == option,
                            color = BrandGreen,
                            onClick = { tipoRegistro = option },
                        )
                    }
                }
                Spacer(Modifier.height(4.dp))
                Text(tipoRegistro.ayuda, color = TrenoMuted, fontSize = 11.sp, lineHeight = 15.sp)
                Spacer(Modifier.height(14.dp))
                FieldLabel("Equipo / máquina")
                Spacer(Modifier.height(6.dp))
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Equipment.entries.forEach { option ->
                        ChoiceChip(
                            text = option.label,
                            selected = equipo == option,
                            color = BrandGreen,
                            onClick = { equipo = option },
                        )
                    }
                }
                Spacer(Modifier.height(14.dp))
                FieldLabel("Unidades de peso disponibles")
                Spacer(Modifier.height(6.dp))
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    AvailableUnits.entries.forEach { option ->
                        ChoiceChip(
                            text = option.label,
                            selected = unidades == option,
                            color = BrandGreen,
                            onClick = { unidades = option },
                        )
                    }
                }
                Spacer(Modifier.height(14.dp))
                OutlinedTextField(
                    value = notas,
                    onValueChange = { notas = it },
                    label = { Text("Notas (opcional)") },
                    placeholder = { Text("Ajuste de máquina, agarre, recordatorios…") },
                    minLines = 2,
                    modifier = Modifier.fillMaxWidth(),
                )
            }
        },
        confirmButton = {
            TextButton(onClick = {
                intentado = true
                if (validacion == ExerciseSaveResult.GUARDADO) {
                    onSave(
                        ExerciseDraft(
                            nombre = nombre,
                            tipo = tipo,
                            musculoPrincipal = musculo,
                            musculosSecundarios = secundarios,
                            equipo = equipo,
                            unidades = unidades,
                            notas = notas,
                            tipoRegistro = tipoRegistro,
                        )
                    )
                    onDismiss()
                }
            }) {
                Text(
                    "Crear",
                    color = if (validacion == ExerciseSaveResult.GUARDADO || !intentado) BrandGreen else TrenoMuted,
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
private fun FieldLabel(text: String) {
    Text(
        text = text.uppercase(Locale.forLanguageTag("es-ES")),
        color = TrenoMuted,
        fontSize = 10.sp,
        fontWeight = FontWeight.SemiBold,
        letterSpacing = 1.1.sp,
    )
}

@Composable
private fun ConfirmDeleteDialog(
    exercise: ExerciseEntity,
    onDismiss: () -> Unit,
    onConfirm: () -> Unit,
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = TrenoSurface,
        title = { Text("Eliminar ejercicio", color = TrenoText, fontWeight = FontWeight.Bold) },
        text = {
            Text(
                "Se borrará «${exercise.nombre}» de tu biblioteca y de los tipos donde lo tengas seleccionado.",
                color = TrenoMuted,
                fontSize = 14.sp,
                lineHeight = 20.sp,
            )
        },
        confirmButton = {
            TextButton(onClick = onConfirm) {
                Text("Eliminar", color = Danger, fontWeight = FontWeight.SemiBold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancelar", color = TrenoMuted)
            }
        },
    )
}
