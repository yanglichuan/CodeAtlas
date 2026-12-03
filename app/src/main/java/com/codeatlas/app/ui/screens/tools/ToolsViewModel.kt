package com.codeatlas.app.ui.screens.tools

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.codeatlas.app.core.tools.DevTools
import com.codeatlas.app.domain.repository.ProgressRepository
import kotlinx.coroutines.launch

/**
 * Holds toolbox input/output so results survive tab switches and rotation.
 */
class ToolsViewModel(
    private val progressRepository: ProgressRepository
) : ViewModel() {

    var encodeInput by mutableStateOf("")
    var encodeOutput by mutableStateOf("")
    var encodeError by mutableStateOf(false)

    var hashInput by mutableStateOf("")
    var hashOutput by mutableStateOf("")
    var hashAlgorithm by mutableStateOf(DevTools.HashAlgorithm.SHA256)

    var jsonInput by mutableStateOf("")
    var jsonOutput by mutableStateOf("")
    var jsonError by mutableStateOf(false)

    var regexPattern by mutableStateOf("")
    var regexText by mutableStateOf("")
    var regexOutput by mutableStateOf("")
    var regexError by mutableStateOf(false)

    var timeInput by mutableStateOf("")
    var timeOutput by mutableStateOf("")

    var colorInput by mutableStateOf("#22D3EE")
    var colorOutput by mutableStateOf("")

    fun recordRun() {
        viewModelScope.launch { progressRepository.recordToolRun() }
    }

    fun encode(decoding: Boolean) {
        recordRun()
        val raw = encodeInput
        if (raw.isBlank()) {
            encodeOutput = ""
            encodeError = false
            return
        }
        val result = if (decoding) DevTools.base64Decode(raw) else Result.success(DevTools.base64Encode(raw))
        encodeOutput = result.getOrElse { "解码失败：${it.message}" }
        encodeError = result.isFailure
    }

    fun computeHash() {
        recordRun()
        hashOutput = if (hashInput.isBlank()) "" else DevTools.hash(hashInput, hashAlgorithm)
    }

    fun formatJson() {
        recordRun()
        DevTools.formatJson(jsonInput).fold(
            onSuccess = {
                jsonOutput = it
                jsonError = false
            },
            onFailure = {
                jsonOutput = "解析失败：${it.message}"
                jsonError = true
            }
        )
    }

    fun runRegex() {
        recordRun()
        DevTools.runRegex(regexPattern, regexText).fold(
            onSuccess = { hits ->
                regexError = false
                regexOutput = if (hits.isEmpty()) {
                    "没有匹配"
                } else {
                    buildString {
                        append("命中 ${hits.size} 处\n")
                        hits.forEachIndexed { index, hit ->
                            append("\n[${index + 1}] ${hit.start}..${hit.end}  \"${hit.value}\"")
                            if (hit.groups.isNotEmpty()) {
                                append("\n     分组: ${hit.groups.joinToString(" | ")}")
                            }
                        }
                    }
                }
            },
            onFailure = {
                regexError = true
                regexOutput = "正则错误：${it.message}"
            }
        )
    }

    fun convertTime() {
        recordRun()
        val epoch = DevTools.epochFromDateTime(timeInput)
        timeOutput = if (epoch == null) {
            "无法解析，请输入 Unix 时间戳或 yyyy-MM-dd HH:mm:ss"
        } else {
            DevTools.formatEpochSeconds(epoch)
        }
    }

    fun useNow() {
        timeInput = DevTools.nowEpochSeconds().toString()
        convertTime()
    }

    fun parseColor() {
        recordRun()
        val rgb = DevTools.hexToRgb(colorInput)
        colorOutput = if (rgb == null) {
            "无法解析颜色，请输入 #RGB 或 #RRGGBB"
        } else {
            val normalized = DevTools.rgbToHex(rgb.first, rgb.second, rgb.third)
            val luminance = DevTools.relativeLuminance(normalized) ?: 0.0
            val onWhite = DevTools.contrastRatio(normalized, "#FFFFFF") ?: 0.0
            val onBlack = DevTools.contrastRatio(normalized, "#000000") ?: 0.0
            buildString {
                append("HEX   $normalized\n")
                append("RGB   ${rgb.first}, ${rgb.second}, ${rgb.third}\n")
                append("亮度   ${"%.4f".format(luminance)}\n")
                append("对白底对比度  ${"%.2f".format(onWhite)} : 1\n")
                append("对黑底对比度  ${"%.2f".format(onBlack)} : 1")
            }
        }
    }
}
