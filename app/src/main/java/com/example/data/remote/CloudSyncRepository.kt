package com.example.data.remote

import android.content.Context
import com.example.R
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await
import kotlin.coroutines.cancellation.CancellationException

class CloudSyncRepository(
    private val db: FirebaseFirestore,
    private val auth: FirebaseAuth = Firebase.auth
) {
    constructor(context: Context) : this(
        FirebaseFirestore.getInstance(
            context.applicationContext.getString(R.string.firestore_database_id)
        )
    )

    private fun requireUserId(): String =
        auth.currentUser?.uid?.takeIf { it.isNotBlank() }
            ?: throw IllegalStateException("User must be signed in with Google before accessing Firestore.")

    private fun <T> observeUserCollection(
        collectionName: String,
        clazz: Class<T>,
        userId: String
    ): Flow<List<T>> = flow {
        val uid = requireUserId()
        check(uid == userId) { "Signed-in user mismatch" }
        val path = "users/$uid/$collectionName"
        emitAll(
            db.collection("users").document(uid).collection(collectionName)
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(clazz, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val exceptionToLog = firestoreError ?: (error as? Exception)
                    if (exceptionToLog != null && auth.currentUser?.uid == uid) {
                        handleFirestoreError(exceptionToLog, OperationType.LIST, path)
                    }
                    throw error
                }
        )
    }

    fun observeFavorites(userId: String): Flow<List<FavoriteVerseDto>> =
        observeUserCollection("favorites", FavoriteVerseDto::class.java, userId)

    fun observeBookmarks(userId: String): Flow<List<BookmarkDto>> =
        observeUserCollection("bookmarks", BookmarkDto::class.java, userId)

    fun observeHighlights(userId: String): Flow<List<HighlightDto>> =
        observeUserCollection("highlights", HighlightDto::class.java, userId)

    fun observeReadingProgress(userId: String): Flow<List<ReadingProgressDto>> =
        observeUserCollection("reading_progress", ReadingProgressDto::class.java, userId)

    suspend fun saveFavorite(
        verseKey: String,
        bookNumber: Int,
        chapter: Int,
        verse: Int,
        language: String,
        verseText: String,
        reference: String
    ): Result<Unit> {
        var docPath = "users/${auth.currentUser?.uid ?: "unauthenticated"}/favorites/$verseKey"
        return try {
            val uid = requireUserId()
            require(verseKey.matches(Regex("^[a-zA-Z0-9_\\-]+$"))) { "Invalid verse key" }
            require(bookNumber in 1..66 && chapter in 1..150 && verse in 1..176)
            require(language in listOf("en", "si"))
            val safeText = verseText.take(2000).ifBlank { return Result.failure(IllegalArgumentException("Empty verse")) }
            val safeRef = reference.take(120).ifBlank { return Result.failure(IllegalArgumentException("Empty reference")) }

            val docRef = db.collection("users").document(uid).collection("favorites").document(verseKey)
            docPath = docRef.path
            val existingSnap = docRef.get().await()
            if (existingSnap.exists()) {
                docRef.update(
                    mapOf(
                        "language" to language,
                        "verseText" to safeText,
                        "reference" to safeRef,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            } else {
                docRef.set(
                    mapOf(
                        "userId" to uid,
                        "bookNumber" to bookNumber.toLong(),
                        "chapter" to chapter.toLong(),
                        "verse" to verse.toLong(),
                        "language" to language,
                        "verseText" to safeText,
                        "reference" to safeRef,
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, docPath)
            Result.failure(e)
        }
    }

    suspend fun removeFavorite(verseKey: String): Result<Unit> {
        var docPath = "users/${auth.currentUser?.uid ?: "unauthenticated"}/favorites/$verseKey"
        return try {
            val uid = requireUserId()
            val docRef = db.collection("users").document(uid).collection("favorites").document(verseKey)
            docPath = docRef.path
            docRef.delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, docPath)
            Result.failure(e)
        }
    }

    suspend fun saveBookmark(
        bookmarkId: String,
        bookNumber: Int,
        chapter: Int,
        verse: Int,
        language: String,
        note: String?,
        reference: String
    ): Result<Unit> {
        var docPath = "users/${auth.currentUser?.uid ?: "unauthenticated"}/bookmarks/$bookmarkId"
        return try {
            val uid = requireUserId()
            require(bookmarkId.matches(Regex("^[a-zA-Z0-9_\\-]+$")))
            require(bookNumber in 1..66 && chapter in 1..150 && verse in 0..176)
            require(language in listOf("en", "si"))
            val safeRef = reference.take(120)
            val cleanNote = note?.take(500)?.takeIf { it.isNotBlank() }

            val docRef = db.collection("users").document(uid).collection("bookmarks").document(bookmarkId)
            docPath = docRef.path
            val existingSnap = docRef.get().await()
            if (existingSnap.exists()) {
                val updateMap = mutableMapOf<String, Any>(
                    "verse" to verse.toLong(),
                    "language" to language,
                    "reference" to safeRef,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                if (cleanNote != null) updateMap["note"] = cleanNote
                docRef.update(updateMap).await()
            } else {
                val payload = buildMap<String, Any> {
                    put("userId", uid)
                    put("bookNumber", bookNumber.toLong())
                    put("chapter", chapter.toLong())
                    put("verse", verse.toLong())
                    put("language", language)
                    if (cleanNote != null) put("note", cleanNote)
                    put("reference", safeRef)
                    put("createdAt", FieldValue.serverTimestamp())
                    put("updatedAt", FieldValue.serverTimestamp())
                }
                docRef.set(payload).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, docPath)
            Result.failure(e)
        }
    }

    suspend fun removeBookmark(bookmarkId: String): Result<Unit> {
        var docPath = "users/${auth.currentUser?.uid ?: "unauthenticated"}/bookmarks/$bookmarkId"
        return try {
            val uid = requireUserId()
            val docRef = db.collection("users").document(uid).collection("bookmarks").document(bookmarkId)
            docPath = docRef.path
            docRef.delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, docPath)
            Result.failure(e)
        }
    }

    suspend fun saveHighlight(
        verseKey: String,
        bookNumber: Int,
        chapter: Int,
        verse: Int,
        colorName: String
    ): Result<Unit> {
        var docPath = "users/${auth.currentUser?.uid ?: "unauthenticated"}/highlights/$verseKey"
        return try {
            val uid = requireUserId()
            require(verseKey.matches(Regex("^[a-zA-Z0-9_\\-]+$")))
            require(bookNumber in 1..66 && chapter in 1..150 && verse in 1..176)
            require(colorName in listOf("GOLD", "SAPPHIRE", "EMERALD", "ROSE"))
            val docRef = db.collection("users").document(uid).collection("highlights").document(verseKey)
            docPath = docRef.path
            val existingSnap = docRef.get().await()
            if (existingSnap.exists()) {
                docRef.update(
                    mapOf(
                        "colorName" to colorName,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            } else {
                docRef.set(
                    mapOf(
                        "userId" to uid,
                        "bookNumber" to bookNumber.toLong(),
                        "chapter" to chapter.toLong(),
                        "verse" to verse.toLong(),
                        "colorName" to colorName,
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, docPath)
            Result.failure(e)
        }
    }

    suspend fun removeHighlight(verseKey: String): Result<Unit> {
        var docPath = "users/${auth.currentUser?.uid ?: "unauthenticated"}/highlights/$verseKey"
        return try {
            val uid = requireUserId()
            val docRef = db.collection("users").document(uid).collection("highlights").document(verseKey)
            docPath = docRef.path
            docRef.delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, docPath)
            Result.failure(e)
        }
    }

    suspend fun saveReadingProgress(
        progressId: String,
        kind: String,
        bookNumber: Int,
        chapter: Int,
        verse: Int,
        completedDays: Int,
        planId: String? = null
    ): Result<Unit> {
        var docPath = "users/${auth.currentUser?.uid ?: "unauthenticated"}/reading_progress/$progressId"
        return try {
            val uid = requireUserId()
            require(progressId.matches(Regex("^[a-zA-Z0-9_\\-]+$")))
            require(kind in listOf("LAST_READ", "PLAN"))
            require(bookNumber in 1..66 && chapter in 1..150 && verse in 0..176)
            require(completedDays in 0..366)
            val cleanPlanId = planId?.take(64)?.takeIf { it.isNotBlank() }

            val docRef = db.collection("users").document(uid).collection("reading_progress").document(progressId)
            docPath = docRef.path
            val existingSnap = docRef.get().await()
            if (existingSnap.exists()) {
                val updates = mutableMapOf<String, Any>(
                    "bookNumber" to bookNumber.toLong(),
                    "chapter" to chapter.toLong(),
                    "verse" to verse.toLong(),
                    "completedDays" to completedDays.toLong(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                if (cleanPlanId != null) updates["planId"] = cleanPlanId
                docRef.update(updates).await()
            } else {
                val payload = buildMap<String, Any> {
                    put("userId", uid)
                    put("kind", kind)
                    put("bookNumber", bookNumber.toLong())
                    put("chapter", chapter.toLong())
                    put("verse", verse.toLong())
                    put("completedDays", completedDays.toLong())
                    if (cleanPlanId != null) put("planId", cleanPlanId)
                    put("createdAt", FieldValue.serverTimestamp())
                    put("updatedAt", FieldValue.serverTimestamp())
                }
                docRef.set(payload).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, docPath)
            Result.failure(e)
        }
    }
}
