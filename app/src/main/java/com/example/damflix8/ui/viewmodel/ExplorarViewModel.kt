package com.example.damflix8.ui.viewmodel

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.damflix8.R
import com.example.damflix8.data.FirestorePeliculaRepository
import com.example.damflix8.data.remote.ApiClient
import com.example.damflix8.data.remote.toDomain
import com.example.damflix8.model.PeliculaCloud
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import retrofit2.HttpException
import java.io.IOException

class ExplorarViewModel(
    private val firestoreRepository: FirestorePeliculaRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow<ExplorarUiState>(ExplorarUiState.Cargando)
    val uiState: StateFlow<ExplorarUiState> = _uiState.asStateFlow()

    // Se guarda la última búsqueda para poder reintentarla
    private var ultimaBusqueda = ""

    init {
        cargarPeliculasOnline()
    }

    fun cargarPeliculasOnline() {
        ultimaBusqueda = ""
        viewModelScope.launch {
            _uiState.value = ExplorarUiState.Cargando
            try {
                val dtos = ApiClient.apiService.obtenerCatalogoRemoto()
                _uiState.value = ExplorarUiState.Exito(dtos.map { it.toDomain() })
            } catch (e: IOException) {
                // Sin internet, modo avión, timeout...
                _uiState.value = ExplorarUiState.Error(R.string.error_sin_conexion)
            } catch (e: HttpException) {
                // El servidor responde pero con error (404, 500...)
                _uiState.value = ExplorarUiState.Error(R.string.error_servidor_http)
            }
        }
    }

    fun buscarOnline(consulta: String) {
        if (consulta.isBlank()) {
            cargarPeliculasOnline()
            return
        }
        ultimaBusqueda = consulta.trim()
        viewModelScope.launch {
            _uiState.value = ExplorarUiState.Cargando
            try {
                val resultados = ApiClient.apiService.buscarProducciones(ultimaBusqueda)
                _uiState.value = ExplorarUiState.Exito(resultados.map { it.show.toDomain() })
            } catch (e: IOException) {
                _uiState.value = ExplorarUiState.Error(R.string.error_sin_conexion)
            } catch (e: HttpException) {
                _uiState.value = ExplorarUiState.Error(R.string.error_servidor_http)
            }
        }
    }

    fun reintentar() {
        if (ultimaBusqueda.isBlank()) cargarPeliculasOnline() else buscarOnline(ultimaBusqueda)
    }

    fun importarAFirestore(pelicula: PeliculaCloud) {
        viewModelScope.launch {
            try {
                firestoreRepository.guardarPelicula(pelicula)
            } catch (e: Exception) {
                Log.e("ExplorarViewModel", "Error importando ${pelicula.titulo}", e)
            }
        }
    }
}
