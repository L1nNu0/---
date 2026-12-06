package com.example.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface ReadingRecordDao {
    @Query("SELECT * FROM reading_records ORDER BY date DESC, startTime ASC")
    fun observeAll(): Flow<List<ReadingRecordEntity>>

    @Query("SELECT COUNT(*) FROM reading_records")
    suspend fun count(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(record: ReadingRecordEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertAll(records: List<ReadingRecordEntity>)

    @Query("DELETE FROM reading_records WHERE id = :id")
    suspend fun deleteById(id: String)

    @Query("DELETE FROM reading_records")
    suspend fun deleteAll()
}

@Dao
interface ShelfItemDao {
    @Query("SELECT * FROM shelf_items ORDER BY createdAt DESC, id DESC")
    fun observeAll(): Flow<List<ShelfItemEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(item: ShelfItemEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertAll(items: List<ShelfItemEntity>)

    @Query("DELETE FROM shelf_items WHERE id = :id")
    suspend fun deleteById(id: String)

    @Query("DELETE FROM shelf_items")
    suspend fun deleteAll()
}

@Dao
interface NotificationDao {
    @Query("SELECT * FROM app_notifications ORDER BY createdAtMs DESC")
    fun observeAll(): Flow<List<NotificationEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(notification: NotificationEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertAll(notifications: List<NotificationEntity>)

    @Query("UPDATE app_notifications SET isRead = 1")
    suspend fun markAllRead()

    @Query("DELETE FROM app_notifications")
    suspend fun deleteAll()
}
