package com.codeatlas.app.ui.screens.profile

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
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.Build
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.Layers
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Map
import androidx.compose.material.icons.rounded.Public
import androidx.compose.material.icons.rounded.TrackChanges
import androidx.compose.material.icons.rounded.WorkspacePremium
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.codeatlas.app.domain.model.AchievementIcon
import com.codeatlas.app.domain.model.LearningRules
import com.codeatlas.app.domain.model.ThemeMode
import com.codeatlas.app.domain.model.TopicRef
import com.codeatlas.app.ui.components.AppEmptyState
import com.codeatlas.app.ui.components.AppErrorState
import com.codeatlas.app.ui.components.AppLoadingState
import com.codeatlas.app.ui.components.GlowCard
import com.codeatlas.app.ui.components.GradientBar
import com.codeatlas.app.ui.components.MonoTag
import com.codeatlas.app.ui.components.NeonBackdrop
import com.codeatlas.app.ui.components.PillChip
import com.codeatlas.app.ui.components.ProgressRing
import com.codeatlas.app.ui.components.SectionHeader
import com.codeatlas.app.ui.components.StatTile
import com.codeatlas.app.ui.theme.LocalAppColors
import com.codeatlas.app.ui.theme.MonoLabelStyle
import com.codeatlas.app.ui.theme.MonoTextStyle
import com.codeatlas.app.ui.theme.toComposeColor

/**
 * Profile: level summary, achievements, bookmarks and app settings.
 */
@Composable
fun ProfileScreen(
    viewModel: ProfileViewModel,
    onOpenTopic: (String) -> Unit
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val colors = LocalAppColors.current
    var showResetDialog by remember { mutableStateOf(false) }

    if (state.loading || state.error != null) {
        NeonBackdrop {
            if (state.loading) {
                AppLoadingState("正在读取学习档案…", Modifier.statusBarsPadding())
            } else {
                AppErrorState(
                    message = state.error ?: "无法读取档案",
                    retryLabel = "返回",
                    onRetryClick = {}
                )
            }
        }
        return
    }

    NeonBackdrop {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .statusBarsPadding()
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp)
        ) {
            Spacer(Modifier.height(8.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "我的档案",
                        style = MaterialTheme.typography.headlineMedium,
                        color = colors.inkPrimary
                    )
                    Text(
                        text = "// 所有数据仅存于本机",
                        style = MonoLabelStyle,
                        color = colors.inkMuted
                    )
                }
                MonoTag(text = "LV ${state.level}", color = colors.accent)
            }
            Spacer(Modifier.height(16.dp))

            GlowCard(accent = colors.accentAlt, contentPadding = 18.dp) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    ProgressRing(progress = state.levelProgress, size = 88.dp, strokeWidth = 9.dp) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text("${state.level}", style = MaterialTheme.typography.headlineSmall, color = colors.inkPrimary)
                            Text("LV", style = MonoLabelStyle, color = colors.inkMuted)
                        }
                    }
                    Spacer(Modifier.width(16.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(state.rank, style = MaterialTheme.typography.titleLarge, color = colors.inkPrimary)
                        Spacer(Modifier.height(3.dp))
                        Text(
                            text = "${state.xp} XP · 连续 ${state.streak} 天",
                            style = MonoLabelStyle,
                            color = colors.accent
                        )
                        Spacer(Modifier.height(9.dp))
                        GradientBar(progress = state.levelProgress)
                        Spacer(Modifier.height(6.dp))
                        Text(
                            text = "再得 ${LearningRules.XP_PER_LEVEL - state.xpIntoLevel} XP 升到 LV${state.level + 1}",
                            style = MaterialTheme.typography.labelSmall,
                            color = colors.inkMuted
                        )
                    }
                }
            }

            Spacer(Modifier.height(12.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                StatTile(
                    value = "${state.completedCount}/${state.totalTopics}",
                    label = "完成主题",
                    accent = colors.accent,
                    modifier = Modifier.weight(1f)
                )
                StatTile(
                    value = "${state.quizBest}",
                    label = "测验最佳",
                    accent = colors.warning,
                    modifier = Modifier.weight(1f)
                )
            }
            Spacer(Modifier.height(10.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                StatTile(
                    value = "${state.accuracy}%",
                    label = "答题正确率",
                    accent = colors.success,
                    modifier = Modifier.weight(1f)
                )
                StatTile(
                    value = "${state.toolRuns}",
                    label = "工具使用次数",
                    accent = colors.accentAlt,
                    modifier = Modifier.weight(1f)
                )
            }

            Spacer(Modifier.height(22.dp))
            SectionHeader(
                title = "成就墙",
                subtitle = "已解锁 ${state.unlockedAchievements}/${state.achievements.size}"
            )
            Spacer(Modifier.height(10.dp))
            state.achievements.chunked(2).forEach { row ->
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    row.forEach { item ->
                        AchievementCard(item = item, modifier = Modifier.weight(1f))
                    }
                    if (row.size == 1) Spacer(Modifier.weight(1f))
                }
                Spacer(Modifier.height(10.dp))
            }

            Spacer(Modifier.height(12.dp))
            SectionHeader(
                title = "收藏夹",
                subtitle = if (state.bookmarkedTopics.isEmpty()) "还没有收藏" else "${state.bookmarkedTopics.size} 个主题"
            )
            Spacer(Modifier.height(10.dp))
            if (state.bookmarkedTopics.isEmpty()) {
                AppEmptyState(
                    title = "收藏夹是空的",
                    subtitle = "在主题页右上角点书签，稍后回来复习",
                    icon = Icons.Rounded.Bookmark
                )
            } else {
                state.bookmarkedTopics.forEach { ref ->
                    BookmarkRow(ref = ref, onClick = { onOpenTopic(ref.topic.id) })
                    Spacer(Modifier.height(8.dp))
                }
            }

            Spacer(Modifier.height(22.dp))
            SectionHeader(title = "设置", subtitle = "外观与交互偏好")
            Spacer(Modifier.height(10.dp))
            GlowCard(contentPadding = 16.dp) {
                Text("外观模式", style = MaterialTheme.typography.titleMedium, color = colors.inkPrimary)
                Spacer(Modifier.height(9.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    ThemeMode.entries.forEach { mode ->
                        PillChip(
                            text = when (mode) {
                                ThemeMode.SYSTEM -> "跟随系统"
                                ThemeMode.DARK -> "深色"
                                ThemeMode.LIGHT -> "浅色"
                            },
                            selected = state.themeMode == mode,
                            onClick = { viewModel.setThemeMode(mode) }
                        )
                    }
                }
                Spacer(Modifier.height(16.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("触感反馈", style = MaterialTheme.typography.titleMedium, color = colors.inkPrimary)
                        Text(
                            text = "点击选项时轻微震动",
                            style = MaterialTheme.typography.labelSmall,
                            color = colors.inkMuted
                        )
                    }
                    Switch(
                        checked = state.haptics,
                        onCheckedChange = viewModel::setHaptics,
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = colors.canvasBackground,
                            checkedTrackColor = colors.accent,
                            uncheckedTrackColor = colors.elevatedSurface,
                            uncheckedBorderColor = colors.cardBorder
                        )
                    )
                }
                Spacer(Modifier.height(14.dp))
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .border(1.dp, colors.danger.copy(alpha = 0.4f), RoundedCornerShape(12.dp))
                        .clickable { showResetDialog = true }
                        .padding(horizontal = 14.dp, vertical = 11.dp)
                ) {
                    Text(
                        text = "清空全部学习进度",
                        style = MaterialTheme.typography.labelLarge,
                        color = colors.danger
                    )
                }
            }

            Spacer(Modifier.height(20.dp))
            Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.fillMaxWidth()) {
                Text(
                    text = "CODE ATLAS · v1.0.0",
                    style = MonoLabelStyle,
                    color = colors.inkMuted
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    text = "Jetpack Compose 构建 · 内容随包离线分发",
                    style = MaterialTheme.typography.labelSmall,
                    color = colors.inkMuted
                )
            }
        }
    }

    if (showResetDialog) {
        AlertDialog(
            onDismissRequest = { showResetDialog = false },
            containerColor = colors.cardSurface,
            titleContentColor = colors.inkPrimary,
            textContentColor = colors.inkSecondary,
            title = { Text("清空学习进度？") },
            text = { Text("已完成的主题、XP、收藏与测验成绩都会被清除，操作不可撤销。") },
            confirmButton = {
                TextButton(
                    onClick = {
                        viewModel.resetProgress()
                        showResetDialog = false
                    }
                ) {
                    Text("确认清空", color = colors.danger)
                }
            },
            dismissButton = {
                TextButton(onClick = { showResetDialog = false }) {
                    Text("取消", color = colors.inkSecondary)
                }
            }
        )
    }
}

@Composable
private fun AchievementCard(item: AchievementUi, modifier: Modifier = Modifier) {
    val colors = LocalAppColors.current
    val unlocked = item.unlocked
    val tint = if (unlocked) colors.accent else colors.inkMuted
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(16.dp))
            .background(colors.cardSurface)
            .border(
                1.dp,
                if (unlocked) colors.accent.copy(alpha = 0.35f) else colors.cardBorder,
                RoundedCornerShape(16.dp)
            )
            .padding(13.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier
                    .size(30.dp)
                    .clip(CircleShape)
                    .background(tint.copy(alpha = 0.14f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = item.achievement.icon.toVector(),
                    contentDescription = null,
                    tint = tint,
                    modifier = Modifier.size(16.dp)
                )
            }
            Spacer(Modifier.weight(1f))
            if (!unlocked) {
                Icon(
                    imageVector = Icons.Rounded.Lock,
                    contentDescription = "未解锁",
                    tint = colors.inkMuted,
                    modifier = Modifier.size(12.dp)
                )
            }
        }
        Spacer(Modifier.height(9.dp))
        Text(
            text = item.achievement.title,
            style = MaterialTheme.typography.titleMedium,
            color = if (unlocked) colors.inkPrimary else colors.inkSecondary,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        Text(
            text = item.achievement.desc,
            style = MaterialTheme.typography.labelSmall,
            color = colors.inkMuted,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        Spacer(Modifier.height(8.dp))
        Text(
            text = if (unlocked) "UNLOCKED" else item.progressText,
            style = MonoLabelStyle,
            color = if (unlocked) colors.success else colors.inkMuted
        )
    }
}

@Composable
private fun BookmarkRow(ref: TopicRef, onClick: () -> Unit) {
    val colors = LocalAppColors.current
    val brand = ref.language.color.toComposeColor(colors.accent)
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(colors.cardSurface)
            .border(1.dp, colors.cardBorder, RoundedCornerShape(14.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 13.dp, vertical = 11.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        MonoTag(text = ref.language.badge, color = brand)
        Spacer(Modifier.width(10.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = ref.topic.title,
                style = MaterialTheme.typography.titleMedium,
                color = colors.inkPrimary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = "${ref.language.name} · ${ref.topic.minutes}min",
                style = MonoLabelStyle,
                color = colors.inkMuted
            )
        }
        Text(text = "→", style = MonoTextStyle, color = colors.inkMuted)
    }
}

private fun AchievementIcon.toVector(): ImageVector = when (this) {
    AchievementIcon.SPARK -> Icons.Rounded.AutoAwesome
    AchievementIcon.STACK -> Icons.Rounded.Layers
    AchievementIcon.MAP -> Icons.Rounded.Map
    AchievementIcon.FIRE -> Icons.Rounded.LocalFireDepartment
    AchievementIcon.CALENDAR -> Icons.Rounded.CalendarMonth
    AchievementIcon.TARGET -> Icons.Rounded.TrackChanges
    AchievementIcon.CROWN -> Icons.Rounded.WorkspacePremium
    AchievementIcon.BOOKMARK -> Icons.Rounded.Bookmark
    AchievementIcon.WRENCH -> Icons.Rounded.Build
    AchievementIcon.GLOBE -> Icons.Rounded.Public
    AchievementIcon.BOLT -> Icons.Rounded.Bolt
}
