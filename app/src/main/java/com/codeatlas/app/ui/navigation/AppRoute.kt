package com.codeatlas.app.ui.navigation

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.MenuBook
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Terminal
import androidx.compose.ui.graphics.vector.ImageVector

/**
 * Type-safe route definitions for the single-activity navigation graph.
 */
sealed class AppRoute(val route: String) {

    data object Home : AppRoute("home")
    data object Handbook : AppRoute("handbook")
    data object Quiz : AppRoute("quiz")
    data object Tools : AppRoute("tools")
    data object Profile : AppRoute("profile")

    data object LanguageDetail : AppRoute("language/{languageId}") {
        const val ARG_LANGUAGE_ID = "languageId"
        fun of(languageId: String): String = "language/$languageId"
    }

    data object TopicDetail : AppRoute("topic/{topicId}") {
        const val ARG_TOPIC_ID = "topicId"
        fun of(topicId: String): String = "topic/$topicId"
    }
}

/**
 * Bottom navigation entries.
 */
enum class TopLevelDestination(
    val route: AppRoute,
    val label: String,
    val icon: ImageVector
) {
    HOME(AppRoute.Home, "首页", Icons.Rounded.Home),
    HANDBOOK(AppRoute.Handbook, "手册", Icons.Rounded.MenuBook),
    QUIZ(AppRoute.Quiz, "测验", Icons.Rounded.Bolt),
    TOOLS(AppRoute.Tools, "工具", Icons.Rounded.Terminal),
    PROFILE(AppRoute.Profile, "我的", Icons.Rounded.Person)
}
