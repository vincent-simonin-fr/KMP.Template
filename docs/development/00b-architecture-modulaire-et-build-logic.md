# 0b — Architecture modulaire et build-logic

> Statut : **terminé**. `app`, `core/*`, `features/home` et convention plugins créés, build Android + iOS vérifié, commité.

## Concept

- **Module Gradle** : une unité de compilation avec ses propres dépendances. Une dépendance absente empêche la compilation, ce qui fait respecter les frontières par le compilateur. Équivalent .NET : un projet (`.csproj`) dans une solution.
- **Convention plugin** : un plugin Gradle écrit dans le projet (`build-logic/`). Il regroupe la configuration commune à plusieurs modules (cibles Android/iOS, SDK, version JVM). Équivalent .NET : un `Directory.Build.props` partagé.

## Sources étudiées

| Projet | Ce qu'on a repris | Ce qu'on a écarté |
|---|---|---|
| [Now in Android](https://github.com/android/nowinandroid) | `core/*` découpé par source de données, `core/testing`, `build-logic`, use cases au besoin | Données uniquement horizontales |
| [Article de Fadi Bouteraa](https://medium.com/@fadibouteraa/scaling-kotlin-multiplatform-a-feature-oriented-clean-architecture-for-real-products-2a838ddf1314) | Features verticales (`ui` / `domain` / `data`), `Result` scellé, `DispatcherProvider` | Bus d'événements entre features, `core` fourre-tout |
| [openMF kmp-project-template](https://github.com/openMF/kmp-project-template/blob/dev/docs/architecture/ARCHITECTURE.md) | `core/common` | Séparation `core-base` / `core` (inutile avec une copie unique du template), ~45 modules |
| [rick-and-morty-api](https://github.com/MathieuPerroud/rick-and-morty-api) | Routes déclarées par feature, composants d'écran réutilisables | 5 modules par feature, sous-module `api` pour les routes, `buildSrc`, Store maison |

## Décisions

- Architecture verticale par défaut, avec **promotion vers `core`** dès que deux features partagent une donnée. Détail dans [patterns.md](patterns.md), section 7.
- `core/` organisé **par couches, comme une feature** : `domain` (entités partagées, interfaces des repositories), `infrastructure/` (`network`, `database`, `datastore`, `repository`), `ui` (un seul module depuis l'audit après l'étape 8 ; d'abord `ui/designsystem`), `common`, `testing`.
- `features/<nom>/` : **un seul module** par feature, avec sa route et les packages `ui` / `domain` / `data`. `features/home` est créé dès maintenant avec l'écran de démonstration ; les autres features viendront à l'étape 4.
- `features/` est à la racine, à côté de `core/` et pas dedans : `features` dépend de `core`, jamais l'inverse, et le dossier le montre.
- **Navigation dans `app`** : les écrans exposent des callbacks, `app` tient la pile et associe chaque route à son écran. Une feature ne connaît jamais une autre feature, d'où l'absence de `core/ui/navigation` et de sous-modules `api`.
- Une seule base Room, dans `core/infrastructure/database`.
- Use cases seulement au besoin.
- Composants d'écran réutilisables, par simple convention, sans type de base ([patterns.md](patterns.md), section 3b).
- Convention plugins `template.kmp.library` et `template.kmp.compose`, écrits en scripts `.gradle.kts` dans `build-logic/`.
- Le module d'assemblage `shared` est renommé **`app`** (composition root). Son framework iOS s'appelle `ComposeApp`, car `App` entrerait en conflit avec le protocole `App` de SwiftUI.
- Namespace Android calculé depuis le chemin du module (`:core:infrastructure:network` donne `com.example.appmobiletemplate.core.infrastructure.network`).
- Modules référencés par accesseurs typés : `projects.core.infrastructure.network`.
- `app` applique lui aussi `template.kmp.compose` et dépend de tous les modules `core/*` et de `features/home` ; ses tests dépendent de `core/testing`.

**Pourquoi `core` et `core/infrastructure`** : en Clean Architecture, l'infrastructure ne couvre que la technique (réseau, base, préférences). Or `core` contient aussi du domaine (`core/domain`) et de l'UI (`core/ui`). `core` n'est donc pas une couche, mais tout ce que les features réutilisent (« shared kernel »). Ses sous-dossiers rendent les couches visibles, et seul l'accès technique aux données s'appelle `core/infrastructure`. Dans une feature, le package garde le nom `data`.

**Pourquoi `app` reste à la racine** : iOS a besoin d'un module Kotlin qui produit le framework `ComposeApp` et connaît toutes les features. `core` ne peut pas jouer ce rôle (il ne dépend pas des features), ni `androidApp` (interdit par AGP 9). `app` est le point de câblage : thème, navigation (étape 4), Koin (étape 5). Équivalent .NET : `Program.cs` et l'enregistrement des services.

## Ce qu'on a fait

| Fichier | Rôle |
|---|---|
| `build-logic/settings.gradle.kts` | Build inclus ; réutilise `gradle/libs.versions.toml` |
| `build-logic/convention/build.gradle.kts` | Plugin `kotlin-dsl` ; plugins Android, Kotlin et Compose en `compileOnly` |
| `build-logic/convention/src/main/kotlin/template.kmp.library.gradle.kts` | Cibles `iosArm64`, `iosSimulatorArm64`, `android` ; SDK ; JVM 11 ; namespace ; tests sur la JVM ; `kotlin-test` |
| `build-logic/convention/src/main/kotlin/template.kmp.compose.gradle.kts` | `template.kmp.library` + plugins et dépendances Compose |
| `settings.gradle.kts` | `includeBuild("build-logic")`, accesseurs typés, `include` de `app`, des 8 modules `core` et de `features/home` |
| `core/*/build.gradle.kts` | Un plugin + les dépendances du graphe ci-dessous ; aucun code pour l'instant |
| `shared/` → `app/` | Renommé ; `build.gradle.kts` réduit à ce qui lui est propre : framework iOS `ComposeApp`, tests instrumentés, dépendances. Ne garde que `App()` (thème + `HomeScreen`) et `MainViewController` |
| `features/home/` | `HomeRoute`, écran de démo (`ui/HomeScreen.kt`), `Greeting`, `sayHello`, `Platform` et ses `actual` (`domain/`), ressources Compose, tests |
| `iosApp/iosApp.xcodeproj/project.pbxproj`, `ContentView.swift` | Étape de build `:app:embedAndSignAppleFrameworkForXcode`, `import ComposeApp` |
| `template.kmp.compose.gradle.kts` (suite) | Active `androidResources` pour tous les modules Compose (nécessaire aux ressources Compose) |
| `gradle/libs.versions.toml` | Ajout des artefacts des plugins Gradle utilisés par `build-logic` |

Graphe de dépendances :

```
core:common                                              -> (rien)
core:ui                                                  -> (Compose, Coil)
core:domain                                              -> common
core:infrastructure:network                              -> common
core:infrastructure:database, core:infrastructure:datastore -> common, domain
core:infrastructure:repository                           -> network, database, datastore, domain, common
core:testing                                             -> domain, common (+ kotlin-test exposé en api)
features:home                                            -> (rien pour l'instant)
app                                                      -> tous les core/*, features:home ; ses tests -> core:testing
```

Vérifications : `./gradlew :androidApp:assembleDebug`, `:app:linkDebugFrameworkIosSimulatorArm64`, `:features:home:testAndroidHostTest`, `:features:home:iosSimulatorArm64Test`, et le build Xcode de `iosApp` pour le simulateur passent, sans avertissement de configuration Gradle.

## À retenir

- Un précompiled script plugin (`template.kmp.library.gradle.kts`) s'écrit comme un `build.gradle.kts`. Son nom de fichier devient l'identifiant du plugin.
- Dans `build-logic`, les plugins sont en `compileOnly` : ils sont chargés une seule fois par le `build.gradle.kts` racine (`apply false`). Cela évite que le plugin Kotlin soit chargé plusieurs fois.
- Dans un convention plugin, le catalog `libs` n'a pas d'accès typé : on passe par `the<VersionCatalogsExtension>().named("libs")` puis `findLibrary(...)` / `findVersion(...)`.
- Un module vide compile sans problème : ses tâches de compilation sont simplement marquées `NO-SOURCE`.
- Un dossier comme `core/infrastructure` peut ne contenir que des sous-modules, sans `build.gradle.kts` : Gradle le traite comme un simple conteneur.
- Le package des ressources Compose dépend du chemin du module : `appmobiletemplate.features.home.generated.resources`.

## Suivi

- [x] Commit
- [x] Le développeur sait expliquer : un convention plugin, le graphe de dépendances, pourquoi `compileOnly`
