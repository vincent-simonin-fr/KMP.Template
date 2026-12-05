# 13 — Base UI

Conception : [docs/specs/2026-12-03-base-ui-design.md](../specs/2026-12-03-base-ui-design.md). Étape découpée en 13a (thème), 13b (Koin au lancement, navigation par piles, barre d'état), 13c (barre native iOS), 13d (capsule Android, marges, recherche), 13e (textes centralisés), 13f (recherche dans la barre du bas).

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
- **Icône pleine pour l'onglet sélectionné** : `AppTab` a un `selectedIcon` (`ic_home_filled`, `ic_live_filled`, `ic_library_filled`), affiché par la barre quand l'onglet est actif. La loupe n'a pas de version pleine chez Google (le fichier « rempli » est identique) : `ic_search_filled` est la loupe en graisse 600, dont le trait plus épais marque la sélection. Sur iOS, la barre native reprend ces mêmes icônes (voir 13c, « Icônes de la barre iOS »).
- L'écran de démo Accueil ne peint plus son fond en `primaryContainer` : comme les autres écrans, il garde le fond du thème (clair en mode clair). Le fuchsia sert de couleur d'accent (boutons, sélection, icônes actives), pas de fond.

### À retenir

- Un composant ne contient **jamais de couleur ni de police en dur**. Il lit `MaterialTheme.colorScheme` et `MaterialTheme.typography` (voir [patterns.md](patterns.md), section 3b).
- Avec `Vibrant` 2025, `primaryContainer` est un rose vif (`#FF6DAF`). Il faut le réserver aux petites surfaces mises en avant, pas aux fonds d'écran : le fuchsia est une couleur d'accent.
- MaterialKolor a deux surcharges de `dynamicColorScheme`. L'une prend `seedColor` en premier paramètre, l'autre `primary`. Il faut **nommer** `seedColor = …`, sinon on appelle l'autre sans s'en rendre compte, et la couleur devient la couleur principale imposée au lieu de la couleur de départ.
- Le réglage Sombre de l'app ne changeait pas la couleur des icônes de la barre d'état Android : `enableEdgeToEdge` suit le mode du système. Corrigé en 13b.

## 13b — Koin au lancement, navigation par piles, barre d'état

Plan : [docs/plans/2026-12-03-13b-koin-navigation.md](../plans/2026-12-03-13b-koin-navigation.md). En 13c, `SystemBarsStyle` devient `PlatformAppearance` et la lecture du thème passe de `App` à `AppRoot`.

### Concept

- **Koin démarré au lancement** : le conteneur est construit une fois par la plateforme, avant le premier écran, et non plus par un composable. Équivalent .NET : le `ServiceCollection` construit dans `Program.cs`, et non dans une vue. C'est nécessaire pour 13c, où iOS aura plusieurs racines Compose (une par onglet) qui partagent le même conteneur.
- **Navigation en état + événements** : `NavigationState` tient l'onglet courant et une pile par onglet ; `Navigator` reçoit les événements (`selectTab`, `navigate`, `goBack`) et modifie cet état ; `NavDisplay` affiche. Équivalent .NET : un service de navigation qui manipule des `ObservableCollection`, sans référence aux vues.
- **Barre d'état** : ses icônes (heure, batterie) suivent le thème de l'app, et non celui du téléphone.

### Ce qu'on a fait

| Fichier | Rôle |
|---|---|
| `app/…/di/KoinInit.kt` | `appModules` (déplacé depuis `App.kt`) et `initKoin(config)`, modèle KMP de la doc Koin (depuis l'audit du 4 décembre 2026 : `initKoin(isDebug, config)`) |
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

## 13c — Barre d'onglets native iOS

Plans : [docs/plans/2026-12-03-13c-ios-tab-bar.md](../plans/2026-12-03-13c-ios-tab-bar.md), puis [docs/plans/2026-12-04-13c-top-bar.md](../plans/2026-12-04-13c-top-bar.md) (icônes monochromes, barre du haut native).

### Concept

Sur iOS, la barre d'onglets est la vraie barre du système (`UITabBarController` d'UIKit, avec des `UITab`), avec l'effet Liquid Glass sur iOS 26 et plus, et chaque onglet héberge **sa propre racine Compose** qui affiche la pile de cet onglet. Kotlin reste la source : libellés des onglets (`AppTab`), icônes (les XML Material de `core/ui`, recopiés en SVG pour Xcode) et réglage de thème. Swift n'ajoute que ce qui est natif : la barre. Elle est monochrome : l'onglet sélectionné a son icône pleine sur la pastille grise du système, les autres sont en contour.
Équivalent .NET : des contrôles WPF hébergés dans une fenêtre native (`ElementHost` dans WinForms), chacun avec son état, sous un menu fourni par le système.

### Ce qu'on a fait

| Fichier | Rôle |
|---|---|
| `app/…/AppRoot.kt` | Racine commune à chaque arbre Compose : lit le réglage de thème, appelle `PlatformAppearance`, puis `AppTheme` |
| `app/…/PlatformAppearance.kt` (+ `.android.kt`, `.ios.kt`) | Ex-`SystemBarsStyle`, reçoit aussi le `ThemeMode`. iOS : `overrideUserInterfaceStyle` sur les fenêtres (`SYSTEM` → `.unspecified`, `LIGHT` → `.light`, `DARK` → `.dark`) |
| `app/…/navigation/AppEntryProvider.kt` | Table route → écran partagée par Android et iOS ; `appEntryProvider()` sans paramètre : les écrans n'ont plus de rappels de navigation |
| `app/…/navigation/TopBar.kt` | `TopBar(title, onBack, onOpenSettings)` (publique, lue par Swift) ; `topBarFor(key, navigator)` décrit la barre de chaque écran, à côté de la table route → écran ; `rememberTopBar(navigator)` la recalcule seulement quand l'écran du haut change |
| `app/…/navigation/AppTopBar.kt` | Android : `TopAppBar` Material dessiné depuis une `TopBar` (rien si `null`), dans le `Scaffold` d'`AppNavigation` |
| `features/home/…/HomeScreen.kt`, `features/settings/…/SettingsScreen.kt` | Sans barre ni rappel de navigation : l'engrenage et le retour sont dans la barre du haut dessinée par `app` |
| `app/…/navigation/TabNavigation.kt` | Pile d'un seul onglet, dans un `Scaffold` sans barre (marge de sécurité, barres natives comprises) ; envoie la `TopBar` de l'écran du haut à Swift par `onTopBarChange` (`LaunchedEffect` + `rememberUpdatedState`) |
| `NavigationState.kt` | Refuse un onglet de départ ou courant sans pile (`require`) |
| `app/iosMain/…/TabViewController.kt` | `TabViewController(tab, onTopBarChange)` : `ComposeUIViewController { AppRoot { TabNavigation(tab, onTopBarChange) } }` |
| `iosApp/iosApp/AppTabView.swift` | `UIViewControllerRepresentable` d'un `UITabBarController` (remplace `ContentView` et `MainViewController`) : un `UITab` par `AppTab` (`image` en contour, `selectedImage` pleine à partir d'iOS 26.1), Recherche en `UISearchTab`, désigné par `prominentTabIdentifier` (iOS 27+) pour rester un bouton rond détaché ; teinte `.label` (noir en clair, blanc en sombre). Chaque onglet est un `UINavigationController` dont la racine est le contrôleur Compose : la `TopBar` reçue règle son `navigationItem` (titre, bouton `chevron.backward` « Retour », bouton `gearshape` « Réglages ») et masque la barre quand elle vaut `nil` |
| `iosApp/iosApp/iOSApp.swift` | `AppTabView().ignoresSafeArea()` : la barre et les racines Compose gèrent les zones sûres |
| `Assets.xcassets/ic_{home,live,library}[_filled].imageset` | Les 6 icônes Material d'onglet de `core/ui`, en SVG (même tracé, `viewBox` 0 0 960 960, 30 pt), vectorielles et teintées par le système (`template`) |
| `project.pbxproj` | Région de développement `fr` ; cible de tests d'interface `iosAppUITests` |
| `xcshareddata/xcschemes/iosApp.xcscheme` | Schéma partagé : build de l'app et tests `iosAppUITests` (sans lui, la CI ne voit pas les tests) |
| `.github/workflows/ci.yml` | Job iOS : `xcodebuild test` sur un iPhone de format standard, `CODE_SIGNING_ALLOWED=NO` ; arrêt avec un message clair si le runner n'en a pas |
| `iosApp/iosApp/Info.plist` + `Assets.xcassets/LaunchBackground.colorset` | Écran de lancement (`UILaunchScreen` › `UIColorName`, doc Apple) à la couleur de fond de la palette, claire `#FFF4F7` ou sombre `#20021A` selon le téléphone, au lieu du blanc |

### Tests ajoutés

| Risque | Test | Où il tourne |
|---|---|---|
| Icônes iOS différentes de celles d'Android, ou non teintées | `TabIconsTest` : tracé et `viewBox` de chaque SVG identiques au XML de `core/ui`, catalogue en vectoriel `template` | JVM (Gradle) |
| « Système » qui fige le thème | `UserInterfaceStyleTest` | simulateur iOS (Gradle) |
| État à un onglet mal formé | `NavigatorTest.startTabMustHaveAStack` | JVM, iOS, émulateur |
| Barre du haut fausse (engrenage sur Réglages, retour absent, barre sur Direct) | `TopBarTest` | JVM, iOS |
| Engrenage ou retour Android sans effet | `AppNavigationUiTest.settingsOpensFromTopBarAndGoesBack` (Compose) | simulateur iOS (Gradle) |
| Swift qui reçoit une barre périmée, Réglages hors de l'onglet Accueil | `TabNavigationUiTest.reportsTopBarOfTopScreen` (Compose) | simulateur iOS (Gradle) |
| Libellé de recherche en anglais | `testSearchTabUsesFrenchSystemLabel` (XCUITest) | simulateur iOS (Xcode, CI) |
| Recherche rangée dans la capsule avec les autres onglets (iOS 27) | `testSearchTabIsSetApart` (XCUITest) : un écart sépare « Recherche » de « Bibliothèque » | simulateur iOS (Xcode, CI) |
| Pile perdue en changeant d'onglet natif ; barre du haut vide sur Direct | `testSettingsStacksInHomeTab` ; `testLiveTabHasNoTopBar` (ex-`testTabKeepsStateAcrossTabs`, compteur de démo retiré des tests) | simulateur iOS (Xcode, CI) |
| Réglages hors de la pile Accueil, barre masquée, boutons du haut non natifs ou mal affichés | `testSettingsStacksInHomeTab` (boutons cherchés dans `app.navigationBars`) | simulateur iOS (Xcode, CI) |
| Pas de geste de retour | `testEdgeSwipeGoesBack` | simulateur iOS (Xcode, CI) |
| Écran de lancement d'une autre couleur que l'app (palette modifiée, clé retirée) | `LaunchScreenColorTest` | JVM (Gradle) |

`LaunchScreenColorTest` et `TabIconsTest` lisent des fichiers hors du module `app` (projet Xcode, icônes de `core/ui`) : ils sont déclarés en entrées de `testAndroidHostTest` dans `app/build.gradle.kts`.

Vérifié par mutation : région de développement `en` → `testSearchTabUsesFrenchSystemLabel` échoue ; barre du haut jamais masquée → `testTabKeepsStateAcrossTabs` (aujourd'hui `testLiveTabHasNoTopBar`) échoue ; une coordonnée changée dans un SVG → `TabIconsTest` échoue, sans `--rerun`. Avant la barre native, 3 des 4 tests XCUITest échouaient (le geste de retour marchait déjà).
Vérifié à l'écran (simulateur iPhone 17, iOS 27.2) : barre Liquid Glass ; dans Réglages, Clair et Sombre changent l'app, la barre native et la barre d'état ; Système rend la main au simulateur. Icônes : maison pleine sur pastille grise, Direct et Bibliothèque en contour, à la taille de la loupe du système, en clair et en sombre.
Les tests d'interface vérifient aussi qu'Accueil quitte l'écran à l'ouverture de Réglages (sinon les tests de retour passeraient même si le retour ne faisait rien). Un onglet Kotlin sans icône, ou un nom d'icône absent du catalogue, arrête l'app en Debug (`assertionFailure`, `assert`) : les tests d'interface échouent au lieu d'afficher un onglet sans icône. Vérifié par mutation : faute de frappe dans le nom de l'icône pleine → sans le contrôle les tests passent, avec le contrôle ils échouent.

Corrigé après relecture : chaque racine iOS appliquait « Système » à toute la fenêtre avant d'avoir lu le réglage. À la première ouverture d'un onglet, la barre et les autres onglets passaient une image (16 ms mesurées) dans le mode du téléphone. `AppRoot` n'appelle plus `PlatformAppearance` avant la lecture. Vérifié par un journal temporaire des styles écrits : « SYSTEM » avant la correction, plus rien après.

### Barre du haut

Voulu : sur iOS, une barre du haut native (bouton Liquid Glass) ; sur Android, la barre Material ; décrite une seule fois. Les écrans ne dessinent plus de barre : `app` décrit celle de chaque écran (`topBarFor`), comme il décide déjà de la navigation. Android la dessine (`AppTopBar`) ; iOS la reçoit (`onTopBarChange`) et la confie à UIKit. La pile reste en Kotlin (Navigation 3) : le `UINavigationController` ne contient qu'un seul contrôleur et sert uniquement à afficher la barre.
Équivalent .NET : en WPF, une barre de commandes dans la fenêtre principale, liée à la vue courante, plutôt qu'une barre dans chaque vue.

Depuis l'audit du 5 décembre 2026 : un écran empilé que `topBarFor` ne décrit pas reçoit une barre avec le seul bouton retour (sinon aucun retour visible) ; une racine d'onglet sans cas reste sans barre (`TopBarTest.pushedScreenWithoutOwnBarGetsBack`). Les icônes de la barre iOS sont déduites du nom de l'onglet (`HOME` → `ic_home`, plus de `switch` dans `AppTabView.swift`), et `TabIconsTest` vérifie celles de chaque `AppTab`.

Vérifié à l'écran (simulateur iPhone 17, iOS 27.2, clair et sombre) : engrenage Liquid Glass en haut à droite d'Accueil, contenu dessous ; Réglages avec titre centré et bouton retour ; Direct sans barre vide, liste visible. Sur l'émulateur Android (Pixel 9 Pro) : Accueil → engrenage → Réglages → Retour, même rendu qu'avant (barre Material). Non vérifié : le rendu d'iOS 18.2 à 26.0 (barre classique, sans Liquid Glass).

### Icônes de la barre iOS

Voulu : les icônes Material d'Android (la maison arrondie sans cheminée, comme Radio France), sans couleur, pleine pour l'onglet sélectionné et en contour pour les autres. Trois essais avant la solution retenue :

| Essai | Résultat |
|---|---|
| SF Symbols dans un `TabView` SwiftUI | Toutes les icônes pleines : SwiftUI impose la variante `.fill` aux onglets (doc `SymbolVariants`, et guide Apple « Tab bars » : *Prefer filled symbols*) |
| Environnement `symbolVariants` fixé par onglet | Ignoré au premier affichage, appliqué seulement après un changement de mode clair/sombre |
| Images du catalogue, échangées contour ↔ plein selon la sélection | Bon rendu, mais tests d'interface instables : 3 suites sur 6 en échec (éléments Compose introuvables ou périmés quelques secondes), 0 sur 4 avec une image fixe. La racine Compose n'est ni recréée ni détachée (vérifié par journaux) : la perturbation vient de la couche d'accessibilité, ce qui pourrait aussi gêner VoiceOver |

Retenu : `UITabBarController` d'UIKit, où chaque `UITab` reçoit son `image` et sa `selectedImage` (« An alternate image to display when the tab is selected », en-tête `UITab.h` du SDK). Le système change l'image lui-même, sans redessiner l'onglet. `selectedImage` n'existe qu'à partir d'**iOS 26.1** ; sur iOS 26.0, toutes les icônes restent en contour et seule la pastille grise marque l'onglet sélectionné. Résultat : 5 suites XCUITest sur 5 réussies.

### Écran blanc au démarrage

Mesuré en configuration Release (simulateur iPhone 17, iOS 27.2) : l'écran restait blanc, barre native comprise, environ **2,1 à 2,6 s** (4,2 à 5,1 s au premier lancement après installation), au-delà du seuil d'environ 1 s de la conception.

Diagnostic (journaux horodatés, Instruments « App Launch », lancement à chaud) :

| Étape | Durée |
|---|---|
| Chargement par iOS avant notre premier code (`dyld`) | ~1,95 s |
| Sentry | 0,13 s |
| Koin | ~0 |
| SwiftUI + Compose jusqu'à la 2ᵉ image | 0,34 s |

Le temps se passe dans `dyld_sim` (chargeur de bibliothèques du simulateur), avant `main`. Une app SwiftUI minimale démarre en 0,35 s ; la même liée aux 50 bibliothèques système de la nôtre, en 2,0 à 2,2 s ; par dichotomie, **PhotosUI seule coûte ~1,55 s**. Elle vient de **Sentry Cocoa** (étape 11) : le formulaire User Feedback contient un sélecteur de capture d'écran (`PHPickerViewController`). Retirer les symboles du binaire ne change rien. La doc du plugin Sentry KMP ne propose pas de variante sans cette partie.

Décision : garder Sentry complet et afficher un **écran de lancement aux couleurs de l'app** (méthode Apple, `UILaunchScreen`) : plus de blanc, quelle que soit la cause. Reste à mesurer sur un vrai iPhone (un Apple ID gratuit suffit pour y installer l'app) : sur appareil, PhotosUI fait partie du cache partagé du système et devrait coûter beaucoup moins, ce qui n'a pas pu être vérifié ici.

### À retenir

- Le libellé système de l'onglet de recherche est **« Recherche »** en français (et non « Rechercher » comme le supposait la conception) ; il n'apparaît en français que si la région de développement du projet est `fr`.
- iOS place l'onglet de recherche en dernier, dans la même capsule que les autres.
- Sur un grand format (simulateur « iPhone Duo »), la barre d'onglets n'est pas en bas : les tests d'interface et la CI utilisent un iPhone de format standard.
- Forcer clair ou sombre sur la fenêtre fige `isSystemInDarkTheme` : en mode Système, il faut rendre la main avec `.unspecified`.
- Kotlin/Native importe `UIUserInterfaceStyle` comme une enum (`UIUserInterfaceStyle.UIUserInterfaceStyleDark`).
- SwiftUI n'offre pas tout UIKit : pas d'image « sélectionnée » pour un onglet. Quand il manque une API, la vue UIKit enveloppée (`UIViewControllerRepresentable`) donne accès à celle du système plutôt qu'à un contournement.
- Une disponibilité se lit dans l'en-tête du SDK (`API_AVAILABLE(ios(26.1))`) quand la page de doc Apple ne s'affiche pas sans JavaScript.
- Un test d'interface instable se diagnostique par comparaison (même suite, une seule différence, plusieurs passages) et par journaux, avant de toucher aux attentes. Une pause de 165 s au milieu d'un test venait de la mise en veille du Mac (`pmset -g log`), pas de l'app.
- Un schéma Xcode local (`xcuserdata`, non versionné) masque le schéma partagé du même nom : `xcodebuild` dit alors « not configured for the test action ». Il faut le supprimer pour que le schéma partagé s'applique.
- Le geste de retour de Navigation 3 marche sur iOS sans réglage (bord gauche).
- Kotlin/Native exporte un `() -> Unit` comme une closure Swift ordinaire `() -> Void` (et non une closure qui renvoie `KotlinUnit`) : `bar.onBack` s'appelle directement dans un `UIAction`.
- La mise en veille du Mac pendant un test Compose peut aussi le faire échouer sur `UncompletedCoroutinesError` (délai d'une minute dépassé) : relancer avant de chercher dans le code.
- En 13c, le contenu s'arrête au-dessus de la barre ; il passe dessous, avec le flou, depuis 13d.
- L'écran de lancement suit le mode clair/sombre du **téléphone** : le réglage de thème de l'app n'est pas encore lu à ce moment-là.
- Sur iOS 27, un `UISearchTab` n'est détaché de la capsule que s'il est « proéminent » : par défaut seulement avec `automaticallyActivatesSearch = true`, sinon en le désignant par `UITabBarController.prominentTabIdentifier` (doc Apple). Vu après coup sur capture (iOS 27.2) : sans ça, « Recherche » est un onglet comme les autres, et `testSearchTabIsSetApart` échoue (écart de −19 points).
- Une bibliothèque système liée sans être utilisée au démarrage coûte quand même au lancement : `dyld` la charge avant `main`.
- Un test qui lit des fichiers hors de son module (ici le projet Xcode) doit les déclarer en entrées de sa tâche Gradle (`inputs.files(…)`) : sinon Gradle le croit « à jour » et ne le relance pas quand seuls ces fichiers changent. Trouvé par mutation : couleur modifiée, test non relancé.

## 13d — Marges du contenu, capsule Android, coquille Recherche

Plan : [docs/plans/2026-12-04-13d-capsule-margins-search.md](../plans/2026-12-04-13d-capsule-margins-search.md).

### Concept

Le contenu défile **sous la barre du bas** (capsule sur Android, barre Liquid Glass sur iOS), et le dernier élément d'une liste reste atteignable au-dessus. Le `Scaffold` connaît déjà la marge exacte, barres comprises (doc Compose « Scaffold » : `innerPadding` à passer en `contentPadding` des listes). Il ne l'applique plus autour des écrans : il la leur **transmet** par une valeur implicite, `LocalContentPadding`. En haut, le contenu s'arrête toujours sous la barre d'état et la barre du haut : sans ça, le texte passait sous l'heure (choix du développeur après capture).
Équivalent .NET : une propriété héritée en WPF (comme `FontSize`), lue par n'importe quel contrôle de l'arbre sans être passée de parent en enfant.

### Ce qu'on a fait

| Fichier | Rôle |
|---|---|
| `core/ui/…/ContentPadding.kt` | `LocalContentPadding` (`compositionLocalOf { PaddingValues() }`) : marge du bas et des côtés |
| `app/…/navigation/ContentUnderBottomBar.kt` | `ContentUnderBottomBar(padding) { modifier -> … }` : découpe la marge du `Scaffold` une seule fois pour les deux plateformes. Le haut part dans `modifier` (appliqué à `NavDisplay`), le bas et les côtés sont fournis aux écrans (`CompositionLocalProvider`) |
| `app/…/navigation/AppNavigation.kt`, `TabNavigation.kt` | Leur `Scaffold` affiche `NavDisplay` dans `ContentUnderBottomBar(padding)` |
| `app/…/navigation/AppNavigation.kt` (`AppBottomBar`) | Android : capsule flottante (`Surface` en pilule, `surfaceContainer` à 92 %, ombre 3 dp, 64 dp de haut) avec un `ShortNavigationBarItem` Material 3 par onglet (icône, libellé, indicateur `secondaryContainer`), et à droite un bouton rond de recherche (`Surface` sélectionnable, rôle onglet, description « Recherche ») ; l'ensemble forme un `selectableGroup`, comme la `NavigationBar` Material (TalkBack annonce « onglet 2 sur 4 ») |
| Écrans Accueil, Direct, Bibliothèque, Réglages, Recherche | Listes : `contentPadding = LocalContentPadding.current` ; écrans fixes et états (chargement, erreur, vide) : `padding(…)`. Accueil n'utilise plus `safeContentPadding` |
| `features/search/…/SearchScreen.kt` | Coquille : `OutlinedTextField(state = rememberTextFieldState())`, une ligne, loupe, « Rechercher une station » ; « Tapez le nom d'une station » au centre. Pas de ViewModel tant qu'il n'y a pas de logique. Champ déplacé dans la barre du bas en 13f |
| `features/search/build.gradle.kts` | Dépend de `core/ui` (marge, icône loupe) |
| `config/detekt/detekt.yml` | `Compose > CompositionLocalAllowlist` : `LocalContentPadding` autorisé (la règle refuse tout nouveau `CompositionLocal` non listé) |

### Tests ajoutés

| Risque | Test | Où il tourne |
|---|---|---|
| Dernière station cachée sous la barre du bas | `ContentPaddingUiTest.lastStationStaysAboveBottomPadding` (marge de 120 dp, défilement jusqu'à la 30ᵉ station) | simulateur iOS (Gradle) |
| Recherche inaccessible depuis la barre Android | `AppNavigationUiTest.searchOpensFromRoundButton` | simulateur iOS (Gradle) |
| Onglets Android annoncés sans leur position par TalkBack | `AppNavigationUiTest.bottomBarIsOneSelectableGroup` | simulateur iOS (Gradle) |
| Contenu sous la barre d'état, ou dernière ligne sous la barre du bas, sur une seule des deux plateformes | `ContentPaddingUiTest.topIsAppliedAndOnlyBottomReachesScreens` (marge 60 dp en haut, 100 dp en bas : contenu à 60 dp, écran reçoit 0 et 100) | simulateur iOS (Gradle) |

Vu échouer avant le code : la dernière station touchait le bas de l'écran (767 dp sur 768, marge ignorée) ; aucun nœud « Recherche » avant le bouton rond ; pas de groupe sélectionnable ; contenu à 0 dp au lieu de 60.

Corrigé après relecture : la capsule ne formait pas de groupe de choix pour TalkBack (régression par rapport à la `NavigationBar`), et le découpage de la marge était recopié dans les deux `Scaffold` sans test. Pour ce dernier, quatre formes comparées (fonction enveloppante, calcul plus code explicite, copie, fonction avec `NavDisplay`) : le développeur a retenu la fonction enveloppante, seule où un test garantit les deux moitiés.
Vérifié à l'écran, Android (Pixel 9 Pro, clair et sombre) et iOS (iPhone 17, iOS 27.2) : capsule et bouton rond ; Direct défilé jusqu'en bas, dernière station au-dessus de la barre, liste arrêtée sous la barre d'état ; Réglages sous la barre du haut ; Recherche avec le clavier ouvert. Le contenu sous la barre est flouté sur iOS, visible à travers la capsule semi-transparente sur Android (pas de flou, spec).

### À retenir

- `ShortNavigationBarItem` (Material 3, 64 dp) convient mieux à une capsule que `NavigationBarItem` (80 dp) ; il s'utilise hors de sa barre, dans n'importe quelle `Row`.
- Un `Scaffold` dessine le contenu sur toute sa hauteur, sous ses barres : c'est `innerPadding` qui dit où commencer et finir. L'appliquer en `padding` autour du contenu l'arrête au bord des barres ; le passer en `contentPadding` d'une liste la fait défiler dessous.
- Le haut et le bas de la marge ne se traitent pas pareil : sous la barre du bas, le contenu reste lisible (flou iOS, capsule semi-transparente) ; sous la barre d'état, rien ne le sépare de l'heure.
- La règle compose-rules `CompositionLocalAllowlist` refuse les nouveaux `CompositionLocal` : chacun doit être un choix explicite, inscrit dans la configuration.
- XCUITest ne voit pas un champ Compose comme un `TextField` : on le touche par son texte d'indication.
- Une valeur implicite (`CompositionLocal`) n'est visible que par ce qui est composé **dans** son `CompositionLocalProvider` : une fonction qui en fournit une doit envelopper le contenu (motif « slot », lambda `content`), comme `Scaffold` ou `MaterialTheme`. Équivalent .NET : un `ContentControl` qui donne un contexte à son enfant.
- Remplacer un composant Material par une mise en page maison peut perdre son accessibilité : relire ses modificateurs de sémantique (`selectableGroup`, rôles) dans son code source.

## 13e — Textes centralisés

Plan : [docs/plans/2026-12-04-13e-strings.md](../plans/2026-12-04-13e-strings.md).

### Concept

Les textes de l'interface sortent du code, dans un fichier de ressources par module : `composeResources/values/strings.xml` (doc Compose Multiplatform « Localizing strings »). Le plugin Compose génère une classe `Res` par module (`kmptemplate.<chemin du module>.generated.resources.Res`) ; un composable lit un texte par `stringResource(Res.string.x)`, avec arguments au besoin (`%1$d`, `%1$s`). Français seul pour l'instant : ajouter une langue = ajouter un dossier `values-xx`, sans toucher au code.
Équivalent .NET : les fichiers `.resx` et `IStringLocalizer`, un fichier par assembly.

### Ce qu'on a fait

| Fichier | Rôle |
|---|---|
| `*/src/commonMain/composeResources/values/strings.xml` | Un par module : `app` (onglets, Retour, Réglages), `core/ui` (favoris), `features/home`, `live`, `library`, `search`, `settings`. Clés sans préfixe de module (chaque module a son `Res`) |
| Écrans des features, `StationListItem` | `stringResource(…)` à la place des textes en dur ; `ThemeMode.label` en `StringResource` dans Réglages |
| `features/live/…/LiveState.kt`, `LiveViewModel.kt`, `LiveScreen.kt` | `LiveState.Error` devient un `data object`, sans message : le texte de l'exception (« Unable to resolve host… » sur Android) ne s'affiche plus, l'écran montre « Impossible de charger les stations » |
| `app/…/navigation/AppTab.kt` | `AppTab.label` devient une `StringResource` ; la barre Android la lit par `stringResource` |
| `app/src/iosMain/…/navigation/TabLabel.kt` | `tabLabel(tab): String = runBlocking { getString(tab.label) }` : libellé d'onglet pour Swift, qui construit ses `UITab` d'un coup, sans coroutine |
| `app/…/navigation/TopBar.kt` | `TopBar(title, back: BarButton?, settings: BarButton?)`, `BarButton(label, onClick)` : le bouton porte son libellé. `rememberTopBar` lit les libellés et les passe à `topBarFor(key, navigator, back, settings)`, qui reste testable sans Compose |
| `app/…/navigation/AppTopBar.kt`, `iosApp/iosApp/AppTabView.swift` | Description des boutons (TalkBack, VoiceOver) et titres d'onglets lus depuis Kotlin : plus aucun texte dans Swift |

### Tests ajoutés

| Risque | Test | Où il tourne |
|---|---|---|
| Onglets iOS sans libellé (ressource introuvable depuis Swift) | `TabLabelTest` : les quatre libellés, dans l'ordre | simulateur iOS (Gradle) |
| Bouton de la barre du haut sans description ou sans action | `TopBarTest` adapté à `BarButton` (libellé et `onClick`) | JVM et simulateur iOS |
| Texte perdu en route | Les tests existants cherchent déjà les textes français : `AppNavigationUiTest`, `TabNavigationUiTest`, `LiveViewModelTest`, XCUITest | simulateur iOS, émulateur, Xcode |

Vérifié : `git grep` ne trouve plus de texte d'interface en dur ; capture Android de Réglages (titre, Thème, modes, onglets).

### À retenir

- `getString` (hors composable) est `suspend` : le fichier de ressources est lu à la demande. Sur iOS, `runBlocking` est sans risque ici (pas de changement de thread) et coûte ~2 ms pour les 4 libellés en Release (11,8 ms au premier lancement après installation) ; le développeur l'a préféré à une lecture asynchrone (libellés en retard d'une image) et au catalogue de textes Xcode (deux copies).
- Dans un test sans interface, le premier `getString` peut prendre ~5 s : il lit l'environnement système (`UIScreen`), lent à la première demande dans un simulateur sans écran. Sans effet dans l'app.
- Un ViewModel ne fabrique pas de texte : il expose un état, l'écran choisit le texte. Et le message d'une exception n'est pas un texte d'interface : technique, en anglais, il échappe à `strings.xml` (trouvé à la relecture, `LiveState.Error` a perdu son message).
- Deux `Res` dans un même fichier (icône de `core/ui`, texte de la feature) : un alias d'import (`Res as SearchRes`) les distingue.

## 13f — Recherche dans la barre du bas

Plan : [docs/plans/2026-12-04-13f-search-bar.md](../plans/2026-12-04-13f-search-bar.md).

### Concept

Sur le modèle de l'app Radio France : appuyer sur Recherche ouvre la page Recherche **et** transforme la barre du bas en « bouton rond de l'onglet précédent + champ de saisie ». Le champ n'appartient donc plus à l'écran mais à la barre, tenue par `app` : l'écran reçoit le texte tapé (`SearchScreen(query)`), comme il reçoit déjà sa marge. Sur iOS, la transformation est un comportement du système ; sur Android, la barre Compose a deux formes.
Équivalent .NET : un `TextBox` placé dans la fenêtre hôte (le « shell »), dont la page reçoit le texte par liaison de données.

### Ce qu'on a fait

| Fichier | Rôle |
|---|---|
| `iosApp/iosApp/AppTabView.swift` | `prominentTabIdentifier` (iOS 27+) : l'onglet Recherche reste un bouton rond détaché. `QuerySearchController` (`UISearchController` + `UISearchResultsUpdating`) posé sur le `navigationItem` de l'écran de l'onglet Recherche : le système réduit la barre et y place le champ ; chaque frappe est recopiée dans `SearchQuery` |
| `app/src/iosMain/…/SearchQuery.kt` | `class SearchQuery { var text }` (état Compose) : écrit par Swift, lu par l'écran |
| `app/src/iosMain/…/TabViewController.kt`, `TabLabel.kt` | `TabViewController(tab, searchQuery, onTopBarChange)` ; `searchHint()` : indication du champ natif, lue dans `strings.xml` |
| `app/…/navigation/AppNavigation.kt` | Android : `AppBottomBar` a deux formes (`AnimatedContent`) : `TabsBar` (capsule et bouton rond de recherche) et `SearchBar` (bouton rond de l'onglet précédent, champ en pilule `TextField(state)`). Marge `ime ∪ navigationBars` : la barre remonte au-dessus du clavier. `previousTab` (`rememberSaveable`) retient d'où l'on vient |
| `app/…/navigation/AppEntryProvider.kt`, `TabNavigation.kt` | `appEntryProvider(searchQuery: () -> String)` : le texte est lu au moment d'afficher l'écran Recherche |
| `features/search/…/SearchScreen.kt` | `SearchScreen(query)` sans champ : « Tapez le nom d'une station », ou « Aucun résultat pour « x » » dès qu'un texte est tapé (pas encore de recherche réelle) |
| `strings.xml` | `search_hint` dans `app` (ex-`hint` de `features/search`) ; `no_result` dans `features/search` |

### Tests ajoutés

| Risque | Test | Où il tourne |
|---|---|---|
| Recherche rangée dans la capsule avec les autres onglets (iOS 27) | `testSearchTabIsSetApart` (XCUITest) | simulateur iOS (Xcode, CI) |
| Champ absent de la barre native, texte tapé perdu entre Swift et Kotlin, retour impossible | `testSearchFieldLivesInTabBar` (XCUITest) : champ dans le cadre de la barre, saisie de « fip », « Aucun résultat pour « fip » », retour par « Accueil » | simulateur iOS (Xcode, CI) |
| Écran iOS qui ignore le texte du champ natif | `TabNavigationUiTest.searchScreenShowsNativeFieldText` | simulateur iOS (Gradle) |
| Indication du champ natif introuvable | `TabLabelTest.readsSearchHintFromStrings` | simulateur iOS (Gradle) |
| Barre Android non transformée, retour vers le mauvais onglet | `AppNavigationUiTest.searchTurnsBarIntoBackButtonAndField` (depuis Bibliothèque) | simulateur iOS (Gradle) |
| Texte du champ Android non transmis à l'écran | `AppNavigationUiTest.typedTextReachesSearchScreen` | simulateur iOS (Gradle) |

Vus échouer avant le code : « Recherche » chevauchait « Bibliothèque » dans la capsule (écart de −19 points) ; pas de champ dans la barre ; pas de « Aucun résultat ».
Vérifié à l'écran : Android (Pixel 9 Pro), barre transformée et clavier ouvert ; iOS (iPhone 17, iOS 27.2), bouton « Accueil » et champ dans la barre, sans clavier à l'ouverture.

### À retenir

- iOS 27 : un `UISearchTab` n'est détaché que s'il est « proéminent » (`prominentTabIdentifier`, ou `automaticallyActivatesSearch = true`). Sur iOS 26 il l'est d'office (vérifié sur iPhone 12 Pro, iOS 26.5.2). Défaut d'iOS 26 au retour de Recherche : voir [quality.md](../quality.md).
- La barre native ne se transforme que si l'écran de l'onglet Recherche porte un `UISearchController`, et seulement sur un **vrai appui** : sélectionner l'onglet par code (`selectedTab`) laisse le champ en haut. Un essai jetable l'a montré avant toute conception.
- `automaticallyActivatesSearch` ne décide que du clavier (ouvert d'office ou non), pas de la transformation.
- `UISearchController.searchResultsUpdater` est une référence faible : le contrôleur est son propre « updater », sinon l'objet serait libéré et plus aucune frappe n'arriverait.
- XCUITest range le champ natif **à côté** de la barre d'onglets, pas dedans : on le cherche dans l'app et on vérifie son cadre.
- Sur Android, `WindowInsets.ime.union(WindowInsets.navigationBars)` évite de compter deux fois la barre système quand le clavier est ouvert (`enableEdgeToEdge` est déjà en place).
- Un test d'interface qui ouvre un onglet a besoin de son ViewModel dans Koin : `NoDefinitionFoundException` sinon (ici `libraryModule` et `FakeFavoriteRepository`).

## Après 13f — Onglet Musique et nouvelles icônes

Demandé par le développeur, sur le modèle de la barre Radio France : Accueil, **Musique**, Direct, Bibliothèque, et la recherche à part.

| Fichier | Rôle |
|---|---|
| `features/music/` | Nouveau module (`template.kmp.feature`) : `MusicRoute`, `MusicScreen` (page vide) |
| `settings.gradle.kts`, `app/build.gradle.kts` | Inclusion de `:features:music` |
| `app/…/navigation/AppTab.kt`, `AppNavigation.kt` (`navConfig`), `AppEntryProvider.kt`, `strings.xml` | `AppTab.MUSIC` en deuxième position, route déclarée et associée à son écran, libellé `tab_music` |
| `core/ui/…/drawable/` | `ic_music` (« music_note_2 », deux notes reliées), `ic_live` (« sensors » au lieu de « radio »), `ic_library` (« person » au lieu de « library_music »), Material Symbols Rounded graisse 300. « music_note_2 » et « sensors » n'ont pas de version pleine distincte : onglet sélectionné en graisse 600, comme la loupe |
| `iosApp/iosApp/Assets.xcassets`, `AppTabView.swift` | Mêmes icônes recopiées en SVG, `ic_music` associé à l'onglet |

Capsule Android, réglée sur captures avec le développeur pour se rapprocher de la barre iOS : à quatre onglets en parts égales, « Bibliothèque » était coupé, chaque onglet prend donc la largeur de son libellé, avec 6 dp de marge de chaque côté (`TabPadding` : à 12 dp il était encore coupé sur un écran de 393 dp ; à 6 dp il tient à 360 dp), plus une part égale de la place restante ; si les libellés ne tiennent pas (grande police système), parts égales et libellé coupé par des points de suspension, sinon « Bibliothèque » sortait de la capsule (audit du 5 décembre 2026, `AppNavigationUiTest.lastTabStaysInBarWithLargeFont`) (`TabsLayout`, un `Layout` maison qui lit la largeur naturelle par `maxIntrinsicWidth` : avec `Arrangement.SpaceBetween`, la place restante allait entre les onglets et le fond de sélection serrait le libellé) ; icône de 28 dp, libellé en `labelSmall` (11 sp), barre de 62 dp ; `ShortNavigationBarItem` est remplacé par un onglet maison (`TabItem` : `Surface` sélectionnable, rôle onglet) dont le fond de sélection couvre l'icône **et** le libellé, alors que l'indicateur Material ne couvre que l'icône. L'accessibilité reste gardée par `AppNavigationUiTest` (groupe de choix, onglet sélectionné).

Tests : `TabIconsTest` étendu à `ic_music` ; `TabLabelTest` (cinq libellés dans l'ordre) ; `TopBarTest` (Musique sans barre du haut) ; XCUITest `testMusicTabIsSecond`.

À retenir : ajouter un onglet touche six endroits — le module, `settings.gradle.kts`, la dépendance d'`app`, `AppTab`, `navConfig` (sinon la pile n'est pas sauvegardée sur iOS) et `appEntryProvider` — plus l'icône côté Xcode (catalogue et `icon(tab)`). L'ordre de `AppTab` est l'ordre d'affichage sur les deux plateformes.

Libellé de l'onglet Direct passé au pluriel par le développeur : « Directs » (`tab_live`, et le message de Bibliothèque vide). Le nom de l'écran dans les notes plus anciennes reste « Direct ».
