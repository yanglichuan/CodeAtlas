package com.codeatlas.app.ui.screens.home

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.codeatlas.app.domain.model.LearningRules
import com.codeatlas.app.domain.model.TopicRef
import com.codeatlas.app.ui.components.AppErrorState
import com.codeatlas.app.ui.components.AppLoadingState
import com.codeatlas.app.ui.components.GlowCard
import com.codeatlas.app.ui.components.GradientBar
import com.codeatlas.app.ui.components.GradientButton
import com.codeatlas.app.ui.components.MonoTag
import com.codeatlas.app.ui.components.NeonBackdrop
import com.codeatlas.app.ui.components.OutlineButton
import com.codeatlas.app.ui.components.ProgressRing
import com.codeatlas.app.ui.components.SectionHeader
import com.codeatlas.app.ui.components.StatTile
import com.codeatlas.app.ui.theme.LocalAppColors
import com.codeatlas.app.ui.theme.MonoLabelStyle
import com.codeatlas.app.ui.theme.MonoTextStyle
import com.codeatlas.app.ui.theme.toComposeColor

/**
 * Dashboard: level ring, streak, daily pick, language atlas and quiz shortcut.
 */
@Composable
fun HomeScreen(
    viewModel: HomeViewModel,
    onOpenTopic: (String) -> Unit,
    onOpenLanguage: (String) -> Unit,
    onOpenHandbook: () -> Unit,
    onStartQuiz: () -> Unit
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val colors = LocalAppColors.current

    NeonBackdrop {
        when {
            state.loading -> AppLoadingState(
                message = "正在加载离线手册…",
                modifier = Modifier.statusBarsPadding()
            )

            state.error != null -> AppErrorState(
                message = state.error ?: "未知错误",
                retryLabel = "重新加载",
                onRetryClick = viewModel::load,
                modifier = Modifier.statusBarsPadding()
            )

            else -> Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .statusBarsPadding()
                    .padding(horizontal = 20.dp)
                    .padding(top = 8.dp, bottom = 28.dp)
            ) {
                HomeTopBar(streak = state.streak, completed = state.completedCount, total = state.totalTopics)
                Spacer(Modifier.height(18.dp))
                LevelHero(
                    state = state,
                    onContinue = { state.nextUp?.let { onOpenTopic(it.topic.id) } },
                    onRandom = { viewModel.randomTopicId()?.let(onOpenTopic) }
                )
                Spacer(Modifier.height(14.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    StatTile(
                        value = "${state.completedCount}/${state.totalTopics}",
                        label = "已完成主题",
                        accent = colors.accent,
                        modifier = Modifier.weight(1f)
                    )
                    StatTile(
                        value = "${state.completionPercent}%",
                        label = "图谱点亮",
                        accent = colors.accentAlt,
                        modifier = Modifier.weight(1f)
                    )
                    StatTile(
                        value = "${state.quizBest}",
                        label = "测验最佳",
                        accent = colors.warning,
                        modifier = Modifier.weight(1f)
                    )
                }
                Spacer(Modifier.height(22.dp))
                state.daily?.let { daily ->
                    SectionHeader(title = "今日推荐", subtitle = "按日期轮换，每天一个新知识点")
                    Spacer(Modifier.height(10.dp))
                    DailyCard(daily = daily, onOpen = { onOpenTopic(daily.topic.id) })
                }
                Spacer(Modifier.height(22.dp))
                QuizBanner(best = state.quizBest, onStart = onStartQuiz)
                Spacer(Modifier.height(22.dp))
                SectionHeader(
                    title = "语言图谱",
                    subtitle = "${state.totalLanguages} 门语言与工程实践"
                ) {
                    Text(
                        text = "全部 →",
                        style = MonoLabelStyle,
                        color = colors.accent,
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .clickable(onClick = onOpenHandbook)
                            .padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
                Spacer(Modifier.height(12.dp))
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    state.languages.forEach { language ->
                        LanguageMiniCard(
                            language = language,
                            onClick = { onOpenLanguage(language.track.id) }
                        )
                    }
                }
                Spacer(Modifier.height(24.dp))
                Text(
                    text = "// 离线可用 · ${state.totalLanguages} tracks · ${state.totalTopics} topics",
                    style = MonoLabelStyle,
                    color = colors.inkMuted
                )
            }
        }
    }
}

@Composable
private fun HomeTopBar(streak: Int, completed: Int, total: Int) {
    val colors = LocalAppColors.current
    Row(verticalAlignment = Alignment.CenterVertically) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = "CODE ATLAS",
                style = MonoLabelStyle,
                color = colors.accent
            )
            Spacer(Modifier.height(4.dp))
            Text(
                text = "今天也写点代码",
                style = MaterialTheme.typography.headlineMedium,
                color = colors.inkPrimary
            )
            Text(
                text = "已点亮 $completed / $total 个主题",
                style = MaterialTheme.typography.bodySmall,
                color = colors.inkMuted
            )
        }
        Row(
            modifier = Modifier
                .clip(RoundedCornerShape(14.dp))
                .background(colors.warning.copy(alpha = 0.14f))
                .padding(horizontal = 10.dp, vertical = 7.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = Icons.Rounded.LocalFireDepartment,
                contentDescription = null,
                tint = colors.warning,
                modifier = Modifier.size(16.dp)
            )
            Spacer(Modifier.width(4.dp))
            Text(
                text = "$streak 天",
                style = MonoLabelStyle,
                color = colors.warning
            )
        }
    }
}

@Composable
private fun LevelHero(state: HomeUiState, onContinue: () -> Unit, onRandom: () -> Unit) {
    val colors = LocalAppColors.current
    GlowCard(accent = colors.accentAlt, contentPadding = 18.dp) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            ProgressRing(
                progress = state.levelProgress,
                size = 92.dp,
                strokeWidth = 9.dp
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("LV", style = MonoLabelStyle, color = colors.inkMuted)
                    Text(
                        text = "${state.level}",
                        style = MaterialTheme.typography.headlineMedium,
                        color = colors.inkPrimary
                    )
                }
            }
            Spacer(Modifier.width(18.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = state.rank,
                    style = MaterialTheme.typography.titleLarge,
                    color = colors.inkPrimary
                )
                Spacer(Modifier.height(3.dp))
                Row(verticalAlignment = Alignment.Bottom) {
                    Text(
                        text = "${state.xp}",
                        style = MonoTextStyle.copy(fontWeight = FontWeight.Bold),
                        color = colors.accent
                    )
                    Spacer(Modifier.width(3.dp))
                    Text("XP", style = MonoLabelStyle, color = colors.inkMuted)
                }
                Spacer(Modifier.height(9.dp))
                GradientBar(progress = state.levelProgress)
                Spacer(Modifier.height(6.dp))
                Text(
                    text = "距下一级还差 ${state.xpPerLevel - state.xpIntoLevel} XP",
                    style = MaterialTheme.typography.labelSmall,
                    color = colors.inkMuted
                )
            }
        }
        Spacer(Modifier.height(16.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            GradientButton(
                text = if (state.nextUp != null) "继续学习" else "全部完成",
                icon = Icons.Rounded.PlayArrow,
                fillWidth = true,
                modifier = Modifier.weight(1f),
                onClick = onContinue
            )
            OutlineButton(
                text = "随机漫游",
                icon = Icons.Rounded.AutoAwesome,
                modifier = Modifier.weight(0.8f),
                onClick = onRandom
            )
        }
    }
}

@Composable
private fun DailyCard(daily: TopicRef, onOpen: () -> Unit) {
    val colors = LocalAppColors.current
    val brand = daily.language.color.toComposeColor(colors.accent)
    GlowCard(accent = brand, onClick = onOpen, contentPadding = 16.dp) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            MonoTag(text = daily.language.badge, color = brand)
            if (!daily.language.name.equals(daily.language.badge, ignoreCase = true)) {
                Spacer(Modifier.width(8.dp))
                Text(
                    text = daily.language.name,
                    style = MaterialTheme.typography.labelMedium,
                    color = colors.inkSecondary
                )
            }
            Spacer(Modifier.weight(1f))
            Text(
                text = "+${LearningRules.TOPIC_XP} XP",
                style = MonoLabelStyle,
                color = colors.success
            )
        }
        Spacer(Modifier.height(10.dp))
        Text(
            text = daily.topic.title,
            style = MaterialTheme.typography.titleLarge,
            color = colors.inkPrimary
        )
        Spacer(Modifier.height(6.dp))
        Text(
            text = daily.topic.summary,
            style = MaterialTheme.typography.bodyMedium,
            color = colors.inkSecondary,
            maxLines = 3,
            overflow = TextOverflow.Ellipsis
        )
        Spacer(Modifier.height(12.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                text = daily.topic.level,
                style = MonoLabelStyle,
                color = colors.inkMuted
            )
            Spacer(Modifier.width(8.dp))
            Text(
                text = LearningRules.minutesLabel(daily.topic.minutes),
                style = MonoLabelStyle,
                color = colors.inkMuted
            )
            Spacer(Modifier.weight(1f))
            Text(
                text = "开始阅读 →",
                style = MaterialTheme.typography.labelLarge,
                color = brand
            )
        }
    }
}

@Composable
private fun QuizBanner(best: Int, onStart: () -> Unit) {
    val colors = LocalAppColors.current
    GlowCard(accent = colors.warning, onClick = onStart, contentPadding = 16.dp) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier
                    .size(42.dp)
                    .clip(CircleShape)
                    .background(colors.warning.copy(alpha = 0.16f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Rounded.Bolt,
                    contentDescription = null,
                    tint = colors.warning,
                    modifier = Modifier.size(22.dp)
                )
            }
            Spacer(Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "闪电测验",
                    style = MaterialTheme.typography.titleMedium,
                    color = colors.inkPrimary
                )
                Text(
                    text = "10 道随机题 · 答对 +${LearningRules.CORRECT_XP} XP",
                    style = MaterialTheme.typography.labelSmall,
                    color = colors.inkMuted
                )
            }
            Column(horizontalAlignment = Alignment.End) {
                Text(
                    text = "$best",
                    style = MaterialTheme.typography.headlineSmall,
                    color = colors.warning
                )
                Text("BEST", style = MonoLabelStyle, color = colors.inkMuted)
            }
        }
    }
}

@Composable
private fun LanguageMiniCard(language: LanguageProgressUi, onClick: () -> Unit) {
    val colors = LocalAppColors.current
    val brand = language.track.color.toComposeColor(colors.accent)
    Box(
        modifier = Modifier
            .width(154.dp)
            .clip(RoundedCornerShape(18.dp))
            .background(colors.cardSurface)
            .clickable(onClick = onClick)
            .padding(14.dp)
    ) {
        Column {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(30.dp)
                        .clip(RoundedCornerShape(9.dp))
                        .background(Brush.linearGradient(listOf(brand.copy(alpha = 0.9f), brand.copy(alpha = 0.45f)))),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = language.track.badge,
                        style = MonoLabelStyle.copy(color = Color(0xFF06101C)),
                        maxLines = 1
                    )
                }
                Spacer(Modifier.weight(1f))
                Text(
                    text = "${language.completed}/${language.total}",
                    style = MonoLabelStyle,
                    color = colors.inkMuted
                )
            }
            Spacer(Modifier.height(10.dp))
            Text(
                text = language.track.name,
                style = MaterialTheme.typography.titleMedium,
                color = colors.inkPrimary,
                maxLines = 1
            )
            Spacer(Modifier.height(2.dp))
            Text(
                text = language.track.tagline,
                style = MaterialTheme.typography.labelSmall,
                color = colors.inkMuted,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(Modifier.height(10.dp))
            GradientBar(progress = language.fraction, height = 5.dp, gradient = listOf(brand, brand.copy(alpha = 0.5f)))
        }
    }
}
