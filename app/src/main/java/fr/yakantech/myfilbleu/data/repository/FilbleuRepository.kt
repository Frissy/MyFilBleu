package fr.yakantech.myfilbleu.data.repository

import android.util.Log
import fr.yakantech.myfilbleu.commun.Utils
import fr.yakantech.myfilbleu.data.api.FilbleuApi
import fr.yakantech.myfilbleu.data.api.FilbleuApi.retrofit
import fr.yakantech.myfilbleu.domain.model.ArrivalEntry
import fr.yakantech.myfilbleu.domain.model.StopMapping

class FilbleuRepository {


    private val api = FilbleuApi.api
/**
 * Récupération des temps d'arrêt d'une ligne de bus à partir de l'API interface.
 *
 * @return List<ArrivalEntry> liste de temps d'arrêt.
 *
 */
    suspend fun getStopTimes(): List<ArrivalEntry> {
        val response = api.getStopTimesData()

        if (!response.success) return emptyList()

        return response.stopTimes.map {
                arrival ->
            ArrivalEntry(
                lineNumber = arrival.value.mnemo,
                lineRef = arrival.value.ref,
                direction = arrival.value.sens.label,
                arrivalFromNow = arrival.value.arrivals.map { Utils.secondsToMinutes(it.timeFromNow) },
                stopName = ""
            )
        }
    }

    /**
     * Récupération des temps d'arrêt d'une ligne de bus à partir de l'API interface.
     * Cette méthode permet, pour une ligne et un arrêt précis, de récupérer pour l'aller
     * et le retour les deux prochains temps de passage.
     *
     * @param String line
     * @return List<ArrivalEntry> liste de temps d'arrêt.
     */

    suspend fun getStopTimesForLine(stopMapping: StopMapping?): List<ArrivalEntry> {
        val response = api.getStopTimesData(stopMapping?.apiCode ?: "")
        if (!response.success) return emptyList()

        val stopTimesFiltered = response.stopTimes.filter { (_, stopTime) ->
            Log.d("repository", stopTime.mnemo)
            stopTime.mnemo == stopMapping?.lineNumber
        }

        val limitedPerDirection = stopTimesFiltered.values
            .groupBy { it.sens.label }
            .mapValues { it.value.take(2) }
            .values.flatten()
        Log.d("repository", "y a cb ${limitedPerDirection.count()} qui s'appellent ${limitedPerDirection.get(1).sens.label}")
        return limitedPerDirection.map {
                arrival ->
            ArrivalEntry(
                lineNumber = arrival.mnemo,
                lineRef = arrival.ref,
                direction = arrival.sens.label,
                arrivalFromNow = arrival.arrivals.map { Utils.secondsToMinutes(it.timeFromNow) },
                stopName = stopMapping?.stopName ?: ""
            )
        }
    }

}