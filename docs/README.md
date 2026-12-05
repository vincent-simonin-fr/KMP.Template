# Documentation

- [Créer une app à partir du template](nouvelle-app.md) — copie du dépôt, ouverture dans Android Studio, renommage, fichiers locaux, validation.
- [Qualité : versions et défauts connus](quality.md) — versions vérifiées par plateforme, défauts connus gardés et leur décision.

## Développement

- [Patterns](development/patterns.md) — les patterns d'architecture du projet, avec leur équivalent .NET.
- [00 — Environnement et projet vide](development/00-environnement-et-projet-vide.md) — génération du projet KMP, rôle de chaque fichier.
- [0b — Architecture modulaire et build-logic](development/00b-architecture-modulaire-et-build-logic.md) — sources étudiées, décisions d'architecture.
- [01 — expect / actual](development/01-expect-actual.md) — code propre à une plateforme appelé depuis le code commun.
- [02 — Compose Multiplatform](development/02-compose-multiplatform.md) — écran, état, recomposition.
- [03 — UDF + ViewModel + Orbit](development/03-udf-viewmodel-orbit.md) — état d'écran unique dans un ViewModel Orbit.
- [04 — Navigation 3](development/04-navigation-3.md) — pile sauvegardée, barre du bas, features vides.
- [05 — Koin](development/05-koin.md) — injection de dépendances, un module par feature.
- [06 — Ktor + kotlinx.serialization](development/06-ktor.md) — premier appel réseau, DTO, repository, état Loading / Content / Error, logos avec Coil 3.
- [07 — Room](development/07-room.md) — base locale, entité, DAO, `Flow`, source unique de vérité, favoris, AutoMigration.
- [08 — DataStore](development/08-datastore.md) — réglages typés (JSON), thème clair / sombre, écran Réglages.
- [09 — Tests](development/09-tests.md) — fakes, orbit-test, Turbine, MockEngine, vérification du graphe Koin.
- [10 — Qualité](development/10-qualite.md) — Detekt, ktlint et règles Compose ; exceptions attendues et filet des ViewModels.
- [11 — Sentry](development/11-sentry.md) — suivi des crashs sur Android et iOS, DSN par BuildKonfig.
- [12 — CI/CD et publication](development/12-ci-cd.md) — CI GitHub Actions (Linux + macOS), signature Android et R8, Sentry en release, logo et fiches des stores, splash animé.
- [13 — Base UI](development/13-base-ui.md) — thème centralisé (couleur de départ, MaterialKolor, Plus Jakarta Sans) ; Koin au lancement, navigation par piles, barre d'état ; barre d'onglets native iOS ; capsule Android à venir.

## Conceptions

- [Base UI](specs/2026-12-03-base-ui-design.md) — thème centralisé (couleur de départ, Plus Jakarta Sans), barre d'onglets native iOS et capsule Android.
- [Logo et stores](specs/2026-12-05-logo-stores-design.md) — logo unique, icônes Android et iOS, images et textes des fiches générés par script.
- [Splash animé](specs/2026-12-05-splash-design.md) — animation Lottie de 1,2 s au lancement à froid, enchaînée sur l'écran système.
- [Écrans iOS natifs ou Compose](specs/2026-12-05-ios-native-ui-study.md) — étude après le bug de la barre d'onglets sous iOS 26 : options, coût de la double maintenance ; décision : garder Compose.
- [Plan 13a — Thème](plans/2026-12-03-13a-theme.md) — tâches de réalisation du thème centralisé.
- [Plan 13b — Koin, navigation, barre d'état](plans/2026-12-03-13b-koin-navigation.md) — Koin au lancement, table route → écran par pile, barre d'état Android.
- [Plan 13c — Barre d'onglets native iOS](plans/2026-12-03-13c-ios-tab-bar.md) — barre native, pont Kotlin (thème), tests XCUITest et CI Xcode.
- [Plan 13c (compléments) — Icônes iOS et barre du haut native](plans/2026-12-04-13c-top-bar.md) — icônes Material monochromes, barre du haut décrite en Kotlin, dessinée en Material ou en natif.
- [Plan 13d — Marges, capsule Android, Recherche](plans/2026-12-04-13d-capsule-margins-search.md) — contenu sous la barre du bas, capsule flottante et bouton rond, coquille Recherche.
- [Plan 13e — Textes centralisés](plans/2026-12-04-13e-strings.md) — un `strings.xml` par module, libellés passés de Kotlin à Swift.
- [Plan 13f — Recherche dans la barre du bas](plans/2026-12-04-13f-search-bar.md) — champ natif iOS dans la barre d'onglets, barre Android à deux formes.

## Parcours

Une note par étape dans `development/NN-titre.md`, créée quand l'étape commence.

| # | Étape | Statut |
|---|---|---|
| 0 | Environnement et projet vide | terminé |
| 0b | Architecture modulaire et build-logic | terminé |
| 1 | expect / actual | terminé |
| 2 | Compose Multiplatform : premier écran, état, recomposition | terminé |
| 3 | UDF + ViewModel + Orbit | terminé |
| 4 | Navigation 3 : barre du bas, recherche, pages vides | terminé |
| 5 | Koin | terminé |
| 6 | Ktor + kotlinx.serialization | terminé |
| 7 | Room | terminé |
| 8 | DataStore | terminé |
| 9 | Tests | terminé |
| 10 | Qualité (Detekt, ktlint) | terminé |
| 11 | Sentry | terminé |
| 12 | CI/CD et publication | en cours (CI faite avant l'étape 11, publication à faire) |
| 13 | Base UI : thème, barre d'onglets, recherche | en cours (13a, 13b et 13c faits) |

## Format d'une note d'étape

```markdown
# NN — Titre

## Concept
Ce que c'est, en quelques phrases, et l'équivalent .NET.

## Ce qu'on a fait
Les fichiers créés ou modifiés, et pourquoi.

## À retenir
Les points clés et les pièges rencontrés.
```
