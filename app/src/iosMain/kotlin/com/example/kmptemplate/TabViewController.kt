package com.example.kmptemplate

import androidx.compose.ui.window.ComposeUIViewController
import com.example.kmptemplate.navigation.AppTab
import com.example.kmptemplate.navigation.TabNavigation
import com.example.kmptemplate.navigation.TopBar
import platform.UIKit.UIViewController

// Racine Compose d'un onglet de la barre native iOS
// (Swift : TabViewControllerKt.TabViewController(tab:onTopBarChange:)) ; Swift dessine la barre reçue.
// Nom en majuscule : il désigne un écran, comme le MainViewController de la doc Compose Multiplatform.
@Suppress("FunctionNaming")
fun TabViewController(tab: AppTab, onTopBarChange: (TopBar?) -> Unit): UIViewController =
    ComposeUIViewController {
        AppRoot { TabNavigation(tab, onTopBarChange) }
    }
