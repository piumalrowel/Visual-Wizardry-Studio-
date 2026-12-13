package com.example.ui.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.data.model.BibleLanguage
import com.example.ui.theme.uiFontFor

object StudioBranding {
    const val APP_TITLE = "Holy Bible – Sinhala & English"
    const val STUDIO_NAME = "Visual Wizardry Studio"
    const val COPYRIGHT_TEXT = "© Visual Wizardry Studio"
    const val APP_DESCRIPTION =
        "A digital Bible reading application designed to help people read, study and understand God's Word in Sinhala and English."
}

@Composable
fun StudioBrandingFooter(
    language: BibleLanguage = BibleLanguage.ENGLISH,
    onOpenAbout: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(4.dp),
        modifier = modifier
            .fillMaxWidth()
            .padding(vertical = 10.dp)
            .let { base ->
                if (onOpenAbout != null) {
                    base
                        .clip(RoundedCornerShape(12.dp))
                        .clickable(onClick = onOpenAbout)
                        .testTag("footer_about_link")
                } else {
                    base
                }
            }
            .padding(horizontal = 12.dp, vertical = 6.dp)
    ) {
        HorizontalDivider(
            color = MaterialTheme.colorScheme.outline.copy(alpha = 0.25f),
            modifier = Modifier.padding(bottom = 6.dp)
        )
        Text(
            text = if (language == BibleLanguage.SINHALA) {
                "ශුද්ධ බයිබලය – සිංහල සහ ඉංග්‍රීසි"
            } else {
                StudioBranding.APP_TITLE
            },
            style = MaterialTheme.typography.labelMedium.copy(
                fontFamily = uiFontFor(language),
                fontWeight = FontWeight.SemiBold
            ),
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center
        )
        Text(
            text = StudioBranding.COPYRIGHT_TEXT,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.primary,
            textAlign = TextAlign.Center,
            modifier = Modifier.testTag("studio_copyright_footer")
        )
    }
}
