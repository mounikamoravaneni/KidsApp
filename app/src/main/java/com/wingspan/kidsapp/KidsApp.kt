package com.wingspan.kidsapp

import android.app.Application
import dagger.hilt.android.HiltAndroidApp

@HiltAndroidApp
class KidsApp : Application() {
    override fun onCreate() {
        super.onCreate()
    }
}