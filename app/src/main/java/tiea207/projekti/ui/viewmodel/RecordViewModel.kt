package tiea207.projekti.ui.viewmodel

import androidx.compose.ui.tooling.data.position
import androidx.lifecycle.ViewModel
import com.google.android.gms.maps.model.CameraPosition
import com.google.android.gms.maps.model.LatLng
import com.google.maps.android.compose.CameraPositionState

class RecordViewModel : ViewModel() {

    // 1. Create and hold the CameraPositionState here.
    // It is now tied to the ViewModel's lifecycle, not the composable's.
    val cameraPositionState = CameraPositionState()

    // You can also add functions here to manipulate the camera from other parts
    // of your app if needed, like from a button click or another event.
    fun moveToLocation(latLng: LatLng, zoom: Float) {
        cameraPositionState.position = CameraPosition.fromLatLngZoom(latLng, zoom)
    }
}