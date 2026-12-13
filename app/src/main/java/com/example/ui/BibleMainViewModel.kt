package com.example.ui

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.audio.AudioPlayerState
import com.example.audio.BibleAudioPlayer
import com.example.data.catalog.BibleBooksCatalog
import com.example.data.catalog.DevotionalsAndPlansCatalog
import com.example.data.local.BibleDao
import com.example.data.local.BibleTextRepository
import com.example.data.local.BookmarkEntity
import com.example.data.local.FavoriteEntity
import com.example.data.local.FavoriteStoryEntity
import com.example.data.local.HighlightEntity
import com.example.data.local.PlanProgressEntity
import com.example.data.local.PreferencesRepository
import com.example.data.local.ReadingHistoryEntity
import com.example.data.local.UserSettings
import com.example.data.model.BibleLanguage
import com.example.data.model.BibleVerse
import com.example.data.model.DailyVersePrompt
import com.example.data.model.HighlightColor
import com.example.data.model.JesusStory
import com.example.data.model.ScriptureRefRange
import com.example.data.model.SearchResult
import com.example.data.model.ThemeMode
import com.example.data.remote.CloudSyncRepository
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlin.coroutines.cancellation.CancellationException

sealed interface UiState<out T> {
    data object Loading : UiState<Nothing>
    data class Success<T>(val data: T) : UiState<T>
    data class Error(val message: String) : UiState<Nothing>
}

class BibleMainViewModel(
    private val bibleTextRepo: BibleTextRepository,
    private val dao: BibleDao,
    private val prefsRepo: PreferencesRepository,
    private val audioPlayer: BibleAudioPlayer,
    private val cloudSyncRepo: CloudSyncRepository?,
    private val currentUserId: String?
) : ViewModel() {

    val settings: StateFlow<UserSettings> = prefsRepo.settingsFlow
        .stateIn(viewModelScope, SharingStarted.Eagerly, UserSettings())

    private val _chapterVerses = MutableStateFlow<UiState<List<BibleVerse>>>(UiState.Loading)
    val chapterVerses: StateFlow<UiState<List<BibleVerse>>> = _chapterVerses.asStateFlow()

    private val _dailyVerse = MutableStateFlow<Pair<DailyVersePrompt, BibleVerse?>>(
        DevotionalsAndPlansCatalog.todaysVersePrompt() to null
    )
    val dailyVerse: StateFlow<Pair<DailyVersePrompt, BibleVerse?>> = _dailyVerse.asStateFlow()

    private val _devotionalVerse = MutableStateFlow<BibleVerse?>(null)
    val devotionalVerse: StateFlow<BibleVerse?> = _devotionalVerse.asStateFlow()

    val favorites: StateFlow<List<FavoriteEntity>> = dao.observeFavorites()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

    val favoriteStories: StateFlow<List<FavoriteStoryEntity>> = dao.observeFavoriteStories()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

    val bookmarks: StateFlow<List<BookmarkEntity>> = dao.observeBookmarks()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

    val highlights: StateFlow<Map<String, HighlightColor>> = dao.observeHighlights()
        .map { list ->
            list.mapNotNull { entity ->
                HighlightColor.fromKey(entity.colorName)?.let { entity.verseKey to it }
            }.toMap()
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyMap())

    val history: StateFlow<List<ReadingHistoryEntity>> = dao.observeHistory()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

    val planProgress: StateFlow<Map<String, Int>> = dao.observePlanProgress()
        .map { list -> list.associate { it.planId to it.completedDaysCount } }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyMap())

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    private val _searchResults = MutableStateFlow<UiState<List<SearchResult>>>(UiState.Success(emptyList()))
    val searchResults: StateFlow<UiState<List<SearchResult>>> = _searchResults.asStateFlow()

    val audioState: StateFlow<AudioPlayerState> = audioPlayer.state

    private val _statusMessage = MutableStateFlow<String?>(null)
    val statusMessage: StateFlow<String?> = _statusMessage.asStateFlow()

    private var searchJob: Job? = null

    init {
        viewModelScope.launch {
            try {
                val initial = prefsRepo.settingsFlow.first()
                loadChapterInternal(initial.language, initial.lastBookNumber, initial.lastChapter, recordHistory = false)
                refreshDailyScriptures(initial.language)
                // Preload the alternate language in background for instant switching
                val other = if (initial.language == BibleLanguage.ENGLISH) BibleLanguage.SINHALA else BibleLanguage.ENGLISH
                bibleTextRepo.preload(other)
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e("BibleMainVM", "Failed initial Bible load", e)
                _statusMessage.value = e.localizedMessage ?: "Failed to load Bible text"
            }
        }

        // Reload chapter & daily verse whenever language or reading position changes
        viewModelScope.launch {
            prefsRepo.settingsFlow
                .map { Triple(it.language, it.lastBookNumber, it.lastChapter) }
                .distinctUntilChanged()
                .collect { (lang, book, chap) ->
                    loadChapterInternal(lang, book, chap, recordHistory = false)
                    try {
                        refreshDailyScriptures(lang)
                        if (_searchQuery.value.isNotBlank()) {
                            performSearch(lang, _searchQuery.value)
                        }
                    } catch (e: CancellationException) {
                        throw e
                    } catch (e: Exception) {
                        Log.e("BibleMainVM", "Failed updating daily scriptures", e)
                        _statusMessage.value = e.localizedMessage ?: "Failed to load Bible text"
                    }
                }
        }

        // Attach Firestore realtime listeners ONLY when signed in with a non-blank UID
        val uid = currentUserId?.takeIf { it.isNotBlank() }
        if (uid != null && cloudSyncRepo != null) {
            observeCloudSync(uid, cloudSyncRepo)
        }
    }

    private fun observeCloudSync(uid: String, syncRepo: CloudSyncRepository) {
        viewModelScope.launch {
            syncRepo.observeFavorites(uid)
                .catch { error -> handleCloudStreamError("favorites", error) }
                .collect { cloudFavs ->
                    cloudFavs.forEach { dto ->
                        dao.upsertFavorite(
                            FavoriteEntity(
                                verseKey = dto.id.ifBlank { "${dto.bookNumber}_${dto.chapter}_${dto.verse}" },
                                bookNumber = dto.bookNumber.toInt(),
                                chapter = dto.chapter.toInt(),
                                verse = dto.verse.toInt(),
                                languageCode = dto.language,
                                verseText = dto.verseText,
                                reference = dto.reference,
                                createdAt = dto.createdAt?.toDate()?.time ?: System.currentTimeMillis()
                            )
                        )
                    }
                }
        }

        viewModelScope.launch {
            syncRepo.observeBookmarks(uid)
                .catch { error -> handleCloudStreamError("bookmarks", error) }
                .collect { cloudBookmarks ->
                    cloudBookmarks.forEach { dto ->
                        dao.upsertBookmark(
                            BookmarkEntity(
                                bookmarkId = dto.id.ifBlank { "${dto.bookNumber}_${dto.chapter}_${dto.verse}" },
                                bookNumber = dto.bookNumber.toInt(),
                                chapter = dto.chapter.toInt(),
                                verse = dto.verse.toInt(),
                                languageCode = dto.language,
                                note = dto.note.orEmpty(),
                                reference = dto.reference,
                                createdAt = dto.createdAt?.toDate()?.time ?: System.currentTimeMillis()
                            )
                        )
                    }
                }
        }

        viewModelScope.launch {
            syncRepo.observeHighlights(uid)
                .catch { error -> handleCloudStreamError("highlights", error) }
                .collect { cloudHighlights ->
                    cloudHighlights.forEach { dto ->
                        dao.upsertHighlight(
                            HighlightEntity(
                                verseKey = dto.id.ifBlank { "${dto.bookNumber}_${dto.chapter}_${dto.verse}" },
                                bookNumber = dto.bookNumber.toInt(),
                                chapter = dto.chapter.toInt(),
                                verse = dto.verse.toInt(),
                                colorName = dto.colorName,
                                updatedAt = dto.updatedAt?.toDate()?.time ?: System.currentTimeMillis()
                            )
                        )
                    }
                }
        }

        viewModelScope.launch {
            syncRepo.observeReadingProgress(uid)
                .catch { error -> handleCloudStreamError("reading_progress", error) }
                .collect { progressList ->
                    progressList.filter { it.kind == "PLAN" && !it.planId.isNullOrBlank() }.forEach { dto ->
                        dao.upsertPlanProgress(
                            PlanProgressEntity(
                                planId = dto.planId!!,
                                completedDaysCount = dto.completedDays.toInt(),
                                updatedAt = dto.updatedAt?.toDate()?.time ?: System.currentTimeMillis()
                            )
                        )
                    }
                }
        }
    }

    private fun handleCloudStreamError(streamName: String, error: Throwable) {
        val firestoreError = generateSequence(error) { it.cause }
            .filterIsInstance<FirebaseFirestoreException>()
            .firstOrNull()
        if (firestoreError == null && error is CancellationException) throw error
        val rootError = firestoreError ?: error
        Log.w("BibleMainVM", "Cloud sync stream ($streamName) warning", rootError)
        _statusMessage.value = rootError.localizedMessage ?: "Cloud sync temporarily unavailable"
    }

    private suspend fun refreshDailyScriptures(language: BibleLanguage) {
        val prompt = DevotionalsAndPlansCatalog.todaysVersePrompt()
        val verse = bibleTextRepo.getVerse(language, prompt.bookNumber, prompt.chapter, prompt.verse)
        _dailyVerse.value = prompt to verse

        val dev = DevotionalsAndPlansCatalog.todaysDevotional()
        _devotionalVerse.value = bibleTextRepo.getVerse(language, dev.bookNumber, dev.chapter, dev.verse)
    }

    private suspend fun loadChapterInternal(
        language: BibleLanguage,
        bookNumber: Int,
        chapter: Int,
        recordHistory: Boolean
    ) {
        _chapterVerses.value = UiState.Loading
        try {
            val safeBook = bookNumber.coerceIn(1, 66)
            val maxChap = BibleBooksCatalog.getBook(safeBook).chapterCount
            val safeChapter = chapter.coerceIn(1, maxChap)
            val verses = bibleTextRepo.getChapter(language, safeBook, safeChapter)
            _chapterVerses.value = UiState.Success(verses)
            if (recordHistory) {
                dao.insertHistory(
                    ReadingHistoryEntity(
                        bookNumber = safeBook,
                        chapter = safeChapter,
                        languageCode = language.code
                    )
                )
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            _chapterVerses.value = UiState.Error(e.localizedMessage ?: "Failed to load Bible chapter")
        }
    }

    fun openChapter(bookNumber: Int, chapter: Int, recordHistory: Boolean = true) {
        val safeBook = bookNumber.coerceIn(1, 66)
        val maxChap = BibleBooksCatalog.getBook(safeBook).chapterCount
        val safeChapter = chapter.coerceIn(1, maxChap)
        viewModelScope.launch {
            val lang = settings.value.language
            prefsRepo.setLastRead(safeBook, safeChapter)
            loadChapterInternal(lang, safeBook, safeChapter, recordHistory)
            if (currentUserId != null && cloudSyncRepo != null) {
                cloudSyncRepo.saveReadingProgress(
                    progressId = "last_read",
                    kind = "LAST_READ",
                    bookNumber = safeBook,
                    chapter = safeChapter,
                    verse = 1,
                    completedDays = 0
                )
            }
        }
    }

    fun nextChapter() {
        val cur = settings.value
        val book = BibleBooksCatalog.getBook(cur.lastBookNumber)
        if (cur.lastChapter < book.chapterCount) {
            openChapter(cur.lastBookNumber, cur.lastChapter + 1)
        } else if (cur.lastBookNumber < 66) {
            openChapter(cur.lastBookNumber + 1, 1)
        }
    }

    fun previousChapter() {
        val cur = settings.value
        if (cur.lastChapter > 1) {
            openChapter(cur.lastBookNumber, cur.lastChapter - 1)
        } else if (cur.lastBookNumber > 1) {
            val prev = BibleBooksCatalog.getBook(cur.lastBookNumber - 1)
            openChapter(prev.number, prev.chapterCount)
        }
    }

    fun switchLanguage(language: BibleLanguage) {
        viewModelScope.launch {
            prefsRepo.setLanguage(language)
        }
    }

    fun setFontSize(sizeSp: Float) {
        viewModelScope.launch {
            prefsRepo.setFontSize(sizeSp)
        }
    }

    fun setThemeMode(mode: ThemeMode) {
        viewModelScope.launch {
            prefsRepo.setThemeMode(mode)
        }
    }

    fun setGithubOwner(owner: String) {
        viewModelScope.launch {
            prefsRepo.setGithubOwner(owner)
            _statusMessage.value = "GitHub repository updated"
        }
    }

    fun setCustomApkUrl(url: String) {
        viewModelScope.launch {
            prefsRepo.setCustomApkUrl(url)
            _statusMessage.value = "GitHub APK download link saved"
        }
    }

    fun toggleFavorite(verse: BibleVerse) {
        viewModelScope.launch {
            val key = verse.verseKey
            val exists = favorites.value.any { it.verseKey == key }
            if (exists) {
                dao.deleteFavorite(key)
                if (currentUserId != null && cloudSyncRepo != null) {
                    cloudSyncRepo.removeFavorite(key)
                }
                _statusMessage.value = "Removed from favorites"
            } else {
                val ref = BibleBooksCatalog.formatReference(
                    verse.bookNumber, verse.chapter, verse.verse, verse.language
                )
                dao.upsertFavorite(
                    FavoriteEntity(
                        verseKey = key,
                        bookNumber = verse.bookNumber,
                        chapter = verse.chapter,
                        verse = verse.verse,
                        languageCode = verse.language.code,
                        verseText = verse.text,
                        reference = ref
                    )
                )
                if (currentUserId != null && cloudSyncRepo != null) {
                    cloudSyncRepo.saveFavorite(
                        verseKey = key,
                        bookNumber = verse.bookNumber,
                        chapter = verse.chapter,
                        verse = verse.verse,
                        language = verse.language.code,
                        verseText = verse.text,
                        reference = ref
                    )
                }
                _statusMessage.value = "Saved to favorites"
            }
        }
    }

    fun toggleBookmark(bookNumber: Int, chapter: Int, verse: Int = 0, note: String = "") {
        viewModelScope.launch {
            val id = if (verse > 0) "${bookNumber}_${chapter}_${verse}" else "${bookNumber}_${chapter}"
            val exists = bookmarks.value.any { it.bookmarkId == id }
            if (exists && note.isBlank()) {
                dao.deleteBookmark(id)
                if (currentUserId != null && cloudSyncRepo != null) {
                    cloudSyncRepo.removeBookmark(id)
                }
                _statusMessage.value = "Bookmark removed"
            } else {
                val lang = settings.value.language
                val ref = BibleBooksCatalog.formatReference(
                    bookNumber, chapter, verse.takeIf { it > 0 }, lang
                )
                dao.upsertBookmark(
                    BookmarkEntity(
                        bookmarkId = id,
                        bookNumber = bookNumber,
                        chapter = chapter,
                        verse = verse,
                        languageCode = lang.code,
                        note = note,
                        reference = ref
                    )
                )
                if (currentUserId != null && cloudSyncRepo != null) {
                    cloudSyncRepo.saveBookmark(
                        bookmarkId = id,
                        bookNumber = bookNumber,
                        chapter = chapter,
                        verse = verse,
                        language = lang.code,
                        note = note.takeIf { it.isNotBlank() },
                        reference = ref
                    )
                }
                _statusMessage.value = "Bookmark saved"
            }
        }
    }

    fun deleteBookmark(bookmarkId: String) {
        viewModelScope.launch {
            dao.deleteBookmark(bookmarkId)
            if (currentUserId != null && cloudSyncRepo != null) {
                cloudSyncRepo.removeBookmark(bookmarkId)
            }
        }
    }

    fun setHighlight(verse: BibleVerse, color: HighlightColor?) {
        viewModelScope.launch {
            val key = verse.verseKey
            if (color == null) {
                dao.deleteHighlight(key)
                if (currentUserId != null && cloudSyncRepo != null) {
                    cloudSyncRepo.removeHighlight(key)
                }
            } else {
                dao.upsertHighlight(
                    HighlightEntity(
                        verseKey = key,
                        bookNumber = verse.bookNumber,
                        chapter = verse.chapter,
                        verse = verse.verse,
                        colorName = color.colorKey
                    )
                )
                if (currentUserId != null && cloudSyncRepo != null) {
                    cloudSyncRepo.saveHighlight(
                        verseKey = key,
                        bookNumber = verse.bookNumber,
                        chapter = verse.chapter,
                        verse = verse.verse,
                        colorName = color.colorKey
                    )
                }
            }
        }
    }

    fun markPlanDayCompleted(planId: String, dayNumber: Int) {
        viewModelScope.launch {
            val current = planProgress.value[planId] ?: 0
            val nextCount = if (dayNumber <= current) dayNumber - 1 else dayNumber
            dao.upsertPlanProgress(PlanProgressEntity(planId = planId, completedDaysCount = nextCount.coerceAtLeast(0)))
            if (currentUserId != null && cloudSyncRepo != null) {
                val plan = DevotionalsAndPlansCatalog.readingPlans.firstOrNull { it.id == planId }
                val reading = plan?.readings?.firstOrNull { it.day == dayNumber }
                cloudSyncRepo.saveReadingProgress(
                    progressId = "plan_$planId",
                    kind = "PLAN",
                    bookNumber = reading?.bookNumber ?: 1,
                    chapter = reading?.startChapter ?: 1,
                    verse = 1,
                    completedDays = nextCount.coerceAtLeast(0),
                    planId = planId
                )
            }
        }
    }

    fun clearHistory() {
        viewModelScope.launch {
            dao.clearHistory()
            _statusMessage.value = "Reading history cleared"
        }
    }

    fun updateSearchQuery(query: String) {
        _searchQuery.value = query
        searchJob?.cancel()
        if (query.isBlank()) {
            _searchResults.value = UiState.Success(emptyList())
            return
        }
        searchJob = viewModelScope.launch {
            delay(220L)
            performSearch(settings.value.language, query)
        }
    }

    private suspend fun performSearch(language: BibleLanguage, query: String) {
        _searchResults.value = UiState.Loading
        try {
            val results = bibleTextRepo.search(language, query)
            _searchResults.value = UiState.Success(results)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            _searchResults.value = UiState.Error(e.localizedMessage ?: "Search error")
        }
    }

    // Audio Bible controls
    fun playChapterAudio(bookNumber: Int, chapter: Int) = audioPlayer.selectAndPlay(bookNumber, chapter)
    fun toggleAudioPlayPause() = audioPlayer.togglePlayPause()
    fun seekAudio(positionMs: Int) = audioPlayer.seekTo(positionMs)
    fun setAudioSpeed(speed: Float) = audioPlayer.setPlaybackSpeed(speed)
    fun nextAudioChapter() = audioPlayer.nextChapter()
    fun previousAudioChapter() = audioPlayer.previousChapter()

    fun toggleFavoriteStory(story: JesusStory) {
        viewModelScope.launch {
            val exists = favoriteStories.value.any { it.storyId == story.id }
            if (exists) {
                dao.deleteFavoriteStory(story.id)
                _statusMessage.value = "Story removed from favorites"
            } else {
                val p = story.primaryScripture
                val ref = BibleBooksCatalog.formatRange(
                    p.bookNumber, p.chapter, p.startVerse, p.endVerse, BibleLanguage.ENGLISH
                )
                dao.upsertFavoriteStory(
                    FavoriteStoryEntity(
                        storyId = story.id,
                        categoryId = story.categoryId,
                        titleEn = story.titleEn,
                        titleSi = story.titleSi,
                        primaryRef = ref
                    )
                )
                _statusMessage.value = "Story saved to favorites"
            }
        }
    }

    suspend fun loadVerseRange(language: BibleLanguage, range: ScriptureRefRange): List<BibleVerse> =
        bibleTextRepo.getVerseRange(language, range)

    fun consumeStatusMessage() {
        _statusMessage.value = null
    }

    override fun onCleared() {
        super.onCleared()
        audioPlayer.releasePlayer()
    }
}
