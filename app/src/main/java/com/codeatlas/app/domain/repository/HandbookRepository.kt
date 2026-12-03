package com.codeatlas.app.domain.repository

import com.codeatlas.app.domain.model.Handbook

/**
 * Provides the offline handbook content.
 */
interface HandbookRepository {
    suspend fun load(): Handbook
}
