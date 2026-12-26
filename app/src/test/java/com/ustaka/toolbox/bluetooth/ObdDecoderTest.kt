package com.ustaka.toolbox.bluetooth

import org.junit.Assert.assertEquals
import org.junit.Test

class ObdDecoderTest {
    @Test fun decodesStandardPids() {
        assertEquals(800, ObdDecoder.parseRpm("41 0C 0C 80"))
        assertEquals(60, ObdDecoder.parseSpeedKmh("41 0D 3C"))
        assertEquals(90, ObdDecoder.parseCoolantTempC("41 05 82"))
        assertEquals(25, ObdDecoder.parseIntakeTempC("41 0F 41"))
        assertEquals("12.6 В", ObdDecoder.parseBatteryVoltage("12.6V"))
    }

    @Test fun decodesDtcCodes() {
        assertEquals(listOf("P0171", "P0300"), ObdDecoder.parseDtcCodes("43 01 71 03 00 00 00"))
    }
}
