# Treno

**Entrena con plan. Sin cuentas, sin nube, sin excusas.**

Treno es una app de fitness para Android (Kotlin + Jetpack Compose) con estética oscura inspirada en GTA VI. Planifica tu semana, entrena con sesiones en vivo y registra peso, series y repeticiones; todo el progreso se calcula y se guarda **solo en tu teléfono**.

- **Versión:** 1.0.0 · `versionCode 1` · Android 8+ (minSdk 26) · target/compile SDK 36
- **APK release:** ~2,8 MB
- **Idioma:** español · **Unidad:** kg / lb (conversión automática)
- **Privacidad:** sin cuentas, sin servidores, sin telemetría y **sin permiso de Internet**

---

## Qué hace

### Tres pilares, una sola rueda
Todo el progreso gira alrededor de **Fuerza**, **Cardio** y **Enfoque** (movilidad y core). Cada pilar tiene su propio anillo, nivel (1–4) y XP. **La XP nunca se resta**: editar o borrar sesiones solo recalcula; descansar o saltarse días no penaliza.

### Inicio
Saludo según la hora, avatar (abre Perfil), tarjetas de los tres pilares con su guía (cómo subir de nivel, ejercicios y recomendaciones), entrenamiento de hoy, racha semanal, sesiones/objetivo, **nivel de fuerza promedio** de la semana (media del 1RM estimado) y sesiones recientes de los últimos 2 días.

### Plan
Calendario semanal lunes–domingo con días multi-tipo, plan estándar persistente (aplicar, editar o guardar la semana actual), **eventos inesperados** que permiten saltar o mover el plan 1 día sin romper la racha, y plantillas propias por día de la semana.

### Entrenar (sesión en vivo)
- Plantilla recomendada de hasta 6 ejercicios o ejercicios personalizados (guardables por día).
- **Dos formas de registro según el ejercicio:** por repeticiones (peso + reps) o por tiempo (minutos). Cardio, Movilidad y planchas son por tiempo; el resto, por repeticiones. Los ejercicios propios eligen su tipo.
- **Cardio con intensidad:** cada tramo guarda tiempo e intensidad (**Suave / Moderada / Intensa**); al registrar un tramo puedes añadir otro distinto en el mismo ejercicio.
- **Cronómetro de resistencia y movilidad:** planchas y movilidad se miden con cronómetro (Iniciar / Pausar / Reanudar / Reiniciar / Detener); al detener se registra la serie con el tiempo exacto.
- **Peso en kg o lb por serie:** selector junto al peso para escribir en la unidad de la máquina; las estadísticas siempre muestran la unidad de la cuenta.
- **Descanso ascendente:** cuenta desde 00:00 hasta el objetivo; si te pasas se marca en rojo hasta registrar la siguiente serie o pulsar **Terminar**. El exceso queda anotado en la serie y en las estadísticas.
- **Cierre con contexto:** al finalizar eliges **Completada** o **Incompleta** (con motivo obligatorio, registrando igual la actividad) y valoras cómo te sentiste en una escala de 5: **Fatal · Mal · Medio · Bien · Excelente**.
- **Notificación de sesión en curso:** cronómetro del sistema, botón Finalizar y aviso “¿Sigues entrenando?” si superas tu tiempo promedio.
- Notas por ejercicio, añadir/quitar ejercicios, edición de series y sesiones pasadas, reanudación tras cerrar la app y descarte con confirmación.

### Progreso
Tiempo medio por sesión, calorías activas estimadas de las últimas 8 semanas, recomendaciones OMS (fuerza 2 días, cardio 150 min, enfoque 20 min), resumen semanal y notificación opcional de los domingos, **cómo te sentiste** con recomendación adaptada, perfil corporal, **evolución corporal** con gráficas, volumen por grupo muscular, series y reps por sesión, **descanso excedido** con aviso “Afecta a tu progreso”, récords por ejercicio (mejor serie, 1RM estimado y duración) e historial completo.

### Perfil
Se abre desde el avatar de Inicio. Incluye nombre, **foto de perfil** (galería, recorte circular y almacenamiento privado), unidad, objetivo semanal, **datos corporales** con cálculo automático de grasa y músculo (US Navy / Deurenberg) o ajuste manual, historial de mediciones editables, recordatorios, y backup completo: **JSON**, **CSV**, importación, copia local diaria (últimos 7 días) y borrado total.

### Voz y Asistente
- **Micrófono interno, una frase por toque** (nunca se reactiva solo): peso, repeticiones, serie terminada, descanso, siguiente ejercicio, añadir ejercicio, cómo voy, finalizar…
- **Asistente de Google / App Actions:** start de entrenamiento y órdenes de sesión mediante `shortcuts.xml`, `OPEN_APP_FEATURE`, deep links `treno://entrenar/...` y atajo del launcher.

### Nutrición
Pestaña reservada en la barra inferior: aquí llegará el registro de comidas por voz o texto con porciones, calorías, racha y recomendaciones según objetivo (déficit o volumen).

---

## Datos interesantes

- **71 ejercicios** en la biblioteca inicial, cada uno con su imagen guía: **57 por repeticiones** y **14 por tiempo** (6 de cardio, 6 de movilidad y 2 planchas).
- **3 pilares, 4 niveles:** se sube con 1.500, 4.000 y 9.000 XP acumulados. Una serie de fuerza da entre **10 y 32 XP**; cardio suma **5 XP/min**; movilidad, planchas y enfoque **8 XP/min**.
- **Racha semanal justa:** los días de descanso y los eventos inesperados no cuentan como fallo; una semana protegida por evento es neutra.
- **Fórmulas abiertas:** 1RM con **Epley**, grasa con **US Navy** (con Deurenberg como respaldo), metabolismo basal con **Mifflin-St Jeor**, calorías activas con **MET** y referencias de la **OMS** para cardio y fuerza.
- **Todo offline de verdad:** la app no declara permiso de Internet; no hay cuentas, servidores, analítica ni publicidad. El backup es un archivo que tú decides dónde guardar.
- **Base de datos Room v17** con migraciones desde la v1; actualizar la app nunca borra tus registros.
- **121 tests unitarios JVM** cubriendo planes, sesiones, XP, progreso, composición corporal, récords, backup, voz y notificaciones.

---

## Stack

- **Kotlin + Jetpack Compose** (Material 3) · ViewModel + StateFlow · navegación Compose
- **Room 2.6.1** con KSP y 17 versiones de esquema · preferencias en SharedPreferences
- **Repositorio** manual en `TrenoApplication`; reglas de negocio puras y testeables en `data/`
- **Sin dependencias de red** ni librerías de terceros para datos o imágenes

```
app/src/main/java/com/treno/app/
├─ data/        entidades, DAO, base de datos, repositorio, seed y reglas puras
│  ├─ plan · library · session · progress · voice · backup · reminder · profile
└─ ui/          tema, componentes, pantallas y TrenoViewModel
```

---

## Compilar

Requisitos: JDK 17+ (probado con JDK 21) y Android SDK (compileSdk 36).

```powershell
.\gradlew.bat :app:assembleDebug :app:testDebugUnitTest
.\gradlew.bat :app:assembleRelease
```

- Debug: `app/build/outputs/apk/debug/app-debug.apk`
- Release firmado: `dist/Treno-1.0.0.apk` (salida de Gradle en `app/build/outputs/apk/release/`)

El keystore y `keystore.properties` no se suben al repositorio. Sin `keystore.properties`, `assembleRelease` genera un APK sin firmar; guarda tu keystore en un lugar seguro para poder firmar futuras actualizaciones.

---

## Documentación

- [Plan de desarrollo](docs/PLAN_DESARROLLO.md)
- [Plan de desarrollo — Nutrición](docs/PLAN_NUTRICION.md)
- [Política de privacidad](docs/PRIVACIDAD.md)
- [Créditos de imágenes](docs/CREDITS_IMAGENES.md)

## Descargo

Treno es una app de registro y planificación personal. Las estimaciones (calorías, IMC, % de grasa, masa muscular, 1RM, gasto diario) son orientativas y no sustituyen consejo médico o profesional.
