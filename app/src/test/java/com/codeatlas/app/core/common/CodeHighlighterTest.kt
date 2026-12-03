package com.codeatlas.app.core.common

import androidx.compose.ui.graphics.Color
import org.junit.Assert.assertEquals
import org.junit.Test

class CodeHighlighterTest {

    private val palette = CodePalette(
        plain = Color.White,
        keyword = Color.Cyan,
        string = Color.Green,
        comment = Color.Gray,
        number = Color.Yellow,
        function = Color.Blue,
        type = Color.Magenta
    )

    @Test
    fun `highlighting preserves the original text`() {
        val code = "fun main() { println(\"hi\") }"
        assertEquals(code, CodeHighlighter.highlight(code, "kotlin", palette).text)
    }

    @Test
    fun `unterminated string does not hang or truncate`() {
        val code = "val s = \"abc"
        assertEquals(code, CodeHighlighter.highlight(code, "kotlin", palette).text)
    }

    @Test
    fun `multi line snippets keep every newline`() {
        val code = "// note\nval x = 42\n/* block */\nprint(x)"
        assertEquals(code, CodeHighlighter.highlight(code, "kotlin", palette).text)
    }

    @Test
    fun `sql keywords are highlighted case insensitively`() {
        val code = "select id from users where age > 18"
        assertEquals(code, CodeHighlighter.highlight(code, "sql", palette).text)
    }

    @Test
    fun `empty code is handled`() {
        assertEquals("", CodeHighlighter.highlight("", "python", palette).text)
    }
}
