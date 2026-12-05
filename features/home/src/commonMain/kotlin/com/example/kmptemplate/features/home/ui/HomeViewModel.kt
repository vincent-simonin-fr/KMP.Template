package com.example.kmptemplate.features.home.ui

import androidx.lifecycle.ViewModel
import com.example.kmptemplate.core.common.appContainer
import com.example.kmptemplate.features.home.domain.Greeting
import org.orbitmvi.orbit.OrbitContainerHost

// Types : état interne, état exposé à l'écran (ici identiques), side effect.
// Nothing : l'écran n'a pas encore de side effect (navigation, toast).
class HomeViewModel(greeting: Greeting) :
    ViewModel(),
    OrbitContainerHost<HomeState, HomeState, Nothing> {

    override val container =
        appContainer<HomeState, Nothing>(HomeState(greeting = greeting.greet()))

    fun onToggle() = intent {
        reduce {
            state.copy(
                count = state.count + 1,
                showContent = !state.showContent
            )
        }
    }
}
