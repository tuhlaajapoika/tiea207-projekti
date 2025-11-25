package tiea207.projekti.services.trails

import androidx.room.ColumnInfo
import androidx.room.PrimaryKey
import tiea207.projekti.services.lipas.Location
import tiea207.projekti.services.lipas.Marker
import tiea207.projekti.services.lipas.Properties

/**
 * Base abstract model for a Trail entity.
 * Implementations include [LipasTrail] (remote/sync) and [LocalTrail] (user-created).
 *
 * @property id primary key for the trail
 * @property name optional human-friendly name
 * @property properties optional metadata (e.g. route length)
 * @property location optional geometric information for the trail
 * @property owner optional owner identifier
 * @property favourite optional flag indicating user favourite state
 * @property markers optional list of markers associated with the trail
 */
abstract class Trail(
    @PrimaryKey val id: Long,
    @ColumnInfo(name = "name") val name: String?,
    @ColumnInfo(name = "properties") val properties: Properties?,
    @ColumnInfo(name = "location") val location: Location?,
    @ColumnInfo(name = "owner") val owner: String?,
    @ColumnInfo(name = "favourite") val favourite: Boolean? = false,
    @ColumnInfo(name = "markers") val markers: List<Marker>? = emptyList()
) {
    /**
     * Return a copy of this Trail with a modified favourite flag.
     * Implementations should return the concrete type as a `Trail`.
     */
    abstract fun copy(favourite: Boolean): Trail

//    open fun getAllGeometries(): List<Feature> {
// return location!!.geometries.features
//    }

}