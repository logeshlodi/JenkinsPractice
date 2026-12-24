#!/usr/bin/env bash
# Starts a Jenkins job through its REST API, waits for the build, saves and prints its log,
# and fails unless the build ends with the expected result.
#
#   jenkins/run-job.sh JOB [EXPECTED_RESULT] [NAME=VALUE ...]
#   jenkins/run-job.sh jenkinspractice                       # expects SUCCESS
#   jenkins/run-job.sh lessons/03-environment-and-parameters SUCCESS GREETING=Hi
#
# Optional checks on the console log:
#   EXPECT_TEXT='Hi, test!'   fail unless the log contains this text
#   FORBID_TEXT='s3cr3t'      fail if the log contains this text (used to prove masking)
#
# Needs curl and jq. Reads JENKINS_URL (default http://localhost:8080), JENKINS_ADMIN_USER
# (default admin) and JENKINS_ADMIN_PASSWORD, the same values docker compose uses.
set -euo pipefail

job="${1:?Usage: $0 JOB [EXPECTED_RESULT] [NAME=VALUE ...]}"
expected="${2:-SUCCESS}"
shift $(( $# > 1 ? 2 : 1 ))
url="${JENKINS_URL:-http://localhost:8080}"
auth="${JENKINS_ADMIN_USER:-admin}:${JENKINS_ADMIN_PASSWORD:?Set JENKINS_ADMIN_PASSWORD (see .env.example)}"
wait_seconds="${WAIT_SECONDS:-900}"
log_dir="${LOG_DIR:-jenkins-logs}"

# A job in a folder has the URL job/lessons/job/01-hello-world.
job_url="$url/job/${job//\//\/job\/}"

cookies="$(mktemp)"
headers="$(mktemp)"
trap 'rm -f "$cookies" "$headers"' EXIT

# Every call sends the user and password, and keeps the session cookie that the crumb
# (Jenkins' protection against cross-site request forgery) belongs to.
api() { curl -sS --fail -g -u "$auth" -b "$cookies" -c "$cookies" "$@"; }

deadline=$((SECONDS + wait_seconds))
until api -o /dev/null "$job_url/api/json" 2>/dev/null; do
  (( SECONDS < deadline )) || { echo "Jenkins or job '$job' did not come up at $url" >&2; exit 1; }
  sleep 3
done

crumb="$(api "$url/crumbIssuer/api/json" | jq -r '.crumbRequestField + ":" + .crumb')"

# A job that already knows its parameters is started with buildWithParameters, and the
# defaults fill any parameter not given. A new job learns its parameters from its first build.
has_parameters="$(api "$job_url/api/json?tree=property[parameterDefinitions[name]]" \
  | jq '[.property[]? | .parameterDefinitions? // empty | .[]] | length > 0')"
form=()
for pair in "$@"; do form+=(--data-urlencode "$pair"); done
if [[ "$has_parameters" == true ]]; then
  endpoint=buildWithParameters
elif (( ${#form[@]} )); then
  echo "Job '$job' has no parameters yet (they appear after its first build); ignoring $*" >&2
  form=()
  endpoint=build
else
  endpoint=build
fi

# POST .../build answers 201 with a Location header that points at the queue item.
api -X POST -H "$crumb" ${form[@]+"${form[@]}"} -D "$headers" -o /dev/null "$job_url/$endpoint"
queue="$(tr -d '\r' < "$headers" | awk 'tolower($1) == "location:" { print $2 }')"
[[ -n "$queue" ]] || { echo "Jenkins did not queue a build of '$job'" >&2; exit 1; }

# The queue item turns into a build number once an executor picks it up.
number=""
until [[ -n "$number" ]]; do
  (( SECONDS < deadline )) || { echo "Build of '$job' never left the queue" >&2; exit 1; }
  sleep 2
  number="$(api "${queue%/}/api/json" | jq -r '.executable.number // empty')"
done
echo "Started $job_url/$number/"

until [[ "$(api "$job_url/$number/api/json?tree=building" | jq -r .building)" == false ]]; do
  (( SECONDS < deadline )) || { echo "Build $job #$number did not finish in time" >&2; exit 1; }
  sleep 3
done

mkdir -p "$log_dir"
log="$log_dir/${job//\//_}-$number.log"
api "$job_url/$number/consoleText" > "$log"
cat "$log"

result="$(api "$job_url/$number/api/json?tree=result" | jq -r .result)"
echo "Result of $job #$number: $result (expected $expected)"
status=0
[[ "$result" == "$expected" ]] || status=1
if [[ -n "${EXPECT_TEXT:-}" ]] && ! grep -qF -- "$EXPECT_TEXT" "$log"; then
  echo "The log of $job #$number does not contain: $EXPECT_TEXT" >&2
  status=1
fi
if [[ -n "${FORBID_TEXT:-}" ]] && grep -qF -- "$FORBID_TEXT" "$log"; then
  echo "The log of $job #$number contains text that must not appear" >&2
  status=1
fi
exit "$status"
