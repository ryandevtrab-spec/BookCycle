package br.com.projetolista.bookcycle.apiConsume

import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import okhttp3.OkHttpClient
import java.util.concurrent.TimeUnit

object RetrofitClient  {

    private const val BASE_URL =
        "https://buddy-dissuade-junkman.ngrok-free.dev/"
    private val okHttpClient = OkHttpClient.Builder()
        .connectTimeout(60, TimeUnit.SECONDS) // Tempo para conectar ao servidor
        .readTimeout(60, TimeUnit.SECONDS)    // Tempo esperando a resposta da API
        .writeTimeout(60, TimeUnit.SECONDS)   // Tempo permitido para enviar os arquivos (upload)
        .build()

    val api: ApiService by lazy {
        Retrofit.Builder()
            .baseUrl(BASE_URL)
            .client(okHttpClient)
            .addConverterFactory(
                GsonConverterFactory.create()
            )
            .build()
            .create(ApiService::class.java)
    }
}