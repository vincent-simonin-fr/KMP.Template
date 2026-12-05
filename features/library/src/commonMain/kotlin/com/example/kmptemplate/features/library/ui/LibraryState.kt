package com.example.kmptemplate.features.library.ui

import com.example.kmptemplate.core.domain.Station

// Les trois cas s'excluent : sealed interface plutôt que plusieurs champs.
sealed interface LibraryState {
    // Pas encore lu dans la base : rien à l'écran plutôt qu'un faux « Aucun favori ».
    data object Loading : LibraryState
    data class Content(val favorites: List<Station>) : LibraryState
    data object Error : LibraryState
}
