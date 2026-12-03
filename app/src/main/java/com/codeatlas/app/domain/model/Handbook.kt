package com.codeatlas.app.domain.model

import kotlinx.serialization.Serializable

/**
 * Root document of the offline handbook shipped in `assets/handbook.json`.
 */
@Serializable
data class Handbook(
    val version: Int = 1,
    val languages: List<LanguageTrack> = emptyList()
) {
    val topicCount: Int get() = languages.sumOf { it.topics.size }

    fun findLanguage(languageId: String): LanguageTrack? =
        languages.firstOrNull { it.id == languageId }

    fun findTopic(topicId: String): TopicRef? {
        languages.forEach { language ->
            language.topics.firstOrNull { it.id == topicId }?.let { topic ->
                return TopicRef(language, topic)
            }
        }
        return null
    }

    /** Flattened `(language, topic)` pairs in declaration order. */
    fun flattened(): List<TopicRef> =
        languages.flatMap { language -> language.topics.map { TopicRef(language, it) } }
}

/**
 * A language (or engineering) track grouping related [Topic]s.
 */
@Serializable
data class LanguageTrack(
    val id: String,
    val name: String,
    val badge: String,
    val color: String,
    val tagline: String,
    val group: String = "语言",
    val intro: String = "",
    val topics: List<Topic> = emptyList()
)

/**
 * A single handbook lesson with prose, code and a self-check quiz.
 */
@Serializable
data class Topic(
    val id: String,
    val title: String,
    val level: String = "基础",
    val minutes: Int = 8,
    val summary: String = "",
    val points: List<String> = emptyList(),
    val code: CodeSample = CodeSample(),
    val quiz: List<QuizItem> = emptyList()
)

@Serializable
data class CodeSample(
    val lang: String = "",
    val content: String = ""
)

@Serializable
data class QuizItem(
    val q: String,
    val options: List<String> = emptyList(),
    val answer: Int = 0,
    val explain: String = ""
)

/**
 * Pairing of a topic with its owning track, used across UI and quiz layers.
 */
data class TopicRef(
    val language: LanguageTrack,
    val topic: Topic
)
