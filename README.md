# Jenkins Practice

[![CI](https://github.com/logeshlodi/learn-jenkins-pipelines/actions/workflows/ci.yml/badge.svg)](https://github.com/logeshlodi/learn-jenkins-pipelines/actions/workflows/ci.yml)
[![License: MIT](https://img.shields.io/badge/License-MIT-blue.svg)](LICENSE)

A learning repository for Jenkins pipelines. It started in 2022 as one Java file
(`SwapString.java`) pushed again and again to practise triggering a Jenkins job. It now has
a real build for Jenkins to run, a modern declarative `Jenkinsfile`, and a local Jenkins in
Docker, configured entirely as code, that runs the pipeline on your own computer.

## Lessons

Each folder in `pipelines/` is one lesson: a commented `Jenkinsfile` and a short README.
The local Jenkins creates a job for each one in the **Lessons** folder, and CI runs them all.

| # | Lesson | Covers |
|---|--------|--------|
| 01 | [Hello world](pipelines/01-hello-world) | `pipeline`, `agent`, `stages`, `steps` |
| 02 | [Stages and steps](pipelines/02-stages-and-steps) | `sh`, `returnStdout`, `returnStatus`, `script`, `writeFile`, `readFile`, `dir`, `isUnix` |
| 03 | [Environment and parameters](pipelines/03-environment-and-parameters) | built-in variables, `environment`, `withEnv`, `parameters` |
| 04 | [When conditions](pipelines/04-when-conditions) | `when` with `environment`, `expression`, `triggeredBy`, `allOf`, `anyOf`, `not`, `beforeAgent` |
| 05 | [Post and error handling](pipelines/05-post-and-error-handling) | every `post` condition, `catchError`, `try`/`catch` |
| 06 | [Credentials](pipelines/06-credentials) | `credentials()`, `withCredentials`, masking, the Groovy interpolation trap |
| 07 | [Parallel and matrix](pipelines/07-parallel-and-matrix) | `parallel`, `failFast`, `matrix`, `excludes` |
| 08 | [Artifacts and reports](pipelines/08-artifacts-and-reports) | `junit`, `recordCoverage` with a quality gate, `archiveArtifacts`, `stash` |
| 09 | [Timeouts, retry and input](pipelines/09-timeouts-retry-and-input) | `timeout`, `retry`, `waitUntil`, `input` with a timeout |
| 10 | [Triggers and build causes](pipelines/10-triggers-and-build-causes) | `pollSCM`, `cron`, `H`, `quietPeriod`, build causes, change sets |
| 11 | [Scripted pipeline](pipelines/11-scripted-pipeline) | `node`, `checkout scm`, `try`/`finally`; declarative compared |
| 12 | [Shared library](pipelines/12-shared-library) | `@Library`, `vars/`, `src/`, `libraryResource` (library in `shared-library/`) |
| 13 | [Docker agents](pipelines/13-docker-agents) | `agent none`, `agent { docker { image } }` per stage, `reuseNode`, why only Docker is needed on the machine (optional compose file) |
| 14 | [Jenkins and GitHub Actions side by side](pipelines/14-github-actions-side-by-side) | the same test pipeline as a `Jenkinsfile` and as `.github/workflows/lesson-14-side-by-side.yml`, with a translation table |
| 15 | [Testing the shared library](pipelines/15-testing-the-library) | unit tests for `vars/` and `src/` that need no Jenkins, and a pipeline that tests the library before it uses it |

The root [`Jenkinsfile`](Jenkinsfile) brings lessons 01 to 08 together into the pipeline a
real project would use.

## What you learn here

- How a Jenkinsfile is structured: `agent`, `options`, `triggers`, `environment`, `stages`, `post`
- Building a Maven project in Jenkins with the Maven wrapper
- Publishing test results (`junit`) and keeping build output (`archiveArtifacts`)
- Running Jenkins locally with Docker, plugins from a list, and Configuration as Code (JCasC)
- Creating jobs from code with Job DSL
- Starting and checking builds through the Jenkins REST API

## Technology

| Part | Version | Why |
|------|---------|-----|
| Jenkins | 2.580.3 LTS (`jenkins/jenkins:2.580.3-lts-jdk21`) | LTS releases get security fixes for longer; the tag is pinned so every run gets the same Jenkins |
| Java | 21 (CI also checks 25) | The JDK in Jenkins' official image |
| Maven | 3.10.3 through the wrapper (`./mvnw`) | Nobody has to install Maven, in Jenkins or on a laptop |
| JUnit | 6.1.3, with AssertJ 3.27.7 | Tests that Jenkins turns into a Test Result page |
| JaCoCo | 0.8.16 | Coverage report in `target/site/jacoco` |

## Folder structure

```
.
├── Jenkinsfile                  The pipeline Jenkins runs for this repository
├── docker-compose.yml           Starts the local Jenkins
├── .env.example                 Settings for docker compose (copy to .env)
├── pipelines/NN-topic/          One lesson each: Jenkinsfile + README
├── shared-library/              The shared library used by lesson 12 (vars/, src/, resources/)
├── jenkins/
│   ├── Dockerfile               Jenkins LTS + plugins + configuration
│   ├── plugins.txt              Plugins to install
│   ├── casc.yaml                Configuration as Code: security, credentials, library, jobs
│   ├── run-job.sh               Starts a job through the REST API and waits for the result
│   ├── validate-jenkinsfile.sh  Checks declarative Jenkinsfiles without running them
│   └── run-all-lessons.sh       Validates and runs every job, as CI does
├── docs/                        Roadmap, interview prep, enterprise notes, setup, report
├── src/main/java/io/github/logeshlodi/jenkins/SwapStringExample.java      The application the pipeline builds
└── src/test/java/io/github/logeshlodi/jenkins/SwapStringExampleTest.java  Its tests
```

## Prerequisites

- JDK 21 or newer, to build without Jenkins
- Docker with Docker Compose v2, for the local Jenkins
- `curl` and `jq`, for `jenkins/run-job.sh` (on Windows, use WSL or Git Bash with jq)

## Build the application without Jenkins

```bash
./mvnw verify                         # compile, test, coverage, jar
java -jar target/learn-jenkins-pipelines.jar # prints both swaps of "Logesh Lodi"
java -jar target/learn-jenkins-pipelines.jar Hello World
```

On Windows, use `mvnw.cmd verify`.

## Run the pipeline in a local Jenkins

```bash
cp .env.example .env               # then set JENKINS_ADMIN_PASSWORD in .env
docker compose up -d --build --wait
```

Open http://localhost:8080 and sign in as `admin` with your password. The `jenkinspractice`
job is already there. Press **Build Now**, or start it from a terminal:

```bash
set -a; source .env; set +a
jenkins/run-job.sh jenkinspractice
```

To run everything, as CI does: `jenkins/run-all-lessons.sh`. To check a Jenkinsfile you
are editing without running it: `jenkins/validate-jenkinsfile.sh pipelines/04-when-conditions/Jenkinsfile`.

The jobs build the `main` branch of this folder (committed changes only). To build another
branch, set `PRACTICE_BRANCH=*/your-branch` and `PRACTICE_LIBRARY_VERSION=your-branch` in
`.env` and run `docker compose up -d` again.

Stop Jenkins with `docker compose down`. Add `-v` to delete its home volume too.

## How CI checks this repository

GitHub Actions (`.github/workflows/ci.yml`) runs two kinds of jobs on every pull request:

1. **build**: `./mvnw verify` and `java -jar` on Linux and Windows, Java 21 and 25.
2. **jenkins**: starts the local Jenkins exactly as above, validates every declarative
   Jenkinsfile, and runs the `jenkinspractice` job and all 14 lessons (with
   `docker-compose.docker-agents.yml`, so lesson 13 can start containers). It fails unless each
   build ends as expected; it also checks that lesson 06 never prints the secret. The Jenkins console log and
   the installed plugin versions are uploaded as the `jenkins-logs` artifact.

## Troubleshooting

| Problem | Fix |
|---------|-----|
| `Copy .env.example to .env and set JENKINS_ADMIN_PASSWORD` | Create `.env` from `.env.example` and set a password |
| Port 8080 is taken | Set `JENKINS_PORT=8081` in `.env`; use `JENKINS_URL=http://localhost:8081` for `run-job.sh` |
| The job does not see your change | Jenkins clones the repository, so commit the change first |
| `docker compose up` fails while installing plugins | The image build downloads plugins from updates.jenkins.io; check your network or proxy |

## Documentation

| Document | For |
|----------|-----|
| [Learning roadmap](docs/learning-roadmap.md) | The order to work through the lessons, with exercises |
| [Interview preparation](docs/interview-prep.md) | Questions from beginner to advanced, scenarios, common mistakes |
| [How to explain this repo in an interview](docs/interview-prep.md#how-to-explain-this-repo-in-an-interview) | A two-minute answer, design choices, one problem solved, follow-up questions |
| [Enterprise notes](docs/enterprise-notes.md) | What changes on a shared Jenkins: agents, multibranch, plugins, security |
| [Setup and troubleshooting](docs/setup-and-troubleshooting.md) | Installing, IDE setup, everyday commands, fixing common errors |
| [Modernization report](docs/modernization-report.md) | What changed from the 2022 version and why, with validation results |

## Best practices this repository follows

- The pipeline is code in the repository, reviewed like any other change.
- Jenkins itself is code too: image, plugins, configuration and jobs are files.
- No secrets in files; credentials come from the environment and stay in `withCredentials`.
- Every build has a timeout and a discard policy.
- Tests are published in `post { always { } }`, so failures still get a report.
- The jar that passed the tests is the one that is archived and run.
- Every example runs in CI, so the lessons cannot rot.

## Future enhancements

See [Future improvements](docs/modernization-report.md#future-improvements): pinned plugin
versions, a Docker or Kubernetes agent lesson, and a multibranch lesson.

## Contributing and security

See [CONTRIBUTING.md](CONTRIBUTING.md) and [SECURITY.md](SECURITY.md).

## License

Released under the [MIT License](LICENSE).
