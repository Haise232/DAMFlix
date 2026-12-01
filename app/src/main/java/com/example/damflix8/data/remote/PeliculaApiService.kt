package com.example.damflix8.data.remote

import retrofit2.http.GET
import retrofit2.http.Query

interface PeliculaApiService {

    // https://api.tvmaze.com/shows
    @GET("shows")
    suspend fun obtenerCatalogoRemoto(): List<PeliculaDto>

    // https://api.tvmaze.com/search/shows?q=batman
    @GET("search/shows")
    suspend fun buscarProducciones(@Query("q") consulta: String): List<SearchResultDto>
}
