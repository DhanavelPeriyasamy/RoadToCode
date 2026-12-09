#!/usr/bin/env bash
set -euo pipefail
cd "$(dirname "$0")/../.."
for language in java python cpp javascript; do
  docker build -f "execution-images/$language/Dockerfile" -t "roadtocode-exec-$language:1" execution-images
done
