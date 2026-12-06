package com.example.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [
        ReadingRecordEntity::class,
        ShelfItemEntity::class,
        NotificationEntity::class
    ],
    version = 1,
    exportSchema = false
)
abstract class NianLunDatabase : RoomDatabase() {
    abstract fun readingRecordDao(): ReadingRecordDao
    abstract fun shelfItemDao(): ShelfItemDao
    abstract fun notificationDao(): NotificationDao

    companion object {
        @Volatile
        private var INSTANCE: NianLunDatabase? = null

        fun getInstance(context: Context): NianLunDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    NianLunDatabase::class.java,
                    "nianlun_reading.db"
                ).build().also { INSTANCE = it }
            }
        }
    }
}
