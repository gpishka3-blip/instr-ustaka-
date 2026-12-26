package com.ustaka.toolbox.bluetooth

/** Pure offline decoders for standard ELM327 / OBD-II responses (compatible with GM/Chevrolet CAN). */
object ObdDecoder {
    private val voltageRegex = Regex("""(\d{1,2}[.,]\d{1,2})\s*V?""", RegexOption.IGNORE_CASE)

    private fun extractBytes(raw: String, prefix: String): List<Int>? {
        val cleaned = raw.uppercase().replace(Regex("[^0-9A-F]"), "")
        val idx = cleaned.indexOf(prefix.uppercase())
        if (idx < 0) return null
        val data = cleaned.substring(idx + prefix.length)
        if (data.length < 2) return null
        return data.chunked(2).mapNotNull { chunk ->
            if (chunk.length == 2) chunk.toIntOrNull(16) else null
        }
    }

    /** Mode 01 PID 04 -> Calculated Engine Load % = A * 100 / 255 */
    fun parseEngineLoadPercent(raw: String): Int? =
        extractBytes(raw, "4104")?.firstOrNull()?.let { (it * 100) / 255 }

    /** Mode 01 PID 05 -> Coolant temp °C = A - 40 */
    fun parseCoolantTempC(raw: String): Int? =
        extractBytes(raw, "4105")?.firstOrNull()?.minus(40)

    /** Mode 01 PID 06 -> Short-Term Fuel Trim % = (A - 128) * 100 / 128 */
    fun parseStftPercent(raw: String): Double? =
        extractBytes(raw, "4106")?.firstOrNull()?.let { ((it - 128) * 100.0) / 128.0 }

    /** Mode 01 PID 07 -> Long-Term Fuel Trim % = (A - 128) * 100 / 128 */
    fun parseLtftPercent(raw: String): Double? =
        extractBytes(raw, "4107")?.firstOrNull()?.let { ((it - 128) * 100.0) / 128.0 }

    /** Mode 01 PID 0B -> Intake Manifold Absolute Pressure kPa = A */
    fun parseMapKpa(raw: String): Int? =
        extractBytes(raw, "410B")?.firstOrNull()

    /** Mode 01 PID 0C -> RPM = ((A*256)+B)/4 */
    fun parseRpm(raw: String): Int? {
        val bytes = extractBytes(raw, "410C") ?: return null
        if (bytes.size < 2) return null
        return ((bytes[0] * 256) + bytes[1]) / 4
    }

    /** Mode 01 PID 0D -> Speed km/h = A */
    fun parseSpeedKmh(raw: String): Int? =
        extractBytes(raw, "410D")?.firstOrNull()

    /** Mode 01 PID 0F -> Intake air temp °C = A - 40 */
    fun parseIntakeTempC(raw: String): Int? =
        extractBytes(raw, "410F")?.firstOrNull()?.minus(40)

    /** Mode 01 PID 11 -> Throttle Position % = A * 100 / 255 */
    fun parseThrottlePercent(raw: String): Int? =
        extractBytes(raw, "4111")?.firstOrNull()?.let { (it * 100) / 255 }

    /** ATRV -> Battery voltage e.g. "12.6V" */
    fun parseBatteryVoltage(raw: String): String? {
        val match = voltageRegex.find(raw)
        return match?.groupValues?.get(1)?.replace(',', '.')?.let { "$it В" }
    }

    /** ATDPN -> Human-readable protocol name */
    fun parseProtocolCode(raw: String): String {
        val code = raw.uppercase().replace("A", "").trim().take(1)
        return when (code) {
            "6" -> "ISO 15765-4 CAN (11/500) — стандарт GM/Chevrolet"
            "7" -> "ISO 15765-4 CAN (29/500)"
            "8" -> "ISO 15765-4 CAN (11/250)"
            "9" -> "ISO 15765-4 CAN (29/250)"
            "4" -> "KWP2000 (5 baud init)"
            "5" -> "KWP2000 (fast init)"
            "3" -> "ISO 9141-2"
            "1" -> "SAE J1850 PWM"
            "2" -> "SAE J1850 VPW"
            else -> raw.ifBlank { "Автопоиск" }
        }
    }

    /** Mode 03 -> Stored DTC codes (P/C/B/U). */
    fun parseDtcCodes(raw: String): List<String> {
        val cleaned = raw.uppercase().replace(Regex("[^0-9A-F]"), "")
        val idx = cleaned.indexOf("43")
        if (idx < 0) return emptyList()
        val payload = cleaned.substring(idx + 2)
        val prefixes = arrayOf("P", "C", "B", "U")
        val codes = mutableListOf<String>()
        var pos = 0
        while (pos + 4 <= payload.length) {
            val word = payload.substring(pos, pos + 4)
            pos += 4
            if (word == "0000") continue
            val firstNibble = word[0].digitToIntOrNull(16) ?: continue
            val system = prefixes[(firstNibble shr 2) and 0x03]
            val secondDigit = (firstNibble and 0x03).toString()
            codes.add(system + secondDigit + word.substring(1))
        }
        return codes.distinct()
    }
}
