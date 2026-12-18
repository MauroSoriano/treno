# Plan de desarrollo — Treno (Android → iOS)

**Versión:** 0.2 · **Fecha:** 14 dic 2026
**Referencia visual:** app de fitness del teléfono de Jason en *GTA VI* (short de The Gametrix).
**Plataforma inicial:** Android. **Fase posterior:** iOS.
**Repositorio:** https://github.com/MauroSoriano/treno

---

## Decisiones aprobadas

| Tema | Decisión |
|---|---|
| Nombre | **Treno** |
| Unidades | El usuario elige **kg o lb**. Si un ejercicio solo tiene una unidad disponible, se **convierte** a la elegida |
| Idioma | **Solo español** |
| Nutrición | **Post-MVP**: registro por foto con análisis, por descripción escrita y recetario personalizado |
| Objetivo semanal | **4 días por defecto**, editable; los descansos no rompen la racha; se pueden registrar **eventos inesperados** |
| Datos | Todo **local**; backup del **código** en GitHub. Los datos del usuario se exportan manualmente |
| Cuenta en la nube | **No** en el MVP |

---

## 1. Visión y objetivo

### 1.1 Qué es

**Treno** es una app de entrenamiento personal con la estética oscura y los anillos de nivel de la referencia, pero pensada para uso real en el gimnasio: **planificar la semana, elegir ejercicios y máquinas, y registrar peso, series y repeticiones**.

### 1.2 Qué no es

- No es un juego ni tiene mecánicas de castigo.
- **No pierdes progreso** por no entrenar ni por saltarte una sesión.
- **No hay "ventana de entrenamiento" obligatoria**; como mucho, un recordatorio opcional.
- En el MVP no es una red social ni un entrenador con IA.

### 1.3 Usuario objetivo

Persona que va al gimnasio 3–5 días por semana, quiere seguir un plan propio y ver progreso real, y valora una app rápida, bonita y sin fricción.

### 1.4 Objetivos medibles del MVP

| Objetivo | Métrica |
|---|---|
| Registrar una serie | ≤ 3 toques / ≤ 10 s |
| Planificar una semana | ≤ 2 min |
| Activación | 3 sesiones registradas en la primera semana |
| Rendimiento | Arranque < 2 s; 60 fps en listas |
| Privacidad | 100 % offline, sin cuenta obligatoria |

---

## 2. Principios de producto

1. **Estética de videojuego, utilidad de gimnasio.** La referencia marca el tono; la prioridad es registrar rápido.
2. **Refuerzo positivo.** Niveles, XP y rachas solo suman. Nunca se resta progreso.
3. **Todo a 2 toques.** Registrar peso, reps y completar debe ser immediate.
4. **Offline-first.** Room como fuente de verdad; sin red para funcionar.
5. **Datos del usuario, del usuario.** Exportación siempre disponible; sin lock-in.

---

## 3. Sistema visual

### 3.1 Lectura de la referencia

- Fondo casi negro con tarjetas elevadas y bordes finos.
- Tres pilares con anillo de progreso: **Fuerza** (rosa/magenta), **Cardio** (turquesa) y **Enfoque** (violeta).
- Nivel tipo **2/4** y anillo que representa el avance al siguiente nivel.
- La tarjeta activa se resalta con un borde blanco.
- Tipografía grotesca, números grandes y etiquetas pequeñas en mayúsculas.
- Estado del personaje ("Hungry") y estadísticas corporales/nutrición.

### 3.2 Adaptación a uso real

| Referencia GTA VI | Nuestra app |
|---|---|
| Strength / Cardio / Focus | **Fuerza / Cardio / Enfoque** |
| Level 2/4 | **Nivel 2/4** según XP acumulada |
| Workout window | "Hoy · Pecho y tríceps" + recordatorio opcional, **sin penalización** |
| Hungry | Estado de readiness: **Listo / En racha / Recuperando** |
| Lose your gains | **Eliminado.** El progreso nunca baja |
| Estadísticas de nutrición | **Fase posterior**: foto, texto y recetario |
| Avatar de Jason | Avatar del usuario |

### 3.3 Paleta

| Token | Hex | Uso |
|---|---|---|
| `bg` | `#09090C` | Fondo |
| `surface` | `#121216` | Tarjetas |
| `surfaceRaised` | `#17171C` | Tarjetas activas / inputs |
| `border` | `rgba(255,255,255,.08)` | Bordes |
| `borderActive` | `rgba(255,255,255,.8)` | Tarjeta destacada |
| `text` | `#F3F0EA` | Texto principal |
| `textMuted` | `#8C8C96` | Texto secundario |
| `strength` | `#FFC3D6 → #EE5A8C` | Fuerza |
| `cardio` | `#BFFFF2 → #2AD5B6` | Cardio |
| `focus` | `#D8C9FF → #8F6BF2` | Enfoque |
| `amber` | `#F0B35A` | Avisos / readiness |
| `success` | `#4ADE80` | Progreso positivo |

Tema oscuro por defecto. Tema claro en el roadmap, no en el MVP.

### 3.4 Tipografía

- **Títulos y números:** Inter Tight o Space Grotesk, 600–800, tracking negativo.
- **Etiquetas:** 10–11 px, mayúsculas, tracking `0.12em`, color muted.
- **Números de series y pesos:** tabulares para que no bailen al editar.

### 3.5 Espaciado y radios

- Escala: 4 / 8 / 12 / 16 / 24 dp.
- Radios: 14 dp (chips), 18 dp (tarjetas), 999 (pills).
- Área táctil mínima: 48 dp.
- Contraste mínimo AA en texto y controles.

### 3.6 Componentes base (design system)

`LevelRing`, `PillarCard`, `StatusPill`, `DayChip`, `SessionRow`, `SetRow`, `WeightStepper`, `UnitToggle`, `RestTimer`, `VolumeBarChart`, `Sparkline`, `BottomNav`, `PrimaryButton`, `EmptyState`.

Todos se construyen en la Fase 0 y se documentan en una pantalla **Galería de componentes**.

---

## 4. Funcionalidades del MVP

### Prioridad (MoSCoW)

| Prioridad | Funciones |
|---|---|
| **Must** | Onboarding/perfil, inicio, planificador semanal, tipos de entrenamiento, biblioteca de ejercicios/equipos, plantillas, sesión en vivo con series, historial, progreso, ajustes/unidades, backup |
| **Should** | Niveles/XP y anillos, métricas corporales, recordatorios, PRs, racha, eventos |
| **Could** | Fotos de progreso, calculadora de discos, Health Connect, widgets |
| **Won't (MVP)** | Nutrición (foto, texto, recetario), cuentas en la nube, social, IA, iOS |

### 4.1 Onboarding y perfil

- **Onboarding guiado en 3 pasos** para instalaciones nuevas (pantalla completa oscura con barra de progreso y “PASO X DE 3”):
  1. **Nombre** (opcional; vacío → «Atleta») con pinceladas de qué hace Treno.
  2. **Objetivo semanal** 1–7 (por defecto 4) con botones −/+, número grande y selector 1–7; referencia OMS (2 días de fuerza, 150 min de cardio).
  3. **Unidades** kg / lb en tarjetas seleccionables, explicando la conversión automática.
  - Botones Atrás/Continuar/Empezar; al terminar guarda nombre, objetivo, unidad y `onboardingDone = true` y entra en Inicio.
- Las instalaciones que ya estaban en uso se marcan como completadas en la migración v10→v11 (`UPDATE profile SET onboardingDone = 1`), así no se interrumpe a quien ya usaba la app.
- Resto de datos del perfil editables después en Perfil: nombre, unidad, objetivo semanal, recordatorios, datos corporales y backup.
- **Aceptación:** onboarding < 90 s; cambiar unidades actualiza toda la app; los datos persisten tras reiniciar.

### 4.2 Inicio (dashboard)

- Saludo según la hora, estado (Listo / En racha) y avatar.
- Tres tarjetas de pilar **con datos reales**: anillo, nivel y XP se animan al cambiar. Al tocar una tarjeta se abre una **guía del pilar**: cuánta XP falta para el siguiente nivel, reglas de XP, qué tipos de entrenamiento entran (con ejemplos de la biblioteca) y recomendaciones concretas (con ejercicios) para añadirlos a las rutinas.
- Tarjeta del entrenamiento de hoy con acción para empezar/continuar.
- Racha semanal real, sesiones completadas / objetivo y **nivel de fuerza promedio** de la semana: media del 1RM estimado (Epley) de la mejor serie de cada ejercicio de fuerza hecho esta semana (excluye ejercicios por tiempo, sin peso o con más de 12 reps), siempre en la unidad de la cuenta.
- **Próximo entrenamiento** calculado del plan de los próximos 7 días y **sesiones recientes** limitadas a hoy y ayer, con fecha en cada una y "Ver sesión" → detalle con ejercicios, pesos, reps/minutos, volumen y notas.
- **Objetivo semanal** configurable y próximo entrenamiento.
- **Aceptación:** al terminar una sesión, el inicio se actualiza sin recargar.

### 4.3 Pilares, XP y niveles

- **Fuerza:** XP por serie de trabajo completada: 10 base + 1 por cada 10 kg (hasta +10) + 1 por repetición (hasta +12) → 10–32 XP/serie (series de calentamiento no cuentan).
- **Cardio:** 5 XP por minuto registrado.
- **Enfoque:** 8 XP por minuto de movilidad; core suma 10–22 XP por serie.
- Solo cuentan sesiones terminadas; series incompletas o de calentamiento no dan XP.
- Anillo = progreso dentro del nivel actual; umbrales acumulados 0 / 1.500 / 4.000 / 9.000 XP (nivel 1–4, extensible). Una sesión típica ronda 250–450 XP de fuerza y cada pilar solo suma con sus propios entrenamientos: el nivel 2 exige 4–6 sesiones sólidas, semanas de entrenamiento.
- Sin decay: editar o borrar una sesión recalcula, pero nunca "castiga".
- **Aceptación:** fórmulas cubiertas por tests; niveles correctos tras editar/borrar sesiones.

### 4.4 Calendario semanal

- Vista de semana lunes–domingo, navegación entre semanas.
- Asignar a cada día: tipo de entrenamiento, plantilla o descanso.
- **Eventos inesperados** con rango de fechas y motivo; protegen la racha y no cuentan como sesión.
- Objetivo semanal configurable (**4 por defecto**).
- "Hoy" resaltado; copiar semana anterior; duplicar día.
- **Aceptación:** planificar una semana en < 2 min; descansos y eventos no rompen la racha; los cambios se reflejan en Inicio.

### 4.5 Tipos de entrenamiento

Tipos por defecto: **Pecho, Espalda, Piernas, Hombros, Brazos, Core, Cuerpo completo, Cardio, Movilidad**. Cada uno con color e icono.

Un día de entrenamiento = tipo + lista ordenada de ejercicios.

### 4.6 Biblioteca de ejercicios y equipamiento

- Campos: nombre, grupo muscular, músculos secundarios, equipo/máquina, **unidades de peso disponibles (kg, lb o ambas)**, notas, imagen (opcional).
- Equipos: barra, mancuernas, máquina, polea, Smith, prensa, peso corporal, kettlebell, banda, cinta, bici, remo, elíptica, TRX.
- Seed inicial de **60–100 ejercicios**; el usuario puede crear los suyos.
- Buscar y filtrar por tipo y equipo.
- **Aceptación:** crear un ejercicio en < 15 s; búsqueda y filtros funcionan offline.

### 4.7 Plantillas de entrenamiento

- Nombre, tipo y lista ordenada de ejercicios con objetivo de series, reps y descanso.
- Empezar sesión desde plantilla; la sesión guarda una **copia** para que editar la plantilla no altere el historial.
- Al pulsar "Empezar entrenamiento" se elige entre **plantilla recomendada** o **ejercicios personalizados**.
- La plantilla recomendada usa los ejercicios habituales de los tipos del día y sugiere **hasta 6 ejercicios** (sesión estándar de 1–2 h), en el orden de los tipos del día. No es un límite: durante la sesión el usuario puede añadir todos los ejercicios que necesite.
- En personalizados se puede guardar la selección como **plantilla del día de la semana** (p. ej. todos los jueves): se propone en futuras sesiones de ese día hasta quitarla.
- **Aceptación:** iniciar desde plantilla precarga ejercicios y objetivos.

### 4.8 Sesión en vivo y registro de series

- Iniciar desde el plan o "entrenamiento rápido".
- Lista de ejercicios; cada serie: **peso, unidad, reps, completada, RIR opcional**.
- **Tipo de registro por ejercicio** (`tipoRegistro`, BD v13): cada ejercicio de la biblioteca decide cómo se registra en la sesión en vivo, no solo por su tipo de entrenamiento:
  - **Por repeticiones** (peso + reps): fuerza, core por reps, cuerpo completo y ejercicios propios que se registren así.
  - **Por tiempo** (minutos, sin campo de peso): todo **Cardio** (cinta de correr, bici estática, remoergómetro, elíptica, escaladora, saltar la cuerda), toda **Movilidad** (estiramientos, flow de yoga, foam roll…) y los isométricos de core **Plancha** y **Plancha lateral**.
  - Al crear un ejercicio propio se elige “Tipo de registro en la sesión” (se propone por tiempo para Cardio/Movilidad y por repeticiones para el resto, y se puede cambiar). Los ejercicios ya existentes se migraron a v13 con esta clasificación y la ficha del ejercicio muestra su registro.
- **Cardio por tiempo e intensidad**: los ejercicios de cardio por tiempo (cinta, bici, elíptica, remo, escaladora, cuerda…) muestran un selector de **intensidad** (Suave · Moderada · Intensa) junto al campo de minutos. Cada ✓ registra un **tramo** con su duración e intensidad, limpia los minutos y permite registrar otro tiempo con otra intensidad; los tramos se listan como “5 min · Moderada”, “3 min · Intensa”… y la intensidad se conserva al editar la serie.
- **Cronómetro para resistencia/movilidad** (único modo de registro): los ejercicios por tiempo que no son cardio (Plancha, Plancha lateral, movilidad…) usan un **cronómetro** con Iniciar/Pausar/Reanudar/Reiniciar y **Detener**; al detenerlo se registra la serie con el tiempo medido en segundos (se muestra como “1:35 min” o “45 s”) y la duración exacta se guarda en `duracionSegundos` (BD v14). Ya no se escriben minutos a mano para estos ejercicios (su nota pasa a “Se mide con el cronómetro.”, BD v15); el diálogo de editar una serie permite corregir min/seg si hace falta.
- **Selector de unidad al registrar peso**: en los ejercicios con peso, junto al campo de peso hay un selector compacto **kg / lb** para escribir esa serie en la unidad que use la máquina (por defecto la de la cuenta). Se guarda el peso canónico en kg (`unidadOriginal` conserva la unidad elegida) y en la sesión, resumen, estadísticas, récords, historial y detalle de sesión siempre se muestra convertido a la unidad de la cuenta. El diálogo de editar serie también permite cambiar la unidad.
- **Finalizar sesión**: en vez de notas, el resumen pregunta **¿Completaste la sesión?** (Completada / Incompleta). Si se marca **Incompleta** se pide obligatoriamente el **motivo** (falta de tiempo, molestia, fatiga…) y se avisa de que la actividad física hecha (series, XP, calorías, racha) se registra igualmente. También permite valorar **cómo te sentiste** en una escala de 5, ordenada de peor a mejor de izquierda a derecha: **Fatal, Mal, Medio, Bien, Excelente** (opcional), que se guarda con la sesión y se usa para recomendaciones en Progreso. El historial y la ficha de sesión muestran “Incompleta · motivo” y “Se sintió: …”.
- **Descanso ascendente**: tras registrar una serie, el descanso empieza en **00:00 y cuenta hacia arriba** hasta el objetivo del ejercicio (`Descanso 00:35 / 01:30`); al alcanzarlo se avisa (“Descanso completo”). Si se **pasa** del objetivo, la barra se marca en **rojo** (“Descanso excedido · 02:24 (+00:54)”) y sigue así **hasta que se registra la siguiente serie o se pulsa Terminar**; registrar la siguiente serie cierra el descanso, anota los segundos de más en la serie anterior (`descansoExcedidoSegundos`) y arranca un descanso nuevo desde 0, y pulsar **Terminar** cierra el descanso sin registrar serie (también anota el exceso si lo había). “+15 s” amplía el objetivo; la voz «saltar descanso» hace lo mismo que Terminar. Los segundos de exceso se ven como etiqueta roja “DESC. +01:07” en la serie (en vivo y en la ficha) y entran en las estadísticas de Progreso (**Descanso entre series**: exceso de la semana, total histórico y aviso “Afecta a tu progreso” cuando hay excesos).
- **Notificación de sesión en curso**: al iniciar un entrenamiento se muestra una notificación persistente y silenciosa “Entrenando · <tipos>” con **cronómetro del sistema** (tiempo transcurrido) y botón **Finalizar** (abre el resumen). Si la sesión supera tu **tiempo promedio** (media de sesiones terminadas; 90 min por defecto sin historial, mínimo 10), la notificación se pone en rojo y se envía un **aviso “¿Sigues entrenando?”** con el tiempo acumulado y el promedio (se repite como máximo cada hora mientras siga abierta), además de un banner rojo en la sesión, para evitar olvidar finalizar y registrar horas de más. La notificación se actualiza cada minuto y desaparece al finalizar o descartar la sesión. Se pide permiso de notificaciones (Android 13+) al iniciar la primera sesión.
- Añadir/quitar/reordenar series; marcar calentamiento.
- Temporizador de descanso por ejercicio (60–180 s), con +15 s y saltar.
- Notas por ejercicio y por sesión.
- Estado sobrevive si se cierra la app; se puede reanudar.
- **Comandos de voz** (español, `SpeechRecognizer` del sistema, permiso `RECORD_AUDIO`, `es-ES`):
  - En Entrenar sin sesión: tarjeta **“Iniciar con la voz”** → «empezar entrenamiento» (tipos de hoy) o «empezar entrenamiento piernas / pecho y brazos / cuerpo completo / cardio / movilidad…» inicia la plantilla recomendada.
  - En la sesión en vivo: botón flotante de micrófono. **Cada toque escucha una sola frase** y el micrófono se apaga al recibir el resultado o un error; **no se reactiva solo** hasta que el usuario vuelve a pulsarlo. Se muestra “Escuchando…”, el último mensaje/acción y el ejercicio activo se resalta con “ACTIVO POR VOZ” (la lista se desplaza hasta él). Para varias órdenes seguidas se pulse el micro otra vez o se dice una frase combinada.
  - Comandos: **peso** («peso 60», «sesenta kilos», «peso 62,5», «sin peso»/«peso corporal»), **repeticiones/minutos** («diez repeticiones», «reps 12», «veinte minutos»), frases combinadas («sesenta kilos diez repeticiones serie terminada»), **serie terminada / registrar serie / siguiente serie** (registra e inicia descanso), **saltar descanso**, **más descanso** (+15 s), **descanso 2 minutos / descanso 120**, **siguiente ejercicio / anterior / ejercicio 3**, **añadir ejercicio press banca** (busca en la biblioteca), **cómo voy** (resumen hablado en pantalla), **ayuda** y **finalizar entrenamiento** (abre el resumen para confirmar).
  - Números en dígitos o palabras (0–999, decimales con «coma»/«punto»); el peso sin unidad usa la unidad del perfil y «kilos»/«libras» se respetan y convierten a kg.
  - Depende del reconocedor de voz del dispositivo (Google/offline si hay paquete de idioma); si no está disponible o se deniega el permiso se avisa en pantalla.
- **Integración con el Asistente de Google / App Actions** (sin pulsar el micro de la app):
  - `res/xml/shortcuts.xml` declarado con `<meta-data android:name="android.app.shortcuts">` en `MainActivity`: capacidades `actions.intent.START_EXERCISE` (parámetro `exercise.name` → extra `exerciseType`) y `actions.intent.OPEN_APP_FEATURE` (parámetro `feature` → extra `feature`), más atajo estático “Entrenamiento de hoy” binder a `START_EXERCISE` con sinónimos (`@array/workout_synonyms`): entrenamiento, entrenamiento de hoy, mi entrenamiento, sesión de hoy, entrenar, rutina, entrenamiento de piernas/pecho/…, cardio, movilidad.
  - Deep link público `treno://entrenar/hoy` (y `treno://entrenar?tipo=piernas`, `https://treno.app/entrenar...`) con `MainActivity` en `singleTop`; atajo del launcher al mantener pulsado el icono de Treno.
  - `MainActivity` interpreta el `Intent` (`parseAssistantStart`) y, con el perfil listo, abre Entrenar y **arranca la sesión recomendada** de hoy (o del tipo pedido: «cardio», «piernas», «cuerpo completo»…); si el día es descanso o no hay plan solo abre Entrenar. `OPEN_APP_FEATURE` con funciones que no son entrenar (p. ej. «perfil») no inicia sesión. Si hay sesión activa, la reanuda sin duplicar.
  - **Órdenes de la sesión en vivo por el Asistente** (sin pulsar el micro de la app): se exponen por `actions.intent.OPEN_APP_FEATURE` (funciona en español; los *custom intents* de Google solo soportan en-US) con `feature` = la orden, por deep link `treno://entrenar?comando=...` o extra `comando`/`command`/`texto`. Frases naturales tipo «Hey Google, abre serie terminada en Treno», «abre saltar descanso en Treno», «abre siguiente ejercicio en Treno», «abre cómo voy en Treno», «abre peso 60 en Treno», «abre diez repeticiones en Treno», «abre finalizar entrenamiento en Treno». En `shortcuts.xml` hay inventario (atajos `enabled=false` ligados a `OPEN_APP_FEATURE`) con sinónimos para serie terminada, saltar/más descanso, siguiente/anterior ejercicio, estado, finalizar y ayuda.
  - La app ejecuta la orden con el mismo intérprete y la misma lógica que el micrófono interno (`manejarVoz`): actualiza los campos de peso/reps, registra la serie e inicia descanso, salta/amplía/fija descanso, cambia de ejercicio, añade ejercicio, consulta estado o abre el resumen de finalizar, mostrando la confirmación en la burbuja. Si la orden llega estando en otra pestaña con sesión activa, Treno navega a Entrenar y la aplica; si no hay sesión activa solo abre Entrenar sin crear nada.
  - **Requisito del Asistente:** Google Assistant aprende las App Actions al registrar la app (Play Console / testing interno). En un APK instalado al margen (sideload) el atajo del launcher y el deep link funcionan siempre; que “Hey Google…” active la capacidad depende de que el Asistente tenga registrada la app (p. ej. vía testing interno de Play Console). Comprobable por ADB: `adb shell am start -a android.intent.action.VIEW -d "treno://entrenar/hoy" com.treno.app`, `adb shell "am start -n com.treno.app/.MainActivity -a android.intent.action.VIEW --es feature 'serie terminada'"` o `-e exerciseType "entrenamiento de hoy"`.
- **Aceptación:** registrar una serie en ≤ 3 toques; timer exacto; reanudar sin perder datos.

### 4.9 Historial y progreso

- Pantalla **Progreso** real: resumen (sesiones totales, **tiempo medio activo por sesión**, racha), **actividad semanal** de las últimas 8 semanas en **calorías activas estimadas** (barras por semana, tocables para ver el detalle: kcal, minutos y sesiones), **recomendación semanal** frente a la referencia OMS, **tu perfil corporal**, **récords por ejercicio** (se muestran 4 y un botón despliega el resto) e **historial completo de sesiones** con ficha de detalle.
- **Calorías activas:** `(MET − 1) × peso_kg × horas` con la duración real de la sesión y un MET aproximado por tipo (fuerza 5,0; cuerpo completo 6,0; core 3,8; cardio 8,0; movilidad 2,8; mixto = media). Sin peso en el perfil se usa 70 kg de referencia y se avisa.
- **Recomendación semanal** (semana seleccionada, por defecto la actual): Fuerza ≥ 2 días distintos/semana, Cardio ≥ 150 min/semana (OMS) y Enfoque ≥ 20 min (orientativo: movilidad/core).
- **Resumen semanal**: tarjeta con sesiones completadas frente al objetivo (barra y aviso “¡Objetivo cumplido!” o “Faltan N sesiones”, sin culpabilizar), minutos, kcal activas, días de fuerza y racha; además se puede activar una **notificación los domingos a las 20:00** con sesiones/minutos/kcal y estado del objetivo.
- **Perfil corporal** (opcional, editable en Perfil): peso, altura, edad, sexo, % de grasa, masa muscular y medidas (cuello, cintura, cadera, pecho y brazo en cm). Calcula IMC con categoría y **gasto diario estimado** de mantenimiento (Mifflin-St Jeor × factor de actividad según los días activos de la semana).
- **Foto de perfil**: en Perfil se puede elegir una imagen de la galería (se recorta en círculo y se guarda reescalada en el almacenamiento privado de la app, `files/avatar_perfil.jpg`), cambiarla o quitarla; el avatar de Inicio la muestra. Se borra al usar “Borrar todos los datos”.
- **Grasa y músculo automáticos en tarjeta viva**: el formulario de Datos corporales ya no pide grasa ni músculo; solo peso, altura, edad, sexo y medidas (cuello, cintura, cadera, pecho, brazo). Una tarjeta «Grasa y músculo» calcula y actualiza en vivo el % de grasa (US Navy con cintura, cuello y altura; cadera también en mujeres; o Deurenberg con IMC, edad y sexo si faltan medidas) y la masa muscular (masa libre de grasa × 0,52) al cambiar cualquier campo.
- **Edición manual en popup**: botón «Editar grasa y músculo a mano» abre un diálogo para fijar uno o ambos valores; se guardan con `composicionManual = true` (BD v12), se muestran con la etiqueta “Ajustado a mano” y se conservan al guardar medidas. “Volver a estimar” limpia la marca y recalcula con las fórmulas.
- **Evolución corporal**: cada guardado de datos corporales registra/actualiza la medición de hoy en `body_entries`; en Progreso se muestran chips por métrica (peso, grasa, músculo, cintura, pecho, brazo, cadera, cuello), gráfica de líneas con último valor y cambio desde la primera medición, y la lista de mediciones (seis por defecto, con “Ver todas las mediciones” / “Ver menos”). Cada medición se puede **editar o eliminar** desde su propia ficha (no altera el perfil actual).
- Por ejercicio: mejor serie (peso × reps), **1RM estimado** (Epley, reps ≤ 12), nº de sesiones, última vez y récord de duración en los ejercicios por tiempo (cardio, movilidad, planchas…), comparado y mostrado con segundos exactos cuando existen (“1:35 min”); al tocarlo se abre su historial sesión a sesión. Los pesos se muestran siempre en la unidad de la cuenta.
- **Sesiones pasadas editables**: en la ficha de una sesión terminada (desde Inicio, Progreso o Entrenar) se puede tocar una serie para corregir peso, reps/minutos o calentamiento, eliminarla o **borrar la sesión completa** con confirmación. La XP, los récords, el volumen y la racha se recalculan solos.
- **Volumen por grupo muscular**: barras horizontales por tipo de entrenamiento con el volumen acumulado y nº de series de trabajo de todas las sesiones terminadas (sin calentamientos).
- **Series y reps por sesión**: gráfica de barras de las últimas 10 sesiones terminadas con series de trabajo y reps totales, destacando la última; muestra la última sesión y la media por sesión.
- **Aviso de nuevo récord (PR)**: al finalizar una sesión se comparan las series de trabajo con las sesiones terminadas anteriores; si se supera el mejor peso de un ejercicio (o la duración en los ejercicios por tiempo, con segundos exactos) se envía una notificación local «¡Nuevo récord en Treno!» con hasta 3 récords. La primera vez que se hace un ejercicio no se considera nuevo récord.
- Solo cuentan sesiones terminadas y series de trabajo (calentamientos fuera). Las sesiones terminadas como **incompletas** cuentan igual para actividad, XP, racha y estadísticas (solo se marcan como incompletas con su motivo).
- **Descanso entre series**: sección en Progreso con el tiempo de descanso excedido de la semana y el total histórico, nº de descansos excedidos y aviso explícito “Afecta a tu progreso” si hay excesos (alarga la sesión y reduce la densidad). El detalle de sesión muestra el exceso total y cada serie lleva su etiqueta “DESC. +mm:ss”.
- **Cómo te sentiste**: tarjeta en Progreso con la última sesión valorada (Excelente/Bien/Medio/Mal/Fatal) y una recomendación adaptada (subir cargas, mantener, ajustar, bajar intensidad o descansar).
- **Aceptación:** gráficos con 1 año de datos en < 1 s; datos coherentes tras editar.

### 4.10 Métricas corporales

- **Implementado:** nombre visible editable en Perfil; datos corporales opcionales (peso, altura, edad, sexo, grasa %, masa muscular y medidas de cuello, cintura, cadera, pecho y brazo) en `profile`; estimación automática de grasa y masa muscular; historial diario en `body_entries` con gráficas de evolución por métrica en Progreso; IMC, gasto diario y calorías en Progreso.
- Pendiente: registro guiado de medidas con recordatorio y comparación con fotos de progreso.
- Health Connect (peso/pasos) en fase posterior.
- **Aceptación:** entrada manual en < 10 s; gráfico coherente tras editar.

**Nutrición (post-MVP, fuera del MVP):**

- Registro por **foto** con análisis de alimentos y estimación de calorías.
- Registro por **descripción escrita** ("arroz con pollo y ensalada").
- **Recetario personalizado**: ingredientes, porciones y calorías por receta; la app usa las recetas del usuario para calcular.
- Balance calórico y macros; objetivo según TDEE.
- Requiere cámara, backend/IA y permisos; se planifica para la versión 1.1.

### 4.11 Recordatorios

- **Recordatorio diario opcional** a la hora elegida (sección Recordatorios en Perfil): interruptor, hora y minutos; pide permiso de notificaciones en Android 13+; usa `AlarmManager` (exacto si el sistema lo permite, si no `setAndAllowWhileIdle`) y un `BroadcastReceiver` que notifica y reprograma el día siguiente; un `BootReceiver` lo reprograma tras reiniciar. La configuración se guarda en `profile` y en preferencias para los receptores.
- **Aviso de fin de descanso** dentro de la sesión en vivo (interruptor propio, activado por defecto): suena, vibra y muestra una notificación local “Descanso terminado · Ya puedes seguir con «…»”. Solo se dispara cuando el contador llega a cero estando en la app, no al reabrir una sesión con el descanso ya vencido.
- **Resumen semanal** (interruptor en Perfil, por defecto desactivado): notificación los **domingos a las 20:00** con sesiones/objetivo, minutos y kcal de la semana, calculada desde la base de datos en el receptor; se reprograma cada semana y tras reiniciar.
- **Aceptación:** respeta No Molestar; se reprograma tras reinicio; flujo de permisos Android 13+.

### 4.12 Ajustes, unidades y backup

- kg/lb, objetivo semanal, nombre visible, datos corporales, recordatorios, idioma español.
- **Exportar backup (JSON)**: copia íntegra de todas las tablas (perfil, ejercicios, habituales, plantillas por día, plan semanal, plan estándar, eventos y resoluciones, sesiones, ejercicios de sesión y series) mediante el selector de archivos del sistema. **Importar backup (JSON)**: valida la cabecera (`app: treno`, `schema: 1`), sustituye los datos conservando ids y avisa del resultado.
- **Exportar historial (CSV)**: una fila por serie con fecha, hora, tipos, ejercicio, equipo, serie, peso kg, unidad, reps/minutos y marcas de calentamiento/completada.
- **Copia local automática diaria** (una al día en el almacenamiento interno, se conservan 7) con botón “Restaurar última copia local” en Perfil.
- **Borrar todos los datos** con confirmación: vacía todas las tablas y copias locales, deja la app como recién instalada (catálogo base y perfil por defecto) y cancela recordatorios.
- **Aceptación:** backup restaurado íntegro; exportación legible.

### 4.13 Fuera del MVP

Nutrición (foto, texto y recetario), cuentas y sincronización en la nube, social, planes con IA, base de datos de alimentos con código de barras, apps nativas para wearables, widgets, tema claro, iOS.

---

## 5. Reglas de negocio

### 5.1 Unidades

- El usuario elige **kg o lb** en ajustes (unidad de la cuenta: se usa para mostrar todos los pesos en Inicio, Progreso, récords, historial y detalle de sesión).
- Al registrar una serie con peso se puede elegir **kg o lb** solo para ese registro con el selector junto al campo de peso (por ejemplo, una máquina en libras aunque la cuenta esté en kg); se guarda en kg canónicos y se muestra en la unidad de la cuenta.
- Se guarda siempre el **peso canónico en kg** (Double), con `unidadOriginal` para saber en qué unidad se escribió.
- Cada ejercicio declara sus **unidades disponibles**: `KG`, `LB` o `AMBAS` (por ejemplo, una máquina con pila en libras).
- Si el ejercicio solo admite una unidad distinta a la elegida, Treno **convierte automáticamente** y muestra el valor en la unidad elegida; conserva el valor original para auditoría.
- Conversión: `1 kg = 2.2046226218 lb`; el redondeo se aplica solo al mostrar (1 decimal).
- Steppers: ±2.5 kg / ±5 lb.

### 5.2 Volumen

`volumen = Σ(peso_kg × reps)` de series de trabajo (excluye calentamiento).

### 5.3 1RM estimado (Epley)

`e1RM = peso × (1 + reps / 30)`, solo para reps ≤ 12 (mostrar aviso fuera de rango).

### 5.4 XP y niveles

| Pilar | XP por serie de trabajo | Nivel 1 | Nivel 2 | Nivel 3 | Nivel 4 |
|---|---|---|---|---|---|
| Fuerza | 10 + 1/10 kg (máx. +10) + 1/reps (máx. +12) → 10–32 | 0 | 1.500 | 4.000 | 9.000 |
| Cardio | 5 XP / minuto | 0 | 1.500 | 4.000 | 9.000 |
| Enfoque | 8 XP / minuto de movilidad; core 10–22 / serie | 0 | 1.500 | 4.000 | 9.000 |

Con una sesión típica de fuerza (12–18 series de trabajo, ~250–450 XP) se llega al nivel 2 en 4–6 sesiones sólidas (varias semanas); 30 min de cardio dan 150 XP y 15 min de movilidad 120 XP. **Nunca se resta XP.**

### 5.5 Readiness (heurística, sin wearables)

- **Recuperando:** mismo grupo muscular entrenado en las últimas 48 h o > 5 sesiones en 7 días.
- **En racha:** ≥ 3 sesiones completadas esta semana.
- **Listo:** resto de casos.

### 5.6 Racha y objetivo semanal

- Objetivo por defecto: **4 sesiones por semana**, configurable por el usuario.
- La semana va de **lunes a domingo**.
- Los **días de descanso planificados** son neutros: no cuentan como sesión y **no rompen la racha**.
- Los **eventos inesperados** (viaje, enfermedad, trabajo) se registran con un rango de fechas y protegen esos días: no cuentan como sesión ni rompen la racha.
- Una semana **suma racha** si las sesiones completadas alcanzan el objetivo ajustado por días protegidos.
- Una semana **rompe la racha** solo si queda por debajo del objetivo sin días protegidos que lo justifiquen.
- Los eventos no otorgan XP ni cuentan como entrenamiento.
- La racha se muestra como "3 semanas".

### 5.7 Redondeo

Pesos con 1 decimal; volumen agregado sin decimales; porcentajes enteros.

---

## 6. Modelo de datos

| Entidad | Campos clave |
|---|---|
| `UserProfile` | id, nombre, avatar, fecha nac., sexo, alturaCm, objetivo, experiencia, **objetivoSemanal (4 por defecto)**, unidad |
| `Equipment` | id, nombre, categoría |
| `Exercise` | id, nombre, grupo muscular, secundarios, equipmentId, **unidadesDisponibles (KG/LB/AMBAS)**, **tipoRegistro (REPETICIONES/TIEMPO)**, notas, esCustom |
| `WorkoutType` | id, nombre, color, icono |
| `WorkoutTemplate` | id, nombre, typeId, notas, duración estimada |
| `TemplateExercise` | id, templateId, exerciseId, orden, series objetivo, reps min/max, descanso |
| `PlannedWorkout` | id, fecha, typeId, templateId?, estado (planificado/completado/descanso) |
| `CalendarEvent` | id, inicio, fin, motivo, protegeRacha |
| `WorkoutSession` | id, plannedWorkoutId?, typeId, inicio, fin, notas, esfuerzo percibido |
| `SessionExercise` | id, sessionId, exerciseId, orden, **tipoRegistro (copia del ejercicio)**, notas |
| `SetEntry` | id, sessionExerciseId, nº serie, pesoKg, unidadIntroducida, reps, rir?, calentamiento, completada |
| `BodyMetric` | id, fecha, pesoKg, grasa %, medidas |
| `PillarProgress` | pilar, xp total (derivado o cacheado) |

Relaciones principales: plantilla → ejercicios; plan semanal → plantilla/tipo; sesión → ejercicios → series; ejercicio → equipo; eventos → rango de fechas protegido. La nutrición no forma parte del modelo del MVP.

---

## 7. Arquitectura Android

### 7.1 Stack

| Área | Elección |
|---|---|
| Lenguaje | Kotlin 2.x |
| UI | Jetpack Compose + Material 3 con tema propio |
| Idioma | Español; strings centralizados para facilitar i18n futura |
| Arquitectura | MVVM + Clean Architecture, offline-first |
| Persistencia | Room + DataStore |
| DI | Hilt |
| Navegación | Navigation Compose (type-safe) |
| Async | Coroutines + Flow |
| Recordatorios | WorkManager + AlarmManager |
| Gráficos | Vico |
| Imágenes | Coil 3 |
| Fechas | kotlinx-datetime |
| Tests | JUnit, Turbine, Room in-memory, Compose UI, Roborazzi |
| Build | Gradle Kotlin DSL + version catalog |

### 7.2 Módulos

```
:app
 ├─ :feature:home
 ├─ :feature:planner
 ├─ :feature:workout
 ├─ :feature:library
 ├─ :feature:progress
 ├─ :feature:profile
 ├─ :core:designsystem
 ├─ :core:domain        (Kotlin puro, reutilizable en iOS)
 ├─ :core:data          (Room, repositorios)
 └─ :core:common
```

Regla de dependencias: `feature → domain + designsystem`; `data → domain`; `app` cablea todo. **`core:domain` sin dependencias de Android** para poder compartirlo con iOS vía KMP.

### 7.3 Capas

`Compose UI → ViewModel (estado UI) → UseCase → Repository (interfaz) → Room/DataStore/Health Connect`.

Room es la única fuente de verdad; la UI observa `Flow`.

### 7.4 Notificaciones

WorkManager para recordatorios periódicos y `AlarmManager` exacto para la hora elegida. Reagendar al reiniciar y tras cambios de zona horaria.

### 7.5 Salud

Health Connect en fase "Could": leer pasos, peso y calorías activas; nunca escribir sin permiso explícito.

### 7.6 Rendimiento

Baseline Profile, listas con `LazyColumn` y keys estables, gráficos con agregación por semana/mes, imágenes con Coil.

---

## 8. Pantallas y navegación

**Bottom nav:** Inicio · Plan · **Entrenar (FAB)** · Progreso · Perfil.

| Pantalla | Contenido |
|---|---|
| Onboarding | 3 pasos: identidad, objetivo, unidades |
| Inicio | Pilares, hoy, racha, balance |
| Plan semanal | Calendario + días |
| Día / plantilla | Ejercicios, objetivos, editar |
| Selector de ejercicio | Buscar/filtrar por tipo y equipo |
| Biblioteca | Lista + filtros + crear |
| Detalle de ejercicio | Historial, PR, equipo |
| Sesión en vivo | Series, timer, notas |
| Resumen de sesión | Volumen, PRs, XP ganada |
| Progreso | Gráficos, PRs, peso |
| Historial | Sesiones anteriores |
| Perfil / cuerpo | Datos y medidas |
| Eventos | Rango de fechas, motivo, protección de racha |
| Nutrición (post-MVP) | Foto, descripción escrita, recetario |
| Ajustes | Unidades, objetivo semanal, notificaciones, backup |

---

## 9. Plan por fases

Duración estimada para **1 desarrollador a tiempo parcial**; ajustable.

| Fase | Duración | Entregable | Criterio de aceptación |
|---|---|---|---|
| **0. Fundaciones** | 1 sem | Proyecto, CI, tema, design system, navegación, galería de componentes | Build verde; galería con todos los componentes; contraste AA |
| **1. Perfil y onboarding** | 1 sem | Onboarding, perfil, unidades, persistencia | Onboarding < 90 s; kg/lb global; datos persisten |
| **2. Biblioteca** | 1.5 sem | Ejercicios, equipos, seed, búsqueda, ejercicios propios | Buscar/filtrar offline; crear en < 15 s |
| **3. Planificador** | 2 sem | Calendario semanal, tipos, plantillas, copiar semana, eventos | Planificar semana < 2 min; descansos y eventos no rompen racha |
| **4. Sesión en vivo** | 2.5 sem | Registro de series, timer, reanudar, resumen | Serie en ≤ 3 toques; estado sobrevive al cierre |
| **5. Inicio y progreso** | 1.5 sem | XP/niveles, anillos, racha, PRs, gráficos, métricas | Niveles recalculan; gráficos < 1 s |
| **6. Recordatorios y backup** | 1 sem | Recordatorios, ajustes, export/import | Backup restaurado; notificación puntual |
| **7. Beta y Play Store** | 1.5 sem | QA, ficha, privacidad, testing interno, lanzamiento | 0 crashes bloqueantes; aprobación de Play |

**Total MVP:** ~11 semanas + 15 % de buffer ≈ **12.5 semanas**.

**Hitos:**
- **Semana 6:** demo interna (planificar + entrenar + registrar).
- **Semana 8–9:** MVP usable para uso propio.
- **Semana 10:** beta cerrada.
- **Semana 11–12:** Play Store.

---

## 10. Estrategia iOS

1. Mantener `core:domain` en Kotlin puro desde el día 1.
2. Tras el lanzamiento Android, hacer un **spike de KMP** (1 semana).
3. Opciones:
   - **A (recomendada):** KMP para dominio/datos + **SwiftUI** nativo para UI. Mejor sensación nativa y HealthKit directo.
   - **B:** Compose Multiplatform para compartir también UI. Más rápido, menos nativo.
   - **C:** reescritura nativa completa. Más coste.
4. Estimar **6–8 semanas** para iOS con la opción A.

---

## 11. Calidad y pruebas

- **Unitarias:** conversión kg/lb (incluidos ejercicios con una sola unidad disponible), volumen, 1RM, XP/niveles, rachas con descansos y eventos.
- **Room:** DAO y migraciones con base de datos en memoria.
- **UI Compose:** onboarding, crear plantilla, registrar serie, finalizar sesión.
- **Screenshot tests:** design system y 6 pantallas clave.
- **Manual:** Android 10/13/15, pantallas pequeñas/grandes, modo oscuro del sistema.
- **Accesibilidad:** TalkBack, targets 48 dp, contraste, tamaños de fuente.
- **Rendimiento:** arranque, scroll y gráficos con datos de 1 año.

**Definition of Done por feature:** código + tests + strings + estados vacíos/error + accesibilidad + revisión visual.

---

## 12. CI/CD y distribución

- GitHub Actions: ktlint/detekt, tests unitarios, `assembleDebug`.
- Releases firmadas manuales al principio.
- Play Console: testing interno → cerrado → producción.
- Política de privacidad y declaración de datos (offline, sin cuentas).
- Versionado semántico y changelog.

### 12.1 Repositorio y backup

- Código fuente: **https://github.com/MauroSoriano/treno** (rama `main`).
- Desarrollo **local**; el backup del código se hace con `push` al repositorio.
- Los **datos del usuario no se suben** a GitHub: se exportan a JSON/CSV desde Ajustes y se guardan localmente.
- `.gitignore` para `local.properties`, `build/`, `.gradle/`, `*.iml` y keystores.
- Backup local automático diario de la base de datos + export manual.

### 12.2 Release firmado v1.0.0 y QA

- **Versión**: `versionName 1.0.0`, `versionCode 1`, minSdk 26, target/compileSdk 36.
- **Firma**: `assembleRelease` firma con `keystore.properties` (en la raíz, ignorado por Git) que apunta a `keystore/treno-release.jks` (alias `treno`, RSA 2048, validez 10.000 días). Sin `keystore.properties`, el release sale sin firmar. El keystore y las contraseñas **no se suben** al repo: hay que guardarlos en un lugar seguro para poder firmar actualizaciones.
- **Release**: R8 (`isMinifyEnabled = true`) + `isShrinkResources = true`, reglas proguard propias para enums/entidades/receptor de recordatorios. APK final ~2,7 MB; copia de distribución en `dist/Treno-1.0.0.apk` (ignorado por Git).
- **Documentación**: `README.md` (funciones, compilación, firma, instalación, voz/Asistente, privacidad) y `docs/PRIVACIDAD.md`.
- **QA en emulador (API 37) sobre el build release ofuscado**:
  - Actualización sobre la app debug (release re-firmado con la clave debug solo para la prueba): datos existentes intactos, BD v12, sin crashes; sesión con plantilla recomendada (60 kg × 10 → 600 kg), descanso con “Saltar”, finalizar y resumen; segunda sesión con 70 kg × 10 → notificación de canal `records` «¡Nuevo récord en Treno!» («Sentadilla con barra: 70 kg × 10 reps»); Progreso con barras de volumen por tipo, gráfica de series/reps por sesión (2 sesiones, 1 serie · 10 reps) y evolución corporal; Perfil con tarjeta viva y popup de grasa/músculo manual.
  - Instalación limpia con el APK release real: onboarding 3 pasos (nombre, objetivo 5 días, kg), Inicio con racha 0 y semana 0/5; Datos corporales (80 kg, 178 cm, 30 años, 38/84/95/100/36) → tarjeta viva 25,6 % / 31 kg (US Navy), “Datos guardados”, Progreso con “1 medición”; “Exportar backup (JSON)” abre el selector del sistema con `treno-backup-2026-12-17.json`.
  - Tests JVM: **106 OK** (al cerrar el release). Tras el bloque de tipo de registro por ejercicio, Inicio con fuerza promedio y selector kg/lb: **112 OK** y BD v13 (migración v12→v13: 14 ejercicios por tiempo —6 cardio, 6 movilidad, 2 planchas— y 57 por repeticiones; `session_exercises.tipoRegistro` copiado). Tras cardio con intensidad y cronómetro de resistencia: **116 OK**, BD v14 y v15 (migración v13→v14: `set_entries.intensidad` y `set_entries.duracionSegundos`, con relleno `reps × 60`; v14→v15: nota de planchas “Se mide con el cronómetro.”). Tras finalización con completada/incompleta + sensación, descanso ascendente con exceso en estadísticas y notificación de sesión en curso: **121 OK** y BD v16 (migración v15→v16: `sessions.motivoIncompleta`, `sessions.sensacion`, `session_exercises.descansoInicioMillis` con conversión de descansos activos, `set_entries.descansoExcedidoSegundos`). Después: botón **Terminar** para cerrar el descanso sin registrar serie, y bloque de navegación (Perfil desde el avatar de Inicio con botón Volver, pestaña **Nutrición** con placeholder “Aquí irá la sección de nutrición”, margen superior con `statusBarsPadding` y **foto de perfil** con selector de galería; BD v17 con `profile.fotoPerfil`). Verificado en emulador: avatar abre Perfil, elegir/cambiar/quitar foto actualiza el avatar de Inicio y la BD, pestaña Nutrición muestra el placeholder, sin solapes con la barra de estado; **121 OK**.
- **Pendiente fuera de este bloque**: keystore real fuera del repo; subir un AAB al testing interno de Play Console para registrar App Actions del Asistente si se quiere “Hey Google…”; publicar `docs/PRIVACIDAD.md` como política pública; QA en teléfono físico (fabricantes con gestión agresiva de batería para recordatorios).

---

## 13. Riesgos

| Riesgo | Impacto | Mitigación |
|---|---|---|
| Scope creep | Alto | MoSCoW + fases cerradas; parking lot para ideas |
| Datos de ejercicios pobres | Medio | Seed curado y editable por el usuario |
| Recordatorios poco fiables (OEM) | Medio | WorkManager + guía de batería; test en fabricantes |
| Bugs de unidades | Alto | kg canónico + tests de conversión |
| Pérdida de datos | Alto | Backup automático + export manual |
| Gráficos lentos | Medio | Agregación y paginación |
| Exceso de pulido visual | Medio | Design system primero; timebox por pantalla |

---

## 14. Roadmap post-MVP

- **v1.1 — Nutrición:** registro por **foto** con análisis, registro por **descripción escrita**, **recetario personalizado** con calorías por receta, balance calórico y macros. Además: widgets y calculadora de discos.
- **v1.2:** iOS, Health Connect (pasos/peso), fotos de progreso.
- **v1.3:** sincronización opcional en la nube, planes con IA, retos sociales, Wear OS.

---

## 15. Decisiones resueltas y supuestos

| Tema | Resolución |
|---|---|
| Nombre | **Treno** |
| Unidad | El usuario la elige en onboarding y puede cambiarla; si el ejercicio solo tiene una, se convierte |
| Idioma | Español |
| Nutrición | v1.1 (foto, texto, recetario), fuera del MVP |
| Objetivo semanal | 4 por defecto, editable |
| Semana | Lunes a domingo |
| Racha | Semanal; descansos y eventos no la rompen; los niveles nunca bajan |
| Eventos | No cuentan como sesión ni dan XP; pueden cubrir varios días |
| Backup | GitHub = código fuente; los datos del usuario se exportan localmente |
| Cuenta cloud | No en el MVP |
| Backup en GitHub | **Solo código** (confirmado). La base de datos y los datos del usuario quedan locales; se exportan manualmente desde Ajustes |

**Nota:** para pruebas en Android no hace falta Play Store: la app se instala por USB/ADB o APK de debug. La base de datos local (Room) funciona en el teléfono desde la primera instalación.

---

## 16. Próximos pasos

1. Plan aprobado (v0.2).
2. **Preparar el entorno**: instalar **Git** y **Android Studio** (incluye JDK y Android SDK). En esta máquina no están instalados ni en el `PATH`.
3. Crear el proyecto Android en el repo `MauroSoriano/treno` (rama `main`) con Gradle Wrapper.
4. Fase 0: scaffold, CI, tema, design system y galería de componentes.
5. Seed inicial de 60 ejercicios y arranque de la Fase 1 (perfil y onboarding).

**Comprobación rápida del entorno:** `git --version`, `java -version`, `adb --version`. Si falla alguno, instalar Android Studio y Git antes de la Fase 0.

---

*Documento vivo: se actualiza al cerrar cada fase.*
