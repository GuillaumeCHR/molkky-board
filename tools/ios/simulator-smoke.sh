#!/usr/bin/env bash
# Construit l'app iOS pour le simulateur, l'installe, la lance et prend des captures (anglais, français, sombre).
# Échoue si l'app ne se construit pas ou si elle s'arrête toute seule après le lancement. CI macOS seulement.
set -euo pipefail
OUT="${1:-build/ios-screenshots}"
APP_ID=com.yogistudio.molkkyboard
mkdir -p "$OUT"

# Premier iPhone disponible dans le runtime iOS le plus récent installé sur la machine.
UDID=$(xcrun simctl list devices available -j | python3 -c '
import json, sys
devices = json.load(sys.stdin)["devices"]
runtimes = sorted((k for k in devices if ".iOS-" in k), reverse=True)
print(next(d["udid"] for k in runtimes for d in devices[k] if d["name"].startswith("iPhone")))
')
echo "Simulateur : $UDID"

# Journal complet dans un fichier (publié avec les captures), fin du journal à l'écran en cas d'échec.
if ! xcodebuild -project iosApp/iosApp.xcodeproj -scheme iosApp -configuration Debug \
  -destination "id=$UDID" -derivedDataPath build/ios CODE_SIGNING_ALLOWED=NO build > "$OUT/xcodebuild.log" 2>&1; then
  grep -E "error|What went wrong|failed" -A6 "$OUT/xcodebuild.log" | head -n 120 || true
  tail -n 60 "$OUT/xcodebuild.log"
  exit 1
fi
APP=build/ios/Build/Products/Debug-iphonesimulator/MolkkyBoard.app

xcrun simctl boot "$UDID" || true
xcrun simctl bootstatus "$UDID" -b
xcrun simctl install "$UDID" "$APP"

# Lance l'app, attend la fin de l'intro, vérifie qu'elle tourne encore, puis prend une capture.
shoot() {
  name=$1; shift
  xcrun simctl terminate "$UDID" "$APP_ID" 2>/dev/null || true
  xcrun simctl launch "$UDID" "$APP_ID" "$@"
  sleep 3
  xcrun simctl io "$UDID" screenshot "$OUT/$name-intro.png"
  sleep 9
  # Sortie lue en entier avant le grep : « grep -q » fermerait le tuyau trop tôt, et avec pipefail le
  # « broken pipe » de launchctl passerait pour un arrêt de l'app.
  services=$(xcrun simctl spawn "$UDID" launchctl list)
  if ! grep -q "$APP_ID" <<< "$services"; then
    echo "L'app s'est arrêtée ($name)"
    xcrun simctl spawn "$UDID" log show --last 2m --predicate "process == \"MolkkyBoard\"" --style compact | tail -n 80 || true
    exit 1
  fi
  xcrun simctl io "$UDID" screenshot "$OUT/$name-home.png"
}

xcrun simctl ui "$UDID" appearance light
shoot en -AppleLanguages "(en)"
shoot fr -AppleLanguages "(fr)"
xcrun simctl ui "$UDID" appearance dark
shoot dark -AppleLanguages "(fr)"
echo "Captures dans $OUT"
