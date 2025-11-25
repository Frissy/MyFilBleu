package fr.yakantech.myfilbleu.data.api

import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

object FilbleuApi {
    private val BASE_URL = "https://www.filbleu.fr/"

    /**
     *
     */
    fun getInstance(): Retrofit {
        return Retrofit.Builder().baseUrl(BASE_URL)
            .addConverterFactory(
                GsonConverterFactory.create())
                .build()
    }
}

