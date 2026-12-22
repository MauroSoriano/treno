package com.treno.app.data.repository

import androidx.room.withTransaction
import com.treno.app.data.backup.BackupCodec
import com.treno.app.data.backup.BackupData
import com.treno.app.data.backup.LocalBackupStore
import com.treno.app.data.db.TrenoDatabase
import com.treno.app.data.entity.BodyEntryEntity
import com.treno.app.data.entity.DayPresetEntity
import com.treno.app.data.entity.EventResolutionEntity
import com.treno.app.data.entity.ExerciseEntity
import com.treno.app.data.entity.FoodAliasEntity
import com.treno.app.data.entity.FoodItemEntity
import com.treno.app.data.entity.MealEntryEntity
import com.treno.app.data.entity.MealItemEntity
import com.treno.app.data.entity.MealPlanEntity
import com.treno.app.data.entity.MealPlanMealEntity
import com.treno.app.data.entity.MealReminderEntity
import com.treno.app.data.entity.PlanDayEntity
import com.treno.app.data.entity.ProfileEntity
import com.treno.app.data.entity.SavedMealEntity
import com.treno.app.data.entity.SavedMealItemEntity
import com.treno.app.data.entity.ShoppingItemEntity
import com.treno.app.data.entity.UserRecipeEntity
import com.treno.app.data.entity.SessionEntity
import com.treno.app.data.entity.SessionExerciseEntity
import com.treno.app.data.entity.SetEntryEntity
import com.treno.app.data.entity.StandardPlanDayEntity
import com.treno.app.data.entity.StandardPlanEntity
import com.treno.app.data.entity.TypeExerciseEntity
import com.treno.app.data.entity.UnexpectedEventEntity
import com.treno.app.data.model.DayStatus
import com.treno.app.data.model.EventAction
import com.treno.app.data.model.ExerciseDraft
import com.treno.app.data.model.ExerciseSaveResult
import com.treno.app.data.model.FuenteAlimento
import com.treno.app.data.model.NivelActividad
import com.treno.app.data.model.ObjetivoNutricion
import com.treno.app.data.model.OrigenComida
import com.treno.app.data.model.RestriccionNutricion
import com.treno.app.data.model.SensacionEntrenamiento
import com.treno.app.data.model.Sexo
import com.treno.app.data.model.TipoComida
import com.treno.app.data.model.TipoRegistro
import com.treno.app.data.model.WeightUnit
import com.treno.app.data.model.WorkoutType
import com.treno.app.data.model.normalizeWorkoutTypes
import java.time.Instant
import com.treno.app.data.nutrition.ApproxFoodSource
import com.treno.app.data.nutrition.AssistantConfirmItem
import com.treno.app.data.nutrition.AssistantFoodItem
import com.treno.app.data.nutrition.BarcodeLookupResult
import com.treno.app.data.nutrition.ComidaGuardada
import com.treno.app.data.nutrition.CsvNutricion
import com.treno.app.data.nutrition.WeeklyNutritionSummary
import com.treno.app.data.nutrition.generarCsvNutricion
import com.treno.app.data.nutrition.normalizarCodigoBarras
import com.treno.app.data.nutrition.resumenNutricionSemanal
import com.treno.app.data.nutrition.CustomFoodInput
import com.treno.app.data.nutrition.DayDiary
import com.treno.app.data.nutrition.FiltroMisAlimentos
import com.treno.app.data.nutrition.FoodDataSource
import com.treno.app.data.nutrition.FoodSearchResult
import com.treno.app.data.nutrition.ItemCompra
import com.treno.app.data.nutrition.MealInterpretation
import com.treno.app.data.nutrition.MealTotals
import com.treno.app.data.nutrition.NutritionInsights
import com.treno.app.data.nutrition.OpenFoodFactsSource
import com.treno.app.data.nutrition.ParsedFood
import com.treno.app.data.nutrition.PeriodoPromedio
import com.treno.app.data.nutrition.PlanGuardado
import com.treno.app.data.nutrition.PlanComida
import com.treno.app.data.nutrition.PlanDia
import com.treno.app.data.nutrition.PlatoPlan
import com.treno.app.data.nutrition.sustituirComidaDelDia
import com.treno.app.data.nutrition.RecipeBook
import com.treno.app.data.nutrition.Receta
import com.treno.app.data.nutrition.UserRecipeInput
import com.treno.app.data.nutrition.UsdaFoodSource
import com.treno.app.data.nutrition.aReceta
import com.treno.app.data.nutrition.agregarIngredientes
import com.treno.app.data.nutrition.buildDayDiary
import com.treno.app.data.nutrition.calcularPromedio
import com.treno.app.data.nutrition.calcularProyeccion
import com.treno.app.data.nutrition.calcularRacha
import com.treno.app.data.nutrition.construirDiasNutricion
import com.treno.app.data.nutrition.cocinaParaDia
import com.treno.app.data.nutrition.encodeAntojosPorDia
import com.treno.app.data.nutrition.parseAntojosPorDia
import com.treno.app.data.nutrition.recetasDeCocina
import com.treno.app.data.nutrition.SugerenciasRegistroRapido
import com.treno.app.data.nutrition.TipoDiaEntreno
import com.treno.app.data.nutrition.sugerenciasRegistroRapido
import com.treno.app.data.nutrition.filtrarMisAlimentos
import com.treno.app.data.nutrition.generarPlan
import com.treno.app.data.nutrition.gramosPara
import com.treno.app.data.nutrition.lineasNoVacias
import com.treno.app.data.nutrition.macroPorGramos
import com.treno.app.data.nutrition.normalizarAlimento
import com.treno.app.data.nutrition.nutritionTargetFor
import com.treno.app.data.nutrition.parseMealPhrase
import com.treno.app.data.nutrition.parsearFragmento
import com.treno.app.data.nutrition.platoDesdeComidaGuardada
import com.treno.app.data.nutrition.platoDesdeReceta
import com.treno.app.data.nutrition.racionesParaObjetivo
import com.treno.app.data.nutrition.rankFoods
import com.treno.app.data.nutrition.recetaPermitida
import com.treno.app.data.nutrition.recomendacionesDiarias
import com.treno.app.data.nutrition.recomendacionesSemanales
import com.treno.app.data.nutrition.redondear1
import com.treno.app.data.nutrition.resolverAlimento
import com.treno.app.data.nutrition.siguienteAlternativa
import com.treno.app.data.nutrition.claveDeComida
import com.treno.app.data.nutrition.tipoComidaPorHora
import com.treno.app.data.nutrition.validarRecetaPropia
import com.treno.app.data.nutrition.variantesBusqueda
import kotlin.math.roundToInt
import com.treno.app.data.reminder.MealReminderConfig
import com.treno.app.data.reminder.MealReminderSlot
import com.treno.app.data.reminder.aEntidad
import com.treno.app.data.reminder.aSlot
import com.treno.app.data.reminder.asegurarSlots
import com.treno.app.data.seed.ExerciseSeed
import com.treno.app.data.seed.FoodSeed
import com.treno.app.data.session.SetInput
import com.treno.app.data.session.restOvertimeSeconds
import kotlin.math.ceil
import com.treno.app.data.library.validateExerciseName
import com.treno.app.data.plan.decodeWeekSnapshot
import com.treno.app.data.plan.encodeWeekSnapshot
import com.treno.app.data.plan.isActiveTraining
import com.treno.app.data.plan.isSunday
import com.treno.app.data.plan.shiftWeekForEvent
import com.treno.app.data.plan.weekMonday
import com.treno.app.data.progress.NewPr
import com.treno.app.data.progress.PESO_REFERENCIA_KG
import com.treno.app.data.progress.WeeklySummary
import com.treno.app.data.progress.estimateBodyComposition
import com.treno.app.data.progress.estimateMuscleKg
import com.treno.app.data.progress.newPrsForSession
import com.treno.app.data.progress.weekVolumeKg
import com.treno.app.data.progress.weeklyActivitySeries
import com.treno.app.data.progress.weeklySummaryFor
import com.treno.app.data.session.nextSetNumber
import com.treno.app.data.session.planSessionExercises
import java.io.File
import java.time.LocalDate
import java.time.ZoneId
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.withContext

/** Capa única de acceso a datos locales: la UI no habla directamente con Room. */
class TrenoRepository(
    private val database: TrenoDatabase,
    private val foodRemote: FoodDataSource = OpenFoodFactsSource(),
    private val foodApprox: ApproxFoodSource = UsdaFoodSource(),
) {
    private val dao = database.dao()

    val profile: Flow<ProfileEntity?> = dao.observeProfile()
    val exercises: Flow<List<ExerciseEntity>> = dao.observeExercises()
    val sessions: Flow<List<SessionEntity>> = dao.observeSessions()
    val standardPlan: Flow<StandardPlanEntity?> = dao.observeStandardPlan()
    val standardPlanDays: Flow<List<StandardPlanDayEntity>> = dao.observeStandardPlanDays()
    val typeExercises: Flow<List<TypeExerciseEntity>> = dao.observeTypeExercises()
    val activeSession: Flow<SessionEntity?> = dao.observeActiveSession()
    val allSets: Flow<List<SetEntryEntity>> = dao.observeAllSets()
    val allSessionExercises: Flow<List<SessionExerciseEntity>> = dao.observeAllSessionExercises()
    val dayPresets: Flow<List<DayPresetEntity>> = dao.observeDayPresets()
    val bodyEntries: Flow<List<BodyEntryEntity>> = dao.observeBodyEntries()

    suspend fun initialize() = database.withTransaction {
        dao.ensureSeed()
        ensureExerciseSeed()
        ensureFoodSeed()
        ensureMealReminderSlots()
    }

    /**
     * Añade a instalaciones existentes los ejercicios nuevos del catálogo (sin tocar los
     * que el usuario haya editado/eliminado ni duplicar por nombre) y los suma a los
     * habituales de su tipo si ya había habituales configurados.
     */
    private suspend fun ensureExerciseSeed() {
        val actuales = dao.exercises()
        val existentes = actuales.map { it.nombre.trim().lowercase() }.toSet()
        val faltan = ExerciseSeed.addedList().filter { it.nombre.trim().lowercase() !in existentes }
        if (faltan.isEmpty()) return
        val maxOrden = dao.maxExerciseOrder()
        val nuevas = faltan.mapIndexed { index, exercise ->
            exercise.copy(id = 0L, orden = maxOrden + index + 1)
        }
        dao.insertExercises(nuevas)
        val hayHabituales = dao.typeExerciseCount() > 0
        if (hayHabituales) {
            val porNombreTipo = dao.exercises().associateBy {
                it.nombre.trim().lowercase() + "|" + it.tipo.name
            }
            val guardadas = nuevas.mapNotNull { nueva ->
                porNombreTipo[nueva.nombre.trim().lowercase() + "|" + nueva.tipo.name]
            }
            val mappings = guardadas
                .filter { it.tipo != WorkoutType.DESCANSO }
                .map { TypeExerciseEntity(tipo = it.tipo, exerciseId = it.id, orden = it.orden) }
            if (mappings.isNotEmpty()) dao.insertTypeExercises(mappings)
        }
    }

    suspend fun allExercises(): List<ExerciseEntity> = dao.exercises()

    /** Siembra la biblioteca local y añade a instalaciones existentes los alimentos nuevos del seed. */
    private suspend fun ensureFoodSeed() {
        val existentes = if (dao.foodItemCount() == 0) emptySet() else {
            dao.allFoodItems()
                .filter { it.fuente == FuenteAlimento.LOCAL }
                .map { it.nombreNormalizado + "|" + it.pais.orEmpty() }
                .toSet()
        }
        val faltan = FoodSeed.seedList().filter { (it.nombreNormalizado + "|" + it.pais.orEmpty()) !in existentes }
        if (faltan.isNotEmpty()) dao.insertFoodItems(faltan)
    }

    /**
     * Busca alimentos en la biblioteca local/caché y, si hay red, en Open Food Facts
     * (filtrando por el país del perfil y con reintento mundial). Los resultados remotos
     * se guardan en la caché local para futuras búsquedas sin conexión.
     */
    suspend fun searchFoods(
        query: String,
        pais: String?,
        useNetwork: Boolean = true,
    ): FoodSearchResult = withContext(Dispatchers.IO) {
        val texto = query.trim()
        if (texto.isBlank()) return@withContext FoodSearchResult()
        val cacheados = dao.allFoodItems()
        var remotos = emptyList<FoodItemEntity>()
        var errorRed: Throwable? = null
        var exitoRed = false
        var aproximado = false
        var falloAproximado = false
        if (useNetwork && texto.length >= 2) {
            try {
                remotos = foodRemote.search(texto, pais, limit = 20)
                exitoRed = true
                // Si no está en la biblioteca/recetario ni en Open Food Facts, se busca un
                // valor aproximado de internet (USDA FoodData Central) para el plato.
                if (remotos.isEmpty()) {
                    try {
                        val aprox = foodApprox.search(texto, limit = 5)
                        if (aprox.isNotEmpty()) {
                            remotos = aprox
                            aproximado = true
                        }
                    } catch (_: Exception) {
                        falloAproximado = true
                    }
                }
            } catch (e: Exception) {
                // Si Open Food Facts no responde, se intenta igualmente el aproximado de
                // internet (USDA); con el móvil sin conexión ambos fallan enseguida.
                try {
                    val aprox = foodApprox.search(texto, limit = 5)
                    if (aprox.isNotEmpty()) {
                        remotos = aprox
                        aproximado = true
                        exitoRed = true
                    } else {
                        errorRed = e
                        falloAproximado = true
                    }
                } catch (_: Exception) {
                    errorRed = e
                    falloAproximado = true
                }
            }
        }
        val biblioteca = cacheados.toMutableList()
        remotos.forEach { remoto ->
            val existente = biblioteca.firstOrNull { actual ->
                (!actual.codigoBarras.isNullOrBlank() && actual.codigoBarras == remoto.codigoBarras) ||
                    (actual.fuente == FuenteAlimento.OPEN_FOOD_FACTS &&
                        remoto.fuente == FuenteAlimento.OPEN_FOOD_FACTS &&
                        actual.nombreNormalizado == remoto.nombreNormalizado &&
                        actual.pais == remoto.pais) ||
                    (actual.fuente == FuenteAlimento.USDA &&
                        remoto.fuente == FuenteAlimento.USDA &&
                        actual.nombreNormalizado == remoto.nombreNormalizado)
            }
            if (existente != null) {
                val actualizado = remoto.copy(
                    id = existente.id,
                    esFavorito = existente.esFavorito,
                    vecesUsado = existente.vecesUsado,
                    ultimoUsoMillis = existente.ultimoUsoMillis,
                )
                dao.upsertFoodItem(actualizado)
                biblioteca[biblioteca.indexOf(existente)] = actualizado
            } else {
                val id = dao.upsertFoodItem(remoto)
                biblioteca += remoto.copy(id = id)
            }
        }
        val ordenados = rankFoods(biblioteca, texto, pais)
        val aviso = when {
            ordenados.isNotEmpty() && aproximado ->
                "Resultado aproximado de internet (USDA FoodData Central): «$texto» no está en tu biblioteca ni en Open Food Facts. Ajusta la porción a tu plato."
            ordenados.isNotEmpty() && errorRed != null && !exitoRed ->
                "Sin conexión con Open Food Facts: se muestran resultados guardados en el teléfono."
            ordenados.isEmpty() && errorRed != null ->
                "No se pudo conectar con Open Food Facts y no hay resultados guardados para «$texto»."
            ordenados.isEmpty() && exitoRed && falloAproximado ->
                "Sin resultados para «$texto» y no se pudo consultar el aproximado de internet. Prueba más tarde o con otro nombre."
            ordenados.isEmpty() && exitoRed ->
                "Sin resultados para «$texto» en la biblioteca, Open Food Facts ni el aproximado de internet. Prueba con otro nombre, revisa tu país o créalo como alimento propio."
            else -> null
        }
        FoodSearchResult(
            items = ordenados,
            fromNetwork = remotos.isNotEmpty(),
            aproximado = aproximado && ordenados.isNotEmpty(),
            aviso = aviso,
        )
    }

    /**
     * Busca un producto por código de barras: primero en la biblioteca/caché local y, si no
     * está, en Open Food Facts (solo se envía el código). El resultado remoto queda cacheado.
     */
    suspend fun lookupBarcode(
        rawCode: String,
        pais: String? = null,
        useNetwork: Boolean = true,
    ): BarcodeLookupResult = withContext(Dispatchers.IO) {
        val codigo = normalizarCodigoBarras(rawCode)
            ?: return@withContext BarcodeLookupResult(
                aviso = "Código no válido: escribe entre 8 y 14 dígitos, sin letras.",
            )
        val cacheado = dao.allFoodItems().firstOrNull { it.codigoBarras == codigo }
        if (cacheado != null) {
            return@withContext BarcodeLookupResult(food = cacheado, fromCache = true)
        }
        if (!useNetwork) {
            return@withContext BarcodeLookupResult(
                aviso = "Sin conexión y ese código aún no está guardado en el teléfono. Prueba a buscar el producto por nombre.",
            )
        }
        try {
            val remoto = foodRemote.lookupBarcode(codigo)
            if (remoto == null) {
                BarcodeLookupResult(
                    aviso = "No encontramos ese código en Open Food Facts o el producto no tiene datos de calorías.",
                )
            } else {
                val entidad = remoto.copy(codigoBarras = remoto.codigoBarras ?: codigo)
                val id = dao.upsertFoodItem(entidad)
                BarcodeLookupResult(food = entidad.copy(id = id), fromCache = false)
            }
        } catch (_: Exception) {
            BarcodeLookupResult(
                aviso = "No se pudo consultar Open Food Facts. Revisa la conexión e inténtalo de nuevo.",
            )
        }
    }

    // ---- Diario de comidas (N1) ----

    suspend fun dayDiary(fecha: Long): DayDiary = database.withTransaction {
        val comidas = dao.mealEntriesForDate(fecha)
        val items = dao.mealItemsForDate(fecha)
        buildDayDiary(fecha, comidas, items)
    }

    /**
     * Añade un alimento a una comida del día (reutiliza la comida de ese tipo si ya existe).
     * Calcula kcal/macros/fibra según [gramos] y marca el alimento como usado (recientes).
     */
    suspend fun addMealItem(
        fecha: Long,
        tipoComida: TipoComida,
        foodId: Long,
        cantidad: Double,
        unidad: String,
        gramos: Double,
    ): Long = database.withTransaction {
        if (cantidad <= 0.0 || gramos <= 0.0) return@withTransaction 0L
        val food = dao.foodItem(foodId) ?: return@withTransaction 0L
        val ahora = System.currentTimeMillis()
        val comida = dao.mealEntryFor(fecha, tipoComida) ?: MealEntryEntity(
            fecha = fecha,
            tipoComida = tipoComida,
            horaMillis = ahora,
            descripcion = "",
            origen = OrigenComida.MANUAL,
            createdAt = ahora,
        ).let { it.copy(id = dao.insertMealEntry(it)) }
        val itemId = dao.insertMealItem(
            MealItemEntity(
                mealId = comida.id,
                foodId = food.id,
                nombre = food.nombre,
                cantidad = redondear1(cantidad),
                unidad = unidad.trim().take(30).ifBlank { "g" },
                gramos = redondear1(gramos),
                kcal = redondear1(macroPorGramos(food.kcal100, gramos)),
                proteG = redondear1(macroPorGramos(food.prote100, gramos)),
                carbG = redondear1(macroPorGramos(food.carb100, gramos)),
                grasG = redondear1(macroPorGramos(food.grasa100, gramos)),
                fibraG = redondear1(macroPorGramos(food.fibra100, gramos)),
                fuente = food.fuente,
                createdAt = ahora,
            )
        )
        dao.markFoodUsed(food.id, ahora)
        itemId
    }

    /** Corrige los gramos de una serie registrada en el diario (recalcula nutrientes proporcionalmente). */
    suspend fun updateMealItem(itemId: Long, gramosNuevos: Double): Boolean = database.withTransaction {
        val item = dao.mealItem(itemId) ?: return@withTransaction false
        val gramos = redondear1(gramosNuevos)
        if (gramos <= 0.0) return@withTransaction false
        val factor = gramos / item.gramos.coerceAtLeast(0.001)
        dao.upsertMealItem(
            item.copy(
                cantidad = gramos,
                unidad = "g",
                gramos = gramos,
                kcal = redondear1(item.kcal * factor),
                proteG = redondear1(item.proteG * factor),
                carbG = redondear1(item.carbG * factor),
                grasG = redondear1(item.grasG * factor),
                fibraG = redondear1(item.fibraG * factor),
            )
        )
        true
    }

    /** Borra un alimento registrado; si la comida queda vacía, borra también la comida. */
    suspend fun deleteMealItem(itemId: Long) = database.withTransaction {
        val item = dao.mealItem(itemId) ?: return@withTransaction
        dao.deleteMealItem(itemId)
        if (dao.mealItemsForMeal(item.mealId).isEmpty()) dao.deleteMealEntry(item.mealId)
    }

    /** Tipo de día (entrenamiento o descanso) según el plan; null si no hay plan para esa fecha. */
    suspend fun tipoDiaEntreno(fecha: Long): TipoDiaEntreno? = withContext(Dispatchers.IO) {
        val dia = dao.planDay(fecha) ?: return@withContext null
        com.treno.app.data.nutrition.tipoDiaEntreno(dia.tipos)
    }

    /** Favoritos y alimentos registrados ayer para el registro rápido del diario. */
    suspend fun quickFoodSuggestions(ayerFecha: Long): SugerenciasRegistroRapido = withContext(Dispatchers.IO) {
        val foods = dao.allFoodItems()
        val idsAyer = dao.mealItemsForDate(ayerFecha)
            .sortedByDescending { it.createdAt }
            .mapNotNull { it.foodId }
        sugerenciasRegistroRapido(foods, idsAyer)
    }

    private suspend fun copiarComidaEnTransaccion(
        origenFecha: Long,
        origenTipo: TipoComida,
        destinoFecha: Long,
        destinoTipo: TipoComida,
    ): List<Long> {
        val origen = dao.mealEntryFor(origenFecha, origenTipo) ?: return emptyList()
        val items = dao.mealItemsForMeal(origen.id)
        if (items.isEmpty()) return emptyList()
        val ahora = System.currentTimeMillis()
        val destino = insertarOActualizarComidaDia(
            destinoFecha, destinoTipo, origen.origen, origen.descripcion, ahora,
        )
        val ids = mutableListOf<Long>()
        for (item in items) {
            val nuevoId = dao.insertMealItem(
                item.copy(
                    id = 0L,
                    mealId = destino.id,
                    createdAt = ahora,
                )
            )
            item.foodId?.let { fid -> dao.markFoodUsed(fid, ahora) }
            ids += nuevoId
        }
        return ids
    }

    /** Copia todos los alimentos de una comida a otra fecha/comida (sumándose a lo que ya haya). */
    suspend fun copyMeal(
        origenFecha: Long,
        origenTipo: TipoComida,
        destinoFecha: Long,
        destinoTipo: TipoComida,
    ): List<Long> = database.withTransaction {
        if (origenFecha == destinoFecha && origenTipo == destinoTipo) return@withTransaction emptyList()
        copiarComidaEnTransaccion(origenFecha, origenTipo, destinoFecha, destinoTipo)
    }

    /** Copia un día completo del diario a otra fecha (cada comida mantiene su tipo). */
    suspend fun copyDay(origenFecha: Long, destinoFecha: Long): List<Long> = database.withTransaction {
        if (origenFecha == destinoFecha) return@withTransaction emptyList()
        val comidas = dao.mealEntriesForDate(origenFecha).sortedBy { it.tipoComida.ordinal }
        val ids = mutableListOf<Long>()
        for (comida in comidas) {
            ids += copiarComidaEnTransaccion(origenFecha, comida.tipoComida, destinoFecha, comida.tipoComida)
        }
        ids
    }

    /**
     * Mueve un alimento registrado a otra comida del mismo día (reutiliza la comida de
     * destino si existe). Si la comida de origen queda vacía, se elimina su cabecera.
     */
    suspend fun moveMealItem(itemId: Long, tipoDestino: TipoComida): Boolean = database.withTransaction {
        val item = dao.mealItem(itemId) ?: return@withTransaction false
        val origen = dao.mealEntry(item.mealId) ?: return@withTransaction false
        if (origen.tipoComida == tipoDestino) return@withTransaction false
        val ahora = System.currentTimeMillis()
        val destino = dao.mealEntryFor(origen.fecha, tipoDestino) ?: MealEntryEntity(
            fecha = origen.fecha,
            tipoComida = tipoDestino,
            horaMillis = ahora,
            descripcion = "",
            origen = OrigenComida.MANUAL,
            createdAt = ahora,
        ).let { it.copy(id = dao.insertMealEntry(it)) }
        dao.upsertMealItem(item.copy(mealId = destino.id))
        if (dao.mealItemsForMeal(origen.id).isEmpty()) dao.deleteMealEntry(origen.id)
        true
    }

    /** Marca o desmarca un alimento como favorito; devuelve el estado nuevo. */
    suspend fun toggleFoodFavorite(foodId: Long): Boolean? = database.withTransaction {
        val food = dao.foodItem(foodId) ?: return@withTransaction null
        val nuevo = !food.esFavorito
        dao.setFoodFavorite(foodId, nuevo)
        nuevo
    }

    /** Crea un alimento propio (valores por 100 g/ml). Devuelve null si no es válido o ya existe. */
    suspend fun addCustomFood(input: CustomFoodInput): Long? = database.withTransaction {
        val nombre = input.nombre.trim().take(80)
        val kcal = input.kcal100.takeIf { it.isFinite() && it > 0.0 } ?: return@withTransaction null
        if (nombre.isBlank()) return@withTransaction null
        val normalizado = normalizarAlimento(nombre)
        if (dao.allFoodItems().any { it.fuente == FuenteAlimento.USUARIO && it.nombreNormalizado == normalizado }) {
            return@withTransaction null
        }
        val unidad = input.unidadHabitual?.trim()?.take(20)?.takeIf { it.isNotBlank() }
        val gramosUnidad = input.gramosPorUnidad?.takeIf { unidad != null && it.isFinite() && it > 0.0 }
        val id = dao.upsertFoodItem(
            FoodItemEntity(
                nombre = nombre,
                nombreNormalizado = normalizado,
                pais = null,
                fuente = FuenteAlimento.USUARIO,
                porcionBaseGramos = 100.0,
                kcal100 = redondear1(kcal.coerceAtMost(900.0)),
                prote100 = redondear1(input.prote100.coerceIn(0.0, 100.0)),
                carb100 = redondear1(input.carb100.coerceIn(0.0, 100.0)),
                grasa100 = redondear1(input.grasa100.coerceIn(0.0, 100.0)),
                fibra100 = redondear1(input.fibra100.coerceIn(0.0, 100.0)),
                unidadHabitual = unidad,
                gramosPorUnidad = gramosUnidad?.let { redondear1(it) },
                actualizadoMillis = System.currentTimeMillis(),
            )
        )
        id
    }

    suspend fun myFoods(
        filtro: FiltroMisAlimentos,
        query: String = "",
    ): List<FoodItemEntity> = withContext(Dispatchers.IO) {
        filtrarMisAlimentos(dao.allFoodItems(), filtro, query)
    }

    // ---- Asistente de comidas por texto y voz (N2) ----

    suspend fun foodItem(id: Long): FoodItemEntity? = dao.foodItem(id)

    /**
     * Interpreta una frase («dos arepas con queso», «200 g de arroz con pollo»…) sin IA externa:
     * el análisis es local y cada alimento se resuelve contra la biblioteca local, los propios,
     * la caché y, si hace falta, Open Food Facts (solo se envía el nombre del alimento).
     */
    suspend fun interpretMeal(
        input: String,
        pais: String?,
        hora: Int,
        origen: OrigenComida,
        useNetwork: Boolean = true,
    ): MealInterpretation = withContext(Dispatchers.IO) {
        val frase = input.trim()
        val parsed = parseMealPhrase(frase, hora)
        if (parsed == null || parsed.alimentos.isEmpty()) {
            return@withContext MealInterpretation(
                original = frase,
                tipoComida = parsed?.tipoComida ?: tipoComidaPorHora(hora),
                origen = origen,
                items = emptyList(),
                aviso = "No he reconocido ningún alimento. Prueba con «dos arepas con queso» o «200 g de arroz con pollo».",
            )
        }
        val tipo = parsed.tipoComida ?: tipoComidaPorHora(hora)
        val todos = dao.allFoodItems()
        val alias = dao.allFoodAliases().associate { it.alias to it.foodId }
        val items = mutableListOf<AssistantFoodItem>()
        var aviso: String? = null
        var clave = 0
        for (pf in parsed.alimentos) {
            val resuelto = resolverFraseAlimento(pf, todos, alias, pais, useNetwork, clave)
            items += resuelto.first
            clave += resuelto.first.size
            if (aviso == null) aviso = resuelto.second
        }
        MealInterpretation(original = frase, tipoComida = tipo, origen = origen, items = items, aviso = aviso)
    }

    private suspend fun resolverFraseAlimento(
        pf: ParsedFood,
        todos: List<FoodItemEntity>,
        alias: Map<String, Long>,
        pais: String?,
        useNetwork: Boolean,
        claveInicio: Int,
    ): Pair<List<AssistantFoodItem>, String?> {
        val aliasId = alias[normalizarAlimento(pf.nombre)]
        val local = resolverAlimento(todos, pf.nombre, pais, aliasId)
        if (local.food != null || local.candidatos.isNotEmpty()) {
            return listOf(construirItemAsistente(claveInicio, pf, local.food, local.candidatos, local.ambiguo)) to null
        }
        // «dos huevos revueltos con una arepa»: si el plato completo no existe, resolver por partes.
        // (Antes de trocear, «arepa con queso» o «arroz con pollo» ya se habrían encontrado enteros.)
        if (pf.nombre.contains(" con ")) {
            val partes = pf.textoOriginal.split(Regex("\\bcon\\b", RegexOption.IGNORE_CASE))
                .map { it.trim() }.filter { it.isNotBlank() }
            if (partes.size >= 2) {
                val sub = partes.mapNotNull { parsearFragmento(it) }.filter { it.nombre.isNotBlank() }
                if (sub.size >= 2) {
                    val salida = mutableListOf<AssistantFoodItem>()
                    var aviso: String? = null
                    var clave = claveInicio
                    for (parte in sub) {
                        val r = resolverFraseAlimento(parte, todos, alias, pais, useNetwork, clave)
                        salida += r.first
                        if (aviso == null) aviso = r.second
                        clave += r.first.size
                    }
                    return salida to aviso
                }
            }
        }
        // Caché local + Open Food Facts (searchFoods guarda lo remoto en la caché)
        var opciones: List<FoodItemEntity> = emptyList()
        var aviso: String? = null
        if (useNetwork) {
            val res = runCatching { searchFoods(pf.nombre, pais, useNetwork = true) }.getOrNull()
            if (res != null) {
                opciones = res.items
                aviso = res.aviso
            }
        }
        if (opciones.isEmpty()) {
            var cacheados = rankFoods(todos, pf.nombre, pais, limit = 6)
            if (cacheados.isEmpty()) {
                for (variante in variantesBusqueda(normalizarAlimento(pf.nombre)).drop(1)) {
                    cacheados = rankFoods(todos, variante, pais, limit = 6)
                    if (cacheados.isNotEmpty()) break
                }
            }
            opciones = cacheados
        }
        if (opciones.isEmpty()) {
            return listOf(construirItemAsistente(claveInicio, pf, null, emptyList(), false)) to
                (aviso ?: "No he encontrado «${pf.nombre}». Puedes crearlo como alimento propio.")
        }
        val top = opciones.first()
        return listOf(construirItemAsistente(claveInicio, pf, top, opciones.take(5), false)) to aviso
    }

    private fun construirItemAsistente(
        clave: Int,
        pf: ParsedFood,
        food: FoodItemEntity?,
        candidatos: List<FoodItemEntity>,
        ambiguo: Boolean,
    ): AssistantFoodItem {
        val elegido = if (ambiguo) null else food
        val gramos = elegido?.let { gramosPara(it, pf.cantidad, pf.unidad, pf.tamano) }
        return AssistantFoodItem(
            clave = clave,
            textoOriginal = pf.textoOriginal,
            nombreBuscado = pf.nombre,
            cantidad = pf.cantidad,
            unidad = pf.unidad,
            tamano = pf.tamano,
            food = elegido,
            gramos = gramos,
            candidatos = candidatos,
            eligiendo = ambiguo,
        )
    }

    /**
     * Confirma la vista previa del asistente: añade los alimentos a la comida del día
     * (reutiliza la comida de ese tipo si ya existe), marca su uso y recuerda los alias.
     */
    suspend fun confirmAssistantMeal(
        fecha: Long,
        tipoComida: TipoComida,
        origen: OrigenComida,
        descripcion: String,
        items: List<AssistantConfirmItem>,
    ): Int = database.withTransaction {
        val validos = items.filter { it.gramos > 0.0 && it.foodId > 0L }
        if (validos.isEmpty()) return@withTransaction 0
        val ahora = System.currentTimeMillis()
        val desc = descripcion.trim().take(200)
        val existente = dao.mealEntryFor(fecha, tipoComida)
        val comida = if (existente != null) {
            val descPrevia = existente.descripcion.trim()
            val nuevaDesc = when {
                desc.isBlank() -> descPrevia
                descPrevia.isBlank() || descPrevia == desc -> desc
                else -> (descPrevia + " · " + desc).take(300)
            }
            val nuevoOrigen = if (existente.origen == OrigenComida.MANUAL) origen else existente.origen
            val actualizada = existente.copy(descripcion = nuevaDesc, origen = nuevoOrigen)
            dao.updateMealEntry(actualizada)
            actualizada
        } else {
            MealEntryEntity(
                fecha = fecha,
                tipoComida = tipoComida,
                horaMillis = ahora,
                descripcion = desc,
                origen = origen,
                createdAt = ahora,
            ).let { it.copy(id = dao.insertMealEntry(it)) }
        }
        var agregados = 0
        for (item in validos) {
            val food = dao.foodItem(item.foodId) ?: continue
            val gramos = redondear1(item.gramos)
            dao.insertMealItem(
                MealItemEntity(
                    mealId = comida.id,
                    foodId = food.id,
                    nombre = food.nombre,
                    cantidad = redondear1(item.cantidad),
                    unidad = item.unidad.trim().take(30).ifBlank { "g" },
                    gramos = gramos,
                    kcal = redondear1(macroPorGramos(food.kcal100, gramos)),
                    proteG = redondear1(macroPorGramos(food.prote100, gramos)),
                    carbG = redondear1(macroPorGramos(food.carb100, gramos)),
                    grasG = redondear1(macroPorGramos(food.grasa100, gramos)),
                    fibraG = redondear1(macroPorGramos(food.fibra100, gramos)),
                    fuente = food.fuente,
                    createdAt = ahora,
                )
            )
            dao.markFoodUsed(food.id, ahora)
            val alias = normalizarAlimento(item.nombreBuscado)
            if (alias.isNotBlank()) {
                dao.upsertFoodAlias(FoodAliasEntity(alias = alias, foodId = food.id, createdAt = ahora))
            }
            agregados++
        }
        agregados
    }

    // ---- Recordatorios de comidas y recetario (N4/N5) ----

    /** Genera las franjas de recordatorio por defecto (según comidas/día e historial) si faltan o cambiaron. */
    private suspend fun ensureMealReminderSlots(): List<MealReminderSlot> {
        val perfil = dao.profile()
        val comidasPorDia = perfil?.comidasPorDia ?: 3
        val actuales = dao.allMealReminders().map { it.aSlot() }
        val slots = asegurarSlots(comidasPorDia, actuales, dao.allMealEntries())
        if (slots.map { it.aEntidad() } != actuales.map { it.aEntidad() }) {
            dao.deleteAllMealReminders()
            dao.insertMealRemindersRaw(slots.map { it.aEntidad() })
        }
        return slots
    }

    suspend fun mealReminderConfig(): MealReminderConfig = database.withTransaction {
        val perfil = dao.profile()
        val slots = ensureMealReminderSlots()
        MealReminderConfig(
            activo = perfil?.recordatorioComidasActivo ?: false,
            slots = slots,
            comidasPorDia = (perfil?.comidasPorDia ?: 3).coerceIn(2, 6),
        )
    }

    suspend fun saveMealReminderConfig(
        activo: Boolean,
        slots: List<MealReminderSlot>,
    ): MealReminderConfig = database.withTransaction {
        val perfil = dao.profile() ?: ProfileEntity()
        dao.upsertProfile(perfil.copy(recordatorioComidasActivo = activo))
        val comidas = perfil.comidasPorDia.coerceIn(2, 6)
        val ordenados = slots.sortedBy { it.orden }
            .mapIndexed { i, slot -> com.treno.app.data.reminder.sanitizarSlot(slot, id = i, orden = i) }
        dao.deleteAllMealReminders()
        dao.insertMealRemindersRaw(ordenados.map { it.aEntidad() })
        MealReminderConfig(activo = activo, slots = ordenados, comidasPorDia = comidas)
    }

    /** Añade 1 ración de una receta del recetario como alimento registrado del diario. */
    suspend fun addRecipeToDiary(
        fecha: Long,
        tipoComida: TipoComida,
        receta: Receta,
    ): Long = database.withTransaction {
        val ahora = System.currentTimeMillis()
        val desc = "Receta: ${receta.nombre}".take(200)
        val existente = dao.mealEntryFor(fecha, tipoComida)
        val comida = if (existente != null) {
            val previa = existente.descripcion.trim()
            val nueva = when {
                previa.isBlank() || previa == desc -> desc
                else -> (previa + " · " + desc).take(300)
            }
            val actualizada = existente.copy(
                descripcion = nueva,
                origen = if (existente.origen == OrigenComida.MANUAL) OrigenComida.PLAN else existente.origen,
            )
            dao.updateMealEntry(actualizada)
            actualizada
        } else {
            MealEntryEntity(
                fecha = fecha,
                tipoComida = tipoComida,
                horaMillis = ahora,
                descripcion = desc,
                origen = OrigenComida.PLAN,
                createdAt = ahora,
            ).let { it.copy(id = dao.insertMealEntry(it)) }
        }
        dao.insertMealItem(
            MealItemEntity(
                mealId = comida.id,
                foodId = null,
                nombre = receta.nombre.take(80),
                cantidad = 1.0,
                unidad = "ración",
                gramos = 100.0,
                kcal = receta.kcal.toDouble(),
                proteG = receta.proteG.toDouble(),
                carbG = receta.carbG.toDouble(),
                grasG = receta.grasG.toDouble(),
                fibraG = receta.fibraG.toDouble(),
                fuente = FuenteAlimento.RECETA,
                createdAt = ahora,
            )
        )
    }

    // ---- Racha, promedio, proyección y recomendaciones (N3) ----

    /**
     * Calcula el resumen de nutrición para la pestaña: racha, promedios de 7/14/30 días,
     * proyección orientativa de peso y recomendaciones diarias/semanales según objetivo,
     * país, restricciones/alimentos evitados, entrenamiento de hoy y peso registrado.
     */
    suspend fun nutritionInsights(
        profile: ProfileEntity?,
        hoy: Long,
    ): NutritionInsights = withContext(Dispatchers.IO) {
        val target = nutritionTargetFor(profile)
        val dias = construirDiasNutricion(dao.allMealEntries(), dao.allMealItems())
        val racha = calcularRacha(dias, hoy)
        val promedios = PeriodoPromedio.entries.map { periodo ->
            calcularPromedio(dias, periodo, hoy, target?.kcal)
        }
        val promedio7 = promedios.first { it.periodo == PeriodoPromedio.DIAS_7 }
        val promedio30 = promedios.first { it.periodo == PeriodoPromedio.DIAS_30 }
        val proyeccion = target?.let { t ->
            calcularProyeccion(promedio7.mediaKcal.takeIf { promedio7.diasConRegistro > 0 }, t.tdee)
        }
        val diaHoy = dias.firstOrNull { it.fecha == hoy }
        val totalesHoy = MealTotals(
            kcal = diaHoy?.kcal ?: 0.0,
            proteG = diaHoy?.proteG ?: 0.0,
            carbG = diaHoy?.carbG ?: 0.0,
            grasG = diaHoy?.grasG ?: 0.0,
            fibraG = diaHoy?.fibraG ?: 0.0,
        )
        val zona = ZoneId.systemDefault()
        val sesionesHoy = dao.allSessions().filter { sesion ->
            Instant.ofEpochMilli(sesion.inicioMillis).atZone(zona).toLocalDate().toEpochDay() == hoy
        }
        val tiposHoy = sesionesHoy.flatMap { it.tipos.ifEmpty { listOf(it.tipo) } }.filter { it != WorkoutType.DESCANSO }
        val entrenoHoy = tiposHoy.isNotEmpty()
        val fuerzaHoy = tiposHoy.any { it != WorkoutType.CARDIO && it != WorkoutType.MOVILIDAD }
        val alimentos = dao.allFoodItems()
        val restricciones = profile?.restriccionesNutricion.orEmpty()
        val evitados = profile?.alimentosEvitados.orEmpty()
        val recHoy = recomendacionesDiarias(
            target = target,
            totalesHoy = totalesHoy,
            pais = profile?.pais,
            restricciones = restricciones,
            evitados = evitados,
            alimentos = alimentos,
            entrenoHoy = entrenoHoy,
            fuerzaHoy = fuerzaHoy,
            recetario = RecipeBook.recetas + recetasUsuarioComoReceta(),
            hoy = hoy,
        )
        val pesos = dao.allBodyEntries()
            .filter { (it.pesoKg ?: 0.0) > 0.0 }
            .sortedBy { it.fecha }
            .filter { it.fecha >= hoy - 35 }
        val pesoInicio = pesos.firstOrNull()
        val pesoFin = pesos.lastOrNull()
        val diasEntrePesos = if (pesoInicio != null && pesoFin != null) pesoFin.fecha - pesoInicio.fecha else 0L
        val recSemana = recomendacionesSemanales(
            objetivo = profile?.objetivoNutricion,
            objetivoKcal = target?.kcal,
            promedio7 = promedio7,
            racha = racha,
            pesoInicioKg = pesoInicio?.pesoKg,
            pesoFinKg = pesoFin?.pesoKg,
            diasEntrePesos = diasEntrePesos,
        )
        NutritionInsights(
            target = target,
            racha = racha,
            promedios = promedios,
            dias = dias,
            proyeccion = proyeccion,
            recomendacionesHoy = recHoy,
            recomendacionesSemana = recSemana,
        )
    }

    // ---- Comidas guardadas, recetario propio, plan de comidas y lista de la compra (N4) ----

    private suspend fun recetasUsuarioComoReceta(): List<Receta> = dao.allUserRecipes().map { it.aReceta() }

    suspend fun userRecipes(): List<Receta> = withContext(Dispatchers.IO) { recetasUsuarioComoReceta() }

    suspend fun addUserRecipe(input: UserRecipeInput): Long? = database.withTransaction {
        if (validarRecetaPropia(input) != null) return@withTransaction null
        dao.insertUserRecipe(
            UserRecipeEntity(
                nombre = input.nombre.trim().take(80),
                descripcion = input.descripcion.trim().take(160).ifBlank { "Receta propia" },
                raciones = input.raciones.coerceIn(1, 20),
                minutos = input.minutos.coerceIn(1, 600),
                ingredientesTexto = lineasNoVacias(input.ingredientesTexto).joinToString("\n"),
                pasosTexto = lineasNoVacias(input.pasosTexto).joinToString("\n"),
                kcal = input.kcal.coerceIn(1, 5000),
                proteG = input.proteG.coerceAtLeast(0),
                carbG = input.carbG.coerceAtLeast(0),
                grasG = input.grasG.coerceAtLeast(0),
                fibraG = input.fibraG.coerceAtLeast(0),
            )
        )
    }

    suspend fun deleteUserRecipe(recetaId: Long): Boolean = database.withTransaction {
        if (recetaId >= 0) return@withTransaction false
        dao.deleteUserRecipe(-recetaId)
        true
    }

    // Comidas guardadas
    suspend fun savedMeals(): List<ComidaGuardada> = withContext(Dispatchers.IO) {
        val comidas = dao.allSavedMeals()
        val items = dao.allSavedMealItems().groupBy { it.savedMealId }
        comidas.map { c ->
            ComidaGuardada(
                id = c.id,
                nombre = c.nombre,
                tipoComida = c.tipoComida,
                descripcion = c.descripcion,
                items = items[c.id].orEmpty().sortedBy { it.id },
            )
        }
    }

    /** Guarda los alimentos de una comida del diario como comida frecuente («mi desayuno habitual»). */
    suspend fun saveMealAsSaved(fecha: Long, tipoComida: TipoComida, nombre: String): Long? = database.withTransaction {
        val comida = dao.mealEntryFor(fecha, tipoComida) ?: return@withTransaction null
        val items = dao.mealItemsForMeal(comida.id)
        if (items.isEmpty()) return@withTransaction null
        val ahora = System.currentTimeMillis()
        val limpio = nombre.trim().take(60).ifBlank { "${tipoComida.label} habitual" }
        val id = dao.insertSavedMeal(
            SavedMealEntity(
                nombre = limpio,
                tipoComida = tipoComida,
                descripcion = comida.descripcion.take(120),
                createdAt = ahora,
            )
        )
        dao.insertSavedMealItemsRaw(
            items.map { item ->
                SavedMealItemEntity(
                    savedMealId = id,
                    foodId = item.foodId,
                    nombre = item.nombre,
                    cantidad = item.cantidad,
                    unidad = item.unidad,
                    gramos = item.gramos,
                    kcal = item.kcal,
                    proteG = item.proteG,
                    carbG = item.carbG,
                    grasG = item.grasG,
                    fibraG = item.fibraG,
                    fuente = item.fuente,
                    createdAt = ahora,
                )
            }
        )
        id
    }

    suspend fun deleteSavedMeal(id: Long) = database.withTransaction { dao.deleteSavedMeal(id) }

    /** Registra una comida guardada en un toque en la fecha y comida indicadas. Devuelve los alimentos añadidos. */
    suspend fun registerSavedMeal(fecha: Long, tipoComida: TipoComida, savedMealId: Long): Int = database.withTransaction {
        val guardada = dao.allSavedMeals().firstOrNull { it.id == savedMealId } ?: return@withTransaction 0
        val items = dao.allSavedMealItems().filter { it.savedMealId == savedMealId }
        if (items.isEmpty()) return@withTransaction 0
        val ahora = System.currentTimeMillis()
        val comida = insertarOActualizarComidaDia(
            fecha, tipoComida, OrigenComida.GUARDADA, guardada.nombre.take(120), ahora,
        )
        for (item in items) {
            dao.insertMealItem(
                MealItemEntity(
                    mealId = comida.id,
                    foodId = item.foodId,
                    nombre = item.nombre,
                    cantidad = item.cantidad,
                    unidad = item.unidad,
                    gramos = item.gramos,
                    kcal = item.kcal,
                    proteG = item.proteG,
                    carbG = item.carbG,
                    grasG = item.grasG,
                    fibraG = item.fibraG,
                    fuente = item.fuente,
                    createdAt = ahora,
                )
            )
            item.foodId?.let { fid -> dao.markFoodUsed(fid, ahora) }
        }
        items.size
    }

    private suspend fun insertarOActualizarComidaDia(
        fecha: Long,
        tipoComida: TipoComida,
        origen: OrigenComida,
        descripcion: String,
        ahora: Long,
    ): MealEntryEntity {
        val existente = dao.mealEntryFor(fecha, tipoComida)
        return if (existente != null) {
            val previa = existente.descripcion.trim()
            val nueva = when {
                descripcion.isBlank() -> previa
                previa.isBlank() || previa == descripcion -> descripcion
                else -> (previa + " · " + descripcion).take(300)
            }
            val actualizada = existente.copy(
                descripcion = nueva,
                origen = if (existente.origen == OrigenComida.MANUAL) origen else existente.origen,
            )
            dao.updateMealEntry(actualizada)
            actualizada
        } else {
            MealEntryEntity(
                fecha = fecha,
                tipoComida = tipoComida,
                horaMillis = ahora,
                descripcion = descripcion.take(200),
                origen = origen,
                createdAt = ahora,
            ).let { it.copy(id = dao.insertMealEntry(it)) }
        }
    }

    // Plan de comidas
    private suspend fun platosDisponibles(profile: ProfileEntity?, cocina: String? = null): List<PlatoPlan> {
        val restricciones = profile?.restriccionesNutricion.orEmpty()
        val evitados = profile?.alimentosEvitados.orEmpty()
        val todas = RecipeBook.recetas + recetasUsuarioComoReceta()
        val recetas = recetasDeCocina(todas, cocina)
            .filter { recetaPermitida(it, restricciones, evitados) }
            .map { platoDesdeReceta(it) }
        // Con una gastronomía concreta no se mezclan comidas guardadas de otro estilo.
        if (!cocina.isNullOrBlank()) return recetas
        val itemsPorGuardada = dao.allSavedMealItems().groupBy { it.savedMealId }
        val guardadas = dao.allSavedMeals().map { c ->
            val items = itemsPorGuardada[c.id].orEmpty()
            platoDesdeComidaGuardada(
                savedMealId = c.id,
                nombre = c.nombre,
                tipoComida = c.tipoComida,
                kcal = items.sumOf { it.kcal }.roundToInt(),
                proteG = items.sumOf { it.proteG }.roundToInt(),
                carbG = items.sumOf { it.carbG }.roundToInt(),
                grasG = items.sumOf { it.grasG }.roundToInt(),
                fibraG = items.sumOf { it.fibraG }.roundToInt(),
            )
        }
        return recetas + guardadas
    }

    suspend fun currentPlan(): PlanGuardado? = withContext(Dispatchers.IO) {
        val plan = dao.currentMealPlan() ?: return@withContext null
        PlanGuardado(plan, dao.mealPlanMeals(plan.id))
    }

    private fun filasPlanDesdeDia(planId: Long, diaPlan: PlanDia): List<MealPlanMealEntity> =
        diaPlan.comidas.mapIndexed { orden, comida ->
            MealPlanMealEntity(
                planId = planId,
                dia = diaPlan.dia,
                orden = orden,
                tipoComida = comida.tipoComida,
                etiqueta = comida.etiqueta,
                recetaId = comida.plato.recetaId,
                savedMealId = comida.plato.savedMealId,
                nombre = comida.plato.nombre,
                raciones = redondear1(comida.raciones),
                kcal = redondear1(comida.kcal),
                proteG = redondear1(comida.proteG),
                carbG = redondear1(comida.carbG),
                grasG = redondear1(comida.grasG),
                fibraG = redondear1(comida.fibraG),
                imagen = comida.plato.imagen,
            )
        }

    /**
     * Genera (y guarda, sustituyendo el anterior) un plan general de 1 o 7 días según el perfil.
     * Siempre tiene en cuenta TODAS las gastronomías del recetario; el enfoque en una cocina
     * concreta es solo para el antojo de hoy ([setTodayCravings]).
     */
    suspend fun generateMealPlan(
        dias: Int,
        profile: ProfileEntity?,
    ): PlanGuardado? = database.withTransaction {
        val target = nutritionTargetFor(profile) ?: return@withTransaction null
        val platos = platosDisponibles(profile)
        if (platos.isEmpty()) return@withTransaction null
        val nDias = if (dias <= 1) 1 else 7
        val generado = generarPlan(
            objetivoKcal = target.kcal,
            objetivoProteG = target.proteinG,
            objetivoCarbG = target.carbsG,
            objetivoGrasG = target.fatG,
            objetivoFibraG = target.fiberG,
            comidasPorDia = profile?.comidasPorDia ?: 3,
            dias = nDias,
            platos = platos,
            semilla = java.time.LocalDate.now().toEpochDay(),
        )
        if (generado.isEmpty()) return@withTransaction null
        dao.deleteAllMealPlans()
        val ahora = System.currentTimeMillis()
        val planId = dao.insertMealPlan(
            MealPlanEntity(
                nombre = if (nDias == 1) "Plan de 1 día" else "Plan de 7 días",
                creadoMillis = ahora,
                dias = nDias,
                objetivoKcal = target.kcal,
                objetivoProteG = target.proteinG,
                objetivoCarbG = target.carbsG,
                objetivoGrasG = target.fatG,
                objetivoFibraG = target.fiberG,
                cocina = null,
            )
        )
        // Un día del plan nunca debe repetir el mismo plato en dos comidas distintas.
        if (generado.any { dia -> dia.comidas.map { it.plato.clave }.distinct().size < dia.comidas.size }) {
            return@withTransaction null
        }
        val filas = generado.flatMap { dia -> filasPlanDesdeDia(planId, dia) }
        dao.insertMealPlanMeals(filas)
        val plan = dao.currentMealPlan()!!
        PlanGuardado(plan, dao.mealPlanMeals(plan.id))
    }

    /**
     * Antojo de gastronomía para un día concreto del plan ([dia] 0..6):
     * - Si no hay plan: solo se permite para el día de hoy (día 0) y crea un plan de 1 día.
     * - Si ya hay plan: sustituye ÚNICAMENTE ese día usando recetas de esa gastronomía y
     *   conserva el resto de días. Con [cocina] null se quita el antojo de ese día y vuelve a
     *   usar todas las gastronomías.
     * - Nunca repite el mismo plato dentro del día; devuelve null si no hay variedad suficiente.
     */
    suspend fun setCravingsForDay(dia: Int, cocina: String?, profile: ProfileEntity?): PlanGuardado? =
        database.withTransaction {
            val target = nutritionTargetFor(profile) ?: return@withTransaction null
            val diaSeguro = dia.coerceIn(0, 6)
            val antojo = cocina?.trim()?.takeIf { it.isNotBlank() }
            val actual = dao.currentMealPlan()
            if (actual == null && (diaSeguro != 0 || antojo == null)) return@withTransaction null
            val platos = platosDisponibles(profile, antojo)
            if (platos.isEmpty()) return@withTransaction null
            // Se genera hasta el día pedido para conservar la misma variación que el plan general.
            val generado = generarPlan(
                objetivoKcal = target.kcal,
                objetivoProteG = target.proteinG,
                objetivoCarbG = target.carbsG,
                objetivoGrasG = target.fatG,
                objetivoFibraG = target.fiberG,
                comidasPorDia = profile?.comidasPorDia ?: 3,
                dias = diaSeguro + 1,
                platos = platos,
                semilla = java.time.LocalDate.now().toEpochDay(),
            )
            val diaPlan = generado.getOrNull(diaSeguro) ?: return@withTransaction null
            if (diaPlan.comidas.map { it.plato.clave }.distinct().size < diaPlan.comidas.size) {
                return@withTransaction null
            }
            if (actual == null) {
                val cocinaHoy = antojo ?: return@withTransaction null
                val ahora = System.currentTimeMillis()
                val planId = dao.insertMealPlan(
                    MealPlanEntity(
                        nombre = "Plan de hoy · $cocinaHoy",
                        creadoMillis = ahora,
                        dias = 1,
                        objetivoKcal = target.kcal,
                        objetivoProteG = target.proteinG,
                        objetivoCarbG = target.carbsG,
                        objetivoGrasG = target.fatG,
                        objetivoFibraG = target.fiberG,
                        cocina = cocinaHoy,
                        antojosPorDia = encodeAntojosPorDia(mapOf(0 to cocinaHoy)),
                    )
                )
                dao.insertMealPlanMeals(filasPlanDesdeDia(planId, diaPlan))
            } else {
                if (diaSeguro >= actual.dias) return@withTransaction null
                val mapa = parseAntojosPorDia(actual.antojosPorDia).toMutableMap()
                if (actual.antojosPorDia.isNullOrBlank() && !actual.cocina.isNullOrBlank()) {
                    mapa[0] = actual.cocina
                }
                dao.deleteMealPlanMealsForDay(actual.id, diaSeguro)
                dao.insertMealPlanMeals(filasPlanDesdeDia(actual.id, diaPlan))
                if (antojo == null) mapa.remove(diaSeguro) else mapa[diaSeguro] = antojo
                val nombre = if (actual.dias <= 1) {
                    val cocinaHoy = mapa[0]
                    if (cocinaHoy != null) "Plan de hoy · $cocinaHoy" else "Plan de 1 día"
                } else {
                    "Plan de 7 días"
                }
                dao.updateMealPlan(
                    actual.copy(
                        nombre = nombre,
                        cocina = mapa[0],
                        antojosPorDia = encodeAntojosPorDia(mapa),
                    )
                )
            }
            val plan = dao.currentMealPlan()!!
            PlanGuardado(plan, dao.mealPlanMeals(plan.id))
        }

    /**
     * Antojo de gastronomía para UNA comida concreta del día (p. ej. cena mexicana):
     * sustituye solo esa comida por un plato de esa cocina, ajustando su ración a las
     * calorías de la franja y manteniendo el objetivo del día y las demás comidas.
     * Con [cocina] null se quita el antojo de esa comida y se vuelve a la cocina del día
     * (o a todas si el día no tiene antojo).
     */
    suspend fun setMealCravingsForDay(
        dia: Int,
        mealId: Long,
        cocina: String?,
        profile: ProfileEntity?,
    ): PlanGuardado? = database.withTransaction {
        val plan = dao.currentMealPlan() ?: return@withTransaction null
        if (dia !in 0 until plan.dias) return@withTransaction null
        val comidas = dao.mealPlanMeals(plan.id)
            .filter { it.dia == dia }
            .sortedBy { it.orden }
        val orden = comidas.indexOfFirst { it.id == mealId }
        if (orden < 0) return@withTransaction null
        val meal = comidas[orden]
        val antojo = cocina?.trim()?.takeIf { it.isNotBlank() }
        val platos = platosDisponibles(profile, antojo ?: plan.cocinaParaDia(dia))
        if (platos.isEmpty()) return@withTransaction null
        fun platoDe(m: MealPlanMealEntity): PlatoPlan = PlatoPlan(
            clave = claveDeComida(m),
            recetaId = m.recetaId,
            savedMealId = m.savedMealId,
            nombre = m.nombre,
            kcal = m.kcal.roundToInt(),
            proteG = m.proteG.roundToInt(),
            carbG = m.carbG.roundToInt(),
            grasG = m.grasG.roundToInt(),
            fibraG = m.fibraG.roundToInt(),
            imagen = m.imagen,
        )
        val diaActual = PlanDia(
            dia = dia,
            comidas = comidas.map { m ->
                PlanComida(
                    tipoComida = m.tipoComida,
                    etiqueta = m.etiqueta,
                    plato = platoDe(m),
                    raciones = m.raciones,
                    kcal = m.kcal,
                    proteG = m.proteG,
                    carbG = m.carbG,
                    grasG = m.grasG,
                    fibraG = m.fibraG,
                )
            },
        )
        val propuesta = sustituirComidaDelDia(
            diaActual = diaActual,
            ordenComida = orden,
            objetivoKcal = plan.objetivoKcal,
            objetivoProteG = plan.objetivoProteG,
            objetivoCarbG = plan.objetivoCarbG,
            objetivoGrasG = plan.objetivoGrasG,
            objetivoFibraG = plan.objetivoFibraG,
            comidasPorDia = comidas.size.coerceIn(2, 6),
            platos = platos,
        ) ?: return@withTransaction null
        val nueva = propuesta.comida
        dao.updateMealPlanMeal(
            meal.copy(
                recetaId = nueva.plato.recetaId,
                savedMealId = nueva.plato.savedMealId,
                nombre = nueva.plato.nombre,
                raciones = redondear1(nueva.raciones),
                kcal = redondear1(nueva.kcal),
                proteG = redondear1(nueva.proteG),
                carbG = redondear1(nueva.carbG),
                grasG = redondear1(nueva.grasG),
                fibraG = redondear1(nueva.fibraG),
                imagen = nueva.plato.imagen,
                cocina = antojo,
            )
        )
        val actualizado = dao.currentMealPlan()!!
        PlanGuardado(actualizado, dao.mealPlanMeals(actualizado.id))
    }

    suspend fun deleteCurrentPlan() = database.withTransaction { dao.deleteAllMealPlans() }

    /** Cambia una comida del plan por otra alternativa del mismo tipo y recalcula su ración. */
    suspend fun swapPlanMeal(mealId: Long, profile: ProfileEntity?): Boolean = database.withTransaction {
        val meal = dao.mealPlanMeal(mealId) ?: return@withTransaction false
        val plan = dao.currentMealPlan() ?: return@withTransaction false
        // Cada comida usa su antojo propio si lo tiene; si no, el antojo de su día.
        val platos = platosDisponibles(profile, meal.cocina ?: plan.cocinaParaDia(meal.dia))
        val usadosHoy = dao.mealPlanMeals(plan.id)
            .filter { it.dia == meal.dia && it.id != meal.id }
            .map { claveDeComida(it) }
            .toSet()
        val alternativa = siguienteAlternativa(meal, platos, usadosHoy) ?: return@withTransaction false
        val raciones = racionesParaObjetivo(alternativa.kcal, meal.kcal)
        dao.updateMealPlanMeal(
            meal.copy(
                recetaId = alternativa.recetaId,
                savedMealId = alternativa.savedMealId,
                nombre = alternativa.nombre,
                raciones = raciones,
                kcal = redondear1(alternativa.kcal * raciones),
                proteG = redondear1(alternativa.proteG * raciones),
                carbG = redondear1(alternativa.carbG * raciones),
                grasG = redondear1(alternativa.grasG * raciones),
                fibraG = redondear1(alternativa.fibraG * raciones),
                imagen = alternativa.imagen,
            )
        )
        true
    }

    /** Añade una comida del plan al diario de [fecha] con sus raciones. Devuelve el id del ítem. */
    suspend fun addPlanMealToDiary(fecha: Long, mealId: Long): Long = database.withTransaction {
        val meal = dao.mealPlanMeal(mealId) ?: return@withTransaction 0L
        insertarPlanMealEnDiario(fecha, meal)
    }

    /**
     * Registro rápido: añade todas las comidas de un día del plan guardado al diario de [fecha]
     * de una vez (con sus raciones) y devuelve los ids de los ítems añadidos para poder deshacer.
     */
    suspend fun addPlanDayToDiary(fecha: Long, dia: Int): List<Long> {
        val plan = currentPlan() ?: return emptyList()
        val comidas = plan.comidasDelDia(dia)
        if (comidas.isEmpty()) return emptyList()
        return comidas.mapNotNull { meal ->
            addPlanMealToDiary(fecha, meal.id).takeIf { it > 0L }
        }
    }

    private suspend fun insertarPlanMealEnDiario(fecha: Long, meal: MealPlanMealEntity): Long {
        val ahora = System.currentTimeMillis()
        val comida = insertarOActualizarComidaDia(
            fecha, meal.tipoComida, OrigenComida.PLAN, "Plan: ${meal.nombre}".take(120), ahora,
        )
        return dao.insertMealItem(
            MealItemEntity(
                mealId = comida.id,
                foodId = null,
                nombre = meal.nombre.take(80),
                cantidad = redondear1(meal.raciones),
                unidad = "ración",
                gramos = redondear1(100.0 * meal.raciones),
                kcal = redondear1(meal.kcal),
                proteG = redondear1(meal.proteG),
                carbG = redondear1(meal.carbG),
                grasG = redondear1(meal.grasG),
                fibraG = redondear1(meal.fibraG),
                fuente = if (meal.recetaId != null && meal.recetaId < 0) FuenteAlimento.USUARIO else FuenteAlimento.RECETA,
                createdAt = ahora,
            )
        )
    }

    /** Deshace un registro rápido eliminando exactamente los ítems añadidos. */
    suspend fun removeMealItems(ids: List<Long>) {
        val validos = ids.filter { it > 0L }
        if (validos.isEmpty()) return
        database.withTransaction {
            val comidasAfectadas = validos.mapNotNull { id -> dao.mealItem(id)?.mealId }.distinct()
            validos.forEach { id -> dao.deleteMealItem(id) }
            // Si una comida quedó vacía tras deshacer, se elimina también su cabecera.
            comidasAfectadas.forEach { mealId ->
                if (dao.mealItemsForMeal(mealId).isEmpty()) dao.deleteMealEntry(mealId)
            }
        }
    }

    // Lista de la compra
    suspend fun shoppingItems(): List<ShoppingItemEntity> = withContext(Dispatchers.IO) { dao.allShoppingItems() }

    private suspend fun insertarItemsCompra(items: List<ItemCompra>) {
        if (items.isEmpty()) return
        val ahora = System.currentTimeMillis()
        dao.insertShoppingItems(
            items.map {
                ShoppingItemEntity(
                    nombre = it.nombre,
                    categoria = it.categoria,
                    cantidadTexto = it.cantidadTexto,
                    createdAt = ahora,
                )
            }
        )
    }

    /** Genera la lista de la compra a partir de todas las comidas del plan guardado (sustituye la lista). */
    suspend fun generateShoppingFromPlan(): Int = database.withTransaction {
        val plan = dao.currentMealPlan() ?: return@withTransaction 0
        val comidas = dao.mealPlanMeals(plan.id)
        val recetas = (RecipeBook.recetas + recetasUsuarioComoReceta()).associateBy { it.id }
        val entradas = mutableListOf<Pair<String, Double>>()
        for (meal in comidas) {
            val receta = meal.recetaId?.let { recetas[it] } ?: continue
            val factor = meal.raciones / receta.raciones.coerceAtLeast(1)
            receta.ingredientes.forEach { ing -> entradas += ing to factor }
        }
        val items = agregarIngredientes(entradas)
        if (items.isEmpty()) return@withTransaction 0
        dao.deleteAllShoppingItems()
        insertarItemsCompra(items)
        items.size
    }

    /** Añade los ingredientes de una receta (receta entera) a la lista de la compra. */
    suspend fun addRecipeToShopping(receta: Receta): Int = database.withTransaction {
        val items = agregarIngredientes(receta.ingredientes.map { it to 1.0 })
        if (items.isEmpty()) return@withTransaction 0
        insertarItemsCompra(items)
        items.size
    }

    suspend fun setShoppingItemChecked(id: Long, marcado: Boolean) = database.withTransaction {
        dao.setShoppingItemChecked(id, marcado)
    }

    suspend fun deleteShoppingItem(id: Long) = database.withTransaction { dao.deleteShoppingItem(id) }

    suspend fun deleteCheckedShoppingItems() = database.withTransaction { dao.deleteCheckedShoppingItems() }

    suspend fun clearShoppingItems() = database.withTransaction { dao.deleteAllShoppingItems() }

    // Biblioteca de ejercicios
    suspend fun addCustomExercise(draft: ExerciseDraft): ExerciseSaveResult {
        if (draft.tipo == WorkoutType.DESCANSO) return ExerciseSaveResult.TIPO_INVALIDO
        val nombre = draft.nombre.trim()
        val existentes = dao.exercises().map { it.nombre }
        val validacion = validateExerciseName(nombre, existentes)
        if (validacion != ExerciseSaveResult.GUARDADO) return validacion

        val orden = dao.maxExerciseOrder() + 1
        dao.upsertExercise(
            ExerciseEntity(
                nombre = nombre,
                tipo = draft.tipo,
                musculoPrincipal = draft.musculoPrincipal.trim().ifBlank { draft.tipo.label },
                musculosSecundarios = draft.musculosSecundarios.trim(),
                equipo = draft.equipo,
                unidades = draft.unidades,
                notas = draft.notas.trim(),
                esPropio = true,
                orden = orden,
                tipoRegistro = draft.tipoRegistro,
            )
        )
        return ExerciseSaveResult.GUARDADO
    }

    /** Solo se pueden borrar ejercicios propios; los del seed quedan siempre disponibles. */
    suspend fun deleteOwnExercise(id: Long): Boolean = database.withTransaction {
        val ejercicio = dao.exercise(id) ?: return@withTransaction false
        if (!ejercicio.esPropio) return@withTransaction false
        dao.deleteExercise(id) // las selecciones por tipo se borran en cascada
        true
    }

    // Ejercicios habituales por tipo
    suspend fun toggleTypeExercise(tipo: WorkoutType, exerciseId: Long) = database.withTransaction {
        if (tipo == WorkoutType.DESCANSO) return@withTransaction
        val actuales = dao.typeExercisesFor(tipo)
        if (actuales.any { it.exerciseId == exerciseId }) {
            dao.deleteTypeExercise(tipo, exerciseId)
        } else {
            val orden = (actuales.maxOfOrNull { it.orden } ?: 0) + 1
            dao.insertTypeExercise(TypeExerciseEntity(tipo = tipo, exerciseId = exerciseId, orden = orden))
        }
    }

    // Perfil
    suspend fun setWeightUnit(unit: WeightUnit) {
        val current = dao.profile() ?: ProfileEntity()
        dao.upsertProfile(current.copy(weightUnit = unit))
    }

    suspend fun setWeeklyGoal(goal: Int) {
        val current = dao.profile() ?: ProfileEntity()
        dao.upsertProfile(current.copy(weeklyGoal = goal.coerceIn(1, 7)))
    }

    /** Cierra el onboarding guardando nombre, objetivo semanal y unidad elegidos. */
    suspend fun completeOnboarding(
        nombre: String = "",
        weeklyGoal: Int = 4,
        weightUnit: WeightUnit = WeightUnit.KG,
    ) {
        val current = dao.profile() ?: ProfileEntity()
        dao.upsertProfile(
            current.copy(
                nombre = nombre.trim().take(40),
                weeklyGoal = weeklyGoal.coerceIn(1, 7),
                weightUnit = weightUnit,
                onboardingDone = true,
            )
        )
    }

    /** Nombre visible del usuario (máx. 40 caracteres, sin espacios sobrantes). */
    suspend fun setProfileName(nombre: String) {
        val current = dao.profile() ?: ProfileEntity()
        dao.upsertProfile(current.copy(nombre = nombre.trim().take(40)))
    }

    /** Ruta local de la foto de perfil (null quita la foto y vuelve a la inicial). */
    suspend fun setProfilePhoto(path: String?) {
        val current = dao.profile() ?: ProfileEntity()
        dao.upsertProfile(current.copy(fotoPerfil = path?.takeIf { it.isNotBlank() }))
    }

    /** Guarda el perfil de nutrición (país, objetivo, ritmo, comidas, restricciones y actividad). */
    suspend fun saveNutritionProfile(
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
    ) {
        val current = dao.profile() ?: ProfileEntity()
        val paisLimpio = pais?.takeIf { it.isNotBlank() }
        val evitados = alimentosEvitados
            .map { it.trim() }
            .filter { it.isNotBlank() }
            .distinct()
        fun positivo(v: Int?): Int? = v?.takeIf { it > 0 }
        fun noNegativo(v: Int?): Int? = v?.takeIf { it >= 0 }
        val entrenoKcal = positivo(objetivoEntrenoKcal)
        val descansoKcal = positivo(objetivoDescansoKcal)
        val usarPorTipo = macrosPorTipoDia && entrenoKcal != null && descansoKcal != null
        dao.upsertProfile(
            current.copy(
                pais = paisLimpio,
                objetivoNutricion = objetivoNutricion,
                ritmoNutricion = ritmoNutricion,
                comidasPorDia = comidasPorDia.coerceIn(2, 6),
                restriccionesNutricion = restriccionesNutricion.distinct(),
                alimentosEvitados = evitados,
                actividadDiaria = actividadDiaria,
                nutricionOnboardingDone = paisLimpio != null && objetivoNutricion != null,
                macrosPorTipoDia = usarPorTipo,
                objetivoEntrenoKcal = if (usarPorTipo) entrenoKcal else null,
                objetivoEntrenoProteG = if (usarPorTipo) noNegativo(objetivoEntrenoProteG) else null,
                objetivoEntrenoCarbG = if (usarPorTipo) noNegativo(objetivoEntrenoCarbG) else null,
                objetivoEntrenoGrasG = if (usarPorTipo) noNegativo(objetivoEntrenoGrasG) else null,
                objetivoDescansoKcal = if (usarPorTipo) descansoKcal else null,
                objetivoDescansoProteG = if (usarPorTipo) noNegativo(objetivoDescansoProteG) else null,
                objetivoDescansoCarbG = if (usarPorTipo) noNegativo(objetivoDescansoCarbG) else null,
                objetivoDescansoGrasG = if (usarPorTipo) noNegativo(objetivoDescansoGrasG) else null,
            )
        )
        // Si cambió el número de comidas al día, regenera las franjas de recordatorio.
        ensureMealReminderSlots()
    }

    /** Activa/desactiva y fija la hora del recordatorio diario (0–23 / 0–59). */
    suspend fun setReminder(activo: Boolean, hora: Int, minuto: Int) {
        val current = dao.profile() ?: ProfileEntity()
        dao.upsertProfile(
            current.copy(
                recordatorioActivo = activo,
                recordatorioHora = hora.coerceIn(0, 23),
                recordatorioMinuto = minuto.coerceIn(0, 59),
            )
        )
    }

    /** Activa/desactiva el aviso (sonido, vibración y notificación) al terminar el descanso. */
    suspend fun setRestAlert(activo: Boolean) {
        val current = dao.profile() ?: ProfileEntity()
        dao.upsertProfile(current.copy(avisoDescanso = activo))
    }

    /** Activa/desactiva la notificación del resumen semanal de entrenamiento. */
    suspend fun setWeeklySummary(activo: Boolean) {
        val current = dao.profile() ?: ProfileEntity()
        dao.upsertProfile(current.copy(resumenSemanalActivo = activo))
    }

    /** Activa/desactiva la notificación semanal opcional de nutrición. */
    suspend fun setWeeklyNutritionSummary(activo: Boolean) {
        val current = dao.profile() ?: ProfileEntity()
        dao.upsertProfile(current.copy(resumenSemanalNutricion = activo))
    }

    /**
     * Guarda los pesos/medidas corporales (fuera de rangos razonables se ignora). La grasa y
     * la masa muscular NO se piden en el formulario: si el usuario no las fijó a mano
     * (`composicionManual`), se calculan con las fórmulas a partir de peso, altura, edad,
     * sexo y medidas; si las fijó a mano, se conservan. Registra/actualiza la medición de hoy.
     */
    suspend fun setBodyData(
        pesoKg: Double?,
        alturaCm: Int?,
        edad: Int?,
        sexo: Sexo?,
        cuelloCm: Double? = null,
        cinturaCm: Double? = null,
        caderaCm: Double? = null,
        pechoCm: Double? = null,
        brazoCm: Double? = null,
    ) = database.withTransaction {
        val current = dao.profile() ?: ProfileEntity()
        val peso = pesoKg?.takeIf { it in 20.0..400.0 }
        val altura = alturaCm?.takeIf { it in 100..250 }
        val edadVal = edad?.takeIf { it in 10..110 }
        val cuello = cuelloCm?.takeIf { it in 15.0..120.0 }
        val cintura = cinturaCm?.takeIf { it in 30.0..250.0 }
        val cadera = caderaCm?.takeIf { it in 40.0..250.0 }
        val pecho = pechoCm?.takeIf { it in 40.0..250.0 }
        val brazo = brazoCm?.takeIf { it in 10.0..100.0 }

        val estimacion = estimateBodyComposition(peso, altura, edadVal, sexo, cuello, cintura, cadera)
        val grasa = if (current.composicionManual) current.grasaCorporalPct else estimacion.grasaPct
        val musculo = if (current.composicionManual) {
            current.masaMuscularKg
        } else {
            estimacion.masaMuscularKg ?: estimateMuscleKg(peso, grasa)
        }

        dao.upsertProfile(
            current.copy(
                pesoKg = peso,
                alturaCm = altura,
                edad = edadVal,
                sexo = sexo,
                grasaCorporalPct = grasa,
                masaMuscularKg = musculo,
                cuelloCm = cuello,
                cinturaCm = cintura,
                caderaCm = cadera,
                pechoCm = pecho,
                brazoCm = brazo,
            )
        )

        // Medición de hoy: se crea o actualiza si hay algo que registrar; si no, no se toca.
        val tieneDatos = listOf(peso, grasa, musculo, cuello, cintura, cadera, pecho, brazo).any { it != null }
        val fecha = LocalDate.now().toEpochDay()
        val existente = dao.bodyEntryFor(fecha)
        if (tieneDatos) {
            dao.upsertBodyEntry(
                BodyEntryEntity(
                    id = existente?.id ?: 0,
                    fecha = fecha,
                    pesoKg = peso,
                    grasaCorporalPct = grasa,
                    masaMuscularKg = musculo,
                    cuelloCm = cuello,
                    cinturaCm = cintura,
                    caderaCm = cadera,
                    pechoCm = pecho,
                    brazoCm = brazo,
                )
            )
        }
    }

    /**
     * Fija grasa y/o masa muscular a mano (popup «Editar a mano»). A partir de aquí se
     * conservan al guardar medidas hasta que el usuario pulse «Volver a estimar».
     */
    suspend fun setManualComposition(grasaPct: Double?, masaMuscularKg: Double?) = database.withTransaction {
        val current = dao.profile() ?: ProfileEntity()
        val grasa = grasaPct?.takeIf { it in 2.0..70.0 } ?: current.grasaCorporalPct
        val musculo = masaMuscularKg?.takeIf { it in 5.0..200.0 } ?: current.masaMuscularKg
        dao.upsertProfile(
            current.copy(
                grasaCorporalPct = grasa,
                masaMuscularKg = musculo,
                composicionManual = true,
            )
        )
        val fecha = LocalDate.now().toEpochDay()
        val existente = dao.bodyEntryFor(fecha)
        val tieneDatos = listOf(
            current.pesoKg, grasa, musculo, current.cuelloCm, current.cinturaCm,
            current.caderaCm, current.pechoCm, current.brazoCm,
        ).any { it != null }
        if (tieneDatos) {
            dao.upsertBodyEntry(
                (existente ?: BodyEntryEntity(fecha = fecha)).copy(
                    pesoKg = current.pesoKg,
                    grasaCorporalPct = grasa,
                    masaMuscularKg = musculo,
                    cuelloCm = current.cuelloCm,
                    cinturaCm = current.cinturaCm,
                    caderaCm = current.caderaCm,
                    pechoCm = current.pechoCm,
                    brazoCm = current.brazoCm,
                )
            )
        }
    }

    /** Vuelve a calcular grasa y músculo con las fórmulas usando los datos guardados. */
    suspend fun clearManualComposition() = database.withTransaction {
        val current = dao.profile() ?: ProfileEntity()
        val est = estimateBodyComposition(
            current.pesoKg, current.alturaCm, current.edad, current.sexo,
            current.cuelloCm, current.cinturaCm, current.caderaCm,
        )
        val grasa = est.grasaPct
        val musculo = est.masaMuscularKg ?: estimateMuscleKg(current.pesoKg, grasa)
        dao.upsertProfile(
            current.copy(
                grasaCorporalPct = grasa,
                masaMuscularKg = musculo,
                composicionManual = false,
            )
        )
        val fecha = LocalDate.now().toEpochDay()
        val existente = dao.bodyEntryFor(fecha)
        if (existente != null) {
            dao.upsertBodyEntry(existente.copy(grasaCorporalPct = grasa, masaMuscularKg = musculo))
        }
    }

    /** Edita una medición del historial corporal (sin tocar el perfil ni otras mediciones). */
    suspend fun updateBodyEntry(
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
        val existente = dao.bodyEntry(id) ?: return
        dao.upsertBodyEntry(
            existente.copy(
                pesoKg = pesoKg?.takeIf { it in 20.0..400.0 },
                grasaCorporalPct = grasaPct?.takeIf { it in 2.0..70.0 },
                masaMuscularKg = masaMuscularKg?.takeIf { it in 5.0..200.0 },
                cuelloCm = cuelloCm?.takeIf { it in 15.0..120.0 },
                cinturaCm = cinturaCm?.takeIf { it in 30.0..250.0 },
                caderaCm = caderaCm?.takeIf { it in 40.0..250.0 },
                pechoCm = pechoCm?.takeIf { it in 40.0..250.0 },
                brazoCm = brazoCm?.takeIf { it in 10.0..100.0 },
            )
        )
    }

    suspend fun deleteBodyEntry(id: Long) {
        dao.deleteBodyEntry(id)
    }

    // ---- Nuevos récords al finalizar una sesión ----

    suspend fun currentProfile(): ProfileEntity? = dao.profile()

    suspend fun newPrsForSession(sessionId: Long): List<NewPr> = newPrsForSession(
        sets = dao.allSets(),
        sessionExercises = dao.allSessionExercises(),
        sessions = dao.allSessions(),
        sessionId = sessionId,
    )

    /** Resumen semanal de nutrición de la semana en curso (para la notificación del domingo). */
    suspend fun weeklyNutritionSummaryToday(zone: ZoneId = ZoneId.systemDefault()): WeeklyNutritionSummary {
        val perfil = dao.profile()
        val target = nutritionTargetFor(perfil)
        val dias = construirDiasNutricion(dao.allMealEntries(), dao.allMealItems())
        val hoy = LocalDate.now(zone).toEpochDay()
        return resumenNutricionSemanal(dias, target?.kcal, hoy)
    }

    /** Resumen de la semana en curso (para la notificación del domingo). */
    suspend fun weeklySummaryToday(zone: ZoneId = ZoneId.systemDefault()): WeeklySummary {
        val perfil = dao.profile()
        val sesiones = dao.allSessions()
        val sets = dao.allSets()
        val hoy = LocalDate.now(zone).toEpochDay()
        val semana = weeklyActivitySeries(
            sessions = sesiones,
            pesoKg = perfil?.pesoKg ?: PESO_REFERENCIA_KG,
            todayEpochDay = hoy,
            weeks = 1,
            zone = zone,
        ).single()
        val volumen = weekVolumeKg(sets, sesiones, semana.mondayEpochDay, zone)
        return weeklySummaryFor(semana, volumen, perfil?.weeklyGoal ?: 4)
    }

    // Plan semanal
    fun planWeek(desde: Long, hasta: Long): Flow<List<PlanDayEntity>> = dao.observePlanDays(desde, hasta)

    /** Lectura puntual del plan de un día (para acciones externas como el Asistente). */
    suspend fun planDayFor(fecha: Long): PlanDayEntity? = dao.planDay(fecha)

    suspend fun setPlanDay(fecha: Long, tipos: List<WorkoutType>, notas: String = "") {
        val normalizados = normalizeWorkoutTypes(tipos)
        if (normalizados.isEmpty()) {
            dao.deletePlanDay(fecha)
            return
        }
        val anterior = dao.planDay(fecha)
        dao.upsertPlanDay(
            PlanDayEntity(
                id = anterior?.id ?: 0,
                fecha = fecha,
                tipos = normalizados,
                estado = DayStatus.NORMAL,
                notas = notas,
                plantillaId = anterior?.plantillaId,
            )
        )
    }

    suspend fun clearPlanDay(fecha: Long) = dao.deletePlanDay(fecha)

    // Plan estándar
    suspend fun setStandardDay(diaSemana: Int, tipos: List<WorkoutType>) {
        val plan = dao.standardPlan() ?: return
        val normalizados = normalizeWorkoutTypes(tipos)
        if (normalizados.isEmpty()) {
            dao.deleteStandardPlanDay(plan.id, diaSemana)
        } else {
            dao.upsertStandardPlanDay(
                StandardPlanDayEntity(planId = plan.id, diaSemana = diaSemana, tipos = normalizados)
            )
        }
    }

    /** Reemplaza el plan de la semana indicada (lunes = weekStart) por el plan estándar. */
    suspend fun applyStandardToWeek(weekStart: Long) = database.withTransaction {
        val plan = dao.standardPlan() ?: return@withTransaction
        val diasEstandar = dao.standardPlanDays(plan.id).associateBy { it.diaSemana }
        dao.deleteResolutionsBetween(weekStart, weekStart + 6)
        for (dia in 0..6) {
            val fecha = weekStart + dia
            val tipos = diasEstandar[dia]?.tipos?.let(::normalizeWorkoutTypes).orEmpty()
            if (tipos.isEmpty()) {
                dao.deletePlanDay(fecha)
            } else {
                dao.upsertPlanDay(PlanDayEntity(fecha = fecha, tipos = tipos, estado = DayStatus.NORMAL))
            }
        }
    }

    /** Guarda la semana mostrada como nuevo plan estándar (los días vacíos quedan sin planificar). */
    suspend fun saveCurrentWeekAsStandard(weekStart: Long) = database.withTransaction {
        val plan = dao.standardPlan() ?: return@withTransaction
        val diasSemana = dao.planDaysBetween(weekStart, weekStart + 6).associateBy { it.fecha }
        for (dia in 0..6) {
            val tipos = diasSemana[weekStart + dia]?.tipos?.let(::normalizeWorkoutTypes).orEmpty()
            if (tipos.isEmpty()) {
                dao.deleteStandardPlanDay(plan.id, dia)
            } else {
                dao.upsertStandardPlanDay(
                    StandardPlanDayEntity(planId = plan.id, diaSemana = dia, tipos = tipos)
                )
            }
        }
    }

    // Eventos inesperados
    fun events(desde: Long, hasta: Long): Flow<List<UnexpectedEventEntity>> = dao.observeEvents(desde, hasta)

    fun resolutions(desde: Long, hasta: Long): Flow<List<EventResolutionEntity>> =
        dao.observeResolutions(desde, hasta)

    suspend fun addEvent(fechaInicio: Long, fechaFin: Long, motivo: String) {
        val inicio = minOf(fechaInicio, fechaFin)
        val fin = maxOf(fechaInicio, fechaFin)
        dao.upsertEvent(UnexpectedEventEntity(fechaInicio = inicio, fechaFin = fin, motivo = motivo.trim()))
    }

    /** Elimina el evento y deshace sus resoluciones (en orden inverso) antes de borrarlo. */
    suspend fun deleteEvent(id: Long) = database.withTransaction {
        val resoluciones = dao.resolutionsForEvent(id) // ya vienen de id mayor a menor
        for (resolucion in resoluciones) {
            restoreSnapshot(resolucion)
            dao.deleteResolution(resolucion.id)
        }
        dao.deleteEvent(id)
    }

    /**
     * Saltar el entrenamiento del día por el evento: el día conserva sus tipos pero queda
     * marcado como "No entrenado por evento inesperado" (neutro para la racha).
     */
    suspend fun skipEventDay(eventId: Long, fecha: Long): Boolean = database.withTransaction {
        if (dao.resolutionFor(eventId, fecha) != null) return@withTransaction false
        val dia = dao.planDay(fecha) ?: return@withTransaction false
        if (!dia.isActiveTraining()) return@withTransaction false

        val monday = weekMonday(fecha)
        val snapshot = encodeWeekSnapshot(dao.planDaysBetween(monday, monday + 6), monday)

        dao.upsertPlanDay(dia.copy(estado = DayStatus.SALTADO_EVENTO))
        dao.upsertResolution(
            EventResolutionEntity(
                eventId = eventId,
                fecha = fecha,
                accion = EventAction.SALTAR,
                tiposAfectados = dia.tipos,
                snapshotBefore = snapshot,
            )
        )
        true
    }

    /**
     * Mover el plan 1 día: el día del evento queda como descanso y los días siguientes de la
     * semana toman el contenido del día anterior. Lo que sale del domingo se salta (no pasa
     * a la semana siguiente). No permitido en domingo.
     */
    suspend fun moveEventDay(eventId: Long, fecha: Long): Boolean = database.withTransaction {
        if (dao.resolutionFor(eventId, fecha) != null) return@withTransaction false
        if (isSunday(fecha)) return@withTransaction false
        val dia = dao.planDay(fecha) ?: return@withTransaction false
        if (!dia.isActiveTraining()) return@withTransaction false

        val monday = weekMonday(fecha)
        val domingo = monday + 6
        val semana = dao.planDaysBetween(monday, domingo)
        val snapshot = encodeWeekSnapshot(semana, monday)
        val resultado = shiftWeekForEvent(semana, fecha)

        dao.deletePlanDaysBetween(fecha, domingo)
        for (nuevo in resultado.diasResultantes) {
            dao.upsertPlanDay(nuevo)
        }
        dao.upsertResolution(
            EventResolutionEntity(
                eventId = eventId,
                fecha = fecha,
                accion = EventAction.MOVER,
                tiposAfectados = dia.tipos,
                tiposSaltadosSinDia = resultado.tiposSaltadosSinDia,
                snapshotBefore = snapshot,
            )
        )
        true
    }

    /** Deshace una resolución y deja la semana tal como estaba antes de aplicarla. */
    suspend fun undoResolution(resolutionId: Long) = database.withTransaction {
        val resolucion = dao.resolution(resolutionId) ?: return@withTransaction
        restoreSnapshot(resolucion)
        dao.deleteResolution(resolucion.id)
    }

    private suspend fun restoreSnapshot(resolucion: EventResolutionEntity) {
        val monday = weekMonday(resolucion.fecha)
        val domingo = monday + 6
        if (resolucion.snapshotBefore.isNotBlank()) {
            val dias = decodeWeekSnapshot(resolucion.snapshotBefore, monday)
            dao.deletePlanDaysBetween(monday, domingo)
            for (dia in dias) {
                dao.upsertPlanDay(dia)
            }
        }
    }

    // Entrenamiento: sesión en vivo
    fun sets(sessionId: Long): Flow<List<SetEntryEntity>> = dao.observeSets(sessionId)

    fun sessionExercises(sessionId: Long): Flow<List<SessionExerciseEntity>> =
        dao.observeSessionExercises(sessionId)

    /**
     * Guarda la plantilla propia de un día de la semana: reemplaza la anterior (si existía)
     * por la lista de ejercicios indicada, en ese orden. Se usará por defecto en las
     * sesiones de ese día mientras exista.
     */
    suspend fun saveDayPreset(diaSemana: Int, exerciseIds: List<Long>) = database.withTransaction {
        if (diaSemana !in 0..6) return@withTransaction
        val existentes = dao.exercises().map { it.id }.toSet()
        val validos = exerciseIds.distinct().filter { it in existentes }
        dao.deleteDayPreset(diaSemana)
        if (validos.isNotEmpty()) {
            dao.insertDayPresets(
                validos.mapIndexed { index, id ->
                    DayPresetEntity(diaSemana = diaSemana, exerciseId = id, orden = index)
                }
            )
        }
    }

    suspend fun deleteDayPreset(diaSemana: Int) {
        dao.deleteDayPreset(diaSemana)
    }

    /**
     * Inicia una sesión para los tipos indicados. Si ya hay una sesión activa, la
     * devuelve tal cual para reanudarla (nunca se pierde lo registrado).
     * [exerciseIds] nulo = plantilla recomendada (habituales del tipo); si viene una lista,
     * se usan esos ejercicios de la biblioteca en ese orden (ejercicios personalizados).
     */
    suspend fun startSession(
        tipos: List<WorkoutType>,
        planDayId: Long? = null,
        inicioMillis: Long = System.currentTimeMillis(),
        exerciseIds: List<Long>? = null,
    ): Long = database.withTransaction {
        val normalizados = normalizeWorkoutTypes(tipos).filter { it != WorkoutType.DESCANSO }
        if (normalizados.isEmpty()) return@withTransaction 0L
        dao.activeSession()?.let { return@withTransaction it.id }

        val sessionId = dao.upsertSession(
            SessionEntity(
                inicioMillis = inicioMillis,
                tipo = normalizados.first(),
                tipos = normalizados,
                planDayId = planDayId,
            )
        )
        val biblioteca = dao.exercises()
        val ejercicios = if (exerciseIds != null) {
            val porId = biblioteca.associateBy { it.id }
            exerciseIds.distinct().mapNotNull { porId[it] }
        } else {
            planSessionExercises(biblioteca, dao.typeExercises(), normalizados)
        }
        ejercicios.forEachIndexed { index, ejercicio ->
            dao.insertSessionExercise(
                SessionExerciseEntity(
                    sessionId = sessionId,
                    orden = index,
                    exerciseId = ejercicio.id,
                    nombre = ejercicio.nombre,
                    tipo = ejercicio.tipo,
                    equipo = ejercicio.equipo,
                    notas = ejercicio.notas,
                    descansoSegundos = 90,
                    tipoRegistro = ejercicio.tipoRegistro,
                )
            )
        }
        sessionId
    }

    /** Añade un ejercicio de la biblioteca a la sesión activa (snapshot, sin duplicados). */
    suspend fun addSessionExercise(sessionId: Long, exerciseId: Long): Boolean = database.withTransaction {
        val session = dao.session(sessionId) ?: return@withTransaction false
        if (session.finMillis != null) return@withTransaction false
        val ejercicio = dao.exercise(exerciseId) ?: return@withTransaction false
        val actuales = dao.sessionExercises(sessionId)
        if (actuales.any { it.exerciseId == exerciseId }) return@withTransaction false
        val orden = (actuales.maxOfOrNull { it.orden } ?: -1) + 1
        dao.insertSessionExercise(
            SessionExerciseEntity(
                sessionId = sessionId,
                orden = orden,
                exerciseId = ejercicio.id,
                nombre = ejercicio.nombre,
                tipo = ejercicio.tipo,
                equipo = ejercicio.equipo,
                notas = ejercicio.notas,
                descansoSegundos = 90,
                tipoRegistro = ejercicio.tipoRegistro,
            )
        )
        true
    }

    /** Quita un ejercicio de la sesión junto con sus series. */
    suspend fun removeSessionExercise(sessionExerciseId: Long): Boolean = database.withTransaction {
        val ejercicio = dao.sessionExercise(sessionExerciseId) ?: return@withTransaction false
        dao.deleteSetsForExercise(ejercicio.sessionId, ejercicio.orden)
        dao.deleteSessionExercise(ejercicio.id)
        true
    }

    suspend fun updateSessionExerciseNotes(sessionExerciseId: Long, notas: String) {
        val ejercicio = dao.sessionExercise(sessionExerciseId) ?: return
        dao.upsertSessionExercise(ejercicio.copy(notas = notas.trim()))
    }

    suspend fun setSessionExerciseRest(sessionExerciseId: Long, segundos: Int) {
        val ejercicio = dao.sessionExercise(sessionExerciseId) ?: return
        dao.upsertSessionExercise(ejercicio.copy(descansoSegundos = segundos.coerceIn(30, 600)))
    }

    /**
     * Normaliza lo que llega de los campos, el cronómetro o la voz: en ejercicios por
     * tiempo la duración exacta va en segundos (y `reps` guarda los minutos legados);
     * la intensidad solo se conserva en cardio por tiempo. En fuerza se limpian ambos.
     */
    private fun SetInput.normalizado(timeBased: Boolean, esCardio: Boolean): SetInput {
        if (!timeBased) return copy(intensidad = null, duracionSegundos = null)
        val segundos = (duracionSegundos ?: reps?.times(60))?.coerceAtLeast(1)
        val minutos = reps ?: segundos?.let { ceil(it / 60.0).toInt().coerceAtLeast(1) }
        return copy(
            pesoKg = null,
            reps = minutos,
            intensidad = if (esCardio) intensidad else null,
            duracionSegundos = segundos,
        )
    }

    /**
     * Cierra el descanso activo de un ejercicio: si se pasó del objetivo anota los segundos
     * de más en su última serie registrada (estadísticas) y limpia el descanso.
     */
    private suspend fun cerrarDescanso(ejercicio: SessionExerciseEntity, ahora: Long) {
        val inicio = ejercicio.descansoInicioMillis ?: return
        val excedido = restOvertimeSeconds(inicio, ejercicio.descansoSegundos, ahora)
        if (excedido > 0) {
            val ultima = dao.setsForExercise(ejercicio.sessionId, ejercicio.orden)
                .maxByOrNull { it.numeroSerie }
            if (ultima != null) {
                dao.upsertSet(
                    ultima.copy(descansoExcedidoSegundos = ultima.descansoExcedidoSegundos + excedido)
                )
            }
        }
        dao.upsertSessionExercise(ejercicio.copy(descansoInicioMillis = null, descansoHastaMillis = null))
    }

    /** Cierra cualquier descanso activo de la sesión (al empezar otra serie o saltarlo). */
    private suspend fun cerrarDescansosDeSesion(sessionId: Long, ahora: Long) {
        dao.sessionExercises(sessionId).forEach { ejercicio ->
            if (ejercicio.descansoInicioMillis != null) cerrarDescanso(ejercicio, ahora)
        }
    }

    /**
     * Registra una serie completada y arranca el descanso del ejercicio (cuenta ascendente
     * desde 0). Antes cierra los descansos activos de la sesión, anotando el exceso de cada
     * uno en su serie anterior. El peso se guarda en kg; [SetInput.unidad] es la unidad en
     * la que lo escribió el usuario.
     */
    suspend fun registerSet(
        sessionExerciseId: Long,
        input: SetInput,
    ): Long = database.withTransaction {
        val ejercicio = dao.sessionExercise(sessionExerciseId) ?: return@withTransaction 0L
        val session = dao.session(ejercicio.sessionId) ?: return@withTransaction 0L
        if (session.finMillis != null) return@withTransaction 0L
        val ahora = System.currentTimeMillis()
        cerrarDescansosDeSesion(ejercicio.sessionId, ahora)
        val existentes = dao.setsForExercise(ejercicio.sessionId, ejercicio.orden)
        val numero = nextSetNumber(existentes)
        val datos = input.normalizado(
            timeBased = ejercicio.tipoRegistro == TipoRegistro.TIEMPO,
            esCardio = ejercicio.tipo == WorkoutType.CARDIO,
        )
        val id = dao.upsertSet(
            SetEntryEntity(
                sessionId = ejercicio.sessionId,
                exerciseId = ejercicio.exerciseId,
                nombreEjercicio = ejercicio.nombre,
                equipo = ejercicio.equipo,
                orden = ejercicio.orden,
                numeroSerie = numero,
                pesoKg = datos.pesoKg,
                unidadOriginal = datos.unidad,
                reps = datos.reps,
                completada = true,
                calentamiento = datos.calentamiento,
                intensidad = datos.intensidad,
                duracionSegundos = datos.duracionSegundos,
            )
        )
        val actual = dao.sessionExercise(sessionExerciseId) ?: ejercicio
        dao.upsertSessionExercise(
            actual.copy(
                descansoInicioMillis = ahora,
                descansoHastaMillis = null,
            )
        )
        id
    }

    suspend fun updateSet(
        setId: Long,
        input: SetInput,
    ) {
        val serie = dao.setEntry(setId) ?: return
        val ejercicio = dao.sessionExercises(serie.sessionId).firstOrNull { it.orden == serie.orden }
        val datos = input.normalizado(
            timeBased = ejercicio?.tipoRegistro == TipoRegistro.TIEMPO,
            esCardio = ejercicio?.tipo == WorkoutType.CARDIO,
        )
        dao.upsertSet(
            serie.copy(
                pesoKg = datos.pesoKg,
                unidadOriginal = datos.unidad,
                reps = datos.reps,
                calentamiento = datos.calentamiento,
                intensidad = datos.intensidad,
                duracionSegundos = datos.duracionSegundos,
            )
        )
    }

    /** Borra una serie y renumera las restantes del mismo ejercicio. */
    suspend fun deleteSet(setId: Long) = database.withTransaction {
        val serie = dao.setEntry(setId) ?: return@withTransaction
        dao.deleteSetEntry(setId)
        val restantes = dao.setsForExercise(serie.sessionId, serie.orden).sortedBy { it.numeroSerie }
        restantes.forEachIndexed { index, entry ->
            if (entry.numeroSerie != index + 1) {
                dao.upsertSet(entry.copy(numeroSerie = index + 1))
            }
        }
    }

    /** Sube o baja una serie una posición dentro del mismo ejercicio. */
    suspend fun moveSet(setId: Long, delta: Int) = database.withTransaction {
        val serie = dao.setEntry(setId) ?: return@withTransaction
        val lista = dao.setsForExercise(serie.sessionId, serie.orden).sortedBy { it.numeroSerie }
        val index = lista.indexOfFirst { it.id == setId }
        val destino = index + delta
        if (index < 0 || destino !in lista.indices) return@withTransaction
        val vecina = lista[destino]
        dao.upsertSet(serie.copy(numeroSerie = vecina.numeroSerie))
        dao.upsertSet(vecina.copy(numeroSerie = serie.numeroSerie))
    }

    suspend fun extendRest(sessionExerciseId: Long, segundos: Int = 15) {
        val ejercicio = dao.sessionExercise(sessionExerciseId) ?: return
        dao.upsertSessionExercise(
            ejercicio.copy(descansoSegundos = (ejercicio.descansoSegundos + segundos).coerceIn(30, 600))
        )
    }

    suspend fun skipRest(sessionExerciseId: Long) {
        val ejercicio = dao.sessionExercise(sessionExerciseId) ?: return
        if (ejercicio.descansoInicioMillis != null) {
            cerrarDescanso(ejercicio, System.currentTimeMillis())
        } else if (ejercicio.descansoHastaMillis != null) {
            dao.upsertSessionExercise(ejercicio.copy(descansoHastaMillis = null))
        }
    }

    /**
     * Termina la sesión. [completada] distingue si se hizo completa o incompleta (con su
     * [motivoIncompleta]); [sensacion] es la valoración opcional del usuario. En ambos casos
     * la actividad física registrada (series, XP, calorías, racha) cuenta igual.
     */
    suspend fun finishSession(
        sessionId: Long,
        completada: Boolean = true,
        motivoIncompleta: String = "",
        sensacion: SensacionEntrenamiento? = null,
    ) = database.withTransaction {
        val session = dao.session(sessionId) ?: return@withTransaction
        dao.upsertSession(
            session.copy(
                finMillis = System.currentTimeMillis(),
                completada = completada,
                motivoIncompleta = if (completada) "" else motivoIncompleta.trim(),
                sensacion = sensacion,
            )
        )
        dao.sessionExercises(sessionId).forEach { ejercicio ->
            if (ejercicio.descansoInicioMillis != null || ejercicio.descansoHastaMillis != null) {
                dao.upsertSessionExercise(
                    ejercicio.copy(descansoInicioMillis = null, descansoHastaMillis = null)
                )
            }
        }
    }

    suspend fun discardSession(sessionId: Long) = database.withTransaction {
        dao.deleteSets(sessionId)
        dao.deleteSessionExercises(sessionId)
        dao.deleteSession(sessionId)
    }

    suspend fun deleteSession(sessionId: Long) = discardSession(sessionId)

    suspend fun saveSet(set: SetEntryEntity): Long = dao.upsertSet(set)

    // ---- Backup, exportación, importación y borrado total ----

    suspend fun exportBackupData(): BackupData = BackupData(
        profile = dao.profile(),
        exercises = dao.exercises(),
        typeExercises = dao.typeExercises(),
        dayPresets = dao.allDayPresets(),
        planDays = dao.allPlanDays(),
        standardPlans = dao.allStandardPlans(),
        standardPlanDays = dao.allStandardPlanDays(),
        events = dao.allEvents(),
        resolutions = dao.allResolutions(),
        sessions = dao.allSessions(),
        sessionExercises = dao.allSessionExercises(),
        sets = dao.allSets(),
        bodyEntries = dao.allBodyEntries(),
        foodItems = dao.allFoodItems(),
        mealEntries = dao.allMealEntries(),
        mealItems = dao.allMealItems(),
        foodAliases = dao.allFoodAliases(),
        mealReminders = dao.allMealReminders(),
        savedMeals = dao.allSavedMeals(),
        savedMealItems = dao.allSavedMealItems(),
        mealPlans = dao.allMealPlans(),
        mealPlanMeals = dao.allMealPlanMeals(),
        shoppingItems = dao.allShoppingItems(),
        userRecipes = dao.allUserRecipes(),
    )

    suspend fun exportBackupJson(): String = BackupCodec.encode(exportBackupData())

    suspend fun exportBackupCsv(): String {
        val data = exportBackupData()
        return BackupCodec.encodeCsv(data.sessions, data.sessionExercises, data.sets)
    }

    /** Exporta una fila por alimento del diario de nutrición (con su comida, macros y fuente). */
    suspend fun exportNutritionCsv(zone: ZoneId = ZoneId.systemDefault()): CsvNutricion {
        val data = exportBackupData()
        return generarCsvNutricion(data.mealEntries, data.mealItems, zone)
    }

    /**
     * Restaura un backup completo: vacía las tablas y las rellena conservando ids. Si el
     * backup viniera sin perfil o sin plan estándar, `ensureSeed` completa lo mínimo.
     */
    suspend fun importBackup(data: BackupData) = database.withTransaction {
        deleteAllTables()
        if (data.exercises.isNotEmpty()) dao.insertExercisesRaw(data.exercises)
        if (data.typeExercises.isNotEmpty()) dao.insertTypeExercisesRaw(data.typeExercises)
        if (data.dayPresets.isNotEmpty()) dao.insertDayPresetsRaw(data.dayPresets)
        if (data.standardPlans.isNotEmpty()) dao.insertStandardPlans(data.standardPlans)
        if (data.standardPlanDays.isNotEmpty()) dao.insertStandardPlanDaysRaw(data.standardPlanDays)
        if (data.planDays.isNotEmpty()) dao.insertPlanDays(data.planDays)
        if (data.events.isNotEmpty()) dao.insertEvents(data.events)
        if (data.resolutions.isNotEmpty()) dao.insertResolutions(data.resolutions)
        if (data.sessions.isNotEmpty()) dao.insertSessions(data.sessions)
        if (data.sessionExercises.isNotEmpty()) dao.insertSessionExercisesRaw(data.sessionExercises)
        if (data.sets.isNotEmpty()) dao.insertSets(data.sets)
        if (data.bodyEntries.isNotEmpty()) dao.insertBodyEntriesRaw(data.bodyEntries)
        if (data.foodItems.isNotEmpty()) dao.insertFoodItems(data.foodItems)
        if (data.mealEntries.isNotEmpty()) dao.insertMealEntriesRaw(data.mealEntries)
        if (data.mealItems.isNotEmpty()) dao.insertMealItemsRaw(data.mealItems)
        if (data.foodAliases.isNotEmpty()) dao.insertFoodAliasesRaw(data.foodAliases)
        if (data.mealReminders.isNotEmpty()) dao.insertMealRemindersRaw(data.mealReminders)
        if (data.userRecipes.isNotEmpty()) dao.insertUserRecipesRaw(data.userRecipes)
        if (data.savedMeals.isNotEmpty()) dao.insertSavedMealsRaw(data.savedMeals)
        if (data.savedMealItems.isNotEmpty()) dao.insertSavedMealItemsRaw(data.savedMealItems)
        if (data.mealPlans.isNotEmpty()) dao.insertMealPlansRaw(data.mealPlans)
        if (data.mealPlanMeals.isNotEmpty()) dao.insertMealPlanMealsRaw(data.mealPlanMeals)
        if (data.shoppingItems.isNotEmpty()) dao.insertShoppingItemsRaw(data.shoppingItems)
        data.profile?.let { dao.insertProfiles(listOf(it)) }
        dao.ensureSeed()
        ensureExerciseSeed()
        ensureFoodSeed()
        ensureMealReminderSlots()
    }

    /** Borra todos los datos del usuario y deja la app como recién instalada (con el catálogo base). */
    suspend fun deleteAllData() = database.withTransaction {
        deleteAllTables()
        dao.ensureSeed()
        ensureExerciseSeed()
        ensureFoodSeed()
    }

    private suspend fun deleteAllTables() {
        dao.deleteAllBodyEntries()
        dao.deleteAllSets()
        dao.deleteAllSessionExercises()
        dao.deleteAllSessions()
        dao.deleteAllResolutions()
        dao.deleteAllEvents()
        dao.deleteAllDayPresets()
        dao.deleteAllTypeExercises()
        dao.deleteAllPlanDays()
        dao.deleteAllStandardPlanDays()
        dao.deleteAllStandardPlans()
        dao.deleteAllExercises()
        dao.deleteAllProfiles()
        dao.deleteAllMealItems()
        dao.deleteAllMealEntries()
        dao.deleteAllFoodAliases()
        dao.deleteAllMealReminders()
        dao.deleteAllSavedMeals()
        dao.deleteAllMealPlans()
        dao.deleteAllShoppingItems()
        dao.deleteAllUserRecipes()
        dao.deleteAllFoodItems()
    }

    /** Escribe la copia local automática del día (una por día) en el almacenamiento interno. */
    suspend fun ensureDailyLocalBackup(filesDir: File): Boolean = withContext(Dispatchers.IO) {
        val json = exportBackupJson()
        LocalBackupStore.writeDailyIfNeeded(filesDir, json)
    }

    suspend fun latestLocalBackupJson(filesDir: File): String? = withContext(Dispatchers.IO) {
        LocalBackupStore.latestBackup(filesDir)?.readText(Charsets.UTF_8)
    }

    fun clearLocalBackups(filesDir: File) {
        LocalBackupStore.clear(filesDir)
    }
}
