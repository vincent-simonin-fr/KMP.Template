# Patterns

Les patterns retenus pour le projet. Chaque section dit à quoi sert le pattern, quand l'utiliser et quel est son équivalent .NET.
Les exemples sont volontairement minimaux.

## 1. expect / actual

**Rôle** : déclarer une API dans le code commun et l'implémenter une fois par plateforme.
**Équivalent .NET** : une interface avec une implémentation par plateforme, résolue à la compilation et non à l'exécution (proche de `#if ANDROID` dans MAUI).

```kotlin
// commonMain
expect fun platformName(): String

// androidMain
actual fun platformName(): String = "Android ${android.os.Build.VERSION.SDK_INT}"

// iosMain
actual fun platformName(): String = UIDevice.currentDevice.systemName
```

**Quand l'utiliser** : seulement pour un petit point d'accès à la plateforme (horloge, identifiant d'appareil, moteur HTTP).
Pour un service complet, préférer une `interface` dans `commonMain` et une implémentation par plateforme injectée par Koin.

## 2. UDF et état d'écran unique

**Rôle** : l'état descend vers l'UI et les actions de l'utilisateur remontent vers le ViewModel. L'UI se contente d'afficher l'état et ne le modifie jamais elle-même.
**Équivalent .NET** : MVVM WPF, mais sans `INotifyPropertyChanged` propriété par propriété : un seul objet d'état immuable, remplacé en entier à chaque changement.

```kotlin
// Ce qui coexiste : data class
data class SearchState(
    val query: String = "",
    val results: List<Station> = emptyList(),
    val isLoading: Boolean = false,
)

// Ce qui s'exclut : sealed interface
sealed interface DetailState {
    data object Loading : DetailState
    data class Content(val station: Station) : DetailState
    data class Error(val message: String) : DetailState
}
```

**Règle** : si deux champs ne peuvent pas être vrais en même temps (chargement et erreur, par exemple), utiliser une `sealed interface`, pas deux booléens.

## 3. ViewModel + Orbit MVI

**Rôle** : le ViewModel reçoit des intentions, produit un nouvel état (`reduce`) et émet des événements ponctuels (`postSideEffect`).
**Équivalent .NET** : un ViewModel dont les `ICommand` passent toutes par une même méthode qui remplace l'état, sur le modèle d'un reducer.

```kotlin
sealed interface SearchEffect {
    data class OpenStation(val id: String) : SearchEffect
}

class SearchViewModel(
    private val repository: StationRepository,
) : ViewModel(), ContainerHost<SearchState, SearchEffect> {

    override val container = container<SearchState, SearchEffect>(SearchState())

    fun onQueryChange(query: String) = intent {
        reduce { state.copy(query = query, isLoading = true) }
        val results = repository.search(query)
        reduce { state.copy(results = results, isLoading = false) }
    }

    fun onStationClick(id: String) = intent {
        postSideEffect(SearchEffect.OpenStation(id))
    }
}
```

```kotlin
@Composable
fun SearchScreen(viewModel: SearchViewModel, onOpenStation: (String) -> Unit) {
    val state by viewModel.collectAsState()
    viewModel.collectSideEffect { effect ->
        when (effect) {
            is SearchEffect.OpenStation -> onOpenStation(effect.id)
        }
    }
    SearchContent(state, onQueryChange = viewModel::onQueryChange)
}
```

**Règles** :
- **État ou side effect ?** Si l'information doit encore être affichée après une rotation d'écran, elle va dans l'état. Si c'est un événement à ne traiter qu'une fois (navigation, toast), c'est un side effect.
- `SearchContent` ne reçoit que l'état et des lambdas. On peut donc l'afficher en preview et le tester sans ViewModel.

## 4. Navigation 3

**Rôle** : la pile de navigation est une simple liste de clés détenue par l'app. Naviguer revient à ajouter ou retirer une clé de cette liste.
**Équivalent .NET** : une `ObservableCollection` de pages qu'on manipule soi-même, au lieu d'un `Frame.Navigate` opaque.

```kotlin
sealed interface Route {
    data object Home : Route
    data object Search : Route
    data class Station(val id: String) : Route
}

val backStack = remember { mutableStateListOf<Route>(Route.Home) }

NavDisplay(
    backStack = backStack,
    onBack = { backStack.removeLastOrNull() },
    entryProvider = entryProvider {
        entry<Route.Home> { HomeScreen() }
        entry<Route.Search> { SearchScreen(onOpenStation = { backStack.add(Route.Station(it)) }) }
        entry<Route.Station> { key -> StationScreen(key.id) }
    },
)
```

**Barre du bas** : une pile par onglet. Changer d'onglet revient à changer de pile active, ce qui conserve l'historique de chaque onglet.

## 5. Injection de dépendances (Koin)

**Rôle** : déclarer comment construire chaque objet et laisser Koin les assembler.
**Équivalent .NET** : `IServiceCollection` (`single` ≈ `AddSingleton`, `factory` ≈ `AddTransient`).

```kotlin
val appModule = module {
    single<StationRepository> { StationRepositoryImpl(get(), get()) }
    viewModelOf(::SearchViewModel)
}

// Au démarrage
startKoin { modules(appModule) }

// Dans un écran
val viewModel = koinViewModel<SearchViewModel>()
```

**Règle** : les classes reçoivent leurs dépendances par le constructeur. On n'appelle jamais `get()` ou `inject()` en dehors des modules Koin et des points d'entrée de l'UI.

## 6. Repository et source unique de vérité

**Rôle** : l'UI lit toujours la base locale (Room). Le réseau (Ktor) ne fait que la mettre à jour. L'app fonctionne ainsi hors ligne et l'écran se met à jour tout seul.
**Équivalent .NET** : un repository EF Core devant une API, avec la base comme cache de référence.

```kotlin
interface StationRepository {
    fun observeStations(): Flow<List<Station>>         // lit Room
    suspend fun refresh()                               // appelle Ktor, écrit dans Room
    suspend fun search(query: String): List<Station>    // lit Room
}
```

**Règles** :
- Les DTO réseau (`@Serializable`), les entités Room et les modèles métier sont des classes distinctes. Le repository fait la conversion de l'un à l'autre.
- `Flow` pour ce qui évolue dans le temps, `suspend` pour un appel ponctuel.
- Préférences simples (thème, dernier onglet) : DataStore, pas Room.

## 7. Modularisation (à partir de l'étape 9)

```
androidApp/          Point d'entrée Android
iosApp/              Point d'entrée iOS (Xcode)
shared/              Assemblage : navigation, configuration Koin, App()
feature/<nom>/       Un écran ou un parcours : UI + ViewModel
core/model/          Modèles métier, sans dépendance
core/data/           Repositories, Ktor, Room, DataStore
core/designsystem/   Thème, composants Compose réutilisables
```

**Règles de dépendance** : `feature` → `core`. Jamais `feature` → `feature`, ni `core` → `feature`.
**Équivalent .NET** : une solution découpée en projets avec des références à sens unique.

## 8. Tests avec des fakes

**Rôle** : tester le ViewModel et le repository dans `commonTest`, sans framework de mock (MockK ne fonctionne pas sur iOS).
**Équivalent .NET** : un fake écrit à la main au lieu de Moq.

```kotlin
class FakeStationRepository : StationRepository {
    val stations = MutableStateFlow<List<Station>>(emptyList())
    override fun observeStations() = stations
    override suspend fun refresh() {}
    override suspend fun search(query: String) = stations.value.filter { query in it.name }
}

@Test
fun `la recherche met à jour les résultats`() = runTest {
    val viewModel = SearchViewModel(FakeStationRepository())
    viewModel.test(this) {
        viewModel.onQueryChange("inter")
        expectState { copy(query = "inter", isLoading = true) }
        expectState { copy(isLoading = false) }
    }
}
```

**Outils** : `kotlin.test` pour les assertions, Turbine pour les `Flow`, `orbit-test` pour les ViewModels Orbit.
