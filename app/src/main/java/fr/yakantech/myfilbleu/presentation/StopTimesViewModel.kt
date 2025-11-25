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

    private val _stoptimes = MutableLiveData<List<StopTimeEntry>>()
    val stoptimes: LiveData<List<StopTimeEntry>> = _stoptimes

    /** Méthode permettant de récupérer les prochains temps de passage. */
    fun loadStopTimes() {
        viewModelScope.launch {
            val data = repository.getStopTimes()
            _stoptimes.value = data as List<StopTimeEntry>?
        }
    }
}