# Modèle d'application mobile Kotlin Multiplatform

Template d'application mobile Android + iOS en **Kotlin Multiplatform** avec **Compose Multiplatform** pour l'UI.
Le code métier et l'interface sont partagés ; seules les parties propres à chaque plateforme passent par `expect` / `actual`.

> Le dépôt est construit pas à pas : chaque étape est documentée dans [`docs/`](docs/README.md).
> Étape en cours : **0 — Environnement et projet vide** (projet généré, premier lancement à faire).

## Stack

| Domaine | Choix |
|---|---|
| Langage / partage | Kotlin 2.4, Kotlin Multiplatform |
| UI | Compose Multiplatform 1.12 |
| Build | Gradle 9.5 (wrapper), Android Gradle Plugin 9.1, version catalog (`gradle/libs.versions.toml`) |
| Architecture UI | UDF, état d'écran unique, AndroidX ViewModel, Orbit MVI |
| Navigation | Navigation 3 |
| Asynchrone | Coroutines, Flow |
| Réseau | Ktor Client, kotlinx.serialization |
| Stockage | Room KMP, DataStore |
| Injection de dépendances | Koin |
| Images | Coil 3 |
| Tests | kotlin.test, Turbine |
| Qualité | Detekt, ktlint |
| Crashs | Sentry |
| CI/CD | GitHub Actions ou Codemagic, Fastlane |

Seuls Kotlin, Compose Multiplatform et AndroidX Lifecycle sont installés pour l'instant ; le reste arrive au fil des étapes.

## Plateformes

| | Minimum | Cible |
|---|---|---|
| Android | API 24 (`minSdk`) | API 37 (`targetSdk`, `compileSdk`) |
| iOS | 18.2 | — |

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

# Tests
./gradlew :shared:testAndroidHostTest      # tests du code partagé, côté Android (JVM)
./gradlew :shared:iosSimulatorArm64Test    # tests du code partagé, côté iOS
```

## Structure

```
shared/                Bibliothèque KMP : code et UI partagés
  src/commonMain/      Commun à toutes les plateformes
  src/androidMain/     Spécifique Android
  src/iosMain/         Spécifique iOS (dont MainViewController, point d'entrée Compose pour iOS)
  src/commonTest/      Tests communs
  src/androidHostTest/ Tests côté Android, exécutés sur la JVM
  src/iosTest/         Tests côté iOS
androidApp/            Application Android : MainActivity, manifeste, icônes
iosApp/                Projet Xcode qui embarque le framework Kotlin « Shared »
gradle/                Version catalog, wrapper, JDK du démon Gradle
docs/                  Une note par étape et les patterns du projet
```

Le point d'entrée Android est séparé de `shared` car Android Gradle Plugin 9 n'accepte plus l'application Android dans un module multiplateforme.
Les modules `feature/*` et `core/*` (data, designsystem, model) arrivent à l'étape de modularisation.

## Utiliser ce dépôt comme template

1. Créer le nouveau dépôt avec **Use this template** sur GitHub (ou copier le dossier sans `.git`).
2. Renommer l'application (identifiant actuel : `com.example.appmobiletemplate`, nom : `AppMobileTemplate`) :
   - `settings.gradle.kts` : `rootProject.name`
   - `androidApp/build.gradle.kts` : `namespace` et `applicationId`
   - `shared/build.gradle.kts` : `namespace` (bloc `android`)
   - les dossiers de package sous `shared/src/*/kotlin/` et `androidApp/src/main/kotlin/`, et les déclarations `package`
   - les imports `appmobiletemplate.shared.generated.resources` (dérivés de `rootProject.name`)
   - `androidApp/src/main/res/values/strings.xml` : `app_name`
   - `iosApp/Configuration/Config.xcconfig` : `PRODUCT_NAME`, `PRODUCT_BUNDLE_IDENTIFIER`, `TEAM_ID`
3. Garder le même identifiant sur Android (`applicationId`) et iOS (`PRODUCT_BUNDLE_IDENTIFIER`). Le préfixe `com.example` est refusé par le Play Store : il doit être remplacé avant toute publication.
4. Recréer les fichiers locaux non versionnés (voir ci-dessous).
5. Supprimer ou réécrire `docs/` si le parcours pédagogique n'est pas utile au nouveau projet.
6. Lancer un build Android et iOS pour valider.

## Fichiers locaux non versionnés

Ces fichiers sont ignorés par Git et doivent être créés sur chaque poste ou injectés par la CI :

| Fichier | Rôle |
|---|---|
| `local.properties` | Chemin du SDK Android (créé automatiquement par Android Studio) |
| `keystore.properties`, `*.jks` | Signature des builds Android de release |
| `sentry.properties` | Jeton d'authentification Sentry (upload des symboles) |
| `.env` | Variables locales (clés d'API, URL de backend) ; versionner un `.env.example` sans secret |
| `google-services.json`, `GoogleService-Info.plist` | Configuration Firebase, si utilisé |
| `*.p8`, `*.p12`, `*.mobileprovision` | Certificats et profils de signature iOS |

En CI, ces valeurs passent par les secrets du pipeline, jamais par le dépôt.

## Documentation

Sommaire des étapes : [`docs/README.md`](docs/README.md).
