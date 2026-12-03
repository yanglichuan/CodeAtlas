package com.codeatlas.app.domain.model

import java.io.File
import kotlinx.serialization.json.Json
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Guards the bundled handbook: unique ids, valid answers and enough depth to be useful.
 */
class HandbookContentTest {

    private val handbook: Handbook by lazy {
        val candidates = listOf(
            File("src/main/assets/handbook.json"),
            File("app/src/main/assets/handbook.json")
        )
        val file = candidates.firstOrNull { it.exists() }
            ?: error("handbook.json not found from ${File(".").absolutePath}")
        Json { ignoreUnknownKeys = true }
            .decodeFromString(Handbook.serializer(), file.readText())
    }

    @Test
    fun `content covers many languages`() {
        assertTrue("expected >= 15 tracks", handbook.languages.size >= 15)
        assertTrue("expected >= 45 topics", handbook.topicCount >= 45)
    }

    @Test
    fun `track ids and topic ids are unique`() {
        val trackIds = handbook.languages.map { it.id }
        assertEquals(trackIds.size, trackIds.distinct().size)
        val topicIds = handbook.flattened().map { it.topic.id }
        assertEquals(topicIds.size, topicIds.distinct().size)
    }

    @Test
    fun `every topic has readable code and a valid quiz`() {
        handbook.flattened().forEach { ref ->
            val topic = ref.topic
            assertTrue("${topic.id} has no code", topic.code.content.isNotBlank())
            assertTrue("${topic.id} has no summary", topic.summary.isNotBlank())
            assertTrue("${topic.id} has no points", topic.points.isNotEmpty())
            assertTrue("${topic.id} has no quiz", topic.quiz.isNotEmpty())
            topic.quiz.forEach { item ->
                assertTrue("${topic.id} answer out of range", item.answer in item.options.indices)
                assertTrue("${topic.id} needs >= 2 options", item.options.size >= 2)
                assertTrue("${topic.id} missing explanation", item.explain.isNotBlank())
            }
        }
    }

    @Test
    fun `brand colors are valid hex values`() {
        handbook.languages.forEach { track ->
            assertEquals("#RRGGBB for ${track.id}", 7, track.color.length)
            assertTrue("${track.id} color must start with #", track.color.startsWith("#"))
            track.color.drop(1).forEach { char ->
                assertTrue("${track.id} has a non hex char", char.isDigit() || char.lowercaseChar() in 'a'..'f')
            }
        }
    }
}
