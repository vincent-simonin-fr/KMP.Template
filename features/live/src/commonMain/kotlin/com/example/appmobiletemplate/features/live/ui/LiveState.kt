package com.example.appmobiletemplate.features.live.ui

import com.example.appmobiletemplate.core.domain.Station

// Les trois cas s'excluent : sealed interface plutôt que plusieurs booléens.
sealed interface LiveState {
    data object Loading : LiveState
    data class Content(
        val stations: List<Station>,
        val favoriteIds: Set<String> = emptySet(),
    ) : LiveState
    data class Error(val message: String) : LiveState
}
