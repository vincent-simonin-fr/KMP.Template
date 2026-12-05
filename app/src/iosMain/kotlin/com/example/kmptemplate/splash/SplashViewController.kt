package com.example.kmptemplate.splash

import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.window.ComposeUIViewController
import platform.UIKit.UIAccessibilityIsReduceMotionEnabled
import platform.UIKit.UIViewController

// Splash posé par iOSApp.swift par-dessus la barre d'onglets native, retiré à onFinish. Fond transparent
// (opaque = false, doc « What's new in Compose Multiplatform 1.6.0 ») : le fondu de sortie découvre les onglets.
// Nom en majuscule : il désigne un écran, comme TabViewController. opaque est expérimental en Compose 1.13.
@OptIn(ExperimentalComposeUiApi::class)
@Suppress("FunctionNaming")
fun SplashViewController(onFinish: () -> Unit): UIViewController =
    ComposeUIViewController(configure = { opaque = false }) {
        SplashOverlay(
            reduceMotion = UIAccessibilityIsReduceMotionEnabled(),
            onReady = {},
            onFinish = onFinish
        )
    }
