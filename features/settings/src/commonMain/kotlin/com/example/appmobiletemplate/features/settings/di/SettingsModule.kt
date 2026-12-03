package com.example.appmobiletemplate.features.settings.di

import com.example.appmobiletemplate.features.settings.ui.SettingsViewModel
import org.koin.core.module.dsl.viewModelOf
import org.koin.dsl.module

val settingsModule = module {
    viewModelOf(::SettingsViewModel)
}
