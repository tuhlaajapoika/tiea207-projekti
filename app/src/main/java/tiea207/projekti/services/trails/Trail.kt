package tiea207.projekti.services.trails

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity
data class Trail(
    @PrimaryKey val lipasId: Long,
    @ColumnInfo(name = "name") val name: String?,
//    @ColumnInfo(name = "properties") val properties: Properties?,
//    @ColumnInfo(name = "location") val location: Location?,
    @ColumnInfo(name = "owner") val owner: String?
)