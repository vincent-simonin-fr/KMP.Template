package com.example.kmptemplate.splash

import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.v2.runComposeUiTest
import io.github.alexzhirkevich.compottie.LottieComposition
import kmptemplate.app.generated.resources.Res
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlinx.coroutines.runBlocking
import org.jetbrains.compose.resources.ExperimentalResourceApi

// Le fichier Lottie se lit avec Compottie et dure exactement SplashTimeline.DURATION_MS (1,2 s, choix du
// développeur : le plus court possible). Sur iOS : la lecture passe par les classes graphiques de la plateforme,
// absentes d'un test JVM local Android, et demande le moteur graphique de Compose (runComposeUiTest).
@OptIn(ExperimentalTestApi::class)
class SplashAnimationTest {
    @OptIn(ExperimentalResourceApi::class)
    @Test
    fun lottieFileLastsAsLongAsTheSplash() = runComposeUiTest {
        val json = runBlocking { Res.readBytes("files/splash.json").decodeToString() }
        val composition = LottieComposition.parse(json)

        assertEquals(SplashTimeline.DURATION_MS.toLong(), composition.duration.inWholeMilliseconds)
    }
}
