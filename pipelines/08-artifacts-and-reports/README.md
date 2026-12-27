# 08 Artifacts and reports

**Shows:** `junit`, `recordCoverage` (Coverage plugin) with a quality gate,
`archiveArtifacts` with fingerprints, `stash` and `unstash`, and `cleanWs`.

**Run it:** job `lessons/08-artifacts-and-reports`.

**Look for:** on the build page, *Test Result* (21 tests), *Coverage Report* and the
archived `learn-jenkins-pipelines.jar`. The smoke test runs the stashed jar in its own folder.

**Build once, promote the same file:** the jar that passed the tests is the one that is
archived and smoke tested. Rebuilding it in a later stage would test a different file.

**Common mistakes:**
- Large stashes. A stash is copied to the controller; use it for a few megabytes, and an
  artifact repository (Nexus, Artifactory) for real releases.
- `junit` in `steps` instead of `post { always { } }`: when tests fail, the step never runs
  and the report is missing exactly when you need it.
