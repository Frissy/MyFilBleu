package fr.yakantech.myfilbleu.ui

import android.util.Log
import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import fr.yakantech.myfilbleu.repository.FilbleuRepository
import fr.yakantech.myfilbleu.repository.StopArrival
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.util.Timer
import kotlin.concurrent.schedule
import androidx.compose.runtime.State
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import com.google.transit.realtime.GtfsRealtime


class VehicleViewModel : ViewModel() {

    val arrivals = mutableStateOf<List<StopArrival>>(emptyList())
    val isLoading = mutableStateOf(true)

    fun fetchTripUpdates() {
        viewModelScope.launch {
            Log.d("VehicleVM", "Chargement Trip Updates…")

            try {
                val data = withContext(Dispatchers.IO) {
                    FilbleuRepository.getTripUpdates()
                }

                Log.d("VehicleVM", "Arrivées reçues : ${data.size}")

                arrivals.value = data

            } catch (e: Exception) {
                Log.e("VehicleVM", "Erreur Trip Updates", e)
                arrivals.value = emptyList()

            } finally {
                isLoading.value = false
            }
        }
    }
}