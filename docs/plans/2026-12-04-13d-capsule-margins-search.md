# 13d : marges du contenu, capsule Android, coquille Recherche — plan

> Pour l'exécutant : exécuter tâche par tâche (tests d'abord), cases à cocher `- [ ]`. Aucun commit sans accord du développeur.

**But** : le contenu défile sous les barres sur les deux plateformes, le dernier élément d'une liste restant atteignable ; barre Android en capsule flottante avec bouton rond de recherche ; écran Recherche avec un champ et un état vide.

**Architecture** : le `Scaffold` d'`AppNavigation` (Android) et de `TabNavigation` (iOS) calcule déjà la marge, barres comprises. Il applique le haut autour de `NavDisplay` et fournit le bas et les côtés aux écrans par `LocalContentPadding` (`core/ui`). Décision en cours de route (captures) : en haut, le contenu s'arrête sous la barre d'état, sinon le texte passait sous l'heure. Les listes la mettent en `contentPadding`, les écrans fixes en `padding`.

**Spec** : [docs/specs/2026-12-03-base-ui-design.md](../specs/2026-12-03-base-ui-design.md), sections « Barre Android », « Marges du contenu », objectifs (coquille Recherche).

## Contraintes

- Noms validés : `ContentPadding.kt`, `LocalContentPadding` (`core/ui`) ; `AppBottomBar` garde son nom ; la recherche reste `AppTab.SEARCH`.
- Textes validés : « Rechercher une station » (indication du champ), « Tapez le nom d'une station » (état vide). En dur jusqu'à 13e.
- Doc officielle : Compose `Scaffold` (`innerPadding` en `contentPadding` des listes), `CompositionLocal`, Material 3 `NavigationBarItem`, `Surface` sélectionnable, `TextField` avec `TextFieldState`.
- Pas de flou sur Android (spec). Detekt sans écart, aucun commit sans accord.
- Après relecture : `selectableGroup` sur la barre Android ; découpage de la marge dans `ContentUnderBottomBar` (nom validé), testé une fois.
- Ajouts en cours de route : `ShortNavigationBarItem` (64 dp) au lieu de `NavigationBarItem` (80 dp) ; `LocalContentPadding` inscrit dans `CompositionLocalAllowlist` (Detekt) ; `features/search` dépend de `core/ui`.

## Points de vigilance (non couverts par un test automatique)

1. Contenu visible à travers la capsule semi-transparente, lisibilité des libellés : capture d'écran clair et sombre.
2. iOS : contenu flouté sous la barre d'onglets et sous la barre du haut, rien de masqué au repos : capture d'écran.
3. Écran Recherche avec le clavier ouvert : capture d'écran.

---

### Tâche 1 : marge unique du contenu

**Fichiers** : créer `core/ui/…/ContentPadding.kt` et `app/src/iosTest/…/ContentPaddingUiTest.kt` ; modifier `AppNavigation.kt`, `TabNavigation.kt`, et les écrans Accueil, Direct, Bibliothèque, Recherche, Réglages.

- [x] Test d'abord, `ContentPaddingUiTest.lastStationStaysAboveBottomPadding` : `LiveContent` avec 30 stations sous `LocalContentPadding provides PaddingValues(bottom = 120.dp)` ; défilement jusqu'à la dernière ; son bas est au-dessus de « hauteur de l'écran − 120 dp ».
- [x] Lancer : échec attendu (`LocalContentPadding` absent).
- [x] `val LocalContentPadding = compositionLocalOf { PaddingValues() }`.
- [x] `AppNavigation` et `TabNavigation` : `CompositionLocalProvider(LocalContentPadding provides padding)` autour de `NavDisplay`, qui garde `consumeWindowInsets(padding)` mais plus `padding(padding)`.
- [x] Écrans : listes (Direct, Bibliothèque) en `contentPadding` ; états fixes (chargement, erreur, vide), Accueil (au lieu de `safeContentPadding`), Réglages, Recherche en `padding`.
- [x] Relancer `./gradlew detekt :app:iosSimulatorArm64Test` : vert.

### Tâche 2 : capsule Android et bouton rond

**Fichiers** : modifier `AppNavigation.kt` (`AppBottomBar`) et `AppNavigationUiTest.kt`.

- [x] Test d'abord, `AppNavigationUiTest.searchOpensFromRoundButton` : appui sur le nœud de description « Recherche », puis « Rechercher une station » présent (échec attendu tant que la tâche 3 n'est pas faite : le test couvre les deux).
- [x] `AppBottomBar` : une rangée avec `navigationBarsPadding`, contenant :
  - une capsule (`Surface`, forme pilule, `surfaceContainer` semi-transparent, ombre légère) avec un `NavigationBarItem` (icône et libellé, indicateur `secondaryContainer`) par onglet sauf `SEARCH` ;
  - à droite, un bouton rond (`Surface` sélectionnable, `CircleShape`) avec l'icône de recherche (pleine si sélectionné), description « Recherche ».
- [x] Relancer `AppNavigationUiTest` après la tâche 3.

### Tâche 3 : coquille Recherche

**Fichiers** : modifier `features/search/…/SearchScreen.kt`.

- [x] `SearchScreen` : en haut, `OutlinedTextField(state = rememberTextFieldState(), …)`, une ligne, icône loupe, indication « Rechercher une station » ; dessous, « Tapez le nom d'une station » centré. Pas de ViewModel : aucune logique encore (état d'élément d'interface, gardé par `rememberTextFieldState`).
- [x] Relancer `./gradlew detekt :app:iosSimulatorArm64Test` : vert, `searchOpensFromRoundButton` compris.

### Tâche 4 : documentation et vérification finale

- [x] Mettre à jour `13-base-ui.md` (section 13d), `patterns.md` (règle des marges), `CLAUDE.md`, `docs/README.md`, ce plan.
- [x] Suite complète : `./gradlew detekt testAndroidHostTest iosSimulatorArm64Test :androidApp:connectedDebugAndroidTest :app:connectedAndroidDeviceTest --continue`, puis `xcodebuild test`.
- [x] Captures Android et iOS, clair et sombre : Direct défilé jusqu'en bas, Accueil, Réglages, Recherche (clavier ouvert).
