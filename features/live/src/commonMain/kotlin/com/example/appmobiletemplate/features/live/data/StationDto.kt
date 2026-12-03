package com.example.appmobiletemplate.features.live.data

import kotlinx.serialization.Serializable

// Station telle que renvoyée par l'API Radio Browser (JSON). Seuls les champs utilisés sont déclarés.
@Serializable
data class StationDto(
    val stationuuid: String,
    val name: String,
    val tags: String = "",
    val favicon: String = "",
)
