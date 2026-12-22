# Plan de desarrollo — Nutrición (Treno)

> Estado: **aprobado con todas las recomendaciones incluidas · desarrollo aún no iniciado** · Fecha: diciembre 2026 · Versión objetivo: Treno 1.1
>
> Objetivo: registrar comidas por **voz o texto** con porciones, calcular **calorías, macros y fibra**, mantener una **racha** y ofrecer **recomendaciones, proyección de peso y planes de comida** según el objetivo (déficit, mantenimiento o volumen) y el **país** del usuario. Incluye además alimentos propios y código de barras, favoritos/recientes/comidas guardadas, plan semanal con lista de la compra y recetario, restricciones y preferencias, exportación/backup y recordatorios opcionales.

---

## 1. Resumen de la idea

La pestaña **Nutrición** (ya reservada en la barra inferior con su placeholder) se convierte en un diario de comidas asistido:

1. El usuario escribe o dicta lo que comió, **con cantidad/porción aproximada o exacta**: «dos buñuelos medianos con café con leche», «200 g de arroz, 150 g de pollo y ensalada», «una arepa con queso».
2. Treno interpreta la frase, busca el alimento **según el país del perfil** (para distinguir buñuelo colombiano de buñuelo mexicano, arepa, tortilla, empanada…), pide aclarar la porción si falta y muestra una **vista previa editable** antes de guardar.
3. Cada comida suma **kcal, proteínas, carbohidratos, grasas y fibra** al día; el usuario ve su total frente a su objetivo en un anillo y barras de progreso.
4. Con su perfil (peso, altura, edad, sexo, entrenamiento, país) y su objetivo, Treno calcula su **gasto energético**, su **promedio real consumido** (7/14/30 días), su **proyección orientativa de peso** y genera **recomendaciones** y **planes de comida** con recetas y lista de la compra.
5. Una **racha de nutrición** premia registrar días seguidos (sin castigar por comérselo «mal» ni por no llegar a la meta).
6. El usuario puede guardar **alimentos propios**, escanear **códigos de barras**, marcar **favoritos/recientes**, guardar **comidas frecuentes** («mi desayuno habitual») y configurar **restricciones/alergias** y alimentos que no le gustan.

**Cambio importante:** la app deja de ser 100 % offline para las búsquedas de alimentos. Se añadirá el permiso `INTERNET`, se enviará solo el texto del alimento/código de barras a la fuente de datos (sin datos personales ni país), se mantendrá **caché local** para que lo ya consultado funcione sin conexión y se podrá crear un alimento propio con la etiqueta si no hay conexión. El país del perfil se aplica en el teléfono para priorizar y desambiguar. Hay que actualizar `README.md`, `docs/PRIVACIDAD.md` y la declaración de seguridad de Play cuando se implemente.

---

## 2. Decisiones de producto

| Tema | Decisión |
|---|---|
| País | Campo en Perfil, necesario antes de usar Nutrición: países hispanohablantes + «Otro»; se preselecciona según la región del sistema si coincide. Código ISO-2 (CO, MX, ES, AR, PE, CL, EC, VE, GT, CU, BO, DO, HN, PY, SV, NI, CR, PA, UY, PR, US…). |
| Fuente de datos | **Open Food Facts** (abierta, gratuita, sin API key; búsqueda actual `search.openfoodfacts.org` + respaldo clásico; ideal para productos envasados y códigos de barras) + **USDA FoodData Central** como respaldo de internet para platos desconocidos (valor aproximado, `DEMO_KEY`, con caché) + **tabla local curada** de alimentos y platos típicos por país + **caché local** de lo consultado + **alimentos propios** del usuario. El país del perfil prioriza resultados en el teléfono. Proveedor detrás de `FoodDataSource` para poder añadir USDA / Edamam / Nutritionix / FatSecret sin tocar la UI; nunca incrustar API keys privadas en el APK. |
| Registro | Texto libre, voz (una frase por toque, sin reactivación automática), código de barras, favoritos/recientes y comidas guardadas. |
| Porciones | g, ml, unidad (pieza), taza, cucharada, cucharadita, porción; tamaños pequeño/mediano/grande y tabla de gramos por unidad/país (1 huevo ≈ 50 g, 1 arepa ≈ 80 g, 1 taza de arroz ≈ 200 g, 1 cda de aceite ≈ 14 g…). La app pregunta la porción si falta y la vista previa es editable antes de guardar. |
| Nutrientes | **Calorías, proteínas, carbohidratos, grasas y fibra**. Azúcares/sodio si la fuente los trae (informativo). |
| Objetivos | Déficit, Mantenimiento, Volumen. Ritmo suave/moderado/intenso; cálculo automático de kcal y macros con suelos/techos de seguridad. |
| Promedio y proyección | Media de kcal/día de 7/14/30 días (solo días con registro), gráfica frente al objetivo y **proyección orientativa de cambio de peso** según la diferencia media, coherente con la evolución corporal de Progreso. |
| Racha | Días consecutivos con **al menos 1 comida registrada** (por defecto; configurable). No depende de comer «poco» ni de alcanzar la meta; hoy no rompe la racha hasta que acaba el día. |
| Restricciones | Vegetariano, vegano, sin gluten, sin lactosa, alergias/intolerancias y lista de alimentos que no le gustan; se aplican a recomendaciones y planes. |
| Planes y recetas | Plan diario/semanal ajustado a kcal/macros (±7 %), comidas por día, país, restricciones y favoritos; cada comida se puede cambiar, añadir al diario o guardar; **recetario** con recetas típicas y propias; **lista de la compra** agregada por categorías. |
| Guardados rápidos | Favoritos, recientes y **comidas guardadas** (combinación de alimentos, p. ej. «desayuno habitual») para registrar en un toque. |
| Exportación y copia | Backup JSON completo con nutrición, **CSV de nutrición** (comidas y alimentos), borrado total; las copias locales diarias ya existentes lo incluyen. |
| Recordatorios | Opcionales: recordatorio para registrar comidas (reutiliza el sistema de notificaciones, desactivado por defecto) y **resumen semanal de nutrición** (opcional, junto al de entrenamiento). |
| Tono y salud | Sin culpabilidad ni castigos; racha solo por registrar; límites mínimos de kcal; mensajes cuidados; descargo médico visible. |

---

## 3. Flujos principales

### 3.1 Registrar comida por texto

```
Usuario: «Almuerzo: dos empanadas de carne y una limonada»
Treno:   ¿De qué tamaño eran las empanadas? [Pequeña · Mediana · Grande · Gramos]
Usuario: [Mediana]
Treno:   He encontrado 2 opciones para «empanada» en Colombia:
         • Empanada colombiana de carne (≈ 220 kcal/u)   ✓ recomendada
         • Empanada de plátano (≈ 180 kcal/u)
         + Limonada (1 vaso ≈ 120 kcal)
         Total ≈ 560 kcal · Prot 22 g · Carb 68 g · Grasa 22 g · Fibra 3 g
         [Editar porciones] [Cambiar alimento] [Guardar]
```

### 3.2 Registrar comida por voz

1. El usuario pulsa el micro (en Nutrición o botón flotante del diario).
2. Dice una frase: «desayuné dos huevos revueltos con una arepa y café».
3. Si falta porción o hay ambigüedad, la vista previa lo pregunta y el usuario responde pulsando **otra vez** el micro (se mantiene la regla: una frase por toque) o escribiendo.
4. Se guarda con un toque en **Confirmar**.

### 3.3 Código de barras y alimento propio

1. Botón de código de barras → cámara → código EAN/UPC → búsqueda en Open Food Facts (y caché) → producto con kcal/macros por 100 g/porción → elegir cantidad/porción → confirmar.
2. Si no está o no hay conexión: **Crear alimento propio** (nombre, porción, kcal y macros de la etiqueta o estimación; se guarda para futuras veces y se marca como `USUARIO`).

### 3.4 Objetivo, promedio y recomendaciones

1. En Nutrición → Objetivo (o Perfil) se indica **perder grasa (déficit)**, **mantenerse** o **ganar músculo (volumen)** y el ritmo.
2. Treno calcula BMR (Mifflin-St Jeor) y GET (BMR × factor de actividad), **kcal objetivo**, **macros** (proteína, carbohidratos, grasa y fibra).
3. Muestra **promedio real consumido**, diferencia con el objetivo, gráfica de kcal por día y proyección orientativa de peso.
4. Recomendaciones concretas: «Te faltan 35 g de proteína y 300 kcal: 150 g de pollo con arroz o 1 taza de lentejas con huevo», avisos semanales sin juicio y sugerencias según entrenamiento y país.

### 3.5 Plan de comidas, recetas y lista de la compra

1. Nutrición → **Plan de comidas** → elegir 1 día o 7 días (respeta comidas por día, restricciones, país y alimentos que no le gustan).
2. Ver el plan por día y comida con kcal/macros; opciones **Cambiar comida**, **Añadir al diario** y **Guardar plan**.
3. **Lista de la compra** generada del plan o de recetas, agrupada por categorías (proteínas, cereales, verduras, lácteos…), con cantidades aproximadas y casillas para marcar.
4. **Recetario**: recetas típicas del país y recetas propias (ingredientes + raciones) con macros por ración; añadir una ración al diario.

---

## 4. Modelo de datos (BD v18)

Se añade a `ProfileEntity`:
- `pais: String?` (ISO-2; p. ej. `CO`)
- `objetivoNutricion: ObjetivoNutricion?` (`DEFICIT`, `MANTENIMIENTO`, `VOLUMEN`)
- `ritmoNutricion: Int?` (déficit/superávit diario en kcal; 0 en mantenimiento)
- `comidasPorDia: Int = 3` (2–6)
- `restriccionesNutricion: List<String>` (vegetariano, vegano, sin gluten, sin lactosa, alergias…)
- `alimentosEvitados: List<String>` (alimentos que no le gustan)
- `actividadDiaria: NivelActividad?` (sedentario, ligero, moderado, alto)
- `recordatorioComidasActivo: Boolean = false`, `recordatorioComidaHora: Int = 13`, `recordatorioComidaMinuto: Int = 0`? (o reutilizar preferencias de recordatorio con tipo)
- `resumenSemanalNutricion: Boolean = false`
- `nutricionOnboardingDone: Boolean = false`

Tablas nuevas:
- `food_items` (alimentos en caché/local/propios): id, nombre, nombreNormalizado, pais, fuente (`LOCAL`/`OPEN_FOOD_FACTS`/`USUARIO`/`RECETA`), codigoBarras, porcionBaseGramos, kcal100, prote100, carb100, grasa100, fibra100, azucares100, sodio100, unidadHabitual, gramosPorUnidad, imagenUrl, esFavorito, vecesUsado, ultimoUsoMillis, actualizadoMillis.
- `meal_entries` (comidas): id, fecha epochDay, horaMillis, tipoComida (`DESAYUNO`/`ALMUERZO`/`CENA`/`SNACK`), descripcion, origen (`TEXTO`/`VOZ`/`MANUAL`/`CODIGO_BARRAS`/`PLAN`/`FAVORITO`/`GUARDADA`), notas, createdAt.
- `meal_items` (alimentos de cada comida): id, mealId, foodId?, nombre, cantidad, unidad, gramos, kcal, proteG, carbG, grasG, fibraG, fuente, confianza.
- `saved_meals` + `saved_meal_items`: comidas frecuentes guardadas («mi desayuno habitual»): nombre, items con alimento/cantidad/unidad/gramos/kcal/macros.
- `recipes` + `recipe_items`: recetas propias (nombre, descripcion, raciones, pais, instrucciones, items con alimento/cantidad/gramos/kcal/macros) y recetas integradas del país.
- `nutrition_plans` + `nutrition_plan_days` + `nutrition_plan_meals`: plan generado (días, tipo de comida, descripción, kcal/macros, ingredientes sugeridos, recetaId opcional, comida guardada/real).
- `shopping_list_items`: lista de la compra (nombre, categoría, cantidad, unidad, marcado, planId/recetaId opcional).
- `food_lookup_cache` (opcional): resultados crudos de proveedor para offline; `food_items` ya actúa de caché.

Los favoritos/recientes se derivan de `food_items.esFavorito` y `vecesUsado`/`ultimoUsoMillis` (sin tabla extra). Backup JSON: incluir todas las tablas nuevas (secciones opcionales para no romper backups antiguos). CSV de nutrición: fecha, hora, tipo de comida, alimento, cantidad, unidad, gramos, kcal, proteína, carbohidratos, grasa, fibra, fuente. Borrar todos los datos también vacía nutrición.

---

## 5. Motor de texto/voz y porciones

### 5.1 Interpretación local (sin depender de un servidor de IA)
- Normalización (minúsculas, sin tildes, números en palabras: «dos» → 2, «media» → 0,5).
- Detección del tipo de comida por palabras clave («desayuné», «almuerzo», «cena», «snack») o por hora.
- Separa alimentos por conectores («con», «y», «más», comas) y extrae:
  - cantidad numérica o aproximada («dos», «un poco», «media»),
  - unidad o medida casera («taza», «cda», «vaso», «unidad», «porción»),
  - tamaño («pequeño/mediano/grande»),
  - nombre del alimento y adjetivos de país («colombiano», «mexicano», «paisa», «de la abuela»).
- Si un alimento no tiene cantidad/unidad → se marca como **pendiente de porción** y la app pregunta con opciones rápidas (Pequeña · Mediana · Grande · Gramos).

### 5.2 Resolución de alimentos
1. Buscar en caché local / alimentos propios / favoritos / recientes / comidas guardadas / recetas.
2. Si no, consultar Open Food Facts (solo texto buscado) y ordenar en el teléfono con el país del perfil: primero los platos locales, después básicos y productos; recordar la elección como alias del usuario. Si tampoco aparece, consultar **USDA FoodData Central** con el nombre del plato y ofrecer un valor **aproximado** marcado como «Aprox. internet» (se guarda en caché local).
3. Combos típicos (huevo, arroz, pollo, arepa, tortilla…) resueltos contra la **tabla local curada** para evitar datos erráticos de productos envasados.
4. Si hay dos platos con el mismo nombre en países distintos y el usuario está en otro país, mostrar opciones etiquetadas: «Buñuelo colombiano» / «Buñuelo mexicano» y recordar la elección como alias del usuario.
5. Código de barras: buscar por EAN/UPC en caché y Open Food Facts; si no existe, ofrecer crear alimento propio.

### 5.3 Cálculo de porciones y nutrientes
- `gramos = cantidad × gramosPorUnidad` (unidad/pieza/taza/cda/tamaño) o gramos exactos si los indicó.
- `kcal = kcal100 × gramos / 100`; macros y fibra igual.
- Tabla de conversiones por país y alimento (p. ej. tamaño mediano de arepa ≈ 80 g, empanada ≈ 100 g, buñuelo colombiano ≈ 90 g, buñuelo mexicano ≈ 60 g).
- La vista previa siempre permite **editar gramos/cantidad**, **cambiar alimento**, **eliminarlo** o **guardarlo como favorito/comida frecuente** antes de guardar.

---

## 6. Objetivo, promedios, proyección y recomendaciones

### 6.1 Cálculo del objetivo (reglas puras y testables)
- **BMR**: Mifflin-St Jeor (reutilizar `bmrMifflin`).
- **GET** = BMR × factor: sedentario 1,2 · ligero 1,375 · moderado 1,55 · alto 1,725 (+ ajuste si entrena 3–5 días según perfil).
- **Déficit**:
  - suave: −250 kcal/día (~0,25 kg/semana)
  - moderado: −500 kcal/día (~0,5 kg/semana)
  - intenso: −750 kcal/día (~0,75 kg/semana)
  - **suelo de seguridad**: no bajar de 1.200 kcal (mujeres) / 1.500 (hombres) ni de ~85 % del BMR; si el ritmo elegido cruza el suelo, se recorta y se avisa.
- **Volumen**:
  - suave: +200 kcal/día (~0,2 kg/semana)
  - moderado: +350 kcal/día (~0,35 kg/semana)
  - no superar ~15 % del GET.
- **Mantenimiento**: GET.
- **Macros**:
  - Proteína: 1,6–2,2 g/kg de peso (más alta en déficit y volumen; usar peso corporal si no hay % grasa).
  - Grasa: 0,8–1,0 g/kg (mínimo 20 % de kcal).
  - Carbohidratos: el resto.
  - **Fibra**: 25–30 g/día (orientativo).
- Todo se muestra como orientación, con descargo y sin lenguaje culpabilizante.

### 6.2 Promedio de consumo y gráfica
- Media de kcal/día de los últimos **7, 14 y 30 días**, contando solo días con al menos una comida registrada.
- Tarjeta «Promedio vs objetivo» con diferencia diaria y semanal; **gráfica de kcal por día** (barras) con la línea del objetivo y navegación por periodo.
- Desglose medio de macros y fibra.

### 6.3 Proyección orientativa de peso
- A partir de la diferencia media diaria (consumo medio − GET): `kg/semana ≈ (diferencia × 7) / 7.700`.
- Se muestra como rango orientativo («≈ −0,3 kg/semana») con aviso de que el peso real fluctúa; se compara con la evolución de peso registrada en Progreso (si existe) sin afirmar causalidad.

### 6.4 Recomendaciones
- **Diaria**: calorías, macros y fibra restantes → alimentos concretos del país del usuario, favoritos y recientes, respetando restricciones/alimentos evitados: «Te faltan 40 g de proteína y 300 kcal: 150 g de pollo con arroz o 1 taza de lentejas con huevo».
- **Semanal**: adherencia (días registrados, días dentro de ±10 % del objetivo), media consumida, racha, evolución de peso; avisos útiles sin juicio («estás comiendo muy por debajo del objetivo; si tienes mucha hambre, sube un poco las porciones»).
- **Según entrenamiento**: en días de fuerza/volumen, recordar proteína y comida alrededor del entreno; en descanso, mantener proteína.
- **Según país**: sugerencias de comidas típicas y económicas (arepa + huevo + fruta, tacos de pollo, lentejas con arroz, tortilla de patata, etc.).

---

## 7. Planes de comida, recetario, lista de la compra y comidas guardadas

- **Generador de plan diario/semanal**:
  - Entradas: kcal/macros objetivo, comidas por día, país, restricciones y alimentos evitados, favoritos y comidas guardadas.
  - Salida: 1 día o 7 días de comidas (desayuno, almuerzo, cena, snacks) con porciones, kcal y macros; reparto razonable por comida (25/35/30/10 % aprox.), variedad (no repetir el mismo plato principal dos días seguidos) y tolerancia ±7 % en kcal/macros y ±15 % en macros.
  - Cada comida se puede **cambiar/regenerar**, **añadir al diario**, **ver su receta** o guardar como comida guardada; el plan se puede **guardar** y reabrir.
- **Lista de la compra** agregada por categorías (proteínas, cereales, verduras, lácteos, etc.) a partir del plan semanal o de recetas, con cantidades aproximadas y casillas para marcar; se puede editar/borrar ítems y vaciar.
- **Recetario**: recetas sencillas del país con ingredientes, preparación y macros por ración; el usuario puede crear recetas propias (ingredientes + número de raciones) y añadirlas al diario o al plan.
- **Comidas guardadas**: guardar una combinación de alimentos como «mi desayuno habitual» y registrarla en un toque o usarla en el plan.
- **Mis alimentos**: pestaña con favoritos, recientes, alimentos propios y buscador; acciones para marcar favorito, editar alimento propio o crear uno nuevo.

---

## 8. Racha y recordatorios

- **Definición de racha**: días consecutivos con al menos 1 comida registrada (`meal_entries`), configurable a «mínimo N comidas» en ajustes (por defecto 1).
- **Cálculo** puro y testeable en `NutritionRules`:
  - hoy sin registro → no rompe la racha hasta que termine el día; se muestra «registra algo hoy para mantenerla»;
  - ayer sí/no; racha histórica máxima; días de la semana registrados.
- **Sin castigos**: no se rompe por pasarse o quedarse corto de calorías; opcionalmente una estadística separada de «días dentro del objetivo».
- En la cabecera de Nutrición: icono de racha con número de días; en Inicio se puede añadir una mini-estadística de nutrición cuando el usuario la esté usando (opcional).
- **Recordatorio opcional de comidas**: notificación local a la hora elegida (p. ej. para registrar el almuerzo), desactivado por defecto, reutilizando el sistema de notificaciones y permisos existente; se puede configurar por comida o un único recordatorio diario.
- **Resumen semanal de nutrición**: notificación opcional (domingos 20:00 junto al resumen de entrenamiento o independiente) con media de kcal, días registrados, racha y adherencia al objetivo.

---

## 9. Pantallas y navegación

### 9.1 Pestaña Nutrición (sustituye el placeholder)
- Cabecera: fecha (con flechas para ver días anteriores), racha y botón de objetivo/ajustes.
- **Resumen del día**: anillo de kcal consumidas / objetivo y restante; barras de **proteína, carbohidratos, grasa y fibra**.
- **Barra de registro**: campo de texto «Describe tu comida…» + micrófono + botón **código de barras** + acceso a **Mis alimentos**.
- **Comidas del día** agrupadas por desayuno/almuerzo/cena/snack; cada una con sus alimentos, kcal, macros, origen (voz/texto/código/plan) y acciones (editar, duplicar, borrar, guardar como frecuente).
- **Tarjeta «Recomendaciones para ti»** y **«Tu promedio»** (7/14/30 días, gráfica vs objetivo y proyección de peso).
- Botón **«Plan de comidas»** (plan semanal, recetas, lista de la compra).
- Acceso a **ajustes de nutrición**: país, objetivo, ritmo, comidas por día, restricciones y alimentos evitados, actividad diaria, racha mínima, recordatorio de comidas y resumen semanal.

### 9.2 Vista previa / asistente de comida
- Se abre tras mandar texto o voz (o desde «Añadir comida»).
- Muestra: transcripción entendida, alimentos detectados con cantidad/gramos/kcal/macros, pregunta de porción si falta, candidatos si hay ambigüedad (con país), total kcal/macros/fibra y acciones editar/cambiar/quitar/guardar frecuente/confirmar.
- Si la búsqueda online falla o no hay conexión: usar caché/local, mostrar aviso y permitir **crear alimento propio**.

### 9.3 Mis alimentos y código de barras
- Buscador con pestañas Favoritos / Recientes / Propios / Todos.
- Crear/editar alimento propio (nombre, porción base, kcal y macros por 100 g o por porción).
- Escáner de código de barras con permiso de cámara (CameraX/ML Kit) y búsqueda por EAN/UPC; resultado → porción → confirmar.

### 9.4 Plan de comidas, recetas y lista de la compra
- Selector día/semana, navegación por días, comidas con kcal/macros y acciones (cambiar, añadir al diario, guardar plan).
- Recetario (del país + propias) con detalle de ingredientes, preparación y macros por ración.
- Lista de la compra con categorías, cantidades, casillas y limpieza de marcados.

### 9.5 Perfil
- Nueva sección **Nutrición**: país (obligatorio para usar la pestaña), objetivo, ritmo, comidas por día, restricciones/alergias, alimentos que no le gustan, nivel de actividad diaria, recordatorio de comidas y resumen semanal de nutrición.
- La pestaña Nutrición, si falta el país o el objetivo, muestra una tarjeta que lleva a completar esos datos.

### 9.6 Integración con Asistente/voz (fase N5)
- Dentro de la app: botón de micro en Nutrición con el `VoiceController` actual (una frase por toque).
- Deep link `treno://nutricion?texto=...` y `OPEN_APP_FEATURE` con feature «registrar comida» para abrir Nutrición con el asistente listo.

---

## 10. Exportación, backup y privacidad

- **Backup JSON** (exportar/importar/restaurar copia local) incluye todas las tablas de nutrición (comidas, alimentos, favoritos, comidas guardadas, recetas, planes, lista de la compra, ajustes de perfil). Compatible con backups antiguos sin secciones de nutrición.
- **CSV de nutrición**: una fila por alimento de cada comida con fecha, hora, tipo de comida, alimento, cantidad, unidad, gramos, kcal, proteína, carbohidratos, grasa, fibra y fuente.
- **Borrar todos los datos** elimina también nutrición y la caché de alimentos.
- **Permiso `INTERNET`**: solo para consultas a Open Food Facts (texto del alimento o código de barras) y, si no hay resultado, a USDA FoodData Central (solo el nombre del plato); no se envían datos del perfil, país ni identificadores. El país se aplica localmente al ordenar resultados. Se explica en la app la primera vez y se actualizan `README.md`, `docs/PRIVACIDAD.md` y la política pública.
- **Atribución**: Open Food Facts (datos bajo ODbL) en la app y en `docs/CREDITS_IMAGENES.md` o sección de créditos.

---

## 11. Fases de desarrollo

| Fase | Contenido | Entregable / aceptación | Estimación |
|---|---|---|---|
| **N0. Base y país** | País + ajustes de nutrición en Perfil (BD v18), lista de países, onboarding de nutrición (país/objetivo), esqueleto de pestaña, proveedor `FoodDataSource` con Open Food Facts + tabla local inicial (20–30 alimentos por país prioritario) + caché local | El usuario elige país y objetivo; se puede buscar «arepa» y ver resultados de su país | 1 semana |

> **Avance:** N0.1 (perfil de nutrición en BD v18, sección Nutrición en Perfil con país/objetivo/ritmo/comidas/actividad/restricciones/alimentos evitados, cálculo preliminar del objetivo diario, pestaña Nutrición con puerta “Completa tu perfil de nutrición” y diario vacío) **implementado y probado**. N0.2 (BD v19 con `food_items`, biblioteca local curada de 92 alimentos (25 básicos globales + 22 de Colombia + 23 de México + 22 de España), cliente Open Food Facts con búsqueda nueva + respaldo clásico, caché local, ranking por país y buscador en Nutrición con permiso de Internet) **implementado y probado**. N1 (BD v20 con `meal_entries`/`meal_items`; diario por día con navegación, anillo de kcal objetivo, barras de macros/fibra, añadir alimento con porción en gramos o unidad habitual, editar gramos/eliminar, Mis alimentos con filtros Todos/Favoritos/Recientes/Propios, favoritos y alimentos propios; incluido en backup JSON) **implementado y probado**. N2 (BD v21 con `food_aliases`; biblioteca ampliada a 92 alimentos con huevos revueltos, café con leche, café solo, té y jugo de naranja; parser local de frases en español con cantidades en palabras/números/fracciones, unidades caseras y tamaños, tipo de comida por palabras clave u hora; resolución local con plurales, ambigüedad por país y alias recordados; vista previa editable con elegir candidato, porción rápida/gramos, cambiar alimento, quitar, crear alimento propio y totales; dictado por voz con una frase por toque y respuestas de voz/texto a las preguntas; guardado en el diario con origen TEXTO/VOZ) **implementado y probado**. N3 (racha actual/máxima con últimos 7 días y mínimo de comidas configurable en las reglas; promedios de 7/14/30 días solo con días registrados, días dentro del ±10 % del objetivo, gráfica de barras con línea de objetivo, media de macros/fibra y proyección orientativa de peso; recomendaciones diarias de energía/proteína/fibra con alimentos concretos, sugerencia típica del país, nota de entrenamiento/fuerza/descanso, filtro por restricciones, alergias y alimentos evitados; recomendaciones semanales de adherencia, racha, media y evolución del peso) **implementado y probado**. N4 parcial (recetario integrado de 110 recetas —típicas de Colombia, México y España, básicos e internacionales y saludables con cocina italiana, india, peruana, argentina, griega, francesa, asiática, mediterránea e internacional— con foto local propia, macros por ración, ingredientes, pasos, añadir 1 ración al diario y enlace a vídeos en español de YouTube; «Receta del día» que rota cada día entre todas las recetas permitidas sin limitarse al país y que se adapta a las kcal/proteína/fibra restantes del día; 107 fotos locales de alimentos con autoría/licencia y mapeo exacto por alimento (buñuelo colombiano ≠ mexicano, tortillas de maíz ≠ harina ≠ patatas, tamales, lácteos, cafés, etc.) más reglas por palabras clave para productos de Open Food Facts y propios; recordatorios de comidas por franja según comidas al día e historial, con hora de inicio, rango horario opcional y silenciado por comida, notificación local y reprogramación tras reinicio; BD v22 con `meal_reminders`; textos de interfaz compactados) **implementado y probado**. N4 completo (BD v23 con `saved_meals`/`saved_meal_items`, `meal_plans`/`meal_plan_meals`, `shopping_items` y `user_recipes`; generador de plan de 1 o 7 días con franjas según comidas al día 2–6, raciones 0,5/1/1,5/2 ajustadas a kcal ±7 % y macros ±15 %, variedad entre días y sin repetir platos principales el mismo día, respeto de restricciones y alimentos evitados e inclusión de comidas guardadas; cambiar comida del plan, añadirla al diario, regenerar y borrar; guardar una comida del diario como frecuente y registrarla en un toque; recetario con recetas propias —crear, ver en «Mías», añadir a la compra y eliminar—; lista de la compra que interpreta los ingredientes de las recetas, suma cantidades por nombre y unidad y agrupa por categorías con casillas, quitar marcados y vaciar; backup JSON ampliado con las seis tablas nuevas; pantalla «Plan y compras» con pestañas Plan/Guardadas/Compra y botón en el diario para guardar comidas frecuentes) **implementado y probado**. N5 (código de barras con cámara local ZXing o código manual + búsqueda por producto en Open Food Facts con caché; exportación CSV de nutrición con fecha, hora, comida, alimento, cantidad, unidad, gramos, kcal, macros, fibra, origen y fuente; resumen semanal de nutrición opcional en notificación de domingo con media, adherencia y racha, interruptor en Perfil y backup; deep link `treno://nutricion?texto=...`/`?escanear=1` y App Actions «registrar comida»/«escanear código»; permiso de cámara solo al escanear y textos de privacidad/README actualizados; ampliación final: respaldo aproximado en USDA FoodData Central cuando el plato no está en la biblioteca/recetario ni en Open Food Facts, y recetario ampliado a 85 recetas para que el plan de 7 días no repita platos también con 2 comidas al día) **implementado y probado**.
| **N1. Diario, búsqueda y macros** | Tablas de comidas/alimentos, alta manual/búsqueda de alimento, porciones y edición, resumen diario (anillo kcal + macros + fibra), navegación por días, borrar/editar, **favoritos/recientes y Mis alimentos**, **crear alimentos propios** | Registrar un desayuno con búsqueda de alimentos y ver kcal/macros/fibra del día; favoritos y propios persisten tras reiniciar | 2 semanas |
| **N2. Texto y voz** | Parser de lenguaje natural (cantidades/unidades/tipo de comida), preguntas de porción, desambiguación por país, vista previa, dictado por voz (una frase por toque), caché offline y «crear alimento propio» desde la vista previa | «dos arepas con queso» y «200 g de arroz con pollo» se registran con porciones; si falta porción, la app pregunta; funciona sin conexión con lo ya cacheado | 1,5–2 semanas |
| **N3. Objetivo, racha, promedio y recomendaciones** | Objetivo déficit/mantenimiento/volumen, cálculo GET/macros/fibra con límites seguros, **promedio 7/14/30 días + gráfica vs objetivo + proyección de peso**, racha, tarjetas de recomendación diaria/semanal según entrenamiento y país; restricciones/alimentos evitados en ajustes | Cambiar objetivo actualiza kcal/macros; la racha sube con comidas registradas; recomendaciones coherentes con macros restantes y restricciones | 1,5–2 semanas |
| **N4. Planes, recetario y lista de la compra** | Generador de plan diario/semanal con restricciones, país, favoritos y comidas guardadas; cambiar comida; añadir al diario; guardar plan; recetario (país + propias); **comidas guardadas**; **lista de la compra** por categorías con casillas | Generar un plan de 7 días que cumpla kcal/macros ±7 % y respete restricciones; añadir comida del plan al diario; receta propia y lista de la compra funcionales | 2 semanas |
| **N5. Extras, exportación y pulido** | **Código de barras** (cámara local ZXing o manual + Open Food Facts), **aproximado de internet en USDA para platos desconocidos**, **exportación CSV de nutrición** y backup JSON completo, **recordatorios opcionales de comidas y resumen semanal de nutrición**, integración con Asistente/deep links, atribución ODbL, tests, QA en emulador y release | Tests de reglas y backup/CSV OK; backup/restore incluye nutrición; APK release con migración v18 probada; escaneo de barras y recordatorios funcionando | 1,5–2 semanas |

Total orientativo: **9–11 semanas** por fases, con producto utilizable desde N1 y completo desde N3–N4.

---

> **Avance F1/S1 (v1.1):** plan general de comidas siempre con todas las gastronomías, antojo por día (selector de cocina o frase tipo «hoy quiero comida mexicana») que crea un plan de hoy o cambia solo el día seleccionado de un plan de 7 días conservando el resto, se puede cambiar/quitar después y nunca repite plato dentro del día, BD v25 con meal_plans.antojosPorDia y backup, confirmación antes de reemplazar un plan general existente, «Registrar todo el día en el diario de hoy» con Deshacer, registro rápido al tocar platos del plan y botones «＋ Hoy» en recetario y Plato del día; tests de cocina/planes mexicanos, 192 tests OK.
>
> **Avance F1/S3 (v1.1, BD v26):** copiar comida o día completo a otra fecha con Deshacer, mover alimentos entre comidas desde «Editar porción», editar gramos sin borrar, objetivos de macros distintos para día de entrenamiento y de descanso (Perfil → Nutrición, backup JSON y migración v25→v26) y «Registro rápido» en el diario con Favoritos primero y «Lo de ayer».
>
> **Avance antojo por comida (BD v27):** botón Antojo en cada comida del plan (p. ej. cena mexicana) que cambia solo esa comida por un plato de la cocina pedida, ajusta la ración a las calorías de la franja y mantiene el objetivo diario (±7 % kcal / ±15 % macros) sin repetir plato en el día; `meal_plan_meals.cocina` con migración v26→v27, backup JSON y «Cambiar» dentro de la misma cocina.

---

## 12. Reglas puras a testear (JVM)

- `parseMealText`: cantidades en dígitos/palabras, unidades, tamaño, tipo de comida, separación de alimentos, alimentos sin porción.
- `gramsFromPortion`: conversión por alimento/unidad/tamaño y tabla de medidas caseras por país.
- `mealNutrition`: suma de kcal/macros/fibra de una comida y del día; redondeo y márgenes.
- `nutritionTarget`: BMR, GET, déficit/volumen con suelos y techos, macros (proteína/grasa/carbohidratos) y fibra.
- `nutritionAverage`: promedios 7/14/30 días, días sin registro, diferencia frente a objetivo y desglose de macros/fibra.
- `weightProjection`: kg/semana orientativos a partir de la diferencia media y rango mostrado.
- `nutritionStreak`: días consecutivos, hoy pendiente, racha máxima, cambio de día, mínimo de comidas configurable.
- `recommendFoods`: macros/fibra restantes, alimentos del país permitidos por restricciones y alimentos evitados, priorización de favoritos/recientes.
- `generateMealPlan`: reparto por comida, tolerancia de kcal/macros/fibra, restricciones, alimentos evitados, variedad y país.
- `recipeNutrition`, `shoppingListFromPlan`: macros por ración y agregación de ingredientes/cantidades por categoría.
- `foodRelevance`: puntuación de resultados por nombre, país y tipo; desambiguación; código de barras.
- `savedMealToMealEntry`: conversión de comida guardada a comida del día.
- Backup/CSV de nutrición: ida y vuelta; compatibilidad con backups antiguos sin secciones de nutrición.

---

## 13. Riesgos y mitigaciones

| Riesgo | Mitigación |
|---|---|
| Datos nutricionales variables o incompletos en Open Food Facts | Tabla local curada para alimentos/platos básicos; mostrar fuente y permitir editar; redondeo conservador; priorizar productos verificados |
| Códigos de barras ausentes o mal etiquetados | Caché + búsqueda online + opción de crear alimento propio desde la etiqueta |
| Ambigüedad de platos regionales (buñuelo MX/CO, arepa, empanada) | País del perfil como filtro principal + etiquetas de país + desambiguación explícita + alias aprendidos por el usuario |
| Estimación de porciones imprecisa | Preguntar porción con opciones visuales (pequeño/mediano/grande) + gramos exactos + tazas/cdas; mostrar vista previa editable antes de guardar |
| Sin conexión | Caché local de alimentos + tabla local; permitir crear alimento propio; avisar cuando se usa una estimación local |
| Permiso de Internet y privacidad | Solo se envía texto del alimento/código de barras a la API; sin datos de perfil ni país; actualizar README/PRIVACIDAD y explicarlo en la app la primera vez |
| Conductas alimentarias de riesgo | Sin castigos por no cumplir; racha solo por registrar; límites mínimos de kcal; mensajes cuidados; descargo médico |
| API keys / costes | Empezar con Open Food Facts (sin key); si se añade otro proveedor, interfaz desacoplada y clave configurable por el usuario o backend propio (nunca en el repo) |
| Licencias de datos | Atribución a Open Food Facts (ODbL) en la app y en créditos |
| Mucho alcance para una sola tanda | Fases N0–N5 con entregables cerrados; N1–N3 ya es un producto útil y testeable |

---

## 14. Funcionalidades: incluidas, futuras y descartadas

### Incluidas en este plan (todas las recomendaciones aprobadas)
1. **Macros + fibra** además de kcal (proteína/carbohidratos/grasa): base de las recomendaciones de déficit/volumen → N1/N3.
2. **Alimentos frecuentes, recientes y favoritos**, y **comidas guardadas** («mi desayuno habitual») → N1/N4.
3. **Crear alimentos propios** y **código de barras** con Open Food Facts → N1/N5.
4. **Promedio 7/14/30 días + gráfica vs objetivo + proyección de peso** conectada con la evolución corporal de Progreso → N3.
5. **Plan semanal + lista de la compra + recetario** con platos típicos del país y recetas propias → N4.
6. **Restricciones, alergias y alimentos que no le gustan** aplicados a recomendaciones y planes → N0/N3/N4.
7. **Exportar CSV de nutrición** e incluir todo en el backup JSON → N5.
8. **Recordatorios opcionales de comidas** y **resumen semanal de nutrición** → N5.

### Interesantes para después (fuera de este plan)
- **Agua** (objetivo y registro rápido).
- **Ayuno intermitente** (ventana horaria opcional).
- **Micronutrientes** (vitaminas/minerales) si la fuente los trae.
- **Comparador de productos** (mismo producto en distintas marcas).
- **Foto del plato** estimada con IA (requiere nube/coste, baja precisión).
- **Lista de la compra interactiva avanzada** (orden por pasillos, compartir).
- **Estadísticas avanzadas** (adherencia histórica, rachas por comida, informes).
- **Comandos de voz/Asistente**: «Hey Google, abre registrar comida en Treno»; atajo de launcher «Registrar comida».
- **Modo compartido/exportación a profesional sanitario** (informe PDF/CSV).
- **Base de datos mundial propia** (mantenimiento inviable; se usa proveedor + caché).

### Descartado para la primera versión
- Contar calorías solo con una foto (coste/cómputo en nube, precisión insuficiente).
- Gamificación con comparaciones sociales o retos de restricción (riesgo para la salud).

---

## 15. Criterios de aceptación globales

- El usuario puede registrar una comida escribiendo o dictando una frase con porción; si falta la porción, la app la pide; puede revisar y corregir antes de guardar.
- La comida queda en el día con su kcal, macros y fibra; el total diario (anillo + barras) y los promedios 7/14/30 días se actualizan.
- Con el país del perfil, platos con el mismo nombre se diferencian y se prioriza la versión del país.
- El objetivo (déficit/mantenimiento/volumen) calcula kcal, macros y fibra con límites seguros; las recomendaciones son coherentes con lo que falta y con las restricciones/alimentos evitados.
- La racha aumenta con días consecutivos con registro y no castiga por exceso/déficit; hay racha máxima y un recordatorio opcional.
- El plan de comidas respeta kcal/macros (±7 %), comidas por día, restricciones, alimentos evitados y país; se puede cambiar una comida, añadirla al diario, guardar el plan, usar recetas propias y generar la lista de la compra.
- Favoritos, recientes, comidas guardadas y alimentos propios funcionan y persisten; el código de barras añade productos de Open Food Facts.
- Backup JSON y exportación CSV incluyen nutrición; borrar todos los datos la elimina; las migraciones v17→v18 no pierden datos.
- Tests JVM de reglas y privacidad actualizada (README/PRIVACIDAD) con permiso de Internet explicado.
