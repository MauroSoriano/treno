package com.treno.app.data.nutrition

import com.treno.app.data.model.RestriccionNutricion
import java.net.URLEncoder
import java.util.Locale

/** Receta del recetario integrado de Treno (valores por ración, orientativos). */
data class Receta(
    val id: Long,
    val nombre: String,
    /** País al que pertenece (ISO-2) o null si es una receta básica global. */
    val pais: String?,
    val descripcion: String,
    val minutos: Int,
    val raciones: Int,
    val ingredientes: List<String>,
    val pasos: List<String>,
    val kcal: Int,
    val proteG: Int,
    val carbG: Int,
    val grasG: Int,
    val fibraG: Int,
    /** Tema en español para buscar el vídeo de la receta en YouTube. */
    val videoBusqueda: String,
    /** Clave de la foto local (recurso `food_*`). */
    val imagen: String,
    /** Cocina o estilo para recetas que no son de Colombia/México/España (Italiana, India…). */
    val cocina: String = "",
    /** true si es una receta creada por el usuario (id negativo, foto por nombre). */
    val esPropia: Boolean = false,
)

/**
 * Recetario integrado: platos típicos de Colombia, México y España más básicos saludables.
 * Cada receta lleva foto local, ingredientes, pasos, macros por ración y un enlace a vídeos
 * en español (YouTube con `hl=es`).
 */
object RecipeBook {
    val recetas: List<Receta> = listOf(
        // ------------------------------ Colombia ------------------------------
        Receta(
            id = 1, nombre = "Arepa con queso a la plancha", pais = "CO",
            descripcion = "Dorada por fuera y con queso derretido por dentro.",
            minutos = 10, raciones = 2,
            ingredientes = listOf(
                "2 arepas de maíz (160 g)",
                "60 g de queso fresco rallado",
                "1 cucharadita de aceite de oliva (5 ml)",
            ),
            pasos = listOf(
                "Calienta la plancha o sartén antiadherente a fuego medio con unas gotas de aceite.",
                "Abre las arepas por la mitad y rellénalas con el queso.",
                "Dora 2–3 minutos por cada lado hasta que el queso se derrita.",
                "Sirve calientes; puedes acompañarlas con tomate o aguacate.",
            ),
            kcal = 280, proteG = 13, carbG = 38, grasG = 9, fibraG = 2,
            videoBusqueda = "arepa con queso a la plancha", imagen = "food_arepa",
        ),
        Receta(
            id = 2, nombre = "Huevos pericos con arepa", pais = "CO",
            descripcion = "Desayuno colombiano clásico en 15 minutos.",
            minutos = 15, raciones = 1,
            ingredientes = listOf(
                "2 huevos",
                "1/2 tomate picado",
                "1/4 de cebolla picada",
                "1 cucharadita de aceite (5 ml)",
                "1 arepa de maíz (80 g)",
            ),
            pasos = listOf(
                "Sofríe la cebolla y el tomate en el aceite durante 2 minutos.",
                "Bate los huevos con una pizca de sal y agrégalos a la sartén.",
                "Revuelve a fuego medio hasta que cuajen; no los dejes secar.",
                "Sirve con la arepa caliente.",
            ),
            kcal = 380, proteG = 20, carbG = 37, grasG = 18, fibraG = 3,
            videoBusqueda = "huevos pericos con arepa", imagen = "food_huevos_pericos",
        ),
        Receta(
            id = 3, nombre = "Arroz con pollo casero", pais = "CO",
            descripcion = "Comida de casa para compartir.",
            minutos = 35, raciones = 2,
            ingredientes = listOf(
                "1 taza de arroz blanco (200 g cocido)",
                "200 g de pechuga de pollo en cubos",
                "1/2 cebolla picada",
                "1 tomate picado",
                "1 zanahoria pequeña",
                "1 cucharada de aceite (14 ml)",
                "1 taza de caldo de pollo",
            ),
            pasos = listOf(
                "Sofríe la cebolla y el tomate en el aceite hasta que ablanden.",
                "Añade el pollo y dóralo por todos lados.",
                "Incorpora el arroz, la zanahoria y el caldo; mezcla bien.",
                "Cocina tapado a fuego bajo 18–20 minutos, hasta que el arroz esté tierno.",
                "Deja reposar 5 minutos y sirve.",
            ),
            kcal = 480, proteG = 34, carbG = 55, grasG = 12, fibraG = 3,
            videoBusqueda = "arroz con pollo colombiano fácil", imagen = "food_arroz_pollo",
        ),
        Receta(
            id = 4, nombre = "Lentejas guisadas con arroz", pais = "CO",
            descripcion = "Legumbres económicas y muy saciantes.",
            minutos = 30, raciones = 2,
            ingredientes = listOf(
                "1 taza de lentejas cocidas (200 g)",
                "1/2 taza de arroz blanco cocido (100 g)",
                "1/2 cebolla picada",
                "1 tomate picado",
                "1 diente de ajo",
                "1 cucharadita de aceite (5 ml)",
                "1/2 plátano maduro (60 g, opcional)",
            ),
            pasos = listOf(
                "Sofríe el ajo, la cebolla y el tomate en el aceite.",
                "Añade las lentejas con un poco de agua y cocina 8–10 minutos.",
                "Si usas plátano, agrégalo en rodajas al final.",
                "Sirve las lentejas junto al arroz blanco caliente.",
            ),
            kcal = 430, proteG = 19, carbG = 72, grasG = 8, fibraG = 11,
            videoBusqueda = "lentejas guisadas con arroz", imagen = "food_lentejas",
        ),
        Receta(
            id = 5, nombre = "Empanadas colombianas de carne", pais = "CO",
            descripcion = "Crujientes, de maíz y con relleno de carne y papa.",
            minutos = 45, raciones = 4,
            ingredientes = listOf(
                "2 tazas de harina de maíz precocida (200 g)",
                "200 g de carne molida",
                "1 papa pequeña cocida y picada",
                "1/2 cebolla picada",
                "1 cucharadita de aceite",
                "Agua tibia y sal al gusto",
                "Aceite para freír o air fryer",
            ),
            pasos = listOf(
                "Sofríe la cebolla con la carne y sazona; mezcla con la papa picada.",
                "Amasa la harina con agua tibia y sal hasta obtener una masa suave.",
                "Forma discos, pon una cucharada de relleno y cierra en media luna, presionando el borde.",
                "Fríe en aceite caliente 3–4 minutos por lado o cocina en air fryer a 200 °C hasta dorar.",
            ),
            kcal = 310, proteG = 15, carbG = 32, grasG = 14, fibraG = 2,
            videoBusqueda = "empanadas colombianas de carne caseras", imagen = "food_empanada",
        ),
        Receta(
            id = 6, nombre = "Buñuelos colombianos", pais = "CO",
            descripcion = "Esponjosos, de queso y listos para la merienda.",
            minutos = 40, raciones = 6,
            ingredientes = listOf(
                "200 g de queso costeño o fresco rallado",
                "2 cucharadas de almidón de yuca",
                "1 cucharada de maicena",
                "1 huevo",
                "3 cucharadas de azúcar",
                "Aceite para freír",
            ),
            pasos = listOf(
                "Mezcla el queso rallado con el almidón, la maicena, el azúcar y el huevo.",
                "Amasa hasta formar una masa homogénea que no se pegue.",
                "Forma bolas del tamaño de una nuez.",
                "Fríe en aceite a fuego medio, girándolas, hasta que floten y se doren.",
                "Escurre sobre papel absorbente y sirve tibios.",
            ),
            kcal = 170, proteG = 6, carbG = 17, grasG = 9, fibraG = 1,
            videoBusqueda = "buñuelos colombianos caseros", imagen = "food_bunuelo",
        ),
        Receta(
            id = 7, nombre = "Ajiaco santafereño", pais = "CO",
            descripcion = "Sopa de pollo, papas y maíz con guascas y aguacate.",
            minutos = 60, raciones = 4,
            ingredientes = listOf(
                "3 papas criollas (300 g)",
                "2 papas pastusas (300 g)",
                "2 mazorcas de maíz (400 g)",
                "400 g de pollo",
                "1 manojo de guascas",
                "2 cucharadas de alcaparras",
                "1 aguacate",
                "Crema de leche al gusto",
            ),
            pasos = listOf(
                "Cocina el pollo en abundante agua con las mazorcas partidas durante 20 minutos.",
                "Añade las papas pastusas y cocina hasta que se deshagan para espesar el caldo.",
                "Incorpora las papas criollas y cocina 15 minutos más.",
                "Agrega las guascas y ajusta la sal; cocina 5 minutos.",
                "Sirve con alcaparras, crema de leche y aguacate en rodajas.",
            ),
            kcal = 420, proteG = 30, carbG = 45, grasG = 12, fibraG = 6,
            videoBusqueda = "ajiaco santafereño receta fácil", imagen = "food_ajiaco",
        ),
        Receta(
            id = 8, nombre = "Bandeja paisa", pais = "CO",
            descripcion = "Plato contundente: frijoles, arroz, carne, huevo, plátano y arepa.",
            minutos = 50, raciones = 2,
            ingredientes = listOf(
                "1 taza de arroz blanco cocido",
                "1 taza de frijoles rojos cocidos",
                "200 g de carne en bistec o chicharrón",
                "1 plátano maduro en tajadas",
                "2 huevos",
                "1 arepa",
                "1/2 aguacate",
            ),
            pasos = listOf(
                "Cocina los frijoles con hogao (cebolla y tomate) hasta que estén cremosos.",
                "Asa o fríe la carne y los huevos al gusto.",
                "Dora las tajadas de plátano y calienta la arepa.",
                "Sirve todo en un plato con el aguacate en rodajas.",
            ),
            kcal = 950, proteG = 50, carbG = 100, grasG = 40, fibraG = 14,
            videoBusqueda = "bandeja paisa receta", imagen = "food_bandeja_paisa",
        ),

        // ------------------------------ México ------------------------------
        Receta(
            id = 9, nombre = "Tacos de pollo", pais = "MX",
            descripcion = "Tortillas de maíz con pollo, cebolla, cilantro y limón.",
            minutos = 25, raciones = 2,
            ingredientes = listOf(
                "4 tortillas de maíz",
                "200 g de pollo desmenuzado",
                "1/2 cebolla picada",
                "2 cucharadas de cilantro",
                "1/2 limón",
                "Salsa al gusto",
            ),
            pasos = listOf(
                "Calienta el pollo desmenuzado con un poco de salsa o caldo.",
                "Calienta las tortillas en un comal o sartén seca.",
                "Rellena las tortillas con el pollo.",
                "Corona con cebolla, cilantro, unas gotas de limón y salsa.",
            ),
            kcal = 290, proteG = 25, carbG = 28, grasG = 8, fibraG = 4,
            videoBusqueda = "tacos de pollo receta fácil", imagen = "food_tacos",
        ),
        Receta(
            id = 10, nombre = "Quesadillas de queso", pais = "MX",
            descripcion = "Listas en 10 minutos, con queso fundido.",
            minutos = 10, raciones = 1,
            ingredientes = listOf(
                "2 tortillas de harina o maíz",
                "80 g de queso Oaxaca o fresco",
                "1 cucharadita de aceite",
            ),
            pasos = listOf(
                "Calienta una sartén a fuego medio y unta un poco de aceite.",
                "Coloca una tortilla, reparte el queso y tápala con la otra.",
                "Dora 2 minutos por lado, presionando suavemente, hasta que el queso se derrita.",
                "Corta en triángulos y acompaña con salsa o guacamole.",
            ),
            kcal = 380, proteG = 18, carbG = 36, grasG = 18, fibraG = 2,
            videoBusqueda = "quesadillas de queso mexicanas", imagen = "food_quesadilla",
        ),
        Receta(
            id = 11, nombre = "Chilaquiles verdes", pais = "MX",
            descripcion = "Totopos bañados en salsa verde con crema y queso.",
            minutos = 25, raciones = 2,
            ingredientes = listOf(
                "8 tortillas de maíz",
                "1 taza de salsa verde",
                "1/2 cebolla",
                "2 cucharadas de crema",
                "50 g de queso fresco",
                "1 cucharadita de aceite",
            ),
            pasos = listOf(
                "Corta las tortillas en triángulos y hornea o fríe hasta que queden crujientes.",
                "Calienta la salsa verde en una sartén amplia.",
                "Agrega los totopos y mezcla 1–2 minutos, solo hasta que se impregnen.",
                "Sirve con crema, queso, cebolla y, si quieres, huevo encima.",
            ),
            kcal = 390, proteG = 13, carbG = 50, grasG = 16, fibraG = 6,
            videoBusqueda = "chilaquiles verdes receta", imagen = "food_chilaquiles",
        ),
        Receta(
            id = 12, nombre = "Guacamole mexicano", pais = "MX",
            descripcion = "Aguacate machacado con tomate, cebolla, lima y cilantro.",
            minutos = 10, raciones = 2,
            ingredientes = listOf(
                "2 aguacates maduros",
                "1/2 tomate",
                "1/4 de cebolla",
                "1 cucharada de cilantro",
                "1/2 limón",
                "Sal y chile al gusto",
            ),
            pasos = listOf(
                "Machaca los aguacates con un tenedor, dejando algunos trozos.",
                "Agrega el tomate, la cebolla y el cilantro picados finamente.",
                "Sazona con jugo de limón, sal y chile; mezcla suavemente.",
                "Sirve con totopos, tacos o como acompañamiento.",
            ),
            kcal = 180, proteG = 2, carbG = 12, grasG = 15, fibraG = 8,
            videoBusqueda = "guacamole mexicano auténtico", imagen = "food_guacamole",
        ),
        Receta(
            id = 13, nombre = "Huevos rancheros", pais = "MX",
            descripcion = "Huevos sobre tortillas con salsa roja y frijoles.",
            minutos = 15, raciones = 1,
            ingredientes = listOf(
                "2 huevos",
                "2 tortillas de maíz",
                "1/2 taza de salsa roja",
                "1 cucharada de aceite",
                "1/4 de aguacate",
                "Frijoles negros al gusto",
            ),
            pasos = listOf(
                "Calienta la salsa roja en una sartén y reserva.",
                "Fríe los huevos en el aceite al punto que te gusten.",
                "Calienta las tortillas y colócalas en el plato.",
                "Pon los huevos encima, baña con salsa y acompaña con frijoles y aguacate.",
            ),
            kcal = 430, proteG = 20, carbG = 34, grasG = 24, fibraG = 8,
            videoBusqueda = "huevos rancheros receta", imagen = "food_huevos_rancheros",
        ),
        Receta(
            id = 14, nombre = "Arroz rojo estilo mexicano", pais = "MX",
            descripcion = "Arroz suelto y rojo, perfecto para acompañar.",
            minutos = 30, raciones = 4,
            ingredientes = listOf(
                "1 taza de arroz",
                "1/2 taza de puré de tomate",
                "1/4 de cebolla",
                "1 diente de ajo",
                "2 tazas de caldo",
                "1 cucharada de aceite",
            ),
            pasos = listOf(
                "Sofríe el arroz en el aceite hasta que cambie de color.",
                "Licúa el tomate con la cebolla, el ajo y un poco de caldo.",
                "Añade la mezcla al arroz y cocina 2 minutos.",
                "Incorpora el caldo, tapa y cocina a fuego bajo 18 minutos.",
                "Deja reposar 5 minutos antes de servir.",
            ),
            kcal = 240, proteG = 5, carbG = 45, grasG = 5, fibraG = 2,
            videoBusqueda = "arroz rojo mexicano receta", imagen = "food_arroz_rojo",
        ),
        Receta(
            id = 15, nombre = "Flan napolitano", pais = "MX",
            descripcion = "Postre cremoso con caramelo; se hornea al baño María.",
            minutos = 50, raciones = 8,
            ingredientes = listOf(
                "1 lata de leche condensada",
                "1 lata de leche evaporada",
                "4 huevos",
                "1 cucharadita de vainilla",
                "1 taza de azúcar para el caramelo",
            ),
            pasos = listOf(
                "Derrite el azúcar a fuego medio hasta obtener un caramelo dorado y viértelo en el molde.",
                "Licúa las leches con los huevos y la vainilla.",
                "Vierte la mezcla en el molde y hornea al baño María a 180 °C durante 40–45 minutos.",
                "Deja enfriar y refrigera al menos 4 horas antes de desmoldar.",
            ),
            kcal = 310, proteG = 8, carbG = 45, grasG = 11, fibraG = 0,
            videoBusqueda = "flan napolitano receta fácil", imagen = "food_flan",
        ),

        // ------------------------------ España ------------------------------
        Receta(
            id = 16, nombre = "Tortilla de patatas", pais = "ES",
            descripcion = "Jugosa por dentro, con o sin cebolla.",
            minutos = 35, raciones = 4,
            ingredientes = listOf(
                "4 patatas medianas (600 g)",
                "5 huevos",
                "1 cebolla (opcional)",
                "Aceite de oliva y sal",
            ),
            pasos = listOf(
                "Pela y corta las patatas en láminas finas; corta también la cebolla.",
                "Pocha las patatas y la cebolla en abundante aceite a fuego medio hasta que estén tiernas.",
                "Escurre bien, mezcla con los huevos batidos y sazona.",
                "Cuaja la tortilla en la sartén 3–4 minutos por cada lado, dándole la vuelta con un plato.",
            ),
            kcal = 330, proteG = 15, carbG = 30, grasG = 17, fibraG = 3,
            videoBusqueda = "tortilla de patatas receta tradicional", imagen = "food_tortilla_patatas",
        ),
        Receta(
            id = 17, nombre = "Paella valenciana", pais = "ES",
            descripcion = "Arroz con pollo, judías y pimentón en sartén ancha.",
            minutos = 50, raciones = 4,
            ingredientes = listOf(
                "2 tazas de arroz bomba (400 g)",
                "300 g de pollo troceado",
                "150 g de judías verdes",
                "1 tomate rallado",
                "1 cucharadita de pimentón",
                "4 tazas de caldo",
                "Aceite de oliva y azafrán",
            ),
            pasos = listOf(
                "Dora el pollo en la paellera con aceite de oliva.",
                "Añade las judías verdes y el tomate rallado; sofríe unos minutos.",
                "Incorpora el arroz, el pimentón y el azafrán; remueve y cubre con el caldo.",
                "Cocina a fuego fuerte 10 minutos y luego a fuego medio 8–10 minutos más, sin remover.",
                "Deja reposar tapado 5 minutos antes de servir.",
            ),
            kcal = 520, proteG = 28, carbG = 68, grasG = 14, fibraG = 4,
            videoBusqueda = "paella valenciana receta", imagen = "food_paella",
        ),
        Receta(
            id = 18, nombre = "Gazpacho andaluz", pais = "ES",
            descripcion = "Sopa fría de tomate, pepino y pimiento; ideal en verano.",
            minutos = 15, raciones = 4,
            ingredientes = listOf(
                "1 kg de tomates maduros",
                "1 pepino",
                "1 pimiento verde",
                "1 diente de ajo",
                "1 cucharada de aceite de oliva",
                "1 cucharadita de vinagre",
                "Sal",
            ),
            pasos = listOf(
                "Lava y trocea los tomates, el pepino y el pimiento.",
                "Tritura todo con el ajo, el aceite, el vinagre y la sal.",
                "Cuela si quieres una textura más fina y ajusta de sal.",
                "Refrigera al menos 2 horas y sirve muy frío.",
            ),
            kcal = 80, proteG = 2, carbG = 9, grasG = 4, fibraG = 2,
            videoBusqueda = "gazpacho andaluz receta", imagen = "food_gazpacho",
        ),
        Receta(
            id = 19, nombre = "Salmorejo cordobés", pais = "ES",
            descripcion = "Crema de tomate y pan con jamón y huevo duro.",
            minutos = 15, raciones = 4,
            ingredientes = listOf(
                "1 kg de tomates",
                "150 g de pan del día anterior",
                "1 diente de ajo",
                "3 cucharadas de aceite de oliva",
                "Jamón serrano y huevo duro para decorar",
            ),
            pasos = listOf(
                "Tritura los tomates con el pan, el ajo y la sal.",
                "Añade el aceite en hilo mientras sigues triturando hasta emulsionar.",
                "Refrigera al menos 2 horas.",
                "Sirve con jamón serrano en tiras y huevo duro picado.",
            ),
            kcal = 210, proteG = 7, carbG = 22, grasG = 11, fibraG = 2,
            videoBusqueda = "salmorejo cordobés receta", imagen = "food_salmorejo",
        ),
        Receta(
            id = 20, nombre = "Lentejas estofadas", pais = "ES",
            descripcion = "Guiso tradicional con verduras y pimentón.",
            minutos = 45, raciones = 4,
            ingredientes = listOf(
                "300 g de lentejas",
                "1 zanahoria",
                "1 patata",
                "1/2 cebolla",
                "1 diente de ajo",
                "1 cucharadita de pimentón",
                "Aceite de oliva y sal",
            ),
            pasos = listOf(
                "Sofríe la cebolla, el ajo y la zanahoria en el aceite.",
                "Añade el pimentón fuera del fuego y mezcla.",
                "Incorpora las lentejas, la patata en trozos y cubre con agua.",
                "Cocina a fuego medio 30–35 minutos hasta que las lentejas estén tiernas; ajusta la sal.",
            ),
            kcal = 290, proteG = 18, carbG = 45, grasG = 4, fibraG = 12,
            videoBusqueda = "lentejas estofadas receta fácil", imagen = "food_lentejas",
        ),
        Receta(
            id = 21, nombre = "Pisto manchego", pais = "ES",
            descripcion = "Verduras salteadas: calabacín, tomate, pimiento y cebolla.",
            minutos = 30, raciones = 2,
            ingredientes = listOf(
                "2 calabacines",
                "2 tomates",
                "1 pimiento rojo",
                "1 cebolla",
                "1 cucharada de aceite de oliva",
                "Sal y huevo opcional",
            ),
            pasos = listOf(
                "Corta todas las verduras en dados pequeños.",
                "Sofríe la cebolla y el pimiento en el aceite 5 minutos.",
                "Añade el calabacín y el tomate; cocina a fuego medio 15 minutos.",
                "Sazona y sirve solo o con un huevo frito encima.",
            ),
            kcal = 180, proteG = 5, carbG = 18, grasG = 10, fibraG = 5,
            videoBusqueda = "pisto manchego receta", imagen = "food_pisto",
        ),
        Receta(
            id = 22, nombre = "Churros con chocolate", pais = "ES",
            descripcion = "Masa crujiente recién frita y chocolate espeso.",
            minutos = 30, raciones = 4,
            ingredientes = listOf(
                "1 taza de harina (125 g)",
                "1 taza de agua",
                "1 cucharadita de azúcar",
                "Aceite para freír",
                "100 g de chocolate negro",
                "1 taza de leche",
            ),
            pasos = listOf(
                "Hierve el agua con el azúcar y añade la harina de golpe; mezcla hasta formar una masa.",
                "Deja templar y pasa la masa a una manga pastelera con boquilla rizada.",
                "Fríe tiras de masa en aceite caliente hasta que se doren; escurre.",
                "Derrite el chocolate con la leche y sirve los churros para mojar.",
            ),
            kcal = 360, proteG = 7, carbG = 48, grasG = 16, fibraG = 3,
            videoBusqueda = "churros con chocolate caseros", imagen = "food_churros",
        ),

        // ------------------------------ Básicos ------------------------------
        Receta(
            id = 23, nombre = "Avena con fruta", pais = null,
            descripcion = "Desayuno completo en 10 minutos.",
            minutos = 10, raciones = 1,
            ingredientes = listOf(
                "1/2 taza de avena en hojuelas (40 g)",
                "1 taza de leche o bebida vegetal (240 ml)",
                "1 plátano en rodajas (100 g)",
                "Puñado de arándanos o fresas (50 g)",
                "1 cucharadita de canela",
            ),
            pasos = listOf(
                "Cocina la avena con la leche a fuego medio 4–5 minutos, removiendo.",
                "Añade la canela y mezcla.",
                "Sirve con el plátano y los frutos rojos por encima.",
                "Endulza con una cucharadita de miel si te apetece.",
            ),
            kcal = 360, proteG = 13, carbG = 60, grasG = 9, fibraG = 8,
            videoBusqueda = "avena con fruta receta", imagen = "food_avena",
        ),
        Receta(
            id = 24, nombre = "Ensalada de pollo y aguacate", pais = null,
            descripcion = "Ligera, con proteína y grasas saludables.",
            minutos = 15, raciones = 1,
            ingredientes = listOf(
                "150 g de pechuga de pollo a la plancha",
                "1/2 aguacate",
                "2 tazas de lechuga y espinaca",
                "1/2 tomate",
                "1/2 manzana",
                "1 cucharadita de aceite de oliva y limón",
            ),
            pasos = listOf(
                "Corta el pollo en tiras y las verduras y la manzana en trozos.",
                "Coloca las hojas en un bol y reparte el resto de ingredientes.",
                "Aliña con aceite de oliva, jugo de limón y una pizca de sal.",
                "Mezcla justo antes de servir.",
            ),
            kcal = 430, proteG = 38, carbG = 20, grasG = 23, fibraG = 9,
            videoBusqueda = "ensalada de pollo y aguacate", imagen = "food_ensalada",
        ),
        Receta(
            id = 25, nombre = "Café con leche", pais = null,
            descripcion = "Clásico de la mañana, listo en 5 minutos.",
            minutos = 5, raciones = 1,
            ingredientes = listOf(
                "1 taza de leche (240 ml)",
                "1 café expreso (30 ml)",
                "Azúcar o edulcorante al gusto",
            ),
            pasos = listOf(
                "Prepara el café expreso.",
                "Calienta la leche sin que llegue a hervir y, si quieres, hazle espuma.",
                "Vierte la leche sobre el café y endulza al gusto.",
            ),
            kcal = 120, proteG = 6, carbG = 11, grasG = 6, fibraG = 0,
            videoBusqueda = "café con leche como hacer", imagen = "food_cafe",
        ),

        // ------------------------------ Internacional y saludable ------------------------------
        Receta(
            id = 26, nombre = "Espaguetis a la boloñesa", pais = null, cocina = "Italiana",
            descripcion = "Pasta con salsa de carne y tomate, al estilo italiano.",
            minutos = 30, raciones = 4,
            ingredientes = listOf(
                "320 g de espaguetis",
                "300 g de carne picada magra",
                "1 cebolla",
                "1 zanahoria",
                "200 g de tomate triturado",
                "1 cucharada de aceite de oliva",
                "Queso parmesano al gusto",
            ),
            pasos = listOf(
                "Pica la cebolla y la zanahoria y sofríelas en el aceite 5 minutos.",
                "Añade la carne picada y dora hasta que pierda el color crudo.",
                "Incorpora el tomate triturado, sal, pimienta y un poco de agua; cocina 15 minutos a fuego lento.",
                "Cuece los espaguetis según el paquete, escúrrelos y mezcla con la salsa.",
                "Sirve con parmesano rallado por encima.",
            ),
            kcal = 520, proteG = 32, carbG = 62, grasG = 15, fibraG = 6,
            videoBusqueda = "espaguetis a la boloñesa caseros", imagen = "food_pasta",
        ),
        Receta(
            id = 27, nombre = "Arroz salteado con verduras y huevo", pais = null, cocina = "Asiática",
            descripcion = "Aprovecha el arroz cocido del día anterior.",
            minutos = 20, raciones = 2,
            ingredientes = listOf(
                "2 tazas de arroz blanco cocido (400 g)",
                "2 huevos",
                "1 zanahoria",
                "1/2 pimiento rojo",
                "1/2 taza de guisantes",
                "2 cucharadas de salsa de soja",
                "1 cucharada de aceite",
            ),
            pasos = listOf(
                "Corta la zanahoria y el pimiento en dados pequeños.",
                "Saltea las verduras en el aceite a fuego fuerte 3–4 minutos.",
                "Haz hueco, añade los huevos batidos y revuelve hasta cuajar.",
                "Incorpora el arroz y la salsa de soja; saltea 3 minutos más y sirve.",
            ),
            kcal = 420, proteG = 15, carbG = 62, grasG = 12, fibraG = 5,
            videoBusqueda = "arroz frito con verduras y huevo", imagen = "food_arroz_salteado",
        ),
        Receta(
            id = 28, nombre = "Pollo al curry con arroz", pais = null, cocina = "India",
            descripcion = "Cremoso, suave y listo en media hora.",
            minutos = 30, raciones = 2,
            ingredientes = listOf(
                "250 g de pechuga de pollo en cubos",
                "1 cebolla",
                "1 diente de ajo",
                "1 cucharadita de curry en polvo",
                "1/2 taza de leche de coco",
                "1 taza de arroz blanco cocido (200 g)",
                "1 cucharada de aceite",
            ),
            pasos = listOf(
                "Sofríe la cebolla y el ajo picados en el aceite hasta que ablanden.",
                "Añade el pollo y dóralo por todos lados.",
                "Incorpora el curry y la leche de coco; cocina 12–15 minutos a fuego medio.",
                "Rectifica de sal y sirve sobre el arroz blanco.",
            ),
            kcal = 520, proteG = 38, carbG = 55, grasG = 17, fibraG = 4,
            videoBusqueda = "pollo al curry con arroz fácil", imagen = "food_curry",
        ),
        Receta(
            id = 29, nombre = "Dal de lentejas", pais = null, cocina = "India",
            descripcion = "Guiso especiado de lentejas rojas, económico y muy saciante.",
            minutos = 25, raciones = 2,
            ingredientes = listOf(
                "1 taza de lentejas rojas (200 g)",
                "1 cebolla",
                "1 diente de ajo",
                "1 cucharadita de cúrcuma",
                "1/2 cucharadita de comino",
                "2 tazas de agua o caldo",
                "1 cucharadita de aceite",
            ),
            pasos = listOf(
                "Sofríe la cebolla y el ajo en el aceite con el comino y la cúrcuma.",
                "Añade las lentejas lavadas y el agua o caldo.",
                "Cocina 15–18 minutos hasta que estén tiernas y cremosas; remueve de vez en cuando.",
                "Sazona y sirve con arroz o pan integral.",
            ),
            kcal = 330, proteG = 18, carbG = 52, grasG = 6, fibraG = 12,
            videoBusqueda = "dal de lentejas receta", imagen = "food_dal",
        ),
        Receta(
            id = 30, nombre = "Ensalada griega", pais = null, cocina = "Griega",
            descripcion = "Tomate, pepino, feta y aceitunas; lista en 10 minutos.",
            minutos = 10, raciones = 2,
            ingredientes = listOf(
                "2 tomates",
                "1 pepino",
                "1/2 cebolla roja",
                "80 g de queso feta",
                "12 aceitunas negras",
                "1 cucharada de aceite de oliva",
                "Orégano y sal",
            ),
            pasos = listOf(
                "Corta los tomates en gajos y el pepino en medias lunas.",
                "Corta la cebolla en tiras finas y el feta en dados.",
                "Mezcla todo en un bol con las aceitunas.",
                "Aliña con aceite de oliva, orégano y una pizca de sal.",
            ),
            kcal = 230, proteG = 8, carbG = 14, grasG = 17, fibraG = 4,
            videoBusqueda = "ensalada griega receta", imagen = "food_ensalada_griega",
        ),
        Receta(
            id = 31, nombre = "Hummus de garbanzo", pais = null, cocina = "Mediterránea",
            descripcion = "Crema de garbanzos y tahini para untar o dipear.",
            minutos = 10, raciones = 4,
            ingredientes = listOf(
                "1 bote de garbanzos cocidos (400 g escurridos)",
                "2 cucharadas de tahini",
                "1 diente de ajo",
                "Zumo de 1 limón",
                "3 cucharadas de aceite de oliva",
                "Pimentón y sal",
            ),
            pasos = listOf(
                "Escurre y enjuaga los garbanzos.",
                "Tritura los garbanzos con el tahini, el ajo, el zumo de limón y la sal.",
                "Añade el aceite en hilo mientras sigues triturando hasta obtener una crema suave.",
                "Sirve con un hilo de aceite y pimentón por encima; acompaña con pan o verduras.",
            ),
            kcal = 190, proteG = 7, carbG = 18, grasG = 11, fibraG = 5,
            videoBusqueda = "hummus casero receta fácil", imagen = "food_hummus",
        ),
        Receta(
            id = 32, nombre = "Falafel al horno", pais = null, cocina = "Mediterránea",
            descripcion = "Croquetas de garbanzo especiadas, sin freír.",
            minutos = 30, raciones = 2,
            ingredientes = listOf(
                "1 taza de garbanzos cocidos (200 g)",
                "1/2 cebolla",
                "1 diente de ajo",
                "2 cucharadas de cilantro o perejil",
                "1 cucharadita de comino",
                "1 cucharada de harina",
                "1 cucharada de aceite de oliva",
            ),
            pasos = listOf(
                "Tritura los garbanzos con la cebolla, el ajo, las hierbas, el comino y la sal.",
                "Añade la harina y mezcla hasta obtener una masa que se pueda moldear.",
                "Forma bolas pequeñas y colócalas en una bandeja con papel de horno; pincela con aceite.",
                "Hornea a 200 °C durante 18–20 minutos, girándolas a mitad, hasta que estén doradas.",
            ),
            kcal = 300, proteG = 14, carbG = 38, grasG = 11, fibraG = 9,
            videoBusqueda = "falafel al horno receta", imagen = "food_falafel",
        ),
        Receta(
            id = 33, nombre = "Wrap de pollo y verduras", pais = null, cocina = "Internacional",
            descripcion = "Tortilla integral rellena de pollo, aguacate y verduras.",
            minutos = 15, raciones = 1,
            ingredientes = listOf(
                "1 tortilla de trigo integral",
                "120 g de pechuga de pollo a la plancha",
                "Lechuga y tomate al gusto",
                "1/2 aguacate",
                "1 cucharada de yogur natural",
                "Limón y sal",
            ),
            pasos = listOf(
                "Mezcla el yogur con unas gotas de limón y sal.",
                "Calienta la tortilla en una sartén seca 30 segundos por cada lado.",
                "Unta el yogur, reparte la lechuga, el tomate, el aguacate y el pollo en tiras.",
                "Enrolla con firmeza, corta por la mitad y sirve.",
            ),
            kcal = 430, proteG = 36, carbG = 38, grasG = 16, fibraG = 8,
            videoBusqueda = "wrap de pollo y verduras receta", imagen = "food_wrap",
        ),
        Receta(
            id = 34, nombre = "Tortitas de avena y plátano", pais = null, cocina = "Internacional",
            descripcion = "Desayuno dulce sin azúcar añadido, en 15 minutos.",
            minutos = 15, raciones = 1,
            ingredientes = listOf(
                "1/2 taza de avena en hojuelas (40 g)",
                "1 plátano maduro",
                "1 huevo",
                "1/2 cucharadita de canela",
                "1 cucharadita de aceite",
            ),
            pasos = listOf(
                "Tritura la avena con el plátano, el huevo y la canela hasta obtener una masa espesa.",
                "Calienta una sartén antiadherente con unas gotas de aceite.",
                "Vierte cucharadas de masa y cocina 2 minutos por lado hasta que se doren.",
                "Sirve con fruta o un poco de yogur.",
            ),
            kcal = 340, proteG = 13, carbG = 50, grasG = 11, fibraG = 7,
            videoBusqueda = "tortitas de avena y plátano receta", imagen = "food_pancakes",
        ),
        Receta(
            id = 35, nombre = "Bol de yogur con fruta", pais = null, cocina = "Internacional",
            descripcion = "Desayuno o merienda fresca en 5 minutos.",
            minutos = 5, raciones = 1,
            ingredientes = listOf(
                "1 vaso de yogur natural (200 g)",
                "1/2 manzana en dados",
                "Puñado de fresas o arándanos (60 g)",
                "2 cucharadas de avena (20 g)",
                "1 cucharadita de miel o sirope",
            ),
            pasos = listOf(
                "Pon el yogur en un bol.",
                "Añade la manzana, los frutos rojos y la avena por encima.",
                "Termina con un hilo de miel y sirve.",
            ),
            kcal = 240, proteG = 12, carbG = 36, grasG = 6, fibraG = 4,
            videoBusqueda = "bol de yogur con fruta y avena", imagen = "food_lacteo",
        ),
        Receta(
            id = 36, nombre = "Batido verde de espinaca y plátano", pais = null, cocina = "Internacional",
            descripcion = "Refrescante, con fibra y listo para llevar.",
            minutos = 5, raciones = 1,
            ingredientes = listOf(
                "1 puñado de espinacas frescas (30 g)",
                "1 plátano maduro",
                "1/2 manzana",
                "200 ml de agua o bebida vegetal",
                "Zumo de 1/2 limón",
            ),
            pasos = listOf(
                "Lava las espinacas y trocea la fruta.",
                "Tritura todo con el agua o bebida vegetal y el zumo de limón hasta que quede fino.",
                "Sirve muy frío.",
            ),
            kcal = 160, proteG = 3, carbG = 36, grasG = 1, fibraG = 6,
            videoBusqueda = "batido verde de espinaca y plátano", imagen = "food_batido",
        ),
        Receta(
            id = 37, nombre = "Salmón al horno con patatas y ensalada", pais = null, cocina = "Internacional",
            descripcion = "Cena completa con omega-3, patata y verduras.",
            minutos = 25, raciones = 2,
            ingredientes = listOf(
                "2 lomos de salmón (300 g)",
                "2 patatas medianas",
                "1 cucharada de aceite de oliva",
                "Limón, ajo y perejil",
                "Ensalada verde para acompañar",
            ),
            pasos = listOf(
                "Corta las patatas en rodajas finas y hornéalas 10 minutos a 200 °C con un poco de aceite.",
                "Coloca el salmón encima con limón, ajo y perejil; hornea 12 minutos más.",
                "Prepara una ensalada verde mientras se termina de hacer.",
                "Sirve el salmón con las patatas y la ensalada.",
            ),
            kcal = 480, proteG = 36, carbG = 32, grasG = 24, fibraG = 4,
            videoBusqueda = "salmón al horno con patatas receta", imagen = "food_pescado",
        ),
        Receta(
            id = 38, nombre = "Ratatouille francés", pais = null, cocina = "Francesa",
            descripcion = "Verduras al horno o a la sartén, muy aromáticas.",
            minutos = 40, raciones = 4,
            ingredientes = listOf(
                "1 berenjena",
                "2 calabacines",
                "2 tomates",
                "1 pimiento rojo",
                "1 cebolla",
                "2 cucharadas de aceite de oliva",
                "Tomillo y sal",
            ),
            pasos = listOf(
                "Corta todas las verduras en dados.",
                "Sofríe la cebolla y el pimiento en el aceite durante 5 minutos.",
                "Añade la berenjena, el calabacín y el tomate con el tomillo y la sal.",
                "Cocina a fuego medio 25–30 minutos, removiendo de vez en cuando, hasta que estén tiernas.",
            ),
            kcal = 130, proteG = 3, carbG = 14, grasG = 8, fibraG = 6,
            videoBusqueda = "ratatouille receta fácil", imagen = "food_ratatouille",
        ),
        Receta(
            id = 39, nombre = "Crema de calabaza", pais = null, cocina = "Internacional",
            descripcion = "Suave, reconfortante y baja en calorías.",
            minutos = 30, raciones = 4,
            ingredientes = listOf(
                "600 g de calabaza",
                "1 patata",
                "1/2 cebolla",
                "1 zanahoria",
                "500 ml de caldo de verduras",
                "1 cucharadita de aceite de oliva",
                "Pimienta y sal",
            ),
            pasos = listOf(
                "Pela y trocea la calabaza, la patata, la cebolla y la zanahoria.",
                "Sofríe la cebolla en el aceite 3 minutos y añade el resto de verduras.",
                "Cubre con el caldo y cocina 20 minutos hasta que todo esté tierno.",
                "Tritura hasta obtener una crema fina, ajusta de sal y sirve caliente.",
            ),
            kcal = 110, proteG = 3, carbG = 20, grasG = 3, fibraG = 4,
            videoBusqueda = "crema de calabaza receta", imagen = "food_crema_calabaza",
        ),
        Receta(
            id = 40, nombre = "Pollo asado con limón", pais = null, cocina = "Internacional",
            descripcion = "Jugoso por dentro y dorado por fuera; ideal para compartir.",
            minutos = 45, raciones = 4,
            ingredientes = listOf(
                "1 pollo entero (1,2 kg)",
                "2 limones",
                "4 dientes de ajo",
                "2 ramas de romero o tomillo",
                "1 cucharada de aceite de oliva",
                "Sal y pimienta",
            ),
            pasos = listOf(
                "Precalienta el horno a 200 °C y seca bien el pollo.",
                "Frota el pollo con aceite, sal, pimienta, ajo y limón por dentro y por fuera.",
                "Hornea 40–45 minutos, bañándolo con su jugo a mitad de cocción.",
                "Comprueba que el interior esté bien hecho y deja reposar 5 minutos antes de cortar.",
            ),
            kcal = 420, proteG = 45, carbG = 2, grasG = 26, fibraG = 0,
            videoBusqueda = "pollo asado con limón receta", imagen = "food_pollo",
        ),
        Receta(
            id = 41, nombre = "Ceviche de pescado", pais = null, cocina = "Peruana",
            descripcion = "Fresco, cítrico y lleno de proteína.",
            minutos = 20, raciones = 2,
            ingredientes = listOf(
                "300 g de pescado blanco fresco",
                "Zumo de 4 limones",
                "1/2 cebolla roja",
                "1 tomate",
                "1 cucharadita de cilantro",
                "1/2 ají limo o chile suave",
                "Sal y boniato o maíz para acompañar",
            ),
            pasos = listOf(
                "Corta el pescado en dados y sazónalo con sal.",
                "Exprime los limones y mezcla el zumo con el ají picado y el cilantro.",
                "Incorpora el pescado, la cebolla en tiras y el tomate en dados; deja macerar 5–10 minutos.",
                "Sirve de inmediato con boniato o maíz.",
            ),
            kcal = 210, proteG = 30, carbG = 10, grasG = 5, fibraG = 2,
            videoBusqueda = "ceviche de pescado receta peruana", imagen = "food_ceviche",
        ),
        Receta(
            id = 42, nombre = "Lomo saltado", pais = null, cocina = "Peruana",
            descripcion = "Salteado de res con cebolla, tomate y patatas.",
            minutos = 25, raciones = 2,
            ingredientes = listOf(
                "300 g de lomo de res en tiras",
                "1 cebolla roja",
                "2 tomates",
                "1 cucharada de salsa de soja",
                "1 cucharadita de vinagre",
                "2 patatas en bastones",
                "Arroz blanco para acompañar",
            ),
            pasos = listOf(
                "Hornea o fríe los bastones de patata hasta que estén dorados; reserva.",
                "Saltea la carne a fuego fuerte 2 minutos y retírala.",
                "Saltea la cebolla y el tomate en la misma sartén; añade la soja y el vinagre.",
                "Devuelve la carne, mezcla con las patatas y sirve con arroz blanco.",
            ),
            kcal = 560, proteG = 38, carbG = 52, grasG = 22, fibraG = 5,
            videoBusqueda = "lomo saltado receta peruana", imagen = "food_lomo_saltado",
        ),
        Receta(
            id = 43, nombre = "Milanesa de pollo al horno con puré", pais = null, cocina = "Argentina",
            descripcion = "Crujiente pero al horno, con puré casero.",
            minutos = 35, raciones = 2,
            ingredientes = listOf(
                "2 pechugas de pollo finas (300 g)",
                "1 huevo",
                "1 taza de pan rallado",
                "2 patatas",
                "1 cucharada de aceite de oliva",
                "Sal, pimienta y pimentón",
            ),
            pasos = listOf(
                "Bate el huevo con sal, pimienta y pimentón.",
                "Pasa las pechugas por huevo y luego por pan rallado, presionando para que se adhiera.",
                "Colócalas en una bandeja con un hilo de aceite y hornea a 200 °C 20 minutos, girándolas a mitad.",
                "Cuece las patatas, haz un puré con un poco del agua de cocción y sirve junto a la milanesa.",
            ),
            kcal = 520, proteG = 42, carbG = 45, grasG = 18, fibraG = 4,
            videoBusqueda = "milanesa de pollo al horno receta", imagen = "food_milanesa",
        ),
        Receta(
            id = 44, nombre = "Tostadas de aguacate y huevo", pais = null, cocina = "Internacional",
            descripcion = "Desayuno completo en 10 minutos.",
            minutos = 10, raciones = 1,
            ingredientes = listOf(
                "1 rebanada de pan integral",
                "1/2 aguacate",
                "1 huevo",
                "Zumo de limón",
                "Sal, pimienta y semillas al gusto",
            ),
            pasos = listOf(
                "Tuesta el pan hasta que quede crujiente.",
                "Machaca el aguacate con unas gotas de limón, sal y pimienta.",
                "Fríe o cocina el huevo al punto que te guste.",
                "Unta el aguacate en la tostada, coloca el huevo encima y termina con semillas.",
            ),
            kcal = 330, proteG = 14, carbG = 28, grasG = 19, fibraG = 8,
            videoBusqueda = "tostada de aguacate con huevo receta", imagen = "food_tostada_aguacate",
        ),
        Receta(
            id = 45, nombre = "Sopa de pollo y verduras", pais = null, cocina = "Internacional",
            descripcion = "Reconfortante, ligera y fácil de hacer en olla.",
            minutos = 35, raciones = 4,
            ingredientes = listOf(
                "1 pechuga de pollo (300 g)",
                "2 zanahorias",
                "1 patata",
                "1 rama de apio",
                "1/2 cebolla",
                "1,5 litros de agua o caldo",
                "Sal y perejil",
            ),
            pasos = listOf(
                "Pela y trocea las verduras; corta el pollo en cubos.",
                "Pon todo en una olla con el agua o caldo y lleva a ebullición.",
                "Cocina a fuego medio 20–25 minutos hasta que el pollo y las verduras estén tiernos.",
                "Ajusta la sal y sirve con perejil picado.",
            ),
            kcal = 190, proteG = 22, carbG = 14, grasG = 5, fibraG = 3,
            videoBusqueda = "sopa de pollo y verduras casera", imagen = "food_sopa",
        ),
        Receta(
            id = 46, nombre = "Omelette de champiñones y queso", pais = null, cocina = "Francesa",
            descripcion = "Cena proteica en 10 minutos.",
            minutos = 10, raciones = 1,
            ingredientes = listOf(
                "3 huevos",
                "80 g de champiñones",
                "30 g de queso rallado",
                "1 cucharadita de aceite de oliva",
                "Sal y pimienta",
            ),
            pasos = listOf(
                "Limpia y lamina los champiñones; saltéalos en la sartén con el aceite 3 minutos.",
                "Bate los huevos con sal y pimienta y viértelos sobre los champiñones.",
                "Cuando empiece a cuajar, reparte el queso por encima y dobla el omelette.",
                "Cocina 1 minuto más y sirve.",
            ),
            kcal = 320, proteG = 23, carbG = 3, grasG = 24, fibraG = 1,
            videoBusqueda = "omelette de champiñones y queso", imagen = "food_omelette",
        ),
        Receta(
            id = 47, nombre = "Bowl de quinoa con garbanzos y aguacate", pais = null, cocina = "Internacional",
            descripcion = "Completo, vegetal y lleno de fibra.",
            minutos = 20, raciones = 2,
            ingredientes = listOf(
                "1 taza de quinoa cocida (180 g)",
                "1 taza de garbanzos cocidos (200 g)",
                "1/2 aguacate",
                "1 tomate",
                "1 puñado de espinacas",
                "1 cucharada de aceite de oliva y limón",
                "Sal y pimienta",
            ),
            pasos = listOf(
                "Coloca las espinacas en el fondo de los boles y reparte la quinoa y los garbanzos.",
                "Añade el tomate en dados y el aguacate en láminas.",
                "Aliña con aceite de oliva, zumo de limón, sal y pimienta.",
                "Mezcla justo antes de comer.",
            ),
            kcal = 450, proteG = 19, carbG = 56, grasG = 18, fibraG = 12,
            videoBusqueda = "bowl de quinoa con garbanzos y aguacate", imagen = "food_quinoa_bowl",
        ),
        Receta(
            id = 48, nombre = "Hamburguesa casera de pollo con ensalada", pais = null, cocina = "Internacional",
            descripcion = "Casera, jugosa y mucho más ligera que la de restaurante.",
            minutos = 25, raciones = 2,
            ingredientes = listOf(
                "300 g de pechuga de pollo picada",
                "1/2 cebolla rallada",
                "1 cucharada de pan rallado",
                "1 huevo pequeño",
                "2 panes integrales de hamburguesa",
                "Lechuga, tomate y aguacate",
                "Sal, pimienta y pimentón",
            ),
            pasos = listOf(
                "Mezcla el pollo picado con la cebolla, el pan rallado, el huevo y las especias.",
                "Forma dos hamburguesas y cocínalas a la plancha 4–5 minutos por lado.",
                "Tuesta ligeramente los panes.",
                "Monta las hamburguesas con lechuga, tomate y aguacate; sirve con ensalada.",
            ),
            kcal = 420, proteG = 40, carbG = 34, grasG = 14, fibraG = 6,
            videoBusqueda = "hamburguesa de pollo casera y saludable", imagen = "food_hamburguesa_pollo",
        ),
        Receta(
            id = 49, nombre = "Risotto de champiñones", pais = null, cocina = "Italiana",
            descripcion = "Arroz cremoso italiano, sin necesidad de nata.",
            minutos = 35, raciones = 2,
            ingredientes = listOf(
                "1 taza de arroz arbóreo (200 g)",
                "200 g de champiñones",
                "1/2 cebolla",
                "500 ml de caldo de verduras caliente",
                "30 g de queso parmesano",
                "1 cucharada de aceite de oliva",
                "Sal y pimienta",
            ),
            pasos = listOf(
                "Sofríe la cebolla picada en el aceite; añade los champiñones laminados y dora.",
                "Incorpora el arroz y remueve 1 minuto para que se impregne.",
                "Añade el caldo caliente poco a poco, removiendo, durante 18–20 minutos hasta que el arroz esté cremoso.",
                "Fuera del fuego, mezcla el parmesano, ajusta de sal y sirve.",
            ),
            kcal = 430, proteG = 14, carbG = 62, grasG = 14, fibraG = 3,
            videoBusqueda = "risotto de champiñones receta", imagen = "food_risotto",
        ),
    )

    fun porId(id: Long): Receta? = recetas.firstOrNull { it.id == id }
}

/** Recetas permitidas con las restricciones/alergias y alimentos evitados del perfil. */
fun recetaPermitida(
    receta: Receta,
    restricciones: List<RestriccionNutricion>,
    evitados: List<String>,
): Boolean {
    if (!alimentoPermitido(receta.nombre, restricciones, evitados)) return false
    return receta.ingredientes.all { alimentoPermitido(it, restricciones, evitados) }
}

/** Recetas ordenadas para el usuario: primero las de su país, luego básicos y el resto. */
fun recetasParaUsuario(recetas: List<Receta>, pais: String?): List<Receta> =
    recetas.sortedWith(
        compareBy<Receta> {
            when {
                pais != null && it.pais == pais -> 0
                it.pais == null -> 1
                else -> 2
            }
        }.thenBy { it.id }
    )

/** Etiqueta de origen de una receta: «Propia», país (Colombia, México…) o cocina (Italiana…). */
fun etiquetaOrigenReceta(receta: Receta): String = when {
    receta.esPropia -> "Propia"
    receta.pais != null -> nombrePais(receta.pais) ?: receta.pais
    receta.cocina.isNotBlank() -> receta.cocina
    else -> "Básico"
}

/**
 * Receta sugerida del día: rota cada día (epochDay) entre TODAS las recetas permitidas, sin
 * limitarse al país del perfil (el país se usa al registrar alimentos, no para recetar). Si
 * se indica lo que queda del día, prioriza recetas que encajen: que quepan en las kcal
 * restantes y que aporten proteína o fibra cuando faltan, manteniendo variedad.
 */
fun recetaDelDia(
    recetas: List<Receta>,
    hoy: Long,
    restricciones: List<RestriccionNutricion> = emptyList(),
    evitados: List<String> = emptyList(),
    kcalRestantes: Double? = null,
    proteFaltanteG: Double? = null,
    fibraFaltanteG: Double? = null,
): Receta? {
    var pool = recetas.filter { recetaPermitida(it, restricciones, evitados) }.sortedBy { it.id }
    if (pool.isEmpty()) return null
    if (kcalRestantes != null) {
        val tope = if (kcalRestantes >= 250.0) kcalRestantes + 80.0 else 350.0
        val caben = pool.filter { it.kcal <= tope }
        if (caben.isNotEmpty()) pool = caben
    }
    fun afinar(actual: List<Receta>, condicion: (Receta) -> Boolean): List<Receta> {
        val filtradas = actual.filter(condicion)
        return if (filtradas.size >= 3) filtradas else actual
    }
    if (proteFaltanteG != null && proteFaltanteG > 40.0) pool = afinar(pool) { it.proteG >= 18 }
    if (fibraFaltanteG != null && fibraFaltanteG > 8.0) pool = afinar(pool) { it.fibraG >= 4 }
    val indice = Math.floorMod(hoy, pool.size.toLong()).toInt()
    return pool[indice]
}

/**
 * Enlace a vídeos de la receta en el idioma del usuario (por defecto español): búsqueda de
 * YouTube con interfaz `hl=<idioma>` y consulta en ese idioma. Así el enlace siempre está
 * disponible y en español aunque cambie el catálogo de vídeos.
 */
fun urlVideoReceta(receta: Receta, idioma: String = "es"): String {
    val lang = idioma.take(2).lowercase(Locale.ROOT).ifBlank { "es" }
    val consulta = if (lang == "es") "receta de ${receta.videoBusqueda}" else "recipe ${receta.videoBusqueda}"
    val q = URLEncoder.encode(consulta, "UTF-8").replace("+", "%20")
    return "https://www.youtube.com/results?search_query=$q&hl=$lang"
}
