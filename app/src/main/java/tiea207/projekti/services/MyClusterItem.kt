package tiea207.projekti.services

import com.google.android.gms.maps.model.LatLng
import com.google.maps.android.clustering.ClusterItem
import tiea207.projekti.services.trails.Trail

class MyClusterItem(
    val itemtrail: Trail,
    val itemposition: LatLng,
    val itemtitle: String,
    val itemsnippet: String
) : ClusterItem {
    override fun getPosition(): LatLng = itemposition

    override fun getTitle(): String = itemtitle

    override fun getSnippet(): String = itemsnippet

    override fun getZIndex(): Float? = 0f
}