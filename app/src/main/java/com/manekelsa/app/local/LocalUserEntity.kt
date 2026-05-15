package com.manekelsa.app.local

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "users",
    indices = [Index(value = ["email"], unique = true)]
)
data class LocalUserEntity(
    @PrimaryKey val uid: String,
    val name: String,
    val email: String,
    val password: String,
    val phone: String,
    val role: String
)
