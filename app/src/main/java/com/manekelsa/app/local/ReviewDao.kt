package com.manekelsa.app.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface ReviewDao {
    @Query("SELECT * FROM reviews WHERE workerId = :workerId ORDER BY createdAt DESC")
    fun observeReviews(workerId: String): Flow<List<ReviewEntity>>

    @Insert
    suspend fun insert(review: ReviewEntity)
}
