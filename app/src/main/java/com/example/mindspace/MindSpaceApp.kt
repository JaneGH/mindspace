package com.example.mindspace

import android.app.Application

class MindSpaceApp : Application() {
    override fun onCreate() {
        super.onCreate()
        installAppCheck()
    }
}
