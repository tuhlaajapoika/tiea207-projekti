package tiea207.projekti.services.trails

import androidx.room.ColumnInfo
import androidx.room.ForeignKey
import androidx.room.PrimaryKey
import tiea207.projekti.services.cities.City
import tiea207.projekti.services.lipas.Location
import tiea207.projekti.services.lipas.Marker
import tiea207.projekti.services.lipas.Properties

/**
 * Do not use this class use implementations instead.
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
    abstract fun copy(favourite: Boolean): Trail

//    open fun getAllGeometries(): List<Feature> {
// return location!!.geometries.features
//    }

}