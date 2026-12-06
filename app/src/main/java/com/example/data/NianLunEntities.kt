package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "reading_records")
data class ReadingRecordEntity(
    @PrimaryKey val id: String,
    val date: String,
    val startTime: String,
    val endTime: String,
    val book: String,
    val pages: Int,
    val duration: Int,
    val mood: String,
    val location: String = "",
    val isFinished: Boolean = false,
    val notes: String = "",
    val shelfItemId: String = ""
)

@Entity(tableName = "shelf_items")
data class ShelfItemEntity(
    @PrimaryKey val id: String,
    val type: String, // "book" or "periodical"
    val title: String,
    val author: String = "",
    val publisher: String = "",
    val issueTime: String = "",
    val category: String,
    val status: String = "reading", // "reading" or "finished"
    val color: String = "#34693F",
    val createdAt: String
)

@Entity(tableName = "app_notifications")
data class NotificationEntity(
    @PrimaryKey val id: String,
    val date: String,
    val title: String,
    val message: String,
    val timeLabel: String,
    val isRead: Boolean = false,
    val createdAtMs: Long = System.currentTimeMillis()
)
