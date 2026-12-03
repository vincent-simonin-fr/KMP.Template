# 07 — Room

> Statut : **en cours**. 7a et 7a bis faits : Direct lit la base et fonctionne hors ligne. 7b (favoris, développeur) à faire.

## Concept

- **Room** : ORM léger au-dessus de SQLite. On décrit les tables (`@Entity`), les requêtes (`@Dao` + `@Query` en SQL), et la base (`@Database`) ; le compilateur Room (**KSP**, génération de code à la compilation) écrit l'implémentation.
- **Room 3** (package `androidx.room3`) : la version pensée pour KMP. Tout est `suspend` ou `Flow`, un `SQLiteDriver` est obligatoire.
- **`BundledSQLiteDriver`** : embarque son propre SQLite, identique sur Android et iOS.
- **Source unique de vérité** : l'écran observe la base (`Flow`) ; le réseau ne fait que la remplir. Hors ligne, la dernière liste reste affichée.

| Room | Équivalent .NET (EF Core) |
|---|---|
| `@Entity data class StationEntity` | Classe d'entité (table) |
| `@Dao interface StationDao` | Requêtes, mais écrites en SQL (proche de Dapper) |
| `@Database abstract class AppDatabase` | `DbContext` |
| KSP | Source generators |
| `Flow<List<…>>` d'un DAO | Pas d'équivalent direct : une requête qui se réexécute à chaque modification de la table |
| `schemas/…/1.json` | Snapshot des migrations |

```
LiveViewModel ─▶ StationRepository ─▶ observeStations() ◀── StationDao.observeAll() (Flow, Room)
                                     refresh()  ── LiveApi (Ktor) ──▶ StationDao.replaceAll()
```

## Ce qu'on a fait

### 7a — Base Room dans `core/infrastructure/database`

| Fichier | Rôle |
|---|---|
| `gradle/libs.versions.toml` | `room3 = "3.0.3"`, `sqlite = "2.7.1"`, `ksp = "2.3.15"` ; plugins `ksp` et `androidxRoom3` |
| `build.gradle.kts` (racine) | Plugins KSP et Room déclarés `apply false` |
| `core/infrastructure/database/build.gradle.kts` | Plugins KSP + Room, `room3-runtime` (en `api`), `sqlite-bundled`, compilateur Room pour chaque cible (`kspAndroid`, `kspIosArm64`, `kspIosSimulatorArm64`), `schemaDirectory` |
| `…/database/StationEntity.kt` | Table `stations` : `id`, `name`, `tags` (une chaîne), `logoUrl`, `position` (ordre de l'API) |
| `…/database/StationDao.kt` | `observeAll(): Flow`, `deleteAll`, `insertAll`, `replaceAll` (`@Transaction`) |
| `…/database/AppDatabase.kt` | `@Database(entities = [StationEntity::class], version = 1)` + `expect object AppDatabaseConstructor` (généré par Room) |
| `…/database/DatabaseModule.kt` (+ `.android.kt`, `.ios.kt`) | Koin : `databasePlatformModule` fournit le `Builder` (fichier `app.db` dans le dossier de l'app), `databaseModule` construit la base et le DAO en `single` |
| `features/live/build.gradle.kts` | Dépend de `core/infrastructure/database` |
| `app/…/App.kt` | `modules(networkModule, databaseModule, homeModule, liveModule)` |

Décisions : Room 3.0.3 ; SQLite embarqué ; une seule base dans `core/infrastructure/database` (toutes les entités et DAO) ; configuration Room/KSP dans ce module, sans convention plugin ; cache des stations d'abord, favoris ensuite.

Vérifié : build Android et iOS ; schéma `schemas/…AppDatabase/1.json` généré.

### 7a bis — Direct lit la base

| Fichier | Changement |
|---|---|
| `domain/StationRepository.kt` | `observeStations(): Flow<List<Station>>` + `suspend fun refresh()` (développeur) |
| `data/StationRepositoryImpl.kt` | Reçoit `StationDao` ; `observeStations()` = `dao.observeAll().map { … toStation() }` ; `refresh()` = API → `toEntity(position)` → `dao.replaceAll` |
| `ui/LiveViewModel.kt` | `init { observe(); load() }` : `observe()` collecte le `Flow` (base vide → reste sur `Loading`) ; `load()` appelle `refresh()`, `Error` seulement s'il n'y a rien en cache |

`liveModule` ne change pas : `factoryOf(::StationRepositoryImpl)` demande le nouveau paramètre `StationDao` à Koin.

Vérifié sur Android : premier lancement en ligne (`RESPONSE: 200`), puis relance en mode avion : requête en échec, liste (et logos, cache disque de Coil) toujours affichée. Sans cache et sans réseau : écran d'erreur.

## À retenir

- Room 3 : imports `androidx.room3.*` (les tutos Room 2 utilisent `androidx.room.*`, le reste est très proche).
- Le compilateur Room est ajouté **par cible** (`kspAndroid`, `kspIosArm64`, …) : chaque plateforme reçoit son code généré.
- `expect object AppDatabaseConstructor` : on écrit l'`expect`, Room génère les `actual`.
- Seul l'emplacement du fichier diffère entre plateformes (`Context.getDatabasePath` / `NSDocumentDirectory`) : c'est la seule partie dans `androidMain` / `iosMain`.
- Deux `map` : celui du `Flow` transforme chaque émission, celui de la `List` chaque élément.
- Dans Orbit, un `intent` peut `collect` un `Flow` sans fin : il est annulé avec le ViewModel.
- `refresh()` n'a pas besoin de renvoyer la liste : écrire dans la table suffit, le `Flow` réémet.
- Le dossier `schemas/` se commite : il sert à vérifier et générer les migrations quand `version` augmente.

## Suivi

- [x] 7a : Room 3 en place, `AppDatabase`, `StationEntity`, `StationDao`, module Koin
- [x] 7a bis : `StationRepository` expose un `Flow` lu dans Room, `refresh()` remplit la base ; `LiveViewModel` observe ce `Flow` (interface : développeur ; implémentation et ViewModel : Claude, à sa demande)
- [x] Commit 7a
- [ ] 7b (développeur) : favoris (promotion vers `core`)
- [ ] Commit 7b
