package com.example.damflix8.ui.viewmodel

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.damflix8.data.FirestorePeliculaRepository
import com.example.damflix8.model.PeliculaCloud
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

private const val TAG = "FirestoreViewModel"

class FirestorePeliculaViewModel(
    private val repository: FirestorePeliculaRepository
) : ViewModel() {

    // Lista en tiempo real: si se cambia algo en Firestore se actualiza sola
    val listaPeliculas: StateFlow<List<PeliculaCloud>> = repository.observarPeliculas()
        .catch { e ->
            Log.e(TAG, "Error escuchando la colección", e)
            emit(emptyList())
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    // Película que se está viendo en el detalle o editando en el formulario
    private val _peliculaSeleccionada = MutableStateFlow<PeliculaCloud?>(null)
    val peliculaSeleccionada: StateFlow<PeliculaCloud?> = _peliculaSeleccionada.asStateFlow()

    fun cargarPeliculaPorId(id: String) {
        // Se limpia antes para no enseñar la película anterior mientras carga
        _peliculaSeleccionada.value = null
        if (id.isBlank()) return

        viewModelScope.launch {
            try {
                _peliculaSeleccionada.value = repository.obtenerPorId(id)
            } catch (e: Exception) {
                Log.e(TAG, "Error cargando la película $id", e)
            }
        }
    }

    fun limpiarSeleccion() {
        _peliculaSeleccionada.value = null
    }

    fun crearPelicula(titulo: String, director: String, anio: Int, esVista: Boolean) {
        viewModelScope.launch {
            try {
                repository.guardarPelicula(
                    PeliculaCloud(
                        titulo = titulo,
                        director = director,
                        anio = anio,
                        esVista = esVista
                    )
                )
            } catch (e: Exception) {
                Log.e(TAG, "Error guardando la película", e)
            }
        }
    }

    fun editarPelicula(peliculaEditada: PeliculaCloud) {
        viewModelScope.launch {
            try {
                repository.actualizarPelicula(peliculaEditada)
            } catch (e: Exception) {
                Log.e(TAG, "Error actualizando la película", e)
            }
        }
    }

    fun conmutarFavorito(pelicula: PeliculaCloud) {
        viewModelScope.launch {
            try {
                repository.conmutarFavorito(pelicula)
            } catch (e: Exception) {
                Log.e(TAG, "Error cambiando favorito", e)
            }
        }
    }

    fun borrarPelicula(peliculaId: String) {
        viewModelScope.launch {
            try {
                repository.eliminarPelicula(peliculaId)
            } catch (e: Exception) {
                Log.e(TAG, "Error eliminando la película", e)
            }
        }
    }
}
