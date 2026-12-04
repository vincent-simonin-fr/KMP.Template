package com.example.kmptemplate.navigation

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.getBoundsInRoot
import androidx.compose.ui.test.hasScrollAction
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performScrollToIndex
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.unit.dp
import com.example.kmptemplate.core.domain.Station
import com.example.kmptemplate.core.ui.LocalContentPadding
import com.example.kmptemplate.features.live.ui.LiveContent
import com.example.kmptemplate.features.live.ui.LiveState
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

// Le contenu défile sous les barres, mais la dernière station reste au-dessus de la marge reçue (barres comprises).
@OptIn(ExperimentalTestApi::class)
class ContentPaddingUiTest {
    @Test
    fun lastStationStaysAboveBottomPadding() = runComposeUiTest {
        val stations = (1..30).map {
            Station("$it", "Station $it", tags = emptyList(), logoUrl = null)
        }
        setContent {
            CompositionLocalProvider(LocalContentPadding provides PaddingValues(bottom = 120.dp)) {
                LiveContent(LiveState.Content(stations), onRetry = {}, onToggleFavorite = {})
            }
        }
        onNode(hasScrollAction()).performScrollToIndex(stations.lastIndex)

        val screenBottom = onRoot().getBoundsInRoot().bottom
        val lastBottom = onNodeWithText("Station 30").getBoundsInRoot().bottom
        assertTrue(
            lastBottom <= screenBottom - 120.dp,
            "bas de la dernière : $lastBottom, écran : $screenBottom"
        )
    }

    // Marge du Scaffold découpée une fois pour Android et iOS : le haut s'applique autour du contenu,
    // seuls le bas et les côtés vont aux écrans.
    @Test
    fun topIsAppliedAndOnlyBottomReachesScreens() = runComposeUiTest {
        var received = PaddingValues()
        setContent {
            ContentUnderBottomBar(PaddingValues(top = 60.dp, bottom = 100.dp)) { modifier ->
                received = LocalContentPadding.current
                Box(modifier.fillMaxSize().testTag("content"))
            }
        }
        assertEquals(60.dp, onNodeWithTag("content").getBoundsInRoot().top)
        assertEquals(0.dp, received.calculateTopPadding())
        assertEquals(100.dp, received.calculateBottomPadding())
    }
}
