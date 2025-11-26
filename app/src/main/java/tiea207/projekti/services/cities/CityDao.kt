package tiea207.projekti.services.cities

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface CityDao {
    @Query("SELECT * FROM City")
    fun getAll(): Flow<List<City>>

    @Query("SELECT * FROM City WHERE name = :name")
    fun getByName(name: String): Flow<List<City>>

    @Query("SELECT COUNT(*) FROM City")
    suspend fun count(): Int

    @Insert
    suspend fun insertAll(vararg city: City)
}