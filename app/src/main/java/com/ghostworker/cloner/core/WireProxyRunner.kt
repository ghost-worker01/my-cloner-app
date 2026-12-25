package com.ghostworker.cloner.core

import android.content.Context
import java.io.File

class WireProxyRunner(private val context: Context) {
    private var process: Process? = null

    fun isValidWgConfig(content: String): Boolean {
        val c = content.trim()
        return c.contains("[Interface]") && c.contains("[Peer]")
    }

    fun isBinaryReady(): Boolean {
        return File(context.applicationInfo.nativeLibraryDir, "libwireproxy.so").exists()
    }

    fun start(slotId: String, wgConfigContent: String, localSocksPort: Int): Result<File> {
        return runCatching {
            require(isValidWgConfig(wgConfigContent)) { "Format WireGuard .conf tidak valid (butuh [Interface] dan [Peer])" }
            val confFile = File(context.filesDir, "wg_$slotId.conf")
            val fullConf = """
                ${wgConfigContent.trim()}

                [Socks5]
                BindAddress = 127.0.0.1:$localSocksPort
            """.trimIndent()
            confFile.writeText(fullConf)

            val bin = File(context.applicationInfo.nativeLibraryDir, "libwireproxy.so")
            if (bin.exists()) {
                stop()
                process = ProcessBuilder(bin.absolutePath, "-c", confFile.absolutePath)
                    .redirectErrorStream(true)
                    .start()
            }
            confFile
        }
    }

    fun stop() {
        process?.destroy()
        process = null
    }
}
