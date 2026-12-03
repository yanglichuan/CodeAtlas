package com.codeatlas.app.domain.usecase

import com.codeatlas.app.domain.model.Handbook
import com.codeatlas.app.domain.model.QuizItem
import com.codeatlas.app.domain.model.TopicRef
import kotlin.random.Random

/**
 * A single multiple-choice question bound to its source topic.
 */
data class QuizQuestion(
    val ref: TopicRef,
    val item: QuizItem
)

/**
 * Builds randomized quiz rounds from the bundled content.
 */
object QuizBuilder {

    const val ROUND_SIZE = 10

    fun build(
        handbook: Handbook,
        size: Int = ROUND_SIZE,
        random: Random = Random.Default
    ): List<QuizQuestion> {
        val pool = handbook.flattened().flatMap { ref ->
            ref.topic.quiz.map { item -> QuizQuestion(ref, item) }
        }
        if (pool.isEmpty()) return emptyList()

        val shuffled = pool.shuffled(random)
        // Prefer covering distinct topics before repeating any topic.
        val distinct = shuffled.distinctBy { it.ref.topic.id }
        val ordered = (distinct + shuffled).distinct()
        return ordered.take(size.coerceIn(1, pool.size))
    }
}
