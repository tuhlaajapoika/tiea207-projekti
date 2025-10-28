package tiea207.projekti

import android.Manifest
import android.content.pm.PackageManager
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
import androidx.core.app.ActivityCompat
import com.google.android.gms.location.FusedLocationProviderClient
import com.google.android.gms.location.LocationServices
import tiea207.projekti.services.users.UsersDatabaseHelper
import tiea207.projekti.ui.PolkuApp
import tiea207.projekti.ui.rememberPolkuAppState
import tiea207.projekti.ui.theme.ProjektiTheme

internal lateinit var locationClient: FusedLocationProviderClient
internal lateinit var db: UsersDatabaseHelper

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        if (ActivityCompat.checkSelfPermission(
                this,
                Manifest.permission.ACCESS_FINE_LOCATION
            ) != PackageManager.PERMISSION_GRANTED && ActivityCompat.checkSelfPermission(
                this,
                Manifest.permission.ACCESS_COARSE_LOCATION
            ) != PackageManager.PERMISSION_GRANTED
        ) {
            ActivityCompat.requestPermissions(
                this,
                arrayOf(
                    Manifest.permission.ACCESS_FINE_LOCATION,
                    Manifest.permission.ACCESS_COARSE_LOCATION
                ),
                1
            )
        }

        locationClient = LocationServices.getFusedLocationProviderClient(this)

        db = UsersDatabaseHelper(this)
        db.insertUser("user", "user@example.com")

        enableEdgeToEdge()
        setContent {
            ProjektiTheme {
                val appState = rememberPolkuAppState()
                PolkuApp(appState)

//                Scaffold(
//                    modifier = Modifier.fillMaxSize(),
//                    // androidx.compose.material3 appBars are window insent aware
//                    bottomBar = { BottomBarExample() }) { innerPadding ->
//                    Column(modifier = Modifier.padding(innerPadding)) {
//                        Greeting(
//                            name = "Android",
//                            modifier = Modifier.consumeWindowInsets(innerPadding)
//                        )
//                    }
//                }
            }
        }
    }
}

@Composable
fun Greeting(name: String, modifier: Modifier = Modifier) {
    val (placeholderValue, setPlaceholderValue) = remember { mutableStateOf(name) }

    /*
    For testing
    Note this requests data from lipas every time the app is launched
     */
//    GlobalScope.launch(Dispatchers.IO) {
//        val httpRequest = LipasHttpClient()
//        setPlaceholderValue("${httpRequest.getExample().items[0].name} (päivitetty http GET pyynnön perusteella)")
//    }

    Column {
        Text(
            text = "Hello $placeholderValue!",
            modifier = modifier.fillMaxWidth()
        )
    }
}
