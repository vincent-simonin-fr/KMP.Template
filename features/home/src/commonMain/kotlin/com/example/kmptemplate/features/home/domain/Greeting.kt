package com.example.kmptemplate.features.home.domain

// Reçoit la plateforme par son constructeur : Koin fournit AndroidPlatform ou IOSPlatform.
class Greeting(private val platform: Platform) {

    fun greet(): String = "Hello, ${platform.name}  ${platform.model}!"
}
