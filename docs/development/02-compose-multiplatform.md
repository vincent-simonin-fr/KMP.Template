# 02 — Compose Multiplatform : premier écran, état, recomposition

> Statut : **terminé**. Concept vu, compteur ajouté et testé à la rotation sur l'émulateur Android.

## Concept

Un écran Compose est une **fonction** qui décrit l'UI à partir de données : `UI = f(état)`. On ne modifie jamais un composant à la main : on change l'**état**, et Compose rappelle les fonctions qui le lisent. C'est la **recomposition**.

Équivalent .NET : plus proche de Blazor (un composant rendu à nouveau quand son état change) que de WPF, où des contrôles persistants sont liés par binding.

```kotlin
@Composable
fun HomeScreen() {
    var showContent by remember { mutableStateOf(false) }
    Button(onClick = { showContent = !showContent }) { Text("Click me!") }
    AnimatedVisibility(showContent) { /* ... */ }
}
```

| Brique | Rôle | Équivalent .NET |
|---|---|---|
| `@Composable` | Fonction d'UI, que Compose peut rappeler | Un composant Razor |
| `mutableStateOf(x)` | Valeur observable : la modifier déclenche la recomposition de ce qui la lit | Propriété avec `INotifyPropertyChanged` |
| `remember { … }` | Conserve la valeur entre deux recompositions | Un champ du composant |
| `rememberSaveable { … }` | Conserve aussi la valeur quand l'activité Android est recréée (sauvegardée dans le `Bundle`) | — |
| `by` | Délégation : `showContent` au lieu de `showContent.value` | — |

## Ce qu'on a fait

| Fichier | Rôle |
|---|---|
| `features/home/src/commonMain/…/ui/HomeScreen.kt` | Écran de démonstration : état `showContent` (`remember`) et compteur `count` (`rememberSaveable`, `mutableIntStateOf`) |

Exercice du développeur : bouton `Clicked N times`, rotation sur l'émulateur (le compteur repart à 0), correction avec `rememberSaveable`.

## À retenir

- `remember` conserve l'état pendant les recompositions, mais pas quand l'activité Android est recréée (rotation, changement de langue) : la composition repart de zéro.
- `rememberSaveable` survit à cette recréation. Limites : taille du `Bundle`, types simples ou sérialisables seulement.
- Sur iOS, la rotation ne recrée pas la vue : le problème n'apparaît pas. Tester les changements de configuration sur Android.
- `mutableIntStateOf` pour un `Int` : évite de transformer la valeur en objet à chaque changement.
- À l'étape 3, l'état d'écran ira dans un ViewModel, qui survit à la rotation ; `remember` restera pour l'état purement visuel.

## Suivi

- [x] Exercice : compteur de clics (`Clicked N times`) dans `HomeScreen` avec `remember`
- [x] Tourner l'écran de l'émulateur Android et observer le compteur
- [x] Corriger le problème (`rememberSaveable`)
- [x] Commit
