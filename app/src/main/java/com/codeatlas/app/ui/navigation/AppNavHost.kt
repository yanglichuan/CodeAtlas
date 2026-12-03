package com.codeatlas.app.ui.navigation

import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.codeatlas.app.core.common.appViewModelFactory
import com.codeatlas.app.core.di.AppContainer
import com.codeatlas.app.ui.components.AppBottomBar
import com.codeatlas.app.ui.screens.handbook.HandbookScreen
import com.codeatlas.app.ui.screens.handbook.HandbookViewModel
import com.codeatlas.app.ui.screens.handbook.LanguageDetailScreen
import com.codeatlas.app.ui.screens.handbook.LanguageDetailViewModel
import com.codeatlas.app.ui.screens.handbook.TopicDetailScreen
import com.codeatlas.app.ui.screens.handbook.TopicDetailViewModel
import com.codeatlas.app.ui.screens.home.HomeScreen
import com.codeatlas.app.ui.screens.home.HomeViewModel
import com.codeatlas.app.ui.screens.profile.ProfileScreen
import com.codeatlas.app.ui.screens.profile.ProfileViewModel
import com.codeatlas.app.ui.screens.quiz.QuizScreen
import com.codeatlas.app.ui.screens.quiz.QuizViewModel
import com.codeatlas.app.ui.screens.tools.ToolsScreen
import com.codeatlas.app.ui.screens.tools.ToolsViewModel
import com.codeatlas.app.ui.theme.LocalAppColors

/**
 * Root navigation container wiring the bottom tabs plus detail destinations.
 */
@Composable
fun AppNavHost(
    appContainer: AppContainer,
    navController: NavHostController = rememberNavController()
) {
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route
    val isTopLevelRoute = TopLevelDestination.entries.any { destination ->
        destination.route.route == currentRoute
    }
    val colors = LocalAppColors.current

    Scaffold(
        containerColor = colors.canvasBackground,
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        bottomBar = {
            if (isTopLevelRoute) {
                AppBottomBar(
                    currentRoute = currentRoute,
                    onNavigate = { destination ->
                        navController.navigate(destination.route.route) {
                            popUpTo(navController.graph.findStartDestination().id) { saveState = true }
                            launchSingleTop = true
                            restoreState = true
                        }
                    }
                )
            }
        }
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = AppRoute.Home.route,
            modifier = Modifier.padding(innerPadding),
            enterTransition = {
                fadeIn(tween(220)) + slideInHorizontally(tween(220)) { full -> full / 14 }
            },
            exitTransition = { fadeOut(tween(150)) },
            popEnterTransition = {
                fadeIn(tween(220)) + slideInHorizontally(tween(220)) { full -> -full / 14 }
            },
            popExitTransition = { fadeOut(tween(150)) }
        ) {
            composable(AppRoute.Home.route) {
                val homeViewModel: HomeViewModel = viewModel(
                    factory = appViewModelFactory {
                        HomeViewModel(
                            appContainer.handbookRepository,
                            appContainer.progressRepository
                        )
                    }
                )
                HomeScreen(
                    viewModel = homeViewModel,
                    onOpenTopic = { topicId -> navController.navigate(AppRoute.TopicDetail.of(topicId)) },
                    onOpenLanguage = { languageId -> navController.navigate(AppRoute.LanguageDetail.of(languageId)) },
                    onOpenHandbook = { navController.navigate(AppRoute.Handbook.route) },
                    onStartQuiz = { navController.navigate(AppRoute.Quiz.route) }
                )
            }

            composable(AppRoute.Handbook.route) {
                val handbookViewModel: HandbookViewModel = viewModel(
                    factory = appViewModelFactory {
                        HandbookViewModel(
                            appContainer.handbookRepository,
                            appContainer.progressRepository
                        )
                    }
                )
                HandbookScreen(
                    viewModel = handbookViewModel,
                    onOpenLanguage = { languageId -> navController.navigate(AppRoute.LanguageDetail.of(languageId)) },
                    onOpenTopic = { topicId -> navController.navigate(AppRoute.TopicDetail.of(topicId)) }
                )
            }

            composable(AppRoute.Quiz.route) {
                val quizViewModel: QuizViewModel = viewModel(
                    factory = appViewModelFactory {
                        QuizViewModel(
                            appContainer.handbookRepository,
                            appContainer.progressRepository
                        )
                    }
                )
                QuizScreen(
                    viewModel = quizViewModel,
                    onGoHome = { navController.navigate(AppRoute.Home.route) }
                )
            }

            composable(AppRoute.Tools.route) {
                val toolsViewModel: ToolsViewModel = viewModel(
                    factory = appViewModelFactory {
                        ToolsViewModel(appContainer.progressRepository)
                    }
                )
                ToolsScreen(viewModel = toolsViewModel)
            }

            composable(AppRoute.Profile.route) {
                val profileViewModel: ProfileViewModel = viewModel(
                    factory = appViewModelFactory {
                        ProfileViewModel(
                            appContainer.handbookRepository,
                            appContainer.progressRepository
                        )
                    }
                )
                ProfileScreen(
                    viewModel = profileViewModel,
                    onOpenTopic = { topicId -> navController.navigate(AppRoute.TopicDetail.of(topicId)) }
                )
            }

            composable(
                route = AppRoute.LanguageDetail.route,
                arguments = listOf(navArgument(AppRoute.LanguageDetail.ARG_LANGUAGE_ID) { type = NavType.StringType })
            ) { entry ->
                val languageId = entry.arguments?.getString(AppRoute.LanguageDetail.ARG_LANGUAGE_ID).orEmpty()
                val detailViewModel: LanguageDetailViewModel = viewModel(
                    factory = appViewModelFactory {
                        LanguageDetailViewModel(
                            languageId = languageId,
                            handbookRepository = appContainer.handbookRepository,
                            progressRepository = appContainer.progressRepository
                        )
                    }
                )
                LanguageDetailScreen(
                    viewModel = detailViewModel,
                    onBack = { navController.popBackStack() },
                    onOpenTopic = { topicId -> navController.navigate(AppRoute.TopicDetail.of(topicId)) }
                )
            }

            composable(
                route = AppRoute.TopicDetail.route,
                arguments = listOf(navArgument(AppRoute.TopicDetail.ARG_TOPIC_ID) { type = NavType.StringType })
            ) { entry ->
                val topicId = entry.arguments?.getString(AppRoute.TopicDetail.ARG_TOPIC_ID).orEmpty()
                val topicViewModel: TopicDetailViewModel = viewModel(
                    factory = appViewModelFactory {
                        TopicDetailViewModel(
                            topicId = topicId,
                            handbookRepository = appContainer.handbookRepository,
                            progressRepository = appContainer.progressRepository
                        )
                    }
                )
                TopicDetailScreen(
                    viewModel = topicViewModel,
                    onBack = { navController.popBackStack() }
                )
            }
        }
    }
}
