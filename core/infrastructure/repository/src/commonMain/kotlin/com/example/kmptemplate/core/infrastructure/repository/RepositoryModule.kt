package com.example.kmptemplate.core.infrastructure.repository

import com.example.kmptemplate.core.domain.FavoriteRepository
import com.example.kmptemplate.core.domain.SettingsRepository
import org.koin.core.module.dsl.bind
import org.koin.core.module.dsl.singleOf
import org.koin.dsl.module

// Repositories partagés entre features : single (une seule instance pour toute l'app).
val repositoryModule = module {
    singleOf(::FavoriteRepositoryImpl) { bind<FavoriteRepository>() }
    singleOf(::SettingsRepositoryImpl) { bind<SettingsRepository>() }
}
