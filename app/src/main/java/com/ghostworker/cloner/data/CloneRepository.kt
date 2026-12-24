package com.ghostworker.cloner.data

object CloneRepository {
    private val slots = mutableListOf<ClonedApp>()

    fun getAll(): List<ClonedApp> = slots.toList()

    fun addClone(packageName: String, baseLabel: String): ClonedApp {
        val userId = slots.size
        val slotNumber = userId + 1
        val app = ClonedApp(
            id = "${packageName}_u$userId",
            userId = userId,
            packageName = packageName,
            label = "${baseLabel}$slotNumber",
            deviceProfile = ProfileGenerator.generateForSlot(userId),
            proxyConfig = ProxyConfig(port = 1081 + userId)
        )
        slots.add(app)
        return app
    }

    fun clearAllCache() {
        slots.forEachIndexed { index, app ->
            slots[index] = app.copy(isRunning = false)
        }
    }
}
