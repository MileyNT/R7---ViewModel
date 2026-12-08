package com.example.r7viewmodel.viewmodel

import androidx.lifecycle.ViewModel
import com.example.r7viewmodel.model.Tarea
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

/**
 * ViewModel de la lista de tareas (R7 - ViewModel).
 *
 * Toda la logica vive aqui: la UI solo observa el estado y llama a
 * estas funciones. Como el ViewModel sobrevive a los cambios de
 * configuracion, la lista NO se pierde al girar el telefono
 * (rotacion), a diferencia del estado guardado solo con remember.
 *
 * El estado se expone con StateFlow y la UI lo recoge con
 * collectAsState(), asi cada cambio actualiza la pantalla solo.
 */
class TareasViewModel : ViewModel() {

    // Contador para dar un id unico a cada tarea nueva.
    private var siguienteId = 6L

    // Lista de tareas. Es privada y mutable; afuera solo se ve
    // la version de solo lectura (_tareas / tareas).
    private val _tareas = MutableStateFlow(
        listOf(
            Tarea(id = 1L, titulo = "Repasar ViewModel y StateFlow", completada = true),
            Tarea(id = 2L, titulo = "Terminar la tarea R7 de Moviles", completada = false),
            Tarea(id = 3L, titulo = "Estudiar Jetpack Compose", completada = false),
            Tarea(id = 4L, titulo = "Hacer la practica de Android Studio", completada = false),
            Tarea(id = 5L, titulo = "Revisar las fechas de Moodle", completada = true)
        )
    )
    val tareas: StateFlow<List<Tarea>> = _tareas.asStateFlow()

    // Mensaje de validacion para la UI (null = sin mensaje).
    // Se muestra con Snackbar y se limpia al mostrarse.
    private val _mensaje = MutableStateFlow<String?>(null)
    val mensaje: StateFlow<String?> = _mensaje.asStateFlow()

    /**
     * Agrega una tarea nueva.
     * Validaciones: no se aceptan tareas vacias ni duplicadas
     * (sin distinguir mayusculas/minusculas ni espacios de sobra).
     *
     * @return true si la tarea se agrego, false si fallo la validacion.
     */
    fun agregarTarea(tituloSinValidar: String): Boolean {
        val titulo = tituloSinValidar.trim()
        if (titulo.isEmpty()) {
            _mensaje.value = "Escribe una tarea antes de agregar."
            return false
        }
        if (_tareas.value.any { it.titulo.equals(titulo, ignoreCase = true) }) {
            _mensaje.value = "Esa tarea ya existe en la lista."
            return false
        }
        _tareas.update { lista ->
            lista + Tarea(id = siguienteId++, titulo = titulo)
        }
        return true
    }

    /** Marca una tarea como completada o la regresa a pendiente. */
    fun cambiarCompletada(id: Long) {
        _tareas.update { lista ->
            lista.map { tarea ->
                if (tarea.id == id) tarea.copy(completada = !tarea.completada) else tarea
            }
        }
    }

    /** Elimina una tarea de la lista. */
    fun eliminarTarea(id: Long) {
        _tareas.update { lista -> lista.filterNot { it.id == id } }
    }

    /**
     * Edita el titulo de una tarea existente.
     * Aplica las mismas validaciones que al agregar: ni vacio
     * ni duplicado de otra tarea distinta a esta.
     *
     * @return true si se guardo el cambio, false si fallo la validacion.
     */
    fun editarTarea(id: Long, nuevoTituloSinValidar: String): Boolean {
        val nuevoTitulo = nuevoTituloSinValidar.trim()
        if (nuevoTitulo.isEmpty()) {
            _mensaje.value = "El titulo no puede quedar vacio."
            return false
        }
        if (_tareas.value.any { it.id != id && it.titulo.equals(nuevoTitulo, ignoreCase = true) }) {
            _mensaje.value = "Ya existe otra tarea con ese titulo."
            return false
        }
        _tareas.update { lista ->
            lista.map { tarea ->
                if (tarea.id == id) tarea.copy(titulo = nuevoTitulo) else tarea
            }
        }
        return true
    }

    /** Borra todas las tareas ya completadas. */
    fun limpiarCompletadas() {
        _tareas.update { lista -> lista.filterNot { it.completada } }
    }

    /** Limpia el mensaje de validacion (despues de mostrarlo). */
    fun limpiarMensaje() {
        _mensaje.value = null
    }
}
