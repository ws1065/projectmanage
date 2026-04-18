#!/usr/bin/env bash
set -euo pipefail

BACKEND_URL="${BACKEND_URL:-http://localhost:8080/actuator/health}"
FRONTEND_URL="${FRONTEND_URL:-http://localhost:8088/}"

echo "[check-health] backend"
curl -fsS "${BACKEND_URL}"
echo

echo "[check-health] frontend"
curl -fsS -I "${FRONTEND_URL}"
