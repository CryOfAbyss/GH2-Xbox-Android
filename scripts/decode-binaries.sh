#!/usr/bin/env bash
# Binary files are stored base64-encoded (<path>.b64) because the snapshot
# push channel is UTF-8 only. Decode + SHA-256 verify before any build step.
set -euo pipefail
cd "$(dirname "$0")/.."
while read -r sha path; do
  [ -n "${path:-}" ] || continue
  mkdir -p "$(dirname "$path")"
  base64 -d "$path.b64" > "$path.tmp"
  echo "$sha  $path.tmp" | sha256sum -c - >/dev/null
  mv "$path.tmp" "$path"
  if [ "${CI:-}" = "true" ]; then
    rm -f "$path.b64"
  fi
done < binaries.sha256
# Snapshot push loses the executable bit; restore it for every script that
# is invoked directly (census: gradlew, build.sh, verify_bundle.sh,
# build_android.sh; build_common.sh is only sourced, repo_guard.py runs
# via python3, this script via bash).
chmod +x gd-engine-launcher/android/gradlew \
  gd-engine-launcher/scripts/build.sh \
  gd-engine-launcher/scripts/verify_bundle.sh \
  gd-game-02/engine/build_android.sh || true
echo "decode-binaries: $(wc -l < binaries.sha256) files OK"
