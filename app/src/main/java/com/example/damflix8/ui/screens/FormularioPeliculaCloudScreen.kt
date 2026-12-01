package com.example.damflix8.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Checkbox
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.damflix8.R
import com.example.damflix8.ui.viewmodel.FirestorePeliculaViewModel

// Mismo formulario para dar de alta (peliculaId vacío) y para editar (peliculaId con valor)
@Composable
fun FormularioPeliculaCloudScreen(
    viewModel: FirestorePeliculaViewModel,
    onOperacionCompletada: () -> Unit,
    modifier: Modifier = Modifier,
    peliculaId: String = "",
) {
    val esModoEdicion = peliculaId.isNotBlank()
    val peliculaExistente by viewModel.peliculaSeleccionada.collectAsStateWithLifecycle()

    var titulo by rememberSaveable { mutableStateOf("") }
    var director by rememberSaveable { mutableStateOf("") }
    var anioTexto by rememberSaveable { mutableStateOf("") }
    var esVista by rememberSaveable { mutableStateOf(false) }

    // Al entrar: en edición se pide la película a Firestore, en alta se limpia
    LaunchedEffect(peliculaId) {
        if (esModoEdicion) {
            viewModel.cargarPeliculaPorId(peliculaId)
        } else {
            viewModel.limpiarSeleccion()
        }
    }

    // Cuando llega la película de Firestore se rellenan los campos
    LaunchedEffect(peliculaExistente) {
        val pelicula = peliculaExistente
        if (esModoEdicion && pelicula != null && pelicula.id == peliculaId) {
            titulo = pelicula.titulo
            director = pelicula.director
            anioTexto = if (pelicula.anio > 0) pelicula.anio.toString() else ""
            esVista = pelicula.esVista
        }
    }

    val anioValido = anioTexto.toIntOrNull()?.let { anio -> anio in 1888..2100 } ?: false
    val esFormularioValido = titulo.isNotBlank() && director.isNotBlank() && anioValido

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Text(
            text = stringResource(if (esModoEdicion) R.string.titulo_editar_pelicula else R.string.titulo_nueva_pelicula),
            style = MaterialTheme.typography.headlineMedium
        )

        OutlinedTextField(
            value = titulo,
            onValueChange = { titulo = it },
            label = { Text(stringResource(R.string.form_label_titulo)) },
            placeholder = { Text(stringResource(R.string.form_hint_titulo)) },
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )

        OutlinedTextField(
            value = director,
            onValueChange = { director = it },
            label = { Text(stringResource(R.string.form_label_director)) },
            placeholder = { Text(stringResource(R.string.form_hint_director)) },
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )

        OutlinedTextField(
            value = anioTexto,
            onValueChange = { nuevo -> anioTexto = nuevo.filter { it.isDigit() }.take(4) },
            label = { Text(stringResource(R.string.form_label_anio)) },
            placeholder = { Text(stringResource(R.string.form_hint_anio)) },
            singleLine = true,
            isError = anioTexto.isNotEmpty() && !anioValido,
            supportingText = {
                if (anioTexto.isNotEmpty() && !anioValido) Text(stringResource(R.string.form_error_anio))
            },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            modifier = Modifier.fillMaxWidth()
        )

        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.fillMaxWidth()
        ) {
            Checkbox(checked = esVista, onCheckedChange = { esVista = it })
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = stringResource(R.string.form_ya_vista),
                style = MaterialTheme.typography.bodyLarge
            )
        }

        Button(
            onClick = {
                val anio = anioTexto.toIntOrNull() ?: 0
                val pelicula = peliculaExistente
                if (esModoEdicion && pelicula != null) {
                    // copy() mantiene el id, favorita y póster
                    viewModel.editarPelicula(
                        pelicula.copy(
                            titulo = titulo.trim(),
                            director = director.trim(),
                            anio = anio,
                            esVista = esVista
                        )
                    )
                } else {
                    viewModel.crearPelicula(
                        titulo = titulo.trim(),
                        director = director.trim(),
                        anio = anio,
                        esVista = esVista
                    )
                    // Se vacía el formulario para la próxima alta
                    titulo = ""
                    director = ""
                    anioTexto = ""
                    esVista = false
                }
                onOperacionCompletada()
            },
            // En edición no se deja guardar hasta que haya llegado la película
            enabled = esFormularioValido && (!esModoEdicion || peliculaExistente != null),
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(stringResource(if (esModoEdicion) R.string.btn_actualizar else R.string.btn_guardar))
        }
    }
}
