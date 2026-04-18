#!/usr/bin/env bash
set -euo pipefail

ROOT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")/../.." && pwd)"

echo "[build-release] building frontend"
cd "${ROOT_DIR}/frontend"
npm ci
npm run build

echo "[build-release] building backend"
cd "${ROOT_DIR}/backend"
if [[ -d /tmp/projectman-jdk17 ]]; then
  export JAVA_HOME=/tmp/projectman-jdk17
  export PATH="${JAVA_HOME}/bin:${PATH}"
fi
mvn -q -DskipTests package

echo "[build-release] release build finished"
