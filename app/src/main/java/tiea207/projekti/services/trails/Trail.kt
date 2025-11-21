package tiea207.projekti.services.trails

import androidx.room.ColumnInfo
import androidx.room.PrimaryKey
import tiea207.projekti.services.lipas.Feature
import tiea207.projekti.services.lipas.Geometries
import tiea207.projekti.services.lipas.Geometry
import tiea207.projekti.services.lipas.Location
import tiea207.projekti.services.lipas.Marker
import tiea207.projekti.services.lipas.Properties
import java.util.UUID

open class Trail(
    @PrimaryKey val id: Long,
    @ColumnInfo(name = "name") val name: String?,
    @ColumnInfo(name = "properties") val properties: Properties?,
    @ColumnInfo(name = "location") val location: Location?,
    @ColumnInfo(name = "owner") val owner: String?,
    @ColumnInfo(name = "favourite") val favourite: Boolean? = false,
    @ColumnInfo(name = "markers") val markers: List<Marker>? = emptyList()
) {
//    open fun getAllGeometries(): List<Feature> {
// return location!!.geometries.features
//    }

}