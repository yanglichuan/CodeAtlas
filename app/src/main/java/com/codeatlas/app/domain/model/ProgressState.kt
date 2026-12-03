package com.codeatlas.app.domain.model

import kotlinx.serialization.Serializable

/**
 * Persisted learning progress. Serialized as a single JSON blob in DataStore.
 */
@Serializable
data class ProgressState(
    val completed: Set<String> = emptySet(),
    val bookmarks: Set<String> = emptySet(),
    val xp: Int = 0,
    val streak: Int = 0,
    val lastDay: String = "",
    val quizBest: Int = 0,
    val quizRuns: Int = 0,
    val answersCorrect: Int = 0,
    val answersTotal: Int = 0,
    val toolRuns: Int = 0,
    val themeMode: ThemeMode = ThemeMode.DARK,
    val haptics: Boolean = true
) {
    val level: Int get() = LearningRules.levelForXp(xp)
    val rank: String get() = LearningRules.rankForLevel(level)
    val xpIntoLevel: Int get() = LearningRules.xpIntoLevel(xp)
    val levelProgress: Float get() = LearningRules.levelProgress(xp)
    val accuracy: Int get() = LearningRules.percent(answersCorrect, answersTotal)
}

/**
 * Pure, unit-testable rules shared by ViewModels and UI.
 */
object LearningRules {

    const val XP_PER_LEVEL = 150
    const val TOPIC_XP = 20
    const val CORRECT_XP = 10

    private val RANKS = listOf(
        "见习码农",
        "初级工程师",
        "中级工程师",
        "高级工程师",
        "架构学徒",
        "系统架构师",
        "技术专家",
        "全栈宗师"
    )

    fun levelForXp(xp: Int): Int = 1 + xp.coerceAtLeast(0) / XP_PER_LEVEL

    fun rankForLevel(level: Int): String = RANKS[(level - 1).coerceIn(0, RANKS.lastIndex)]

    fun xpIntoLevel(xp: Int): Int = xp.coerceAtLeast(0) % XP_PER_LEVEL

    fun levelProgress(xp: Int): Float = xpIntoLevel(xp) / XP_PER_LEVEL.toFloat()

    fun percent(part: Int, total: Int): Int =
        if (total <= 0) 0 else (part.coerceIn(0, total) * 100) / total

    /**
     * Computes the next streak value: same day keeps the streak, consecutive day increments,
     * any gap resets to 1.
     */
    fun streakAfter(lastDay: String, today: String, current: Int): Int {
        if (lastDay == today) return current.coerceAtLeast(1)
        val last = runCatching { java.time.LocalDate.parse(lastDay) }.getOrNull()
        val now = runCatching { java.time.LocalDate.parse(today) }.getOrNull()
        if (last == null || now == null) return 1
        return if (last.plusDays(1) == now) current.coerceAtLeast(0) + 1 else 1
    }

    fun quizScorePercent(correct: Int, total: Int): Int = percent(correct, total)

    fun minutesLabel(minutes: Int): String = if (minutes < 60) "${minutes}min" else "${minutes / 60}h"
}

/**
 * Aggregated content counters used to evaluate achievements.
 */
data class LearningSnapshot(
    val totalTopics: Int = 0,
    val completedCount: Int = 0,
    val languagesTouched: Int = 0
) {
    val completionPercent: Int get() = LearningRules.percent(completedCount, totalTopics)
}

enum class AchievementIcon { SPARK, STACK, MAP, FIRE, CALENDAR, TARGET, CROWN, BOOKMARK, WRENCH, GLOBE, BOLT }

/**
 * A badge definition; [unlocked] is evaluated against current progress.
 */
data class Achievement(
    val id: String,
    val title: String,
    val desc: String,
    val icon: AchievementIcon,
    val unlocked: (ProgressState, LearningSnapshot) -> Boolean,
    val progress: (ProgressState, LearningSnapshot) -> String
)

object Achievements {

    val all: List<Achievement> = listOf(
        Achievement(
            id = "first-step",
            title = "破冰者",
            desc = "完成第一个主题",
            icon = AchievementIcon.SPARK,
            unlocked = { _, s -> s.completedCount >= 1 },
            progress = { _, s -> "${s.completedCount.coerceAtMost(1)}/1" }
        ),
        Achievement(
            id = "ten-topics",
            title = "十步成诗",
            desc = "累计完成 10 个主题",
            icon = AchievementIcon.STACK,
            unlocked = { _, s -> s.completedCount >= 10 },
            progress = { _, s -> "${s.completedCount.coerceAtMost(10)}/10" }
        ),
        Achievement(
            id = "half-way",
            title = "半程旅人",
            desc = "完成手册的一半",
            icon = AchievementIcon.MAP,
            unlocked = { _, s -> s.totalTopics > 0 && s.completedCount * 2 >= s.totalTopics },
            progress = { _, s -> "${s.completionPercent}%" }
        ),
        Achievement(
            id = "atlas",
            title = "图谱全开",
            desc = "完成全部主题",
            icon = AchievementIcon.CROWN,
            unlocked = { _, s -> s.totalTopics > 0 && s.completedCount >= s.totalTopics },
            progress = { _, s -> "${s.completedCount}/${s.totalTopics}" }
        ),
        Achievement(
            id = "streak-3",
            title = "三连击",
            desc = "连续学习 3 天",
            icon = AchievementIcon.FIRE,
            unlocked = { p, _ -> p.streak >= 3 },
            progress = { p, _ -> "${p.streak.coerceAtMost(3)}/3" }
        ),
        Achievement(
            id = "streak-7",
            title = "七日不断",
            desc = "连续学习 7 天",
            icon = AchievementIcon.CALENDAR,
            unlocked = { p, _ -> p.streak >= 7 },
            progress = { p, _ -> "${p.streak.coerceAtMost(7)}/7" }
        ),
        Achievement(
            id = "quiz-60",
            title = "及格线",
            desc = "测验拿到 60 分",
            icon = AchievementIcon.TARGET,
            unlocked = { p, _ -> p.quizBest >= 60 },
            progress = { p, _ -> "${p.quizBest.coerceAtMost(60)}/60" }
        ),
        Achievement(
            id = "quiz-100",
            title = "满分神话",
            desc = "测验拿到 100 分",
            icon = AchievementIcon.CROWN,
            unlocked = { p, _ -> p.quizBest >= 100 },
            progress = { p, _ -> "${p.quizBest.coerceAtMost(100)}/100" }
        ),
        Achievement(
            id = "collector",
            title = "收藏家",
            desc = "收藏 5 个主题",
            icon = AchievementIcon.BOOKMARK,
            unlocked = { p, _ -> p.bookmarks.size >= 5 },
            progress = { p, _ -> "${p.bookmarks.size.coerceAtMost(5)}/5" }
        ),
        Achievement(
            id = "toolsmith",
            title = "工具控",
            desc = "使用工具台 10 次",
            icon = AchievementIcon.WRENCH,
            unlocked = { p, _ -> p.toolRuns >= 10 },
            progress = { p, _ -> "${p.toolRuns.coerceAtMost(10)}/10" }
        ),
        Achievement(
            id = "polyglot",
            title = "多语言者",
            desc = "在 3 门语言中留下足迹",
            icon = AchievementIcon.GLOBE,
            unlocked = { _, s -> s.languagesTouched >= 3 },
            progress = { _, s -> "${s.languagesTouched.coerceAtMost(3)}/3" }
        ),
        Achievement(
            id = "xp-500",
            title = "经验猎人",
            desc = "累计获得 500 XP",
            icon = AchievementIcon.BOLT,
            unlocked = { p, _ -> p.xp >= 500 },
            progress = { p, _ -> "${p.xp.coerceAtMost(500)}/500" }
        )
    )

    fun unlockedCount(state: ProgressState, snapshot: LearningSnapshot): Int =
        all.count { it.unlocked(state, snapshot) }
}
