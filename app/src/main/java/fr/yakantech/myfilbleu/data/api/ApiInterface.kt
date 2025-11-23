package fr.yakantech.myfilbleu.data.api

import com.google.gson.Gson
import fr.yakantech.myfilbleu.domain.model.StopTimesResponse
import retrofit2.Call
import retrofit2.http.GET

interface ApiInterface {
    @GET("networkApi/stopArrivals/1211/FOBOB-1,FOBOB-2")
    fun getExampleData(): Call<StopTimesResponse>
}