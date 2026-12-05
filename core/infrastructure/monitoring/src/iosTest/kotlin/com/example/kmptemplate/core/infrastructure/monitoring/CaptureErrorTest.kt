package com.example.kmptemplate.core.infrastructure.monitoring

import kotlin.test.Test
import kotlin.test.assertTrue
import kotlin.time.Duration.Companion.milliseconds
import kotlin.time.measureTime

class CaptureErrorTest {

    // Sentry éteint (tests, copie du template sans DSN) : Sentry Cocoa construisait quand même l'événement
    // (pile symbolisée) avant de le jeter, ~0,7 s au premier appel et plus de 3 s sur la CI (délai de Turbine).
    @Test
    fun captureErrorCostsNothingWhileSentryIsOff() {
        val duration = measureTime { captureError(IllegalStateException("test")) }
        assertTrue(duration < 100.milliseconds, "captureError a pris $duration")
    }
}
