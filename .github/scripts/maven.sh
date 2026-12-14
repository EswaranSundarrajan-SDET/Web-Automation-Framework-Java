#!/usr/bin/env bash
# Only retry a rate-limited artifact download before Surefire has started any tests.
set -euo pipefail
log=$(mktemp)
trap 'rm -f "$log"' EXIT
for attempt in 1 2 3; do
  if mvn -B -ntp "$@" |& tee "$log"; then
    exit 0
  fi
  if grep -Eq 'Running |T E S T S|Tests run:' "$log" ||
     ! grep -Eq 'Could not transfer artifact.*(429|Too Many Requests)' "$log" ||
     [[ "$attempt" == 3 ]]; then
    exit 1
  fi
  sleep "$((attempt * 20))"
done
