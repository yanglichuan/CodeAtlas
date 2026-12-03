package com.codeatlas.app.ui.screens.handbook

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.codeatlas.app.domain.model.Handbook
import com.codeatlas.app.domain.model.LanguageTrack
import com.codeatlas.app.domain.model.LearningRules
import com.codeatlas.app.domain.model.ProgressState
import com.codeatlas.app.domain.model.TopicRef
import com.codeatlas.app.domain.repository.HandbookRepository
import com.codeatlas.app.domain.repository.ProgressRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

enum class HandbookFilter(val label: String) {
    ALL("全部"),
    LANGUAGE("语言"),
    ENGINEERING("工程"),
    DONE("已完成")
}

data class TrackUi(
    val track: LanguageTrack,
    val completed: Int
) {
    val total: Int get() = track.topics.size
    val fraction: Float get() = if (total == 0) 0f else completed.toFloat() / total
    val isDone: Boolean get() = total > 0 && completed == total
}

data class HandbookUiState(
    val loading: Boolean = true,
    val error: String? = null,
    val query: String = "",
    val filter: HandbookFilter = HandbookFilter.ALL,
    val tracks: List<TrackUi> = emptyList(),
    val results: List<TopicRef> = emptyList(),
    val totalTopics: Int = 0,
    val completedTopics: Int = 0
)

class HandbookViewModel(
    private val handbookRepository: HandbookRepository,
    private val progressRepository: ProgressRepository
) : ViewModel() {

    private val content = MutableStateFlow<Handbook?>(null)
    private val query = MutableStateFlow("")
    private val filter = MutableStateFlow(HandbookFilter.ALL)
    private val failure = MutableStateFlow<String?>(null)

    val uiState: StateFlow<HandbookUiState> = combine(
        content,
        progressRepository.progress,
        query,
        filter,
        failure
    ) { handbook, progress, currentQuery, currentFilter, error ->
        if (handbook == null) {
            HandbookUiState(
                loading = error == null,
                error = error,
                query = currentQuery,
                filter = currentFilter
            )
        } else {
            build(handbook, progress, currentQuery, currentFilter, error)
        }
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = HandbookUiState()
    )

    init {
        viewModelScope.launch {
            runCatching { handbookRepository.load() }
                .onSuccess { content.value = it }
                .onFailure { failure.value = it.message ?: "无法读取手册" }
        }
    }

    fun retry() {
        viewModelScope.launch {
            failure.value = null
            runCatching { handbookRepository.load() }
                .onSuccess { content.value = it }
                .onFailure { failure.value = it.message ?: "无法读取手册" }
        }
    }

    fun updateQuery(value: String) {
        query.value = value
    }

    fun updateFilter(value: HandbookFilter) {
        filter.value = value
    }

    private fun build(
        handbook: Handbook,
        progress: ProgressState,
        currentQuery: String,
        currentFilter: HandbookFilter,
        error: String?
    ): HandbookUiState {
        val flat = handbook.flattened()
        val tracks = handbook.languages.map { track ->
            TrackUi(track = track, completed = track.topics.count { it.id in progress.completed })
        }
        val filteredTracks = when (currentFilter) {
            HandbookFilter.ALL -> tracks
            HandbookFilter.LANGUAGE -> tracks.filter { it.track.group == "语言" }
            HandbookFilter.ENGINEERING -> tracks.filter { it.track.group != "语言" }
            HandbookFilter.DONE -> tracks.filter { it.isDone }
        }
        val keyword = currentQuery.trim()
        val results = if (keyword.isEmpty()) {
            emptyList()
        } else {
            flat.filter { ref ->
                ref.topic.title.contains(keyword, ignoreCase = true) ||
                    ref.topic.summary.contains(keyword, ignoreCase = true) ||
                    ref.language.name.contains(keyword, ignoreCase = true) ||
                    ref.topic.points.any { it.contains(keyword, ignoreCase = true) }
            }
        }
        return HandbookUiState(
            loading = false,
            error = error,
            query = currentQuery,
            filter = currentFilter,
            tracks = filteredTracks,
            results = results,
            totalTopics = flat.size,
            completedTopics = progress.completed.size
        )
    }
}

data class LanguageDetailUiState(
    val loading: Boolean = true,
    val error: String? = null,
    val track: LanguageTrack? = null,
    val completed: Set<String> = emptySet(),
    val bookmarks: Set<String> = emptySet()
) {
    val completedCount: Int get() = track?.topics?.count { it.id in completed } ?: 0
    val total: Int get() = track?.topics?.size ?: 0
    val fraction: Float get() = if (total == 0) 0f else completedCount.toFloat() / total
}

class LanguageDetailViewModel(
    private val languageId: String,
    private val handbookRepository: HandbookRepository,
    private val progressRepository: ProgressRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(LanguageDetailUiState())
    val uiState: StateFlow<LanguageDetailUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            val handbook = runCatching { handbookRepository.load() }.getOrElse { throwable ->
                _uiState.update {
                    it.copy(loading = false, error = throwable.message ?: "无法读取语言信息")
                }
                return@launch
            }
            val track = handbook.findLanguage(languageId)
            if (track == null) {
                _uiState.update { it.copy(loading = false, error = "未找到该语言") }
                return@launch
            }
            _uiState.update { it.copy(loading = false, track = track) }
            progressRepository.progress.collect { progress ->
                _uiState.update {
                    it.copy(completed = progress.completed, bookmarks = progress.bookmarks)
                }
            }
        }
    }
}

data class TopicDetailUiState(
    val loading: Boolean = true,
    val error: String? = null,
    val ref: TopicRef? = null,
    val completed: Boolean = false,
    val bookmarked: Boolean = false,
    val selectedOption: Int = -1,
    val revealed: Boolean = false,
    val correct: Boolean = false,
    val xpGranted: Boolean = false
)

class TopicDetailViewModel(
    private val topicId: String,
    private val handbookRepository: HandbookRepository,
    private val progressRepository: ProgressRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(TopicDetailUiState())
    val uiState: StateFlow<TopicDetailUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            val handbook = runCatching { handbookRepository.load() }.getOrElse { throwable ->
                _uiState.update { it.copy(loading = false, error = throwable.message ?: "无法读取主题") }
                return@launch
            }
            val ref = handbook.findTopic(topicId)
            if (ref == null) {
                _uiState.update { it.copy(loading = false, error = "主题不存在") }
                return@launch
            }
            _uiState.update { it.copy(loading = false, ref = ref) }
            progressRepository.progress.collect { progress ->
                _uiState.update {
                    it.copy(
                        completed = topicId in progress.completed,
                        bookmarked = topicId in progress.bookmarks
                    )
                }
            }
        }
    }

    fun toggleBookmark() {
        viewModelScope.launch { progressRepository.toggleBookmark(topicId) }
    }

    fun toggleCompleted() {
        val target = !_uiState.value.completed
        viewModelScope.launch {
            progressRepository.setCompleted(topicId, target)
            if (target) progressRepository.addXp(LearningRules.TOPIC_XP)
        }
    }

    fun answer(optionIndex: Int) {
        val state = _uiState.value
        if (state.revealed) return
        val item = state.ref?.topic?.quiz?.firstOrNull() ?: return
        val isCorrect = optionIndex == item.answer
        _uiState.update {
            it.copy(
                selectedOption = optionIndex,
                revealed = true,
                correct = isCorrect,
                xpGranted = isCorrect
            )
        }
        if (isCorrect) {
            viewModelScope.launch { progressRepository.addXp(LearningRules.CORRECT_XP) }
        }
    }

    fun retryQuiz() {
        _uiState.update {
            it.copy(selectedOption = -1, revealed = false, correct = false, xpGranted = false)
        }
    }
}
