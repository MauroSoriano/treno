# Setup del entorno — Treno (Windows)

> Estado detectado en esta máquina: **no** hay `git`, `java` ni Android SDK en el `PATH`. Sí hay `winget` v1.30 y Node.js.

## 1. Instalar herramientas

Abrir PowerShell y ejecutar:

```powershell
winget install --id Git.Git -e --source winget
winget install --id Google.AndroidStudio -e --source winget
```

- **Android Studio** incluye el JDK (JetBrains Runtime) y el Android SDK.
- Cerrar y volver a abrir la terminal después de instalar.

## 2. Verificar

```powershell
git --version

& "$env:ProgramFiles\Android\Android Studio\jbr\bin\java.exe" -version
& "$env:LOCALAPPDATA\Android\Sdk\platform-tools\adb.exe" version
```

La primera vez que se abre Android Studio hay que completar el asistente y dejar que descargue el SDK (API 36) y un emulador (Pixel 8, API 36).

## 3. Conectar el repo de GitHub

El repositorio ya existe y solo tiene un `README.md`:

https://github.com/MauroSoriano/treno

Desde esta carpeta (`App Fitness`, que ya contiene `docs/`):

```powershell
git init
git branch -M main
git remote add origin https://github.com/MauroSoriano/treno.git
git pull origin main --allow-unrelated-histories
```

Si aparece un conflicto en `README.md`, quedarse con la versión local (la de este proyecto) y continuar:

```powershell
git add .
git commit -m "docs: plan de desarrollo v0.2, mockup y guía de entorno"
git push -u origin main
```

Git pedirá autenticarse con GitHub la primera vez (Git Credential Manager).

## 4. Abrir en Android Studio

1. Abrir esta carpeta como proyecto.
2. Configurar el SDK en `Settings → Languages & Frameworks → Android SDK` (API 36).
3. Crear el módulo Android de la Fase 0:
   - Nombre: **Treno**
   - Paquete: `com.treno.app`
   - Minimum SDK: **API 26**
   - Compile/Target SDK: **API 36**
   - UI: **Jetpack Compose**

## 5. Comprobar el build (cuando exista el proyecto)

```powershell
.\gradlew.bat assembleDebug
```

Si el wrapper no existe todavía, Android Studio lo genera al sincronizar Gradle.

## 6. Emulador / dispositivo

- Emulador recomendado: Pixel 8, Android 16 (API 36).
- Dispositivo físico: activar Opciones de desarrollador y Depuración USB.

---

## Estado del plan

- [x] Plan v0.2 con decisiones aprobadas
- [x] Mockup visual
- [ ] Entorno instalado
- [ ] Repo conectado y primer push
- [ ] Fase 0: scaffold + design system
