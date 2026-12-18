package com.nano.sailfish

import android.app.Application
import com.nano.sailfish.di.NanoAppContainer

class NanoSailfishApp : Application() {
    lateinit var container: NanoAppContainer
        private set

    override fun onCreate() {
        super.onCreate()
        container = NanoAppContainer(this)
    }
}