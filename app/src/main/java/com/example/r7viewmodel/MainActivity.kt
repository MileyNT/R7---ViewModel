package com.example.r7viewmodel

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.example.r7viewmodel.ui.TareasScreen
import com.example.r7viewmodel.ui.theme.R7ViewModelTheme

/**
 * R7 - ViewModel
 * Programacion para Dispositivos Moviles
 * Universidad de Guadalajara - CUVALLES
 *
 * Lista de tareas gestionada por un ViewModel con StateFlow:
 * agregar, eliminar, marcar como completada y editar. El estado
 * sobrevive a la rotacion porque vive en el ViewModel, no en la UI.
 */
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            R7ViewModelTheme {
                TareasScreen()
            }
        }
    }
}
