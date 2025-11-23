import android.annotation.SuppressLint
import android.util.Log
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.wear.compose.foundation.lazy.ScalingLazyColumn
import androidx.wear.compose.foundation.lazy.items
import androidx.wear.compose.material.Text
import com.google.transit.realtime.GtfsRealtime
import fr.yakantech.myfilbleu.mock.MockVehicle
import fr.yakantech.myfilbleu.repository.FilbleuRepository
import fr.yakantech.myfilbleu.repository.StopArrival
import fr.yakantech.myfilbleu.ui.VehicleViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.withContext


@SuppressLint("UnrememberedMutableState")
@Composable
fun VehicleScreen(viewModel: VehicleViewModel = VehicleViewModel()) {

    val arrivals by viewModel.arrivals
    val loading by viewModel.isLoading

    LaunchedEffect(Unit) {
        viewModel.fetchTripUpdates()
    }

    ScalingLazyColumn {
        when {
            loading -> item { Text("Chargement...") }
            arrivals.isEmpty() -> item { Text("Aucune arrivée prévue") }
            else -> items(arrivals.size) { i ->
                val a = arrivals[i]
                Text("${a.tripId} → ${a.stopId} : ${a.arrivalTime?.time}")
            }
        }
    }
}