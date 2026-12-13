package com.example

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.automirrored.outlined.MenuBook
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.credentials.CredentialManager
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.audio.BibleAudioPlayer
import com.example.data.catalog.BibleBooksCatalog
import com.example.data.local.AppDatabase
import com.example.data.local.BibleTextRepository
import com.example.data.local.PreferencesRepository
import com.example.data.model.BibleLanguage
import com.example.data.model.BibleVerse
import com.example.data.model.ThemeMode
import com.example.data.remote.CloudSyncRepository
import com.example.data.remote.attemptAutoSignIn
import com.example.data.remote.authStateFlow
import com.example.ui.BibleMainViewModel
import com.example.ui.components.AudioMiniPlayerBar
import com.example.ui.components.BookChapterPickerSheet
import com.example.ui.navigation.AppRoutes
import com.example.ui.screens.AboutScreen
import com.example.ui.screens.AudioBibleScreen
import com.example.ui.screens.AuthScreen
import com.example.ui.screens.BibleReaderScreen
import com.example.ui.screens.DevotionalScreen
import com.example.ui.screens.DownloadScreen
import com.example.ui.screens.FavoritesScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.JesusChristScreen
import com.example.ui.screens.JesusStoryDetailScreen
import com.example.ui.screens.ReadingPlansScreen
import com.example.ui.screens.SearchScreen
import com.example.ui.screens.SettingsScreen
import com.example.ui.screens.SplashScreen
import com.example.ui.theme.HolyBibleTheme
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.auth.auth
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            HolyBibleAppRoot()
        }
    }
}

private data class NavTabItem(
    val route: String,
    val labelEn: String,
    val labelSi: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val testTag: String
)

private val mainTabs = listOf(
    NavTabItem(AppRoutes.HOME, "Home", "මුල් පිටුව", Icons.Filled.Home, Icons.Outlined.Home, "nav_home"),
    NavTabItem(AppRoutes.BIBLE, "Bible", "බයිබලය", Icons.AutoMirrored.Filled.MenuBook, Icons.AutoMirrored.Outlined.MenuBook, "nav_bible"),
    NavTabItem(AppRoutes.SEARCH, "Search", "සෙවුම", Icons.Filled.Search, Icons.Outlined.Search, "nav_search"),
    NavTabItem(AppRoutes.FAVORITES, "Favorites", "ප්‍රියතම", Icons.Filled.Favorite, Icons.Outlined.FavoriteBorder, "nav_favorites"),
    NavTabItem(AppRoutes.SETTINGS, "Settings", "සැකසුම්", Icons.Filled.Settings, Icons.Outlined.Settings, "nav_settings")
)

@Composable
private fun HolyBibleAppRoot() {
    val context = LocalContext.current
    val auth = remember { Firebase.auth }
    val currentUser by auth.authStateFlow().collectAsStateWithLifecycle(initialValue = auth.currentUser)
    var continueOffline by rememberSaveable { mutableStateOf(false) }

    val prefsRepo = remember(context) { PreferencesRepository(context.applicationContext) }
    val settingsPreview by prefsRepo.settingsFlow.collectAsStateWithLifecycle(
        initialValue = com.example.data.local.UserSettings()
    )

    val scope = rememberCoroutineScope()
    LaunchedEffect(Unit) {
        if (auth.currentUser == null) {
            attemptAutoSignIn(
                context = context,
                credentialManager = CredentialManager.create(context),
                onAuthSuccess = {},
                onUnauthenticated = {},
                scope = scope
            )
        }
    }

    var showSplash by rememberSaveable { mutableStateOf(true) }

    HolyBibleTheme(themeMode = settingsPreview.themeMode) {
        if (showSplash) {
            SplashScreen(onFinished = { showSplash = false })
        } else {
            val user = currentUser
            if (user == null && !continueOffline) {
                AuthScreen(
                    onAuthSuccess = { continueOffline = true },
                    onContinueOffline = { continueOffline = true }
                )
            } else {
                val sessionKey = user?.uid ?: "offline_guest"
                key(sessionKey) {
                    HolyBibleMainShell(
                        currentUser = user,
                        onSignedOut = { continueOffline = false }
                    )
                }
            }
        }
    }
}

@Composable
private fun HolyBibleMainShell(
    currentUser: FirebaseUser?,
    onSignedOut: () -> Unit
) {
    val context = LocalContext.current
    val sessionKey = currentUser?.uid ?: "offline_guest"

    val viewModel: BibleMainViewModel = viewModel(
        key = sessionKey,
        factory = viewModelFactory {
            initializer {
                val app = checkNotNull(this[APPLICATION_KEY])
                val textRepo = BibleTextRepository(app)
                val dao = AppDatabase.getInstance(app).bibleDao()
                val prefsRepo = PreferencesRepository(app)
                val audioPlayer = BibleAudioPlayer(app, CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate))
                val cloudRepo = if (currentUser != null) {
                    val dbId = app.getString(R.string.firestore_database_id)
                    CloudSyncRepository(FirebaseFirestore.getInstance(dbId))
                } else {
                    null
                }
                BibleMainViewModel(
                    bibleTextRepo = textRepo,
                    dao = dao,
                    prefsRepo = prefsRepo,
                    audioPlayer = audioPlayer,
                    cloudSyncRepo = cloudRepo,
                    currentUserId = currentUser?.uid
                )
            }
        }
    )

    val settings by viewModel.settings.collectAsStateWithLifecycle()
    val chapterVerses by viewModel.chapterVerses.collectAsStateWithLifecycle()
    val dailyVerse by viewModel.dailyVerse.collectAsStateWithLifecycle()
    val devotionalVerse by viewModel.devotionalVerse.collectAsStateWithLifecycle()
    val favorites by viewModel.favorites.collectAsStateWithLifecycle()
    val favoriteStories by viewModel.favoriteStories.collectAsStateWithLifecycle()
    val bookmarks by viewModel.bookmarks.collectAsStateWithLifecycle()
    val highlights by viewModel.highlights.collectAsStateWithLifecycle()
    val history by viewModel.history.collectAsStateWithLifecycle()
    val planProgress by viewModel.planProgress.collectAsStateWithLifecycle()
    val searchQuery by viewModel.searchQuery.collectAsStateWithLifecycle()
    val searchResults by viewModel.searchResults.collectAsStateWithLifecycle()
    val audioState by viewModel.audioState.collectAsStateWithLifecycle()
    val statusMessage by viewModel.statusMessage.collectAsStateWithLifecycle()

    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route
    val isMainTabRoute = currentRoute in mainTabs.map { it.route }

    val snackbarHostState = remember { SnackbarHostState() }
    val uiScope = rememberCoroutineScope()
    var showBookPicker by remember { mutableStateOf(false) }

    LaunchedEffect(statusMessage) {
        statusMessage?.let { msg ->
            snackbarHostState.showSnackbar(msg)
            viewModel.consumeStatusMessage()
        }
    }

    fun navigateToTab(route: String) {
        navController.navigate(route) {
            popUpTo(navController.graph.findStartDestination().id) {
                saveState = true
            }
            launchSingleTop = true
            restoreState = true
        }
    }

    fun openBibleChapter(bookNumber: Int, chapter: Int) {
        viewModel.openChapter(bookNumber, chapter, recordHistory = true)
        navigateToTab(AppRoutes.BIBLE)
    }

    fun copyTextToClipboard(text: String) {
        val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
        clipboard.setPrimaryClip(ClipData.newPlainText("Holy Bible", text))
        uiScope.launch { snackbarHostState.showSnackbar("Copied to clipboard") }
    }

    fun copyVerse(verse: BibleVerse) {
        val ref = BibleBooksCatalog.formatReference(verse.bookNumber, verse.chapter, verse.verse, verse.language)
        copyTextToClipboard("$ref — ${verse.text}")
    }

    fun shareText(text: String) {
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_TEXT, text)
        }
        context.startActivity(Intent.createChooser(intent, "Share Scripture"))
    }

    fun shareVerse(verse: BibleVerse) {
        val ref = BibleBooksCatalog.formatReference(verse.bookNumber, verse.chapter, verse.verse, verse.language)
        shareText("“${verse.text}”\n— $ref (Holy Bible)")
    }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val useNavigationRail = maxWidth >= 600.dp

        Scaffold(
            contentWindowInsets = WindowInsets.safeDrawing,
            snackbarHost = { SnackbarHost(snackbarHostState) },
            bottomBar = {
                if (!useNavigationRail && isMainTabRoute) {
                    Column {
                        AudioMiniPlayerBar(
                            audioState = audioState,
                            language = settings.language,
                            onTogglePlayPause = { viewModel.toggleAudioPlayPause() },
                            onOpenFullAudio = { navController.navigate(AppRoutes.AUDIO) }
                        )
                        NavigationBar(
                            containerColor = MaterialTheme.colorScheme.surface,
                            tonalElevation = 6.dp
                        ) {
                            mainTabs.forEach { tab ->
                                val selected = currentRoute == tab.route
                                NavigationBarItem(
                                    selected = selected,
                                    onClick = { navigateToTab(tab.route) },
                                    icon = {
                                        Icon(
                                            imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                            contentDescription = tab.labelEn
                                        )
                                    },
                                    label = {
                                        Text(
                                            text = if (settings.language == BibleLanguage.SINHALA) tab.labelSi else tab.labelEn,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    },
                                    colors = NavigationBarItemDefaults.colors(
                                        selectedIconColor = MaterialTheme.colorScheme.primary,
                                        selectedTextColor = MaterialTheme.colorScheme.primary,
                                        indicatorColor = MaterialTheme.colorScheme.primaryContainer
                                    ),
                                    modifier = Modifier.testTag(tab.testTag)
                                )
                            }
                        }
                    }
                }
            }
        ) { innerPadding ->
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                if (useNavigationRail && isMainTabRoute) {
                    NavigationRail(
                        containerColor = MaterialTheme.colorScheme.surface,
                        modifier = Modifier.fillMaxHeight()
                    ) {
                        mainTabs.forEach { tab ->
                            val selected = currentRoute == tab.route
                            NavigationRailItem(
                                selected = selected,
                                onClick = { navigateToTab(tab.route) },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                        contentDescription = tab.labelEn
                                    )
                                },
                                label = {
                                    Text(
                                        text = if (settings.language == BibleLanguage.SINHALA) tab.labelSi else tab.labelEn,
                                        maxLines = 1
                                    )
                                },
                                colors = NavigationRailItemDefaults.colors(
                                    selectedIconColor = MaterialTheme.colorScheme.primary,
                                    selectedTextColor = MaterialTheme.colorScheme.primary,
                                    indicatorColor = MaterialTheme.colorScheme.primaryContainer
                                ),
                                modifier = Modifier.testTag(tab.testTag)
                            )
                        }
                    }
                }

                Box(modifier = Modifier.weight(1f).fillMaxSize()) {
                    NavHost(
                        navController = navController,
                        startDestination = AppRoutes.HOME,
                        modifier = Modifier.fillMaxSize()
                    ) {
                        composable(AppRoutes.HOME) {
                            HomeScreen(
                                settings = settings,
                                dailyVerse = dailyVerse,
                                favorites = favorites,
                                planProgress = planProgress,
                                onSwitchLanguage = viewModel::switchLanguage,
                                onOpenChapter = ::openBibleChapter,
                                onToggleFavorite = viewModel::toggleFavorite,
                                onShareVerse = ::shareVerse,
                                onOpenDevotional = { navController.navigate(AppRoutes.DEVOTIONAL) },
                                onOpenAudioBible = { navController.navigate(AppRoutes.AUDIO) },
                                onOpenReadingPlans = { navController.navigate(AppRoutes.PLANS) },
                                onOpenBookPicker = { showBookPicker = true },
                                onOpenJesusChrist = { tab ->
                                    navController.navigate(AppRoutes.jesusChristRoute(tab))
                                },
                                onOpenAbout = { navController.navigate(AppRoutes.ABOUT) },
                                onOpenDownload = { navController.navigate(AppRoutes.DOWNLOAD) }
                            )
                        }

                        composable(AppRoutes.BIBLE) {
                            BibleReaderScreen(
                                settings = settings,
                                versesState = chapterVerses,
                                favorites = favorites,
                                bookmarks = bookmarks,
                                highlights = highlights,
                                onOpenBookPicker = { showBookPicker = true },
                                onSwitchLanguage = viewModel::switchLanguage,
                                onFontSizeChange = viewModel::setFontSize,
                                onPrevChapter = viewModel::previousChapter,
                                onNextChapter = viewModel::nextChapter,
                                onToggleChapterBookmark = {
                                    viewModel.toggleBookmark(settings.lastBookNumber, settings.lastChapter, 0)
                                },
                                onPlayAudioChapter = { b, c ->
                                    viewModel.playChapterAudio(b, c)
                                    navController.navigate(AppRoutes.AUDIO)
                                },
                                onToggleFavorite = viewModel::toggleFavorite,
                                onToggleVerseBookmark = { verse ->
                                    viewModel.toggleBookmark(verse.bookNumber, verse.chapter, verse.verse)
                                },
                                onSetHighlight = viewModel::setHighlight,
                                onCopyVerse = ::copyVerse,
                                onShareVerse = ::shareVerse
                            )
                        }

                        composable(AppRoutes.SEARCH) {
                            SearchScreen(
                                language = settings.language,
                                query = searchQuery,
                                resultsState = searchResults,
                                favorites = favorites,
                                onQueryChange = viewModel::updateSearchQuery,
                                onSwitchLanguage = viewModel::switchLanguage,
                                onOpenVerse = ::openBibleChapter,
                                onToggleFavorite = viewModel::toggleFavorite,
                                onCopyVerse = ::copyVerse
                            )
                        }

                        composable(AppRoutes.FAVORITES) {
                            FavoritesScreen(
                                language = settings.language,
                                favorites = favorites,
                                bookmarks = bookmarks,
                                history = history,
                                favoriteStories = favoriteStories,
                                onOpenChapter = ::openBibleChapter,
                                onRemoveFavorite = { fav ->
                                    viewModel.toggleFavorite(
                                        BibleVerse(
                                            bookNumber = fav.bookNumber,
                                            chapter = fav.chapter,
                                            verse = fav.verse,
                                            text = fav.verseText,
                                            language = BibleLanguage.fromCode(fav.languageCode)
                                        )
                                    )
                                },
                                onDeleteBookmark = viewModel::deleteBookmark,
                                onClearHistory = viewModel::clearHistory,
                                onCopyText = ::copyTextToClipboard,
                                onBrowseBible = { navigateToTab(AppRoutes.BIBLE) },
                                onOpenStory = { storyId ->
                                    navController.navigate(AppRoutes.jesusStoryRoute(storyId))
                                },
                                onRemoveFavoriteStory = viewModel::toggleFavoriteStory,
                                onExploreJesusStories = {
                                    navController.navigate(AppRoutes.jesusChristRoute(1))
                                }
                            )
                        }

                        composable(AppRoutes.SETTINGS) {
                            SettingsScreen(
                                settings = settings,
                                currentUser = currentUser,
                                onSwitchLanguage = viewModel::switchLanguage,
                                onFontSizeChange = viewModel::setFontSize,
                                onThemeModeChange = viewModel::setThemeMode,
                                onAuthSuccess = {
                                    uiScope.launch { snackbarHostState.showSnackbar("Signed in & Cloud Sync enabled") }
                                },
                                onSignedOut = {
                                    onSignedOut()
                                },
                                onOpenAbout = { navController.navigate(AppRoutes.ABOUT) },
                                onOpenDownload = { navController.navigate(AppRoutes.DOWNLOAD) }
                            )
                        }

                        composable(AppRoutes.DEVOTIONAL) {
                            DevotionalScreen(
                                language = settings.language,
                                todaysDevotionalVerse = devotionalVerse,
                                onBack = { navController.popBackStack() },
                                onReadChapter = { b, c ->
                                    openBibleChapter(b, c)
                                },
                                onShareText = ::shareText
                            )
                        }

                        composable(AppRoutes.PLANS) {
                            ReadingPlansScreen(
                                language = settings.language,
                                planProgress = planProgress,
                                onBack = { navController.popBackStack() },
                                onToggleDayCompleted = viewModel::markPlanDayCompleted,
                                onReadChapter = ::openBibleChapter
                            )
                        }

                        composable(AppRoutes.AUDIO) {
                            AudioBibleScreen(
                                audioState = audioState,
                                language = settings.language,
                                onBack = { navController.popBackStack() },
                                onSelectChapter = viewModel::playChapterAudio,
                                onTogglePlayPause = viewModel::toggleAudioPlayPause,
                                onSeek = viewModel::seekAudio,
                                onSpeedChange = viewModel::setAudioSpeed,
                                onPrevChapter = viewModel::previousAudioChapter,
                                onNextChapter = viewModel::nextAudioChapter
                            )
                        }

                        composable(
                            route = AppRoutes.JESUS_CHRIST,
                            arguments = listOf(navArgument("tab") { type = NavType.IntType; defaultValue = 0 })
                        ) { entry ->
                            val initialTab = entry.arguments?.getInt("tab") ?: 0
                            JesusChristScreen(
                                language = settings.language,
                                initialTab = initialTab,
                                favoriteStories = favoriteStories,
                                loadVerseRange = viewModel::loadVerseRange,
                                onSwitchLanguage = viewModel::switchLanguage,
                                onBack = { navController.popBackStack() },
                                onOpenStory = { storyId ->
                                    navController.navigate(AppRoutes.jesusStoryRoute(storyId))
                                },
                                onToggleFavoriteStory = viewModel::toggleFavoriteStory,
                                onReadChapter = ::openBibleChapter,
                                onCopyText = ::copyTextToClipboard,
                                onShareText = ::shareText,
                                onOpenAbout = { navController.navigate(AppRoutes.ABOUT) }
                            )
                        }

                        composable(
                            route = AppRoutes.JESUS_STORY,
                            arguments = listOf(navArgument("storyId") { type = NavType.StringType })
                        ) { entry ->
                            val storyId = entry.arguments?.getString("storyId").orEmpty()
                            JesusStoryDetailScreen(
                                storyId = storyId,
                                language = settings.language,
                                favoriteStories = favoriteStories,
                                loadVerseRange = viewModel::loadVerseRange,
                                onSwitchLanguage = viewModel::switchLanguage,
                                onBack = { navController.popBackStack() },
                                onToggleFavoriteStory = viewModel::toggleFavoriteStory,
                                onReadChapter = ::openBibleChapter,
                                onShareText = ::shareText,
                                onOpenAbout = { navController.navigate(AppRoutes.ABOUT) }
                            )
                        }

                        composable(AppRoutes.ABOUT) {
                            AboutScreen(
                                language = settings.language,
                                onBack = { navController.popBackStack() },
                                onOpenDownload = { navController.navigate(AppRoutes.DOWNLOAD) }
                            )
                        }

                        composable(AppRoutes.DOWNLOAD) {
                            DownloadScreen(
                                language = settings.language,
                                githubOwner = settings.githubOwner,
                                customApkUrl = settings.customApkUrl,
                                onSaveGithubOwner = viewModel::setGithubOwner,
                                onSaveCustomApkUrl = viewModel::setCustomApkUrl,
                                onCopyText = ::copyTextToClipboard,
                                onShareText = ::shareText,
                                onBack = { navController.popBackStack() }
                            )
                        }
                    }
                }
            }
        }
    }

    if (showBookPicker) {
        BookChapterPickerSheet(
            language = settings.language,
            initialBookNumber = settings.lastBookNumber,
            onSelect = { bookNum, chap ->
                openBibleChapter(bookNum, chap)
            },
            onDismiss = { showBookPicker = false }
        )
    }
}
