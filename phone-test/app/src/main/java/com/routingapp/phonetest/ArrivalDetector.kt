package com.routingapp.phonetest

/** Decides that the driver has arrived: near the stop and stopped moving for a few seconds. */
class ArrivalDetector(
    private val radiusM: Float = 75f,
    private val maxSpeedMps: Float = 1.5f,
    private val maxAccuracyM: Float = 50f,
    private val dwellMs: Long = 8_000,
) {
    private var since: Long? = null

    fun reset() {
        since = null
    }

    /** Feed every GPS fix. [timeMs] must be a clock that never jumps. */
    fun onFix(distanceM: Float, speedMps: Float, accuracyM: Float, timeMs: Long): Boolean {
        if (accuracyM > maxAccuracyM) return false // too vague to count either way
        if (distanceM > radiusM || speedMps > maxSpeedMps) {
            since = null
            return false
        }
        val start = since ?: timeMs.also { since = it }
        return timeMs - start >= dwellMs
    }
}
