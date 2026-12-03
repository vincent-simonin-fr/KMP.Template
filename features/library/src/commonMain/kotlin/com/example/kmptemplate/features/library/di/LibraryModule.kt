package com.example.kmptemplate.features.library.di

import com.example.kmptemplate.features.library.ui.LibraryViewModel
import org.koin.core.module.dsl.viewModelOf
import org.koin.dsl.module

val libraryModule = module {
    viewModelOf(::LibraryViewModel)
}
