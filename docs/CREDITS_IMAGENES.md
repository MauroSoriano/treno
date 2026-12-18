# Créditos de imágenes

Las imágenes guía de los ejercicios del catálogo inicial provienen de:

- **Free Exercise DB** — https://github.com/yuhonas/free-exercise-db
- Licencia: **The Unlicense** (dominio público). Se permite copiar, modificar, publicar, usar, compilar, vender y distribuir libremente.
- Se incluyen recortadas/redimensionadas a 480 px de ancho y convertidas a WebP para reducir el tamaño del APK.
- El mapeo entre el nombre en español de cada ejercicio y su entrada original está en `app/src/main/java/com/treno/app/data/seed/ExerciseImages.kt`.
- «Burpees» usa la imagen de *Freehand Jump Squat* (la base no tiene foto propia de burpees).

## Datos de alimentos

- **Open Food Facts** — https://world.openfoodfacts.org — datos abiertos de productos alimenticios bajo licencia **Open Database License (ODbL)**. Treno consulta su API pública para la búsqueda de alimentos y guarda los resultados en la caché local del dispositivo con la etiqueta «Open Food Facts».
- La biblioteca local de alimentos y platos típicos (Colombia, México, España y básicos) es una tabla orientativa propia de Treno con valores aproximados por 100 g; no sustituye la información nutricional de cada etiqueta.
