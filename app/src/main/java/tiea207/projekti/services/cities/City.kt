package tiea207.projekti.services.cities

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity
data class City(
    @PrimaryKey val code: Int,
    @ColumnInfo(name = "name") val name: String? = null
)