# 12 — CI/CD et publication

> Statut : **en cours**. 12a (CI GitHub Actions) faite avant l'étape 11, pour vérifier les PR de Renovate ; la publication (signature, stores, Fastlane) reste à faire.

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

## À retenir

- Le JDK installé par la CI doit correspondre à `gradle/gradle-daemon-jvm.properties` (fournisseur **et** version), sinon Gradle télécharge un second JDK à chaque exécution.
- Sur Linux, Kotlin désactive les cibles iOS (macOS requis) et l'annonce par un avertissement : `kotlin.native.ignoreDisabledTargets=true` (`gradle.properties`) le retire ; les tâches iOS tournent dans le job macOS.
- `permissions: contents: read` : le jeton du workflow ne peut que lire le dépôt (principe du moindre privilège).
- Renovate fusionne seul (automerge) seulement si les vérifications passent : il faut rendre les deux jobs **obligatoires** dans la protection de `main` (Settings → Branches), et activer **Allow auto-merge** (Settings → General).

## Suivi

- [x] 12a : CI GitHub Actions (Linux + macOS)
- [x] Premier passage de la CI sur GitHub
- [ ] Jobs rendus obligatoires sur `main`, Allow auto-merge activé
- [ ] Publication : signature Android et iOS, Fastlane, stores
- [ ] Sentry en release : envoi des dSYM (iOS) et du mapping R8 (Android), options `release` et `environment`, secret `SENTRY_DSN` dans GitHub Actions
