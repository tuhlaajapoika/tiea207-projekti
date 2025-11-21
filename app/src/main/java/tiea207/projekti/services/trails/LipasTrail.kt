package tiea207.projekti.services.trails

import androidx.room.ColumnInfo
import androidx.room.Entity
import tiea207.projekti.services.lipas.Location
import tiea207.projekti.services.lipas.Marker
import tiea207.projekti.services.lipas.Properties

/**
 * Room entity representing a trail sourced from Lipas data.
 *
 * @param id numeric identifier for the trail (mapped to base `Trail` id)
 * @param name optional human-readable name for the trail
 * @param properties optional Lipas `Properties` containing metadata like route length
 * @param location optional Lipas `Location` holding geometric information
 * @param owner optional owner or creator identifier
 * @param favourite optional flag indicating whether the trail is marked as a favorite
 * @param markers optional list of Lipas `Marker` associated with this trail; defaults to an empty list
 */
@Entity
class LipasTrail(
    id: Long,
    name: String?,
    properties: Properties?,
    location: Location?,
    owner: String?,
    favourite: Boolean?,
    markers: List<Marker>? = emptyList(),
    @ColumnInfo(name = "city_code")
    val cityCode: String? = location?.city?.code
) : Trail(
    id = id,
    name = name,
    properties = properties,
    location = location,
    owner = owner,
    favourite = favourite,
    markers = markers,
) {

    override fun copy(favourite: Boolean): Trail {
        return LipasTrail(
            id = this.id,
            name = this.name,
            properties = this.properties,
            location = this.location,
            owner = this.owner,
            favourite = favourite,
            markers = this.markers
        )
    }
}