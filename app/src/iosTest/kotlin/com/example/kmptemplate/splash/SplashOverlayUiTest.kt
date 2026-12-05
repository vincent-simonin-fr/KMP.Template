package com.example.kmptemplate.splash

import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.v2.runComposeUiTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

// Compose UI test (iOS seulement, comme les autres tests d'interface de app) : le splash affiche le nom,
// prévient quand il est prêt, puis se termine après sa durée ; il est sauté si les animations sont réduites.
@OptIn(ExperimentalTestApi::class)
class SplashOverlayUiTest {
    @Test
    fun showsNameThenFinishesAfterItsDuration() = runComposeUiTest {
        var ready = false
        var finished = false
        mainClock.autoAdvance = false
        setContent {
            SplashOverlay(
                reduceMotion = false,
                onReady = { ready = true },
                onFinish = { finished = true }
            )
        }

        waitUntil(timeoutMillis = 5_000) { ready } // lecture du JSON hors du fil principal
        onNodeWithText("KMPTemplate").assertExists()
        mainClock.advanceTimeBy(SplashTimeline.DURATION_MS.toLong() - 100)
        assertEquals(false, finished, "terminé avant 1,2 s")
        mainClock.advanceTimeBy(200)
        assertTrue(finished, "pas terminé après 1,2 s")
    }

    @Test
    fun finishesAtOnceWhenMotionIsReduced() = runComposeUiTest {
        var finished = false
        setContent {
            SplashOverlay(
                reduceMotion = true,
                onReady = {},
                onFinish = { finished = true }
            )
        }

        waitForIdle()
        assertTrue(finished)
        onNodeWithText("KMPTemplate").assertDoesNotExist()
    }
}
