package com.codeatlas.app.data.handbook

import android.content.Context
import com.codeatlas.app.domain.model.Handbook
import com.codeatlas.app.domain.repository.HandbookRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import kotlinx.serialization.json.Json

/**
 * Loads the bundled handbook from `assets/handbook.json` and keeps it in memory.
 */
class AssetHandbookRepository(
    private val context: Context,
    private val json: Json = Json { ignoreUnknownKeys = true }
) : HandbookRepository {

    private val mutex = Mutex()
    private var cached: Handbook? = null

    override suspend fun load(): Handbook {
        cached?.let { return it }
        return mutex.withLock {
            cached ?: withContext(Dispatchers.IO) {
                val raw = context.assets.open(ASSET_NAME).bufferedReader().use { it.readText() }
                json.decodeFromString(Handbook.serializer(), raw).also { cached = it }
            }
        }
    }

    private companion object {
        const val ASSET_NAME = "handbook.json"
    }
}
