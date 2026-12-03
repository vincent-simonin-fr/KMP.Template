package com.example.appmobiletemplate.features.live.data

import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.request.get
import io.ktor.client.request.parameter

// Appels HTTP de la feature Direct vers l'API Radio Browser (https://api.radio-browser.info).
class LiveApi(private val client: HttpClient) {

    // Stations françaises les plus votées, sans les flux signalés en panne.
    suspend fun topStations(): List<StationDto> = client.get("$BASE_URL/json/stations/search") {
        parameter("countrycode", "FR")
        parameter("order", "votes")
        parameter("reverse", true)
        parameter("hidebroken", true)
        parameter("limit", STATION_LIMIT)
    }.body()

    private companion object {
        // shortcut: serveur fixe ; Radio Browser recommande de choisir un serveur via all.api.radio-browser.info
        const val BASE_URL = "https://de1.api.radio-browser.info"
        const val STATION_LIMIT = 30
    }
}
