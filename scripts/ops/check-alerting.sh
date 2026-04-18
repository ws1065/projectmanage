#!/usr/bin/env bash
set -euo pipefail

PROMETHEUS_URL="${PROMETHEUS_URL:-http://localhost:9090/-/ready}"
ALERTMANAGER_URL="${ALERTMANAGER_URL:-http://localhost:9093/-/ready}"

echo "[check-alerting] prometheus"
curl -fsS "${PROMETHEUS_URL}"
echo

echo "[check-alerting] alertmanager"
curl -fsS "${ALERTMANAGER_URL}"
