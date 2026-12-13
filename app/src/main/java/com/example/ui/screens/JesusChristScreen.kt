package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.filled.AutoStories
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.FormatQuote
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.catalog.BibleBooksCatalog
import com.example.data.catalog.JesusChristCatalog
import com.example.data.local.FavoriteStoryEntity
import com.example.data.model.BibleLanguage
import com.example.data.model.BibleVerse
import com.example.data.model.JesusCategory
import com.example.data.model.JesusStory
import com.example.data.model.ScriptureRefRange
import com.example.data.model.WordsOfJesusTopic
import com.example.ui.components.LanguageTogglePill
import com.example.ui.components.StudioBrandingFooter
import com.example.ui.theme.SinhalaUiFontFamily
import com.example.ui.theme.scriptureFontFor
import com.example.ui.theme.uiFontFor

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun JesusChristScreen(
    language: BibleLanguage,
    initialTab: Int = 0,
    favoriteStories: List<FavoriteStoryEntity>,
    loadVerseRange: suspend (BibleLanguage, ScriptureRefRange) -> List<BibleVerse>,
    onSwitchLanguage: (BibleLanguage) -> Unit,
    onBack: () -> Unit,
    onOpenStory: (String) -> Unit,
    onToggleFavoriteStory: (JesusStory) -> Unit,
    onReadChapter: (bookNumber: Int, chapter: Int) -> Unit,
    onCopyText: (String) -> Unit,
    onShareText: (String) -> Unit,
    onOpenAbout: () -> Unit
) {
    var selectedTab by remember(initialTab) { mutableIntStateOf(initialTab.coerceIn(0, 2)) }
    var selectedCategoryId by remember { mutableStateOf<String?>(null) }
    var favoritesOnly by remember { mutableStateOf(false) }
    var selectedTopicId by remember { mutableStateOf(JesusChristCatalog.wordsOfJesusTopics.first().id) }

    val favoriteIds = remember(favoriteStories) { favoriteStories.map { it.storyId }.toSet() }
    val tabTitles = if (language == BibleLanguage.SINHALA) {
        listOf("ප්‍රවර්ග (10)", "කතාන්දර", "යේසුස් වදන්")
    } else {
        listOf("Categories (10)", "Stories", "Words of Jesus")
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = if (language == BibleLanguage.SINHALA) "යේසුස් වහන්සේ" else "Jesus Christ",
                        style = MaterialTheme.typography.titleLarge.copy(fontFamily = uiFontFor(language)),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                },
                navigationIcon = {
                    IconButton(
                        onClick = onBack,
                        modifier = Modifier.testTag("jesus_back_button")
                    ) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                },
                actions = {
                    LanguageTogglePill(
                        currentLanguage = language,
                        onSelect = onSwitchLanguage,
                        modifier = Modifier.padding(end = 8.dp)
                    )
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
            Column(
                modifier = Modifier
                    .widthIn(max = 720.dp)
                    .align(Alignment.TopCenter)
                    .fillMaxSize()
            ) {
                TabRow(
                    selectedTabIndex = selectedTab,
                    containerColor = MaterialTheme.colorScheme.background
                ) {
                    tabTitles.forEachIndexed { idx, title ->
                        Tab(
                            selected = selectedTab == idx,
                            onClick = { selectedTab = idx },
                            text = {
                                Text(
                                    text = title,
                                    fontFamily = uiFontFor(language),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            },
                            modifier = Modifier.testTag("jesus_tab_$idx")
                        )
                    }
                }

                when (selectedTab) {
                    0 -> CategoriesListContent(
                        language = language,
                        favoriteIds = favoriteIds,
                        onSelectCategory = { cat ->
                            selectedCategoryId = cat.id
                            favoritesOnly = false
                            selectedTab = 1
                        },
                        onOpenAbout = onOpenAbout
                    )
                    1 -> StoriesListContent(
                        language = language,
                        selectedCategoryId = selectedCategoryId,
                        favoritesOnly = favoritesOnly,
                        favoriteIds = favoriteIds,
                        onSelectCategoryFilter = { selectedCategoryId = it },
                        onToggleFavoritesOnly = { favoritesOnly = !favoritesOnly },
                        onOpenStory = onOpenStory,
                        onToggleFavoriteStory = onToggleFavoriteStory,
                        onOpenAbout = onOpenAbout
                    )
                    else -> WordsOfJesusContent(
                        language = language,
                        selectedTopicId = selectedTopicId,
                        onSelectTopic = { selectedTopicId = it },
                        loadVerseRange = loadVerseRange,
                        onReadChapter = onReadChapter,
                        onCopyText = onCopyText,
                        onShareText = onShareText,
                        onOpenAbout = onOpenAbout
                    )
                }
            }
        }
    }
}

@Composable
private fun CategoriesListContent(
    language: BibleLanguage,
    favoriteIds: Set<String>,
    onSelectCategory: (JesusCategory) -> Unit,
    onOpenAbout: () -> Unit
) {
    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        modifier = Modifier.fillMaxSize()
    ) {
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(185.dp)
                    .clip(RoundedCornerShape(22.dp))
            ) {
                Image(
                    painter = painterResource(id = R.drawable.img_jesus_hero),
                    contentDescription = "Jesus Christ section artwork",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                listOf(Color(0x33091326), Color(0xEC091326))
                            )
                        )
                )
                Column(
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text(
                        text = "JESUS CHRIST – යේසුස් වහන්සේ",
                        style = MaterialTheme.typography.titleLarge.copy(
                            fontFamily = SinhalaUiFontFamily,
                            fontWeight = FontWeight.Bold
                        ),
                        color = Color(0xFFD4AF37)
                    )
                    Text(
                        text = if (language == BibleLanguage.SINHALA) {
                            "උන්වහන්සේගේ ජීවිතය, ඉගැන්වීම්, හාස්කම් සහ සදාකාලික වදන් (නොබැඳිව)"
                        } else {
                            "Life, Teachings, Miracles, Cross, Resurrection & Return (Offline)"
                        },
                        style = MaterialTheme.typography.bodySmall.copy(fontFamily = uiFontFor(language)),
                        color = Color(0xFFE7EDF7)
                    )
                }
            }
        }

        items(JesusChristCatalog.categories, key = { it.id }) { cat ->
            val storyCount = JesusChristCatalog.storiesForCategory(cat.id).size
            val favCount = JesusChristCatalog.storiesForCategory(cat.id).count { it.id in favoriteIds }
            Card(
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.28f)),
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onSelectCategory(cat) }
                    .testTag("jesus_category_${cat.id}")
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.weight(1f)
                    ) {
                        Surface(
                            shape = CircleShape,
                            color = MaterialTheme.colorScheme.primaryContainer,
                            modifier = Modifier.size(44.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Text(
                                    text = "${cat.order}",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }
                        }
                        Spacer(modifier = Modifier.width(14.dp))
                        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            Text(
                                text = "${cat.titleEn} – ${cat.titleSi}",
                                style = MaterialTheme.typography.titleSmall.copy(
                                    fontFamily = SinhalaUiFontFamily,
                                    fontWeight = FontWeight.Bold
                                ),
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = if (language == BibleLanguage.SINHALA) cat.subtitleSi else cat.subtitleEn,
                                style = MaterialTheme.typography.bodySmall.copy(fontFamily = uiFontFor(language)),
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Text(
                                text = buildString {
                                    append("$storyCount ")
                                    append(if (storyCount == 1) "Story" else "Stories")
                                    if (favCount > 0) append(" • $favCount saved")
                                },
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                    }
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary
                    )
                }
            }
        }

        item {
            StudioBrandingFooter(language = language, onOpenAbout = onOpenAbout)
        }
    }
}

@Composable
private fun StoriesListContent(
    language: BibleLanguage,
    selectedCategoryId: String?,
    favoritesOnly: Boolean,
    favoriteIds: Set<String>,
    onSelectCategoryFilter: (String?) -> Unit,
    onToggleFavoritesOnly: () -> Unit,
    onOpenStory: (String) -> Unit,
    onToggleFavoriteStory: (JesusStory) -> Unit,
    onOpenAbout: () -> Unit
) {
    val filteredStories = remember(selectedCategoryId, favoritesOnly, favoriteIds) {
        JesusChristCatalog.stories.filter { story ->
            val catMatch = selectedCategoryId == null || story.categoryId == selectedCategoryId
            val favMatch = !favoritesOnly || story.id in favoriteIds
            catMatch && favMatch
        }
    }

    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        modifier = Modifier.fillMaxSize()
    ) {
        item {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    FilterChip(
                        selected = favoritesOnly,
                        onClick = onToggleFavoritesOnly,
                        leadingIcon = {
                            Icon(
                                imageVector = if (favoritesOnly) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
                                contentDescription = null,
                                modifier = Modifier.size(16.dp)
                            )
                        },
                        label = {
                            Text(
                                text = if (language == BibleLanguage.SINHALA) "ප්‍රියතම (${favoriteIds.size})" else "Favorites (${favoriteIds.size})",
                                fontFamily = uiFontFor(language)
                            )
                        },
                        modifier = Modifier.testTag("jesus_stories_favorites_filter")
                    )
                    FilterChip(
                        selected = selectedCategoryId == null,
                        onClick = { onSelectCategoryFilter(null) },
                        label = {
                            Text(
                                text = if (language == BibleLanguage.SINHALA) "සියල්ල" else "All Categories",
                                fontFamily = uiFontFor(language)
                            )
                        },
                        modifier = Modifier.testTag("jesus_filter_all")
                    )
                    JesusChristCatalog.categories.forEach { cat ->
                        FilterChip(
                            selected = selectedCategoryId == cat.id,
                            onClick = { onSelectCategoryFilter(cat.id) },
                            label = {
                                Text(
                                    text = if (language == BibleLanguage.SINHALA) cat.titleSi else cat.titleEn,
                                    fontFamily = uiFontFor(language),
                                    maxLines = 1
                                )
                            },
                            modifier = Modifier.testTag("jesus_filter_${cat.id}")
                        )
                    }
                }
            }
        }

        if (filteredStories.isEmpty()) {
            item {
                Card(
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.AutoStories,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(40.dp)
                        )
                        Text(
                            text = if (language == BibleLanguage.SINHALA) "සුරැකි කතාන්දර නැත" else "No Saved Stories Yet",
                            style = MaterialTheme.typography.titleMedium.copy(fontFamily = uiFontFor(language))
                        )
                        Text(
                            text = if (language == BibleLanguage.SINHALA) {
                                "ඕනෑම කතාවක් මත ඇති හදවත අයිකනය තට්ටු කර සුරකින්න."
                            } else {
                                "Tap the heart icon on any story to save it offline for quick reading."
                            },
                            style = MaterialTheme.typography.bodySmall.copy(fontFamily = uiFontFor(language)),
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        } else {
            items(filteredStories, key = { it.id }) { story ->
                val isFav = story.id in favoriteIds
                val p = story.primaryScripture
                val ref = BibleBooksCatalog.formatRange(p.bookNumber, p.chapter, p.startVerse, p.endVerse, language)
                val cat = JesusChristCatalog.categories.firstOrNull { it.id == story.categoryId }
                Card(
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.35f)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onOpenStory(story.id) }
                        .testTag("jesus_story_card_${story.id}")
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Surface(
                                shape = RoundedCornerShape(50),
                                color = MaterialTheme.colorScheme.primaryContainer
                            ) {
                                Text(
                                    text = ref,
                                    style = MaterialTheme.typography.labelMedium.copy(fontFamily = uiFontFor(language)),
                                    color = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                )
                            }
                            IconButton(
                                onClick = { onToggleFavoriteStory(story) },
                                modifier = Modifier.testTag("story_fav_btn_${story.id}")
                            ) {
                                Icon(
                                    imageVector = if (isFav) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
                                    contentDescription = "Save story",
                                    tint = MaterialTheme.colorScheme.primary
                                )
                            }
                        }
                        Text(
                            text = if (language == BibleLanguage.SINHALA) story.titleSi else story.titleEn,
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontFamily = uiFontFor(language),
                                fontWeight = FontWeight.Bold
                            ),
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = if (language == BibleLanguage.SINHALA) story.titleEn else story.titleSi,
                            style = MaterialTheme.typography.labelMedium.copy(fontFamily = SinhalaUiFontFamily),
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Text(
                            text = if (language == BibleLanguage.SINHALA) story.sinhalaExplanation else story.englishExplanation,
                            style = MaterialTheme.typography.bodyMedium.copy(fontFamily = uiFontFor(language)),
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 3,
                            overflow = TextOverflow.Ellipsis
                        )
                        if (cat != null) {
                            Text(
                                text = if (language == BibleLanguage.SINHALA) cat.titleSi else cat.titleEn,
                                style = MaterialTheme.typography.labelSmall.copy(fontFamily = uiFontFor(language)),
                                color = MaterialTheme.colorScheme.primary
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

@Composable
private fun WordsOfJesusContent(
    language: BibleLanguage,
    selectedTopicId: String,
    onSelectTopic: (String) -> Unit,
    loadVerseRange: suspend (BibleLanguage, ScriptureRefRange) -> List<BibleVerse>,
    onReadChapter: (bookNumber: Int, chapter: Int) -> Unit,
    onCopyText: (String) -> Unit,
    onShareText: (String) -> Unit,
    onOpenAbout: () -> Unit
) {
    val topics = JesusChristCatalog.wordsOfJesusTopics
    val activeTopic: WordsOfJesusTopic = topics.firstOrNull { it.id == selectedTopicId } ?: topics.first()

    var loadedQuotes by remember { mutableStateOf<List<Pair<ScriptureRefRange, List<BibleVerse>>>?>(null) }
    LaunchedEffect(activeTopic.id, language) {
        loadedQuotes = null
        loadedQuotes = activeTopic.verses.map { range ->
            range to loadVerseRange(language, range)
        }
    }

    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        modifier = Modifier.fillMaxSize()
    ) {
        item {
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(
                    text = if (language == BibleLanguage.SINHALA) {
                        "යේසුස් වහන්සේගේ වදන් සහ ඉගැන්වීම්"
                    } else {
                        "Words of Jesus — Teachings & Sayings"
                    },
                    style = MaterialTheme.typography.titleLarge.copy(fontFamily = uiFontFor(language)),
                    color = MaterialTheme.colorScheme.primary
                )
                Text(
                    text = if (language == BibleLanguage.SINHALA) {
                        "සෑම උපුටා දැක්වීමකටම නිවැරදි ශුද්ධ බයිබල් යොමුව ඇතුළත් වේ."
                    } else {
                        "Every quotation is drawn directly from Holy Scripture with its exact reference."
                    },
                    style = MaterialTheme.typography.bodySmall.copy(fontFamily = uiFontFor(language)),
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    topics.forEach { topic ->
                        FilterChip(
                            selected = topic.id == activeTopic.id,
                            onClick = { onSelectTopic(topic.id) },
                            label = {
                                Text(
                                    text = if (language == BibleLanguage.SINHALA) topic.titleSi else topic.titleEn,
                                    fontFamily = uiFontFor(language)
                                )
                            },
                            modifier = Modifier.testTag("words_topic_${topic.id}")
                        )
                    }
                }
            }
        }

        val currentQuotes = loadedQuotes
        if (currentQuotes == null) {
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(32.dp),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator()
                }
            }
        } else {
            items(currentQuotes, key = { (r, _) -> "${r.bookNumber}_${r.chapter}_${r.startVerse}_${r.endVerse}" }) { (range, verses) ->
                val ref = BibleBooksCatalog.formatRange(
                    range.bookNumber, range.chapter, range.startVerse, range.endVerse, language
                )
                val fullQuote = verses.joinToString(" ") { it.text }
                Card(
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.35f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.FormatQuote,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = if (language == BibleLanguage.SINHALA) activeTopic.titleSi else activeTopic.titleEn,
                                style = MaterialTheme.typography.labelLarge.copy(fontFamily = uiFontFor(language)),
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                        Text(
                            text = "“$fullQuote”",
                            style = MaterialTheme.typography.bodyLarge.copy(
                                fontFamily = scriptureFontFor(language),
                                fontSize = 17.sp,
                                lineHeight = 27.sp
                            ),
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "— $ref",
                                style = MaterialTheme.typography.titleSmall.copy(
                                    fontFamily = uiFontFor(language),
                                    fontWeight = FontWeight.Bold
                                ),
                                color = MaterialTheme.colorScheme.primary
                            )
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                IconButton(
                                    onClick = { onCopyText("“$fullQuote” — $ref") },
                                    modifier = Modifier.testTag("words_copy_${range.bookNumber}_${range.chapter}_${range.startVerse}")
                                ) {
                                    Icon(Icons.Default.ContentCopy, contentDescription = "Copy verse")
                                }
                                IconButton(
                                    onClick = { onShareText("“$fullQuote”\n— $ref (Holy Bible)") },
                                    modifier = Modifier.testTag("words_share_${range.bookNumber}_${range.chapter}_${range.startVerse}")
                                ) {
                                    Icon(Icons.Default.Share, contentDescription = "Share verse")
                                }
                                TextButton(onClick = { onReadChapter(range.bookNumber, range.chapter) }) {
                                    Icon(Icons.AutoMirrored.Filled.MenuBook, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text(if (language == BibleLanguage.SINHALA) "කියවන්න" else "Read")
                                }
                            }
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
