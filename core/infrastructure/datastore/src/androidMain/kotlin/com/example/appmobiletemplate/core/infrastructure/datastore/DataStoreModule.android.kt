package com.example.appmobiletemplate.core.infrastructure.datastore

import android.content.Context
import org.koin.core.module.Module
import org.koin.dsl.module

internal actual val dataStorePlatformModule: Module = module {
    single {
        createSettingsDataStore(get<Context>().filesDir.resolve(SETTINGS_FILE_NAME).absolutePath)
    }
}
