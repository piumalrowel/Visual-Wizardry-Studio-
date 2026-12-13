package com.example.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "favorites")
data class FavoriteEntity(
    @PrimaryKey val verseKey: String, // e.g. "43_3_16"
    val bookNumber: Int,
    val chapter: Int,
    val verse: Int,
    val languageCode: String,
    val verseText: String,
    val reference: String,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "bookmarks")
data class BookmarkEntity(
    @PrimaryKey val bookmarkId: String, // e.g. "43_3" or "43_3_16"
    val bookNumber: Int,
    val chapter: Int,
    val verse: Int, // 0 for chapter bookmark
    val languageCode: String,
    val note: String = "",
    val reference: String,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "highlights")
data class HighlightEntity(
    @PrimaryKey val verseKey: String,
    val bookNumber: Int,
    val chapter: Int,
    val verse: Int,
    val colorName: String,
    val updatedAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "reading_history")
data class ReadingHistoryEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val bookNumber: Int,
    val chapter: Int,
    val languageCode: String,
    val visitedAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "plan_progress")
data class PlanProgressEntity(
    @PrimaryKey val planId: String,
    val completedDaysCount: Int,
    val updatedAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "favorite_stories")
data class FavoriteStoryEntity(
    @PrimaryKey val storyId: String,
    val categoryId: String,
    val titleEn: String,
    val titleSi: String,
    val primaryRef: String,
    val savedAt: Long = System.currentTimeMillis()
)
