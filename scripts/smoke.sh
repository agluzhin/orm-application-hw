#!/bin/sh
# Read-only checks on the sample records in a freshly seeded Compose deployment.
set -eu
base="http://127.0.0.1:${APP_PORT:-8080}/api"
attempts=0
until curl -fs "$base/courses/1" >/dev/null; do
  attempts=$((attempts+1))
  if [ "$attempts" -ge 60 ]; then
    echo "Demo course unavailable at $base/courses/1" >&2
    exit 1
  fi
  sleep 2
done
curl -fsS "$base/courses/1" | grep -q 'Identifiers'
curl -fsS "$base/users/2/submissions" | grep -q '"score":10'
curl -fsS "$base/users/2/attempts" | grep -q '"score":1'
curl -fsS "$base/quizzes/1" | grep -q 'Entity mapping'
echo "Demo course, lesson, grade and quiz result verified."
