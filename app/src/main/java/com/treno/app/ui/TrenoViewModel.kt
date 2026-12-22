package com.treno.app.ui

import android.app.Application
import android.net.Uri
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.treno.app.TrenoApplication
import com.treno.app.data.backup.BackupCodec
import com.treno.app.data.reminder.ReminderScheduler
import com.treno.app.data.session.SetInput
import com.treno.app.data.session.formatDuracion
import com.treno.app.data.session.formatWeight
import com.treno.app.data.entity.BodyEntryEntity
import com.treno.app.data.entity.DayPresetEntity
import com.treno.app.data.entity.ExerciseEntity
import com.treno.app.data.entity.ProfileEntity
import com.treno.app.data.entity.SessionEntity
import com.treno.app.data.entity.SessionExerciseEntity
import com.treno.app.data.entity.SetEntryEntity
import com.treno.app.data.profile.AvatarStorage
import com.treno.app.data.entity.StandardPlanDayEntity
import com.treno.app.data.entity.StandardPlanEntity
import com.treno.app.data.entity.TypeExerciseEntity
import com.treno.app.data.model.ExerciseDraft
import com.treno.app.data.model.NivelActividad
import com.treno.app.data.model.ObjetivoNutricion
import com.treno.app.data.model.RestriccionNutricion
import com.treno.app.data.model.SensacionEntrenamiento
import com.treno.app.data.model.Sexo
import com.treno.app.data.model.OrigenComida
import com.treno.app.data.model.TipoComida
import com.treno.app.data.model.WeightUnit
import com.treno.app.data.model.WorkoutType
import com.treno.app.data.nutrition.AssistantConfirmItem
import com.treno.app.data.nutrition.BarcodeLookupResult
import com.treno.app.data.nutrition.CustomFoodInput
import com.treno.app.data.nutrition.DayDiary
import com.treno.app.data.nutrition.FiltroMisAlimentos
import com.treno.app.data.nutrition.FoodSearchResult
import com.treno.app.data.nutrition.MealInterpretation
import com.treno.app.data.nutrition.NutritionInsights
import com.treno.app.data.nutrition.PlanGuardado
import com.treno.app.data.nutrition.Receta
import com.treno.app.data.nutrition.ComidaGuardada
import com.treno.app.data.nutrition.SugerenciasRegistroRapido
import com.treno.app.data.nutrition.TipoDiaEntreno
import com.treno.app.data.nutrition.UserRecipeInput
import com.treno.app.data.entity.ShoppingItemEntity
import com.treno.app.data.reminder.MealReminderConfig
import com.treno.app.data.reminder.MealReminderSlot
import com.treno.app.data.entity.FoodItemEntity
import com.treno.app.data.entity.MealEntryEntity
import com.treno.app.data.entity.MealItemEntity
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

@OptIn(ExperimentalCoroutinesApi::class)
class TrenoViewModel(app: Application) : AndroidViewModel(app) {
    private val repository = (app as TrenoApplication).repository

    val profile: StateFlow<ProfileEntity?> = repository.profile.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = null,
    )

    val exercises: StateFlow<List<ExerciseEntity>> = repository.exercises.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = emptyList(),
    )

    val sessions: StateFlow<List<SessionEntity>> = repository.sessions.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = emptyList(),
    )

    val standardPlan: StateFlow<StandardPlanEntity?> = repository.standardPlan.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = null,
    )

    val standardPlanDays: StateFlow<List<StandardPlanDayEntity>> = repository.standardPlanDays.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = emptyList(),
    )

    val typeExercises: StateFlow<List<TypeExerciseEntity>> = repository.typeExercises.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = emptyList(),
    )

    val activeSession: StateFlow<SessionEntity?> = repository.activeSession.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = null,
    )

    val activeSessionExercises: StateFlow<List<SessionExerciseEntity>> =
        repository.activeSession.flatMapLatest { session ->
            if (session == null) flowOf(emptyList()) else repository.sessionExercises(session.id)
        }.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = emptyList(),
        )

    val allSets: StateFlow<List<SetEntryEntity>> = repository.allSets.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = emptyList(),
    )

    val activeSets: StateFlow<List<SetEntryEntity>> = combine(activeSession, allSets) { session, sets ->
        if (session == null) emptyList() else sets.filter { it.sessionId == session.id }
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = emptyList(),
    )

    val allSessionExercises: StateFlow<List<SessionExerciseEntity>> =
        repository.allSessionExercises.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = emptyList(),
        )

    val dayPresets: StateFlow<List<DayPresetEntity>> = repository.dayPresets.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = emptyList(),
    )

    val bodyEntries: StateFlow<List<BodyEntryEntity>> = repository.bodyEntries.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = emptyList(),
    )

    private val app: Application get() = getApplication()

    private val _dataMessage = MutableStateFlow<String?>(null)
    val dataMessage: StateFlow<String?> = _dataMessage.asStateFlow()

    init {
        viewModelScope.launch {
            repository.initialize()
            // Copia local automática: una al día en el almacenamiento interno de la app.
            withContext(Dispatchers.IO) {
                runCatching { repository.ensureDailyLocalBackup(app.filesDir) }
            }
            // Mantiene las alarmas de recordatorios de comidas sincronizadas con la BD.
            runCatching { syncMealReminders() }
        }
        // Mantiene la alarma del recordatorio sincronizada con los ajustes guardados.
        viewModelScope.launch {
            repository.profile.collect { perfil ->
                if (perfil != null) {
                    ReminderScheduler.sync(
                        app,
                        perfil.recordatorioActivo,
                        perfil.recordatorioHora,
                        perfil.recordatorioMinuto,
                    )
                    ReminderScheduler.syncWeekly(
                        app,
                        perfil.resumenSemanalActivo,
                        perfil.resumenSemanalNutricion,
                    )
                }
            }
        }
    }

    fun setReminder(activo: Boolean, hora: Int, minuto: Int) {
        viewModelScope.launch { repository.setReminder(activo, hora, minuto) }
    }

    fun setRestAlert(activo: Boolean) {
        viewModelScope.launch { repository.setRestAlert(activo) }
    }

    fun setWeeklySummary(activo: Boolean) {
        viewModelScope.launch { repository.setWeeklySummary(activo) }
    }

    fun setWeeklyNutritionSummary(activo: Boolean) {
        viewModelScope.launch { repository.setWeeklyNutritionSummary(activo) }
    }

    fun exportBackupJson(uri: Uri) {
        viewModelScope.launch {
            _dataMessage.value = runCatching {
                val json = withContext(Dispatchers.IO) { repository.exportBackupJson() }
                withContext(Dispatchers.IO) {
                    val salida = app.contentResolver.openOutputStream(uri, "wt")
                        ?: error("No se pudo abrir el archivo de destino")
                    salida.use { it.write(json.toByteArray(Charsets.UTF_8)) }
                }
                "Backup exportado correctamente."
            }.getOrElse { "No se pudo exportar el backup." }
        }
    }

    fun exportBackupCsv(uri: Uri) {
        viewModelScope.launch {
            _dataMessage.value = runCatching {
                val (csv, filas) = withContext(Dispatchers.IO) {
                    val data = repository.exportBackupData()
                    BackupCodec.encodeCsv(data.sessions, data.sessionExercises, data.sets) to data.sets.size
                }
                withContext(Dispatchers.IO) {
                    val salida = app.contentResolver.openOutputStream(uri, "wt")
                        ?: error("No se pudo abrir el archivo de destino")
                    salida.use { it.write(csv.toByteArray(Charsets.UTF_8)) }
                }
                "Historial CSV exportado ($filas series)."
            }.getOrElse { "No se pudo exportar el CSV." }
        }
    }

    fun exportNutritionCsv(uri: Uri) {
        viewModelScope.launch {
            _dataMessage.value = runCatching {
                val csv = withContext(Dispatchers.IO) { repository.exportNutritionCsv() }
                withContext(Dispatchers.IO) {
                    val salida = app.contentResolver.openOutputStream(uri, "wt")
                        ?: error("No se pudo abrir el archivo de destino")
                    salida.use { it.write(csv.texto.toByteArray(Charsets.UTF_8)) }
                }
                "Nutrición CSV exportada (${csv.filas} alimento${if (csv.filas == 1) "" else "s"})."
            }.getOrElse { "No se pudo exportar el CSV de nutrición." }
        }
    }

    fun importBackupJson(uri: Uri) {
        viewModelScope.launch {
            _dataMessage.value = runCatching {
                val texto = withContext(Dispatchers.IO) {
                    app.contentResolver.openInputStream(uri)
                        ?.bufferedReader(Charsets.UTF_8)
                        ?.use { it.readText() }
                        ?: error("No se pudo leer el archivo")
                }
                val data = BackupCodec.decode(texto) ?: error("Formato no válido")
                repository.importBackup(data)
                "Backup restaurado: ${data.sessions.size} sesiones y ${data.sets.size} series."
            }.getOrElse { "No se pudo importar: el archivo no es un backup válido de Treno." }
        }
    }

    fun restoreLatestLocalBackup() {
        viewModelScope.launch {
            _dataMessage.value = runCatching {
                val texto = repository.latestLocalBackupJson(app.filesDir)
                    ?: return@runCatching "No hay copias locales todavía."
                val data = BackupCodec.decode(texto) ?: error("Copia local dañada")
                repository.importBackup(data)
                "Copia local restaurada: ${data.sessions.size} sesiones y ${data.sets.size} series."
            }.getOrElse { "No se pudo restaurar la copia local." }
        }
    }

    fun deleteAllData() {
        viewModelScope.launch {
            ReminderScheduler.cancel(app)
            repository.clearLocalBackups(app.filesDir)
            AvatarStorage.delete(app)
            repository.deleteAllData()
            _dataMessage.value = "Todos los datos fueron borrados. La app quedó como nueva."
        }
    }

    fun clearDataMessage() {
        _dataMessage.value = null
    }

    fun setWeightUnit(unit: WeightUnit) = viewModelScope.launch { repository.setWeightUnit(unit) }

    fun updateProfilePhoto(path: String?) = viewModelScope.launch { repository.setProfilePhoto(path) }

    suspend fun searchFoods(query: String, pais: String?): FoodSearchResult = withContext(Dispatchers.IO) {
        repository.searchFoods(query, pais)
    }

    suspend fun lookupBarcode(codigo: String, pais: String?): BarcodeLookupResult = withContext(Dispatchers.IO) {
        repository.lookupBarcode(codigo, pais)
    }

    suspend fun dayDiary(fecha: Long): DayDiary = withContext(Dispatchers.IO) {
        repository.dayDiary(fecha)
    }

    suspend fun addMealItem(
        fecha: Long,
        tipoComida: TipoComida,
        foodId: Long,
        cantidad: Double,
        unidad: String,
        gramos: Double,
    ): Long = withContext(Dispatchers.IO) {
        repository.addMealItem(fecha, tipoComida, foodId, cantidad, unidad, gramos)
    }

    suspend fun updateMealItem(itemId: Long, gramos: Double): Boolean = withContext(Dispatchers.IO) {
        repository.updateMealItem(itemId, gramos)
    }

    suspend fun deleteMealItem(itemId: Long) = withContext(Dispatchers.IO) {
        repository.deleteMealItem(itemId)
    }

    suspend fun copyMeal(
        origenFecha: Long,
        origenTipo: TipoComida,
        destinoFecha: Long,
        destinoTipo: TipoComida,
    ): List<Long> = withContext(Dispatchers.IO) {
        repository.copyMeal(origenFecha, origenTipo, destinoFecha, destinoTipo)
    }

    suspend fun copyDay(origenFecha: Long, destinoFecha: Long): List<Long> = withContext(Dispatchers.IO) {
        repository.copyDay(origenFecha, destinoFecha)
    }

    suspend fun moveMealItem(itemId: Long, tipoDestino: TipoComida): Boolean = withContext(Dispatchers.IO) {
        repository.moveMealItem(itemId, tipoDestino)
    }

    suspend fun tipoDiaEntreno(fecha: Long): TipoDiaEntreno? = withContext(Dispatchers.IO) {
        repository.tipoDiaEntreno(fecha)
    }

    suspend fun quickFoodSuggestions(ayerFecha: Long): SugerenciasRegistroRapido = withContext(Dispatchers.IO) {
        repository.quickFoodSuggestions(ayerFecha)
    }

    suspend fun toggleFoodFavorite(foodId: Long): Boolean? = withContext(Dispatchers.IO) {
        repository.toggleFoodFavorite(foodId)
    }

    suspend fun addCustomFood(input: CustomFoodInput): Long? = withContext(Dispatchers.IO) {
        repository.addCustomFood(input)
    }

    suspend fun myFoods(filtro: FiltroMisAlimentos, query: String = ""): List<FoodItemEntity> =
        withContext(Dispatchers.IO) {
            repository.myFoods(filtro, query)
        }

    suspend fun foodItem(id: Long): FoodItemEntity? = withContext(Dispatchers.IO) {
        repository.foodItem(id)
    }

    suspend fun interpretMeal(
        texto: String,
        pais: String?,
        hora: Int,
        origen: OrigenComida,
    ): MealInterpretation = withContext(Dispatchers.IO) {
        repository.interpretMeal(texto, pais, hora, origen)
    }

    suspend fun confirmAssistantMeal(
        fecha: Long,
        tipoComida: TipoComida,
        origen: OrigenComida,
        descripcion: String,
        items: List<AssistantConfirmItem>,
    ): Int = withContext(Dispatchers.IO) {
        repository.confirmAssistantMeal(fecha, tipoComida, origen, descripcion, items)
    }

    suspend fun nutritionInsights(profile: ProfileEntity?, hoy: Long): NutritionInsights =
        withContext(Dispatchers.IO) {
            repository.nutritionInsights(profile, hoy)
        }

    private suspend fun syncMealReminders() {
        val cfg = withContext(Dispatchers.IO) { repository.mealReminderConfig() }
        ReminderScheduler.syncMealReminders(app, cfg.activo, cfg.slots)
    }

    suspend fun mealReminderConfig(): MealReminderConfig = withContext(Dispatchers.IO) {
        repository.mealReminderConfig()
    }

    fun saveMealReminderConfig(activo: Boolean, slots: List<MealReminderSlot>) {
        viewModelScope.launch {
            val cfg = repository.saveMealReminderConfig(activo, slots)
            ReminderScheduler.syncMealReminders(app, cfg.activo, cfg.slots)
        }
    }

    suspend fun addRecipeToDiary(fecha: Long, tipoComida: TipoComida, receta: Receta): Long =
        withContext(Dispatchers.IO) {
            repository.addRecipeToDiary(fecha, tipoComida, receta)
        }

    // ---- Recetario propio, comidas guardadas, plan de comidas y lista de la compra (N4) ----

    suspend fun userRecipes(): List<Receta> = withContext(Dispatchers.IO) { repository.userRecipes() }

    suspend fun addUserRecipe(input: UserRecipeInput): Long? = withContext(Dispatchers.IO) {
        repository.addUserRecipe(input)
    }

    suspend fun deleteUserRecipe(recetaId: Long): Boolean = withContext(Dispatchers.IO) {
        repository.deleteUserRecipe(recetaId)
    }

    suspend fun addRecipeToShopping(receta: Receta): Int = withContext(Dispatchers.IO) {
        repository.addRecipeToShopping(receta)
    }

    suspend fun savedMeals(): List<ComidaGuardada> = withContext(Dispatchers.IO) { repository.savedMeals() }

    suspend fun saveMealAsSaved(fecha: Long, tipoComida: TipoComida, nombre: String): Long? =
        withContext(Dispatchers.IO) {
            repository.saveMealAsSaved(fecha, tipoComida, nombre)
        }

    suspend fun deleteSavedMeal(id: Long) = withContext(Dispatchers.IO) { repository.deleteSavedMeal(id) }

    suspend fun registerSavedMeal(fecha: Long, tipoComida: TipoComida, savedMealId: Long): Int =
        withContext(Dispatchers.IO) {
            repository.registerSavedMeal(fecha, tipoComida, savedMealId)
        }

    suspend fun currentPlan(): PlanGuardado? = withContext(Dispatchers.IO) { repository.currentPlan() }

    suspend fun generateMealPlan(dias: Int, profile: ProfileEntity?): PlanGuardado? =
        withContext(Dispatchers.IO) {
            repository.generateMealPlan(dias, profile)
        }

    suspend fun setCravingsForDay(dia: Int, cocina: String?, profile: ProfileEntity?): PlanGuardado? =
        withContext(Dispatchers.IO) {
            repository.setCravingsForDay(dia, cocina, profile)
        }

    suspend fun setMealCravingsForDay(
        dia: Int,
        mealId: Long,
        cocina: String?,
        profile: ProfileEntity?,
    ): PlanGuardado? = withContext(Dispatchers.IO) {
        repository.setMealCravingsForDay(dia, mealId, cocina, profile)
    }

    suspend fun deleteCurrentPlan() = withContext(Dispatchers.IO) { repository.deleteCurrentPlan() }

    suspend fun swapPlanMeal(mealId: Long, profile: ProfileEntity?): Boolean =
        withContext(Dispatchers.IO) {
            repository.swapPlanMeal(mealId, profile)
        }

    suspend fun addPlanMealToDiary(fecha: Long, mealId: Long): Long = withContext(Dispatchers.IO) {
        repository.addPlanMealToDiary(fecha, mealId)
    }

    suspend fun addPlanDayToDiary(fecha: Long, dia: Int): List<Long> = withContext(Dispatchers.IO) {
        repository.addPlanDayToDiary(fecha, dia)
    }

    suspend fun removeMealItems(ids: List<Long>) = withContext(Dispatchers.IO) {
        repository.removeMealItems(ids)
    }

    suspend fun shoppingItems(): List<ShoppingItemEntity> = withContext(Dispatchers.IO) {
        repository.shoppingItems()
    }

    suspend fun generateShoppingFromPlan(): Int = withContext(Dispatchers.IO) {
        repository.generateShoppingFromPlan()
    }

    suspend fun setShoppingItemChecked(id: Long, marcado: Boolean) = withContext(Dispatchers.IO) {
        repository.setShoppingItemChecked(id, marcado)
    }

    suspend fun deleteShoppingItem(id: Long) = withContext(Dispatchers.IO) {
        repository.deleteShoppingItem(id)
    }

    suspend fun deleteCheckedShoppingItems() = withContext(Dispatchers.IO) {
        repository.deleteCheckedShoppingItems()
    }

    suspend fun clearShoppingItems() = withContext(Dispatchers.IO) {
        repository.clearShoppingItems()
    }

    fun saveNutritionProfile(
        pais: String?,
        objetivoNutricion: ObjetivoNutricion?,
        ritmoNutricion: Int,
        comidasPorDia: Int,
        restriccionesNutricion: List<RestriccionNutricion>,
        alimentosEvitados: List<String>,
        actividadDiaria: NivelActividad?,
        macrosPorTipoDia: Boolean = false,
        objetivoEntrenoKcal: Int? = null,
        objetivoEntrenoProteG: Int? = null,
        objetivoEntrenoCarbG: Int? = null,
        objetivoEntrenoGrasG: Int? = null,
        objetivoDescansoKcal: Int? = null,
        objetivoDescansoProteG: Int? = null,
        objetivoDescansoCarbG: Int? = null,
        objetivoDescansoGrasG: Int? = null,
    ) = viewModelScope.launch {
        repository.saveNutritionProfile(
            pais = pais,
            objetivoNutricion = objetivoNutricion,
            ritmoNutricion = ritmoNutricion,
            comidasPorDia = comidasPorDia,
            restriccionesNutricion = restriccionesNutricion,
            alimentosEvitados = alimentosEvitados,
            actividadDiaria = actividadDiaria,
            macrosPorTipoDia = macrosPorTipoDia,
            objetivoEntrenoKcal = objetivoEntrenoKcal,
            objetivoEntrenoProteG = objetivoEntrenoProteG,
            objetivoEntrenoCarbG = objetivoEntrenoCarbG,
            objetivoEntrenoGrasG = objetivoEntrenoGrasG,
            objetivoDescansoKcal = objetivoDescansoKcal,
            objetivoDescansoProteG = objetivoDescansoProteG,
            objetivoDescansoCarbG = objetivoDescansoCarbG,
            objetivoDescansoGrasG = objetivoDescansoGrasG,
        )
        // Si cambió el número de comidas al día, las franjas de recordatorio se han regenerado.
        runCatching { syncMealReminders() }
    }

    fun setWeeklyGoal(goal: Int) = viewModelScope.launch { repository.setWeeklyGoal(goal) }

    fun completeOnboarding(nombre: String, weeklyGoal: Int, weightUnit: WeightUnit) =
        viewModelScope.launch { repository.completeOnboarding(nombre, weeklyGoal, weightUnit) }

    fun updateName(nombre: String) = viewModelScope.launch { repository.setProfileName(nombre) }

    fun updateBodyData(
        pesoKg: Double?,
        alturaCm: Int?,
        edad: Int?,
        sexo: Sexo?,
        cuelloCm: Double? = null,
        cinturaCm: Double? = null,
        caderaCm: Double? = null,
        pechoCm: Double? = null,
        brazoCm: Double? = null,
    ) {
        viewModelScope.launch {
            repository.setBodyData(
                pesoKg, alturaCm, edad, sexo,
                cuelloCm, cinturaCm, caderaCm, pechoCm, brazoCm,
            )
        }
    }

    fun saveManualComposition(grasaPct: Double?, masaMuscularKg: Double?) {
        viewModelScope.launch { repository.setManualComposition(grasaPct, masaMuscularKg) }
    }

    fun clearManualComposition() {
        viewModelScope.launch { repository.clearManualComposition() }
    }

    fun updateBodyEntry(
        id: Long,
        pesoKg: Double?,
        grasaPct: Double?,
        masaMuscularKg: Double?,
        cuelloCm: Double?,
        cinturaCm: Double?,
        caderaCm: Double?,
        pechoCm: Double?,
        brazoCm: Double?,
    ) {
        viewModelScope.launch {
            repository.updateBodyEntry(
                id, pesoKg, grasaPct, masaMuscularKg,
                cuelloCm, cinturaCm, caderaCm, pechoCm, brazoCm,
            )
        }
    }

    fun deleteBodyEntry(id: Long) {
        viewModelScope.launch { repository.deleteBodyEntry(id) }
    }

    fun planWeek(desde: Long, hasta: Long) = repository.planWeek(desde, hasta)

    suspend fun planDayFor(fecha: Long) = repository.planDayFor(fecha)

    fun events(desde: Long, hasta: Long) = repository.events(desde, hasta)

    fun resolutions(desde: Long, hasta: Long) = repository.resolutions(desde, hasta)

    fun sets(sessionId: Long) = repository.sets(sessionId)

    fun addCustomExercise(draft: ExerciseDraft) =
        viewModelScope.launch { repository.addCustomExercise(draft) }

    fun deleteOwnExercise(id: Long) =
        viewModelScope.launch { repository.deleteOwnExercise(id) }

    fun toggleTypeExercise(tipo: WorkoutType, exerciseId: Long) =
        viewModelScope.launch { repository.toggleTypeExercise(tipo, exerciseId) }

    fun setPlanDay(fecha: Long, tipos: List<WorkoutType>, notas: String = "") =
        viewModelScope.launch { repository.setPlanDay(fecha, tipos, notas) }

    fun clearPlanDay(fecha: Long) = viewModelScope.launch { repository.clearPlanDay(fecha) }

    fun setStandardDay(diaSemana: Int, tipos: List<WorkoutType>) =
        viewModelScope.launch { repository.setStandardDay(diaSemana, tipos) }

    fun applyStandardToWeek(weekStart: Long) =
        viewModelScope.launch { repository.applyStandardToWeek(weekStart) }

    fun saveCurrentWeekAsStandard(weekStart: Long) =
        viewModelScope.launch { repository.saveCurrentWeekAsStandard(weekStart) }

    fun addEvent(inicio: Long, fin: Long, motivo: String) =
        viewModelScope.launch { repository.addEvent(inicio, fin, motivo) }

    fun deleteEvent(id: Long) = viewModelScope.launch { repository.deleteEvent(id) }

    fun skipEventDay(eventId: Long, fecha: Long) =
        viewModelScope.launch { repository.skipEventDay(eventId, fecha) }

    fun moveEventDay(eventId: Long, fecha: Long) =
        viewModelScope.launch { repository.moveEventDay(eventId, fecha) }

    fun undoResolution(resolutionId: Long) =
        viewModelScope.launch { repository.undoResolution(resolutionId) }

    fun startSession(
        tipos: List<WorkoutType>,
        planDayId: Long? = null,
        exerciseIds: List<Long>? = null,
    ) {
        viewModelScope.launch { repository.startSession(tipos, planDayId, exerciseIds = exerciseIds) }
    }

    fun saveDayPreset(diaSemana: Int, exerciseIds: List<Long>) {
        viewModelScope.launch { repository.saveDayPreset(diaSemana, exerciseIds) }
    }

    fun deleteDayPreset(diaSemana: Int) {
        viewModelScope.launch { repository.deleteDayPreset(diaSemana) }
    }

    fun addSessionExercise(sessionId: Long, exerciseId: Long) {
        viewModelScope.launch { repository.addSessionExercise(sessionId, exerciseId) }
    }

    fun removeSessionExercise(sessionExerciseId: Long) {
        viewModelScope.launch { repository.removeSessionExercise(sessionExerciseId) }
    }

    fun updateSessionExerciseNotes(sessionExerciseId: Long, notas: String) {
        viewModelScope.launch { repository.updateSessionExerciseNotes(sessionExerciseId, notas) }
    }

    fun setSessionExerciseRest(sessionExerciseId: Long, segundos: Int) {
        viewModelScope.launch { repository.setSessionExerciseRest(sessionExerciseId, segundos) }
    }

    fun registerSet(
        sessionExerciseId: Long,
        input: SetInput,
    ) {
        viewModelScope.launch {
            repository.registerSet(sessionExerciseId, input)
        }
    }

    fun updateSet(
        setId: Long,
        input: SetInput,
    ) {
        viewModelScope.launch { repository.updateSet(setId, input) }
    }

    fun deleteSet(setId: Long) {
        viewModelScope.launch { repository.deleteSet(setId) }
    }

    fun moveSet(setId: Long, delta: Int) {
        viewModelScope.launch { repository.moveSet(setId, delta) }
    }

    fun extendRest(sessionExerciseId: Long) {
        viewModelScope.launch { repository.extendRest(sessionExerciseId) }
    }

    fun skipRest(sessionExerciseId: Long) {
        viewModelScope.launch { repository.skipRest(sessionExerciseId) }
    }

    fun finishSession(
        sessionId: Long,
        completada: Boolean = true,
        motivoIncompleta: String = "",
        sensacion: SensacionEntrenamiento? = null,
    ) {
        viewModelScope.launch {
            repository.finishSession(sessionId, completada, motivoIncompleta, sensacion)
            // Aviso de nuevos récords conseguidos en esta sesión (si hay permiso de notificaciones).
            runCatching {
                val prs = repository.newPrsForSession(sessionId)
                if (prs.isNotEmpty()) {
                    val unidad = repository.currentProfile()?.weightUnit ?: WeightUnit.KG
                    val texto = prs.take(3).joinToString(" · ") { pr ->
                        when {
                            pr.duracionSegundos != null -> "${pr.nombre}: ${formatDuracion(pr.duracionSegundos)}"
                            pr.minutos != null -> "${pr.nombre}: ${pr.minutos} min"
                            pr.pesoKg != null -> {
                                val reps = pr.reps?.let { " × $it reps" }.orEmpty()
                                "${pr.nombre}: ${formatWeight(pr.pesoKg, unidad)} ${unidad.label}$reps"
                            }
                            else -> pr.nombre
                        }
                    }
                    ReminderScheduler.showPrNotification(app, texto)
                }
            }
        }
    }

    fun discardSession(sessionId: Long) {
        viewModelScope.launch { repository.discardSession(sessionId) }
    }

    fun deleteSession(sessionId: Long) {
        viewModelScope.launch { repository.deleteSession(sessionId) }
    }
}
