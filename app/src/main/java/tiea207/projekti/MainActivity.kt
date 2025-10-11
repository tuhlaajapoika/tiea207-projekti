package tiea207.projekti

import android.Manifest
import android.content.pm.PackageManager
import android.location.Location
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.annotation.RequiresPermission
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeContent
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.List
import androidx.compose.material.icons.filled.FiberManualRecord
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.BottomAppBar
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.PlatformTextStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.core.app.ActivityCompat
import androidx.lifecycle.LiveData
import com.google.android.gms.location.FusedLocationProviderClient
import com.google.android.gms.location.LocationServices
import com.google.android.gms.maps.model.CameraPosition
import com.google.android.gms.maps.model.LatLng
import com.google.maps.android.compose.GoogleMap
import com.google.maps.android.compose.rememberCameraPositionState
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.GlobalScope
import kotlinx.coroutines.launch
import tiea207.projekti.services.LipasHttpClient
import tiea207.projekti.services.users.UsersDatabaseHelper
import tiea207.projekti.ui.rememberPolkuAppState
import tiea207.projekti.ui.theme.ProjektiTheme
import tiea207.projekti.ui.PolkuApp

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

                CompositionLocalProvider() {
                    PolkuApp(appState)
                }

//                Scaffold(
//                    modifier = Modifier.fillMaxSize(),
//                    // androidx.compose.material3 appBars are window insent aware
//                    bottomBar = { BottomBarExample() }) { innerPadding ->
//                    Column(modifier = Modifier.padding(innerPadding)) {
//                        Greeting(
//                            name = "Android",
//                            modifier = Modifier.consumeWindowInsets(innerPadding)
//                        )
//                        GoogleMapView(modifier = Modifier.consumeWindowInsets(innerPadding))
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

@Preview(showBackground = true)
@Composable
fun GreetingPreview() {
    ProjektiTheme {
        Greeting("Android")
    }
}

@RequiresPermission(allOf = [Manifest.permission.ACCESS_FINE_LOCATION, Manifest.permission.ACCESS_COARSE_LOCATION])
@Composable
fun GoogleMapView(modifier: Modifier) {
    val cameraPositionState = rememberCameraPositionState()
    cameraPositionState.position = CameraPosition.fromLatLngZoom(LatLng(62.24, 25.75), 15f)

    locationClient.lastLocation
        .addOnSuccessListener { location: Location? ->
            if (location != null) {
                cameraPositionState.position = CameraPosition.fromLatLngZoom(
                    LatLng(location.latitude, location.longitude),
                    15f
                )
            }
        }

    GoogleMap(
        modifier = modifier.fillMaxSize(),
        cameraPositionState = cameraPositionState
    )
}

// https://developer.android.com/develop/ui/compose/components/icon-button#basic-example
@Composable
fun BottomBarExample() {
    BottomAppBar(
        modifier = Modifier.consumeWindowInsets(
            androidx.compose.foundation.layout.WindowInsets.safeContent.only(
                WindowInsetsSides.Horizontal
            )
        ),
        actions = {
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 16.dp),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(
                    modifier = Modifier.weight(0.33f),
                    verticalArrangement = Arrangement.SpaceBetween,
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    FilledTonalIconButton(
                        onClick = { /* do something */ },
                        //modifier = Modifier.size(40.dp),
                        shape = MaterialTheme.shapes.small
                    ) {
                        Icon(Icons.Default.Star, contentDescription = "Show favourites")
                    }
                    Text(
                        text = "Favourites", style = TextStyle(
                            platformStyle = PlatformTextStyle(
                                includeFontPadding = false
                            )
                        )
                    )
                }
                Column(
                    modifier = Modifier.weight(0.33f),
                    verticalArrangement = Arrangement.SpaceBetween,
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    FilledTonalIconButton(
                        onClick = { /* do something */ }, // onClick >> change to FilledIconButton for eg.
                        //modifier = Modifier.padding(vertical = 12.dp),
                        shape = MaterialTheme.shapes.small
                    ) {
                        Icon(Icons.Filled.FiberManualRecord, contentDescription = "Record trail")
                    }
                    Text(
                        text = "Record", style = TextStyle(
                            platformStyle = PlatformTextStyle(
                                includeFontPadding = false
                            )
                        )
                    )
                }
                Column(
                    modifier = Modifier.weight(0.33f),
                    verticalArrangement = Arrangement.SpaceBetween,
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    FilledTonalIconButton(
                        onClick = { /* do something */ },
                        //modifier = Modifier.size(40.dp),
                        shape = MaterialTheme.shapes.small
                    ) {
                        Icon(
                            Icons.AutoMirrored.Filled.List,
                            contentDescription = "List trails",
                        )
                    }
                    Text(
                        text = "List", style = TextStyle(
                            platformStyle = PlatformTextStyle(
                                includeFontPadding = false
                            )
                        )
                    )
                }
            }
        } //,
//        floatingActionButton = {
//            FloatingActionButton(
//                onClick = { /* do something */ },
//                containerColor = BottomAppBarDefaults.bottomAppBarFabColor,
//                elevation = FloatingActionButtonDefaults.bottomAppBarFabElevation()
//            ) {
//                Icon(Icons.Default.Add, "Localized description")
//            }
//        }
    )
}

@Preview()
@Composable
fun BottomBarPreview() {
    ProjektiTheme {
        BottomBarExample()
    }
}