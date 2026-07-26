#!/usr/bin/env bash
set -euo pipefail

ROOT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")/.." && pwd)"
BACKEND_DIR="$ROOT_DIR/backend"
LOOP_SECONDS="${LOOP_SECONDS:-20}"

if command -v mvn >/dev/null 2>&1; then
  MVN_CMD="mvn"
elif [[ -x "/tmp/maven-setup/apache-maven-3.9.7/bin/mvn" ]]; then
  MVN_CMD="/tmp/maven-setup/apache-maven-3.9.7/bin/mvn"
else
  echo "[agent] FAIL: Maven not found in PATH or /tmp/maven-setup/apache-maven-3.9.7/bin/mvn"
  exit 1
fi

collect_files() {
  {
    if [[ -d "$ROOT_DIR/backend" ]]; then
      find "$ROOT_DIR/backend" \
        -type d \( -name target -o -name .git \) -prune -o \
        -type f -print
    fi

    if [[ -d "$ROOT_DIR/frontend" ]]; then
      find "$ROOT_DIR/frontend" \
        -type d \( -name node_modules -o -name dist -o -name build -o -name .git \) -prune -o \
        -type f -print
    fi

    if [[ -f "$ROOT_DIR/docker-compose.yml" ]]; then
      echo "$ROOT_DIR/docker-compose.yml"
    fi
  } | sort
}

compute_fingerprint() {
  local files=()
  while IFS= read -r file; do
    files+=("$file")
  done < <(collect_files)

  if (( ${#files[@]} == 0 )); then
    echo "no-files"
    return
  fi

  local digest_input=""
  local file
  for file in "${files[@]}"; do
    digest_input+="$(shasum "$file")"
  done

  printf "%s" "$digest_input" | shasum | awk '{print $1}'
}

run_cycle() {
  echo "[agent] Building backend modules"
  "$MVN_CMD" -f "$BACKEND_DIR/pom.xml" clean package -DskipTests

  echo "[agent] Rebuilding and redeploying docker-compose services"
  docker compose -f "$ROOT_DIR/docker-compose.yml" up -d --build

  echo "[agent] Running integration and E2E checks in parallel"
  "$ROOT_DIR/scripts/check-backend-integration.sh" &
  backend_pid=$!

  "$ROOT_DIR/scripts/check-frontend-e2e.sh" &
  frontend_pid=$!

  backend_status=0
  frontend_status=0

  wait "$backend_pid" || backend_status=$?
  wait "$frontend_pid" || frontend_status=$?

  if (( backend_status != 0 || frontend_status != 0 )); then
    echo "[agent] VALIDATION FAILED: backend_status=$backend_status frontend_status=$frontend_status"
    return 1
  fi

  echo "[agent] VALIDATION PASSED"
  return 0
}

last_fingerprint=""

echo "[agent] Continuous local deploy + integration/e2e agent started"
echo "[agent] Loop interval: ${LOOP_SECONDS}s"
echo "[agent] Press Ctrl+C to stop"

while true; do
  current_fingerprint="$(compute_fingerprint)"

  if [[ "$current_fingerprint" != "$last_fingerprint" ]]; then
    echo "[agent] Change detected. Starting deployment and validation cycle"
    if run_cycle; then
      echo "[agent] Cycle complete"
    else
      echo "[agent] Cycle completed with failures"
    fi

    last_fingerprint="$current_fingerprint"
  else
    echo "[agent] No relevant changes detected"
  fi

  sleep "$LOOP_SECONDS"
done