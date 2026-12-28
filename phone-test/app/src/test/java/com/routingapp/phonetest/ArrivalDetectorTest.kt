package com.routingapp.phonetest

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ArrivalDetectorTest {
    private val d = ArrivalDetector()

    @Test fun parkedNearbyArrivesAfterEightSeconds() {
        for (t in 0L..7L) assertFalse(d.onFix(20f, 0f, 10f, t * 1000))
        assertTrue(d.onFix(20f, 0f, 10f, 8000))
    }

    @Test fun drivingPastDoesNotArrive() {
        for (t in 0L..20L) assertFalse(d.onFix(20f, 10f, 10f, t * 1000))
    }

    @Test fun waitingAtADistantLightDoesNotArrive() {
        for (t in 0L..60L) assertFalse(d.onFix(200f, 0f, 10f, t * 1000))
    }

    @Test fun movingAgainRestartsTheWait() {
        d.onFix(20f, 0f, 10f, 0)
        d.onFix(20f, 5f, 10f, 5000)
        assertFalse(d.onFix(20f, 0f, 10f, 9000))
        assertTrue(d.onFix(20f, 0f, 10f, 17000))
    }

    @Test fun vagueGpsIsIgnoredButDoesNotRestartTheWait() {
        assertFalse(d.onFix(20f, 0f, 10f, 0))
        assertFalse(d.onFix(300f, 0f, 200f, 4000))
        assertTrue(d.onFix(20f, 0f, 10f, 8000))
    }
}
