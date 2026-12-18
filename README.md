# Treno

App de fitness para Android (Kotlin + Jetpack Compose, tema oscuro inspirado en GTA VI) centrada en **planificar la semana, entrenar y registrar peso, series y repeticiones**. Todo funciona **offline** y los datos se guardan **solo en el teléfono**.

**Versión:** 1.0.0 (MVP) · `versionCode 1` · minSdk 26 (Android 8+) · target/compile SDK 36.

## Funciones

- **Inicio**: saludo según la hora, **avatar** (abre **Perfil** al tocarlo; muestra la foto de perfil si el usuario la eligió), tres pilares (**Fuerza**, **Cardio**, **Enfoque**) con anillo, nivel 1–4 y XP animada; al tocar un pilar se abre su guía (cómo subir de nivel, tipos y ejercicios que entran y recomendaciones). Tarjeta del entrenamiento de hoy, racha, sesiones/objetivo, **nivel de fuerza promedio** de la semana (media del 1RM estimado de tus ejercicios de fuerza), próximo entreno y **sesiones recientes de los últimos 2 días** con “Ver sesión”.
- **Plan**: calendario semanal lunes–domingo multi-tipo, plan estándar persistente (aplicar/editar/usar semana actual), **eventos inesperados** con “Saltar” / “Mover plan 1 día” / “Deshacer”, y plantillas propias por día de la semana (p. ej. los jueves).
- **Entrenar (sesión en vivo)**: inicio con **plantilla recomendada (hasta 6 ejercicios)** o **ejercicios personalizados** (guardables como plantilla del día); registro de series con peso/reps o tiempo según el **tipo de registro de cada ejercicio** (por tiempo: todo Cardio, toda Movilidad y Plancha/Plancha lateral; por repeticiones: el resto; elegible en ejercicios propios), **intensidad por tramo en cardio** (Suave/Moderada/Intensa, varios tramos de tiempo+intensidad en el mismo ejercicio), **cronómetro para resistencia/movilidad** (Iniciar/Pausar/Detener; único modo de registro para planchas y movilidad; al detener registra la serie con el tiempo medido), **selector kg/lb** junto al peso para escribir cada serie en la unidad de la máquina (las estadísticas, récords e historial siempre muestran la unidad de la cuenta), **descanso ascendente** desde 00:00 hasta el objetivo, con **+15 s** y botón **Terminar** para cerrarlo sin registrar serie, y aviso en rojo si se excede (se cierra al registrar la siguiente serie o pulsar Terminar y el exceso queda en estadísticas), notas por ejercicio, añadir/quitar ejercicios, reanudación tras cerrar la app y descarte con confirmación. Al **finalizar**: se marca **Completada / Incompleta** (con motivo obligatorio si es incompleta, registrando igualmente la actividad) y se valora **cómo te sentiste** (de peor a mejor: Fatal, Mal, Medio, Bien, Excelente) para las recomendaciones. **Notificación de sesión en curso** con cronómetro del sistema, botón Finalizar y aviso “¿Sigues entrenando?” si se supera el tiempo promedio. Edición de sesiones pasadas (series y borrado de sesión).
- **Voz**: micrófono interno (una frase por toque, nunca se reactiva solo): “peso 60”, “diez repeticiones”, “serie terminada”, “saltar descanso”, “más descanso”, “descanso 2 minutos”, “siguiente ejercicio”, “ejercicio 3”, “añadir ejercicio press banca”, “cómo voy”, “ayuda”, “finalizar entrenamiento” o inicio “empezar entrenamiento piernas”. Integración con **Asistente de Google/App Actions** (`shortcuts.xml`, `START_EXERCISE`, `OPEN_APP_FEATURE`, deep link `treno://entrenar/hoy` y `?comando=...`); ver nota más abajo.
- **Progreso**: tiempo medio por sesión, actividad semanal en **calorías activas estimadas** (últimas 8 semanas), recomendación semanal OMS (fuerza 2 días, cardio 150 min, enfoque 20 min), **resumen semanal** (y notificación opcional domingos 20:00), **cómo te sentiste** en la última sesión valorada con recomendación adaptada, perfil corporal, **evolución corporal** con gráficas y mediciones editables/borrables, **volumen por grupo muscular**, **series y reps por sesión**, **descanso entre series** (tiempo excedido de la semana e histórico, con aviso “Afecta a tu progreso” si hay excesos), **récords por ejercicio** (mejor serie, 1RM estimado, duración en minutos/segundos; 4 + “Ver los demás”) e historial completo con ficha de detalle (sesiones completas o incompletas con su motivo).
- **Perfil** (se abre desde el avatar de Inicio, con botón Volver): nombre, **foto de perfil** (elegir/cambiar/quitar desde la galería; se guarda en el almacenamiento privado de la app), unidad kg/lb, objetivo semanal, **datos corporales** (grasa y músculo calculados automáticamente con US Navy/Deurenberg/masa libre de grasa; edición manual en popup; “Volver a estimar”), recordatorios (diario, aviso fin de descanso con sonido/vibración/notificación, resumen semanal), **backup/exportación**: JSON completo, CSV de historial, importación JSON, copia local automática diaria (últimos 7 días) con restauración y **borrar todos los datos**.
- **Onboarding** en 3 pasos (nombre, objetivo semanal, unidades) para instalaciones nuevas.
- **Navegación**: barra inferior con Inicio, Plan, Entrenar (+), Progreso y **Nutrición** (pestaña con marcador de posición “Aquí irá la sección de nutrición”). Perfil se abre desde el avatar de Inicio. Todas las pantallas respetan la **barra de estado** con margen superior adicional (`statusBarsPadding`).
- **XP sin castigos**: nunca se resta XP; las ediciones recalculan. Niveles: 1.500 / 4.000 / 9.000 XP acumulados.

## Compilar y probar

Requisitos: JDK 17+ (probado con JDK 21) y Android SDK (compileSdk 36).

```powershell
# Debug + tests unitarios JVM (121 tests)
.\gradlew.bat :app:assembleDebug :app:testDebugUnitTest

# Release firmado (APK ofuscado y con recursos optimizados)
.\gradlew.bat :app:assembleRelease
```

Salidas:
- Debug: `app/build/outputs/apk/debug/app-debug.apk`
- Release: `app/build/outputs/apk/release/app-release.apk` (copia habitual en `dist/Treno-1.0.0.apk`, no versionada)

### Firma release

El proyecto **no incluye** el keystore ni sus contraseñas (están en `.gitignore`). Para firmar en local crea en la raíz `keystore.properties`:

```properties
storeFile=keystore/treno-release.jks
storePassword=TU_CONTRASEÑA
keyAlias=treno
keyPassword=TU_CONTRASEÑA
```

Y genera el keystore (solo la primera vez; **guárdalo en un lugar seguro**, sin él no podrás firmar actualizaciones):

```powershell
keytool -genkeypair -v -keystore keystore/treno-release.jks -alias treno -keyalg RSA -keysize 2048 -validity 10000
```

Si `keystore.properties` no existe, `assembleRelease` genera un APK sin firmar.

## Instalar en el teléfono

1. Activa “Instalar apps desconocidas” para el explorador de archivos o ADB.
2. Copia `Treno-1.0.0.apk` al teléfono y ábrelo, o por USB:
   ```powershell
   adb install -r app/build/outputs/apk/release/app-release.apk
   ```
La primera vez muestra el onboarding.

## Voz y Asistente de Google

- **Dentro de la app** no necesita configuración: pulsa el micro (en Entrenar sin sesión o el botón flotante en la sesión) y di una frase; el micrófono se apaga al terminar o fallar y no se reactiva solo.
- **Asistente**: la app expone App Actions en `res/xml/shortcuts.xml` (`START_EXERCISE`, `OPEN_APP_FEATURE`), atajo “Entrenamiento de hoy” al mantener pulsado el icono y deep links probables con ADB:
  ```powershell
  adb shell am start -a android.intent.action.VIEW -d "treno://entrenar/hoy" com.treno.app
  adb shell "am start -n com.treno.app/.MainActivity -a android.intent.action.VIEW --es feature 'serie terminada'"
  ```
- **Importante**: Google Assistant aprende las App Actions al registrar la app (Play Console / testing interno). En un APK instalado por sideload el atajo del launcher y los deep links funcionan siempre; “Hey Google, inicia mi entrenamiento con Treno” requiere que el Asistente tenga registrada la app (basta subir un AAB al testing interno de Play Console, sin publicarla).

## Datos y privacidad

- Todo es local: base de datos Room `treno.db` (versión 17, migraciones v1→v17), preferencias y copias locales en el almacenamiento interno de la app. `android:allowBackup="false"`.
- Sin cuentas, sin servidores y sin telemetría. El repositorio de GitHub solo contiene código.
- El usuario puede exportar/importar en Perfil y borrar todo desde “Borrar todos los datos”.
- Detalles y permisos en [docs/PRIVACIDAD.md](docs/PRIVACIDAD.md).

## Estructura

- `app/src/main/java/com/treno/app/data/`: entidades/DAO Room (`entity`, `dao`, `db`), repositorio, reglas puras (`plan`, `library`, `session`, `progress`, `voice`, `backup`, `reminder`), seed de ejercicios e imágenes.
- `app/src/main/java/com/treno/app/ui/`: tema, componentes (`PillarCard`, `LevelRing`, `SessionDetailDialog`, `EditSetDialog`, `StartWorkoutDialog`, `PillarGuideDialog`, `ExerciseThumb`), pantallas (`HomeScreen`, `PlanScreen`, `TrainScreen`, `ProgressScreen`, `ProfileScreen`, `ExercisesScreen`, `OnboardingScreen`) y `TrenoViewModel`.
- `app/src/test/`: tests JVM (reglas de plan, sesión, XP/progreso, actividad/calorías, composición corporal, récords, backup/CSV, recordatorios, voz y Asistente).
- `docs/`: [PLAN_DESARROLLO.md](docs/PLAN_DESARROLLO.md), [CREDITS_IMAGENES.md](docs/CREDITS_IMAGENES.md), [PRIVACIDAD.md](docs/PRIVACIDAD.md).

## Descargo

Treno es una app de registro y planificación personal. Las estimaciones (calorías, IMC, % de grasa, masa muscular, 1RM, gasto diario) son orientativas y no sustituyen consejo médico o profesional.
