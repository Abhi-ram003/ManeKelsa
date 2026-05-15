package com.manekelsa.app

import android.app.Application
import android.content.Context

class ManeKelsaApp : Application() {
    override fun onCreate() {
        super.onCreate()
        appContext = applicationContext
    }

    companion object {
        lateinit var appContext: Context
            private set
    }
}
