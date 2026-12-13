package com.example.data.remote

import androidx.annotation.Keep
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp

@Keep
@IgnoreExtraProperties
data class FavoriteVerseDto(
    @DocumentId val id: String = "",
    val userId: String = "",
    val bookNumber: Long = 1L,
    val chapter: Long = 1L,
    val verse: Long = 1L,
    val language: String = "en",
    val verseText: String = "",
    val reference: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class BookmarkDto(
    @DocumentId val id: String = "",
    val userId: String = "",
    val bookNumber: Long = 1L,
    val chapter: Long = 1L,
    val verse: Long = 0L,
    val language: String = "en",
    val note: String? = null,
    val reference: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class HighlightDto(
    @DocumentId val id: String = "",
    val userId: String = "",
    val bookNumber: Long = 1L,
    val chapter: Long = 1L,
    val verse: Long = 1L,
    val colorName: String = "GOLD",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class ReadingProgressDto(
    @DocumentId val id: String = "",
    val userId: String = "",
    val kind: String = "LAST_READ",
    val bookNumber: Long = 1L,
    val chapter: Long = 1L,
    val verse: Long = 1L,
    val completedDays: Long = 0L,
    val planId: String? = null,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)
