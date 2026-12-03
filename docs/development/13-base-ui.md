# 13 — Base UI

Conception : [docs/specs/2026-12-03-base-ui-design.md](../specs/2026-12-03-base-ui-design.md). Étape découpée en 13a (thème), 13b (Koin au lancement, pile d'onglet), 13c (barre native iOS), 13d (capsule Android, marges, recherche).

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
- Le réglage Sombre de l'app ne change pas la couleur des icônes de la barre d'état Android : `enableEdgeToEdge` suit le mode du système. Ce problème existait déjà avant 13a et reste à traiter.
