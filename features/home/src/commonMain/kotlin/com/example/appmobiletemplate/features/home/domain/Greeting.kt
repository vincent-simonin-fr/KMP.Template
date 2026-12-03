package com.example.appmobiletemplate.features.home.domain

// Reçoit la plateforme par son constructeur : Koin fournit AndroidPlatform ou IOSPlatform.
class Greeting(private val platform: Platform) {

    fun greet(): String {
        return sayHello("${platform.name}  ${platform.model}")
    }
}