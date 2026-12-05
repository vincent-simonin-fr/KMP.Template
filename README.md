# KMP.Template — modèle d'application mobile Kotlin Multiplatform

[![CI](https://github.com/vincent-simonin-fr/KMP.Template/actions/workflows/ci.yml/badge.svg)](https://github.com/vincent-simonin-fr/KMP.Template/actions/workflows/ci.yml)

Template d'application mobile Android + iOS en **Kotlin Multiplatform** avec **Compose Multiplatform** pour l'UI.
Le code métier et l'interface sont partagés ; seules les parties propres à chaque plateforme passent par `expect` / `actual`.

> Le dépôt est construit pas à pas : chaque étape est documentée dans [`docs/`](docs/README.md).
> Étapes terminées : **0** à **11** et **13** (environnement, architecture, expect/actual, Compose, UDF + Orbit, Navigation 3, Koin, Ktor, Room, DataStore, tests, qualité, Sentry, base UI). Étape en cours : **12 — publication** : CI, signature Android, Sentry en release, logo, fiches des stores et splash faits ; reste la publication, à la création des comptes Google Play et Apple Developer.

## Stack

| Domaine | Choix |
|---|---|
| Langage / partage | Kotlin 2.4, Kotlin Multiplatform |
| UI | Compose Multiplatform 1.13, thème Material 3 généré par MaterialKolor, police Plus Jakarta Sans, splash Lottie (Compottie) |
| Build | Gradle 9.6 (wrapper), Android Gradle Plugin 9.5, version catalog (`gradle/libs.versions.toml`) |
| Architecture UI | UDF, état d'écran unique, AndroidX ViewModel, Orbit MVI |
| Navigation | Navigation 3 |
| Asynchrone | Coroutines, Flow |
| Réseau | Ktor Client, kotlinx.serialization |
| Stockage | Room KMP, DataStore |
| Injection de dépendances | Koin |
| Images | Coil 3 |
| Tests | kotlin.test, fakes, orbit-test, Turbine, Ktor MockEngine, koin-test, Compose UI test (simulateur iOS et émulateur Android) |
| Qualité | Detekt 2 (avec ktlint et les règles Compose) |
| Crashs | Sentry |
| CI/CD | GitHub Actions ou Codemagic, Fastlane |

Versions installées : Kotlin, Compose Multiplatform, AndroidX Lifecycle, Orbit MVI (12.0.1), Navigation 3 (1.2.0), kotlinx.serialization, Koin (4.2.2), Ktor (3.6.2), Coil (3.6.3), MaterialKolor (5.0.1), Compottie (2.4.0), Room (3.0.3, SQLite embarqué), DataStore (1.3.0, typé), Sentry (plugin KMP 0.30.0), les outils de test (orbit-test, Turbine 1.2.1, ktor-client-mock, koin-test, room3-testing, Compose UI test) et Detekt (2.0.0-alpha.7, avec ktlint et compose-rules 0.6.10). Fastlane ne sert pour l'instant qu'aux fiches des stores (`fastlane/metadata`).

## Plateformes

| | Minimum | Cible |
|---|---|---|
| Android | API 24 (`minSdk`) | API 37 (`targetSdk`), 37.1 (`compileSdk`, exigé par Compose 1.13) |
| iOS | 26.0 (la barre d'onglets et la recherche dans la barre en dépendent) | — |

## Prérequis

- macOS (obligatoire pour compiler l'app iOS)
- Android Studio (récent) avec le plugin Kotlin Multiplatform
- Xcode et ses outils en ligne de commande
- Un JDK pour lancer Gradle ; le JDK 21 utilisé par le démon Gradle est téléchargé automatiquement (`gradle/gradle-daemon-jvm.properties`)

## Démarrer

Ouvrir le dossier racine dans Android Studio, puis utiliser les configurations de lancement `androidApp` et `iosApp`. En ligne de commande :

```bash
# Android : compiler l'APK de debug
./gradlew :androidApp:assembleDebug

# iOS : ouvrir le projet Xcode puis lancer sur un simulateur
open iosApp/iosApp.xcodeproj

# Tests : tous les modules, sur la JVM et sur le simulateur iOS
./gradlew allTests
# Un module, sur la JVM ou le simulateur iOS ; graphe Koin : :app:testAndroidHostTest
./gradlew :features:live:testAndroidHostTest
./gradlew :features:live:iosSimulatorArm64Test
# Tests sur émulateur Android (lancé) : démarrage, navigation, barre d'état
./gradlew :androidApp:connectedDebugAndroidTest :app:connectedAndroidDeviceTest
# Tests d'interface de l'app iOS (barre native)
xcodebuild test -project iosApp/iosApp.xcodeproj -scheme iosApp -destination 'platform=iOS Simulator,name=iPhone 17'

# Qualité : analyse de tous les modules, puis correction automatique du style
./gradlew detekt
./gradlew detekt --auto-correct
```

Le hook `.githooks/pre-commit` refuse un commit si Detekt trouve un écart, ou si un fichier Kotlin n'est indexé qu'en partie (Detekt lit le disque, pas l'index). Il est activé par le premier build Android ; à la main : `git config core.hooksPath .githooks`.
Pour formater à l'enregistrement dans Android Studio : Settings → Tools → Actions on Save → **Reformat code** et **Optimize imports** (règles lues dans `.editorconfig`).
Les dépendances sont mises à jour par [Renovate](https://docs.renovatebot.com/) (`renovate.json5`). La CI GitHub Actions (`.github/workflows/ci.yml`) vérifie chaque PR et chaque push sur `main` : Detekt, tests JVM et APK sur Linux, tests sur émulateur Android (Linux), tests sur simulateur iOS, framework iOS, app Xcode en Release, app Xcode et ses tests d'interface sur macOS. Renovate fige chaque action GitHub sur un commit précis (`helpers:pinGitHubActionDigests`).

## Structure

```
androidApp/              Lanceur Android : MainActivity, manifeste, icônes
branding/                Logo (logo.svg) et scripts qui en tirent les icônes et images des stores, et prennent les captures
fastlane/                Fiches Google Play et App Store (textes, images, captures) au format Fastlane, sans Fastlane installé
iosApp/                  Lanceur iOS : projet Xcode (barre d'onglets native UIKit, un écran Compose par onglet) qui embarque le framework Kotlin « ComposeApp » ; tests d'interface dans iosAppUITests/
app/                     Assemblage (composition root) : App(), navigation (onglets, piles, route → écran), Koin ; exporté vers iOS
core/                    Ce qui est partagé par au moins 2 features, organisé par couches
  domain/                Entités partagées, interfaces des repositories
  infrastructure/        Accès technique aux données : network/ (Ktor), database/ (Room), datastore/, repository/, monitoring/ (Sentry)
  ui/                    Module d'UI partagé : thème, briques visuelles, icônes
  common/                Transverse : uncaughtExceptionHandler (filet des ViewModels)
  testing/               Fakes partagés par les tests (FakeFavoriteRepository, FakeSettingsRepository)
features/<nom>/          Un module par feature : sa route, packages ui/ domain/ data/ di/ (module Koin)
build-logic/             Convention plugins : template.kmp.library, template.kmp.compose, template.kmp.feature
gradle/                  Version catalog, wrapper, JDK du démon Gradle
config/detekt/           Règles Detekt (écarts aux règles par défaut)
.githooks/               Hooks git versionnés (pre-commit : Detekt)
.editorconfig            Style commun à tous les éditeurs
renovate.json5           Mises à jour automatiques des dépendances (Renovate)
.github/workflows/       CI GitHub Actions
docs/                    Une note par étape et les patterns du projet
```

Chaque module multiplateforme range son code par **source set** : `src/commonMain` (commun), `src/androidMain` et `src/iosMain` (spécifique à une plateforme), et les tests dans `src/commonTest`, `src/androidHostTest` (JVM), `src/androidDeviceTest` (appareil) et `src/iosTest`.

Le lanceur Android est séparé de `app` car Android Gradle Plugin 9 n'accepte plus l'application Android dans un module multiplateforme.
Les modules `core/*` sont vides pour l'instant, sauf `core/common` (`uncaughtExceptionHandler`, dossier des fichiers iOS `appSupportDirectory`), `core/domain` (`Station`, `FavoriteRepository`, `ThemeMode`, `SettingsRepository`), `core/ui` (thème `AppTheme` dérivé de `Brand.seedColor`, police Plus Jakarta Sans, icônes, ligne `StationListItem` avec Coil), `core/infrastructure/network` (`HttpClient` Ktor), `core/infrastructure/database` (base Room : cache des stations et favoris), `core/infrastructure/datastore` (réglages, `settings.json`) , `core/infrastructure/repository` (`FavoriteRepositoryImpl`, `SettingsRepositoryImpl`), `core/infrastructure/monitoring` (initialisation de Sentry, `captureError`) et `core/testing` (fakes). `features/home` contient l'écran de démonstration ; `features/live` liste les stations françaises (logo, nom, tags) de l'API [Radio Browser](https://api.radio-browser.info), avec un cache hors ligne et un cœur pour les favoris ; `features/library` liste les favoris ; `features/settings` (ouvert depuis Accueil) choisit le thème ; `features/search` affiche le texte tapé dans le champ de la barre du bas (pas encore de recherche) ; `features/music` est une page vide.

Un module déclare seulement son convention plugin et ses dépendances, par exemple :

```kotlin
plugins { id("template.kmp.library") }

kotlin {
    sourceSets {
        commonMain.dependencies { implementation(projects.core.common) }
    }
}
```

Détail et règles de dépendance : [patterns.md](docs/development/patterns.md), section 7.

## Utiliser ce dépôt comme template

1. Créer le nouveau dépôt avec **Use this template** sur GitHub (ou copier le dossier sans `.git`). C'est une copie unique : le nouveau projet ne récupère pas les évolutions ultérieures du template.
2. Renommer l'application (identifiant actuel : `com.example.kmptemplate`, nom : `KMPTemplate`) :
   - `settings.gradle.kts` : `rootProject.name`
   - `androidApp/build.gradle.kts` : `namespace` et `applicationId`
   - `build-logic/convention/src/main/kotlin/template.kmp.library.gradle.kts` : préfixe des `namespace` des modules (calculé à partir du chemin du module)
   - les dossiers de package sous `*/src/*/kotlin/` (modules `app`, `core/*`, `features/*`) et `androidApp/src/main/kotlin/`, et les déclarations `package`
   - les imports `kmptemplate.*.generated.resources` (dérivés de `rootProject.name`)
   - `androidApp/src/main/res/values/strings.xml` : `app_name`
   - `iosApp/Configuration/Config.xcconfig` : `PRODUCT_NAME`, `PRODUCT_BUNDLE_IDENTIFIER` (l'identifiant d'équipe va dans `Local.xcconfig`, voir ci-dessous)
   - `iosApp/iosApp.xcodeproj/project.pbxproj` : `PRODUCT_BUNDLE_IDENTIFIER` de la cible `iosAppUITests` (`….uitests`)
   - `core/infrastructure/monitoring/build.gradle.kts` : `packageName` de BuildKonfig
   - `branding/screenshots.sh` : `app_id` ; `fastlane/metadata/*/name.txt` et `title.txt` : nom affiché dans les stores
   - `core/infrastructure/network/…/NetworkModule.kt` : nom envoyé dans le `User-Agent` (`KMPTemplate/<version>`)
   - `README.md` : URL du badge de CI
   - `sentry.properties` (local) : `defaults.org` et `defaults.project` du projet Sentry de la nouvelle app (en CI : `SENTRY_ORG`, `SENTRY_PROJECT`)
3. Garder le même identifiant sur Android (`applicationId`) et iOS (`PRODUCT_BUNDLE_IDENTIFIER`). Le préfixe `com.example` est refusé par le Play Store : il doit être remplacé avant toute publication.
4. Recréer les fichiers locaux non versionnés (voir ci-dessous).
5. Supprimer ou réécrire `docs/` si le parcours pédagogique n'est pas utile au nouveau projet.
6. Lancer un build Android et iOS pour valider.

## Fichiers locaux non versionnés

Ces fichiers sont ignorés par Git et doivent être créés sur chaque poste ou injectés par la CI :

| Fichier | Rôle |
|---|---|
| `local.properties` | Chemin du SDK Android (créé automatiquement par Android Studio) ; DSN Sentry (`sentry.dsn=…`, facultatif : sans lui Sentry est désactivé) |
| `keystore.properties`, `*.jks` | Signature des builds Android de release (clé dans `~/.android/keystores/`, voir [12 — CI/CD](docs/development/12-ci-cd.md)) |
| `sentry.properties` | Jeton d'authentification Sentry (`auth.token=…`), organisation (`defaults.org=…`) et projet (`defaults.project=…`) : envoi du mapping R8 et des dSYM ; sans jeton, rien n'est envoyé |
| `iosApp/Configuration/Local.xcconfig` | Identifiant d'équipe Apple (`TEAM_ID=…`), nécessaire pour lancer l'app sur un iPhone ; inclus par `Config.xcconfig`, facultatif sur simulateur |
| `.env` | Variables locales (clés d'API, URL de backend) ; versionner un `.env.example` sans secret |
| `google-services.json`, `GoogleService-Info.plist` | Configuration Firebase, si utilisé |
| `*.p8`, `*.p12`, `*.mobileprovision` | Certificats et profils de signature iOS |

En CI, ces valeurs passent par les secrets du pipeline, jamais par le dépôt.

## Documentation

Sommaire des étapes : [`docs/README.md`](docs/README.md).
