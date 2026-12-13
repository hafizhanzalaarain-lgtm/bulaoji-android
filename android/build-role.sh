#!/bin/bash
# Builds ONE role APK for the admin panel (Create APK with roles). Run by .github/workflows/role-apk.yml.
# Inputs come in as environment variables (they are checked by the website before they get here):
#   ROLE PACKAGE APP_NAME START_PATH VERSION_CODE VERSION_NAME BASE_URL
# Needs: ANDROID_HOME (SDK with platforms;android-36 and build-tools;36.x), keystore.properties and
# bulaoji-release.jks next to this script (written by the workflow from GitHub secrets).
# Output: out/BulaoJi-role-<ROLE>-<VERSION_CODE>.apk
set -euo pipefail
cd "$(dirname "$0")"
: "${ROLE:?}" "${PACKAGE:?}" "${APP_NAME:?}" "${START_PATH:?}" "${VERSION_CODE:?}" "${VERSION_NAME:?}"
BASE_URL=${BASE_URL:-https://bulaoji.hanzalaarain.online/}
SDK=${ANDROID_HOME:?set ANDROID_HOME}
ANDROID_JAR="$SDK/platforms/android-36/android.jar"
BT=$(ls -d "$SDK"/build-tools/36.* | sort -V | tail -1)
AAPT2="$BT/aapt2"; ZIPALIGN="$BT/zipalign"; APKSIGNER="$BT/apksigner"; D8="$BT/d8"

# Keystore passwords: read but never printed.
source <(grep -E '^(storePassword|keyAlias)=' keystore.properties)
export KS_PASS="$storePassword"

B="build-role/$ROLE"
rm -rf "$B"; mkdir -p "$B"/{gen/com/bulaoji/app,classes,flat,dex,res/values,res/xml,unz} out

# Manifest, strings and shortcuts for this role (same template as build.sh).
sed -e "s/@PACKAGE@/$PACKAGE/g" -e "s/@VCODE@/$VERSION_CODE/" -e "s/@VNAME@/$VERSION_NAME/" AndroidManifest.template.xml > "$B/AndroidManifest.xml"
printf '<resources><string name="app_name">%s</string><string name="speak_short">Bolna on / off</string><string name="speak_long">Messages bol kar sunana on / off</string></resources>\n' "$APP_NAME" > "$B/res/values/strings.xml"
sed -e "s/@PACKAGE@/$PACKAGE/g" shortcuts.template.xml > "$B/res/xml/shortcuts.xml"

# Java constants the app reads (ROLE and START_PATH are validated by the website).
cat > "$B/gen/com/bulaoji/app/BuildConfig.java" <<J
package com.bulaoji.app;
public final class BuildConfig {
    public static final String BASE_URL = "$BASE_URL";
    public static final String ROLE = "$ROLE";
    public static final String START_PATH = "$START_PATH";
    public static final String VERSION_NAME = "$VERSION_NAME";
}
J

# Icons: the role's own icons if the folder exists, otherwise the customer icons.
FLAVOR_RES="flavors/$ROLE/res"; [ -d "$FLAVOR_RES" ] || FLAVOR_RES="flavors/customer/res"

$AAPT2 compile --dir res -o "$B/flat/base.zip"
$AAPT2 compile --dir "$FLAVOR_RES" -o "$B/flat/flavor.zip"
$AAPT2 compile --dir "$B/res" -o "$B/flat/gen.zip"
$AAPT2 link -I "$ANDROID_JAR" --manifest "$B/AndroidManifest.xml" \
    --min-sdk-version 24 --target-sdk-version 36 --version-code "$VERSION_CODE" --version-name "$VERSION_NAME" \
    --auto-add-overlay --custom-package com.bulaoji.app --java "$B/gen" \
    -o "$B/linked.apk" "$B/flat/base.zip" "$B/flat/flavor.zip" "$B/flat/gen.zip"

# Compile the app code (same sources as build.sh) and dex it.
javac -nowarn --release 8 -encoding UTF-8 -classpath "$ANDROID_JAR" -d "$B/classes" \
    $(find src "$B/gen" -name '*.java') 2>&1 | grep -v -E 'bootstrap|source value 8|target value 8|To suppress|^Picked up|^[0-9]+ warning' || true
"$D8" --min-api 24 --lib "$ANDROID_JAR" --output "$B/dex" $(find "$B/classes" -name '*.class')

# Put the dex into the linked APK, then align and sign.
(cd "$B/unz" && unzip -q "../linked.apk" && cp "../dex/classes.dex" . && rm -rf META-INF && zip -q -r -X "../unsigned.apk" .)
"$ZIPALIGN" -f -p 4 "$B/unsigned.apk" "$B/aligned.apk"
OUT="out/BulaoJi-role-$ROLE-$VERSION_CODE.apk"
"$APKSIGNER" sign --ks bulaoji-release.jks --ks-key-alias "$keyAlias" --ks-pass env:KS_PASS --key-pass env:KS_PASS \
    --min-sdk-version 24 --out "$OUT" "$B/aligned.apk"
"$APKSIGNER" verify "$OUT"
ls -la "$OUT"
