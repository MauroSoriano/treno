package com.treno.app.data.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Update
import androidx.room.Upsert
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
import com.treno.app.data.model.TipoComida
import com.treno.app.data.model.WorkoutType
import com.treno.app.data.seed.ExerciseSeed
import com.treno.app.data.seed.StandardPlanSeed
import kotlinx.coroutines.flow.Flow

@Dao
interface TrenoDao {
    // Perfil
    @Query("SELECT * FROM profile WHERE id = 1")
    fun observeProfile(): Flow<ProfileEntity?>

    @Query("SELECT * FROM profile WHERE id = 1")
    suspend fun profile(): ProfileEntity?

    @Upsert
    suspend fun upsertProfile(profile: ProfileEntity)

    // Historial corporal (una medición por fecha epochDay)
    @Query("SELECT * FROM body_entries ORDER BY fecha DESC")
    fun observeBodyEntries(): Flow<List<BodyEntryEntity>>

    @Query("SELECT * FROM body_entries ORDER BY fecha")
    suspend fun allBodyEntries(): List<BodyEntryEntity>

    @Query("SELECT * FROM body_entries WHERE fecha = :fecha LIMIT 1")
    suspend fun bodyEntryFor(fecha: Long): BodyEntryEntity?

    @Query("SELECT * FROM body_entries WHERE id = :id LIMIT 1")
    suspend fun bodyEntry(id: Long): BodyEntryEntity?

    @Upsert
    suspend fun upsertBodyEntry(entry: BodyEntryEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertBodyEntriesRaw(rows: List<BodyEntryEntity>)

    @Query("DELETE FROM body_entries WHERE id = :id")
    suspend fun deleteBodyEntry(id: Long)

    @Query("DELETE FROM body_entries")
    suspend fun deleteAllBodyEntries()

    // Alimentos de nutrición (tabla local curada + caché Open Food Facts + alimentos propios)
    @Query("SELECT * FROM food_items ORDER BY nombre")
    suspend fun allFoodItems(): List<FoodItemEntity>

    @Query("SELECT COUNT(*) FROM food_items")
    suspend fun foodItemCount(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertFoodItems(items: List<FoodItemEntity>)

    @Upsert
    suspend fun upsertFoodItem(item: FoodItemEntity): Long

    @Query("DELETE FROM food_items")
    suspend fun deleteAllFoodItems()

    // Diario de comidas (nutrición)
    @Query("SELECT * FROM meal_entries WHERE fecha = :fecha ORDER BY id")
    suspend fun mealEntriesForDate(fecha: Long): List<MealEntryEntity>

    @Query("SELECT * FROM meal_entries WHERE fecha = :fecha AND tipoComida = :tipo ORDER BY id LIMIT 1")
    suspend fun mealEntryFor(fecha: Long, tipo: TipoComida): MealEntryEntity?

    @Query("SELECT * FROM meal_entries")
    suspend fun allMealEntries(): List<MealEntryEntity>

    @Query("SELECT * FROM meal_entries WHERE id = :id LIMIT 1")
    suspend fun mealEntry(id: Long): MealEntryEntity?

    @Insert
    suspend fun insertMealEntry(entry: MealEntryEntity): Long

    @Query("DELETE FROM meal_entries WHERE id = :id")
    suspend fun deleteMealEntry(id: Long)

    @Query("DELETE FROM meal_entries")
    suspend fun deleteAllMealEntries()

    @Query("SELECT * FROM meal_items WHERE mealId = :mealId ORDER BY id")
    suspend fun mealItemsForMeal(mealId: Long): List<MealItemEntity>

    @Query("SELECT * FROM meal_items WHERE mealId IN (SELECT id FROM meal_entries WHERE fecha = :fecha) ORDER BY id")
    suspend fun mealItemsForDate(fecha: Long): List<MealItemEntity>

    @Query("SELECT * FROM meal_items")
    suspend fun allMealItems(): List<MealItemEntity>

    @Query("SELECT * FROM meal_items WHERE id = :id LIMIT 1")
    suspend fun mealItem(id: Long): MealItemEntity?

    @Insert
    suspend fun insertMealItem(item: MealItemEntity): Long

    @Upsert
    suspend fun upsertMealItem(item: MealItemEntity): Long

    @Query("DELETE FROM meal_items WHERE id = :id")
    suspend fun deleteMealItem(id: Long)

    @Query("DELETE FROM meal_items WHERE mealId = :mealId")
    suspend fun deleteMealItemsForMeal(mealId: Long)

    @Query("DELETE FROM meal_items")
    suspend fun deleteAllMealItems()

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMealEntriesRaw(rows: List<MealEntryEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMealItemsRaw(rows: List<MealItemEntity>)

    // Alimentos: favoritos y uso
    @Query("UPDATE food_items SET esFavorito = :favorito WHERE id = :id")
    suspend fun setFoodFavorite(id: Long, favorito: Boolean)

    @Query("UPDATE food_items SET vecesUsado = vecesUsado + 1, ultimoUsoMillis = :ahora WHERE id = :id")
    suspend fun markFoodUsed(id: Long, ahora: Long)

    @Query("SELECT * FROM food_items WHERE id = :id LIMIT 1")
    suspend fun foodItem(id: Long): FoodItemEntity?

    // Alias de alimentos del asistente de texto/voz
    @Query("SELECT * FROM food_aliases")
    suspend fun allFoodAliases(): List<FoodAliasEntity>

    @Query("SELECT * FROM food_aliases WHERE alias = :alias LIMIT 1")
    suspend fun foodAlias(alias: String): FoodAliasEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertFoodAlias(alias: FoodAliasEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertFoodAliasesRaw(rows: List<FoodAliasEntity>)

    @Query("DELETE FROM food_aliases")
    suspend fun deleteAllFoodAliases()

    // Recordatorios de comidas
    @Query("SELECT * FROM meal_reminders ORDER BY orden")
    suspend fun allMealReminders(): List<MealReminderEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMealRemindersRaw(rows: List<MealReminderEntity>)

    @Query("DELETE FROM meal_reminders")
    suspend fun deleteAllMealReminders()

    // Comidas guardadas
    @Query("SELECT * FROM saved_meals ORDER BY createdAt DESC")
    suspend fun allSavedMeals(): List<SavedMealEntity>

    @Query("SELECT * FROM saved_meal_items")
    suspend fun allSavedMealItems(): List<SavedMealItemEntity>

    @Insert
    suspend fun insertSavedMeal(meal: SavedMealEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSavedMealsRaw(rows: List<SavedMealEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSavedMealItemsRaw(rows: List<SavedMealItemEntity>)

    @Query("DELETE FROM saved_meals WHERE id = :id")
    suspend fun deleteSavedMeal(id: Long)

    @Query("DELETE FROM saved_meals")
    suspend fun deleteAllSavedMeals()

    // Plan de comidas
    @Query("SELECT * FROM meal_plans ORDER BY id DESC LIMIT 1")
    suspend fun currentMealPlan(): MealPlanEntity?

    @Query("SELECT * FROM meal_plans")
    suspend fun allMealPlans(): List<MealPlanEntity>

    @Query("SELECT * FROM meal_plan_meals ORDER BY dia, orden")
    suspend fun allMealPlanMeals(): List<MealPlanMealEntity>

    @Query("SELECT * FROM meal_plan_meals WHERE planId = :planId ORDER BY dia, orden")
    suspend fun mealPlanMeals(planId: Long): List<MealPlanMealEntity>

    @Query("SELECT * FROM meal_plan_meals WHERE id = :id LIMIT 1")
    suspend fun mealPlanMeal(id: Long): MealPlanMealEntity?

    @Insert
    suspend fun insertMealPlan(plan: MealPlanEntity): Long

    @Insert
    suspend fun insertMealPlanMeals(rows: List<MealPlanMealEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMealPlansRaw(rows: List<MealPlanEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMealPlanMealsRaw(rows: List<MealPlanMealEntity>)

    @Update
    suspend fun updateMealPlanMeal(meal: MealPlanMealEntity)

    @Update
    suspend fun updateMealPlan(plan: MealPlanEntity)

    @Query("DELETE FROM meal_plan_meals WHERE planId = :planId AND dia = :dia")
    suspend fun deleteMealPlanMealsForDay(planId: Long, dia: Int)

    @Query("DELETE FROM meal_plans WHERE id = :id")
    suspend fun deleteMealPlan(id: Long)

    @Query("DELETE FROM meal_plans")
    suspend fun deleteAllMealPlans()

    // Lista de la compra
    @Query("SELECT * FROM shopping_items ORDER BY categoria, nombre")
    suspend fun allShoppingItems(): List<ShoppingItemEntity>

    @Insert
    suspend fun insertShoppingItems(rows: List<ShoppingItemEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertShoppingItemsRaw(rows: List<ShoppingItemEntity>)

    @Query("UPDATE shopping_items SET marcado = :marcado WHERE id = :id")
    suspend fun setShoppingItemChecked(id: Long, marcado: Boolean)

    @Query("DELETE FROM shopping_items WHERE id = :id")
    suspend fun deleteShoppingItem(id: Long)

    @Query("DELETE FROM shopping_items WHERE marcado = 1")
    suspend fun deleteCheckedShoppingItems()

    @Query("DELETE FROM shopping_items")
    suspend fun deleteAllShoppingItems()

    // Recetas propias
    @Query("SELECT * FROM user_recipes ORDER BY createdAt DESC")
    suspend fun allUserRecipes(): List<UserRecipeEntity>

    @Insert
    suspend fun insertUserRecipe(recipe: UserRecipeEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertUserRecipesRaw(rows: List<UserRecipeEntity>)

    @Query("DELETE FROM user_recipes WHERE id = :id")
    suspend fun deleteUserRecipe(id: Long)

    @Query("DELETE FROM user_recipes")
    suspend fun deleteAllUserRecipes()

    @Update
    suspend fun updateMealEntry(entry: MealEntryEntity)

    // Ejercicios
    @Query("SELECT * FROM exercises ORDER BY orden, nombre")
    fun observeExercises(): Flow<List<ExerciseEntity>>

    @Query("SELECT * FROM exercises ORDER BY orden, nombre")
    suspend fun exercises(): List<ExerciseEntity>

    @Query("SELECT COUNT(*) FROM exercises")
    suspend fun exerciseCount(): Int

    @Insert
    suspend fun insertExercises(exercises: List<ExerciseEntity>)

    @Upsert
    suspend fun upsertExercise(exercise: ExerciseEntity): Long

    @Query("SELECT IFNULL(MAX(orden), 0) FROM exercises")
    suspend fun maxExerciseOrder(): Int

    @Query("SELECT * FROM exercises WHERE id = :id")
    suspend fun exercise(id: Long): ExerciseEntity?

    @Query("DELETE FROM exercises WHERE id = :id")
    suspend fun deleteExercise(id: Long)

    // Ejercicios habituales por tipo (seleccionados de la biblioteca)
    @Query("SELECT * FROM type_exercises ORDER BY tipo, orden, exerciseId")
    fun observeTypeExercises(): Flow<List<TypeExerciseEntity>>

    @Query("SELECT * FROM type_exercises ORDER BY tipo, orden, exerciseId")
    suspend fun typeExercises(): List<TypeExerciseEntity>

    @Query("SELECT * FROM type_exercises WHERE tipo = :tipo ORDER BY orden, exerciseId")
    suspend fun typeExercisesFor(tipo: WorkoutType): List<TypeExerciseEntity>

    @Query("SELECT COUNT(*) FROM type_exercises")
    suspend fun typeExerciseCount(): Int

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertTypeExercise(row: TypeExerciseEntity)

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertTypeExercises(rows: List<TypeExerciseEntity>)

    @Query("DELETE FROM type_exercises WHERE tipo = :tipo AND exerciseId = :exerciseId")
    suspend fun deleteTypeExercise(tipo: WorkoutType, exerciseId: Long)

    // Plantillas propias por día de la semana (0 = lunes … 6 = domingo)
    @Query("SELECT * FROM day_presets ORDER BY diaSemana, orden, exerciseId")
    fun observeDayPresets(): Flow<List<DayPresetEntity>>

    @Query("SELECT * FROM day_presets WHERE diaSemana = :diaSemana ORDER BY orden, exerciseId")
    suspend fun dayPresets(diaSemana: Int): List<DayPresetEntity>

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertDayPresets(rows: List<DayPresetEntity>)

    @Query("DELETE FROM day_presets WHERE diaSemana = :diaSemana")
    suspend fun deleteDayPreset(diaSemana: Int)

    // Plan semanal (fechas en epochDay)
    @Query("SELECT * FROM plan_days WHERE fecha BETWEEN :desde AND :hasta ORDER BY fecha")
    fun observePlanDays(desde: Long, hasta: Long): Flow<List<PlanDayEntity>>

    @Query("SELECT * FROM plan_days WHERE fecha BETWEEN :desde AND :hasta ORDER BY fecha")
    suspend fun planDaysBetween(desde: Long, hasta: Long): List<PlanDayEntity>

    @Query("SELECT * FROM plan_days WHERE fecha = :fecha")
    suspend fun planDay(fecha: Long): PlanDayEntity?

    @Upsert
    suspend fun upsertPlanDay(day: PlanDayEntity)

    @Query("DELETE FROM plan_days WHERE fecha = :fecha")
    suspend fun deletePlanDay(fecha: Long)

    @Query("DELETE FROM plan_days WHERE fecha BETWEEN :desde AND :hasta")
    suspend fun deletePlanDaysBetween(desde: Long, hasta: Long)

    // Plan estándar (rutina base persistente)
    @Query("SELECT * FROM standard_plans ORDER BY id LIMIT 1")
    fun observeStandardPlan(): Flow<StandardPlanEntity?>

    @Query("SELECT * FROM standard_plans ORDER BY id LIMIT 1")
    suspend fun standardPlan(): StandardPlanEntity?

    @Query("SELECT COUNT(*) FROM standard_plans")
    suspend fun standardPlanCount(): Int

    @Insert
    suspend fun insertStandardPlan(plan: StandardPlanEntity): Long

    @Query("SELECT * FROM standard_plan_days ORDER BY diaSemana")
    fun observeStandardPlanDays(): Flow<List<StandardPlanDayEntity>>

    @Query("SELECT * FROM standard_plan_days WHERE planId = :planId ORDER BY diaSemana")
    suspend fun standardPlanDays(planId: Long): List<StandardPlanDayEntity>

    @Upsert
    suspend fun upsertStandardPlanDay(day: StandardPlanDayEntity)

    @Query("DELETE FROM standard_plan_days WHERE planId = :planId AND diaSemana = :diaSemana")
    suspend fun deleteStandardPlanDay(planId: Long, diaSemana: Int)

    // Eventos inesperados
    @Query(
        "SELECT * FROM unexpected_events WHERE fechaFin >= :desde AND fechaInicio <= :hasta ORDER BY fechaInicio"
    )
    fun observeEvents(desde: Long, hasta: Long): Flow<List<UnexpectedEventEntity>>

    @Upsert
    suspend fun upsertEvent(event: UnexpectedEventEntity): Long

    @Query("DELETE FROM unexpected_events WHERE id = :id")
    suspend fun deleteEvent(id: Long)

    // Resoluciones de eventos
    @Query("SELECT * FROM event_resolutions WHERE fecha BETWEEN :desde AND :hasta ORDER BY fecha, id")
    fun observeResolutions(desde: Long, hasta: Long): Flow<List<EventResolutionEntity>>

    @Query("SELECT * FROM event_resolutions WHERE id = :id")
    suspend fun resolution(id: Long): EventResolutionEntity?

    @Query("SELECT * FROM event_resolutions WHERE eventId = :eventId ORDER BY id DESC")
    suspend fun resolutionsForEvent(eventId: Long): List<EventResolutionEntity>

    @Query("SELECT * FROM event_resolutions WHERE eventId = :eventId AND fecha = :fecha")
    suspend fun resolutionFor(eventId: Long, fecha: Long): EventResolutionEntity?

    @Upsert
    suspend fun upsertResolution(resolution: EventResolutionEntity): Long

    @Query("DELETE FROM event_resolutions WHERE id = :id")
    suspend fun deleteResolution(id: Long)

    @Query("DELETE FROM event_resolutions WHERE fecha BETWEEN :desde AND :hasta")
    suspend fun deleteResolutionsBetween(desde: Long, hasta: Long)

    // Sesiones y series
    @Query("SELECT * FROM sessions ORDER BY inicioMillis DESC")
    fun observeSessions(): Flow<List<SessionEntity>>

    @Query("SELECT * FROM sessions WHERE finMillis IS NULL ORDER BY inicioMillis DESC LIMIT 1")
    fun observeActiveSession(): Flow<SessionEntity?>

    @Query("SELECT * FROM sessions WHERE finMillis IS NULL ORDER BY inicioMillis DESC LIMIT 1")
    suspend fun activeSession(): SessionEntity?

    @Query("SELECT * FROM sessions WHERE inicioMillis BETWEEN :desde AND :hasta ORDER BY inicioMillis DESC")
    fun observeSessionsBetween(desde: Long, hasta: Long): Flow<List<SessionEntity>>

    @Query("SELECT * FROM sessions WHERE id = :id")
    suspend fun session(id: Long): SessionEntity?

    @Upsert
    suspend fun upsertSession(session: SessionEntity): Long

    @Query("DELETE FROM sessions WHERE id = :id")
    suspend fun deleteSession(id: Long)

    // Ejercicios de la sesión (snapshot)
    @Query("SELECT * FROM session_exercises WHERE sessionId = :sessionId ORDER BY orden")
    fun observeSessionExercises(sessionId: Long): Flow<List<SessionExerciseEntity>>

    @Query("SELECT * FROM session_exercises ORDER BY sessionId, orden")
    fun observeAllSessionExercises(): Flow<List<SessionExerciseEntity>>

    @Query("SELECT * FROM session_exercises WHERE sessionId = :sessionId ORDER BY orden")
    suspend fun sessionExercises(sessionId: Long): List<SessionExerciseEntity>

    @Query("SELECT * FROM session_exercises WHERE id = :id")
    suspend fun sessionExercise(id: Long): SessionExerciseEntity?

    @Insert
    suspend fun insertSessionExercise(row: SessionExerciseEntity): Long

    @Upsert
    suspend fun upsertSessionExercise(row: SessionExerciseEntity): Long

    @Query("DELETE FROM session_exercises WHERE id = :id")
    suspend fun deleteSessionExercise(id: Long)

    @Query("DELETE FROM session_exercises WHERE sessionId = :sessionId")
    suspend fun deleteSessionExercises(sessionId: Long)

    @Query("SELECT * FROM set_entries WHERE sessionId = :sessionId ORDER BY orden, numeroSerie")
    fun observeSets(sessionId: Long): Flow<List<SetEntryEntity>>

    @Query("SELECT * FROM set_entries ORDER BY sessionId, orden, numeroSerie")
    fun observeAllSets(): Flow<List<SetEntryEntity>>

    @Query("SELECT * FROM set_entries WHERE sessionId = :sessionId ORDER BY orden, numeroSerie")
    suspend fun setsForSession(sessionId: Long): List<SetEntryEntity>

    @Query("SELECT * FROM set_entries WHERE sessionId = :sessionId AND orden = :orden ORDER BY numeroSerie")
    suspend fun setsForExercise(sessionId: Long, orden: Int): List<SetEntryEntity>

    @Query("SELECT * FROM set_entries WHERE id = :id")
    suspend fun setEntry(id: Long): SetEntryEntity?

    @Upsert
    suspend fun upsertSet(set: SetEntryEntity): Long

    @Query("DELETE FROM set_entries WHERE id = :id")
    suspend fun deleteSetEntry(id: Long)

    @Query("DELETE FROM set_entries WHERE sessionId = :sessionId AND orden = :orden")
    suspend fun deleteSetsForExercise(sessionId: Long, orden: Int)

    @Query("DELETE FROM set_entries WHERE sessionId = :sessionId")
    suspend fun deleteSets(sessionId: Long)

    /** Primera ejecución: perfil por defecto, catálogo inicial y plan estándar. Idempotente. */
    @Transaction
    suspend fun ensureSeed() {
        if (exerciseCount() == 0) insertExercises(ExerciseSeed.seedList())
        if (profile() == null) upsertProfile(ProfileEntity())
        if (standardPlanCount() == 0) {
            val planId = insertStandardPlan(
                StandardPlanEntity(nombre = StandardPlanSeed.DEFAULT_NAME, esPredeterminado = true)
            )
            insertStandardPlanDays(
                StandardPlanSeed.defaultDays().map { (dia, tipos) ->
                    StandardPlanDayEntity(planId = planId, diaSemana = dia, tipos = tipos)
                }
            )
            // Por defecto, cada tipo propone los ejercicios del seed de ese mismo tipo.
            if (typeExerciseCount() == 0) {
                insertTypeExercises(
                    exercises()
                        .filter { it.tipo != WorkoutType.DESCANSO }
                        .map { TypeExerciseEntity(tipo = it.tipo, exerciseId = it.id, orden = it.orden) }
                )
            }
        }
    }

    @Insert
    suspend fun insertStandardPlanDays(days: List<StandardPlanDayEntity>)

    // ---- Backup / exportación / borrado total ----
    // Lectura completa de todas las tablas (para exportar el backup)
    @Query("SELECT * FROM plan_days ORDER BY fecha")
    suspend fun allPlanDays(): List<PlanDayEntity>

    @Query("SELECT * FROM standard_plans ORDER BY id")
    suspend fun allStandardPlans(): List<StandardPlanEntity>

    @Query("SELECT * FROM standard_plan_days ORDER BY planId, diaSemana")
    suspend fun allStandardPlanDays(): List<StandardPlanDayEntity>

    @Query("SELECT * FROM unexpected_events ORDER BY id")
    suspend fun allEvents(): List<UnexpectedEventEntity>

    @Query("SELECT * FROM event_resolutions ORDER BY id")
    suspend fun allResolutions(): List<EventResolutionEntity>

    @Query("SELECT * FROM sessions ORDER BY id")
    suspend fun allSessions(): List<SessionEntity>

    @Query("SELECT * FROM session_exercises ORDER BY sessionId, orden")
    suspend fun allSessionExercises(): List<SessionExerciseEntity>

    @Query("SELECT * FROM set_entries ORDER BY sessionId, orden, numeroSerie")
    suspend fun allSets(): List<SetEntryEntity>

    @Query("SELECT * FROM day_presets ORDER BY diaSemana, orden")
    suspend fun allDayPresets(): List<DayPresetEntity>

    // Inserción masiva conservando ids (importar backup)
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertProfiles(rows: List<ProfileEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertExercisesRaw(rows: List<ExerciseEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTypeExercisesRaw(rows: List<TypeExerciseEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertDayPresetsRaw(rows: List<DayPresetEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPlanDays(rows: List<PlanDayEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertStandardPlans(rows: List<StandardPlanEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertStandardPlanDaysRaw(rows: List<StandardPlanDayEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertEvents(rows: List<UnexpectedEventEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertResolutions(rows: List<EventResolutionEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSessions(rows: List<SessionEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSessionExercisesRaw(rows: List<SessionExerciseEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSets(rows: List<SetEntryEntity>)

    // Borrado de todas las tablas (en orden hijo → padre)
    @Query("DELETE FROM set_entries") suspend fun deleteAllSets()
    @Query("DELETE FROM session_exercises") suspend fun deleteAllSessionExercises()
    @Query("DELETE FROM sessions") suspend fun deleteAllSessions()
    @Query("DELETE FROM event_resolutions") suspend fun deleteAllResolutions()
    @Query("DELETE FROM unexpected_events") suspend fun deleteAllEvents()
    @Query("DELETE FROM day_presets") suspend fun deleteAllDayPresets()
    @Query("DELETE FROM type_exercises") suspend fun deleteAllTypeExercises()
    @Query("DELETE FROM plan_days") suspend fun deleteAllPlanDays()
    @Query("DELETE FROM standard_plan_days") suspend fun deleteAllStandardPlanDays()
    @Query("DELETE FROM standard_plans") suspend fun deleteAllStandardPlans()
    @Query("DELETE FROM exercises") suspend fun deleteAllExercises()
    @Query("DELETE FROM profile") suspend fun deleteAllProfiles()
}
