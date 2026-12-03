package com.codeatlas.app

import android.app.Application
import com.codeatlas.app.core.di.AppContainer
import com.codeatlas.app.core.di.DefaultAppContainer

/**
 * Application entry point owning the singleton [AppContainer].
 */
class MainApplication : Application() {

    lateinit var container: AppContainer
        private set

    override fun onCreate() {
        super.onCreate()
        container = DefaultAppContainer(this)
    }
}
