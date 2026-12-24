package com.ghostworker.cloner.data

data class DeviceProfile(
    val androidId: String,
    val brand: String,
    val model: String,
    val device: String,
    val fingerprint: String,
    val macAddress: String,
    val locale: String = "id_ID",
    val timeZone: String = "Asia/Makassar"
)

data class ProxyConfig(
    val host: String = "127.0.0.1",
    val port: Int = 1081,
    val type: String = "SOCKS5", // SOCKS5, HTTP, atau WIREGUARD
    val username: String = "",
    val password: String = "",
    val wireguardConfPath: String = ""
)

data class ClonedApp(
    val id: String,
    val userId: Int,
    val packageName: String,
    val label: String,
    val deviceProfile: DeviceProfile,
    val proxyConfig: ProxyConfig,
    val isRunning: Boolean = false
)
