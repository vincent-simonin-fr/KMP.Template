package com.example.appmobiletemplate.features.home.domain

interface Platform {
    val name: String
    val model: String
}

expect fun getPlatform(): Platform