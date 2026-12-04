package com.example.kmptemplate.features.live.ui

import com.example.kmptemplate.core.domain.Station

// Les trois cas s'excluent : sealed interface plutôt que plusieurs booléens.
sealed interface LiveState {
    data object Loading : LiveState
    data class Content(val stations: List<Station>, val favoriteIds: Set<String> = emptySet()) :
        LiveState

    // Sans message : le texte de l'exception (technique, en anglais) ne s'affiche pas, l'écran a le sien.
    data object Error : LiveState
}
