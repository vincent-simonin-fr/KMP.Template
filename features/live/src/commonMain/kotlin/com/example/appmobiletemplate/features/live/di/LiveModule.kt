package com.example.appmobiletemplate.features.live.di

import com.example.appmobiletemplate.features.live.data.LiveApi
import com.example.appmobiletemplate.features.live.data.StationRepositoryImpl
import com.example.appmobiletemplate.features.live.domain.StationRepository
import com.example.appmobiletemplate.features.live.ui.LiveViewModel
import org.koin.core.module.dsl.bind
import org.koin.core.module.dsl.factoryOf
import org.koin.core.module.dsl.viewModelOf
import org.koin.dsl.module

val liveModule = module {
    factoryOf(::LiveApi)
    // Le ViewModel demande l'interface StationRepository : bind dit à Koin de fournir l'implémentation
    factoryOf(::StationRepositoryImpl) { bind<StationRepository>() }
    viewModelOf(::LiveViewModel)
}
