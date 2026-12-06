# Créer une app à partir du template

Procédure pour démarrer une nouvelle application depuis ce dépôt, avec Android Studio.
Android Studio n'a pas de « nouveau projet depuis un template » pour un dépôt comme celui-ci (son assistant ne connaît que ses propres modèles, il faudrait écrire un plugin) : on copie le dépôt, on l'ouvre, puis on renomme l'app.
Équivalent .NET : `dotnet new` avec un template maison, sauf qu'ici le remplacement des noms est manuel.

La copie est unique : la nouvelle app ne reçoit pas les évolutions ultérieures du template.

## Prérequis

- macOS, Android Studio avec le plugin **Kotlin Multiplatform**, Xcode et ses outils en ligne de commande (détail : README, section « Prérequis »).

## 1. Créer le dépôt

1. Une seule fois, sur le dépôt du template : **Settings → General → cocher « Template repository »**. Sans cette case, le bouton suivant n'apparaît pas.
2. **Use this template → Create a new repository**, avec le nom de la nouvelle app.

Sans GitHub : copier le dossier sans `.git`, puis `git init`.

## 2. Ouvrir dans Android Studio

1. Écran d'accueil → **Clone Repository** (ou **File → New → Project from Version Control**), URL du nouveau dépôt.
2. Laisser la première synchronisation Gradle aller au bout : elle télécharge le JDK 21 du démon Gradle et Kotlin/Native, c'est long la première fois.
3. Android Studio crée `local.properties` (chemin du SDK Android).

## 3. Renommer l'app

À faire avant toute autre modification, et en une fois. Trois valeurs à remplacer, par exemple pour `fr.societe.monapp` et `MonApp` :

| Valeur du template | Rôle | Exemple |
|---|---|---|
| `com.example.kmptemplate` | identifiant (Android `applicationId`, iOS `PRODUCT_BUNDLE_IDENTIFIER`, packages Kotlin) | `fr.societe.monapp` |
| `kmptemplate` | nom en minuscules (packages des ressources générées `kmptemplate.*.generated.resources`) | `monapp` |
| `KMPTemplate` | nom affiché, `rootProject.name`, nom de l'app iOS | `MonApp` |

Le préfixe `com.example` est refusé par le Play Store : choisir le vrai identifiant dès maintenant, le même sur Android et iOS.

### 3a. Remplacer dans les fichiers

**Edit → Find → Replace in Files** (⇧⌘R), portée **In Project**, option **Match case** cochée, dans cet ordre (du plus précis au plus court, sinon le deuxième remplacement abîme le premier) :

1. `com.example.kmptemplate` → `fr.societe.monapp`
2. `kmptemplate` → `monapp`
3. `KMPTemplate` → `MonApp`

Chaque fois : **Replace All** (cette note est réécrite aussi dans la copie : suivre celle du dépôt du template). Ce remplacement couvre notamment `settings.gradle.kts`, `androidApp/build.gradle.kts`, le préfixe des `namespace` (`template.kmp.library.gradle.kts`), les `package` et `import`, les `strings.xml`, `Config.xcconfig`, `project.pbxproj` et le schéma Xcode, `packageName` de BuildKonfig, `branding/screenshots.sh`, le `User-Agent` (`NetworkModule.kt`), les fiches `fastlane/metadata` et le test XCUITest.

### 3b. Déplacer les dossiers et fichiers que le remplacement ne touche pas

Le remplacement change le texte, pas les noms de dossiers. Dans le terminal d'Android Studio (⌥F12), à la racine du projet, avec le chemin du nouvel identifiant :

```bash
NEW=fr/societe/monapp
# Dossiers de package (un par source set, une quarantaine) : chaque fichier reste rangé sous le dossier de son package
find . -type d -path '*/kotlin/com/example/kmptemplate' -not -path '*/build/*' | while read -r d; do
  root="${d%/com/example/kmptemplate}"
  mkdir -p "$root/$(dirname "$NEW")"
  git mv "$d" "$root/$NEW"
  rmdir "$root/com/example" "$root/com" 2>/dev/null || true
done
# Classe Application Android : le fichier porte le nom de la classe
git mv androidApp/src/main/kotlin/$NEW/KMPTemplateApplication.kt androidApp/src/main/kotlin/$NEW/MonAppApplication.kt
# Schémas Room : dossier nommé d'après la classe AppDatabase ; sans lui, l'AutoMigration ne compile plus
git mv core/infrastructure/database/schemas/com.example.kmptemplate.core.infrastructure.database.AppDatabase \
       core/infrastructure/database/schemas/fr.societe.monapp.core.infrastructure.database.AppDatabase
```

Puis **File → Sync Project with Gradle Files**, et remettre les imports dans l'ordre (le nouveau nom ne se classe plus au même rang alphabétique que `kmptemplate`, Detekt refuserait quelques fichiers) :

```bash
./gradlew detekt --auto-correct
```

### 3c. À reprendre à la main

- `README.md` : URL du dépôt GitHub du template (badges CI, CodeQL et OpenSSF Scorecard, lien des issues) ; section « Contributions » à réécrire selon la nouvelle app.
- `LICENSE` : MIT au nom de l'auteur du template. Une app tirée du template peut être propriétaire, mais doit garder cette mention pour le code repris ; décider de la licence de la nouvelle app.
- `SECURITY.md` : liens de signalement privé (dépôt GitHub du template) ; sur le nouveau dépôt, activer **Private vulnerability reporting**, **Dependabot alerts** et **Automatic dependency submission** (Settings → Advanced Security).
- `fastlane/metadata/*` : textes des fiches (ils décrivent l'app de démonstration).
- `branding/logo.svg` puis `branding/generate.sh` : logo et icônes de la nouvelle app.
- Projet Sentry de la nouvelle app : voir l'étape 4.

### 3d. Vérifier qu'il ne reste rien

```bash
git grep -il -e kmptemplate -e 'com\.example' ; find . -iname '*kmptemplate*' -not -path './.git/*' -not -path '*/build/*'
```

Rien ne doit sortir, hors `docs/` si on la garde.

## 4. Fichiers locaux

Fichiers ignorés par Git, à créer sur chaque poste (liste complète : README, section « Fichiers locaux non versionnés ») :

- `local.properties` : ajouter `sentry.dsn=…` pour activer Sentry (sans DSN, Sentry est désactivé).
- `sentry.properties` : `auth.token`, `defaults.org`, `defaults.project` du projet Sentry de la nouvelle app (envoi du mapping R8 et des dSYM).
- `iosApp/Configuration/Local.xcconfig` : `TEAM_ID=…`, seulement pour lancer sur un vrai iPhone.
- `keystore.properties` et la clé `.jks` : seulement pour signer une release Android (voir [12 — CI/CD](development/12-ci-cd.md)).

## 5. Lancer et valider

1. Configuration **androidApp** sur un émulateur, **iosApp** sur un simulateur (le plugin Kotlin Multiplatform lance l'app iOS depuis Android Studio).
2. Dans le terminal :

```bash
./gradlew detekt allTests :androidApp:assembleDebug
```

3. Premier commit, puis push : la CI GitHub Actions rejoue les mêmes vérifications, plus les tests sur émulateur et l'app Xcode.

## 6. Faire le ménage

- `docs/` : supprimer ou réécrire le parcours pédagogique s'il n'est pas utile à la nouvelle app.
- Features de démonstration (`features/home`, `live`, `library`, `music`, `search`, `settings`) : les garder comme exemples le temps d'écrire les premières, puis les retirer. Ajouter un onglet : recette dans [patterns.md](development/patterns.md).
