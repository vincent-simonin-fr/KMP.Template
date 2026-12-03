package com.example.kmptemplate.features.home.di

import com.example.kmptemplate.features.home.domain.Greeting
import com.example.kmptemplate.features.home.ui.HomeViewModel
import org.koin.core.module.dsl.factoryOf
import org.koin.core.module.dsl.viewModelOf
import org.koin.dsl.module

// Ce que la feature Home fournit au conteneur Koin. app ne fait que lister ce module.
val homeModule = module {
    includes(homePlatformModule)
    viewModelOf(::HomeViewModel)
    factoryOf(::Greeting)
}
