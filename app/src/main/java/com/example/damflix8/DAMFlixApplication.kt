package com.example.damflix8

import android.app.Application
import com.example.damflix8.data.FirestorePeliculaRepository

class DAMFlixApplication : Application() {

    // Se crea la primera vez que se accede y se reutiliza después (Singleton)
    val firestoreRepository by lazy { FirestorePeliculaRepository() }
}
