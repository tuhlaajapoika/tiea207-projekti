package tiea207.projekti.services.cities

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Upsert
import kotlinx.coroutines.flow.Flow

@Dao
interface CityDao {
    /**
     * Observe all rows in the `City` table.
     *
     * @return a cold [Flow] that emits the full list of trails; it re-emits whenever the table changes.
     */
    @Query("SELECT * FROM City")
    fun getAll(): Flow<List<City>>

    /**
     * Get a city by its name.
     *
     * @param name The name of the city to retrieve.
     * @return A flow emitting a list of cities with the given name.
     */
    @Query("SELECT * FROM City WHERE name = :name")
    fun getByName(name: String): Flow<List<City>>

    /**
     * Count all rows in the `City` table.
     *
     * @return the number of stored trails.
     */
    @Query("SELECT COUNT(*) FROM City")
    suspend fun count(): Int

    /**
     * Inserts or updates one or more [City] entities.
     *
     * This operation is an "upsert":
     * - If a [City] with the same primary key (`id`) already exists, it will be updated.
     * - If no such trail exists, a new one will be inserted.
     *
     * @param cities A list of [City] entities to insert or update.
     */
    @Upsert
    suspend fun upsertAll(cities: List<City>)

    /**
     * Insert one or more [City]s.
     * @param city one or more entities to insert.
     */
    @Insert
    suspend fun insertAll(vararg city: City)
}