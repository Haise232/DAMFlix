package com.example.damflix8.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.damflix8.R
import com.example.damflix8.model.PeliculaCloud
import com.example.damflix8.model.peliculasEjemplo
import com.example.damflix8.ui.theme.DAMFlix8Theme
import com.example.damflix8.ui.viewmodel.FirestorePeliculaViewModel

@Composable
fun ListaPeliculasCloudScreen(
    viewModel: FirestorePeliculaViewModel,
    onPeliculaClick: (String) -> Unit,
    onEditarClick: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val peliculas by viewModel.listaPeliculas.collectAsStateWithLifecycle()

    // Película que se quiere borrar (si no es null se muestra el diálogo)
    var peliculaABorrar by remember { mutableStateOf<PeliculaCloud?>(null) }

    ListaPeliculasCloud(
        peliculas = peliculas,
        onPeliculaClick = onPeliculaClick,
        onToggleFavorito = { pelicula -> viewModel.conmutarFavorito(pelicula) },
        onEditarClick = onEditarClick,
        onEliminarClick = { pelicula -> peliculaABorrar = pelicula },
        modifier = modifier
    )

    peliculaABorrar?.let { pelicula ->
        AlertDialog(
            onDismissRequest = { peliculaABorrar = null },
            title = { Text(stringResource(R.string.dialogo_borrar_titulo)) },
            text = { Text(stringResource(R.string.dialogo_borrar_texto, pelicula.titulo)) },
            confirmButton = {
                TextButton(onClick = {
                    viewModel.borrarPelicula(pelicula.id)
                    peliculaABorrar = null
                }) {
                    Text(stringResource(R.string.btn_eliminar))
                }
            },
            dismissButton = {
                TextButton(onClick = { peliculaABorrar = null }) {
                    Text(stringResource(R.string.btn_cancelar))
                }
            }
        )
    }
}

@Composable
fun ListaPeliculasCloud(
    peliculas: List<PeliculaCloud>,
    onPeliculaClick: (String) -> Unit,
    onToggleFavorito: (PeliculaCloud) -> Unit,
    onEditarClick: (String) -> Unit,
    onEliminarClick: (PeliculaCloud) -> Unit,
    modifier: Modifier = Modifier,
) {
    if (peliculas.isEmpty()) {
        Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Text(stringResource(R.string.msg_catalogo_vacio))
        }
        return
    }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        items(items = peliculas, key = { it.id }) { pelicula ->
            TarjetaPeliculaCloud(
                pelicula = pelicula,
                onClick = { onPeliculaClick(pelicula.id) },
                onToggleFavorito = { onToggleFavorito(pelicula) },
                onEditarClick = { onEditarClick(pelicula.id) },
                onEliminarClick = { onEliminarClick(pelicula) }
            )
        }
    }
}

@Composable
fun TarjetaPeliculaCloud(
    pelicula: PeliculaCloud,
    onClick: () -> Unit,
    onToggleFavorito: () -> Unit,
    onEditarClick: () -> Unit,
    onEliminarClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Card(
        onClick = onClick,
        modifier = modifier.fillMaxWidth(),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
    ) {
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
                    style = MaterialTheme.typography.bodySmall,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = stringResource(if (pelicula.esVista) R.string.estado_vista else R.string.estado_pendiente),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.secondary
                )
            }
            IconButton(onClick = onToggleFavorito) {
                Icon(
                    imageVector = if (pelicula.esFavorita) Icons.Filled.Favorite else Icons.Outlined.FavoriteBorder,
                    contentDescription = stringResource(
                        if (pelicula.esFavorita) R.string.quitar_favorito else R.string.marcar_favorito
                    ),
                    tint = if (pelicula.esFavorita) Color.Red else Color.Gray
                )
            }
            IconButton(onClick = onEditarClick) {
                Icon(
                    imageVector = Icons.Filled.Edit,
                    contentDescription = stringResource(R.string.desc_editar)
                )
            }
            IconButton(onClick = onEliminarClick) {
                Icon(
                    imageVector = Icons.Filled.Delete,
                    contentDescription = stringResource(R.string.desc_eliminar),
                    tint = MaterialTheme.colorScheme.error
                )
            }
        }
    }
}

// Cuadrado con la primera letra del título (como en el catálogo de la fase anterior)
@Composable
fun InicialPelicula(titulo: String, modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .size(48.dp)
            .clip(RoundedCornerShape(8.dp))
            .background(MaterialTheme.colorScheme.primaryContainer),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = titulo.take(1).uppercase(),
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onPrimaryContainer
        )
    }
}

// Las series de TVMaze sin fecha llegan con año 0, en ese caso no se muestra
@Composable
fun textoDirectorAnio(pelicula: PeliculaCloud): String =
    if (pelicula.anio > 0) {
        stringResource(R.string.director_anio, pelicula.director, pelicula.anio)
    } else {
        pelicula.director
    }

@Preview(showBackground = true)
@Composable
fun TarjetaPeliculaCloudPreview() {
    DAMFlix8Theme {
        TarjetaPeliculaCloud(
            pelicula = peliculasEjemplo[1],
            onClick = {}, onToggleFavorito = {}, onEditarClick = {}, onEliminarClick = {}
        )
    }
}

@Preview(showBackground = true)
@Composable
fun ListaPeliculasCloudPreview() {
    DAMFlix8Theme {
        ListaPeliculasCloud(
            peliculas = peliculasEjemplo,
            onPeliculaClick = {}, onToggleFavorito = {}, onEditarClick = {}, onEliminarClick = {}
        )
    }
}

@Preview(showBackground = true)
@Composable
fun ListaPeliculasCloudVaciaPreview() {
    DAMFlix8Theme {
        ListaPeliculasCloud(
            peliculas = emptyList(),
            onPeliculaClick = {}, onToggleFavorito = {}, onEditarClick = {}, onEliminarClick = {}
        )
    }
}
