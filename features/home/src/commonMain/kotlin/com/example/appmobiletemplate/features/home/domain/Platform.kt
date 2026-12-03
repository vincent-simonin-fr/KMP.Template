package com.example.appmobiletemplate.features.home.domain

// Implémentée une fois par plateforme (androidMain, iosMain) et fournie par Koin (di/HomePlatformModule).
interface Platform {
    val name: String
    val model: String
}
