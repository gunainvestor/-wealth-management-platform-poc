#!/usr/bin/env bash
set -euo pipefail

ROOT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")/.." && pwd)"

check_url() {
  local name="$1"
  local url="$2"

  local http_code
  http_code="$(curl -s -o /dev/null -w "%{http_code}" "$url" || true)"
  if [[ "$http_code" == "000" ]]; then
    echo "[backend-check] FAIL: $name is unreachable at $url"
    return 1
  fi

  if [[ "$http_code" =~ ^2|3|4|5 ]]; then
    echo "[backend-check] PASS: $name responded with HTTP $http_code at $url"
    return 0
  fi

  echo "[backend-check] FAIL: $name returned unexpected response code $http_code at $url"
  return 1
}

echo "[backend-check] Running backend integration smoke checks"

failures=0
check_url "API Gateway" "http://localhost:8080/actuator/health" || failures=$((failures + 1))
check_url "Client Service" "http://localhost:8081/actuator/health" || failures=$((failures + 1))
check_url "Portfolio Service" "http://localhost:8082/actuator/health" || failures=$((failures + 1))
check_url "Advisor Service" "http://localhost:8083/actuator/health" || failures=$((failures + 1))
check_url "Analytics Service" "http://localhost:8084/actuator/health" || failures=$((failures + 1))

if (( failures > 0 )); then
  echo "[backend-check] FAILED: $failures service checks failed"
  exit 1
fi

echo "[backend-check] SUCCESS: all backend integration checks passed"