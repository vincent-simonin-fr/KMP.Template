package com.example.appmobiletemplate.core.infrastructure.database.converter

// Les tags sont stockés en une seule colonne "news,talk" (stations et favoris) : une seule façon de les relire.
fun String.toTagList(): List<String> = split(",").map { it.trim() }.filter { it.isNotEmpty() }

fun List<String>.toTagsColumn(): String = joinToString(",")
