package com.example.r7viewmodel.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.PendingActions
import androidx.compose.material.icons.filled.TaskAlt
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.r7viewmodel.model.Tarea
import com.example.r7viewmodel.viewmodel.TareasViewModel

/** Filtro de la lista: todas, solo pendientes o solo completadas. */
private enum class Filtro { TODAS, PENDIENTES, COMPLETADAS }

/**
 * Pantalla principal: lista de tareas gestionada por el ViewModel.
 *
 * La UI observa [TareasViewModel.tareas] con collectAsState() y solo
 * llama a sus funciones (agregar, cambiarCompletada, editar,
 * eliminar). El estado vive en el ViewModel, asi que sobrevive a
 * la rotacion del telefono.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TareasScreen(viewModel: TareasViewModel = viewModel()) {
    val tareas by viewModel.tareas.collectAsState()
    val mensaje by viewModel.mensaje.collectAsState()
    val snackbarHostState = remember { SnackbarHostState() }

    var textoNueva by remember { mutableStateOf("") }
    var filtro by remember { mutableStateOf(Filtro.TODAS) }
    var tareaAEditar by remember { mutableStateOf<Tarea?>(null) }
    var textoEdicion by remember { mutableStateOf("") }

    // Cuando el ViewModel pone un mensaje de validacion, se muestra
    // en el Snackbar y luego se limpia para no repetirlo.
    LaunchedEffect(mensaje) {
        mensaje?.let {
            snackbarHostState.showSnackbar(it)
            viewModel.limpiarMensaje()
        }
    }

    val total = tareas.size
    val completadas = tareas.count { it.completada }
    val pendientes = total - completadas
    val progreso = if (total == 0) 0f else completadas.toFloat() / total

    val tareasVisibles = when (filtro) {
        Filtro.TODAS -> tareas
        Filtro.PENDIENTES -> tareas.filter { !it.completada }
        Filtro.COMPLETADAS -> tareas.filter { it.completada }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Mis tareas") },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                    titleContentColor = MaterialTheme.colorScheme.onPrimaryContainer
                )
            )
        },
        snackbarHost = { SnackbarHost(snackbarHostState) }
    ) { paddingInterno ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingInterno)
                .padding(horizontal = 16.dp, vertical = 12.dp)
        ) {
            // Contadores: total, pendientes y completadas.
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Contador(
                    modifier = Modifier.weight(1f),
                    icono = Icons.Filled.TaskAlt,
                    numero = total.toString(),
                    etiqueta = "Total"
                )
                Contador(
                    modifier = Modifier.weight(1f),
                    icono = Icons.Filled.PendingActions,
                    numero = pendientes.toString(),
                    etiqueta = "Pendientes"
                )
                Contador(
                    modifier = Modifier.weight(1f),
                    icono = Icons.Filled.CheckCircle,
                    numero = completadas.toString(),
                    etiqueta = "Completadas"
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Barra de avance de las tareas completadas.
            LinearProgressIndicator(
                progress = { progreso },
                modifier = Modifier.fillMaxWidth()
            )
            Text(
                text = if (total == 0) {
                    "Sin tareas por ahora"
                } else {
                    "$completadas de $total tareas completadas"
                },
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(top = 4.dp)
            )

            Spacer(modifier = Modifier.height(16.dp))

            // Campo para escribir la tarea + boton agregar.
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                OutlinedTextField(
                    value = textoNueva,
                    onValueChange = { textoNueva = it },
                    label = { Text("Nueva tarea") },
                    placeholder = { Text("Ej. Estudiar Compose") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
                    keyboardActions = KeyboardActions(
                        onDone = {
                            if (viewModel.agregarTarea(textoNueva)) textoNueva = ""
                        }
                    ),
                    modifier = Modifier.weight(1f)
                )
                Button(
                    onClick = {
                        if (viewModel.agregarTarea(textoNueva)) textoNueva = ""
                    }
                ) {
                    Icon(Icons.Filled.Add, contentDescription = null)
                    Text("Agregar")
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Filtros: todas / pendientes / completadas.
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                FilterChip(
                    selected = filtro == Filtro.TODAS,
                    onClick = { filtro = Filtro.TODAS },
                    label = { Text("Todas") }
                )
                FilterChip(
                    selected = filtro == Filtro.PENDIENTES,
                    onClick = { filtro = Filtro.PENDIENTES },
                    label = { Text("Pendientes") }
                )
                FilterChip(
                    selected = filtro == Filtro.COMPLETADAS,
                    onClick = { filtro = Filtro.COMPLETADAS },
                    label = { Text("Completadas") }
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Lista de tareas.
            if (tareasVisibles.isEmpty()) {
                Text(
                    text = when {
                        total == 0 -> "No hay tareas. ¡Agrega la primera arriba!"
                        filtro == Filtro.PENDIENTES -> "No hay tareas pendientes. ¡Bien hecho!"
                        filtro == Filtro.COMPLETADAS -> "Aun no completas ninguna tarea."
                        else -> "No hay tareas para mostrar."
                    },
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(vertical = 24.dp)
                )
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(tareasVisibles, key = { it.id }) { tarea ->
                        TarjetaTarea(
                            tarea = tarea,
                            onCambiarCompletada = { viewModel.cambiarCompletada(tarea.id) },
                            onEliminar = { viewModel.eliminarTarea(tarea.id) },
                            onEditar = {
                                tareaAEditar = tarea
                                textoEdicion = tarea.titulo
                            }
                        )
                    }
                }
            }

            // Boton para limpiar las completadas, solo si hay alguna.
            if (completadas > 0) {
                Spacer(modifier = Modifier.height(12.dp))
                TextButton(
                    onClick = { viewModel.limpiarCompletadas() },
                    modifier = Modifier.align(Alignment.CenterHorizontally)
                ) {
                    Text("Limpiar completadas ($completadas)")
                }
            }
        }
    }

    // Dialogo para editar el titulo de una tarea.
    tareaAEditar?.let { tarea ->
        AlertDialog(
            onDismissRequest = { tareaAEditar = null },
            title = { Text("Editar tarea") },
            text = {
                OutlinedTextField(
                    value = textoEdicion,
                    onValueChange = { textoEdicion = it },
                    label = { Text("Titulo de la tarea") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (viewModel.editarTarea(tarea.id, textoEdicion)) {
                            tareaAEditar = null
                        }
                    }
                ) { Text("Guardar") }
            },
            dismissButton = {
                TextButton(onClick = { tareaAEditar = null }) { Text("Cancelar") }
            }
        )
    }
}

/** Tarjeta con contador: icono, numero grande y etiqueta. */
@Composable
private fun Contador(
    modifier: Modifier = Modifier,
    icono: androidx.compose.ui.graphics.vector.ImageVector,
    numero: String,
    etiqueta: String
) {
    Card(
        modifier = modifier,
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.secondaryContainer
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Icon(
                imageVector = icono,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSecondaryContainer
            )
            Text(
                text = numero,
                style = MaterialTheme.typography.headlineSmall,
                color = MaterialTheme.colorScheme.onSecondaryContainer
            )
            Text(
                text = etiqueta,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSecondaryContainer
            )
        }
    }
}

/** Una fila de la lista: checkbox, titulo, editar y eliminar. */
@Composable
private fun TarjetaTarea(
    tarea: Tarea,
    onCambiarCompletada: () -> Unit,
    onEliminar: () -> Unit,
    onEditar: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Checkbox(
                checked = tarea.completada,
                onCheckedChange = { onCambiarCompletada() }
            )
            Text(
                text = tarea.titulo,
                style = MaterialTheme.typography.bodyLarge.copy(
                    textDecoration = if (tarea.completada) {
                        TextDecoration.LineThrough
                    } else {
                        TextDecoration.None
                    }
                ),
                color = if (tarea.completada) {
                    MaterialTheme.colorScheme.onSurfaceVariant
                } else {
                    MaterialTheme.colorScheme.onSurface
                },
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f)
            )
            IconButton(onClick = onEditar) {
                Icon(Icons.Filled.Edit, contentDescription = "Editar tarea")
            }
            IconButton(onClick = onEliminar) {
                Icon(
                    Icons.Filled.Delete,
                    contentDescription = "Eliminar tarea",
                    tint = MaterialTheme.colorScheme.error
                )
            }
        }
    }
}
