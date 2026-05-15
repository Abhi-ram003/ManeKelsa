package com.manekelsa.app.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface WorkerDao {
    @Query("SELECT * FROM workers")
    fun observeWorkers(): Flow<List<WorkerEntity>>

    @Query("SELECT * FROM workers WHERE id = :workerId LIMIT 1")
    suspend fun getWorker(workerId: String): WorkerEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(worker: WorkerEntity)

    @Query("UPDATE workers SET available = :available WHERE id = :workerId")
    suspend fun setAvailability(workerId: String, available: Boolean)

    @Query("UPDATE workers SET ratingCount = ratingCount + 1 WHERE id = :workerId")
    suspend fun incrementRating(workerId: String)
}
