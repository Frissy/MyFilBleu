package fr.yakantech.myfilbleu.repository

import android.util.Log
import com.google.transit.realtime.GtfsRealtime
import fr.yakantech.myfilbleu.network.FilBleuApi

data class StopArrival(
    val tripId: String,
    val stopId: String,
    val arrivalTime: GtfsRealtime.TripUpdate.StopTimeEvent?,
    val delay: Long = 0L
)
object FilbleuRepository {

    /**
     * Méthode qui récupère la position des véhicules en temps réel.
     * @return une liste de VehiclePosition.
     */
    fun getVehicles(): List<GtfsRealtime.VehiclePosition> {
        Log.d("FilBleuRepo", "Début getTripUpdates()")
        val feed = FilBleuApi.getVehiclePositions() ?: return emptyList()
        val vehicles = feed.entityList.mapNotNull { it.vehicle }
        vehicles.forEach {
            Log.d("FilBleu", "Bus route=${it.trip.routeId}, lat=${it.position.latitude}")
        }
        return vehicles
    }

    /**
     * Méthode qui récupère
     * @return une liste de VehiclePosition.
     */
    suspend fun getTripUpdates(): List<StopArrival> {
        val trips = FilBleuApi.getTripUpdates()

        return trips.flatMap { trip ->
            trip.stopTimeUpdateList.map { stop ->
                val arrivalTime = stop.arrival
                val delaySeconds = arrivalTime?.delay ?: 0  // delay en secondes
                val arrival = StopArrival(
                    tripId = trip.trip.tripId,
                    stopId = stop.stopId,
                    arrivalTime = stop.arrival,
                    delay = delaySeconds.toLong() ?: 0L
                )

                Log.d(
                    "StopArrival",
                    "TripId=${arrival.tripId}, StopId=${arrival.stopId}, " +
                            "ArrivalTime=${arrival.arrivalTime?.time}, Delay=${arrival.arrivalTime?.delay}"
                )

                arrival
            }
        }
    }
}