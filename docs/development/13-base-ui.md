# 13 — Base UI

Conception : [docs/specs/2026-12-03-base-ui-design.md](../specs/2026-12-03-base-ui-design.md). Étape découpée en 13a (thème), 13b (Koin au lancement, navigation par piles, barre d'état), 13c (barre native iOS), 13d (capsule Android, marges, recherche).

## 13a — Thème centralisé

### Concept

Un **design system piloté par une couleur de départ** : on déclare une seule couleur de marque, et une bibliothèque (MaterialKolor) calcule toute la palette Material 3, en clair et en sombre (une trentaine de rôles : `primary`, `primaryContainer`, `surface`, etc.), avec des contrastes lisibles.
Les composants ne connaissent pas la couleur de la marque. Ils lisent les rôles (`MaterialTheme.colorScheme.primary`), si bien que changer la marque ne touche aucun écran.

Équivalent .NET : un `ResourceDictionary` WPF fusionné dans `App.xaml`, dont les `DynamicResource` sont recalculées à partir d'une couleur d'accent.

### Ce qu'on a fait

- **`core/ui/.../theme/Brand.kt`** : `Brand.seedColor = Color(0xFFE0218A)`. C'est **le seul endroit à modifier pour changer de marque**.
- **`ColorScheme.kt`** : `appColorScheme(isDark)` appelle `dynamicColorScheme` de MaterialKolor 5.0.1.
  - Elle n'est pas composable : elle servira aussi à donner la couleur de l'app à la barre native iOS (13c).
  - **`PaletteStyle.Vibrant`** avec **`specVersion = SPEC_2025`** (les règles de couleur de Material 3 Expressive), écrit explicitement alors que le défaut de MaterialKolor 5.0.1 est `SPEC_2021`.
  - Ce choix a été fait sur une planche comparant 3 styles × 2 spécifications, en clair et en sombre, avec les vraies valeurs de MaterialKolor :
    - `TonalSpot`, le style par défaut, désature le fuchsia en vieux rose (`#8A4A64`), et le test de saturation échoue avec lui ;
    - `Fidelity` place la couleur brute dans `primaryContainer` (c'est ce que dit sa documentation dans le code de MaterialKolor) et ajoute une tertiaire verte, la couleur complémentaire ;
    - `Vibrant` 2025 donne une couleur principale vive (`#AB1C69` en clair, `#FF87BA` en sombre), des conteneurs rose vif et une tertiaire bleue.
  - Écart avec la doc MaterialKolor : elle recommande `rememberDynamicColorScheme` dans Compose. Nous appelons `dynamicColorScheme`, son point d'entrée général et non composable, avec un `remember` dans `AppTheme`. La barre iOS (13c) doit pouvoir obtenir la palette hors de Compose.
- **`ColorSchemeTest`**, sur Android et iOS. Il vérifie que la couleur principale reste fuchsia (teinte de 310 à 345°, saturation d'au moins 0,6 en clair) et que le fond est clair en mode clair et sombre en mode sombre.
- **Police Plus Jakarta Sans 2.7.1**.
  - Ses 5 fichiers TTF statiques (Regular, Medium, SemiBold, Bold, ExtraBold) sont dans `core/ui/src/commonMain/composeResources/font/`. Chaque fichier donne un accesseur (`Res.font.plus_jakarta_sans_bold`). Les minuscules sont une convention du projet, alignée sur les ressources Android, et non une exigence de Compose Multiplatform (sa doc montre `Res.font.Inter_24pt_Regular`).
  - Sa licence OFL est embarquée dans `composeResources/files/licenses/`. La licence l'exige pour distribuer la police.
- **`Typography.kt`** : `appTypography()` applique la police aux 15 styles Material 3.
  - Les grands titres (`display*`, `headline*`) sont en ExtraBold et les titres (`title*`) en SemiBold.
  - Elle est composable, car `Font(Res.font.…)` charge le fichier depuis les ressources.
- **`AppTheme.kt`** : `AppTheme(darkTheme)` réunit les couleurs (avec `remember`, pour ne pas recalculer la palette à chaque recomposition) et la typographie. `App` l'utilise à la place de `MaterialTheme`.
- Les couleurs dynamiques d'Android 12 (Material You) ne sont pas utilisées : la marque prime.
- **Icônes** : les 8 icônes de `core/ui/composeResources/drawable` passent de Material Symbols Outlined (graisse 400) à **Material Symbols Rounded, graisse 300**. Elles ont un trait plus fin et arrondi, plus raffiné et accordé à Plus Jakarta Sans. Elles suivent la procédure de la doc Compose Multiplatform (Resources › Icons) :
  - on part du XML Android officiel, `symbols/android/<nom>/materialsymbolsrounded/<nom>_wght300_24px.xml` du dépôt `google/material-design-icons` (`_wght300fill1_` pour les versions pleines) ;
  - on met `android:fillColor="#000000"` et on retire `android:tint`, car Compose Multiplatform ne lit pas les références aux ressources Android ;
  - la couleur est appliquée par `Icon` (`LocalContentColor`) ;
  - `android:autoMirrored` est gardé sur la flèche retour, pour qu'elle s'inverse dans les langues qui se lisent de droite à gauche ;
  - la source exacte est notée en tête de chaque fichier.
- **Icône pleine pour l'onglet sélectionné** : `AppTab` a un `selectedIcon` (`ic_home_filled`, `ic_live_filled`, `ic_library_filled`), affiché par la barre quand l'onglet est actif. La loupe n'a pas de version pleine chez Google (le fichier « rempli » est identique) : `ic_search_filled` est la loupe en graisse 600, dont le trait plus épais marque la sélection. Sur iOS, la barre native (13c) fera de même avec les variantes `.fill` des SF Symbols.
- L'écran de démo Accueil ne peint plus son fond en `primaryContainer` : comme les autres écrans, il garde le fond du thème (clair en mode clair). Le fuchsia sert de couleur d'accent (boutons, sélection, icônes actives), pas de fond.

### À retenir

- Un composant ne contient **jamais de couleur ni de police en dur**. Il lit `MaterialTheme.colorScheme` et `MaterialTheme.typography` (voir [patterns.md](patterns.md), section 3b).
- Avec `Vibrant` 2025, `primaryContainer` est un rose vif (`#FF6DAF`). Il faut le réserver aux petites surfaces mises en avant, pas aux fonds d'écran : le fuchsia est une couleur d'accent.
- MaterialKolor a deux surcharges de `dynamicColorScheme`. L'une prend `seedColor` en premier paramètre, l'autre `primary`. Il faut **nommer** `seedColor = …`, sinon on appelle l'autre sans s'en rendre compte, et la couleur devient la couleur principale imposée au lieu de la couleur de départ.
- Le réglage Sombre de l'app ne changeait pas la couleur des icônes de la barre d'état Android : `enableEdgeToEdge` suit le mode du système. Corrigé en 13b.

## 13b — Koin au lancement, navigation par piles, barre d'état

Plan : [docs/plans/2026-12-03-13b-koin-navigation.md](../plans/2026-12-03-13b-koin-navigation.md).

### Concept

- **Koin démarré au lancement** : le conteneur est construit une fois par la plateforme, avant le premier écran, et non plus par un composable. Équivalent .NET : le `ServiceCollection` construit dans `Program.cs`, et non dans une vue. C'est nécessaire pour 13c, où iOS aura plusieurs racines Compose (une par onglet) qui partagent le même conteneur.
- **Navigation en état + événements** : `NavigationState` tient l'onglet courant et une pile par onglet ; `Navigator` reçoit les événements (`selectTab`, `navigate`, `goBack`) et modifie cet état ; `NavDisplay` affiche. Équivalent .NET : un service de navigation qui manipule des `ObservableCollection`, sans référence aux vues.
- **Barre d'état** : ses icônes (heure, batterie) suivent le thème de l'app, et non celui du téléphone.

### Ce qu'on a fait

| Fichier | Rôle |
|---|---|
| `app/…/di/KoinInit.kt` | `appModules` (déplacé depuis `App.kt`) et `initKoin(config)`, modèle KMP de la doc Koin |
| `app/…/di/KoinInit.ios.kt` | `initKoinIos()`, appelé depuis Swift sous le nom `KoinInit_iosKt.doInitKoinIos()` |
| `KMPTemplateApplication.kt` | `initKoin { androidContext(…); androidLogger() }` après Sentry (`koin-android` 4.2.2) |
| `iOSApp.swift` | `doInitKoinIos()` après Sentry |
| `App.kt` | Plus de `KoinApplication` ; appelle `SystemBarsStyle(dark)` avant `AppTheme` |
| `MainActivity.kt` | `AppAndroidPreview` supprimé : un aperçu ne démarre pas l'`Application`, donc pas Koin |
| `app/…/navigation/NavigationState.kt` | `rememberNavigationState`, `NavigationState` (`currentTab`, `backStacks`, `tabsInUse`), `toEntries` (décorateurs d'état et de ViewModel par pile) |
| `app/…/navigation/Navigator.kt` | `selectTab`, `navigate` (empile sur l'onglet courant), `goBack` (dépile, ou revient à l'Accueil depuis la racine d'un autre onglet) |
| `app/…/navigation/AppNavigation.kt` | Branche l'`entryProvider`, la barre et `NavDisplay` sur `Navigator` ; `navConfig` passe en `internal` |
| `app/…/SystemBarsStyle.kt` (+ `.android.kt`, `.ios.kt`) | `expect`/`actual` : sur Android, `WindowCompat.getInsetsController(…).isAppearanceLight*Bars = !darkTheme` dans un `SideEffect` (barre de navigation à partir de l'API 29 seulement) ; vide sur iOS (13c) |

Références suivies : doc Koin « Starting Koin » (KMP), recette [nav3-recipes › multiplestacks](https://github.com/android/nav3-recipes/tree/main/app/src/main/java/com/example/nav3recipes/multiplestacks), doc Android « Edge-to-edge › System bar icons ». Écarts avec les recettes (onglets repérés par `AppTab`, `navConfig` pour iOS, décorateur de ViewModel ajouté, barre d'état réglée depuis Compose) : justifiés dans le plan, section « Adaptations ».

### Tests ajoutés

| Risque | Test | Où il tourne |
|---|---|---|
| Koin non démarré, ou démarré deux fois | `KoinStartupTest` (sans Activity), `AppStartupTest` (app réelle, onglet Accueil affiché) | émulateur Android |
| Un module iOS (`actual`) ne se résout pas | `KoinInitTest` | simulateur iOS |
| Règles de retour et de changement d'onglet | `NavigatorTest` (8 cas) | JVM, simulateur iOS, émulateur |
| État ou ViewModel d'un onglet perdu au changement d'onglet | `NavigationStateUiTest` (Compose UI test) | simulateur iOS |
| Icônes des barres système illisibles ou qui ne suivent pas le thème | `SystemBarsStyleTest` : la barre d'état suit l'app ; les icônes de la barre de navigation contrastent avec son fond | émulateur Android (API 37 et 35 en CI ; API 28 vérifiée en local) |

Vérifié par mutation : sans le décorateur d'état, ou sans celui de ViewModel, `NavigationStateUiTest` échoue ; avec l'indicateur de la barre de navigation inversé, `SystemBarsStyleTest` échoue.
Vérifié à l'écran sur Android : Réglages ↔ Accueil, position de Direct conservée après un passage par Bibliothèque, retour Direct → Accueil puis sortie ; barre d'état correcte pour téléphone clair / app sombre, téléphone sombre / app clair, et app sur Système. Sur iOS : lancement et lecture du réglage de thème.

### À retenir

- Avec Koin démarré par `startKoin`, `koinInject` et `koinViewModel` le trouvent sans composable `KoinApplication`.
- Kotlin/Native renomme en `doInit…` les fonctions exportées qui commencent par `init` (préfixe réservé en Objective-C) : le nom exact se lit dans `ComposeApp.framework/Headers/ComposeApp.h`.
- Les tests Compose UI communs ne tournent pas en test local Android (`androidHostTest`), seulement sur appareil : dans `app`, dont `commonTest` tourne aussi en local, le test de navigation est donc dans `iosTest`.
- `ui-test-junit4` 1.12.1 tire Espresso 3.5.0, qui appelle `InputManager.getInstance`, absent des API Android récentes : Espresso 3.7.0 est déclaré dans les tests appareil.
- Avec le plugin Android KMP bibliothèque, `connectedCheck` ne lance pas `connectedAndroidDeviceTest` : la CI nomme les deux tâches.
- Avant l'API 29, `enableEdgeToEdge` peint le fond de la barre de navigation (3 boutons) d'après le thème du téléphone, une seule fois. Y changer la couleur des icônes selon l'app les rend illisibles (blanc sur blanc). `SystemBarsStyle` ne touche donc la barre de navigation qu'à partir de l'API 29, où son fond est transparent et le contraste assuré par le système. Trouvé à la relecture finale, reproduit puis corrigé sur un émulateur API 28 (`Api28_Test`).

