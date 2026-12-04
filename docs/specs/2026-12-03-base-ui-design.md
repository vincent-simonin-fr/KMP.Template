# Base UI : thème centralisé et barre d'onglets — conception

Date : 2026-12-03. Statut : validé.

## Intention

Poser la base visuelle du template, inspirée de l'app Radio France : une barre d'onglets en bas avec la recherche, une navigation fluide, un thème clair/sombre.
C'est un template : la configuration doit être simple. Concrètement, **changer la couleur de la marque se fait à un seul endroit**, et les écrans s'appuient sur une **base de composants** qui lit le thème au lieu de coder des couleurs en dur.

## Objectifs

- Thème clair et sombre généré depuis **une seule couleur de départ** (fuchsia, par exemple `0xFFE0218A`).
- Police **Plus Jakarta Sans** embarquée, utilisée par toute la typographie de l'app (Compose).
- **iOS** : barre d'onglets **native**, avec un onglet de rôle recherche. Effet Liquid Glass sur iOS 26 et plus, barre classique sur iOS 18. Chaque onglet affiche un écran Compose. Prévue en SwiftUI (`TabView`, `Tab(role: .search)`) ; **réalisée en UIKit** (`UITabBarController`, `UISearchTab`) après essai, voir « Compléments 13c ».
- **Android** : barre flottante en forme de capsule, dessinée en Compose, avec un **bouton rond de recherche séparé** à côté.
- Le contenu défile **sous** la barre sur les deux plateformes, et le dernier élément d'une liste reste atteignable au-dessus de la barre.
- Chaque onglet garde son état (pile de navigation, position de défilement, ViewModels) quand on change d'onglet. C'est déjà le cas aujourd'hui et ça doit le rester.
- Écran Recherche : **coquille** (option A) avec un champ de saisie Compose en haut et un état vide. Pas de requête réseau.

## Hors périmètre

- La vraie recherche de stations (option B) et l'historique (option C) : étapes suivantes.
- La barre de recherche native iOS (`.searchable`) : le champ reste en Compose pour l'instant.
- Les composants de l'Accueil façon Radio France (carrousels, cartes) et le mini-lecteur.
- La réduction de la barre au défilement. Sur iOS, elle ne marche pas avec Compose : l'essai l'a montré. Sur Android, elle n'est pas demandée.
- Le retour en haut de liste quand on touche l'onglet déjà actif.
- Les couleurs dynamiques d'Android 12 (Material You) : elles sont désactivées, la couleur de la marque prime.
- Un jeu de jetons d'espacement ou de formes : on l'ajoutera quand un besoin réel apparaîtra.

## Ce qui ferait échouer l'étape, même si tout fonctionne

- La couleur de la marque, ou une valeur dérivée, est recopiée dans plusieurs fichiers : Kotlin, Swift, XML Android.
- La barre iOS est une imitation en Compose plutôt que la barre native.
- Changer d'onglet perd l'état de l'onglet quitté.

## Contraintes

- Compose Multiplatform 1.12.2, Navigation 3, Koin 4.2.2, Orbit. Cible iOS minimale : 18.2.
- Modules :
  - le thème et les composants vont dans `core/ui` ;
  - l'assemblage de la navigation va dans `app` ;
  - une feature ne dépend jamais d'une autre.
- Detekt doit passer sans écart et sans baseline.
- Règles du projet :
  - chaque choix de nom, de dossier ou de version est validé par le développeur ;
  - toute la documentation est tenue à jour ;
  - on avance par petits incréments compréhensibles.
- Le thème choisi dans Réglages (Système, Clair, Sombre, via DataStore) doit continuer de s'appliquer, **y compris à la barre native iOS**.

## Approches étudiées

**Couleurs**

| | Approche | Compromis |
|---|---|---|
| **A (retenue)** | **MaterialKolor** 5.0.1 génère toute la palette Material 3, claire et sombre, depuis une couleur de départ. | Une seule valeur à changer et des contrastes garantis. En contrepartie, une dépendance de plus et un rendu moins contrôlé à la main. |
| B | Palette écrite à la main, générée une fois avec Material Theme Builder. | Aucune dépendance, mais une trentaine de valeurs à régénérer à chaque changement de marque. |

**Barre d'onglets iOS**

| | Approche | Compromis |
|---|---|---|
| **1 (retenue)** | Barre native, une racine Compose par onglet (`TabView` SwiftUI prévu, `UITabBarController` UIKit réalisé : compléments 13c). | Vraie barre iOS (Liquid Glass, accessibilité, comportements système). En contrepartie, plusieurs racines Compose, un pont Kotlin vers Swift pour le thème, et pas de réduction au défilement. |
| 2 | Barre dessinée en Compose sur les deux plateformes. | Un seul code, mais une imitation du verre iOS qui vieillit mal. |

**Résultat de l'essai** (simulateur iPhone 17, iOS 27.2) :
- le verre floute bien le contenu Compose ;
- Compose voit la hauteur de la barre dans ses marges de sécurité (62 pt en haut, 83 pt en bas, barre comprise) ;
- la teinte s'applique ;
- la réduction au défilement ne marche pas ;
- l'onglet recherche reste dans la capsule, il n'est pas affiché en bouton séparé ;
- le libellé système est « Search » en anglais ;
- l'écran reste blanc environ 2 s au démarrage, en compilation de test.

## Décisions

### Configuration centralisée (`core/ui`)

- Un seul fichier de configuration de la marque contient la couleur de départ, et c'est le seul endroit à modifier.
- La police est déclarée une fois. Les fichiers de Plus Jakarta Sans (Regular, Medium, SemiBold, Bold, ExtraBold) vont dans les ressources Compose de `core/ui`. On embarque des fichiers statiques plutôt qu'une police variable, *à mon choix*.
- `AppTheme(darkTheme: Boolean, content)` dans `core/ui` remplace `MaterialTheme` dans `App`. Il fournit `colorScheme` (via MaterialKolor) et `typography`. Toutes les tailles Material 3 utilisent Plus Jakarta Sans, avec les titres en gras.
- **Règle de la base de composants**, à inscrire dans `docs/development/patterns.md` : un composant de `core/ui` lit ses couleurs et ses polices dans `MaterialTheme`, sans valeur en dur. Il suit la convention existante (`modifier`, état et callbacks simples, pas de modèle métier). `StationListItem` respecte déjà cette règle.

### Une seule source pour iOS

- **Teinte** : Kotlin expose à Swift la couleur primaire calculée par MaterialKolor, en version claire et sombre. Swift en fait une couleur dynamique pour `.tint`. Aucune couleur n'est écrite en Swift. *Remplacé en 13c* : barre monochrome (voir « Compléments 13c »).
- **Clair / sombre** : quand le réglage de thème change, Kotlin (`iosMain`) applique `overrideUserInterfaceStyle` à la fenêtre. La barre native suit ainsi le choix de Réglages. *Mon choix* : c'est plus simple que d'observer un `Flow` depuis Swift.
- **Libellés** : Swift construit les onglets à partir de `AppTab.entries` (libellés Kotlin). Il associe à chaque onglet une icône dans un `switch` Swift (devenue en 13c l'icône Material d'Android, voir « Compléments 13c »). Le libellé de l'onglet recherche est fourni par le système : on passe la région de développement du projet Xcode en `fr` pour obtenir « Rechercher ».

### Démarrage

- Il y a désormais plusieurs racines Compose sur iOS. **Koin démarre donc une seule fois au lancement**, par une fonction commune de `app` appelée depuis `KMPTemplateApplication.onCreate` sur Android et depuis `iOSApp.init` sur iOS. Il ne démarre plus dans le composable `KoinApplication`.
- `KoinGraphTest` continue de vérifier `appModules`.

### Navigation

- La table route → écran (`entryProvider`) et la configuration de sérialisation des routes restent **partagées** dans `app`.
- Le rendu d'**une pile d'onglet** devient un composable réutilisable :
  - sur iOS, chaque `ComposeUIViewController` d'onglet affiche la pile de son onglet ;
  - sur Android, l'écran principal affiche la pile de l'onglet courant, plus la barre.
- **Android** :
  - on garde la sortie par l'Accueil (« retour » ramène à l'Accueil avant de quitter) ;
  - Réglages reste empilé sur Accueil.
- **iOS** :
  - chaque onglet a sa pile, et Réglages s'empile dans l'onglet Accueil ;
  - le retour se fait par le geste de balayage depuis le bord et par le bouton retour de l'écran ;
  - la barre reste visible dans les sous-écrans, comme le veut la convention iOS.
- L'onglet Recherche sur Android :
  - il quitte la capsule et devient le bouton rond ;
  - il garde sa pile et son état comme les autres.

### Barre Android

- Capsule flottante au-dessus du contenu, avec un fond `surfaceContainer` semi-transparent et l'indicateur d'onglet actif en `secondaryContainer`. Le bouton de recherche rond est à droite.
- *Mon choix* : pas de flou d'arrière-plan. Ça demanderait une bibliothèque (Haze), on l'ajoutera si le rendu le justifie.
- Les onglets ont une **icône et un libellé**, comme dans la maquette retenue et dans la barre actuelle.
- Le changement d'onglet par appui est **instantané**, sans animation entre onglets. Les écrans empilés gardent les transitions par défaut de Navigation 3.
- Le retour depuis la racine de Direct, Recherche ou Bibliothèque garde le comportement actuel : la pile Accueil reste dessous, et le retour ramène à l'Accueil avec l'aperçu du retour prédictif. *Mon choix* : c'est le geste attendu sur Android, et ça garde la structure actuelle d'`AppNavigation`.

### Marges du contenu

- Les écrans reçoivent **une seule marge de contenu** (barre et zones système comprises) par un mécanisme commun de `core/ui`. Ils l'appliquent en `contentPadding` de leurs listes : le contenu défile sous la barre et le dernier élément reste visible.
- Sur iOS, la valeur vient des marges de sécurité, qui incluent déjà la barre native. Sur Android, elle vient de la hauteur de la barre Compose plus la barre système.
- **Décidé en 13d** par le développeur : seul le bas est transmis aux écrans. En haut, le contenu s'arrête sous la barre d'état et la barre du haut (sinon le texte passait sous l'heure). Mécanisme : `LocalContentPadding` (`core/ui`), fourni par le `Scaffold` de `app`.

### Compléments 13c : icônes iOS et barre du haut native

Décidés par le développeur après essai de 13c sur le simulateur.

**Icônes de la barre iOS.**
- Pas de couleur. L'onglet sélectionné se distingue par son icône pleine et la pastille grise du système ; les autres onglets sont en contour.
- C'est un choix du développeur, contraire à la recommandation d'Apple (guide « Tab bars » : *Prefer filled symbols or icons for consistency with the platform*).
- Icônes : celles d'Android (Material Symbols Rounded, la maison sans cheminée comme Radio France), recopiées en SVG dans `Assets.xcassets`. Un test garde les SVG identiques aux XML de `core/ui`. La loupe de Recherche reste celle du système.
- Barre : `UITabBarController` d'UIKit plutôt que le `TabView` SwiftUI. Chaque `UITab` reçoit `image` (contour) et `selectedImage` (plein, iOS 26.1 et plus ; avant, contour partout). Les moyens SwiftUI ont échoué : variante `.fill` imposée à tous les symboles, environnement `symbolVariants` ignoré au premier affichage, image échangée à chaque sélection qui rend l'accessibilité Compose instable (détail dans `13-base-ui.md`).
- La teinte devient `.label` (noir en clair, blanc en sombre). `tabTintColor()` et son test sont supprimés.
- Le critère « changer la couleur de départ change l'app entière, barre iOS comprise » devient « … sauf la barre iOS, volontairement monochrome ».

**Barre du haut.**
- Chaque écran a une description de barre, en Kotlin commun :
  - `TopBar(title: String?, onBack: (() -> Unit)?, onOpenSettings: (() -> Unit)?)` ;
  - elle est calculée par `topBarFor(key, navigator)` dans `app`, à côté de la table des routes ;
  - Accueil (racine) : engrenage ; Réglages : titre « Réglages » et retour ; Direct, Bibliothèque, Recherche : pas de barre.
- **Android** : `app` dessine la barre en Material (`AppTopBar`, un `TopAppBar`) dans le `Scaffold`. Les écrans perdent leur barre à eux : la rangée avec l'engrenage d'Accueil et le `TopAppBar` de Réglages. Le rendu Android ne change pas.
- **iOS** : `TabNavigation` ne dessine pas la barre. Il la transmet à Swift par un rappel (`onTopBarChange`) à chaque changement d'écran. La barre d'onglets étant UIKit, `AppTabView` place chaque racine Compose dans un `UINavigationController` et dessine la barre par son `navigationItem` (même rendu que le `NavigationStack` SwiftUI prévu d'abord) :
  - titre : `title`, en ligne ;
  - retour : bouton `chevron.backward` à gauche, libellé « Retour » ;
  - engrenage : bouton `gearshape` à droite, libellé « Réglages » ;
  - pas de barre : `setNavigationBarHidden`.
  Sur iOS 26 et plus, ces boutons sont en Liquid Glass. Ils sont monochromes, comme la barre d'onglets.
- La pile reste en Kotlin (Navigation 3), une seule pour les deux plateformes. Le geste de retour par balayage reste celui de Navigation 3.
- **Tests** :
  - `topBarFor` : la barre de chaque route, et les actions qui empilent ou dépilent ;
  - `TabNavigationUiTest` (iOS) : le rappel reçoit la barre d'Accueil, puis celle de Réglages, puis de nouveau celle d'Accueil ;
  - XCUITest : l'engrenage natif ouvre Réglages, « Retour » natif revient, l'engrenage est absent sur Réglages ;
  - tests Android sur émulateur : Réglages toujours atteignable par « Réglages » et « Retour ».
  Plein et contour ne sont pas visibles pour XCUITest : ils sont vérifiés par captures d'écran.

### 13e : textes centralisés

Décidé par le développeur après 13c, à faire après 13d. But : préparer l'internationalisation.
- Textes de l'interface dans `composeResources/values/strings.xml` (doc Compose Multiplatform « Localizing strings »), **un fichier par module** (règle « vertical par défaut »). Français seul, langue par défaut (`values/`) ; une langue de plus = un dossier `values-xx` (et `CFBundleLocalizations` côté iOS à ce moment-là).
- Clés sans préfixe de module (chaque module a son `Res`) :
  - `app` : `tab_home`, `tab_live`, `tab_search`, `tab_library`, `back`, `settings` ;
  - `core/ui` : `favorite_add`, `favorite_remove` ;
  - `features/home` : `clicked` (« Clicked %1$d times »), `greeting` (« Compose: %1$s ») ;
  - `features/live` : `load_error` (« Impossible de charger les stations »), `retry` ;
  - `features/library` : `empty` ; `features/search` : `hint`, `empty` (au lieu de `title` : l'écran est devenu une coquille avec champ en 13d) ;
  - `features/settings` : `theme`, `theme_system`, `theme_light`, `theme_dark`, `send_test_error`.
- `AppTab.label` devient une `StringResource`. Swift lit les libellés d'onglets par `tabLabel(tab)` (`iosMain`, `runBlocking { getString(…) }`). Mesuré dans l'app en Release sur simulateur : ~2 ms pour les 4 libellés (11,8 ms au premier lancement après installation) ; le fichier lu reste en cache pour Compose. Choisi par le développeur contre la lecture asynchrone (libellés en retard d'une image) et le catalogue Xcode (deux copies).
- `TopBar(title, back: BarButton?, settings: BarButton?)` avec `BarButton(label, onClick)` : Swift ne contient plus de texte. `rememberTopBar` lit les libellés (`stringResource`) et les passe à `topBarFor`, qui reste testable sans Compose.
- `LiveState.Error` sans message (décidé après relecture) : le texte de l'exception, technique et en anglais, ne s'affiche plus ; l'écran a son propre texte.
- Hors périmètre : `sayHello` et le nom de plateforme (domaine de démo), messages pour le développeur (exceptions, `assert`), données d'aperçu.
- Tests : les tests existants cherchent déjà les textes français (simulateur iOS, émulateur, XCUITest) ; `TopBarTest` adapté à `BarButton`.

### 13f : recherche dans la barre du bas

Demandé par le développeur après 13e, sur le modèle de l'app Radio France : appuyer sur Recherche ouvre la page Recherche **et** transforme la barre du bas en « bouton rond de retour + champ de saisie ».
- Approches : champ natif iOS et barre Compose transformée sur Android (retenue) ; champ natif iOS seul, Android inchangé (écartée par le développeur) ; champ Compose en haut de l'écran sur les deux (l'existant, écarté).
- Le champ quitte l'écran Recherche pour la barre, tenue par `app` : `SearchScreen(query: String)` ne garde que le contenu. Pas de ViewModel tant qu'il n'y a pas de recherche réelle. Le texte de l'indication passe dans `app` (`search_hint`).
- Effet visible du texte tapé : « Aucun résultat pour « x » » (`no_result`, `features/search`) à la place de « Tapez le nom d'une station ».
- iOS : `UISearchController` posé sur le `navigationItem` de l'écran de l'onglet `UISearchTab` ; le système réduit la barre en bouton de l'onglet précédent et y place le champ (vérifié par essai sur iOS 27.2, barre du haut masquée comprise). Pas de clavier à l'ouverture (`automaticallyActivatesSearch` laissé à `false`, choix du développeur). Le texte va de Swift à Kotlin par `SearchQuery` (`iosMain`), l'indication vient de `searchHint()`.
- Android : quand Recherche est sélectionnée, `AppBottomBar` affiche un bouton rond (icône et libellé de l'onglet précédent, y ramène) et un champ en pilule, avec une transition animée ; la barre remonte au-dessus du clavier.
- Tests : barre transformée et retour à l'onglet précédent, texte tapé reçu par l'écran (Compose) ; champ dans la barre native, texte reçu, retour (XCUITest).

### Documentation

- Nouvelle étape au parcours : **`docs/development/13-base-ui.md`**. Le numéro 13 est libre depuis le retrait de l'étape backend.
- À mettre à jour :
  - `docs/README.md`, `CLAUDE.md` (parcours, stack, état) et `README.md` si nécessaire ;
  - `docs/development/patterns.md` (règle des composants, marges du contenu).

### Découpage et CI

- Six sous-étapes. Chacune est lancée et vérifiée sur Android et sur iOS avant de passer à la suivante :
  - **13a** : thème (couleur de départ, MaterialKolor, Plus Jakarta Sans, `AppTheme`) ;
  - **13b** : Koin démarré au lancement, pile d'onglet devenue un composable réutilisable ;
  - **13c** : barre native iOS (UIKit après essai de `TabView`, pont pour le thème, région `fr`) ;
  - **13d** : capsule Android, marges du contenu, coquille Recherche ;
  - **13e** : textes centralisés (ajoutée après 13c) ;
  - **13f** : recherche dans la barre du bas (ajoutée après 13e).
- Le développeur ne souhaite écrire aucune partie de cette étape. Le code est écrit et expliqué au fil des sous-étapes.
- La CI ajoute au job macOS une construction de l'app Xcode (`xcodebuild`, simulateur, sans signature).

## Laissé au constructeur

- Le style de palette MaterialKolor (`PaletteStyle`). Contrainte : la couleur primaire doit rester reconnaissable comme fuchsia en clair et en sombre. **Décidé en 13a** : `Vibrant` avec `SPEC_2025`, choisi par le développeur sur une planche comparative.
- Le nom exact des fichiers, fonctions et objets. Chaque nom sera proposé au développeur avant d'être appliqué.
- Le mécanisme précis des marges : `CompositionLocal` ou insets personnalisés. Il doit être unique et utilisé de la même façon par tous les écrans.
- Les dimensions et l'élévation de la capsule Android.
- La vérification du geste de retour par balayage de Navigation 3 sur iOS en Compose Multiplatform 1.12.2. S'il manque, signaler le problème plutôt que le contourner discrètement.
- Mesurer l'écran blanc au démarrage en compilation release. S'il dépasse environ 1 s, le signaler.

## Critères de réussite

- Changer la seule couleur de départ change l'app entière sur les deux plateformes, sauf la barre iOS, volontairement monochrome (compléments 13c).
- Clair, sombre et Système fonctionnent depuis Réglages, barre iOS comprise.
- Sur iOS : barre Liquid Glass (iOS 26 et plus), onglet de recherche natif intitulé « Rechercher », contenu flouté sous la barre.
- Sur Android : capsule et bouton rond, le contenu passe dessous, la dernière ligne de Direct reste atteignable.
- L'état de chaque onglet est conservé lors des changements d'onglet.
- Detekt passe, les tests passent, la CI est verte.
- L'app iOS complète compile (projet Xcode et barre native). Depuis 13c, la CI construit l'app Xcode et lance ses tests d'interface (`xcodebuild test`).
