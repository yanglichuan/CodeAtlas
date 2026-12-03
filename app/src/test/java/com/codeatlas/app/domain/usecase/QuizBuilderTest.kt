package com.codeatlas.app.domain.usecase

import com.codeatlas.app.domain.model.CodeSample
import com.codeatlas.app.domain.model.Handbook
import com.codeatlas.app.domain.model.LanguageTrack
import com.codeatlas.app.domain.model.QuizItem
import com.codeatlas.app.domain.model.Topic
import kotlin.random.Random
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class QuizBuilderTest {

    private fun topic(id: String, questions: Int): Topic = Topic(
        id = id,
        title = "topic $id",
        summary = "summary",
        code = CodeSample("kotlin", "println(1)"),
        quiz = (1..questions).map { index ->
            QuizItem(
                q = "q$id-$index",
                options = listOf("a", "b", "c", "d"),
                answer = 1,
                explain = "because"
            )
        }
    )

    private val handbook = Handbook(
        languages = listOf(
            LanguageTrack(
                id = "kotlin",
                name = "Kotlin",
                badge = "KT",
                color = "#A97BFF",
                tagline = "tag",
                topics = listOf(topic("k1", 1), topic("k2", 1), topic("k3", 1))
            ),
            LanguageTrack(
                id = "go",
                name = "Go",
                badge = "GO",
                color = "#00ADD8",
                tagline = "tag",
                topics = listOf(topic("g1", 2))
            )
        )
    )

    @Test
    fun `build returns the requested number of questions`() {
        val quiz = QuizBuilder.build(handbook, size = 3, random = Random(7))
        assertEquals(3, quiz.size)
    }

    @Test
    fun `build prefers distinct topics before repeating`() {
        val quiz = QuizBuilder.build(handbook, size = 4, random = Random(1))
        val distinctTopics = quiz.map { it.ref.topic.id }.distinct().size
        assertEquals(4, distinctTopics)
    }

    @Test
    fun `build never exceeds the pool size`() {
        val quiz = QuizBuilder.build(handbook, size = 99, random = Random(2))
        assertEquals(5, quiz.size)
    }

    @Test
    fun `every question points at a valid answer`() {
        QuizBuilder.build(handbook, size = 5, random = Random(3)).forEach { question ->
            assertTrue(question.item.answer in question.item.options.indices)
            assertTrue(question.ref.topic.id.isNotEmpty())
        }
    }

    @Test
    fun `empty content produces an empty quiz`() {
        assertTrue(QuizBuilder.build(Handbook(), size = 10).isEmpty())
    }
}
