package com.example.ui.navigation

object AppRoutes {
    const val HOME = "home"
    const val BIBLE = "bible"
    const val SEARCH = "search"
    const val FAVORITES = "favorites"
    const val SETTINGS = "settings"
    const val DEVOTIONAL = "devotional"
    const val PLANS = "plans"
    const val AUDIO = "audio"
    const val JESUS_CHRIST = "jesus_christ?tab={tab}"
    const val JESUS_STORY = "jesus_story/{storyId}"
    const val ABOUT = "about"
    const val DOWNLOAD = "download"

    fun jesusChristRoute(tab: Int = 0): String = "jesus_christ?tab=$tab"
    fun jesusStoryRoute(storyId: String): String = "jesus_story/$storyId"
}
