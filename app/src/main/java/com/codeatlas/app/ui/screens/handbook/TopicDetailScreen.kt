package com.codeatlas.app.ui.screens.handbook

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.BookmarkBorder
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Lightbulb
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.codeatlas.app.domain.model.LearningRules
import com.codeatlas.app.domain.model.QuizItem
import com.codeatlas.app.ui.components.AppErrorState
import com.codeatlas.app.ui.components.AppLoadingState
import com.codeatlas.app.ui.components.CodeBlock
import com.codeatlas.app.ui.components.GlowCard
import com.codeatlas.app.ui.components.GradientButton
import com.codeatlas.app.ui.components.MonoTag
import com.codeatlas.app.ui.components.NeonBackdrop
import com.codeatlas.app.ui.components.OutlineButton
import com.codeatlas.app.ui.components.ScreenHeader
import com.codeatlas.app.ui.theme.LocalAppColors
import com.codeatlas.app.ui.theme.MonoLabelStyle
import com.codeatlas.app.ui.theme.MonoTextStyle
import com.codeatlas.app.ui.theme.toComposeColor

/**
 * Lesson page: prose, key points, syntax-highlighted code and an inline self-check.
 */
@Composable
fun TopicDetailScreen(
    viewModel: TopicDetailViewModel,
    onBack: () -> Unit
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val colors = LocalAppColors.current

    NeonBackdrop {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
        ) {
            ScreenHeader(
                title = state.ref?.language?.name ?: "主题",
                subtitle = state.ref?.topic?.level,
                onBack = onBack
            ) {
                val bookmarked = state.bookmarked
                Box(
                    modifier = Modifier
                        .size(38.dp)
                        .clip(CircleShape)
                        .background(colors.cardSurface)
                        .border(1.dp, colors.cardBorder, CircleShape)
                        .clickable(onClick = viewModel::toggleBookmark),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = if (bookmarked) Icons.Rounded.Bookmark else Icons.Rounded.BookmarkBorder,
                        contentDescription = "收藏",
                        tint = if (bookmarked) colors.warning else colors.inkSecondary,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }

            when {
                state.loading -> AppLoadingState("加载中…")
                state.error != null || state.ref == null -> AppErrorState(
                    message = state.error ?: "主题不存在",
                    retryLabel = "返回",
                    onRetryClick = onBack
                )

                else -> {
                    val ref = state.ref!!
                    val topic = ref.topic
                    val brand = ref.language.color.toComposeColor(colors.accent)
                    Column(modifier = Modifier.weight(1f)) {
                        Column(
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxWidth()
                                .verticalScroll(rememberScrollState())
                                .padding(horizontal = 20.dp)
                        ) {
                            Text(
                                text = topic.title,
                                style = MaterialTheme.typography.headlineMedium,
                                color = colors.inkPrimary
                            )
                            Spacer(Modifier.height(10.dp))
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                MonoTag(text = ref.language.name, color = brand)
                                Spacer(Modifier.width(6.dp))
                                MonoTag(text = topic.level, color = colors.accentAlt)
                                Spacer(Modifier.width(6.dp))
                                Text(
                                    text = "${topic.minutes} min · +${LearningRules.TOPIC_XP} XP",
                                    style = MonoLabelStyle,
                                    color = colors.inkMuted
                                )
                            }
                            Spacer(Modifier.height(16.dp))
                            GlowCard(accent = brand, contentPadding = 16.dp) {
                                Text(
                                    text = topic.summary,
                                    style = MaterialTheme.typography.bodyLarge,
                                    color = colors.inkPrimary
                                )
                            }
                            if (topic.points.isNotEmpty()) {
                                Spacer(Modifier.height(20.dp))
                                Text("// 关键要点", style = MonoLabelStyle, color = colors.inkMuted)
                                Spacer(Modifier.height(10.dp))
                                topic.points.forEachIndexed { index, point ->
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(vertical = 5.dp),
                                        verticalAlignment = Alignment.Top
                                    ) {
                                        Text(
                                            text = (index + 1).toString().padStart(2, '0'),
                                            style = MonoLabelStyle,
                                            color = brand,
                                            modifier = Modifier.width(26.dp)
                                        )
                                        Text(
                                            text = point,
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = colors.inkSecondary
                                        )
                                    }
                                }
                            }
                            if (topic.code.content.isNotBlank()) {
                                Spacer(Modifier.height(20.dp))
                                Text("// 代码示例", style = MonoLabelStyle, color = colors.inkMuted)
                                Spacer(Modifier.height(10.dp))
                                CodeBlock(code = topic.code.content, lang = topic.code.lang)
                            }
                            topic.quiz.firstOrNull()?.let { quiz ->
                                Spacer(Modifier.height(22.dp))
                                Text("// 自测", style = MonoLabelStyle, color = colors.inkMuted)
                                Spacer(Modifier.height(10.dp))
                                QuizCard(
                                    quiz = quiz,
                                    selected = state.selectedOption,
                                    revealed = state.revealed,
                                    correct = state.correct,
                                    xpGranted = state.xpGranted,
                                    onSelect = viewModel::answer,
                                    onRetry = viewModel::retryQuiz
                                )
                            }
                            Spacer(Modifier.height(24.dp))
                        }
                        CompleteBar(
                            completed = state.completed,
                            onClick = viewModel::toggleCompleted
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun QuizCard(
    quiz: QuizItem,
    selected: Int,
    revealed: Boolean,
    correct: Boolean,
    xpGranted: Boolean,
    onSelect: (Int) -> Unit,
    onRetry: () -> Unit
) {
    val colors = LocalAppColors.current
    GlowCard(accent = colors.accentAlt, contentPadding = 16.dp) {
        Text(
            text = quiz.q,
            style = MaterialTheme.typography.titleMedium,
            color = colors.inkPrimary
        )
        Spacer(Modifier.height(12.dp))
        quiz.options.forEachIndexed { index, option ->
            val isAnswer = index == quiz.answer
            val isPicked = index == selected
            val borderColor = when {
                !revealed -> colors.cardBorder
                isAnswer -> colors.success
                isPicked -> colors.danger
                else -> colors.cardBorder
            }
            val background = when {
                !revealed -> colors.elevatedSurface.copy(alpha = 0.5f)
                isAnswer -> colors.success.copy(alpha = 0.12f)
                isPicked -> colors.danger.copy(alpha = 0.12f)
                else -> colors.elevatedSurface.copy(alpha = 0.3f)
            }
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 4.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(background)
                    .border(1.dp, borderColor, RoundedCornerShape(12.dp))
                    .clickable(enabled = !revealed) { onSelect(index) }
                    .padding(horizontal = 12.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = ('A' + index).toString(),
                    style = MonoLabelStyle,
                    color = if (revealed && isAnswer) colors.success else colors.inkMuted
                )
                Spacer(Modifier.width(10.dp))
                Text(
                    text = option,
                    style = MaterialTheme.typography.bodyMedium,
                    color = colors.inkPrimary,
                    modifier = Modifier.weight(1f)
                )
                if (revealed && isAnswer) {
                    Icon(
                        imageVector = Icons.Rounded.CheckCircle,
                        contentDescription = null,
                        tint = colors.success,
                        modifier = Modifier.size(16.dp)
                    )
                }
            }
        }
        if (revealed) {
            Spacer(Modifier.height(10.dp))
            Row(verticalAlignment = Alignment.Top) {
                Icon(
                    imageVector = Icons.Rounded.Lightbulb,
                    contentDescription = null,
                    tint = colors.warning,
                    modifier = Modifier.size(15.dp)
                )
                Spacer(Modifier.width(7.dp))
                Text(
                    text = quiz.explain,
                    style = MaterialTheme.typography.bodySmall,
                    color = colors.inkSecondary
                )
            }
            Spacer(Modifier.height(10.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = if (correct) "正确 +${LearningRules.CORRECT_XP} XP" else "再想想，答案已标出",
                    style = MonoLabelStyle,
                    color = if (correct) colors.success else colors.danger
                )
                Spacer(Modifier.weight(1f))
                Row(
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .clickable(onClick = onRetry)
                        .padding(horizontal = 8.dp, vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Refresh,
                        contentDescription = null,
                        tint = colors.inkSecondary,
                        modifier = Modifier.size(13.dp)
                    )
                    Spacer(Modifier.width(4.dp))
                    Text("重做", style = MonoLabelStyle, color = colors.inkSecondary)
                }
            }
            if (xpGranted) {
                Spacer(Modifier.height(2.dp))
                Text(
                    text = "XP 已计入总进度",
                    style = MonoLabelStyle,
                    color = colors.inkMuted
                )
            }
        }
    }
}

@Composable
private fun CompleteBar(completed: Boolean, onClick: () -> Unit) {
    val colors = LocalAppColors.current
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(colors.cardSurface)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(1.dp)
                .background(colors.cardBorder)
        )
        Box(modifier = Modifier.padding(horizontal = 20.dp, vertical = 12.dp)) {
            if (completed) {
                OutlineButton(
                    text = "已完成 · 点击取消标记",
                    fillWidth = true,
                    icon = Icons.Rounded.CheckCircle,
                    onClick = onClick
                )
            } else {
                GradientButton(
                    text = "标记完成  +${LearningRules.TOPIC_XP} XP",
                    fillWidth = true,
                    icon = Icons.Rounded.CheckCircle,
                    onClick = onClick
                )
            }
        }
    }
}
