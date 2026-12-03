package com.codeatlas.app.ui.screens.quiz

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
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
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.EmojiEvents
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.codeatlas.app.domain.model.LearningRules
import com.codeatlas.app.ui.components.GlowCard
import com.codeatlas.app.ui.components.GradientBar
import com.codeatlas.app.ui.components.GradientButton
import com.codeatlas.app.ui.components.MonoTag
import com.codeatlas.app.ui.components.NeonBackdrop
import com.codeatlas.app.ui.components.OutlineButton
import com.codeatlas.app.ui.components.ProgressRing
import com.codeatlas.app.ui.components.StatTile
import com.codeatlas.app.ui.theme.LocalAppColors
import com.codeatlas.app.ui.theme.MonoLabelStyle
import com.codeatlas.app.ui.theme.MonoTextStyle
import com.codeatlas.app.ui.theme.toComposeColor

/**
 * Flash-card quiz: 10 random questions, combo tracking and a result screen.
 */
@Composable
fun QuizScreen(viewModel: QuizViewModel, onGoHome: () -> Unit) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val colors = LocalAppColors.current

    NeonBackdrop {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "闪电测验",
                        style = MaterialTheme.typography.headlineMedium,
                        color = colors.inkPrimary
                    )
                    Text(
                        text = "// 随机抽题 · 答对 +${LearningRules.CORRECT_XP} XP",
                        style = MonoLabelStyle,
                        color = colors.inkMuted
                    )
                }
                Row(
                    modifier = Modifier
                        .clip(RoundedCornerShape(12.dp))
                        .background(colors.warning.copy(alpha = 0.14f))
                        .padding(horizontal = 10.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Rounded.EmojiEvents,
                        contentDescription = null,
                        tint = colors.warning,
                        modifier = Modifier.size(15.dp)
                    )
                    Spacer(Modifier.width(5.dp))
                    Text(
                        text = "${state.bestScore}",
                        style = MonoLabelStyle,
                        color = colors.warning
                    )
                }
            }

            AnimatedContent(
                targetState = state.phase,
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                transitionSpec = { fadeIn(tween(260)) togetherWith fadeOut(tween(160)) },
                label = "quiz-phase"
            ) { phase ->
                when (phase) {
                    QuizPhase.IDLE -> QuizIdle(state = state, onStart = viewModel::start)
                    QuizPhase.RUNNING -> QuizRunning(
                        state = state,
                        onSelect = viewModel::select,
                        onNext = viewModel::next
                    )
                    QuizPhase.FINISHED -> QuizResult(
                        state = state,
                        onRetry = viewModel::start,
                        onGoHome = {
                            viewModel.reset()
                            onGoHome()
                        }
                    )
                }
            }
        }
    }
}

@Composable
private fun QuizIdle(state: QuizUiState, onStart: () -> Unit) {
    val colors = LocalAppColors.current
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .navigationBarsPadding()
            .padding(horizontal = 20.dp)
            .padding(bottom = 24.dp)
    ) {
        GlowCard(accent = colors.accentAlt, contentPadding = 20.dp) {
            Box(
                modifier = Modifier
                    .size(52.dp)
                    .clip(CircleShape)
                    .background(colors.accent.copy(alpha = 0.16f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Rounded.Bolt,
                    contentDescription = null,
                    tint = colors.accent,
                    modifier = Modifier.size(28.dp)
                )
            }
            Spacer(Modifier.height(14.dp))
            Text(
                text = "10 题一轮，检验你的全栈直觉",
                style = MaterialTheme.typography.headlineSmall,
                color = colors.inkPrimary
            )
            Spacer(Modifier.height(6.dp))
            Text(
                text = "题目从 ${state.poolSize} 道题库中随机抽取，覆盖所有语言与工程主题。连对会累积 COMBO。",
                style = MaterialTheme.typography.bodyMedium,
                color = colors.inkSecondary
            )
            Spacer(Modifier.height(16.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                StatTile(value = "${state.poolSize}", label = "题库", accent = colors.accent, modifier = Modifier.weight(1f))
                StatTile(value = "10", label = "每轮题量", modifier = Modifier.weight(1f))
                StatTile(value = "${state.bestScore}", label = "最佳得分", accent = colors.warning, modifier = Modifier.weight(1f))
            }
            Spacer(Modifier.height(18.dp))
            GradientButton(
                text = if (state.loading) "加载题库…" else "开始挑战",
                icon = Icons.Rounded.Bolt,
                fillWidth = true,
                onClick = onStart
            )
        }
        Spacer(Modifier.height(18.dp))
        Text("// 计分规则", style = MonoLabelStyle, color = colors.inkMuted)
        Spacer(Modifier.height(10.dp))
        RuleRow("01", "每题四选一，答对得 ${LearningRules.CORRECT_XP} XP")
        RuleRow("02", "连续答对提升 COMBO，答错清零")
        RuleRow("03", "满分 100 分，最佳成绩永久保留")
        RuleRow("04", "所有题目均来自手册原文，可回到主题复习")
    }
}

@Composable
private fun RuleRow(index: String, text: String) {
    val colors = LocalAppColors.current
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 6.dp),
        verticalAlignment = Alignment.Top
    ) {
        Text(index, style = MonoLabelStyle, color = colors.accent, modifier = Modifier.width(28.dp))
        Text(text, style = MaterialTheme.typography.bodyMedium, color = colors.inkSecondary)
    }
}

@Composable
private fun QuizRunning(
    state: QuizUiState,
    onSelect: (Int) -> Unit,
    onNext: () -> Unit
) {
    val colors = LocalAppColors.current
    val question = state.current ?: return
    val brand = question.ref.language.color.toComposeColor(colors.accent)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 20.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                text = "第 ${state.index + 1} / ${state.total} 题",
                style = MonoLabelStyle,
                color = colors.inkSecondary
            )
            Spacer(Modifier.weight(1f))
            if (state.combo >= 2) {
                MonoTag(text = "COMBO x${state.combo}", color = colors.warning)
            }
        }
        Spacer(Modifier.height(8.dp))
        GradientBar(progress = state.progress)
        Spacer(Modifier.height(16.dp))

        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
        ) {
            GlowCard(accent = brand, contentPadding = 18.dp) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    MonoTag(text = question.ref.language.badge, color = brand)
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = question.ref.topic.title,
                        style = MonoLabelStyle,
                        color = colors.inkMuted,
                        maxLines = 1
                    )
                }
                Spacer(Modifier.height(12.dp))
                Text(
                    text = question.item.q,
                    style = MaterialTheme.typography.titleLarge,
                    color = colors.inkPrimary
                )
            }
            Spacer(Modifier.height(14.dp))
            question.item.options.forEachIndexed { index, option ->
                val isAnswer = index == question.item.answer
                val isPicked = index == state.selected
                val borderColor = when {
                    !state.revealed -> colors.cardBorder
                    isAnswer -> colors.success
                    isPicked -> colors.danger
                    else -> colors.cardBorder
                }
                val background = when {
                    !state.revealed -> colors.cardSurface
                    isAnswer -> colors.success.copy(alpha = 0.12f)
                    isPicked -> colors.danger.copy(alpha = 0.12f)
                    else -> colors.cardSurface
                }
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 5.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .background(background)
                        .border(1.dp, borderColor, RoundedCornerShape(14.dp))
                        .clickable(enabled = !state.revealed) { onSelect(index) }
                        .padding(horizontal = 14.dp, vertical = 13.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(24.dp)
                            .clip(RoundedCornerShape(7.dp))
                            .background(
                                when {
                                    state.revealed && isAnswer -> colors.success.copy(alpha = 0.2f)
                                    state.revealed && isPicked -> colors.danger.copy(alpha = 0.2f)
                                    else -> colors.elevatedSurface
                                }
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = ('A' + index).toString(),
                            style = MonoLabelStyle,
                            color = when {
                                state.revealed && isAnswer -> colors.success
                                state.revealed && isPicked -> colors.danger
                                else -> colors.inkSecondary
                            }
                        )
                    }
                    Spacer(Modifier.width(11.dp))
                    Text(
                        text = option,
                        style = MaterialTheme.typography.bodyLarge,
                        color = colors.inkPrimary,
                        modifier = Modifier.weight(1f)
                    )
                    if (state.revealed && isAnswer) {
                        Icon(
                            imageVector = Icons.Rounded.CheckCircle,
                            contentDescription = null,
                            tint = colors.success,
                            modifier = Modifier.size(17.dp)
                        )
                    }
                }
            }
            if (state.revealed) {
                Spacer(Modifier.height(12.dp))
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(14.dp))
                        .background(colors.elevatedSurface)
                        .padding(13.dp),
                    verticalAlignment = Alignment.Top
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Lightbulb,
                        contentDescription = null,
                        tint = colors.warning,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = question.item.explain,
                        style = MaterialTheme.typography.bodySmall,
                        color = colors.inkSecondary
                    )
                }
            }
            Spacer(Modifier.height(16.dp))
        }

        Box(modifier = Modifier.padding(vertical = 12.dp)) {
            if (state.revealed) {
                GradientButton(
                    text = if (state.index + 1 >= state.total) "查看结果" else "下一题",
                    fillWidth = true,
                    onClick = onNext
                )
            } else {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(14.dp))
                        .background(colors.elevatedSurface)
                        .padding(vertical = 13.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "选择一个答案",
                        style = MaterialTheme.typography.labelLarge,
                        color = colors.inkMuted
                    )
                }
            }
        }
    }
}

@Composable
private fun QuizResult(state: QuizUiState, onRetry: () -> Unit, onGoHome: () -> Unit) {
    val colors = LocalAppColors.current
    val score = state.scorePercent
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .navigationBarsPadding()
            .padding(horizontal = 20.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Spacer(Modifier.height(12.dp))
        ProgressRing(
            progress = score / 100f,
            size = 168.dp,
            strokeWidth = 13.dp,
            gradient = if (score >= 60) colors.brandGradient else listOf(colors.warning, colors.danger)
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = "$score",
                    style = MaterialTheme.typography.displaySmall,
                    color = colors.inkPrimary
                )
                Text(text = "SCORE", style = MonoLabelStyle, color = colors.inkMuted)
            }
        }
        Spacer(Modifier.height(18.dp))
        Text(
            text = when {
                score >= 100 -> "完美通关，你就是全栈之神"
                score >= 80 -> "稳了，可以去面试了"
                score >= 60 -> "及格！还有提升空间"
                else -> "别慌，回手册补两章"
            },
            style = MaterialTheme.typography.headlineSmall,
            color = colors.inkPrimary,
            textAlign = TextAlign.Center
        )
        Spacer(Modifier.height(6.dp))
        Text(
            text = "本轮答对 ${state.correctCount} / ${state.total} 题",
            style = MaterialTheme.typography.bodyMedium,
            color = colors.inkSecondary
        )
        Spacer(Modifier.height(20.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            StatTile(value = "${state.xpEarned}", label = "获得 XP", accent = colors.accent, modifier = Modifier.weight(1f))
            StatTile(value = "x${state.bestCombo}", label = "最高连击", accent = colors.accentAlt, modifier = Modifier.weight(1f))
            StatTile(value = "${maxOf(state.bestScore, score)}", label = "历史最佳", accent = colors.warning, modifier = Modifier.weight(1f))
        }
        Spacer(Modifier.height(22.dp))
        GlowCard(accent = colors.success, contentPadding = 16.dp) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Rounded.CheckCircle,
                    contentDescription = null,
                    tint = colors.success,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(Modifier.width(8.dp))
                Text(
                    text = "成绩已保存到本机，离线也不会丢",
                    style = MaterialTheme.typography.bodySmall,
                    color = colors.inkSecondary
                )
            }
        }
        Spacer(Modifier.height(18.dp))
        GradientButton(
            text = "再来一轮",
            icon = Icons.Rounded.Refresh,
            fillWidth = true,
            onClick = onRetry
        )
        Spacer(Modifier.height(10.dp))
        OutlineButton(
            text = "回到首页",
            fillWidth = true,
            onClick = onGoHome
        )
        Spacer(Modifier.height(24.dp))
    }
}
