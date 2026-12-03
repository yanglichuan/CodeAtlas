package com.codeatlas.app.core.common

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.withStyle

/**
 * Color set used by the lightweight syntax highlighter.
 */
data class CodePalette(
    val plain: Color,
    val keyword: Color,
    val string: Color,
    val comment: Color,
    val number: Color,
    val function: Color,
    val type: Color
)

/**
 * Tiny dependency-free tokenizer that colors comments, strings, numbers, keywords and
 * call sites for the languages bundled with the handbook. It intentionally favors
 * robustness over full grammar fidelity.
 */
object CodeHighlighter {

    private val HASH_COMMENT_LANGS = setOf("python", "py", "bash", "sh", "shell", "ruby", "rb", "yaml", "yml", "toml", "php")

    private val KEYWORDS = setOf(
        "fun", "val", "var", "class", "object", "interface", "if", "else", "when", "for", "while",
        "do", "return", "break", "continue", "import", "package", "public", "private", "protected",
        "internal", "static", "final", "const", "new", "this", "super", "try", "catch", "finally",
        "throw", "throws", "extends", "implements", "abstract", "override", "open", "data", "sealed",
        "enum", "companion", "init", "by", "lazy", "async", "await", "let", "run", "apply", "also",
        "with", "suspend", "inline", "operator", "infix", "reified", "typealias", "is", "as", "in",
        "out", "where", "typeof", "instanceof", "void", "int", "long", "double", "float", "boolean",
        "char", "byte", "short", "bool", "true", "false", "null", "nil", "None", "True", "False",
        "def", "lambda", "global", "nonlocal", "pass", "raise", "except", "yield", "assert", "del",
        "from", "echo", "fi", "then", "elif", "esac", "function", "fn", "impl", "match", "struct",
        "trait", "pub", "use", "mod", "crate", "self", "Self", "mut", "ref", "move", "dyn", "unsafe",
        "extern", "loop", "defer", "go", "chan", "map", "range", "select", "fallthrough", "switch",
        "case", "default", "func", "type", "any", "some", "unknown", "keyof", "readonly", "namespace",
        "declare", "export", "require", "constructor", "get", "set", "never", "module", "of", "target",
        "foreach", "using", "params", "lock", "checked", "unchecked", "base", "record", "and", "or",
        "not", "guard", "repeat", "protocol", "associatedtype", "subscript", "deinit", "convenience",
        "required", "weak", "unowned", "mutating", "indirect", "actor", "isolated", "nonisolated",
        "borrowing", "consuming", "extension", "where", "let", "print", "sizeof", "typedef", "union",
        "volatile", "register", "auto", "goto", "namespace", "template", "typename", "virtual",
        "friend", "explicit", "noexcept", "constexpr", "nullptr", "override", "final", "null"
    )

    private val SQL_KEYWORDS = setOf(
        "SELECT", "FROM", "WHERE", "JOIN", "LEFT", "RIGHT", "INNER", "OUTER", "FULL", "ON", "GROUP",
        "BY", "ORDER", "HAVING", "LIMIT", "OFFSET", "INSERT", "INTO", "VALUES", "UPDATE", "SET",
        "DELETE", "CREATE", "TABLE", "INDEX", "VIEW", "AS", "AND", "OR", "NOT", "NULL", "IS", "IN",
        "BETWEEN", "LIKE", "EXISTS", "UNION", "ALL", "DISTINCT", "CASE", "WHEN", "THEN", "ELSE", "END",
        "COUNT", "SUM", "AVG", "MIN", "MAX", "OVER", "PARTITION", "ROW_NUMBER", "RANK", "DENSE_RANK",
        "WITH", "EXPLAIN", "ANALYZE", "PRIMARY", "KEY", "FOREIGN", "REFERENCES", "DEFAULT", "CAST",
        "COALESCE", "ASC", "DESC", "USING", "CROSS", "RETURNING", "INTERVAL", "DATE", "NOW"
    )

    fun highlight(code: String, lang: String, palette: CodePalette): AnnotatedString {
        val normalized = lang.lowercase()
        val isSql = normalized == "sql"
        val hashComments = normalized in HASH_COMMENT_LANGS
        val keywords = if (isSql) SQL_KEYWORDS else KEYWORDS

        return buildAnnotatedString {
            var index = 0
            while (index < code.length) {
                val ch = code[index]

                // Line comments
                val lineComment = (hashComments && ch == '#') ||
                    (ch == '/' && index + 1 < code.length && code[index + 1] == '/') ||
                    (ch == '-' && index + 1 < code.length && code[index + 1] == '-')

                if (lineComment) {
                    val end = code.indexOf('\n', index).let { if (it == -1) code.length else it }
                    withStyle(SpanStyle(color = palette.comment)) { append(code.substring(index, end)) }
                    index = end
                    continue
                }

                // Block comments
                if (ch == '/' && index + 1 < code.length && code[index + 1] == '*') {
                    val end = code.indexOf("*/", index + 2).let { if (it == -1) code.length else it + 2 }
                    withStyle(SpanStyle(color = palette.comment)) { append(code.substring(index, end)) }
                    index = end
                    continue
                }

                // Strings
                if (ch == '"' || ch == '\'' || ch == '`') {
                    var end = index + 1
                    while (end < code.length) {
                        if (code[end] == '\\') {
                            end += 2
                            continue
                        }
                        if (code[end] == ch) {
                            end += 1
                            break
                        }
                        end += 1
                    }
                    val safeEnd = end.coerceAtMost(code.length)
                    withStyle(SpanStyle(color = palette.string)) { append(code.substring(index, safeEnd)) }
                    index = safeEnd
                    continue
                }

                // Numbers
                if (ch.isDigit()) {
                    var end = index
                    while (end < code.length && (code[end].isLetterOrDigit() || code[end] == '.' || code[end] == '_')) {
                        end += 1
                    }
                    withStyle(SpanStyle(color = palette.number)) { append(code.substring(index, end)) }
                    index = end
                    continue
                }

                // Identifiers / keywords / calls
                if (ch.isLetter() || ch == '_' || ch == '@' || ch == '$') {
                    var end = index + 1
                    while (end < code.length && (code[end].isLetterOrDigit() || code[end] == '_')) end += 1
                    val word = code.substring(index, end)
                    val bare = word.removePrefix("@").removePrefix("$")
                    val lookup = if (isSql) bare.uppercase() else bare

                    val color = when {
                        ch == '@' -> palette.keyword
                        lookup in keywords -> palette.keyword
                        nextNonSpaceIsParen(code, end) -> palette.function
                        bare.isNotEmpty() && bare[0].isUpperCase() -> palette.type
                        else -> palette.plain
                    }
                    withStyle(SpanStyle(color = color)) { append(word) }
                    index = end
                    continue
                }

                append(ch)
                index += 1
            }
        }
    }

    private fun nextNonSpaceIsParen(code: String, from: Int): Boolean {
        var cursor = from
        while (cursor < code.length && (code[cursor] == ' ' || code[cursor] == '\t')) cursor += 1
        return cursor < code.length && code[cursor] == '('
    }
}
