package com.codeatlas.app.core.tools

import java.net.URLDecoder
import java.net.URLEncoder
import java.security.MessageDigest
import java.time.Instant
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Base64
import java.util.Locale
import org.json.JSONArray
import org.json.JSONObject

/**
 * Pure, offline developer utilities. Every function is side-effect free which keeps the
 * toolbox unit-testable on the JVM.
 */
object DevTools {

    enum class HashAlgorithm(val label: String, val jcaName: String) {
        MD5("MD5", "MD5"),
        SHA1("SHA-1", "SHA-1"),
        SHA256("SHA-256", "SHA-256")
    }

    data class RegexHit(
        val start: Int,
        val end: Int,
        val value: String,
        val groups: List<String>
    )

    const val MAX_REGEX_HITS = 200

    // ---------------------------------------------------------------- encoding

    fun base64Encode(text: String): String =
        Base64.getEncoder().encodeToString(text.toByteArray(Charsets.UTF_8))

    fun base64Decode(text: String): Result<String> = runCatching {
        String(Base64.getDecoder().decode(text.trim()), Charsets.UTF_8)
    }

    fun urlEncode(text: String): String = URLEncoder.encode(text, "UTF-8")

    fun urlDecode(text: String): Result<String> = runCatching {
        URLDecoder.decode(text, "UTF-8")
    }

    fun hexEncode(text: String): String =
        text.toByteArray(Charsets.UTF_8).joinToString(" ") { byte -> "%02x".format(byte) }

    fun hexDecode(text: String): Result<String> = runCatching {
        val cleaned = text.replace(Regex("[\\s,:]"), "")
        require(cleaned.length % 2 == 0) { "十六进制长度必须为偶数" }
        val bytes = ByteArray(cleaned.length / 2) { index ->
            cleaned.substring(index * 2, index * 2 + 2).toInt(16).toByte()
        }
        String(bytes, Charsets.UTF_8)
    }

    // ---------------------------------------------------------------- hashing

    fun hash(text: String, algorithm: HashAlgorithm): String {
        val digest = MessageDigest.getInstance(algorithm.jcaName)
        return digest.digest(text.toByteArray(Charsets.UTF_8)).joinToString("") { byte ->
            "%02x".format(byte)
        }
    }

    // ---------------------------------------------------------------- json

    fun formatJson(raw: String): Result<String> = runCatching {
        val trimmed = raw.trim()
        require(trimmed.isNotEmpty()) { "请输入 JSON" }
        val formatted = when (trimmed.first()) {
            '{' -> JSONObject(trimmed).toString(2)
            '[' -> JSONArray(trimmed).toString(2)
            else -> error("JSON 需以 { 或 [ 开头")
        }
        formatted
    }

    // ---------------------------------------------------------------- regex

    fun runRegex(
        pattern: String,
        text: String,
        ignoreCase: Boolean = false,
        multiline: Boolean = false
    ): Result<List<RegexHit>> = runCatching {
        require(pattern.isNotEmpty()) { "请输入正则表达式" }
        val options = buildSet {
            if (ignoreCase) add(RegexOption.IGNORE_CASE)
            if (multiline) add(RegexOption.MULTILINE)
        }
        Regex(pattern, options).findAll(text)
            .take(MAX_REGEX_HITS)
            .map { match ->
                RegexHit(
                    start = match.range.first,
                    end = match.range.last + 1,
                    value = match.value,
                    groups = match.groupValues.drop(1)
                )
            }
            .toList()
    }

    // ---------------------------------------------------------------- time

    private val DATE_TIME_FORMATTER: DateTimeFormatter =
        DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss EEE", Locale.CHINA)

    private val PARSE_PATTERNS = listOf(
        "yyyy-MM-dd HH:mm:ss",
        "yyyy-MM-dd HH:mm",
        "yyyy-MM-dd",
        "yyyy/MM/dd HH:mm:ss",
        "yyyy/MM/dd HH:mm",
        "yyyy/MM/dd"
    )

    fun formatEpochSeconds(epochSeconds: Long, zone: ZoneId = ZoneId.systemDefault()): String {
        val local = LocalDateTime.ofInstant(Instant.ofEpochSecond(epochSeconds), zone)
        val utc = LocalDateTime.ofInstant(Instant.ofEpochSecond(epochSeconds), ZoneId.of("UTC"))
        return buildString {
            append(local.format(DATE_TIME_FORMATTER))
            append("\nUTC   ").append(utc.format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")))
            append("\nISO   ").append(Instant.ofEpochSecond(epochSeconds).toString())
            append("\n毫秒   ").append(epochSeconds * 1000)
        }
    }

    fun epochFromDateTime(raw: String, zone: ZoneId = ZoneId.systemDefault()): Long? {
        val trimmed = raw.trim()
        if (trimmed.isEmpty()) return null
        trimmed.toLongOrNull()?.let { numeric ->
            // 13 digits is a millisecond timestamp
            return if (numeric > 100_000_000_000L) numeric / 1000 else numeric
        }
        PARSE_PATTERNS.forEach { pattern ->
            val parsed = runCatching {
                LocalDateTime.parse(
                    if (pattern.length <= 10) "$trimmed 00:00:00" else trimmed,
                    DateTimeFormatter.ofPattern(pattern)
                )
            }.getOrNull() ?: runCatching {
                LocalDate.parse(trimmed, DateTimeFormatter.ofPattern(pattern)).atStartOfDay()
            }.getOrNull()
            if (parsed != null) return parsed.atZone(zone).toEpochSecond()
        }
        return null
    }

    fun nowEpochSeconds(): Long = System.currentTimeMillis() / 1000

    // ---------------------------------------------------------------- color

    fun hexToRgb(hex: String): Triple<Int, Int, Int>? {
        val cleaned = hex.trim().removePrefix("#")
        return when (cleaned.length) {
            3 -> {
                val r = cleaned[0].digitToIntOrNull(16) ?: return null
                val g = cleaned[1].digitToIntOrNull(16) ?: return null
                val b = cleaned[2].digitToIntOrNull(16) ?: return null
                Triple(r * 17, g * 17, b * 17)
            }
            6 -> {
                val value = cleaned.toLongOrNull(16) ?: return null
                Triple(((value shr 16) and 0xFF).toInt(), ((value shr 8) and 0xFF).toInt(), (value and 0xFF).toInt())
            }
            else -> null
        }
    }

    fun rgbToHex(red: Int, green: Int, blue: Int): String =
        "#%02X%02X%02X".format(red.coerceIn(0, 255), green.coerceIn(0, 255), blue.coerceIn(0, 255))

    fun relativeLuminance(hex: String): Double? {
        val (r, g, b) = hexToRgb(hex) ?: return null
        fun channel(value: Int): Double {
            val srgb = value / 255.0
            return if (srgb <= 0.03928) srgb / 12.92 else Math.pow((srgb + 0.055) / 1.055, 2.4)
        }
        return 0.2126 * channel(r) + 0.7152 * channel(g) + 0.0722 * channel(b)
    }

    fun contrastRatio(foreground: String, background: String): Double? {
        val a = relativeLuminance(foreground) ?: return null
        val b = relativeLuminance(background) ?: return null
        val lighter = maxOf(a, b)
        val darker = minOf(a, b)
        return (lighter + 0.05) / (darker + 0.05)
    }
}
