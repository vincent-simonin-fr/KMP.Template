# Qualité : versions compatibles et défauts connus

Ce document recense les versions de système sur lesquelles l'app a été vérifiée, et les défauts connus que l'on a choisi de garder. À mettre à jour à chaque vérification sur une nouvelle version et à chaque défaut accepté.

## Versions supportées

| Plateforme | Minimum déclaré | Cible | Où c'est réglé |
|---|---|---|---|
| Android | API 24 (`android-minSdk`) | API 37 (`android-targetSdk`, `compileSdk` 37.1) | `gradle/libs.versions.toml` |
| iOS | 26.0 (`IPHONEOS_DEPLOYMENT_TARGET`) | dernière version d'Xcode (27) | `iosApp/iosApp.xcodeproj` |

## Versions vérifiées

| Plateforme | Version | Appareil | Résultat |
|---|---|---|---|
| Android | API 28 | AVD `Api28_Test` | OK, avec une limite de la barre de navigation (voir plus bas) |
| Android | API 35 | émulateur de la CI (job `android-device`) | OK, tests instrumentés |
| Android | — | AVD `Pixel_9_Pro` | OK, vérifié à l'écran (étape 13) |
| iOS | 27.2 | simulateurs iPhone 17 et iPhone 12 Pro | OK |
| iOS | 26.5 | simulateur iPhone 12 Pro | défaut connu n° 1 |
| iOS | 26.5.2 | iPhone 12 Pro réel | défaut connu n° 1 |
| iOS | 26.0 à 26.4 | — | **non vérifié** |

Minimum iOS relevé de 18.2 à 26.0 (audit du 5 décembre 2026) : avant iOS 26, le champ de l'onglet Recherche
n'entre pas dans la barre d'onglets et resterait caché avec la barre du haut ; la conception (barre Liquid
Glass, recherche dans la barre) suppose iOS 26.

## Défauts connus

### 1. iOS 26 : icônes de la barre d'onglets absentes au retour de Recherche

- **Versions touchées :** iOS 26 (vérifié en 26.5 et 26.5.2). Absent d'iOS 27.2.
- **Symptôme :** l'onglet Recherche est ouvert, puis on touche un autre onglet (Accueil, Musique, Directs, Bibliothèque). Dans environ 2 à 5 retours sur 8, la loupe et parfois l'icône de l'onglet choisi restent invisibles, jusqu'au changement d'onglet suivant. Les boutons restent utilisables.
- **Cause :** un défaut d'affichage d'iOS 26, déclenché par un écran Compose (`ComposeUIViewController`, même vide) dans un onglet d'un `UITabBarController` qui a un `UISearchTab`. Notre code n'est pas en cause : dans un retour raté, l'arbre des vues, l'opacité des calques et les portails Liquid Glass sont identiques à ceux d'un retour correct. Un écran UIKit vide ou une simple surface Metal ne déclenchent rien.
- **Parades essayées sans effet :** fermer la recherche avant de changer d'onglet ; `parallelRendering = false` ; écrire `overrideUserInterfaceStyle` seulement s'il change ; réaffecter les images des onglets ; laisser la barre du haut toujours visible ; retirer `selectedImage`.
- **Décision :** gardé tel quel, car c'est un défaut visuel, temporaire et corrigé par iOS 27. Options étudiées : [Écrans iOS natifs ou Compose](specs/2026-12-05-ios-native-ui-study.md).
- **Reproduire :** créer un simulateur sous iOS 26 (`xcodebuild -downloadPlatform iOS -buildVersion 26.5`, puis `xcrun simctl create`), ouvrir Recherche, toucher un autre onglet, recommencer plusieurs fois. Un test XCUITest ne le détecte pas, car les icônes restent présentes pour l'accessibilité : il faut une capture d'écran et un contrôle à l'œil.

### 2. Android avant l'API 29 : icônes de la barre de navigation figées

Avant l'API 29, `enableEdgeToEdge` peint la barre de navigation (3 boutons) une seule fois, d'après le thème du téléphone. Changer le thème de l'app ne recolore pas ses icônes. Détail : [13 — Base UI](development/13-base-ui.md).

### 3. Splash : petits défauts visuels

- **Android :** les icônes de la barre d'état restent sombres pendant le splash animé.
- **iOS :** léger creux de luminosité (environ 20 ms) pendant le fondu enchaîné entre l'écran de lancement et le splash.

### 4. iOS : écran de lancement long sur le simulateur

Environ 1,55 s avant `main` sur le simulateur, dû au chargement de PhotosUI, lié par Sentry Cocoa (User Feedback). Sentry est gardé complet. **Non mesuré sur un vrai iPhone.**

### 5. Alertes Dependabot sur les outils de build

Alertes ouvertes (décembre 2026) sur des bibliothèques du classpath Gradle, rien dans l'APK ni dans le framework iOS : Bouncy Castle, Guava, jose4j, jdom2 et commons-lang3 tirés par AGP 9.5.3 (dernière version stable) ; Kotlin Gradle plugin 2.3.21 tiré par `kotlin-dsl` de Gradle 9.6 (compile `build-logic`) ; OpenTelemetry tiré par le plugin Kotlin 2.4.21 (`swift-export-embeddable`). Risque faible : il faudrait une entrée piégée fournie au build (certificat, XML, cache partagé). Gardées ouvertes, sans forcer de versions : elles se fermeront avec les montées d'AGP, de Kotlin et de Gradle proposées par Renovate. L'alerte httpclient 4.5.6 a été fermée comme fausse (4.5.14 résolu).
