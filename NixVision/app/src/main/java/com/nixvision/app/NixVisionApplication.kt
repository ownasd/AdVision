package com.nixvision.app

import android.app.Application
import dagger.hilt.android.HiltAndroidApp

/**
 * Main Application class for NixVision
 * Initializes Hilt dependency injection
 */
@HiltAndroidApp
class NixVisionApplication : Application() {

    override fun onCreate() {
        super.onCreate()
        
        // Initialize global components
        instance = this
    }

    companion object {
        lateinit var instance: NixVisionApplication
            private set
    }
}
