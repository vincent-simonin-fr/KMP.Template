package com.example.kmptemplate.splash

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.requiredSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.unit.dp
import com.example.kmptemplate.core.infrastructure.monitoring.captureError
import com.example.kmptemplate.core.ui.theme.AppTheme
import io.github.alexzhirkevich.compottie.CompottieException
import io.github.alexzhirkevich.compottie.LottieCompositionSpec
import io.github.alexzhirkevich.compottie.rememberLottieComposition
import io.github.alexzhirkevich.compottie.rememberLottiePainter
import kmptemplate.app.generated.resources.Res
import kmptemplate.app.generated.resources.app_name
import org.jetbrains.compose.resources.ExperimentalResourceApi
import org.jetbrains.compose.resources.stringResource

// Splash animé du lancement à froid (docs/specs/2026-12-05-splash-design.md) : posé par-dessus l'app
// (Android : MainActivity ; iOS : SplashViewController), il joue files/splash.json puis découvre les onglets.
// onReady : la première image est prête (Android garde son écran système jusque-là) ; onFinish : à retirer.
@OptIn(ExperimentalResourceApi::class)
@Composable
fun SplashOverlay(
    reduceMotion: Boolean,
    onReady: () -> Unit,
    onFinish: () -> Unit,
    modifier: Modifier = Modifier
) {
    // L'effet tourne une seule fois : il appelle toujours les derniers rappels reçus.
    val ready by rememberUpdatedState(onReady)
    val finish by rememberUpdatedState(onFinish)
    if (reduceMotion) {
        LaunchedEffect(Unit) {
            ready()
            finish()
        }
        return
    }
    val composition = rememberLottieComposition {
        LottieCompositionSpec.JsonString(Res.readBytes("files/splash.json").decodeToString())
    }
    val progress = remember { Animatable(0f) }
    LaunchedEffect(Unit) {
        val loaded = try {
            composition.await()
            true
        } catch (e: CompottieException) {
            // Fichier illisible : on passe directement à l'app plutôt que de bloquer le lancement.
            captureError(e)
            false
        }
        ready()
        if (loaded) progress.animateTo(1f, tween(SplashTimeline.DURATION_MS, easing = LinearEasing))
        finish()
    }
    val painter = rememberLottiePainter(
        composition = composition.value,
        progress = { progress.value }
    )
    SplashContent(painter, progress = { progress.value }, modifier)
}

// Dessin du splash à un instant donné : fond, animation Lottie au centre, nom en bas.
@Composable
private fun SplashContent(painter: Painter, progress: () -> Float, modifier: Modifier = Modifier) {
    AppTheme(darkTheme = true) {
        Box(
            modifier
                .fillMaxSize()
                .drawBehind {
                    drawRect(
                        Background,
                        alpha = SplashTimeline.backgroundAlpha(progress())
                    )
                }
                // Bloque les touches : les onglets, déjà dessinés dessous, ne les reçoivent pas.
                .pointerInput(Unit) {
                    awaitPointerEventScope {
                        while (true) awaitPointerEvent().changes.forEach { it.consume() }
                    }
                }
        ) {
            Image(
                painter,
                contentDescription = null,
                Modifier.align(Alignment.Center).requiredSize(LottieSize)
            )
            val reveal = SplashTimeline.wordmarkReveal(progress())
            Text(
                stringResource(Res.string.app_name),
                color = Color.White,
                style = MaterialTheme.typography.headlineMedium,
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .navigationBarsPadding()
                    .padding(bottom = 48.dp)
                    .blur(WordmarkBlur * (1 - reveal)) // sans effet avant Android 12 : fondu seul
                    .graphicsLayer { alpha = reveal * SplashTimeline.backgroundAlpha(progress()) }
            )
        }
    }
}

// Fond du logo (branding/logo.svg), aussi celui des écrans système de lancement : pas de flash au raccord.
private val Background = Color(0xFF0A0A0A)

// L'anneau mesure 200 des 800 unités du JSON. Sur l'écran système d'Android 12+, l'icône sans fond d'icône est
// dessinée sur 288 dp (doc « Splash screens ») pour son calque de 108 dp, où l'anneau en occupe 50 : 133 dp
// (mesuré sur émulateur). Même taille ici, × 4 pour le JSON.
private val LottieSize = 533.dp
private val WordmarkBlur = 12.dp

internal object SplashTimeline {
    const val DURATION_MS = 1200

    // Le nom sort du flou entre 0,15 et 0,55 s.
    fun wordmarkReveal(progress: Float) = segment(progress, startMs = 150f, endMs = 550f)

    // Le fond s'efface entre 0,75 et 1,2 s : les onglets apparaissent.
    fun backgroundAlpha(progress: Float) = 1f - segment(progress, startMs = 750f, endMs = 1200f)

    private fun segment(progress: Float, startMs: Float, endMs: Float): Float {
        val fraction = ((progress * DURATION_MS - startMs) / (endMs - startMs)).coerceIn(0f, 1f)
        return FastOutSlowInEasing.transform(fraction)
    }
}
