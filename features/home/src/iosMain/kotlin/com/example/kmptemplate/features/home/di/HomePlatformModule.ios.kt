package com.example.kmptemplate.features.home.di

import com.example.kmptemplate.features.home.domain.IOSPlatform
import com.example.kmptemplate.features.home.domain.Platform
import org.koin.dsl.module

actual val homePlatformModule = module {
    single<Platform> { IOSPlatform() }
}
