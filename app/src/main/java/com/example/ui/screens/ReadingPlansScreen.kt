package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import com.example.data.catalog.BibleBooksCatalog
import com.example.data.catalog.DevotionalsAndPlansCatalog
import com.example.data.model.BibleLanguage
import com.example.ui.theme.uiFontFor

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ReadingPlansScreen(
    language: BibleLanguage,
    planProgress: Map<String, Int>,
    onBack: () -> Unit,
    onToggleDayCompleted: (planId: String, dayNumber: Int) -> Unit,
    onReadChapter: (bookNumber: Int, chapter: Int) -> Unit
) {
    val plans = DevotionalsAndPlansCatalog.readingPlans
    var expandedPlanId by remember { mutableStateOf(plans.first().id) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = if (language == BibleLanguage.SINHALA) "බයිබල් කියවීමේ සැලසුම්" else "Bible Reading Plans",
                        style = MaterialTheme.typography.titleLarge.copy(fontFamily = uiFontFor(language))
                    )
                },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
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
                items(plans, key = { it.id }) { plan ->
                    val completedCount = planProgress[plan.id] ?: 0
                    val isExpanded = expandedPlanId == plan.id
                    Card(
                        shape = RoundedCornerShape(20.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                        border = BorderStroke(
                            1.dp,
                            if (isExpanded) MaterialTheme.colorScheme.primary.copy(alpha = 0.5f)
                            else MaterialTheme.colorScheme.outline.copy(alpha = 0.25f)
                        ),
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
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = if (language == BibleLanguage.SINHALA) plan.titleSi else plan.titleEn,
                                        style = MaterialTheme.typography.titleMedium.copy(fontFamily = uiFontFor(language)),
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                    Text(
                                        text = if (language == BibleLanguage.SINHALA) plan.descriptionSi else plan.descriptionEn,
                                        style = MaterialTheme.typography.bodySmall.copy(fontFamily = uiFontFor(language)),
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                TextButton(onClick = {
                                    expandedPlanId = if (isExpanded) "" else plan.id
                                }) {
                                    Text(if (isExpanded) "Hide" else "View")
                                }
                            }

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                LinearProgressIndicator(
                                    progress = { (completedCount.toFloat() / plan.totalDays.toFloat()).coerceIn(0f, 1f) },
                                    color = MaterialTheme.colorScheme.primary,
                                    trackColor = MaterialTheme.colorScheme.surface,
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(7.dp)
                                        .clip(RoundedCornerShape(50))
                                )
                                Text(
                                    text = "  $completedCount / ${plan.totalDays}",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }

                            if (isExpanded) {
                                HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.3f))
                                plan.readings.forEach { dayItem ->
                                    val done = dayItem.day <= completedCount
                                    val bookName = BibleBooksCatalog.getBook(dayItem.bookNumber).localizedName(language)
                                    val chRange = if (dayItem.startChapter == dayItem.endChapter) {
                                        "${dayItem.startChapter}"
                                    } else {
                                        "${dayItem.startChapter}–${dayItem.endChapter}"
                                    }
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            Checkbox(
                                                checked = done,
                                                onCheckedChange = { onToggleDayCompleted(plan.id, dayItem.day) }
                                            )
                                            Column {
                                                Text(
                                                    text = "Day ${dayItem.day}",
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                                )
                                                Text(
                                                    text = "$bookName $chRange",
                                                    style = MaterialTheme.typography.bodyMedium.copy(fontFamily = uiFontFor(language)),
                                                    color = MaterialTheme.colorScheme.onSurface
                                                )
                                            }
                                        }
                                        TextButton(onClick = {
                                            onReadChapter(dayItem.bookNumber, dayItem.startChapter)
                                        }) {
                                            Text(if (language == BibleLanguage.SINHALA) "කියවන්න" else "Read")
                                        }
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
