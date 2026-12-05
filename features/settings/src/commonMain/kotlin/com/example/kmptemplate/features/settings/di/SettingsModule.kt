package com.example.kmptemplate.features.settings.di

import com.example.kmptemplate.features.settings.ui.SettingsViewModel
import org.koin.core.module.dsl.viewModel
import org.koin.dsl.module

// isDebug : build de debug, fourni au lancement (initKoin) ; seul le debug affiche le bouton d'erreur de test.
fun settingsModule(isDebug: Boolean) = module {
    viewModel { SettingsViewModel(get(), canSendTestError = isDebug) }
}
