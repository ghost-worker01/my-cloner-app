package com.ghostworker.cloner.data

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject

object CloneRepository {
    private const val PREF_NAME = "clone_app_prefs"
    private const val KEY_SLOTS = "saved_slots"
    private const val KEY_DARK_MODE = "dark_mode"

    private val slots = mutableListOf<ClonedApp>()
    private var initialized = false

    fun init(context: Context) {
        if (initialized) return
        initialized = true
        load(context)
        if (slots.isEmpty()) {
            addClone(context, "org.telegram.messenger", "Telegram")
        }
    }

    fun getAll(): List<ClonedApp> = slots.toList()

    fun isDarkMode(context: Context): Boolean {
        return context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
            .getBoolean(KEY_DARK_MODE, false)
    }

    fun setDarkMode(context: Context, enabled: Boolean) {
        context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
            .edit()
            .putBoolean(KEY_DARK_MODE, enabled)
            .apply()
    }

    fun addClone(context: Context, packageName: String, baseLabel: String): ClonedApp {
        val nextUserId = (slots.maxOfOrNull { it.userId } ?: -1) + 1
        val slotNumber = nextUserId + 1
        val app = ClonedApp(
            id = "${packageName}_u$nextUserId",
            userId = nextUserId,
            packageName = packageName,
            label = "${baseLabel}$slotNumber",
            deviceProfile = ProfileGenerator.generateForSlot(nextUserId),
            proxyConfig = ProxyConfig(port = 1081 + nextUserId)
        )
        slots.add(app)
        save(context)
        return app
    }

    fun updateProxy(context: Context, id: String, newProxy: ProxyConfig) {
        val idx = slots.indexOfFirst { it.id == id }
        if (idx != -1) {
            slots[idx] = slots[idx].copy(proxyConfig = newProxy)
            save(context)
        }
    }

    fun updateDeviceProfile(context: Context, id: String, newProfile: DeviceProfile) {
        val idx = slots.indexOfFirst { it.id == id }
        if (idx != -1) {
            slots[idx] = slots[idx].copy(deviceProfile = newProfile)
            save(context)
        }
    }

    fun removeSlot(context: Context, id: String) {
        slots.removeAll { it.id == id }
        save(context)
    }

    fun clearAllCache(context: Context) {
        slots.forEachIndexed { index, app ->
            slots[index] = app.copy(isRunning = false)
        }
        save(context)
    }

    private fun save(context: Context) {
        val arr = JSONArray()
        slots.forEach { app ->
            val obj = JSONObject().apply {
                put("id", app.id)
                put("userId", app.userId)
                put("packageName", app.packageName)
                put("label", app.label)
                put("isRunning", app.isRunning)

                put("device", JSONObject().apply {
                    put("androidId", app.deviceProfile.androidId)
                    put("brand", app.deviceProfile.brand)
                    put("model", app.deviceProfile.model)
                    put("device", app.deviceProfile.device)
                    put("fingerprint", app.deviceProfile.fingerprint)
                    put("macAddress", app.deviceProfile.macAddress)
                    put("locale", app.deviceProfile.locale)
                    put("timeZone", app.deviceProfile.timeZone)
                })

                put("proxy", JSONObject().apply {
                    put("host", app.proxyConfig.host)
                    put("port", app.proxyConfig.port)
                    put("type", app.proxyConfig.type)
                    put("username", app.proxyConfig.username)
                    put("password", app.proxyConfig.password)
                    put("wireguardConfPath", app.proxyConfig.wireguardConfPath)
                })
            }
            arr.put(obj)
        }
        context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
            .edit()
            .putString(KEY_SLOTS, arr.toString())
            .apply()
    }

    private fun load(context: Context) {
        slots.clear()
        val raw = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
            .getString(KEY_SLOTS, null) ?: return
        try {
            val arr = JSONArray(raw)
            for (i in 0 until arr.length()) {
                val obj = arr.getJSONObject(i)
                val d = obj.getJSONObject("device")
                val p = obj.getJSONObject("proxy")
                slots.add(
                    ClonedApp(
                        id = obj.getString("id"),
                        userId = obj.getInt("userId"),
                        packageName = obj.getString("packageName"),
                        label = obj.getString("label"),
                        isRunning = obj.optBoolean("isRunning", false),
                        deviceProfile = DeviceProfile(
                            androidId = d.getString("androidId"),
                            brand = d.getString("brand"),
                            model = d.getString("model"),
                            device = d.getString("device"),
                            fingerprint = d.getString("fingerprint"),
                            macAddress = d.getString("macAddress"),
                            locale = d.optString("locale", "id_ID"),
                            timeZone = d.optString("timeZone", "Asia/Makassar")
                        ),
                        proxyConfig = ProxyConfig(
                            host = p.optString("host", "127.0.0.1"),
                            port = p.optInt("port", 1081 + i),
                            type = p.optString("type", "SOCKS5"),
                            username = p.optString("username", ""),
                            password = p.optString("password", ""),
                            wireguardConfPath = p.optString("wireguardConfPath", "")
                        )
                    )
                )
            }
        } catch (_: Exception) {
            slots.clear()
        }
    }
}
