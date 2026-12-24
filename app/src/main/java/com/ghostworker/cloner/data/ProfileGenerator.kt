package com.ghostworker.cloner.data

import kotlin.random.Random

object ProfileGenerator {
    private val templates = listOf(
        Triple("samsung", "SM-S928B", "e3q"),
        Triple("Xiaomi", "2311DRK48G", "duchamp"),
        Triple("OPPO", "CPH2581", "OP594DL1"),
        Triple("vivo", "V2308", "PD2308"),
        Triple("Google", "Pixel 8 Pro", "husky")
    )

    fun generateForSlot(userId: Int): DeviceProfile {
        val (brand, model, device) = templates[userId % templates.size]
        val hexChars = "0123456789abcdef"
        val androidId = (1..16).map { hexChars[Random.nextInt(hexChars.length)] }.joinToString("")
        val mac = (1..6).joinToString(":") {
            "%02X".format(Random.nextInt(0, 256))
        }
        return DeviceProfile(
            androidId = androidId,
            brand = brand,
            model = model,
            device = device,
            fingerprint = "$brand/$device/$device:14/UP1A.231005.007/release-keys",
            macAddress = mac
        )
    }
}
