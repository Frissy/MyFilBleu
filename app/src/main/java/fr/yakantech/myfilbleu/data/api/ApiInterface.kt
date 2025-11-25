package fr.yakantech.myfilbleu.data.api

import com.google.gson.Gson
import fr.yakantech.myfilbleu.domain.model.StopTimesResponse
import retrofit2.Call
import retrofit2.Response
import retrofit2.http.GET

interface ApiInterface {
    /** Définition de la route d'appel API pour récupérer les données. */
    @GET("networkApi/stopArrivals/1211/FOBOB-1,FOBOB-2")
    suspend fun getStopTimesData(): StopTimesResponse
}