package com.treno.app.data.backup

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
import com.treno.app.data.model.AvailableUnits
import com.treno.app.data.model.DayStatus
import com.treno.app.data.model.Equipment
import com.treno.app.data.model.EventAction
import com.treno.app.data.model.FuenteAlimento
import com.treno.app.data.model.IntensidadCardio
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
import com.treno.app.data.model.defaultTipoRegistro
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale
import org.json.JSONArray
import org.json.JSONObject

/** Todo el contenido de la base de datos local, listo para exportar o importar. */
data class BackupData(
    val exportedAt: Long = System.currentTimeMillis(),
    val profile: ProfileEntity? = null,
    val exercises: List<ExerciseEntity> = emptyList(),
    val typeExercises: List<TypeExerciseEntity> = emptyList(),
    val dayPresets: List<DayPresetEntity> = emptyList(),
    val planDays: List<PlanDayEntity> = emptyList(),
    val standardPlans: List<StandardPlanEntity> = emptyList(),
    val standardPlanDays: List<StandardPlanDayEntity> = emptyList(),
    val events: List<UnexpectedEventEntity> = emptyList(),
    val resolutions: List<EventResolutionEntity> = emptyList(),
    val sessions: List<SessionEntity> = emptyList(),
    val sessionExercises: List<SessionExerciseEntity> = emptyList(),
    val sets: List<SetEntryEntity> = emptyList(),
    val bodyEntries: List<BodyEntryEntity> = emptyList(),
    val foodItems: List<FoodItemEntity> = emptyList(),
    val mealEntries: List<MealEntryEntity> = emptyList(),
    val mealItems: List<MealItemEntity> = emptyList(),
    val foodAliases: List<FoodAliasEntity> = emptyList(),
    val mealReminders: List<MealReminderEntity> = emptyList(),
    val savedMeals: List<SavedMealEntity> = emptyList(),
    val savedMealItems: List<SavedMealItemEntity> = emptyList(),
    val mealPlans: List<MealPlanEntity> = emptyList(),
    val mealPlanMeals: List<MealPlanMealEntity> = emptyList(),
    val shoppingItems: List<ShoppingItemEntity> = emptyList(),
    val userRecipes: List<UserRecipeEntity> = emptyList(),
) {
    val isEmpty: Boolean
        get() = profile == null && exercises.isEmpty() && planDays.isEmpty() &&
            sessions.isEmpty() && sets.isEmpty() && foodItems.isEmpty() &&
            mealEntries.isEmpty() && mealItems.isEmpty() && foodAliases.isEmpty() &&
            mealReminders.isEmpty() && savedMeals.isEmpty() && savedMealItems.isEmpty() &&
            mealPlans.isEmpty() && mealPlanMeals.isEmpty() && shoppingItems.isEmpty() &&
            userRecipes.isEmpty()
}

/**
 * Codifica/decodifica el backup completo en JSON legible y exporta el historial a CSV.
 * El JSON es la copia íntegra (restaura tal cual); el CSV es solo para leer o analizar.
 */
object BackupCodec {
    const val APP_TAG = "treno"
    const val SCHEMA = 1

    // ---------- JSON: codificar ----------

    fun encode(data: BackupData): String {
        val root = JSONObject()
        root.put("app", APP_TAG)
        root.put("schema", SCHEMA)
        root.put("exportedAt", data.exportedAt)
        data.profile?.let { root.put("profile", encodeProfile(it)) }
        root.put("exercises", JSONArray().apply { data.exercises.forEach { put(encodeExercise(it)) } })
        root.put("typeExercises", JSONArray().apply { data.typeExercises.forEach { put(encodeTypeExercise(it)) } })
        root.put("dayPresets", JSONArray().apply { data.dayPresets.forEach { put(encodeDayPreset(it)) } })
        root.put("planDays", JSONArray().apply { data.planDays.forEach { put(encodePlanDay(it)) } })
        root.put("standardPlans", JSONArray().apply { data.standardPlans.forEach { put(encodeStandardPlan(it)) } })
        root.put("standardPlanDays", JSONArray().apply { data.standardPlanDays.forEach { put(encodeStandardPlanDay(it)) } })
        root.put("events", JSONArray().apply { data.events.forEach { put(encodeEvent(it)) } })
        root.put("resolutions", JSONArray().apply { data.resolutions.forEach { put(encodeResolution(it)) } })
        root.put("sessions", JSONArray().apply { data.sessions.forEach { put(encodeSession(it)) } })
        root.put("sessionExercises", JSONArray().apply { data.sessionExercises.forEach { put(encodeSessionExercise(it)) } })
        root.put("sets", JSONArray().apply { data.sets.forEach { put(encodeSet(it)) } })
        root.put("bodyEntries", JSONArray().apply { data.bodyEntries.forEach { put(encodeBodyEntry(it)) } })
        root.put("foodItems", JSONArray().apply { data.foodItems.forEach { put(encodeFoodItem(it)) } })
        root.put("mealEntries", JSONArray().apply { data.mealEntries.forEach { put(encodeMealEntry(it)) } })
        root.put("mealItems", JSONArray().apply { data.mealItems.forEach { put(encodeMealItem(it)) } })
        root.put("foodAliases", JSONArray().apply { data.foodAliases.forEach { put(encodeFoodAlias(it)) } })
        root.put("mealReminders", JSONArray().apply { data.mealReminders.forEach { put(encodeMealReminder(it)) } })
        root.put("savedMeals", JSONArray().apply { data.savedMeals.forEach { put(encodeSavedMeal(it)) } })
        root.put("savedMealItems", JSONArray().apply { data.savedMealItems.forEach { put(encodeSavedMealItem(it)) } })
        root.put("mealPlans", JSONArray().apply { data.mealPlans.forEach { put(encodeMealPlan(it)) } })
        root.put("mealPlanMeals", JSONArray().apply { data.mealPlanMeals.forEach { put(encodeMealPlanMeal(it)) } })
        root.put("shoppingItems", JSONArray().apply { data.shoppingItems.forEach { put(encodeShoppingItem(it)) } })
        root.put("userRecipes", JSONArray().apply { data.userRecipes.forEach { put(encodeUserRecipe(it)) } })
        return root.toString(2)
    }

    private fun encodeSavedMeal(m: SavedMealEntity) = JSONObject().apply {
        put("id", m.id)
        put("nombre", m.nombre)
        put("tipoComida", m.tipoComida.name)
        put("descripcion", m.descripcion)
        put("createdAt", m.createdAt)
    }

    private fun encodeSavedMealItem(i: SavedMealItemEntity) = JSONObject().apply {
        put("id", i.id)
        put("savedMealId", i.savedMealId)
        put("foodId", i.foodId ?: JSONObject.NULL)
        put("nombre", i.nombre)
        put("cantidad", i.cantidad)
        put("unidad", i.unidad)
        put("gramos", i.gramos)
        put("kcal", i.kcal)
        put("proteG", i.proteG)
        put("carbG", i.carbG)
        put("grasG", i.grasG)
        put("fibraG", i.fibraG)
        put("fuente", i.fuente.name)
        put("createdAt", i.createdAt)
    }

    private fun encodeMealPlan(p: MealPlanEntity) = JSONObject().apply {
        put("id", p.id)
        put("nombre", p.nombre)
        put("creadoMillis", p.creadoMillis)
        put("dias", p.dias)
        put("objetivoKcal", p.objetivoKcal)
        put("objetivoProteG", p.objetivoProteG)
        put("objetivoCarbG", p.objetivoCarbG)
        put("objetivoGrasG", p.objetivoGrasG)
        put("objetivoFibraG", p.objetivoFibraG)
        p.cocina?.takeIf { it.isNotBlank() }?.let { put("cocina", it) }
        p.antojosPorDia?.takeIf { it.isNotBlank() }?.let { put("antojosPorDia", it) }
    }

    private fun encodeMealPlanMeal(m: MealPlanMealEntity) = JSONObject().apply {
        put("id", m.id)
        put("planId", m.planId)
        put("dia", m.dia)
        put("orden", m.orden)
        put("tipoComida", m.tipoComida.name)
        put("etiqueta", m.etiqueta)
        put("recetaId", m.recetaId ?: JSONObject.NULL)
        put("savedMealId", m.savedMealId ?: JSONObject.NULL)
        put("nombre", m.nombre)
        put("raciones", m.raciones)
        put("kcal", m.kcal)
        put("proteG", m.proteG)
        put("carbG", m.carbG)
        put("grasG", m.grasG)
        put("fibraG", m.fibraG)
        put("imagen", m.imagen)
        if (m.cocina != null) put("cocina", m.cocina)
    }

    private fun encodeShoppingItem(i: ShoppingItemEntity) = JSONObject().apply {
        put("id", i.id)
        put("nombre", i.nombre)
        put("categoria", i.categoria)
        put("cantidadTexto", i.cantidadTexto)
        put("marcado", i.marcado)
        put("createdAt", i.createdAt)
    }

    private fun encodeUserRecipe(r: UserRecipeEntity) = JSONObject().apply {
        put("id", r.id)
        put("nombre", r.nombre)
        put("descripcion", r.descripcion)
        put("raciones", r.raciones)
        put("minutos", r.minutos)
        put("ingredientesTexto", r.ingredientesTexto)
        put("pasosTexto", r.pasosTexto)
        put("kcal", r.kcal)
        put("proteG", r.proteG)
        put("carbG", r.carbG)
        put("grasG", r.grasG)
        put("fibraG", r.fibraG)
        put("createdAt", r.createdAt)
    }

    private fun encodeMealReminder(r: MealReminderEntity) = JSONObject().apply {
        put("id", r.id)
        put("orden", r.orden)
        put("tipoComida", r.tipoComida.name)
        put("etiqueta", r.etiqueta)
        put("hora", r.hora)
        put("minuto", r.minuto)
        put("horaFin", r.horaFin ?: JSONObject.NULL)
        put("minutoFin", r.minutoFin ?: JSONObject.NULL)
        put("activo", r.activo)
    }

    private fun encodeFoodAlias(a: FoodAliasEntity) = JSONObject().apply {
        put("alias", a.alias)
        put("foodId", a.foodId)
        put("createdAt", a.createdAt)
    }

    private fun encodeMealEntry(e: MealEntryEntity) = JSONObject().apply {
        put("id", e.id)
        put("fecha", e.fecha)
        put("tipoComida", e.tipoComida.name)
        put("horaMillis", e.horaMillis)
        put("descripcion", e.descripcion)
        put("origen", e.origen.name)
        put("createdAt", e.createdAt)
    }

    private fun encodeMealItem(i: MealItemEntity) = JSONObject().apply {
        put("id", i.id)
        put("mealId", i.mealId)
        put("foodId", i.foodId ?: JSONObject.NULL)
        put("nombre", i.nombre)
        put("cantidad", i.cantidad)
        put("unidad", i.unidad)
        put("gramos", i.gramos)
        put("kcal", i.kcal)
        put("proteG", i.proteG)
        put("carbG", i.carbG)
        put("grasG", i.grasG)
        put("fibraG", i.fibraG)
        put("fuente", i.fuente.name)
        put("createdAt", i.createdAt)
    }

    private fun decodeFoodAlias(o: JSONObject) = FoodAliasEntity(
        alias = o.optString("alias", ""),
        foodId = o.optLong("foodId", 0),
        createdAt = o.optLong("createdAt", 0),
    )

    private fun decodeMealReminder(o: JSONObject) = MealReminderEntity(
        id = o.optInt("id", 0),
        orden = o.optInt("orden", 0),
        tipoComida = o.enumOr("tipoComida", com.treno.app.data.model.TipoComida.SNACK),
        etiqueta = o.optString("etiqueta", ""),
        hora = o.optInt("hora", 12),
        minuto = o.optInt("minuto", 0),
        horaFin = o.nullableInt("horaFin"),
        minutoFin = o.nullableInt("minutoFin"),
        activo = o.optBoolean("activo", true),
    )

    private fun decodeSavedMeal(o: JSONObject) = SavedMealEntity(
        id = o.optLong("id", 0),
        nombre = o.optString("nombre", "Comida"),
        tipoComida = o.enumOr("tipoComida", com.treno.app.data.model.TipoComida.DESAYUNO),
        descripcion = o.optString("descripcion", ""),
        createdAt = o.optLong("createdAt", 0),
    )

    private fun decodeSavedMealItem(o: JSONObject) = SavedMealItemEntity(
        id = o.optLong("id", 0),
        savedMealId = o.optLong("savedMealId", 0),
        foodId = o.nullableLong("foodId"),
        nombre = o.optString("nombre", "Alimento"),
        cantidad = o.optDouble("cantidad", 0.0),
        unidad = o.optString("unidad", "g"),
        gramos = o.optDouble("gramos", 0.0),
        kcal = o.optDouble("kcal", 0.0),
        proteG = o.optDouble("proteG", 0.0),
        carbG = o.optDouble("carbG", 0.0),
        grasG = o.optDouble("grasG", 0.0),
        fibraG = o.optDouble("fibraG", 0.0),
        fuente = o.enumOr("fuente", FuenteAlimento.LOCAL),
        createdAt = o.optLong("createdAt", 0),
    )

    private fun decodeMealPlan(o: JSONObject) = MealPlanEntity(
        id = o.optLong("id", 0),
        nombre = o.optString("nombre", "Plan"),
        creadoMillis = o.optLong("creadoMillis", 0),
        dias = o.optInt("dias", 7),
        objetivoKcal = o.optInt("objetivoKcal", 0),
        objetivoProteG = o.optInt("objetivoProteG", 0),
        objetivoCarbG = o.optInt("objetivoCarbG", 0),
        objetivoGrasG = o.optInt("objetivoGrasG", 0),
        objetivoFibraG = o.optInt("objetivoFibraG", 0),
        cocina = o.optString("cocina", "").takeIf { it.isNotBlank() },
        antojosPorDia = o.optString("antojosPorDia", "").takeIf { it.isNotBlank() },
    )

    private fun decodeMealPlanMeal(o: JSONObject) = MealPlanMealEntity(
        id = o.optLong("id", 0),
        planId = o.optLong("planId", 0),
        dia = o.optInt("dia", 0),
        orden = o.optInt("orden", 0),
        tipoComida = o.enumOr("tipoComida", com.treno.app.data.model.TipoComida.SNACK),
        etiqueta = o.optString("etiqueta", ""),
        recetaId = o.nullableLong("recetaId"),
        savedMealId = o.nullableLong("savedMealId"),
        nombre = o.optString("nombre", "Plato"),
        raciones = o.optDouble("raciones", 1.0),
        kcal = o.optDouble("kcal", 0.0),
        proteG = o.optDouble("proteG", 0.0),
        carbG = o.optDouble("carbG", 0.0),
        grasG = o.optDouble("grasG", 0.0),
        fibraG = o.optDouble("fibraG", 0.0),
        imagen = o.optString("imagen", ""),
        cocina = o.optString("cocina", "").takeIf { it.isNotBlank() },
    )

    private fun decodeShoppingItem(o: JSONObject) = ShoppingItemEntity(
        id = o.optLong("id", 0),
        nombre = o.optString("nombre", ""),
        categoria = o.optString("categoria", "Otros"),
        cantidadTexto = o.optString("cantidadTexto", ""),
        marcado = o.optBoolean("marcado", false),
        createdAt = o.optLong("createdAt", 0),
    )

    private fun decodeUserRecipe(o: JSONObject) = UserRecipeEntity(
        id = o.optLong("id", 0),
        nombre = o.optString("nombre", "Receta"),
        descripcion = o.optString("descripcion", ""),
        raciones = o.optInt("raciones", 1),
        minutos = o.optInt("minutos", 15),
        ingredientesTexto = o.optString("ingredientesTexto", ""),
        pasosTexto = o.optString("pasosTexto", ""),
        kcal = o.optInt("kcal", 0),
        proteG = o.optInt("proteG", 0),
        carbG = o.optInt("carbG", 0),
        grasG = o.optInt("grasG", 0),
        fibraG = o.optInt("fibraG", 0),
        createdAt = o.optLong("createdAt", 0),
    )

    private fun encodeFoodItem(f: FoodItemEntity) = JSONObject().apply {
        put("id", f.id)
        put("nombre", f.nombre)
        put("nombreNormalizado", f.nombreNormalizado)
        put("pais", f.pais ?: JSONObject.NULL)
        put("fuente", f.fuente.name)
        put("codigoBarras", f.codigoBarras ?: JSONObject.NULL)
        put("porcionBaseGramos", f.porcionBaseGramos)
        put("kcal100", f.kcal100)
        put("prote100", f.prote100)
        put("carb100", f.carb100)
        put("grasa100", f.grasa100)
        put("fibra100", f.fibra100)
        putNullable("azucares100", f.azucares100)
        putNullable("sodio100Mg", f.sodio100Mg)
        put("unidadHabitual", f.unidadHabitual ?: JSONObject.NULL)
        putNullable("gramosPorUnidad", f.gramosPorUnidad)
        put("imagenUrl", f.imagenUrl ?: JSONObject.NULL)
        put("esFavorito", f.esFavorito)
        put("vecesUsado", f.vecesUsado)
        put("ultimoUsoMillis", f.ultimoUsoMillis ?: JSONObject.NULL)
        put("actualizadoMillis", f.actualizadoMillis)
    }

    private fun decodeFoodItem(o: JSONObject) = FoodItemEntity(
        id = o.optLong("id", 0),
        nombre = o.optString("nombre", "Alimento"),
        nombreNormalizado = o.optString("nombreNormalizado", ""),
        pais = if (o.isNull("pais")) null else o.optString("pais", "").ifBlank { null },
        fuente = o.enumOr("fuente", FuenteAlimento.LOCAL),
        codigoBarras = if (o.isNull("codigoBarras")) null else o.optString("codigoBarras", "").ifBlank { null },
        porcionBaseGramos = o.optDouble("porcionBaseGramos", 100.0),
        kcal100 = o.optDouble("kcal100", 0.0),
        prote100 = o.optDouble("prote100", 0.0),
        carb100 = o.optDouble("carb100", 0.0),
        grasa100 = o.optDouble("grasa100", 0.0),
        fibra100 = o.optDouble("fibra100", 0.0),
        azucares100 = o.nullableDouble("azucares100"),
        sodio100Mg = o.nullableDouble("sodio100Mg"),
        unidadHabitual = if (o.isNull("unidadHabitual")) null else o.optString("unidadHabitual", "").ifBlank { null },
        gramosPorUnidad = o.nullableDouble("gramosPorUnidad"),
        imagenUrl = if (o.isNull("imagenUrl")) null else o.optString("imagenUrl", "").ifBlank { null },
        esFavorito = o.optBoolean("esFavorito", false),
        vecesUsado = o.optInt("vecesUsado", 0),
        ultimoUsoMillis = o.nullableLong("ultimoUsoMillis"),
        actualizadoMillis = o.optLong("actualizadoMillis", 0L),
    )

    private fun decodeMealEntry(o: JSONObject) = MealEntryEntity(
        id = o.optLong("id", 0),
        fecha = o.optLong("fecha", 0),
        tipoComida = o.enumOr("tipoComida", TipoComida.SNACK),
        horaMillis = o.optLong("horaMillis", 0),
        descripcion = o.optString("descripcion", ""),
        origen = o.enumOr("origen", OrigenComida.MANUAL),
        createdAt = o.optLong("createdAt", 0),
    )

    private fun decodeMealItem(o: JSONObject) = MealItemEntity(
        id = o.optLong("id", 0),
        mealId = o.optLong("mealId", 0),
        foodId = o.nullableLong("foodId"),
        nombre = o.optString("nombre", "Alimento"),
        cantidad = o.optDouble("cantidad", 0.0),
        unidad = o.optString("unidad", "g"),
        gramos = o.optDouble("gramos", 0.0),
        kcal = o.optDouble("kcal", 0.0),
        proteG = o.optDouble("proteG", 0.0),
        carbG = o.optDouble("carbG", 0.0),
        grasG = o.optDouble("grasG", 0.0),
        fibraG = o.optDouble("fibraG", 0.0),
        fuente = o.enumOr("fuente", FuenteAlimento.LOCAL),
        createdAt = o.optLong("createdAt", 0),
    )

    private fun encodeBodyEntry(e: BodyEntryEntity) = JSONObject().apply {
        put("id", e.id)
        put("fecha", e.fecha)
        putNullable("pesoKg", e.pesoKg)
        putNullable("grasaCorporalPct", e.grasaCorporalPct)
        putNullable("masaMuscularKg", e.masaMuscularKg)
        putNullable("cuelloCm", e.cuelloCm)
        putNullable("cinturaCm", e.cinturaCm)
        putNullable("caderaCm", e.caderaCm)
        putNullable("pechoCm", e.pechoCm)
        putNullable("brazoCm", e.brazoCm)
    }

    private fun decodeBodyEntry(o: JSONObject) = BodyEntryEntity(
        id = o.optLong("id", 0),
        fecha = o.optLong("fecha", 0),
        pesoKg = o.nullableDouble("pesoKg"),
        grasaCorporalPct = o.nullableDouble("grasaCorporalPct"),
        masaMuscularKg = o.nullableDouble("masaMuscularKg"),
        cuelloCm = o.nullableDouble("cuelloCm"),
        cinturaCm = o.nullableDouble("cinturaCm"),
        caderaCm = o.nullableDouble("caderaCm"),
        pechoCm = o.nullableDouble("pechoCm"),
        brazoCm = o.nullableDouble("brazoCm"),
    )

    private fun typesToNames(types: List<WorkoutType>): String = types.joinToString(",") { it.name }

    private fun encodeProfile(p: ProfileEntity) = JSONObject().apply {
        put("id", p.id)
        put("weightUnit", p.weightUnit.name)
        put("weeklyGoal", p.weeklyGoal)
        put("onboardingDone", p.onboardingDone)
        put("nombre", p.nombre)
        putNullable("pesoKg", p.pesoKg)
        put("alturaCm", p.alturaCm ?: JSONObject.NULL)
        put("edad", p.edad ?: JSONObject.NULL)
        put("sexo", p.sexo?.name ?: JSONObject.NULL)
        putNullable("grasaCorporalPct", p.grasaCorporalPct)
        putNullable("masaMuscularKg", p.masaMuscularKg)
        put("recordatorioActivo", p.recordatorioActivo)
        put("recordatorioHora", p.recordatorioHora)
        put("recordatorioMinuto", p.recordatorioMinuto)
        put("avisoDescanso", p.avisoDescanso)
        put("resumenSemanalActivo", p.resumenSemanalActivo)
        putNullable("cuelloCm", p.cuelloCm)
        putNullable("cinturaCm", p.cinturaCm)
        putNullable("caderaCm", p.caderaCm)
        putNullable("pechoCm", p.pechoCm)
        putNullable("brazoCm", p.brazoCm)
        put("composicionManual", p.composicionManual)
        put("fotoPerfil", p.fotoPerfil ?: JSONObject.NULL)
        put("pais", p.pais ?: JSONObject.NULL)
        put("objetivoNutricion", p.objetivoNutricion?.name ?: JSONObject.NULL)
        put("ritmoNutricion", p.ritmoNutricion)
        put("comidasPorDia", p.comidasPorDia)
        put("restriccionesNutricion", JSONArray().apply { p.restriccionesNutricion.forEach { put(it.name) } })
        put("alimentosEvitados", JSONArray().apply { p.alimentosEvitados.forEach { put(it) } })
        put("actividadDiaria", p.actividadDiaria?.name ?: JSONObject.NULL)
        put("recordatorioComidasActivo", p.recordatorioComidasActivo)
        put("recordatorioComidaHora", p.recordatorioComidaHora)
        put("recordatorioComidaMinuto", p.recordatorioComidaMinuto)
        put("resumenSemanalNutricion", p.resumenSemanalNutricion)
        put("nutricionOnboardingDone", p.nutricionOnboardingDone)
        put("macrosPorTipoDia", p.macrosPorTipoDia)
        put("objetivoEntrenoKcal", p.objetivoEntrenoKcal ?: JSONObject.NULL)
        put("objetivoEntrenoProteG", p.objetivoEntrenoProteG ?: JSONObject.NULL)
        put("objetivoEntrenoCarbG", p.objetivoEntrenoCarbG ?: JSONObject.NULL)
        put("objetivoEntrenoGrasG", p.objetivoEntrenoGrasG ?: JSONObject.NULL)
        put("objetivoDescansoKcal", p.objetivoDescansoKcal ?: JSONObject.NULL)
        put("objetivoDescansoProteG", p.objetivoDescansoProteG ?: JSONObject.NULL)
        put("objetivoDescansoCarbG", p.objetivoDescansoCarbG ?: JSONObject.NULL)
        put("objetivoDescansoGrasG", p.objetivoDescansoGrasG ?: JSONObject.NULL)
    }

    private fun JSONObject.stringList(key: String): List<String> {
        val arr = optJSONArray(key) ?: return emptyList()
        return (0 until arr.length()).mapNotNull { i -> arr.optString(i).takeIf { it.isNotBlank() } }
    }

    private fun JSONArray.enumNames(): List<String> =
        (0 until length()).mapNotNull { i -> optString(i).takeIf { it.isNotBlank() } }

    private fun encodeExercise(e: ExerciseEntity) = JSONObject().apply {
        put("id", e.id)
        put("nombre", e.nombre)
        put("tipo", e.tipo.name)
        put("musculoPrincipal", e.musculoPrincipal)
        put("musculosSecundarios", e.musculosSecundarios)
        put("equipo", e.equipo.name)
        put("unidades", e.unidades.name)
        put("notas", e.notas)
        put("esPropio", e.esPropio)
        put("orden", e.orden)
        put("tipoRegistro", e.tipoRegistro.name)
    }

    private fun encodeTypeExercise(t: TypeExerciseEntity) = JSONObject().apply {
        put("tipo", t.tipo.name)
        put("exerciseId", t.exerciseId)
        put("orden", t.orden)
    }

    private fun encodeDayPreset(d: DayPresetEntity) = JSONObject().apply {
        put("diaSemana", d.diaSemana)
        put("exerciseId", d.exerciseId)
        put("orden", d.orden)
    }

    private fun encodePlanDay(d: PlanDayEntity) = JSONObject().apply {
        put("id", d.id)
        put("fecha", d.fecha)
        put("tipos", typesToNames(d.tipos))
        put("estado", d.estado.name)
        put("notas", d.notas)
        put("plantillaId", d.plantillaId ?: JSONObject.NULL)
    }

    private fun encodeStandardPlan(p: StandardPlanEntity) = JSONObject().apply {
        put("id", p.id)
        put("nombre", p.nombre)
        put("esPredeterminado", p.esPredeterminado)
    }

    private fun encodeStandardPlanDay(d: StandardPlanDayEntity) = JSONObject().apply {
        put("planId", d.planId)
        put("diaSemana", d.diaSemana)
        put("tipos", typesToNames(d.tipos))
    }

    private fun encodeEvent(e: UnexpectedEventEntity) = JSONObject().apply {
        put("id", e.id)
        put("fechaInicio", e.fechaInicio)
        put("fechaFin", e.fechaFin)
        put("motivo", e.motivo)
    }

    private fun encodeResolution(r: EventResolutionEntity) = JSONObject().apply {
        put("id", r.id)
        put("eventId", r.eventId)
        put("fecha", r.fecha)
        put("accion", r.accion.name)
        put("tiposAfectados", typesToNames(r.tiposAfectados))
        put("tiposSaltadosSinDia", typesToNames(r.tiposSaltadosSinDia))
        put("snapshotBefore", r.snapshotBefore)
    }

    private fun encodeSession(s: SessionEntity) = JSONObject().apply {
        put("id", s.id)
        put("inicioMillis", s.inicioMillis)
        put("finMillis", s.finMillis ?: JSONObject.NULL)
        put("tipo", s.tipo.name)
        put("tipos", typesToNames(s.tipos))
        put("planDayId", s.planDayId ?: JSONObject.NULL)
        put("notas", s.notas)
        put("completada", s.completada)
        put("motivoIncompleta", s.motivoIncompleta)
        put("sensacion", s.sensacion?.name ?: JSONObject.NULL)
    }

    private fun encodeSessionExercise(e: SessionExerciseEntity) = JSONObject().apply {
        put("id", e.id)
        put("sessionId", e.sessionId)
        put("orden", e.orden)
        put("exerciseId", e.exerciseId ?: JSONObject.NULL)
        put("nombre", e.nombre)
        put("tipo", e.tipo.name)
        put("equipo", e.equipo.name)
        put("notas", e.notas)
        put("descansoSegundos", e.descansoSegundos)
        put("descansoHastaMillis", e.descansoHastaMillis ?: JSONObject.NULL)
        put("descansoInicioMillis", e.descansoInicioMillis ?: JSONObject.NULL)
        put("tipoRegistro", e.tipoRegistro.name)
    }

    private fun encodeSet(s: SetEntryEntity) = JSONObject().apply {
        put("id", s.id)
        put("sessionId", s.sessionId)
        put("exerciseId", s.exerciseId ?: JSONObject.NULL)
        put("nombreEjercicio", s.nombreEjercicio)
        put("equipo", s.equipo.name)
        put("orden", s.orden)
        put("numeroSerie", s.numeroSerie)
        putNullable("pesoKg", s.pesoKg)
        put("unidadOriginal", s.unidadOriginal.name)
        put("reps", s.reps ?: JSONObject.NULL)
        put("completada", s.completada)
        put("calentamiento", s.calentamiento)
        put("rir", s.rir ?: JSONObject.NULL)
        put("notas", s.notas)
        put("intensidad", s.intensidad?.name ?: JSONObject.NULL)
        put("duracionSegundos", s.duracionSegundos ?: JSONObject.NULL)
        put("descansoExcedidoSegundos", s.descansoExcedidoSegundos)
    }

    private fun JSONObject.putNullable(key: String, value: Double?) {
        put(key, value ?: JSONObject.NULL)
    }

    // ---------- JSON: decodificar ----------

    /** Devuelve null si el texto no es un backup válido de Treno. */
    fun decode(json: String): BackupData? = runCatching {
        val root = JSONObject(json)
        if (root.optString("app") != APP_TAG) return null
        val schema = root.optInt("schema", 0)
        if (schema !in 1..SCHEMA) return null
        BackupData(
            exportedAt = root.optLong("exportedAt", System.currentTimeMillis()),
            profile = root.optJSONObject("profile")?.let { decodeProfile(it) },
            exercises = root.objects("exercises").map { decodeExercise(it) },
            typeExercises = root.objects("typeExercises").map { decodeTypeExercise(it) },
            dayPresets = root.objects("dayPresets").map { decodeDayPreset(it) },
            planDays = root.objects("planDays").map { decodePlanDay(it) },
            standardPlans = root.objects("standardPlans").map { decodeStandardPlan(it) },
            standardPlanDays = root.objects("standardPlanDays").map { decodeStandardPlanDay(it) },
            events = root.objects("events").map { decodeEvent(it) },
            resolutions = root.objects("resolutions").map { decodeResolution(it) },
            sessions = root.objects("sessions").map { decodeSession(it) },
            sessionExercises = root.objects("sessionExercises").map { decodeSessionExercise(it) },
            sets = root.objects("sets").map { decodeSet(it) },
            bodyEntries = root.objects("bodyEntries").map { decodeBodyEntry(it) },
            foodItems = root.objects("foodItems").map { decodeFoodItem(it) },
            mealEntries = root.objects("mealEntries").map { decodeMealEntry(it) },
            mealItems = root.objects("mealItems").map { decodeMealItem(it) },
            foodAliases = root.objects("foodAliases").map { decodeFoodAlias(it) },
            mealReminders = root.objects("mealReminders").map { decodeMealReminder(it) },
            savedMeals = root.objects("savedMeals").map { decodeSavedMeal(it) },
            savedMealItems = root.objects("savedMealItems").map { decodeSavedMealItem(it) },
            mealPlans = root.objects("mealPlans").map { decodeMealPlan(it) },
            mealPlanMeals = root.objects("mealPlanMeals").map { decodeMealPlanMeal(it) },
            shoppingItems = root.objects("shoppingItems").map { decodeShoppingItem(it) },
            userRecipes = root.objects("userRecipes").map { decodeUserRecipe(it) },
        )
    }.getOrNull()

    private fun JSONObject.objects(key: String): List<JSONObject> {
        val arr = optJSONArray(key) ?: return emptyList()
        return (0 until arr.length()).mapNotNull { arr.optJSONObject(it) }
    }

    private fun JSONObject.nullableDouble(key: String): Double? =
        if (isNull(key)) null else optDouble(key).takeIf { !it.isNaN() }

    private fun JSONObject.nullableLong(key: String): Long? =
        if (isNull(key)) null else optLong(key)

    private fun JSONObject.nullableInt(key: String): Int? =
        if (isNull(key)) null else optInt(key)

    private inline fun <reified T : Enum<T>> JSONObject.enumOr(key: String, default: T): T {
        val name = optString(key)
        return enumValues<T>().firstOrNull { it.name == name } ?: default
    }

    private inline fun <reified T : Enum<T>> JSONObject.enumOrNull(key: String): T? {
        val name = optString(key)
        if (name.isBlank()) return null
        return enumValues<T>().firstOrNull { it.name == name }
    }

    private fun parseTypes(value: String): List<WorkoutType> =
        if (value.isBlank()) {
            emptyList()
        } else {
            value.split(",").mapNotNull { name -> WorkoutType.entries.firstOrNull { it.name == name } }
        }

    private fun decodeProfile(o: JSONObject) = ProfileEntity(
        id = o.optInt("id", 1),
        weightUnit = o.enumOr("weightUnit", WeightUnit.KG),
        weeklyGoal = o.optInt("weeklyGoal", 4).coerceIn(1, 7),
        onboardingDone = o.optBoolean("onboardingDone", false),
        nombre = o.optString("nombre", ""),
        pesoKg = o.nullableDouble("pesoKg"),
        alturaCm = o.nullableInt("alturaCm"),
        edad = o.nullableInt("edad"),
        sexo = o.enumOrNull<Sexo>("sexo"),
        grasaCorporalPct = o.nullableDouble("grasaCorporalPct"),
        masaMuscularKg = o.nullableDouble("masaMuscularKg"),
        recordatorioActivo = o.optBoolean("recordatorioActivo", false),
        recordatorioHora = o.optInt("recordatorioHora", 20).coerceIn(0, 23),
        recordatorioMinuto = o.optInt("recordatorioMinuto", 0).coerceIn(0, 59),
        avisoDescanso = o.optBoolean("avisoDescanso", true),
        resumenSemanalActivo = o.optBoolean("resumenSemanalActivo", false),
        cuelloCm = o.nullableDouble("cuelloCm"),
        cinturaCm = o.nullableDouble("cinturaCm"),
        caderaCm = o.nullableDouble("caderaCm"),
        pechoCm = o.nullableDouble("pechoCm"),
        brazoCm = o.nullableDouble("brazoCm"),
        composicionManual = o.optBoolean("composicionManual", false),
        fotoPerfil = if (o.isNull("fotoPerfil")) null else o.optString("fotoPerfil", "").ifBlank { null },
        pais = if (o.isNull("pais")) null else o.optString("pais", "").ifBlank { null },
        objetivoNutricion = o.enumOrNull<ObjetivoNutricion>("objetivoNutricion"),
        ritmoNutricion = o.optInt("ritmoNutricion", 0),
        comidasPorDia = o.optInt("comidasPorDia", 3).coerceIn(2, 6),
        restriccionesNutricion = o.optJSONArray("restriccionesNutricion")?.enumNames().orEmpty()
            .mapNotNull { name -> RestriccionNutricion.entries.firstOrNull { it.name == name } },
        alimentosEvitados = o.stringList("alimentosEvitados"),
        actividadDiaria = o.enumOrNull<NivelActividad>("actividadDiaria"),
        recordatorioComidasActivo = o.optBoolean("recordatorioComidasActivo", false),
        recordatorioComidaHora = o.optInt("recordatorioComidaHora", 13).coerceIn(0, 23),
        recordatorioComidaMinuto = o.optInt("recordatorioComidaMinuto", 0).coerceIn(0, 59),
        resumenSemanalNutricion = o.optBoolean("resumenSemanalNutricion", false),
        nutricionOnboardingDone = o.optBoolean("nutricionOnboardingDone", false),
        macrosPorTipoDia = o.optBoolean("macrosPorTipoDia", false),
        objetivoEntrenoKcal = o.nullableInt("objetivoEntrenoKcal"),
        objetivoEntrenoProteG = o.nullableInt("objetivoEntrenoProteG"),
        objetivoEntrenoCarbG = o.nullableInt("objetivoEntrenoCarbG"),
        objetivoEntrenoGrasG = o.nullableInt("objetivoEntrenoGrasG"),
        objetivoDescansoKcal = o.nullableInt("objetivoDescansoKcal"),
        objetivoDescansoProteG = o.nullableInt("objetivoDescansoProteG"),
        objetivoDescansoCarbG = o.nullableInt("objetivoDescansoCarbG"),
        objetivoDescansoGrasG = o.nullableInt("objetivoDescansoGrasG"),
    )

    private fun decodeExercise(o: JSONObject): ExerciseEntity {
        val tipo = o.enumOr("tipo", WorkoutType.CUERPO_COMPLETO)
        val nombre = o.optString("nombre", "Ejercicio").ifBlank { "Ejercicio" }
        val registro = if (o.has("tipoRegistro")) {
            o.enumOr("tipoRegistro", defaultTipoRegistro(tipo, nombre))
        } else {
            defaultTipoRegistro(tipo, nombre)
        }
        return ExerciseEntity(
            id = o.optLong("id", 0),
            nombre = nombre,
            tipo = tipo,
            musculoPrincipal = o.optString("musculoPrincipal", ""),
            musculosSecundarios = o.optString("musculosSecundarios", ""),
            equipo = o.enumOr("equipo", Equipment.OTRO),
            unidades = o.enumOr("unidades", AvailableUnits.AMBAS),
            notas = o.optString("notas", ""),
            esPropio = o.optBoolean("esPropio", false),
            orden = o.optInt("orden", 0),
            tipoRegistro = registro,
        )
    }

    private fun decodeTypeExercise(o: JSONObject) = TypeExerciseEntity(
        tipo = o.enumOr("tipo", WorkoutType.CUERPO_COMPLETO),
        exerciseId = o.optLong("exerciseId", 0),
        orden = o.optInt("orden", 0),
    )

    private fun decodeDayPreset(o: JSONObject) = DayPresetEntity(
        diaSemana = o.optInt("diaSemana", 0).coerceIn(0, 6),
        exerciseId = o.optLong("exerciseId", 0),
        orden = o.optInt("orden", 0),
    )

    private fun decodePlanDay(o: JSONObject) = PlanDayEntity(
        id = o.optLong("id", 0),
        fecha = o.optLong("fecha", 0),
        tipos = parseTypes(o.optString("tipos", "")),
        estado = o.enumOr("estado", DayStatus.NORMAL),
        notas = o.optString("notas", ""),
        plantillaId = o.nullableLong("plantillaId"),
    )

    private fun decodeStandardPlan(o: JSONObject) = StandardPlanEntity(
        id = o.optLong("id", 0),
        nombre = o.optString("nombre", "Plan estándar"),
        esPredeterminado = o.optBoolean("esPredeterminado", false),
    )

    private fun decodeStandardPlanDay(o: JSONObject) = StandardPlanDayEntity(
        planId = o.optLong("planId", 0),
        diaSemana = o.optInt("diaSemana", 0).coerceIn(0, 6),
        tipos = parseTypes(o.optString("tipos", "")),
    )

    private fun decodeEvent(o: JSONObject) = UnexpectedEventEntity(
        id = o.optLong("id", 0),
        fechaInicio = o.optLong("fechaInicio", 0),
        fechaFin = o.optLong("fechaFin", 0),
        motivo = o.optString("motivo", ""),
    )

    private fun decodeResolution(o: JSONObject) = EventResolutionEntity(
        id = o.optLong("id", 0),
        eventId = o.optLong("eventId", 0),
        fecha = o.optLong("fecha", 0),
        accion = o.enumOr("accion", EventAction.SALTAR),
        tiposAfectados = parseTypes(o.optString("tiposAfectados", "")),
        tiposSaltadosSinDia = parseTypes(o.optString("tiposSaltadosSinDia", "")),
        snapshotBefore = o.optString("snapshotBefore", ""),
    )

    private fun decodeSession(o: JSONObject) = SessionEntity(
        id = o.optLong("id", 0),
        inicioMillis = o.optLong("inicioMillis", 0),
        finMillis = o.nullableLong("finMillis"),
        tipo = o.enumOr("tipo", WorkoutType.CUERPO_COMPLETO),
        tipos = parseTypes(o.optString("tipos", "")),
        planDayId = o.nullableLong("planDayId"),
        notas = o.optString("notas", ""),
        completada = o.optBoolean("completada", true),
        motivoIncompleta = o.optString("motivoIncompleta", ""),
        sensacion = o.enumOrNull<SensacionEntrenamiento>("sensacion"),
    )

    private fun decodeSessionExercise(o: JSONObject): SessionExerciseEntity {
        val tipo = o.enumOr("tipo", WorkoutType.CUERPO_COMPLETO)
        val nombre = o.optString("nombre", "")
        val registro = if (o.has("tipoRegistro")) {
            o.enumOr("tipoRegistro", defaultTipoRegistro(tipo, nombre))
        } else {
            defaultTipoRegistro(tipo, nombre)
        }
        return SessionExerciseEntity(
            id = o.optLong("id", 0),
            sessionId = o.optLong("sessionId", 0),
            orden = o.optInt("orden", 0),
            exerciseId = o.nullableLong("exerciseId"),
            nombre = nombre,
            tipo = tipo,
            equipo = o.enumOr("equipo", Equipment.OTRO),
            notas = o.optString("notas", ""),
            descansoSegundos = o.optInt("descansoSegundos", 90),
            descansoHastaMillis = o.nullableLong("descansoHastaMillis"),
            descansoInicioMillis = o.nullableLong("descansoInicioMillis")
                ?: o.nullableLong("descansoHastaMillis")?.minus(o.optInt("descansoSegundos", 90) * 1000L),
            tipoRegistro = registro,
        )
    }

    private fun decodeSet(o: JSONObject) = SetEntryEntity(
        id = o.optLong("id", 0),
        sessionId = o.optLong("sessionId", 0),
        exerciseId = o.nullableLong("exerciseId"),
        nombreEjercicio = o.optString("nombreEjercicio", ""),
        equipo = o.enumOr("equipo", Equipment.OTRO),
        orden = o.optInt("orden", 0),
        numeroSerie = o.optInt("numeroSerie", 1),
        pesoKg = o.nullableDouble("pesoKg"),
        unidadOriginal = o.enumOr("unidadOriginal", WeightUnit.KG),
        reps = o.nullableInt("reps"),
        completada = o.optBoolean("completada", true),
        calentamiento = o.optBoolean("calentamiento", false),
        rir = o.nullableInt("rir"),
        notas = o.optString("notas", ""),
        intensidad = o.enumOrNull<IntensidadCardio>("intensidad"),
        duracionSegundos = o.nullableInt("duracionSegundos"),
        descansoExcedidoSegundos = o.optInt("descansoExcedidoSegundos", 0),
    )

    // ---------- CSV (historial legible) ----------

    private const val CSV_HEADER =
        "fecha,hora,tipo_sesion,ejercicio,equipo,serie,peso_kg,unidad,reps_o_minutos,calentamiento,completada"

    fun encodeCsv(
        sessions: List<SessionEntity>,
        sessionExercises: List<SessionExerciseEntity>,
        sets: List<SetEntryEntity>,
        zone: ZoneId = ZoneId.systemDefault(),
    ): String {
        val sesionesPorId = sessions.associateBy { it.id }
        val fechaFmt = DateTimeFormatter.ofPattern("yyyy-MM-dd", Locale.ROOT)
        val horaFmt = DateTimeFormatter.ofPattern("HH:mm", Locale.ROOT)
        val sb = StringBuilder()
        sb.append(CSV_HEADER).append("\r\n")
        val ordenados = sets.sortedWith(
            compareBy<SetEntryEntity> { sesionesPorId[it.sessionId]?.inicioMillis ?: 0L }
                .thenBy { it.orden }
                .thenBy { it.numeroSerie }
        )
        for (set in ordenados) {
            val sesion = sesionesPorId[set.sessionId] ?: continue
            val fecha = Instant.ofEpochMilli(sesion.inicioMillis).atZone(zone).toLocalDateTime()
            val tipos = sesion.tipos.ifEmpty { listOf(sesion.tipo) }.joinToString(" + ") { it.label }
            val peso = set.pesoKg?.let { String.format(Locale.US, "%.2f", it) } ?: ""
            val celdas = listOf(
                fechaFmt.format(fecha),
                horaFmt.format(fecha),
                tipos,
                set.nombreEjercicio,
                set.equipo.label,
                set.numeroSerie.toString(),
                peso,
                if (set.pesoKg != null) set.unidadOriginal.name else "",
                set.reps?.toString() ?: "",
                if (set.calentamiento) "si" else "no",
                if (set.completada) "si" else "no",
            )
            sb.append(celdas.joinToString(",") { csvEscape(it) }).append("\r\n")
        }
        return sb.toString()
    }

    private fun csvEscape(value: String): String {
        val necesita = value.any { it == ',' || it == '"' || it == '\n' || it == '\r' }
        return if (necesita) "\"" + value.replace("\"", "\"\"") + "\"" else value
    }
}
