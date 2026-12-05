package com.example.kmptemplate.splash

import kotlin.test.Test
import kotlin.test.assertEquals

// Chronologie du splash (1,2 s) : le nom sort du flou entre 0,15 et 0,55 s, le fond s'efface entre 0,75 et
// 1,2 s pour découvrir les onglets. Progression = temps / 1,2 s.
class SplashTimelineTest {
    @Test
    fun backgroundStaysOpaqueUntilExitThenClears() {
        assertEquals(1f, SplashTimeline.backgroundAlpha(progress = 0f), TOLERANCE)
        assertEquals(1f, SplashTimeline.backgroundAlpha(progress = 0.75f / 1.2f), TOLERANCE)
        assertEquals(0f, SplashTimeline.backgroundAlpha(progress = 1f), TOLERANCE)
    }

    @Test
    fun wordmarkRevealsBetweenFifteenAndFiftyFiveHundredths() {
        assertEquals(0f, SplashTimeline.wordmarkReveal(progress = 0.15f / 1.2f), TOLERANCE)
        assertEquals(1f, SplashTimeline.wordmarkReveal(progress = 0.55f / 1.2f), TOLERANCE)
        assertEquals(1f, SplashTimeline.wordmarkReveal(progress = 1f), TOLERANCE)
    }

    private companion object {
        const val TOLERANCE = 0.001f
    }
}
