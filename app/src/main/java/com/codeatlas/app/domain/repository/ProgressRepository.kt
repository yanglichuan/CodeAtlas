package com.codeatlas.app.domain.repository

import com.codeatlas.app.domain.model.ProgressState
import com.codeatlas.app.domain.model.ThemeMode
import kotlinx.coroutines.flow.Flow

/**
 * Single source of truth for everything the learner accumulates.
 */
interface ProgressRepository {

    val progress: Flow<ProgressState>

    suspend fun toggleBookmark(topicId: String)

    suspend fun setCompleted(topicId: String, completed: Boolean)

    /** Grants XP and rolls the daily streak forward. */
    suspend fun addXp(amount: Int)

    suspend fun recordQuiz(scorePercent: Int, correct: Int, total: Int)

    suspend fun recordToolRun()

    suspend fun setThemeMode(mode: ThemeMode)

    suspend fun setHapticsEnabled(enabled: Boolean)

    suspend fun reset()
}
