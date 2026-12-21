# Treno — Privacidad

Última actualización: diciembre de 2026 · Versión 1.0.0

Treno es una aplicación de fitness **local**: todo lo que registras se guarda en tu dispositivo y solo la búsqueda de alimentos usa Internet (Open Food Facts). Esta política explica qué datos maneja y con qué permisos.

## 1. Datos que guarda la app

Todos se almacenan **únicamente en tu dispositivo**, dentro del espacio privado de la app (base de datos Room `treno.db`, preferencias y copias locales en `files/backups`):

- Perfil: nombre visible, unidad (kg/lb), objetivo semanal, datos corporales (peso, altura, edad, sexo, % de grasa, masa muscular y medidas de cuello, cintura, cadera, pecho y brazo) e historial de mediciones.
- Entrenamiento: ejercicios de la biblioteca y propios, ejercicios habituales por tipo, plantillas por día, plan semanal, plan estándar, eventos y resoluciones, sesiones, series (peso, reps/minutos, calentamiento, notas).
- Ajustes de recordatorios, resumen semanal y aviso de descanso.
- Nutrición: país del perfil, objetivo, ritmo, comidas al día, actividad, restricciones/alergias y alimentos que no te gustan; biblioteca/caché de alimentos (incluidos alimentos propios); diario de comidas y alimentos registrados con su porción; alias de alimentos recordados por el asistente; franjas horarias de recordatorios de comidas; ajustes de resumen semanal de nutrición; comidas frecuentes guardadas; recetas propias; plan de comidas guardado; lista de la compra; historial de búsquedas guardado solo como alimentos consultados; productos guardados al escanear su código de barras.
- Copias locales automáticas diarias (últimos 7 días).

No hay cuentas, servidores propios, analítica ni publicidad, y no se envía nada a GitHub. Las **únicas conexiones externas** son las búsquedas de alimentos en Nutrición: se envía únicamente el texto buscado o el **código de barras** a **Open Food Facts** (proyecto de datos abiertos, https://world.openfoodfacts.org) y, si no hay resultado, el **nombre del plato** a **USDA FoodData Central** (datos abiertos del Departamento de Agricultura de EE. UU., https://fdc.nal.usda.gov) para ofrecer un valor aproximado; nunca se envían datos personales, cuentas ni identificadores del dispositivo. El país del perfil se aplica en el teléfono para ordenar resultados. Los productos consultados se guardan en la caché local. `android:allowBackup` está desactivado: Android no sube copias a la nube. Al pulsar «Vídeo en español» se abre YouTube en el navegador o app del sistema; al pulsar «Escanear con la cámara» se usa la cámara solo para leer el código de barras en el propio teléfono (el escaneo es local y no se envían fotos ni vídeo).

## 2. Permisos

- **Notificaciones** (`POST_NOTIFICATIONS`, Android 13+): recordatorio diario opcional, resumen semanal opcional de entrenamiento y de nutrición, aviso de fin de descanso, aviso de nuevo récord, notificación de entrenamiento en curso (cronómetro y aviso de sesión más larga que el promedio) y recordatorios opcionales de comidas. Solo se piden al activar recordatorios o al usar esas funciones.
- **Internet** (`INTERNET`): solo para la búsqueda de alimentos o de un producto por código de barras en Nutrición contra Open Food Facts y, como respaldo para platos desconocidos, contra USDA FoodData Central (únicamente el texto o el código; HTTPS). No se usa para cuentas, anuncios ni analítica.
- **Cámara** (`CAMERA`): solo mientras usas «Escanear con la cámara» en Nutrición para leer un código de barras; la imagen no se guarda ni se envía. Puedes usar el código escrito a mano sin dar permiso de cámara.
- **Galería/fotos** (selector del sistema, sin permisos de almacenamiento): la foto de perfil que elijas se copia y guarda solo dentro del almacenamiento privado de la app; no se sube a ningún sitio.
- **Micrófono** (`RECORD_AUDIO`): solo al pulsar el micrófono dentro de la app para dictar una orden de entrenamiento o una frase de comida. No se graba ni se guarda audio.
- **Vibración** (`VIBRATE`): aviso al terminar el descanso.
- **Inicio del teléfono** (`RECEIVE_BOOT_COMPLETED`): reprogramar el recordatorio diario y el resumen semanal tras reiniciar.

## 3. Voz y Asistente

- El reconocimiento de voz interno usa el servicio `SpeechRecognizer` del sistema Android (por ejemplo, Google). El audio lo procesa ese servicio según sus propias condiciones; Treno solo recibe el texto reconocido y no almacena audio.
- El asistente de comidas (texto o voz) interpreta la frase **en el teléfono**, sin servicios de IA externos: la frase completa no se envía a ningún servidor. Solo si un alimento no está en la biblioteca local ni en la caché se consulta su nombre a Open Food Facts, como en el buscador.
- Las fotos de alimentos y recetas son recursos locales de la app (Wikimedia Commons / Openverse; ver `docs/CREDITS_IMAGENES.md`). El botón «Vídeo en español» de las recetas abre una búsqueda de YouTube en el navegador o app del sistema; a partir de ese momento rigen las condiciones de YouTube, y Treno no envía datos del usuario en esa acción.
- Los **recordatorios de comidas** son notificaciones locales (AlarmManager) programadas en el teléfono según las franjas que configures; no pasan por ningún servidor.
- Las App Actions y los comandos mediante el Asistente de Google son procesados por Google Assistant; Treno solo recibe la acción/orden resultante.

## 4. Exportaciones y copias

- “Exportar backup (JSON)”, “Exportar historial (CSV)” y “Exportar nutrición (CSV)” los inicia el usuario y guardan el archivo donde el usuario elija (selector del sistema). Compartir o almacenar ese archivo fuera del teléfono es decisión y responsabilidad del usuario.
- “Restaurar última copia local” e “Importar backup” leen archivos elegidos por el usuario.
- **Borrar todos los datos** elimina la base de datos, preferencias y copias locales de la app y la deja como recién instalada.

## 5. Búsqueda de alimentos y Open Food Facts

- Las búsquedas de alimentos en Nutrición consultan primero la biblioteca local del teléfono y, si no hay suficientes resultados o hay conexión, envían solo el texto buscado a Open Food Facts por HTTPS. El país del perfil se usa localmente para priorizar platos y productos.
- Open Food Facts es un proyecto independiente de datos abiertos con sus propias condiciones; Treno no controla sus servidores. Los datos de productos se usan con atribución (licencia ODbL).
- Si no hay conexión o el servicio falla, se muestran los resultados guardados en el teléfono y se avisa en pantalla.

## 6. Estimaciones

Las cifras de calorías activas, IMC, % de grasa (US Navy/Deurenberg), masa muscular, 1RM, gasto diario y las calorías/macros de alimentos (incluidos los resultados de Open Food Facts) son estimaciones orientativas basadas en fórmulas y datos de terceros. No constituyen consejo médico; consulta a un profesional si lo necesitas.

## 7. Contacto y cambios

Proyecto personal: el código está en https://github.com/MauroSoriano/treno (solo código, nunca datos del usuario). Cualquier cambio en esta política se reflejará en este archivo del repositorio.
