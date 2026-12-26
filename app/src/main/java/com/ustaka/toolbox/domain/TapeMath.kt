package com.ustaka.toolbox.domain

import kotlin.math.abs
import kotlin.math.tan

/**
 * Pure Kotlin trigonometry for the camera-assisted inclinometer ruler (works on every Android device,
 * even without ARCore Depth). Angles in degrees relative to horizontal (0° = level, + = up, - = down).
 */
object TapeMath {
    /**
     * Vertical height between two aimed points from a known horizontal distance.
     * Example: aim bottom (-15°), aim top (+28°), distance 3.0 m -> height ≈ 2.40 m.
     */
    fun heightBetweenAnglesMeters(
        distanceMeters: Double,
        angleStartDeg: Double,
        angleEndDeg: Double
    ): Double {
        if (distanceMeters <= 0) return 0.0
        val a1 = angleStartDeg.coerceIn(-80.0, 80.0)
        val a2 = angleEndDeg.coerceIn(-80.0, 80.0)
        val r1 = Math.toRadians(a1)
        val r2 = Math.toRadians(a2)
        return abs(distanceMeters * (tan(r2) - tan(r1)))
    }

    /**
     * Horizontal distance to a point on the floor from the phone's eye/lens height.
     * Angle should be downward (negative or positive magnitude below horizon).
     */
    fun floorDistanceFromEyeHeightMeters(eyeHeightMeters: Double, downAngleDeg: Double): Double {
        val deg = abs(downAngleDeg).coerceIn(1.0, 85.0)
        if (eyeHeightMeters <= 0) return 0.0
        return eyeHeightMeters / tan(Math.toRadians(deg))
    }
}
