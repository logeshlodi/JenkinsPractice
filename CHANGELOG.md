# Changelog

## Unreleased

### Interview notes (December 29, 2026)

- Added "How to explain this repo in an interview" to `docs/interview-prep.md`: a two-minute answer,
  design choices with their trade-offs, one problem solved (STAR), follow-up questions and what to
  improve next. Linked from the README.

### Lesson 15: testing the shared library
- `pipelines/15-testing-the-library` and `SharedLibraryTest`: 5 unit tests for `shared-library/` that need no Jenkins,
  with a small class that records the steps, and a pipeline that runs them before it uses the library. Adds Groovy
  (test scope).

### Lesson 14: Jenkins and GitHub Actions side by side
- `pipelines/14-github-actions-side-by-side/Jenkinsfile`: a test pipeline (choice parameter, timeout, one build at a
  time, build and unit tests with JUnit results, a browser matrix with `retry`, a main-only stage, artifacts and a
  failure step), and `.github/workflows/lesson-14-side-by-side.yml`, the same pipeline in GitHub Actions. Each block
  names its twin; the README has a translation table and the trade-offs. The job is added to `jenkins/casc.yaml`,
  so `jenkins/run-all-lessons.sh` and CI validate and run it. Idea from the bookmarked
  amuthansakthivel/SeleniumAppiumTestsInGithubRunners and DockerImageForTestAutomation; the files are new.

### Lesson 13: Docker agents
- `pipelines/13-docker-agents`: `agent none`, a Maven stage in `maven:3.10.3-eclipse-temurin-21`, a Node stage
  with `reuseNode`, and a README on how it works and why the Docker socket is dangerous on a shared Jenkins.
- `docker-compose.docker-agents.yml` (optional) mounts the Docker socket; the Jenkins image now has the Docker
  CLI and the Docker Pipeline plugin. CI starts Jenkins with it and runs lesson 13; `run-all-lessons.sh` runs it
  when `DOCKER_AGENTS=true`. Idea from the bookmarked vdespa Jenkins course, credited in the lesson README.

### Shared naming convention
- Package `com.lodi.jenkins` to `io.github.logeshlodi.jenkins`, in the Maven code and in the shared library
  (`shared-library/src/io/github/logeshlodi/jenkins/BuildInfo.groovy`, `resources/io/github/logeshlodi/jenkins/banner.txt`).
  Lesson 12 imports and loads them from the new path.
- Maven coordinates `com.lodi:jenkins-practice` to `io.github.logeshlodi:learn-jenkins-pipelines` (versions unchanged),
  so the jar is now `target/learn-jenkins-pipelines.jar`; the Jenkinsfiles, CI and docs use the new name.
- `SwapString` to `SwapStringExample` (a runnable `main()` program), test `SwapStringExampleTest`; the swap
  variables `a`, `b` to `firstValue`, `secondValue`. Output is unchanged.
- Docs in lowercase kebab-case: `docs/learning-roadmap.md`, `interview-prep.md`, `enterprise-notes.md`,
  `setup-and-troubleshooting.md`, `modernization-report.md`.
- The Docker Compose project and image names (`jenkins-practice`), the Jenkins job names and the repository URL stay
  the same until the repository itself is renamed, so an existing local Jenkins keeps its data.

## 2.0.0 (December 2026)

The 2022 practice file became a Jenkins learning repository.

### Added
- Maven build for `SwapString` with 21 JUnit 6 tests and a runnable jar.
- A declarative `Jenkinsfile` for the repository.
- A local Jenkins 2.580.3 LTS in Docker, configured as code (JCasC, Job DSL), with
  scripts to run and validate jobs through the REST API.
- Twelve pipeline lessons in `pipelines/` and a shared library in `shared-library/`.
- CI that builds on Linux and Windows with Java 21 and 25 and runs every lesson in Jenkins.
- Docs: learning roadmap, interview preparation, enterprise notes, setup and
  troubleshooting, modernization report. Contributing guide, security policy, templates.
- MIT licence.

### Changed
- `SwapString` moved to `com.lodi.jenkins`. Its methods take two strings and return a
  `Pair`, so the two demos no longer share state. `withoutThirdVariable` is now
  `swapWithoutThirdVariable`. `null` input is rejected.

## 1.0 (March 2022)

- `SwapString.java`: swap two strings with and without a third variable.
