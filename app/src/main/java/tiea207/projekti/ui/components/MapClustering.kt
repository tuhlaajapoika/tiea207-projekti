package tiea207.projekti.ui.components

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext
import com.google.maps.android.clustering.Cluster
import com.google.maps.android.clustering.ClusterManager
import com.google.maps.android.clustering.view.DefaultClusterRenderer
import com.google.maps.android.compose.MapEffect
import com.google.maps.android.compose.MapsComposeExperimentalApi
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import tiea207.projekti.services.MyClusterItem

/**
 * A clustering composable that offloads work to a background thread.
 * This prevents UI jank (skipped frames) when zooming or panning the map.
 *
 * Uses MapsComposeExperimentalApi function [MapEffect]
 *
 * @param items The list of items to cluster.
 * @param onClusterClick Callback to handle cluster clicks.
 * @param onClusterItemClick Callback to handle cluster item clicks.
 */
@OptIn(MapsComposeExperimentalApi::class)
@Composable
fun MapClustering(
    items: List<MyClusterItem>,
    onClusterClick: (Cluster<MyClusterItem>) -> Boolean,
    onClusterItemClick: (MyClusterItem) -> Boolean
) {
    val context = LocalContext.current

    // Remember the created ClusterManager instance that will be configured inside MapEffect.
    val clusterManager = remember { mutableStateOf<ClusterManager<MyClusterItem>?>(null) }
    MapEffect(Unit) { map ->
        if (clusterManager.value == null) {
            clusterManager.value = ClusterManager(context, map)
        }
        val manager = clusterManager.value!!
        manager.renderer = DefaultClusterRenderer(context, map, manager)

        map.setOnCameraIdleListener(manager)
        map.setOnMarkerClickListener(manager) // Important for handling all marker clicks

        manager.setOnClusterItemClickListener { item ->
            onClusterItemClick(item)
        }

        manager.setOnClusterClickListener { cluster ->
            onClusterClick(cluster)
        }
    }

    // This separate effect now safely updates the items when the list changes.
    LaunchedEffect(items, clusterManager.value) {
        clusterManager.value?.let { manager ->
            withContext(Dispatchers.Default) {
                manager.clearItems()
                manager.addItems(items)
            }
            manager.cluster()
        }
    }
}