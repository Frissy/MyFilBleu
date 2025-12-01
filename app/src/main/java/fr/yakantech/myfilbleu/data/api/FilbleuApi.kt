package fr.yakantech.myfilbleu.data.api

import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

object FilbleuApi {
    private val BASE_URL = "https://www.filbleu.fr/"

    /**
     * Déclaration d'une variable immuable Retrofit.
     *
     * @return retrofit, instance Retrofit.
     */
    val retrofit: Retrofit by lazy {
        Retrofit.Builder()
            .baseUrl(BASE_URL)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
    }

    /**
     * Création d'une instance ApiInterface à partir d'un objet Retrofit.
     *
     * @return api, le service d'interface.
     */
    val api: ApiInterface by lazy {
        retrofit.create(ApiInterface::class.java)
    }

}

