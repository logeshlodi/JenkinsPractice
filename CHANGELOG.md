# Changelog

## Unreleased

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
