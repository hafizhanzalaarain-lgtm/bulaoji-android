# BulaoJi apps v1.7 (version code 8): native screens

Native Android screens (Java, no web page): sign in, Home, Orders, Alerts, Profile / settings, bottom tabs,
English / Urdu (right-to-left) switch, read-aloud on/off + test voice, partner online switch and request cards
(accept, offer price, skip, accept counter). Map request, live tracking, chat, in-app call, wallet, documents and
sign-up still open the website page inside the app.

Needs `api/app.php` on the website (in `server/api/app.php` next to the APKs).

## Build (no Android SDK needed)
`build-native.sh BASE_APK_DIR TOOLS_DIR KEYDIR OUT_DIR` reuses the compiled resources and manifest of the v1.6 APKs
(nothing in res/ changed), patches the version (VCODE / VNAME), compiles `src/` with javac against android.jar,
dexes with dx and signs with apksig (APK Signature Scheme v2).
TOOLS_DIR: android-36.jar, dalvik-dx-16.0.1.jar, apksig-2.3.0.jar and `signer/` (compiled tools/Sign.java).
If you change anything in res/ or the manifest, build with the normal `build.sh` (aapt) instead.
