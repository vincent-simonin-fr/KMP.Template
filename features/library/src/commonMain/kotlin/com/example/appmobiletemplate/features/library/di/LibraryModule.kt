package com.example.appmobiletemplate.features.library.di

import com.example.appmobiletemplate.features.library.ui.LibraryViewModel
import org.koin.core.module.dsl.viewModelOf
import org.koin.dsl.module

val libraryModule = module {
    viewModelOf(::LibraryViewModel)
}
