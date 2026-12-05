#!/bin/sh
# Prend les captures des fiches stores, thème clair, barre d'état figée (9:41, batterie pleine) :
# Directs (deux favoris ajoutés), Bibliothèque, Recherche (texte saisi), Réglages.
#   branding/screenshots.sh [android|ios]   (les deux par défaut)
# Android : l'émulateur Pixel_9_Pro doit tourner (emulator -avd Pixel_9_Pro). iOS : simulateur « iPhone 17 »
# (jeu « iPhone with Dynamic Island (medium display) », le seul obligatoire sur App Store Connect).
# Réseau requis (liste des stations). Ensuite : ./gradlew :app:testAndroidHostTest (StoreAssetsTest).
set -eu
cd "$(dirname "$0")/.."
command -v magick >/dev/null || { echo "ImageMagick 7 requis : brew install imagemagick"; exit 1; }

app_id=com.example.kmptemplate
tmp=$(mktemp -d)
trap 'rm -rf "$tmp"' EXIT

# save <png> <sortie> : les stores refusent le canal alpha.
save() { magick "$1" -alpha off "PNG24:$2"; }

android() {
    adb="${ANDROID_HOME:-$HOME/Library/Android/sdk}/platform-tools/adb"
    out=fastlane/metadata/android/fr-FR/images/phoneScreenshots
    serial=
    for s in $("$adb" devices | awk 'NR > 1 && $2 == "device" { print $1 }'); do
        [ "$("$adb" -s "$s" emu avd name 2>/dev/null | head -n 1 | tr -d '\r')" = Pixel_9_Pro ] && serial=$s
    done
    [ -n "$serial" ] || { echo "Émulateur Pixel_9_Pro absent : emulator -avd Pixel_9_Pro"; exit 1; }
    a() { "$adb" -s "$serial" "$@"; }

    # tap <attribut> <valeur> : touche le premier élément affiché dont l'attribut (text, content-desc) vaut la
    # valeur, lu dans l'arbre d'accessibilité (Compose y expose textes et descriptions) ; attend jusqu'à 30 s.
    tap() {
        tries=0
        while :; do
            a shell uiautomator dump /sdcard/ui.xml >/dev/null
            bounds=$(a exec-out cat /sdcard/ui.xml | tr '>' '\n' | grep -F "$1=\"$2\"" | head -n 1 |
                sed -n 's/.*bounds="\[\([0-9]*\),\([0-9]*\)\]\[\([0-9]*\),\([0-9]*\)\]".*/\1 \2 \3 \4/p')
            [ -n "$bounds" ] && break
            tries=$((tries + 1))
            [ "$tries" -lt 30 ] || { echo "Introuvable à l'écran : $1=\"$2\""; exit 1; }
            sleep 1
        done
        set -- $bounds
        a shell input tap $((($1 + $3) / 2)) $((($2 + $4) / 2))
    }
    shot() {
        sleep 1 # fin des animations
        a exec-out screencap -p >"$tmp/shot.png"
        save "$tmp/shot.png" "$out/$1.png"
    }

    ./gradlew :androidApp:installDebug --quiet
    a shell pm clear "$app_id" >/dev/null # favoris et cache vides
    a shell cmd uimode night no
    # Mode démo de SystemUI : barre d'état sans notifications, heure et batterie fixes.
    a shell settings put global sysui_demo_allowed 1
    demo() { a shell am broadcast -a com.android.systemui.demo -e command "$@" >/dev/null; }
    demo enter
    demo clock -e hhmm 0941
    demo battery -e level 100 -e plugged false
    demo network -e wifi show -e level 4
    demo notifications -e visible false

    a shell am start -W -n "$app_id/.MainActivity" >/dev/null
    sleep 2 # splash animé (durée fixe 1,2 s) : il bloque les touches tant qu'il est là
    mkdir -p "$out" && rm -f "$out"/*.png # garde .gitkeep
    tap text Directs
    tap content-desc "Ajouter aux favoris"
    tap content-desc "Ajouter aux favoris" # la station suivante
    shot 1_directs
    tap text Bibliothèque
    shot 2_bibliotheque
    tap text Accueil
    tap content-desc Réglages
    shot 4_reglages
    tap content-desc Recherche
    tap text "Rechercher une station"
    a shell input text France
    shot 3_recherche
    demo exit
}

ios() {
    out=fastlane/screenshots/fr-FR
    udid=$(xcrun simctl list devices available | sed -n 's/^ *iPhone 17 (\([0-9A-F-]*\)).*/\1/p' | head -n 1)
    [ -n "$udid" ] || { echo "Simulateur « iPhone 17 » absent (Xcode › Settings › Components)"; exit 1; }
    xcrun simctl boot "$udid" 2>/dev/null || true
    xcrun simctl bootstatus "$udid" -b >/dev/null
    xcrun simctl uninstall "$udid" "$app_id" # favoris et cache vides
    xcrun simctl ui "$udid" appearance light
    xcrun simctl status_bar "$udid" override --time 9:41 --batteryState charged --batteryLevel 100 \
        --wifiBars 3 --cellularBars 4

    TEST_RUNNER_STORE_SCREENSHOTS=1 xcodebuild test -project iosApp/iosApp.xcodeproj -scheme iosApp \
        -destination "id=$udid" -only-testing:iosAppUITests/AppTabUITests/testStoreScreenshots \
        -resultBundlePath "$tmp/shots.xcresult" -quiet
    xcrun simctl status_bar "$udid" clear
    xcrun xcresulttool export attachments --path "$tmp/shots.xcresult" --output-path "$tmp/att"

    # manifest.json : un test, ses pièces jointes ; le nom donné dans le test débute suggestedHumanReadableName.
    mkdir -p "$out" && rm -f "$out"/*.png # garde .gitkeep
    i=0
    while file=$(plutil -extract "0.attachments.$i.exportedFileName" raw "$tmp/att/manifest.json" 2>/dev/null); do
        name=$(plutil -extract "0.attachments.$i.suggestedHumanReadableName" raw "$tmp/att/manifest.json")
        save "$tmp/att/$file" "$out/${name%%_[0-9]*_*}.png"
        i=$((i + 1))
    done
    [ "$i" -gt 0 ] || { echo "Aucune capture dans le résultat du test"; exit 1; }
}

case "${1:-all}" in
    android) android ;;
    ios) ios ;;
    all) android; ios ;; # pas de && : à sa gauche, set -e est désactivé et un échec Android passerait
    *) echo "Usage : $0 [android|ios]"; exit 1 ;;
esac
echo "Captures enregistrées dans fastlane/."
