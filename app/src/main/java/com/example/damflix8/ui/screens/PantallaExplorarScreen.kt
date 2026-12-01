package com.example.damflix8.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.damflix8.R
import com.example.damflix8.model.PeliculaCloud
import com.example.damflix8.model.peliculasEjemplo
import com.example.damflix8.ui.theme.DAMFlix8Theme
import com.example.damflix8.ui.viewmodel.ExplorarUiState
import com.example.damflix8.ui.viewmodel.ExplorarViewModel

@Composable
fun PantallaExplorarScreen(
    viewModel: ExplorarViewModel,
    onPeliculaImportada: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    PantallaExplorar(
        uiState = uiState,
        onBuscar = { texto -> viewModel.buscarOnline(texto) },
        onReintentar = { viewModel.reintentar() },
        onImportar = { pelicula ->
            viewModel.importarAFirestore(pelicula)
            onPeliculaImportada()
        },
        modifier = modifier
    )
}

@Composable
fun PantallaExplorar(
    uiState: ExplorarUiState,
    onBuscar: (String) -> Unit,
    onReintentar: () -> Unit,
    onImportar: (PeliculaCloud) -> Unit,
    modifier: Modifier = Modifier,
) {
    var textoBusqueda by rememberSaveable { mutableStateOf("") }
    val focusManager = LocalFocusManager.current

    // Se busca al pulsar la lupa o el botón de buscar del teclado,
    // así no se hace una petición por cada letra que se escribe
    val buscar = {
        focusManager.clearFocus()
        onBuscar(textoBusqueda)
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        OutlinedTextField(
            value = textoBusqueda,
            onValueChange = { textoBusqueda = it },
            label = { Text(stringResource(R.string.label_buscar_api)) },
            trailingIcon = {
                IconButton(onClick = buscar) {
                    Icon(Icons.Filled.Search, contentDescription = stringResource(R.string.desc_buscar))
                }
            },
            singleLine = true,
            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
            keyboardActions = KeyboardActions(onSearch = { buscar() }),
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(12.dp))

        when (uiState) {
            is ExplorarUiState.Cargando -> {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator()
                }
            }

            is ExplorarUiState.Error -> {
                Column(
                    modifier = Modifier.fillMaxSize(),
                    verticalArrangement = Arrangement.Center,
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = stringResource(uiState.mensajeResId),
                        color = MaterialTheme.colorScheme.error,
                        textAlign = TextAlign.Center
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    Button(onClick = onReintentar) {
                        Text(stringResource(R.string.btn_reintentar))
                    }
                }
            }

            is ExplorarUiState.Exito -> {
                if (uiState.peliculas.isEmpty()) {
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        Text(stringResource(R.string.msg_sin_resultados))
                    }
                } else {
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        items(uiState.peliculas) { pelicula ->
                            TarjetaPeliculaOnline(
                                pelicula = pelicula,
                                onImportar = { onImportar(pelicula) }
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun TarjetaPeliculaOnline(
    pelicula: PeliculaCloud,
    onImportar: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Card(modifier = modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            InicialPelicula(titulo = pelicula.titulo)
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = pelicula.titulo,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = textoDirectorAnio(pelicula),
                    style = MaterialTheme.typography.bodySmall
                )
            }
            Spacer(modifier = Modifier.width(8.dp))
            FilledTonalButton(onClick = onImportar) {
                Text(stringResource(R.string.btn_importar_nube))
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun ExplorarExitoPreview() {
    DAMFlix8Theme {
        PantallaExplorar(
            uiState = ExplorarUiState.Exito(peliculasEjemplo),
            onBuscar = {}, onReintentar = {}, onImportar = {}
        )
    }
}

@Preview(showBackground = true)
@Composable
fun ExplorarErrorPreview() {
    DAMFlix8Theme {
        PantallaExplorar(
            uiState = ExplorarUiState.Error(R.string.error_sin_conexion),
            onBuscar = {}, onReintentar = {}, onImportar = {}
        )
    }
}
