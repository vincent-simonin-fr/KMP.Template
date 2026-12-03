package com.example.appmobiletemplate.features.library.ui

import com.example.appmobiletemplate.core.domain.Station

// null : pas encore lu dans la base (on n'affiche rien plutôt qu'un faux « Aucun favori »).
data class LibraryState(val favorites: List<Station>? = null)
