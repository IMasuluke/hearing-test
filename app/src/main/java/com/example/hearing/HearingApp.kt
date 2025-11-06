package com.example.hearing

import android.app.Application
import org.koin.android.ext.koin.androidContext
import org.koin.core.context.startKoin

class HearingApp : Application() {
    override fun onCreate() {
        super.onCreate()
        startKoin {
            androidContext(this@HearingApp)
            modules(appModule)
        }
    }
}

