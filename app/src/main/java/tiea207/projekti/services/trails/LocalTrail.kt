package tiea207.projekti.services.trails

import androidx.room.Entity
import androidx.room.PrimaryKey
import tiea207.projekti.services.lipas.Location
import tiea207.projekti.services.lipas.Marker
import tiea207.projekti.services.lipas.Properties

@Entity
class LocalTrail(
    id: Long,
    name: String?,
    properties: Properties?,
    location: Location?,
    owner: String?,
    favourite: Boolean?,
    markers: List<Marker>? = emptyList()
) : Trail(
    id = id,
    name = name,
    properties = properties,
    location = location,
    owner = owner,
    favourite = favourite,
    markers = markers,
)