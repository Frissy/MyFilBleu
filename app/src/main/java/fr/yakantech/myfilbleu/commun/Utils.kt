package fr.yakantech.myfilbleu.commun

import android.content.Context
import com.google.gson.Gson
import fr.yakantech.myfilbleu.domain.model.StopMapping

object Utils {

    /**
     * Calcule le temps en minutes.
     *
     * @param Int le le temps en secondes.
     * @return Int le temps en minutes.
     * */
    fun secondsToMinutes(seconds: Int): Int {
        return (seconds / 60).toInt();
    }

    /**
     *
     * Fait le mapping entre un arrêt de bus et une ligne et son identifiant pour l'URL d'API.
     *
     * @param Context contexte
     * @param String nom de l'arrêt
     * @param String numéro de ligne
     *
     * @return String code API.
     */
    fun stopToApiCode(pContext: Context, pStopName: String, pLineNumber: String): String? {
        val json = pContext.assets.open("line_mapping.json").bufferedReader().use { it.readText() }
        val stops = Gson().fromJson(json, Array<StopMapping>::class.java).toList()
        val match = stops.firstOrNull {
            it.lineNumber == pLineNumber && it.stopName == pStopName
        }
        return match?.apiCode
    }

    /**
     *
     * Récupère tous les objets dans le json de mapping.
     *
     * @param Contexte
     * @return List<StopMapping>
     *
     */
    fun loadStopMappings(pContext: Context): List<StopMapping> {
        val json = pContext.assets.open("line_mapping.json").bufferedReader().use { it.readText() }
        val stops = Gson().fromJson(json, Array<StopMapping>::class.java).toList()

        return stops
    }

    /**
     *
     * Fait le mapping entre un arrêt de bus et une ligne et son identifiant pour l'URL d'API.
     *
     * @param Context contexte
     * @param String nom de l'arrêt
     * @param String numéro de ligne
     *
     * @return StopMapping
     */
    fun stopMappingFromLineAndRef(pContext: Context, pRef: String, pLineNumber: String): StopMapping? {
        val json = pContext.assets.open("line_mapping.json").bufferedReader().use { it.readText() }
        val stops = Gson().fromJson(json, Array<StopMapping>::class.java).toList()
        val match = stops.firstOrNull {
            it.lineNumber == pLineNumber && it.apiCode == pRef
        }

        return match
    }
}