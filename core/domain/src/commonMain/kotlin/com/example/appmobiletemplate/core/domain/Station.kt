package com.example.appmobiletemplate.core.domain

// Station telle que l'app la manipule. Dans core : partagée par Direct et Bibliothèque.
data class Station(
    val id: String,
    val name: String,
    val tags: List<String>,
    val logoUrl: String?,
)
