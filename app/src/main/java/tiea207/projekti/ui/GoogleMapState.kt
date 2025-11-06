package tiea207.projekti.ui

import com.google.android.gms.maps.model.CameraPosition
import com.google.maps.android.compose.CameraPositionState

/**
 * Class for saving Google Maps data. Not in use, currently.
 */
data class GoogleMapState(
    val cameraPosition: CameraPosition? = null,
    val cameraPositionState: CameraPositionState? = null
)