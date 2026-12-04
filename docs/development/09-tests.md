# 09 — Tests

> Statut : **terminé**. 16 tests dans `commonTest` et `androidHostTest`, verts sur la JVM et sur le simulateur iOS ; chaque nouvelle règle testée a été cassée exprès pour vérifier que son test échoue.

## Concept

On teste les règles, pas le framework : ce que l'écran affiche selon les données, ce que le repository enregistre selon la réponse du serveur, et que Koin sait tout construire. Pas de framework de mock (MockK ne tourne pas sur iOS) : des **fakes** écrits à la main, adossés à un `MutableStateFlow`.

| Outil | Rôle | Équivalent .NET |
|---|---|---|
| `kotlin.test` + `runTest` | Assertions, coroutines avec horloge virtuelle | xUnit, `async Task` |
| Fake (`FakeFavoriteRepository`) | Implémentation en mémoire d'une interface | Fake à la main plutôt que Moq |
| `orbit-test` | Vérifie la suite exacte des états d'un ViewModel Orbit | — (assertions sur un ViewModel MVVM) |
| Turbine | Lit un `Flow` émission par émission (`awaitItem()`) | Tester un `IObservable` / `IAsyncEnumerable` |
| `ktor-client-mock` (`MockEngine`) | Faux serveur HTTP : réponse choisie par le test | `HttpMessageHandler` factice passé à `HttpClient` |
| `koin-test` (`verify()`) | Vérifie que chaque dépendance déclarée a une définition | `ValidateOnBuild = true` du conteneur ASP.NET Core |

## Ce qu'on a fait

### Outillage

| Fichier | Changement |
|---|---|
| `gradle/libs.versions.toml` | `turbine = "1.2.1"` ; `orbit-test` (version d'Orbit), `ktor-client-mock` (version de Ktor), `koin-test` (version de Koin) |
| `build-logic/…/template.kmp.feature.gradle.kts` | `commonTest` de chaque feature : `core/testing`, `kotlinx-coroutines-test`, `orbit-test`, Turbine |
| `features/live/build.gradle.kts` | `ktor-client-mock` (seule feature qui appelle une API) |
| `app/build.gradle.kts` | `koin-test` dans `androidHostTest` : `verify()` utilise la réflexion, JVM seulement |
| `core/testing/…/FakeFavoriteRepository.kt`, `FakeSettingsRepository.kt` | Fakes des interfaces de `core/domain`, partagés par toutes les features ; `core/domain` passe en `api` |

### Changements dans le code de l'app

| Fichier | Changement | Pourquoi |
|---|---|---|
| `LiveViewModel`, `LibraryViewModel`, `SettingsViewModel` | Démarrage déplacé de `init { }` vers le lambda `onCreate` de `orbitContainer(…) { }` | Orbit le lance au premier accès au container ; en test, seulement sur `runOnCreate()`. Un test peut ainsi partir d'un état choisi sans que le démarrage ne s'en mêle |
| `core/…/network/NetworkModule.kt` | Configuration extraite dans `HttpClientConfig<*>.installDefaults()` | Les tests construisent `HttpClient(MockEngine) { installDefaults() }` : ils testent la vraie configuration |
| `NetworkModule.kt` | `expectSuccess = true` | Sans lui, une réponse 500 dont le corps est un JSON valide serait enregistrée comme des stations |
| `app/…/App.kt` | Liste `appModules` extraite | Utilisée par `App()` et par le test Koin |

### Tests

| Test | Ce qu'il protège |
|---|---|
| `LiveViewModelTest` (5, réécrit avec orbit-test) | Démarrage : cache + favoris → `Content` ; hors ligne sans cache → `Error` ; hors ligne avec cache → aucun nouvel état ; « Réessayer » passe par `Loading` ; le cœur ajoute puis retire le favori |
| `StationRepositoryImplTest` (4, `MockEngine` + Turbine) | JSON → entités dans l'ordre de l'API (`position`, logo vide → `null`, logo `http://` → `https://`) ; réponse vide ou erreur 500 → exception et cache conservé ; chaque émission de la base est convertie (tags nettoyés) |
| `LibraryViewModelTest` (2) | Les favoris stockés s'affichent ; `remove` supprime |
| `SettingsViewModelTest` (2) | Le thème stocké s'affiche ; choisir un thème l'enregistre |
| `app/src/androidHostTest/…/KoinGraphTest.kt` | Le graphe Koin complet est résolvable : un oubli de déclaration casse le test au lieu de planter l'app au lancement |

Décisions : les quatre outils ; périmètre ViewModels, repository et API ; fakes des interfaces partagées dans `core/testing`, ceux propres à une feature (`FakeStations`, `FakeStationDao`) dans son fichier de test ; le test de `sayHello` est abandonné.

Vérifié par mutation : sans `expectSuccess`, `serverErrorKeepsTheCache` échoue ; sans la règle « garder le cache », `offlineWithCacheKeepsTheList` échoue ; sans `repositoryModule`, `KoinGraphTest` échoue.

## À retenir

- Point d'entrée d'orbit-test 12 : `testWithInternalState(this) { … }` avec `expectInternalState(…)` (l'ancien `test` / `expectState` est déprécié). « Internal » : l'état tenu par le container ; Orbit 12 permet d'exposer à l'écran un état externe différent, que nos ViewModels n'utilisent pas.
- orbit-test échoue s'il reste un état non vérifié ou une intention non terminée à la fin du bloc `testWithInternalState { }` : ne rien attendre revient à affirmer « aucun nouvel état ».
- `cancelAndIgnoreRemainingItems()` termine un test dont une intention ne s'arrête jamais (collecte d'un `Flow` de base de données).
- `testWithInternalState(this, initialState = …)` démarre le ViewModel dans un état précis, sans passer par le réseau ni la base.
- `containerHost.load().join()` attend la fin de l'intention avant de vérifier.
- Un fake se contrôle par son `MutableStateFlow` : le test prépare les données et vérifie ce qui a été écrit, sans configurer d'appels attendus comme avec Moq.
- `verify()` lit les constructeurs, pas les lambdas : pour `single { HttpClient { … } }`, il faut déclarer dans `extraTypes` ce que Ktor crée lui-même (`HttpClientEngine`, `HttpClientConfig`), comme `Context` qu'apporte Koin Android.
- Un test n'a de valeur que s'il échoue quand la règle disparaît : le casser exprès une fois (mutation) le prouve.

## Commandes

```bash
./gradlew allTests                    # tous les modules, JVM et simulateur iOS
./gradlew :app:testAndroidHostTest    # vérification du graphe Koin
./gradlew :features:live:testAndroidHostTest
# Tests appareil (émulateur lancé) : démarrage de l'app, navigation, barre d'état (étape 13b)
./gradlew :androidApp:connectedDebugAndroidTest :app:connectedAndroidDeviceTest
```

Suivi : l'étape 13c ajoute les tests d'interface XCUITest de la barre native iOS (`xcodebuild test -project iosApp/iosApp.xcodeproj -scheme iosApp -destination 'platform=iOS Simulator,name=iPhone 17'`), voir [13 — Base UI](13-base-ui.md#13c--barre-donglets-native-ios). L'étape 13b ajoute les tests Compose UI (`runComposeUiTest`, simulateur iOS) et les tests instrumentés Android (émulateur, aussi en CI), voir [13 — Base UI](13-base-ui.md#tests-ajoutés).

## Suivi

- [x] Outillage (orbit-test, Turbine, MockEngine, koin-test) et fakes dans `core/testing`
- [x] Tests des ViewModels, du repository et de l'API, du graphe Koin
- [x] Commit
