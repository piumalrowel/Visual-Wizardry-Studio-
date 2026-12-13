package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.catalog.BibleBooksCatalog
import com.example.data.local.FavoriteEntity
import com.example.data.model.BibleLanguage
import com.example.data.model.BibleVerse
import com.example.data.model.SearchResult
import com.example.ui.UiState
import com.example.ui.components.LanguageTogglePill
import com.example.ui.theme.scriptureFontFor
import com.example.ui.theme.uiFontFor

@Composable
fun SearchScreen(
    language: BibleLanguage,
    query: String,
    resultsState: UiState<List<SearchResult>>,
    favorites: List<FavoriteEntity>,
    onQueryChange: (String) -> Unit,
    onSwitchLanguage: (BibleLanguage) -> Unit,
    onOpenVerse: (bookNumber: Int, chapter: Int) -> Unit,
    onToggleFavorite: (BibleVerse) -> Unit,
    onCopyVerse: (BibleVerse) -> Unit
) {
    val suggestions = if (language == BibleLanguage.SINHALA) {
        listOf("යොහන් 3:16", "ගීතාවලිය 23", "ප්‍රේමය", "සමාදානය", "ඇදහිල්ල")
    } else {
        listOf("John 3:16", "Psalm 23", "Love", "Faith", "Peace", "Shepherd")
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp, vertical = 12.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Column(modifier = Modifier.widthIn(max = 720.dp).fillMaxSize()) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = if (language == BibleLanguage.SINHALA) "ශුද්ධ ලියවිලි සෙවුම" else "Search Scripture",
                    style = MaterialTheme.typography.headlineSmall.copy(fontFamily = uiFontFor(language)),
                    color = MaterialTheme.colorScheme.primary
                )
                LanguageTogglePill(currentLanguage = language, onSelect = onSwitchLanguage)
            }

            Spacer(modifier = Modifier.height(10.dp))

            OutlinedTextField(
                value = query,
                onValueChange = onQueryChange,
                placeholder = {
                    Text(
                        if (language == BibleLanguage.SINHALA) {
                            "වචනයක් හෝ යොහන් 3:16 ලෙස සොයන්න..."
                        } else {
                            "Keyword or reference (e.g. John 3:16)..."
                        },
                        fontFamily = uiFontFor(language)
                    )
                },
                leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                trailingIcon = {
                    if (query.isNotEmpty()) {
                        IconButton(onClick = { onQueryChange("") }) {
                            Icon(Icons.Default.Clear, contentDescription = "Clear search")
                        }
                    }
                },
                singleLine = true,
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("search_input")
            )

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState())
                    .padding(vertical = 10.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                suggestions.forEach { chip ->
                    AssistChip(
                        onClick = { onQueryChange(chip) },
                        label = {
                            Text(
                                text = chip,
                                style = MaterialTheme.typography.labelMedium.copy(fontFamily = uiFontFor(language))
                            )
                        }
                    )
                }
            }

            Box(modifier = Modifier.weight(1f).fillMaxWidth()) {
                when (resultsState) {
                    is UiState.Loading -> {
                        CircularProgressIndicator(modifier = Modifier.align(Alignment.Center))
                    }
                    is UiState.Error -> {
                        Text(
                            text = resultsState.message,
                            color = MaterialTheme.colorScheme.error,
                            modifier = Modifier.align(Alignment.Center)
                        )
                    }
                    is UiState.Success -> {
                        val list = resultsState.data
                        if (query.isBlank()) {
                            Column(
                                modifier = Modifier
                                    .align(Alignment.Center)
                                    .padding(24.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Search,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary.copy(alpha = 0.6f),
                                    modifier = Modifier.size(48.dp)
                                )
                                Text(
                                    text = if (language == BibleLanguage.SINHALA) {
                                        "පොත් 66 පුරාම වචන හෝ පරිච්ඡේද සොයන්න"
                                    } else {
                                        "Search across all 66 books by keyword or reference"
                                    },
                                    style = MaterialTheme.typography.bodyMedium.copy(fontFamily = uiFontFor(language)),
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        } else if (list.isEmpty()) {
                            Text(
                                text = if (language == BibleLanguage.SINHALA) {
                                    "ගැලපෙන පද හමු නොවීය."
                                } else {
                                    "No matching verses found."
                                },
                                style = MaterialTheme.typography.bodyLarge.copy(fontFamily = uiFontFor(language)),
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.align(Alignment.Center)
                            )
                        } else {
                            LazyColumn(
                                contentPadding = PaddingValues(bottom = 16.dp),
                                verticalArrangement = Arrangement.spacedBy(10.dp),
                                modifier = Modifier.fillMaxSize()
                            ) {
                                item {
                                    Text(
                                        text = "${list.size} ${if (list.size == 150) "+" else ""} results",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                items(list, key = { "${it.verse.language.code}_${it.verse.verseKey}" }) { item ->
                                    val v = item.verse
                                    val ref = BibleBooksCatalog.formatReference(v.bookNumber, v.chapter, v.verse, v.language)
                                    val isFav = favorites.any { it.verseKey == v.verseKey }
                                    Card(
                                        shape = RoundedCornerShape(16.dp),
                                        colors = CardDefaults.cardColors(
                                            containerColor = MaterialTheme.colorScheme.surfaceVariant
                                        ),
                                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.25f)),
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clickable { onOpenVerse(v.bookNumber, v.chapter) }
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
                                                    text = ref,
                                                    style = MaterialTheme.typography.titleSmall.copy(
                                                        fontFamily = uiFontFor(v.language),
                                                        fontWeight = FontWeight.Bold
                                                    ),
                                                    color = MaterialTheme.colorScheme.primary
                                                )
                                                Row {
                                                    IconButton(
                                                        onClick = { onToggleFavorite(v) },
                                                        modifier = Modifier.size(36.dp)
                                                    ) {
                                                        Icon(
                                                            imageVector = if (isFav) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
                                                            contentDescription = "Toggle favorite",
                                                            tint = MaterialTheme.colorScheme.primary,
                                                            modifier = Modifier.size(18.dp)
                                                        )
                                                    }
                                                    IconButton(
                                                        onClick = { onCopyVerse(v) },
                                                        modifier = Modifier.size(36.dp)
                                                    ) {
                                                        Icon(
                                                            imageVector = Icons.Default.ContentCopy,
                                                            contentDescription = "Copy verse",
                                                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                                            modifier = Modifier.size(18.dp)
                                                        )
                                                    }
                                                }
                                            }
                                            Text(
                                                text = v.text,
                                                style = MaterialTheme.typography.bodyMedium.copy(
                                                    fontFamily = scriptureFontFor(v.language)
                                                ),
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
        }
    }
}
