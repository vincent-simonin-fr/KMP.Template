package com.example.appmobiletemplate.features.home.domain

interface Platform {
    val name: String
}

expect fun getPlatform(): Platform