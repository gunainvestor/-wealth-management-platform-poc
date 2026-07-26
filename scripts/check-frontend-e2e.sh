#!/usr/bin/env bash
set -euo pipefail

ROOT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")/.." && pwd)"
FRONTEND_DIR="$ROOT_DIR/frontend"

if [[ ! -d "$FRONTEND_DIR" ]]; then
  echo "[frontend-check] SKIP: frontend directory is missing"
  exit 0
fi

if [[ ! -f "$FRONTEND_DIR/package.json" ]]; then
  echo "[frontend-check] SKIP: package.json not found. Frontend E2E checks will activate after frontend setup."
  exit 0
fi

if ! command -v node >/dev/null 2>&1; then
  echo "[frontend-check] FAIL: node is required to run frontend tests"
  exit 1
fi

if ! command -v npm >/dev/null 2>&1; then
  echo "[frontend-check] FAIL: npm is required to run frontend tests"
  exit 1
fi

pushd "$FRONTEND_DIR" >/dev/null

if [[ ! -d "node_modules" ]]; then
  echo "[frontend-check] Installing frontend dependencies"
  npm ci
fi

if node -e 'const p=require("./package.json"); process.exit(p.scripts && p.scripts["test:e2e"] ? 0 : 1);'; then
  echo "[frontend-check] Running npm run test:e2e"
  npm run test:e2e
  echo "[frontend-check] SUCCESS: frontend E2E passed"
  popd >/dev/null
  exit 0
fi

if node -e 'const p=require("./package.json"); process.exit(p.scripts && p.scripts.test ? 0 : 1);'; then
  echo "[frontend-check] Running npm test -- --run"
  npm test -- --run
  echo "[frontend-check] SUCCESS: frontend test script passed"
  popd >/dev/null
  exit 0
fi

echo "[frontend-check] SKIP: no test:e2e or test script found in package.json"
popd >/dev/null
exit 0