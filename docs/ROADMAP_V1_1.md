# Treno — Hoja de ruta para la versión mejorada (v1.1 → v2.0)

> Estado de partida: **Treno 1.0.0** (commit `a2aacad`). App Android local-first, en español, con entrenamiento (planificación, sesión en vivo, progreso corporal) y **Nutrición completa** (diario por texto/voz, objetivo, racha, promedios, recetas, plan de comidas, comidas guardadas, lista de la compra, código de barras, CSV, resumen semanal y recordatorios).
>
> **Sprint S1 (F1-Nutrición) implementado en BD v25**: plan general siempre con todas las gastronomías; antojo por día elegible para cualquier día del plan (editable o reversible después), sin repetir el mismo plato dentro de un día; recetario de 110 recetas con variedad por gastronomía; confirmación al reemplazar un plan general; registrar día completo, registro rápido al tocar platos y deshacer.
>
> **Sprint S2 (F1-navegación) implementado**: Inicio renovado con tarjeta «Hoy», resumen compacto de nutrición, anillo de adherencia semanal/racha y secciones plegables; botón central Entrenar con bottom sheet (lo de hoy, libre, elegir rutina, continuar sesión activa); rutas completas para Plan y compras, Recetario y Recordatorios con atrás y deep links (`treno://nutricion/plan`, `/recetario`, `/compra`, `/recordatorios`); subpestañas en Nutrición (Diario · Plan · Recetario · Compra) y Progreso (Resumen · Fuerza · Cardio · Cuerpo · Historial); pulsación larga de pestañas con atajos, re-toque con scroll arriba y deslizamiento entre días/semanas.
>
> 
> **Antojo por comida (BD v27)**: en cada comida del plan (desayuno, almuerzo, merienda, cena…) el botón **Antojo** permite elegir una cocina o escribir «cena mexicana»; sustituye solo esa comida por un plato de esa gastronomía, ajusta la ración a las calorías de su franja (p. ej. 35 % en la cena con 3 comidas) y busca mantener el día en kcal ±7 % y macros ±15 %, sin repetir plato ese día y conservando el resto de comidas. Se guarda en `meal_plan_meals.cocina` con migración v26→v27 y backup JSON; «Cambiar» respeta el antojo de la comida.
>
> **Ampliación de biblioteca de ejercicios (v1.2)**: de 71 a **277 ejercicios** (Pecho 29, Espalda 34, Piernas 41, Hombros 30, Brazos 55, Core 30, Cuerpo completo 18, Cardio 18, Movilidad 22), con **17 de antebrazo**, **20 de tríceps** y **34 isométricos/planchas** registrados por tiempo (74 por tiempo y 203 por repeticiones). Incluye mancuernas, máquinas, poleas, barras, Smith, peso corporal, bandas, TRX y kettlebells. Las instalaciones existentes reciben los ejercicios nuevos automáticamente sin duplicar ni tocar los habituales del usuario.
>
> **Sprint S3 (F1-nutrición cotidiana) implementado en BD v26**: copiar una comida o un día completo del diario a otra fecha (con Deshacer), mover alimentos entre comidas desde «Editar porción», editar gramos sin borrar y volver a crear, objetivos de macros distintos para día de entrenamiento y de descanso (Perfil → Nutrición, con migración v25→v26 y backup), y tarjeta «Registro rápido» con Favoritos primero y «Lo de ayer» en el diario.
>
> Objetivo de esta hoja de ruta: ordenar la evolución para convertir Treno en una app más rápida, clara y útil a diario, **sin perder su ADN**: datos en el teléfono, sin cuentas, sin castigos, sin publicidad y con servicios externos solo cuando aportan (y siempre explicados).

---

## 1. Principios de producto

1. **Local primero**: todo funciona sin conexión salvo las búsquedas que el usuario inicia (Open Food Facts, USDA, YouTube).
2. **Sin culpa**: la racha informa, no castiga; los descansos y eventos no rompen nada; los mensajes son positivos y accionables.
3. **Menos toques para lo frecuente**: registrar una comida, iniciar un entrenamiento o guardar una serie debe estar a un toque cuando sea posible.
4. **Transparencia**: toda estimación (kcal, macros, 1RM, proyección, aproximados de internet) se muestra como orientativa y con su fuente.
5. **Accesible y consistente**: modo oscuro por defecto, contraste alto, textos escalables, navegación predecible y español en toda la app.
6. **Cambios seguros**: migraciones aditivas, backup JSON compatible, tests de reglas puras y verificación en emulador antes de cada release.

---

## 2. Mapa de evolución

| Fase | Nombre | Prioridad | Esfuerzo | Resultado principal |
|---|---|---|---|---|
| **F1** | Experiencia diaria y nutrición flexible | Alta | 2–3 semanas | Inicio renovado, navegación ordenada y plan de comidas con gastronomía/antojo, registro automático del día y registro rápido al tocar un plato |
| **F2** | Entrenamiento inteligente | Alta | 2–3 semanas | Rutinas propias, progresión sugerida, historial por ejercicio y sesión más flexible |
| **F3** | Progreso y nutrición avanzada | Media | 2–3 semanas | Curvas de tendencia, fotos de progreso, informe PDF, macros por tipo de día y compra conectada |
| **F4** | Hábitos, widgets y plataforma | Media | 2 semanas | Widgets/atajos, notificaciones accionables, backup cifrado opcional y tablet/foldable |
| **F5** | Exploratorio | Baja | Variable | IA/foto para comida, Wear OS, compartir resultados, sincronización opcional cifrada |

Cada fase debe terminar con: tests unitarios en verde, migración de BD probada (si la hay), backup/restore comprobado, build release + AAB firmado y prueba en emulador; al final de F1–F3, prueba en teléfono físico.

---

## 3. FASE F1 — Experiencia diaria y nutrición flexible

### 3.1 Nutrición: plan por gastronomía, plan existente y registro rápido (solicitado)

**Objetivo**: que el plan de comidas se adapte al antojo del día y que registrar lo planificado sea inmediato, sin perder el control de los planes ya guardados.

#### RF-NUT-01 · Elegir gastronomía o decir «hoy quiero comida mexicana»
- En **Plan y compras → Plan** el plan general de 1 o 7 días usa siempre todas las gastronomías. El enfoque en una cocina se hace con el bloque **Antojo por día** (para hoy o para cualquier día del plan):
  - `Todas` (comportamiento actual), `Colombiana`, `Mexicana`, `Española`, `Italiana`, `India`, `Peruana`, `Argentina`, `Griega`, `Francesa`, `Asiática`, `Mediterránea`, `Venezolana`, `Internacional`, `Propia`, `Básica`.
  - Se muestran solo las cocinas con recetas disponibles en el recetario (incluidas las recetas propias del usuario).
- Añadir un campo de texto libre con ejemplo: **«hoy quiero comida mexicana»**, **«antojo de pasta italiana»**, **«algo colombiano»** y fichas de cocina.
  - Función pura `detectarCocina(texto)` que reconoce palabras clave (mexicana, tacos, pozole, italiana, pasta, colombiana, arepa, española, paella, india, curry, peruana, ceviche, argentina, milanesa, griega, francesa, asiática, mediterránea, venezolana, etc.).
  - Si no reconoce ninguna cocina, muestra un aviso y las opciones disponibles; no genera un plan al azar.
- El **antojo aplica al día seleccionado del plan** (hoy o día 2, 3…):
  - Si no hay plan, crea un plan de hoy (1 día) con esa cocina.
  - Si ya hay un plan de 1 o 7 días, regenera **solo ese día** con recetas de la gastronomía elegida que cumplan restricciones, alergias y alimentos evitados, conservando el resto de días.
  - Se puede **cambiar o quitar** el antojo de cualquier día cuando el plan ya existe; «Todas» quita el antojo de ese día.
  - **Nunca se repite el mismo plato dentro de un mismo día**. El generador prioriza no repetir en el día, después variar entre días, y mantiene kcal ±7 % / macros ±15 %; si una cocina no tiene platos distintos suficientes compatibles, avisa y no genera (sin mezclar cocinas silenciosamente).
  - Los antojos por día se guardan en `meal_plans.antojosPorDia` (BD v25, p. ej. `2=Venezolana`) con compatibilidad para `meal_plans.cocina` del día 0.
  - El recetario se amplía a **110 recetas** con variedad por gastronomía (Venezolana, Italiana, India, Peruana, Argentina, Griega, Francesa, Asiática…).
- El mapa de antojos se conserva en **backup JSON**; los backups antiguos sin el campo se restauran sin antojos.

#### RF-NUT-02 · Si ya existe un plan, el usuario decide
- Si ya hay un plan guardado, **no se sustituye sin avisar**:
  - Se muestra la opción principal **«Usar este plan hoy»** y las acciones para crear otro plan.
  - Al pulsar generar/regenerar con otra cocina o antojo, aparece un diálogo: **«Ya tienes un plan guardado: ¿conservarlo o crear uno nuevo?»** con «Conservar actual» / «Crear plan nuevo».
  - «Conservar actual» mantiene el plan y sus comidas tal cual; «Crear plan nuevo» reemplaza el plan solo tras confirmar.
- **Registrar el día planificado automáticamente**:
  - Botón destacado **«Registrar todo el día en el diario de hoy»** (con el número de comidas: «Se añadirán 3 comidas a hoy»).
  - Añade de una vez todas las comidas del día seleccionado del plan al diario de hoy, con su tipo de comida, raciones y macros ya calculados; actualiza los totales del día, la racha y el resumen.
  - Funciona también si ya había comidas registradas hoy: se **suman** a la comida del mismo tipo sin borrar lo existente.
  - Feedback con cuántas comidas se añadieron y opción **Deshacer** durante unos segundos (elimina solo los ítems añadidos por esa acción).
- El plan sigue siendo editable después: cambiar una comida, añadir una comida suelta, regenerar o borrar.

#### RF-NUT-03 · Tocar un plato para registrarlo rápido
- **En el plan**: las tarjetas de comida son pulsables; al tocar el plato (foto/nombre) se añade con su ración al diario de **hoy** en su comida correspondiente (almuerzo, cena, desayuno…), sin pasar por otro diálogo.
  - La tarjeta muestra una pista clara: «Toca el plato para añadirlo a hoy» y un botón «＋ Añadir hoy» visible (además de «Cambiar» y «Ver receta»).
  - Si el plato ya se añadió hoy, se puede volver a añadir (ración doble) con el aviso correspondiente; «Deshacer» disponible.
- **Plato del día / recomendaciones con receta**: botón «＋ Añadir hoy» que añade 1 ración a la comida que corresponde por la hora actual, sin abrir la receta; tocar el resto de la tarjeta sigue abriendo la receta.
- **Recetario**: en el detalle se mantiene «Añadir al diario»; en la lista, opción rápida «＋ Hoy» para añadir 1 ración sin abrir el detalle.
- **Comidas guardadas**: «Registrar hoy» sigue siendo de un toque; mostrar también «Deshacer».
- Tras cualquier registro rápido: feedback inmediato, refresco de totales/racha/insights y actualización del botón/estado.

#### Criterios de aceptación de F1-Nutrición
- [x] El plan general de 7 días usa todas las gastronomías y el antojo se aplica al día seleccionado (no solo al día 0); se puede cambiar o quitar después y el resto de días permanece intacto.
- [x] Frase «hoy quiero comida mexicana» selecciona Mexicana y crea un plan de hoy (o cambia el día elegido); una frase sin cocina reconocible muestra aviso y no rompe el plan actual.
- [x] Ningún día del plan repite el mismo plato; la cocina venezolana tiene recetas suficientes y genera platos distintos en el día; si una cocina no tiene suficientes platos distintos se avisa.
- [x] Con un plan existente, cancelar el diálogo de reemplazo general conserva exactamente el plan anterior; confirmar crea el nuevo general con todas las cocinas.
- [x] «Registrar todo el día en el diario de hoy» añade todas las comidas del día seleccionado (p. ej. 3) a las comidas correspondientes y los totales del diario las reflejan; «Deshacer» revierte solo esa acción.
- [x] Tocar un plato del plan lo añade al diario de hoy con su ración y tipo de comida correctos; tocar «Cambiar» o «Ver receta» no dispara el registro rápido.
- [x] «＋ Añadir hoy» en Plato del día y en el recetario añade 1 ración a la comida por hora y refresca el diario.
- [x] Migraciones BD v23 → v24 → v25 (`meal_plans.cocina` y `antojosPorDia`) probadas sobre datos existentes; backup/restore conserva los antojos y los backups antiguos cargan igual.
- [x] Tests unitarios de `cocinaDeReceta`, `detectarCocina`, antojos por día, filtrado por cocina, plan venezolano sin repetir plato y planes mexicanos/colombianos; tests existentes siguen en verde.

### 3.2 Inicio «Hoy» y navegación
- **Inicio renovado**:
  - Tarjeta principal «Hoy» con próxima acción (Entrenar / Descansar), tiempo estimado y botón grande contextual.
  - Anillo/indicador de adherencia semanal y racha; resumen compacto de nutrición (kcal consumidas/objetivo) con acceso directo a registrar comida.
  - Menos tarjetas apiladas; el resto (próximo entreno, récords, actividad reciente) en secciones plegables.
- **Botón central Entrenar con bottom sheet**:
  - «Entrenar lo de hoy», «Entrenamiento libre», «Elegir rutina», «Continuar sesión activa» (si existe).
- **Pantallas completas en lugar de diálogos gigantes**:
  - `Plan y compras`, `Recetario` y `Recordatorios` pasan a rutas propias con botón atrás del sistema y deep links.
- **Subpestañas**:
  - Nutrición: `Diario · Plan · Recetario · Compra`.
  - Progreso: `Resumen · Fuerza · Cardio · Cuerpo · Historial`.
- Pulsar la pestaña activa hace scroll al inicio; pulsación larga muestra atajos.
- Deslizar entre días en el diario y el calendario semanal.

### 3.3 Visual, movimiento y accesibilidad
- Sistema de tokens de diseño (colores, radios, espaciados, tipografía) y revisión de contraste AA.
- Tema oscuro actual + opción **OLED negro puro** y acento configurable (verde actual, ámbar, azul).
- Animaciones suaves en anillos, barras y transiciones; respuesta háptica al registrar serie/comida.
- Gráficas con ejes, leyenda y tooltip; mini-gráficas de 7 días en Inicio y Progreso.
- Estados vacíos con mensajes breves y útiles; skeletons en cargas; iconografía coherente por pilar.

### 3.4 Nutrición cotidiana (rápido)
- Copiar una comida o un día completo del diario a otra fecha; mover alimentos entre comidas.
- Editar cantidad de un alimento sin borrar y volver a crearlo.
- Macros objetivo distintos para **día de entrenamiento / día de descanso**.
- «Lo de ayer» y favoritos primero en el registro rápido.

---

## 4. FASE F2 — Entrenamiento inteligente

### 4.1 Rutinas y planificación
- **Rutinas propias**: nombre, objetivo, día de la semana, ejercicios con series/reps/descanso objetivo; aplicar a un día, semana o como plantilla permanente.
- **Calendario semanal interactivo**: arrastrar o reasignar tipos de entreno; duplicar semana; aplicar plan estándar.
- **Periodización sencilla**: bloques (fuerza, volumen, definición, deload) con aviso suave al terminar.

### 4.2 Sesión en vivo
- **Progresión sugerida** junto al ejercicio: basada en última sesión (doble progresión: reps primero, luego peso) y RPE/RIR opcional.
- **Superseries y drop sets**: agrupar ejercicios en rondas; registrar ronda completa.
- **Descanso inteligente**: temporizador por ejercicio con sugerencia de +15 s si la serie fue exigente; aviso al terminar ya existente.
- **Más flexibilidad**: reordenar ejercicios, omitir uno sin penalización, añadir ejercicio durante la sesión y notas por serie/sesión.
- **Alternativas de ejercicio**: sugerir equivalentes por músculo y equipo disponible.

### 4.3 Historial y biblioteca
- Pantalla de **historial por ejercicio**: mejor serie, 1RM estimado, volumen, evolución y gráfica.
- Filtros de biblioteca por músculo/equipo y favoritos de ejercicios.
- Plantillas de sesión rápida guardadas.

---

## 5. FASE F3 — Progreso y nutrición avanzada

### 5.1 Cuerpo y progreso
- **Curvas de tendencia** de peso, medidas y composición con media móvil de 7 días y objetivo marcado.
- **Fotos de progreso** locales con comparador antes/después y recordatorio opcional mensual.
- **Logros e hitos** sin castigos: récords, constancia, volumen acumulado.
- **Informe semanal/mensual PDF** exportable con entrenamientos, minutos, volumen, racha y evolución.

### 5.2 Nutrición
- **Plan semanal con intercambios**: cambiar un plato por otro equivalente en kcal/macros y regenerar lista de compra.
- **Lista de la compra conectada al diario**: añadir lo que falta para cocinar los menús de la semana, agrupado por secciones del súper y con cantidades revisables.
- **Recetario**: búsqueda por nombre/ingrediente y filtros por cocina, tiempo y restricciones; favoritos de recetas.
- **Código de barras**: historial de escaneos, escaneo continuo y productos favoritos.
- **Hidratación y micronutrientes**: registro rápido de agua; mostrar sodio/azúcares cuando el alimento los traiga.
- **Resumen semanal unificado** de entrenamiento y nutrición.
- **Fotos/IA para analizar comida**: mantener como opcional experimental (sin servicios de pago obligatorios).

---

## 6. FASE F4 — Hábitos, widgets y plataforma

- **Widget de Inicio**: acciones «Entrenar hoy», racha y «Registrar comida».
- **Quick Settings / atajos del launcher**: registrar agua/comida o iniciar sesión.
- **Notificaciones accionables**: «Ya comí», «Entrenar luego», «Saltar descanso» sin abrir la app para acciones simples.
- **Informe compartible** de sesión o semana como imagen.
- **Backup cifrado opcional** con contraseña del usuario y export/import entre teléfonos.
- **Tablet y plegables**: diseño adaptable de dos columnas en Progreso y Nutrición.
- **Android moderno**: predictive back, edge-to-edge revisado, Material You opcional.

---

## 7. FASE F5 — Exploratorio

- Wear OS: iniciar sesión, cronómetro de descanso y registro rápido de agua/comida.
- Sincronización opcional cifrada entre dispositivos (solo si el usuario la activa).
- Social/compartir logros (opt-in, sin cuentas obligatorias).
- Foto/IA para estimar comida a partir de imagen (requiere evaluar coste/gratuidad y privacidad).

---

## 8. Orden de implementación recomendado (sprints)

| Sprint | Contenido | Entregable |
|---|---|---|
| **S1** | F1-Nutrición: selector de gastronomía/antojo, plan existente con confirmación, `antojosPorDia` en BD/backup, «Registrar todo el día» y registro rápido al tocar platos | Plan por día + registro rápido funcionando con tests y migración v25 (completado) |
| **S2** | F1 visual/navegación: Inicio «Hoy», bottom sheet de Entrenar, rutas completas y subpestañas | Navegación v1.1 y Home renovada (completado) |
| **S3** | F1 nutrición cotidiana: copiar comida/día, macros entreno/descanso, editar/mover alimentos | Diario más rápido y flexible (completado) |
| **S4–S5** | F2: rutinas propias, progresión sugerida, historial por ejercicio, superseries/RPE | Entrenamiento v1.2 |
| **S6–S7** | F3: tendencias, fotos de progreso, informe PDF, compra conectada, recetario con búsqueda | Progreso y nutrición avanzada |
| **S8** | F4: widgets, notificaciones accionables, backup cifrado, tablet | Plataforma y hábitos |

### Próximo paso concreto
S1, S2 y S3 completados. El siguiente bloque es **S4–S5 (F2 — Entrenamiento inteligente)**:
1. Rutinas propias y calendario semanal interactivo.
2. Progresión sugerida e historial por ejercicio.
3. Superseries, drop sets, RPE/RIR y sesión más flexible.
4. Tests + emulador + release.

---

## 9. Riesgos y decisiones abiertas

- **Cocinas con pocas recetas**: para 6 comidas/día o desayunos de algunas cocinas puede haber repeticiones; se avisará y se ofrecerá `Todas` u otra cocina. Alternativa futura: marcar recetas «aptas para cualquier cocina» (guarniciones/básicos) o ampliar recetario.
- **Duplicados al registrar rápido**: se permiten (p. ej. dos raciones) pero con feedback y «Deshacer»; no bloquear al usuario.
- **USDA / Open Food Facts**: mantener caché y avisos cuando el servicio no responda o se agote la cuota; no inventar datos.
- **Rendimiento del generador de planes**: el algoritmo actual tarda poco; si se amplía mucho el recetario, medir tiempo en gama media y limitar intentos.
- **Compatibilidad**: cada fase con migración aditiva y backup compatible hacia atrás.
