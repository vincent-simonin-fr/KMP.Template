package com.example.appmobiletemplate.features.home

import androidx.navigation3.runtime.NavKey
import kotlinx.serialization.Serializable

// Destination de la feature Home. @Serializable : la pile de navigation est sauvegardée (rotation, mort du processus).
@Serializable
data object HomeRoute : NavKey
