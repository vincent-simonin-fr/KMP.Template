package com.example.kmptemplate

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue

// Texte du champ de recherche natif iOS : Swift l'écrit à chaque frappe (UISearchResultsUpdating),
// l'écran Recherche le lit. État Compose : l'écran se redessine quand il change.
class SearchQuery {
    var text: String by mutableStateOf("")
}
