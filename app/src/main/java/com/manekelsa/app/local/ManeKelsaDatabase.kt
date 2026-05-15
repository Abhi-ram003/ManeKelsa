package com.manekelsa.app.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [LocalUserEntity::class, WorkerEntity::class, ReviewEntity::class],
    version = 2,
    exportSchema = true
)
abstract class ManeKelsaDatabase : RoomDatabase() {
    abstract fun userDao(): UserDao
    abstract fun workerDao(): WorkerDao
    abstract fun reviewDao(): ReviewDao

    companion object {
        @Volatile private var instance: ManeKelsaDatabase? = null

        fun get(context: Context): ManeKelsaDatabase {
            return instance ?: synchronized(this) {
                instance ?: Room.databaseBuilder(
                    context.applicationContext,
                    ManeKelsaDatabase::class.java,
                    "mane_kelsa.db"
                )
                    .fallbackToDestructiveMigration()
                    .build()
                    .also { instance = it }
            }
        }
    }
}
