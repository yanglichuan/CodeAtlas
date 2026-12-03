package com.codeatlas.app.ui.screens.quiz

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.codeatlas.app.domain.model.Handbook
import com.codeatlas.app.domain.model.LearningRules
import com.codeatlas.app.domain.repository.HandbookRepository
import com.codeatlas.app.domain.repository.ProgressRepository
import com.codeatlas.app.domain.usecase.QuizBuilder
import com.codeatlas.app.domain.usecase.QuizQuestion
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

enum class QuizPhase { IDLE, RUNNING, FINISHED }

data class QuizUiState(
    val phase: QuizPhase = QuizPhase.IDLE,
    val loading: Boolean = true,
    val questions: List<QuizQuestion> = emptyList(),
    val index: Int = 0,
    val selected: Int = -1,
    val revealed: Boolean = false,
    val correctCount: Int = 0,
    val combo: Int = 0,
    val bestCombo: Int = 0,
    val xpEarned: Int = 0,
    val bestScore: Int = 0,
    val poolSize: Int = 0,
    val finishedSaved: Boolean = false
) {
    val current: QuizQuestion? get() = questions.getOrNull(index)
    val total: Int get() = questions.size
    val scorePercent: Int get() = LearningRules.percent(correctCount, total)
    val progress: Float get() = if (total == 0) 0f else (index + if (revealed) 1 else 0) / total.toFloat()
}

class QuizViewModel(
    private val handbookRepository: HandbookRepository,
    private val progressRepository: ProgressRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(QuizUiState())
    val uiState: StateFlow<QuizUiState> = _uiState.asStateFlow()

    private var handbook: Handbook? = null

    init {
        viewModelScope.launch {
            val content = runCatching { handbookRepository.load() }.getOrNull()
            handbook = content
            val pool = content?.flattened()?.sumOf { it.topic.quiz.size } ?: 0
            _uiState.update { it.copy(loading = false, poolSize = pool) }
        }
        viewModelScope.launch {
            progressRepository.progress.collect { progress ->
                _uiState.update { it.copy(bestScore = progress.quizBest) }
            }
        }
    }

    fun start() {
        val content = handbook ?: return
        val questions = QuizBuilder.build(content)
        if (questions.isEmpty()) return
        _uiState.update {
            it.copy(
                phase = QuizPhase.RUNNING,
                questions = questions,
                index = 0,
                selected = -1,
                revealed = false,
                correctCount = 0,
                combo = 0,
                bestCombo = 0,
                xpEarned = 0,
                finishedSaved = false
            )
        }
    }

    fun select(optionIndex: Int) {
        val state = _uiState.value
        if (state.phase != QuizPhase.RUNNING || state.revealed) return
        val question = state.current ?: return
        val isCorrect = optionIndex == question.item.answer
        _uiState.update {
            it.copy(
                selected = optionIndex,
                revealed = true,
                correctCount = if (isCorrect) it.correctCount + 1 else it.correctCount,
                combo = if (isCorrect) it.combo + 1 else 0,
                bestCombo = if (isCorrect) maxOf(it.bestCombo, it.combo + 1) else it.bestCombo,
                xpEarned = if (isCorrect) it.xpEarned + LearningRules.CORRECT_XP else it.xpEarned
            )
        }
    }

    fun next() {
        val state = _uiState.value
        if (!state.revealed) return
        if (state.index + 1 >= state.total) {
            finish(state)
        } else {
            _uiState.update { it.copy(index = it.index + 1, selected = -1, revealed = false) }
        }
    }

    private fun finish(state: QuizUiState) {
        if (state.finishedSaved) return
        _uiState.update { it.copy(phase = QuizPhase.FINISHED, finishedSaved = true) }
        viewModelScope.launch {
            progressRepository.recordQuiz(
                scorePercent = LearningRules.quizScorePercent(state.correctCount, state.total),
                correct = state.correctCount,
                total = state.total
            )
            if (state.xpEarned > 0) progressRepository.addXp(state.xpEarned)
        }
    }

    fun reset() {
        _uiState.update {
            it.copy(
                phase = QuizPhase.IDLE,
                questions = emptyList(),
                index = 0,
                selected = -1,
                revealed = false,
                correctCount = 0,
                combo = 0,
                bestCombo = 0,
                xpEarned = 0,
                finishedSaved = false
            )
        }
    }
}
