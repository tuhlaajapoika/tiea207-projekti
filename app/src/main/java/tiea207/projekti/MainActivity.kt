package tiea207.projekti

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import tiea207.projekti.services.location.LocationUpdateService
import tiea207.projekti.ui.PolkuApp
import tiea207.projekti.ui.rememberPolkuAppState
import tiea207.projekti.ui.theme.ProjektiTheme
import tiea207.projekti.ui.viewmodel.RecordViewModel
import tiea207.projekti.ui.viewmodel.ViewModelFactory

/**
 * MainActivity which initialises UI
 */
class MainActivity : ComponentActivity() {

    private val viewModel: RecordViewModel by viewModels { ViewModelFactory }

    override fun onCreate(savedInstanceState: Bundle?) {
        val splashScreen = installSplashScreen()

        enableEdgeToEdge()
        super.onCreate(savedInstanceState)

        splashScreen.setKeepOnScreenCondition {
            // Keep showing the splash screen until the ViewModel signals it is ready.
            !viewModel.isReady.value
        }

        setContent {
            ProjektiTheme {
                val appState = rememberPolkuAppState()
                PolkuApp(appState, viewModel)
            }
        }
    }
}