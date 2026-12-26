package com.ustaka.toolbox.bluetooth

/** Pure offline decoders for standard ELM327 / OBD-II responses. */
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

    /** Mode 01 PID 0C -> RPM = ((A*256)+B)/4 */
    fun parseRpm(raw: String): Int? {
        val bytes = extractBytes(raw, "410C") ?: return null
        if (bytes.size < 2) return null
        return ((bytes[0] * 256) + bytes[1]) / 4
    }

    /** Mode 01 PID 0D -> Speed km/h = A */
    fun parseSpeedKmh(raw: String): Int? {
        val bytes = extractBytes(raw, "410D") ?: return null
        return bytes.firstOrNull()
    }

    /** Mode 01 PID 05 -> Coolant temp °C = A - 40 */
    fun parseCoolantTempC(raw: String): Int? {
        val bytes = extractBytes(raw, "4105") ?: return null
        return bytes.firstOrNull()?.minus(40)
    }

    /** Mode 01 PID 0F -> Intake air temp °C = A - 40 */
    fun parseIntakeTempC(raw: String): Int? {
        val bytes = extractBytes(raw, "410F") ?: return null
        return bytes.firstOrNull()?.minus(40)
    }

    /** ATRV -> Battery voltage e.g. "12.6V" */
    fun parseBatteryVoltage(raw: String): String? {
        val match = voltageRegex.find(raw)
        return match?.groupValues?.get(1)?.replace(',', '.')?.let { "$it В" }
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
