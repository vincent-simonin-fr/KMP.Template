# 12 — CI/CD et publication

> Statut : **en cours**. 12a (CI GitHub Actions) faite avant l'étape 11, pour vérifier les PR de Renovate ; 12b (signature Android et R8) configurée, en attente de la clé ; pas de compte Google Play ni Apple Developer pour l'instant, donc ni signature iOS ni publication sur les stores.

## Concept

- **CI** (intégration continue) : à chaque PR et à chaque push sur `main`, une machine propre récupère le dépôt et lance les mêmes vérifications qu'en local. Une PR qui casse le build ou un test est signalée avant la fusion. Équivalent d'Azure Pipelines.
- **GitHub Actions** : workflows YAML dans `.github/workflows/`. Un **job** tourne sur un **runner** (machine Linux, macOS ou Windows), en parallèle des autres jobs ; il enchaîne des **steps** (une commande, ou une action réutilisable comme `actions/checkout`).
- iOS ne se compile que sur macOS : le job iOS tourne sur un runner macOS (gratuit pour un dépôt public).

## Ce qu'on a fait

### 12a — CI GitHub Actions

| Fichier | Rôle |
|---|---|
| `.github/workflows/ci.yml` | Déclenché par chaque PR, chaque push sur `main` et à la main (`workflow_dispatch`) ; un nouveau push sur une PR annule la vérification en cours |
| Job `android` (Ubuntu) | `detekt`, `testAndroidHostTest` (tous les modules, dont `KoinGraphTest`), `:androidApp:assembleDebug` |
| Job `ios` (macOS) | `iosSimulatorArm64Test`, `:app:linkDebugFrameworkIosSimulatorArm64` ; cache `~/.konan` (compilateur Kotlin/Native) |
| Les deux jobs | JDK Azul 21 (`zulu`, comme le démon Gradle), `gradle/actions/setup-gradle` (cache Gradle, vérification du wrapper) ; rapports de test envoyés en artefact en cas d'échec |
| `renovate.json5` | Groupe « GitHub Actions » (label `ci`) pour mettre à jour les actions ; AndroidX et AGP cherchés seulement sur le dépôt Maven de Google (moins d'appels à Maven Central, limité) |

Décisions : GitHub Actions ; un job Linux et un job macOS ; règle Renovate du dépôt Google.

### 12b — Signature Android et R8

| Fichier | Rôle |
|---|---|
| `androidApp/build.gradle.kts` | `signingConfigs.release` lu depuis `keystore.properties` (racine, ignoré par Git) ou, en CI, depuis `ANDROID_KEYSTORE_FILE`, `ANDROID_KEYSTORE_PASSWORD`, `ANDROID_KEY_ALIAS`, `ANDROID_KEY_PASSWORD` ; sans ces valeurs, la release est produite sans signature au lieu d'échouer |
| idem, `buildTypes.release` | R8 : `isMinifyEnabled = true`, `isShrinkResources = true` |
| `androidApp/proguard-rules.pro` | Numéros de ligne gardés (`-keepattributes SourceFile,LineNumberTable`), nom de fichier remplacé par `SourceFile` |

Décisions : clé hors du dépôt (`~/.android/keystores/kmptemplate-release.jks`, alias `kmptemplate`) ; `keystore.properties` en local, variables d'environnement en CI ; R8 avec réduction des ressources ; AAB (Google Play) et APK (installation directe).

Créer la clé (une fois, à sauvegarder avec son mot de passe) :

```bash
mkdir -p ~/.android/keystores
keytool -genkeypair -v -keystore ~/.android/keystores/kmptemplate-release.jks \
  -alias kmptemplate -keyalg RSA -keysize 4096 -validity 10000
```

`keystore.properties` (à la racine) :

```properties
storeFile=~/.android/keystores/kmptemplate-release.jks
storePassword=…
keyAlias=kmptemplate
keyPassword=…
```

Construire : `./gradlew :androidApp:bundleRelease :androidApp:assembleRelease` → `androidApp/build/outputs/bundle/release/` (AAB), `…/apk/release/` (APK), `…/mapping/release/mapping.txt` (mapping R8).

## À retenir

- Le JDK installé par la CI doit correspondre à `gradle/gradle-daemon-jvm.properties` (fournisseur **et** version), sinon Gradle télécharge un second JDK à chaque exécution.
- Sur Linux, Kotlin désactive les cibles iOS (macOS requis) et l'annonce par un avertissement : `kotlin.native.ignoreDisabledTargets=true` (`gradle.properties`) le retire ; les tâches iOS tournent dans le job macOS.
- **Keystore** : équivalent du certificat de signature de code. Google Play refuse une mise à jour signée par une autre clé : perdre la clé (ou son mot de passe), c'est ne plus pouvoir mettre l'app à jour.
- **AAB** (Android App Bundle) : format envoyé à Google Play, qui en tire un APK par appareil ; l'**APK** s'installe directement (`adb install`).
- **R8** renomme les classes et retire le code inutilisé (APK release 10,6 Mo contre 27 Mo en debug) ; les piles d'appels deviennent illisibles sans `mapping.txt`, d'où son envoi à Sentry.
- `permissions: contents: read` : le jeton du workflow ne peut que lire le dépôt (principe du moindre privilège).
- Renovate fusionne seul (automerge) seulement si les vérifications passent : il faut rendre les deux jobs **obligatoires** dans la protection de `main` (Settings → Branches), et activer **Allow auto-merge** (Settings → General).

## Suivi

- [x] 12a : CI GitHub Actions (Linux + macOS)
- [x] Premier passage de la CI sur GitHub
- [ ] Jobs rendus obligatoires sur `main`, Allow auto-merge activé
- [x] 12b : configuration de la signature Android, R8, AAB + APK
- [x] Release R8 vérifiée sur l'émulateur (copie signée avec la clé de debug) : Direct, favori, Bibliothèque, thème
- [ ] Clé de release créée par le développeur, release signée construite
- [ ] Plus tard (comptes requis) : signature iOS, Fastlane, Google Play et TestFlight
- [ ] Sentry en release : envoi des dSYM (iOS) et du mapping R8 (Android), options `release` et `environment`, secret `SENTRY_DSN` dans GitHub Actions
