package com.example.kmptemplate.features.home.di

import com.example.kmptemplate.features.home.domain.AndroidPlatform
import com.example.kmptemplate.features.home.domain.Platform
import org.koin.dsl.module

actual val homePlatformModule = module {
    single<Platform> { AndroidPlatform() }
}
