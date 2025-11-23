/* While this template provides a good starting point for using Wear Compose, you can always
 * take a look at https://github.com/android/wear-os-samples/tree/main/ComposeStarter to find the
 * most up to date changes to the libraries and their usages.
 */

package fr.yakantech.myfilbleu.presentation

import android.os.Bundle
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.wear.compose.material.Chip
import androidx.wear.compose.material.ChipDefaults
import androidx.wear.compose.material.Icon
import androidx.wear.compose.material.MaterialTheme
import androidx.wear.compose.material.Text
import androidx.wear.compose.material.TimeText
import fr.yakantech.myfilbleu.R
import fr.yakantech.myfilbleu.data.api.ApiInterface
import fr.yakantech.myfilbleu.data.api.FilbleuApi
import fr.yakantech.myfilbleu.domain.model.StopTimeEntry
import fr.yakantech.myfilbleu.domain.model.StopTimesResponse
import fr.yakantech.myfilbleu.presentation.theme.MyFilBleuTheme
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

class MainActivity : ComponentActivity() {
    private lateinit var apiInterface: ApiInterface
    private val timeFromNowState = mutableStateOf<Int?>(null)
    override fun onCreate(savedInstanceState: Bundle?) {
        installSplashScreen()

        super.onCreate(savedInstanceState)
        getApiInterface() // TODO - l'appeler peut être plutot dans un détail d'une ligne ?
        getExampleData() // TODO - l'appeler peut être plutot dans un détail d'une ligne ?

        setTheme(android.R.style.Theme_DeviceDefault)


        setContent {
            val navController = rememberNavController()

            NavHost(
                navController = navController,
                startDestination = "main_screen_chip"
            ) {
                composable("main_screen_chip") {
                    MainScreenChip(
                        time = 10,
                        onChipClick = { navController.navigate("screen_detail") }
                    )
                }

                composable("screen_detail") {
                    DetailBusLineScreen()
                }
            }
        }
    }
    private fun getApiInterface() {
        apiInterface = FilbleuApi.getInstance().create(ApiInterface::class.java)
    }

    /**
     * Méthode permettant de récupérer les temps d'arrêt d'une ligne de bus.
     */
    private fun getExampleData() {
        val call = apiInterface.getExampleData()

        call.enqueue(object : Callback<StopTimesResponse> {
            override fun onResponse(call: Call<StopTimesResponse>, response: Response<StopTimesResponse>) {
                if (response.isSuccessful && response.body() != null) {

                    val data = response.body()!!
                    if (data.success) {
                        val timeInSeconds = handleStopTimeEntry(data.stopTimes)
                        timeFromNowState.value = timeInSeconds?.div(60)
                    }


                }
            }

            override fun onFailure(call: Call<StopTimesResponse>, t: Throwable) {
                t.printStackTrace()
            }

        })
    }

    /**
     * Méthode permettant de renvoyer le temps d'arrivée le plus rapide pour une ligne précise
     *
     */
    private fun handleStopTimeEntry(stopTimeEntries : Map<String, StopTimeEntry>) : Int? {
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
}

@Composable
fun MainScreenChip(time: Int?, onChipClick: () -> Unit) {
    Box (
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth(0.98f)
                .height(50.dp),
            contentAlignment = Alignment.Center
        ) {
            Chip(
                onClick = onChipClick,
                label = { Text("Fosses boissées") },
                secondaryLabel = { Text("${time} min") }, // TODO - ne pas utiliser le temps ici
                icon = @Composable {
                    Icon(
                        painter = painterResource(id = R.drawable.ic_ligne_14),
                        contentDescription = "logo de la Ligne 14",
                        tint = Color.Unspecified
                    )
                },
                colors = ChipDefaults.primaryChipColors(),
                enabled = true
            )
        }
    }

}

@Composable
fun DetailBusLineScreen() {
    // TODO - créer plusieurs chips avec chacun le logo de la ligne, la direction et le timing
    // Récupérer en paramètre de cet écran la liste des arrêts ? ou alors plus haut, en récupérant la liste on appel cette fun dans un foreach ?
}