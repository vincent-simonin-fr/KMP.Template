# 00 — Environnement et projet vide

> Statut : **en cours**. Projet généré et intégré au dépôt ; premier lancement Android + iOS à faire.

## Concept

Un projet KMP est un build **Gradle** à plusieurs modules :

- **`shared`** : une bibliothèque Kotlin Multiplatform. Le même code est compilé en bytecode JVM pour Android et en binaire natif (framework `Shared`) pour iOS.
- **`androidApp`** : l'application Android, qui dépend de `shared`.
- **`iosApp`** : un projet Xcode classique, qui importe le framework `Shared`.

Équivalent .NET : une solution avec une bibliothèque multi-cible (`net8.0-android;net8.0-ios`) et un projet de démarrage par plateforme.

Les **source sets** (`commonMain`, `androidMain`, `iosMain`) sont des dossiers de code compilés pour une ou plusieurs cibles. `commonMain` ne voit que du Kotlin pur et des bibliothèques multiplateformes ; `androidMain` et `iosMain` voient en plus les API de leur plateforme.

## Ce qu'on a fait

1. Vérifié l'environnement : Android Studio, SDK Android, émulateur, Xcode 27.2, JDK 17.
2. Généré le projet avec l'assistant Kotlin Multiplatform d'Android Studio :
   - nom `AppMobileTemplate`, package `com.example.appmobiletemplate` ;
   - cibles Android + iOS, UI partagée (Compose Multiplatform), tests inclus ;
   - pas de Desktop, Web ni Server (le backend sera en ASP.NET Core, étape 14).
3. Copié le projet à la racine du dépôt (sauf son README, son `.gitignore`, `.idea/` et les caches).
4. Aligné le bundle id iOS sur l'`applicationId` Android : `com.example.appmobiletemplate` (`iosApp/Configuration/Config.xcconfig`). L'assistant proposait `com.example.appmobiletemplate.AppMobileTemplate$(TEAM_ID)`.
5. Fusionné le `.gitignore` généré dans le nôtre (règles Xcode, exception `!**/src/**/build/`).

## Fichiers clés

| Fichier | Rôle | Équivalent .NET |
|---|---|---|
| `settings.gradle.kts` | Nom du projet, dépôts, liste des modules | `.sln` |
| `build.gradle.kts` (racine) | Déclare les plugins une fois (`apply false`) | `Directory.Build.props` |
| `gradle/libs.versions.toml` | Version catalog : versions et dépendances centralisées | `Directory.Packages.props` |
| `gradle.properties` | Réglages Gradle (mémoire, cache, configuration cache) | — |
| `gradlew`, `gradle/wrapper/` | Lance la bonne version de Gradle (9.5.1) | `global.json` |
| `gradle/gradle-daemon-jvm.properties` | JDK du démon Gradle (21, téléchargé automatiquement) | — |
| `shared/build.gradle.kts` | Cibles (`iosArm64`, `iosSimulatorArm64`, `android`), dépendances par source set | `.csproj` multi-cible |
| `androidApp/build.gradle.kts` | `applicationId`, versions SDK, signature, build types | `.csproj` de l'app |
| `iosApp/Configuration/Config.xcconfig` | Nom, bundle id, équipe Apple, versions | — |

## À retenir

- Avec Android Gradle Plugin 9, l'application Android **doit** être dans un module séparé du code multiplateforme : d'où `androidApp` + `shared`.
- `material3` est en version alpha (`1.12.0-alpha03`), choisie par l'assistant.
- Une règle `.gitignore` contenant un `/` est relative au dossier du `.gitignore` : `!src/**/build/` (version de l'assistant) ne visait que `<racine>/src/`.

## Reste à faire

- [ ] Premier lancement Android (émulateur)
- [ ] Premier lancement iOS (simulateur)
- [ ] Lancer les tests (`./gradlew :shared:testAndroidHostTest`, `./gradlew :shared:iosSimulatorArm64Test`)
