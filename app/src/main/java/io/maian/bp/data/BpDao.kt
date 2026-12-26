package io.maian.bp.data

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface BpDao {
    @Query("SELECT * FROM bp_records ORDER BY measuredAtMillis DESC")
    fun observeAll(): Flow<List<BpRecord>>

    @Query("SELECT * FROM bp_records WHERE measuredAtMillis BETWEEN :startMillis AND :endMillis ORDER BY measuredAtMillis DESC")
    suspend fun getInRange(startMillis: Long, endMillis: Long): List<BpRecord>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(record: BpRecord): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(records: List<BpRecord>)

    @Update
    suspend fun update(record: BpRecord)

    @Delete
    suspend fun delete(record: BpRecord)

    @Query("DELETE FROM bp_records")
    suspend fun clearAll()
}
