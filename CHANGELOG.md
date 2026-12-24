# Changelog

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
