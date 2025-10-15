package tiea207.projekti.services.routes

import com.google.android.gms.maps.model.LatLng
import kotlinx.serialization.Serializable

data class Trail(
    val name: List<String>,
    val description: List<String>,
    val geometry: MutableList<List<Float>>
)