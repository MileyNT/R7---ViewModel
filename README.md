# R7 — ViewModel: lista de tareas

**Materia:** Programación para Dispositivos Móviles · CUVALLES, UdeG
**Profesor:** Jorge Ernesto Castillo Rizo

App Android con Jetpack Compose y Material 3 que gestiona una lista de
tareas con un **ViewModel** y **StateFlow**.

## Qué hace

- **Agregar** tareas desde el campo de texto (botón *Agregar* o tecla Enter).
- **Marcar como completada** con el checkbox (el título se tacha).
- **Editar** el título de una tarea (icono de lápiz, diálogo de edición).
- **Eliminar** tareas (icono de papelera) y **limpiar completadas**.
- **Contadores** de total, pendientes y completadas, con barra de avance.
- **Filtros:** Todas / Pendientes / Completadas.
- **Validaciones:** no permite tareas vacías ni duplicadas (sin
  distinguir mayúsculas/minúsculas); el error se muestra con un Snackbar.
- Viene con 5 tareas de ejemplo precargadas (2 ya completadas).
- El estado vive en el ViewModel, así que **la lista sobrevive a la
  rotación** del teléfono.

## Archivos principales

- `app/src/main/java/com/example/r7viewmodel/MainActivity.kt` — actividad
  principal, aplica el tema y muestra la pantalla.
- `app/src/main/java/com/example/r7viewmodel/model/Tarea.kt` — modelo
  de datos (`id`, `titulo`, `completada`).
- `app/src/main/java/com/example/r7viewmodel/viewmodel/TareasViewModel.kt`
  — toda la lógica: lista en `StateFlow`, agregar, eliminar, completar,
  editar, limpiar completadas y validaciones.
- `app/src/main/java/com/example/r7viewmodel/ui/TareasScreen.kt` — pantalla
  en Compose, conectada con `viewModel()` y `collectAsState()`.
- `app/src/main/java/com/example/r7viewmodel/ui/theme/` — tema Material 3
  (colores morados, tipografía).

## Cómo abrirlo y correrlo

1. En Android Studio: **File → Open** y elige esta carpeta
   (`R7---ViewModel`).
2. Espera a que termine el **Sync de Gradle**.
3. Corre la app con **Run** (emulador o dispositivo físico).

Versiones: AGP 8.2.2, Kotlin 1.9.24, Compose BOM 2024.09.00,
compileSdk / targetSdk 34, minSdk 24, Java 17.
