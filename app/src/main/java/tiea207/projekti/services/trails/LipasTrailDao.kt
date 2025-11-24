package tiea207.projekti.services.trails

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

/**
 * DAO for accessing and mutating [LipasTrail] entities in the Room database.
 */
@Dao
interface LipasTrailDao {
    /**
     * Observe all rows in the `LipasTrail` table.
     *
     * @return a cold [Flow] that emits the full list of trails; it re-emits whenever the table
     * changes.
     */
    @Query("SELECT * FROM LipasTrail")
    fun getAll(): Flow<List<LipasTrail>>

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
}