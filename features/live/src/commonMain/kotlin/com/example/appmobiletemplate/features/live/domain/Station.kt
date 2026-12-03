package com.example.appmobiletemplate.features.live.domain

// Station telle que l'app la manipule, indépendante du format de l'API.
data class Station(
    val id: String,
    val name: String,
    val tags: List<String>,
    val logoUrl: String?,
)
