package com.example.kmptemplate

import androidx.compose.ui.window.ComposeUIViewController
import com.example.kmptemplate.navigation.AppTab
import com.example.kmptemplate.navigation.TabNavigation
import platform.UIKit.UIViewController

// Racine Compose d'un onglet de la barre native iOS (Swift : TabViewControllerKt.TabViewController(tab:)).
// Nom en majuscule : il désigne un écran, comme le MainViewController de la doc Compose Multiplatform.
@Suppress("FunctionNaming")
fun TabViewController(tab: AppTab): UIViewController = ComposeUIViewController {
    AppRoot { TabNavigation(tab) }
}
