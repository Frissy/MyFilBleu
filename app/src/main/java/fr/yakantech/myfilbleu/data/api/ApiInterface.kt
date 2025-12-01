package fr.yakantech.myfilbleu.data.api

import fr.yakantech.myfilbleu.data.dto.StopTimesResponse
import retrofit2.http.GET
import retrofit2.http.Path

interface ApiInterface {
    /** Définition de la route d'appel API pour récupérer les données. */
    @GET("networkApi/stopArrivals/1211/FOBOB-1,FOBOB-2")
    suspend fun getStopTimesData(): StopTimesResponse

    @GET("networkApi/stopArrivals/{line-ref}")
    suspend fun getStopTimesData(@Path("line-ref", encoded = true) line: String): StopTimesResponse
}