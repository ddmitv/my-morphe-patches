#!/usr/bin/env bash
set -euo pipefail

cd "$(dirname "$0")"

if [[ $# -ge 1 ]]; then
    sed -i -E "s/^version *=.*/version = $1/" gradle.properties
fi

version="$(sed -n -E 's/^version *= *//p' gradle.properties | head -n 1)"
./gradlew buildAndroid

mpp="patches/build/libs/patches-${version}.mpp"
if [[ ! -f "$mpp" ]]; then
    mpp="$(ls -t patches/build/libs/patches-*.mpp | grep -v -- '-sources' | head -n 1)"
fi
cp "$mpp" patches.mpp

cat > patches-bundle.json <<JSON
{
  "created_at": "$(date -u +%Y-%m-%dT%H:%M:%S)",
  "description": "Patches updated",
  "download_url": "https://raw.githubusercontent.com/ddmitv/my-morphe-patches/main/patches.mpp",
  "version": "$version"
}
JSON

echo "Updated patches.mpp and patches-bundle.json (version $version)"
