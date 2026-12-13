# BulaoJi role APK builds (GitHub Actions)

This repo is the Android source plus the workflow that the website's **Admin > Developers > Create APK with roles**
page starts. Pick a role, press Create APK, and the APK is built here and sent back to the website for download.

## One-time setup (owner)

1. Create a **private** GitHub repo (for example `bulaoji-android`) and push this folder to its `main` branch
   (the `.github/` folder must be at the repo root, next to `android/`).
2. In the repo go to **Settings > Secrets and variables > Actions**:
   - Secret `BJ_KEYSTORE_B64`: the release keystore `bulaoji-release.jks`, encoded as base64 (one line).
     On Windows PowerShell: `[Convert]::ToBase64String([IO.File]::ReadAllBytes("C:\path\bulaoji-release.jks"))`
   - Secret `BJ_STORE_PASSWORD`: the keystore password (same as `storePassword` in keystore.properties).
   - Secret `BJ_KEY_ALIAS`: the key alias (same as `keyAlias`).
   - Secret `BJ_CALLBACK_SECRET`: a long random text (40+ characters). Use the same text in the website config.
   - Variable `BJ_CALLBACK_URL`: `https://YOUR-DOMAIN/api/apk-callback.php`
   - Variable `BJ_BASE_URL`: `https://YOUR-DOMAIN/`
3. Make a **fine-grained personal access token** on GitHub: only this repo, permission **Actions: Read and write**
   (and Contents: Read). Keep it safe.
4. On the website, copy `core/apk-build.config.example.php` to `core/apk-build.config.php` and fill in:
   `gh_repo` (`your-user/bulaoji-android`), `gh_token` (the token), `callback_secret` (the same text as
   `BJ_CALLBACK_SECRET`). Do not upload this file to GitHub.

## Notes

- The keystore is only in GitHub secrets. It is written to the runner for one build and deleted afterwards.
  Keep your own copy of the keystore and its passwords in a safe place: if they are lost, the app cannot be updated
  on phones that have it installed.
- Each build takes a few minutes. Builds run one at a time.
- A role's APK starts the same app with that role's start page. Permissions are still set by the website's database.
  A new role that needs its own rules (for example a new kind of user in the database) must be added there too.
- `android/build.sh` and `android/build-aab.sh` (the old scripts for the store) are unchanged.
