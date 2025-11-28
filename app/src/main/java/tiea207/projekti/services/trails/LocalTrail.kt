package tiea207.projekti.services.trails

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey
import tiea207.projekti.services.lipas.CityCode
import tiea207.projekti.services.lipas.Feature
import tiea207.projekti.services.lipas.Geometries
import tiea207.projekti.services.lipas.Geometry
import tiea207.projekti.services.lipas.Location
import tiea207.projekti.services.lipas.Marker
import tiea207.projekti.services.lipas.Properties
import java.util.UUID

@Entity
data class LocalTrail(
    @PrimaryKey override val id: Long = 0,
    @ColumnInfo(name = "name") override val name: String?,
    @ColumnInfo(name = "properties") override val properties: Properties?,
    @ColumnInfo(name = "location") override val location: Location?,
    @ColumnInfo(name = "city_code") override val cityCode: String?,
    @ColumnInfo(name = "owner") override val owner: String?,
    @ColumnInfo(name = "favourite") override val favourite: Boolean?,
    @ColumnInfo(name = "markers") override val markers: List<Marker>?
) : Trail {
    companion object {
        /**
         * Creates a new LocalTrail instance.
         *
         * @param name trail name (non-null)
         * @param routeLength total length of the route (defaults to 0.0)
         * @param geometry geometry used to build the trail location
         * @param owner owner of the trail (defaults to "User")
         * @param id OPTIONAL id; if 0 a random id will be generated
         * @return a new [LocalTrail] with `favourite` set to false
         */
        @JvmStatic
        fun createTrail(
            name: String,
            routeLength: Double = 0.0,
            geometry: Geometry = Geometry(),
            cityCode: String? = null,
            owner: String = "User",
            address: String = "", owner: String = "User",
            id: Long = 0,
        ): LocalTrail {
            val properties = Properties(routeLength = routeLength)
            val id = if (id != 0.toLong()) id else UUID.randomUUID().mostSignificantBits // TODO: Random ID leaves residual test data
            val location = Location(
                address = address,
                city = CityCode(cityCode)
                geometries = Geometries(listOf(Feature(geometry)))
            )
            val id = if (id != 0.toLong()) id else UUID.randomUUID().mostSignificantBits

            return LocalTrail(
                id = id,
                name = name,
                properties = properties,
                location = location,
                cityCode = cityCode,
                owner = owner,
                favourite = false,
                markers = null // For SQL queries it's faster to compare "null" than strings containing "[]"
            )
        }
    }
    // Data class can create shallow copies with LocalTrail.copy()
}