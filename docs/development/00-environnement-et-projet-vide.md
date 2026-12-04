# 00 — Environnement et projet vide

> Statut : **terminé**. Projet généré, intégré au dépôt et lancé sur Android et iOS.

## Concept

Un projet KMP est un build **Gradle** à plusieurs modules :

- **`app`** : une bibliothèque Kotlin Multiplatform. Le même code est compilé en bytecode JVM pour Android et en binaire natif (framework `ComposeApp`) pour iOS.
- **`androidApp`** : l'application Android, qui dépend de `app`.
- **`iosApp`** : un projet Xcode classique, qui importe le framework `Shared`.

Équivalent .NET : une solution avec une bibliothèque multi-cible (`net8.0-android;net8.0-ios`) et un projet de démarrage par plateforme.

Les **source sets** (`commonMain`, `androidMain`, `iosMain`) sont des dossiers de code compilés pour une ou plusieurs cibles. `commonMain` ne voit que du Kotlin pur et des bibliothèques multiplateformes ; `androidMain` et `iosMain` voient en plus les API de leur plateforme.

## Ce qu'on a fait

1. Vérifié l'environnement : Android Studio, SDK Android, émulateur, Xcode 27.2, JDK 17.
2. Généré le projet avec l'assistant Kotlin Multiplatform d'Android Studio :
   - nom `KMPTemplate`, package `com.example.kmptemplate` ;
   - cibles Android + iOS, UI partagée (Compose Multiplatform), tests inclus ;
   - pas de Desktop, Web ni Server.
3. Copié le projet à la racine du dépôt (sauf son README, son `.gitignore`, `.idea/` et les caches).
4. Aligné le bundle id iOS sur l'`applicationId` Android : `com.example.kmptemplate` (`iosApp/Configuration/Config.xcconfig`). L'assistant proposait `com.example.kmptemplate.KMPTemplate$(TEAM_ID)`.
5. Fusionné le `.gitignore` généré dans le nôtre (règles Xcode, exception `!**/src/**/build/`).

## Fichiers clés

| Fichier | Rôle | Équivalent .NET |
|---|---|---|
| `settings.gradle.kts` | Nom du projet, dépôts, liste des modules | `.sln` |
| `build.gradle.kts` (racine) | Déclare les plugins une fois (`apply false`) | `Directory.Build.props` |
| `gradle/libs.versions.toml` | Version catalog : versions et dépendances centralisées | `Directory.Packages.props` |
| `gradle.properties` | Réglages Gradle (mémoire, cache, configuration cache) | — |
| `gradlew`, `gradle/wrapper/` | Lance la bonne version de Gradle (9.6.0) | `global.json` |
| `gradle/gradle-daemon-jvm.properties` | JDK du démon Gradle (21, téléchargé automatiquement) | — |
| `app/build.gradle.kts` | Dépendances par source set, framework iOS ; les cibles viennent de `build-logic` depuis l'étape 0b | `.csproj` multi-cible |
| `androidApp/build.gradle.kts` | `applicationId`, versions SDK, signature, build types | `.csproj` de l'app |
| `iosApp/Configuration/Config.xcconfig` | Nom, bundle id, équipe Apple, versions | — |

## Architecture : du lancement à l'écran

```
Android                                   iOS
-------                                   ---
androidApp/MainActivity                   iosApp/iOSApp.swift (@main)
  setContent { App() }                      AppTabView (UIViewControllerRepresentable, étape 13c)
        │                                     UITabBarController native, un UITab par onglet
        │                                       TabViewControllerKt.TabViewController(tab:)
        │                                         │
        │                                 app/iosMain/TabViewController.kt
  App() = AppRoot { AppNavigation() }       ComposeUIViewController { AppRoot { TabNavigation(tab) } }
        └──────────────┬──────────────────────────┘
                       ▼
          app/commonMain/AppRoot.kt   ← thème ; Koin démarré avant, au lancement (initKoin)
                       │
          features/home/.../ui/HomeScreen.kt   ← UI commune (Compose), HomeViewModel (Koin)
                       │
                Greeting(platform).greet()   (features/home/.../domain)
                       │
          Platform  ← interface (commonMain), fournie par Koin (homePlatformModule)
             ├─ AndroidPlatform (androidMain)
             └─ IOSPlatform    (iosMain)
```

**Compilation :**
- **Android** : Gradle compile `app` (et les modules dont il dépend) en bibliothèques Android, puis `androidApp` l'intègre (`implementation(projects.app)`).
- **iOS** : une étape de build Xcode lance `./gradlew :app:embedAndSignAppleFrameworkForXcode`. Elle compile `app` en binaire natif (framework statique `ComposeApp`), que Swift importe (`import ComposeApp`).
- Côté Swift, une fonction Kotlin de premier niveau déclarée dans `TabViewController.kt` est rangée dans une classe `TabViewControllerKt` (à l'étape 0 : `MainViewController.kt`, remplacé en 13c).

## Tests

| Source set | Où ça s'exécute | Commande | Usage |
|---|---|---|---|
| `commonTest` | Sur **chaque** cible : JVM et simulateur iOS | lancé par les deux commandes ci-dessous | Tester le code commun une fois pour toutes les plateformes |
| `androidHostTest` | JVM de la machine, sans émulateur (rapide) | `./gradlew :features:live:testAndroidHostTest` | Code `androidMain` |
| `iosTest` | Simulateur iOS (démarré par Gradle) | `./gradlew :features:live:iosSimulatorArm64Test` | Code `iosMain` |
| `androidDeviceTest` | Émulateur ou appareil | configuré dans `app/build.gradle.kts`, pas de dossier pour l'instant | Tests instrumentés (rarement utiles en KMP) |

- `kotlin.test` fournit les assertions multiplateformes (`assertEquals`, `assertTrue`, `@Test`). C'est l'équivalent de `Assert` dans xUnit. Sur la JVM, il s'appuie sur JUnit.
- Équivalent .NET : un projet de tests xUnit exécuté pour chaque framework cible (`net8.0-android`, `net8.0-ios`).
- Les tests générés (`assertEquals(3, 1 + 2)`) ne testent pas encore le code réel.

## À retenir

- Avec Android Gradle Plugin 9, l'application Android **doit** être dans un module séparé du code multiplateforme : d'où `androidApp` + `app`.
- `material3` est en version alpha (`1.12.0-alpha03`), choisie par l'assistant.
- Une règle `.gitignore` contenant un `/` est relative au dossier du `.gitignore` : `!src/**/build/` (version de l'assistant) ne visait que `<racine>/src/`.

## Suivi

- [x] Dépôt git initialisé sur la branche `main`, premier commit
- [x] Premier lancement Android (émulateur)
- [x] Premier lancement iOS (simulateur)
- [x] Lancer les tests (`./gradlew :features:home:testAndroidHostTest`, `./gradlew :features:home:iosSimulatorArm64Test`)

L'exercice « écrire un vrai test de `sayHello` », reporté à l'étape 9, a finalement été abandonné : l'étape 9 teste les ViewModels, le repository et l'API.
