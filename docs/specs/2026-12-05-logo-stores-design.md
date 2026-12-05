# Logo, icônes de l'app et éléments des stores — conception

> Statut : **approuvée et réalisée** (5 décembre 2026). Étape rattachée à 12 (publication). Le splash animé viendra après, sur ce logo.

## Intention

Donner à l'app une identité visuelle minimale et préparer tout ce que Google Play et l'App Store demandent, pour que
la publication (étape 12) ne bloque plus que sur les comptes développeur. Le dépôt est un **modèle** copié une fois
par projet : le logo est un substitut, comme celui de SAAS.Template, que chaque projet remplace en changeant un seul
fichier puis en relançant un script.

## Objectifs

- Un logo unique, `logo.svg`, source de toutes les images.
- Icônes de l'app :
  - Android : adaptative (fond + premier plan + monochrome pour les icônes thématiques d'Android 13+), et images
    classiques pour Android 7 (`minSdk` 24 : l'adaptative n'existe qu'à partir de l'API 26) ;
  - iOS : icône 1024 px avec ses variantes sombre et teintée (le catalogue `AppIcon` les déclare déjà, vides).
- Éléments des stores, rangés au format `fastlane/metadata` (sans installer Fastlane) :
  - Play : icône 512 px, bannière 1024 × 500, captures de téléphone, titre, description courte, description longue ;
  - App Store : captures iPhone, nom, sous-titre, description, mots-clés.
- Un script qui régénère toutes les images depuis `logo.svg`, et un script (ou le même) qui prend les captures.

## Hors champ

- Le splash animé (après, sur ce logo).
- L'envoi aux stores (pas de comptes) et la configuration des consoles (sécurité des données Play, confidentialité App
  Store) : se fait dans les consoles, pas dans le dépôt.
- Fastlane lui-même (`supply`, `deliver`, `screengrab`, `snapshot`) : le format de dossiers est prêt pour lui.
- Icon Composer (`.icon`, icônes en couches Liquid Glass d'iOS 26+) : outil graphique, non scriptable ; le catalogue
  `AppIcon` reste accepté.

## À éviter

- Une image modifiée à la main qui ne se régénère plus depuis `logo.svg`.
- Une icône qui ne respecte pas les règles des plateformes (premier plan rogné par le masque Android, fond transparent
  sur l'icône iOS claire, refusée par l'App Store).
- Un nouvel outil à installer pour régénérer (ImageMagick 7 est déjà sur le poste).

## Approches considérées

| | Approche | Pour | Contre |
|---|---|---|---|
| **A (choisie)** | Vectoriel quand c'est possible (icône adaptative Android en XML), images obligatoires produites par un script ImageMagick depuis `logo.svg`, captures par `adb` / `simctl`, textes au format `fastlane/metadata` | Reproductible, sans nouvel outil, prêt pour Fastlane | Un script à maintenir |
| B | Image Asset Studio (Android Studio) et glisser-déposer dans Xcode | Rien à maintenir | Changer le logo = tout refaire à la main ; aucune recette pour le modèle copié |
| C | Fastlane complet maintenant | Le plus automatisé | Envoi inutile sans comptes ; outil Ruby de plus à apprendre avant d'en avoir besoin |

Choix du développeur : A.

## Décidé

- **Logo** : calqué sur SAAS.Template (`frontend/public/icon.svg`) : carré arrondi `#0a0a0a`, anneau creux à trait
  épais. Ici l'anneau est en `#E0218A` (`Brand.seedColor`). Pas de texte. Nom de l'app inchangé : « KMPTemplate ».
- Approche A ci-dessus.

## Validé par le développeur (après relecture)

- Emplacements : `branding/logo.svg` (source) et `branding/generate.sh` (images) ; `branding/screenshots.sh` (captures).
- Langue des fiches : `fr-FR` seulement.
- Captures : thème clair, écrans Directs (liste chargée), Bibliothèque (avec favoris), Recherche (texte saisi),
  Réglages. Android sur l'AVD `Pixel_9_Pro` ; iOS sur l'iPhone 17 (voir « Écarts » : le jeu obligatoire n'est plus
  le 6,9 pouces).
- Icône iOS sombre : anneau fuchsia sur fond transparent (le système pose le fond sombre) ; teintée : anneau en gris
  sur fond transparent (le système applique la teinte). Monochrome Android : anneau seul.
- Textes des fiches : rédigés d'après ce que fait l'app (radios françaises, favoris, hors ligne), courts.
- Politique de confidentialité : pas écrite dans cette étape. L'emplacement est prévu (`privacy_url.txt` vide dans
  les deux fiches) ; la page sera écrite à la création des comptes, quand son contenu sera connu.
- Bouton « Envoyer une erreur de test » (Réglages) : laissé tel quel, y compris sur la capture.

## Choix du réalisateur

- Les icônes et images générées sont commitées ; les captures ne le sont pas (choix du développeur à la réalisation : dossiers gardés par un `.gitkeep`, vérifiées seulement quand elles sont sur le disque). Un test vérifie leurs tailles (et que le catalogue iOS référence des fichiers
  existants). Pas de comparaison avec `logo.svg` en CI : il faudrait ImageMagick sur les runners, et son moteur SVG
  intégré ne garantit pas un rendu identique d'une version à l'autre. Régénérer reste manuel (`generate.sh`).

## Écarts tranchés à la réalisation (doc officielle relue)

- **Captures iOS** : App Store Connect (« Screenshot specifications ») n'exige plus que le jeu « iPhone with Dynamic
  Island (medium display) » (1179 × 2556 ou 1206 × 2622). Captures prises sur l'iPhone 17 (1206 × 2622).
- **Icône adaptative Android** : calques en PNG produits depuis `logo.svg`, pas en XML vectoriel. Aucun outil du poste ne
  convertit un SVG quelconque en vecteur Android ; un XML écrit à la main ne se régénérerait plus depuis le logo.
  La doc « Adaptive icons » accepte les bitmaps et réutilise le premier plan comme calque monochrome (exemple officiel).
- **Politique de confidentialité Play** : pas de fichier `privacy_url.txt` côté Android, `supply` n'en a pas ; l'URL se
  saisit dans la Play Console (« Contenu de l'appli »). Côté App Store, `privacy_url.txt` vide.
- **Textes** : l'app ne lit pas encore l'audio ; les fiches disent « parcourir », pas « écouter ».

## Contraintes des plateformes

- Android : premier plan adaptatif sur 108 dp dont seuls les 66 dp centraux sont sûrs ; monochrome (`<monochrome>`)
  pour Android 13+.
- Play : icône 512 × 512 PNG 32 bits ; bannière 1024 × 500 JPEG ou PNG 24 bits (sans transparence) ; 2 à 8 captures
  de téléphone ; titre ≤ 30, description courte ≤ 80, longue ≤ 4000 caractères.
- App Store : icône 1024 × 1024 sans transparence ; 1 à 10 captures sans transparence ; nom et sous-titre ≤ 30, mots-clés ≤ 100
  caractères.
- App Store : jeu de captures obligatoire « Dynamic Island (medium) » ; icône teintée en niveaux de gris, sombre sur
  fond transparent (Xcode « Configuring your app icon »).
- Les deux stores exigent une **URL de politique de confidentialité** (l'app envoie des erreurs à Sentry et appelle
  Radio Browser) : reportée à la création des comptes (voir plus haut).

## Laissé au réalisateur

- Proportions exactes de l'anneau (rayon, épaisseur) pour rester dans la zone sûre Android et lisible en 48 px.
- Contenu de la bannière Play (logo seul centré sur fond de marque, ou logo + nom).
- Manière de préparer l'état des écrans avant capture (données réelles du réseau, favoris ajoutés par l'interface).
- Tests : vérifier que chaque image générée a la bonne taille et que le catalogue iOS référence des fichiers existants
  (dans la lignée de `TabIconsTest` et `LaunchScreenColorTest`).
