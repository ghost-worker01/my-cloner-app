package com.ghostworker.cloner.core

import android.app.Application
import android.content.Context
import top.niunaijun.blackbox.BlackBoxCore
import top.niunaijun.blackbox.app.configuration.ClientConfiguration

object BcoreBridge {
    private var initialized = false

    fun init(context: Context) {
        if (initialized) return
        val app = context.applicationContext as? Application ?: return
        BlackBoxCore.get().doAttachBaseContext(app, object : ClientConfiguration() {
            override fun getHostPackageName(): String = context.packageName
        })
        BlackBoxCore.get().doCreate()
        initialized = true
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
