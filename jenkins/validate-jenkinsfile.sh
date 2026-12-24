#!/usr/bin/env bash
# Asks a running Jenkins whether declarative Jenkinsfiles are valid, without running them.
# The same check runs when a build starts; this one takes a second and needs no commit.
#
#   jenkins/validate-jenkinsfile.sh Jenkinsfile pipelines/01-hello-world/Jenkinsfile
#
# Scripted pipelines (lesson 11) cannot be checked this way: they are plain Groovy.
set -euo pipefail

(( $# )) || { echo "Usage: $0 JENKINSFILE..." >&2; exit 2; }
url="${JENKINS_URL:-http://localhost:8080}"
auth="${JENKINS_ADMIN_USER:-admin}:${JENKINS_ADMIN_PASSWORD:?Set JENKINS_ADMIN_PASSWORD (see .env.example)}"

cookies="$(mktemp)"
trap 'rm -f "$cookies"' EXIT
api() { curl -sS --fail -u "$auth" -b "$cookies" -c "$cookies" "$@"; }
crumb="$(api "$url/crumbIssuer/api/json" | jq -r '.crumbRequestField + ":" + .crumb')"

failed=0
for file in "$@"; do
  # The Pipeline Model Definition plugin's validation endpoint.
  answer="$(api -X POST -H "$crumb" -F "jenkinsfile=<$file" "$url/pipeline-model-converter/validate")"
  if [[ "$answer" == *"successfully validated"* ]]; then
    echo "OK      $file"
  else
    echo "INVALID $file"
    echo "$answer" | sed 's/^/        /'
    failed=1
  fi
done
exit "$failed"
