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

**Quand l'utiliser** : seulement pour un petit point d'accès à la plateforme (horloge, identifiant d'appareil, moteur HTTP, ou `PlatformAppearance`, qui applique le thème à ce que la plateforme dessine hors de Compose).
Pour un service complet, préférer une `interface` dans `commonMain` et une implémentation par plateforme injectée par Koin : le seul `expect` / `actual` restant est alors le module Koin de la plateforme.

```kotlin
// commonMain
expect val homePlatformModule: Module

// androidMain
actual val homePlatformModule = module { single<Platform> { AndroidPlatform() } }

// iosMain
actual val homePlatformModule = module { single<Platform> { IOSPlatform() } }

// commonMain : le module de la feature l'inclut
val homeModule = module { includes(homePlatformModule) /* ... */ }
```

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
) : ViewModel(), OrbitContainerHost<SearchState, SearchState, SearchEffect> {

    // Orbit 12 : état interne, état exposé (ici identiques), side effect.
    // appContainer (core/common) : orbitContainer + filet uncaughtExceptionHandler ; le lambda est le démarrage.
    override val container = appContainer<SearchState, SearchEffect>(SearchState()) {
        /* démarrage : collecter un Flow, charger… */
    }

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
- **Container** : toujours `appContainer(initialState) { onCreate }` (`core/common`), qui pose le filet `uncaughtExceptionHandler`. `orbitContainer` direct est refusé par Detekt (`ForbiddenImport`).
- **Erreurs** : pour un chargement, quelle que soit l'erreur, l'écran affiche son état d'erreur avec « Réessayer » (`ErrorWithRetry`, `core/ui`), jamais un chargement sans fin. Une erreur réseau attendue (`Throwable.isExpectedNetworkFailure()`, `core/infrastructure/network` : réseau absent, HTTP 4xx / 5xx, JSON illisible) s'arrête là ; toute autre est relancée (`LiveViewModel.load`). `CancellationException` est toujours relancée en premier. Une observation de la base (`Flow` Room) a un `.catch` qui passe l'écran en erreur puis relance : la lecture s'arrête, donc « Réessayer » la relance (`LiveViewModel.retry`, `LibraryViewModel.retry`). Ce qui est relancé (les bugs) va à `uncaughtExceptionHandler` : affiché dans la console et envoyé à Sentry, sans planter l'app. Un repository signale une erreur de chargement par `IOException`, pas par `error()` : `IllegalStateException` est aussi levée par Room ou le langage, et se confondrait avec un bug.

## 3b. Composants d'écran réutilisables

**Rôle** : un composant a son propre état (`UiState`) et ses propres actions (`UiAction`). Il exprime une intention (« station cliquée ») sans décider de ce qui se passe ensuite. C'est l'**écran** qui traduit l'action selon le contexte. Le même composant sert ainsi dans plusieurs écrans ou mises en page.
**Équivalent .NET** : un `UserControl` qui expose un événement, et c'est la page hôte qui décide quoi en faire.

```kotlin
// Composant : son état, ses actions, aucune connaissance de l'écran ni du ViewModel
data class StationListUiState(val stations: List<Station>, val selectedId: String? = null)

sealed interface StationListUiAction {
    data class OnStationClicked(val id: String) : StationListUiAction
}

@Composable
fun StationList(state: StationListUiState, onAction: (StationListUiAction) -> Unit) { /* ... */ }

// Écran : traduit l'action du composant selon la mise en page
@Composable
fun SearchContent(
    state: SearchState,
    isWide: Boolean,
    onSelectStation: (String) -> Unit,  // paysage : détail affiché à côté
    onOpenStation: (String) -> Unit,    // portrait : navigation vers le détail
) {
    StationList(StationListUiState(state.results)) { action ->
        when (action) {
            is StationListUiAction.OnStationClicked ->
                if (isWide) onSelectStation(action.id) else onOpenStation(action.id)
        }
    }
}
```

**Règles** :
- C'est une **convention, sans type de base** : un composant est une fonction `@Composable fun X(state: XUiState, onAction: (XUiAction) -> Unit)`. Orbit joue déjà le rôle de Store, donc pas d'interface `UiComponent` ni de `Store` maison.
- Un composant ne navigue pas, ne connaît pas le ViewModel et n'appelle aucun repository.
- Tout composable public qui affiche quelque chose prend `modifier: Modifier = Modifier` (premier paramètre optionnel) et l'applique à son élément racine ; ses lambdas sont au présent (`onClick`, `onThemeSelect`). Vérifié par les règles Compose de Detekt.
- `core/ui` contient les briques visuelles **sans état métier** (boutons, cartes, thème). Les composants d'écran, qui ont un `UiState` et une `UiAction`, vivent dans la feature qui les utilise.
- Aucune couleur ni police en dur : un composant lit `MaterialTheme.colorScheme` et `MaterialTheme.typography`. La marque se change à un seul endroit, `Brand.seedColor` dans `core/ui/theme`, et `AppTheme` en dérive toute la palette (voir l'étape 13a).
- Un élément dessiné par la coquille (`app`) mais utile à un écran — champ de recherche de la barre du bas, marge du contenu — reste tenu par `app`, qui passe sa valeur à l'écran (`SearchScreen(query)`). L'écran ne connaît ni la barre ni la plateforme (voir l'étape 13f).
- Aucun texte d'interface en dur : chaque module a son `composeResources/values/strings.xml`, lu par `stringResource(Res.string.x)`. Une valeur qui porte un texte hors d'un composable (onglet, mode de thème) garde une `StringResource`, pas une `String`. Le code Swift ne contient aucun texte : il reçoit les libellés de Kotlin (voir l'étape 13e). Restent en dur : messages pour le développeur (exceptions, `assert`) et données d'aperçu.
- Inspiré de [rick-and-morty-api](https://github.com/MathieuPerroud/rick-and-morty-api) (« screen-orchestrated components »).

## 4. Navigation 3

**Rôle** : la pile de navigation est une simple liste de clés détenue par l'app. Naviguer revient à ajouter ou retirer une clé de cette liste.
**Équivalent .NET** : une `ObservableCollection` de pages qu'on manipule soi-même, au lieu d'un `Frame.Navigate` opaque.

```kotlin
// Chaque feature déclare sa route dans son module (sérialisable pour sauvegarder la pile)
@Serializable data object HomeRoute : NavKey                   // features/home
@Serializable data object SearchRoute : NavKey                 // features/search
@Serializable data class StationRoute(val id: String) : NavKey // features/station

// app : toutes les routes déclarées une fois (pas de réflexion sur iOS)
private val navConfig = SavedStateConfiguration {
    serializersModule = SerializersModule {
        polymorphic(NavKey::class) {
            subclass(HomeRoute::class, HomeRoute.serializer())
            subclass(SearchRoute::class, SearchRoute.serializer())
            subclass(StationRoute::class, StationRoute.serializer())
        }
    }
}

// app : la pile, et la correspondance route → écran
val backStack = rememberNavBackStack(navConfig, HomeRoute)

NavDisplay(
    backStack = backStack,
    onBack = { backStack.removeLastOrNull() },
    entryDecorators = listOf(
        rememberSaveableStateHolderNavEntryDecorator(),
        rememberViewModelStoreNavEntryDecorator(),   // un ViewModel par entrée
    ),
    entryProvider = entryProvider {
        entry<HomeRoute> { HomeScreen() }
        entry<SearchRoute> { SearchScreen(onOpenStation = { backStack.add(StationRoute(it)) }) }
        entry<StationRoute> { key -> StationScreen(key.id) }
    },
)
```

**Où vit chaque morceau** :
- Chaque feature déclare sa route dans son propre module (`HomeRoute` dans `features/home`) : `@Serializable data object … : NavKey`. Le plugin `template.kmp.feature` fournit la sérialisation et `NavKey`.
- La pile est sauvegardée (`rememberNavBackStack`) : elle survit à la rotation et à la mort du processus. Chaque nouvelle route doit être ajoutée au `SerializersModule` de `app`, sinon l'app plante sur iOS en sauvegardant la pile.
- Chaque entrée de la pile a son propre ViewModel (`rememberViewModelStoreNavEntryDecorator`) : il est détruit quand l'entrée quitte la pile.
- **Un écran ne navigue pas** : il expose des callbacks (`onOpenStation: (String) -> Unit`). Son ViewModel émet un side effect, l'écran appelle le callback.
- `app` détient la pile et `NavDisplay`, associe chaque route à son écran et décide où mène chaque callback. C'est le seul module qui connaît toutes les features.
- Une feature ne connaît donc jamais une autre feature. Ajouter une feature revient à ajouter un `entry<...>` dans `app`.

**Barre du bas** (recette officielle « multiple back stacks », étape 13b) : une pile par onglet (`enum class AppTab` dans `app`).
- `NavigationState` tient l'onglet courant et les piles ; `rememberNavigationState(startTab, tabs)` les sauvegarde.
- `Navigator` reçoit les événements : `selectTab`, `navigate(route)` (empile sur l'onglet courant), `goBack()` (dépile, ou revient à l'onglet de départ depuis la racine d'un autre onglet).
- `state.toEntries(entryProvider)` donne les entrées à afficher : chaque pile a ses propres décorateurs, pour que l'état et les ViewModels de l'onglet quitté survivent, et la pile Accueil reste sous l'onglet courant (« sortie par l'accueil »).
- Les règles se testent sans Compose (`NavigatorTest`) ; la conservation de l'état, avec un test Compose UI (`NavigationStateUiTest`).
- La table route → écran est `appEntryProvider()`, partagée par les deux plateformes.
- **Barre du haut décrite par `app`** (étape 13c) : un écran ne dessine pas sa barre. `topBarFor(route, navigator)` renvoie une `TopBar` (titre, retour, engrenage ; `null` : pas de barre), à côté de la table route → écran. Android la dessine en Material (`AppTopBar`), iOS en natif. Testée sans Compose (`TopBarTest`).

**Onglets natifs iOS** (étape 13c) : la barre est un `UITabBarController` UIKit (`AppTabView`, enveloppé pour SwiftUI) construit depuis `AppTab.entries`, un `UITab` par onglet. Chaque onglet héberge sa racine Compose (`TabViewController(tab, onTopBarChange)` → `AppRoot { TabNavigation(tab, onTopBarChange) }`), qui tient la pile de cet onglet seul, dans un `UINavigationController` réduit à la barre du haut : la `TopBar` reçue règle son `navigationItem`. Barre monochrome (`.label`) ; icônes Material de `core/ui` recopiées en SVG dans le catalogue Xcode (`TabIconsTest`), pleine pour l'onglet sélectionné (`selectedImage`) ; thème appliqué par `PlatformAppearance`. Quand SwiftUI n'expose pas une API du système, on enveloppe le contrôleur UIKit plutôt que de contourner.

**Marges du contenu** (étape 13d) : le `Scaffold` de `app` (`AppNavigation` sur Android, `TabNavigation` sur iOS) calcule la marge, barres comprises. Il applique le haut autour de `NavDisplay` (le contenu s'arrête sous la barre d'état et la barre du haut) et fournit le bas et les côtés aux écrans par `LocalContentPadding` (`core/ui`), le tout par `ContentUnderBottomBar(padding) { modifier -> NavDisplay(…, modifier) }`, écrit une fois pour les deux plateformes. Un écran ne lit pas les insets lui-même : une liste met `LocalContentPadding.current` en `contentPadding` (elle défile sous la barre du bas, la dernière ligne reste visible), un écran fixe en `padding`. Seul `CompositionLocal` autorisé par Detekt (`CompositionLocalAllowlist`).

**Ajouter une feature avec onglet** (exemple réel : Musique, `features/music`) :
1. Module `features/x` (`template.kmp.feature`) : `XRoute`, `XScreen` (et `XViewModel`, `di/XModule` au besoin).
2. `settings.gradle.kts` : `include(":features:x")` ; `app/build.gradle.kts` : `implementation(projects.features.x)`.
3. `app/…/navigation/AppNavigation.kt` : `subclass(XRoute::class, XRoute.serializer())` dans `navConfig`.
4. `app/…/navigation/AppEntryProvider.kt` : `entry<XRoute> { XScreen() }`. Les étapes 3 et 4 sont gardées par `NavConfigTest`.
5. `app/…/navigation/AppTab.kt` : une valeur `X` (libellé, icône, icône pleine, racine), à sa place dans l'ordre.
6. `app/…/composeResources/values/strings.xml` : `tab_x`.
7. `core/ui/…/composeResources/drawable/` : `ic_x.xml` et `ic_x_filled.xml` (Material Symbols Rounded, graisse 300 ; sans version pleine, graisse 600).
8. `iosApp/iosApp/Assets.xcassets` : `ic_x.imageset` et `ic_x_filled.imageset`, SVG recopiés des XML. Le nom vient de `AppTab` (`X` → `ic_x`, dans `AppTabView.swift`) ; gardé par `TabIconsTest`.
9. `app/…/di/KoinInit.kt` : le module Koin dans `appModules`, si la feature en a un (gardé par `KoinGraphTest`).
10. `app/…/navigation/TopBar.kt` : un cas dans `topBarFor` seulement si la racine a une barre du haut. Un écran empilé sans cas reçoit un bouton retour seul.
11. Tests : `TopBarTest.otherRootsHaveNoBar`, `TabLabelTest` (libellés dans l'ordre), et un XCUITest si la position compte (`testMusicTabIsSecond`).

## 5. Injection de dépendances (Koin)

**Rôle** : déclarer comment construire chaque objet et laisser Koin les assembler.
**Équivalent .NET** : `IServiceCollection` (`single` ≈ `AddSingleton`, `factory` ≈ `AddTransient`).

```kotlin
// features/search/…/di/SearchModule.kt : un module par feature
val searchModule = module {
    factoryOf(::StationRepositoryImpl) { bind<StationRepository>() }
    viewModelOf(::SearchViewModel)
}

// app/…/di/KoinInit.kt : démarré une fois au lancement par chaque plateforme (étape 13b)
fun initKoin(isDebug: Boolean, appVersion: String, config: KoinAppDeclaration? = null) {
    startKoin {
        config?.invoke(this)
        // un module qui en dépend le reçoit en paramètre : networkModule(isDebug, appVersion)
        modules(appModules(isDebug, appVersion))
    }
}
// Android (Application.onCreate) : initKoin(isDebug, appVersion = info.versionName) { androidContext(this@App) }
// iOS (iOSApp.init, Swift)      : KoinInit_iosKt.doInitKoinIos(isDebug: isDebug, appVersion: version)

// Dans un écran
@Composable
fun SearchScreen(viewModel: SearchViewModel = koinViewModel()) { /* ... */ }
```

**Règles** :
- Chaque feature expose **son** module Koin (`features/x/…/di/XModule.kt`) ; `app` ne fait que lister les modules (`appModules`).
- Koin est démarré par la plateforme, avant tout écran, jamais par un composable : plusieurs racines Compose (iOS, 13c) partagent ainsi le même conteneur.
- `viewModelOf` pour les ViewModels (scopés à l'entrée de navigation), `single` pour ce qui est partagé (repository, `HttpClient`, base Room), `factory` pour un objet neuf à chaque injection. Jamais un ViewModel en `single`.
- Une dépendance oubliée compile, mais plante à l'exécution (`NoDefinitionFoundException`), comme un service non enregistré en .NET.
- les classes reçoivent leurs dépendances par le constructeur. On n'appelle jamais `get()` ou `inject()` en dehors des modules Koin et des points d'entrée de l'UI.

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
- L'interface du repository est dans `domain`, son implémentation dans `data` ; Koin les relie (`factoryOf(::XRepositoryImpl) { bind<XRepository>() }`). Le ViewModel ne connaît que l'interface.
- Le `HttpClient` est unique (`single` dans `core/infrastructure/network`) ; chaque feature a sa classe d'API (`XApi`) avec ses endpoints.
- Les DTO réseau (`@Serializable`), les entités Room et les modèles métier sont des classes distinctes. Le repository fait la conversion de l'un à l'autre.
- `Flow` pour ce qui évolue dans le temps, `suspend` pour un appel ponctuel.
- Le ViewModel collecte `observeX()` et appelle `refresh()` à part ; un échec réseau n'affiche une erreur que si la base est vide (sinon on garde le cache).
- Préférences simples (thème, dernier onglet) : DataStore, pas Room. Un seul `DataStore<AppSettings>` typé (`core/infrastructure/datastore`), exposé par `SettingsRepository`.

## 7. Architecture modulaire : vertical par défaut, promotion vers `core`

**Rôle** : chaque feature est une tranche verticale autonome (UI, domain, data). Ce qui sert à **au moins deux features** est promu dans `core`, pour qu'il n'en existe qu'une seule implémentation. `core` est organisé avec **les mêmes couches qu'une feature**.
**Équivalent .NET** : une solution découpée en projets avec des références à sens unique (Vertical Slice Architecture + un « shared kernel » organisé selon la Clean Architecture).

```
androidApp/               Lanceur Android (Activity, manifeste, icônes)
iosApp/                   Lanceur iOS (projet Xcode)
app/                      Assemblage (composition root) : App(), NavDisplay, startKoin ;
                          exporté vers iOS sous forme du framework « ComposeApp »
core/                     Ce qui est partagé par au moins 2 features
  domain/                 Entités partagées, interfaces des repositories, use cases partagés
  infrastructure/         Accès technique aux données :
    network/              HttpClient Ktor configuré, sans endpoint métier
    database/             RoomDatabase unique : toutes les entités et tous les DAO (packages entity/, dao/, converter/, di/)
    datastore/            Instance DataStore (préférences)
    repository/           Implémentations des repositories de core/domain
  ui/                     Un seul module : thème, icônes, briques visuelles sans état métier (Atomic Design)
  common/                 Transverse : appContainer et uncaughtExceptionHandler (filet des ViewModels)
  testing/                Fakes des interfaces de core/domain
features/<nom>/           Un module par feature : sa route, et trois packages :
  ui/                     Écrans, ViewModel (Orbit), état, side effects, composants d'écran
  domain/                 Use cases, modèles et code propres à la feature
  data/                   Repositories et sources propres à la feature
```

Exemple réel : `features/home` (`HomeRoute`, écran de démonstration `HomeScreen`, `Greeting`, `Platform` avec ses `actual`).

`features/` est à la racine, à côté de `core/` et pas dedans : le dossier montre le sens des dépendances (`features` → `core`). Dans `core/`, `core` ne voudrait plus dire « ce qui est partagé ».

**Règles de dépendance** :
- `app` → `features/*`, `core/*`
- `features/x` → `core/*`. **Jamais** une autre feature : la navigation passe par des callbacks câblés dans `app`.
- `core/domain`, `core/ui`, `core/infrastructure/network`, `core/infrastructure/monitoring` → aucun autre module
- `core/common` → `monitoring`
- `core/infrastructure/database`, `core/infrastructure/datastore` → `common`, `domain`
- `core/infrastructure/repository` → `database`, `datastore`, `domain`
- `core/testing` → `domain`
- `core` ne dépend jamais de `features`.

**Use cases (`features/x/domain`)** : seulement au besoin, quand il y a une vraie règle métier (filtrer, combiner plusieurs sources, valider). Sinon, le ViewModel appelle directement le repository.

**Règle de promotion** : ce qui ne sert qu'à une feature reste dans la feature. Dès que deux features en ont besoin, le modèle et l'interface du repository passent dans `core/domain`, et l'implémentation dans `core/infrastructure/repository`.

**Exceptions assumées** :
- Composants d'UI partagés : `ErrorWithRetry` (message déjà traduit, « Réessayer » de `core/ui`) et `StationListItem` (`core/ui`) reçoit des valeurs simples (nom, tags, logo, `isFavorite`, callback), pas `Station` : `core/ui` ne dépend pas du domaine.
- Exemple de promotion (étape 7b) : `Station` et `FavoriteRepository` sont passés de `features/live` à `core/domain` quand Bibliothèque en a eu besoin ; l'implémentation va dans `core/infrastructure/repository`, enregistrée en `single` dans `repositoryModule`.
- Room exige que la base connaisse toutes ses entités à la compilation : toutes les entités et tous les DAO vivent dans `core/infrastructure/database`, y compris ceux d'une seule feature. La couche `data` de la feature utilise le DAO.
- Les couches `ui` / `domain` / `data` d'une feature sont des packages, pas des modules : rien n'empêche techniquement `ui` d'appeler `data`. La règle est tenue par la relecture de code.

**Écartés (et pourquoi)** :
- Séparer `core-base/` (code du template) et `core/` (code du projet), comme openMF : les projets sont tirés du template par **copie unique** (« Use this template »), sans récupérer ses mises à jour ensuite. La séparation doublerait les modules sans bénéfice.
- Cinq modules par feature (`api` / `domain` / `data` / `navigation` / `presentation`), comme rick-and-morty-api : trop de modules pour un projet simple.
- Sous-module `features/x/api` pour les routes et `Navigator` partagé dans `core/ui/navigation` : inutiles dès que les écrans naviguent par callbacks et que seul `app` connaît les routes. Un module rangé dans le dossier d'un autre était aussi déroutant.
- Fusionner `network` / `database` / `datastore` en un seul module : écarté, on garde un module par source de données.
- Nommer `core/` lui-même `infrastructure/` : il contient aussi du domaine et de l'UI. Seul l'accès technique aux données s'appelle `core/infrastructure`. Dans une feature, le package reste `data`.

## 8. Tests avec des fakes

**Rôle** : tester les ViewModels et les repositories dans `commonTest`, sans framework de mock (MockK ne fonctionne pas sur iOS). Détail : [09 — Tests](09-tests.md).
**Équivalent .NET** : un fake écrit à la main au lieu de Moq.

```kotlin
// core/testing : fake d'une interface de core/domain, contrôlé par son MutableStateFlow
class FakeSettingsRepository(initial: ThemeMode = ThemeMode.SYSTEM) : SettingsRepository {
    val current = MutableStateFlow(initial)
    override val themeMode: Flow<ThemeMode> = current
    override suspend fun setThemeMode(mode: ThemeMode) { current.value = mode }
}

@Test
fun showsStoredTheme() = runTest {
    val viewModel = SettingsViewModel(FakeSettingsRepository(ThemeMode.DARK), canSendTestError = false)
    viewModel.testWithInternalState(this) {
        runOnCreate()                                // lance le lambda onCreate du container
        expectInternalState(SettingsState(ThemeMode.DARK))
        cancelAndIgnoreRemainingItems()              // la collecte du Flow ne s'arrête jamais
    }
}
```

**Règles** :
- Le démarrage d'un ViewModel Orbit va dans le lambda `onCreate` de `appContainer(initialState) { … }`, jamais dans `init { }` : un test peut partir de `initialState` choisi et déclenche le démarrage avec `runOnCreate()`.
- Fakes des interfaces de `core/domain` dans `core/testing` (fourni à toutes les features par `template.kmp.feature`) ; fake d'une interface propre à une feature dans son fichier de test.
- Repository avec API : `HttpClient(MockEngine { respond(…) }) { installDefaults(appVersion = "1.0", logging = false) }`, la configuration réelle de `core/infrastructure/network`.
- Graphe Koin : `KoinGraphTest` (`verify()`) dans `app/src/androidHostTest`.

**Outils** : `kotlin.test`, `kotlinx-coroutines-test` (`runTest`), `orbit-test` pour les ViewModels, Turbine pour les `Flow`, `ktor-client-mock`, `koin-test`.
