package com.example.damflix8.data.remote

import com.example.damflix8.model.PeliculaCloud
import com.google.gson.annotations.SerializedName

// Lo que devuelve TVMaze para cada serie (solo los campos que usamos)
data class PeliculaDto(
    @SerializedName("id") val remoteId: Int,
    @SerializedName("name") val name: String,
    @SerializedName("premiered") val premiered: String?, // viene como "YYYY-MM-DD"
    @SerializedName("network") val network: NetworkDto?,
    @SerializedName("image") val image: ImageDto?,
)

data class NetworkDto(
    @SerializedName("name") val name: String?,
)

data class ImageDto(
    @SerializedName("medium") val medium: String?,
    @SerializedName("original") val original: String?,
)

// La búsqueda (/search/shows) devuelve cada serie dentro de "show"
data class SearchResultDto(
    @SerializedName("score") val score: Double,
    @SerializedName("show") val show: PeliculaDto,
)

// Mapper: pasa del JSON de TVMaze a nuestro modelo PeliculaCloud
fun PeliculaDto.toDomain(): PeliculaCloud {
    val anioEstreno = premiered?.take(4)?.toIntOrNull() ?: 0
    // TVMaze no da director, así que se guarda la cadena que la emite
    val cadena = network?.name ?: "Streaming"

    return PeliculaCloud(
        titulo = name.trim(),
        director = cadena,
        anio = anioEstreno,
        posterUrl = image?.medium.orEmpty()
    )
}
