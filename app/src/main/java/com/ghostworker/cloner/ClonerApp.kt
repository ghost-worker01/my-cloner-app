package com.ghostworker.cloner

import android.app.Application
import android.content.Context

class ClonerApp : Application() {
    override fun attachBaseContext(base: Context) {
        super.attachBaseContext(base)
        // Nanti inisialisasi engine Bcore dipasang di sini
    }

    override fun onCreate() {
        super.onCreate()
    }
}
