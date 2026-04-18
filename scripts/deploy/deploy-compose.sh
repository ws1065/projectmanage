#!/usr/bin/env bash
set -euo pipefail

ROOT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")/../.." && pwd)"
PROFILE="${1:-}"

cd "${ROOT_DIR}"

if [[ "${PROFILE}" == "monitoring" ]]; then
  docker compose --profile monitoring up -d --build
else
  docker compose up -d --build
fi

echo "[deploy-compose] deployment started"
