package com.codeatlas.app.ui.screens.handbook

import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Search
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
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.codeatlas.app.domain.model.TopicRef
import com.codeatlas.app.ui.components.AppEmptyState
import com.codeatlas.app.ui.components.AppErrorState
import com.codeatlas.app.ui.components.AppLoadingState
import com.codeatlas.app.ui.components.GradientBar
import com.codeatlas.app.ui.components.MonoTag
import com.codeatlas.app.ui.components.NeonBackdrop
import com.codeatlas.app.ui.components.PillChip
import com.codeatlas.app.ui.components.SectionHeader
import com.codeatlas.app.ui.theme.LocalAppColors
import com.codeatlas.app.ui.theme.MonoLabelStyle
import com.codeatlas.app.ui.theme.MonoTextStyle
import com.codeatlas.app.ui.theme.toComposeColor

/**
 * Searchable catalog of every track in the handbook.
 */
@Composable
fun HandbookScreen(
    viewModel: HandbookViewModel,
    onOpenLanguage: (String) -> Unit,
    onOpenTopic: (String) -> Unit
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val colors = LocalAppColors.current

    NeonBackdrop {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
        ) {
            Column(modifier = Modifier.padding(horizontal = 20.dp)) {
                Spacer(Modifier.height(8.dp))
                SectionHeader(
                    title = "全栈手册",
                    subtitle = if (state.loading) {
                        "离线内容包"
                    } else {
                        "${state.tracks.sumOf { it.total }} 个主题 · ${state.completedTopics} 已完成"
                    }
                )
                Spacer(Modifier.height(14.dp))
                SearchField(
                    value = state.query,
                    onValueChange = viewModel::updateQuery
                )
                Spacer(Modifier.height(12.dp))
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    HandbookFilter.entries.forEach { filter ->
                        PillChip(
                            text = filter.label,
                            selected = state.filter == filter,
                            onClick = { viewModel.updateFilter(filter) }
                        )
                    }
                }
                Spacer(Modifier.height(16.dp))
            }

            if (state.loading) {
                AppLoadingState("正在加载离线手册…")
            } else if (state.error != null) {
                AppErrorState(
                    message = state.error ?: "无法读取手册",
                    retryLabel = "重试",
                    onRetryClick = viewModel::retry
                )
            } else if (state.query.isNotBlank()) {
                if (state.results.isEmpty()) {
                    AppEmptyState(
                        title = "没有匹配结果",
                        subtitle = "试试「协程」「索引」「闭包」「所有权」"
                    )
                } else {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .verticalScroll(rememberScrollState())
                            .padding(horizontal = 20.dp)
                            .padding(bottom = 28.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Text(
                            text = "// ${state.results.size} 条结果",
                            style = MonoLabelStyle,
                            color = colors.inkMuted
                        )
                        state.results.forEach { ref ->
                            SearchResultRow(ref = ref, onClick = { onOpenTopic(ref.topic.id) })
                        }
                    }
                }
            } else {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .verticalScroll(rememberScrollState())
                        .padding(horizontal = 20.dp)
                        .padding(bottom = 28.dp)
                ) {
                    state.tracks.chunked(2).forEach { rowItems ->
                        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                            rowItems.forEach { track ->
                                TrackCard(
                                    track = track,
                                    modifier = Modifier.weight(1f),
                                    onClick = { onOpenLanguage(track.track.id) }
                                )
                            }
                            if (rowItems.size == 1) Spacer(Modifier.weight(1f))
                        }
                        Spacer(Modifier.height(12.dp))
                    }
                    Text(
                        text = "// 内容随安装包离线分发，无需网络",
                        style = MonoLabelStyle,
                        color = colors.inkMuted
                    )
                }
            }
        }
    }
}

@Composable
private fun SearchField(value: String, onValueChange: (String) -> Unit) {
    val colors = LocalAppColors.current
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(colors.cardSurface)
            .border(1.dp, colors.cardBorder, RoundedCornerShape(14.dp))
            .padding(horizontal = 12.dp, vertical = 11.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = Icons.Rounded.Search,
            contentDescription = null,
            tint = colors.inkMuted,
            modifier = Modifier.size(17.dp)
        )
        Spacer(Modifier.width(9.dp))
        Box(modifier = Modifier.weight(1f)) {
            if (value.isEmpty()) {
                Text(
                    text = "搜索主题、语言或关键词…",
                    style = MaterialTheme.typography.bodyMedium,
                    color = colors.inkMuted
                )
            }
            BasicTextField(
                value = value,
                onValueChange = onValueChange,
                singleLine = true,
                textStyle = MaterialTheme.typography.bodyMedium.copy(color = colors.inkPrimary),
                cursorBrush = SolidColor(colors.accent),
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                modifier = Modifier.fillMaxWidth()
            )
        }
        if (value.isNotEmpty()) {
            Box(
                modifier = Modifier
                    .size(22.dp)
                    .clip(CircleShape)
                    .background(colors.elevatedSurface)
                    .clickable { onValueChange("") },
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Rounded.Close,
                    contentDescription = "清空",
                    tint = colors.inkSecondary,
                    modifier = Modifier.size(13.dp)
                )
            }
        }
    }
}

@Composable
private fun TrackCard(track: TrackUi, modifier: Modifier = Modifier, onClick: () -> Unit) {
    val colors = LocalAppColors.current
    val brand = track.track.color.toComposeColor(colors.accent)
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(18.dp))
            .background(colors.cardSurface)
            .border(1.dp, colors.cardBorder, RoundedCornerShape(18.dp))
            .clickable(onClick = onClick)
            .padding(14.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier
                    .size(32.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(
                        Brush.linearGradient(
                            listOf(brand.copy(alpha = 0.95f), brand.copy(alpha = 0.45f))
                        )
                    ),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = track.track.badge,
                    style = MonoLabelStyle.copy(color = Color(0xFF06101C)),
                    maxLines = 1
                )
            }
            Spacer(Modifier.weight(1f))
            if (track.isDone) {
                MonoTag(text = "DONE", color = colors.success)
            } else {
                Text(
                    text = "${track.completed}/${track.total}",
                    style = MonoLabelStyle,
                    color = colors.inkMuted
                )
            }
        }
        Spacer(Modifier.height(10.dp))
        Text(
            text = track.track.name,
            style = MaterialTheme.typography.titleMedium,
            color = colors.inkPrimary,
            maxLines = 1
        )
        Spacer(Modifier.height(3.dp))
        Text(
            text = track.track.tagline,
            style = MaterialTheme.typography.labelSmall,
            color = colors.inkMuted,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
            minLines = 2
        )
        Spacer(Modifier.height(10.dp))
        GradientBar(
            progress = track.fraction,
            height = 5.dp,
            gradient = listOf(brand, brand.copy(alpha = 0.45f))
        )
        Spacer(Modifier.height(8.dp))
        Text(
            text = track.track.group,
            style = MonoLabelStyle,
            color = colors.inkMuted
        )
    }
}

@Composable
private fun SearchResultRow(ref: TopicRef, onClick: () -> Unit) {
    val colors = LocalAppColors.current
    val brand = ref.language.color.toComposeColor(colors.accent)
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(colors.cardSurface)
            .border(1.dp, colors.cardBorder, RoundedCornerShape(16.dp))
            .clickable(onClick = onClick)
            .padding(14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(34.dp)
                .clip(RoundedCornerShape(10.dp))
                .background(brand.copy(alpha = 0.16f)),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = ref.language.badge,
                style = MonoLabelStyle.copy(color = brand),
                maxLines = 1
            )
        }
        Spacer(Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = ref.topic.title,
                style = MaterialTheme.typography.titleMedium,
                color = colors.inkPrimary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(Modifier.height(2.dp))
            Text(
                text = "${ref.language.name} · ${ref.topic.level} · ${ref.topic.minutes}min",
                style = MonoLabelStyle,
                color = colors.inkMuted
            )
        }
        Text(text = "→", style = MonoTextStyle, color = brand)
    }
}
