#!/usr/bin/env bash
# Archive l'app iOS en Release, la signe (signature automatique, clé d'API App Store Connect) et l'envoie sur
# App Store Connect, d'où elle part sur TestFlight. CI macOS seulement (workflow TestFlight).
# Variables : APPLE_TEAM_ID, ASC_KEY_ID, ASC_ISSUER_ID, ASC_KEY_P8 (contenu du fichier .p8), BUILD_NUMBER.
set -euo pipefail
for name in APPLE_TEAM_ID ASC_KEY_ID ASC_ISSUER_ID ASC_KEY_P8 BUILD_NUMBER; do
  if [ -z "${!name:-}" ]; then
    echo "Variable manquante : $name (secrets de l'environnement « testflight »)"
    exit 1
  fi
done

# La clé n'existe que le temps de ce script, dans le dossier temporaire du runner, lisible par lui seul.
KEY="$RUNNER_TEMP/AuthKey_$ASC_KEY_ID.p8"
trap 'rm -f "$KEY"' EXIT
umask 077
printf '%s\n' "$ASC_KEY_P8" > "$KEY"
AUTH=(-allowProvisioningUpdates -authenticationKeyPath "$KEY" -authenticationKeyID "$ASC_KEY_ID"
  -authenticationKeyIssuerID "$ASC_ISSUER_ID")

mkdir -p build/ios
ARCHIVE=build/ios/MolkkyBoard.xcarchive
xcodebuild -project iosApp/iosApp.xcodeproj -scheme iosApp -configuration Release \
  -destination "generic/platform=iOS" -archivePath "$ARCHIVE" \
  DEVELOPMENT_TEAM="$APPLE_TEAM_ID" CURRENT_PROJECT_VERSION="$BUILD_NUMBER" \
  "${AUTH[@]}" archive > build/ios-archive.log 2>&1 || { tail -n 80 build/ios-archive.log; exit 1; }

# L'équipe de signature est ajoutée à une copie des options d'export (rien d'identifiant dans le dépôt).
OPTIONS="$RUNNER_TEMP/ExportOptions.plist"
cp iosApp/ExportOptions.plist "$OPTIONS"
/usr/libexec/PlistBuddy -c "Add :teamID string $APPLE_TEAM_ID" "$OPTIONS"
xcodebuild -exportArchive -archivePath "$ARCHIVE" -exportOptionsPlist "$OPTIONS" -exportPath build/ios/export \
  "${AUTH[@]}"
echo "Build $BUILD_NUMBER envoyé sur App Store Connect : il apparaîtra dans TestFlight après son traitement par Apple."
