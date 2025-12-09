package tiea207.projekti.services.trails

import androidx.paging.PagingSource
import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import androidx.room.RawQuery
import androidx.room.Transaction
import androidx.room.Update
import androidx.room.Upsert
import androidx.sqlite.db.SimpleSQLiteQuery
import kotlinx.coroutines.flow.Flow
import tiea207.projekti.services.lipas.SportSite

/**
 * DAO for accessing and mutating [LipasTrail] entities in the Room database.
 */
@Dao
interface LipasTrailDao {
    /**
     * Observe all rows in the `LipasTrail` table.
     *
     * @return a cold [Flow] that emits the full list of trails; it re-emits whenever the table changes.
     */
    @Query("SELECT * FROM LipasTrail")
    fun getAll(): Flow<List<LipasTrail>>


    @Query("SELECT * FROM LipasTrail")
    fun getAllPaged(): PagingSource<Int, LipasTrail>

    @RawQuery(observedEntities = [LipasTrail::class])
    fun getAllPagedSorted(query: SimpleSQLiteQuery): PagingSource<Int, LipasTrail>

    /**
     * Returns a simple list of all trails matching a query.
     * Used for the main search feature.
     * @param query the search query.
     * @return a list of [LipasTrail] matching the query.
     */
    @Query(
        """
        SELECT * FROM LipasTrail
            WHERE name LIKE '%' || :query || '%' OR
            location LIKE '%' || :query || '%' OR
            city_code IN (SELECT code FROM City WHERE name LIKE '%' || :query || '%')
        """
    )
    suspend fun getAllMatchingQuery(query: String): List<LipasTrail>

    /**
     * Count all rows in the `LipasTrail` table.
     *
     * @return the number of stored trails.
     */
    @Query("SELECT COUNT(*) FROM LipasTrail")
    suspend fun count(): Int

    /**
     * Insert one or more [LipasTrail]s.
     * @param lipasTrails one or more entities to insert.
     */
    @Insert
    suspend fun insertAll(vararg lipasTrails: LipasTrail)

    /**
     * Inserts or updates one or more [LipasTrail] entities.
     *
     * This operation is an "upsert":
     * - If a [LipasTrail] with the same primary key (`id`) already exists, it will be updated.
     * - If no such trail exists, a new one will be inserted.
     *
     * @param trails A list of [LipasTrail] entities to insert or update.
     */
    @Upsert
    suspend fun upsertAll(trails: List<LipasTrail>)

    /**
     * Fetches only the user-specific data for all trails, for efficient merging.
     *
     * @return A list of [LipasTrailUserData] containing only the fields needed for merging.
     */
    @Query("SELECT id, favourite, markers FROM LipasTrail WHERE favourite = 1 OR (markers IS NOT NULL AND markers != '[]')")
    suspend fun getAllUserData(): List<LipasTrailUserData>

    /**
     * Update an existing [LipasTrail] row, matching by its primary key (`id`).
     * @param lipasTrail the entity with updated fields. Its `id` must match an existing row.
     * @return number of rows updated (0 if no row with the given `id` exists, 1 on success).
     */
    @Update
    suspend fun update(lipasTrail: LipasTrail): Int

    /**
     * Partially update the `favourite` flag for a trail without loading the full entity.
     *
     * @param id the primary key of the row to update.
     * @param favourite the new value for the `favourite` column.
     */
    @Query("UPDATE LipasTrail SET favourite = :favourite WHERE id = :id")
    suspend fun updateFavourite(id: Long, favourite: Boolean)

    /**
     * Sync the local database with the network data preserving user data.
     * Runs as Dao Transaction (for Upsert) to help with cursorWindow size.
     * @param sportSites List containing [SportSite] entities synced from LIPAS.
     * @see androidx.room.Transaction
     */
    @Transaction
    suspend fun syncWithNetwork(sportSites: List<SportSite>) {
        val existingUserData = getAllUserData().associateBy { it.id }

        val trailsToUpsert = sportSites.map { sportSite ->
            val existingData = existingUserData[sportSite.lipasId]
            if (existingData != null) {
                // Merge logic that updates existing
                LipasTrail(
                    id = sportSite.lipasId,
                    name = sportSite.name,
                    properties = sportSite.properties,
                    location = sportSite.location,
                    owner = sportSite.owner,
                    cityCode = sportSite.location?.city?.code,
                    favourite = existingData.favourite, // Preserves existing value
                    markers = existingData.markers      // Preserve existing markers
                )
            } else {
                // Inserts new LipasTrail that has no user data.
                LipasTrail(
                    id = sportSite.lipasId,
                    name = sportSite.name,
                    properties = sportSite.properties,
                    location = sportSite.location,
                    owner = sportSite.owner,
                    cityCode = sportSite.location?.city?.code,
                    favourite = false,
                    markers = null // For SQL queries: comparing NULL is faster than comparing strings containing "[]"
                )
            }
        }
        upsertAll(trailsToUpsert)
    }

    /**
     * Get all trails with NULL city_code for back-filling the missing data after sync.
     * @return a list of trails with NULL city_code.
     */
    @Query("SELECT * FROM LipasTrail WHERE city_code IS NULL")
    suspend fun getTrailsWithNullCityCode(): List<LipasTrail>

}