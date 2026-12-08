package com.example.r7viewmodel.model

/**
 * Una tarea de la lista.
 *
 * @param id identificador unico (lo genera el ViewModel).
 * @param titulo texto de la tarea, sin espacios al inicio ni al final.
 * @param completada true cuando la tarea ya se marco como hecha.
 */
data class Tarea(
    val id: Long,
    val titulo: String,
    val completada: Boolean = false
)
