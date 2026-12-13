package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.HistoryEdu
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.catalog.BibleBooksCatalog
import com.example.data.catalog.JesusChristCatalog
import com.example.data.local.FavoriteStoryEntity
import com.example.data.model.BibleLanguage
import com.example.data.model.BibleVerse
import com.example.data.model.JesusStory
import com.example.data.model.ScriptureRefRange
import com.example.ui.components.LanguageTogglePill
import com.example.ui.components.StudioBrandingFooter
import com.example.ui.theme.SinhalaUiFontFamily
import com.example.ui.theme.scriptureFontFor
import com.example.ui.theme.uiFontFor

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun JesusStoryDetailScreen(
    storyId: String,
    language: BibleLanguage,
    favoriteStories: List<FavoriteStoryEntity>,
    loadVerseRange: suspend (BibleLanguage, ScriptureRefRange) -> List<BibleVerse>,
    onSwitchLanguage: (BibleLanguage) -> Unit,
    onBack: () -> Unit,
    onToggleFavoriteStory: (JesusStory) -> Unit,
    onReadChapter: (bookNumber: Int, chapter: Int) -> Unit,
    onShareText: (String) -> Unit,
    onOpenAbout: () -> Unit
) {
    val story = remember(storyId) { JesusChristCatalog.storyById(storyId) }
    val category = remember(story) { JesusChristCatalog.categories.firstOrNull { it.id == story?.categoryId } }
    val isFavorite = favoriteStories.any { it.storyId == storyId }

    var primaryVerses by remember { mutableStateOf<List<BibleVerse>?>(null) }
    var importantVerseGroups by remember { mutableStateOf<List<Pair<String, List<BibleVerse>>>?>(null) }

    LaunchedEffect(storyId, language) {
        if (story != null) {
            primaryVerses = null
            importantVerseGroups = null
            primaryVerses = loadVerseRange(language, story.primaryScripture)
            importantVerseGroups = story.importantVerses.map { range ->
                val ref = BibleBooksCatalog.formatRange(
                    range.bookNumber, range.chapter, range.startVerse, range.endVerse, language
                )
                ref to loadVerseRange(language, range)
            }
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = if (story == null) "Story" else if (language == BibleLanguage.SINHALA) story.titleSi else story.titleEn,
                        style = MaterialTheme.typography.titleMedium.copy(fontFamily = uiFontFor(language)),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                },
                navigationIcon = {
                    IconButton(onClick = onBack, modifier = Modifier.testTag("story_detail_back")) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                },
                actions = {
                    if (story != null) {
                        LanguageTogglePill(currentLanguage = language, onSelect = onSwitchLanguage)
                        IconButton(
                            onClick = { onToggleFavoriteStory(story) },
                            modifier = Modifier.testTag("story_detail_favorite")
                        ) {
                            Icon(
                                imageVector = if (isFavorite) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
                                contentDescription = "Save story",
                                tint = MaterialTheme.colorScheme.primary
                            )
                        }
                        IconButton(
                            onClick = {
                                val p = story.primaryScripture
                                val ref = BibleBooksCatalog.formatRange(
                                    p.bookNumber, p.chapter, p.startVerse, p.endVerse, language
                                )
                                val passage = primaryVerses.orEmpty().joinToString(" ") { "${it.verse}. ${it.text}" }
                                val explanation = if (language == BibleLanguage.SINHALA) story.sinhalaExplanation else story.englishExplanation
                                val title = if (language == BibleLanguage.SINHALA) story.titleSi else story.titleEn
                                onShareText("$title ($ref)\n\nScripture:\n$passage\n\nExplanation:\n$explanation\n\n— Holy Bible – Sinhala & English")
                            },
                            modifier = Modifier.testTag("story_detail_share")
                        ) {
                            Icon(Icons.Default.Share, contentDescription = "Share story")
                        }
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.background)
            )
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            if (story == null) {
                Text(
                    text = "Story not found.",
                    style = MaterialTheme.typography.titleMedium,
                    modifier = Modifier.align(Alignment.Center)
                )
            } else {
                val p = story.primaryScripture
                val primaryRef = BibleBooksCatalog.formatRange(p.bookNumber, p.chapter, p.startVerse, p.endVerse, language)
                LazyColumn(
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp),
                    modifier = Modifier
                        .widthIn(max = 720.dp)
                        .align(Alignment.TopCenter)
                        .fillMaxSize()
                ) {
                    // 1. Story Artwork Header
                    item {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(200.dp)
                                .clip(RoundedCornerShape(22.dp))
                        ) {
                            Image(
                                painter = painterResource(
                                    id = if (story.categoryId in setOf("crucifixion", "resurrection", "ascension", "second_coming")) {
                                        R.drawable.img_jesus_hero
                                    } else {
                                        R.drawable.img_jesus_stories
                                    }
                                ),
                                contentDescription = story.titleEn,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.fillMaxSize()
                            )
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .background(
                                        Brush.verticalGradient(listOf(Color(0x33091326), Color(0xEC091326)))
                                    )
                            )
                            Column(
                                modifier = Modifier
                                    .align(Alignment.BottomStart)
                                    .padding(18.dp),
                                verticalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                if (category != null) {
                                    Surface(
                                        shape = RoundedCornerShape(50),
                                        color = Color(0xCC0F1D36),
                                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.5f))
                                    ) {
                                        Text(
                                            text = if (language == BibleLanguage.SINHALA) category.titleSi else category.titleEn,
                                            style = MaterialTheme.typography.labelSmall.copy(fontFamily = uiFontFor(language)),
                                            color = MaterialTheme.colorScheme.primary,
                                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                        )
                                    }
                                }
                                Text(
                                    text = if (language == BibleLanguage.SINHALA) story.titleSi else story.titleEn,
                                    style = MaterialTheme.typography.headlineSmall.copy(fontFamily = uiFontFor(language)),
                                    color = Color(0xFFF6F1E7)
                                )
                                Text(
                                    text = if (language == BibleLanguage.SINHALA) story.titleEn else story.titleSi,
                                    style = MaterialTheme.typography.bodySmall.copy(fontFamily = SinhalaUiFontFamily),
                                    color = Color(0xFFD6DFEE)
                                )
                            }
                        }
                    }

                    // 2. Primary Holy Scripture Passage (distinct from commentary)
                    item {
                        Card(
                            shape = RoundedCornerShape(18.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.45f)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier.padding(16.dp),
                                verticalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Icon(Icons.AutoMirrored.Filled.MenuBook, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(18.dp))
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Text(
                                            text = if (language == BibleLanguage.SINHALA) "ශුද්ධ බයිබල් පාඨය ($primaryRef)" else "Holy Scripture Text ($primaryRef)",
                                            style = MaterialTheme.typography.labelLarge.copy(fontFamily = uiFontFor(language)),
                                            color = MaterialTheme.colorScheme.primary
                                        )
                                    }
                                }
                                val verses = primaryVerses
                                if (verses == null) {
                                    Box(modifier = Modifier.fillMaxWidth().padding(16.dp), contentAlignment = Alignment.Center) {
                                        CircularProgressIndicator(modifier = Modifier.size(24.dp))
                                    }
                                } else {
                                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                        verses.forEach { v ->
                                            Text(
                                                text = buildAnnotatedString {
                                                    withStyle(SpanStyle(color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold)) {
                                                        append("${v.verse} ")
                                                    }
                                                    append(v.text)
                                                },
                                                style = MaterialTheme.typography.bodyLarge.copy(
                                                    fontFamily = scriptureFontFor(language),
                                                    fontSize = 16.sp,
                                                    lineHeight = 25.sp
                                                ),
                                                color = MaterialTheme.colorScheme.onSurface
                                            )
                                        }
                                    }
                                }
                                Button(
                                    onClick = { onReadChapter(p.bookNumber, p.chapter) },
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = MaterialTheme.colorScheme.primary,
                                        contentColor = MaterialTheme.colorScheme.onPrimary
                                    ),
                                    modifier = Modifier.fillMaxWidth().testTag("story_open_chapter_button")
                                ) {
                                    Icon(Icons.AutoMirrored.Filled.MenuBook, contentDescription = null)
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        text = if (language == BibleLanguage.SINHALA) "සම්පූර්ණ පරිච්ඡේදය කියවන්න" else "Open Full Chapter in Bible",
                                        fontFamily = uiFontFor(language)
                                    )
                                }
                            }
                        }
                    }

                    // 3. Important Bible Verses
                    item {
                        Card(
                            shape = RoundedCornerShape(18.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier.padding(16.dp),
                                verticalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Text(
                                    text = if (language == BibleLanguage.SINHALA) "වැදගත් බයිබල් පද" else "Important Bible Verses",
                                    style = MaterialTheme.typography.titleMedium.copy(fontFamily = uiFontFor(language)),
                                    color = MaterialTheme.colorScheme.onPrimaryContainer
                                )
                                val groups = importantVerseGroups.orEmpty()
                                groups.forEach { (ref, list) ->
                                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                        Text(
                                            text = "“${list.joinToString(" ") { it.text }}”",
                                            style = MaterialTheme.typography.bodyMedium.copy(
                                                fontFamily = scriptureFontFor(language),
                                                lineHeight = 24.sp
                                            ),
                                            color = MaterialTheme.colorScheme.onPrimaryContainer
                                        )
                                        Text(
                                            text = "— $ref",
                                            style = MaterialTheme.typography.labelMedium.copy(
                                                fontFamily = uiFontFor(language),
                                                fontWeight = FontWeight.Bold
                                            ),
                                            color = MaterialTheme.colorScheme.primary
                                        )
                                    }
                                }
                            }
                        }
                    }

                    // 4. Explanations (English & Sinhala clearly separated from Scripture Text)
                    item {
                        Card(
                            shape = RoundedCornerShape(18.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.35f)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier.padding(16.dp),
                                verticalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Text(
                                    text = if (language == BibleLanguage.SINHALA) "සිංහල සහ ඉංග්‍රීසි පැහැදිලි කිරීම (විස්තරය)" else "Story Explanation (English & Sinhala)",
                                    style = MaterialTheme.typography.titleMedium.copy(fontFamily = uiFontFor(language)),
                                    color = MaterialTheme.colorScheme.primary
                                )
                                Text(
                                    text = story.englishExplanation,
                                    style = MaterialTheme.typography.bodyLarge.copy(lineHeight = 24.sp),
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.25f))
                                Text(
                                    text = story.sinhalaExplanation,
                                    style = MaterialTheme.typography.bodyLarge.copy(
                                        fontFamily = SinhalaUiFontFamily,
                                        lineHeight = 25.sp
                                    ),
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            }
                        }
                    }

                    // 5. Historical & Biblical Context (clearly distinguished from Bible text)
                    item {
                        Card(
                            shape = RoundedCornerShape(18.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier.padding(16.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(Icons.Default.HistoryEdu, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(18.dp))
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        text = if (language == BibleLanguage.SINHALA) {
                                            "ඓතිහාසික පසුබිම සහ අර්ථකථන සටහන"
                                        } else {
                                            "Historical Context & Interpretation Note"
                                        },
                                        style = MaterialTheme.typography.titleSmall.copy(fontFamily = uiFontFor(language)),
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                }
                                Text(
                                    text = if (language == BibleLanguage.SINHALA) story.historicalNoteSi else story.historicalNoteEn,
                                    style = MaterialTheme.typography.bodyMedium.copy(
                                        fontFamily = uiFontFor(language),
                                        fontStyle = FontStyle.Italic,
                                        lineHeight = 23.sp
                                    ),
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }

                    // 6. Related Bible References
                    item {
                        Card(
                            shape = RoundedCornerShape(18.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.3f)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier.padding(16.dp),
                                verticalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Text(
                                    text = if (language == BibleLanguage.SINHALA) "අදාළ බයිබල් යොමු" else "Related Bible References",
                                    style = MaterialTheme.typography.titleSmall.copy(fontFamily = uiFontFor(language)),
                                    color = MaterialTheme.colorScheme.primary
                                )
                                FlowRow(
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    verticalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    story.relatedReferences.forEach { rel ->
                                        val label = BibleBooksCatalog.formatRange(
                                            rel.bookNumber, rel.chapter, rel.startVerse, rel.endVerse, language
                                        )
                                        AssistChip(
                                            onClick = { onReadChapter(rel.bookNumber, rel.chapter) },
                                            label = { Text(label, fontFamily = uiFontFor(language)) },
                                            modifier = Modifier.testTag("related_ref_${rel.bookNumber}_${rel.chapter}")
                                        )
                                    }
                                }
                            }
                        }
                    }

                    item {
                        StudioBrandingFooter(language = language, onOpenAbout = onOpenAbout)
                    }
                }
            }
        }
    }
}
