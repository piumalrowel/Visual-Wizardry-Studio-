package com.example.ui.screens

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.OpenInNew
import androidx.compose.material.icons.filled.Android
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.SystemUpdateAlt
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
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
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.BuildConfig
import com.example.R
import com.example.data.model.BibleLanguage
import com.example.ui.components.StudioBranding
import com.example.ui.components.StudioBrandingFooter
import com.example.ui.theme.uiFontFor
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL
import java.util.Locale

private const val REPO_NAME = "holy-bible-sinhala-english"

private sealed interface ReleaseLookupState {
    data object Unconfigured : ReleaseLookupState
    data object Loading : ReleaseLookupState
    data class Loaded(
        val tagName: String,
        val apkName: String?,
        val apkDownloadUrl: String?,
        val releasePageUrl: String,
        val fileSizeLabel: String
    ) : ReleaseLookupState
    data class Error(val message: String, val fallbackReleasesUrl: String) : ReleaseLookupState
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DownloadScreen(
    language: BibleLanguage,
    githubOwner: String,
    onSaveGithubOwner: (String) -> Unit,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    var ownerDraft by remember(githubOwner) { mutableStateOf(githubOwner) }
    var refreshNonce by remember { mutableIntStateOf(0) }
    var lookupState by remember { mutableStateOf<ReleaseLookupState>(ReleaseLookupState.Unconfigured) }

    LaunchedEffect(githubOwner, refreshNonce) {
        val cleanOwner = githubOwner.trim().removePrefix("@")
        if (cleanOwner.isEmpty()) {
            lookupState = ReleaseLookupState.Unconfigured
            return@LaunchedEffect
        }
        lookupState = ReleaseLookupState.Loading
        lookupState = fetchLatestGithubRelease(cleanOwner)
    }

    fun openUrl(url: String) {
        runCatching {
            val intent = Intent(Intent.ACTION_VIEW, Uri.parse(url))
            context.startActivity(intent)
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = if (language == BibleLanguage.SINHALA) "APK බාගත කිරීම" else "Download Android APK",
                        style = MaterialTheme.typography.titleLarge.copy(fontFamily = uiFontFor(language))
                    )
                },
                navigationIcon = {
                    IconButton(onClick = onBack, modifier = Modifier.testTag("download_back_button")) {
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
                // 1. Hero Card with Logo, App Name & Version Specs
                item {
                    Card(
                        shape = RoundedCornerShape(22.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.45f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(20.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Surface(
                                shape = CircleShape,
                                border = BorderStroke(2.dp, MaterialTheme.colorScheme.primary),
                                modifier = Modifier.size(78.dp)
                            ) {
                                Image(
                                    painter = painterResource(id = R.drawable.app_icon_fg),
                                    contentDescription = StudioBranding.APP_TITLE,
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .clip(CircleShape)
                                )
                            }
                            Text(
                                text = StudioBranding.APP_TITLE,
                                style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold),
                                color = MaterialTheme.colorScheme.primary,
                                textAlign = TextAlign.Center
                            )
                            Text(
                                text = "Installed Version: v${BuildConfig.VERSION_NAME} (Code ${BuildConfig.VERSION_CODE})",
                                style = MaterialTheme.typography.labelLarge,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                InfoSpecPill(
                                    label = "Latest Release",
                                    value = when (val st = lookupState) {
                                        is ReleaseLookupState.Loaded -> st.tagName
                                        ReleaseLookupState.Loading -> "Checking..."
                                        ReleaseLookupState.Unconfigured -> "Set GitHub User"
                                        is ReleaseLookupState.Error -> "Not Found"
                                    },
                                    modifier = Modifier.weight(1f)
                                )
                                InfoSpecPill(
                                    label = "APK File Size",
                                    value = when (val st = lookupState) {
                                        is ReleaseLookupState.Loaded -> st.fileSizeLabel
                                        ReleaseLookupState.Loading -> "Checking..."
                                        ReleaseLookupState.Unconfigured -> "Pending Repo"
                                        is ReleaseLookupState.Error -> "Unavailable"
                                    },
                                    modifier = Modifier.weight(1f)
                                )
                            }
                            InfoSpecPill(
                                label = "Minimum Android Version",
                                value = "Android 7.0+ (API 24) · Compatible with Android 8.0 and newer",
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                    }
                }

                // 2. GitHub Repository & Real Release Download Card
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
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(Icons.Default.SystemUpdateAlt, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        text = "GitHub Release APK Download",
                                        style = MaterialTheme.typography.titleMedium,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                }
                                if (githubOwner.isNotBlank()) {
                                    IconButton(
                                        onClick = { refreshNonce++ },
                                        modifier = Modifier.testTag("download_refresh_button")
                                    ) {
                                        Icon(Icons.Default.Refresh, contentDescription = "Refresh release status")
                                    }
                                }
                            }

                            OutlinedTextField(
                                value = ownerDraft,
                                onValueChange = { ownerDraft = it },
                                label = { Text("GitHub Username") },
                                placeholder = { Text("e.g. your-github-username") },
                                supportingText = { Text("Repository: <username>/$REPO_NAME") },
                                singleLine = true,
                                modifier = Modifier.fillMaxWidth().testTag("download_github_owner_input")
                            )

                            OutlinedButton(
                                onClick = { onSaveGithubOwner(ownerDraft) },
                                enabled = ownerDraft.isNotBlank(),
                                modifier = Modifier.fillMaxWidth().testTag("download_save_owner_button")
                            ) {
                                Text("Save GitHub Repository & Check Latest APK")
                            }

                            when (val st = lookupState) {
                                ReleaseLookupState.Unconfigured -> {
                                    Text(
                                        text = "Enter your GitHub username above to connect directly to your GitHub Releases APK download.",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                ReleaseLookupState.Loading -> {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                                    ) {
                                        CircularProgressIndicator(modifier = Modifier.size(20.dp), strokeWidth = 2.dp)
                                        Text("Fetching live release metadata from GitHub...", style = MaterialTheme.typography.bodySmall)
                                    }
                                }
                                is ReleaseLookupState.Loaded -> {
                                    val targetUrl = st.apkDownloadUrl ?: st.releasePageUrl
                                    Button(
                                        onClick = { openUrl(targetUrl) },
                                        colors = ButtonDefaults.buttonColors(
                                            containerColor = MaterialTheme.colorScheme.primary,
                                            contentColor = MaterialTheme.colorScheme.onPrimary
                                        ),
                                        shape = RoundedCornerShape(14.dp),
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(50.dp)
                                            .testTag("download_apk_button")
                                    ) {
                                        Icon(Icons.Default.Download, contentDescription = null)
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Text(
                                            text = if (st.apkDownloadUrl != null) {
                                                "Download APK (${st.tagName} • ${st.fileSizeLabel})"
                                            } else {
                                                "Open Release ${st.tagName} on GitHub"
                                            }
                                        )
                                    }
                                    OutlinedButton(
                                        onClick = { openUrl("https://github.com/${githubOwner.trim()}/$REPO_NAME/releases") },
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Icon(Icons.AutoMirrored.Filled.OpenInNew, contentDescription = null, modifier = Modifier.size(16.dp))
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Text("All Versions & Release Notes")
                                    }
                                }
                                is ReleaseLookupState.Error -> {
                                    Text(
                                        text = st.message,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.error
                                    )
                                    OutlinedButton(
                                        onClick = { openUrl(st.fallbackReleasesUrl) },
                                        modifier = Modifier.fillMaxWidth().testTag("download_open_releases_fallback")
                                    ) {
                                        Icon(Icons.AutoMirrored.Filled.OpenInNew, contentDescription = null, modifier = Modifier.size(16.dp))
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Text("Open GitHub Releases Page")
                                    }
                                }
                            }
                        }
                    }
                }

                // 3. App Screenshots Showcase
                item {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(
                            text = "App Previews & Features",
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            PreviewArtCard(R.drawable.img_home_hero, "Bilingual Reader (KJV & Sinhala)")
                            PreviewArtCard(R.drawable.img_jesus_hero, "JESUS CHRIST – යේසුස් වහන්සේ")
                            PreviewArtCard(R.drawable.img_jesus_stories, "Stories & Words of Jesus")
                            PreviewArtCard(R.drawable.img_devotional_banner, "Daily Devotional & Audio Bible")
                        }
                    }
                }

                // 4. Installation Instructions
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
                                Icon(Icons.Default.Android, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = "APK Installation Instructions",
                                    style = MaterialTheme.typography.titleSmall,
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }
                            Text(
                                text = "1. Tap Download APK to download the signed .apk file from GitHub Releases.\n" +
                                    "2. Open the downloaded file in your browser downloads or Android Files app.\n" +
                                    "3. If prompted, enable 'Allow from this source' in Android Settings.\n" +
                                    "4. Tap Install and open Holy Bible — all 66 books work completely offline.",
                                style = MaterialTheme.typography.bodySmall.copy(lineHeight = 20.sp),
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }

                item {
                    StudioBrandingFooter(language = language)
                    Spacer(modifier = Modifier.height(12.dp))
                }
            }
        }
    }
}

@Composable
private fun InfoSpecPill(
    label: String,
    value: String,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.35f)),
        modifier = modifier
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Text(
                text = value,
                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                color = MaterialTheme.colorScheme.primary
            )
        }
    }
}

@Composable
private fun PreviewArtCard(
    drawableId: Int,
    caption: String
) {
    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
        modifier = Modifier.width(210.dp)
    ) {
        Column {
            Image(
                painter = painterResource(id = drawableId),
                contentDescription = caption,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(124.dp)
            )
            Text(
                text = caption,
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.padding(10.dp)
            )
        }
    }
}

private suspend fun fetchLatestGithubRelease(owner: String): ReleaseLookupState = withContext(Dispatchers.IO) {
    val slug = "$owner/$REPO_NAME"
    val fallbackUrl = "https://github.com/$slug/releases"
    try {
        val conn = (URL("https://api.github.com/repos/$slug/releases/latest").openConnection() as HttpURLConnection).apply {
            requestMethod = "GET"
            connectTimeout = 8000
            readTimeout = 8000
            setRequestProperty("Accept", "application/vnd.github+json")
            setRequestProperty("User-Agent", "HolyBible-Android")
        }
        val code = conn.responseCode
        if (code != HttpURLConnection.HTTP_OK) {
            return@withContext ReleaseLookupState.Error(
                message = "No published GitHub Release found yet for $slug (HTTP $code). Run the Android Build workflow or push a v* tag on GitHub.",
                fallbackReleasesUrl = fallbackUrl
            )
        }
        val body = conn.inputStream.bufferedReader().use { it.readText() }
        val json = JSONObject(body)
        val tagName = json.optString("tag_name", json.optString("name", "Latest"))
        val htmlUrl = json.optString("html_url", fallbackUrl)
        val assets = json.optJSONArray("assets")

        var apkName: String? = null
        var apkUrl: String? = null
        var sizeBytes = 0L
        if (assets != null) {
            for (i in 0 until assets.length()) {
                val asset = assets.optJSONObject(i) ?: continue
                val name = asset.optString("name", "")
                if (name.lowercase(Locale.US).endsWith(".apk")) {
                    apkName = name
                    apkUrl = asset.optString("browser_download_url", "").takeIf { it.isNotBlank() }
                    sizeBytes = asset.optLong("size", 0L)
                    break
                }
            }
        }
        val sizeLabel = if (sizeBytes > 0L) {
            String.format(Locale.US, "%.2f MB", sizeBytes / 1_048_576.0)
        } else {
            "See GitHub Release"
        }

        ReleaseLookupState.Loaded(
            tagName = tagName,
            apkName = apkName,
            apkDownloadUrl = apkUrl,
            releasePageUrl = htmlUrl,
            fileSizeLabel = sizeLabel
        )
    } catch (e: Exception) {
        ReleaseLookupState.Error(
            message = "Unable to check GitHub Releases offline or network unavailable (${e.localizedMessage ?: "error"}).",
            fallbackReleasesUrl = fallbackUrl
        )
    }
}
