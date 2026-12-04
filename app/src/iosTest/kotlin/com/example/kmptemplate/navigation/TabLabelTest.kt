package com.example.kmptemplate.navigation

import kotlin.test.Test
import kotlin.test.assertEquals

// Libellés lus par Swift pour la barre d'onglets native : ceux de strings.xml, sans passer par Compose.
class TabLabelTest {
    @Test
    fun readsLabelsFromStrings() {
        assertEquals(
            listOf("Accueil", "Musique", "Directs", "Recherche", "Bibliothèque"),
            AppTab.entries.map { tabLabel(it) }
        )
    }

    // Indication du champ de recherche natif.
    @Test
    fun readsSearchHintFromStrings() {
        assertEquals("Rechercher une station", searchHint())
    }
}
