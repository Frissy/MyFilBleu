package fr.yakantech.myfilbleu.presentation.factory

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import fr.yakantech.myfilbleu.data.repository.FilbleuRepository
import fr.yakantech.myfilbleu.presentation.StopTimesViewModel

class StopTimesViewModelFactory(
    private val repository: FilbleuRepository
) : ViewModelProvider.Factory {

    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(StopTimesViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return StopTimesViewModel(repository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }

}
