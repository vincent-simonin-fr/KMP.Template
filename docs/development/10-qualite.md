# 10 — Qualité (Detekt, ktlint, règles Compose)

> Statut : **terminé**. `./gradlew detekt` passe sans écart dans tous les modules (aucune baseline) ; tests, build Android et framework iOS verts.

## Concept

- **Detekt** : analyse statique du code Kotlin (complexité, nommage, exceptions trop larges, nombres magiques…). Équivalent des analyzers Roslyn (`CA*`, `IDE*`) avec `TreatWarningsAsErrors`.
- **ktlint** : style et mise en forme (retours à la ligne, imports, espaces). Équivalent de `dotnet format` piloté par `.editorconfig`. Ici, branché **dans** Detekt (`detekt-rules-ktlint-wrapper`) : un seul outil, une seule tâche, un seul rapport.
- **compose-rules** : règles propres à Compose (paramètre `modifier`, nommage des lambdas, état mutable en paramètre…).
- `./gradlew detekt` signale ; `./gradlew detekt --auto-correct` corrige ce qui peut l'être (style ktlint surtout). `check` lance aussi `detekt`.

## Ce qu'on a fait

### Outillage

| Fichier | Changement |
|---|---|
| `gradle/libs.versions.toml` | `detekt = "2.0.0-alpha.7"` (plugin `dev.detekt`, `detekt-gradle-plugin`, `detekt-rules-ktlint-wrapper`), `composeRules = "0.6.10"` (`io.nlopez.compose.rules:detekt`) |
| `build.gradle.kts`, `build-logic/convention/build.gradle.kts` | Plugin déclaré (`apply false`) et visible des conventions (`compileOnly`) |
| `build-logic/…/template.kmp.library.gradle.kts` | Applique `dev.detekt` à tous les modules ; `source = src` (tous les source sets KMP) ; config `config/detekt/detekt.yml` par-dessus les règles par défaut ; plugins ktlint + Compose |
| `config/detekt/detekt.yml` | Seulement les écarts aux règles par défaut, chacun avec sa raison (voir ci-dessous) |

Décisions : Detekt 2.0.0-alpha.7 (seule version compatible Kotlin 2.4 / AGP 9 ; la 1.23.8 stable vise Kotlin 2.0) ; ktlint via Detekt ; règles Compose ; configuration dans la convention + un fichier à la racine ; style `android_studio`, lignes de 100 caractères (d'abord 120, ramené à 100 par le développeur) ; tous les écarts corrigés, sans baseline.

### `detekt.yml`

| Réglage | Pourquoi |
|---|---|
| `FunctionNaming` ignore `@Composable` | Un composable est nommé comme un type (`HomeScreen`) |
| `style > MaxLineLength` désactivé | Doublon de `ktlint > MaximumLineLength` |
| `ktlint > code_style: android_studio` | Style Kotlin officiel d'Android, proche du formateur d'Android Studio (sans virgules finales) |
| `maxLineLength: 100` sur `MaximumLineLength` et chaque règle ktlint qui coupe les lignes | Valeur par défaut d'`android_studio`, écrite quand même pour être visible ; chaque règle a son propre réglage, à garder identique |

### Corrections dans le code

| Fichier | Changement | Règle |
|---|---|---|
| ~40 fichiers | Mise en forme `android_studio` (`--auto-correct`) | ktlint |
| `core/common/…/UncaughtExceptionHandler.kt` (nouveau) | `val uncaughtExceptionHandler` : `CoroutineExceptionHandler` qui journalise (`println`, Sentry à l'étape 11) ; `core/common` reçoit `kotlinx-coroutines-core`, les features en dépendent (`template.kmp.feature`) | — |
| Les 4 ViewModels | `orbitContainer(…, buildSettings = { exceptionHandler = uncaughtExceptionHandler })` : une exception imprévue dans un `intent` est journalisée, l'app ne plante pas, l'écran garde son état | — |
| `LiveViewModel.load()` | `catch (e: Exception)` remplacé par `IOException` (réseau, délai), `ResponseException` (HTTP 4xx/5xx), `ContentConvertException` (JSON illisible), `IllegalStateException` (réponse vide) ; `CancellationException` relancée **avant** | `TooGenericExceptionCaught` |
| `AppNavigation.kt` | Barre du bas sortie dans `private fun AppBottomBar(currentTab, onTabSelect)` | `LongMethod` (60 lignes max) |
| Coupures à 100 colonnes | Reprises à la main quand `--auto-correct` coupait mal : variables locales (`favoriteIcon`, `jsonHeaders`), commentaires de fin de ligne passés au-dessus | `MaximumLineLength` |
| `NetworkModule.kt`, `LiveApi.kt` | Constantes `REQUEST_TIMEOUT_MILLIS`, `STATION_LIMIT` | `MagicNumber` |
| `LiveContent`, `LibraryContent`, `HomeContent`, `SettingsContent`, `SearchScreen`, `AppNavigation` | Paramètre `modifier: Modifier = Modifier`, appliqué à l'élément racine | `ModifierMissing` (Compose) |
| `SettingsContent` | Paramètre `onThemeSelected` → `onThemeSelect` (la méthode du ViewModel garde son nom) | `ParameterNaming` (Compose) |
| `Platform.android.kt`, `Platform.ios.kt` | Renommés `AndroidPlatform.kt`, `IOSPlatform.kt` : ce ne sont plus des `actual` depuis l'étape 5c | `MatchingDeclarationName` |
| `MainViewController.kt` | `@Suppress("FunctionNaming")` justifié : nom appelé depuis Swift | `FunctionNaming` |
| `HomeScreen.kt` | `import androidx.compose.runtime.*` remplacé par les deux imports utilisés | `WildcardImport` |

### Tests ajoutés

| Test | Ce qu'il protège |
|---|---|
| `LiveViewModelTest.unexpectedErrorDoesNotCrash` | Une exception imprévue est absorbée par `uncaughtExceptionHandler` (vérifié : le test échoue sans le handler) |
| `StationRepositoryImplTest` | Types exacts attendus par `LiveViewModel` : réponse vide → `IllegalStateException`, 500 → `ResponseException`, JSON illisible → `ContentConvertException` (nouveau test) |

## À retenir

- La longueur de ligne n'est pas qu'une règle : chaque règle ktlint qui coupe les lignes a son propre `maxLineLength` (100 par défaut en `android_studio`). Choisir style et longueur **avant** le premier `--auto-correct` : il ne recolle jamais ce qu'il a coupé, et coupe parfois mal (`if (a ==` / `b)`) ; relire le diff.
- `CancellationException` hérite d'`IllegalStateException` : un `catch (e: IllegalStateException)` l'avalerait et casserait l'annulation des coroutines. La relancer dans un `catch` placé avant.
- Ktor enveloppe les erreurs JSON dans `ContentConvertException` (pas `SerializationException`) ; les erreurs réseau sont des `kotlinx.io.IOException` sur Android comme sur iOS.
- L'`exceptionHandler` d'Orbit est le filet, pas la gestion d'erreur : les erreurs attendues restent traitées dans l'`intent` (écran d'erreur), le handler ne voit que les bugs.
- Un composable public qui affiche quelque chose prend `modifier: Modifier = Modifier` (premier paramètre optionnel) et l'applique à sa racine : le parent peut le placer, le dimensionner, l'espacer.
- Lambdas d'un composable au présent : `onClick`, `onThemeSelect` (pas `onThemeSelected`).
- `@Suppress("Règle")` seulement avec la raison en commentaire.

## Commandes

```bash
./gradlew detekt                 # analyse de tous les modules (rapports : <module>/build/reports/detekt/)
./gradlew detekt --auto-correct  # corrige le style automatiquement
```

## Limites connues

- Detekt 2 est en alpha : des règles ou options peuvent changer avant la version finale.
- `androidApp/` (lanceur Android, une classe) et `build-logic/` ne sont pas analysés : ils n'appliquent pas `template.kmp.library`.
- Analyse sans résolution de types (tâche `detekt` simple) : les quelques règles qui ont besoin des types ne tournent pas.

## Suivi

- [x] Detekt + ktlint + règles Compose dans tous les modules
- [x] Code existant corrigé, zéro écart
- [x] Commit
