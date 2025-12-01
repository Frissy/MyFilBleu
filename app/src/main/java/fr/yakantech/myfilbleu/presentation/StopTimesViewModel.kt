package fr.yakantech.myfilbleu.presentation

import android.content.Context
import android.util.Log
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import fr.yakantech.myfilbleu.commun.Utils
import fr.yakantech.myfilbleu.data.repository.FilbleuRepository
import fr.yakantech.myfilbleu.domain.model.ArrivalEntry
import kotlinx.coroutines.launch

class StopTimesViewModel(
    private val repository: FilbleuRepository
) : ViewModel() {

    private val _stopTimes = MutableLiveData<List<ArrivalEntry>>()
    val stopTimes: LiveData<List<ArrivalEntry>> = _stopTimes

    /**
     * Méthode permettant de récupérer les prochains temps de passage.
     *
     * @param String line
     * */
    fun loadStops(context: Context, lineNumber: String, stopRef: String) {
        val stopMapping = Utils.stopMappingFromLineAndRef(context, stopRef, lineNumber)
        Log.d("viewmodel", "stop ${stopRef} ${stopMapping?.stopName}")
        viewModelScope.launch {
            val arrivals = repository.getStopTimesForLine(stopMapping)
            _stopTimes.value = arrivals
        }
    }
}