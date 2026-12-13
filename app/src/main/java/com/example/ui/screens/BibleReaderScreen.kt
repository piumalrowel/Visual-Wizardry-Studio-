package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.BookmarkBorder
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FormatSize
import androidx.compose.material.icons.filled.Headphones
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.BaselineShift
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.catalog.BibleBooksCatalog
import com.example.data.local.BookmarkEntity
import com.example.data.local.FavoriteEntity
import com.example.data.local.UserSettings
import com.example.data.model.BibleLanguage
import com.example.data.model.BibleVerse
import com.example.data.model.HighlightColor
import com.example.ui.UiState
import com.example.ui.components.LanguageTogglePill
import com.example.ui.components.VerseActionSheet
import com.example.ui.theme.scriptureFontFor
import com.example.ui.theme.uiFontFor

@Composable
fun BibleReaderScreen(
    settings: UserSettings,
    versesState: UiState<List<BibleVerse>>,
    favorites: List<FavoriteEntity>,
    bookmarks: List<BookmarkEntity>,
    highlights: Map<String, HighlightColor>,
    onOpenBookPicker: () -> Unit,
    onSwitchLanguage: (BibleLanguage) -> Unit,
    onFontSizeChange: (Float) -> Unit,
    onPrevChapter: () -> Unit,
    onNextChapter: () -> Unit,
    onToggleChapterBookmark: () -> Unit,
    onPlayAudioChapter: (bookNumber: Int, chapter: Int) -> Unit,
    onToggleFavorite: (BibleVerse) -> Unit,
    onToggleVerseBookmark: (BibleVerse) -> Unit,
    onSetHighlight: (BibleVerse, HighlightColor?) -> Unit,
    onCopyVerse: (BibleVerse) -> Unit,
    onShareVerse: (BibleVerse) -> Unit
) {
    val lang = settings.language
    val bookMeta = BibleBooksCatalog.getBook(settings.lastBookNumber)
    val chapterBookmarkId = "${settings.lastBookNumber}_${settings.lastChapter}"
    val isChapterBookmarked = bookmarks.any { it.bookmarkId == chapterBookmarkId }
    var selectedVerse by remember { mutableStateOf<BibleVerse?>(null) }
    var showFontMenu by remember { mutableStateOf(false) }
    val listState = rememberLazyListState()
    val isDarkSurface = MaterialTheme.colorScheme.background.luminance() < 0.5f

    LaunchedEffect(settings.lastBookNumber, settings.lastChapter) {
        listState.scrollToItem(0)
    }

    Column(modifier = Modifier.fillMaxSize()) {
        // Reader Top Toolbar
        Surface(
            color = MaterialTheme.colorScheme.surface,
            tonalElevation = 2.dp,
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                // Book & Chapter Selector Chip
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = MaterialTheme.colorScheme.primaryContainer,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.4f)),
                    modifier = Modifier
                        .clip(RoundedCornerShape(14.dp))
                        .clickable(onClick = onOpenBookPicker)
                        .testTag("reader_book_chapter_button")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "${bookMeta.localizedName(lang)} ${settings.lastChapter}",
                            style = MaterialTheme.typography.titleSmall.copy(
                                fontFamily = uiFontFor(lang),
                                fontWeight = FontWeight.Bold
                            ),
                            color = MaterialTheme.colorScheme.primary
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Icon(
                            imageVector = Icons.Default.ExpandMore,
                            contentDescription = "Select book and chapter",
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    LanguageTogglePill(
                        currentLanguage = lang,
                        onSelect = onSwitchLanguage
                    )
                    IconButton(
                        onClick = { onPlayAudioChapter(settings.lastBookNumber, settings.lastChapter) },
                        modifier = Modifier.testTag("reader_audio_button")
                    ) {
                        Icon(
                            imageVector = Icons.Default.Headphones,
                            contentDescription = "Listen to chapter audio",
                            tint = MaterialTheme.colorScheme.primary
                        )
                    }
                    IconButton(
                        onClick = onToggleChapterBookmark,
                        modifier = Modifier.testTag("reader_bookmark_button")
                    ) {
                        Icon(
                            imageVector = if (isChapterBookmarked) Icons.Default.Bookmark else Icons.Default.BookmarkBorder,
                            contentDescription = "Bookmark chapter",
                            tint = if (isChapterBookmarked) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Box {
                        IconButton(
                            onClick = { showFontMenu = true },
                            modifier = Modifier.testTag("reader_font_size_button")
                        ) {
                            Icon(
                                imageVector = Icons.Default.FormatSize,
                                contentDescription = "Adjust font size",
                                tint = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        DropdownMenu(
                            expanded = showFontMenu,
                            onDismissRequest = { showFontMenu = false }
                        ) {
                            Column(
                                modifier = Modifier
                                    .width(230.dp)
                                    .padding(horizontal = 16.dp, vertical = 10.dp)
                            ) {
                                Text(
                                    text = "Font Size: ${settings.fontSizeSp.toInt()} sp",
                                    style = MaterialTheme.typography.labelLarge
                                )
                                Slider(
                                    value = settings.fontSizeSp,
                                    onValueChange = onFontSizeChange,
                                    valueRange = 14f..28f,
                                    steps = 6
                                )
                            }
                        }
                    }
                }
            }
        }

        // Verse List
        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
        ) {
            when (versesState) {
                is UiState.Loading -> {
                    CircularProgressIndicator(modifier = Modifier.align(Alignment.Center))
                }
                is UiState.Error -> {
                    Text(
                        text = versesState.message,
                        color = MaterialTheme.colorScheme.error,
                        modifier = Modifier
                            .align(Alignment.Center)
                            .padding(24.dp)
                    )
                }
                is UiState.Success -> {
                    LazyColumn(
                        state = listState,
                        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier
                            .widthIn(max = 720.dp)
                            .align(Alignment.TopCenter)
                            .fillMaxSize()
                    ) {
                        item {
                            Column(modifier = Modifier.padding(bottom = 8.dp)) {
                                Text(
                                    text = bookMeta.localizedName(lang),
                                    style = MaterialTheme.typography.headlineMedium.copy(fontFamily = uiFontFor(lang)),
                                    color = MaterialTheme.colorScheme.primary
                                )
                                Text(
                                    text = if (lang == BibleLanguage.SINHALA) {
                                        "පරිච්ඡේදය ${settings.lastChapter}  •  සිංහල බයිබලය"
                                    } else {
                                        "Chapter ${settings.lastChapter}  •  King James Version"
                                    },
                                    style = MaterialTheme.typography.labelMedium.copy(fontFamily = uiFontFor(lang)),
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                HorizontalDivider(
                                    modifier = Modifier.padding(top = 12.dp),
                                    color = MaterialTheme.colorScheme.outline.copy(alpha = 0.35f)
                                )
                            }
                        }

                        items(versesState.data, key = { "${it.language.code}_${it.verseKey}" }) { verse ->
                            val hl = highlights[verse.verseKey]
                            val isFav = favorites.any { it.verseKey == verse.verseKey }
                            val isBm = bookmarks.any { it.bookmarkId == verse.verseKey }
                            val bgTint = if (hl != null) {
                                Color(if (isDarkSurface) hl.darkTintHex else hl.lightTintHex)
                            } else {
                                Color.Transparent
                            }

                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(bgTint)
                                    .clickable { selectedVerse = verse }
                                    .padding(horizontal = 10.dp, vertical = 8.dp)
                                    .testTag("verse_row_${verse.verse}")
                            ) {
                                Row(verticalAlignment = Alignment.Top) {
                                    Text(
                                        text = buildAnnotatedString {
                                            withStyle(
                                                SpanStyle(
                                                    color = MaterialTheme.colorScheme.primary,
                                                    fontWeight = FontWeight.Bold,
                                                    fontSize = (settings.fontSizeSp * 0.72f).sp,
                                                    baselineShift = BaselineShift.Superscript
                                                )
                                            ) {
                                                append("${verse.verse} ")
                                            }
                                            append(verse.text)
                                        },
                                        style = MaterialTheme.typography.bodyLarge.copy(
                                            fontFamily = scriptureFontFor(lang),
                                            fontSize = settings.fontSizeSp.sp,
                                            lineHeight = (settings.fontSizeSp * 1.55f).sp
                                        ),
                                        color = MaterialTheme.colorScheme.onBackground,
                                        modifier = Modifier.weight(1f)
                                    )
                                    if (isFav || isBm) {
                                        Column(
                                            modifier = Modifier.padding(start = 6.dp, top = 4.dp),
                                            verticalArrangement = Arrangement.spacedBy(4.dp)
                                        ) {
                                            if (isFav) {
                                                Icon(
                                                    imageVector = Icons.Default.Favorite,
                                                    contentDescription = "Favorited",
                                                    tint = MaterialTheme.colorScheme.primary,
                                                    modifier = Modifier.size(14.dp)
                                                )
                                            }
                                            if (isBm) {
                                                Icon(
                                                    imageVector = Icons.Default.Bookmark,
                                                    contentDescription = "Bookmarked",
                                                    tint = MaterialTheme.colorScheme.secondary,
                                                    modifier = Modifier.size(14.dp)
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }

                        item { Spacer(modifier = Modifier.height(16.dp)) }
                    }
                }
            }
        }

        // Previous / Next Chapter Navigation Bar
        Surface(
            color = MaterialTheme.colorScheme.surface,
            tonalElevation = 4.dp,
            modifier = Modifier.fillMaxWidth()
        ) {
            val canGoPrev = settings.lastBookNumber > 1 || settings.lastChapter > 1
            val canGoNext = settings.lastBookNumber < 66 || settings.lastChapter < bookMeta.chapterCount
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 6.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                TextButton(
                    onClick = onPrevChapter,
                    enabled = canGoPrev,
                    modifier = Modifier.testTag("prev_chapter_button")
                ) {
                    Icon(Icons.AutoMirrored.Filled.KeyboardArrowLeft, contentDescription = null)
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(if (lang == BibleLanguage.SINHALA) "පෙර" else "Previous")
                }

                Text(
                    text = "${settings.lastChapter} / ${bookMeta.chapterCount}",
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                TextButton(
                    onClick = onNextChapter,
                    enabled = canGoNext,
                    modifier = Modifier.testTag("next_chapter_button")
                ) {
                    Text(if (lang == BibleLanguage.SINHALA) "ඊළඟ" else "Next")
                    Spacer(modifier = Modifier.width(4.dp))
                    Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, contentDescription = null)
                }
            }
        }
    }

    selectedVerse?.let { activeVerse ->
        VerseActionSheet(
            verse = activeVerse,
            isFavorite = favorites.any { it.verseKey == activeVerse.verseKey },
            isBookmarked = bookmarks.any { it.bookmarkId == activeVerse.verseKey },
            currentHighlight = highlights[activeVerse.verseKey],
            onToggleFavorite = { onToggleFavorite(activeVerse) },
            onToggleBookmark = { onToggleVerseBookmark(activeVerse) },
            onSelectHighlight = { color -> onSetHighlight(activeVerse, color) },
            onCopy = { onCopyVerse(activeVerse) },
            onShare = { onShareVerse(activeVerse) },
            onDismiss = { selectedVerse = null }
        )
    }
}
