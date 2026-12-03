# 05 — Koin

> Statut : **terminé**. Koin en place ; `HomeViewModel`, `Greeting` et `Platform` sont fournis par Koin. Vérifié sur Android et iOS.

## Concept

On **déclare** dans un `module { }` comment construire chaque classe, et Koin les assemble. Chaque classe reçoit ses dépendances **par son constructeur** : elle ne crée plus ce dont elle a besoin.

| Koin | Équivalent .NET |
|---|---|
| `module { … }` | Une extension `AddHomeFeature(this IServiceCollection)` |
| `single { }` / `singleOf(::X)` | `AddSingleton` |
| `factory { }` / `factoryOf(::X)` | `AddTransient` |
| `viewModelOf(::HomeViewModel)` | Service scopé à l'écran (l'entrée de navigation) |
| `KoinApplication(configuration = koinConfiguration { modules(…) })` | `builder.Services…` puis `Build()` |
| `koinViewModel()` | Résolution depuis l'UI |

## Ce qu'on a fait

### 5a — Koin en place

| Fichier | Rôle |
|---|---|
| `gradle/libs.versions.toml` | `koin = "4.2.2"` : `koin-core`, `koin-compose`, `koin-compose-viewmodel` |
| `build-logic/…/template.kmp.feature.gradle.kts` | Les features reçoivent `koin-core` et `koin-compose-viewmodel` |
| `app/build.gradle.kts` | `koin-core`, `koin-compose` |
| `features/home/…/di/HomeModule.kt` | `val homeModule = module { viewModelOf(::HomeViewModel) }` |
| `features/home/…/ui/HomeScreen.kt` | `HomeScreen(viewModel: HomeViewModel = koinViewModel())` |
| `app/…/App.kt` | `KoinApplication(configuration = koinConfiguration { modules(homeModule) })` autour du thème et de la navigation |

Décisions : Koin 4.2.2 ; démarrage dans `App()` (commun à Android et iOS, pas de classe `Application`, `Context` Android injecté automatiquement) ; un module Koin par feature, listé par `app`.

Vérifié : build Android et iOS ; sur l'émulateur Android, Koin démarre (« Started 3 definitions ») et `HomeViewModel` fonctionne.

### 5b — `Greeting` injecté (développeur)

| Fichier | Rôle |
|---|---|
| `features/home/…/ui/HomeViewModel.kt` | `class HomeViewModel(greeting: Greeting) : ViewModel(), …` : constructeur primaire |
| `features/home/…/di/HomeModule.kt` | `factoryOf(::Greeting)` |

### 5c — `Platform` fourni par Koin

| Fichier | Rôle |
|---|---|
| `features/home/…/domain/Platform.kt` | Interface seule ; `expect fun getPlatform()` supprimé (et ses `actual`) |
| `features/home/…/domain/Greeting.kt` | `class Greeting(private val platform: Platform)` |
| `features/home/…/di/HomePlatformModule.kt` (+ `.android.kt`, `.ios.kt`) | `expect val homePlatformModule: Module` ; chaque plateforme déclare `single<Platform> { AndroidPlatform() }` ou `IOSPlatform()` |
| `features/home/…/di/HomeModule.kt` | `includes(homePlatformModule)` : `app` ne liste toujours que `homeModule` |

Vérifié : Android (« Started 5 definitions », message affiché) et lancement sur le simulateur iOS.

Suivi : en 13b, `KoinApplication` dans `App()` est remplacé par `initKoin`, appelé au lancement par chaque plateforme, voir [13 — Base UI](13-base-ui.md#13b--koin-au-lancement-navigation-par-piles-barre-détat).

## À retenir

- `KoinMultiplatformApplication` est déprécié depuis Koin 4.2 : on utilise `KoinApplication(configuration = koinConfiguration { … })`.
- `koinViewModel()` passe par le `ViewModelStore` de l'entrée de navigation : un ViewModel par écran de la pile, comme avec `viewModel { }`.
- Les paramètres de constructeur se mettent entre parenthèses **après le nom de la classe** (`class HomeViewModel(greeting: Greeting) : ViewModel()`), jamais dans la liste des supertypes après `:`. Sinon toute la classe devient invalide et ses membres sont « unresolved » ailleurs.
- `viewModelOf(::X)` / `factoryOf(::X)` lisent le constructeur et demandent chaque paramètre à Koin.
- `includes(...)` compose des modules : un module de feature peut inclure son module de plateforme.
- Une déclaration oubliée compile, mais plante à l'exécution (`NoDefinitionFoundException`).

## Suivi

- [x] 5a : Koin en place, `homeModule`, `koinViewModel()`
- [x] 5b (développeur) : `HomeViewModel` reçoit `Greeting` par son constructeur, déclaré dans `homeModule`
- [x] 5c : `Platform` fourni par un module Koin par plateforme (remplace `expect fun getPlatform()`)
- [x] Commit
