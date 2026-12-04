package com.example.kmptemplate.navigation

import kmptemplate.app.generated.resources.Res
import kmptemplate.app.generated.resources.search_hint
import kotlinx.coroutines.runBlocking
import org.jetbrains.compose.resources.getString

// Libellé d'onglet pour la barre native (Swift : TabLabelKt.tabLabel(tab:)), lu avant tout affichage Compose.
// Lecture bloquante : ~2 ms pour les 4 libellés au lancement (mesuré, étape 13e) ; la bibliothèque ne
// change pas de thread, donc pas de blocage, et le fichier lu reste en cache pour Compose.
fun tabLabel(tab: AppTab): String = runBlocking { getString(tab.label) }

// Indication du champ de recherche natif (Swift : TabLabelKt.searchHint()), même lecture bloquante.
fun searchHint(): String = runBlocking { getString(Res.string.search_hint) }
