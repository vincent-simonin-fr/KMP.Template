# 11 — Sentry

> Statut : **terminé**. Projet Sentry `yuno-it/kmp-template` ; erreur de test reçue depuis Android et iOS.

## Concept

- **Suivi des crashs** : le SDK Sentry capte les crashs et les erreurs de l'app sur le téléphone et les envoie au service sentry.io, avec la pile d'appels, l'appareil et la version. Équivalent d'Application Insights côté .NET.
- **DSN** (Data Source Name) : l'adresse du projet Sentry qui reçoit les événements. Il permet seulement d'envoyer, pas de lire : ce n'est pas un secret critique, mais il reste hors du dépôt public (sinon n'importe qui peut remplir le quota du plan gratuit).
- **SDK Kotlin Multiplatform** : une API commune (`Sentry.init`, `Sentry.captureException`) qui s'appuie sur le SDK Android d'un côté et sur Sentry Cocoa (iOS) de l'autre.
- **Tracing** : mesure de durées (démarrage de l'app, écrans, requêtes) envoyées comme des « transactions ». L'échantillonnage (`tracesSampleRate`) fixe la part envoyée.
- **Logs** : `Sentry.logger.info(…)` envoie un log structuré, rattaché aux erreurs et aux traces. Équivalent d'un sink Serilog vers Application Insights.
- **Swift Package Manager (SwiftPM)** : le gestionnaire de paquets d'Apple, équivalent de NuGet. Kotlin 2.4 sait importer un paquet SwiftPM (ici Sentry Cocoa) dans un module KMP et le lier au projet Xcode.

## Ce qu'on a fait

| Fichier | Rôle |
|---|---|
| `gradle/libs.versions.toml`, `build.gradle.kts` | Plugins `io.sentry.kotlin.multiplatform.gradle` 0.30.0 et BuildKonfig 0.24.1 (`apply false` à la racine) |
| `core/infrastructure/monitoring/build.gradle.kts` | Le plugin Sentry ajoute le SDK au code commun et Sentry Cocoa 9.35.0 par SwiftPM ; BuildKonfig génère la constante `SENTRY_DSN` |
| `…/monitoring/Monitoring.kt` | `initializeSentry(isDebug)` : rien si le DSN est vide ; `sendDefaultPii = false` ; tracing à 100 % en debug, 10 % en release ; logs activés. `captureError(error)`, seulement si Sentry est démarré (`Sentry.isEnabled()`) |
| `core/common/…/UncaughtExceptionHandler.kt` | Le filet des ViewModels Orbit envoie l'exception à Sentry (`captureError`) ; depuis l'audit du 4 décembre 2026, il l'affiche aussi dans la console (sans DSN, Sentry est éteint) |
| `androidApp/…/KMPTemplateApplication.kt` + `AndroidManifest.xml` (`android:name`) | Android : `initializeSentry(isDebug)` dans `Application.onCreate`, avant toute Activity ; `isDebug` = application débogable (`FLAG_DEBUGGABLE`) |
| `app/build.gradle.kts` | `api(projects.core.infrastructure.monitoring)` (visible depuis `androidApp`) et `export(…)` dans le framework `ComposeApp` (visible depuis Swift) |
| `iosApp/iosApp/iOSApp.swift` | iOS : `MonitoringKt.initializeSentry(isDebug:)` dans `init()` de l'App SwiftUI ; `isDebug` vient de `#if DEBUG` (configuration Debug de Xcode) |
| `iosApp/KotlinMultiplatformLinkedPackage/`, `project.pbxproj` | Paquet SwiftPM généré une fois par `integrateLinkagePackage`, qui lie Sentry Cocoa à l'app |
| `.swiftpm-locks/default/swiftImport/Package.resolved`, `iosApp/iosApp.xcodeproj/project.xcworkspace/xcshareddata/swiftpm/Package.resolved` | Versionnés : version exacte de Sentry Cocoa pour l'import Kotlin et pour Xcode (équivalent de `packages.lock.json`) ; `swiftPMCheckout/` (cache) est ignoré par son propre `.gitignore` |
| `features/settings` | Bouton « Envoyer une erreur de test » : son intention lève une exception, envoyée à Sentry par le filet des ViewModels (gardé pour vérifier Sentry après chaque changement) |
| `build.gradle.kts` (racine) | Plugin `idea` : `swiftPMCheckout/` exclu de l'indexation d'Android Studio |

Décisions : projet Sentry `kmp-template` (organisation `yuno-it`, plateforme `kotlin`), un seul pour Android et iOS ; erreurs, tracing et logs ; plugin Gradle Sentry (installation automatique du SDK) ; classe `Application` dédiée ; DSN dans `local.properties` lu par BuildKonfig ; `sendDefaultPii = false` ; module `core/infrastructure/monitoring` ; bouton d'erreur de test gardé dans Réglages ; fichiers de verrouillage SwiftPM versionnés ; cache SwiftPM exclu de l'indexation par le plugin Gradle `idea`.

Écarté : Session Replay, non pris en charge par Sentry pour une interface Compose Multiplatform.

Fait à l'étape 12 (12c) : `release` et `environment`, envoi du mapping R8 (Android) et des dSYM (iOS).

## Configuration du DSN

1. Le projet `yuno-it/kmp-template` existe ; son DSN : `sentry dsn list yuno-it/kmp-template` (CLI Sentry) ou *Settings → Projects → kmp-template → Client Keys (DSN)*.
2. Dans `local.properties` (non versionné) : `sentry.dsn=https://…@….ingest.sentry.io/…`
3. En CI ou sur un autre poste : variable d'environnement `SENTRY_DSN`. Sans DSN, l'app tourne normalement et Sentry reste désactivé.

Lien SwiftPM, une seule fois (déjà fait, à relancer si un module ajoute ou retire une dépendance SwiftPM) :

```bash
XCODEPROJ_PATH="$PWD/iosApp/iosApp.xcodeproj" ./gradlew :app:integrateLinkagePackage
```

## À retenir

- Sentry s'initialise au tout début du processus (`Application.onCreate`, `init()` de l'App SwiftUI), sinon les crashs du démarrage passent inaperçus.
- BuildKonfig est l'équivalent de `IConfiguration` alimenté au build : la valeur est figée dans le binaire, lue depuis `local.properties` ou l'environnement.
- Un module Kotlin n'est visible depuis Swift que s'il est exporté du framework (`export(…)`, et `api` dans les dépendances) ; une fonction de haut niveau du fichier `Monitoring.kt` devient `MonitoringKt.initializeSentry()` en Swift.
- La CLI Sentry (`sentry`) lit le compte depuis le terminal : `sentry issue list yuno-it/kmp-template`, `sentry issue view KMP-TEMPLATE-1`.
- Vérification : Android → `KMP-TEMPLATE-1`, pile d'appels lisible jusqu'à `SettingsViewModel.kt` ; iOS → `KMP-TEMPLATE-4`, pile d'appels en adresses (`<anonymous> (KMPTemplate.debug.dylib) 0x…`) tant que les dSYM ne sont pas envoyés.
- Sentry Cocoa signale seul les « App Hang » (fil principal bloqué plus de 2 s) : deux au lancement de l'app sur le simulateur, à analyser une fois les dSYM envoyés.
- `.swiftpm-locks/default/swiftPMCheckout/` (clone de sentry-cocoa et xcframeworks, 3,5 Go) est à la racine du dépôt : sans exclusion, Android Studio l'indexe sans fin. Git l'ignore, mais l'indexation ne lit pas `.gitignore` : `idea { module { excludeDirs } }` dans le `build.gradle.kts` racine, pris en compte à la synchro Gradle.
- Les lignes `[MT] IDERunDestination…` de `dumpXcodebuildArgs…` sont des journaux d'`xcodebuild`, pas des erreurs.
- Sur iOS, `Sentry.captureException` construit l'événement complet (pile symbolisée) avant de voir que le SDK est éteint : ~1 s au premier appel, plus de 3 s sur la CI, ce qui faisait échouer `LibraryViewModelTest` (délai de Turbine). `captureError` teste donc `Sentry.isEnabled()` d'abord ; gardé par `CaptureErrorTest` (iOS, moins de 100 ms).
- Le plugin Sentry n'ajoute pas Sentry Cocoa si on l'a déjà mis dans Xcode à la main : un seul des deux, sinon doublon.
- Sentry Cocoa lie PhotosUI (sélecteur de capture d'écran du formulaire User Feedback) : sur le simulateur, ~1,55 s de chargement avant `main`. Mesure et décision : [13 — Base UI](13-base-ui.md#écran-blanc-au-démarrage).

## Suivi

- [x] Module `monitoring`, branchement Android, iOS et filet des ViewModels
- [x] Builds Android et iOS (`xcodebuild`), tests et Detekt
- [x] Projet sentry.io et DSN dans `local.properties`
- [x] Erreur de test reçue depuis Android (`KMP-TEMPLATE-1`) et iOS (`KMP-TEMPLATE-4`), bouton gardé dans Réglages
- [x] Commit
