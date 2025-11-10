package tiea207.projekti

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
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

        // Location permission checks moved to RecordScreen.kt. Checks are made only for that
        // specific Composable after it's been drawn.

        // Commented lines moved to AppContainerImpl, an implementation of AppContainer interface
        // which provides the variables needed across the app and its lifecycle.
        // Below is the initial implementation from main branch.

//        val db = Room.databaseBuilder(
//            this,
//            AppDatabase::class.java, "db"
//        )
//            .enableMultiInstanceInvalidation()
//            .build()
//
//        val trailDao = db.trailDao()
//
//        lifecycleScope.launch {
//            withContext(Dispatchers.IO) {
//                if (trailDao.getAll().isEmpty()) {
//                    deleteDatabase("db")
//                    val httpClient = LipasHttpClient(db)
//                    httpClient.populateTrailDatabase()
//                }
//            }
//        }

        setContent {
            ProjektiTheme {
                val appState = rememberPolkuAppState()
                PolkuApp(appState)
            }
        }
    }
}