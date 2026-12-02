# 03 — UDF + ViewModel + Orbit

> Statut : **terminé**. Orbit ajouté, écran Home en UDF, compteur dans l'état, testé à la rotation sur Android.

## Concept

```
          état (HomeState)
   ViewModel  ───────────▶  Écran (Compose)
       ▲                         │
       └─────── actions ─────────┘
```

- **UDF** (*Unidirectional Data Flow*) : l'état descend vers l'écran, les actions remontent vers le ViewModel. L'écran affiche l'état et ne le modifie jamais.
- **État d'écran unique** : une `data class` immuable. Pour la changer, on en crée une copie modifiée (`state.copy(...)`).
- **ViewModel** (AndroidX, multiplateforme) : survit à la rotation, contrairement à `remember`.
- **Orbit MVI** : le `container` détient l'état ; `intent { }` traite une action, `reduce { }` remplace l'état, `postSideEffect` émet un événement ponctuel.

Équivalent .NET : le MVVM de WPF, mais avec un seul objet d'état remplacé en entier au lieu de propriétés notifiées une par une. C'est le modèle *reducer* de Redux, ou de Fluxor en Blazor.

```kotlin
class HomeViewModel : ViewModel(), OrbitContainerHost<HomeState, HomeState, Nothing> {
    override val container = orbitContainer(HomeState(greeting = Greeting().greet()))

    fun onToggle() = intent {
        reduce { state.copy(showContent = !state.showContent) }
    }
}

@Composable
fun HomeScreen(viewModel: HomeViewModel = viewModel { HomeViewModel() }) {
    val state by viewModel.collectAsState()
    HomeContent(state, onToggle = viewModel::onToggle)
}
```

## Ce qu'on a fait

| Fichier | Rôle |
|---|---|
| `gradle/libs.versions.toml` | `orbit = "12.0.1"` : `orbit-core`, `orbit-viewmodel`, `orbit-compose` |
| `features/home/build.gradle.kts` | Dépendances ViewModel (`lifecycle-viewmodel-compose`) et Orbit |
| `features/home/…/ui/HomeState.kt` | État de l'écran : `showContent`, `greeting`, `count` |
| `features/home/…/ui/HomeViewModel.kt` | Container Orbit, action `onToggle()`, message calculé une fois à la création |
| `features/home/…/ui/HomeScreen.kt` | `HomeScreen` (relié au ViewModel) et `HomeContent` (état + lambdas, avec preview) |

Exercice du développeur : `count` déplacé dans `HomeState`, incrémenté dans `onToggle()` avec `state.copy(count = state.count + 1, …)`, `rememberSaveable` supprimé. Après rotation, compteur et `showContent` sont conservés.

Décisions : dépendances déclarées dans `features/home` (elles passeront dans un plugin `template.kmp.feature` quand une 2e feature arrivera) ; noms `HomeState` / `HomeEffect` / `HomeViewModel` / `HomeContent` ; le message de salutation est calculé par le ViewModel, l'UI n'appelle plus le domaine.

## À retenir

- Orbit 12 : `OrbitContainerHost<ÉtatInterne, ÉtatExposé, Effet>` et `orbitContainer(...)`. L'ancien `container(...)` est déprécié.
- `Nothing` comme type de side effect : l'écran n'émet aucun événement ponctuel pour l'instant.
- `HomeContent` ne reçoit que l'état et des lambdas : il s'affiche en preview et se teste sans ViewModel.
- `copy(...)` reçoit les **nouvelles valeurs** des champs : `count = state.count + 1`, jamais `count++` (champ `val`). Équivalent C# : `state with { Count = state.Count + 1 }`.
- Le ViewModel survit à la rotation (Android garde le `ViewModelStore`), mais pas à la mort du processus : il faudra alors un `SavedStateHandle` passé à `orbitContainer(...)`.
- Après toute modification d'un `build.gradle.kts` ou du catalog, faire un **Gradle sync** dans Android Studio. Sinon l'IDE affiche de fausses erreurs (« Cannot infer type ») alors que Gradle compile.
- `viewModel { HomeViewModel() }` crée le ViewModel ou réutilise celui qui existe déjà. Koin le remplacera à l'étape 5.

## Suivi

- [x] Exercice : passer le compteur dans `HomeState`, écrire l'action dans `HomeViewModel`, supprimer `rememberSaveable`
- [x] Refaire le test de rotation sur l'émulateur Android
- [x] Commit
