package com.ustaka.toolbox.domain

/**
 * Pure Kotlin formulas for 12V / 24V automotive electrical diagnostics and repairs:
 * copper wire voltage drop, minimum wire gauge recommendation, and fuse rating.
 */
object AutoElectricCalc {
    private const val COPPER_RESISTIVITY = 0.0175 // Ohm * mm^2 / m

    val standardSectionsMm2 = listOf(0.5, 0.75, 1.0, 1.5, 2.5, 4.0, 6.0, 10.0, 16.0, 25.0)
    val standardFusesA = listOf(5, 7, 10, 15, 20, 25, 30, 40, 50, 60, 80, 100)

    /** Round-trip voltage drop (positive + ground return = 2 * lengthMeters). */
    fun voltageDropV(currentA: Double, lengthMeters: Double, sectionMm2: Double): Double {
        if (currentA <= 0 || lengthMeters <= 0 || sectionMm2 <= 0) return 0.0
        return (2.0 * currentA * lengthMeters * COPPER_RESISTIVITY) / sectionMm2
    }

    fun voltageDropPercent(systemVolts: Double, dropV: Double): Double {
        if (systemVolts <= 0) return 0.0
        return (dropV / systemVolts) * 100.0
    }

    /** Recommends smallest standard copper wire keeping drop <= maxDropPercent (usually 3% for lights/ECU, 5% general). */
    fun recommendedSectionMm2(
        systemVolts: Double,
        currentA: Double,
        lengthMeters: Double,
        maxDropPercent: Double = 3.0
    ): Double {
        if (systemVolts <= 0 || currentA <= 0 || lengthMeters <= 0) return standardSectionsMm2.first()
        val maxDropV = systemVolts * (maxDropPercent / 100.0)
        val byDrop = (2.0 * currentA * lengthMeters * COPPER_RESISTIVITY) / maxDropV
        // Also respect safe continuous thermal current (~7 A per mm^2 for automotive harness bundles)
        val byThermal = currentA / 7.0
        val needed = maxOf(byDrop, byThermal)
        return standardSectionsMm2.firstOrNull { it >= needed } ?: standardSectionsMm2.last()
    }

    /** Recommends automotive blade/midi fuse at ~125% of continuous load current. */
    fun recommendedFuseA(currentA: Double): Int {
        if (currentA <= 0) return standardFusesA.first()
        val target = currentA * 1.25
        return standardFusesA.firstOrNull { it >= target } ?: standardFusesA.last()
    }
}
