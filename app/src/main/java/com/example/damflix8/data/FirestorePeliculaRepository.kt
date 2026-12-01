package com.example.damflix8.data

import com.example.damflix8.model.PeliculaCloud
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await

class FirestorePeliculaRepository(
    private val db: FirebaseFirestore = FirebaseFirestore.getInstance()
) {

    private val coleccionPeliculas = db.collection("peliculas")

    // READ: el listener avisa cada vez que cambia algo en la colección
    // y callbackFlow lo convierte en un Flow que puede observar el ViewModel
    fun observarPeliculas(): Flow<List<PeliculaCloud>> = callbackFlow {
        val listener = coleccionPeliculas.addSnapshotListener { snapshot, error ->
            if (error != null) {
                close(error)
                return@addSnapshotListener
            }
            val lista = snapshot?.toObjects(PeliculaCloud::class.java).orEmpty()
            trySend(lista)
        }
        // Cuando nadie escucha el Flow se quita el listener
        awaitClose { listener.remove() }
    }

    // READ: una sola película por su id de documento
    suspend fun obtenerPorId(id: String): PeliculaCloud? {
        if (id.isBlank()) return null
        val documento = coleccionPeliculas.document(id).get().await()
        return documento.toObject(PeliculaCloud::class.java)
    }

    // CREATE: Firestore genera el id del documento
    suspend fun guardarPelicula(pelicula: PeliculaCloud) {
        coleccionPeliculas.add(pelicula).await()
    }

    // UPDATE parcial: solo se cambia el campo esFavorita
    suspend fun conmutarFavorito(pelicula: PeliculaCloud) {
        if (pelicula.id.isNotBlank()) {
            coleccionPeliculas.document(pelicula.id)
                .update("esFavorita", !pelicula.esFavorita)
                .await()
        }
    }

    // UPDATE completo: se sobrescribe el documento con los datos editados
    suspend fun actualizarPelicula(pelicula: PeliculaCloud) {
        if (pelicula.id.isNotBlank()) {
            coleccionPeliculas.document(pelicula.id)
                .set(pelicula)
                .await()
        }
    }

    // DELETE
    suspend fun eliminarPelicula(peliculaId: String) {
        if (peliculaId.isNotBlank()) {
            coleccionPeliculas.document(peliculaId).delete().await()
        }
    }
}
