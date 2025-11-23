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
        getApiInterface()
        getExampleData()

        setTheme(android.R.style.Theme_DeviceDefault)


        setContent {
            MyChipScreen(timeFromNowState.value)
        }
    }
    private fun getApiInterface() {
        apiInterface = FilbleuApi.getInstance().create(ApiInterface::class.java)
    }

    private fun getExampleData() {
        val call = apiInterface.getExampleData()

        call.enqueue(object : Callback<StopTimesResponse> {
            override fun onResponse(call: Call<StopTimesResponse>, response: Response<StopTimesResponse>) {
                Log.d("RAKAN", "Réponse OK")

                if (response.isSuccessful && response.body() != null) {

                    val data = response.body()!!
                    if (data.success) {
                        val timeInSeconds = handleStopTimeEntry(data.stopTimes)
                        timeFromNowState.value = timeInSeconds?.div(60)
                        data.stopTimes.forEach { (_, entry) ->
                            Log.d("RAKAN", "Ligne ${entry.mnemo} vers ${entry.sens.label}")

                            entry.arrivals.forEach {
                                Log.d("RAKAN", " - Arrivée dans ${it.timeFromNow} sec")
                            }
                        }
                    }


                }
            }

            override fun onFailure(call: Call<StopTimesResponse>, t: Throwable) {
                t.printStackTrace()
            }

        })
    }

    private fun handleStopTimeEntry(stopTimeEntries : Map<String, StopTimeEntry>) : Int? {
        // TODO - récupérer Ligne 14 vers Chambray 2 Sud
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
fun MyChipScreen(time: Int?) {
    Box (
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth(0.98f) // 50% of parent width
                .height(50.dp),     // fixed height
            contentAlignment = Alignment.Center
        ) {
            Chip(
                onClick = { /* Action au clic */ },
                label = { Text("Fosses boissées") },
                secondaryLabel = { Text("${time} min") },
                icon = @Composable {
                    Icon(
                        painter = painterResource(id = R.drawable.ic_ligne_14),
                        contentDescription = "logo de la Ligne 14",
                        tint = Color.Unspecified
                    )
                },
                colors = ChipDefaults.primaryChipColors(),
                enabled = false
            )
        }
    }

}

@Composable
fun WearApp(greetingName: String) {
    MyFilBleuTheme {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colors.background),
            contentAlignment = Alignment.Center
        ) {
            TimeText()
            Greeting(greetingName = greetingName)
        }
    }
}

@Composable
fun Greeting(greetingName: String) {
    Text(
        modifier = Modifier.fillMaxWidth(),
        textAlign = TextAlign.Center,
        color = MaterialTheme.colors.primary,
        text = stringResource(R.string.hello_world, greetingName)
    )
}