package com.codeatlas.app.ui.screens.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.codeatlas.app.domain.model.Handbook
import com.codeatlas.app.domain.model.LanguageTrack
import com.codeatlas.app.domain.model.ProgressState
import com.codeatlas.app.domain.model.TopicRef
import com.codeatlas.app.domain.repository.HandbookRepository
import com.codeatlas.app.domain.repository.ProgressRepository
import java.time.LocalDate
import kotlin.random.Random
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

/**
 * A language card on the dashboard.
 */
data class LanguageProgressUi(
    val track: LanguageTrack,
    val completed: Int
) {
    val total: Int get() = track.topics.size
    val fraction: Float get() = if (total == 0) 0f else completed.toFloat() / total
}

data class HomeUiState(
    val loading: Boolean = true,
    val error: String? = null,
    val xp: Int = 0,
    val level: Int = 1,
    val rank: String = "",
    val levelProgress: Float = 0f,
    val xpIntoLevel: Int = 0,
    val xpPerLevel: Int = 150,
    val streak: Int = 0,
    val completedCount: Int = 0,
    val totalTopics: Int = 0,
    val completionPercent: Int = 0,
    val quizBest: Int = 0,
    val bookmarks: Int = 0,
    val daily: TopicRef? = null,
    val nextUp: TopicRef? = null,
    val languages: List<LanguageProgressUi> = emptyList(),
    val totalLanguages: Int = 0
)

class HomeViewModel(
    private val handbookRepository: HandbookRepository,
    private val progressRepository: ProgressRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(HomeUiState())
    val uiState: StateFlow<HomeUiState> = _uiState.asStateFlow()

    private var handbook: Handbook? = null

    init {
        load()
    }

    fun load() {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(loading = true, error = null)
            val content = runCatching { handbookRepository.load() }.getOrElse { throwable ->
                _uiState.value = HomeUiState(
                    loading = false,
                    error = throwable.message ?: "无法读取手册内容"
                )
                return@launch
            }
            handbook = content
            progressRepository.progress.collect { progress ->
                _uiState.value = buildState(content, progress)
            }
        }
    }

    fun randomTopicId(): String? {
        val flat = handbook?.flattened() ?: return null
        if (flat.isEmpty()) return null
        return flat[Random.nextInt(flat.size)].topic.id
    }

    private fun buildState(content: Handbook, progress: ProgressState): HomeUiState {
        val flat = content.flattened()
        val nextUp = flat.firstOrNull { it.topic.id !in progress.completed } ?: flat.firstOrNull()
        val dailyIndex = if (flat.isEmpty()) 0 else (LocalDate.now().toEpochDay() % flat.size).toInt()
        val languages = content.languages.map { track ->
            LanguageProgressUi(
                track = track,
                completed = track.topics.count { it.id in progress.completed }
            )
        }
        return HomeUiState(
            loading = false,
            error = null,
            xp = progress.xp,
            level = progress.level,
            rank = progress.rank,
            levelProgress = progress.levelProgress,
            xpIntoLevel = progress.xpIntoLevel,
            streak = progress.streak,
            completedCount = progress.completed.size,
            totalTopics = flat.size,
            completionPercent = com.codeatlas.app.domain.model.LearningRules.percent(
                progress.completed.size,
                flat.size
            ),
            quizBest = progress.quizBest,
            bookmarks = progress.bookmarks.size,
            daily = flat.getOrNull(dailyIndex),
            nextUp = nextUp,
            languages = languages,
            totalLanguages = content.languages.size
        )
    }
}
