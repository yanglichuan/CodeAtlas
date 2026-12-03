package com.codeatlas.app.ui.screens.profile

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.codeatlas.app.domain.model.Achievement
import com.codeatlas.app.domain.model.Achievements
import com.codeatlas.app.domain.model.Handbook
import com.codeatlas.app.domain.model.LearningRules
import com.codeatlas.app.domain.model.LearningSnapshot
import com.codeatlas.app.domain.model.ProgressState
import com.codeatlas.app.domain.model.ThemeMode
import com.codeatlas.app.domain.model.TopicRef
import com.codeatlas.app.domain.repository.HandbookRepository
import com.codeatlas.app.domain.repository.ProgressRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class AchievementUi(
    val achievement: Achievement,
    val unlocked: Boolean,
    val progressText: String
)

data class ProfileUiState(
    val loading: Boolean = true,
    val error: String? = null,
    val xp: Int = 0,
    val level: Int = 1,
    val rank: String = "",
    val levelProgress: Float = 0f,
    val xpIntoLevel: Int = 0,
    val streak: Int = 0,
    val completedCount: Int = 0,
    val totalTopics: Int = 0,
    val quizBest: Int = 0,
    val quizRuns: Int = 0,
    val accuracy: Int = 0,
    val toolRuns: Int = 0,
    val achievements: List<AchievementUi> = emptyList(),
    val unlockedAchievements: Int = 0,
    val bookmarkedTopics: List<TopicRef> = emptyList(),
    val themeMode: ThemeMode = ThemeMode.DARK,
    val haptics: Boolean = true
)

class ProfileViewModel(
    private val handbookRepository: HandbookRepository,
    private val progressRepository: ProgressRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(ProfileUiState())
    val uiState: StateFlow<ProfileUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            val handbook = runCatching { handbookRepository.load() }.getOrElse { throwable ->
                _uiState.value = ProfileUiState(loading = false, error = throwable.message ?: "无法读取手册")
                return@launch
            }
            progressRepository.progress.collect { progress ->
                _uiState.value = build(handbook, progress)
            }
        }
    }

    fun setThemeMode(mode: ThemeMode) {
        viewModelScope.launch { progressRepository.setThemeMode(mode) }
    }

    fun setHaptics(enabled: Boolean) {
        viewModelScope.launch { progressRepository.setHapticsEnabled(enabled) }
    }

    fun resetProgress() {
        viewModelScope.launch { progressRepository.reset() }
    }

    private fun build(handbook: Handbook, progress: ProgressState): ProfileUiState {
        val flat = handbook.flattened()
        val touched = handbook.languages.count { track ->
            track.topics.any { it.id in progress.completed }
        }
        val snapshot = LearningSnapshot(
            totalTopics = flat.size,
            completedCount = progress.completed.size,
            languagesTouched = touched
        )
        val bookmarks = flat.filter { it.topic.id in progress.bookmarks }
        val achievements = Achievements.all.map { achievement ->
            AchievementUi(
                achievement = achievement,
                unlocked = achievement.unlocked(progress, snapshot),
                progressText = achievement.progress(progress, snapshot)
            )
        }
        return ProfileUiState(
            loading = false,
            xp = progress.xp,
            level = progress.level,
            rank = progress.rank,
            levelProgress = progress.levelProgress,
            xpIntoLevel = progress.xpIntoLevel,
            streak = progress.streak,
            completedCount = progress.completed.size,
            totalTopics = flat.size,
            quizBest = progress.quizBest,
            quizRuns = progress.quizRuns,
            accuracy = progress.accuracy,
            toolRuns = progress.toolRuns,
            achievements = achievements,
            unlockedAchievements = achievements.count { it.unlocked },
            bookmarkedTopics = bookmarks,
            themeMode = progress.themeMode,
            haptics = progress.haptics
        )
    }
}
