package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.catalog.BibleBooksCatalog
import com.example.data.catalog.DevotionalsAndPlansCatalog
import com.example.data.model.BibleLanguage
import com.example.data.model.BibleVerse
import com.example.ui.theme.scriptureFontFor
import com.example.ui.theme.uiFontFor

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DevotionalScreen(
    language: BibleLanguage,
    todaysDevotionalVerse: BibleVerse?,
    onBack: () -> Unit,
    onReadChapter: (bookNumber: Int, chapter: Int) -> Unit,
    onShareText: (String) -> Unit
) {
    val devotionals = DevotionalsAndPlansCatalog.devotionals
    val defaultIndex = remember {
        val today = DevotionalsAndPlansCatalog.todaysDevotional()
        devotionals.indexOfFirst { it.id == today.id }.coerceAtLeast(0)
    }
    var selectedIdx by remember { mutableIntStateOf(defaultIndex) }
    val dev = devotionals[selectedIdx]
    val ref = BibleBooksCatalog.formatReference(dev.bookNumber, dev.chapter, dev.verse, language)

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = if (language == BibleLanguage.SINHALA) "දෛනික භක්තිය" else "Daily Devotional",
                        style = MaterialTheme.typography.titleLarge.copy(fontFamily = uiFontFor(language))
                    )
                },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                },
                actions = {
                    IconButton(onClick = {
                        val title = if (language == BibleLanguage.SINHALA) dev.titleSi else dev.titleEn
                        val msg = if (language == BibleLanguage.SINHALA) dev.messageSi else dev.messageEn
                        val prayer = if (language == BibleLanguage.SINHALA) dev.prayerSi else dev.prayerEn
                        onShareText("$title ($ref)\n\n$msg\n\nPrayer: $prayer")
                    }) {
                        Icon(Icons.Default.Share, contentDescription = "Share devotional")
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
            LazyColumn(
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp),
                modifier = Modifier
                    .widthIn(max = 720.dp)
                    .align(Alignment.TopCenter)
                    .fillMaxSize()
            ) {
                item {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(190.dp)
                            .clip(RoundedCornerShape(22.dp))
                    ) {
                        Image(
                            painter = painterResource(id = R.drawable.img_devotional_banner),
                            contentDescription = "Daily Devotional art",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize()
                        )
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(
                                    Brush.verticalGradient(
                                        listOf(Color(0x44091326), Color(0xE8091326))
                                    )
                                )
                        )
                        Column(
                            modifier = Modifier
                                .align(Alignment.BottomStart)
                                .padding(18.dp)
                        ) {
                            Text(
                                text = ref,
                                style = MaterialTheme.typography.labelLarge.copy(fontFamily = uiFontFor(language)),
                                color = MaterialTheme.colorScheme.primary
                            )
                            Text(
                                text = if (language == BibleLanguage.SINHALA) dev.titleSi else dev.titleEn,
                                style = MaterialTheme.typography.headlineSmall.copy(fontFamily = uiFontFor(language)),
                                color = Color(0xFFF6F1E7)
                            )
                        }
                    }
                }

                // Devotional day selector chips
                item {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        devotionals.forEachIndexed { idx, item ->
                            FilterChip(
                                selected = selectedIdx == idx,
                                onClick = { selectedIdx = idx },
                                label = { Text("Day ${item.id}") }
                            )
                        }
                    }
                }

                // Daily Scripture Card (when matching today's or show reference)
                item {
                    Card(
                        shape = RoundedCornerShape(18.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.4f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(
                                text = if (language == BibleLanguage.SINHALA) "දවසේ ශුද්ධ ලියවිල්ල" else "Daily Scripture",
                                style = MaterialTheme.typography.labelLarge.copy(fontFamily = uiFontFor(language)),
                                color = MaterialTheme.colorScheme.primary
                            )
                            if (selectedIdx == defaultIndex && todaysDevotionalVerse != null) {
                                Text(
                                    text = "“${todaysDevotionalVerse.text}”",
                                    style = MaterialTheme.typography.bodyLarge.copy(
                                        fontFamily = scriptureFontFor(language),
                                        fontSize = 17.sp,
                                        lineHeight = 26.sp
                                    )
                                )
                            }
                            Text(
                                text = "— $ref",
                                style = MaterialTheme.typography.titleSmall.copy(fontFamily = uiFontFor(language)),
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                    }
                }

                // Short Explanation / Reflection
                item {
                    Card(
                        shape = RoundedCornerShape(18.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.3f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(
                                text = if (language == BibleLanguage.SINHALA) "කෙටි පැහැදිලි කිරීම" else "Short Explanation",
                                style = MaterialTheme.typography.titleMedium.copy(fontFamily = uiFontFor(language)),
                                color = MaterialTheme.colorScheme.primary
                            )
                            Text(
                                text = if (language == BibleLanguage.SINHALA) dev.reflectionSi else dev.reflectionEn,
                                style = MaterialTheme.typography.bodyLarge.copy(
                                    fontFamily = uiFontFor(language),
                                    lineHeight = 25.sp
                                ),
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                }

                // Daily Prayer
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
                            Text(
                                text = if (language == BibleLanguage.SINHALA) "දෛනික යාච්ඤාව" else "Daily Prayer",
                                style = MaterialTheme.typography.titleMedium.copy(fontFamily = uiFontFor(language)),
                                color = MaterialTheme.colorScheme.primary
                            )
                            Text(
                                text = if (language == BibleLanguage.SINHALA) dev.prayerSi else dev.prayerEn,
                                style = MaterialTheme.typography.bodyLarge.copy(
                                    fontFamily = uiFontFor(language),
                                    fontStyle = FontStyle.Italic,
                                    lineHeight = 25.sp
                                ),
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                }

                // Inspirational Christian Message
                item {
                    Card(
                        shape = RoundedCornerShape(18.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Text(
                                text = if (language == BibleLanguage.SINHALA) "දිරිගැන්වීමේ පණිවිඩය" else "Inspirational Message",
                                style = MaterialTheme.typography.labelLarge.copy(fontFamily = uiFontFor(language)),
                                color = MaterialTheme.colorScheme.onPrimaryContainer
                            )
                            Text(
                                text = if (language == BibleLanguage.SINHALA) dev.messageSi else dev.messageEn,
                                style = MaterialTheme.typography.titleMedium.copy(fontFamily = uiFontFor(language)),
                                color = MaterialTheme.colorScheme.onPrimaryContainer
                            )
                        }
                    }
                }

                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Button(
                            onClick = { onReadChapter(dev.bookNumber, dev.chapter) },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = MaterialTheme.colorScheme.primary,
                                contentColor = MaterialTheme.colorScheme.onPrimary
                            ),
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(Icons.AutoMirrored.Filled.MenuBook, contentDescription = null)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(if (language == BibleLanguage.SINHALA) "පරිච්ඡේදය කියවන්න" else "Read Chapter")
                        }
                        OutlinedButton(
                            onClick = {
                                val title = if (language == BibleLanguage.SINHALA) dev.titleSi else dev.titleEn
                                val msg = if (language == BibleLanguage.SINHALA) dev.messageSi else dev.messageEn
                                onShareText("$title ($ref)\n$msg")
                            }
                        ) {
                            Icon(Icons.Default.Share, contentDescription = "Share")
                        }
                    }
                }

                item { Spacer(modifier = Modifier.height(16.dp)) }
            }
        }
    }
}
