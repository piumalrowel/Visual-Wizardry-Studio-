package com.example.data.model

enum class BibleLanguage(
    val code: String,
    val displayName: String,
    val nativeLabel: String
) {
    ENGLISH("en", "English (KJV)", "King James Version"),
    SINHALA("si", "Sinhala (SROV)", "සිංහල බයිබලය");

    companion object {
        fun fromCode(code: String): BibleLanguage =
            entries.firstOrNull { it.code == code } ?: ENGLISH
    }
}

enum class Testament(val englishLabel: String, val sinhalaLabel: String) {
    OLD("Old Testament", "පැරණි ගිවිසුම"),
    NEW("New Testament", "අලුත් ගිවිසුම")
}

enum class ThemeMode(val code: String, val labelEn: String, val labelSi: String) {
    DARK("DARK", "Dark Navy & Gold", "අඳුරු තේමාව"),
    LIGHT("LIGHT", "Warm Parchment", "ආලෝක තේමාව"),
    SYSTEM("SYSTEM", "Follow System", "පද්ධති තේමාව");

    companion object {
        fun fromCode(code: String): ThemeMode =
            entries.firstOrNull { it.code == code } ?: DARK
    }
}

enum class HighlightColor(
    val colorKey: String,
    val labelEn: String,
    val labelSi: String,
    val darkTintHex: Long,
    val lightTintHex: Long,
    val swatchHex: Long
) {
    GOLD("GOLD", "Gold", "රන්වන්", 0x38D4AF37, 0x45F6C945, 0xFFD4AF37),
    SAPPHIRE("SAPPHIRE", "Sapphire", "නිල්", 0x384A90E2, 0x354A90E2, 0xFF4A90E2),
    EMERALD("EMERALD", "Emerald", "කොළ", 0x3838B27B, 0x3538B27B, 0xFF38B27B),
    ROSE("ROSE", "Rose", "රෝස", 0x38E06C75, 0x35E06C75, 0xFFE06C75);

    companion object {
        fun fromKey(key: String?): HighlightColor? =
            entries.firstOrNull { it.colorKey == key }
    }
}

data class BibleBookMeta(
    val number: Int,
    val englishName: String,
    val sinhalaName: String,
    val abbreviation: String,
    val testament: Testament,
    val chapterCount: Int
) {
    fun localizedName(language: BibleLanguage): String = when (language) {
        BibleLanguage.ENGLISH -> englishName
        BibleLanguage.SINHALA -> sinhalaName
    }
}

data class BibleVerse(
    val bookNumber: Int,
    val chapter: Int,
    val verse: Int,
    val text: String,
    val language: BibleLanguage
) {
    val verseKey: String get() = "${bookNumber}_${chapter}_${verse}"
}

data class SearchResult(
    val verse: BibleVerse,
    val bookMeta: BibleBookMeta
)

data class DailyVersePrompt(
    val bookNumber: Int,
    val chapter: Int,
    val verse: Int,
    val themeEn: String,
    val themeSi: String
)

data class DailyDevotional(
    val id: Int,
    val titleEn: String,
    val titleSi: String,
    val bookNumber: Int,
    val chapter: Int,
    val verse: Int,
    val reflectionEn: String,
    val reflectionSi: String,
    val prayerEn: String,
    val prayerSi: String,
    val messageEn: String,
    val messageSi: String
)

data class PlanDayReading(
    val day: Int,
    val bookNumber: Int,
    val startChapter: Int,
    val endChapter: Int
)

data class ReadingPlan(
    val id: String,
    val titleEn: String,
    val titleSi: String,
    val descriptionEn: String,
    val descriptionSi: String,
    val readings: List<PlanDayReading>
) {
    val totalDays: Int get() = readings.size
}
