package com.example.kmptemplate.core.infrastructure.datastore

import com.example.kmptemplate.core.common.appSupportDirectory
import org.koin.core.module.Module
import org.koin.dsl.module

internal actual val dataStorePlatformModule: Module = module {
    single { createSettingsDataStore("${appSupportDirectory()}/$SETTINGS_FILE_NAME") }
}
