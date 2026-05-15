package com.manekelsa.app.local

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.manekelsa.app.model.WorkerReview

@Entity(tableName = "reviews")
data class ReviewEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val workerId: String,
    val message: String,
    val createdAt: Long
) {
    fun toReview() = WorkerReview(
        id = id,
        workerId = workerId,
        message = message,
        createdAt = createdAt
    )
}
