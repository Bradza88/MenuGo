package com.example.menugo

import android.app.Application
import com.example.menugo.data.memory.RepositoryProvider

class MenuGoApp : Application() {

    override fun onCreate() {
        super.onCreate()

        RepositoryProvider.initialize(this)
    }
}