package com.example.appmobiletemplate.features.home.ui

// Tout ce que l'écran Home affiche. Immuable : on le remplace avec copy().
data class HomeState(
    val showContent: Boolean = false,
    val greeting: String = "",
    val count: Int = 0,
)
