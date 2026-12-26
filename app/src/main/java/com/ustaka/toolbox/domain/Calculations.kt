package com.ustaka.toolbox.domain

import kotlin.math.atan
import kotlin.math.ceil
import kotlin.math.hypot
import kotlin.math.sqrt

/**
 * Pure offline engineering calculations. All inputs are SI units unless noted otherwise.
 * Use [parseDecimal] for user input so both comma (2,8) and dot (2.8) keyboards work.
 */
object Calculations {
    fun parseDecimal(raw: String): Double? {
        val normalized = raw.trim().replace(" ", "").replace(',', '.')
        if (normalized.isEmpty()) return null
        return normalized.toDoubleOrNull()
    }

    fun area(lengthM: Double, widthM: Double): Double =
        lengthM.coerceAtLeast(0.0) * widthM.coerceAtLeast(0.0)

    fun perimeter(lengthM: Double, widthM: Double): Double =
        2.0 * (lengthM.coerceAtLeast(0.0) + widthM.coerceAtLeast(0.0))

    fun volume(lengthM: Double, widthM: Double, heightM: Double): Double =
        area(lengthM, widthM) * heightM.coerceAtLeast(0.0)

    fun wallArea(lengthM: Double, widthM: Double, heightM: Double): Double =
        perimeter(lengthM, widthM) * heightM.coerceAtLeast(0.0)

    fun wallAreaNet(lengthM: Double, widthM: Double, heightM: Double, openingsAreaM2: Double): Double =
        (wallArea(lengthM, widthM, heightM) - openingsAreaM2.coerceAtLeast(0.0)).coerceAtLeast(0.0)

    fun withWaste(quantity: Double, percent: Double): Double =
        quantity.coerceAtLeast(0.0) * (1.0 + percent.coerceIn(0.0, 100.0) / 100.0)

    fun tilesNeeded(areaM2: Double, tileWidthCm: Double, tileLengthCm: Double, wastePercent: Double): Int? {
        val wM = tileWidthCm / 100.0
        val lM = tileLengthCm / 100.0
        val oneTileArea = wM * lM
        if (oneTileArea <= 0.0) return null
        val totalArea = withWaste(areaM2, wastePercent)
        return ceil((totalArea / oneTileArea) - 1e-9).toInt()
    }

    fun paintLiters(areaM2: Double, coverageM2PerLiter: Double, coats: Int, wastePercent: Double = 10.0): Double? {
        if (coverageM2PerLiter <= 0.0 || coats <= 0) return null
        val totalArea = areaM2.coerceAtLeast(0.0) * coats
        return withWaste(totalArea / coverageM2PerLiter, wastePercent)
    }

    fun cableCurrent(powerW: Double, voltageV: Double, powerFactor: Double = 1.0): Double? =
        if (voltageV <= 0.0 || powerFactor <= 0.0) null
        else powerW.coerceAtLeast(0.0) / (voltageV * powerFactor)

    /**
     * Approximate single-phase copper cable voltage drop in Volts.
     * Standard copper resistivity rho ≈ 0.0175 Ohm*mm²/m -> R(Ohm/km) ≈ 17.5 / crossSectionMm2.
     */
    fun copperResistanceOhmPerKm(crossSectionMm2: Double): Double? =
        if (crossSectionMm2 <= 0.0) null else 17.5 / crossSectionMm2

    fun voltageDropSinglePhase(currentA: Double, lengthM: Double, resistanceOhmPerKm: Double): Double =
        2.0 * currentA.coerceAtLeast(0.0) * lengthM.coerceAtLeast(0.0) * resistanceOhmPerKm.coerceAtLeast(0.0) / 1000.0

    fun recommendedCopperSectionMm2(currentA: Double): Double = when {
        currentA <= 10.0 -> 1.5
        currentA <= 16.0 -> 2.5
        currentA <= 25.0 -> 4.0
        currentA <= 32.0 -> 6.0
        currentA <= 40.0 -> 10.0
        currentA <= 63.0 -> 16.0
        else -> 25.0
    }

    fun roofSlopeDegrees(riseM: Double, runM: Double): Double? =
        if (runM <= 0.0) null else Math.toDegrees(atan(riseM.coerceAtLeast(0.0) / runM))

    fun rafterLength(riseM: Double, runM: Double, overhangM: Double = 0.0): Double =
        hypot(riseM.coerceAtLeast(0.0), runM.coerceAtLeast(0.0)) + overhangM.coerceAtLeast(0.0)

    fun diagonal(lengthM: Double, widthM: Double): Double =
        sqrt(lengthM.coerceAtLeast(0.0) * lengthM.coerceAtLeast(0.0) +
            widthM.coerceAtLeast(0.0) * widthM.coerceAtLeast(0.0))

    fun diagonalDeviationMm(expectedDiagM: Double, measuredDiagM: Double): Double =
        kotlin.math.abs(expectedDiagM - measuredDiagM) * 1000.0
}
