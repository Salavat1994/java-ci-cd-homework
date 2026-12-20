#!/usr/bin/env bash
# ADDED: run both the CLI and the API from the same image.
set -euo pipefail
image=${1:?image required}
test "$(docker run --rm "$image" --demo)" = 'Reading time: 4 minutes'
id=$(docker run -d --pull=never -p 127.0.0.1:18080:8080 "$image")
trap 'docker rm -f "$id" >/dev/null' EXIT
python3 ci/e2e.py 2>&1 | tee e2e.txt
