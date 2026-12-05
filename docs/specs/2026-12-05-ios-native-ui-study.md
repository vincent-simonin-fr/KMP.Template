# Étude : écrans iOS natifs (SwiftUI) ou écrans Compose partagés

Statut : décidé le 2026-12-05 — option A, on garde les écrans Compose et la barre native tels quels ; le défaut est documenté dans [quality.md](../quality.md). Objet : choisir comment le template dessine ses écrans sur iOS, en mettant la fiabilité au premier plan.

## Point de départ : le bug de la barre d'onglets

Sur iOS 26, en quittant l'onglet Recherche (`UISearchTab`) par un autre onglet, la loupe et parfois l'icône de l'onglet choisi ne s'affichent plus, jusqu'au changement d'onglet suivant. Les tests (`testTEMPLeaveSearchByTab`, 8 retours par essai, simulateur iPhone 12 Pro) donnent :

| Contenu des onglets | iOS | Retours ratés |
|---|---|---|
| App normale (écrans Compose) | 26.5 | 5 sur 8 |
| App normale | 27.2 | 0 sur 8 |
| Écrans UIKit vides (iPhone réel, iOS 26.5.2) | 26.5 | 0 sur 8 |
| Écran natif avec seulement une surface Metal | 26.5 | 0 sur 8 |
| `ComposeUIViewController` vide (fond uni) | 26.5 | 2 sur 8 |

Conclusions :
- Notre code n'est pas en cause : l'arbre des vues, l'opacité des calques et les portails Liquid Glass sont identiques dans un retour raté et un retour correct.
- C'est le conteneur Compose lui-même qui déclenche un défaut d'affichage d'iOS 26. Ce défaut est absent d'iOS 27.
- Parades essayées sans effet : fermer la recherche avant de changer d'onglet, `parallelRendering = false`, écrire `overrideUserInterfaceStyle` seulement s'il change, réaffecter les images, laisser la barre du haut toujours visible.

## Les options

| | A. Garder tel quel | C. Recherche en onglet ordinaire | E. Barre d'onglets Compose sur iOS | D. Écrans SwiftUI sur iOS |
|---|---|---|---|---|
| Bug iOS 26 | oui, visuel, temporaire | probablement non (à vérifier) | non : plus de barre native | probablement non (à vérifier avec SwiftUI) |
| Écrans | partagés | partagés | partagés | écrits deux fois |
| Barre d'onglets | native | native, sans transformation en champ | dessinée par Compose, imitation de Liquid Glass | native |
| Nouveautés iOS (design, accessibilité) | barres seulement | barres seulement | à refaire à la main | dès la sortie d'iOS |

Le reste de l'étude détaille D, la seule option qui change l'architecture.

## Ce que D implique

### Ce qui resterait partagé (Kotlin)
- `core/domain`, `core/infrastructure/*` (réseau, Room, DataStore, dépôts, Sentry), use cases : sans changement.
- Les ViewModels Orbit (`LiveViewModel`, `LibraryViewModel`, `SettingsViewModel`, `HomeViewModel`) : réutilisables depuis Swift, avec un pont (voir plus bas).
- Les textes : `strings.xml` de chaque module, déjà lus depuis Swift par une fonction Kotlin (`tabLabel`, `searchHint`). Le mécanisme existe mais serait à étendre à tous les textes.
- Les couleurs : `appColorScheme(isDark)` n'est pas composable. On peut l'exporter vers Swift.

### Ce qui serait écrit deux fois
- Les 6 écrans (`HomeScreen`, `MusicScreen`, `LiveScreen`, `LibraryScreen`, `SettingsScreen`, `SearchScreen`) et le composant `StationListItem`, soit environ 300 lignes Compose aujourd'hui.
- Le thème côté SwiftUI : palette exportée, typographie Plus Jakarta Sans enregistrée dans le bundle iOS, formes.
- Les images distantes : Coil sur Android, `AsyncImage` SwiftUI ou une bibliothèque Swift sur iOS (deuxième cache, deuxième configuration).
- La navigation : Navigation 3 reste pour Android ; iOS passe à `NavigationStack` SwiftUI. Une partie des ~770 lignes de `app` (`TabNavigation`, `TopBar`, `appEntryProvider`, `NavigationState`) devient propre à Android, et son équivalent est écrit en Swift.
- Les tests d'interface : les tests Compose (`AppNavigationUiTest`, `TabNavigationUiTest`, `ContentPaddingUiTest`…) ne couvriraient plus qu'Android ; iOS reposerait sur XCUITest, plus lent.
- La qualité : Detekt ne lit pas Swift. Il faudrait SwiftLint en plus dans le hook `pre-commit` et la CI.

### Le pont Kotlin → Swift
Swift ne lit pas directement un `StateFlow` ni une fonction `suspend`. La doc officielle propose ces outils :

| Outil | État | Compatibilité Kotlin 2.4.21 |
|---|---|---|
| Swift export (JetBrains) | Alpha depuis Kotlin 2.4.0 : changements cassants attendus ; `Flow` → `AsyncSequence` | intégré, mais déconseillé pour une base fiable |
| SKIE (Touchlab) | stable, très utilisé ; `Flow` → `AsyncSequence`, `suspend` → `async` | 0.10.16 semble suivre 2.4.21 (non confirmé dans le changelog) |
| KMP-NativeCoroutines + KMP-ObservableViewModel | recommandé par la page « Multiplatform ViewModel » de kotlinlang.org | 1.0.7 annoncé pour Kotlin 2.4.21 |
| `IosViewModelStoreOwner` écrit à la main | montré par la doc Android « Set up ViewModel for KMP » | pas de dépendance |

Tous ces outils dépendent d'une version de Kotlin précise. Chaque montée de Kotlin attend donc la leur, ce qui fait une contrainte de plus pour Renovate. Il faut aussi rattacher le cycle de vie du ViewModel à SwiftUI (`clear()` à la destruction), car iOS n'a pas de `ViewModelStoreOwner`.

### Coût de la double maintenance
- **Mise en place** : environ 6 écrans, le thème, la navigation, le pont et les tests XCUITest. C'est de l'ordre d'un sous-projet complet comme l'étape 13 (estimation, non mesurée).
- **Chaque nouvelle fonctionnalité** : l'interface est écrite et testée deux fois. Si l'interface représente environ la moitié du travail d'une fonctionnalité, D ajoute de l'ordre de 30 à 50 % au total (estimation).
- **Risque principal** : les deux versions divergent (un champ, un état d'erreur, un texte présent d'un côté seulement). On le limite en gardant toute la logique et tous les états dans les ViewModels partagés : chaque écran natif ne fait qu'afficher un `UiState` et envoyer des actions. Le motif `X(state, onAction)` du projet s'y prête déjà.
- **Compétences** : SwiftUI, le pont et SwiftLint s'ajoutent à Kotlin et Compose pour quiconque reprend le template.

### Ce que D apporte
- Plus de défaut d'iOS 26 lié à Compose (à confirmer par un essai SwiftUI, voir plus bas).
- Comportement iOS natif garanti : défilement, champs de texte, accessibilité (VoiceOver, Dynamic Type) et nouveautés de design d'Apple dès leur sortie, sans attendre Compose.
- Moins de dépendance au calendrier de Compose Multiplatform pour iOS.

## Solutions intermédiaires
- **D partiel** : on garde Compose et on passe en SwiftUI seulement les écrans qui peuvent être au premier plan d'un onglet. Avec notre structure, ce sont tous les écrans (Réglages s'empile dans Accueil), donc pas de gain réel ici.
- **C** : garde des écrans partagés et une barre native, et supprime seulement la combinaison qui provoque le bug. Le coût est de perdre la barre qui se transforme en champ de recherche.
- **A, en attendant** : défaut visuel limité à iOS 26, signalé à JetBrains, qui disparaît avec la base d'utilisateurs sous iOS 27.

## Vérifications avant de décider
1. Un écran SwiftUI minimal (`UIHostingController`) dans chaque onglet, sous iOS 26.5 : confirmer 0 retour raté sur 8. Sans ça, D n'est pas prouvé.
2. Un onglet Recherche ordinaire (option C) sous iOS 26.5 : confirmer 0 retour raté sur 8.
3. Pour D : un écran pilote (Direct, le plus riche : liste, images, favoris, erreur) en SwiftUI avec le pont choisi, pour mesurer le coût réel plutôt que l'estimer.

## Sources
- [Multiplatform ViewModel — kotlinlang.org](https://kotlinlang.org/docs/multiplatform/compose-viewmodel.html)
- [Set up ViewModel for KMP — Android Developers](https://developer.android.com/kotlin/multiplatform/viewmodel)
- [What's new in Kotlin 2.4.0 (Swift export en Alpha)](https://kotlinlang.org/docs/whatsnew24.html)
- [SKIE — Touchlab](https://skie.touchlab.co/intro), [changelog 0.10.15](https://skie.touchlab.co/changelog/0.10.15)
- [KMP-NativeCoroutines — GitHub](https://github.com/rickclephas/KMP-NativeCoroutines)
- [Liquid Glass in a Compose Multiplatform app — kotlinlang.org](https://kotlinlang.org/docs/multiplatform/ios-liquid-glass.html)
- [Build a UIKit app with the new design — WWDC25](https://developer.apple.com/videos/play/wwdc2025/284/)
