#!/usr/bin/env bash
# Starts a Jenkins job through its REST API, waits for the build, saves and prints its log,
# and fails unless the build ends with the expected result.
#
#   jenkins/run-job.sh JOB [EXPECTED_RESULT]
#   jenkins/run-job.sh jenkinspractice            # expects SUCCESS
#
# Needs curl and jq. Reads JENKINS_URL (default http://localhost:8080), JENKINS_ADMIN_USER
# (default admin) and JENKINS_ADMIN_PASSWORD, the same values docker compose uses.
set -euo pipefail

job="${1:?Usage: $0 JOB [EXPECTED_RESULT]}"
expected="${2:-SUCCESS}"
url="${JENKINS_URL:-http://localhost:8080}"
auth="${JENKINS_ADMIN_USER:-admin}:${JENKINS_ADMIN_PASSWORD:?Set JENKINS_ADMIN_PASSWORD (see .env.example)}"
wait_seconds="${WAIT_SECONDS:-900}"
log_dir="${LOG_DIR:-jenkins-logs}"

cookies="$(mktemp)"
headers="$(mktemp)"
trap 'rm -f "$cookies" "$headers"' EXIT

# Every call sends the user and password, and keeps the session cookie that the crumb
# (Jenkins' protection against cross-site request forgery) belongs to.
api() { curl -sS --fail -u "$auth" -b "$cookies" -c "$cookies" "$@"; }

deadline=$((SECONDS + wait_seconds))
until api -o /dev/null "$url/job/$job/api/json" 2>/dev/null; do
  (( SECONDS < deadline )) || { echo "Jenkins or job '$job' did not come up at $url" >&2; exit 1; }
  sleep 3
done

crumb="$(api "$url/crumbIssuer/api/json" | jq -r '.crumbRequestField + ":" + .crumb')"

# POST .../build answers 201 with a Location header that points at the queue item.
api -X POST -H "$crumb" -D "$headers" -o /dev/null "$url/job/$job/build"
queue="$(tr -d '\r' < "$headers" | awk 'tolower($1) == "location:" { print $2 }')"
[[ -n "$queue" ]] || { echo "Jenkins did not queue a build of '$job'" >&2; exit 1; }

# The queue item turns into a build number once an executor picks it up.
number=""
until [[ -n "$number" ]]; do
  (( SECONDS < deadline )) || { echo "Build of '$job' never left the queue" >&2; exit 1; }
  sleep 2
  number="$(api "${queue%/}/api/json" | jq -r '.executable.number // empty')"
done
echo "Started $url/job/$job/$number/"

until [[ "$(api "$url/job/$job/$number/api/json?tree=building" | jq -r .building)" == false ]]; do
  (( SECONDS < deadline )) || { echo "Build $job #$number did not finish in time" >&2; exit 1; }
  sleep 3
done

mkdir -p "$log_dir"
log="$log_dir/$job-$number.log"
api "$url/job/$job/$number/consoleText" > "$log"
cat "$log"

result="$(api "$url/job/$job/$number/api/json?tree=result" | jq -r .result)"
echo "Result of $job #$number: $result (expected $expected)"
[[ "$result" == "$expected" ]]
