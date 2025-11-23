package fr.yakantech.myfilbleu.network

import android.util.Log
import com.google.transit.realtime.GtfsRealtime
import fr.yakantech.myfilbleu.repository.StopArrival
import java.net.HttpURLConnection
import java.net.URL
import kotlin.collections.emptyList

object FilBleuApi {

    private const val ENDPOINT =
        "https://data.filbleu.fr/ws-tr/gtfs-rt/opendata/trip-updates"

    fun getVehiclePositions(): GtfsRealtime.FeedMessage? {
        return try {
            val url = URL(ENDPOINT)
            val connection = url.openConnection() as HttpURLConnection
            connection.requestMethod = "GET"
            connection.connectTimeout = 5000
            connection.readTimeout = 5000

            Log.d("FilBleu", "HTTP response code : ${connection.responseCode}")

            val bytes = connection.inputStream.readBytes()
            Log.d("FilBleu", "Flux reçu, taille : ${bytes.size} octets")

            // Essayons de parser uniquement si le flux n'est pas vide
            if (bytes.isNotEmpty()) {
                val feed = GtfsRealtime.FeedMessage.parseFrom(bytes)
                Log.d("FilBleu", "Feed reçu, entités : ${feed.entityList.size}")
                feed
            } else {
                Log.d("FilBleu", "Flux vide")
                null
            }
        } catch (e: Exception) {
            Log.e("FilBleu", "Exception détaillée lors de la récupération du feed", e)
            e.printStackTrace()
            return null
        }
    }
    fun getTripUpdates(): List<GtfsRealtime.TripUpdate> {
        return try {
            Log.d("FilBleuApi", "Connexion à l'API...")
            val url = URL(ENDPOINT)
            val connection = url.openConnection() as HttpURLConnection
            connection.requestMethod = "GET"
            connection.connectTimeout = 5000
            connection.readTimeout = 5000

            if (connection.responseCode != 200) {
                Log.e("FilBleuApi", "HTTP ${connection.responseCode}")
                return emptyList()
            }

            connection.inputStream.use { stream ->
                val feed = GtfsRealtime.FeedMessage.parseFrom(stream)
                Log.d("FilBleuApi",
                    "Trip Updates reçus : ${feed.entityCount}"
                )

                feed.entityList
                    .mapNotNull { it.tripUpdate }
            }

        } catch (e: Exception) {
            Log.e("FilBleu", "Erreur lors de la récupération du feed", e)
            emptyList()
        }
    }


}