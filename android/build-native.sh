#!/bin/bash
# v1.7 build without aapt: reuses the compiled resources + manifest of the previous release APKs
# (resources did not change), patches the version, compiles the Java code, dexes it and signs.
# usage: build-native.sh BASE_APK_DIR TOOLS_DIR KEYDIR OUT_DIR
set -euo pipefail
HERE=$(cd "$(dirname "$0")" && pwd)
BASE=$1; TOOLS=$2; KEY=$3; OUT=$4
VCODE=${VCODE:-8}; VNAME=${VNAME:-1.7}; OLD_VNAME=${OLD_VNAME:-1.6}
BASE_URL=${BASE_URL:-https://bulaoji.hanzalaarain.online/}
mkdir -p "$OUT"
build() {
  local flavor=$1 start=$2 apk=$3
  local B=$HERE/build-native/$flavor; rm -rf "$B"; mkdir -p "$B"/{gen/com/bulaoji/app,classes,unz}
  (cd "$B/unz" && unzip -q "$BASE/$apk")
  rm -rf "$B/unz/META-INF" "$B/unz/classes.dex"
  python3 -I "$HERE/tools/patch_manifest.py" "$B/unz/AndroidManifest.xml" "$B/unz/AndroidManifest.xml" "$VCODE" "$OLD_VNAME" "$VNAME"
  python3 -I "$HERE/tools/arsc_ids.py" "$B/unz/resources.arsc" | awk '
    {t[$1]=t[$1] "        public static final int " $2 " = " $3 ";\n"}
    END {print "package com.bulaoji.app;\npublic final class R {"; for (k in t) print "    public static final class " k " {\n" t[k] "    }"; print "}"}' > "$B/gen/com/bulaoji/app/R.java"
  cat > "$B/gen/com/bulaoji/app/BuildConfig.java" <<J
package com.bulaoji.app;
public final class BuildConfig {
    public static final String BASE_URL = "$BASE_URL";
    public static final String ROLE = "$flavor";
    public static final String START_PATH = "$start";
    public static final String VERSION_NAME = "$VNAME";
}
J
  javac -nowarn -Xlint:none --release 8 -encoding UTF-8 -classpath "$TOOLS/android-36.jar" -d "$B/classes" \
     $(find "$HERE/src" "$B/gen" -name '*.java') 2>&1 | grep -v -E 'Picked up|bootstrap|source value 8|target value 8|To suppress|^[0-9]+ warning|obsolete' || true
  java -cp "$TOOLS/dalvik-dx-16.0.1.jar" com.android.dx.command.Main --dex --min-sdk-version=24 --output="$B/unz/classes.dex" "$B/classes" 2>&1 | grep -v 'Picked up' || true
  python3 -I "$HERE/tools/zip_apk.py" "$B/unz" "$B/unsigned.apk"
  java --add-exports java.base/sun.security.x509=ALL-UNNAMED --add-exports java.base/sun.security.pkcs=ALL-UNNAMED --add-exports java.base/sun.security.util=ALL-UNNAMED -cp "$TOOLS/apksig-2.3.0.jar:$TOOLS/signer" Sign "$KEY/bulaoji-release.jks" "$KEY/keystore.properties" "$B/unsigned.apk" "$OUT/$apk" 2>&1 | grep -v 'Picked up'
}
build customer   "login.php?as=customer"   BulaoJi-Customer.apk
build technician "login.php?as=technician" BulaoJi-Partner.apk
ls -la "$OUT"
