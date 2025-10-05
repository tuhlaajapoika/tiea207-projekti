package tiea207.projekti

import android.Manifest
import android.annotation.SuppressLint
import android.content.pm.PackageManager
import android.location.Location
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.List
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.BottomAppBar
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.core.app.ActivityCompat
import com.google.android.gms.location.FusedLocationProviderClient
import com.google.android.gms.location.LocationServices
import com.google.android.gms.maps.model.CameraPosition
import com.google.android.gms.maps.model.LatLng
import com.google.maps.android.compose.GoogleMap
import com.google.maps.android.compose.rememberCameraPositionState
import tiea207.projekti.services.users.UsersDatabaseHelper
import tiea207.projekti.ui.theme.ProjektiTheme

lateinit var locationClient: FusedLocationProviderClient
lateinit var db: UsersDatabaseHelper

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
                Scaffold(
                    modifier = Modifier.fillMaxSize(),
                    bottomBar = { BottomBarExample() }) { innerPadding ->
                    Column {
                        Greeting(
                            name = "Android",
                            modifier = Modifier.padding(innerPadding)
                        )
                        GoogleMapView()
                    }
                }
            }
        }
    }
}

@Composable
fun Greeting(name: String, modifier: Modifier = Modifier) {
    Column {
        Text(
            text = "Hello $name!",
            modifier = modifier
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

@SuppressLint("MissingPermission")
@Composable
fun GoogleMapView() {
    val cameraPositionState = rememberCameraPositionState()
    cameraPositionState.position = CameraPosition.fromLatLngZoom(LatLng(62.24, 25.75), 10f)

    locationClient.lastLocation
        .addOnSuccessListener { location: Location? ->
            cameraPositionState.position = CameraPosition.fromLatLngZoom(
                LatLng(location!!.latitude, location.longitude),
                15f
            )
        }

    GoogleMap(
        modifier = Modifier.fillMaxSize(),
        cameraPositionState = cameraPositionState,
    )
}

// https://developer.android.com/develop/ui/compose/components/icon-button#basic-example
@Composable
fun BottomBarExample() {
    BottomAppBar(
        modifier = Modifier.fillMaxWidth(),
        actions = {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically
            ) {
                FilledTonalIconButton(onClick = { /* do something */ }) {
                    Icon(Icons.Default.Star, contentDescription = "Localized description")
                }
                FilledTonalIconButton(
                    onClick = { /* do something */ }, // onClick >> change to FilledIconButton for eg.
                    modifier = Modifier.size(60.dp)
                ) {
                    Icon(Icons.Filled.PlayArrow, contentDescription = "Localized description")
                }
                FilledTonalIconButton(onClick = { /* do something */ }) {
                    Icon(
                        Icons.AutoMirrored.Filled.List,
                        contentDescription = "Localized description"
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