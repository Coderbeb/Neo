package com.neo.assistant

import android.app.Application
import dagger.hilt.android.HiltAndroidApp

@HiltAndroidApp
class NeoApplication : Application() {

    override fun onCreate() {
        super.onCreate()
        // LogManager will be initialized via Hilt injection where needed
    }
}
