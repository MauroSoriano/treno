# Treno

App de entrenamiento personal para **Android** (iOS después), con una estética oscura inspirada en la app de fitness de *GTA VI* y enfocada en el uso real en el gimnasio: planificar la semana, elegir ejercicios y máquinas, y registrar peso, series y repeticiones.

## Estado

- **Fase:** planificación (v0.2)
- **Android:** pendiente de scaffold (Fase 0)
- **iOS:** post-MVP
- **Datos:** locales, sin cuenta en la nube
- **Backup del código:** [MauroSoriano/treno](https://github.com/MauroSoriano/treno)

## Documentación

- [Plan de desarrollo](docs/PLAN_DESARROLLO.md)
- [Mockup de estilo](docs/mockup-estilo.html)
- [Setup del entorno](docs/SETUP_ENTORNO.md)

## Stack previsto

Kotlin · Jetpack Compose · Material 3 · Room · Hilt · WorkManager · Navigation Compose · Vico · Coil.

## Principios

1. Estética de videojuego, utilidad de gimnasio.
2. Refuerzo positivo: los niveles nunca bajan y los descansos no rompen la racha.
3. Registrar una serie en 3 toques o menos.
4. Offline-first y datos del usuario siempre exportables.
5. Interfaz en español.

## Próximos pasos

1. Instalar Git y Android Studio (ver [setup](docs/SETUP_ENTORNO.md)).
2. Crear el proyecto Android y la Fase 0: tema, design system y galería de componentes.
3. Seed inicial de ejercicios y Fase 1: perfil y onboarding.
