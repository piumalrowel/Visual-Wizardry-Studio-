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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CloudDone
import androidx.compose.material.icons.filled.CloudOff
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.FormatSize
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.OfflinePin
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Slider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.credentials.CredentialManager
import com.example.data.local.UserSettings
import com.example.data.model.BibleLanguage
import com.example.data.model.ThemeMode
import com.example.data.remote.onGoogleSignInClicked
import com.example.data.remote.signOutFromGoogle
import com.example.ui.components.StudioBranding
import com.example.ui.components.StudioBrandingFooter
import com.example.ui.theme.EnglishScriptureFontFamily
import com.example.ui.theme.SinhalaScriptureFontFamily
import com.example.ui.theme.uiFontFor
import com.google.firebase.auth.FirebaseUser

@Composable
fun SettingsScreen(
    settings: UserSettings,
    currentUser: FirebaseUser?,
    onSwitchLanguage: (BibleLanguage) -> Unit,
    onFontSizeChange: (Float) -> Unit,
    onThemeModeChange: (ThemeMode) -> Unit,
    onAuthSuccess: () -> Unit,
    onSignedOut: () -> Unit,
    onOpenAbout: () -> Unit,
    onOpenDownload: () -> Unit
) {
    val lang = settings.language
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember(context) { CredentialManager.create(context) }
    var isSigningIn by remember { mutableStateOf(false) }
    var authError by remember { mutableStateOf<String?>(null) }

    Box(modifier = Modifier.fillMaxSize()) {
        LazyColumn(
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
            modifier = Modifier
                .widthIn(max = 720.dp)
                .align(Alignment.TopCenter)
                .fillMaxSize()
        ) {
            item {
                Text(
                    text = if (lang == BibleLanguage.SINHALA) "සැකසුම්" else "Settings",
                    style = MaterialTheme.typography.headlineSmall.copy(fontFamily = uiFontFor(language = lang)),
                    color = MaterialTheme.colorScheme.primary
                )
            }

            // 1. Language Setting
            item {
                Card(
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.Language, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                            Spacer(modifier = Modifier.width(10.dp))
                            Text(
                                text = if (lang == BibleLanguage.SINHALA) "බයිබල් භාෂාව" else "Bible Translation",
                                style = MaterialTheme.typography.titleMedium.copy(fontFamily = uiFontFor(lang))
                            )
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            BibleLanguage.entries.forEach { option ->
                                FilterChip(
                                    selected = lang == option,
                                    onClick = { onSwitchLanguage(option) },
                                    label = {
                                        Text(
                                            text = option.displayName,
                                            fontFamily = uiFontFor(option)
                                        )
                                    },
                                    modifier = Modifier.testTag("settings_lang_${option.code}")
                                )
                            }
                        }
                    }
                }
            }

            // 2. Font Size Setting with Live Preview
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
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Default.FormatSize, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                                Spacer(modifier = Modifier.width(10.dp))
                                Text(
                                    text = if (lang == BibleLanguage.SINHALA) "අකුරු ප්‍රමාණය" else "Scripture Font Size",
                                    style = MaterialTheme.typography.titleMedium.copy(fontFamily = uiFontFor(lang))
                                )
                            }
                            Text(
                                text = "${settings.fontSizeSp.toInt()} sp",
                                style = MaterialTheme.typography.labelLarge,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                        Slider(
                            value = settings.fontSizeSp,
                            onValueChange = onFontSizeChange,
                            valueRange = 14f..28f,
                            steps = 6,
                            modifier = Modifier.testTag("settings_font_slider")
                        )
                        HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.25f))
                        Text(
                            text = if (lang == BibleLanguage.SINHALA) {
                                "පටන්ගැන්මෙහිදී දෙවියන්වහන්සේ අහසත් පොළොවත් මැවූසේක."
                            } else {
                                "In the beginning God created the heaven and the earth."
                            },
                            style = MaterialTheme.typography.bodyLarge.copy(
                                fontFamily = if (lang == BibleLanguage.SINHALA) SinhalaScriptureFontFamily else EnglishScriptureFontFamily,
                                fontSize = settings.fontSizeSp.sp,
                                lineHeight = (settings.fontSizeSp * 1.5f).sp
                            ),
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
            }

            // 3. Appearance Theme
            item {
                Card(
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.DarkMode, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                            Spacer(modifier = Modifier.width(10.dp))
                            Text(
                                text = if (lang == BibleLanguage.SINHALA) "තේමාව (Dark / Light)" else "Theme Appearance",
                                style = MaterialTheme.typography.titleMedium.copy(fontFamily = uiFontFor(lang))
                            )
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            ThemeMode.entries.forEach { mode ->
                                FilterChip(
                                    selected = settings.themeMode == mode,
                                    onClick = { onThemeModeChange(mode) },
                                    label = {
                                        Text(
                                            text = if (lang == BibleLanguage.SINHALA) mode.labelSi else mode.labelEn,
                                            style = MaterialTheme.typography.labelSmall.copy(fontFamily = uiFontFor(lang))
                                        )
                                    },
                                    modifier = Modifier.testTag("settings_theme_${mode.code}")
                                )
                            }
                        }
                    }
                }
            }

            // 4. Google Cloud Sync Card
            item {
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
                                imageVector = if (currentUser != null) Icons.Default.CloudDone else Icons.Default.CloudOff,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary
                            )
                            Spacer(modifier = Modifier.width(10.dp))
                            Column {
                                Text(
                                    text = if (currentUser != null) "Cloud Sync Active" else "Local Offline Mode",
                                    style = MaterialTheme.typography.titleMedium
                                )
                                Text(
                                    text = currentUser?.email ?: "Sign in with Google to sync bookmarks & favorites",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }

                        if (authError != null) {
                            Text(
                                text = authError!!,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.error
                            )
                        }

                        if (currentUser != null) {
                            OutlinedButton(
                                onClick = {
                                    signOutFromGoogle(
                                        credentialManager = credentialManager,
                                        scope = scope,
                                        onSignOutComplete = onSignedOut
                                    )
                                },
                                modifier = Modifier.fillMaxWidth().testTag("settings_sign_out_button")
                            ) {
                                Text("Sign Out")
                            }
                        } else {
                            Button(
                                onClick = {
                                    authError = null
                                    isSigningIn = true
                                    onGoogleSignInClicked(
                                        context = context,
                                        credentialManager = credentialManager,
                                        onAuthSuccess = {
                                            isSigningIn = false
                                            onAuthSuccess()
                                        },
                                        onAuthError = { msg ->
                                            isSigningIn = false
                                            authError = msg
                                        },
                                        scope = scope,
                                        onAuthCancelled = { isSigningIn = false }
                                    )
                                },
                                enabled = !isSigningIn,
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = MaterialTheme.colorScheme.primary,
                                    contentColor = MaterialTheme.colorScheme.onPrimary
                                ),
                                modifier = Modifier.fillMaxWidth().testTag("settings_google_sign_in")
                            ) {
                                if (isSigningIn) {
                                    CircularProgressIndicator(
                                        modifier = Modifier.size(20.dp),
                                        color = MaterialTheme.colorScheme.onPrimary,
                                        strokeWidth = 2.dp
                                    )
                                } else {
                                    Text("Sign in with Google")
                                }
                            }
                        }
                    }
                }
            }

            // 5. Offline Library Status
            item {
                Card(
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.3f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Default.OfflinePin,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.tertiary
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        Column {
                            Text(
                                text = "Offline Reading Ready",
                                style = MaterialTheme.typography.titleSmall
                            )
                            Text(
                                text = "All 66 books (39 OT, 27 NT) in English KJV (31,102 verses) & Sinhala SROV (31,087 verses) are stored locally on device.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }

            // 6. App About & Branding
            item {
                Card(
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.35f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.Info, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                            Spacer(modifier = Modifier.width(10.dp))
                            Text(
                                text = if (lang == BibleLanguage.SINHALA) "යෙදුම සහ නිර්මාණකරු පිළිබඳව" else "About App & Developer",
                                style = MaterialTheme.typography.titleMedium.copy(fontFamily = uiFontFor(lang))
                            )
                        }
                        Text(
                            text = StudioBranding.APP_TITLE,
                            style = MaterialTheme.typography.titleSmall,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Text(
                            text = "Created and Designed by: ${StudioBranding.STUDIO_NAME}\nCopyright: ${StudioBranding.COPYRIGHT_TEXT}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = StudioBranding.APP_DESCRIPTION,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        OutlinedButton(
                            onClick = onOpenAbout,
                            modifier = Modifier.fillMaxWidth().testTag("settings_open_about")
                        ) {
                            Text(if (lang == BibleLanguage.SINHALA) "සම්පූර්ණ තොරතුරු බලන්න" else "App Information & Credits")
                        }
                        OutlinedButton(
                            onClick = onOpenDownload,
                            modifier = Modifier.fillMaxWidth().testTag("settings_open_download")
                        ) {
                            Text(if (lang == BibleLanguage.SINHALA) "APK බාගත කිරීම සහ යාවත්කාලීන" else "APK Download & GitHub Releases")
                        }
                    }
                }
            }

            item {
                StudioBrandingFooter(language = lang, onOpenAbout = onOpenAbout)
            }

            item { Spacer(modifier = Modifier.height(16.dp)) }
        }
    }
}
