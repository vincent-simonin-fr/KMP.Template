# 12 — CI/CD et publication

> Statut : **en cours**. 12a (CI GitHub Actions) faite avant l'étape 11, pour vérifier les PR de Renovate ; 12b (signature Android et R8) et 12c (Sentry en release) faits ; pas de compte Google Play ni Apple Developer pour l'instant, donc ni signature iOS ni publication sur les stores.

## Concept

- **CI** (intégration continue) : à chaque PR et à chaque push sur `main`, une machine propre récupère le dépôt et lance les mêmes vérifications qu'en local. Une PR qui casse le build ou un test est signalée avant la fusion. Équivalent d'Azure Pipelines.
- **GitHub Actions** : workflows YAML dans `.github/workflows/`. Un **job** tourne sur un **runner** (machine Linux, macOS ou Windows), en parallèle des autres jobs ; il enchaîne des **steps** (une commande, ou une action réutilisable comme `actions/checkout`).
- iOS ne se compile que sur macOS : le job iOS tourne sur un runner macOS (gratuit pour un dépôt public).

## Ce qu'on a fait

### 12a — CI GitHub Actions

| Fichier | Rôle |
|---|---|
| `.github/workflows/gradle-wrapper-validation.yml` | `gradle/actions/wrapper-validation` à chaque PR et push sur `main`. Doublon de la validation de `setup-gradle`, mais c'est la seule que Scorecard (Binary-Artifacts) reconnaît, et seulement si le workflow a réussi sur le dernier commit : workflow à part, rapide, sans filtre de chemins |
| `LICENSE` | MIT (code du template) ; police OFL et icônes Material Symbols (Apache 2.0) gardent leur licence (section « Licence » du README). Obligatoire pour le badge OpenSSF Best Practices (`floss_license`) |
| `SECURITY.md` | Politique de sécurité en anglais : seule `main` est suivie, signalement privé par GitHub (« Report a vulnerability », sans adresse e-mail), traitement au mieux ; contrôle Security-Policy de Scorecard. Réglages du dépôt associés (faits à la main dans Settings → Advanced Security) : Private vulnerability reporting, Dependabot alerts (lues par Renovate, `enableVulnerabilityAlertsWithLabel`), Automatic dependency submission (graphe Gradle) ; Dependabot security / version updates désactivés (doublons de Renovate), CodeQL default setup désactivé (conflit avec `codeql.yml`) |
| `.github/workflows/scorecard.yml` | OpenSSF Scorecard (badge du README) : exemple officiel de `ossf/scorecard-action` v2.6.0 repris tel quel (actions figées par SHA, `permissions: {}` en haut, `id-token: write` pour publier, aucune étape `run` autorisée) ; push sur `main`, chaque dimanche, changement de règle de protection de branche ; SARIF dans Code scanning |
| `.github/workflows/codeql.yml` | Analyse de sécurité CodeQL (badge du README) : Kotlin compilé pour Android (`:androidApp:assembleDebug` sans cache de build ni démon, compilateur Kotlin dans le processus Gradle, pour que CodeQL voie chaque compilation) et workflows (`actions`) ; PR, push sur `main`, chaque lundi ; résultats dans Security → Code scanning. Swift exclu (Xcode 27 compile en Swift 6.4, CodeQL s'arrête à 6.3) ; `iosMain` (Kotlin/Native) non pris en charge |
| `.github/workflows/ci.yml` | Déclenché par chaque PR, chaque push sur `main` et à la main (`workflow_dispatch`) ; un nouveau push sur une PR annule la vérification en cours |
| Job `android` (Ubuntu) | `detekt`, `testAndroidHostTest` (tous les modules, dont `KoinGraphTest`), `:androidApp:assembleDebug`, `:androidApp:assembleRelease` (R8, APK non signé sans secret) |
| Job `android-device` (Ubuntu, ajouté en 13b) | Émulateur API 35 (`reactivecircus/android-emulator-runner@v2`, étape KVM du README) : `:androidApp:connectedDebugAndroidTest :app:connectedAndroidDeviceTest` (`connectedCheck` ne lance pas les tests appareil d'un module KMP bibliothèque) |
| Job `ios` (macOS, label `xcode-27`) | `iosSimulatorArm64Test`, `:app:linkDebugFrameworkIosSimulatorArm64`, app Xcode en Release (`xcodebuild build -configuration Release`, simulateur générique, sans signature ; audit du 5 décembre 2026) ; depuis 13c, `xcodebuild test` (app Xcode + tests `iosAppUITests`) sur un iPhone de format standard, sans signature, résultats `.xcresult` en artefact en cas d'échec ; cache `~/.konan` (compilateur Kotlin/Native) |
| Tous les jobs | JDK Azul 21 (`zulu`, comme le démon Gradle), `gradle/actions/setup-gradle` (cache Gradle, vérification du wrapper) ; rapports de test envoyés en artefact en cas d'échec |
| `renovate.json5` | Groupe « GitHub Actions » (label `ci`) pour mettre à jour les actions, figées sur un commit précis (`helpers:pinGitHubActionDigests`, audit du 5 décembre 2026) ; AndroidX et AGP cherchés seulement sur le dépôt Maven de Google (moins d'appels à Maven Central, limité) |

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

### 12c — Sentry en release

| Fichier | Rôle |
|---|---|
| `…/monitoring/Monitoring.kt` | `initializeSentry(isDebug, release)` : `release` (`com.example.kmptemplate@1.0+1`) et `environment` (`debug` ou `production`) sur chaque événement |
| `KMPTemplateApplication.kt` | `release` lu dans le paquet Android (`versionName`, `PackageInfoCompat.getLongVersionCode`) ; ces deux valeurs viennent de `iosApp/Configuration/Config.xcconfig`, source unique pour Android et iOS |
| `iOSApp.swift` | `release` lu dans `Info.plist` (`CFBundleShortVersionString`, `CFBundleVersion`) |
| `androidApp/build.gradle.kts` | Plugin `io.sentry.android.gradle` 6.28.0 : envoi du mapping R8 à chaque build release ; installation du SDK et instrumentation désactivées (SDK fourni par le plugin KMP) ; envoi seulement si un jeton existe |
| `project.pbxproj` | Phase « Upload dSYM to Sentry » (CLI `sentry`, `debug-files upload --type dsym`) ; Debug en « DWARF with dSYM File » |

Décisions : jeton, organisation et projet dans `sentry.properties` (local) ou `SENTRY_AUTH_TOKEN`, `SENTRY_ORG`, `SENTRY_PROJECT` (CI), jamais écrits dans le code (audit du 5 décembre 2026 : une copie du modèle enverrait sinon dans l'organisation d'origine) ; plugin Android pour le mapping seulement, sans code source envoyé ; environnements `debug` / `production` ; dSYM envoyés en Debug et en Release. Sans CLI, sans jeton, sans organisation ou sans projet, rien n'est envoyé et le build passe (avertissement dans Xcode).

Jeton (une fois) : sur sentry.io, *Settings → Developer Settings → Organization Tokens → Create New Token*, puis `sentry.properties` à la racine :

```properties
auth.token=sntrys_…
defaults.org=yuno-it
defaults.project=kmp-template
```

### 12d — Logo, icônes et fiches des stores

Conception : [`docs/specs/2026-12-05-logo-stores-design.md`](../specs/2026-12-05-logo-stores-design.md).

| Fichier | Rôle |
|---|---|
| `branding/logo.svg` | Source unique : carré `#0a0a0a`, anneau `#E0218A` (`Brand.seedColor`), calqué sur SAAS.Template. La ligne `id="background"` est le fond, le reste la marque |
| `branding/generate.sh` | ImageMagick 7 : icône iOS claire (opaque), sombre (transparente) et teintée (niveaux de gris), image de l'écran de lancement ; Android adaptative (couleur de fond + premier plan PNG 108 dp, aussi utilisé comme calque monochrome) et classiques 48 dp (API 24-25, carrée et ronde) ; Play : icône 512, bannière 1024 × 500 |
| `branding/screenshots.sh` | Captures thème clair, barre d'état figée : Android par `adb` (éléments trouvés dans l'arbre d'accessibilité par `uiautomator dump`) sur l'AVD `Pixel_9_Pro` ; iOS par le test `testStoreScreenshots` (sauté sans `STORE_SCREENSHOTS=1`, donc en CI), pièces jointes extraites par `xcresulttool` |
| `fastlane/metadata/android/fr-FR/` | Fiche Play au format `supply` : `title`, `short_description`, `full_description`, `images/` |
| `fastlane/metadata/fr-FR/`, `fastlane/screenshots/fr-FR/` | Fiche App Store au format `deliver` : `name`, `subtitle`, `keywords`, `description`, `privacy_url` (vide) ; captures |
| `StoreAssetsTest` (`app/src/androidHostTest`) | Tailles, absence de transparence, nombre de captures (si présentes) et longueurs des textes exigés par les stores |

Changer de logo : remplacer `logo.svg` (garder la ligne `id="background"`), lancer `branding/generate.sh`, puis `./gradlew :app:testAndroidHostTest`. Changer les écrans : `branding/screenshots.sh [android|ios]`. Les icônes et images produites sont commitées ; les captures ne le sont pas (régénérables, seul leur dossier est gardé par un `.gitkeep`), donc la CI ne vérifie que les icônes. La CI ne régénère rien (il faudrait ImageMagick sur les runners, et son rendu SVG change d'une version à l'autre).

### 12e — Splash animé (Lottie)

Conception : [`docs/specs/2026-12-05-splash-design.md`](../specs/2026-12-05-splash-design.md). Au lancement à froid, 1,2 s : l'anneau pulse, deux ondes en partent, « KMPTemplate » sort du flou, puis l'anneau grossit et s'efface sur les onglets.

| Fichier | Rôle |
|---|---|
| `app/src/commonMain/composeResources/files/splash.json` | Animation Lottie (60 i/s, 72 images, 800 × 800) : calques `anneau`, `onde 1`, `onde 2`, `halo` (dégradé radial) |
| `splash/SplashOverlay.kt` (`app`, commun) | Joue le JSON avec **Compottie 2.4.0** (`rememberLottieComposition`, `rememberLottiePainter` piloté par un `Animatable`), pose le fond noir et le nom (`app_name`), bloque les touches ; `onReady` à la première image, `onFinish` à la fin ; sauté si les animations sont réduites ; JSON illisible → `captureError` et passage direct à l'app |
| `MainActivity.kt` | Splash au premier `onCreate` du processus seulement ; garde l'écran système (`OnPreDrawListener`) jusqu'à `onReady` ; Android 12+ : `splashScreen.setOnExitAnimationListener { it.remove() }` pour une sortie sans fondu |
| `androidApp/…/values/themes.xml` | `Theme.KMPTemplate` : `windowBackground` = noir du logo (fond de l'écran système Android 12+ et de la fenêtre en dessous) |
| `splash/SplashViewController.kt` (`app`, `iosMain`) + `iOSApp.swift` | Vue Compose transparente (`opaque = false`) posée par SwiftUI au-dessus d'`AppTabView`, retirée à `onFinish` |
| `LaunchBackground.colorset`, `LaunchLogo.imageset` + `Info.plist` | Écran de lancement iOS : noir du logo (`UIColorName`) et anneau centré sur tout l'écran (`UIImageName`, `UIImageRespectsSafeAreaInsets` = `false`), à la taille et à la place de l'anneau animé ; écrits par `branding/generate.sh` |
| Tests | `SplashTimelineTest` (commun), `SplashAnimationTest` et `SplashOverlayUiTest` (iOS) ; `LaunchScreenColorTest` compare le fond iOS au fond du logo ; XCUITest et `screenshots.sh` attendent la fin du splash |

Montée liée : Compottie 2.4.0 exige **Compose Multiplatform 1.13.0**, qui exige **compileSdk 37.1** (bloc `compileSdk { version = release(37) { minorApiLevel = 1 } }`, doc du plugin Android KMP). Le JSON a été écrit à la main (script Python jetable, non gardé).

## À retenir

- Le JDK installé par la CI doit correspondre à `gradle/gradle-daemon-jvm.properties` (fournisseur **et** version), sinon Gradle télécharge un second JDK à chaque exécution.
- Sur Linux, Kotlin désactive les cibles iOS (macOS requis) et l'annonce par un avertissement : `kotlin.native.ignoreDisabledTargets=true` (`gradle.properties`) le retire ; les tâches iOS tournent dans le job macOS.
- Le runner `macos-latest` compile avec son Xcode par défaut (26.6 en décembre 2026) : les API du SDK iOS 27 (`prominentTabIdentifier`, `UITab.selectedImage`) n'y existent pas, et le job échouait (`no member`). Xcode 27 est sur une image à part, choisie par le label `xcode-27` (runner-images, issue 15397). Garder le même Xcode majeur que le poste. Le simulateur est démarré avant les tests (`xcrun simctl bootstatus "$UDID" -b`, qui démarre puis attend la fin du démarrage) : sur un runner, un simulateur froid démarré par `xcodebuild` faisait échouer le lanceur XCUITest (« Timed out waiting for AX loaded notification »).
- **Keystore** : équivalent du certificat de signature de code. Google Play refuse une mise à jour signée par une autre clé : perdre la clé (ou son mot de passe), c'est ne plus pouvoir mettre l'app à jour.
- **AAB** (Android App Bundle) : format envoyé à Google Play, qui en tire un APK par appareil ; l'**APK** s'installe directement (`adb install`).
- « Unable to strip … » : Android Gradle retire les symboles des bibliothèques natives (`.so`) avec le NDK de sa version par défaut (28.2.13676358) ; s'il manque, il les met telles quelles dans l'APK. Installé avec `sdkmanager "ndk;28.2.13676358"` (APK release 10,6 → 10,0 Mo, surtout grâce à SQLite).
- **R8** renomme les classes et retire le code inutilisé (APK release 10,6 Mo contre 27 Mo en debug) ; les piles d'appels deviennent illisibles sans `mapping.txt`, d'où son envoi à Sentry.
- `release` relie une erreur à une version : Sentry indique dans quelle version elle est apparue, et associe le bon mapping ou les bons dSYM.
- Le mapping R8 est rattaché au build par un identifiant (`assets/sentry-debug-meta.properties` dans l'APK) ; les dSYM, par l'UUID de chaque binaire (`dwarfdump --uuid`). Un mapping ou un dSYM d'un autre build ne sert à rien.
- Le code Kotlin d'iOS est lié dans l'app (framework statique) : ses symboles sont dans le dSYM de l'app (`KMPTemplate.debug.dylib` en Debug).
- Icône adaptative Android : calque de 108 dp dont seuls les 66 dp centraux sont sûrs (le masque du fabricant rogne le reste) ; la marque doit mesurer entre 48 et 66 dp. Le calque `monochrome` (icônes thématiques, Android 13+) n'utilise que la transparence, d'où le premier plan réutilisé.
- iOS et Google Play arrondissent eux-mêmes les coins : les icônes envoyées sont carrées. L'icône App Store ne doit pas être transparente ; la variante sombre doit l'être (le système pose son fond) et la teintée être en niveaux de gris.
- App Store Connect n'exige plus qu'un jeu de captures iPhone : « Dynamic Island (medium display) » (iPhone 17, 1206 × 2622) ; les autres tailles en sont déduites. Les deux stores refusent le canal alpha dans les captures.
- L'écran de lancement système (Android 12+, iOS) n'est pas désactivable : le splash animé s'enchaîne dessus. Sur Android 12+, une icône adaptative sans fond d'icône y est dessinée sur 288 dp pour son calque de 108 dp (anneau de 50 dp → 133 dp, mesuré sur émulateur) ; l'animation reprend cette taille. Sans `setOnExitAnimationListener`, l'écran système sort en fondu et laisse voir du noir.
- iOS garde l'écran de lancement en cache (instantané dans `Library/SplashBoard`), même après une désinstallation : pour voir un changement sur le simulateur, désinstaller puis redémarrer le simulateur.
- Cet instantané lit les valeurs brutes de l'image comme du Display P3, quel que soit son profil (simulateur iOS 27) : un PNG sRGB y sortait plus saturé (243,0,138 au lieu de 224,33,138), et une variante `display-P3` du catalogue n'y change rien (`actool` la recompile en sRGB). `generate.sh` écrit donc les valeurs P3 de la couleur sans profil (raccourci signalé dans le script).
- `LottieComposition.parse` a besoin du moteur graphique de Compose : le test qui lit la durée du JSON tourne sur iOS dans `runComposeUiTest` (un test JVM sur hôte échoue sur `setAntiAlias not mocked`).
- `ComposeUIViewController(configure = { opaque = false })` est expérimental en Compose 1.13 (`@OptIn(ExperimentalComposeUiApi::class)`).
- ImageMagick écrit la date dans chaque PNG : `-define png:exclude-chunks=date,time` (dans `generate.sh`) rend la génération reproductible, sinon chaque exécution modifie tous les fichiers.
- `TEST_RUNNER_<NOM>` dans l'environnement de `xcodebuild` arrive dans le test sous le nom `<NOM>` : c'est ainsi qu'un test se déclenche seulement depuis un script.
- `permissions: contents: read` : le jeton du workflow ne peut que lire le dépôt (principe du moindre privilège).
- Renovate fusionne seul (automerge) seulement si les vérifications passent : il faut rendre les deux jobs **obligatoires** dans la protection de `main` (Settings → Branches), et activer **Allow auto-merge** (Settings → General).

## Suivi

- [x] 12a : CI GitHub Actions (Linux + macOS)
- [x] Premier passage de la CI sur GitHub
- [ ] Jobs rendus obligatoires sur `main`, Allow auto-merge activé
- [x] 12b : configuration de la signature Android, R8, AAB + APK
- [x] Release R8 vérifiée sur l'émulateur (copie signée avec la clé de debug) : Direct, favori, Bibliothèque, thème
- [x] Clé de release créée, release signée (APK et AAB vérifiés par `apksigner` / `jarsigner`) et lancée sur l'émulateur
- [ ] Plus tard (comptes requis) : signature iOS (identifiant d'équipe dans `iosApp/Configuration/Local.xcconfig`, ignoré par Git), Fastlane, Google Play et TestFlight
- [x] 12c : `release` et `environment`, envoi du mapping R8 (Android) et des dSYM (iOS) configurés
- [x] Jeton Sentry créé ; release Android signée : erreur `KMP-TEMPLATE-5` avec `release` et `environment = production`, pile d'appels lisible malgré R8 (`SettingsViewModel.kt:25`)
- [x] dSYM iOS envoyés par la phase Xcode (6 fichiers)
- [x] Erreur iOS lisible (`KMP-TEMPLATE-6` : `SettingsViewModel$sendTestError$1.invoke` au lieu d'adresses `0x…`)
- [x] 12d : logo, icônes Android et iOS, images et textes des fiches, captures (`branding/`, `fastlane/`)
- [x] 12e : splash animé (Lottie, Compottie) ; vérifié sur émulateur Pixel 9 Pro (raccord sans flash, même taille d'anneau) et simulateur iPhone (anneau sur l'écran de lancement, même couleur, taille et place que l'anneau animé)
- [ ] Politique de confidentialité (URL) et URL de support, à la création des comptes
- [ ] Secrets `SENTRY_DSN` et `SENTRY_AUTH_TOKEN`, variables `SENTRY_ORG` et `SENTRY_PROJECT` dans GitHub Actions, quand la CI construira des releases
