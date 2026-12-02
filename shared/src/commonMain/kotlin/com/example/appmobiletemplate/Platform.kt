package com.example.appmobiletemplate

interface Platform {
    val name: String
}

expect fun getPlatform(): Platform