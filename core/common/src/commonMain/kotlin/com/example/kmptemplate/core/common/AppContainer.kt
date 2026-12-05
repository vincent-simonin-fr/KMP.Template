package com.example.kmptemplate.core.common

import androidx.lifecycle.ViewModel
import org.orbitmvi.orbit.OrbitContainer
import org.orbitmvi.orbit.syntax.Syntax
import org.orbitmvi.orbit.viewmodel.orbitContainer

// Container Orbit de tout ViewModel : le filet uncaughtExceptionHandler est posé ici une fois. Recopié dans
// chaque ViewModel, un oubli ferait planter l'app sur Android à la première erreur imprévue. orbitContainer
// est interdit ailleurs par Detekt (ForbiddenImport, config/detekt/detekt.yml).
// onCreate plutôt que init : lancé au premier accès au container, et seulement à la demande en test (runOnCreate).
fun <STATE : Any, SIDE_EFFECT : Any> ViewModel.appContainer(
    initialState: STATE,
    onCreate: (suspend Syntax<STATE, SIDE_EFFECT>.() -> Unit)? = null
): OrbitContainer<STATE, STATE, SIDE_EFFECT> = orbitContainer(
    initialState,
    buildSettings = { exceptionHandler = uncaughtExceptionHandler },
    onCreate = onCreate
)
