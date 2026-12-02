package com.example.appmobiletemplate.features.home.domain

class Greeting {
    private val platform = getPlatform()

    fun greet(): String {
        return sayHello("${platform.name}  ${platform.model}")
    }
}