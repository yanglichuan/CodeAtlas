package com.codeatlas.app.data.progress

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.codeatlas.app.domain.model.LearningRules
import com.codeatlas.app.domain.model.ProgressState
import com.codeatlas.app.domain.model.ThemeMode
import com.codeatlas.app.domain.repository.ProgressRepository
import java.time.LocalDate
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import kotlinx.serialization.json.Json

private val Context.progressDataStore by preferencesDataStore(name = "codeatlas_progress")

/**
 * DataStore-backed progress store. Every mutation is applied atomically inside a single
 * `edit` block so concurrent writes cannot clobber each other.
 */
class DataStoreProgressRepository(
    private val context: Context
) : ProgressRepository {

    private val json = Json {
        ignoreUnknownKeys = true
        encodeDefaults = true
    }

    override val progress: Flow<ProgressState> =
        context.progressDataStore.data
            .map { preferences -> decode(preferences[KEY]) }
            .distinctUntilChanged()

    override suspend fun toggleBookmark(topicId: String) = mutate { current ->
        val next = if (current.bookmarks.contains(topicId)) {
            current.bookmarks - topicId
        } else {
            current.bookmarks + topicId
        }
        current.copy(bookmarks = next)
    }

    override suspend fun setCompleted(topicId: String, completed: Boolean) = mutate { current ->
        val next = if (completed) current.completed + topicId else current.completed - topicId
        current.copy(completed = next)
    }

    override suspend fun addXp(amount: Int) = mutate { current ->
        val today = LocalDate.now().toString()
        current.copy(
            xp = (current.xp + amount).coerceAtLeast(0),
            streak = LearningRules.streakAfter(current.lastDay, today, current.streak),
            lastDay = today
        )
    }

    override suspend fun recordQuiz(scorePercent: Int, correct: Int, total: Int) = mutate { current ->
        current.copy(
            quizBest = maxOf(current.quizBest, scorePercent.coerceIn(0, 100)),
            quizRuns = current.quizRuns + 1,
            answersCorrect = current.answersCorrect + correct,
            answersTotal = current.answersTotal + total
        )
    }

    override suspend fun recordToolRun() = mutate { current ->
        current.copy(toolRuns = current.toolRuns + 1)
    }

    override suspend fun setThemeMode(mode: ThemeMode) = mutate { current ->
        current.copy(themeMode = mode)
    }

    override suspend fun setHapticsEnabled(enabled: Boolean) = mutate { current ->
        current.copy(haptics = enabled)
    }

    override suspend fun reset() = mutate { ProgressState() }

    private suspend fun mutate(transform: (ProgressState) -> ProgressState) {
        context.progressDataStore.edit { preferences ->
            preferences[KEY] = json.encodeToString(ProgressState.serializer(), transform(decode(preferences[KEY])))
        }
    }

    private fun decode(raw: String?): ProgressState {
        if (raw.isNullOrBlank()) return ProgressState()
        return runCatching { json.decodeFromString(ProgressState.serializer(), raw) }
            .getOrDefault(ProgressState())
    }

    private companion object {
        val KEY = stringPreferencesKey("progress_json")
    }
}
