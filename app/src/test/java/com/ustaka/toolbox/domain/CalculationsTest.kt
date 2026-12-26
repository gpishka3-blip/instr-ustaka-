package com.ustaka.toolbox.domain

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Test

class CalculationsTest {
    @Test fun parseDecimalCommaAndDot() {
        assertEquals(2.8, Calculations.parseDecimal("2,8")!!, 0.0001)
        assertEquals(2.8, Calculations.parseDecimal(" 2.8 ")!!, 0.0001)
        assertNull(Calculations.parseDecimal(""))
    }

    @Test fun roomAreaVolumeAndWalls() {
        assertEquals(20.0, Calculations.area(4.0, 5.0), 0.0001)
        assertEquals(56.0, Calculations.volume(4.0, 5.0, 2.8), 0.0001)
        assertEquals(50.4, Calculations.wallArea(4.0, 5.0, 2.8), 0.0001)
        assertEquals(44.4, Calculations.wallAreaNet(4.0, 5.0, 2.8, 6.0), 0.0001)
        assertEquals(7, Calculations.baseboardBars(18.0, 0.9, 2.5))
    }

    @Test fun materialWasteTilesAndPaint() {
        assertEquals(22.0, Calculations.withWaste(20.0, 10.0), 0.0001)
        assertEquals(55, Calculations.tilesNeeded(18.0, 60.0, 60.0, 10.0))
        assertNotNull(Calculations.paintLiters(50.0, 10.0, 2, 10.0))
        assertEquals(11.0, Calculations.paintLiters(50.0, 10.0, 2, 10.0)!!, 0.0001)
    }

    @Test fun electricalCalculations() {
        assertEquals(10.0, Calculations.cableCurrent(2300.0, 230.0)!!, 0.0001)
        assertEquals(2.5, Calculations.recommendedCopperSectionMm2(15.0), 0.0001)
        assertEquals("B16 / C16 А", Calculations.recommendedBreakerLabel(2.5))
        val r = Calculations.copperResistanceOhmPerKm(2.5)!!
        assertEquals(3.5, Calculations.voltageDropSinglePhase(10.0, 25.0, r), 0.001)
        assertNotNull(Calculations.cableCurrentThreePhase(11000.0, 380.0, 0.85))
    }

    @Test fun roofSlopeAndDiagonal() {
        assertEquals(45.0, Calculations.roofSlopeDegrees(3.0, 3.0)!!, 0.01)
        assertEquals(100.0, Calculations.angleToPercent(45.0), 0.1)
        assertEquals(1000.0, Calculations.angleToMmPerM(45.0), 1.0)
        assertEquals(5.0, Calculations.rafterLength(3.0, 4.0), 0.0001)
        assertEquals(5.0, Calculations.diagonal(3.0, 4.0), 0.0001)
        assertEquals(10.0, Calculations.diagonalDeviationMm(5.0, 5.01), 0.01)
    }
}
