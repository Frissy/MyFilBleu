/* While this template provides a good starting point for using Wear Compose, you can always
 * take a look at https://github.com/android/wear-os-samples/tree/main/ComposeStarter to find the
 * most up to date changes to the libraries and their usages.
 */

package fr.yakantech.myfilbleu.presentation

import VehicleScreen
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.wear.compose.material.Chip
import androidx.wear.compose.material.ChipDefaults
import androidx.wear.compose.material.Icon
import androidx.wear.compose.material.MaterialTheme
import androidx.wear.compose.material.Text
import androidx.wear.compose.material.TimeText
import fr.yakantech.myfilbleu.R
import fr.yakantech.myfilbleu.presentation.theme.MyFilBleuTheme
import fr.yakantech.myfilbleu.ui.VehicleViewModel
import kotlin.getValue

class MainActivity : ComponentActivity() {
//    override fun onCreate(savedInstanceState: Bundle?) {
//        installSplashScreen()
//
//        super.onCreate(savedInstanceState)
//
//        setTheme(android.R.style.Theme_DeviceDefault)
//
//
//        setContent {
//
//            MyChipScreen()
//        }
//    }

    private val viewModel by lazy { VehicleViewModel() }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContent {
            MyFilBleuTheme {
                VehicleScreen(viewModel)
            }
        }
    }

}

@Composable
fun MyChipScreen() {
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
                secondaryLabel = { Text("2 min") },
                icon = @Composable {
                    Icon(
                        painter = painterResource(R.drawable.ic_ligne_14),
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
        text = "coucou"
    )
}