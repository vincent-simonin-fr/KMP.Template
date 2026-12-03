# 04 — Navigation 3

> Statut : **terminé**. Quatre onglets (Accueil, Direct, Recherche, Bibliothèque), une pile sauvegardée par onglet ; testé sur l'émulateur Android.

## Concept

- La pile de navigation est une **liste de routes** qui appartient à l'app : naviguer, c'est `backStack.add(SearchRoute)` ; revenir, c'est `removeLastOrNull()`.
- `NavDisplay` affiche l'écran qui correspond à la dernière route de la liste (`entryProvider`).
- `app` détient la pile ; les écrans naviguent par callbacks (voir [patterns.md](patterns.md), section 4).

Équivalent .NET : une `ObservableCollection` de pages manipulée soi-même, au lieu d'un `Frame.Navigate` opaque.

**Pourquoi des routes `@Serializable`** : une pile gardée par `remember` serait perdue à la rotation Android (le piège de l'étape 2). `rememberNavBackStack` la sauvegarde, ce qui demande de sérialiser chaque route. Sur iOS il n'y a pas de réflexion : `app` déclare toutes les routes dans un `SerializersModule`.

## Ce qu'on a fait

### 4a — Navigation 3 dans app

| Fichier | Rôle |
|---|---|
| `gradle/libs.versions.toml` | `navigation3` 1.2.0 (`navigation3-ui` JetBrains, `navigation3-runtime` Google), `lifecycle-viewmodel-navigation3` 2.11.0, `kotlinx-serialization-core` 1.13.0, plugin `kotlinSerialization` |
| `build.gradle.kts`, `build-logic/convention/build.gradle.kts` | Plugin serialization chargé une fois (`apply false`) et disponible pour `build-logic` (`compileOnly`) |
| `build-logic/…/template.kmp.feature.gradle.kts` | Nouveau convention plugin des features : `template.kmp.compose` + serialization + ViewModel, Orbit, `navigation3-runtime` |
| `features/home/build.gradle.kts` | Réduit à `id("template.kmp.feature")` |
| `features/home/…/HomeRoute.kt` | `@Serializable data object HomeRoute : NavKey` |
| `app/…/navigation/AppNavigation.kt` | `SerializersModule` des routes, `rememberNavBackStack`, `NavDisplay`, décorateurs (état sauvegardé et ViewModel par entrée), route → écran |
| `app/…/App.kt` | `MaterialTheme { AppNavigation() }` |

Vérifié : build Android et iOS, lancement sur le simulateur iOS.

### 4b — Search et barre du bas

| Fichier | Rôle |
|---|---|
| `core/ui/composeResources/drawable/ic_*.xml` | Icônes Material Symbols (Apache 2.0 ; Outlined à l'origine, Rounded graisse 300 depuis l'étape 13a) : `ic_home` (home), `ic_live` (radio), `ic_search` (search), `ic_library` (library_music) |
| `core/ui/build.gradle.kts` | `publicResClass = true` : `app` et les features utilisent `Res.drawable.ic_*` |
| `features/search/` | `SearchRoute` et `SearchScreen` (page vide) ; `build.gradle.kts` = `template.kmp.feature` |
| `settings.gradle.kts`, `app/build.gradle.kts` | Inclusion de `:features:search` |
| `app/…/navigation/AppTab.kt` | `enum class AppTab(label, icon, root)` : les onglets dans l'ordre d'affichage |
| `app/…/navigation/AppNavigation.kt` | Une pile par onglet, décorateurs par pile, `Scaffold` + `NavigationBar`, retour « sortie par l'accueil » |

```kotlin
// Une pile par onglet, chacune avec ses décorateurs
val backStacks = AppTab.entries.associateWith { tab -> rememberNavBackStack(navConfig, tab.root) }
val entriesByTab = backStacks.mapValues { (_, backStack) ->
    rememberDecoratedNavEntries(backStack, listOf(/* décorateurs */), entryProvider)
}
// La pile Accueil reste sous l'onglet courant
val entries = if (currentTab == AppTab.HOME) homeEntries else homeEntries + entriesByTab.getValue(currentTab)
```

Vérifié : build Android et iOS, barre du bas affichée sur le simulateur iOS.

### 4c — Direct et Bibliothèque

| Fichier | Rôle |
|---|---|
| `features/library/` | `LibraryRoute`, `LibraryScreen` (écrits par le développeur sur le modèle de Search) |
| `features/live/` | `LiveRoute`, `LiveScreen` (Direct) |
| `settings.gradle.kts`, `app/build.gradle.kts` | Inclusion et dépendance des deux modules |
| `app/…/navigation/AppNavigation.kt`, `AppTab.kt` | `subclass(...)`, `entry<...>`, onglets `LIVE` et `LIBRARY` |

Vérifié sur l'émulateur Android : le compteur de l'Accueil est conservé après un passage sur Direct ; Retour depuis la racine de Direct ramène à l'Accueil ; une rotation sur Recherche reste sur Recherche.

Suivi : en 13b, ce code est remplacé par la recette officielle « multiple back stacks » (`NavigationState`, `Navigator`, `toEntries`), voir [13 — Base UI](13-base-ui.md#13b--koin-au-lancement-navigation-par-piles-barre-détat).

## À retenir

- `NavKey` vient de `androidx.navigation3:navigation3-runtime` (Google, multiplateforme) ; l'UI (`NavDisplay`) de `org.jetbrains.androidx.navigation3:navigation3-ui`. Les features n'ont besoin que du runtime.
- Oublier une route dans le `SerializersModule` de `app` compile, mais plante sur iOS au moment de sauvegarder la pile.
- `rememberViewModelStoreNavEntryDecorator` : un ViewModel par entrée de la pile, détruit quand l'entrée est retirée.
- Avec une pile par onglet, les décorateurs doivent être **propres à chaque pile** (`rememberDecoratedNavEntries`). Avec des décorateurs partagés, quitter un onglet retirerait ses entrées de l'affichage et détruirait leurs ViewModels.
- « Sortie par l'accueil » : au retour depuis la racine d'un autre onglet, on revient à l'Accueil ; depuis la racine de l'Accueil, on quitte l'app.
- Ressources Compose : la classe `Res` est `internal` par défaut. Pour partager des ressources entre modules (`core/ui`), `compose.resources { publicResClass = true }`.
- `Modifier.padding(padding).consumeWindowInsets(padding)` sur le contenu du `Scaffold` : évite que les écrans ajoutent une seconde fois la marge des barres système.
- Un module créé sur le disque n'existe pas pour Gradle tant qu'il n'est pas dans `settings.gradle.kts` (`include`), et `app` ne voit ses classes qu'avec la dépendance (`implementation(projects.features.x)`) puis un Gradle sync. Sinon : « Unresolved reference ». Équivalent .NET : projet absent de la `.sln` et non référencé.
- L'ordre des valeurs de l'`enum AppTab` est l'ordre d'affichage des onglets.
- `rememberSaveableStateHolderNavEntryDecorator` est dans `androidx.navigation3.runtime` (et non plus dans `androidx.compose.runtime.saveable`).

## Suivi

- [x] 4a : Navigation 3 dans `app`, pile sauvegardée, plugin `template.kmp.feature`
- [x] 4b : `features/search` (écran vide) et barre du bas, une pile par onglet
- [x] 4c : `features/library` (développeur) et `features/live`
- [x] Commit
