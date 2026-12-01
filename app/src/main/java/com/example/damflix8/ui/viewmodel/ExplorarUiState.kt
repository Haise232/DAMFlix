package com.example.damflix8.ui.viewmodel

import androidx.annotation.StringRes
import com.example.damflix8.model.PeliculaCloud

// Estados posibles de la pantalla Explorar Online
sealed interface ExplorarUiState {
    data object Cargando : ExplorarUiState
    data class Exito(val peliculas: List<PeliculaCloud>) : ExplorarUiState
    data class Error(@StringRes val mensajeResId: Int) : ExplorarUiState
}
