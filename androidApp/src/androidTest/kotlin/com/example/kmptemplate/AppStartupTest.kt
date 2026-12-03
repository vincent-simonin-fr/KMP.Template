package com.example.kmptemplate

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

// L'app réelle (Application + MainActivity) démarre sans crash et affiche l'onglet Accueil.
@RunWith(AndroidJUnit4::class)
class AppStartupTest {
    @get:Rule
    val rule = createAndroidComposeRule<MainActivity>()

    @Test
    fun homeTabIsShown() {
        rule.onNodeWithText("Accueil").assertIsDisplayed()
    }
}
