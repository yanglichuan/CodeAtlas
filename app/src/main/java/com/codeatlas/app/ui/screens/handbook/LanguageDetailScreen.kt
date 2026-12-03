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
import androidx.compose.material.icons.rounded.CheckCircle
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
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.codeatlas.app.domain.model.Topic
import com.codeatlas.app.ui.components.AppErrorState
import com.codeatlas.app.ui.components.AppLoadingState
import com.codeatlas.app.ui.components.GlowCard
import com.codeatlas.app.ui.components.GradientBar
import com.codeatlas.app.ui.components.MonoTag
import com.codeatlas.app.ui.components.NeonBackdrop
import com.codeatlas.app.ui.components.ScreenHeader
import com.codeatlas.app.ui.components.StatTile
import com.codeatlas.app.ui.theme.LocalAppColors
import com.codeatlas.app.ui.theme.MonoLabelStyle
import com.codeatlas.app.ui.theme.MonoTextStyle
import com.codeatlas.app.ui.theme.toComposeColor

/**
 * Track detail with a branded hero and the ordered topic list.
 */
@Composable
fun LanguageDetailScreen(
    viewModel: LanguageDetailViewModel,
    onBack: () -> Unit,
    onOpenTopic: (String) -> Unit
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
                title = state.track?.name ?: "语言详情",
                subtitle = state.track?.group,
                onBack = onBack
            )
            when {
                state.loading -> AppLoadingState("加载中…")
                state.error != null -> AppErrorState(
                    message = state.error ?: "未知错误",
                    retryLabel = "返回",
                    onRetryClick = onBack
                )

                state.track != null -> {
                    val track = state.track!!
                    val brand = track.color.toComposeColor(colors.accent)
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .verticalScroll(rememberScrollState())
                            .padding(horizontal = 20.dp)
                            .padding(bottom = 28.dp)
                    ) {
                        GlowCard(accent = brand, contentPadding = 18.dp) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Box(
                                    modifier = Modifier
                                        .size(58.dp)
                                        .clip(RoundedCornerShape(18.dp))
                                        .background(
                                            Brush.linearGradient(
                                                listOf(brand, brand.copy(alpha = 0.5f))
                                            )
                                        ),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = track.badge,
                                        style = MonoTextStyle.copy(
                                            color = Color(0xFF06101C),
                                            fontWeight = androidx.compose.ui.text.font.FontWeight.Bold
                                        )
                                    )
                                }
                                Spacer(Modifier.width(14.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = track.tagline,
                                        style = MaterialTheme.typography.titleMedium,
                                        color = colors.inkPrimary
                                    )
                                    Spacer(Modifier.height(4.dp))
                                    Text(
                                        text = "${state.completedCount}/${state.total} 已完成",
                                        style = MonoLabelStyle,
                                        color = brand
                                    )
                                }
                            }
                            Spacer(Modifier.height(12.dp))
                            Text(
                                text = track.intro,
                                style = MaterialTheme.typography.bodyMedium,
                                color = colors.inkSecondary
                            )
                            Spacer(Modifier.height(14.dp))
                            GradientBar(
                                progress = state.fraction,
                                gradient = listOf(brand, brand.copy(alpha = 0.5f))
                            )
                        }
                        Spacer(Modifier.height(12.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            StatTile(
                                value = "${state.total}",
                                label = "主题",
                                accent = brand,
                                modifier = Modifier.weight(1f)
                            )
                            StatTile(
                                value = "${track.topics.sumOf { it.minutes }}m",
                                label = "预计时长",
                                modifier = Modifier.weight(1f)
                            )
                            StatTile(
                                value = "${(state.fraction * 100).toInt()}%",
                                label = "完成度",
                                accent = colors.accentAlt,
                                modifier = Modifier.weight(1f)
                            )
                        }
                        Spacer(Modifier.height(20.dp))
                        Text(
                            text = "// TOPICS",
                            style = MonoLabelStyle,
                            color = colors.inkMuted
                        )
                        Spacer(Modifier.height(10.dp))
                        track.topics.forEachIndexed { index, topic ->
                            TopicRow(
                                index = index + 1,
                                topic = topic,
                                brand = brand,
                                completed = topic.id in state.completed,
                                bookmarked = topic.id in state.bookmarks,
                                onClick = { onOpenTopic(topic.id) }
                            )
                            Spacer(Modifier.height(10.dp))
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun TopicRow(
    index: Int,
    topic: Topic,
    brand: Color,
    completed: Boolean,
    bookmarked: Boolean,
    onClick: () -> Unit
) {
    val colors = LocalAppColors.current
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(colors.cardSurface)
            .border(
                1.dp,
                if (completed) brand.copy(alpha = 0.35f) else colors.cardBorder,
                RoundedCornerShape(16.dp)
            )
            .clickable(onClick = onClick)
            .padding(14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(36.dp)
                .clip(RoundedCornerShape(11.dp))
                .background(if (completed) brand.copy(alpha = 0.16f) else colors.elevatedSurface),
            contentAlignment = Alignment.Center
        ) {
            if (completed) {
                Icon(
                    imageVector = Icons.Rounded.CheckCircle,
                    contentDescription = null,
                    tint = brand,
                    modifier = Modifier.size(18.dp)
                )
            } else {
                Text(
                    text = index.toString().padStart(2, '0'),
                    style = MonoLabelStyle,
                    color = colors.inkMuted
                )
            }
        }
        Spacer(Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = topic.title,
                style = MaterialTheme.typography.titleMedium,
                color = colors.inkPrimary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(Modifier.height(3.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                MonoTag(text = topic.level, color = brand)
                Spacer(Modifier.width(6.dp))
                Text(
                    text = "${topic.minutes}min",
                    style = MonoLabelStyle,
                    color = colors.inkMuted
                )
            }
        }
        if (bookmarked) {
            Icon(
                imageVector = Icons.Rounded.Bookmark,
                contentDescription = "已收藏",
                tint = colors.warning,
                modifier = Modifier.size(16.dp)
            )
            Spacer(Modifier.width(6.dp))
        }
        Text(text = "→", style = MonoTextStyle, color = colors.inkMuted)
    }
}
