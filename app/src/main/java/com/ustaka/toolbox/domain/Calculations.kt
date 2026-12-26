package com.ustaka.toolbox.domain

import kotlin.math.sqrt

/** Pure offline calculations. Inputs are SI units unless noted otherwise. */
object Calculations {
    fun area(lengthM: Double, widthM: Double) = (lengthM.coerceAtLeast(0.0) * widthM.coerceAtLeast(0.0))
    fun volume(lengthM: Double, widthM: Double, heightM: Double) = area(lengthM, widthM) * heightM.coerceAtLeast(0.0)
    fun wallArea(lengthM: Double, widthM: Double, heightM: Double) = 2.0 * (lengthM.coerceAtLeast(0.0) + widthM.coerceAtLeast(0.0)) * heightM.coerceAtLeast(0.0)
    fun withWaste(quantity: Double, percent: Double) = quantity.coerceAtLeast(0.0) * (1.0 + percent.coerceIn(0.0, 100.0) / 100.0)
    fun cableCurrent(powerW: Double, voltageV: Double, powerFactor: Double = 1.0): Double? = if (voltageV <= 0 || powerFactor <= 0) null else powerW.coerceAtLeast(0.0) / (voltageV * powerFactor)
    fun voltageDropSinglePhase(currentA: Double, lengthM: Double, resistanceOhmPerKm: Double): Double = 2.0 * currentA.coerceAtLeast(0.0) * lengthM.coerceAtLeast(0.0) * resistanceOhmPerKm.coerceAtLeast(0.0) / 1000.0
    fun roofSlopeDegrees(riseM: Double, runM: Double): Double? = if (runM <= 0) null else Math.toDegrees(kotlin.math.atan(riseM / runM))
    fun diagonal(lengthM: Double, widthM: Double): Double = sqrt(lengthM * lengthM + widthM * widthM)
}
