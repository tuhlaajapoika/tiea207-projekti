package tiea207.projekti

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import tiea207.projekti.services.location.LocationUpdateService
import tiea207.projekti.ui.PolkuApp
import tiea207.projekti.ui.rememberPolkuAppState
import tiea207.projekti.ui.theme.ProjektiTheme

/**
 * MainActivity which initialises UI
 */
class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)

        // Start foreground location update service on app launch
        // Only if user has allowed notifications
        LocationUpdateService.startService(this)

        setContent {
            ProjektiTheme {
                val appState = rememberPolkuAppState()
                PolkuApp(appState)
            }
        }
    }
}