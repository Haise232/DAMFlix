package com.example.damflix8.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.example.damflix8.data.FirestorePeliculaRepository

class ExplorarViewModelFactory(
    private val firestoreRepository: FirestorePeliculaRepository
) : ViewModelProvider.Factory {

    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(ExplorarViewModel::class.java)) {
            return ExplorarViewModel(firestoreRepository) as T
        }
        throw IllegalArgumentException("Clase ViewModel no reconocida por la fábrica: ${modelClass.name}")
    }
}
