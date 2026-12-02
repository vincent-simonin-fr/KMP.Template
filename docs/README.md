# Documentation

## Développement

- [Patterns](development/patterns.md) — les patterns d'architecture du projet, avec leur équivalent .NET.
- [00 — Environnement et projet vide](development/00-environnement-et-projet-vide.md) — génération du projet KMP, rôle de chaque fichier.
- [0b — Architecture modulaire et build-logic](development/00b-architecture-modulaire-et-build-logic.md) — sources étudiées, décisions d'architecture.

## Parcours

Une note par étape dans `development/NN-titre.md`, créée quand l'étape commence.

| # | Étape | Statut |
|---|---|---|
| 0 | Environnement et projet vide | terminé |
| 0b | Architecture modulaire et build-logic | terminé |
| 1 | expect / actual | à faire |
| 2 | Compose Multiplatform : premier écran, état, recomposition | à faire |
| 3 | UDF + ViewModel + Orbit | à faire |
| 4 | Navigation 3 : barre du bas, recherche, pages vides | à faire |
| 5 | Koin | à faire |
| 6 | Ktor + kotlinx.serialization | à faire |
| 7 | Room | à faire |
| 8 | DataStore | à faire |
| 10 | Tests | à faire (premier exercice : un vrai test de `sayHello`, reporté de l'étape 0) |
| 11 | Qualité (Detekt, ktlint) | à faire |
| 12 | Sentry | à faire |
| 13 | CI/CD et publication | à faire |
| 14 | Backend ASP.NET Core + Pulumi | à faire |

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
