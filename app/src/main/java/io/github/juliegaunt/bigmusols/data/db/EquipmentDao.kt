package io.github.juliegaunt.bigmusols.data.db

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Upsert
import io.github.juliegaunt.bigmusols.data.catalog.Equipment
import kotlinx.coroutines.flow.Flow

@Dao
interface EquipmentDao {
    @Query("SELECT * FROM equipment")
    fun observeEquipment(): Flow<List<EquipmentEntity>>

    @Query("SELECT * FROM weights ORDER BY type, weightLb")
    fun observeWeights(): Flow<List<WeightEntity>>

    @Query("SELECT * FROM equipment WHERE type = :type")
    suspend fun getEquipment(type: Equipment): EquipmentEntity?

    @Query("SELECT COUNT(*) FROM equipment")
    suspend fun countEquipment(): Int

    @Upsert
    suspend fun upsertEquipment(equipment: EquipmentEntity)

    /** Adds rows for equipment that has none yet, leaving existing rows alone. */
    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertMissingEquipment(equipment: List<EquipmentEntity>)

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertWeights(weights: List<WeightEntity>)

    @Upsert
    suspend fun upsertWeight(weight: WeightEntity)

    @Query("DELETE FROM weights WHERE type = :type AND weightLb = :weightLb")
    suspend fun deleteWeight(type: Equipment, weightLb: Double)

    /**
     * The first time: fills in [defaults] and their [weights]. Every time: adds a row (not owned)
     * for any kind of equipment added to the app since.
     */
    @Transaction
    suspend fun seed(defaults: List<EquipmentEntity>, weights: List<WeightEntity>) {
        if (countEquipment() == 0) {
            insertMissingEquipment(defaults)
            insertWeights(weights)
        }
        insertMissingEquipment(Equipment.entries.map { EquipmentEntity(it, owned = false) })
    }
}
