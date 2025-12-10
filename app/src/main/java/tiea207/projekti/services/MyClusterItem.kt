package tiea207.projekti.services

import com.google.android.gms.maps.model.LatLng
import com.google.maps.android.clustering.ClusterItem
import tiea207.projekti.services.trails.Trail

/**
 * TODO: Documentation
 */
class MyClusterItem(
    val trail: Trail,
    private val position: LatLng
) : ClusterItem {

    // The other properties are derived directly from the trail object.
    private val title: String = trail.name ?: "Nimetön reitti"
    private val snippet: String = trail.location?.address ?: "Ei osoitetta"
    //private val cityCode: String? = trail.cityCode

    override fun getPosition(): LatLng = position
    override fun getTitle(): String = title
    override fun getSnippet(): String = snippet
    override fun getZIndex(): Float? = 0f
}