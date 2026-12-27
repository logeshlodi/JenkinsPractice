# Modernization report

December 2026. Covers pull requests #1 (foundation), #2 (lessons) and #3 (docs).

## Executive summary

The repository held one Java file, `SwapString.java`, from March 2022: seven commits, most
named "push", made minutes apart to practise triggering a Jenkins job. There was no build
file, no test, no Jenkinsfile, no README and no licence (MIT added in #3). No credentials were found in the
file or anywhere in its history.

Rewriting was unavoidable in one sense: there was no Jenkins content to modernize. The
original file was kept as the application every pipeline builds, with its two swap methods
and its example values, and the repository was grown into a Jenkins learning path around it.

| Area | Before | After | Notes |
|------|-------:|------:|-------|
| Overall | 10/100 | 88/100 | |
| Learning quality | 10 | 90 | 12 ordered lessons, each with a README and a running job |
| Enterprise readiness | 0 | 80 | JCasC, Job DSL, credentials, shared library; agents and multibranch explained, not run |
| Interview readiness | 0 | 90 | `docs/interview-prep.md`, 10 topics plus scenarios |
| Code quality | 30 | 90 | Package, pure methods, null checks, `-Werror` |
| Maintainability | 20 | 85 | Dependabot for Maven, Actions and the Jenkins image; plugins not pinned (see risks) |
| Documentation | 0 | 90 | README, roadmap, enterprise notes, setup and troubleshooting, this report |

The scores are my judgement against the goals in the modernization brief, not a measurement.

## Validation

| Check | Where | Result |
|-------|-------|--------|
| `./mvnw verify` (21 tests) | CI: Ubuntu and Windows, Java 21 and 25 | Pass |
| `java -jar target/learn-jenkins-pipelines.jar` | CI, all four builds | Prints both swaps |
| Every declarative Jenkinsfile validated by Jenkins | CI `jenkins` job | 12 of 12 OK (lesson 11 is scripted, so it is run, not validated) |
| Root `jenkinspractice` job in Jenkins 2.580.3 LTS | CI `jenkins` job | SUCCESS |
| Lessons 01 to 12 in Jenkins | CI `jenkins` job | All SUCCESS; lesson 03 run twice (defaults, then parameters) |
| Lesson 06 never prints the secret | CI, `FORBID_TEXT` with a random token | Pass; the log shows `****` |
| Lesson 08 coverage gate | CI | Line coverage 83.33 % against a 60 % gate |

**Not validated in my own sandbox:** the Jenkins image, because the sandbox cannot reach
the Jenkins plugin site. The CI `jenkins` job builds and runs it on every pull request
instead. The Maven build was also run locally (Java 21, Maven 3.9.11): 21 tests passed.

## File-by-file review

| File | Purpose | Problems found | Change | Reason | Impact |
|------|---------|----------------|--------|--------|--------|
| `SwapString.java` → `src/main/java/io/github/logeshlodi/jenkins/SwapStringExample.java` | The two swaps | Default package; both methods changed shared instance fields, so the second demo started from the first one's result; methods only printed; `null` became the text "null"; `String temp=null` then reassigned | Package `io.github.logeshlodi.jenkins`; static methods taking two strings and returning an immutable `Pair` record; null rejected with a message; `main` accepts two arguments; `withoutThirdVariable` renamed `swapWithoutThirdVariable` | Testable, independent examples; a class others can import | Breaking only for anyone calling the old instance methods (none in the repository) |
| `src/test/.../SwapStringExampleTest.java` | New | | 21 JUnit 6 tests: both swaps on normal, empty, equal, overlapping and non-ASCII strings; null; demo output | Jenkins needs a test report to show | |
| `pom.xml`, `mvnw`, `mvnw.cmd`, `.mvn/` | New | No build existed | Maven wrapper 3.3.4 / Maven 3.10.3, Java 21, JUnit 6.1.3, AssertJ 3.27.7, JaCoCo 0.8.16, surefire 3.7.0, jar with `Main-Class` | One command builds everywhere | |
| `Jenkinsfile` | New | | Declarative pipeline: options, `pollSCM`, `MAVEN_ARGS`, Build, Test (`junit`), Archive, Run, `post` | The pipeline the repository is named for | |
| `jenkins/Dockerfile`, `plugins.txt`, `casc.yaml` | New | | Jenkins 2.580.3 LTS (JDK 21), 12 plugins, JCasC with admin from the environment, credentials, library, Job DSL jobs | Reproducible Jenkins with no clicks | |
| `jenkins/run-job.sh`, `validate-jenkinsfile.sh`, `run-all-lessons.sh` | New | | REST API drivers used by learners and CI | Every example can be run and checked from a terminal | |
| `docker-compose.yml`, `.env.example` | New | | Port bound to 127.0.0.1, repository mounted read-only, password required | Safe local setup | |
| `pipelines/01..12`, `shared-library/` | New | | Lessons and the library for lesson 12 | Learning path | |
| `.github/workflows/ci.yml` | New | No CI | `build` matrix and `jenkins` job | Proves everything runs | |
| `.github/dependabot.yml`, `CODEOWNERS`, templates | New | | Weekly updates for Maven, Actions and the Jenkins image | | |
| `.gitignore`, `.gitattributes`, `.editorconfig` | New | | Ignores `target/`, `.env`, logs; LF line endings | | |
| `README.md`, `docs/*`, `CONTRIBUTING.md`, `SECURITY.md`, `CHANGELOG.md` | New | No documentation | | | |
| `LICENSE` | New | No licence, so nobody could legally reuse the lessons | MIT, as in the other learning repositories | Owner's choice | |

## Dependency report

| Dependency | Version | Note |
|------------|---------|------|
| Jenkins | 2.580.3 LTS, `jenkins/jenkins:2.580.3-lts-jdk21` | Pinned tag; Dependabot (docker) proposes updates |
| Jenkins plugins | Newest compatible at image build time | configuration-as-code, job-dsl, workflow-aggregator, pipeline-stage-view, git, junit, timestamper, ws-cleanup, cloudbees-folder, credentials-binding, pipeline-groovy-lib, coverage. Versions of each CI run are in the `jenkins-logs` artifact |
| Java | 21 (CI also 25) | The JDK in Jenkins' image |
| Maven | 3.10.3 via wrapper 3.3.4 | |
| JUnit | 6.1.3 (BOM) | |
| AssertJ | 3.27.7 | |
| JaCoCo | 0.8.16 | Read by the Coverage plugin in lesson 08 |
| maven-compiler / surefire / jar / enforcer | 3.16.0 / 3.7.0 / 3.5.1 / 3.7.0 | |
| GitHub Actions | checkout v7, setup-java v6, upload-artifact v7 | |

Removed: nothing (there were no dependencies). Deprecated: none in use. Recommended next:
pinned plugin versions (see risks), JenkinsPipelineUnit for the shared library.

## Code quality report

- **Duplicate code:** none in Java. `run-job.sh` and `validate-jenkinsfile.sh` share a few
  lines of crumb handling; kept separate so each script reads on its own.
- **Complexity:** `SwapStringExample` cyclomatic complexity 8 (Coverage plugin).
- **Naming:** methods start with a verb; lessons are numbered folders with readable names.
- **Tests:** parameterized over both methods, edge cases named; branch coverage of `main`
  (argument handling) is untested on purpose, as the lesson 08 exercise in the roadmap.
- **Coverage:** line 83.33 %, method 83.33 %, class 100 %.

## Compatibility report

| | Supported |
|---|---|
| Java | 21 and 25 (CI) |
| Maven | 3.9 or newer (enforced); wrapper uses 3.10.3 |
| Jenkins | 2.580.3 LTS, controller JDK 21 |
| OS for the build | Linux and Windows (CI); macOS expected to work |
| OS for the local Jenkins | Any OS with Docker Compose v2; scripts need bash, curl and jq (Windows: WSL or Git Bash) |
| Browsers | Not used |

## Risk report

**High:** none.

**Medium**
- Plugins are not pinned, so a new plugin release can change behaviour between two image
  builds. CI catches breakage on the next pull request. Pin them once the lessons settle
  (`jenkins-plugin-cli --list` output from the artifact can become `plugins.txt`).
- `ALLOW_LOCAL_CHECKOUT=true` in the local image weakens a Git plugin safeguard. Acceptable
  because the port is bound to 127.0.0.1; documented in the Dockerfile and here.

**Low**
- Builds run on the built-in node (documented as local-only).
- `pollSCM` and `cron` triggers in the root Jenkinsfile and lesson 10 make a long-running
  local Jenkins build on a schedule; harmless, and shown on purpose.

## Future improvements

**High priority**
- Pin plugin versions.

**Medium priority**
- A Docker-agent or Kubernetes-agent lesson in an optional compose file.
- A multibranch lesson with an organization folder against a real GitHub repository.
- JenkinsPipelineUnit tests for `shared-library/`.

**Nice to have**
- A lesson on notifications (mail, Slack) from `post` blocks.
- Publish the local image to a registry so learners skip the plugin download.
