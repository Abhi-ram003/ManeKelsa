package com.manekelsa.app.data

import android.content.Context
import com.manekelsa.app.ManeKelsaApp
import com.manekelsa.app.local.ManeKelsaDatabase
import com.manekelsa.app.local.ReviewEntity
import com.manekelsa.app.local.WorkerEntity
import com.manekelsa.app.model.Worker
import com.manekelsa.app.model.WorkerReview
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class WorkerRepository(
    context: Context = ManeKelsaApp.appContext
) {
    private val database = ManeKelsaDatabase.get(context)
    private val workerDao = database.workerDao()
    private val reviewDao = database.reviewDao()

    fun observeWorkers(): Flow<List<Worker>> {
        return workerDao.observeWorkers().map { workers ->
            workers.map { it.toWorker() }
        }
    }

    suspend fun getWorker(workerId: String): Worker? {
        return workerDao.getWorker(workerId)?.toWorker()
    }

    suspend fun saveWorker(workerId: String, worker: Worker) {
        workerDao.upsert(WorkerEntity.from(workerId, worker))
    }

    suspend fun setAvailability(workerId: String, available: Boolean) {
        workerDao.setAvailability(workerId, available)
    }

    suspend fun incrementRating(workerId: String) {
        workerDao.incrementRating(workerId)
    }

    fun observeReviews(workerId: String): Flow<List<WorkerReview>> {
        return reviewDao.observeReviews(workerId).map { reviews ->
            reviews.map { it.toReview() }
        }
    }

    suspend fun addReview(workerId: String, message: String) {
        reviewDao.insert(
            ReviewEntity(
                workerId = workerId,
                message = message,
                createdAt = System.currentTimeMillis()
            )
        )
    }
}
