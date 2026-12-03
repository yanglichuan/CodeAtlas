package com.codeatlas.app.ui.screens.tools

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.DataObject
import androidx.compose.material.icons.rounded.Fingerprint
import androidx.compose.material.icons.rounded.Functions
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.SwapHoriz
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.codeatlas.app.core.tools.DevTools
import com.codeatlas.app.ui.components.GlowCard
import com.codeatlas.app.ui.components.GradientButton
import com.codeatlas.app.ui.components.MonoTag
import com.codeatlas.app.ui.components.NeonBackdrop
import com.codeatlas.app.ui.components.OutlineButton
import com.codeatlas.app.ui.components.PillChip
import com.codeatlas.app.ui.theme.LocalAppColors
import com.codeatlas.app.ui.theme.MonoLabelStyle
import com.codeatlas.app.ui.theme.MonoTextStyle
import com.codeatlas.app.ui.theme.toComposeColor

private enum class ToolTab(val label: String, val icon: ImageVector) {
    ENCODE("编码", Icons.Rounded.SwapHoriz),
    HASH("哈希", Icons.Rounded.Fingerprint),
    JSON("JSON", Icons.Rounded.DataObject),
    REGEX("正则", Icons.Rounded.Functions),
    TIME("时间", Icons.Rounded.Schedule),
    COLOR("颜色", Icons.Rounded.Palette)
}

/**
 * Offline toolbox: Base64, hashing, JSON formatting, regex, timestamps and color math.
 */
@Composable
fun ToolsScreen(viewModel: ToolsViewModel) {
    val colors = LocalAppColors.current
    var tab by remember { mutableStateOf(ToolTab.ENCODE) }

    NeonBackdrop {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp)
                    .padding(top = 8.dp, bottom = 12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "工具台",
                        style = MaterialTheme.typography.headlineMedium,
                        color = colors.inkPrimary
                    )
                    Text(
                        text = "// 纯本地计算 · 数据不出设备",
                        style = MonoLabelStyle,
                        color = colors.inkMuted
                    )
                }
                MonoTag(text = "OFFLINE", color = colors.success)
            }
            Row(
                modifier = Modifier
                    .horizontalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                ToolTab.entries.forEach { entry ->
                    PillChip(
                        text = entry.label,
                        selected = tab == entry,
                        onClick = { tab = entry }
                    )
                }
            }
            Spacer(Modifier.height(4.dp))
            AnimatedContent(
                targetState = tab,
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                transitionSpec = { fadeIn(tween(220)) togetherWith fadeOut(tween(140)) },
                label = "tool-tab"
            ) { current ->
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .verticalScroll(rememberScrollState())
                        .padding(horizontal = 20.dp)
                        .padding(top = 12.dp, bottom = 24.dp)
                ) {
                    when (current) {
                        ToolTab.ENCODE -> EncodePanel(viewModel)
                        ToolTab.HASH -> HashPanel(viewModel)
                        ToolTab.JSON -> JsonPanel(viewModel)
                        ToolTab.REGEX -> RegexPanel(viewModel)
                        ToolTab.TIME -> TimePanel(viewModel)
                        ToolTab.COLOR -> ColorPanel(viewModel)
                    }
                }
            }
        }
    }
}

@Composable
private fun EncodePanel(viewModel: ToolsViewModel) {
    val colors = LocalAppColors.current
    ToolIntro("Base64 编解码。常用于查看 token、Cookie 或把二进制转成文本。")
    ToolField(
        value = viewModel.encodeInput,
        onValueChange = { viewModel.encodeInput = it },
        placeholder = "输入文本，或粘贴要解码的 Base64…"
    )
    Spacer(Modifier.height(10.dp))
    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
        GradientButton(text = "Base64 编码", onClick = { viewModel.encode(decoding = false) })
        OutlineButton(text = "Base64 解码", onClick = { viewModel.encode(decoding = true) })
        OutlineButton(
            text = "URL 编码",
            onClick = {
                viewModel.recordRun()
                viewModel.encodeOutput = DevTools.urlEncode(viewModel.encodeInput)
                viewModel.encodeError = false
            }
        )
    }
    if (viewModel.encodeOutput.isNotEmpty()) {
        Spacer(Modifier.height(14.dp))
        ToolOutput(text = viewModel.encodeOutput, error = viewModel.encodeError)
    }
    Spacer(Modifier.height(18.dp))
    GlowCard(accent = colors.accent, contentPadding = 14.dp) {
        Text(
            text = "小贴士",
            style = MaterialTheme.typography.titleMedium,
            color = colors.inkPrimary
        )
        Spacer(Modifier.height(4.dp))
        Text(
            text = "Base64 不是加密，只是编码。别把密钥藏在这里。",
            style = MaterialTheme.typography.bodySmall,
            color = colors.inkSecondary
        )
    }
}

@Composable
private fun HashPanel(viewModel: ToolsViewModel) {
    ToolIntro("生成消息摘要，用于校验文件或比对接口签名。")
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        DevTools.HashAlgorithm.entries.forEach { algorithm ->
            PillChip(
                text = algorithm.label,
                selected = viewModel.hashAlgorithm == algorithm,
                onClick = {
                    viewModel.hashAlgorithm = algorithm
                    if (viewModel.hashInput.isNotEmpty()) viewModel.computeHash()
                }
            )
        }
    }
    Spacer(Modifier.height(10.dp))
    ToolField(
        value = viewModel.hashInput,
        onValueChange = { viewModel.hashInput = it },
        placeholder = "输入要计算摘要的文本…"
    )
    Spacer(Modifier.height(10.dp))
    GradientButton(text = "计算摘要", onClick = viewModel::computeHash)
    if (viewModel.hashOutput.isNotEmpty()) {
        Spacer(Modifier.height(14.dp))
        ToolOutput(text = viewModel.hashOutput)
    }
}

@Composable
private fun JsonPanel(viewModel: ToolsViewModel) {
    ToolIntro("格式化 / 校验 JSON，压缩成一行的接口响应也能立刻读。")
    ToolField(
        value = viewModel.jsonInput,
        onValueChange = { viewModel.jsonInput = it },
        placeholder = "{\"name\":\"CodeAtlas\",\"offline\":true}",
        minHeight = 110.dp
    )
    Spacer(Modifier.height(10.dp))
    GradientButton(text = "格式化", onClick = viewModel::formatJson)
    if (viewModel.jsonOutput.isNotEmpty()) {
        Spacer(Modifier.height(14.dp))
        ToolOutput(text = viewModel.jsonOutput, error = viewModel.jsonError)
    }
}

@Composable
private fun RegexPanel(viewModel: ToolsViewModel) {
    ToolIntro("实时匹配与分组，支持捕获组，最多展示 ${DevTools.MAX_REGEX_HITS} 条结果。")
    ToolField(
        value = viewModel.regexPattern,
        onValueChange = { viewModel.regexPattern = it },
        placeholder = "正则，例如 (\\w+)@(\\w+)\\.com",
        minHeight = 48.dp
    )
    Spacer(Modifier.height(10.dp))
    ToolField(
        value = viewModel.regexText,
        onValueChange = { viewModel.regexText = it },
        placeholder = "测试文本，例如 hello@codeatlas.com",
        minHeight = 90.dp
    )
    Spacer(Modifier.height(10.dp))
    GradientButton(text = "执行匹配", onClick = viewModel::runRegex)
    if (viewModel.regexOutput.isNotEmpty()) {
        Spacer(Modifier.height(14.dp))
        ToolOutput(text = viewModel.regexOutput, error = viewModel.regexError)
    }
}

@Composable
private fun TimePanel(viewModel: ToolsViewModel) {
    ToolIntro("Unix 时间戳与本地时间互转，同时给出 UTC 与 ISO 表示。")
    ToolField(
        value = viewModel.timeInput,
        onValueChange = { viewModel.timeInput = it },
        placeholder = "1764733440 或 2026-12-03 11:44:00",
        minHeight = 48.dp
    )
    Spacer(Modifier.height(10.dp))
    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
        GradientButton(text = "转换", onClick = viewModel::convertTime)
        OutlineButton(text = "现在", onClick = viewModel::useNow)
    }
    if (viewModel.timeOutput.isNotEmpty()) {
        Spacer(Modifier.height(14.dp))
        ToolOutput(text = viewModel.timeOutput)
    }
}

@Composable
private fun ColorPanel(viewModel: ToolsViewModel) {
    val colors = LocalAppColors.current
    val parsed = remember(viewModel.colorInput) { DevTools.hexToRgb(viewModel.colorInput) }
    ToolIntro("HEX 解析、RGB 换算与 WCAG 对比度检查。")
    ToolField(
        value = viewModel.colorInput,
        onValueChange = { viewModel.colorInput = it },
        placeholder = "#22D3EE",
        minHeight = 48.dp
    )
    Spacer(Modifier.height(10.dp))
    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
        GradientButton(text = "解析", onClick = viewModel::parseColor)
        if (parsed != null) {
            MonoTag(text = "PREVIEW", color = colors.accentAlt)
        }
    }
    if (parsed != null) {
        Spacer(Modifier.height(14.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier
                    .size(56.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(Color(android.graphics.Color.rgb(parsed.first, parsed.second, parsed.third)))
                    .border(1.dp, colors.cardBorder, RoundedCornerShape(14.dp))
            )
            Spacer(Modifier.width(12.dp))
            Text(
                text = DevTools.rgbToHex(parsed.first, parsed.second, parsed.third),
                style = MonoTextStyle.copy(fontWeight = FontWeight.Bold),
                color = colors.inkPrimary
            )
        }
    }
    if (viewModel.colorOutput.isNotEmpty()) {
        Spacer(Modifier.height(14.dp))
        ToolOutput(text = viewModel.colorOutput, error = viewModel.colorOutput.startsWith("无法"))
    }
}

@Composable
private fun ToolIntro(text: String) {
    val colors = LocalAppColors.current
    Text(
        text = text,
        style = MaterialTheme.typography.bodySmall,
        color = colors.inkSecondary,
        modifier = Modifier.padding(bottom = 12.dp)
    )
}

@Composable
private fun ToolField(
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String,
    minHeight: androidx.compose.ui.unit.Dp = 92.dp
) {
    val colors = LocalAppColors.current
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(colors.cardSurface)
            .border(1.dp, colors.cardBorder, RoundedCornerShape(14.dp))
            .padding(12.dp)
    ) {
        if (value.isEmpty()) {
            Text(
                text = placeholder,
                style = MonoTextStyle,
                color = colors.inkMuted
            )
        }
        BasicTextField(
            value = value,
            onValueChange = onValueChange,
            textStyle = MonoTextStyle.copy(color = colors.inkPrimary),
            cursorBrush = SolidColor(colors.accent),
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = minHeight)
        )
    }
}

@Composable
private fun ToolOutput(text: String, error: Boolean = false) {
    val colors = LocalAppColors.current
    val clipboard = LocalClipboardManager.current
    var copied by remember { mutableStateOf(false) }
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(colors.codeBackground)
            .border(
                1.dp,
                if (error) colors.danger.copy(alpha = 0.5f) else colors.cardBorder,
                RoundedCornerShape(14.dp)
            )
            .padding(12.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                text = if (error) "ERROR" else "OUTPUT",
                style = MonoLabelStyle,
                color = if (error) colors.danger else colors.success
            )
            Spacer(Modifier.weight(1f))
            Row(
                modifier = Modifier
                    .clip(RoundedCornerShape(7.dp))
                    .clickable {
                        clipboard.setText(AnnotatedString(text))
                        copied = true
                    }
                    .padding(horizontal = 6.dp, vertical = 3.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Rounded.ContentCopy,
                    contentDescription = "复制",
                    tint = colors.inkMuted,
                    modifier = Modifier.size(12.dp)
                )
                Spacer(Modifier.width(4.dp))
                Text(
                    text = if (copied) "已复制" else "复制",
                    style = MonoLabelStyle,
                    color = colors.inkMuted
                )
            }
        }
        Spacer(Modifier.height(8.dp))
        Text(
            text = text,
            style = MonoTextStyle,
            color = if (error) colors.danger else colors.inkPrimary
        )
    }
}
