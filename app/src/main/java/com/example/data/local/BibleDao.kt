package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface BibleDao {
    // Favorites
    @Query("SELECT * FROM favorites ORDER BY createdAt DESC")
    fun observeFavorites(): Flow<List<FavoriteEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertFavorite(favorite: FavoriteEntity)

    @Query("DELETE FROM favorites WHERE verseKey = :verseKey")
    suspend fun deleteFavorite(verseKey: String)

    // Bookmarks
    @Query("SELECT * FROM bookmarks ORDER BY createdAt DESC")
    fun observeBookmarks(): Flow<List<BookmarkEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertBookmark(bookmark: BookmarkEntity)

    @Query("DELETE FROM bookmarks WHERE bookmarkId = :bookmarkId")
    suspend fun deleteBookmark(bookmarkId: String)

    // Highlights
    @Query("SELECT * FROM highlights ORDER BY updatedAt DESC")
    fun observeHighlights(): Flow<List<HighlightEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertHighlight(highlight: HighlightEntity)

    @Query("DELETE FROM highlights WHERE verseKey = :verseKey")
    suspend fun deleteHighlight(verseKey: String)

    // Reading History
    @Query("SELECT * FROM reading_history ORDER BY visitedAt DESC LIMIT 50")
    fun observeHistory(): Flow<List<ReadingHistoryEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertHistory(entry: ReadingHistoryEntity)

    @Query("DELETE FROM reading_history")
    suspend fun clearHistory()

    // Reading Plans
    @Query("SELECT * FROM plan_progress")
    fun observePlanProgress(): Flow<List<PlanProgressEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertPlanProgress(progress: PlanProgressEntity)

    // Favorite Jesus Christ Stories
    @Query("SELECT * FROM favorite_stories ORDER BY savedAt DESC")
    fun observeFavoriteStories(): Flow<List<FavoriteStoryEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertFavoriteStory(story: FavoriteStoryEntity)

    @Query("DELETE FROM favorite_stories WHERE storyId = :storyId")
    suspend fun deleteFavoriteStory(storyId: String)
}
