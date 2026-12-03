# 06 — Ktor + kotlinx.serialization

> Statut : **terminé**. Direct affiche les stations (logo, nom et tags) chargées depuis Radio Browser ; vérifié sur l'émulateur Android.

## Concept

- **Ktor Client** : client HTTP multiplateforme. Le même code tourne sur Android (moteur OkHttp) et iOS (moteur Darwin, `NSURLSession`) : le moteur est simplement ajouté à `androidMain` et `iosMain`, et `HttpClient { }` prend celui qui est présent. Pas d'`expect` / `actual`.
- **kotlinx.serialization** : le JSON est converti en `@Serializable data class` (DTO) par le plugin `ContentNegotiation`.
- **Couches** : le DTO colle au JSON de l'API, le modèle (`Station`) colle aux besoins de l'app ; le repository convertit l'un en l'autre. L'UI ne voit jamais le DTO.

Équivalent .NET : `HttpClient` + `System.Text.Json` (`GetFromJsonAsync<T>`), enregistré en singleton via `IHttpClientFactory`.

```
LiveScreen ─▶ LiveViewModel ─▶ StationRepository (interface, domain)
                                     ▲
                              StationRepositoryImpl (data) ─▶ LiveApi ─▶ HttpClient (core, single)
                                     │                          │
                                  Station  ◀── toStation() ── StationDto (@Serializable)
```

## Ce qu'on a fait

### 6a — Liste des stations dans Direct

| Fichier | Rôle |
|---|---|
| `gradle/libs.versions.toml` | `ktor = "3.6.2"` : `client-core`, `okhttp`, `darwin`, `content-negotiation`, `serialization-kotlinx-json`, `logging` |
| `androidApp/src/main/AndroidManifest.xml` | Permission `INTERNET` |
| `core/infrastructure/network/build.gradle.kts` | Ktor (`client-core` en `api`), OkHttp dans `androidMain`, Darwin dans `iosMain`, Koin |
| `core/…/network/NetworkModule.kt` | `single { HttpClient { … } }` : JSON (`ignoreUnknownKeys`), `UserAgent`, logs |
| `features/live/build.gradle.kts` | Dépend de `core/infrastructure/network` |
| `features/live/…/data/StationDto.kt` | `@Serializable data class StationDto(stationuuid, name)` |
| `features/live/…/data/LiveApi.kt` | `GET /json/stations/search` (France, triées par votes, 30 max) |
| `features/live/…/domain/Station.kt`, `StationRepository.kt` | Modèle de l'app et interface du repository |
| `features/live/…/data/StationRepositoryImpl.kt` | Appelle `LiveApi` et convertit avec `toStation()` |
| `features/live/…/ui/LiveState.kt` | `sealed interface` : `Loading`, `Content(stations)`, `Error(message)` |
| `features/live/…/ui/LiveViewModel.kt` | Charge au démarrage, `load()` pour réessayer, erreurs → `Error` |
| `features/live/…/ui/LiveScreen.kt` | `LiveScreen` (Koin) + `LiveContent` : indicateur, message + « Réessayer », `LazyColumn` |
| `features/live/…/di/LiveModule.kt` | `LiveApi`, `StationRepositoryImpl` lié à `StationRepository` (`bind`), `LiveViewModel` |
| `app/…/App.kt` | `modules(networkModule, homeModule, liveModule)` |

Décisions : API Radio Browser (sans clé, REST) ; Ktor 3.6.2 avec logs ; repository en interface + implémentation ; nom seul dans la liste (les logos demanderont Coil 3).

Vérifié sur l'émulateur Android : requête `GET … 200` dans les logs, liste des 30 stations affichée.

### 6b — Les tags de bout en bout (développeur)

| Couche | Changement |
|---|---|
| `StationDto` (data) | `val tags: String = ""` : la chaîne brute du JSON (`"news,talk"`) |
| `Station` (domain) | `val tags: List<String>` : le format utile à l'app |
| `toStation()` (data) | `tags.split(",").map { it.trim() }.filter { it.isNotEmpty() }` |
| `LiveScreen` (ui) | `supportingContent` de `ListItem` : `tags.joinToString(", ")`, ou `null` si la liste est vide |

Vérifié : tags affichés sous le nom ; aucune ligne vide pour les stations sans tags.

### 6c — Logos avec Coil 3

Coil télécharge, décode et met en cache les images ; `AsyncImage` est le composable qui l'affiche (équivalent d'un `<Image Source="https://…">` WPF, avec cache). `coil-network-ktor3` lui fait télécharger les images avec le moteur Ktor déjà présent (OkHttp / Darwin) ; il s'enregistre tout seul, sans configuration.

| Fichier | Changement |
|---|---|
| `gradle/libs.versions.toml` | `coil = "3.6.3"` : `coil-compose`, `coil-network-ktor3` |
| `features/live/build.gradle.kts` | Les deux dépendances Coil (seule feature qui affiche des images) |
| `StationDto` | `val favicon: String = ""` (nom du champ JSON) |
| `Station` | `val logoUrl: String?` : `null` si l'API n'en fournit pas |
| `toEntity()` | `logoUrl = favicon.ifBlank { null }`, `http://` remplacé par `https://` |
| `LiveScreen` | `leadingContent` de `ListItem` : `AsyncImage(model = station.logoUrl, …, Modifier.size(40.dp))` |

Décisions : Coil 3.6.3 ; dépendance dans `features/live` seulement (à remonter quand une deuxième feature affichera des images) ; `logoUrl` côté modèle, `favicon` côté DTO.

Correction (audit après l'étape 8) : Bibliothèque affiche aussi des stations ; la ligne (logo, nom, tags, cœur) est devenue `StationListItem` dans `core/ui`, qui porte désormais les deux dépendances Coil (retirées de `features/live`). Le `HttpClient` a un délai maximum de 15 s (`HttpTimeout`), identique sur Android et iOS.

Vérifié sur Android : logos affichés. Certains restent vides : pas de logo dans l'API, site qui ne sert pas le logo en HTTPS, ou format non lu.

Correction (après l'étape 11) : iOS (App Transport Security) et Android (trafic en clair bloqué depuis Android 9) refusent les URL en `http://` ; le mapper demande le même logo en `https://` plutôt que d'autoriser le HTTP dans toute l'app.

## À retenir

- Sans `<uses-permission android:name="android.permission.INTERNET" />`, toute requête échoue sur Android.
- `ignoreUnknownKeys = true` : le DTO ne déclare que les champs utilisés ; sans cette option, chaque champ JSON inconnu fait échouer la désérialisation.
- `api(libs.ktor.client.core)` dans le module réseau : les modules qui en dépendent voient les types Ktor (`HttpClient`, `get`, `body`) sans les redéclarer.
- `"".split(",")` donne `[""]` (une chaîne vide), pas une liste vide : d'où le `filter { it.isNotEmpty() }`.
- Opérations sur les collections ≈ LINQ : `map` = `Select`, `filter` = `Where`, `joinToString` = `string.Join`. `it` est le paramètre implicite d'un lambda à un argument.
- Coil ne lève pas d'erreur : si l'image ne charge pas, `AsyncImage` reste vide (on peut passer `placeholder` / `error`).
- Un paramètre Composable optionnel (`supportingContent`) accepte `null` pour ne rien afficher.
- Dans un `intent`, relancer `CancellationException` : la transformer en erreur casserait l'annulation des coroutines quand l'écran est fermé.
- `factoryOf(::Impl) { bind<Interface>() }` : Koin fournit l'implémentation quand on demande l'interface (équivalent `AddTransient<IStationRepository, StationRepository>()`).

## Suivi

- [x] 6a : `HttpClient` dans `core`, `features/live` affiche les stations
- [x] 6b (développeur) : un champ du JSON jusqu'à l'écran (DTO → modèle → UI)
- [x] 6c : logos des stations avec Coil 3
- [x] Commit
