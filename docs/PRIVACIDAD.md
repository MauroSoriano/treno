# Treno — Privacidad

Última actualización: diciembre de 2026 · Versión 1.0.0

Treno es una aplicación de fitness **local y offline**. Esta política explica qué datos maneja y con qué permisos.

## 1. Datos que guarda la app

Todos se almacenan **únicamente en tu dispositivo**, dentro del espacio privado de la app (base de datos Room `treno.db`, preferencias y copias locales en `files/backups`):

- Perfil: nombre visible, unidad (kg/lb), objetivo semanal, datos corporales (peso, altura, edad, sexo, % de grasa, masa muscular y medidas de cuello, cintura, cadera, pecho y brazo) e historial de mediciones.
- Entrenamiento: ejercicios de la biblioteca y propios, ejercicios habituales por tipo, plantillas por día, plan semanal, plan estándar, eventos y resoluciones, sesiones, series (peso, reps/minutos, calentamiento, notas).
- Ajustes de recordatorios, resumen semanal y aviso de descanso.
- Copias locales automáticas diarias (últimos 7 días).

No hay cuentas, servidores, analítica, publicidad ni envío de datos a GitHub ni a terceros por parte de la app. `android:allowBackup` está desactivado: Android no sube copias a la nube.

## 2. Permisos

- **Notificaciones** (`POST_NOTIFICATIONS`, Android 13+): recordatorio diario opcional, resumen semanal opcional, aviso de fin de descanso, aviso de nuevo récord y notificación de entrenamiento en curso (cronómetro y aviso de sesión más larga que el promedio). Solo se piden al activar recordatorios o al usar esas funciones.
- **Galería/fotos** (selector del sistema, sin permisos de almacenamiento): la foto de perfil que elijas se copia y guarda solo dentro del almacenamiento privado de la app; no se sube a ningún sitio.
- **Micrófono** (`RECORD_AUDIO`): solo al pulsar el micrófono dentro de la app para dictar una orden. No se graba ni se guarda audio.
- **Vibración** (`VIBRATE`): aviso al terminar el descanso.
- **Inicio del teléfono** (`RECEIVE_BOOT_COMPLETED`): reprogramar el recordatorio diario y el resumen semanal tras reiniciar.

## 3. Voz y Asistente

- El reconocimiento de voz interno usa el servicio `SpeechRecognizer` del sistema Android (por ejemplo, Google). El audio lo procesa ese servicio según sus propias condiciones; Treno solo recibe el texto reconocido y no almacena audio.
- Las App Actions y los comandos mediante el Asistente de Google son procesados por Google Assistant; Treno solo recibe la acción/orden resultante.

## 4. Exportaciones y copias

- “Exportar backup (JSON)” y “Exportar historial (CSV)” los inicia el usuario y guardan el archivo donde el usuario elija (selector del sistema). Compartir o almacenar ese archivo fuera del teléfono es decisión y responsabilidad del usuario.
- “Restaurar última copia local” e “Importar backup” leen archivos elegidos por el usuario.
- **Borrar todos los datos** elimina la base de datos, preferencias y copias locales de la app y la deja como recién instalada.

## 5. Estimaciones

Las cifras de calorías activas, IMC, % de grasa (US Navy/Deurenberg), masa muscular, 1RM y gasto diario son estimaciones orientativas basadas en fórmulas y en los datos que introduzcas. No constituyen consejo médico; consulta a un profesional si lo necesitas.

## 6. Contacto y cambios

Proyecto personal: el código está en https://github.com/MauroSoriano/treno (solo código, nunca datos del usuario). Cualquier cambio en esta política se reflejará en este archivo del repositorio.
