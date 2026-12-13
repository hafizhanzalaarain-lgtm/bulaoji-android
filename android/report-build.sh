#!/bin/bash
# Tells the website about a role build. usage: report-build.sh building | failed "message" | done APK_FILE
# Needs env: CALLBACK_URL (the site's api/apk-callback.php), CALLBACK_SECRET, BUILD_ID
set -euo pipefail
: "${CALLBACK_URL:?}" "${CALLBACK_SECRET:?}" "${BUILD_ID:?}"
STATUS=$1; shift
ARGS=(-sS -f -o /dev/stderr -H "X-Build-Token: $CALLBACK_SECRET" --form-string "build_id=$BUILD_ID" --form-string "status=$STATUS")
if [ "$STATUS" = "failed" ]; then ARGS+=(--form-string "message=${1:-Build failed}"); fi
if [ "$STATUS" = "done" ]; then ARGS+=(-F "apk=@$1"); fi
curl "${ARGS[@]}" "$CALLBACK_URL"
echo
