package com.example.damflix8.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.damflix8.R
import com.example.damflix8.model.PeliculaCloud
import com.example.damflix8.model.peliculasEjemplo
import com.example.damflix8.ui.theme.DAMFlix8Theme
import com.example.damflix8.ui.viewmodel.FirestorePeliculaViewModel

@Composable
fun DetallePeliculaCloudScreen(
    peliculaId: String,
    viewModel: FirestorePeliculaViewModel,
    onVolver: () -> Unit,
    modifier: Modifier = Modifier,
) {
    // Se consulta el documento en Firestore al entrar en la pantalla
    LaunchedEffect(peliculaId) {
        viewModel.cargarPeliculaPorId(peliculaId)
    }

    val pelicula by viewModel.peliculaSeleccionada.collectAsStateWithLifecycle()

    DetallePeliculaCloud(
        pelicula = pelicula,
        onVolver = onVolver,
        modifier = modifier
    )
}

@Composable
fun DetallePeliculaCloud(
    pelicula: PeliculaCloud?,
    onVolver: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        Button(onClick = onVolver) {
            Icon(
                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                contentDescription = null
            )
            Text(
                text = stringResource(R.string.btn_volver),
                modifier = Modifier.padding(start = 8.dp)
            )
        }

        Spacer(modifier = Modifier.height(16.dp))

        if (pelicula == null) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    CircularProgressIndicator()
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(text = stringResource(R.string.detalle_cargando))
                }
            }
        } else {
            TarjetaDetalleCloud(pelicula = pelicula)
        }
    }
}

@Composable
fun TarjetaDetalleCloud(
    pelicula: PeliculaCloud,
    modifier: Modifier = Modifier,
) {
    Card(
        modifier = modifier.fillMaxWidth(),
        elevation = CardDefaults.cardElevation(defaultElevation = 6.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.primaryContainer
        )
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Text(
                text = pelicula.titulo,
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onPrimaryContainer
            )
            HorizontalDivider()
            Text(
                text = stringResource(R.string.detalle_director, pelicula.director),
                style = MaterialTheme.typography.bodyLarge
            )
            if (pelicula.anio > 0) {
                Text(
                    text = stringResource(R.string.detalle_anio, pelicula.anio),
                    style = MaterialTheme.typography.bodyMedium
                )
            }
            Text(
                text = stringResource(
                    R.string.detalle_estado,
                    stringResource(if (pelicula.esVista) R.string.estado_vista else R.string.estado_pendiente)
                ),
                style = MaterialTheme.typography.bodyMedium
            )
            if (pelicula.esFavorita) {
                Text(
                    text = stringResource(R.string.detalle_favorita),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.primary
                )
            }
            if (pelicula.posterUrl.isNotBlank()) {
                Text(
                    text = stringResource(R.string.detalle_importada),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.secondary
                )
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun DetalleCloudCargandoPreview() {
    DAMFlix8Theme {
        DetallePeliculaCloud(pelicula = null, onVolver = {})
    }
}

@Preview(showBackground = true)
@Composable
fun DetalleCloudPreview() {
    DAMFlix8Theme {
        DetallePeliculaCloud(pelicula = peliculasEjemplo[1], onVolver = {})
    }
}
