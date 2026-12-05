# Splash animé (Lottie) — conception

> Statut : **réalisé** (étape 12e, `docs/development/12-ci-cd.md`). Suite de l'étape 12d (logo) : le splash anime ce logo.

## Intention

Au lancement, une courte animation de marque, de durée fixe, qui couvre le démarrage de l'app, dans l'esprit
du splash iOS de Moonly (référence Mobbin fournie par le développeur) : fond très sombre, logo lumineux au
centre, nom de l'app qui sort d'un flou en bas. Le développeur veut que ce soit **le plus court possible** :
durée retenue **1,2 s**.

## Objectifs

- Un fichier Lottie (`splash.json`) qui anime l'anneau du logo, joué par **Compottie** dans un écran Compose
  partagé par Android et iOS.
- L'écran système de lancement (obligatoire, non désactivable) rendu **identique** à la première image de
  l'animation : l'utilisateur ne voit qu'un seul splash, qui se met à bouger.
- Animation « Ondes » (proposition B choisie) :

  ```
  0,00 s       anneau immobile au centre (sur Android, déjà affiché par l'écran système)
  0,00–0,60 s  une pulsation (léger gonflement, halo qui s'intensifie), deux ondes partent de l'anneau
  0,15–0,55 s  « KMPTemplate » sort du flou en bas
  0,75–1,20 s  l'anneau grossit et s'efface, le fond devient transparent : les onglets apparaissent
  ```

## Hors champ

- Attendre un vrai chargement (aucun : Koin et Sentry démarrent avant le premier écran). Durée fixe.
- Un splash à chaque retour dans l'app : seulement au lancement à froid (processus neuf).
- Écran système Android animé (`AnimatedVectorDrawable`) : l'anneau y reste immobile.

## À éviter

- Un flash entre l'écran système et l'animation (fond, taille ou position de l'anneau différents).
- Un splash qui rallonge le démarrage au-delà de 1,2 s, ou qui se rejoue (rotation, retour d'arrière-plan).
- Une animation imposée à qui a demandé moins d'animations.
- Des touches perdues : pendant le splash, les onglets sont déjà dessinés dessous.

## Approches considérées

| | Approche | Pour | Contre |
|---|---|---|---|
| **1 (choisie)** | Compottie : un écran Compose partagé joue le JSON ; iOS le pose par-dessus la barre native | Un seul code, même rendu ; nom de l'app dans `strings.xml`, pas de texte dans Swift | Librairie plus jeune qu'Airbnb, moteur de rendu à elle (formes simples ici) |
| 2 | Lottie d'Airbnb natif (`lottie-compose` + `lottie-ios` via SwiftPM) | Moteurs de référence | Deux intégrations, logique en double, texte revenu dans Swift |
| — | Animation codée en Compose sans Lottie | Plus léger | Pas ce que demande le développeur |

Choix du développeur : 1, animation B (« Ondes »), 1,2 s.

## Décidé

- Écran système : **iOS** `UILaunchScreen` › `UIColorName` = `LaunchBackground` devient le noir du logo
  (`#0a0a0a`, clair comme sombre) ; **Android 12+** fond = `windowBackground` du thème (ce noir, valeur par défaut
  de l'écran système), icône = premier plan de l'icône adaptative (l'anneau) ; **Android 7–11** : même fond de
  fenêtre noir pendant le démarrage.
- Le splash n'est joué qu'au lancement à froid ; il est sauté si l'utilisateur a réduit les animations
  (iOS « Réduire les animations », Android animations désactivées).
- Nom affiché : « KMPTemplate », texte Compose (pas dans Lottie), police de `AppTheme`.
- **Compottie 2.4.0** (choix du développeur), donc **Compose Multiplatform 1.12.2 → 1.13.0** pour tout le projet,
  qui impose **compileSdk 37.1** (choix du développeur). Montée faite d'abord, toute la suite de tests verte.

## Choix du réalisateur (après relecture)

- **Anneau sur l'écran système** : sur Android 12+ (l'écran système place l'icône lui-même au centre) et sur iOS
  (`UIImageName` = `LaunchLogo`, ajouté à la demande du développeur après une première version en noir uni).
  Sur Android 7–11, l'écran système reste noir uni : un fond de fenêtre en `layer-list` risquerait de ne pas tomber
  exactement sur l'anneau animé (barre d'état), pour des versions anciennes. L'anneau y apparaît donc à 0,00 s avec
  l'animation (même noir dessous : pas de flash de fond).
- **Touches pendant le splash** : bloquées (comportement par défaut d'une couche plein écran, sur les deux
  plateformes). Toucher des onglets qu'on ne voit pas encore serait plus surprenant que 1,2 s d'attente. Les tests
  et le script de captures attendent la disparition du splash avant de toucher.

## Décisions prises pendant la réalisation

- **Sortie de l'écran système Android 12+ sans fondu** (`setOnExitAnimationListener { it.remove() }`) : le fondu
  par défaut laissait voir du noir entre l'anneau système et l'anneau animé.
- **Taille de l'anneau** : 133 dp (icône dessinée sur 288 dp, mesuré sur émulateur), soit un JSON affiché sur
  533 dp. Un premier calcul sur 240 dp (valeur pour une icône avec fond) donnait un anneau trop petit.
- **Test de la durée du JSON sur iOS** : `LottieComposition.parse` a besoin du moteur graphique de Compose,
  absent d'un test JVM sur hôte.
- **Couleur de l'anneau de lancement iOS** : l'instantané de lancement lit l'image comme du Display P3 ; elle
  contient donc les valeurs P3 du rose, sans profil (raccourci à revoir si iOS change ce comportement).
- **PNG reproductibles** : `generate.sh` n'écrit plus la date dans les PNG (sinon chaque exécution les modifie).

## Contraintes

- Compottie (doc : `LottieCompositionSpec.Resource`, `animateLottieCompositionAsState`, module
  `compottie-resources`) ; versions publiées : 2.3.3 (Compose 1.12.1, Kotlin 2.4.0) et 2.4.0 (Compose 1.13.0,
  Kotlin 2.4.21). Projet : Compose Multiplatform 1.12.2, Kotlin 2.4.21.
- Android 12+ : l'écran système affiche l'icône sans fond dans un cercle de 192 dp (zone de 288 dp) ; l'anneau de
  l'animation doit tomber à la même taille et au même centre (doc « Splash screens »).
- `Modifier.blur` n'a d'effet qu'à partir d'Android 12 : en dessous, le nom apparaît en fondu seul.
- iOS : la racine est `AppTabView` (`UITabBarController` UIKit) dans un `WindowGroup` SwiftUI.
- Tests existants qui touchent l'écran dès le lancement : XCUITest (`AppTabUITests`), captures
  (`branding/screenshots.sh`), tests instrumentés Android (`AppStartupTest`, `KoinStartupTest`).

## Laissé au réalisateur

- L'écriture du JSON Lottie (formes simples : ellipses, trait, échelle, opacité, dégradé radial pour le halo).
- Le montage exact : où l'écran se pose sur Android (`MainActivity` autour de `App()`) et sur iOS (vue Compose
  par-dessus `AppTabView`, retirée à la fin).
- Comment les tests et le script de captures attendent la fin du splash.
