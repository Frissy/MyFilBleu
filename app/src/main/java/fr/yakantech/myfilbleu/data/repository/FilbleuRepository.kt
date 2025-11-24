package fr.yakantech.myfilbleu.data.repository

import fr.yakantech.myfilbleu.data.api.ApiInterface
import fr.yakantech.myfilbleu.data.api.FilbleuApi
import fr.yakantech.myfilbleu.domain.model.StopTimeEntry
import fr.yakantech.myfilbleu.domain.model.StopTimesResponse
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

class FilbleuRepository {

    private lateinit var apiInterface: ApiInterface

/**
 * Méthode permettant de récupérer les temps d'arrêt d'une ligne de bus à partir de l'API interface.
 */
    suspend fun getStopTimesData(): Map<String, StopTimeEntry> {
        val response = apiInterface.getStopTimesData()

        if (!response.success) return emptyMap()

        return handleStopTimeEntry(response.stopTimes, 0)
    }

    /**
     * Méthode permettant de renvoyer le temps d'arrivée le plus rapide pour une ligne précise
     *
     */
    private fun handleStopTimeEntry(stopTimeEntries : Map<String, StopTimeEntry>, direction : Int) : Int? {
        // TODO - récupère actuellement pour la ligne 14 aller
        // TODO - adapter pour que ça récupère de manière dynamique l'aller et le retour ?
        val entry14A = stopTimeEntries
            .filterKeys { it.contains("14") && it.endsWith("-A") }
            .values
            .firstOrNull()
        val timeFromNow = entry14A?.arrivals?.firstOrNull()?.timeFromNow;
        return timeFromNow

        // TODO - récupérer le temps d'arrivée D   - Arrivée dans 2666 sec
    }

    private fun getApiInterface() {
        apiInterface = FilbleuApi.getInstance().create(ApiInterface::class.java)
    }
}