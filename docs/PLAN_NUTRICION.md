# Plan de desarrollo — Nutrición (Treno)

> Estado: **propuesta para aprobar** · Fecha: diciembre 2026 · Versión objetivo: Treno 1.1
>
> Objetivo: registrar comidas por **voz o texto**, calcular **calorías y macros** con porciones, tener **racha** y dar **recomendaciones y planes** según el objetivo (déficit, mantenimiento o volumen) y el **país** del usuario.

---

## 1. Resumen de la idea

La pestaña **Nutrición** (ya reservada en la barra inferior con su placeholder) se convierte en un diario de comidas asistido:

1. El usuario escribe o dicta lo que comió, **con cantidad/porción aproximada o exacta**: «dos buñuelos medianos con café con leche», «200 g de arroz, 150 g de pollo y ensalada», «una arepa con queso».
2. Treno interpreta la frase, busca el alimento **según el país del perfil** (para distinguir buñuelo colombiano de buñuelo mexicano, arepa, tortilla, empanada…), pide aclarar la porción si falta y muestra una **vista previa editable** antes de guardar.
3. Cada comida suma **kcal y macros** al día; el usuario ve su total frente a su objetivo.
4. Con su perfil (peso, altura, edad, sexo, entrenamiento, país) y su objetivo, Treno calcula su **gasto energético**, su **promedio de calorías consumidas** y genera **recomendaciones** y **planes de comida**.
5. Una **racha de nutrición** premia registrar días seguidos (sin castigar por comérmenos «mal» ni por no llegar a la meta).

**Cambio importante:** la app deja de ser 100 % offline para las búsquedas de alimentos. Se añadirá el permiso `INTERNET`, se pedirá solo el texto del alimento + país a la fuente de datos (sin datos personales) y se mantendrá caché local para que lo ya buscado funcione sin conexión. Hay que actualizar `README.md`, `docs/PRIVACIDAD.md` y la declaración de seguridad de Play cuando se implemente.

---

## 2. Decisiones de producto propuestas

| Tema | Propuesta |
|---|---|
| País | Campo obligatorio en Perfil antes de usar Nutrición: lista de países hispanohablantes + «Otro»; se preselecciona según la región del sistema si coincide. Código ISO (CO, MX, ES, AR, PE, CL, EC, VE, GT, CU, BO, DO, HN, PY, SV, NI, CR, PA, UY, PR, US…) |
| Fuente de datos | **Open Food Facts** (abierta, gratuita, sin API key, con productos y búsqueda en español y campo de país) + **tabla local curada** de alimentos y platos típicos por país + **caché local** de todo lo consultado. El usuario también puede crear alimentos propios. |
| Búsqueda | Proveedor detrás de una interfaz (`FoodDataSource`) para poder añadir después USDA / Edamam / Nutritionix / FatSecret sin tocar la UI; nunca incrustar API keys privadas en el APK. |
| Registro | Texto libre y voz (una frase por toque, sin reactivación automática). La app siempre pide/confirma la **porción** si no se dijo o es ambigua. |
| Unidades de porción | g, ml, unidad (pieza), taza, cucharada, cucharadita, porción; tabla de conversiones habituales por alimento/país (1 huevo ≈ 50 g, 1 arepa ≈ 80 g, 1 taza de arroz ≈ 200 g, 1 cda de aceite ≈ 14 g…). El usuario puede cambiar a gramos exactos. |
| Objetivos | Déficit, Mantenimiento, Volumen. El usuario elige ritmo (suave/moderado) y la app calcula kcal objetivo y macros; nunca propone déficits peligrosos. |
| Racha | Días consecutivos con **al menos 1 comida registrada** (por defecto; configurable). No depende de comer «poco» ni de alcanzar la meta. La racha de hoy no se rompe hasta que acaba el día. |
| Promedio | Media de kcal/día de los últimos 7/14/30 días (solo días con registro), mostrada frente al objetivo. |
| Recomendaciones | Basadas en objetivo, promedio, macros restantes del día, país, entrenamiento y alimentos favoritos/recientes. |
| Género y salud | Tono sin culpabilidad, sin incentivar restricciones extremas; avisos si el objetivo es demasiado agresivo; descargo médico visible. |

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
         Total ≈ 560 kcal · Prot 22 g · Carb 68 g · Grasa 22 g
         [Editar porciones] [Cambiar alimento] [Guardar]
```

### 3.2 Registrar comida por voz

1. El usuario pulsa el micro (en Nutrición o botón flotante del diario).
2. Dice una frase: «desayuné dos huevos revueltos con una arepa y café».
3. Si falta porción o hay ambigüedad, la tarjeta de vista previa lo pregunta y el usuario responde pulsando **otra vez** el micro (se mantiene la regla: una frase por toque) o escribiendo.
4. Se guarda con un toque en **Confirmar**.

### 3.3 Objetivo y recomendaciones

1. En Nutrición → Objetivo (o Perfil) el usuario indica: **perder grasa (déficit)**, **mantenerse** o **ganar músculo (volumen)**, y el ritmo.
2. Treno calcula:
   - **BMR** (Mifflin-St Jeor, ya existente en `ActivityRules`) y **GET** = BMR × factor de actividad (entrenamientos semanales + actividad diaria declarada).
   - **Objetivo diario de kcal** y **macros** (proteína, carbohidratos, grasa y fibra).
   - **Promedio real consumido** y diferencia con el objetivo.
3. Muestra recomendaciones concretas: «Te faltan 35 g de proteína hoy: 150 g de pollo o 1 taza de lentejas», «Llevas 4 días seguidos en déficit moderado», «Tu promedio semanal está 180 kcal por debajo del objetivo; ojo con bajar demasiado».
4. Puede generar un **plan de comidas** de 1 día o 7 días ajustado a kcal/macros, país, número de comidas y restricciones, con opción de añadir cada comida al diario.

---

## 4. Modelo de datos (BD v18)

Se añade a `ProfileEntity`:
- `pais: String?` (ISO-2; p. ej. `CO`)
- `objetivoNutricion: ObjetivoNutricion?` (`DEFICIT`, `MANTENIMIENTO`, `VOLUMEN`)
- `ritmoNutricion: Int?` (déficit/superávit diario en kcal; 0 en mantenimiento)
- `comidasPorDia: Int = 3` (2–6)
- `restriccionesNutricion: List<String>` (vegetariano, vegano, sin gluten, sin lactosa, alergias…)
- `actividadDiaria: NivelActividad?` (sedentario, ligero, moderado, alto)
- `nutricionOnboardingDone: Boolean = false`

Tablas nuevas:
- `food_items` (alimentos en caché/local): id, nombre, alias/nombre normalizado, pais, fuente (`LOCAL`/`OPEN_FOOD_FACTS`/`USUARIO`), codigoBarras, porcionBaseGramos, kcal100, prote100, carb100, grasa100, fibra100, azucares100, sodio100, unidadHabitual, gramosPorUnidad, imagenUrl, actualizadoMillis.
- `meal_entries` (comidas): id, fecha epochDay, horaMillis, tipoComida (`DESAYUNO`/`ALMUERZO`/`CENA`/`SNACK`), descripcion, origen (`TEXTO`/`VOZ`/`MANUAL`/`PLAN`), notas, createdAt.
- `meal_items` (alimentos de cada comida): id, mealId, foodId?, nombre, cantidad, unidad, gramos, kcal, proteG, carbG, grasG, fibraG, fuente, confianza.
- `food_favorites`: foodId, createdAt.
- `saved_meals` + `saved_meal_items`: combinaciones frecuentes («mi desayuno habitual») para registrar en un toque.
- `nutrition_plans` + `nutrition_plan_days` + `nutrition_plan_meals` (fase 4): plan generado, día, tipo de comida, descripción, kcal/macros y comida sugerida.
- `nutrition_log_sync`/`food_lookup_cache`: opcional si se quiere cola offline; el caché de `food_items` ya cubre lo consultado.

Backup JSON: incluir todas las tablas nuevas (schema 2 o extender schema 1 con secciones opcionales para no romper backups antiguos). CSV de nutrición: fecha, hora, tipo de comida, alimento, cantidad, unidad, gramos, kcal, proteína, carbohidratos, grasa, fuente. Borrar todos los datos también vacía nutrición.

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
1. Buscar en caché local / alimentos propios / favoritos / recientes.
2. Si no, consultar Open Food Facts con `country` del perfil y español; filtrar y puntuar por nombre, país y tipo de alimento.
3. Combos típicos (huevo, arroz, pollo, arepa, tortilla…) resueltos contra la **tabla local curada** para evitar datos erráticos de productos envasados.
4. Si hay dos platos con el mismo nombre en países distintos y el usuario está en otro país, mostrar opciones etiquetadas: «Buñuelo colombiano» / «Buñuelo mexicano» y recordar la elección como alias del usuario.

### 5.3 Cálculo de porciones
- `gramos = cantidad × gramosPorUnidad` (unidad/pieza/taza/cda) o gramos exactos si los indicó.
- `kcal = kcal100 × gramos / 100`; macros igual.
- Tabla de conversiones por país y alimento (p. ej. tamaño mediano de arepa ≈ 80 g, empanada ≈ 100 g, buñuelo colombiano ≈ 90 g, buñuelo mexicano ≈ 60 g).
- La vista previa siempre permite **editar gramos/cantidad**, **cambiar alimento** o **eliminarlo** antes de guardar.

---

## 6. Objetivo, promedios y recomendaciones

### 6.1 Cálculo del objetivo (reglas puras y testables)
- **BMR**: Mifflin-St Jeor (reutilizar `bmrMifflin`).
- **GET** = BMR × factor: sedentario 1,2 · ligero 1,375 · moderado 1,55 · alto 1,725 (+ ajuste si entrena 3–5 días según perfil).
- **Déficit**:
  - suave: −250 kcal/día (~0,25 kg/semana)
  - moderado: −500 kcal/día (~0,5 kg/semana)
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
  - Fibra orientativa: 25–30 g/día; agua opcional: 30–35 ml/kg.
- Todo se muestra como orientación, con descargo y sin lenguaje culpabilizante.

### 6.2 Promedio de consumo
- Media de kcal/día de los últimos 7, 14 y 30 días, contando solo días con al menos una comida registrada.
- Tarjeta «Promedio vs objetivo» con diferencia diaria y semanal; gráfica de kcal por día (barras) con la línea del objetivo.
- Proyección orientativa de cambio de peso según la diferencia media si se mantiene (p. ej. «−0,3 kg/semana»), coherente con el registro de peso en Progreso.

### 6.3 Recomendaciones
- **Diaria**: calorías y macros restantes → alimentos concretos del país del usuario/favoritos: «Te faltan 40 g de proteína y 300 kcal: 150 g de pollo con arroz o 1 taza de lentejas con huevo».
- **Semanal**: adherencia (días registrados, días dentro de ±10 % del objetivo), media consumida, racha, evolución de peso; avisos útiles sin juicio («estás comiendo muy por debajo del objetivo; si tienes mucha hambre, sube un poco las porciones»).
- **Según entrenamiento**: en días de fuerza/volumen, recordar proteína y comida alrededor del entreno; en descanso, mantener proteína.
- **Según país**: sugerencias de comidas típicas y económicas (arepa + huevo + fruta, tacos de pollo, lentejas con arroz, tortilla de patata, etc.).

---

## 7. Planes de comida y recetario (fase 4)

- **Generador de plan diario/semanal**:
  - Entradas: kcal/macros objetivo, comidas por día, país, restricciones (vegetariano/vegano/sin gluten/sin lactosa/alergias), alimentos favoritos y «no me gusta».
  - Salida: 1 día o 7 días de comidas (desayuno, almuerzo, cena, snacks) con porciones, kcal y macros; reparto razonable por comida (25/35/30/10 % aprox.), variedad (no repetir el mismo plato principal dos días seguidos) y tolerancia ±7 % en kcal/macros.
  - Cada comida se puede **cambiar/regenerar**, **añadir al diario** o guardar como plan.
- **Lista de la compra** agregada por categorías (proteínas, cereales, verduras, lácteos, etc.) a partir del plan semanal, con cantidades aproximadas.
- **Recetario**: recetas sencillas del país con ingredientes, preparación y macros por ración; el usuario puede crear recetas propias (ingredientes + número de raciones) y usarlas como alimento.
- **Mis comidas frecuentes**: guardar una combinación de alimentos («desayuno habitual») para registrarla en un toque.

---

## 8. Racha de nutrición

- **Definición**: días consecutivos con al menos 1 comida registrada (`meal_entries`), configurable a «mínimo N comidas» en ajustes (por defecto 1).
- **Cálculo** puro y testeable en `NutritionRules`:
  - hoy sin registro → no rompe la racha hasta que termine el día; se muestra «registra algo hoy para mantenerla»;
  - ayer sí/no; racha histórica máxima; días de la semana registrados.
- **Sin castigos**: no se rompe por pasarse o quedarse corto de calorías; opcionalmente una estadística separada de «días dentro del objetivo».
- En la cabecera de Nutrición: llama/icono de racha con número de días; en Inicio se puede añadir una mini-estadística de nutrición cuando el usuario la esté usando (opcional).
- Recordatorio opcional para registrar comidas (reutiliza el sistema de notificaciones de Perfil, desactivado por defecto).

---

## 9. Pantallas y navegación

### 9.1 Pestaña Nutrición (sustituye el placeholder)
- Cabecera: fecha (con flechas para ver días anteriores), racha y botón de objetivo.
- **Resumen del día**: anillo de kcal consumidas / objetivo, restante; barras de proteína, carbohidratos, grasa (y fibra); agua si se activa.
- **Barra de registro**: campo de texto «Describe tu comida…» + micrófono + botón escanear código de barras (fase 5) + «Mis alimentos».
- **Comidas del día** agrupadas por desayuno/almuerzo/cena/snack; cada una con sus alimentos, kcal, macros, origen (voz/texto) y acciones (editar, duplicar, borrar).
- **Tarjeta «Recomendaciones para ti»** y **«Tu promedio»** (7/14 días).
- Botón **«Plan de comidas»** (fase 4).
- Acceso a ajustes de nutrición: país, objetivo, ritmo, comidas por día, restricciones, racha mínima.

### 9.2 Vista previa / asistente de comida
- Se abre tras mandar texto o voz (o desde «Añadir comida»).
- Muestra: transcripción entendida, alimentos detectados con cantidad/gramos, pregunta de porción si falta, candidatos si hay ambigüedad (con país), total kcal/macros y acciones editar/cambiar/quitar/confirmar.
- Si la búsqueda online falla o no hay conexión: usar caché/local o permitir **crear alimento propio** con kcal/macros de la etiqueta.

### 9.3 Perfil
- Nueva sección **Nutrición**: país (obligatorio para usar la pestaña), objetivo, ritmo, comidas por día, restricciones/alergias, nivel de actividad diaria y recordatorio opcional.
- La pestaña Nutrición, si falta el país o el objetivo, muestra una tarjeta que lleva a completar esos datos.

### 9.4 Integración con Asistente/voz (opcional fase 5)
- Dentro de la app: botón de micro en Nutrición con el `VoiceController` actual (una frase por toque).
- Deep link `treno://nutricion?texto=...` y `OPEN_APP_FEATURE` con feature «registrar comida» para abrir Nutrición con el asistente listo; el reconocimiento de voz del Asistente puede pasar texto libre.

---

## 10. Fases de desarrollo (propuesta)

| Fase | Contenido | Entregable / aceptación | Estimación |
|---|---|---|---|
| **N0. Base y país** | País + ajustes de nutrición en Perfil (BD v18), lista de países, onboarding de nutrición (país/objetivo), esqueleto de pestaña, proveedor `FoodDataSource` con Open Food Facts + tabla local inicial (20–30 alimentos por país prioritario) + caché local | El usuario elige país y objetivo; se puede buscar «arepa» y ver resultados de su país | 1 semana |
| **N1. Diario y búsqueda** | Tablas de comidas/alimentos, alta manual/búsqueda de alimento, porciones y edición, resumen diario (kcal/macros), navegación por días, borrar/editar | Registrar un desayuno con búsqueda de alimentos y ver el total del día; persiste tras reiniciar | 1,5–2 semanas |
| **N2. Texto y voz** | Parser de lenguaje natural (cantidades/unidades/tipo de comida), preguntas de porción, desambiguación por país, vista previa, dictado por voz (una frase por toque), caché offline y «crear alimento propio» | «dos arepas con queso» y «200 g de arroz con pollo» se registran con porciones; si falta porción, la app pregunta; funciona sin conexión con lo ya cacheado | 1,5–2 semanas |
| **N3. Objetivo, racha y recomendaciones** | Objetivo déficit/mantenimiento/volumen, cálculo GET/macros con límites seguros, promedio 7/14/30 días, racha, tarjetas de recomendación diaria/semanal, gráfica de kcal vs objetivo | Cambiar objetivo actualiza kcal/macros; la racha sube con comidas registradas; recomendaciones coherentes con macros restantes | 1–1,5 semanas |
| **N4. Planes y recetario** | Generador de plan diario/semanal con restricciones y país, cambiar comida, añadir al diario, lista de la compra, recetas, comidas frecuentes | Generar un plan de 7 días que cumpla kcal/macros ±7 % y respete restricciones; añadir una comida del plan al diario | 1,5–2 semanas |
| **N5. Extras y pulido** | Código de barras (Open Food Facts), favoritos/recientes, exportación CSV de nutrición y backup JSON, recordatorios opcionales, resumen semanal de nutrición, integración con Asistente/deep links, tests, QA en emulador y release | 130+ tests OK; backup/restore incluye nutrición; APK release con migración v18 probada | 1–1,5 semanas |

Total orientativo: **8–10 semanas** de desarrollo por fases, entregando valor utilizable desde N1 y completo desde N3.

---

## 11. Reglas puras a testear (JVM)

- `parseMealText`: cantidades en dígitos/palabras, unidades, tamaño, tipo de comida, separación de alimentos, alimentos sin porción.
- `gramsFromPortion`: conversión por alimento/unidad/tamaño y tabla de medidas caseras por país.
- `mealNutrition`: suma de kcal/macros/fibra de una comida y del día; redondeo y márgenes.
- `nutritionTarget`: BMR, GET, déficit/volumen con suelos y techos, macros (proteína/grasa/carbohidratos) y fibra.
- `nutritionAverage`: promedios 7/14/30 días, días sin registro, diferencia frente a objetivo.
- `nutritionStreak`: días consecutivos, hoy pendiente, racha máxima, cambio de día.
- `recommendFoods`: macros restantes, alimentos del país permitidos por restricciones, priorización de favoritos/recientes.
- `generateMealPlan`: reparto por comida, tolerancia de kcal/macros, restricciones, variedad, sin ingredientes prohibidos.
- `foodRelevance`: puntuación de resultados por nombre, país y tipo; desambiguación.
- Backup/CSV de nutrición: ida y vuelta; compatibilidad con backups antiguos sin secciones de nutrición.

---

## 12. Riesgos y mitigaciones

| Riesgo | Mitigación |
|---|---|
| Datos nutricionales variables o incompletos en Open Food Facts | Tabla local curada para alimentos/platos básicos; mostrar fuente y permitir editar; redondeo conservador; priorizar productos verificados |
| Ambigüedad de platos regionales (buñuelo MX/CO, arepa, empanada) | País del perfil como filtro principal + etiquetas de país + desambiguación explícita + alias aprendidos por el usuario |
| Estimación de porciones imprecisa | Preguntar porción con opciones visuales (pequeño/mediano/grande) + gramos exactos + tazas/cdas; mostrar vista previa editable antes de guardar |
| Sin conexión | Caché local de alimentos + tabla local; permitir crear alimento propio; avisar cuando se usa una estimación local |
| Permiso de Internet y privacidad | Solo se envía texto del alimento + país a la API; sin datos de perfil; actualizar README/PRIVACIDAD y explicarlo en la app la primera vez |
| Conductas alimentarias de riesgo | Sin castigos por no cumplir; racha solo por registrar; límites mínimos de kcal; mensajes cuidados; descargo médico |
| API keys / costes | Empezar con Open Food Facts (sin key); si se añade otro proveedor, interfaz desacoplada y clave configurable por el usuario o backend propio (nunca en el repo) |
| Licencias de datos | Atribución a Open Food Facts (ODbL) en la app y en créditos |
| Mucho alcance para una sola tanda | Fases N0–N5 con entregables cerrados; N1–N3 ya es un producto útil y testeable |

---

## 13. Funcionalidades extra recomendadas (priorizadas)

**Recomendadas para incluir (alto valor, coste razonable):**
1. **Macros + fibra** además de kcal (proteína/carbohidratos/grasa): es lo que de verdad permite recomendaciones de déficit/volumen.
2. **Alimentos frecuentes, recientes y favoritos**, y **comidas guardadas** («mi desayuno habitual») para registrar en un toque.
3. **Crear alimentos propios** (leyendo la etiqueta) y **código de barras** con Open Food Facts.
4. **Gráfica de promedio** (7/14/30 días) y **proyección de peso** según el promedio, conectada con la evolución corporal de Progreso.
5. **Plan semanal + lista de la compra + recetario** con platos típicos del país.
6. **Restricciones y preferencias** (vegetariano, vegano, sin gluten, sin lactosa, alergias, «no me gusta»): imprescindibles para planes útiles.
7. **Exportar CSV de nutrición** e incluir todo en el backup JSON.
8. **Recordatorios opcionales** de comidas y **resumen semanal de nutrición** (reutiliza notificaciones existentes).

**Interesantes para después (fase 2 de nutrición):**
- Escaneo de **código de barras** con cámara (CameraX/ML Kit) y **foto del plato** estimada (requiere IA, fuera del MVP).
- **Agua** (objetivo y registro rápido).
- **Ayuno intermitente** (ventana horaria opcional).
- **Micronutrientes** (vitaminas/minerales) si la fuente los trae.
- **Comparador de productos** (mismo producto en distintas marcas).
- **Recetas propias** con ingredientes y cálculo por ración.
- **Integración con el plan de entrenamiento**: sugerencia de comidas alrededor de la sesión y ajuste de kcal en días de entreno/descanso.
- **Lista de la compra interactiva** con checkboxes y orden por pasillos.
- **Estadísticas**: adherencia, días dentro del objetivo, racha máxima, media por comida.
- **Comandos de voz/Asistente**: «Hey Google, abre registrar comida en Treno»; atajo de launcher «Registrar comida».
- **Modo compartido/exportación a profesional sanitario** (informe PDF/CSV).

**No recomendado para la primera versión:**
- Contar calorías por foto (coste/cómputo en nube, baja precisión).
- Base de datos mundial completa propia (mantenimiento imposible).
- Social/gamificación con comparaciones o retos de restricción (riesgo para la salud).

---

## 14. Criterios de aceptación globales

- El usuario puede registrarse una comida escribiendo o dictando una frase con porción; si falta la porción, la app la pide; puede revisar y corregir antes de guardar.
- La comida queda en el día con su kcal y macros; el total diario y los promedios se actualizan.
- Con el país del perfil, platos con el mismo nombre se diferencian y se prioriza la versión del país.
- El objetivo (déficit/mantenimiento/volumen) calcula kcal y macros con límites seguros y recomendaciones coherentes.
- La racha aumenta con días consecutivos con registro y no castiga por exceso/déficit.
- El plan de comidas respeta kcal/macros (±7 %), número de comidas, restricciones y país.
- Backup JSON y exportación CSV incluyen nutrición; borrar todos los datos la elimina; las migraciones v17→v18 no pierden datos.
- Tests JVM de reglas y privacidad actualizada (README/PRIVACIDAD).
