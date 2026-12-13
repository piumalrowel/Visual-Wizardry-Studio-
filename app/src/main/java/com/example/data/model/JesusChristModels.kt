package com.example.data.model

data class ScriptureRefRange(
    val bookNumber: Int,
    val chapter: Int,
    val startVerse: Int,
    val endVerse: Int
)

data class JesusCategory(
    val id: String,
    val order: Int,
    val titleEn: String,
    val titleSi: String,
    val subtitleEn: String,
    val subtitleSi: String
)

data class JesusStory(
    val id: String,
    val categoryId: String,
    val titleEn: String,
    val titleSi: String,
    val primaryScripture: ScriptureRefRange,
    val importantVerses: List<ScriptureRefRange>,
    val relatedReferences: List<ScriptureRefRange>,
    val englishExplanation: String,
    val sinhalaExplanation: String,
    val historicalNoteEn: String,
    val historicalNoteSi: String
)

data class WordsOfJesusTopic(
    val id: String,
    val titleEn: String,
    val titleSi: String,
    val verses: List<ScriptureRefRange>
)
