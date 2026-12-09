#!/usr/bin/env bash
# Dedicated host only. Reap orphaned execution containers older than 15 minutes.
set -euo pipefail
now=$(date +%s)
while IFS= read -r id; do
  [[ -n "$id" ]] || continue
  created=$(docker inspect --format '{{.Created}}' "$id" 2>/dev/null) || continue
  epoch=$(date -d "$created" +%s) || continue
  if (( now - epoch > 900 )); then docker rm -f "$id" >/dev/null 2>&1 || true; fi
done < <(docker ps -aq --filter label=com.roadtocode.execution=true)
