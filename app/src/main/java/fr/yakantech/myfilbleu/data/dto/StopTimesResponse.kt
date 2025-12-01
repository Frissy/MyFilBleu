package fr.yakantech.myfilbleu.data.dto

import com.google.gson.annotations.SerializedName

/**
 * Classe de données qui permet de récupérer les données de la requête
 * HTTP reçue et la mapper en GSON.
 */
data class StopTimesResponse (
    @SerializedName("success")
    val success: Boolean,

    @SerializedName("stoptimes")
    val stopTimes: Map<String, StopTimeEntry>,

    @SerializedName("updated_at")
    val updatedAt: Long
)

data class StopTimeEntry (
    val ref: String,
    val mnemo: String,
    val sens: Sens,
    val arrivals: List<Arrival>
)

data class Sens(
    val label: String,
    val direction: Int
)

data class Arrival(
    val time: String,
    val fiable: Int,
    val divert: Boolean,
    val message: String?,
    val vehicle: Vehicle,
    val timeFromNow: Int
)

data class Vehicle(
    val ref: Int,
    val x: Double,
    val y: Double,
    val uri: String
)