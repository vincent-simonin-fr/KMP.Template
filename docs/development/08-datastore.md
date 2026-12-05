# 08 — DataStore

> Statut : **terminé**. Écran Réglages (ouvert depuis Accueil) : thème Système / Clair / Sombre, appliqué à toute l'app et conservé au redémarrage. Vérifié sur Android.

## Concept

- **DataStore** : stockage de petites données (réglages) dans un fichier, lu et écrit de façon asynchrone. Remplace `SharedPreferences` (Android) et `NSUserDefaults` (iOS).
- Deux variantes : **Preferences** (clé → valeur, seule variante documentée en KMP) et **typée** (un objet entier, sérialisé par un `Serializer` qu'on écrit). Choix : **typée**, avec JSON via kotlinx.serialization.
- `dataStore.data` est un `Flow` : tout ce qui l'observe se met à jour à chaque écriture. `updateData { it.copy(…) }` lit et écrit de façon atomique.
- Room pour des listes requêtables, DataStore pour quelques réglages.

| DataStore | Équivalent .NET |
|---|---|
| `DataStore<AppSettings>` | `IOptionsMonitor<AppSettings>` adossé à un fichier JSON, mais modifiable par l'app |
| `OkioSerializer` | `JsonSerializer` personnalisé pour lire / écrire le fichier |
| `updateData { it.copy(…) }` | Lecture-modification-écriture atomique (`with`-expression d'un `record`) |

```
SettingsScreen ─▶ SettingsViewModel ─▶ SettingsRepository (core/domain)
App (thème)    ─────────────────────▶        ▲
                                     SettingsRepositoryImpl (core/infrastructure/repository)
                                             │
                                     DataStore<AppSettings> (core/infrastructure/datastore) ─▶ settings.json
```

## Ce qu'on a fait

| Fichier | Rôle |
|---|---|
| `gradle/libs.versions.toml` | `datastore = "1.3.0"` : `datastore-core`, `datastore-core-okio` ; `kotlinx-serialization-json` |
| `core/infrastructure/datastore/build.gradle.kts` | Plugin serialization, `core/domain`, DataStore (`core` en `api`), Okio, JSON, Koin |
| `…/datastore/AppSettings.kt` | `@Serializable data class AppSettings(themeMode: ThemeMode = SYSTEM)` : l'enum du domaine, sérialisé par son nom |
| `…/datastore/AppSettingsSerializer.kt` | `settingsJson` (`ignoreUnknownKeys`, `coerceInputValues`) + `OkioSerializer` : JSON ↔ fichier ; JSON illisible → `CorruptionException` |
| `core/infrastructure/datastore/src/commonTest/…/AppSettingsJsonTest.kt` | Valeur d'enum inconnue → `SYSTEM` ; champ inconnu ignoré (Android et iOS) |
| `core/infrastructure/datastore/src/commonTest/…/CorruptSettingsFileTest.kt` | Fichier illisible → réglages par défaut, sans exception (Android et iOS) |
| `…/datastore/DataStoreModule.kt` (+ `.android.kt`, `.ios.kt`) | `DataStoreFactory.create(OkioStorage(…))` en `single` ; fichier `settings.json` dans `filesDir` (Android) ou `NSApplicationSupportDirectory` (iOS) |
| `core/domain/…/ThemeMode.kt`, `SettingsRepository.kt` | `enum ThemeMode { SYSTEM, LIGHT, DARK }` ; `val themeMode: Flow<ThemeMode>`, `setThemeMode(mode)` |
| `core/infrastructure/repository/…/SettingsRepositoryImpl.kt` | Expose `dataStore.data.map { it.themeMode }` ; `updateData { it.copy(themeMode = mode) }` ; `single` dans `repositoryModule` |
| `core/ui/…/ic_settings.xml`, `ic_arrow_back.xml` | Icônes Réglages et Retour |
| `features/settings` (nouveau module) | `SettingsRoute`, `SettingsState`, `SettingsViewModel`, `SettingsScreen(onBack)` / `SettingsContent` (`TopAppBar`, boutons radio), `settingsModule` |
| `features/home/…/HomeScreen.kt` | `HomeScreen(onOpenSettings)` : icône Réglages en haut à droite |
| `app/…/App.kt` | `dataStoreModule`, `settingsModule` ; lit `themeMode` et choisit `darkColorScheme()` / `lightColorScheme()` |
| `app/…/AppNavigation.kt` | `SettingsRoute` enregistrée ; Accueil empile `SettingsRoute` sur sa pile, Retour la dépile |

Décisions : DataStore typé (hors doc officielle KMP, qui ne documente que Preferences) ; thème Système / Clair / Sombre ; écran Réglages dans une nouvelle feature, ouvert depuis Accueil ; réglages dans `core` (lus par `app`, modifiés par `features/settings`) ; thème stocké avec l'enum `ThemeMode` du domaine, sans duplication ni chaîne (voir « À retenir »).

Vérifié sur Android : choix « Sombre » appliqué immédiatement à toute l'app, conservé après redémarrage ; la flèche Retour ramène à Accueil.

## À retenir

- Une seule instance de DataStore par fichier (d'où le `single` Koin) : deux instances actives sur le même fichier lèvent une exception.
- Chaque champ d'`AppSettings` a une valeur par défaut : un fichier absent ou écrit par une version plus ancienne se lit quand même.
- Un seul enum, `ThemeMode` (domaine), utilisé tel quel dans `AppSettings` : pas de chaîne, pas de duplication. Un enum se sérialise sans `@Serializable` (par son nom) : le domaine reste sans dépendance technique ; `datastore` dépend de `domain`, comme `database`.
- Contrepartie : renommer une valeur de `ThemeMode` change le format stocké. Pour figer le nom stocké, `@SerialName("SYSTEM")` sur la valeur (ajoute la dépendance serialization au domaine).
- `coerceInputValues = true` : une valeur d'enum inconnue (renommée dans une future version) prend la valeur par défaut du champ au lieu de rendre le fichier illisible. Testé dans `AppSettingsJsonTest`.
- `corruptionHandler = ReplaceFileCorruptionHandler { AppSettings() }` (dans `createSettingsDataStore`) : un fichier illisible est remplacé par les réglages par défaut. Sans lui, la `CorruptionException` du sérialiseur n'était rattrapée par personne et l'app plantait à chaque lancement (trouvé à l'audit, reproduit par `CorruptSettingsFileTest`). Équivalent .NET : un `try/catch` autour de la lecture d'`appsettings` qui retombe sur les valeurs par défaut.
- `DataStore<AppSettings>.settings` (même fichier) : une erreur de **lecture** (`okio.IOException` : disque, droits) donne aussi les réglages par défaut ; toute autre erreur remonte. Le dépôt lit `dataStore.settings`, jamais `data` directement (audit du 5 décembre 2026, `UnreadableSettingsTest`). `okio.IOException` et non `kotlinx.io.IOException` : sur iOS ce sont deux classes distinctes, et c'est celle d'Okio que lève `OkioStorage`.
- Pas de `reduce` après `setThemeMode` : DataStore réémet, l'écran Réglages et le thème de `App` suivent.
- Navigation dans un onglet : l'écran expose un callback (`onOpenSettings`), `app` empile la route sur la bonne pile.

## Limites connues

- Au lancement, le contenu suit le thème du téléphone le temps de lire le fichier : possible flash clair → sombre (commentaire `shortcut:` dans `AppRoot.kt` depuis 13c).
- ~~En thème sombre forcé alors que le téléphone est en clair, les icônes de la barre d'état Android restent sombres.~~ Corrigé en 13b (`SystemBarsStyle`).

## Suivi

- [x] DataStore typé dans `core/infrastructure/datastore`, `SettingsRepository`
- [x] Écran Réglages, thème appliqué dans `App`
- [x] Commit
