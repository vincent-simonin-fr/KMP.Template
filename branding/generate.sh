#!/bin/sh
# Régénère les icônes de l'app et les images des stores depuis branding/logo.svg (ImageMagick 7).
# Changer de logo : remplacer logo.svg en gardant une ligne id="background" (le fond, sa couleur fill est
# lue), relancer ce script, puis ./gradlew :app:testAndroidHostTest (StoreAssetsTest vérifie les tailles).
set -eu
cd "$(dirname "$0")/.."
command -v magick >/dev/null || { echo "ImageMagick 7 requis : brew install imagemagick"; exit 1; }

logo=branding/logo.svg
res=androidApp/src/main/res
ios=iosApp/iosApp/Assets.xcassets/AppIcon.appiconset
play=fastlane/metadata/android/fr-FR/images
tmp=$(mktemp -d)
trap 'rm -rf "$tmp"' EXIT

bg=$(sed -n 's/.*id="background".*fill="\([^"]*\)".*/\1/p' "$logo")
[ -n "$bg" ] || { echo "$logo : ligne id=\"background\" avec un fill introuvable"; exit 1; }
viewbox_width=$(sed -n 's/.*viewBox="[^ ]* [^ ]* \([0-9.]*\) .*/\1/p' "$logo" | head -n 1)
mark="$tmp/mark.svg" # le logo sans son fond
sed '/id="background"/d' "$logo" >"$mark"

# render <svg> <px> <sortie> : densité calculée pour que le viewBox fasse au moins px pixels.
render() {
    magick -background none -density "$((72 * $2 / ${viewbox_width%.*} + 1))" "$1" -resize "$2x$2" "$3"
}

# square <px> <sortie> : marque sur fond plein, sans coins arrondis (iOS et Play appliquent leur masque).
square() {
    render "$mark" "$1" "$tmp/m.png"
    magick -size "$1x$1" "xc:$bg" "$tmp/m.png" -composite "$2"
}

# iOS : claire opaque ; sombre sur fond transparent ; teintée en niveaux de gris (doc Xcode « Configuring your app icon »).
square 1024 "PNG24:$ios/app-icon-1024.png"
render "$mark" 1024 "$ios/app-icon-1024-dark.png"
magick "$ios/app-icon-1024-dark.png" -colorspace Gray "$ios/app-icon-1024-tinted.png"

# Android adaptative (API 26+) : fond = couleur, premier plan = marque (doc « Adaptive icons » : calque de
# 108 dp, marque entre 48 et 66 dp). Le viewBox est rendu sur 80 dp : l'anneau (20/32) mesure 50 dp ; une
# marque qui remplit plus de 82 % du viewBox dépasserait 66 dp et serait rognée par le masque.
printf '<?xml version="1.0" encoding="utf-8"?>\n<!-- Généré par branding/generate.sh -->\n<resources>\n    <color name="ic_launcher_background">%s</color>\n</resources>\n' \
    "$bg" >"$res/values/ic_launcher_background.xml"
mkdir -p "$res/drawable-nodpi"
render "$mark" 320 "$tmp/fg.png" # 80 dp en xxxhdpi (× 4)
magick "$tmp/fg.png" -gravity center -background none -extent 432x432 "$res/drawable-nodpi/ic_launcher_foreground.png"

# Android 7 (API 24-25, sans icône adaptative) : 48 dp par densité, carrée arrondie et ronde.
for pair in mdpi:48 hdpi:72 xhdpi:96 xxhdpi:144 xxxhdpi:192; do
    density=${pair%:*} px=${pair#*:} half=$((${pair#*:} / 2))
    render "$logo" "$px" "$res/mipmap-$density/ic_launcher.png"
    render "$mark" "$px" "$tmp/m.png"
    magick -size "${px}x$px" xc:none -fill "$bg" -draw "circle $half,$half $half,0" "$tmp/m.png" -composite \
        "$res/mipmap-$density/ic_launcher_round.png"
done

# Play : icône 512 PNG 32 bits ; bannière 1024 × 500 sans transparence, marque centrée sur le fond.
mkdir -p "$play"
square 512 "PNG32:$play/icon.png"
render "$mark" 500 "$tmp/m.png"
magick -size 1024x500 "xc:$bg" "$tmp/m.png" -gravity center -composite "PNG24:$play/featureGraphic.png"

echo "Images régénérées depuis $logo (fond $bg)."
