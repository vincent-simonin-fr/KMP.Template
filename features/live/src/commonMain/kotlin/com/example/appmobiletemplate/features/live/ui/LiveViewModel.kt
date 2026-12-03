package com.example.appmobiletemplate.features.live.ui

import androidx.lifecycle.ViewModel
import com.example.appmobiletemplate.features.live.domain.StationRepository
import kotlinx.coroutines.CancellationException
import org.orbitmvi.orbit.OrbitContainerHost
import org.orbitmvi.orbit.viewmodel.orbitContainer

class LiveViewModel(
    private val repository: StationRepository,
) : ViewModel(), OrbitContainerHost<LiveState, LiveState, Nothing> {

    override val container = orbitContainer<LiveState, Nothing>(LiveState.Loading)

    init {
        load()
    }

    fun load() = intent {
        reduce { LiveState.Loading }
        val result = try {
            LiveState.Content(repository.topStations())
        } catch (e: CancellationException) {
            throw e // annulation normale (écran fermé) : à ne pas transformer en erreur
        } catch (e: Exception) {
            LiveState.Error(e.message ?: "Erreur réseau")
        }
        reduce { result }
    }
}
