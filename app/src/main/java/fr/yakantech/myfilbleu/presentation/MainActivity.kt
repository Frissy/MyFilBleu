/* While this template provides a good starting point for using Wear Compose, you can always
 * take a look at https://github.com/android/wear-os-samples/tree/main/ComposeStarter to find the
 * most up to date changes to the libraries and their usages.
 */

package fr.yakantech.myfilbleu.presentation

import android.os.Bundle
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.viewModels
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import androidx.compose.foundation.background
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
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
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
import fr.yakantech.myfilbleu.domain.model.Sens
import fr.yakantech.myfilbleu.domain.model.StopTimeEntry
import fr.yakantech.myfilbleu.domain.model.StopTimesResponse
import fr.yakantech.myfilbleu.presentation.theme.MyFilBleuTheme
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            val viewModel: StopTimesViewModel = viewModel()
            StopTimesScreen(viewModel)
        }
    }
}

@Composable
fun Navigation(viewModel: StopTimesViewModel) {

    val navController = rememberNavController()

    NavHost(navController, startDestination = "home") {

        composable("home") {
            HomeScreen(
                onLineSelected = { lineNumber ->
                    navController.navigate("lineDetails/$lineNumber")
                }
            )
        }

        composable(
            route = "lineDetails/{lineNumber}",
            arguments = listOf(navArgument("lineNumber") { type = NavType.IntType })
        ) { backStackEntry ->

            val line = backStackEntry.arguments?.getInt("lineNumber") ?: 0

            LineDetailsScreen(
                lineNumber = line,
                viewModel = viewModel
            )
        }
    }
}

@Composable
fun HomeScreen(onLineSelected: (Int) -> Unit) {

    // TODO - récupérer des SENS et pas des lines.
    val lines = listOf(14, 15, 16, 17)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {

        Text("Sélectionne une ligne :")

        Spacer(Modifier.height(16.dp))

        FlowRow {   // nécessite accompanist-flowlayout
            lines.forEach { line ->
                AssistChip(
                    onClick = { onLineSelected(line) }, // TODO passer Sens.direction
                    label = { Text("Ligne $line") }, // TODO afficher Sens.label
                    modifier = Modifier.padding(8.dp)
                )
            }
        }
    }
}

/**
 * Composable représentant l'écran de détail d'une ligne de bus
 * Cette méthode permet l'affichage du prochain passage dans un sens, et dans l'autre.
 */
@Composable
fun LineDetailsScreen(
    sens: Sens,
    viewModel: StopTimesViewModel
) {
    val stopTimes by viewModel.stopTimes.observeAsState(emptyList())

    // Appel API au lancement de l’écran
    LaunchedEffect(sens.label) {
        viewModel.loadStopTimes(sens.label)
        // TODO - il faudrait pouvoir récupérer deux trucs : un aller un retour
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {

        Text("Prochains bus - Arrêt $sens.label")

        Spacer(Modifier.height(16.dp))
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
                    onClick = {},
                    label = { Text("Direction ${sens.label}") },
                    icon = @Composable {
                        Icon(
                            painter = painterResource(id = R.drawable.ic_ligne_14), // TODO - rendre dynamique
                            contentDescription = "logo de la Ligne 14", // TODO - rendre dynamique
                            tint = Color.Unspecified
                        )
                    },
                    colors = ChipDefaults.primaryChipColors(),
                    enabled = true
                )
            }
        }
    }
}

@Composable
fun MainScreenChip(onChipClick: () -> Unit, vienModel: StopTimesViewModel) {

    val stopTimes by viewModel.stopTimes.observeAsState(emptyMap())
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
