#!/usr/bin/env bash
# Requires a running Compose service, bash, and curl. No jq required.
set -euo pipefail
base="${BASE_URL:-http://localhost:8080}/api/books"
body=$(mktemp)
trap 'rm -f "$body"' EXIT
check() {
  local expected="$1"; shift
  local actual
  actual=$(curl --silent --show-error --output "$body" --write-out '%{http_code}' "$@")
  printf 'Expected HTTP %s, received HTTP %s\n' "$expected" "$actual"
  cat "$body"; printf '\n'
  if [[ "$actual" != "$expected" ]]; then
    echo "FAILED" >&2; exit 1
  fi
}
docker compose ps
check 200 "$base"
check 201 -X POST "$base" -H 'Content-Type: application/json' \
  --data '{"title":"Docker Test Book","author":"Homework3 Team","isbn":"9780000000001","publishedYear":2026}'
id=$(sed -nE 's/.*"id"[[:space:]]*:[[:space:]]*([0-9]+).*/\1/p' "$body")
[[ "$id" =~ ^[0-9]+$ ]] || { echo 'Missing created book ID' >&2; exit 1; }
check 200 "$base"
check 400 -X POST "$base" -H 'Content-Type: application/json' \
  --data '{"title":"","author":"Homework3 Team"}'
check 400 -X POST "$base" -H 'Content-Type: application/json' \
  --data '{"title":"Docker Test Book","author":""}'
check 204 -X DELETE "$base/$id"
check 404 -X DELETE "$base/$id"
echo 'PASS: all 7 Docker API requests returned their expected status.'
