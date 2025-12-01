/* While this template provides a good starting point for using Wear Compose, you can always
 * take a look at https://github.com/android/wear-os-samples/tree/main/ComposeStarter to find the
 * most up to date changes to the libraries and their usages.
 */

package fr.yakantech.myfilbleu.presentation

import android.annotation.SuppressLint
import android.net.Uri
import android.os.Bundle
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.AssistChip
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import androidx.wear.compose.foundation.lazy.AutoCenteringParams
import androidx.wear.compose.foundation.lazy.ScalingLazyColumn
import androidx.wear.compose.foundation.lazy.items
import androidx.wear.compose.material.Chip
import androidx.wear.compose.material.ChipDefaults
import androidx.wear.compose.material.CircularProgressIndicator
import androidx.wear.compose.material.Icon
import androidx.wear.compose.material.Text
import fr.yakantech.myfilbleu.R
import fr.yakantech.myfilbleu.commun.Utils.loadStopMappings
import fr.yakantech.myfilbleu.data.dto.Sens
import fr.yakantech.myfilbleu.data.repository.FilbleuRepository
import fr.yakantech.myfilbleu.domain.model.ArrivalEntry
import fr.yakantech.myfilbleu.domain.model.StopMapping
import fr.yakantech.myfilbleu.presentation.factory.StopTimesViewModelFactory
import java.net.URLEncoder
import java.nio.charset.StandardCharsets
import kotlin.concurrent.timer

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            Navigation()
        }
    }
}

@Composable
fun Navigation() {
    val navController = rememberNavController()

    NavHost(navController, startDestination = "home") {


        composable("home") {
            HomeScreen(
                onLineSelected = { stop ->
                    val lineNumber = stop.lineNumber
                    val apiCode = stop.apiCode
                    val encodedApiCode = URLEncoder.encode(apiCode, StandardCharsets.UTF_8.toString())
                    Log.d("lineselected", "lineDetails/$lineNumber/$encodedApiCode")
                    navController.navigate("lineDetails/$lineNumber/$encodedApiCode")
                }
            )
        }

        composable(
            route = "lineDetails/{lineNumber}/{stopName}",
            arguments = listOf(
                navArgument("lineNumber") { type = NavType.StringType },
                navArgument("stopName") { type = NavType.StringType }
            )
        ) { backStackEntry ->

            val context = LocalContext.current

            val lineNumber = backStackEntry.arguments?.getString("lineNumber") ?: ""
            val stopName = Uri.decode(backStackEntry.arguments?.getString("stopName"))

            Log.d("lineselected", "décodé : /$lineNumber/$stopName")
            val filbleuRepository = FilbleuRepository()
            val viewModel: StopTimesViewModel = viewModel(
                factory = StopTimesViewModelFactory(filbleuRepository)
            )
            LaunchedEffect(lineNumber, stopName) {
                viewModel.loadStops(context, lineNumber, stopName)
            }

            val stopTimes by viewModel.stopTimes.observeAsState(emptyList())

            if (stopTimes.isNotEmpty()) {
                LineDetailsScreen(arrivals = stopTimes)
            } else {
                CircularProgressIndicator()
            }
        }
    }
}

@SuppressLint("DiscouragedApi")
@Composable
fun HomeScreen(onLineSelected: (StopMapping) -> Unit) {

    val context = LocalContext.current
    val lines = remember { loadStopMappings(context) }

    ScalingLazyColumn(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(12.dp), // ESPACEMENT ENTRE LES CHIPS
        autoCentering = AutoCenteringParams(itemIndex = 0) // centrer le premier item
    ) {

        items(lines) { line ->
            val iconId = context.resources.getIdentifier(
                "ic_ligne_${line.lineNumber.lowercase()}",
                "drawable",
                context.packageName
            )

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp)
            )
            LineChip(
                label = line.stopName,
                secondaryLabel = null,
                iconId = iconId,
                enabled = true,
                onClick = { onLineSelected(line) }
            )
        }
    }
}

/**
 * Composable représentant l'écran de détail d'une ligne de bus
 * Cette méthode permet l'affichage du prochain passage dans un sens, et dans l'autre.
 */
@Composable
fun LineDetailsScreen(
    arrivals: List<ArrivalEntry>
) {
    val context = LocalContext.current
    Text("${arrivals.get(0)?.stopName}")
    ScalingLazyColumn(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        autoCentering = AutoCenteringParams(itemIndex = 0)
    ) {
        items(arrivals) { arrival ->
            val iconId = context.resources.getIdentifier(
                "ic_ligne_${arrival.lineNumber.lowercase()}",
                "drawable",
                context.packageName
            )

            val secondaryLabel = arrival.arrivalFromNow
                .take(2)
                .joinToString(", ") { "$it min" }

            LineChip(
                label = arrival.direction,
                secondaryLabel = secondaryLabel,
                iconId = iconId,
                enabled = true,
                onClick = { }
            )
        }
    }
}

@Composable
fun LineChip(
    label: String,
    secondaryLabel: String?,
    iconId: Int,
    enabled: Boolean = true,
    onClick: () -> Unit
) {
    Chip(
        onClick = onClick,
        label = {
            Text(
                text = label,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        },
        secondaryLabel = { secondaryLabel?.let { Text(it) } },
        icon = {
            Icon(
                painter = painterResource(id = iconId),
                contentDescription = null,
                tint = Color.Unspecified
            )
        },
        colors = ChipDefaults.primaryChipColors(),
        enabled = enabled,
        modifier = Modifier
            .fillMaxWidth(0.98f)
            .height(50.dp)
    )
}
