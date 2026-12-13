package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.automirrored.filled.LibraryBooks
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.Headphones
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.catalog.BibleBooksCatalog
import com.example.data.catalog.DevotionalsAndPlansCatalog
import com.example.data.local.FavoriteEntity
import com.example.data.local.UserSettings
import com.example.data.model.BibleLanguage
import com.example.data.model.BibleVerse
import com.example.data.model.DailyVersePrompt
import com.example.ui.components.LanguageTogglePill
import com.example.ui.components.StudioBrandingFooter
import com.example.ui.theme.SinhalaUiFontFamily
import com.example.ui.theme.scriptureFontFor
import com.example.ui.theme.uiFontFor

@Composable
fun HomeScreen(
    settings: UserSettings,
    dailyVerse: Pair<DailyVersePrompt, BibleVerse?>,
    favorites: List<FavoriteEntity>,
    planProgress: Map<String, Int>,
    onSwitchLanguage: (BibleLanguage) -> Unit,
    onOpenChapter: (bookNumber: Int, chapter: Int) -> Unit,
    onToggleFavorite: (BibleVerse) -> Unit,
    onShareVerse: (BibleVerse) -> Unit,
    onOpenDevotional: () -> Unit,
    onOpenAudioBible: () -> Unit,
    onOpenReadingPlans: () -> Unit,
    onOpenBookPicker: () -> Unit,
    onOpenJesusChrist: (initialTab: Int) -> Unit,
    onOpenAbout: () -> Unit,
    onOpenDownload: () -> Unit
) {
    val lang = settings.language
    val (prompt, verse) = dailyVerse
    val lastBook = BibleBooksCatalog.getBook(settings.lastBookNumber)
    val todaysDev = DevotionalsAndPlansCatalog.todaysDevotional()
    val firstPlan = DevotionalsAndPlansCatalog.readingPlans.first()
    val completedDays = planProgress[firstPlan.id] ?: 0

    Box(modifier = Modifier.fillMaxSize()) {
        LazyColumn(
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
            modifier = Modifier
                .widthIn(max = 720.dp)
                .align(Alignment.TopCenter)
                .fillMaxSize()
        ) {
            // 1. Sacred Hero Header
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(210.dp)
                        .clip(RoundedCornerShape(24.dp))
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.img_home_hero),
                        contentDescription = "Holy Bible header artwork",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(
                                Brush.verticalGradient(
                                    listOf(
                                        Color(0x66091326),
                                        Color(0xE6091326)
                                    )
                                )
                            )
                    )
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(18.dp),
                        verticalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Surface(
                                shape = RoundedCornerShape(50),
                                color = Color(0xCC0F1D36),
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.5f))
                            ) {
                                Text(
                                    text = if (lang == BibleLanguage.SINHALA) "ශුද්ධ බයිබලය" else "WORD OF GOD",
                                    style = MaterialTheme.typography.labelMedium.copy(
                                        fontFamily = uiFontFor(lang),
                                        letterSpacing = 1.2.sp
                                    ),
                                    color = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                                )
                            }
                            LanguageTogglePill(
                                currentLanguage = lang,
                                onSelect = onSwitchLanguage
                            )
                        }

                        Column {
                            Text(
                                text = if (lang == BibleLanguage.SINHALA) "ශුද්ධ බයිබලය" else "Holy Bible",
                                style = MaterialTheme.typography.displaySmall.copy(fontFamily = uiFontFor(lang)),
                                color = Color(0xFFF6F1E7)
                            )
                            Text(
                                text = if (lang == BibleLanguage.SINHALA) {
                                    "සිංහල සහ ඉංග්‍රීසි (KJV) • 66 පොත් සම්පූර්ණයෙන් නොබැඳිව"
                                } else {
                                    "English (KJV) & Sinhala • All 66 Books Offline"
                                },
                                style = MaterialTheme.typography.bodySmall.copy(fontFamily = uiFontFor(lang)),
                                color = Color(0xFFD6DFEE)
                            )
                        }
                    }
                }
            }

            // 2. Daily Bible Verse Card
            item {
                val isFav = verse != null && favorites.any { it.verseKey == verse.verseKey }
                val verseRef = BibleBooksCatalog.formatReference(
                    prompt.bookNumber, prompt.chapter, prompt.verse, lang
                )
                Card(
                    shape = RoundedCornerShape(22.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.35f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Default.AutoAwesome,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = if (lang == BibleLanguage.SINHALA) "දවසේ ශුද්ධ ලියවිලි පදය" else "Daily Bible Verse",
                                    style = MaterialTheme.typography.labelLarge.copy(fontFamily = uiFontFor(lang)),
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }
                            Text(
                                text = if (lang == BibleLanguage.SINHALA) prompt.themeSi else prompt.themeEn,
                                style = MaterialTheme.typography.labelSmall.copy(fontFamily = uiFontFor(lang)),
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }

                        if (verse != null) {
                            Text(
                                text = "“${verse.text}”",
                                style = MaterialTheme.typography.bodyLarge.copy(
                                    fontFamily = scriptureFontFor(lang),
                                    fontSize = 17.sp,
                                    lineHeight = 27.sp
                                ),
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "— $verseRef",
                                style = MaterialTheme.typography.titleSmall.copy(
                                    fontFamily = uiFontFor(lang),
                                    fontWeight = FontWeight.Bold
                                ),
                                color = MaterialTheme.colorScheme.primary
                            )
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                if (verse != null) {
                                    IconButton(
                                        onClick = { onToggleFavorite(verse) },
                                        modifier = Modifier.testTag("daily_verse_favorite")
                                    ) {
                                        Icon(
                                            imageVector = if (isFav) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
                                            contentDescription = "Favorite daily verse",
                                            tint = MaterialTheme.colorScheme.primary
                                        )
                                    }
                                    IconButton(
                                        onClick = { onShareVerse(verse) },
                                        modifier = Modifier.testTag("daily_verse_share")
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.Share,
                                            contentDescription = "Share daily verse",
                                            tint = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }
                                TextButton(
                                    onClick = { onOpenChapter(prompt.bookNumber, prompt.chapter) },
                                    modifier = Modifier.testTag("daily_verse_read_chapter")
                                ) {
                                    Text(if (lang == BibleLanguage.SINHALA) "කියවන්න" else "Read")
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Icon(
                                        imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                                        contentDescription = null,
                                        modifier = Modifier.size(16.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // 2b. JESUS CHRIST – යේසුස් වහන්සේ Featured Section
            item {
                Card(
                    shape = RoundedCornerShape(22.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.5f)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onOpenJesusChrist(0) }
                        .testTag("home_jesus_christ_card")
                ) {
                    Column {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(155.dp)
                        ) {
                            Image(
                                painter = painterResource(id = R.drawable.img_jesus_hero),
                                contentDescription = "JESUS CHRIST – යේසුස් වහන්සේ",
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.fillMaxSize()
                            )
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .background(
                                        Brush.verticalGradient(
                                            listOf(Color(0x22091326), Color(0xEE091326))
                                        )
                                    )
                            )
                            Column(
                                modifier = Modifier
                                    .align(Alignment.BottomStart)
                                    .padding(16.dp),
                                verticalArrangement = Arrangement.spacedBy(2.dp)
                            ) {
                                Text(
                                    text = "JESUS CHRIST – යේසුස් වහන්සේ",
                                    style = MaterialTheme.typography.titleMedium.copy(
                                        fontFamily = SinhalaUiFontFamily,
                                        fontWeight = FontWeight.Bold
                                    ),
                                    color = Color(0xFFD4AF37)
                                )
                                Text(
                                    text = if (lang == BibleLanguage.SINHALA) {
                                        "ජීවිත කතා, ඉගැන්වීම්, හාස්කම් සහ යේසුස් වහන්සේගේ වදන්"
                                    } else {
                                        "Birth, Teachings, Miracles, Parables, Cross & Words of Jesus"
                                    },
                                    style = MaterialTheme.typography.bodySmall.copy(fontFamily = uiFontFor(lang)),
                                    color = Color(0xFFE6EEF9)
                                )
                            }
                        }
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 14.dp, vertical = 12.dp),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Button(
                                onClick = { onOpenJesusChrist(0) },
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = MaterialTheme.colorScheme.primary,
                                    contentColor = MaterialTheme.colorScheme.onPrimary
                                ),
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("home_jesus_stories_button")
                            ) {
                                Text(
                                    text = if (lang == BibleLanguage.SINHALA) "කතාන්දර (10)" else "Bible Stories",
                                    fontFamily = uiFontFor(lang),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            Button(
                                onClick = { onOpenJesusChrist(2) },
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                                    contentColor = MaterialTheme.colorScheme.onPrimaryContainer
                                ),
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("home_jesus_words_button")
                            ) {
                                Text(
                                    text = if (lang == BibleLanguage.SINHALA) "යේසුස් වදන්" else "Words of Jesus",
                                    fontFamily = uiFontFor(lang),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }
                }
            }

            // 3. Continue Reading Card
            item {
                Card(
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.4f)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onOpenChapter(settings.lastBookNumber, settings.lastChapter) }
                        .testTag("continue_reading_card")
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
                                modifier = Modifier.size(48.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Filled.MenuBook,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.padding(12.dp)
                                )
                            }
                            Spacer(modifier = Modifier.width(14.dp))
                            Column {
                                Text(
                                    text = if (lang == BibleLanguage.SINHALA) "දිගටම කියවන්න" else "Continue Reading",
                                    style = MaterialTheme.typography.labelMedium.copy(fontFamily = uiFontFor(lang)),
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Text(
                                    text = "${lastBook.localizedName(lang)} ${settings.lastChapter}",
                                    style = MaterialTheme.typography.titleMedium.copy(fontFamily = uiFontFor(lang)),
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            }
                        }
                        Button(
                            onClick = { onOpenChapter(settings.lastBookNumber, settings.lastChapter) },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = MaterialTheme.colorScheme.primary,
                                contentColor = MaterialTheme.colorScheme.onPrimary
                            ),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Text(if (lang == BibleLanguage.SINHALA) "විවෘත කරන්න" else "Resume")
                        }
                    }
                }
            }

            // 4. Quick Feature Grid
            item {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        HomeActionTile(
                            title = if (lang == BibleLanguage.SINHALA) "දෛනික භක්තිය" else "Daily Devotional",
                            subtitle = if (lang == BibleLanguage.SINHALA) "යාච්ඤාව සහ පණිවිඩය" else "Scripture & Prayer",
                            icon = Icons.Default.AutoAwesome,
                            onClick = onOpenDevotional,
                            modifier = Modifier.weight(1f).testTag("home_tile_devotional"),
                            language = lang
                        )
                        HomeActionTile(
                            title = if (lang == BibleLanguage.SINHALA) "ශ්‍රව්‍ය බයිබලය" else "Audio Bible",
                            subtitle = if (lang == BibleLanguage.SINHALA) "KJV පරිච්ඡේද අසන්න" else "Listen to Chapters",
                            icon = Icons.Default.Headphones,
                            onClick = onOpenAudioBible,
                            modifier = Modifier.weight(1f).testTag("home_tile_audio"),
                            language = lang
                        )
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        HomeActionTile(
                            title = if (lang == BibleLanguage.SINHALA) "කියවීමේ සැලසුම්" else "Reading Plans",
                            subtitle = if (lang == BibleLanguage.SINHALA) "දෛනික අධ්‍යයනය" else "Guided Journeys",
                            icon = Icons.Default.CalendarMonth,
                            onClick = onOpenReadingPlans,
                            modifier = Modifier.weight(1f).testTag("home_tile_plans"),
                            language = lang
                        )
                        HomeActionTile(
                            title = if (lang == BibleLanguage.SINHALA) "පොත් 66" else "All 66 Books",
                            subtitle = if (lang == BibleLanguage.SINHALA) "පැරණි හා අලුත් ගිවිසුම" else "OT (39) & NT (27)",
                            icon = Icons.AutoMirrored.Filled.LibraryBooks,
                            onClick = onOpenBookPicker,
                            modifier = Modifier.weight(1f).testTag("home_tile_books"),
                            language = lang
                        )
                    }
                }
            }

            // 5. Today's Devotional Preview
            item {
                Card(
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable(onClick = onOpenDevotional)
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = if (lang == BibleLanguage.SINHALA) "අද දින භක්තිමත් සටහන" else "Today's Devotional",
                            style = MaterialTheme.typography.labelLarge.copy(fontFamily = uiFontFor(lang)),
                            color = MaterialTheme.colorScheme.primary
                        )
                        Text(
                            text = if (lang == BibleLanguage.SINHALA) todaysDev.titleSi else todaysDev.titleEn,
                            style = MaterialTheme.typography.titleMedium.copy(fontFamily = uiFontFor(lang)),
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = if (lang == BibleLanguage.SINHALA) todaysDev.messageSi else todaysDev.messageEn,
                            style = MaterialTheme.typography.bodyMedium.copy(
                                fontFamily = uiFontFor(lang),
                                fontStyle = FontStyle.Italic
                            ),
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }

            // 6. Featured Reading Plan Progress
            item {
                Card(
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.35f)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable(onClick = onOpenReadingPlans)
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
                            Text(
                                text = if (lang == BibleLanguage.SINHALA) firstPlan.titleSi else firstPlan.titleEn,
                                style = MaterialTheme.typography.titleSmall.copy(fontFamily = uiFontFor(lang)),
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = "$completedDays / ${firstPlan.totalDays} days",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                        LinearProgressIndicator(
                            progress = { (completedDays.toFloat() / firstPlan.totalDays.toFloat()).coerceIn(0f, 1f) },
                            color = MaterialTheme.colorScheme.primary,
                            trackColor = MaterialTheme.colorScheme.surfaceVariant,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(6.dp)
                                .clip(RoundedCornerShape(50))
                        )
                    }
                }
            }

            item {
                Card(
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.35f)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable(onClick = onOpenDownload)
                        .testTag("home_download_apk_card")
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 14.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = if (lang == BibleLanguage.SINHALA) "Android APK බාගත කිරීම" else "Android APK & GitHub Releases",
                                style = MaterialTheme.typography.titleSmall.copy(fontFamily = uiFontFor(lang)),
                                color = MaterialTheme.colorScheme.primary
                            )
                            Text(
                                text = if (lang == BibleLanguage.SINHALA) {
                                    "නවතම අනුවාදය සහ GitHub සබැඳිය බලන්න"
                                } else {
                                    "Get the latest signed APK & share download link"
                                },
                                style = MaterialTheme.typography.bodySmall.copy(fontFamily = uiFontFor(lang)),
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                            contentDescription = "Open APK Download page",
                            tint = MaterialTheme.colorScheme.primary
                        )
                    }
                }
            }

            item {
                StudioBrandingFooter(language = lang, onOpenAbout = onOpenAbout)
            }

            item { Spacer(modifier = Modifier.height(12.dp)) }
        }
    }
}

@Composable
private fun HomeActionTile(
    title: String,
    subtitle: String,
    icon: ImageVector,
    onClick: () -> Unit,
    language: BibleLanguage,
    modifier: Modifier = Modifier
) {
    Card(
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.3f)),
        modifier = modifier
            .height(106.dp)
            .clickable(onClick = onClick)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(14.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Icon(
                imageVector = icon,
                contentDescription = title,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(26.dp)
            )
            Column {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleSmall.copy(fontFamily = uiFontFor(language)),
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall.copy(fontFamily = uiFontFor(language)),
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}
