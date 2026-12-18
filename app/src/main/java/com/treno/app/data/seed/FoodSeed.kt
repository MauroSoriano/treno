package com.treno.app.data.seed

import com.treno.app.data.entity.FoodItemEntity
import com.treno.app.data.library.normalizeSearch
import com.treno.app.data.model.FuenteAlimento

/**
 * Biblioteca local curada de alimentos (valores aproximados por 100 g/ml, orientativos).
 * Incluye básicos globales (pais = null) y platos típicos de Colombia, México y España con
 * su país para priorizar resultados y desambiguar platos regionales (p. ej. buñuelo
 * colombiano vs mexicano). Se puede ampliar por país en próximas fases.
 */
object FoodSeed {
    private fun al(
        nombre: String,
        pais: String? = null,
        kcal: Double,
        prote: Double,
        carb: Double,
        grasa: Double,
        fibra: Double = 0.0,
        unidad: String? = null,
        gramos: Double? = null,
    ) = FoodItemEntity(
        nombre = nombre,
        nombreNormalizado = normalizeSearch(nombre),
        pais = pais,
        fuente = FuenteAlimento.LOCAL,
        porcionBaseGramos = 100.0,
        kcal100 = kcal,
        prote100 = prote,
        carb100 = carb,
        grasa100 = grasa,
        fibra100 = fibra,
        unidadHabitual = unidad,
        gramosPorUnidad = gramos,
        actualizadoMillis = 1L,
    )

    fun seedList(): List<FoodItemEntity> = basicos() + colombia() + mexico() + espana()

    private fun basicos(): List<FoodItemEntity> = listOf(
        al("Arroz blanco cocido", null, 130.0, 2.7, 28.2, 0.3, 0.4, "taza", 200.0),
        al("Pechuga de pollo cocida", null, 165.0, 31.0, 0.0, 3.6, 0.0, "porción", 150.0),
        al("Huevo entero cocido", null, 155.0, 13.0, 1.1, 11.0, 0.0, "unidad", 50.0),
        al("Plátano maduro", null, 89.0, 1.1, 22.8, 0.3, 2.6, "unidad", 120.0),
        al("Pan blanco", null, 265.0, 9.0, 49.0, 3.2, 2.7, "rebanada", 30.0),
        al("Leche entera", null, 61.0, 3.2, 4.8, 3.3, 0.0, "vaso", 240.0),
        al("Aceite de oliva", null, 884.0, 0.0, 0.0, 100.0, 0.0, "cucharada", 14.0),
        al("Lentejas cocidas", null, 116.0, 9.0, 20.0, 0.4, 8.0, "taza", 200.0),
        al("Frijoles negros cocidos", null, 132.0, 8.9, 23.7, 0.5, 8.7, "taza", 180.0),
        al("Aguacate", null, 160.0, 2.0, 8.5, 14.7, 6.7, "unidad", 150.0),
        al("Tomate", null, 18.0, 0.9, 3.9, 0.2, 1.2, "unidad", 120.0),
        al("Cebolla", null, 40.0, 1.1, 9.3, 0.1, 1.7, "unidad", 150.0),
        al("Pasta cocida", null, 158.0, 5.8, 30.9, 0.9, 1.8, "taza", 200.0),
        al("Atún en agua escurrido", null, 116.0, 25.5, 0.0, 0.8, 0.0, "lata", 120.0),
        al("Yogur natural", null, 61.0, 3.5, 4.7, 3.3, 0.0, "vaso", 200.0),
        al("Manzana", null, 52.0, 0.3, 13.8, 0.2, 2.4, "unidad", 180.0),
        al("Avena en hojuelas", null, 389.0, 16.9, 66.3, 6.9, 10.6, "taza", 80.0),
        al("Papa cocida", null, 87.0, 1.9, 20.1, 0.1, 1.8, "unidad", 150.0),
        al("Almendra", null, 579.0, 21.2, 21.6, 49.9, 12.5, "puñado", 30.0),
        al("Queso fresco", null, 98.0, 11.0, 3.4, 4.3, 0.0, "porción", 60.0),
        al("Huevos revueltos", null, 149.0, 10.0, 1.6, 11.0, 0.0, "porción", 150.0),
        al("Café con leche", null, 50.0, 2.6, 4.8, 2.4, 0.0, "taza", 240.0),
        al("Café solo", null, 2.0, 0.1, 0.3, 0.0, 0.0, "taza", 150.0),
        al("Té", null, 1.0, 0.0, 0.2, 0.0, 0.0, "vaso", 240.0),
        al("Jugo de naranja", null, 45.0, 0.7, 10.4, 0.2, 0.2, "vaso", 250.0),
    )

    private fun colombia(): List<FoodItemEntity> = listOf(
        al("Arepa de maíz", "CO", 218.0, 5.7, 45.0, 1.8, 2.0, "unidad", 80.0),
        al("Arepa con queso", "CO", 260.0, 9.5, 42.0, 7.0, 1.5, "unidad", 100.0),
        al("Buñuelo colombiano", "CO", 310.0, 8.0, 36.0, 15.0, 0.8, "unidad", 90.0),
        al("Empanada colombiana de carne", "CO", 245.0, 9.0, 32.0, 9.5, 1.5, "unidad", 100.0),
        al("Ajiaco santafereño", "CO", 110.0, 7.0, 12.0, 3.5, 1.5, "plato", 450.0),
        al("Bandeja paisa", "CO", 210.0, 11.0, 18.0, 10.0, 2.5, "plato", 650.0),
        al("Sancocho de pollo", "CO", 95.0, 7.5, 8.0, 3.0, 1.0, "plato", 500.0),
        al("Frijoles con arroz", "CO", 150.0, 7.0, 26.0, 2.0, 5.0, "plato", 400.0),
        al("Huevos pericos", "CO", 165.0, 10.0, 2.0, 13.0, 0.0, "porción", 150.0),
        al("Calentado", "CO", 155.0, 6.0, 22.0, 5.0, 2.5, "plato", 400.0),
        al("Pandebono", "CO", 280.0, 8.0, 36.0, 11.0, 0.7, "unidad", 70.0),
        al("Almojábana", "CO", 290.0, 9.0, 34.0, 13.0, 0.6, "unidad", 80.0),
        al("Changua", "CO", 75.0, 4.5, 5.0, 4.0, 0.0, "taza", 300.0),
        al("Tamal colombiano", "CO", 180.0, 6.0, 20.0, 8.0, 1.2, "unidad", 250.0),
        al("Patacón de plátano verde", "CO", 240.0, 2.0, 32.0, 12.0, 3.0, "unidad", 80.0),
        al("Plátano maduro frito", "CO", 250.0, 1.5, 40.0, 9.0, 2.5, "porción", 120.0),
        al("Aguapanela con queso", "CO", 90.0, 3.5, 15.0, 2.0, 0.0, "vaso", 250.0),
        al("Arroz con pollo", "CO", 170.0, 9.0, 22.0, 5.0, 1.5, "plato", 450.0),
        al("Sudado de pollo", "CO", 120.0, 10.0, 8.0, 5.0, 1.5, "plato", 400.0),
        al("Lentejas guisadas", "CO", 130.0, 8.0, 20.0, 2.0, 7.0, "plato", 350.0),
        al("Chocolate santafereño con queso", "CO", 140.0, 4.5, 22.0, 4.0, 1.0, "taza", 300.0),
        al("Mazamorra con panela", "CO", 170.0, 4.0, 33.0, 2.5, 1.0, "plato", 300.0),
    )

    private fun mexico(): List<FoodItemEntity> = listOf(
        al("Tortilla de maíz", "MX", 218.0, 5.7, 45.0, 2.8, 6.3, "unidad", 30.0),
        al("Tortilla de harina", "MX", 310.0, 8.2, 51.0, 8.0, 2.0, "unidad", 45.0),
        al("Buñuelo mexicano", "MX", 365.0, 4.5, 46.0, 18.0, 1.0, "unidad", 60.0),
        al("Taco al pastor", "MX", 220.0, 14.0, 18.0, 11.0, 2.0, "unidad", 90.0),
        al("Taco de pollo", "MX", 190.0, 14.0, 18.0, 7.0, 2.0, "unidad", 90.0),
        al("Quesadilla de queso", "MX", 280.0, 13.0, 26.0, 14.0, 1.5, "unidad", 130.0),
        al("Enchiladas verdes", "MX", 180.0, 9.0, 18.0, 8.0, 2.5, "plato", 350.0),
        al("Chilaquiles verdes", "MX", 190.0, 7.0, 22.0, 9.0, 2.5, "plato", 300.0),
        al("Tamal mexicano", "MX", 200.0, 7.0, 22.0, 9.5, 2.0, "unidad", 200.0),
        al("Pozole rojo", "MX", 105.0, 8.0, 10.0, 4.0, 2.0, "plato", 450.0),
        al("Mole poblano con pollo", "MX", 200.0, 12.0, 16.0, 10.0, 2.5, "plato", 400.0),
        al("Arroz rojo", "MX", 155.0, 3.0, 25.0, 5.0, 1.0, "porción", 200.0),
        al("Frijoles charros", "MX", 140.0, 8.0, 16.0, 5.0, 5.0, "taza", 250.0),
        al("Guacamole", "MX", 155.0, 2.0, 8.5, 14.0, 6.5, "porción", 100.0),
        al("Elote cocido", "MX", 96.0, 3.4, 21.0, 1.5, 2.4, "unidad", 150.0),
        al("Esquites", "MX", 130.0, 4.0, 20.0, 4.5, 2.5, "vaso", 200.0),
        al("Churros", "MX", 450.0, 6.0, 55.0, 22.0, 2.0, "unidad", 50.0),
        al("Flan napolitano", "MX", 180.0, 4.5, 28.0, 6.0, 0.0, "porción", 120.0),
        al("Huevos rancheros", "MX", 170.0, 9.0, 14.0, 9.0, 2.0, "plato", 300.0),
        al("Sincronizada", "MX", 260.0, 12.0, 28.0, 11.0, 1.5, "unidad", 160.0),
        al("Burrito de carne", "MX", 210.0, 10.0, 24.0, 8.0, 2.0, "unidad", 250.0),
        al("Sope de pollo", "MX", 220.0, 10.0, 28.0, 8.0, 2.0, "unidad", 130.0),
        al("Tlacoyo", "MX", 180.0, 7.0, 25.0, 6.0, 5.0, "unidad", 120.0),
    )

    private fun espana(): List<FoodItemEntity> = listOf(
        al("Tortilla de patatas", "ES", 170.0, 7.0, 15.0, 9.5, 1.5, "porción", 150.0),
        al("Paella", "ES", 160.0, 9.0, 20.0, 5.0, 1.2, "plato", 400.0),
        al("Cocido madrileño", "ES", 120.0, 8.0, 11.0, 4.5, 2.0, "plato", 500.0),
        al("Gazpacho", "ES", 45.0, 1.0, 7.0, 1.3, 1.2, "vaso", 250.0),
        al("Salmorejo", "ES", 95.0, 2.5, 12.0, 4.0, 1.2, "cuenco", 250.0),
        al("Jamón serrano", "ES", 240.0, 31.0, 0.0, 13.0, 0.0, "loncha", 25.0),
        al("Croquetas de jamón", "ES", 260.0, 9.0, 22.0, 15.0, 1.0, "unidad", 35.0),
        al("Patatas bravas", "ES", 200.0, 3.0, 25.0, 10.0, 2.5, "porción", 200.0),
        al("Pulpo a la gallega", "ES", 130.0, 15.0, 4.0, 6.0, 0.0, "porción", 200.0),
        al("Bocadillo de jamón", "ES", 260.0, 14.0, 30.0, 9.0, 1.5, "unidad", 150.0),
        al("Churros con chocolate", "ES", 330.0, 6.0, 42.0, 15.0, 2.0, "porción", 150.0),
        al("Arroz con leche", "ES", 150.0, 3.5, 25.0, 4.0, 0.2, "porción", 200.0),
        al("Lentejas estofadas", "ES", 120.0, 7.0, 17.0, 2.5, 6.0, "plato", 350.0),
        al("Garbanzos con espinacas", "ES", 135.0, 7.5, 18.0, 4.0, 6.0, "plato", 350.0),
        al("Pan integral", "ES", 247.0, 9.0, 41.0, 4.2, 6.5, "rebanada", 35.0),
        al("Sofrito de tomate y cebolla", "ES", 80.0, 1.5, 8.0, 4.5, 2.0, "cucharada", 30.0),
        al("Pisto manchego", "ES", 95.0, 2.0, 9.0, 5.5, 2.5, "plato", 300.0),
        al("Fabada asturiana", "ES", 170.0, 8.0, 14.0, 9.0, 5.0, "plato", 400.0),
        al("Torrijas", "ES", 250.0, 6.0, 35.0, 10.0, 1.0, "unidad", 100.0),
        al("Crema catalana", "ES", 190.0, 4.0, 25.0, 8.0, 0.0, "porción", 120.0),
        al("Pimientos de Padrón", "ES", 120.0, 1.5, 5.0, 10.0, 2.0, "porción", 150.0),
        al("Cóctel de gambas", "ES", 140.0, 12.0, 5.0, 8.0, 0.5, "porción", 150.0),
    )
}
