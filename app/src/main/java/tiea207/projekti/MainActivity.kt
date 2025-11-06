package tiea207.projekti

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.lifecycle.lifecycleScope
import androidx.room.Room
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import androidx.core.app.ActivityCompat
import androidx.lifecycle.lifecycleScope
import androidx.room.Room
import com.google.android.gms.location.FusedLocationProviderClient
import com.google.android.gms.location.LocationServices
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import tiea207.projekti.services.AppDatabase
import tiea207.projekti.services.lipas.LipasHttpClient
import tiea207.projekti.ui.PolkuApp
import tiea207.projekti.ui.rememberPolkuAppState
import tiea207.projekti.ui.theme.ProjektiTheme

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)

        // Location permission checks moved to RecordScreen.kt
        // so that checks are made in that Composable only.

        // Moved UsersDatabaseHelper to AppContainerImpl, a container
        // which provides the variables needed across the app.

        val db = Room.databaseBuilder(
            this,
            AppDatabase::class.java, "db"
        )
            .enableMultiInstanceInvalidation()
            .build()

        val trailDao = db.trailDao()

        lifecycleScope.launch {
            withContext(Dispatchers.IO) {
                if (trailDao.getAll().isEmpty()) {
                    deleteDatabase("db")
                    val httpClient = LipasHttpClient(db)
                    httpClient.populateTrailDatabase()
                }
            }
        }

        setContent {
            ProjektiTheme {
                val appState = rememberPolkuAppState()
                PolkuApp(appState)
            }
        }
    }
}

@Composable
fun Greeting(name: String, modifier: Modifier = Modifier) {
    val (placeholderValue, setPlaceholderValue) = remember { mutableStateOf(name) }

    Column {
        Text(
            text = "Hello $placeholderValue!",
            modifier = modifier.fillMaxWidth()
        )
    }
}
