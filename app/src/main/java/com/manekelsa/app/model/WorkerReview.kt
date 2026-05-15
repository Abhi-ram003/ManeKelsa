package com.manekelsa.app.model

data class WorkerReview(
    val id: Long = 0,
    val workerId: String = "",
    val message: String = "",
    val createdAt: Long = 0
)
