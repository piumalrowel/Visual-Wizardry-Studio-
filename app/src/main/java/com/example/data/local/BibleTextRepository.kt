package com.example.data.local

import android.content.Context
import com.example.data.catalog.BibleBooksCatalog
import com.example.data.model.BibleLanguage
import com.example.data.model.BibleVerse
import com.example.data.model.ScriptureRefRange
import com.example.data.model.SearchResult
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import java.io.BufferedReader
import java.io.InputStreamReader
import java.util.zip.GZIPInputStream

/**
 * Offline-first repository loading complete 66-book English (KJV) and Sinhala (SROV)
 * scripture corpora from compressed bundled assets.
 */
class BibleTextRepository(private val appContext: Context) {

    private val mutex = Mutex()
    private val cache = mutableMapOf<BibleLanguage, BibleCorpus>()

    private class BibleCorpus(
        val allVerses: List<BibleVerse>,
        val byChapter: Map<Long, List<BibleVerse>>
    )

    private fun chapterKey(bookNumber: Int, chapter: Int): Long =
        (bookNumber.toLong() shl 16) or chapter.toLong()

    private suspend fun ensureLoaded(language: BibleLanguage): BibleCorpus {
        cache[language]?.let { return it }
        return mutex.withLock {
            cache[language]?.let { return@withLock it }
            withContext(Dispatchers.IO) {
                val assetName = when (language) {
                    BibleLanguage.ENGLISH -> "bible_kjv.bin"
                    BibleLanguage.SINHALA -> "bible_si.bin"
                }
                val verses = ArrayList<BibleVerse>(31200)
                val chapterMap = HashMap<Long, MutableList<BibleVerse>>(1200)

                appContext.assets.open(assetName).use { raw ->
                    GZIPInputStream(raw).use { gzip ->
                        BufferedReader(InputStreamReader(gzip, Charsets.UTF_8)).use { reader ->
                            var line = reader.readLine()
                            while (line != null) {
                                val firstTab = line.indexOf('\t')
                                val secondTab = if (firstTab >= 0) line.indexOf('\t', firstTab + 1) else -1
                                val thirdTab = if (secondTab >= 0) line.indexOf('\t', secondTab + 1) else -1
                                if (firstTab > 0 && secondTab > firstTab && thirdTab > secondTab) {
                                    val bookNum = line.substring(0, firstTab).toIntOrNull()
                                    val chNum = line.substring(firstTab + 1, secondTab).toIntOrNull()
                                    val vNum = line.substring(secondTab + 1, thirdTab).toIntOrNull()
                                    val text = line.substring(thirdTab + 1)
                                    if (bookNum != null && chNum != null && vNum != null) {
                                        val verse = BibleVerse(bookNum, chNum, vNum, text, language)
                                        verses.add(verse)
                                        val key = chapterKey(bookNum, chNum)
                                        chapterMap.getOrPut(key) { ArrayList(32) }.add(verse)
                                    }
                                }
                                line = reader.readLine()
                            }
                        }
                    }
                }
                val corpus = BibleCorpus(verses, chapterMap)
                cache[language] = corpus
                corpus
            }
        }
    }

    suspend fun preload(language: BibleLanguage) {
        ensureLoaded(language)
    }

    suspend fun getChapter(
        language: BibleLanguage,
        bookNumber: Int,
        chapter: Int
    ): List<BibleVerse> {
        val corpus = ensureLoaded(language)
        return corpus.byChapter[chapterKey(bookNumber, chapter)].orEmpty()
    }

    suspend fun getVerse(
        language: BibleLanguage,
        bookNumber: Int,
        chapter: Int,
        verse: Int
    ): BibleVerse? {
        return getChapter(language, bookNumber, chapter).firstOrNull { it.verse == verse }
    }

    suspend fun getVerseRange(
        language: BibleLanguage,
        range: ScriptureRefRange
    ): List<BibleVerse> {
        return getChapter(language, range.bookNumber, range.chapter)
            .filter { it.verse in range.startVerse..range.endVerse }
    }

    suspend fun search(
        language: BibleLanguage,
        query: String,
        limit: Int = 150
    ): List<SearchResult> {
        val trimmed = query.trim()
        if (trimmed.isEmpty()) return emptyList()
        val corpus = ensureLoaded(language)

        // Check if query matches a book/chapter/verse reference first
        val parsed = BibleBooksCatalog.parseReference(trimmed)
        if (parsed != null) {
            val chapterVerses = getChapter(language, parsed.bookNumber, parsed.chapter)
            val bookMeta = BibleBooksCatalog.getBook(parsed.bookNumber)
            val filtered = if (parsed.verse != null) {
                chapterVerses.filter { it.verse == parsed.verse }
            } else {
                chapterVerses
            }
            if (filtered.isNotEmpty()) {
                return filtered.map { SearchResult(it, bookMeta) }
            }
        }

        return withContext(Dispatchers.Default) {
            val needle = trimmed.lowercase()
            val results = ArrayList<SearchResult>(minOf(limit, 64))
            for (v in corpus.allVerses) {
                if (v.text.lowercase().contains(needle)) {
                    results.add(SearchResult(v, BibleBooksCatalog.getBook(v.bookNumber)))
                    if (results.size >= limit) break
                }
            }
            results
        }
    }
}
