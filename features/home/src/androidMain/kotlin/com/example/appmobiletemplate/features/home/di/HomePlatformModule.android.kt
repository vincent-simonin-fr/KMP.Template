package com.example.appmobiletemplate.features.home.di

import com.example.appmobiletemplate.features.home.domain.AndroidPlatform
import com.example.appmobiletemplate.features.home.domain.Platform
import org.koin.dsl.module

actual val homePlatformModule = module {
    single<Platform> { AndroidPlatform() }
}
