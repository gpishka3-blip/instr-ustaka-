package com.ustaka.toolbox.domain

import org.junit.Assert.assertEquals
import org.junit.Test

class CalculationsTest {
    @Test fun roomAreaAndVolume() {
        assertEquals(20.0, Calculations.area(4.0, 5.0), 0.0001)
        assertEquals(56.0, Calculations.volume(4.0, 5.0, 2.8), 0.0001)
    }
    @Test fun wallArea() { assertEquals(50.4, Calculations.wallArea(4.0, 5.0, 2.8), 0.0001) }
    @Test fun materialWaste() { assertEquals(22.0, Calculations.withWaste(20.0, 10.0), 0.0001) }
    @Test fun currentCalculation() { assertEquals(10.0, Calculations.cableCurrent(2300.0, 230.0)!!, 0.0001) }
}
