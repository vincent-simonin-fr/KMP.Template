package com.example.kmptemplate

import android.graphics.Color
import androidx.activity.ComponentActivity
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.core.view.WindowCompat
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.example.kmptemplate.core.domain.ThemeMode
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

// Les icônes des barres système restent lisibles quand le thème de l'app diffère de celui du téléphone.
@RunWith(AndroidJUnit4::class)
class PlatformAppearanceTest {
    @get:Rule
    val rule = createAndroidComposeRule<ComponentActivity>()

    private var dark by mutableStateOf(true)

    private val controller
        get() = rule.activity.window.let { WindowCompat.getInsetsController(it, it.decorView) }

    // Comme MainActivity : bord à bord avant le contenu.
    @Before
    fun setUp() {
        rule.runOnUiThread { rule.activity.enableEdgeToEdge() }
        rule.setContent { PlatformAppearance(themeMode = ThemeMode.SYSTEM, darkTheme = dark) }
    }

    @Test
    fun statusBarFollowsAppTheme() {
        for (value in listOf(true, false, true)) {
            dark = value
            rule.runOnIdle { assertEquals(!value, controller.isAppearanceLightStatusBars) }
        }
    }

    // API 26 à 28 : enableEdgeToEdge peint le fond de la barre de navigation d'après le téléphone ;
    // ses icônes doivent contraster avec ce fond. API 29+ : fond transparent, elles suivent l'app.
    @Test
    fun navigationBarStaysReadable() {
        for (value in listOf(true, false, true)) {
            dark = value
            rule.runOnIdle {
                val background = rule.activity.window.navigationBarColor
                val expected = if (Color.alpha(background) > 0) {
                    Color.luminance(background) > 0.5f
                } else {
                    !value
                }
                assertEquals(expected, controller.isAppearanceLightNavigationBars)
            }
        }
    }
}
