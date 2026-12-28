#!/usr/bin/env bash
# Validates every declarative Jenkinsfile, then runs the root job and every lesson in order,
# with the checks CI uses. Run it against the local Jenkins from docker-compose.yml:
#
#   set -a; source .env; set +a
#   jenkins/run-all-lessons.sh
#
# Lesson 13 needs Jenkins started with docker-compose.docker-agents.yml; set DOCKER_AGENTS=true
# to run it too. Without it, the lesson is validated but not run.
set -euo pipefail
cd "$(dirname "$0")/.."

declarative=(Jenkinsfile)
for file in pipelines/*/Jenkinsfile; do
  [[ "$file" == *scripted* ]] || declarative+=("$file")
done
jenkins/validate-jenkinsfile.sh "${declarative[@]}"

run() { echo; echo "=== $1 ==="; jenkins/run-job.sh "$@"; }

run jenkinspractice
for dir in pipelines/*/; do
  lesson="$(basename "$dir")"
  case "$lesson" in
    03-environment-and-parameters)
      # First build registers the parameters; the second passes values.
      EXPECT_TEXT='Hello, dev!' run "lessons/$lesson"
      EXPECT_TEXT='Hi, test!' run "lessons/$lesson" SUCCESS GREETING=Hi TARGET=test VERBOSE=true
      ;;
    06-credentials)
      # The masked secret prints as ****, and the real value never appears.
      EXPECT_TEXT='****' FORBID_TEXT="${DEMO_API_TOKEN:-practice-token-not-a-real-secret}" run "lessons/$lesson"
      ;;
    09-timeouts-retry-and-input)
      EXPECT_TEXT='skips the deploy' run "lessons/$lesson"
      ;;
    12-shared-library)
      EXPECT_TEXT='Greetings from the practice-library shared library' run "lessons/$lesson"
      ;;
    15-testing-the-library)
      EXPECT_TEXT='Hello, tested library!' run "lessons/$lesson"
      ;;
    13-docker-agents)
      if [[ "${DOCKER_AGENTS:-false}" == true ]]; then
        EXPECT_TEXT='Node in its own container' run "lessons/$lesson"
      else
        echo; echo "=== lessons/$lesson skipped: set DOCKER_AGENTS=true (see its README) ==="
      fi
      ;;
    *)
      run "lessons/$lesson"
      ;;
  esac
done
echo
echo "Every job ended as expected."
