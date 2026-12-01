package com.example.damflix8.model

import com.google.firebase.firestore.DocumentId

// Documento de la colección "peliculas" en Firestore.
// Todos los campos llevan valor por defecto porque Firestore necesita
// un constructor vacío para convertir el documento en objeto.
data class PeliculaCloud(
    @DocumentId val id: String = "",
    val titulo: String = "",
    val director: String = "",
    val anio: Int = 0,
    val esVista: Boolean = false,
    val esFavorita: Boolean = false,
    val posterUrl: String = "",
)

/** Películas de ejemplo solo para las previews. */
val peliculasEjemplo = listOf(
    PeliculaCloud(id = "1", titulo = "Inception", director = "Christopher Nolan", anio = 2010, esVista = true),
    PeliculaCloud(id = "2", titulo = "Interstellar", director = "Christopher Nolan", anio = 2014, esFavorita = true),
    PeliculaCloud(id = "3", titulo = "Breaking Bad", director = "AMC", anio = 2008),
)
