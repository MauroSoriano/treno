package com.treno.app.ui.screen

import com.treno.app.data.entity.ProfileEntity
import com.treno.app.data.entity.ShoppingItemEntity
import com.treno.app.data.model.TipoComida
import com.treno.app.data.nutrition.ComidaGuardada
import com.treno.app.data.nutrition.PlanGuardado
import com.treno.app.data.nutrition.Receta
import com.treno.app.data.nutrition.UserRecipeInput

/** Petición externa para abrir Nutrición con el asistente listo (deep link o Asistente). */
data class NutritionAssistantRequest(
    val texto: String? = null,
    val escanear: Boolean = false,
    val id: Long = System.nanoTime(),
)

/** Acciones del recetario (recetas propias y añadir ingredientes a la compra). */
data class RecipesActions(
    val loadUserRecipes: suspend () -> List<Receta> = { emptyList() },
    val addUserRecipe: suspend (UserRecipeInput) -> Long? = { null },
    val deleteUserRecipe: suspend (Long) -> Boolean = { false },
    val addRecipeToShopping: suspend (Receta) -> Int = { 0 },
)

/** Acciones del plan de comidas, las comidas guardadas y la lista de la compra. */
data class PlanActions(
    val loadSavedMeals: suspend () -> List<ComidaGuardada> = { emptyList() },
    val saveMealAsSaved: suspend (Long, TipoComida, String) -> Long? = { _, _, _ -> null },
    val deleteSavedMeal: suspend (Long) -> Unit = {},
    val registerSavedMeal: suspend (Long, TipoComida, Long) -> Int = { _, _, _ -> 0 },
    val loadPlan: suspend () -> PlanGuardado? = { null },
    val generatePlan: suspend (Int, ProfileEntity?) -> PlanGuardado? = { _, _ -> null },
    val setCravingsForDay: suspend (Int, String?, ProfileEntity?) -> PlanGuardado? = { _, _, _ -> null },
    val setMealCravings: suspend (Int, Long, String?, ProfileEntity?) -> PlanGuardado? = { _, _, _, _ -> null },
    val deletePlan: suspend () -> Unit = {},
    val swapMeal: suspend (Long, ProfileEntity?) -> Boolean = { _, _ -> false },
    val addPlanMealToDiary: suspend (Long, Long) -> Long = { _, _ -> 0L },
    val addPlanDayToDiary: suspend (Long, Int) -> List<Long> = { _, _ -> emptyList() },
    val removeMealItems: suspend (List<Long>) -> Unit = {},
    val loadShopping: suspend () -> List<ShoppingItemEntity> = { emptyList() },
    val generateShoppingFromPlan: suspend () -> Int = { 0 },
    val toggleShopping: suspend (Long, Boolean) -> Unit = { _, _ -> },
    val deleteShopping: suspend (Long) -> Unit = {},
    val deleteCheckedShopping: suspend () -> Unit = {},
    val clearShopping: suspend () -> Unit = {},
)
