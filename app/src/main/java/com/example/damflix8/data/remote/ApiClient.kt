package com.example.damflix8.data.remote

import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

// Singleton: Retrofit se crea una sola vez, la primera vez que se usa
object ApiClient {

    private const val BASE_URL = "https://api.tvmaze.com/"

    val apiService: PeliculaApiService by lazy {
        Retrofit.Builder()
            .baseUrl(BASE_URL)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(PeliculaApiService::class.java)
    }
}
