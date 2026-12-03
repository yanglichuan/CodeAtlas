package com.codeatlas.app.domain.model

import org.junit.Assert.assertEquals
import org.junit.Test

class ThemeModeTest {

    @Test
    fun `fromStorageKey resolves known keys and falls back to DARK`() {
        assertEquals(ThemeMode.LIGHT, ThemeMode.fromStorageKey("light"))
        assertEquals(ThemeMode.DARK, ThemeMode.fromStorageKey("dark"))
        assertEquals(ThemeMode.SYSTEM, ThemeMode.fromStorageKey("system"))
        assertEquals(ThemeMode.DARK, ThemeMode.fromStorageKey("unknown"))
        assertEquals(ThemeMode.DARK, ThemeMode.fromStorageKey(null))
    }
}
