package com.example.kmptemplate.features.library.ui

import com.example.kmptemplate.core.domain.Station

// null : pas encore lu dans la base (on n'affiche rien plutôt qu'un faux « Aucun favori »).
data class LibraryState(val favorites: List<Station>? = null)
