package com.ustaka.toolbox.bluetooth

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ObdDecoderTest {
    @Test fun decodesStandardPids() {
        assertEquals(800, ObdDecoder.parseRpm("41 0C 0C 80"))
        assertEquals(60, ObdDecoder.parseSpeedKmh("41 0D 3C"))
        assertEquals(90, ObdDecoder.parseCoolantTempC("41 05 82"))
        assertEquals(25, ObdDecoder.parseIntakeTempC("41 0F 41"))
        assertEquals(50, ObdDecoder.parseEngineLoadPercent("41 04 80"))
        assertEquals(0.0, ObdDecoder.parseStftPercent("41 06 80")!!, 0.01)
        assertEquals(12.5, ObdDecoder.parseLtftPercent("41 07 90")!!, 0.01)
        assertEquals(35, ObdDecoder.parseMapKpa("41 0B 23"))
        assertEquals(20, ObdDecoder.parseThrottlePercent("41 11 33"))
        assertEquals("12.6 В", ObdDecoder.parseBatteryVoltage("12.6V"))
    }

    @Test fun decodesDtcCodesAndCatalog() {
        val codes = ObdDecoder.parseDtcCodes("43 01 71 03 00 00 00")
        assertEquals(listOf("P0171", "P0300"), codes)
        assertTrue(GmDtcCatalog.isKnown("P0171"))
        assertTrue(GmDtcCatalog.isKnown("P0597"))
    }
}
