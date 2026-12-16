#!/usr/bin/env bash
set -euo pipefail
cd "$(dirname "$0")/.."
mkdir -p app/src/main/assets/models
for model in vosk-model-small-en-in-0.4 vosk-model-small-hi-0.22 vosk-model-spk-0.4; do
  if [ ! -f "app/src/main/assets/models/$model/.ready" ]; then
    tmp=$(mktemp -d)
    curl --fail --location --retry 3 "https://alphacephei.com/vosk/models/$model.zip" -o "$tmp/model.zip"
    unzip -q "$tmp/model.zip" -d "$tmp"
    rm -rf "app/src/main/assets/models/$model"
    mv "$tmp/$model" app/src/main/assets/models/
    touch "app/src/main/assets/models/$model/.ready"
    rm -rf "$tmp"
  fi
done
