#!/usr/bin/env bash
set -euo pipefail

SCRIPT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
BACKEND_DIR="$(cd "${SCRIPT_DIR}/.." && pwd)"
DB_PATH="${1:-${BACKEND_DIR}/data/projectman.db}"

mkdir -p "$(dirname "${DB_PATH}")"
rm -f "${DB_PATH}"

if command -v sqlite3 >/dev/null 2>&1; then
  sqlite3 "${DB_PATH}" < "${BACKEND_DIR}/src/main/resources/db/schema.sql"
  sqlite3 "${DB_PATH}" < "${BACKEND_DIR}/src/main/resources/db/data.sql"
  echo "SQLite database initialized at ${DB_PATH}"
else
  echo "sqlite3 not found. Start Spring Boot once and it will auto-initialize the database at ${DB_PATH}."
fi
