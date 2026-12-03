package com.example.kmptemplate

import androidx.activity.ComponentActivity
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.core.view.WindowCompat
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

// Les icônes des barres système suivent le thème de l'app (et ses changements), pas celui du téléphone.
@RunWith(AndroidJUnit4::class)
class SystemBarsStyleTest {
    @get:Rule
    val rule = createAndroidComposeRule<ComponentActivity>()

    private fun lightIcons(): Pair<Boolean, Boolean> = rule.activity.window.let {
        val controller = WindowCompat.getInsetsController(it, it.decorView)
        controller.isAppearanceLightStatusBars to controller.isAppearanceLightNavigationBars
    }

    @Test
    fun followsAppThemeBothWays() {
        var dark by mutableStateOf(true)
        rule.setContent { SystemBarsStyle(darkTheme = dark) }
        rule.runOnIdle { assertFalse(lightIcons().first || lightIcons().second) }
        dark = false
        rule.runOnIdle { assertTrue(lightIcons().first && lightIcons().second) }
        dark = true
        rule.runOnIdle { assertFalse(lightIcons().first || lightIcons().second) }
    }
}
