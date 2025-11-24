package fr.yakantech.myfilbleu.presentation

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import fr.yakantech.myfilbleu.data.repository.FilbleuRepository
import fr.yakantech.myfilbleu.domain.model.StopTimeEntry
import kotlinx.coroutines.launch

class StopTimesViewModel(
    private val repository: FilbleuRepository
) : ViewModel() {

    private val _stopTimes = MutableLiveData<Map<String, StopTimeEntry>>()

    /** Méthode permettant de récupérer les prochains temps de passage. */
    fun loadStopTimes() {
        viewModelScope.launch {
            try {
                val data = repository.getStopTimesData()
                _stopTimes.value = data
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }
}