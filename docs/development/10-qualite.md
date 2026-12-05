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
| `build-logic/…/template.kmp.library.gradle.kts` | Applique `dev.detekt` à tous les modules (depuis l'audit du 5 décembre 2026 : par le plugin `template.detekt`, appliqué aussi par `androidApp`) ; `source = src` (tous les source sets KMP) ; config `config/detekt/detekt.yml` par-dessus les règles par défaut ; plugins ktlint + Compose |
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
| `SettingsContent` | Paramètre lambda au présent : `onThemeSelect` (la méthode du ViewModel reste `onThemeSelected`) | `ParameterNaming` (Compose) |
| `AndroidPlatform.kt`, `IOSPlatform.kt` | Nom du fichier = nom de la classe (ce ne sont plus des `actual` depuis l'étape 5c) | `MatchingDeclarationName` |
| `MainViewController.kt` (devenu `TabViewController.kt` en 13c) | `@Suppress("FunctionNaming")` justifié : nom appelé depuis Swift | `FunctionNaming` |
| `HomeScreen.kt` | `import androidx.compose.runtime.*` remplacé par les deux imports utilisés | `WildcardImport` |

### Tests ajoutés

| Test | Ce qu'il protège |
|---|---|
| `LiveViewModelTest.unexpectedErrorDoesNotCrash` | Une exception imprévue est absorbée par `uncaughtExceptionHandler` (vérifié : le test échoue sans le handler) |
| `StationRepositoryImplTest` | Types exacts attendus par `LiveViewModel` : réponse vide → `IllegalStateException`, 500 → `ResponseException`, JSON illisible → `ContentConvertException` (nouveau test) |

### Formatage dans l'IDE, hook git et Renovate (ajoutés après le premier commit de l'étape)

| Fichier | Rôle |
|---|---|
| `.editorconfig` | Règles communes à tous les éditeurs : UTF-8, LF, ligne vide finale, 4 espaces (2 pour YAML/JSON) ; Kotlin aligné sur `detekt.yml` (100 colonnes, `android_studio`, pas de virgule finale, jamais d'import `*`) ; Markdown garde ses espaces finaux ; `.bat` en CRLF ; `.pbxproj` en tabulations |
| `.githooks/pre-commit` | Lance `./gradlew detekt` : commit refusé au moindre écart (le hook ne modifie rien) ; `git commit --no-verify` pour passer outre |
| `build.gradle.kts` (racine), `androidApp/build.gradle.kts` | Tâche `installGitHooks` (`git config core.hooksPath .githooks`), lancée par chaque build Android (`preBuild`) ; sans dépôt git, elle n'échoue pas |
| `renovate.json5` | PR de mise à jour des dépendances (catalogue, plugins, wrapper Gradle), repris de SAAS.Template : lundi avant 7 h, versions publiées depuis 3 jours, majeures approuvées dans le tableau de bord, alertes de vulnérabilité ; commits `chore(deps): …` en anglais ; groupes par famille (Kotlin + KSP, Compose Multiplatform, AndroidX, Ktor, Koin, Coil, Orbit, Detekt) ; automerge des mineures et patchs des outils de test |

Formater à l'enregistrement dans Android Studio : Settings → Tools → Actions on Save → cocher **Reformat code** et **Optimize imports** (réglage du poste : `.idea/` n'est pas versionné). Le formateur lit `.editorconfig` ; Detekt reste le juge final.

Décisions : `.editorconfig` pour tous les fichiers ; hook versionné dans `.githooks/`, installé par une tâche Gradle ; le hook vérifie sans corriger ; Renovate en JSON5 (commentaires, virgules finales), mêmes réglages que SAAS.Template sauf la branche (`main`), la langue (anglais) et ce qui est propre à .NET, au front ou à Docker.

## À retenir

- La longueur de ligne n'est pas qu'une règle : chaque règle ktlint qui coupe les lignes a son propre `maxLineLength` (100 par défaut en `android_studio`). Choisir style et longueur **avant** le premier `--auto-correct` : il ne recolle jamais ce qu'il a coupé, et coupe parfois mal (`if (a ==` / `b)`) ; relire le diff.
- `CancellationException` hérite d'`IllegalStateException` : un `catch (e: IllegalStateException)` l'avalerait et casserait l'annulation des coroutines. La relancer dans un `catch` placé avant.
- Ktor enveloppe les erreurs JSON dans `ContentConvertException` (pas `SerializationException`) ; les erreurs réseau sont des `kotlinx.io.IOException` sur Android comme sur iOS.
- L'`exceptionHandler` d'Orbit est le filet, pas la gestion d'erreur : les erreurs attendues restent traitées dans l'`intent` (écran d'erreur), le handler ne voit que les bugs.
- Un composable public qui affiche quelque chose prend `modifier: Modifier = Modifier` (premier paramètre optionnel) et l'applique à sa racine : le parent peut le placer, le dimensionner, l'espacer.
- Lambdas d'un composable au présent : `onClick`, `onThemeSelect` (pas `onThemeSelected`).
- `@Suppress("Règle")` seulement avec la raison en commentaire.
- Git ne versionne pas `.git/hooks` : un hook partagé vit dans un dossier versionné, activé par `core.hooksPath` (comme Husky côté JS).
- Version catalog et Renovate : des bibliothèques qui partagent une ligne de version (`orbit` et `orbit-test`) doivent tomber dans le **même** groupe, sinon deux PR modifient la même ligne.

## Commandes

```bash
./gradlew detekt                 # analyse de tous les modules (rapports : <module>/build/reports/detekt/)
./gradlew detekt --auto-correct  # corrige le style automatiquement
```

## Limites connues

- Detekt 2 est en alpha : des règles ou options peuvent changer avant la version finale.
- `androidApp/` (lanceur Android, une classe) et `build-logic/` ne sont pas analysés : ils n'appliquent pas `template.kmp.library`.
- Renovate tourne via l'application GitHub Renovate (Mend) installée sur le dépôt ; l'automerge s'appuie sur la CI ([12 — CI/CD](12-ci-cd.md)), dont les jobs doivent être obligatoires sur `main`.
- Le hook lit les fichiers du disque, pas l'index : il refuse donc un commit dont un fichier Kotlin est indexé en partie (voir « Audit du 4 décembre 2026 »). Un fichier non indexé qui a un écart bloque aussi le commit : refus de trop, jamais d'écart qui passe.
- Analyse sans résolution de types (tâche `detekt` simple) : les quelques règles qui ont besoin des types ne tournent pas.

## Audit du 5 décembre 2026

Audit de tout le dépôt sous l'exigence « qualité professionnelle, haute évolutivité, haute maintenabilité » ; 20 constats ; les 4 plus graves corrigés, puis 4 améliorations demandées en plus, puis les constats 5 à 18 :

| Sujet | Avant | Maintenant | Garde |
|---|---|---|---|
| Lecture des réglages | Une `IOException` (disque, droits) remontait jusqu'à l'écran racine : plantage à chaque lancement | `DataStore<AppSettings>.settings` : réglages par défaut sur erreur de lecture (détail : note 08) | `UnreadableSettingsTest` (Android et iOS) |
| Capsule Android, grande police | « Bibliothèque » poussé hors de la capsule, invisible | Parts égales et libellé coupé quand les libellés ne tiennent pas | `AppNavigationUiTest.lastTabStaysInBarWithLargeFont` (vu échouer avant) |
| Organisation et projet Sentry | `yuno-it` / `kmp-template` en dur dans Gradle et la phase Xcode : une copie du modèle enverrait dans l'organisation d'origine | `sentry.properties` (`defaults.org`, `defaults.project`) ou `SENTRY_ORG` / `SENTRY_PROJECT` ; liste « Renommer » du README complétée | vérifié : mapping R8 et dSYM envoyés |
| Minimum iOS | 18.2, alors que la recherche dans la barre d'onglets suppose iOS 26 | 26.0 (détail : `docs/quality.md`) | XCUITest |
| `User-Agent` | `KMPTemplate/1.0` figé : le serveur ne distingue pas les versions de l'app | `KMPTemplate/<version>` : version lue par chaque lanceur (`versionName`, `CFBundleShortVersionString`), passée par `initKoin(isDebug, appVersion)` jusqu'à `installDefaults(appVersion, logging)` | `UserAgentTest` (vu échouer avant) |
| Namespace Android des modules | Un module dont le nom contient un tiret (`:features:now-playing`) donnait un namespace invalide | Tiret remplacé par `_` dans `template.kmp.library` | — |
| Fonction de démo `sayHello` | Seule dans `GreetingUtil.kt` | Intégrée à `Greeting.greet()`, fichier supprimé | — |
| Migrations Room | Aucun test : une version de schéma sans migration compile et fait planter chaque installation existante | `AppDatabaseMigrationTest` (iOS, `MigrationTestHelper` de `room3-testing`) : crée la v1, migre jusqu'à la dernière version de `schemas/` et garde les données ; dossier passé au simulateur par `SIMCTL_CHILD_ROOM_SCHEMA_DIR` | vu échouer sans l'`AutoMigration` |
| Bouton « Envoyer une erreur de test » | Visible en release : erreurs envoyées en production | `settingsModule(isDebug)` → `SettingsState.canSendTestError` | compilation, `KoinGraphTest` |
| Identifiant d'équipe Apple | À saisir dans `Config.xcconfig`, suivi par Git | `Local.xcconfig` ignoré par Git, inclus par `#include? "Local.xcconfig"` | — |
| Filet d'erreurs des ViewModels | `buildSettings = { exceptionHandler = … }` recopié dans chaque ViewModel | `appContainer(initialState) { … }` (`core/common`) ; `orbitContainer` refusé ailleurs par Detekt (`ForbiddenImport`) | Detekt (vu échouer sur l'ancien code) |
| Erreurs réseau attendues | Liste de types écrite dans `LiveViewModel`, à recopier | `Throwable.isExpectedNetworkFailure()` (`core/infrastructure/network`) | `NetworkFailureTest` (vraie configuration, `MockEngine`) |
| Écran empilé sans barre propre | Aucune barre, donc aucun retour visible | `topBarFor` : bouton retour seul dès que la pile a plus d'un écran | `TopBarTest.pushedScreenWithoutOwnBarGetsBack` (vu échouer avant) |
| Icônes de la barre iOS | Nom écrit dans un `switch` Swift et dans `TabIconsTest` | Déduit du nom de l'onglet (`HOME` → `ic_home`) ; `TabIconsTest` parcourt `AppTab.entries` | `TabIconsTest` |
| Route sans écran | « Unknown screen » au premier affichage, invisible en CI | `NavConfigTest.everyRouteHasAScreen` construit l'entrée de chaque route | vu échouer en retirant une entrée |
| Doc de référence | Recette « ajouter un onglet » incomplète, exemples périmés, README dépassé | `patterns.md` (11 étapes de la recette, `factoryOf`, `appContainer`, dépendances réelles), README | — |
| Detekt | `androidApp` n'était pas analysé | Plugin `template.detekt`, appliqué par `template.kmp.library` et `androidApp` ; 7 écarts corrigés dans `MainActivity.kt` et `KMPTemplateApplication.kt` | Detekt |
| CI iOS | Jamais construite en Release | Étape « App Xcode en Release » (`xcodebuild build -configuration Release`, simulateur générique, sans signature) | vérifié en local |
| Actions GitHub | Désignées par une étiquette modifiable (`@v6`) | `helpers:pinGitHubActionDigests` dans `renovate.json5` : Renovate les fige sur un commit | — |
| `screenshots.sh all` | `android && ios` : un échec Android passait inaperçu (`set -e` désactivé à gauche d'un `&&`) | `android; ios` | `sh -n` |
| Lecture de la base en erreur | Directs restait sur le chargement, Bibliothèque vide, sans fin | `.catch` → état `Error` (« Réessayer », `ErrorWithRetry` partagé dans `core/ui`) puis erreur relancée vers Sentry ; `retry()` relance l'observation ; `LibraryState` devient une `sealed interface` | `LiveViewModelTest.databaseReadErrorShowsErrorThenRetryReadsAgain`, `LibraryViewModelTest.readErrorShowsErrorThenRetryReadsAgain` |
| Tests de navigation | Repère « Clicked 0 times » (compteur de démo, voué à disparaître) dans `AppNavigationUiTest`, `TabNavigationUiTest` et `AppTabUITests` | Repère stable : l'engrenage « Réglages » de la barre d'Accueil ; `testTabKeepsStateAcrossTabs` devient `testLiveTabHasNoTopBar` (la conservation de la pile reste gardée par `testSettingsStacksInHomeTab`) | tests Compose iOS, XCUITest |

## Audit du 4 décembre 2026

Audit de tout le dépôt (code, build, CI), puis corrections. Ce qui remplace des choix décrits plus haut :

| Sujet | Avant | Maintenant | Garde |
|---|---|---|---|
| Fichier de réglages illisible | `CorruptionException` jamais rattrapée : plantage à chaque lancement | `ReplaceFileCorruptionHandler` : réglages par défaut (détail : note 08) | `CorruptSettingsFileTest` |
| `LiveViewModel.load()` | Quatre `catch` par type ; une erreur non listée (page HTML d'un portail Wi-Fi) laissait l'écran sur le chargement ; toute `IllegalStateException` passait pour « réponse vide » et n'arrivait pas à Sentry | Un `catch (e: Exception)` après celui de l'annulation : écran d'erreur dans tous les cas, puis l'exception est relancée si elle n'est ni `IOException`, ni `ResponseException`, ni `ContentConvertException` ; le repository lève `IOException` pour la réponse vide | `LiveViewModelTest.unexpectedErrorShowsErrorWithoutCrashing`, `StationRepositoryImplTest.emptyResponseKeepsTheCache` |
| `uncaughtExceptionHandler` | Sentry seul : sans DSN, l'erreur disparaissait | `printStackTrace()` puis Sentry | — |
| Routes de `navConfig` | Un oubli ne se voyait qu'à la sauvegarde de la pile | Test sur la racine de chaque onglet et `SettingsRoute` (vérifié : échoue si on retire une route) | `NavConfigTest` |
| Base Room | Aucun test : DAO simulés | Base en mémoire sur iOS : `replaceAll`, ajout et suppression d'un favori | `AppDatabaseTest` (`iosTest`) |
| Dépendances de `core/common` | Déclaré par `domain`, `network`, `repository`, `testing` sans être utilisé (et il tire Sentry) | Retiré de ces quatre modules ; les lockfiles SwiftPM le reflètent | compilation |
| `appSupportDirectory()` | Copié dans `database` et `datastore` (`iosMain`) | Une seule fonction dans `core/common` (`iosMain`) | compilation |
| Release dans la CI | `assembleDebug` seulement : R8 jamais exécuté | `assembleRelease` ajouté au job Linux (APK non signé sans secret) | CI |
| Catalogue de versions | `androidx-appcompat`, `androidx-core-ktx`, `junit`, `kotlin-testJunit` inutilisés | Supprimés (et `junit:junit` dans `renovate.json5`) | build |
| Outils d'aperçu Compose | `ui-tooling` en `implementation` : présent dans l'app release | `androidRuntimeClasspath` seul : hors de la release (vérifié sur `releaseRuntimeClasspath`) | — |
| `proguard-rules.pro` | Commentaires du gabarit Android | Les deux règles utiles seulement | — |
| Version de l'app | Écrite dans `androidApp/build.gradle.kts` et dans `Config.xcconfig` | Android lit `MARKETING_VERSION` et `CURRENT_PROJECT_VERSION` dans `iosApp/Configuration/Config.xcconfig` | APK : `versionCode=1`, `versionName=1.0` |
| Hook `pre-commit` | Analysait le disque même quand l'index différait | Refuse un fichier Kotlin indexé en partie, sans toucher aux fichiers (pas de `git stash`) | essayé sur quatre cas dans un dépôt jetable |
| Logs HTTP (Ktor `Logging`) | Actifs aussi en release (raccourci noté dans `NetworkModule.kt`) | Installés seulement en debug : `installDefaults(logging)`, `networkModule(isDebug)` et `appModules(isDebug)`, appelés par `initKoin(isDebug)` sur chaque plateforme (même `isDebug` que Sentry). Paramètre plutôt que propriété Koin : un oubli ne compile pas, et la dépendance se lit dans la signature | compilation, `KoinInitTest` |
| Cache SwiftPM | `.swiftpm-locks/default/swiftImport/.build/` (≈ 19 000 fichiers) visible par Git | Ignoré dans le `.gitignore` racine : celui de `.swiftpm-locks` est réécrit par le plugin Kotlin | `git status` |

À retenir :

- Un `catch` par type protège des erreurs avalées, mais oublie des cas : pour un chargement, mieux vaut afficher l'erreur dans tous les cas et ne trier que ce qu'on signale. Équivalent .NET : `catch (Exception) when (...)` suivi d'un `throw;`.
- Un gestionnaire d'erreurs qui n'écrit nulle part quand l'outil de suivi est éteint cache les bugs à celui qui copie le template.
- Un fichier généré par un plugin (`.swiftpm-locks/default/.gitignore`) ne se modifie pas à la main : la règle va dans un fichier que l'on possède.

## Suivi

- [x] Detekt + ktlint + règles Compose dans tous les modules
- [x] Code existant corrigé, zéro écart
- [x] Commit (Detekt)
- [x] `.editorconfig`, hook pre-commit, Renovate
- [x] Commit
