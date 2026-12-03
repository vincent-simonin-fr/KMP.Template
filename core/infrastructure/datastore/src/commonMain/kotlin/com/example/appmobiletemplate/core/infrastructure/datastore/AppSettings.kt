package com.example.appmobiletemplate.core.infrastructure.datastore

import com.example.appmobiletemplate.core.domain.ThemeMode
import kotlinx.serialization.Serializable

// Tous les réglages, stockés ensemble dans un fichier JSON. Chaque champ a une valeur par défaut :
// un fichier absent ou plus ancien (champ manquant) se lit quand même.
// Les enums du domaine sont sérialisés par leur nom, sans annotation : renommer une valeur change le format stocké
// (l'ancienne valeur retombe alors sur le défaut, voir coerceInputValues).
@Serializable
data class AppSettings(
    val themeMode: ThemeMode = ThemeMode.SYSTEM,
)
