package com.manekelsa.app.local

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.manekelsa.app.model.Worker

@Entity(tableName = "workers")
data class WorkerEntity(
    @PrimaryKey val id: String,
    val name: String,
    val skill: String,
    val rate: Int,
    val phone: String,
    val lat: Double,
    val lng: Double,
    val available: Boolean,
    val ratingCount: Int,
    val imageUrl: String
) {
    fun toWorker() = Worker(
        id = id,
        name = name,
        skill = skill,
        rate = rate,
        phone = phone,
        lat = lat,
        lng = lng,
        available = available,
        ratingCount = ratingCount,
        imageUrl = imageUrl
    )

    companion object {
        fun from(workerId: String, worker: Worker) = WorkerEntity(
            id = workerId,
            name = worker.name,
            skill = worker.skill,
            rate = worker.rate,
            phone = worker.phone,
            lat = worker.lat,
            lng = worker.lng,
            available = worker.available,
            ratingCount = worker.ratingCount,
            imageUrl = worker.imageUrl
        )
    }
}
