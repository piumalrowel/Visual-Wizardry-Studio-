package com.example.data.catalog

import com.example.data.model.BibleBookMeta
import com.example.data.model.BibleLanguage
import com.example.data.model.Testament

data class ParsedReference(
    val bookNumber: Int,
    val chapter: Int,
    val verse: Int? = null
)

object BibleBooksCatalog {
    val books: List<BibleBookMeta> = listOf(
        // Old Testament (39 books)
        BibleBookMeta(1, "Genesis", "උත්පත්ති", "Gen", Testament.OLD, 50),
        BibleBookMeta(2, "Exodus", "නික්මයාම", "Exo", Testament.OLD, 40),
        BibleBookMeta(3, "Leviticus", "ලෙවී කථාව", "Lev", Testament.OLD, 27),
        BibleBookMeta(4, "Numbers", "ගණන් කථාව", "Num", Testament.OLD, 36),
        BibleBookMeta(5, "Deuteronomy", "ද්විතීය කථාව", "Deu", Testament.OLD, 34),
        BibleBookMeta(6, "Joshua", "යෝෂුවා", "Jos", Testament.OLD, 24),
        BibleBookMeta(7, "Judges", "විනිශ්චයකාරයෝ", "Jdg", Testament.OLD, 21),
        BibleBookMeta(8, "Ruth", "රූත්", "Rut", Testament.OLD, 4),
        BibleBookMeta(9, "1 Samuel", "1 සාමුවෙල්", "1Sa", Testament.OLD, 31),
        BibleBookMeta(10, "2 Samuel", "2 සාමුවෙල්", "2Sa", Testament.OLD, 24),
        BibleBookMeta(11, "1 Kings", "1 රාජාවලිය", "1Ki", Testament.OLD, 22),
        BibleBookMeta(12, "2 Kings", "2 රාජාවලිය", "2Ki", Testament.OLD, 25),
        BibleBookMeta(13, "1 Chronicles", "1 ලේකම්", "1Ch", Testament.OLD, 29),
        BibleBookMeta(14, "2 Chronicles", "2 ලේකම්", "2Ch", Testament.OLD, 36),
        BibleBookMeta(15, "Ezra", "එස්රා", "Ezr", Testament.OLD, 10),
        BibleBookMeta(16, "Nehemiah", "නෙහෙමියා", "Neh", Testament.OLD, 13),
        BibleBookMeta(17, "Esther", "එස්තර්", "Est", Testament.OLD, 10),
        BibleBookMeta(18, "Job", "යෝබ්", "Job", Testament.OLD, 42),
        BibleBookMeta(19, "Psalms", "ගීතාවලිය", "Psa", Testament.OLD, 150),
        BibleBookMeta(20, "Proverbs", "හිතෝපදේශ", "Pro", Testament.OLD, 31),
        BibleBookMeta(21, "Ecclesiastes", "දේශනාකාරයා", "Ecc", Testament.OLD, 12),
        BibleBookMeta(22, "Song of Solomon", "සලමොන්ගේ ගීතිකාව", "Son", Testament.OLD, 8),
        BibleBookMeta(23, "Isaiah", "යෙසායා", "Isa", Testament.OLD, 66),
        BibleBookMeta(24, "Jeremiah", "යෙරෙමියා", "Jer", Testament.OLD, 52),
        BibleBookMeta(25, "Lamentations", "විලාප ගී", "Lam", Testament.OLD, 5),
        BibleBookMeta(26, "Ezekiel", "එසකියෙල්", "Eze", Testament.OLD, 48),
        BibleBookMeta(27, "Daniel", "දානියෙල්", "Dan", Testament.OLD, 12),
        BibleBookMeta(28, "Hosea", "හොෂෙයා", "Hos", Testament.OLD, 14),
        BibleBookMeta(29, "Joel", "යෝවෙල්", "Joe", Testament.OLD, 3),
        BibleBookMeta(30, "Amos", "ආමොස්", "Amo", Testament.OLD, 9),
        BibleBookMeta(31, "Obadiah", "ඔබදියා", "Oba", Testament.OLD, 1),
        BibleBookMeta(32, "Jonah", "යෝනා", "Jon", Testament.OLD, 4),
        BibleBookMeta(33, "Micah", "මීකා", "Mic", Testament.OLD, 7),
        BibleBookMeta(34, "Nahum", "නාහුම්", "Nah", Testament.OLD, 3),
        BibleBookMeta(35, "Habakkuk", "හබක්කුක්", "Hab", Testament.OLD, 3),
        BibleBookMeta(36, "Zephaniah", "ශෙපනියා", "Zep", Testament.OLD, 3),
        BibleBookMeta(37, "Haggai", "හග්ගයි", "Hag", Testament.OLD, 2),
        BibleBookMeta(38, "Zechariah", "සෙකරියා", "Zec", Testament.OLD, 14),
        BibleBookMeta(39, "Malachi", "මලාකි", "Mal", Testament.OLD, 4),

        // New Testament (27 books)
        BibleBookMeta(40, "Matthew", "මතෙව්", "Mat", Testament.NEW, 28),
        BibleBookMeta(41, "Mark", "මාක්", "Mar", Testament.NEW, 16),
        BibleBookMeta(42, "Luke", "ලූක්", "Luk", Testament.NEW, 24),
        BibleBookMeta(43, "John", "යොහන්", "Joh", Testament.NEW, 21),
        BibleBookMeta(44, "Acts", "ක්‍රියා", "Act", Testament.NEW, 28),
        BibleBookMeta(45, "Romans", "රෝම", "Rom", Testament.NEW, 16),
        BibleBookMeta(46, "1 Corinthians", "1 කොරින්ති", "1Co", Testament.NEW, 16),
        BibleBookMeta(47, "2 Corinthians", "2 කොරින්ති", "2Co", Testament.NEW, 13),
        BibleBookMeta(48, "Galatians", "ගලාති", "Gal", Testament.NEW, 6),
        BibleBookMeta(49, "Ephesians", "එපීස", "Eph", Testament.NEW, 6),
        BibleBookMeta(50, "Philippians", "පිලිප්පි", "Phi", Testament.NEW, 4),
        BibleBookMeta(51, "Colossians", "කොලොස්සි", "Col", Testament.NEW, 4),
        BibleBookMeta(52, "1 Thessalonians", "1 තෙසලෝනික", "1Th", Testament.NEW, 5),
        BibleBookMeta(53, "2 Thessalonians", "2 තෙසලෝනික", "2Th", Testament.NEW, 3),
        BibleBookMeta(54, "1 Timothy", "1 තිමෝති", "1Ti", Testament.NEW, 6),
        BibleBookMeta(55, "2 Timothy", "2 තිමෝති", "2Ti", Testament.NEW, 4),
        BibleBookMeta(56, "Titus", "තීතස්", "Tit", Testament.NEW, 3),
        BibleBookMeta(57, "Philemon", "පිලෙමොන්", "Phm", Testament.NEW, 1),
        BibleBookMeta(58, "Hebrews", "හෙබ්‍රෙව්", "Heb", Testament.NEW, 13),
        BibleBookMeta(59, "James", "යාකොබ්", "Jam", Testament.NEW, 5),
        BibleBookMeta(60, "1 Peter", "1 පේතෘස්", "1Pe", Testament.NEW, 5),
        BibleBookMeta(61, "2 Peter", "2 පේතෘස්", "2Pe", Testament.NEW, 3),
        BibleBookMeta(62, "1 John", "1 යොහන්", "1Jo", Testament.NEW, 5),
        BibleBookMeta(63, "2 John", "2 යොහන්", "2Jo", Testament.NEW, 1),
        BibleBookMeta(64, "3 John", "3 යොහන්", "3Jo", Testament.NEW, 1),
        BibleBookMeta(65, "Jude", "යූද්", "Jud", Testament.NEW, 1),
        BibleBookMeta(66, "Revelation", "එළිදරව්", "Rev", Testament.NEW, 22)
    )

    private val byNumber: Map<Int, BibleBookMeta> = books.associateBy { it.number }

    fun getBook(bookNumber: Int): BibleBookMeta =
        byNumber[bookNumber] ?: books.first()

    fun oldTestament(): List<BibleBookMeta> = books.filter { it.testament == Testament.OLD }

    fun newTestament(): List<BibleBookMeta> = books.filter { it.testament == Testament.NEW }

    fun formatReference(
        bookNumber: Int,
        chapter: Int,
        verse: Int? = null,
        language: BibleLanguage = BibleLanguage.ENGLISH
    ): String {
        val bookName = getBook(bookNumber).localizedName(language)
        return if (verse != null && verse > 0) {
            "$bookName $chapter:$verse"
        } else {
            "$bookName $chapter"
        }
    }

    fun formatRange(
        bookNumber: Int,
        chapter: Int,
        startVerse: Int,
        endVerse: Int,
        language: BibleLanguage = BibleLanguage.ENGLISH
    ): String {
        val bookName = getBook(bookNumber).localizedName(language)
        return if (startVerse == endVerse) {
            "$bookName $chapter:$startVerse"
        } else {
            "$bookName $chapter:$startVerse-$endVerse"
        }
    }

    /**
     * Parses references like "John 3:16", "1 John 4:8", "Psalm 23", "යොහන් 3:16", "Gen 1:1"
     */
    fun parseReference(input: String): ParsedReference? {
        val trimmed = input.trim()
        if (trimmed.isEmpty()) return null
        val regex = Regex("""^(.+?)\s+(\d+)(?::(\d+))?$""")
        val match = regex.matchEntire(trimmed) ?: return null
        val bookQuery = match.groupValues[1].trim().lowercase()
        val chapter = match.groupValues[2].toIntOrNull() ?: return null
        val verse = match.groupValues[3].takeIf { it.isNotEmpty() }?.toIntOrNull()

        val matchedBook = books.firstOrNull { book ->
            book.englishName.lowercase() == bookQuery ||
                book.sinhalaName.lowercase() == bookQuery ||
                book.abbreviation.lowercase() == bookQuery ||
                book.englishName.lowercase().startsWith(bookQuery) ||
                book.sinhalaName.lowercase().startsWith(bookQuery) ||
                (bookQuery == "psalm" && book.number == 19)
        } ?: return null

        val safeChapter = chapter.coerceIn(1, matchedBook.chapterCount)
        return ParsedReference(matchedBook.number, safeChapter, verse)
    }
}
