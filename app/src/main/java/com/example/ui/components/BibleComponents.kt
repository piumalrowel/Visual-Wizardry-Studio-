package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.BookmarkBorder
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.Headphones
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.audio.AudioPlayerState
import com.example.data.catalog.BibleBooksCatalog
import com.example.data.model.BibleBookMeta
import com.example.data.model.BibleLanguage
import com.example.data.model.BibleVerse
import com.example.data.model.HighlightColor
import com.example.data.model.Testament
import com.example.ui.theme.SinhalaUiFontFamily
import com.example.ui.theme.scriptureFontFor
import com.example.ui.theme.uiFontFor

@Composable
fun LanguageTogglePill(
    currentLanguage: BibleLanguage,
    onSelect: (BibleLanguage) -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(50),
        color = MaterialTheme.colorScheme.surfaceContainerHigh,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.5f)),
        modifier = modifier
    ) {
        Row(
            modifier = Modifier.padding(3.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            LanguagePillItem(
                label = "EN",
                selected = currentLanguage == BibleLanguage.ENGLISH,
                onClick = { onSelect(BibleLanguage.ENGLISH) },
                testTag = "lang_pill_en"
            )
            LanguagePillItem(
                label = "සිං",
                selected = currentLanguage == BibleLanguage.SINHALA,
                onClick = { onSelect(BibleLanguage.SINHALA) },
                testTag = "lang_pill_si"
            )
        }
    }
}

@Composable
private fun LanguagePillItem(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    testTag: String
) {
    Surface(
        shape = RoundedCornerShape(50),
        color = if (selected) MaterialTheme.colorScheme.primary else Color.Transparent,
        modifier = Modifier
            .clip(RoundedCornerShape(50))
            .clickable(onClick = onClick)
            .testTag(testTag)
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium.copy(
                fontFamily = SinhalaUiFontFamily,
                fontWeight = FontWeight.Bold
            ),
            color = if (selected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
        )
    }
}

@Composable
fun AudioMiniPlayerBar(
    audioState: AudioPlayerState,
    language: BibleLanguage,
    onTogglePlayPause: () -> Unit,
    onOpenFullAudio: () -> Unit,
    modifier: Modifier = Modifier
) {
    val visible = audioState.isPlaying || audioState.isPreparing || audioState.isPrepared
    AnimatedVisibility(
        visible = visible,
        enter = fadeIn(),
        exit = fadeOut(),
        modifier = modifier
    ) {
        val bookName = BibleBooksCatalog.getBook(audioState.bookNumber).localizedName(language)
        Surface(
            color = MaterialTheme.colorScheme.surfaceContainerHigh,
            tonalElevation = 6.dp,
            shadowElevation = 6.dp,
            shape = RoundedCornerShape(16.dp),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.4f)),
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 6.dp)
                .clickable(onClick = onOpenFullAudio)
                .testTag("audio_mini_player")
        ) {
            Column {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        shape = CircleShape,
                        color = MaterialTheme.colorScheme.primary.copy(alpha = 0.16f),
                        modifier = Modifier.size(38.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Headphones,
                            contentDescription = "Audio Bible",
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.padding(8.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(10.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "$bookName ${audioState.chapter}",
                            style = MaterialTheme.typography.titleSmall.copy(fontFamily = uiFontFor(language)),
                            color = MaterialTheme.colorScheme.onSurface,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = if (audioState.isPreparing) "Connecting audio stream..." else "KJV Audio • ${audioState.playbackSpeed}x",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    if (audioState.isPreparing) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(24.dp),
                            strokeWidth = 2.dp
                        )
                    } else {
                        IconButton(
                            onClick = onTogglePlayPause,
                            modifier = Modifier.testTag("mini_player_play_pause")
                        ) {
                            Icon(
                                imageVector = if (audioState.isPlaying) Icons.Default.Pause else Icons.Default.PlayArrow,
                                contentDescription = if (audioState.isPlaying) "Pause audio" else "Play audio",
                                tint = MaterialTheme.colorScheme.primary
                            )
                        }
                    }
                }
                if (audioState.durationMs > 0) {
                    val progress = (audioState.positionMs.toFloat() / audioState.durationMs.toFloat()).coerceIn(0f, 1f)
                    LinearProgressIndicator(
                        progress = { progress },
                        color = MaterialTheme.colorScheme.primary,
                        trackColor = MaterialTheme.colorScheme.surfaceVariant,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(2.5.dp)
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BookChapterPickerSheet(
    language: BibleLanguage,
    initialBookNumber: Int,
    onSelect: (bookNumber: Int, chapter: Int) -> Unit,
    onDismiss: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var selectedBook by remember { mutableStateOf<BibleBookMeta?>(null) }
    var searchBook by remember { mutableStateOf("") }
    var testamentTab by remember {
        mutableIntStateOf(
            if (BibleBooksCatalog.getBook(initialBookNumber).testament == Testament.OLD) 0 else 1
        )
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = MaterialTheme.colorScheme.surface
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .fillMaxHeight(0.84f)
                .padding(horizontal = 16.dp)
        ) {
            val activeBook = selectedBook
            if (activeBook == null) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = if (language == BibleLanguage.SINHALA) "බයිබල් පොත තෝරන්න (66)" else "Select Bible Book (66)",
                        style = MaterialTheme.typography.titleLarge.copy(fontFamily = uiFontFor(language)),
                        color = MaterialTheme.colorScheme.primary
                    )
                    IconButton(onClick = onDismiss) {
                        Icon(Icons.Default.Close, contentDescription = "Close")
                    }
                }

                OutlinedTextField(
                    value = searchBook,
                    onValueChange = { searchBook = it },
                    placeholder = {
                        Text(if (language == BibleLanguage.SINHALA) "පොතක් සොයන්න..." else "Filter books...")
                    },
                    leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 8.dp)
                )

                if (searchBook.isBlank()) {
                    TabRow(
                        selectedTabIndex = testamentTab,
                        containerColor = MaterialTheme.colorScheme.surface
                    ) {
                        Tab(
                            selected = testamentTab == 0,
                            onClick = { testamentTab = 0 },
                            text = {
                                Text(
                                    if (language == BibleLanguage.SINHALA) "පැරණි ගිවිසුම (39)" else "Old Testament (39)",
                                    fontFamily = uiFontFor(language)
                                )
                            }
                        )
                        Tab(
                            selected = testamentTab == 1,
                            onClick = { testamentTab = 1 },
                            text = {
                                Text(
                                    if (language == BibleLanguage.SINHALA) "අලුත් ගිවිසුම (27)" else "New Testament (27)",
                                    fontFamily = uiFontFor(language)
                                )
                            }
                        )
                    }
                }

                val books = remember(searchBook, testamentTab) {
                    if (searchBook.isNotBlank()) {
                        val q = searchBook.trim().lowercase()
                        BibleBooksCatalog.books.filter {
                            it.englishName.lowercase().contains(q) ||
                                it.sinhalaName.lowercase().contains(q) ||
                                it.abbreviation.lowercase().contains(q)
                        }
                    } else if (testamentTab == 0) {
                        BibleBooksCatalog.oldTestament()
                    } else {
                        BibleBooksCatalog.newTestament()
                    }
                }

                LazyColumn(
                    contentPadding = PaddingValues(vertical = 8.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    items(books, key = { it.number }) { book ->
                        val isCurrent = book.number == initialBookNumber
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = if (isCurrent) {
                                MaterialTheme.colorScheme.primaryContainer
                            } else {
                                MaterialTheme.colorScheme.surfaceVariant
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { selectedBook = book }
                                .testTag("book_item_${book.number}")
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column {
                                    Text(
                                        text = book.localizedName(language),
                                        style = MaterialTheme.typography.titleMedium.copy(fontFamily = uiFontFor(language)),
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                    Text(
                                        text = if (language == BibleLanguage.SINHALA) book.englishName else book.sinhalaName,
                                        style = MaterialTheme.typography.bodySmall.copy(fontFamily = SinhalaUiFontFamily),
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                Text(
                                    text = "${book.chapterCount} ch",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }
                        }
                    }
                }
            } else {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    TextButton(onClick = { selectedBook = null }) {
                        Text(if (language == BibleLanguage.SINHALA) "← පොත්" else "← Books")
                    }
                    Text(
                        text = activeBook.localizedName(language),
                        style = MaterialTheme.typography.titleLarge.copy(fontFamily = uiFontFor(language)),
                        color = MaterialTheme.colorScheme.primary
                    )
                    IconButton(onClick = onDismiss) {
                        Icon(Icons.Default.Close, contentDescription = "Close")
                    }
                }
                HorizontalDivider(modifier = Modifier.padding(vertical = 6.dp))
                Text(
                    text = if (language == BibleLanguage.SINHALA) "පරිච්ඡේදය තෝරන්න" else "Choose Chapter",
                    style = MaterialTheme.typography.labelLarge.copy(fontFamily = uiFontFor(language)),
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(vertical = 8.dp)
                )
                LazyVerticalGrid(
                    columns = GridCells.Adaptive(minSize = 60.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    contentPadding = PaddingValues(bottom = 24.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    items((1..activeBook.chapterCount).toList()) { ch ->
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = MaterialTheme.colorScheme.surfaceVariant,
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.4f)),
                            modifier = Modifier
                                .height(52.dp)
                                .clickable {
                                    onSelect(activeBook.number, ch)
                                    onDismiss()
                                }
                                .testTag("chapter_pick_${activeBook.number}_$ch")
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Text(
                                    text = "$ch",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun VerseActionSheet(
    verse: BibleVerse,
    isFavorite: Boolean,
    isBookmarked: Boolean,
    currentHighlight: HighlightColor?,
    onToggleFavorite: () -> Unit,
    onToggleBookmark: () -> Unit,
    onSelectHighlight: (HighlightColor?) -> Unit,
    onCopy: () -> Unit,
    onShare: () -> Unit,
    onDismiss: () -> Unit
) {
    val ref = BibleBooksCatalog.formatReference(verse.bookNumber, verse.chapter, verse.verse, verse.language)
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = MaterialTheme.colorScheme.surface
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Text(
                text = ref,
                style = MaterialTheme.typography.titleLarge.copy(fontFamily = uiFontFor(verse.language)),
                color = MaterialTheme.colorScheme.primary
            )
            Text(
                text = verse.text,
                style = MaterialTheme.typography.bodyLarge.copy(fontFamily = scriptureFontFor(verse.language)),
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 4,
                overflow = TextOverflow.Ellipsis
            )

            // Highlight color swatches
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = if (verse.language == BibleLanguage.SINHALA) "වර්ණ ගන්වන්න" else "Highlight Verse",
                    style = MaterialTheme.typography.labelLarge.copy(fontFamily = uiFontFor(verse.language)),
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Row(
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    HighlightColor.entries.forEach { hl ->
                        val selected = currentHighlight == hl
                        Surface(
                            shape = CircleShape,
                            color = Color(hl.swatchHex),
                            border = if (selected) BorderStroke(3.dp, MaterialTheme.colorScheme.onSurface) else null,
                            modifier = Modifier
                                .size(44.dp)
                                .clickable {
                                    onSelectHighlight(if (selected) null else hl)
                                    onDismiss()
                                }
                                .testTag("highlight_${hl.colorKey}")
                        ) {}
                    }
                    if (currentHighlight != null) {
                        TextButton(onClick = {
                            onSelectHighlight(null)
                            onDismiss()
                        }) {
                            Text("Clear")
                        }
                    }
                }
            }

            HorizontalDivider()

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                VerseSheetActionIcon(
                    icon = if (isFavorite) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
                    label = if (isFavorite) "Saved" else "Favorite",
                    tint = if (isFavorite) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface,
                    onClick = {
                        onToggleFavorite()
                        onDismiss()
                    }
                )
                VerseSheetActionIcon(
                    icon = if (isBookmarked) Icons.Default.Bookmark else Icons.Default.BookmarkBorder,
                    label = "Bookmark",
                    tint = if (isBookmarked) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface,
                    onClick = {
                        onToggleBookmark()
                        onDismiss()
                    }
                )
                VerseSheetActionIcon(
                    icon = Icons.Default.ContentCopy,
                    label = "Copy",
                    tint = MaterialTheme.colorScheme.onSurface,
                    onClick = {
                        onCopy()
                        onDismiss()
                    }
                )
                VerseSheetActionIcon(
                    icon = Icons.Default.Share,
                    label = "Share",
                    tint = MaterialTheme.colorScheme.onSurface,
                    onClick = {
                        onShare()
                        onDismiss()
                    }
                )
            }
        }
    }
}

@Composable
private fun VerseSheetActionIcon(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    tint: Color,
    onClick: () -> Unit
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .clip(RoundedCornerShape(12.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 8.dp)
    ) {
        Icon(imageVector = icon, contentDescription = label, tint = tint, modifier = Modifier.size(26.dp))
        Spacer(modifier = Modifier.height(4.dp))
        Text(text = label, style = MaterialTheme.typography.labelSmall, color = tint)
    }
}
