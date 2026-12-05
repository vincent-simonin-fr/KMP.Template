package com.example.kmptemplate

import android.os.Build
import android.os.Bundle
import android.provider.Settings
import android.view.View
import android.view.ViewTreeObserver
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import com.example.kmptemplate.splash.SplashOverlay

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)

        // Splash au premier écran du processus seulement (lancement à froid) : ni après une rotation, ni au
        // retour dans une app restée en mémoire.
        var splash by mutableStateOf(!splashPlayed)
        splashPlayed = true
        var ready = !splash
        // Garde l'écran système (fond noir, anneau immobile) tant que la première image du splash n'est pas prête :
        // pas d'écran vide entre les deux (doc « Splash screens », garder l'écran plus longtemps).
        val content = findViewById<View>(android.R.id.content)
        content.viewTreeObserver.addOnPreDrawListener(object : ViewTreeObserver.OnPreDrawListener {
            override fun onPreDraw(): Boolean {
                if (ready) content.viewTreeObserver.removeOnPreDrawListener(this)
                return ready
            }
        })
        // Android 12+ : sans ce rappel, l'écran système sort en fondu et laisse voir du noir. Le retirer d'un coup
        // passe sans raccord visible au splash animé, dont la première image est identique (doc « SplashScreen »).
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            splashScreen.setOnExitAnimationListener { it.remove() }
        }

        // La racine de setContent empile ses enfants dans l'ordre : le splash est dessiné par-dessus l'app.
        setContent {
            App()
            if (splash) {
                SplashOverlay(
                    reduceMotion = animationsOff(),
                    onReady = { ready = true },
                    onFinish = { splash = false }
                )
            }
        }
    }

    // Réglage « Supprimer les animations » (Accessibilité) ou options pour les développeurs à 0.
    private fun animationsOff() =
        Settings.Global.getFloat(contentResolver, Settings.Global.ANIMATOR_DURATION_SCALE, 1f) == 0f

    private companion object {
        var splashPlayed = false
    }
}
