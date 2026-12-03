package com.example.appmobiletemplate.features.home.ui

import androidx.lifecycle.ViewModel
import com.example.appmobiletemplate.core.common.uncaughtExceptionHandler
import com.example.appmobiletemplate.features.home.domain.Greeting
import org.orbitmvi.orbit.OrbitContainerHost
import org.orbitmvi.orbit.viewmodel.orbitContainer

// Types : état interne, état exposé à l'écran (ici identiques), side effect.
// Nothing : l'écran n'a pas encore de side effect (navigation, toast).
class HomeViewModel(greeting: Greeting) :
    ViewModel(),
    OrbitContainerHost<HomeState, HomeState, Nothing> {

    override val container = orbitContainer(
        HomeState(greeting = greeting.greet()),
        buildSettings = { exceptionHandler = uncaughtExceptionHandler }
    )

    fun onToggle() = intent {
        reduce {
            state.copy(
                count = state.count + 1,
                showContent = !state.showContent
            )
        }
    }
}
