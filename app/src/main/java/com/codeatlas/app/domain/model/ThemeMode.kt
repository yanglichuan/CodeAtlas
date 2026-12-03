package com.codeatlas.app.domain.model

/**
 * Supported application appearance modes.
 */
@kotlinx.serialization.Serializable
enum class ThemeMode(val storageKey: String) {
    SYSTEM("system"),
    LIGHT("light"),
    DARK("dark");

    companion object {
        /** Resolves a persisted key into [ThemeMode], defaulting to [DARK]. */
        fun fromStorageKey(rawKey: String?): ThemeMode {
            return entries.firstOrNull { mode -> mode.storageKey == rawKey } ?: DARK
        }
    }
}
