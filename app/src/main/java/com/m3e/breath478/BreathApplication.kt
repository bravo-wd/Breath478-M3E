package com.m3e.breath478

import android.app.Application
import com.m3e.breath478.data.BreathStore

class BreathApplication : Application() {
    override fun onCreate() {
        super.onCreate()
        BreathStore.init(this)
    }
}
