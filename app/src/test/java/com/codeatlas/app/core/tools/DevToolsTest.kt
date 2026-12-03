package com.codeatlas.app.core.tools

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

class DevToolsTest {

    @Test
    fun `base64 round trips utf8 text`() {
        val raw = "全栈手册 · CodeAtlas"
        val encoded = DevTools.base64Encode(raw)
        assertEquals(raw, DevTools.base64Decode(encoded).getOrThrow())
    }

    @Test
    fun `base64 decode of garbage fails gracefully`() {
        assertTrue(DevTools.base64Decode("!!!not-base64!!!").isFailure)
    }

    @Test
    fun `hex encode and decode round trip`() {
        val raw = "atlas"
        val encoded = DevTools.hexEncode(raw)
        assertEquals("61 74 6c 61 73", encoded)
        assertEquals(raw, DevTools.hexDecode(encoded).getOrThrow())
    }

    @Test
    fun `hex decode rejects odd length`() {
        assertTrue(DevTools.hexDecode("abc").isFailure)
    }

    @Test
    fun `sha256 matches known digest`() {
        assertEquals(
            "ba7816bf8f01cfea414140de5dae2223b00361a396177a9cb410ff61f20015ad",
            DevTools.hash("abc", DevTools.HashAlgorithm.SHA256)
        )
    }

    @Test
    fun `json formatter pretty prints objects`() {
        val pretty = DevTools.formatJson("{\"b\":1,\"a\":[1,2]}").getOrThrow()
        assertTrue(pretty.contains("\n"))
        assertTrue(pretty.contains("\"a\""))
    }

    @Test
    fun `json formatter rejects invalid payload`() {
        assertTrue(DevTools.formatJson("{oops}").isFailure)
    }

    @Test
    fun `regex returns capture groups`() {
        val hits = DevTools.runRegex("(\\w+)@(\\w+)\\.com", "hi ada@atlas.com").getOrThrow()
        assertEquals(1, hits.size)
        assertEquals(listOf("ada", "atlas"), hits.first().groups)
    }

    @Test
    fun `regex caps the number of hits`() {
        val hits = DevTools.runRegex("a", "a".repeat(DevTools.MAX_REGEX_HITS + 50)).getOrThrow()
        assertEquals(DevTools.MAX_REGEX_HITS, hits.size)
    }

    @Test
    fun `invalid regex returns failure instead of throwing`() {
        assertTrue(DevTools.runRegex("([a-z", "abc").isFailure)
    }

    @Test
    fun `epoch conversion keeps the date`() {
        val epoch = DevTools.epochFromDateTime("2026-12-03 11:44:00")
        assertNotNull(epoch)
        assertTrue(DevTools.formatEpochSeconds(epoch!!).contains("2026-12-03"))
    }

    @Test
    fun `millisecond timestamps are normalised`() {
        assertEquals(
            DevTools.epochFromDateTime("1764733440"),
            DevTools.epochFromDateTime("1764733440000")
        )
    }

    @Test
    fun `color helpers parse and format hex`() {
        val rgb = DevTools.hexToRgb("#22D3EE")
        assertEquals(Triple(34, 211, 238), rgb)
        assertEquals("#22D3EE", DevTools.rgbToHex(34, 211, 238))
    }

    @Test
    fun `contrast ratio of black on white is 21`() {
        val ratio = DevTools.contrastRatio("#000000", "#FFFFFF")!!
        assertEquals(21.0, ratio, 0.01)
    }
}
