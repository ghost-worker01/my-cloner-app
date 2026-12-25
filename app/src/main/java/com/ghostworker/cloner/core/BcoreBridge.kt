package com.ghostworker.cloner.core

import android.content.Context
import top.niunaijun.blackbox.BlackBoxCore

object BcoreBridge {
    private var initialized = false

    fun init(context: Context) {
        if (initialized) return
        try {
            // Inisialisasi utama sudah dijalankan di ClonerApp.attachBaseContext() & onCreate()
            BlackBoxCore.get()
            initialized = true
        } catch (t: Throwable) {
            t.printStackTrace()
        }
    }

    fun installClone(packageName: String, userId: Int): Result<Unit> {
        return runCatching {
            require(packageName.isNotBlank()) { "Package name kosong" }
            val result = BlackBoxCore.get().installPackageAsUser(packageName, userId)
            check(result.success) { "Gagal install clone: ${result.msg}" }
        }
    }

    fun launchClone(packageName: String, userId: Int, deviceProfileJson: String): Result<Unit> {
        return runCatching {
            require(packageName.isNotBlank()) { "Package name kosong" }
            require(userId >= 0) { "userId tidak valid" }
            val ok = BlackBoxCore.get().launchApk(packageName, userId)
            check(ok) { "Gagal membuka $packageName di slot $userId" }
        }
    }
}
