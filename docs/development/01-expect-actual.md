# 01 — expect / actual

> Statut : **terminé**. Concept vu, exercice `model` fait et lancé sur iOS.

## Concept

Le code commun (`commonMain`) ne voit pas les API d'Android ni d'iOS. Pour en utiliser une, il **déclare** ce dont il a besoin avec `expect`, et chaque plateforme fournit l'**implémentation** avec `actual`, dans son source set (`androidMain`, `iosMain`). Le compilateur exige un `actual` pour chaque cible : s'il en manque un, le build échoue.

Équivalent .NET : une `partial class` de .NET MAUI, déclarée dans le code commun et complétée dans `Platforms/Android` et `Platforms/iOS`, mais vérifiée par le compilateur et sans `#if ANDROID`.

```kotlin
// commonMain
interface Platform { val name: String }
expect fun getPlatform(): Platform

// androidMain
class AndroidPlatform : Platform {
    override val name: String = "Android ${Build.VERSION.SDK_INT}"
}
actual fun getPlatform(): Platform = AndroidPlatform()

// iosMain
class IOSPlatform : Platform {
    override val name: String = UIDevice.currentDevice.systemName() + " " + UIDevice.currentDevice.systemVersion
}
actual fun getPlatform(): Platform = IOSPlatform()
```

> Depuis l'étape 5, `getPlatform()` est remplacé par un module Koin par plateforme (`homePlatformModule`) : voir [05 — Koin](05-koin.md). Le code ci-dessus reste l'illustration du mécanisme.

## Ce qu'on a fait

| Fichier (`features/home/src/…/domain/`) | Rôle |
|---|---|
| `commonMain/…/Platform.kt` | Interface `Platform` et `expect fun getPlatform()` |
| `androidMain/…/Platform.android.kt` | `actual` Android (`android.os.Build`) |
| `iosMain/…/Platform.ios.kt` | `actual` iOS (`platform.UIKit.UIDevice`) |
| `commonMain/…/Greeting.kt` | Code commun qui appelle `getPlatform()` sans connaître la plateforme ; affiche `name` et `model` |

Exercice du développeur : ajout de `val model: String` à `Platform`, implémenté par `Build.MODEL` (Android) et `UIDevice.currentDevice.model` (iOS).

## À retenir

- `expect` s'applique à une fonction, une propriété, un `object` ou une `class`. Les `expect class` sont encore en bêta : on préfère une **interface commune et un `expect fun` qui la fabrique**.
- Pour du code qui a des dépendances, ou qu'on veut remplacer par un fake dans les tests, on préfère une interface injectée par Koin (étape 5) à `expect` / `actual`.
- C'est le **dossier** (`androidMain`, `iosMain`) qui fixe la cible. Le suffixe du fichier (`.android.kt`) n'est qu'une convention de lisibilité.
- Deux contrats distincts : `expect` / `actual` porte sur la **signature** (`getPlatform(): Platform`), l'interface sur ses **membres**. Ajouter `model` à l'interface casse les classes (« does not implement abstract member »), pas `getPlatform()`.
- `actual` garantit qu'une valeur existe sur chaque plateforme, pas qu'elle a le même sens : `Build.MODEL` donne `sdk_gphone64_arm64` sur l'émulateur, `UIDevice.model` donne seulement `iPhone`.
- `Platform` est un contrat de service (comme `IDeviceInfo` en .NET), pas un état d'écran : il pourra alimenter l'état à l'étape 3.
- Les API Apple sont accessibles depuis Kotlin sous le package `platform.*` (par exemple `platform.UIKit.UIDevice`).

## Suivi

- [x] Exercice : ajouter `val model: String` à `Platform`, l'implémenter dans les deux `actual` (`Build.MODEL`, `UIDevice.currentDevice.model`) et l'afficher dans le message de `Greeting`
- [x] Lancer pour vérifier (iOS)
- [x] Commit
