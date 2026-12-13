package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoStories
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.History
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.data.catalog.BibleBooksCatalog
import com.example.data.catalog.JesusChristCatalog
import com.example.data.local.BookmarkEntity
import com.example.data.local.FavoriteEntity
import com.example.data.local.FavoriteStoryEntity
import com.example.data.local.ReadingHistoryEntity
import com.example.data.model.BibleLanguage
import com.example.data.model.BibleVerse
import com.example.data.model.JesusStory
import com.example.ui.theme.scriptureFontFor
import com.example.ui.theme.uiFontFor
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun FavoritesScreen(
    language: BibleLanguage,
    favorites: List<FavoriteEntity>,
    bookmarks: List<BookmarkEntity>,
    history: List<ReadingHistoryEntity>,
    favoriteStories: List<FavoriteStoryEntity>,
    onOpenChapter: (bookNumber: Int, chapter: Int) -> Unit,
    onRemoveFavorite: (FavoriteEntity) -> Unit,
    onDeleteBookmark: (String) -> Unit,
    onClearHistory: () -> Unit,
    onCopyText: (String) -> Unit,
    onBrowseBible: () -> Unit,
    onOpenStory: (String) -> Unit,
    onRemoveFavoriteStory: (JesusStory) -> Unit,
    onExploreJesusStories: () -> Unit
) {
    var selectedTab by remember { mutableIntStateOf(0) }
    val tabs = if (language == BibleLanguage.SINHALA) {
        listOf("ප්‍රියතම", "පිටු සලකුණු", "කතාන්දර", "ඉතිහාසය")
    } else {
        listOf("Verses", "Bookmarks", "Stories", "History")
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(top = 12.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Column(modifier = Modifier.widthIn(max = 720.dp).fillMaxSize()) {
            Text(
                text = if (language == BibleLanguage.SINHALA) "සුරැකි පද සහ ඉතිහාසය" else "Saved & History",
                style = MaterialTheme.typography.headlineSmall.copy(fontFamily = uiFontFor(language)),
                color = MaterialTheme.colorScheme.primary,
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp)
            )

            TabRow(
                selectedTabIndex = selectedTab,
                containerColor = MaterialTheme.colorScheme.background
            ) {
                tabs.forEachIndexed { idx, title ->
                    Tab(
                        selected = selectedTab == idx,
                        onClick = { selectedTab = idx },
                        text = {
                            Text(
                                text = title,
                                fontFamily = uiFontFor(language)
                            )
                        },
                        modifier = Modifier.testTag("favorites_tab_$idx")
                    )
                }
            }

            when (selectedTab) {
                0 -> {
                    if (favorites.isEmpty()) {
                        EmptySavedState(
                            icon = Icons.Default.Favorite,
                            title = if (language == BibleLanguage.SINHALA) "තවම ප්‍රියතම පද නැත" else "No Favorite Verses Yet",
                            subtitle = if (language == BibleLanguage.SINHALA) {
                                "ඕනෑම පදයක් මත තට්ටු කර ප්‍රියතම ලැයිස්තුවට එක් කරන්න."
                            } else {
                                "Tap any verse while reading to save it to your favorites."
                            },
                            ctaText = if (language == BibleLanguage.SINHALA) "බයිබලය කියවන්න" else "Open Bible",
                            onCta = onBrowseBible,
                            language = language
                        )
                    } else {
                        LazyColumn(
                            contentPadding = PaddingValues(16.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp),
                            modifier = Modifier.fillMaxSize()
                        ) {
                            items(favorites, key = { it.verseKey }) { fav ->
                                val itemLang = BibleLanguage.fromCode(fav.languageCode)
                                Card(
                                    shape = RoundedCornerShape(16.dp),
                                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.25f)),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clickable { onOpenChapter(fav.bookNumber, fav.chapter) }
                                ) {
                                    Column(
                                        modifier = Modifier.padding(14.dp),
                                        verticalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Text(
                                                text = fav.reference,
                                                style = MaterialTheme.typography.titleSmall.copy(
                                                    fontFamily = uiFontFor(itemLang),
                                                    fontWeight = FontWeight.Bold
                                                ),
                                                color = MaterialTheme.colorScheme.primary
                                            )
                                            Row {
                                                IconButton(
                                                    onClick = { onCopyText("${fav.reference} — ${fav.verseText}") },
                                                    modifier = Modifier.size(36.dp)
                                                ) {
                                                    Icon(
                                                        imageVector = Icons.Default.ContentCopy,
                                                        contentDescription = "Copy verse",
                                                        modifier = Modifier.size(18.dp)
                                                    )
                                                }
                                                IconButton(
                                                    onClick = { onRemoveFavorite(fav) },
                                                    modifier = Modifier.size(36.dp)
                                                ) {
                                                    Icon(
                                                        imageVector = Icons.Default.DeleteOutline,
                                                        contentDescription = "Remove favorite",
                                                        tint = MaterialTheme.colorScheme.error,
                                                        modifier = Modifier.size(18.dp)
                                                    )
                                                }
                                            }
                                        }
                                        Text(
                                            text = fav.verseText,
                                            style = MaterialTheme.typography.bodyMedium.copy(
                                                fontFamily = scriptureFontFor(itemLang)
                                            ),
                                            color = MaterialTheme.colorScheme.onSurface
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
                1 -> {
                    if (bookmarks.isEmpty()) {
                        EmptySavedState(
                            icon = Icons.Default.Bookmark,
                            title = if (language == BibleLanguage.SINHALA) "පිටු සලකුණු නැත" else "No Bookmarks Yet",
                            subtitle = if (language == BibleLanguage.SINHALA) {
                                "පරිච්ඡේද හෝ පද පිටු සලකුණු කර ඉක්මනින් ආපසු පැමිණෙන්න."
                            } else {
                                "Bookmark chapters or verses to jump right back to where you left off."
                            },
                            ctaText = if (language == BibleLanguage.SINHALA) "බයිබලය කියවන්න" else "Open Bible",
                            onCta = onBrowseBible,
                            language = language
                        )
                    } else {
                        LazyColumn(
                            contentPadding = PaddingValues(16.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp),
                            modifier = Modifier.fillMaxSize()
                        ) {
                            items(bookmarks, key = { it.bookmarkId }) { bm ->
                                val itemLang = BibleLanguage.fromCode(bm.languageCode)
                                Card(
                                    shape = RoundedCornerShape(16.dp),
                                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clickable { onOpenChapter(bm.bookNumber, bm.chapter) }
                                ) {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(horizontal = 16.dp, vertical = 12.dp),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            modifier = Modifier.weight(1f)
                                        ) {
                                            Icon(
                                                imageVector = Icons.Default.Bookmark,
                                                contentDescription = null,
                                                tint = MaterialTheme.colorScheme.primary
                                            )
                                            Spacer(modifier = Modifier.width(12.dp))
                                            Column {
                                                Text(
                                                    text = bm.reference,
                                                    style = MaterialTheme.typography.titleMedium.copy(fontFamily = uiFontFor(itemLang)),
                                                    color = MaterialTheme.colorScheme.onSurface
                                                )
                                                Text(
                                                    text = formatDate(bm.createdAt),
                                                    style = MaterialTheme.typography.bodySmall,
                                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                                )
                                            }
                                        }
                                        IconButton(onClick = { onDeleteBookmark(bm.bookmarkId) }) {
                                            Icon(
                                                imageVector = Icons.Default.DeleteOutline,
                                                contentDescription = "Delete bookmark",
                                                tint = MaterialTheme.colorScheme.error
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
                2 -> {
                    if (favoriteStories.isEmpty()) {
                        EmptySavedState(
                            icon = Icons.Default.AutoStories,
                            title = if (language == BibleLanguage.SINHALA) "සුරැකි කතාන්දර නැත" else "No Saved Stories Yet",
                            subtitle = if (language == BibleLanguage.SINHALA) {
                                "යේසුස් වහන්සේගේ කතාන්දර කොටසින් ඔබේ ප්‍රියතම කතාන්දර සුරකින්න."
                            } else {
                                "Save stories from the Jesus Christ section to revisit them anytime offline."
                            },
                            ctaText = if (language == BibleLanguage.SINHALA) "කතාන්දර බලන්න" else "Explore Stories",
                            onCta = onExploreJesusStories,
                            language = language
                        )
                    } else {
                        LazyColumn(
                            contentPadding = PaddingValues(16.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp),
                            modifier = Modifier.fillMaxSize()
                        ) {
                            items(favoriteStories, key = { it.storyId }) { savedStory ->
                                val story = JesusChristCatalog.storyById(savedStory.storyId)
                                Card(
                                    shape = RoundedCornerShape(16.dp),
                                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.25f)),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clickable { onOpenStory(savedStory.storyId) }
                                ) {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(horizontal = 16.dp, vertical = 12.dp),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                text = if (language == BibleLanguage.SINHALA) savedStory.titleSi else savedStory.titleEn,
                                                style = MaterialTheme.typography.titleSmall.copy(fontFamily = uiFontFor(language)),
                                                color = MaterialTheme.colorScheme.onSurface
                                            )
                                            Text(
                                                text = savedStory.primaryRef,
                                                style = MaterialTheme.typography.labelMedium,
                                                color = MaterialTheme.colorScheme.primary
                                            )
                                        }
                                        if (story != null) {
                                            IconButton(onClick = { onRemoveFavoriteStory(story) }) {
                                                Icon(
                                                    imageVector = Icons.Default.DeleteOutline,
                                                    contentDescription = "Remove saved story",
                                                    tint = MaterialTheme.colorScheme.error
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
                else -> {
                    if (history.isEmpty()) {
                        EmptySavedState(
                            icon = Icons.Default.History,
                            title = if (language == BibleLanguage.SINHALA) "කියවීමේ ඉතිහාසය හිස්ය" else "No Reading History",
                            subtitle = if (language == BibleLanguage.SINHALA) {
                                "ඔබ කියවන පරිච්ඡේද ස්වයංක්‍රීයව මෙහි සටහන් වේ."
                            } else {
                                "Chapters you open will appear here for quick access."
                            },
                            ctaText = if (language == BibleLanguage.SINHALA) "බයිබලය කියවන්න" else "Start Reading",
                            onCta = onBrowseBible,
                            language = language
                        )
                    } else {
                        Column(modifier = Modifier.fillMaxSize()) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 16.dp, vertical = 6.dp),
                                horizontalArrangement = Arrangement.End
                            ) {
                                TextButton(onClick = onClearHistory) {
                                    Text(if (language == BibleLanguage.SINHALA) "ඉතිහාසය මකන්න" else "Clear History")
                                }
                            }
                            LazyColumn(
                                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp),
                                modifier = Modifier.weight(1f)
                            ) {
                                items(history, key = { it.id }) { entry ->
                                    val entryLang = BibleLanguage.fromCode(entry.languageCode)
                                    val ref = BibleBooksCatalog.formatReference(entry.bookNumber, entry.chapter, null, language)
                                    Card(
                                        shape = RoundedCornerShape(14.dp),
                                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clickable { onOpenChapter(entry.bookNumber, entry.chapter) }
                                    ) {
                                        Row(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(horizontal = 16.dp, vertical = 12.dp),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Column {
                                                Text(
                                                    text = ref,
                                                    style = MaterialTheme.typography.titleSmall.copy(fontFamily = uiFontFor(language)),
                                                    color = MaterialTheme.colorScheme.onSurface
                                                )
                                                Text(
                                                    text = entryLang.displayName,
                                                    style = MaterialTheme.typography.bodySmall,
                                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                                )
                                            }
                                            Text(
                                                text = formatDate(entry.visitedAt),
                                                style = MaterialTheme.typography.labelSmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun EmptySavedState(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    title: String,
    subtitle: String,
    ctaText: String,
    onCta: () -> Unit,
    language: BibleLanguage
) {
    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(10.dp),
            modifier = Modifier.padding(28.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary.copy(alpha = 0.65f),
                modifier = Modifier.size(52.dp)
            )
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium.copy(fontFamily = uiFontFor(language)),
                color = MaterialTheme.colorScheme.onSurface,
                textAlign = TextAlign.Center
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodyMedium.copy(fontFamily = uiFontFor(language)),
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.height(6.dp))
            Button(onClick = onCta) {
                Text(ctaText)
            }
        }
    }
}

private fun formatDate(epochMs: Long): String {
    val sdf = SimpleDateFormat("MMM d, HH:mm", Locale.getDefault())
    return sdf.format(Date(epochMs))
}
