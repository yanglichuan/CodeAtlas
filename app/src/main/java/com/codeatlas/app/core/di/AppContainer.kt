package com.codeatlas.app.core.di

import android.content.Context
import com.codeatlas.app.core.common.DefaultDispatcherProvider
import com.codeatlas.app.core.common.DispatcherProvider
import com.codeatlas.app.data.handbook.AssetHandbookRepository
import com.codeatlas.app.data.progress.DataStoreProgressRepository
import com.codeatlas.app.domain.repository.HandbookRepository
import com.codeatlas.app.domain.repository.ProgressRepository

/**
 * Application-scoped dependency graph contract for manual dependency injection.
 */
interface AppContainer {
    val dispatchers: DispatcherProvider
    val handbookRepository: HandbookRepository
    val progressRepository: ProgressRepository
}

/**
 * Default production [AppContainer] instantiating application-scoped singletons lazily.
 */
class DefaultAppContainer(context: Context) : AppContainer {

    private val appContext: Context = context.applicationContext

    override val dispatchers: DispatcherProvider by lazy { DefaultDispatcherProvider() }

    override val handbookRepository: HandbookRepository by lazy {
        AssetHandbookRepository(appContext)
    }

    override val progressRepository: ProgressRepository by lazy {
        DataStoreProgressRepository(appContext)
    }
}
